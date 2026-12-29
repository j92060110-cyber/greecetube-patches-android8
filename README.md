# YouTube ReVanced for Android 6.0-7.1
ReVanced Extended fork for YouTube 17.34.36.  
A fork of inotia00's [ReVanced Extended](https://github.com/inotia00/revanced-patches) (RVX) Patches.

## How to patch
See [[How to build]](https://github.com/kitadai31/revanced-patches-android6-7/wiki/How-to-build) page in documentations.

Other information is also available on [[documentations]](https://github.com/kitadai31/revanced-patches-android6-7/wiki) (GitHub Wiki).

## About
The last YouTube app that supports Android 6-7 is **17.34.36**. (or 17.34.35)  
However, the latest ReVanced/RVX Patches doesn't support YouTube 17.34.36.

By using this fork, you can patch YouTube 17.34.36, and you can use YouTube ReVanced on Android 6 or 7.

This fork is based on the latest RVX Patches, and I added minimal changes to support 17.34.36.

### This project is almost dead

#### Current situation

In Feb 4, 2025, Google started to show the force update screen ("Update your app" / "Switch to YouTube.com") to old clients less than 19.01.xx.  

<img src="https://github.com/user-attachments/assets/ad3d5099-9e6a-4915-aa5b-04f1ee22477e" width="200">

This screen can be removed with RVX's "Disable update screen" patch.

After that, in March 2025, Google shut down old clients completely.  
The home tab only shows "Switch to YouTube.com" screen, and all accesses from old clients are blocked with [400] error.

<img src="https://github.com/user-attachments/assets/d5b8e1c7-0825-4530-a0ba-60cc7966713a" width="200">

This usually means the complete death of YouTube 17.34.36.  
"Spoof app version" is not useful because spoofing to 19.xx will break the app.

#### However, a workaround exists!

Thankfully, the old server-side layout for 17.34.36 is still being served from YouTube's servers.  
This is our hope.  
"Fetching 17.34.36 layouts -> spoof app version to 19.01.34 -> freezing layout updates" is working as of May 13, 2025.

With our new patches `Spoof app version`, `Freeze layout updates`, and `Add missing resources`, YouTube 17.34.36 can still be available. (but half-broken)  
[See details](https://github.com/kitadai31/revanced-patches-android6-7/releases/tag/v5.4.1) 

We don't know how long this will work.  
If this no longer works, development will be discontinued and the repository will be archived.

## 📋 List of patches in this repository

### [📦 `com.google.android.youtube`](https://play.google.com/store/apps/details?id=com.google.android.youtube)
<details>

| 💊 Patch | 📜 Description | 🏹 Target Version |
|:--------:|:--------------:|:-----------------:|
| `Add missing resources` | Add missing resources to prevent crashes in 17.34.36. Currently, only a few resources are supported. Also, replace missing drawables with a transparent image to prevent crashes. | 20.26.46 ~ 19.05.36 |
| `Alternative thumbnails` | Adds options to replace video thumbnails using the DeArrow API or image captures from the video. | 17.34.36 |
| `Bypass URL redirects` | Adds an option to bypass URL redirects and open the original URL directly. | 20.26.46 ~ 19.05.36 |
| `Bypass image region restrictions` | Adds an option to use a different host for static images, so that images blocked in some countries can be received. | 20.26.46 ~ 19.05.36 |
| `Change form factor` | Adds an option to change the UI appearance to a phone, tablet, or automotive device. | 17.34.36 |
| `Change live ring click action` | Adds an option to open the channel instead of the live stream when clicking on the live ring. | 17.34.36 |
| `Change start page` | Adds an option to set which page the app opens in instead of the homepage. | 20.26.46 |
| `Classic navigation icons` | Uses the classic filled icons for the selected bottom bar tab. | 20.26.46 ~ 19.05.36 |
| `Custom Shorts action buttons` | Changes, at compile time, the icon of the action buttons of the Shorts player. | 17.34.36 |
| `Custom branding icon for YouTube` | Changes the YouTube app icon to the icon specified in patch options. | 17.34.36 |
| `Custom branding name for YouTube` | Changes the YouTube app name to the name specified in patch options. | 20.26.46 ~ 19.05.36 |
| `Custom double tap length` | Adds Double-tap to seek values that are specified in patch options. | 20.26.46 ~ 19.05.36 |
| `Custom header for YouTube` | Applies a custom header in the top left corner within the app. | 17.34.36 |
| `Description components` | Adds options to hide and disable description components. | 17.34.36 |
| `Disable Cairo icons` | Adds an option to restore classic solid vector icons and Shorts action icons on YouTube 20.26.46. | 20.26.46 |
| `Disable QUIC protocol` | Adds an option to disable CronetEngine's QUIC protocol. | 20.26.46 ~ 19.05.36 |
| `Disable forced auto audio tracks` | Adds an option to disable audio tracks from being automatically enabled. | 20.26.46 ~ 19.05.36 |
| `Disable forced auto captions` | Adds an option to disable captions from being automatically enabled. | 20.26.46 ~ 19.05.36 |
| `Disable haptic feedback` | Adds options to disable haptic feedback when swiping in the video player. | 17.34.36 |
| `Disable resuming Shorts on startup` | Adds an option to disable the Shorts player from resuming on app startup when Shorts were last being watched. | 20.26.46 ~ 19.05.36 |
| `Disable update screen` | Disable the force update screen ("Switch to YouTube.com" or "Update your app") | 20.26.46 ~ 19.05.36 |
| `Enable OPUS codec` | Adds an option to enable the OPUS audio codec if the player response includes it. | 20.26.46 ~ 19.05.36 |
| `Enable debug logging` | Adds an option to enable debug logging. | 20.26.46 ~ 19.05.36 |
| `Force hide player buttons background` | Removes, at compile time, the dark background surrounding the video player controls. | 20.26.46 ~ 19.05.36 |
| `Freeze layout updates` | Freeze the current server-side layout. Mandatory for 17.34.36. | 20.26.46 ~ 19.05.36 |
| `Fullscreen components` | Adds options to hide or change components related to fullscreen. | 20.26.46 |
| `GmsCore support` | Allows patched Google apps to run without root and under a different package name by using GmsCore instead of Google Play Services. | 20.26.46 ~ 19.05.36 |
| `Hide Shorts dimming` | Removes, at compile time, the dimming effect at the top and bottom of Shorts videos. | 20.26.46 ~ 19.05.36 |
| `Hide accessibility controls dialog` | Removes, at compile time, accessibility controls dialog 'Turn on accessibility controls for the video player?'. | 20.26.46 ~ 19.05.36 |
| `Hide action buttons` | Adds options to hide action buttons under videos. | 17.34.36 |
| `Hide ads` | Adds options to hide ads. | 20.26.46 ~ 19.05.36 |
| `Hide comments components` | Adds options to hide components related to comments. | 17.34.36 |
| `Hide feed components` | Adds options to hide components related to feeds. | 20.26.46 |
| `Hide feed flyout menu` | Adds the ability to hide feed flyout menu components using a custom filter. | 17.34.36 |
| `Hide layout components` | Adds options to hide general layout components. | 20.26.46 |
| `Hide player buttons` | Adds options to hide buttons in the video player. | 20.26.46 |
| `Hide player flyout menu` | Adds options to hide player flyout menu components. | 17.34.36 |
| `Hide shortcuts` | Remove, at compile time, the app shortcuts that appears when the app icon is long pressed. | 17.34.36 |
| `Hook YouTube Music actions` | Adds support for opening music in RVX Music using the in-app YouTube Music button. | 17.34.36 |
| `Hook download actions` | Adds support to download videos with an external downloader app using the in-app download button. | 20.26.46 ~ 19.05.36 |
| `MaterialYou` | Applies the MaterialYou theme for Android 12+ devices. | 17.34.36 |
| `Miniplayer` | Adds options to change the in-app minimized player, and if patching target 19.16+ adds options to use modern miniplayers. | 20.26.46 |
| `Navigation bar components` | Adds options to hide or change components related to the navigation bar. | 20.26.46 |
| `Open links externally` | Adds an option to always open links in your browser instead of the in-app browser. | 20.26.46 ~ 19.05.36 |
| `Overlay buttons` | Adds options to display useful overlay buttons in the video player. | 17.34.36 |
| `Player components` | Adds options to hide or change components related to the video player. | 17.34.36 |
| `Remove background playback restrictions` | Removes restrictions on background playback, including for music and kids videos. | 20.26.46 ~ 19.05.36 |
| `Remove viewer discretion dialog` | Adds an option to remove the dialog that appears when opening a video that has been age-restricted by accepting it automatically. This does not bypass the age restriction. | 17.34.36 |
| `Return YouTube Dislike` | Adds an option to show the dislike count of videos using the Return YouTube Dislike API. | 20.26.46 ~ 19.05.36 |
| `Return YouTube Username` | Adds an option to replace YouTube handles with usernames in comments using YouTube Data API v3. | 20.26.46 ~ 19.05.36 |
| `Sanitize sharing links` | Adds an option to sanitize sharing links by removing tracking query parameters. | 17.34.36 |
| `Seekbar components` | Adds options to hide or change components related to the seekbar. | 20.26.46 |
| `Settings for YouTube` | Applies mandatory patches to implement GreeceTube settings into the application. | 20.26.46 ~ 19.05.36 |
| `Shorts components` | Adds options to hide or change components related to YouTube Shorts. | 17.34.36 |
| `Shorts dislike` | Adds a dislike button to Shorts. | 20.26.46 ~ 19.05.36 |
| `Shorts seek` | Adds an option to replace toolbar buttons in Shorts player with skip/rewind buttons. | 20.26.46 ~ 19.05.36 |
| `Snack bar components` | Adds options to hide or change components related to the snack bar. | 20.26.46 |
| `SponsorBlock` | Adds options to enable and configure SponsorBlock, which can skip undesired video segments, such as sponsored content. | 17.34.36 |
| `Spoof app version` | Adds options to spoof the YouTube client version. This can be used to restore old UI elements and features. | 20.26.46 ~ 19.05.36 |
| `Spoof streaming data` | Adds options to spoof the streaming data to allow playback. | 20.26.46 ~ 19.05.36 |
| `Swipe controls` | Adds options for controlling volume and brightness with swiping, and whether to enter fullscreen when swiping down below the player. | 17.34.36 |
| `Theme` | Changes the app's themes to the values specified in patch options. | 20.26.46 ~ 19.05.36 |
| `Toolbar components` | Adds options to hide or change components located on the toolbar, such as the search bar, header, and toolbar buttons. | 20.26.46 |
| `Translations for YouTube` | Add translations or remove string resources. | 20.26.46 ~ 19.05.36 |
| `Video playback` | Adds options to customize settings related to video playback, such as default video quality and playback speed. | 17.34.36 |
| `Visual preferences icons for YouTube` | Adds icons to specific preferences in the settings. | 17.34.36 |
| `Watch history` | Adds an option to change the domain of the watch history or check its status. | 20.26.46 ~ 19.05.36 |
</details>

### [📦 `com.dummy.dummyapp1`](https://play.google.com/store/apps/details?id=com.dummy.dummyapp1)
<details>

| 💊 Patch | 📜 Description | 🏹 Target Version |
|:--------:|:--------------:|:-----------------:|
| `Bitrate default value` | Sets the audio quality to 'Always High' when you first install the app. | 6.20.51 ~ 8.12.53 |
| `Bypass image region restrictions` | Adds an option to use a different host for static images, so that images blocked in some countries can be received. | 6.20.51 ~ 8.12.53 |
| `Certificate spoof` | Enables YouTube Music to work with Android Auto by spoofing the YouTube Music certificate. | 6.20.51 ~ 8.12.53 |
| `Change share sheet` | Adds an option to change the in-app share sheet to the system share sheet. | 6.20.51 ~ 8.12.53 |
| `Change start page` | Adds an option to set which page the app opens in instead of the homepage. | 6.20.51 ~ 8.12.53 |
| `Custom branding icon for YouTube Music` | Changes the YouTube Music app icon to the icon specified in patch options. | 6.20.51 ~ 8.12.53 |
| `Custom branding name for YouTube Music` | Changes the YouTube Music app name to the name specified in patch options. | 6.20.51 ~ 8.12.53 |
| `Custom header for YouTube Music` | Applies a custom header in the top left corner within the app. | 6.20.51 ~ 8.12.53 |
| `Dark theme` | Changes the app's dark theme to the values specified in patch options. | 6.20.51 ~ 8.12.53 |
| `Disable Cairo splash animation` | Adds an option to disable Cairo splash animation. | 7.06.54 ~ 8.12.53 |
| `Disable DRC audio` | Adds an option to disable DRC (Dynamic Range Compression) audio. | 6.20.51 ~ 8.12.53 |
| `Disable QUIC protocol` | Adds an option to disable CronetEngine's QUIC protocol. | 6.20.51 ~ 8.12.53 |
| `Disable dislike redirection` | Adds an option to disable redirection to the next track when clicking the Dislike button. | 6.20.51 ~ 8.12.53 |
| `Disable forced auto captions` | Adds an option to disable captions from being automatically enabled. | 6.20.51 ~ 8.12.53 |
| `Disable music video in album` | Adds option to redirect music videos from albums for non-premium users. | 6.20.51 ~ 8.12.53 |
| `Enable OPUS codec` | Adds an option to enable the OPUS audio codec if the player response includes it. | 6.20.51 ~ 8.12.53 |
| `Enable debug logging` | Adds an option to enable debug logging. | 6.20.51 ~ 8.12.53 |
| `Enable landscape mode` | Adds an option to enable landscape mode when rotating the screen on phones. | 6.20.51 ~ 8.12.53 |
| `Flyout menu components` | Adds options to hide or change flyout menu components. | 6.20.51 ~ 8.12.53 |
| `GmsCore support` | Allows patched Google apps to run without root and under a different package name by using GmsCore instead of Google Play Services. | 6.20.51 ~ 8.12.53 |
| `Hide account components` | Adds options to hide components related to the account menu. | 6.20.51 ~ 8.12.53 |
| `Hide action bar components` | Adds options to hide action bar components and replace the offline download button with an external download button. | 6.20.51 ~ 8.12.53 |
| `Hide ads` | Adds options to hide ads. | 6.20.51 ~ 8.12.53 |
| `Hide layout components` | Adds options to hide general layout components. | 6.20.51 ~ 8.12.53 |
| `Hide overlay filter` | Removes, at compile time, the dark overlay that appears when player flyout menus are open. | 6.20.51 ~ 8.12.53 |
| `Hide player overlay filter` | Removes, at compile time, the dark overlay that appears when single-tapping in the player. | 6.20.51 ~ 8.12.53 |
| `Navigation bar components` | Adds options to hide or change components related to the navigation bar. | 6.20.51 ~ 8.12.53 |
| `Player components` | Adds options to hide or change components related to the player. | 6.20.51 ~ 8.12.53 |
| `Remove background playback restrictions` | Removes restrictions on background playback, including for kids videos. | 6.20.51 ~ 8.12.53 |
| `Remove viewer discretion dialog` | Adds an option to remove the dialog that appears when opening a video that has been age-restricted by accepting it automatically. This does not bypass the age restriction. | 6.20.51 ~ 8.12.53 |
| `Restore old style library shelf` | Adds an option to return the Library tab to the old style. | 6.20.51 ~ 8.12.53 |
| `Return YouTube Dislike` | Adds an option to show the dislike count of songs using the Return YouTube Dislike API. | 6.20.51 ~ 8.12.53 |
| `Return YouTube Username` | Adds an option to replace YouTube handles with usernames in comments using YouTube Data API v3. | 6.20.51 ~ 8.12.53 |
| `Sanitize sharing links` | Adds an option to sanitize sharing links by removing tracking query parameters. | 6.20.51 ~ 8.12.53 |
| `Settings for YouTube Music` | Applies mandatory patches to implement ReVanced Extended settings into the application. | 6.20.51 ~ 8.12.53 |
| `SponsorBlock` | Adds options to enable and configure SponsorBlock, which can skip undesired video segments, such as non-music sections. | 6.20.51 ~ 8.12.53 |
| `Spoof app version` | Adds options to spoof the YouTube Music client version. This can be used to restore old UI elements and features. | 6.51.53 ~ 8.10.52 |
| `Spoof player parameter` | Adds options to spoof player parameter to allow playback. | 6.20.51 ~ 8.12.53 |
| `Translations for YouTube Music` | Add translations or remove string resources. | 6.20.51 ~ 8.12.53 |
| `Video playback` | Adds options to customize settings related to video playback, such as default video quality and playback speed. | 6.20.51 ~ 8.12.53 |
| `Visual preferences icons for YouTube Music` | Adds icons to specific preferences in the settings. | 6.20.51 ~ 8.12.53 |
| `Watch history` | Adds an option to change the domain of the watch history or check its status. | 6.20.51 ~ 8.12.53 |
</details>

### [📦 `com.dummy.dummyapp2`](https://play.google.com/store/apps/details?id=com.dummy.dummyapp2)
<details>

| 💊 Patch | 📜 Description | 🏹 Target Version |
|:--------:|:--------------:|:-----------------:|
| `Change package name` | Changes the package name for Reddit to the name specified in patch options. | 2024.17.0 ~ 2025.12.1 |
| `Custom branding name for Reddit` | Changes the Reddit app name to the name specified in patch options. | 2024.17.0 ~ 2025.12.1 |
| `Disable screenshot popup` | Adds an option to disable the popup that appears when taking a screenshot. | 2024.17.0 ~ 2025.12.1 |
| `Hide Recently Visited shelf` | Adds an option to hide the Recently Visited shelf in the sidebar. | 2024.17.0 ~ 2025.12.1 |
| `Hide ads` | Adds options to hide ads. | 2024.17.0 ~ 2025.12.1 |
| `Hide navigation buttons` | Adds options to hide buttons in the navigation bar. | 2024.17.0 ~ 2025.12.1 |
| `Hide recommended communities shelf` | Adds an option to hide the recommended communities shelves in subreddits. | 2024.17.0 ~ 2025.12.1 |
| `Open links directly` | Adds an option to skip over redirection URLs in external links. | 2024.17.0 ~ 2025.12.1 |
| `Open links externally` | Adds an option to always open links in your browser instead of in the in-app-browser. | 2024.17.0 ~ 2025.12.1 |
| `Premium icon` | Unlocks premium app icons. | 2024.17.0 ~ 2025.12.1 |
| `Remove subreddit dialog` | Adds options to remove the NSFW community warning and notifications suggestion dialogs by dismissing them automatically. | 2024.17.0 ~ 2025.12.1 |
| `Sanitize sharing links` | Adds an option to sanitize sharing links by removing tracking query parameters. | 2024.17.0 ~ 2025.12.1 |
| `Settings for Reddit` | Applies mandatory patches to implement ReVanced Extended settings into the application. | 2024.17.0 ~ 2025.12.1 |
</details>



## Telegram <img height="24px" src="https://user-images.githubusercontent.com/13122796/178032213-faf25ab8-0bc3-4a94-a730-b524c96df124.png" />
[![TelegramChannel](https://img.shields.io/badge/Telegram_news_channel-2CA5E0?style=for-the-badge&logo=Telegram&logoColor=white)](https://t.me/rvx_for_a6_7)
[![TelegramChat](https://img.shields.io/badge/Telegram_chat_group-2CA5E0?style=for-the-badge&logo=Telegram&logoColor=white)](https://t.me/rvx_for_a6_7_chat)

Check the Telegram channel for the latest announcements!

Join the Telegram chat for discussions.  
(We also have [GitHub Discussions](https://github.com/kitadai31/revanced-patches-android6-7/discussions))

## About YouTube Music
YT Music is still available on Android 5.0 and above.

This fork doesn't have patches for YT Music.

For YT Music, use inotia00's official RVX Patches.  
It supports old YT Music versions for Android 5.0-7.1.  
(`v6.20.51` for Android 5-6, `v6.42.55` for Android 7)

See [About YouTube Music](https://github.com/kitadai31/revanced-patches-android6-7/wiki/About-YouTube-Music)