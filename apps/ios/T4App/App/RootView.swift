import SwiftUI

struct RootView: View {
    @Environment(AuthStore.self) private var auth
    @Environment(Router.self) private var router

    var body: some View {
        @Bindable var router = router
        NavigationStack(path: $router.path) {
            HomeView()
                .navigationDestination(for: Route.self, destination: destination)
        }
        .toastOverlay()
        .onOpenURL { url in
            Task {
                if await !auth.handle(url) { router.open(url) }
            }
        }
        .onChange(of: auth.pendingPasswordRecovery) { _, pending in
            if pending { router.path = [.updatePassword] }
        }
    }

    @ViewBuilder
    private func destination(_ route: Route) -> some View {
        switch route {
        case .dataFetching: DataFetchingView()
        case .virtualizedList: CarsListView()
        case let .params(id): ParamsView(id: id)
        case .signIn: AuthFormView(mode: .signIn)
        case .signUp: AuthFormView(mode: .signUp)
        case .passwordReset: PasswordResetView(mode: .requestEmail)
        case .updatePassword: PasswordResetView(mode: .newPassword)
        }
    }
}
