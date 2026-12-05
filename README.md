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

<a href="https://www.buymeacoffee.com/vihaanangaria" style="text-decoration:none;">
  <img src="docs/assets/img/readme/bmac.png" alt="Buy Me A Coffee" width="180" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
</a>
<a href="https://paypal.me/VihaanAngaria007" style="text-decoration:none;">
  <img src="https://img.shields.io/badge/PayPal-00457C?style=for-the-badge&logo=paypal&logoColor=white" alt="PayPal" width="180" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
</a>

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

<div align="center">

<table>
  <tr>
    <td align="center"><img src="docs/assets/img/readme/icon-l1.png" width="110" alt="Orange mascot app icon" /><br />Orange</td>
    <td align="center"><img src="docs/assets/img/readme/icon-l2.png" width="110" alt="Purple mascot app icon" /><br />Purple</td>
    <td align="center"><img src="docs/assets/img/readme/icon-l3.png" width="110" alt="Cream mascot app icon" /><br />Cream</td>
    <td align="center"><img src="docs/assets/img/readme/icon-l4.png" width="110" alt="Mono mascot app icon" /><br />Mono</td>
  </tr>
</table>

</div>
- **Material You.** The app follows your wallpaper colours.
- **Equalizer, Discord Rich Presence and Last.fm scrobbling.**

And more: downloads, offline mode, local files, home-screen widgets, backups, and updates from inside the app.

---

## Support

Vela is free and will always be. If something is wrong, [open an issue](https://github.com/VelaMusic/VELA/issues) — that is the fastest way to get it fixed. For anything else, write to [support@velamusic.in](mailto:support@velamusic.in). For security reports, use [security@velamusic.in](mailto:security@velamusic.in) and please do not post them publicly.

---

## Support the Development

Vela is free and always will be — no ads, no subscription, nothing locked behind paying. If it makes your day better, a coffee or a PayPal tip keeps it going.

<div align="center">
  <a href="https://www.buymeacoffee.com/vihaanangaria" style="text-decoration:none;">
    <img src="docs/assets/img/readme/bmac.png" alt="Buy Me A Coffee" width="180" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
  </a>
  <a href="https://paypal.me/VihaanAngaria007" style="text-decoration:none;">
    <img src="https://img.shields.io/badge/PayPal-00457C?style=for-the-badge&logo=paypal&logoColor=white" alt="PayPal" width="180" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
  </a>
</div>

---

## Contribute

Bug reports, device testing, documentation and code are all welcome. Start with the [contribution guide](CONTRIBUTING.md); to compile Vela yourself, see [building](#building) and [SETUP.md](SETUP.md). When reporting a bug, include your Vela version, Android version, device model and the steps to reproduce it. For security issues, see [SECURITY.md](SECURITY.md).

---

## Special Thanks

Vela Music stands on the shoulders of several excellent open-source projects. Sincere thanks to:

| Project                                                                                                                   | Description                                         |
| :------------------------------------------------------------------------------------------------------------------------ | :-------------------------------------------------- |
| **[Metrolist](https://github.com/MetrolistGroup/Metrolist)**                                                                | Foundational inspiration and architecture reference |
| **[Vivi Music](https://github.com/vivizzz007/vivi-music)**                                                                | Spotify authentication architecture, nuance recovery mechanism, and token implementation |
| **[ArchiveTune](https://github.com/koiverse/ArchiveTune)**                                                                | Material You UI inspiration                         |
| **[Better Lyrics](https://better-lyrics.boidu.dev/)**                                                                     | Lyrics enhancement and synchronization              |
| **[SimpMusic](https://github.com/maxrave-dev/SimpMusic)**                                                                 | Lyrics implementation reference                     |
| **[Music Recognizer](https://github.com/aleksey-saenko/MusicRecognizer)**                                                 | Audio recognition (Vela Find)                       |
| **[BravePipe](https://github.com/bravepipeproject/BravePipe)**                                                            | Decryption handling and backup playback engine      |

---



## Legal Disclaimer & Terms of Use

### 1. 100% Free, Open-Source & Strictly Non-Commercial

Vela Music is a fully open-source project (FOSS) created purely for educational purposes and personal use. We do not sell this application, nor do we monetize it in any way. There are no advertisements, no premium features, no subscriptions, and no hidden fees within the app. This project has absolutely no commercial value or financial intent.

### 2. A Custom Browser with Content Filtering

Vela Music acts strictly as a specialized, third-party web browser and client. It simply parses the publicly available website content and APIs of YouTube and YouTube Music, rendering them in a custom user interface. The ad-free experience it provides is fundamentally no different from using a standard web browser (like Chrome, Firefox, or Brave) equipped with a common ad-blocking extension (such as uBlock Origin).

### 3. Support Content Creators

We deeply respect the hard work of artists, musicians, and content creators. We strongly encourage all users to subscribe to [YouTube Premium](https://www.youtube.com/premium). Purchasing a Premium subscription is the best way to financially support the creators you listen to and ensure the continued growth of the platform. Vela Music is built as a proof-of-concept for developers and enthusiasts, not to harm creators' revenues.

### 4. No Hosting of Copyrighted Material

We do not host, upload, distribute, or store any audio, video, or copyrighted media files on our own servers. All content accessed through this application is stored entirely on Google's/YouTube's servers and remains the property of their respective copyright owners. The app merely acts as a conduit to stream publicly accessible links.

### 5. User Responsibility & Legal Contact

The software is provided "AS IS", without warranty of any kind. The developers of Vela Music do not encourage or condone piracy. Users are solely responsible for ensuring their usage of this app complies with their local copyright laws and the Terms of Service of the platforms they access.

Because we do not host any media files, we cannot process DMCA takedown requests for audio or video content. However, if you represent a copyright holder or have legal concerns regarding the open-source code itself, please contact us via email at: [support@velamusic.in](mailto:support@velamusic.in)

---

<div align="center">
  <p>Licensed under <a href="LICENSE">GPL-3.0</a></p>
</div>
