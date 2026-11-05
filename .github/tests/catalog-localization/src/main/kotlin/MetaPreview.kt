package com.nuvio.app.features.home

data class MetaPreview(
    val id: String, val type: String = "movie", val name: String = "Original",
    val description: String? = null, val poster: String? = "addon-poster",
    val rawPosterUrl: String? = null, val banner: String? = null, val imdbRating: String? = null,
)
