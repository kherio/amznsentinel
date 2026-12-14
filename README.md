<h1 align="center">AmznSentinel</h1>

<p align="center">
  <a href="https://github.com/kherio/amznsentinel/actions/workflows/android-ci.yml"><img src="https://github.com/kherio/amznsentinel/actions/workflows/android-ci.yml/badge.svg?branch=main" alt="Android CI"></a>
  <a href="#install"><img src="https://img.shields.io/badge/Android-10%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 10+"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-A42E2B?style=flat-square" alt="GPL-3.0"></a>
</p>

An Xposed module that hides ads and sponsored products in the Amazon Shopping app. It injects CSS rules into Amazon's pages that hide the ad markup and leave the rest of the page alone.

AmznSentinel is a fork of [AmznKiller](https://github.com/hxreborn/amznkiller) by [hxreborn](https://github.com/hxreborn).

## Changes from AmznKiller

- A failed rule update keeps the rules you already have.
- The hook never runs with an empty rule list.
- **Price chart store** setting: follow the store of the open page, or always chart one store, such as `amazon.es`.
- No chart is shown for a store a tracker does not cover, instead of the US one.
- With video autoplay disabled, scrolling or tapping elsewhere no longer lets videos play.

## Features

- **Remove ads**: hides sponsored results, ad slots and sponsored video carousels.
- **Price history**: adds Keepa and CamelCamelCamel charts to product pages, each with its own switch. Keepa covers Amazon US, UK, DE, FR, JP, CA, IT, ES, IN, MX, BR and AU. CamelCamelCamel covers the same stores except IN, MX and BR.
- **Hide Rufus AI**: removes Amazon's Rufus assistant.
- **Disable video autoplay**: videos wait for a tap.
- **Dark mode**: forces a dark theme on Amazon. Experimental, see [Force dark](#force-dark).
- **Rule updates**: ships with built-in rules and updates them from the AmznKiller list, or from a list URL you set.

> [!NOTE]
> The blocking is cosmetic. Amazon still sends its ad requests. Pair it with a DNS blocker such as AdGuard, NextDNS or Pi-hole to stop those too.

## Before and after

<div align="center">

<p>Search query: <em>"macbook air m1 16gb 512"</em></p>

<table>
  <tr>
    <th>Stock (2 real results, rest are ads)</th>
    <th>With AmznSentinel</th>
  </tr>
  <tr>
    <td><img src="https://github.com/user-attachments/assets/4c2fb092-0e63-4a34-b9ba-afe1a4028b09" width="280" alt="Stock Amazon app" /></td>
    <td><img src="https://github.com/user-attachments/assets/135e1fec-b0e9-4dc1-9d58-49fabd825262" width="280" alt="Amazon app with AmznSentinel" /></td>
  </tr>
</table>

<br>

<table>
  <tr>
    <th></th>
    <th>Stock</th>
    <th>With AmznSentinel</th>
  </tr>
  <tr>
    <td>Price charts</td>
    <td><img src="assets/screenshots/charts-stock.webp" width="280" alt="Echo Dot page without price charts"></td>
    <td><img src="assets/screenshots/charts.webp" width="280" alt="Echo Dot page with Keepa and CamelCamelCamel charts"></td>
  </tr>
  <tr>
    <td>Dark mode</td>
    <td><img src="assets/screenshots/dark-stock.webp" width="280" alt="Product page in Amazon's own theme"></td>
    <td><img src="assets/screenshots/dark.webp" width="280" alt="Product page with dark mode on"></td>
  </tr>
</table>

</div>

<br>

## Install

Needs Android 10 or newer, root and an Xposed framework with libxposed API 101 or newer (LSPosed or Vector).

There are no releases yet. Download the `amznkiller-debug-apk` artifact from the latest [Android CI run](https://github.com/kherio/amznsentinel/actions/workflows/android-ci.yml).

> [!IMPORTANT]
> AmznSentinel keeps the AmznKiller package name but is signed with a different key, so uninstall AmznKiller first. Each CI run signs the debug APK with a new key, so uninstall the previous build before installing another one.

> [!WARNING]
> The in-app updater still checks AmznKiller releases. Do not install updates from the app.

Then:

1. Enable AmznSentinel in your Xposed manager. The scope is fixed to Amazon Shopping (`com.amazon.mShop.android.shopping`), Amazon India (`in.amazon.mShop.android.shopping`) and Amazon Business (`com.amazon.mShop.android.business.shopping`).
2. Force stop Amazon Shopping and open it again.
3. Open AmznSentinel. The dashboard says Ads are blocked once the module is active.

Settings apply while Amazon is running, on the next page load: Remove ads, rule updates, Keepa, CamelCamelCamel, video autoplay and WebView debugging. Hide Rufus AI and Dark mode need a force stop of Amazon Shopping.

AmznSentinel targets libxposed API 102, so on a framework with hot reload a new version takes effect without restarting Amazon.

## Force dark

Amazon opts out of Android force dark with `forceDarkAllowed=false` in its theme. AmznSentinel turns force dark back on for native views and WebViews and adds CSS fixes for the parts it gets wrong.

It needs Android 15 (API 35) or newer. On Android 10 to 14 Amazon's opt-out wins. Some ROMs that aren't Pixel builds don't support it.

Pick Off, System or On under Amazon appearance on the dashboard, then force stop Amazon Shopping.

## Troubleshooting

1. If the dashboard says AmznSentinel isn't active, enable the module in your Xposed manager.
2. Force stop Amazon Shopping and open it again.
3. Pull down on the dashboard to update the rules. If the update fails, reset Rule source in Settings to the default.
4. If a page looks broken, turn off Remove ads to check whether the rules cause it.
5. [Open an issue](https://github.com/kherio/amznsentinel/issues/new/choose) and paste the versions from About > Diagnostics.

## Build

```bash
git clone https://github.com/kherio/amznsentinel.git
cd amznsentinel
./gradlew :app:assembleDebug
```

Requires JDK 21 and the Android SDK. Configure `local.properties`:

```properties
sdk.dir=/path/to/android/sdk

# Optional: release signing
RELEASE_STORE_FILE=<path/to/keystore.jks>
RELEASE_STORE_PASSWORD=<store_password>
RELEASE_KEY_ALIAS=<key_alias>
RELEASE_KEY_PASSWORD=<key_password>
```

See [CONTRIBUTING.md](.github/CONTRIBUTING.md) before opening a pull request.

## License

[![GPL-3.0](https://img.shields.io/badge/LICENSE-GPL--3.0-%23A42E2B?style=for-the-badge&logo=gnu&logoColor=white&logoPosition=right)](LICENSE)
