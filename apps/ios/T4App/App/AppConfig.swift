import Foundation

/// Build-time configuration, injected from `Config/*.xcconfig` through Info.plist.
enum AppConfig {
    static let apiURL: URL = url(for: "T4APIURL") ?? URL(string: "http://localhost:8787")!
    static let supabaseURL: URL? = url(for: "T4SupabaseURL")
    static let supabaseAnonKey: String? = string(for: "T4SupabaseAnonKey")

    /// Custom URL scheme registered in Info.plist; Supabase redirects back here.
    static let authCallbackURL = URL(string: "t4://auth-callback")!
    static let passwordResetURL = URL(string: "t4://password-reset/update-password")!

    private static func string(for key: String) -> String? {
        guard let value = Bundle.main.object(forInfoDictionaryKey: key) as? String,
              !value.trimmingCharacters(in: .whitespaces).isEmpty
        else { return nil }
        return value
    }

    private static func url(for key: String) -> URL? {
        string(for: key).flatMap(URL.init(string:))
    }
}
