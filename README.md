# UIM Pathway

A RuneLite plugin for Ultimate Ironman progression: a minimal current-goal
overlay on screen, with the explanation in the sidebar panel.

## What it does

- **Overlay (main feature):** only the current goal, live progress toward it,
  and an ETA. Example: `56 Agility for Regicide` /
  `Agility 53/56 - 46,592 XP left` / `~2h 45m at 17.0k XP/h`.
  No explanations, no next-goal line.
- **Current goal is automatic:** the first incomplete goal on a 190-goal
  Road to Max pathway. Completion is read from live game state - skill
  levels/XP, quest states, achievement diary varbits, quest points and total
  level. Item/other goals are ticked manually in the panel and saved per
  RuneScape account profile.
- **ETA from the first second, constantly updated:** the rate starts from
  your saved XP/hour for that skill from previous sessions, or a typical
  rate for the goal's method from the pathway data (conservative ends of
  OSRS Wiki training-guide ranges, e.g. Canifis rooftops, Guardians of the
  Rift, Giants' Foundry). As XP comes in it blends to your live session
  rate, smoothed so it does not jitter, with breaks paused (gaps over two
  minutes only count two minutes). The learned rate is saved per account, so
  the next login starts from your real rate. Non-XP goals show no ETA.
- **Sidebar panel:** why you are doing the current goal, what comes next,
  smaller steps between big goals, a "can do now" list and an "almost
  there" list with exact missing requirements, next goals, search, and
  manual tick checkboxes. One line shows the ETA rate basis.

## Pathway order

The 190 goals are ordered by audit against the OSRS Wiki Ultimate Ironman
Walkthrough Guide to Prifddinas, the Optimal quest guide/Ironman, and
diary/quest requirement pages: prerequisites before the goals that need
them, diaries as early as their requirements allow, Grandmasters by real
requirement. Notable placements: fairy rings before the 60 Ranged grind,
dark Graceful after the combat quests, A Kingdom Divided before Barrows
gloves, Sins of the Father when its requirements are met, Ardougne
Medium to Hard at step 92 (after Raiments of the Eye, when 72 Thieving /
65 Runecraft / 70 Farming / 68 Smithing / Mourning's End Part II are met),
Desert Hard after 69 Slayer, Fremennik Exiles after 77 Runecraft, and
The Blood Moon Rises at step 127 with the other Grandmasters. Lunar
Diplomacy's hidden 60 Mining gate is an explicit requirement.

## Compliance

Read-only. No automation, no input simulation, no menu manipulation, no
network calls. It only reads game state and draws an overlay/panel.

## Configuration

- Show current goal overlay (default on)
- Show progress in overlay (default on)
- Show ETA in overlay (default on)

## Building / local development

Requires JDK 11+ (Java 11 target).

```sh
./gradlew build
./gradlew run   # dev client with the plugin loaded; log in via the
                # RuneLite "Using Jagex Accounts" developer flow
```

Note: sideloaded/developer-mode plugins do not load through the Jagex
Launcher. For daily play this plugin is meant to be installed from the
Plugin Hub.

## Plugin Hub submission (once GitHub access is sorted)

1. Create a new GitHub account (the original account's 2FA was lost) and a
   **public** repository, e.g. `uim-pathway`, and push this project to it.
   Set `author=` in `runelite-plugin.properties` to that GitHub username.
2. Fork `runelite/plugin-hub`, add a file `plugins/uim-pathway` containing:
   ```
   repository=https://github.com/<username>/uim-pathway.git
   commit=<full commit hash to release>
   ```
3. Open a pull request to `runelite/plugin-hub`. CI builds the plugin;
   reviewers check it against the Plugin Hub rules. Address review comments
   by pushing new commits and updating the `commit=` hash in the PR.
4. After merge, install it in RuneLite via Configuration -> Plugin Hub ->
   search "UIM Pathway". Updates ship the same way: push, then PR the new
   commit hash to plugin-hub.

## License

BSD 2-Clause. See [LICENSE](LICENSE).
