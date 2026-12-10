# RezZ-C preview key

`rezzc-preview.jks` is a **debug** keystore generated for this fork
(alias `androiddebugkey`, store and key password `android`, RSA 2048, 10000 days).

`native/androidApp/build.gradle.kts` uses it for the `debug` signing config, which every
preview build (`previewBenchmark` included) is signed with. That keeps the signing identity
stable across CI runs, so a new APK installs over the previous one and keeps its data.

It is deliberately public, like the AOSP debug key. It is **not** a release/store key and
must never be used to sign a published release.
