package com.uimpathway;

import java.util.Arrays;
import java.util.List;
import net.runelite.api.ItemID;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.gameval.VarbitID;
import static com.uimpathway.Upgrade.Category.CAPE;
import static com.uimpathway.Upgrade.Category.DIARY;
import static com.uimpathway.Upgrade.Category.GEAR;
import static com.uimpathway.Upgrade.Category.POH;
import static com.uimpathway.Upgrade.Category.SKILLING;
import static com.uimpathway.Upgrade.Category.STORAGE;
import static com.uimpathway.Upgrade.Category.TRANSPORT;
import static com.uimpathway.Upgrade.Category.UNLOCK;

/**
 * The big-upgrade pathway for a generic Ultimate Ironman, fresh account to
 * max cape. Order and requirements audited against the OSRS Wiki Ultimate
 * Ironman Guide, its Item Management and Construction sub-guides, the UIM
 * Walkthrough Guide to Prifddinas and the PvM Route companion (post-Song of
 * the Elves order: divine pouch, Blue Moon, Royal Titans, bowfa, blowpipe,
 * hasta, Inferno when ready, Slayer, raids).
 *
 * Order traps respected: Ardougne Hard sits in the mid-game, long before
 * grandmaster quests such as The Blood Moon Rises; fairy rings need only
 * Fairytale II started; herb sack comes from Tithe Farm, not Slayer points;
 * elite Void is gated on Western Provinces Hard; Dizana's quiver is late
 * because it has no storage until max cape.
 *
 * Counter seed rates are researched realistic rates (Wiki rates audit,
 * non-sweaty): Prayer 35k XP/h end-to-end to 43 (bone supply is the
 * bottleneck, not the altar), Magic 60k XP/h, GP 110k/h (stealing
 * valuables / wealthy citizens with rogue outfit), Farming 30k XP/h
 * effective (contracts are calendar-gated), Hunter 70k XP/h
 * (birdhouses + rumours); KC/h from Wiki money-making figures
 * discounted for normal gear (gorillas 55, shamans 130, basilisk
 * knights 80, Cerberus 40, Araxxor 35, Gauntlet 5-6 completions).
 * Rune pouch est. 1.9h is computed room by room: 150 Telekinetic at
 * ~260/h + 200 Alchemist at ~300/h + 1,500 Enchantment at Lvl-2/3 +
 * 150 Graveyard at ~500/h. Live session rate blends over the seed.
 *
 * Item detection latches once seen (plugin-side): on a UIM most gear lives
 * in a STASH unit, costume room, looting bag or deathpile, invisible to the
 * client, so every node also has the player's owned toggle.
 */
final class UpgradeData
{
	static final List<Upgrade> UPGRADES = Arrays.asList(
		// ---- Fresh account ----
		Upgrade.b("looting-bag", "Looting bag", STORAGE)
			.why("28 extra tradeable slots in one inventory space. The core UIM storage item everything else builds on.")
			.how("Kill level-1 rats north-east of Ferox Enclave: 1/15 drop at combat 10 or below, 1/3 at combat 50+. Minutes of work; never spend Slayer/LMS points on it.")
			.est(0.5).value(10).item(ItemID.LOOTING_BAG).build(),
		Upgrade.b("ardougne-cloak-1", "Ardougne cloak 1", DIARY)
			.why("Unlimited Monastery teleport: prayer recharge and Ardougne access with no runes or slots spent.")
			.how("Ardougne Easy diary (Biohazard + Rune Mysteries, 5 Thieving), claim cloak 1 from Two-pints in Ardougne market.")
			.est(1).value(7).diary(VarbitID.ARDOUGNE_DIARY_EASY_COMPLETE).build(),
		Upgrade.b("spirit-trees", "Spirit tree network", TRANSPORT)
			.why("Free teleport network at zero inventory cost, for the whole account's life.")
			.how("Tree Gnome Village opens the network; The Grand Tree adds the Gnome Stronghold hub. 2 quests, no items to carry.")
			.est(1).value(7).quest(Quest.TREE_GNOME_VILLAGE).build(),
		Upgrade.b("fairy-rings", "Fairy rings", TRANSPORT)
			.why("The biggest transport unlock in the game. Every later grind routes through it.")
			.how("Start Fairytale II until the Fairy Godfather grants permission. No Magic level is needed for permission; 57 Herblore to start the quest, boostable from 53 with a botanical pie (+4). Carry a dramen staff until Lumbridge Elite.")
			.est(3).value(10).reqSkill(Skill.HERBLORE, 53)
			.varbit(VarbitID.FAIRYRING_PERMISSION, 1).build(),
		Upgrade.b("magic-secateurs", "Magic secateurs", SKILLING)
			.why("+10% herb and allotment yield forever, and +1 herb per herbiboar.")
			.how("Start Fairytale I after Lost City + Nature Spirit; Martin the Master Gardener hands over the secateurs partway through. +10% herb yield, reclaimable if lost.")
			.est(2).value(6).item(ItemID.MAGIC_SECATEURS).build(),
		Upgrade.b("protection-prayers", "43 Prayer — protection prayers", UNLOCK)
			.why("Survival baseline for questing, Slayer and every boss that follows.")
			.how("Quest XP first, then chaos altar: 3.5x bone XP + 50% chance bone survives, so dragon bones average 504 XP each. 43 Prayer = 50,339 XP, about 100 dragon bones from level 1.")
			.est(4).value(8).xp(Skill.PRAYER, 43, 35000).build(),
		Upgrade.b("high-alchemy", "55 Magic — High Level Alchemy", UNLOCK)
			.why("Turns bulky drops into stackable coins anywhere. The UIM guide recommends it early for a reason.")
			.how("Quest XP, then Mage Training Arena for the rune pouch: that grind is roughly 120k Magic XP, most of the 166,636 XP to 55. Splashing gives no pouch and is not the route.")
			.est(4).value(8).xp(Skill.MAGIC, 55, 60000).build(),
		Upgrade.b("first-gp-stack", "First 500k GP stack", UNLOCK)
			.why("Funds the POH, Construction training and shop supplies without stopping to earn mid-grind.")
			.how("Fruit stalls to 50 Thieving (XP, not GP), then wealthy citizens in Varlamore for GP, alching drops on the side. Target 500,000 coins in 1 stack.")
			.est(5).value(7).gp(500_000, 110_000).build(),
		Upgrade.b("rune-pouch", "Rune pouch", STORAGE)
			.why("Three rune types in one slot. Teleports and combat spells stop competing with loot for space.")
			.how("Mage Training Arena only: 150 Telekinetic, 200 Alchemist, 1,500 Enchantment, 150 Graveyard pizazz points. About 1.9 hours at room rates and roughly 120k Magic XP on the way; Slayer points stay saved for the slayer helm and Bigger and Badder.")
			.est(1.9).value(10).reqSkill(Skill.MAGIC, 55).item(ItemID.RUNE_POUCH).build(),
		Upgrade.b("birdhouses", "Birdhouse runs", SKILLING)
			.why("Passive Hunter XP plus nests and seeds every 50 minutes, for years.")
			.how("Bone Voyage (100 kudos) opens Fossil Island. 4 birdhouses, seeded with 10 seeds each, checked every 50 minutes; tiers rise with Hunter/Crafting from 5/5.")
			.est(4).value(7).quest(Quest.BONE_VOYAGE).build(),
		Upgrade.b("costume-room", "Costume room + magic wardrobe", POH)
			.why("Stores graceful, void, outfits and capes. The first real bank a UIM gets.")
			.how("42 Construction: costume room costs 50,000 coins, oak magic wardrobe on top; wardrobe upgrades at 51/60/69/78/87, marble at 96 for unlimited mage sets.")
			.est(3).value(9).reqSkill(Skill.CONSTRUCTION, 42).build(),
		Upgrade.b("stash-units", "STASH units", STORAGE)
			.why("Gear stashed where you use it: clue items and teleports stop living in your inventory.")
			.how("Build at clue locations: beginner 12, easy 27, medium 42, hard 55, elite 77, master 88 Construction (boostable). Each takes 2 planks of its tier + 10 same-metal nails; master also 1 gold leaf. 119 units total.")
			.est(3).value(6).reqSkill(Skill.CONSTRUCTION, 12).build(),
		Upgrade.b("graceful", "Graceful outfit", GEAR)
			.why("-25kg and +30% run-energy regeneration. Every skilling and questing trip gets faster.")
			.how("260 marks of grace at Canifis rooftop (40 Agility): hood 35, top 55, legs 60, gloves 30, boots 40, cape 40. Canifis pays the most marks per hour until Ardougne at 90; Hallowed Sepulchre gives no marks at all.")
			.est(15).value(8).reqSkill(Skill.AGILITY, 40)
			.itemsAll(ItemID.GRACEFUL_HOOD_11851, ItemID.GRACEFUL_CAPE_11853,
				ItemID.GRACEFUL_TOP_11855, ItemID.GRACEFUL_LEGS_11857,
				ItemID.GRACEFUL_GLOVES_11859, ItemID.GRACEFUL_BOOTS_11861).build(),
		Upgrade.b("auto-weed", "Auto-weed", SKILLING)
			.why("Farming patches never weed over again. Permanent, account-wide.")
			.how("50 Tithe Farm points (34 Farming to enter). Buy this first: patches never weed over again.")
			.est(0.6).value(7).reqSkill(Skill.FARMING, 34)
			.varbit(VarbitID.FARMING_BLOCKWEEDS, 1).build(),
		Upgrade.b("seed-box", "Seed box", STORAGE)
			.why("Six seed types in one slot. The seed vault is UIM-blocked; this replaces it.")
			.how("250 Tithe Farm points (34 Farming). Auto-weed + seed box + herb sack = 550 points total, all earned in the same Tithe Farm stay.")
			.est(2.8).value(8).reqSkill(Skill.FARMING, 34).item(ItemID.SEED_BOX).build(),
		Upgrade.b("plank-sack", "Plank sack", STORAGE)
			.why("28 planks in one slot, usable straight from the sack for Construction and the Hallowed Sepulchre.")
			.how("350 carpenter points from Mahogany Homes contracts (beginner 1, novice 20, adept 50, expert 70 Construction). Buy it before outfit pieces: it speeds every contract after it.")
			.est(2).value(6).item(ItemID.PLANK_SACK).build(),
		Upgrade.b("fish-barrel", "Fish barrel + tackle box", STORAGE)
			.why("28 raw fish in one slot; the tackle box holds harpoon and tools and is ghost-storable.")
			.how("Tempoross reward pool from 35 Fishing: fish barrel and tackle box are each 1/400 per reward permit. The 6,000 spirit-flake shop price is bad-luck protection only, not the route.")
			.est(12).value(6).reqSkill(Skill.FISHING, 35)
			.item(ItemID.FISH_BARREL, ItemID.TACKLE_BOX).build(),
		Upgrade.b("coal-bag", "Coal bag", STORAGE)
			.why("27 coal in one slot. Blast Furnace and Smithing trips stop being inventory puzzles.")
			.how("100 golden nuggets from Prospector Percy at Motherlode Mine (30 Mining, unboostable). Nuggets are 3.125% per pay-dirt, so about 3,200 pay-dirt expected.")
			.est(10).value(6).reqSkill(Skill.MINING, 30).item(ItemID.COAL_BAG).build(),
		Upgrade.b("gem-bag", "Gem bag", STORAGE)
			.why("60 of each uncut gem in one slot; the Crafting supply chain fits in a pocket.")
			.how("100 golden nuggets from Motherlode Mine (30 Mining). Shooting Stars do not sell a gem bag — their 300-stardust bag full of gems is a consumable, not this.")
			.est(10).value(6).reqSkill(Skill.MINING, 30).item(ItemID.GEM_BAG).build(),
		Upgrade.b("bolt-pouch", "Bolt pouch", STORAGE)
			.why("Four bolt types in one slot, ghost-storable: an ammo bank that survives death.")
			.how("1,500 coins from Hirko in Keldagrim. Starting The Giant Dwarf is enough — you do not need to finish it.")
			.est(0.5).value(5).item(ItemID.BOLT_POUCH).build(),
		Upgrade.b("explorers-ring-2", "Explorer's ring 2", DIARY)
			.why("Cabbage-port lands by the Falador farm patch: a herb-run leg with no runes.")
			.how("Lumbridge & Draynor Medium diary; claim ring 2 for the cabbage-port to the Falador farm patch.")
			.est(3).value(5).diary(VarbitID.LUMBRIDGE_DIARY_MEDIUM_COMPLETE).build(),

		// ---- Early-mid ----
		Upgrade.b("ardougne-cloak-2", "Ardougne cloak 2", DIARY)
			.why("Three daily farm-patch teleports plus 100 noted pure essence a day.")
			.how("Ardougne Medium diary (51 Magic, 31 Farming, fairy-ring tasks). Cloak 2: 3 farm-patch teleports/day + 100 noted pure essence/day from Cromperty.")
			.est(4).value(7).reqUp("fairy-rings")
			.diary(VarbitID.ARDOUGNE_DIARY_MEDIUM_COMPLETE).build(),
		Upgrade.b("avas-accumulator", "Ava's accumulator", GEAR)
			.why("Ammo recovery and the ranged cape slot until the assembler and quiver.")
			.how("Animal Magnetism (50 Ranged, 18 Slayer, 35 Woodcutting), finish Animal Magnetism at 50 Ranged and Ava gives the accumulator free; upgrading the attractor instead costs 999 coins.")
			.est(3).value(7).reqSkill(Skill.RANGED, 50)
			.reqQuest(Quest.ANIMAL_MAGNETISM).item(ItemID.AVAS_ACCUMULATOR).build(),
		Upgrade.b("dragon-scimitar", "Dragon scimitar", GEAR)
			.why("The melee weapon until hasta, whip or blade. Monkey Madness I also opens Ape Atoll.")
			.how("Monkey Madness I + 60 Attack; buy dragon scimitar from Daga on Ape Atoll for 100,000 coins (monkey form needed to trade until MM2). Competitive alternative: Arkan blade from The Final Dawn (66 Thieving, 52 Runecraft, 52 Fletching, unboostable) saves the 100k.")
			.est(4).value(8).reqSkill(Skill.ATTACK, 60)
			.reqQuest(Quest.MONKEY_MADNESS_I).item(ItemID.DRAGON_SCIMITAR).build(),
		Upgrade.b("herb-sack", "Herb sack", STORAGE)
			.why("30 of each grimy herb in one slot. Herbiboar and Slayer trips stop ending early.")
			.how("250 Tithe Farm points; 58 Herblore required to buy and use it (unboostable). Earn the points alongside auto-weed and the seed box.")
			.est(2.8).value(7).reqSkill(Skill.HERBLORE, 58).item(ItemID.HERB_SACK).build(),
		Upgrade.b("farmers-outfit", "Farmer's outfit", SKILLING)
			.why("+2.5% Farming XP on every patch and contract, wardrobe-storable.")
			.how("400 Tithe Farm points total: strawhat 75, jacket 150, trousers 125, boots 50. Buy after auto-weed, seed box and herb sack (950 points for everything).")
			.est(4.4).value(5).reqSkill(Skill.FARMING, 34).item(ItemID.FARMERS_JACKET).build(),
		Upgrade.b("raiments-of-the-eye", "Raiments of the Eye", SKILLING)
			.why("+60% runes crafted at Guardians of the Rift. Runecraft becomes supply-positive.")
			.how("Temple of the Eye, then 1,350 abyssal pearls at GOTR (27 Runecraft): hat 400, top 350, bottoms 350, boots 250. +60% runes crafted, but no extra Runecraft XP — it is a supply outfit, not an XP outfit.")
			.est(24).value(8).reqSkill(Skill.RUNECRAFT, 27)
			.reqQuest(Quest.TEMPLE_OF_THE_EYE)
			.itemsAll(ItemID.HAT_OF_THE_EYE, ItemID.ROBE_TOP_OF_THE_EYE,
				ItemID.ROBE_BOTTOMS_OF_THE_EYE, ItemID.BOOTS_OF_THE_EYE).build(),
		Upgrade.b("colossal-pouch", "Colossal pouch", STORAGE)
			.why("One pouch slot at maximum essence capacity, scaling to 40 at 85 Runecraft.")
			.how("Abyssal needle drops 1/300 per GOTR reward search — during the 1,350-pearl Raiments grind (about 630 searches) it usually drops, so buy it for 750 pearls only as bad-luck protection after Raiments. 25 Runecraft + 56 Crafting (unboosted), combining all 4 undegraded pouches. Capacity 8 essence at 25 Runecraft to 40 at 85.")
			.est(2).value(7).reqSkill(Skill.CRAFTING, 56).item(ItemID.COLOSSAL_POUCH).build(),
		Upgrade.b("ancient-magicks", "Ancient Magicks", UNLOCK)
			.why("Ice and blood spells: burst Slayer, freeze-and-hit bossing, the DT2 chain later.")
			.how("Desert Treasure I (53 Thieving, 50 Firemaking, 50 Magic, 10 Slayer). Swap at the Digsite altar; ice/blood spells open burst Slayer.")
			.est(6).value(8).quest(Quest.DESERT_TREASURE_I).build(),
		Upgrade.b("barrows-gloves", "Barrows gloves", GEAR)
			.why("Best all-round gloves for most of the game, and the quest chain behind them unlocks half the map.")
			.how("Recipe for Disaster finale (175 quest points, 70 Cooking, Desert Treasure I, Legends' Quest); buy Barrows gloves from Culinaromancer's chest for 130,000 coins.")
			.est(15).value(9).reqQuest(Quest.RECIPE_FOR_DISASTER)
			.item(ItemID.BARROWS_GLOVES).build(),
		Upgrade.b("lunar-spellbook", "Lunar spellbook", UNLOCK)
			.why("Teleports, Cure Me, NPC Contact and the Tan Leather chain. Skilling logistics change completely.")
			.how("Lunar Diplomacy: 65 Magic, 61 Crafting, 60 Mining, 55 Woodcutting, 49 Firemaking, 40 Defence, 5 Herblore. Dream Mentor later adds Spellbook Swap.")
			.est(5).value(8).reqSkill(Skill.MINING, 60).quest(Quest.LUNAR_DIPLOMACY).build(),
		Upgrade.b("arceuus-spellbook", "Arceuus spellbook (full)", UNLOCK)
			.why("Death Charge, thralls and offering spells. Thralls alone are worth it for every boss after.")
			.how("Basic Arceuus book is free from Tyss at the Dark Altar, no quest needed — take it immediately. A Kingdom Divided unlocks the extra 24 spells (Death Charge, thralls, offerings).")
			.est(6).value(8).quest(Quest.A_KINGDOM_DIVIDED).build(),
		Upgrade.b("piety", "Piety", UNLOCK)
			.why("The melee prayer until endgame. Every melee grind after this is faster.")
			.how("King's Ransom + Knight Waves training ground; 70 Prayer + 70 Defence to use Piety. Endgame it is superseded by Zeal (84 Prayer, Fractured Archive) — Piety is the route there, not the final prayer.")
			.est(5).value(8).reqSkill(Skill.PRAYER, 70).reqSkill(Skill.DEFENCE, 70)
			.varbit(VarbitID.PRAYER_PIETY, 1).build(),
		Upgrade.b("slayer-helmet-i", "Slayer helmet (i)", GEAR)
			.why("15% damage and accuracy on task, all styles. The item the whole Slayer grind is built around.")
			.how("400 Slayer points to unlock (55 Crafting to make), imbue with 1 Emir's Arena scroll of imbuing (200 reward points, about 40 minutes, reusable by uncharging) — the efficient route. Alternatives: 1,250,000 NMZ points while training combat, or 500 Soul Wars zeal; hard Combat Achievements later halve NMZ/zeal costs.")
			.est(14).value(9).item(ItemID.SLAYER_HELMET_I).build(),
		Upgrade.b("void-knight", "Void Knight equipment", GEAR)
			.why("Percentage-damage set for ranged and magic training and bossing; storable in the wardrobe.")
			.how("Pest Control only (Soul Wars sells no void): 850 points for top 250 + robe 250 + gloves 150 + helm 200. Needs 42 in 6 combat stats + 22 Prayer; veteran boat at 100 combat pays far faster.")
			.est(7).value(7).item(ItemID.VOID_KNIGHT_TOP).build(),
		Upgrade.b("elite-void", "Elite Void", GEAR)
			.why("Elite ranged/magic void with prayer bonus. Western Hard also unlocks the crystal halberd.")
			.how("Western Provinces Hard diary first, then 400 more Pest Control points (top 200 + robe 200). Total void spend 1,250 points for 1 helm set.")
			.est(3.5).value(7).diary(VarbitID.WESTERN_DIARY_HARD_COMPLETE)
			.item(ItemID.ELITE_VOID_TOP).build(),
		Upgrade.b("fire-cape", "Fire cape", GEAR)
			.why("Melee cape until the Inferno, and the Inferno's entry ticket.")
			.how("Fight Caves: 63 waves to TzTok-Jad. Do it on a TzHaar Slayer task for task XP and helm bonus; protection-prayer switching is the whole Jad fight.")
			.est(3).value(8).item(ItemID.FIRE_CAPE).build(),
		Upgrade.b("imbued-god-cape", "Imbued god cape", GEAR)
			.why("+2% magic damage in the cape slot until endgame capes.")
			.how("Mage Arena II in the Wilderness at 75 Magic: imbue a god cape for +2% magic damage. Bring only what you can lose.")
			.est(2).value(6).reqSkill(Skill.MAGIC, 75)
			.item(ItemID.IMBUED_SARADOMIN_CAPE, ItemID.IMBUED_GUTHIX_CAPE,
				ItemID.IMBUED_ZAMORAK_CAPE).build(),
		Upgrade.b("dragon-defender", "Dragon defender", GEAR)
			.why("Off-hand until the avernic defender, and the base item it is built from.")
			.how("Warriors' Guild cyclopes: entry needs 130 combined Attack+Strength (or 99 in either), tokens from animated armour, 60 Defence to wear. Defender tiers drop in order bronze to dragon.")
			.est(4).value(7).reqSkill(Skill.DEFENCE, 60).item(ItemID.DRAGON_DEFENDER).build(),
		Upgrade.b("fighter-torso", "Fighter torso", GEAR)
			.why("+4 Strength chest piece, storable in the armour case.")
			.how("Barbarian Assault: 375 honour in each of the 4 roles (1,500 total) plus 1 Penance Queen kill, 40 Defence to wear the fighter torso (+4 Strength). About 2.5-4 hours with public teams.")
			.est(3.5).value(6).reqSkill(Skill.DEFENCE, 40).item(ItemID.FIGHTER_TORSO).build(),
		Upgrade.b("imbued-rings", "Imbued rings", GEAR)
			.why("Doubled ring stats. Berserker (i) first, then archers and seers as the styles come online.")
			.how("Base rings from Dagannoth Kings; imbue each with a reusable Emir's Arena scroll (200 reward points) or 650,000 NMZ points while training melee (260 Soul Wars zeal alternative). Berserker (i) first; hard Combat Achievements halve NMZ/zeal costs, so extra rings can wait for them.")
			.est(12).value(7)
			.item(ItemID.BERSERKER_RING_I, ItemID.ARCHERS_RING_I,
				ItemID.SEERS_RING_I, ItemID.WARRIOR_RING_I).build(),

		// ---- Mid ----
		Upgrade.b("ardougne-cloak-3", "Ardougne cloak 3", DIARY)
			.why("Five farm-patch teleports a day, Yanille Watchtower toggle, 150 essence a day, global pickpocket boost.")
			.how("Ardougne Hard diary (70 Farming, 72 Thieving, 66 Magic, Legends' Quest among the tasks). Mid-game diary — do it long before grandmaster quests.")
			.est(8).value(8).diary(VarbitID.ARDOUGNE_DIARY_HARD_COMPLETE).build(),
		Upgrade.b("desert-amulet-3", "Desert amulet 3", DIARY)
			.why("Free carpet rides, Kalphite Lair ropes and the Nardah teleport. Desert Hard also unlocks Zahur's unfinished potions.")
			.how("Desert Hard diary (70 Agility, 68 Smithing/Magic, 65 Slayer among the tasks).")
			.est(8).value(7).diary(VarbitID.DESERT_DIARY_HARD_COMPLETE).build(),
		Upgrade.b("fremennik-boots-3", "Fremennik sea boots 3", DIARY)
			.why("Unlocks the Tan Leather and Recharge Dragonstone lunar spells.")
			.how("Fremennik Hard diary (75 Thieving, 72 Magic among the tasks).")
			.est(8).value(6).reqUp("lunar-spellbook")
			.diary(VarbitID.FREMENNIK_DIARY_HARD_COMPLETE).build(),
		Upgrade.b("radas-blessing-3", "Rada's blessing 3", DIARY)
			.why("Prayer-bonus ammo slot, and the lizardman task chain that leads to the dragon warhammer.")
			.how("Kourend & Kebos Hard diary; claim Rada's blessing 3 and start lizardman tasks toward the dragon warhammer (1/3,000).")
			.est(8).value(6).diary(VarbitID.KOUREND_DIARY_HARD_COMPLETE).build(),
		Upgrade.b("morytania-legs-3", "Morytania legs 3", DIARY)
			.why("Burgh de Rott teleport, noted Barrows runes and the Slime pit shortcut.")
			.how("Morytania Hard diary; claim legs 3 for Burgh de Rott teleport and noted Barrows runes.")
			.est(8).value(6).diary(VarbitID.MORYTANIA_DIARY_HARD_COMPLETE).build(),
		Upgrade.b("farming-contracts", "Hard farming contracts", SKILLING)
			.why("The iron seed supply engine. Hard contracts at 85 Farming feed Herblore for the rest of the account.")
			.how("Farming Guild contracts: easy 45, medium 65, hard 85 Farming. Hard contracts are the seed engine that feeds Herblore for the rest of the account.")
			.est(10).value(7).xp(Skill.FARMING, 85, 30000).build(),
		Upgrade.b("herbiboar", "Herbiboar", SKILLING)
			.why("Herbs plus Hunter and Herblore XP in one activity. Feeds the whole Herblore supply chain.")
			.how("80 Hunter + 31 Herblore + Bone Voyage; track herbiboars on Fossil Island. Magic secateurs add +1 herb per catch; herbs go straight in the herb sack.")
			.est(8).value(7).reqQuest(Quest.BONE_VOYAGE).xp(Skill.HUNTER, 80, 70000).build(),
		Upgrade.b("reagent-pouch", "Reagent pouch", STORAGE)
			.why("26 of each Herblore secondary in one slot.")
			.how("Mastering Mixology: 13,800 mox, 11,200 aga and 15,100 lye resin. Entry is 60 Herblore (unboostable) + Children of the Sun; 81 Herblore unlocks every recipe and the fastest resin rates, so earn it while training Herblore.")
			.est(6).value(6).reqSkill(Skill.HERBLORE, 60).item(ItemID.REAGENT_POUCH).build(),
		Upgrade.b("chugging-barrel", "Chugging barrel", STORAGE)
			.why("Five potions at 100 doses each. Replaces noted potion stacks in every setup.")
			.how("Mastering Mixology: 17,250 mox, 14,000 aga and 18,600 lye resin, sold disassembled. Late-game priority: earn it after the reagent pouch, in the same Herblore training.")
			.est(7).value(7).reqSkill(Skill.HERBLORE, 60).item(ItemID.CHUGGING_BARREL).build(),
		Upgrade.b("poh-portals", "POH portal nexus", POH)
			.why("The house becomes the teleport hub: every portal destination from one room.")
			.how("50 Construction is the portal chamber (100,000 coins); the portal nexus room is 72 Construction (200,000 coins): marble nexus 72 (4 teleports), gilded 82 (8), crystalline 92 (all). Directing a nexus teleport costs 1,000x the spell runes.")
			.est(6).value(8).reqSkill(Skill.CONSTRUCTION, 72).build(),
		Upgrade.b("monkey-madness-2", "Monkey Madness II", UNLOCK)
			.why("Demonic gorillas for zenyte jewellery, maniacal monkeys, and the royal seed pod.")
			.how("Monkey Madness II: 69 Slayer, 70 Crafting, 60 Hunter, 55 Agility, 60 Firemaking, 55 Thieving. Opens demonic gorillas, maniacal monkeys and the royal seed pod.")
			.est(6).value(8).reqSkill(Skill.SLAYER, 69).quest(Quest.MONKEY_MADNESS_II).build(),
		Upgrade.b("royal-seed-pod", "Royal seed pod", TRANSPORT)
			.why("Unlimited Grand Tree teleport in one slot, forever.")
			.how("Monkey Madness II reward: unlimited Grand Tree teleport in 1 slot, no charges.")
			.est(1).value(7).reqQuest(Quest.MONKEY_MADNESS_II).item(ItemID.ROYAL_SEED_POD).build(),
		Upgrade.b("zenyte-jewellery", "Zenyte jewellery", GEAR)
			.why("Torture, anguish, tormented bracelet, suffering: best-in-slot tier neck, bracelet and ring for a long stretch.")
			.how("Zenyte shards from demonic gorillas (about 1/300 per shard, 4 pieces = torture, anguish, tormented bracelet, suffering). Fuse shard + cut onyx at 70 Crafting on the wall of flames (zombie monkey greegree), cut at 89-98 Crafting (torture 98), enchant at 93 Magic (20 soul + 20 blood + 1 cosmic per piece).")
			.est(18).value(8).reqUp("monkey-madness-2")
			.kc(55, "Demonic gorilla")
			.item(ItemID.AMULET_OF_TORTURE, ItemID.NECKLACE_OF_ANGUISH,
				ItemID.TORMENTED_BRACELET, ItemID.RING_OF_SUFFERING_I).build(),
		Upgrade.b("dragon-warhammer", "Dragon warhammer", GEAR)
			.why("Defence-drain special attack. Raid and boss staple for the rest of the account.")
			.how("Dragon warhammer is 1/3,000 from lizardman shamans on task. Kourend & Kebos Hard + lizardman unlock make the grind practical; expect a long dry streak, overlay counts it.")
			.est(50).value(8).reqUp("radas-blessing-3")
			.kc(130, "Lizardman shaman").drop(ItemID.DRAGON_WARHAMMER).build(),
		Upgrade.b("neitiznot-faceguard", "Neitiznot faceguard", GEAR)
			.why("Best melee helm until Torva/Oathplate tier.")
			.how("The Fremennik Exiles (65 Crafting, 60 Slayer/Smithing/Fishing, 55 Runecraft, unboostable), then basilisk jaw from basilisk knights on task (about 1/1,000), combined with helm of Neitiznot at 70 Defence.")
			.est(12).value(7).reqQuest(Quest.THE_FREMENNIK_EXILES)
			.kc(80, "Basilisk Knight").item(ItemID.NEITIZNOT_FACEGUARD).build(),
		Upgrade.b("dragon-slayer-2", "Dragon Slayer II", UNLOCK)
			.why("Vorkath, the Myths' Guild, the wrath altar, and the assembler/ferocious-gloves chain.")
			.how("Dragon Slayer II: 200 quest points, 75 Magic, 70 Smithing, 68 Mining, 62 Crafting, 60 Agility/Thieving/Construction. Opens Vorkath and Myths' Guild.")
			.est(8).value(8).quest(Quest.DRAGON_SLAYER_II).build(),
		Upgrade.b("avas-assembler", "Ava's assembler", GEAR)
			.why("Best ranged cape until Dizana's quiver.")
			.how("Vorkath's head is 1/50, guaranteed by kill 50, but on a UIM usually delay using it until 99 Ranged so it upgrades the ranging cape instead of the accumulator. Assembler itself needs 70 Ranged + Dragon Slayer II.")
			.est(10).value(7).reqUp("avas-accumulator", "dragon-slayer-2")
			.kc(26, "Vorkath").item(ItemID.AVAS_ASSEMBLER).build(),
		Upgrade.b("song-of-the-elves", "Song of the Elves / Prifddinas", UNLOCK)
			.why("Gauntlet, Zalcano, crystal equipment and Prifddinas itself. The UIM foundation milestone.")
			.how("Song of the Elves: 70 Agility, Construction, Farming, Herblore, Hunter, Mining, Smithing and Woodcutting. Opens Prifddinas, Gauntlet, Zalcano and crystal gear.")
			.est(20).value(10).quest(Quest.SONG_OF_THE_ELVES).build(),
		Upgrade.b("explorers-ring-4", "Explorer's ring 4", DIARY)
			.why("Fairy rings with no staff, 30 free alchs a day, seventh Slayer block.")
			.how("Lumbridge & Draynor Elite diary (88 Smithing among the gates). Ring 4: fairy rings with no staff, 30 free alchs/day, 7th Slayer block.")
			.est(12).value(8).reqUp("fairy-rings")
			.diary(VarbitID.LUMBRIDGE_DIARY_ELITE_COMPLETE).build(),
		Upgrade.b("divine-rune-pouch", "Divine rune pouch", STORAGE)
			.why("A fourth rune type in the pouch. Transforms every combat and skilling setup.")
			.how("Thread of Elidinis from entry-mode Tombs of Amascut (Beneath Cursed Sands): 1/10 from the chest, rising to 3/10 by 15 dry completions. Combined at 75 Crafting (boostable). Do it as soon as a team can carry entry mode — 4th rune type beats waiting for the full gear ladder.")
			.est(6).value(10).reqUp("rune-pouch").item(ItemID.DIVINE_RUNE_POUCH).build(),

		// ---- Late-mid: the PvM critical path ----
		Upgrade.b("blue-moon-armour", "Blue Moon armour", GEAR)
			.why("Strong melee/magic armour that stores in a STASH unit. The other Moons sets are inefficient on a UIM.")
			.how("Moons of Peril in Cam Torum, Blue Moon only: chestplate, helm and tassets from the Blue Moon chest. The Blood/Eclipse sets are inefficient on a UIM — do not grind them.")
			.est(15).value(7).kc(9, "Blue Moon").item(ItemID.BLUE_MOON_CHESTPLATE).build(),
		Upgrade.b("deadeye-vigour", "Deadeye + Mystic Vigour", UNLOCK)
			.why("Ranged and magic prayers before Rigour/Augury; they also boost the Gauntlet grind.")
			.how("Royal Titans scrolls: Deadeye from Eldric, Mystic Vigour from Branda, each 1/75 solo. Deadeye needs 62 Prayer, Vigour 63.")
			.est(8).value(7).varbit(VarbitID.PRAYER_DEADEYE_UNLOCKED, 1).build(),
		Upgrade.b("twinflame-staff", "Twinflame staff", GEAR)
			.why("Standard-spellbook powered staff before trident and shadow.")
			.how("Fire crown (Branda) + ice crown (Eldric), each 1/75 solo, combined with 1 battlestaff. 60 Magic to wield.")
			.est(8).value(6).item(ItemID.TWINFLAME_STAFF).build(),
		Upgrade.b("bowfa-crystal", "Bow of Faerdhinen + crystal armour", GEAR)
			.why("Core ranged weapon and armour until twisted bow and Masori. Untradeable: it lives in your inventory, so plan setups around it.")
			.how("Corrupted Gauntlet only: enhanced crystal weapon seed 1/400 per completion and 6 crystal armour seeds at 1/50 each (80 Ranged, 70 Agility, 70 Defence). Normal Gauntlet enhanced seed is 1/2,000 — learning runs only.")
			.est(65).value(10).reqUp("song-of-the-elves")
			.kc(6, "Crystalline Hunllef", "Corrupted Hunllef")
			.item(ItemID.BOW_OF_FAERDHINEN).build(),
		Upgrade.b("blade-of-saeldor", "Blade of Saeldor", GEAR)
			.why("Melee weapon for Slayer and Theatre of Blood without breaking the bowfa down.")
			.how("Second enhanced crystal weapon seed from Corrupted Gauntlet (1/400 per completion), sung for 100 crystal shards at 82 Smithing + 82 Crafting.")
			.est(65).value(7).reqUp("song-of-the-elves")
			.kc(6, "Crystalline Hunllef", "Corrupted Hunllef")
			.item(ItemID.BLADE_OF_SAELDOR).build(),
		Upgrade.b("crystal-tools", "Crystal tools", SKILLING)
			.why("Fastest axe, pickaxe and harpoon. Every gathering skill to 99 gets quicker.")
			.how("Crystal tool seeds from Zalcano at about 1/205 per kill, 3 seeds for axe/pickaxe/harpoon (about 615 kills). Each tool also needs its dragon counterpart + 120 crystal shards, sung at 76 Crafting + 76 Smithing after Song of the Elves.")
			.est(30).value(7).reqUp("song-of-the-elves")
			.item(ItemID.CRYSTAL_PICKAXE, ItemID.CRYSTAL_AXE, ItemID.CRYSTAL_HARPOON).build(),
		Upgrade.b("toxic-blowpipe", "Toxic blowpipe", GEAR)
			.why("Low-defence DPS and a healing special attack. Zulrah also supplies its scales.")
			.how("Tanzanite fang from Zulrah (about 1/512), made into blowpipe at 78 Fletching (boostable), wielded at 75 Ranged. Zulrah scales (drop in stacks) keep it charged — never buy scales as a UIM plan.")
			.est(26).value(8).kc(20, "Zulrah").item(ItemID.TOXIC_BLOWPIPE).build(),
		Upgrade.b("zamorakian-hasta", "Zamorakian hasta", GEAR)
			.why("Stab and crush coverage; later converts into the dragon hunter lance.")
			.how("Zamorakian spear from K'ril Tsutsaroth in God Wars Dungeon (70 Hitpoints + 40 prayer points entry), converted to hasta at Otto's Grotto.")
			.est(9).value(7).kc(20, "K'ril Tsutsaroth").item(ItemID.ZAMORAKIAN_HASTA).build(),
		Upgrade.b("infernal-cape", "Infernal cape", GEAR)
			.why("Best melee cape in the game. Do it when stats and gear are ready, not on a schedule.")
			.how("The Inferno: 69 waves to TzKal-Zuk. Sacrificing 1 fire cape unlocks the Inferno permanently — attempts after that are free. Keep a second cape if you want one to wear. Do it when stats/gear are ready, not on a schedule.")
			.est(20).value(9).reqUp("fire-cape").item(ItemID.INFERNAL_CAPE).build(),
		Upgrade.b("poh-max-hub", "POH max hub", POH)
			.why("Ornate pool, occult altar, ornate jewellery box, crystalline nexus, spirit tree and fairy ring at home: full restore, all teleports, spellbook swap.")
			.how("84 Construction + crystal saw + +5 spicy stew builds the crystalline nexus (92), ornate pool (90) and ornate jewellery box (91). Fairy ring (85) and spirit tree (75 + 83 Farming) are garden plants: stew only, no saw, so separate superior gardens. The combined tree-and-ring (95) needs 90 base with stew.")
			.est(15).value(9).reqSkill(Skill.CONSTRUCTION, 84).build(),
		Upgrade.b("ardougne-cloak-4", "Ardougne cloak 4", DIARY)
			.why("Unlimited farm-patch teleports.")
			.how("Ardougne Elite diary (94 Magic, 91 Cooking/Smithing, 85 Farming among the tasks).")
			.est(15).value(7).diary(VarbitID.ARDOUGNE_DIARY_ELITE_COMPLETE).build(),
		Upgrade.b("desert-amulet-4", "Desert amulet 4", DIARY)
			.why("Unlimited Nardah and Kalphite teleports, desert heat immunity.")
			.how("Desert Elite diary (95 Fletching, 94 Magic, 91 Thieving among the tasks).")
			.est(15).value(6).diary(VarbitID.DESERT_DIARY_ELITE_COMPLETE).build(),
		Upgrade.b("fremennik-boots-4", "Fremennik sea boots 4", DIARY)
			.why("Noted Dagannoth King bones and unlimited Rellekka teleports.")
			.how("Fremennik Elite diary (83 Slayer, 82 Runecraft, all Dagannoth Kings and God Wars generals among the tasks).")
			.est(20).value(6).diary(VarbitID.FREMENNIK_DIARY_ELITE_COMPLETE).build(),
		Upgrade.b("silklined-herb-sack", "Silklined herb sack", STORAGE)
			.why("100 of each grimy herb instead of 30.")
			.how("Pristine spider silk is 1/50 from Sarachnis (not Araxxor). Combine it with the herb sack: capacity 30 to 100 of each grimy herb, no extra level needed.")
			.est(4).value(6).reqUp("herb-sack").kc(40, "Sarachnis")
			.item(ItemID.SILKLINED_HERB_SACK).build(),
		Upgrade.b("master-scroll-book", "Master scroll book", STORAGE)
			.why("Every teleport scroll in one slot.")
			.how("Incidental Treasure Trails reward: any non-beginner casket can roll it instead of a teleport scroll (about 1/333 master, 1/355 elite, 1/374 Entrana easy/medium). Do clues you would do anyway; never grind clues just for this.")
			.est(10).value(6).item(ItemID.MASTER_SCROLL_BOOK).build(),

		// ---- Late: Slayer and raids entry ----
		Upgrade.b("abyssal-whip", "Abyssal whip", GEAR)
			.why("Melee training and Slayer weapon; STASH-storable.")
			.how("Abyssal whip is 1/512 from abyssal demons at 85 Slayer, 70 Attack to wield. About 512 kills expected on task.")
			.est(8).value(7).reqSkill(Skill.SLAYER, 85)
			.kc(200, "Abyssal demon").drop(ItemID.ABYSSAL_WHIP).build(),
		Upgrade.b("trident-of-the-seas", "Trident of the seas", GEAR)
			.why("Powered staff until Tumeken's shadow or the Eye of Ayak. The swamp upgrade comes from Zulrah's magic fang.")
			.how("Uncharged trident: 1/200 from cave kraken, 1/512 from Kraken boss, at 87 Slayer. Cave kraken is the faster trident; Kraken also drops the tentacle (1/400).")
			.est(8).value(7).reqSkill(Skill.SLAYER, 87)
			.kc(135, "Cave kraken", "Kraken").drop(ItemID.TRIDENT_OF_THE_SEAS).build(),
		Upgrade.b("cerberus-boots", "Cerberus boots", GEAR)
			.why("Primordial, pegasian and eternal boots: best-in-slot until Avernic treads.")
			.how("Cerberus at 91 Slayer: primordial/pegasian/eternal crystals about 1/520 each, combined with dragon/ranger/infinity boot bases.")
			.est(36).value(7).reqSkill(Skill.SLAYER, 91)
			.kc(40, "Cerberus")
			.item(ItemID.PRIMORDIAL_BOOTS, ItemID.PEGASIAN_BOOTS, ItemID.ETERNAL_BOOTS).build(),
		Upgrade.b("occult-necklace", "Occult necklace", GEAR)
			.why("Magic damage neck slot for every magic setup after it.")
			.how("Occult necklace: 1/512 from smoke devils, 1/350 from Thermonuclear smoke devil, at 93 Slayer on task. Boss is the better rate.")
			.est(8).value(7).reqSkill(Skill.SLAYER, 93)
			.kc(70, "Smoke devil", "Thermonuclear smoke devil")
			.drop(ItemID.OCCULT_NECKLACE).build(),
		Upgrade.b("dragon-hunter-lance", "Dragon hunter lance + ferocious gloves", GEAR)
			.why("Anti-dragon best-in-slot; ferocious gloves replace Barrows gloves for melee.")
			.how("Alchemical Hydra at 95 Slayer: hydra's claw 1/1,001 onto the hasta for the lance, hydra leather 1/514 for ferocious gloves (Dragon Slayer II).")
			.est(50).value(8).reqSkill(Skill.SLAYER, 95).reqUp("zamorakian-hasta")
			.kc(23, "Alchemical Hydra")
			.item(ItemID.DRAGON_HUNTER_LANCE, ItemID.FEROCIOUS_GLOVES).build(),
		Upgrade.b("emberlight", "Emberlight", GEAR)
			.why("Demonbane melee weapon; the Yama enabler.")
			.how("Tormented synapses from Tormented Demons (While Guthix Sleeps chain): charge Darklight into Arclight, then Emberlight at 74 Smithing. Burning claw from the same boss is 1/501.")
			.est(20).value(7).kc(50, "Tormented Demon").item(ItemID.EMBERLIGHT).build(),
		Upgrade.b("amulet-of-rancour", "Amulet of rancour / noxious halberd", GEAR)
			.why("Melee neck and halberd upgrades from the same boss.")
			.how("Araxxor at 92 Slayer: araxyte fang (1/600) + amulet of torture makes amulet of rancour at 86 Crafting; noxious halberd pieces are 1/600 each (any piece 1/200).")
			.est(25).value(7).reqSkill(Skill.SLAYER, 92)
			.kc(35, "Araxxor")
			.item(ItemID.AMULET_OF_RANCOUR, ItemID.NOXIOUS_HALBERD).build(),
		Upgrade.b("preserve", "Preserve", UNLOCK)
			.why("Boosts last 20% longer, at zero inventory cost.")
			.how("Torn prayer scroll from Chambers of Xeric, read at 55 Prayer: Preserve makes boosts last 20% longer. Arrives during the Rigour/Augury grind.")
			.est(15).value(6).varbit(VarbitID.PRAYER_PRESERVE_UNLOCKED, 1).build(),
		Upgrade.b("rigour-augury", "Rigour + Augury", UNLOCK)
			.why("Endgame ranged and magic prayers.")
			.how("Dexterous scroll (Rigour: 74 Prayer + 70 Defence) and arcane scroll (Augury: 77 Prayer + 70 Defence) from Chambers of Xeric. Dozens of raids expected.")
			.est(40).value(9).varbit(VarbitID.PRAYER_RIGOUR_UNLOCKED, 1).build(),
		Upgrade.b("avernic-defender", "Avernic defender", GEAR)
			.why("Best off-hand in the game, built on the dragon defender.")
			.how("Avernic hilt from Theatre of Blood, attached to your dragon defender. Raid unique — dozens of raids expected.")
			.est(40).value(8).reqUp("dragon-defender").item(ItemID.AVERNIC_DEFENDER).build(),
		Upgrade.b("osmumtens-fang", "Osmumten's fang", GEAR)
			.why("Accurate stab weapon; the raid melee core.")
			.how("Osmumten's fang, Tombs of Amascut unique, 82 Attack to wield. Normal/expert invocation runs, not entry mode.")
			.est(30).value(8).kc(2, "Tombs of Amascut").item(ItemID.OSMUMTENS_FANG).build(),
		Upgrade.b("lightbearer", "Lightbearer", GEAR)
			.why("Special-attack regeneration ring; changes bossing rotations.")
			.how("Lightbearer ring, Tombs of Amascut unique from the same chest as fang/shadow. Doubles special-attack regeneration.")
			.est(30).value(7).kc(2, "Tombs of Amascut").item(ItemID.LIGHTBEARER).build(),
		Upgrade.b("dt2-rings", "Desert Treasure II rings", GEAR)
			.why("Ultor, Magus, Venator and Bellator rings, plus virtus and the soulreaper axe behind the same quest.")
			.how("Desert Treasure II, then 4 bosses: Vardorvis (Ultor), Duke Sucellus (Magus), Leviathan (Venator), Whisperer (Bellator). Each ring a boss unique.")
			.est(40).value(8).reqQuest(Quest.DESERT_TREASURE_II__THE_FALLEN_EMPIRE)
			.item(ItemID.ULTOR_RING, ItemID.MAGUS_RING,
				ItemID.VENATOR_RING, ItemID.BELLATOR_RING).build(),
		Upgrade.b("oathplate", "Oathplate armour", GEAR)
			.why("Melee armour set plus the rite of vile transference upgrade to Death Charge.")
			.how("Yama drops (A Kingdom Divided access, Emberlight recommended): oathplate helm/chest/legs, a few hundred kills for the set.")
			.est(40).value(7).reqUp("arceuus-spellbook").kc(10, "Yama")
			.item(ItemID.OATHPLATE_CHEST).build(),
		Upgrade.b("mokhaiotl-rewards", "Eye of Ayak / confliction gauntlets / Avernic treads", GEAR)
			.why("Endgame magic weapon, gloves and boots from one boss.")
			.how("Doom of Mokhaiotl uniques: Eye of Ayak, confliction gauntlets, Avernic treads. Deeper floors, better rates; a few hundred kills.")
			.est(40).value(7).kc(5, "Doom of Mokhaiotl")
			.item(ItemID.EYE_OF_AYAK, ItemID.CONFLICTION_GAUNTLETS, ItemID.AVERNIC_TREADS).build(),

		// ---- Endgame / max ----
		Upgrade.b("dizanas-quiver", "Dizana's quiver", GEAR)
			.why("Best ranged cape — but it has no storage until max cape, so it taxes every inventory. Late on purpose.")
			.how("Fortis Colosseum: clear waves 1-12 and beat Sol Heredit (Children of the Sun; 75 Ranged to wear). Dozens of attempts to first clear is normal.")
			.est(30).value(8).item(ItemID.DIZANAS_QUIVER).build(),
		Upgrade.b("scythe-of-vitur", "Scythe of vitur", GEAR)
			.why("Multi-hit melee best-in-slot.")
			.how("Scythe of vitur, Theatre of Blood unique, 80 Attack + 90 Strength to wield. Dozens of raids expected.")
			.est(60).value(9).kc(2, "Theatre of Blood").item(ItemID.SCYTHE_OF_VITUR).build(),
		Upgrade.b("twisted-bow", "Twisted bow", GEAR)
			.why("Ranged best-in-slot against high-magic targets.")
			.how("Twisted bow, Chambers of Xeric unique, 85 Ranged to wield. Same chest as Rigour/Augury and ancestral.")
			.est(60).value(9).kc(2, "Chambers of Xeric").item(ItemID.TWISTED_BOW).build(),
		Upgrade.b("tumekens-shadow", "Tumeken's shadow", GEAR)
			.why("Magic best-in-slot.")
			.how("Tumeken's shadow, Tombs of Amascut unique at higher invocations, 85 Magic to wield. Rarest ToA unique.")
			.est(60).value(9).kc(2, "Tombs of Amascut").item(ItemID.TUMEKENS_SHADOW).build(),
		Upgrade.b("endgame-armour", "Masori / ancestral / Torva", GEAR)
			.why("Endgame armour sets. Each one is also a storage decision on a UIM.")
			.how("Masori (Tombs of Amascut), ancestral (Chambers of Xeric), Torva (Nex): every piece a raid/boss unique, dozens of raids per set.")
			.est(80).value(8)
			.item(ItemID.MASORI_BODY_F, ItemID.ANCESTRAL_ROBE_TOP, ItemID.TORVA_PLATEBODY).build(),
		Upgrade.b("quest-cape", "Quest point cape", CAPE)
			.why("Unlimited Legends' Guild teleport next to a fairy ring. Re-locks whenever a new quest releases.")
			.how("Complete every quest, then buy the quest point cape from the Wise Old Man in Draynor for 99,000 coins. Re-locks on each new quest release.")
			.est(60).value(8).item(ItemID.QUEST_POINT_CAPE).build(),
		Upgrade.b("diary-cape", "Achievement diary cape", CAPE)
			.why("All twelve diaries, all tiers. Trims the quest cape.")
			.how("All 12 diaries x 4 tiers = 48 completions, then buy the diary cape from Twiggy O'Korn in Draynor for 99,000 coins. Elite gates run to 95+ skills; finish elites during the max grind.")
			.est(80).value(7).item(ItemID.ACHIEVEMENT_DIARY_CAPE).build(),
		Upgrade.b("max-cape", "Max cape", CAPE)
			.why("99 in all 24 skills. Every cape perk combined, and the storage answer for Dizana's quiver.")
			.how("99 in all 24 skills = 2,376 total level, then buy max cape from Mac west of the Warriors' Guild for 2,376,000 coins. Every cape perk combined, and storage for Dizana's quiver.")
			.est(500).value(10).totalLevel(2376).item(ItemID.MAX_CAPE).build()
	);

	private UpgradeData()
	{
	}
}
