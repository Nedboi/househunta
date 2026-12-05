# HouseHunta PWA Icons

This directory contains PWA icons and screenshots for the HouseHunta mobile-first PWA.

## Required Icons

| File | Size | Purpose |
|------|------|---------|
| `icon-192.png` | 192x192 | Standard PWA icon (Android/iOS) |
| `icon-maskable-192.png` | 192x192 | Maskable icon variant |
| `icon-512.png` | 512x512 | High-res PWA icon (Play Store) |
| `icon-maskable-512.png` | 512x512 | High-res maskable icon |
| `screenshot-home.png` | 768x1024 | App store screenshot |
| `screenshot-swipe.png` | 768x1024 | App store screenshot |

## Generating Icons

Create icons with a solid indigo background (#6366f1) featuring a white house icon:

```bash
# Using ImageMagick (if installed)
convert -size 192x192 xc:#6366f1 -font Arial -pointsize 80 -fill white -gravity center -annotate +0+0 "🏠" icon-192.png

# Or use an online generator like https://app-manifest.firebaseapp.com
# or https://www.pwabuilder.com
```

## Brand Colors

- Primary: `#6366f1` (Indigo)
- Dark: `#0f172a` (Dark slate)
- Light: `#f8fafc` (Near white)
