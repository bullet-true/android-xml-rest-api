package com.example.restapiapp.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RandomUserModel(
    @Json(name = "results") val results: List<Result>,
    @Json(name = "info") val info: Info
)

@JsonClass(generateAdapter = true)
data class Result(
    @Json(name = "name") val name: Name,
    @Json(name = "location") val location: Location,
    @Json(name = "email") val email: String,
    @Json(name = "picture") val picture: Picture
)

@JsonClass(generateAdapter = true)
data class Name(
    @Json(name = "title") val title: String,
    @Json(name = "first") val first: String,
    @Json(name = "last") val last: String
)

@JsonClass(generateAdapter = true)
data class Location(
    @Json(name = "city") val city: String,
    @Json(name = "state") val state: String,
    @Json(name = "country") val country: String
)

@JsonClass(generateAdapter = true)
data class Picture(
    @Json(name = "large") val large: String,
    @Json(name = "medium") val medium: String,
    @Json(name = "thumbnail") val thumbnail: String
)

@JsonClass(generateAdapter = true)
data class Info(
    @Json(name = "seed") val seed: String,
    @Json(name = "results") val results: Int,
    @Json(name = "page") val page: Int,
    @Json(name = "version") val version: String
)