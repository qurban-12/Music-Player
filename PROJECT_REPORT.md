# Music Player App Project Report

## 1. Introduction

The Music Player App is an Android application developed using Kotlin, Jetpack Compose, Room database, and Media3/ExoPlayer. The project is designed to provide a modern and interactive media playback experience for audio and video files selected from device storage. It combines core Android development topics such as media playback, foreground services, notifications, storage access, implicit intents, and persistent local data storage.

This project is strongly aligned with Android coursework because it demonstrates real-world app development concepts in a practical and complete form. The application allows the user to add songs or videos from local storage, maintain a playlist, start automatic playback, control media through play/pause/next/previous actions, and manage favorite tracks. The user interface is built with Jetpack Compose to provide a clean and responsive experience.

The application uses Room as the database layer to store playlist entries and favorite state. This ensures that the user’s media list remains available even after the app is restarted. The project also includes a foreground playback service, which is an important Android component for long-running media playback tasks.

## 2. Objectives

The main objective of this project is to design and implement a feature-rich multimedia application that can play audio and video files from storage while maintaining a user-friendly interface. The specific objectives are as follows:

1. To create an Android media player application using Kotlin and Jetpack Compose.
2. To allow users to import audio and video files from local device storage.
3. To build a persistent playlist using Room database.
4. To enable playback controls such as play, pause, stop, next, previous, and seek.
5. To support automatic playback when new media is added.
6. To implement a favorites system so users can tag important songs.
7. To use a foreground service for background media playback.
8. To include share functionality through implicit intents.
9. To present an attractive and interactive UI with clearly separated playback and playlist sections.

These goals make the application suitable as a medium-difficulty Android project with practical educational value.

## 3. Technologies Used

The project uses a modern Android technology stack:

- Kotlin: Primary programming language for Android application logic.
- Jetpack Compose: Used for the full user interface.
- Room Database: Used to store playlist entries and favorites locally.
- Media3 / ExoPlayer: Used for audio and video playback.
- MediaSessionService: Used to manage foreground media playback and notification behavior.
- Jetpack ViewModel: Used to handle UI-related state in a lifecycle-aware manner.
- Kotlin Coroutines and Flow: Used for asynchronous operations and reactive data updates.
- Implicit Intents: Used for sharing media files externally.
- Android Storage Access Framework: Used to read media files from device storage.
- Material3: Used for UI components and theming.

This combination provides both functional reliability and a professional modern Android architecture.

## 4. System Overview

The application is organized into a few major layers:

### 4.1 User Interface Layer
The UI is implemented in Jetpack Compose. The screen is visually divided into:
- A large artwork-style card at the top
- Song details below the artwork
- A tracker/seek bar row showing elapsed and total duration
- Playback controls including previous, play/pause, next, shuffle, favorite, and share
- A slide-in playlist drawer that shows all songs and favorites

### 4.2 Playback Layer
Media playback is handled by Media3 ExoPlayer through a dedicated `MediaSessionService`. This service enables long-running playback, supports notification integration, and works correctly in the background as long as the service is active.

### 4.3 Data Layer
The data layer is powered by Room. The app stores each imported file as a row in the database with metadata such as title, artist, album, duration, mime type, and favorite status.

### 4.4 State Management
The ViewModel connects the UI with the playback engine and database. It exposes observable state for the current track, playlist, favorite songs, playback progress, and player status.

## 5. Database Design

The app uses a single main Room table named `media_items`. This table stores playlist and favorite information for every imported media file.

### 5.1 Table: media_items

| Column | Type | Description |
| --- | --- | --- |
| id | Long | Primary key for each media record |
| uri | String | Local content URI of the selected media file |
| title | String | Display title extracted from the file or storage name |
| artist | String? | Artist metadata extracted from the media file |
| album | String? | Album metadata extracted from the media file |
| durationMs | Long | Media duration in milliseconds |
| mimeType | String | Media type such as audio or video MIME type |
| isFavorite | Boolean | Indicates whether the song is marked as a favorite |
| addedAt | Long | Timestamp used for sorting by newest first |

### 5.2 Database Purpose
The Room database serves multiple purposes:
- It preserves the playlist between app sessions.
- It stores metadata for user-imported songs and videos.
- It supports the favorites feature by keeping a persistent flag.
- It enables separate views for all songs and favorite songs.

### 5.3 Data Flow
When the user adds media files:
1. The app reads the selected URI from storage.
2. Metadata is extracted using `MediaMetadataRetriever`.
3. A `MediaItemEntity` is created.
4. The item is inserted into Room.
5. The UI updates automatically through Flow.
6. Playback begins automatically with the newest added item.

## 6. Tables and Storage Structure

Although the application currently uses one core database table, it behaves like a complete media library system because each row contains enough metadata to power the playlist, favorites, and playback features.

### 6.1 Media Library Table Usage
The `media_items` table is used to:
- Display the song title in the playlist
- Show artist and album details
- Display duration on the tracker and playlist cards
- Mark favorites and filter them in a separate tab
- Keep the order of imported media by date

### 6.2 Optional Future Tables
If the project is expanded later, additional tables could include:
- `playback_history` for recently played songs
- `app_settings` for shuffle or repeat preferences
- `favorite_groups` for custom playlists

These are not required for the current version, but the architecture already supports future growth.

## 7. Implementation Highlights

The project includes several practical Android implementation details:

### 7.1 Playlist and Favorites
The playlist drawer provides two tabs: All and Favorites. This allows the user to quickly browse the entire library or only the songs marked as favorite.

### 7.2 Playback Controls
The player includes:
- Play and pause
- Previous and next track
- Seek bar with current and total duration
- Shuffle icon
- Favorite icon
- Share icon

### 7.3 Foreground Playback
A media session service is declared in the manifest so playback can continue in the background. This is essential for a proper media app.

### 7.4 Storage Reading
The app uses Android’s storage access flow so users can select files from device storage without manually copying them into the app.

### 7.5 Sharing
The share button uses an implicit intent so the selected media can be shared with other apps installed on the device.

## 8. User Interface Design

The UI is designed to look modern and clear:
- Strong color theme with a pink now-playing background
- Separate artwork section and details section
- Large icons for playback actions
- Black playlist drawer with white content for contrast
- Card shadows to improve depth and separation
- Responsive layout suitable for mobile screens

The screen focuses on the now-playing experience while keeping playlist management one tap away through the menu drawer.

## 9. Conclusion

The Music Player App is a complete and practical Android project that demonstrates the use of Kotlin, Jetpack Compose, Room, Media3, and foreground services in one application. It satisfies the major syllabus topics related to media playback, local storage, notifications, intents, and modern UI development.

The app is not only functional but also organized in a way that reflects good application design. The separation between UI, database, and playback logic makes the project maintainable and easy to extend. Room ensures that playlist and favorite data are persistent, while Media3 provides stable media playback with background service support.

In conclusion, this project is a strong example of a real Android application with useful features and a polished interface. It can serve as a final semester project, a portfolio piece, or a base for further development such as offline library sync, playback history, custom playlists, or cloud backup.

## 10. Future Improvements

Possible future improvements include:
- Album art extraction and display
- Playback history and recently played list
- Repeat mode and advanced shuffle logic
- Search and filter within playlist
- Export/import playlist backup
- Better notification controls and lock-screen actions

These improvements could make the app even more complete as a production-ready media player.
