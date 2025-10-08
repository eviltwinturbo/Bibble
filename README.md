# Bibble - Baby's First Digital Playground 📱

Bibble is a comprehensive Android application designed to create beautiful memories and stories for your little one. Built with modern Android development practices using Jetpack Compose, it provides a safe, engaging, and educational digital environment for babies and their families.

## 🌟 Features

### 📸 Timeline Feed
- **Private Memory Archive**: Facebook-like feed without followers - completely private and personal
- **Multi-Media Support**: Upload photos, videos, GIFs, and web links
- **Hashtag Organization**: Categorize memories with hashtags for easy filtering
- **Chronological Story**: Timeline scrolls chronologically, creating a "baby's life story"

### 📖 Story Time
- **Text-to-Speech Narration**: Convert any text into engaging narrated stories
- **Baby-Friendly Voices**: Soft, playful, and varied voice options
- **Sound Effects**: Optional giggles, chimes, and animal sounds
- **Playback Controls**: Play, pause, repeat functionality
- **Voice Styles**: Gentle, Playful, and Silly voice options

### 🔤 Smarts (Educational)
- **Floating Letters**: Animated letters in random colors
- **Voice Recognition**: Microphone integration to detect baby/parent repeating letters
- **Positive Reinforcement**: Verbal praise for correct responses
- **Interactive Learning**: Simple, educational, and engaging letter recognition

### 📅 Appointments
- **Parent Utility**: Manage doctor visits, playdates, and milestones
- **Google Calendar Integration**: Sync events and send push notifications
- **Appointment Types**: Doctor, playdate, milestone, vaccination, sleep, feeding, and more
- **Reminder System**: Customizable reminder notifications

### ⚙️ Profile & Settings
- **Baby Profile**: Name, birthdate, gender, and photo
- **Theme Selection**: Powder Blue, Soft Pink, Soft Yellow, Soft Green
- **Personalization**: Bibble greets by name
- **Data Management**: Export data and account management

## 🎨 Design Philosophy

### Visual Design
- **Bubble-like UI**: Rounded edges and bubble-like elements throughout
- **Pastel Color Palette**: Theme-driven soft colors
- **Baby-Friendly Interface**: Large, tappable buttons with minimal text
- **Icon-Driven Navigation**: Intuitive visual navigation

### User Experience
- **Mobile-First**: Optimized for Android phones and tablets
- **Orientation Support**: Works seamlessly in both portrait and landscape modes
- **Accessibility**: Designed with baby-friendly interactions in mind
- **Performance**: Smooth animations and responsive interface

## 🛠️ Technical Architecture

### Tech Stack
- **UI Framework**: Jetpack Compose with Material 3
- **Architecture**: MVVM with Repository pattern
- **Dependency Injection**: Koin
- **Database**: Room with SQLite
- **Navigation**: Navigation Compose
- **State Management**: StateFlow and Compose State

### Key Components
- **Authentication**: Google/Facebook OAuth integration
- **Text-to-Speech**: Android TTS API with custom voice configurations
- **Speech Recognition**: Android SpeechRecognizer API
- **Calendar Integration**: Google Calendar API
- **Push Notifications**: Firebase Cloud Messaging
- **Image Loading**: Coil for efficient image handling

### Data Models
- **Baby**: Core profile information with age calculation
- **Post**: Timeline entries with media and hashtags
- **Story**: Text-to-speech content with voice settings
- **Appointment**: Calendar events with Google sync
- **Theme System**: Dynamic theming with pastel color schemes

## 🚀 Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 24+ (Android 7.0)
- Kotlin 1.9.10+
- Gradle 8.1.4+

### Installation
1. Clone the repository
2. Open in Android Studio
3. Sync project with Gradle files
4. Configure Firebase (optional)
5. Build and run on device/emulator

### Configuration
- **Firebase**: Set up Firebase project for authentication and messaging
- **Google Calendar**: Configure OAuth credentials for calendar integration
- **Permissions**: Ensure camera, microphone, and storage permissions are granted

## 📱 App Structure

### Navigation Flow
```
Onboarding → Sign-In → Baby Profile → Theme Selection
     ↓
Main App with Bottom Navigation:
├── Timeline (Home)
├── Story Time
├── Smarts
├── Appointments
└── Profile
```

### Screen Hierarchy
- **Onboarding**: Welcome, Sign-in, Baby Profile Setup
- **Timeline**: Feed view with post creation and filtering
- **Story Time**: Story creation and playback interface
- **Smarts**: Educational letter recognition game
- **Appointments**: Calendar management with Google sync
- **Profile**: Settings, theme selection, and account management

## 🎯 MVP Features (Launch Ready)

1. ✅ **Timeline Feed** - Core social-like experience
2. ✅ **Story Time** - Unique differentiator with TTS
3. ✅ **Smarts** - Light educational feature
4. ✅ **Appointments** - Parent utility with calendar sync
5. ✅ **Profile + Themes** - Personalization system

## 🔮 Future Enhancements

- **Advanced Analytics**: Track baby's development milestones
- **Family Sharing**: Safe sharing with grandparents and family
- **AI-Powered Insights**: Smart suggestions based on baby's data
- **Offline Mode**: Full functionality without internet
- **Wearable Integration**: Smartwatch companion app
- **Voice Commands**: Hands-free navigation for parents

## 🛡️ Privacy & Security

- **Local-First**: Data stored locally with optional cloud sync
- **No Social Features**: Completely private, no followers or public content
- **Parental Control**: All features designed with parental oversight
- **Data Export**: Full data portability and deletion options
- **Secure Authentication**: Industry-standard OAuth implementation

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🤝 Contributing

We welcome contributions! Please read our contributing guidelines and code of conduct before submitting pull requests.

## 📞 Support

For support, feature requests, or bug reports, please open an issue on GitHub or contact our support team.

---

**Bibble** - Creating beautiful memories, one story at a time. 👶✨