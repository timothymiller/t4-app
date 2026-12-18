import Foundation

/// Typed wrappers for the procedures in packages/api/src/router.ts.
/// Keep these in sync when routes change; procedure paths are `router.procedure`.
struct API: Sendable {
    let client: TRPCClient

    func helloWorld(_ name: String) async throws -> String {
        try await client.query("hello.world", input: name)
    }

    func secretMessage() async throws -> String {
        try await client.query("auth.secretMessage")
    }

    func session() async throws -> SessionUser? {
        try await client.query("auth.getSession")
    }

    func cars() async throws -> [Car] {
        try await client.query("car.all")
    }
}
