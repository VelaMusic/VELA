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

### GitHub Actions APKs

Every code push to `main` also builds universal GMS release and debug APKs. Open
[Actions → Android CI](https://github.com/VelaMusic/VELA/actions/workflows/build.yml),
select the latest successful run, and download the `Vela-Universal-GMS-APKs`
artifact.

- **Debug APK:** signed with the runner's temporary Android debug key and uses
  package ID `com.vela.app.debug`. Use it for installation and testing; it can
  be installed alongside the production app.
- **Release APK:** uses the configured release keystore when CI signing secrets
  are available. Without those secrets, the release output is unsigned and
  cannot be installed directly.

The CI debug key is not a production signing key. A debug APK from a later
workflow run may not be accepted as an update to an earlier debug installation.

## Firebase

The Android app uses the VELA Firebase project configuration in
`app/google-services.json`. Do not replace it with another project's file.

## License

GPL-3.0. See [LICENSE](LICENSE) and [UPSTREAM_ATTRIBUTION.md](UPSTREAM_ATTRIBUTION.md).
