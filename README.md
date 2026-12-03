<div align="center">
  <img src="assets/ic_launcher-playstore.png" width="120" alt="VELA logo"/>
  <h1>VELA</h1>
  <p><b>A modern Android music player.</b></p>
  <p>YouTube Music discovery and playback, offline downloads, synchronized lyrics, local media, playlists, music recognition and more.</p>
  <p>Android package: <code>com.vela.app</code></p>
  <a href="https://github.com/VelaMusic/VELA/releases/latest">Latest releases</a>
  ·
  <a href="https://github.com/VelaMusic/VELA/issues">Report an issue</a>
</div>

---

## Building

Requirements: JDK 21 and Android SDK.

```bash
git clone https://github.com/VelaMusic/VELA.git
cd VELA
./gradlew assembleUniversalGmsRelease
```

## Firebase

The Android app uses the VELA Firebase project configuration in
`app/google-services.json`. Do not replace it with another project's file.

## License

GPL-3.0. See [LICENSE](LICENSE) and [UPSTREAM_ATTRIBUTION.md](UPSTREAM_ATTRIBUTION.md).
