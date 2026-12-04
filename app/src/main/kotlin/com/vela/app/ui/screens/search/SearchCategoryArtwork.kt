package com.vela.app.ui.screens.search

import com.music.innertube.pages.MoodAndGenres

/**
 * Photo backgrounds for the Search category cards.
 *
 * The mood/genre data source ([MoodAndGenres.Item]) carries no artwork — only
 * a title, a stripe color and an endpoint — so each genre title maps here to
 * a public Unsplash stock photo (images.unsplash.com), the same kind of
 * source the reference cards use. Every URL was verified to return HTTP 200
 * and its content checked against its genre before being listed; a category
 * with no mapping keeps the server-provided solid stripe color as its
 * background (the color also shows while the photo loads, and on error).
 *
 * Photos are loaded with Coil (see [BrowseCategoryCard]) and never bundled.
 */
private const val UNSPLASH_URL = "https://images.unsplash.com/%s?w=450&auto=format&fit=crop&q=80"

/** Normalized genre title (lowercase, no spaces/hyphens) to Unsplash photo id. */
private val CATEGORY_PHOTOS: Map<String, String> = mapOf(
    // The three the user called out.
    "chill" to "photo-1470019693664-1d202d2c0907", // calm piano keys, black and white
    "commute" to "photo-1483412033650-1015ddeb83d1", // vinyl records and headphones
    "energize" to "photo-1459749411175-04bf5292ceea", // concert crowd under yellow lights
    // Common genres.
    "pop" to "photo-1501386761578-eac5c94b800a", // concert crowd cheering
    "hits" to "photo-1501386761578-eac5c94b800a", // concert crowd cheering
    "rock" to "photo-1519508234439-4f23643125c1", // row of electric guitars
    "hiphop" to "photo-1493225457124-a3eb161ffa5f", // singer on stage in smoke and red light
    "dance" to "photo-1470225620780-dba8ba36b745", // DJ decks in purple light
    "electronic" to "photo-1516450360452-9312f5e86fc7", // concert stage in purple and pink
    "randb" to "photo-1511671782779-c97d3d27a1d4", // vintage microphone in red light
    "latin" to "photo-1493676304819-0d7a8d026dcf", // festival stage under colorful flags
    "indie" to "photo-1508700115892-45ecd05ae2ad", // neon "you are what you listen to" sign
    "alternative" to "photo-1514320291840-2e0a9bf2a9ae", // band rehearsal room with drums
    "classical" to "photo-1465847899084-d164df4dedc6", // orchestra violins
    "jazz" to "photo-1415201364774-f6f0bb35f28f", // saxophone close-up in warm light
    "acoustic" to "photo-1510915361894-db8b60106cb1", // acoustic guitar close-up
    "country" to "photo-1510915361894-db8b60106cb1", // acoustic guitar close-up
    "folk" to "photo-1510915361894-db8b60106cb1", // acoustic guitar close-up
    "focus" to "photo-1507838153414-b4b713384a76", // sheet music close-up
    "workout" to "photo-1524368535928-5b5e00ddc76b", // concert crowd in orange glow
    "party" to "photo-1522158637959-30385a09e0da", // concert crowd under white spotlights
    "live" to "photo-1526478806334-5fd488fcaabc", // band playing on a dark stage
    "piano" to "photo-1520523839897-bd0b52f945a0", // piano keys close-up
    "vocal" to "photo-1516280440614-37939bbacd81", // microphone in dark teal light
    "instrumental" to "photo-1519683109079-d5f539e1542f", // orchestra in a concert hall
    "sleep" to "photo-1470019693664-1d202d2c0907", // calm piano keys, black and white
    "relax" to "photo-1470019693664-1d202d2c0907", // calm piano keys, black and white
)

/**
 * Full-bleed photo URL for a Search category title, or null when the title
 * has no mapped photo — the caller must fall back to the solid stripe color.
 */
fun searchCategoryPhotoUrl(title: String): String? {
    val key = title.lowercase().replace(" ", "").replace("-", "")
    return CATEGORY_PHOTOS[key]?.let { UNSPLASH_URL.format(it) }
}
