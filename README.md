# Hide Combat XP Drops

A [RuneLite](https://runelite.net) plugin that hides Old School RuneScape's on-screen XP feedback for the **combat skills only**, so you can keep the XP drops and the top XP bar for skilling without the constant combat clutter.

## What it does

It hides:

- the floating **XP drops**, and
- the **top in-game XP bar/counter** (the native XP counter + progress bar near the top of the screen)

for these **six combat skills**:

| Attack | Strength | Defence | Ranged | Magic | Hitpoints |
| --- | --- | --- | --- | --- | --- |

It **never hides**:

- **Prayer**
- **all non-combat skills** (Slayer, Woodcutting, Agility, etc.)
- **grouped/mixed XP drops** that also contain Prayer, Slayer, or any other skill that isn't hidden (if the game's "Group skills" XP drop option combines several skills into one drop, the whole drop stays visible so nothing you want to see is lost)

Notes:

- The plugin only changes what is drawn on your screen. It does not change XP gain.
- RuneLite's **XP Tracker** side panel and **XP Globes** are not affected.
- The minimap XP orb is not per-skill, so it is left alone.
- Turning the plugin off, or switching a setting off, immediately restores anything it hid.

## Configuration

| Setting | Default | What it does |
| --- | --- | --- |
| **Hide combat XP drops** | On | Master switch for hiding the on-screen XP drops of the selected combat skills. |
| **Hide combat XP bar & counter** | On | Also hides the top in-game XP counter and progress bar while it is showing one of the selected combat skills. It comes back as soon as the bar shows Prayer or a non-combat skill. |
| **Skills to hide:** Attack / Strength / Defence / Ranged / Magic / Hitpoints | All on | Per-skill switches, so you can keep e.g. Hitpoints drops and bar visible if you like. |

If you have the XP counter text turned off and only the progress bar showing, the plugin falls back to the last skill that gained XP to decide whether to hide the bar.

## Requirements

- **RuneLite 1.13.10 or newer.**

## Installation

### From the RuneLite Plugin Hub (once accepted)

1. Open RuneLite and click the **Plugin Hub** icon in the sidebar.
2. Search for **Hide Combat XP Drops**.
3. Click **Install**, then make sure the plugin is enabled in the plugin list.

### Local development (Gradle / IntelliJ IDEA)

1. Install **JDK 11 or newer** (for example Eclipse Temurin 11 from https://adoptium.net/temurin/releases/) and, optionally, [IntelliJ IDEA Community Edition](https://www.jetbrains.com/idea/download/).
2. Clone this repository:
   ```
   git clone https://github.com/segmuh/hide-combat-xp-drops.git
   ```
3. **IntelliJ IDEA:** **File > Open**, select the `hide-combat-xp-drops` folder (the one containing `build.gradle`), and let IntelliJ import the Gradle project. Set the Gradle JVM / Project SDK to JDK 11 or newer under **File > Project Structure > Project**.
4. Launch a development copy of RuneLite with the plugin loaded, either by:
   - opening `src/test/java/com/hidecombatxp/HideCombatXpPluginTest.java`, clicking the green arrow next to `main`, and choosing **Run**, or
   - running the Gradle `run` task from a terminal in the project folder:
     ```
     ./gradlew run          # macOS / Linux
     gradlew.bat run        # Windows
     ```
5. Log in (for Jagex accounts, see [Using Jagex Accounts](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts)), open the plugin list, enable **Hide Combat XP Drops**, and test in-game: fight something and check that combat XP drops and the top combat XP bar no longer appear, while Prayer (e.g. burying bones) and skilling drops/bars still show.

To build the plugin jar without launching the client:

```
./gradlew clean build      # jar is written to build/libs/
```

## How it works

- **XP drops:** when the game creates an XP drop it runs the clientscript `XPDROPS_SETDROPSIZE` (996). The plugin listens for `ScriptPreFired` of that script, reads the drop widget id from the int stack (the same hook RuneLite's built-in XP Drop plugin uses), looks at the skill icon sprites on the drop, maps them to `Skill` values, and calls `Widget.setHidden(true)` only if every icon belongs to a selected combat skill. Because the game reuses drop widgets, the plugin remembers which drops it hid and un-hides them if that slot is later used for a visible skill.
- **XP bar/counter:** each frame the plugin reads the skill icon of the in-game XP counter (`InterfaceID.XpDrops.COUNTER_ICON`) and hides the counter and progress bar containers while that skill is a selected combat skill. If the counter icon isn't shown, it falls back to the last skill that gained XP (tracked via `StatChanged`). It only ever un-hides what it hid itself.

## License

BSD 2-Clause. See [LICENSE](LICENSE).
