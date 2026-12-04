package com.vela.app.ui.screens

import java.time.LocalDate

/**
 * The three lines at the top of Home: eyebrow, headline and subline.
 *
 * One set per day (day-of-year rotation) so the header feels fresh without
 * changing on every launch or recomposition. Keep the tone warm, short and
 * about the music — never a hard sell, never longer than the original trio.
 */
data class HomeTagline(
  val eyebrow: String,
  val headline: String,
  val subline: String
)

private val homeTaglines =
  listOf(
    HomeTagline(
      eyebrow = "MADE FOR YOUR MOMENT",
      headline = "Find your next favorite.",
      subline = "A fresh mix of music, picked for you."
    ),
    HomeTagline(
      eyebrow = "TUNED TO YOU",
      headline = "Your day has a soundtrack.",
      subline = "Songs that fit the moment you're in."
    ),
    HomeTagline(
      eyebrow = "PRESS PLAY, UNWIND",
      headline = "Let the music take over.",
      subline = "Hand-picked mixes, ready when you are."
    ),
    HomeTagline(
      eyebrow = "MADE FOR THE MOMENT",
      headline = "Discover something new today.",
      subline = "Fresh tracks and timeless favorites, side by side."
    ),
    HomeTagline(
      eyebrow = "YOUR SOUND, YOUR WAY",
      headline = "Dive back into the music you love.",
      subline = "Quick picks, deep cuts, and everything between."
    ),
    HomeTagline(
      eyebrow = "FEEL EVERY BEAT",
      headline = "Music that moves with you.",
      subline = "From morning focus to late-night wind-down."
    ),
    HomeTagline(
      eyebrow = "TURN IT UP",
      headline = "Today's mix is waiting.",
      subline = "New releases and forgotten favorites, picked for you."
    ),
    HomeTagline(
      eyebrow = "STAY IN THE GROOVE",
      headline = "Keep the good songs coming.",
      subline = "A fresh rotation of tracks you'll love."
    )
  )

/** The tagline set for today. Stable within a day, changes daily. */
fun todaysHomeTagline(): HomeTagline =
  homeTaglines[LocalDate.now().dayOfYear % homeTaglines.size]
