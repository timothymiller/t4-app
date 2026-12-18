import SwiftUI

@main
struct T4App: App {
    @State private var auth: AuthStore
    @State private var router = Router()
    @State private var toasts = ToastCenter()
    @AppStorage("theme") private var theme: AppTheme = .system
    private let api: API

    init() {
        let auth = AuthStore()
        _auth = State(initialValue: auth)
        api = API(client: TRPCClient(baseURL: AppConfig.apiURL, accessToken: { await auth.accessToken() }))
    }

    var body: some Scene {
        WindowGroup {
            RootView()
                .environment(auth)
                .environment(router)
                .environment(toasts)
                .environment(\.api, api)
                .preferredColorScheme(theme.colorScheme)
        }
    }
}

enum AppTheme: String, CaseIterable, Identifiable {
    case system, light, dark
    var id: Self { self }
    var label: String { rawValue.capitalized }
    var colorScheme: ColorScheme? {
        switch self {
        case .system: nil
        case .light: .light
        case .dark: .dark
        }
    }
}

extension EnvironmentValues {
    @Entry var api = API(client: TRPCClient(baseURL: AppConfig.apiURL))
}
