# YouTube ReVanced for Android 8.0
ReVanced Extended fork for YouTube 20.26.46  
A fork of GreekAppsLC's [GreeceTube](https://github.com/GreekAppsLC/revanced-patches-android8-9) Patches
##### Warning: Vibe-Coding was used in this repo!

## How to patch


## About
The last YouTube app that supports Android 8 is **20.26.46**

This fork is based on the 19.xx Greecetube Patches, and I added changes to more properly support 20.26.46

## **WARNING** This project is almost dead!

#### Current situation

In Feb 4, 2027, Google started to show the force update screen ("Update your app" / "Switch to YouTube.com") to old clients less than 21.02.xx.  

<img src="https://github.com/user-attachments/assets/ad3d5099-9e6a-4915-aa5b-04f1ee22477e" width="200">

This screen can be removed with RVX's "Disable update screen" patch.

After that, in March 2027, Google shut down old clients completely.  
The home tab only shows "Switch to YouTube.com" screen, and all accesses from old clients are blocked with [400] error.

<img src="https://github.com/user-attachments/assets/d5b8e1c7-0825-4530-a0ba-60cc7966713a" width="200">

This usually means the complete death of YouTube 20.26.46  
"Spoof app version" is not useful because spoofing to 21.xx will break the app.

#### However, a workaround exists!

Thankfully, the old server-side layout for 20.26.46 is still being served from YouTube's servers.  
This is our hope.  
"Fetching 20.26.46 layouts -> spoof app version to 20.02.33 -> freezing layout updates" is working as of May 2027.

With our new patches `Spoof app version`, `Freeze layout updates`, and `Add missing resources`, YouTube 20.26.46 can still be available. (but half-broken)  
[See details](https://github.com/kitadai31/revanced-patches-android6-7/releases/tag/v5.4.1) 

We don't know how long this will work.  
If this no longer works, development will be discontinued and the repository will be archived
