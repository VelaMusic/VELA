<div align="center">

<img src="assets/l1-mascot.gif" width="120" alt="Vela logo" />

### Your music. In perfect sync.

A free, open-source Android music app — YouTube Music playback, Spotify for your library and recommendations, synced lyrics, offline listening and Listen Together.

[![Website](https://img.shields.io/badge/website-velamusic.in-ff9a10?style=for-the-badge&labelColor=0B0B0C)](https://velamusic.in)
[![Version](https://img.shields.io/badge/version-v2.0.0-ff9a10?style=for-the-badge&labelColor=0B0B0C)](https://velamusic.in/changelog)
[![License](https://img.shields.io/badge/license-GPL--3.0-ff9a10?style=for-the-badge&labelColor=0B0B0C)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B-ff9a10?style=for-the-badge&labelColor=0B0B0C)](https://velamusic.in/download)

[**How it works**](#how-it-works) · [**Download**](#download) · [**Screenshots**](#screenshots) · [**Features**](#features) · [**Support**](#support) · [**Contribute**](#contribute) · [**Credits**](#credits) · [**Legal**](#disclaimer-and-legal) · [**Building**](#building)

<br />

<img src="docs/assets/img/readme/vela-hero.jpg" width="800" alt="Vela — your music, in perfect sync. Home, player and artist screens." />

</div>

> [!IMPORTANT]
> Vela is an independent project. It is not affiliated with, endorsed by or connected to Spotify, YouTube or Google.

---

## How it works

Vela is a YouTube Music client first. Every song plays from YouTube Music, signed in or not. Connect Spotify and Vela brings your Spotify world with it: your saved songs, artists and playlists, and Spotify's recommendations and mixes. When you play a Spotify track, Vela finds the same song on YouTube Music and plays that.

| | YouTube Music | Spotify |
| --- | --- | --- |
| Playback and streams | ✅ Every song | — Matched to YouTube Music |
| Search | ✅ | ✅ |
| Library and playlists | ✅ | ✅ |
| Recommendations and mixes | ✅ | ✅ |
| Account needed | Optional | Optional, for your library |

The music on your phone plays too.

---

## Download

<div align="center">

### [Download Vela v2.0.0 — velamusic.in](https://velamusic.in/download)

Free, no ads, no subscription. Android 8.0 or newer.

</div>

<details>
<summary>Which file to pick, and how to install</summary>

There is one file: the universal APK (`Vela-v2.0.0-universal-release.apk`, 73.6 MB). It installs on every Android 8.0+ phone.

**From velamusic.in.** Download the APK on your phone, open it and approve the install. If Android asks, allow the app you downloaded it with to install unknown apps — that is normal for apps installed outside the Play Store.

Vela also checks for new releases itself and will offer the update when one is published. The official APK is only ever distributed from [velamusic.in](https://velamusic.in) and GitHub releases — do not install Vela from anywhere else.

</details>

<details>
<summary>Check a download</summary>

Every release APK is signed with the same key, with this certificate SHA-256 digest:

```
4EF2260C728C21F3F93322A7FE382E0050DE072D3955062167CA130F83F5C4B4
```

The v2.0.0 APK itself has this SHA-256:

```
70b53bde1032060764a7ee78411cbf6ac98bd50ae437508ed9dea68f31114195
```

To compare the signature, run `apksigner verify --print-certs Vela-v2.0.0-universal-release.apk` from the Android SDK build tools, or check the APK in an app such as [AppVerifier](https://github.com/soupslurpr/AppVerifier).

</details>

---

## Screenshots

<div align="center">

<table>
  <tr>
    <td><img src="docs/assets/img/readme/vela-home.jpg" width="270" alt="Home: moods, your playlists and new releases" /></td>
    <td><img src="docs/assets/img/readme/vela-player.jpg" width="270" alt="Player: Cinematic style, the artwork filling the screen" /></td>
  </tr>
  <tr>
    <td><img src="docs/assets/img/readme/vela-lyrics.jpg" width="270" alt="Lyrics: synced, word by word, with translations" /></td>
    <td><img src="docs/assets/img/readme/vela-search.jpg" width="270" alt="Search: moods and genres to browse" /></td>
  </tr>
</table>

</div>

---

## Features

### Home
- **Your Spotify feed.** Made For You, your playlists, your top artists and your liked songs, when you log in with Spotify — Spotify is the recommendation source, and Vela never silently falls back to YouTube rows.
- **Daily taglines.** A fresh line every day, rotating through eight sets.
- **Swipe Flow.** A full-screen, swipeable discovery feed — the fifth tab in the bottom bar.
- **Search with photo cards.** Browse moods and genres with real artwork behind each card.

### Library and search
- **One library.** Your YouTube Music library, your Spotify playlists and saved music, your downloads and the files on your phone, together.
- **Bring your Spotify playlists.** Open any Spotify playlist and play it straight away, matched song by song to YouTube Music.
- **Search YouTube Music and Spotify at once**, or narrow it to a single source.

### Player
- **Eight player styles.** Cinematic (the default), Classic, Modern, Minimal, Expressive, Immersive, Immersive Extended and Material Extended — each one a full player of its own.
- **Lyrics, word by word.** Synced and translatable, in every player style, with a smooth appear animation.
- **A queue you can reorder**, with history, a sleep timer and haptics you can turn off.
- **On your lock screen and in your notifications**, with previous, play and next always at hand.

### Listen Together
- **Same song, same second.** Host a room, share the invite link or just the room code, and everyone in the room hears the same song at the same time.
- **Chat in the room** while you listen. Friends without the app land on [velamusic.in/listen](https://velamusic.in/listen) and can download it from there.
- **Your own server.** The Listen Together server address is configurable, and can be changed from the server without a new build.

### Make it yours
- **Four app icons.** Orange, purple, cream and mono mascots. Switch in Settings → Appearance — widgets and notifications follow your pick.
- **Material You.** The app follows your wallpaper colours.
- **Equalizer, Discord Rich Presence and Last.fm scrobbling.**

And more: downloads, offline mode, local files, home-screen widgets, backups, and updates from inside the app.

---

## Support

Vela is free and will always be. If something is wrong, [open an issue](https://github.com/VelaMusic/VELA/issues) — that is the fastest way to get it fixed. For anything else, write to [support@velamusic.in](mailto:support@velamusic.in). For security reports, use [security@velamusic.in](mailto:security@velamusic.in) and please do not post them publicly.

---

## Contribute

Bug reports, device testing, documentation and code are all welcome. Start with the [contribution guide](CONTRIBUTING.md); to compile Vela yourself, see [building](#building) and [SETUP.md](SETUP.md). When reporting a bug, include your Vela version, Android version, device model and the steps to reproduce it. For security issues, see [SECURITY.md](SECURITY.md).

---

## Credits

- [Epsilon Music](https://github.com/EpsilonMusicApp/EpsilonMusic) — Vela's Android implementation is rebuilt from the Epsilon Music Android codebase, under the GNU GPL-3.0. See [UPSTREAM_ATTRIBUTION.md](UPSTREAM_ATTRIBUTION.md).

## Disclaimer and legal

Vela is an independent, community-built player. It is not affiliated with, endorsed by or connected to Spotify, Google, YouTube or any of their parent companies.

- **No music is hosted.** Vela has no servers holding music. It plays the files on your phone and streams from YouTube Music, which your phone reaches directly, with your own account if you sign in.
- **Spotify is metadata only.** Vela reads your Spotify library, playlists and recommendations. It never streams audio from Spotify; every Spotify track plays from its YouTube Music match.
- **Nothing is unlocked.** Vela does not unlock anything your account does not have. Downloads stay inside Vela for offline listening.
- **No guarantees.** Services can change without notice and stop a feature from working. Vela is provided as is, without warranty, as set out in sections 15 and 16 of the license.
- **Copyleft.** Vela is free software under the [GNU General Public License v3](LICENSE). Anyone may share or sell copies, as long as they pass on the full source under the same license.

Third-party names and marks belong to their owners. For data and privacy, see [PRIVACY.md](PRIVACY.md). Vela shows no ads and has no tracking.

---

## Building

Requirements: JDK 21 and Android SDK. Android package: `com.vela.app`.

```bash
git clone https://github.com/VelaMusic/VELA.git
cd VELA
./gradlew assembleUniversalGmsRelease
```

### GitHub Actions APKs

Every code push to `main` also builds the universal GMS release APK. Open
[Actions → Android CI](https://github.com/VelaMusic/VELA/actions/workflows/build.yml),
select the latest successful run, and download the `Vela-Universal-GMS-APKs`
artifact. It contains the release APK only, signed with the release key.

The Android app uses the VELA Firebase project configuration in
`app/google-services.json`. Do not replace it with another project's file.

## License

GPL-3.0. See [LICENSE](LICENSE) and [UPSTREAM_ATTRIBUTION.md](UPSTREAM_ATTRIBUTION.md).
