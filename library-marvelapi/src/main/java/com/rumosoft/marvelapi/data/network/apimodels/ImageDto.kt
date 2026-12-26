package com.rumosoft.marvelapi.data.network.apimodels

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

private const val PLACEHOLDER_MARKER = "image_not_available"
private const val HTTP = "http://"
private const val HTTPS = "https://"

@Keep
@Serializable
data class ImageDto(
    val path: String? = null,
    val extension: String? = null,
)

/** Returns the image URL, or null when it is incomplete or is Marvel's "no image" placeholder. */
fun ImageDto.toThumbnailUrl(): String? {
    if (path.isNullOrBlank() || extension.isNullOrBlank()) return null
    if (PLACEHOLDER_MARKER in path) return null
    val securePath = if (path.startsWith(HTTP)) HTTPS + path.removePrefix(HTTP) else path
    return "$securePath.$extension"
}
