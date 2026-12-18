import Foundation

/// Mirrors `CarTable` in packages/api/src/db/schema.ts.
struct Car: Decodable, Identifiable, Hashable, Sendable {
    let id: String
    let make: String
    let model: String
    let year: Int
    let color: String
    let price: Double
    let mileage: Int
    let fuelType: String
    let transmission: String
}

/// Mirrors `ctx.user` returned by `auth.getSession`.
struct SessionUser: Decodable, Sendable {
    let id: String
}
