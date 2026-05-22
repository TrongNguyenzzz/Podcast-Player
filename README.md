# Podcast Player

A fully functional podcast player built with Java and JavaFX. Users can subscribe to podcasts via RSS feeds and enjoy playback controls including play, pause, skip, rewind, shuffle, repeat, and adjustable playback speed.

## Team Members

- Andrew Logan
- Dane Norville
- Trong Nguyen
- Dyllon Enos

## Features

- **RSS Feed Support** — Subscribe to podcasts by entering an RSS feed URL. The player parses the feed and extracts up to 5 episodes per podcast.
- **Playback Controls** — Play, pause, stop, skip to next/previous episode, rewind 30s, and skip ahead 30s.
- **Playback Speed** — Adjustable speed from 0.25x to 4.0x (16 increments of 0.25).
- **Shuffle Mode** — Randomize the order of episodes in the current playlist.
- **Repeat Mode** — Loop the current episode indefinitely.
- **Multiple Podcasts** — Manage and browse multiple podcast subscriptions.
- **Recently Played** — Quickly access the last four episodes you listened to from the home screen.
- **Dark-Themed UI** — A clean black and gray interface with icon-based controls.

## Architecture

The project follows the **Model-View-Controller (MVC)** design pattern:

| Class | Role |
|-------|------|
| `Podcast.java` | Entry point — launches the JavaFX application |
| `PodcastModel.java` | Core logic — manages playlists, media playback, RSS parsing, and state (Observable) |
| `PodcastView.java` | GUI — JavaFX interface with multiple screens and playback controls (Observer) |
| `PodcastController.java` | Mediator — routes user actions from the View to the Model |
| `PodcastMessage.java` | Data class — carries episode name and command between Model and View |
| `PodcastTests.java` | Unit tests — JUnit 5 tests covering controller and model operations |

### Communication Flow

```
User Action → PodcastView → PodcastController → PodcastModel
                   ↑                                    |
                   |         PodcastMessage (Observer)   |
                   └────────────────────────────────────┘
```

The Model extends `Observable` and the View implements `Observer`. When the Model's state changes (e.g., an episode starts playing), it notifies the View via a `PodcastMessage` containing the episode name and the action performed.

## Prerequisites

- **Java 11+** (or any version with JavaFX support)
- **JavaFX SDK** — required for media playback and the GUI
- **JUnit 5** — for running tests

## How to Run

1. **Compile** all source files in the `src/` directory with JavaFX on the module/classpath:
   ```bash
   javac --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.media -d out src/*.java
   ```

2. **Run** the application:
   ```bash
   java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.media -cp out Podcast
   ```

3. Once the application opens, go to **Menu → New Playlist** and enter an RSS feed URL to subscribe to a podcast.

## How to Test

Run the JUnit 5 test suite (requires JavaFX runtime):
```bash
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.media \
  -cp out:junit-platform-console-standalone.jar \
  org.junit.platform.console.ConsoleLauncher --select-class PodcastTests
```

## Usable RSS Feeds (Examples)

| Podcast | RSS Feed URL |
|---------|-------------|
| Crime Junkie | https://feeds.megaphone.fm/ADL9840290619 |
| The Apology Line | https://rss.art19.com/apology-line |

## Project Structure

```
Podcast-Player/
├── README.md
├── doc/                        # Generated Javadoc documentation
│   ├── index.html
│   └── ...
└── src/
    ├── Podcast.java            # Application entry point
    ├── PodcastController.java  # Controller layer
    ├── PodcastModel.java       # Model layer (logic + state)
    ├── PodcastView.java        # View layer (JavaFX GUI)
    ├── PodcastMessage.java     # Observer message object
    ├── PodcastTests.java       # JUnit 5 test suite
    └── icon/                   # UI icons (PNG)
        ├── play_icon.png
        ├── pause_icon.png
        ├── next_icon.png
        ├── previous_icon.png
        ├── shuffle_icon.png
        ├── replay_icon.png
        ├── rewind_icon.png
        ├── skip_icon.png
        └── ...
```

## Screenshots / Demo

A video walkthrough of the application is available here:  
**[Final Presentation (YouTube)](https://youtu.be/EQuO1gVVtWM)** (~5 min)

## Known Limitations

- The RSS parser is simple and expects `<title>` and `<enclosure url="...">` tags in a standard format; some non-standard feeds may not parse correctly.
- A maximum of 5 episodes are loaded per RSS feed, and the total playlist is capped at 9 episodes.
- The application uses the deprecated `java.util.Observable`/`Observer` API.
- Playback requires a network connection to stream episodes from their hosted MP3 URLs.

## License

This project was developed as a class assignment for CSC 335.
