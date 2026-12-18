import Foundation
import Testing
@testable import T4App

@Suite struct TRPCClientTests {
    let client = TRPCClient(baseURL: URL(string: "http://localhost:8787")!, accessToken: { "abc" })

    @Test func decodesSuccessEnvelope() throws {
        let data = Data(#"{"result":{"data":{"json":"Hello world!"}}}"#.utf8)
        let value: String = try TRPCClient.decode(data, status: 200)
        #expect(value == "Hello world!")
    }

    @Test func decodesCars() throws {
        let data = Data(#"""
        {"result":{"data":{"json":[{"id":"1","make":"Toyota","model":"Camry","year":2018,"color":"Silver","price":20000,"mileage":35000,"fuelType":"Gasoline","transmission":"Automatic"}]}}}
        """#.utf8)
        let cars: [Car] = try TRPCClient.decode(data, status: 200)
        #expect(cars.map(\.model) == ["Camry"])
    }

    @Test func nullOutputDecodesAsNil() throws {
        let data = Data(#"{"result":{"data":{"json":null}}}"#.utf8)
        let user: SessionUser? = try TRPCClient.decode(data, status: 200)
        #expect(user == nil)
    }

    @Test func voidOutput() throws {
        let data = Data(#"{"result":{"data":{"json":null,"meta":{"values":["undefined"]}}}}"#.utf8)
        let _: TRPCVoid = try TRPCClient.decode(data, status: 200)
    }

    @Test func decodesErrorEnvelope() {
        let data = Data(#"{"error":{"json":{"message":"Not authenticated","code":-32001,"data":{"code":"UNAUTHORIZED","httpStatus":401}}}}"#.utf8)
        #expect(throws: TRPCError(message: "Not authenticated", code: "UNAUTHORIZED", httpStatus: 401)) {
            let _: String = try TRPCClient.decode(data, status: 401)
        }
    }

    @Test func nonJSONErrorBecomesHTTPError() {
        #expect(throws: TRPCError(message: "Request failed (HTTP 502)", code: "HTTP_ERROR", httpStatus: 502)) {
            let _: String = try TRPCClient.decode(Data("Bad Gateway".utf8), status: 502)
        }
    }

    @Test func encodesQueryInputAndBearerToken() async throws {
        let request = try await client.makeRequest(path: "hello.world", method: "GET", query: #"{"json":"a&b=c"}"#)
        #expect(request.url?.absoluteString
            == "http://localhost:8787/trpc/hello.world?input=%7B%22json%22:%22a%26b%3Dc%22%7D")
        #expect(request.value(forHTTPHeaderField: "Authorization") == "Bearer abc")
    }
}
