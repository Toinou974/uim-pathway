# UIM Pathway

A RuneLite companion for Ultimate Ironman accounts, from a fresh level 3 to
max cape. The plan is built around the **big upgrades** — storage,
transport, gear, spellbook and prayer unlocks, diary rewards, POH
milestones and capes — in an order audited against the OSRS Wiki Ultimate
Ironman guides. Anyone making a UIM can follow it.

## What it does

- **Your upgrades, detected.** What you already have is read from your
  account: quest states, diary varbits, skill levels, unlock varbits
  (fairy rings, auto-weed, prayers), and items seen in your inventory,
  equipment or looting bag (latched once seen, since most UIM gear lives
  in a STASH unit, costume room or deathpile). Anything detection misses
  can be toggled by hand, per account. Unlocked upgrades can be shown or
  hidden.
- **You choose the goal.** Click a node on the pathway or search. The
  overlay then counts whatever that goal counts, automatically:
  - XP goals: XP left, units left where they apply (laps, runs), ETA
  - GP goals: coin stack, session gain, GP/hour, ETA
  - Kill goals: session KC, dry streak, KC/hour
  - Drop goals: detected the moment the item lands
  - Quest/diary goals: live state and missing requirements

  The ETA shows a number from the first second — seeded from a typical
  rate or your saved learned rate — and blends to your live session rate,
  with breaks paused. The overlay shows only goal + counter + ETA. When
  your chosen goal completes, the next pathway goal is set automatically;
  you can override it any time.
- **Pathway panel.** A winding pathway window around your current goal
  (completed green, current highlighted), an Upgrades tab grouped by
  category with owned toggles, and an Advisor28 tab.
- **"?" step-by-step guides.** All 99 goals have a hand-written ? guide:
  sequenced, UIM-specific steps with exact numbers — point costs per
  room/currency, quantities to bring, level requirements, prices and
  drop rates — so nothing needs looking up. Where the client exposes a
  currency (Tithe Farm points, Slayer points, Mixology resin, marks,
  nuggets, pearls, levels, coins), the step shows live current / target /
  remaining with a progress bar. Guides adapt to your actual account:
  supply steps check your live inventory and insert an exact
  "get N more" obtain step (UIM-real sources only — prayer potions are
  made, never bought) or name an owned alternative, and travel steps
  name your best unlocked transport. Items, NPCs and objects are
  highlighted while the guide is open, **Bring me there** gives a hint
  arrow, world map marker and distance/direction (clears on arrival),
  steps auto-advance where detection allows, and an inventory-juggling
  advisor works out the exact drop → process → pick-up sequence from
  your live inventory. Guides, highlights and juggling advice appear
  only when you ask for them. One highlight colour system everywhere:
  gold = use now, orange = drop to juggle, green = click/talk,
  blue tile = stand here. Methods are the best normal UIM methods —
  no tick manipulation.
- **Advisor28 — "Ask Advisor28".** One best next upgrade, with
  unlock-chain reasoning, from your stats, quests, inventory and unlocked
  upgrades. Ready birdhouse runs and herb patches are factored in.
  Deterministic rules over the upgrade graph — no network calls.
- **Death risk.** An estimate of what you would keep and lose dying where
  you stand (Protect Item included), and death-pile tracking with a
  Bring-me-there arrow back to it. Labelled as an estimate: container
  contents and Wilderness rules differ.

## Compliance

Read-only. No automation, no input simulation, no menu manipulation, no
network calls, no third-party dependencies. Highlights, hint arrows and
instructions only.

## Pathway order

Fresh-account storage and transport first (looting bag, fairy rings, rune
pouch), early-mid gear and spellbooks, mid-game diaries (Ardougne Hard is
a mid-game diary, long before grandmaster quests), Song of the Elves and
the divine rune pouch, the PvM critical path (Blue Moon, Royal Titans
prayers, bow of Faerdhinen, blowpipe, hasta, Inferno when ready), Slayer
unlocks, raids, and finally quest cape, diary cape and max cape.
Dizana's quiver sits late on purpose: it has no storage until max cape.

## Building

Java 11, standard Plugin Hub build. `./gradlew build` compiles and runs
the unit tests (upgrade-graph integrity, Advisor28 scoring on synthetic
accounts, counter and juggling slot math, guide exact-numbers/adaptation audit,
death-risk split).
