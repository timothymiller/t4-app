package com.t4.app.data

import kotlinx.serialization.Serializable

/** Mirrors `CarTable` in packages/api/src/db/schema.ts. */
@Serializable
data class Car(
    val id: String,
    val make: String,
    val model: String,
    val year: Int,
    val color: String,
    val price: Double,
    val mileage: Int,
    val fuelType: String,
    val transmission: String,
)

/** Mirrors `ctx.user` returned by `auth.getSession`. */
@Serializable
data class SessionUser(val id: String)
