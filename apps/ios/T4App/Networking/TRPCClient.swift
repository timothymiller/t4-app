import Foundation

/// Error returned by a tRPC procedure, decoded from `{"error":{"json":{...}}}`.
struct TRPCError: LocalizedError, Equatable, Sendable {
    let message: String
    /// tRPC error code, e.g. `UNAUTHORIZED`, `NOT_FOUND`, `INTERNAL_SERVER_ERROR`.
    let code: String
    let httpStatus: Int

    var errorDescription: String? { message }
    var isUnauthorized: Bool { code == "UNAUTHORIZED" }
}

/// Output type for procedures that return nothing (`undefined` in TypeScript).
struct TRPCVoid: Decodable, Sendable, ExpressibleByNilLiteral {
    init() {}
    init(nilLiteral: ()) {}
    init(from decoder: Decoder) throws {}
}

/// Minimal client for the tRPC v10 HTTP wire format served by `packages/api`
/// (no batching, superjson transformer with plain JSON values).
///
/// - Query:    `GET  {base}/trpc/{path}?input={"json":<input>}`
/// - Mutation: `POST {base}/trpc/{path}` with body `{"json":<input>}`
/// - Success:  `{"result":{"data":{"json":<output>}}}`
/// - Failure:  `{"error":{"json":{"message":..., "data":{"code":..., "httpStatus":...}}}}`
final class TRPCClient: Sendable {
    typealias TokenProvider = @Sendable () async -> String?

    private let baseURL: URL
    private let session: URLSession
    private let accessToken: TokenProvider

    init(baseURL: URL, session: URLSession = .shared, accessToken: @escaping TokenProvider = { nil }) {
        self.baseURL = baseURL
        self.session = session
        self.accessToken = accessToken
    }

    func query<Output: Decodable>(_ path: String, as _: Output.Type = Output.self) async throws -> Output {
        try await send(makeRequest(path: path, method: "GET", query: nil))
    }

    func query<Input: Encodable, Output: Decodable>(
        _ path: String, input: Input, as _: Output.Type = Output.self
    ) async throws -> Output {
        let payload = try String(decoding: JSONEncoder().encode(Wrapped(json: input)), as: UTF8.self)
        return try await send(makeRequest(path: path, method: "GET", query: payload))
    }

    @discardableResult
    func mutation<Input: Encodable, Output: Decodable>(
        _ path: String, input: Input, as _: Output.Type = Output.self
    ) async throws -> Output {
        var request = try await makeRequest(path: path, method: "POST", query: nil)
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpBody = try JSONEncoder().encode(Wrapped(json: input))
        return try await send(request)
    }

    // MARK: - Internals

    /// Characters allowed unescaped inside a query *value*. `&`, `=`, `+` and `#` must be escaped
    /// or the server would split the JSON payload.
    private static let queryValueAllowed: CharacterSet = {
        var set = CharacterSet.urlQueryAllowed
        set.remove(charactersIn: "&=+?#")
        return set
    }()

    func makeRequest(path: String, method: String, query: String?) async throws -> URLRequest {
        var components = URLComponents(
            url: baseURL.appending(path: "trpc").appending(path: path),
            resolvingAgainstBaseURL: false
        )!
        if let query {
            components.percentEncodedQuery =
                "input=" + (query.addingPercentEncoding(withAllowedCharacters: Self.queryValueAllowed) ?? "")
        }
        var request = URLRequest(url: components.url!)
        request.httpMethod = method
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        if let token = await accessToken() {
            request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        }
        return request
    }

    private func send<Output: Decodable>(_ request: URLRequest) async throws -> Output {
        let (data, response) = try await session.data(for: request)
        let status = (response as? HTTPURLResponse)?.statusCode ?? 0
        return try Self.decode(data, status: status)
    }

    static func decode<Output: Decodable>(_ data: Data, status: Int) throws -> Output {
        let envelope: Envelope<Output>
        do {
            envelope = try JSONDecoder().decode(Envelope<Output>.self, from: data)
        } catch {
            if !(200..<300).contains(status) {
                throw TRPCError(message: "Request failed (HTTP \(status))", code: "HTTP_ERROR", httpStatus: status)
            }
            throw error
        }
        if let failure = envelope.error?.json {
            throw TRPCError(
                message: failure.message,
                code: failure.data?.code ?? "UNKNOWN",
                httpStatus: failure.data?.httpStatus ?? status
            )
        }
        if let value = envelope.result?.data.json { return value }
        // `null`/`undefined` output is valid for optional and void procedures.
        if let nilType = Output.self as? ExpressibleByNilLiteral.Type,
           let empty = nilType.init(nilLiteral: ()) as? Output {
            return empty
        }
        throw TRPCError(message: "Empty response", code: "PARSE_ERROR", httpStatus: status)
    }

    private struct Wrapped<Value: Encodable>: Encodable { let json: Value }

    private struct Envelope<Value: Decodable>: Decodable {
        struct Result: Decodable {
            struct DataBox: Decodable { let json: Value? }
            let data: DataBox
        }
        struct Failure: Decodable {
            struct Body: Decodable {
                struct Info: Decodable { let code: String?; let httpStatus: Int? }
                let message: String
                let data: Info?
            }
            let json: Body
        }
        let result: Result?
        let error: Failure?
    }
}
