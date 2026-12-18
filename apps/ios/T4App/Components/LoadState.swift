import SwiftUI

enum LoadState<Value> {
    case loading
    case loaded(Value)
    case failed(String)

    /// Runs `operation` and stores its outcome, like the `match(query)` patterns in the Expo app.
    @MainActor
    static func run(_ operation: @MainActor () async throws -> Value) async -> LoadState {
        do { return .loaded(try await operation()) } catch is CancellationError {
            return .loading
        } catch {
            return .failed(error.localizedDescription)
        }
    }
}

extension LoadState: Sendable where Value: Sendable {}
