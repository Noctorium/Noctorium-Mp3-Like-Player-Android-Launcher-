# Noctorium Player mode

Turn an Android phone into a dedicated music player: Noctorium becomes the phone's home screen, and the phone shows
nothing but the clock, the battery, the song playing with big play, back and next buttons, and big buttons into
Noctorium's Search, Library and Queue. There's no app drawer and no other apps. It works like an MP3 player with all
of Noctorium in it.

> **⚠️ Use a spare phone, not the one you use every day.**
> Player mode replaces the phone's home screen. Your other apps stay installed, but they're no longer on the home
> screen. It's meant for an old phone kept for music, not your main phone.

## Turning it on

1. Install Noctorium for phones, from the release that brings Player mode or a later one.
2. In Noctorium, open **Settings → Player mode** and read the warning.
3. Press **Turn on**, then choose **Noctorium** when Android asks which home screen to use.

## Leaving it

- **Hold the clock** on Player mode's screen and choose **Leave**. Or:
- In Android's **Settings → Apps → Default apps → Home app**, choose the phone's own home screen again.

Either way, Noctorium stays installed and Player mode can be turned on again later.

## What it has

- **The clock and date**, on the phone's 12- or 24-hour clock, and **the battery**.
- **The song playing**: its cover (tap it for Now playing), title, artist, how far through it is, and big buttons for
  previous, play/pause and next.
- **Search, Library, Queue and Noctorium**, each opening that place in Noctorium. Home from anywhere comes back here.
- **Wi-Fi, Bluetooth** (for headphones and speakers) and **the phone's Settings**, which a player still needs.
- **Back does nothing** here, as on any home screen.

## How it's built

An Android library, included by [Noctorium-Mobile](https://github.com/Noctorium/Noctorium-Mobile) as `:launcher`, the
same way [Noctorium-Android-TV](https://github.com/Noctorium/Noctorium-Android-TV) is included as `:tv`.

- **This library** draws the screen (`PlayerHome`). It asks nothing of Noctorium's core: the phone app passes in the
  song playing and the buttons through `PlayerHomeMusic`, and the covers through its own image loader.
- **The phone app** declares the home-screen activity, switched off until Player mode is turned on. So no phone is
  ever asked to make Noctorium its home screen unless its owner chose that.

```bash
./gradlew :launcher:testDebugUnitTest                          # the tests
./gradlew :launcher:testDebugUnitTest -Pscreenshots=build/shots   # and a picture of the screen
```

## License

GPL-3.0, as the rest of Noctorium.
