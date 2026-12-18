import SwiftUI

struct DataFetchingView: View {
    @Environment(\.api) private var api
    @Environment(AuthStore.self) private var auth
    @State private var hello: LoadState<String> = .loading
    @State private var secret: LoadState<String> = .loading

    var body: some View {
        List {
            Section("Public Route") { row(hello) }
            Section("Protected Route") { row(secret) }
        }
        .navigationTitle("Data Fetching")
        .refreshable { await load() }
        // Reload when the user signs in or out so the protected route reflects the session.
        .task(id: auth.user?.id) { await load() }
    }

    private func load() async {
        async let h = LoadState.run { try await api.helloWorld("world") }
        async let s = LoadState.run { try await api.secretMessage() }
        (hello, secret) = await (h, s)
    }

    @ViewBuilder
    private func row(_ state: LoadState<String>) -> some View {
        switch state {
        case .loading: ProgressView()
        case let .loaded(text): Text(text)
        case let .failed(message): Text(message).foregroundStyle(.red)
        }
    }
}
