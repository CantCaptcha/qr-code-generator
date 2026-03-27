# QR Code Generator

A modern Android application for generating QR codes with analytics tracking. Built with Kotlin and Jetpack Compose.

## Features

### Current (Week 1-2)
- ✅ Basic QR code generation (URLs, text)
- ✅ WiFi QR code generation (SSID, password, security type, hidden network)
- ✅ Custom color selection (4 preset colors)
- ✅ Real-time QR preview
- ✅ Material Design 3 UI
- ✅ Export functionality (save to gallery with MediaStore)
- ✅ QR code type selector (URL/Text/WiFi tabs)

### Planned (Week 3-4)
- 🔲 Logo embedding
- 🔲 Scan tracking backend
- 🔲 Basic analytics dashboard
- 🔲 Firebase/Supabase integration

### Future (Week 5-6)
- 🔲 Batch generation (up to 50 at once)
- 🔲 Multiple export formats (PNG, SVG, PDF)
- 🔲 Monetization implementation
- 🔲 Watermark removal (paid tier)

## Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **QR Library:** ZXing ("Zebra Crossing") v3.5.3
- **Storage:** Room database (planned)
- **Backend:** Firebase or Supabase (for analytics, TBD)

## Getting Started

### Prerequisites
- Android Studio Hedgehog (2024.1.1) or later
- JDK 17
- Android SDK 35
- Gradle 8.5

### Build Instructions
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Build and run on emulator or device

### Development Roadmap

**Week 1-2: Core QR Generator**
- [x] Project setup with Jetpack Compose
- [x] ZXing library integration
- [x] Basic QR generation (URL, text)
- [x] Color customization (4 preset colors)
- [x] Save/export functionality (save to gallery with MediaStore)
- [x] WiFi QR code support (SSID, password, security type, hidden network)
- [ ] Testing on multiple devices

**Week 3-4: Analytics & Upsell**
- [ ] Logo embedding UI
- [ ] Scan tracking backend
- [ ] Firebase/Supabase setup
- [ ] Analytics dashboard
- [ ] Batch generation UI
- [ ] Monetization UI

**Week 5-6: Monetization & Polish**
- [ ] In-app purchases
- [ ] Free vs paid tier separation
- [ ] Watermarking (free tier)
- [ ] Multiple export formats
- [ ] Release to Play Store

## Monetization Strategy

### Free Tier
- Basic QR generation (URLs, text, WiFi)
- Limited customization (standard colors)
- Watermarked exports
- 7-day scan history

### Paid Tier ($1.99/month)
- Custom logos, colors, frames
- Unlimited scan history with analytics
- Export in multiple formats (PNG, SVG, PDF)
- Batch generation (up to 50 at once)
- Remove watermark

## Revenue Model
- Target: 1,000 users @ $1.99/month
- Potential: $1,990/month recurring

## License
Proprietary - All rights reserved

## Author
Richard Whitaker
