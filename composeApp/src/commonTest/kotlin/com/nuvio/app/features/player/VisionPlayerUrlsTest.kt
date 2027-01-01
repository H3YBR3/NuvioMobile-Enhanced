package com.nuvio.app.features.player

import io.ktor.http.Url
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class VisionPlayerUrlsTest {
    private val request = ExternalPlayerPlaybackRequest(
        sourceUrl = "https://example.com/video.mkv?token=a+b&name=Episode%205",
        title = "Series & Friends", season = 2, episode = 5, episodeTitle = "Here + There",
        subtitles = listOf(
            SubtitleInput("https://example.com/english.srt?key=a+b&lang=en", "English", "en"),
            SubtitleInput("https://example.com/arabic.srt", "Arabic", "ar"),
        ),
    )

    @Test
    fun moonPlayerReceivesTheSourceUnencoded() {
        assertEquals("moonplayer://open?url=${request.sourceUrl}", buildMoonPlayerUrl(request))
    }

    @Test
    fun cineUltraReceivesEncodedSourceTitleAndFirstSubtitle() {
        val link = buildCineUltraUrl(request)
        val url = Url(link)
        assertEquals("cineultra", url.protocol.name)
        assertEquals("playback", url.host)
        assertEquals(request.sourceUrl, url.parameters["url"])
        assertEquals("Series & Friends - S02E05 - Here + There", url.parameters["title"])
        assertEquals(listOf(request.subtitles!!.first().url), url.parameters.getAll("sub"))
    }

    @Test
    fun cineUltraOmitsTheSubtitleWhenThereIsNone() {
        assertFalse("sub=" in buildCineUltraUrl(request.copy(subtitles = null)))
    }
}
