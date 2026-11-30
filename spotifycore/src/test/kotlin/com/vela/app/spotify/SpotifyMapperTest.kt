/*
 * NomaTune (2026)
 * © Shahdullah — github.com/shahdullah
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 *
 * Based on ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.vela.app.spotify

import com.vela.app.spotify.models.SpotifyImage
import com.vela.app.spotify.models.SpotifyPlaylist
import com.vela.app.spotify.models.SpotifySimpleAlbum
import com.vela.app.spotify.models.SpotifySimpleArtist
import com.vela.app.spotify.models.SpotifyTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpotifyMapperTest {

    private fun track(
        name: String,
        artist: String = "Ed Sheeran",
        durationMs: Int = 233_000,
    ) = SpotifyTrack(
        id = "test-id",
        name = name,
        artists = listOf(SpotifySimpleArtist(name = artist)),
        album = SpotifySimpleAlbum(name = "Test Album"),
        durationMs = durationMs,
    )

    @Test
    fun buildSearchQueryUsesArtistAndTitle() {
        assertEquals("Ed Sheeran Shape of You", SpotifyMapper.buildSearchQuery(track("Shape of You")))
    }

    @Test
    fun buildSearchQueryFallsBackToTitleWithoutArtist() {
        val noArtist = SpotifyTrack(name = "Shape of You")
        assertEquals("Shape of You", SpotifyMapper.buildSearchQuery(noArtist))
    }

    @Test
    fun precomputeNormalizesTitleAndArtist() {
        val precomputed = SpotifyMapper.precompute(
            title = "Shape of You (feat. Stormzy)",
            artist = "Ed Sheeran",
            durationMs = 233_000,
        )
        assertEquals("shape of you", precomputed.normalizedTitle)
        assertEquals("ed sheeran", precomputed.normalizedArtist)
    }

    @Test
    fun precomputeStripsRemasterRemixAndBrackets() {
        assertEquals("song", SpotifyMapper.precompute("Song [Remastered]", "A", 1).normalizedTitle)
        assertEquals("track", SpotifyMapper.precompute("Track (2011 Remaster)", "A", 1).normalizedTitle)
        assertEquals("nightlife", SpotifyMapper.precompute("Nightlife (Remix)", "A", 1).normalizedTitle)
        assertEquals("lose yourself", SpotifyMapper.precompute("Lose Yourself!", "A", 1).normalizedTitle)
    }

    @Test
    fun precomputeHandlesSingleCharacterStrings() {
        val precomputed = SpotifyMapper.precompute("A", "B", 1)
        assertTrue(precomputed.titleBigrams.isEmpty())
        assertTrue(precomputed.artistBigrams.isEmpty())
    }

    @Test
    fun identicalMetadataScoresPerfectly() {
        val precomputed = SpotifyMapper.precompute("Shape of You", "Ed Sheeran", 233_000)
        val score = SpotifyMapper.matchScorePrecomputed(
            precomputed = precomputed,
            candidateTitle = "Shape of You",
            candidateArtist = "Ed Sheeran",
            candidateDurationSec = 233,
        )
        assertEquals(1.0, score, 1e-9)
    }

    @Test
    fun missingDurationContributesHalfCredit() {
        val precomputed = SpotifyMapper.precompute("Shape of You", "Ed Sheeran", 233_000)
        val withDuration = SpotifyMapper.matchScorePrecomputed(
            precomputed = precomputed,
            candidateTitle = "Shape of You",
            candidateArtist = "Ed Sheeran",
            candidateDurationSec = 233,
        )
        val withoutDuration = SpotifyMapper.matchScorePrecomputed(
            precomputed = precomputed,
            candidateTitle = "Shape of You",
            candidateArtist = "Ed Sheeran",
            candidateDurationSec = null,
        )
        // null duration scores 0.5 on the duration axis (weight 0.20)
        assertEquals(withDuration - 0.10, withoutDuration, 1e-9)
    }

    @Test
    fun durationToleranceFadesGradually() {
        val precomputed = SpotifyMapper.precompute("T", "A", 200_000)
        fun score(sec: Int) = SpotifyMapper.matchScorePrecomputed(precomputed, "T", "A", sec)

        val twoSec = score(202)
        val sixSec = score(206)
        val twelveSec = score(212)
        val fortySec = score(240)

        assertTrue(twoSec > sixSec)
        assertTrue(sixSec > twelveSec)
        assertTrue(twelveSec > fortySec)
    }

    @Test
    fun unrelatedCandidateScoresLow() {
        val precomputed = SpotifyMapper.precompute("Shape of You", "Ed Sheeran", 233_000)
        val score = SpotifyMapper.matchScorePrecomputed(
            precomputed = precomputed,
            candidateTitle = "Bohemian Rhapsody",
            candidateArtist = "Queen",
            candidateDurationSec = 355,
        )
        assertTrue("expected low score, was $score", score < SpotifyMapper.earlyExitThreshold())
    }

    @Test
    fun normalizationMakesCaseAndPunctuationIrrelevant() {
        val precomputed = SpotifyMapper.precompute("Shape of You", "Ed Sheeran", 200_000)
        val score = SpotifyMapper.matchScorePrecomputed(
            precomputed = precomputed,
            candidateTitle = "shape of you",
            candidateArtist = "ED SHEERAN",
            candidateDurationSec = 200,
        )
        assertEquals(1.0, score, 1e-9)
    }

    @Test
    fun trackThumbnailPrefersMediumResolution() {
        val spotifyTrack = track("Song").copy(
            album = SpotifySimpleAlbum(
                name = "Album",
                images =
                    listOf(
                        SpotifyImage(url = "large", width = 640),
                        SpotifyImage(url = "medium", width = 300),
                        SpotifyImage(url = "tiny", width = 64),
                    ),
            ),
        )
        assertEquals("medium", SpotifyMapper.getTrackThumbnail(spotifyTrack))
    }

    @Test
    fun trackThumbnailFallsBackToFirstImage() {
        val spotifyTrack = track("Song").copy(
            album = SpotifySimpleAlbum(
                name = "Album",
                images = listOf(SpotifyImage(url = "only", width = 640)),
            ),
        )
        assertEquals("only", SpotifyMapper.getTrackThumbnail(spotifyTrack))
    }

    @Test
    fun playlistThumbnailPrefersMediumResolution() {
        val playlist =
            SpotifyPlaylist(
                id = "p1",
                name = "Mix",
                images =
                    listOf(
                        SpotifyImage(url = "large", width = 640),
                        SpotifyImage(url = "medium", width = 320),
                    ),
            )
        assertEquals("medium", SpotifyMapper.getPlaylistThumbnail(playlist))
    }
}
