import Foundation
import Observation

enum Route: Hashable {
    case dataFetching
    case virtualizedList
    case params(id: String)
    case signIn
    case signUp
    case passwordReset
    case updatePassword
}

@MainActor
@Observable
final class Router {
    var path: [Route] = []

    func push(_ route: Route) { path.append(route) }
    func popToRoot() { path.removeAll() }

    /// Replaces the current screen, like `router.replace` in the Expo app.
    func replace(with route: Route?) {
        if !path.isEmpty { path.removeLast() }
        if let route { path.append(route) }
    }

    /// Maps non-auth deep links, e.g. `t4://params/tim` or `t4://data-fetching`.
    func open(_ url: URL) {
        guard url.scheme == "t4" else { return }
        let parts = ([url.host()].compactMap { $0 } + url.pathComponents.filter { $0 != "/" })
        switch parts.first {
        case "params" where parts.count > 1: path = [.params(id: parts[1])]
        case "data-fetching": path = [.dataFetching]
        case "virtualized-list": path = [.virtualizedList]
        case "sign-in": path = [.signIn]
        case "sign-up": path = [.signUp]
        default: break
        }
    }
}
