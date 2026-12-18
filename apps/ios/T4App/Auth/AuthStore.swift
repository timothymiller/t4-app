import AuthenticationServices
import CryptoKit
import Foundation
import Observation
import Supabase

enum AuthError: LocalizedError {
    case notConfigured
    case missingIdentityToken

    var errorDescription: String? {
        switch self {
        case .notConfigured:
            "Supabase is not configured. Set T4_SUPABASE_URL and T4_SUPABASE_ANON_KEY in Config/Local.xcconfig."
        case .missingIdentityToken:
            "Apple did not return an identity token."
        }
    }
}

/// Owns the Supabase client and exposes the signed-in user to SwiftUI.
/// The API verifies the Supabase access token (HS256 JWT), so `accessToken()` feeds `TRPCClient`.
@MainActor
@Observable
final class AuthStore {
    private(set) var user: User?
    /// Set when a password-recovery link opens the app; the UI routes to "update password".
    var pendingPasswordRecovery = false

    @ObservationIgnored private let client: SupabaseClient?
    @ObservationIgnored private var listener: Task<Void, Never>?
    /// Raw nonce for the in-flight Sign in with Apple request (its SHA-256 goes to Apple).
    @ObservationIgnored private var appleNonce: String?

    var isConfigured: Bool { client != nil }
    var isSignedIn: Bool { user != nil }

    init() {
        if let url = AppConfig.supabaseURL, let key = AppConfig.supabaseAnonKey {
            client = SupabaseClient(
                supabaseURL: url,
                supabaseKey: key,
                options: .init(auth: .init(redirectToURL: AppConfig.authCallbackURL, flowType: .pkce))
            )
        } else {
            client = nil
        }
        startListening()
    }

    /// Read from any isolation domain by `TRPCClient` before each request.
    nonisolated func accessToken() async -> String? {
        try? await client?.auth.session.accessToken
    }

    // MARK: Email

    func signIn(email: String, password: String) async throws {
        try await requireClient().auth.signIn(email: email, password: password)
    }

    /// Returns `true` when the user must confirm their email before a session exists.
    func signUp(email: String, password: String) async throws -> Bool {
        let response = try await requireClient().auth.signUp(
            email: email, password: password, redirectTo: AppConfig.authCallbackURL
        )
        return response.session == nil
    }

    func sendPasswordReset(email: String) async throws {
        try await requireClient().auth.resetPasswordForEmail(email, redirectTo: AppConfig.passwordResetURL)
    }

    func updatePassword(_ password: String) async throws {
        try await requireClient().auth.update(user: UserAttributes(password: password))
        pendingPasswordRecovery = false
    }

    func signOut() async {
        try? await client?.auth.signOut()
    }

    // MARK: OAuth (Google, Discord, ...) via ASWebAuthenticationSession

    func signIn(with provider: Provider) async throws {
        try await requireClient().auth.signInWithOAuth(provider: provider, redirectTo: AppConfig.authCallbackURL)
    }

    // MARK: Sign in with Apple (native sheet, then ID-token exchange)

    func prepare(_ request: ASAuthorizationAppleIDRequest) {
        let raw = Self.randomNonce()
        appleNonce = raw
        request.requestedScopes = [.fullName, .email]
        request.nonce = SHA256.hash(data: Data(raw.utf8)).map { String(format: "%02x", $0) }.joined()
    }

    func complete(_ result: Result<ASAuthorization, Error>) async throws {
        let authorization = try result.get()
        guard let credential = authorization.credential as? ASAuthorizationAppleIDCredential,
              let tokenData = credential.identityToken,
              let token = String(data: tokenData, encoding: .utf8)
        else { throw AuthError.missingIdentityToken }
        try await requireClient().auth.signInWithIdToken(
            credentials: OpenIDConnectCredentials(provider: .apple, idToken: token, nonce: appleNonce)
        )
        appleNonce = nil
    }

    // MARK: Deep links

    /// Handles `t4://auth-callback?...` and `t4://password-reset/update-password?...` redirects.
    /// Returns `true` if the URL belonged to auth.
    @discardableResult
    func handle(_ url: URL) async -> Bool {
        guard let client, url.scheme == "t4",
              url.host() == "auth-callback" || url.host() == "password-reset"
        else { return false }
        do {
            try await client.auth.session(from: url)
            if url.host() == "password-reset" { pendingPasswordRecovery = true }
        } catch {
            // An expired or reused link; the user can request a new one.
        }
        return true
    }

    // MARK: Private

    private func requireClient() throws -> SupabaseClient {
        guard let client else { throw AuthError.notConfigured }
        return client
    }

    private func startListening() {
        guard let client else { return }
        listener = Task { [weak self] in
            for await (event, session) in client.auth.authStateChanges {
                guard let self else { return }
                self.user = session?.user
                if event == .passwordRecovery { self.pendingPasswordRecovery = true }
            }
        }
    }

    private static func randomNonce(length: Int = 32) -> String {
        let charset = Array("0123456789ABCDEFGHIJKLMNOPQRSTUVXYZabcdefghijklmnopqrstuvwxyz-._")
        var generator = SystemRandomNumberGenerator()
        return String((0..<length).map { _ in charset.randomElement(using: &generator)! })
    }
}
