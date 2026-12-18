import AuthenticationServices
import Supabase
import SwiftUI

struct AuthFormView: View {
    enum Mode { case signIn, signUp }

    let mode: Mode
    @Environment(AuthStore.self) private var auth
    @Environment(Router.self) private var router
    @Environment(ToastCenter.self) private var toasts
    @Environment(\.colorScheme) private var colorScheme
    @State private var email = ""
    @State private var password = ""
    @State private var isWorking = false

    private var isSignUp: Bool { mode == .signUp }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text(isSignUp ? "Create your account" : "Sign in to your account")
                    .font(.title3.bold())

                SignInWithAppleButton(isSignUp ? .signUp : .signIn) { request in
                    auth.prepare(request)
                } onCompletion: { result in
                    perform(failure: "Authentication Error") { try await auth.complete(result) }
                }
                .signInWithAppleButtonStyle(colorScheme == .dark ? .white : .black)
                .frame(height: 48)

                HStack(spacing: 12) {
                    oauthButton(.google, image: "google-logo", name: "Google")
                    oauthButton(.discord, image: "discord-logo", name: "Discord")
                }

                HStack {
                    VStack { Divider() }
                    Text("or").font(.footnote).foregroundStyle(.secondary)
                    VStack { Divider() }
                }

                TextField("Email", text: $email)
                    .textContentType(.emailAddress)
                    .keyboardType(.emailAddress)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .textFieldStyle(.roundedBorder)
                SecureField("Password", text: $password)
                    .textContentType(isSignUp ? .newPassword : .password)
                    .textFieldStyle(.roundedBorder)

                Button {
                    isSignUp ? signUp() : signIn()
                } label: {
                    Group {
                        if isWorking { ProgressView() } else { Text(isSignUp ? "Sign up" : "Sign in") }
                    }
                    .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)
                .controlSize(.large)
                .disabled(email.isEmpty || password.isEmpty || isWorking)

                HStack(spacing: 4) {
                    Text(isSignUp ? "Already have an account?" : "Don’t have an account?")
                        .foregroundStyle(.secondary)
                    Button(isSignUp ? "Sign in" : "Sign up") {
                        router.replace(with: isSignUp ? .signIn : .signUp)
                    }
                    .fontWeight(.bold)
                }
                .font(.footnote)

                if !isSignUp {
                    HStack(spacing: 4) {
                        Text("Forgot your password?").foregroundStyle(.secondary)
                        Button("Reset it") { router.push(.passwordReset) }.fontWeight(.bold)
                    }
                    .font(.footnote)
                }
            }
            .padding(24)
            .frame(maxWidth: 420)
            .frame(maxWidth: .infinity)
        }
        .navigationTitle(isSignUp ? "Sign Up" : "Sign In")
        .navigationBarTitleDisplayMode(.inline)
        .onChange(of: auth.isSignedIn) { _, signedIn in
            if signedIn { router.popToRoot() }
        }
    }

    private func oauthButton(_ provider: Provider, image: String, name: String) -> some View {
        Button {
            perform(failure: "\(name) sign in failed") { try await auth.signIn(with: provider) }
        } label: {
            Image(image)
                .resizable()
                .scaledToFit()
                .frame(width: 22, height: 22)
                .frame(maxWidth: .infinity, minHeight: 32)
        }
        .buttonStyle(.bordered)
        .accessibilityLabel("Continue with \(name)")
    }

    private func signIn() {
        perform(failure: "Sign in failed") {
            try await auth.signIn(email: email, password: password)
        }
    }

    private func signUp() {
        perform(failure: "Sign up failed") {
            let needsConfirmation = try await auth.signUp(email: email, password: password)
            if needsConfirmation {
                toasts.show("Email Confirmation", message: "Check your email")
                router.popToRoot()
            }
        }
    }

    private func perform(failure title: String, _ work: @escaping () async throws -> Void) {
        isWorking = true
        Task {
            defer { isWorking = false }
            do {
                try await work()
            } catch let error as ASAuthorizationError where error.code == .canceled {
                toasts.show("Canceled")
            } catch is CancellationError {
            } catch {
                toasts.show(error: error, title: title)
            }
        }
    }
}
