<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# Pvot Toolkit

Pvot Toolkit is the open source companion for Team StormBreaker's custom kernels. It shows what your
phone and its kernel are doing, without root, and works on any phone.

<a href="https://play.google.com/store/apps/details?id=org.prauga.toolkit"><img src="https://play.google.com/intl/en_us/badges/images/generic/en_badge_web_generic.png" alt="Get it on Google Play" height="80"></a>
<a href="https://github.com/PVOT-OSS/PvotToolKit/releases"><img src="https://user-images.githubusercontent.com/69304392/148696068-0cfea65d-b18f-4685-82b5-329a330b1c0d.png" alt="Get it on GitHub" height="80"></a>
<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/PVOT-OSS/PvotToolKit"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/b1c8ac6f2ab08497189721a788a5763e28ff64cd/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="80"></a>

<p>
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="The phone at a glance" width="230">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" alt="Load on every core" width="230">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" alt="Details of the processor" width="230">
</p>

## Features

- Model, Android version and kernel, and whether it is a StormBreaker kernel
- Live charts for every CPU core, with its frequency and cluster
- Memory, battery, temperature, network, storage and deep sleep
- Details of the processor, screen, cameras, codecs, sensors and boot state
- An optional battery monitor for active and idle drain
- News and releases from Team StormBreaker

Requires Android 10 or newer.

## Privacy

What the app reads about your phone stays on it; it goes online only for the project's news and
links. A value that can't be read is not shown. See the [privacy policy](PrivacyPolicy.md).

## Build

```sh
git clone https://github.com/PVOT-OSS/PvotToolKit
cd PvotToolKit
./gradlew assembleDebug
```

You need JDK 21 and the Android SDK.

## Chat

You can chat with the community on [Discord](https://discord.gg/mkYWaJhV6U).

## Reporting bugs

Open an [issue](https://github.com/PVOT-OSS/PvotToolKit/issues) with:

- Steps to reproduce it
- What you did, and what happened
- Pvot Toolkit version
- Device / OS information

Leave out anything private.

## Contributing

Contributions welcome! Please see the [contributing guide](https://pvot-oss.github.io/contribute/guide/), and
sign off your commits (`git commit -s`).

## Contact

Pvot Toolkit is developed and maintained by [Saalim Quadri](https://github.com/danascape).

## License

Apache-2.0, see [LICENSE.md](LICENSE.md).

Google Play and the Google Play logo are trademarks of Google LLC.
