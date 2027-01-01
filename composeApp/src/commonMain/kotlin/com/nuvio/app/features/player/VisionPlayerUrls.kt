package com.nuvio.app.features.player

import io.ktor.http.encodeURLParameter

/**
 * Moon Player takes everything after `url=` as the address, so unlike the other players the source
 * must not be percent-encoded. This is the link Stremio sends it on visionOS. It has no title,
 * subtitle or resume parameter.
 */
internal fun buildMoonPlayerUrl(request: ExternalPlayerPlaybackRequest): String =
    "moonplayer://open?url=${request.sourceUrl}"

/** CineUltra accepts one subtitle and a title, but no resume position. */
internal fun buildCineUltraUrl(request: ExternalPlayerPlaybackRequest): String = buildString {
    append("cineultra://playback?url=")
    append(request.sourceUrl.encodeURLParameter())
    request.subtitles?.firstOrNull()?.let { subtitle ->
        append("&sub=")
        append(subtitle.url.encodeURLParameter())
    }
    append("&title=")
    append(request.buildPlayerTitle(includeEpisodeTitle = true).encodeURLParameter())
}
