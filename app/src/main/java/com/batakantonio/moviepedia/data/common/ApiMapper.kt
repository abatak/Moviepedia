package com.batakantonio.moviepedia.data.common

import com.batakantonio.moviepedia.data.domain.Movie


/**
 * Interface for mapping raw API Data Transfer Objects (DTOs) into clean
 * Domain models. This ensures the app's business logic is decoupled from
 * the network data structure. Handles null-safety, formatting, and data filtering
 */
interface ApiMapper<Domain, Entity> {
    fun mapToDomain(apiDto: Entity): Domain

}