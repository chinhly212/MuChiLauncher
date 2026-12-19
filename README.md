# MuChiLauncher
Liquid Glass-inspired Android home launcher, initially targeting Samsung Galaxy A50 / Android 11.

## Initial foundation
- Registers as Android HOME/DEFAULT launcher.
- Compose-based translucent glass panels, rounded custom icon frames, dock and app drawer.
- Discovers installed launcher activities and opens selected apps.
- Searchable app drawer.

## Build
Open in Android Studio with JDK 17 and build the `app` debug variant.

## Roadmap
Weather and clock widgets, editable icon placement, custom icon artwork pack, refined blur/material effects, gestures, wallpaper picker and Galaxy A50 performance testing are next.

## Icon system
All installed launcher apps are rendered through one shared Liquid Glass icon component.
The component normalizes legacy square and adaptive app icons to a consistent rounded
silhouette, adds a translucent glass frame and a subtle highlight, and therefore avoids
leaving unsupported apps with the default mismatched launcher presentation.

The icon renderer is designed for package-name overrides: individually illustrated
MuChi icon artwork can be added for popular apps over time. Apps without a dedicated
artwork override automatically keep the universal glass treatment and their recognizable
original logo, rather than showing an unstyled icon.
