package com.uimpathway;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.ItemID;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.gameval.VarbitID;

/**
 * Step-by-step "?" guides. Hand-written, concrete and UIM-specific for the
 * goals where sequence matters (storage, transport, diary and gear unlocks
 * through the mid-game, plus the big late unlocks). Goals without a
 * hand-written guide get a generated guide from their prerequisites,
 * how-to and counter target — honest basic guidance, clearly shorter.
 *
 * Highlights and juggling advice appear only while a guide is open.
 */
final class GuideData
{
	private static final Map<String, List<GuideStep>> GUIDES = new HashMap<>();

	static
	{
		put("looting-bag",
			step("Bring nothing you cannot lose. Go to the level-1 rats just north-east of Ferox Enclave in the Wilderness.")
				.at(3133, 3641, "Rats north-east of Ferox Enclave").npc("Rat").build(),
			step("Kill rats until the looting bag drops: 1/15 per kill at combat level 10 or below, rising to 1/3 at combat 50+. Expect under 15 kills, a few minutes. Do not spend Slayer or LMS points on this.")
				.doneWhenItem(ItemID.LOOTING_BAG).build(),
			step("Tradeable loot goes in the bag in the Wilderness; withdraw it anywhere. It holds 28 items in 1 slot.").build());
		put("ardougne-cloak-1",
			step("Finish the Ardougne Easy diary tasks: Biohazard and Rune Mysteries quests, 5 Thieving, and the Ardougne-area tasks.")
				.at(2661, 3310, "Ardougne market").build(),
			step("Claim the cloak from Two-pints in Ardougne market.")
				.npc("Two-pints").build(),
			step("Use the cloak's Monastery teleport whenever prayer runs low — it costs no runes and no slots.").build());
		put("spirit-trees",
			step("Complete Tree Gnome Village (no skill requirements). The spirit tree network opens as soon as the quest ends: 1 quest, 0 items to carry forever.")
				.at(2545, 3169, "Tree Gnome Village").doneWhenQuest(Quest.TREE_GNOME_VILLAGE).build(),
			step("Complete The Grand Tree as well (25 Agility): it adds the Gnome Stronghold departure point, the hub of the network.")
				.at(2465, 3485, "Gnome Stronghold").doneWhenQuest(Quest.THE_GRAND_TREE).build());
		put("fairy-rings",
			step("Start Fairytale I, then Fairytale II. Starting Fairytale II needs 57 Herblore (boostable, e.g. botanical pie +4) — there is no Magic requirement for ring permission.")
				.doneWhenLevel(Skill.HERBLORE, 57).targetLevel(Skill.HERBLORE, 57).build(),
			step("In Fairytale II, talk to the Fairy Godfather in Zanaris and get permission to use the rings. You do not need to finish the quest.")
				.at(2412, 4434, "Zanaris fairy ring").npc("Fairy Godfather").build(),
			step("Carry a dramen staff (from Lost City) or lunar staff: rings need one wielded until Lumbridge & Draynor Elite diary removes the staff requirement.")
				.items(ItemID.DRAMEN_STAFF).build());
		put("magic-secateurs",
			step("Complete Lost City and Nature Spirit, then start Fairytale I.")
				.doneWhenQuest(Quest.NATURE_SPIRIT).build(),
			step("Follow Fairytale I until Martin the Master Gardener gives you the magic secateurs.")
				.at(3079, 3253, "Draynor Village market").npc("Martin the Master Gardener")
				.doneWhenItem(ItemID.MAGIC_SECATEURS).build(),
			step("Wield them for every herb and allotment harvest: +10% yield, and +1 herb per herbiboar.").build());
		put("protection-prayers",
			step("Quest Prayer XP first: The Restless Ghost, Priest in Peril, Recruitment Drive and Holy Grail give 14,531 XP, reaching 30 Prayer. 43 Prayer = 50,339 XP total.")
				.doneWhenQuest(Quest.PRIEST_IN_PERIL).build(),
			step("Safespot blue dragons in Taverley Dungeon for dragon bones, deathpile everything except bones, offer at the chaos altar in level 38 Wilderness: 3.5x bone XP plus a 50% chance the bone is not consumed, so a dragon bone averages 504 XP — about 46 bones from 37 Prayer, about 100 from level 1. Ensouled heads are passive Slayer XP later, not the early route. Bring 1 inventory of bones, nothing you cannot lose, and a teleport out.")
				.at(2940, 3820, "Chaos altar").doneWhenLevel(Skill.PRAYER, 43)
				.targetLevel(Skill.PRAYER, 43).build());
		put("high-alchemy",
			step("Train Magic to 55 (166,636 XP). Quest XP first, then the Mage Training Arena rooms for the rune pouch — that grind alone is roughly 120k Magic XP, most of the way here. Splashing is slow and gives no pouch; it is not the route.")
				.doneWhenLevel(Skill.MAGIC, 55).targetLevel(Skill.MAGIC, 55).build(),
			step("High Level Alchemy costs 1 nature + 5 fire runes per cast (fire staff covers fire). From now on alch bulky drops on the spot; coins stack in 1 slot.").build());
		put("first-gp-stack",
			step("Take the 10,000 coins from Stronghold of Security first. Train Thieving on fruit stalls in Hosidius to 50 (XP only, about 0 GP/h), get the rogue outfit at 50 Thieving + 50 Agility (doubles pickpocket loot), then pickpocket wealthy citizens / steal valuables in Varlamore: about 90,000-110,000 GP/h with rogue outfit. Keep coin pouches opened so coins stack.")
				.at(1747, 3609, "Hosidius fruit stalls").doneWhenLevel(Skill.THIEVING, 50)
				.targetLevel(Skill.THIEVING, 50).build(),
			step("Alch valuable drops as they come and grow the carried stack to 500,000 coins. That funds the house (1,000), costume room (50,000) and early Construction without stopping to earn mid-grind.")
				.needsSlots(2, "alch the drop and keep the coins")
				.targetCoins(500_000).build());
		put("rune-pouch",
			step("Why MTA: 150 Telekinetic + 200 Alchemist + 1,500 Enchantment + 150 Graveyard pizazz points, about 1.9 hours total, and roughly 120k Magic XP earned on the way. Slayer points are never spent here — they are for the slayer helm (400) and Bigger and Badder (150). Bring about 270 law, 720 nature and 700 cosmic runes, plus elemental staves (air, fire, mud) so you spend no elemental runes.")
				.at(3363, 3318, "Mage Training Arena")
				.needsSupply(ItemID.NATURE_RUNE, 720, "nature runes",
					"Source them from shop runs (Ali Morrisane after The Feud), GOTR or drops before starting; the arena bank chest upstairs holds your stacks.")
				.build(),
			step("Room 1, Enchanting Chamber (7 Magic): enchant the shapes on the floor with your best enchant spell — Lvl-2 at 27 Magic, Lvl-3 at 49. Points equal the spell level, doubled on dragonstones. Target 1,500 points: about 680 casts at Lvl-2 or 455 at Lvl-3, roughly 20-30 minutes. Deposit orbs in the hole; every 20 orbs returns 3 cosmic runes.")
				.needsSlots(6, "enchant the shapes and deposit the orbs").build(),
			step("Room 2, Telekinetic Theatre (33 Magic): cast Telekinetic Grab (1 law + 1 air, air staff covers air) to slide the statue through the maze. Each maze = 2 points + 250 Magic XP; every 5 mazes in a row adds 8 points, 1,000 XP and 10 law runes back. Target 150 points = about 42 mazes, about 260 law runes, roughly 35 minutes at 70-80 mazes/hour.")
				.items(ItemID.LAW_RUNE).build(),
			step("Room 3, Creature Graveyard (15 Magic): pick up bones, cast Bones to Bananas (1 nature + 2 earth + 2 water; mud battlestaff covers earth/water), deposit bananas in the chute. 16 bananas = 1 point. Target 150 points = 2,400 bananas, about 120 casts and 120 nature runes, roughly 20 minutes. Eat bananas if falling bones hurt you.")
				.needsSlots(10, "convert the bones and deposit the bananas").build(),
			step("Room 4, Alchemists' Playground (55 Magic for High Level Alchemy): search cupboards, alch only the item currently worth 30 coins (values rotate every minute), deposit coins in the box. 100 coins deposited = 1 point, and you keep 10 real coins per point. Target 200 points = 20,000 coins deposited, about 667 alchs and 667 nature runes (fire staff covers the 5 fire runes), roughly 40 minutes. Do not bring your own coins in.")
				.items(ItemID.NATURE_RUNE).build(),
			step("Buy the rune pouch from the Rewards Guardian upstairs for exactly 150 Telekinetic, 200 Alchemist, 1,500 Enchantment and 150 Graveyard points. Check your four totals on the lobby board / progress hat before buying.")
				.npc("Rewards Guardian").doneWhenItem(ItemID.RUNE_POUCH).build(),
			step("Load it with teleport runes first (law/air/fire or nature/astral). It holds 16,000 of each of 3 rune types in 1 slot.").build());
		put("birdhouses",
			step("Get 100 kudos at the Varrock Museum (Dig Site chain), then complete Bone Voyage to reach Fossil Island.")
				.doneWhenQuest(Quest.BONE_VOYAGE).build(),
			step("Build birdhouses at the 4 Fossil Island spots (5 Hunter + 5 Crafting for basic, better logs as you level), seed each with 10 seeds, and check back every 50 minutes. Each run is passive Hunter XP plus nests and seeds; Advisor28 tracks the 50-minute timer.")
				.at(3763, 3862, "Fossil Island birdhouses").object("Birdhouse").build());
		put("costume-room",
			step("Train Construction to 42. Mahogany Homes contracts and oak furniture are the normal route; bring planks in the plank sack once you have it.")
				.doneWhenLevel(Skill.CONSTRUCTION, 42).targetLevel(Skill.CONSTRUCTION, 42).build(),
			step("Buy a house (Rimmington portal is the usual start, 1,000 coins), build a costume room for 50,000 coins, then an oak magic wardrobe inside it.")
				.at(2953, 3225, "Rimmington house portal").object("Portal").build(),
			step("Store graceful, void, outfits and capes in the wardrobe. Upgrade it at 51 (carved oak), 60 (teak), 69 (carved teak), 78 (mahogany), 87 (gilded) and 96 (marble, unlimited mage sets) Construction as your sets grow.").build());
		put("stash-units",
			step("Build STASH units at clue locations as Construction allows (boostable): beginner 12 (3 units), easy 27 (31), medium 42 (25), hard 55 (16), elite 77 (19), master 88 (25) — 119 total. Each unit: hammer + saw + 10 same-metal nails + 2 planks (oak at medium, teak at hard, mahogany at elite/master; master also 1 gold leaf). Dragon nails do not work.")
				.doneWhenLevel(Skill.CONSTRUCTION, 12).targetLevel(Skill.CONSTRUCTION, 12).build(),
			step("Fill each unit with its exact clue items. Gear you only need in one place stops travelling with you.")
				.needsSlots(3, "fill the STASH unit").build());
		put("graceful",
			step("Run Canifis rooftop course from 40 Agility. It pays the most marks per hour until Ardougne at 90 Agility, and Canifis marks are not reduced for being over-levelled. Full set = 260 marks: hood 35, top 55, legs 60, gloves 30, boots 40, cape 40.")
				.at(3505, 3485, "Canifis rooftop course").doneWhenLevel(Skill.AGILITY, 40)
				.targetLevel(Skill.AGILITY, 40).build(),
			step("Keep lapping until you hold 260 marks of grace. Expect roughly 13-16 marks/hour at 40-50 Agility, about 13-16 hours from 40 Agility, ending around 54-59 Agility. Seers' Village at 60 Agility is the competitive branch if Agility XP matters more (75-90% of the marks, far more XP); Canifis wins for graceful ASAP. Buy top (55) and legs (60) first if you want the weight reduction early. Hallowed Sepulchre gives zero marks — it is not a graceful route.")
				.targetItem("Marks of grace held", ItemID.MARK_OF_GRACE, 260).build(),
			step("Buy all 6 pieces from Grace in the Rogues' Den for 260 marks total, then store the set in the costume room wardrobe when not wearing it.")
				.at(3049, 4975, "Rogues' Den").npc("Grace").build());
		put("auto-weed",
			step("Get 34 Farming, then go to Tithe Farm in Hosidius. Bring a seed dibber, spade, watering cans and Gricoller's seeds (buy from Farmer Gricoller).")
				.at(1804, 3504, "Tithe Farm").doneWhenLevel(Skill.FARMING, 34)
				.targetLevel(Skill.FARMING, 34).build(),
			step("Plant, water and harvest Tithe patches. Each plant harvested = 1 point. Earn 50 points and buy auto-weed from Farmer Gricoller's rewards first, before the seed box (250) and herb sack (250).")
				.npc("Farmer Gricoller")
				.targetVarbit("Tithe Farm points", VarbitID.HOSIDIUS_TITHE_REWARDPOINTS, 50).build());
		put("seed-box",
			step("Stay at Tithe Farm (34 Farming) and earn 250 points: 1 point per plant harvested. Auto-weed (50) + seed box (250) + herb sack (250) = 550 points in one stay, plus Farming XP the whole time.")
				.at(1804, 3504, "Tithe Farm")
				.targetVarbit("Tithe Farm points", VarbitID.HOSIDIUS_TITHE_REWARDPOINTS, 250).build(),
			step("Buy the seed box for 250 points. It holds 6 seed types in 1 slot.")
				.doneWhenItem(ItemID.SEED_BOX).build(),
			step("Keep herb seeds in the box between farm runs and plant straight from it.")
				.needsSlots(3, "harvest the patch and replant from the seed box").build());
		put("plank-sack",
			step("Do Mahogany Homes contracts: beginner needs 1 Construction, novice 20, adept 50, expert 70. Take the highest tier you can, bring hammer, saw and planks of the contract tier.")
				.at(3235, 3225, "Mahogany Homes, Falador").build(),
			step("Earn 350 carpenter points and buy the plank sack before any outfit piece: it holds 28 planks in 1 slot and speeds every contract and Construction session after it.")
				.doneWhenItem(ItemID.PLANK_SACK).build());
		put("fish-barrel",
			step("Play Tempoross from 35 Fishing. Fish barrel and tackle box are each 1/400 per reward-pool permit, so expect roughly 400 permits for one of them and about 600 for both.")
				.at(3138, 3040, "Tempoross").doneWhenLevel(Skill.FISHING, 35)
				.targetLevel(Skill.FISHING, 35).build(),
			step("Open reward permits until both drop. The barrel holds 28 raw fish; the tackle box holds harpoon and tools. Only if badly dry: each costs 6,000 spirit flakes at Flakes 'n' Flotsam — that is bad-luck protection, not the plan.")
				.doneWhenItem(ItemID.FISH_BARREL).build());
		put("coal-bag",
			step("Mine pay-dirt at Motherlode Mine from 30 Mining (unboostable). Golden nuggets are 3.125% per pay-dirt cleaned, so 100 nuggets is about 3,200 pay-dirt expected. Upper level opens at 57 Mining.")
				.at(3750, 5675, "Motherlode Mine").doneWhenLevel(Skill.MINING, 30)
				.targetLevel(Skill.MINING, 30).build(),
			step("Buy the coal bag from Prospector Percy for 100 golden nuggets. It holds 27 coal in 1 slot.")
				.npc("Prospector Percy").doneWhenItem(ItemID.COAL_BAG)
				.targetItem("Golden nuggets held", ItemID.GOLDEN_NUGGET, 100).build());
		put("gem-bag",
			step("Earn another 100 golden nuggets at Motherlode Mine (about 3,200 more pay-dirt at 3.125% per pay-dirt). Shooting Stars do not sell this bag.")
				.at(3750, 5675, "Motherlode Mine")
				.targetItem("Golden nuggets held", ItemID.GOLDEN_NUGGET, 100).build(),
			step("Buy the gem bag from Prospector Percy for 100 nuggets. It holds 60 of each uncut gem type.")
				.npc("Prospector Percy").doneWhenItem(ItemID.GEM_BAG).build());
		put("bolt-pouch",
			step("Start The Giant Dwarf, then find Hirko in Keldagrim.")
				.at(2898, 10197, "Keldagrim").npc("Hirko").build(),
			step("Buy the bolt pouch for 1,500 coins. Four bolt types, and it survives death in the ghost storage.")
				.doneWhenItem(ItemID.BOLT_POUCH).build());
		put("explorers-ring-2",
			step("Complete the Lumbridge & Draynor Medium diary tasks (31 Crafting, 40 Ranged, 50 Firemaking among the gates).")
				.at(3222, 3218, "Lumbridge").build(),
			step("Claim ring 2. Its cabbage-port is a herb-run leg to the Falador patch with 0 runes and 1 slot.").build());
		put("ardougne-cloak-2",
			step("Complete the Ardougne Medium diary (51 Magic, 31 Farming, fairy-ring tasks among them).")
				.at(2661, 3310, "Ardougne market").build(),
			step("Claim cloak 2: three farm-patch teleports a day and 100 noted pure essence daily from Cromperty.")
				.npc("Two-pints").build());
		put("avas-accumulator",
			step("Complete Animal Magnetism (50 Ranged, 18 Slayer, 35 Woodcutting among the requirements).")
				.doneWhenQuest(Quest.ANIMAL_MAGNETISM).build(),
			step("Finish at 50 Ranged and Ava gives the accumulator free; upgrading the attractor instead costs 999 coins.")
				.at(3092, 3276, "Draynor Manor").npc("Ava")
				.doneWhenItem(ItemID.AVAS_ACCUMULATOR).build());
		put("dragon-scimitar",
			step("Complete Monkey Madness I. Protect prayers and a one-click teleport make the final fight safe.")
				.doneWhenQuest(Quest.MONKEY_MADNESS_I).build(),
			step("With 60 Attack, buy the dragon scimitar from Daga on Ape Atoll for 100k.")
				.at(2808, 2708, "Ape Atoll scimitar shop").npc("Daga")
				.doneWhenItem(ItemID.DRAGON_SCIMITAR).build());
		put("herb-sack",
			step("Get 58 Herblore — it is required to buy and use the sack and cannot be boosted. Quest XP first, then clean grimy herbs and make potions from farm runs.")
				.doneWhenLevel(Skill.HERBLORE, 58).targetLevel(Skill.HERBLORE, 58)
				.needsSlots(6, "clean the herbs and make the potions").build(),
			step("Buy the herb sack at Tithe Farm for 250 points (not 750 — that is the Slayer price, never pay it). Earn the points in the same stay as auto-weed (50) and seed box (250): 550 points total.")
				.at(1804, 3504, "Tithe Farm").doneWhenItem(ItemID.HERB_SACK)
				.targetVarbit("Tithe Farm points", VarbitID.HOSIDIUS_TITHE_REWARDPOINTS, 250).build());
		put("farmers-outfit",
			step("Earn 400 Tithe Farm points and buy the full set: strawhat 75, jacket 150, trousers 125, boots 50. Buy it after auto-weed (50), seed box (250) and herb sack (250) — 950 points for everything, Gricoller's can (200) last if at all.")
				.at(1804, 3504, "Tithe Farm").doneWhenItem(ItemID.FARMERS_JACKET)
				.targetVarbit("Tithe Farm points", VarbitID.HOSIDIUS_TITHE_REWARDPOINTS, 400).build(),
			step("Wear it for patches and farming contracts (+2.5% Farming XP); store it in the wardrobe between runs.").build());
		put("raiments-of-the-eye",
			step("Complete Temple of the Eye to unlock Guardians of the Rift (27 Runecraft).")
				.doneWhenQuest(Quest.TEMPLE_OF_THE_EYE).build(),
			step("Play GOTR and save exactly 1,350 abyssal pearls for the full Raiments set (hat 400, top 350, bottoms 350, boots 250): +60% runes crafted, no extra Runecraft XP. About 630 reward searches; buy pieces as pearls allow, set bonus needs all 4.")
				.at(3615, 9475, "Guardians of the Rift")
				.needsSlots(4, "mine essence and craft at the altars")
				.targetItem("Abyssal pearls held", ItemID.ABYSSAL_PEARLS, 1350).build());
		put("colossal-pouch",
			step("Get 56 Crafting, 25 Runecraft and all 4 essence pouches (small, medium, large, giant, undegraded). Abyssal needle drops 1/300 per GOTR reward search, so during the Raiments grind it usually drops; buy for 750 pearls only as bad-luck protection after Raiments.")
				.doneWhenLevel(Skill.CRAFTING, 56).targetLevel(Skill.CRAFTING, 56)
				.targetItem("Abyssal pearls held", ItemID.ABYSSAL_PEARLS, 750).build(),
			step("Use the needle on the pouches to combine them into the colossal pouch. Capacity scales with Runecraft: 8 essence at 25, up to 40 at 85. One slot replaces four.")
				.doneWhenItem(ItemID.COLOSSAL_POUCH).build());
		put("ancient-magicks",
			step("Complete Desert Treasure I (53 Thieving, 50 Firemaking, 50 Magic, 10 Slayer). The 4 boss fights are the gate; protection prayers (43 Prayer) and the accumulator help.")
				.doneWhenQuest(Quest.DESERT_TREASURE_I).build(),
			step("Swap to Ancient Magicks at the altar under the Digsite. Ice Barrage needs 94 Magic; ice/blood spells open burst Slayer and bossing.").build());
		put("barrows-gloves",
			step("Work the Recipe for Disaster chain: 175 quest points, 70 Cooking, Desert Treasure I and Legends' Quest among the gates.")
				.doneWhenLevel(Skill.COOKING, 70).build(),
			step("Finish the Culinaromancer fight, then buy Barrows gloves from his chest in Lumbridge Castle basement for 130k.")
				.at(3208, 9616, "Culinaromancer's chest")
				.doneWhenItem(ItemID.BARROWS_GLOVES).build());
		put("lunar-spellbook",
			step("Train the gates first: 65 Magic, 61 Crafting, 60 Mining, 55 Woodcutting, 49 Firemaking, 40 Defence, 5 Herblore.")
				.doneWhenLevel(Skill.MINING, 60).build(),
			step("Complete Lunar Diplomacy on Lunar Isle.")
				.at(2110, 3915, "Lunar Isle").doneWhenQuest(Quest.LUNAR_DIPLOMACY).build(),
			step("Swap spellbooks at the Astral altar. NPC Contact, Cure Me and Tan Leather change daily logistics.").build());
		put("arceuus-spellbook",
			step("The basic Arceuus book is free from Tyss at the Dark Altar, no quest needed. Take it immediately.")
				.at(1635, 3800, "Arceuus library").build(),
			step("Complete A Kingdom Divided for the extra 24 spells: Death Charge, thralls and the offering spells.")
				.doneWhenQuest(Quest.A_KINGDOM_DIVIDED).build());
		put("piety",
			step("Complete King's Ransom, then the Knight Waves training ground.")
				.doneWhenQuest(Quest.KINGS_RANSOM).build(),
			step("Train to 70 Prayer and 70 Defence to use Piety. Every melee grind after this is faster.")
				.doneWhenLevel(Skill.PRAYER, 70).build());
		put("slayer-helmet-i",
			step("Earn 400 Slayer points and unlock 'Malevolent masquerade' (55 Crafting to make the helm from a black mask, earmuffs, nose peg, spiny helmet, enchanted gem and facemask). Bigger and Badder (150 points) is the other early buy — rune pouch points were never spent here.")
				.doneWhenLevel(Skill.CRAFTING, 55)
				.targetVarbit("Slayer points", VarbitID.SLAYER_POINTS, 400).build(),
			step("Imbue it with 1 Emir's Arena scroll of imbuing (200 reward points, about 40 minutes, reusable by uncharging): the efficient route. Alternatives: 1,250,000 NMZ points while training combat, or 500 Soul Wars zeal; hard Combat Achievements halve NMZ/zeal costs.")
				.at(2608, 3116, "Nightmare Zone").doneWhenItem(ItemID.SLAYER_HELMET_I).build());
		put("void-knight",
			step("Get 42 Attack, Strength, Defence, Hitpoints, Ranged and Magic, plus 22 Prayer, then play Pest Control. The veteran boat needs 100 combat and pays far more points per hour — get combat up first if you are close.")
				.at(2662, 2650, "Pest Control").build(),
			step("Buy the full set + first helm for 850 Pest Control points (top 250, robe 250, gloves 150, helm 200; extra helms 200 each). Veteran boat pays 5 points/win, about 125 points/hour, roughly 7 hours; Combat Achievements add +1/+2/+3 per win. Soul Wars does not sell void. Store it in the wardrobe.")
				.doneWhenItem(ItemID.VOID_KNIGHT_TOP).build());
		put("elite-void",
			step("Complete Western Provinces Hard diary first — it gates elite Void and the crystal halberd. Diary before the points grind, not after.").build(),
			step("Spend 400 more Pest Control points upgrading top (200) and robe (200) to elite. Total void spend: 850 + 400 = 1,250 points for one helm set.")
				.at(2662, 2650, "Pest Control").doneWhenItem(ItemID.ELITE_VOID_TOP).build());
		put("fire-cape",
			step("Enter the Fight Caves in TzHaar City, ideally on a TzHaar Slayer task. 63 waves to TzTok-Jad; protection-prayer switching is the whole Jad fight. Bring 4 prayer potions (4-dose) and food in the rest of your inventory.")
				.at(2438, 5168, "Fight Caves")
				.needsSupply(ItemID.PRAYER_POTION4, 4, "prayer potions (4-dose)",
					"Make them: 38 Herblore, 1 ranarr + 1 snape grass per potion (ranarr from herb runs, snape grass picked on Waterbirth Island or from drops). Prayer potions cannot be bought on a UIM. No potions yet: recharge at the Ardougne Monastery altar with cloak 1 and use protection prayers sparingly, or delay Jad until you have made 4.")
				.altSupply(ItemID.SUPER_RESTORE4, "super restores (4-dose)")
				.build(),
			step("Kill Jad and claim the fire cape. It is also your Inferno entry ticket — the first Inferno entry sacrifices 1 fire cape, so plan a second Fight Caves run.")
				.doneWhenItem(ItemID.FIRE_CAPE).build());
		put("imbued-god-cape",
			step("Get 75 Magic, then complete Mage Arena II in the Wilderness. Bring only what you can lose.")
				.at(3105, 3956, "Mage Arena bank").doneWhenLevel(Skill.MAGIC, 75).build(),
			step("Imbue your god cape: +2% magic damage in the cape slot.").build());
		put("dragon-defender",
			step("Enter the Warriors' Guild (130 combined Attack+Strength, or 99 in either) and earn tokens from the animated armour.")
				.at(2876, 3546, "Warriors' Guild").build(),
			step("Kill cyclopes until the dragon defender drops. It is the base item for the avernic defender later.")
				.npc("Cyclops").doneWhenItem(ItemID.DRAGON_DEFENDER).build());
		put("fighter-torso",
			step("Play Barbarian Assault for 375 honour in each of the 4 roles (1,500 total) plus 1 Penance Queen kill; 40 Defence to wear the torso. About 2.5-4 hours with public teams.")
				.at(2535, 3575, "Barbarian Assault").doneWhenItem(ItemID.FIGHTER_TORSO).build());
		put("imbued-rings",
			step("Get the base rings from Dagannoth Kings (berserker, warrior, archers, seers). Berserker first: it is the melee ring for most of the account.")
				.at(2900, 4449, "Dagannoth Kings").build(),
			step("Imbue each ring for exactly 650,000 NMZ points or 260 Soul Wars zeal, or 1 scroll of imbuing (200 Emir's Arena points). Ring of suffering is 725,000 / 300. Hard Combat Achievements halve NMZ and zeal costs — imbue the berserker now, and leave extra rings until after hard CAs if they are close.")
				.at(2608, 3116, "Nightmare Zone").build());
		put("ardougne-cloak-3",
			step("Complete the Ardougne Hard diary: 70 Farming, 72 Thieving, 66 Magic and Legends' Quest among the tasks. This is a mid-game diary — do it long before grandmaster quests.")
				.at(2670, 3374, "Ardougne farm patch").build(),
			step("Claim cloak 3: five farm teleports a day, 150 essence daily, and the Yanille Watchtower toggle.").build());
		put("desert-amulet-3",
			step("Complete the Desert Hard diary (70 Agility, 68 Smithing/Magic, 65 Slayer among the tasks).")
				.at(3428, 2918, "Nardah").build(),
			step("Claim amulet 3, and start using Zahur in Nardah for unfinished potions — a Herblore supply unlock.")
				.npc("Zahur").needsSlots(6, "hand Zahur the herbs and vials").build());
		put("fremennik-boots-3",
			step("Complete the Fremennik Hard diary (75 Thieving, 72 Magic among the tasks).")
				.at(2628, 3686, "Rellekka").build(),
			step("Claim boots 3 to unlock Tan Leather and Recharge Dragonstone on the Lunar spellbook.").build());
		put("radas-blessing-3",
			step("Complete the Kourend & Kebos Hard diary.")
				.at(1640, 3670, "Kourend").build(),
			step("Claim Rada's blessing 3, and take lizardman tasks: they are the road to the dragon warhammer.").build());
		put("morytania-legs-3",
			step("Complete the Morytania Hard diary.")
				.at(3492, 3210, "Burgh de Rott").build(),
			step("Claim legs 3: Burgh de Rott teleport, noted Barrows runes, Slime pit shortcut.").build());
		put("farming-contracts",
			step("Reach 45 Farming for the Farming Guild, then run contracts: easy, medium at 65, hard at 85.")
				.at(1249, 3725, "Farming Guild").doneWhenLevel(Skill.FARMING, 85)
				.needsSlots(5, "harvest the contract patch and hand in the produce").build(),
			step("Hard contracts are the seed engine. Keep the seed box loaded and plant straight from it.").build());
		put("herbiboar",
			step("Get 80 Hunter (birdhouses and rumours carry most of it) with Bone Voyage done.")
				.doneWhenLevel(Skill.HUNTER, 80).build(),
			step("Track herbiboars on Fossil Island. Herbs go in the herb sack; magic secateurs add one per catch.")
				.at(3730, 3800, "Fossil Island herbiboar").npc("Herbiboar")
				.needsSlots(4, "finish the track and loot the herbiboar").build());
		put("poh-portals",
			step("Train Construction to 50 for a portal chamber (room 100,000 coins), then 72 for the portal nexus room (200,000 coins). Mahogany Homes contracts with the plank sack are the training route.")
				.doneWhenLevel(Skill.CONSTRUCTION, 72).targetLevel(Skill.CONSTRUCTION, 72).build(),
			step("Build the nexus: marble at 72 Construction (4 teleports), gilded at 82 (8), crystalline at 92 (all 41). Directing each teleport costs 1,000x that spell's runes, once. Your house is now the teleport hub.")
				.at(2953, 3225, "House portal").object("Portal nexus").build());
		put("monkey-madness-2",
			step("Train the gates (69 Slayer, 70 Crafting, 60 Hunter among them), then complete Monkey Madness II.")
				.doneWhenQuest(Quest.MONKEY_MADNESS_II).build(),
			step("Demonic gorillas, maniacal monkeys and the royal seed pod are now open.").build());
		put("royal-seed-pod",
			step("Claim the royal seed pod after Monkey Madness II: unlimited Grand Tree teleports in 1 slot, 0 charges, forever.")
				.doneWhenItem(ItemID.ROYAL_SEED_POD).build());
		put("zenyte-jewellery",
			step("Kill demonic gorillas in the Crash Site Cavern for zenyte shards: 1/300 per shard, 4 shards for torture + anguish + tormented bracelet + suffering, so about 1,200 kills expected for all 4. Do it on black demon/monkey Slayer tasks when you can for the helm bonus. Bring 2 prayer potions (4-dose) per trip.")
				.at(2126, 5647, "Demonic gorillas").npc("Demonic gorilla")
				.needsSupply(ItemID.PRAYER_POTION4, 2, "prayer potions (4-dose)",
					"Make them: 38 Herblore, 1 ranarr + 1 snape grass per potion. Prayer potions cannot be bought on a UIM.")
				.altSupply(ItemID.SUPER_RESTORE4, "super restores (4-dose)")
				.build(),
			step("Each piece: fuse 1 zenyte shard + 1 cut onyx at 70 Crafting on the wall of flames (zombie monkey greegree), cut at 89-98 Crafting (torture 98), enchant at 93 Magic with Lvl-7 Enchant (20 soul + 20 blood + 1 cosmic runes per piece). Order: torture, anguish, tormented bracelet, suffering, as your styles need.")
				.doneWhenLevel(Skill.CRAFTING, 89).build());
		put("dragon-warhammer",
			step("Take lizardman tasks and kill lizardman shamans in the canyon north of Mount Karuulm. Dragon warhammer is 1/3,000 — about 3,000 kills expected, a long dry-streak grind the overlay counts. Bring 2 prayer potions (4-dose) per trip.")
				.at(1478, 3688, "Lizardman canyon").npc("Lizardman shaman")
				.needsSupply(ItemID.PRAYER_POTION4, 2, "prayer potions (4-dose)",
					"Make them: 38 Herblore, 1 ranarr + 1 snape grass per potion. Not buyable on a UIM.")
				.altSupply(ItemID.SUPER_RESTORE4, "super restores (4-dose)")
				.doneWhenItem(ItemID.DRAGON_WARHAMMER).build());
		put("neitiznot-faceguard",
			step("Complete The Fremennik Exiles (65 Crafting, 60 Slayer, 60 Smithing, 60 Fishing, 55 Runecraft, all unboostable).")
				.doneWhenQuest(Quest.THE_FREMENNIK_EXILES).build(),
			step("Kill basilisk knights on task in the Fremennik Slayer Dungeon for a basilisk jaw (about 1/1,000 on task). Wear a mirror shield or V's shield or their gaze drains your stats. Combine jaw + helm of Neitiznot at 70 Defence.")
				.at(3135, 10002, "Fremennik Slayer Dungeon").npc("Basilisk Knight")
				.doneWhenItem(ItemID.NEITIZNOT_FACEGUARD).build());
		put("dragon-slayer-2",
			step("Train the gates (200 quest points, 75 Magic, 70 Smithing, 68 Mining among them), then complete Dragon Slayer II.")
				.doneWhenQuest(Quest.DRAGON_SLAYER_II).build(),
			step("Vorkath, the Myths' Guild and the wrath altar are open. Vorkath's head is next for the assembler.").build());
		put("avas-assembler",
			step("Kill Vorkath on Ungael until his head drops.")
				.at(2270, 4055, "Vorkath, Ungael").npc("Vorkath").build(),
			step("Head is 1/50, guaranteed by kill 50 — but usually delay using it until 99 Ranged so it upgrades the ranging cape. Assembler needs 70 Ranged + Dragon Slayer II; best ranged cape until the quiver.")
				.doneWhenItem(ItemID.AVAS_ASSEMBLER).build());
		put("song-of-the-elves",
			step("Train the eight 70s: Agility, Construction, Farming, Herblore, Hunter, Mining, Smithing, Woodcutting.")
				.doneWhenLevel(Skill.AGILITY, 70).build(),
			step("Complete Song of the Elves. Prifddinas, the Gauntlet, Zalcano and crystal equipment open up.")
				.at(3235, 6070, "Prifddinas").doneWhenQuest(Quest.SONG_OF_THE_ELVES).build());
		put("explorers-ring-4",
			step("Complete the Lumbridge & Draynor Elite diary (88 Smithing among the tasks).")
				.at(3222, 3218, "Lumbridge").build(),
			step("Claim ring 4 from Mikasi: fairy rings with no staff, 30 free alchs a day, seventh Slayer block. Elite includes a quest-cape emote task, so it effectively needs all quests.").build());
		put("divine-rune-pouch",
			step("Complete Beneath Cursed Sands, then run entry-mode Tombs of Amascut with a team for a thread of Elidinis. Do not wait for the full gear ladder — entry mode is carryable.")
				.at(3350, 2900, "Tombs of Amascut").build(),
			step("Thread is 1/10 from the entry chest, rising to 3/10 by 15 dry completions. Combine it with your rune pouch at 75 Crafting (boostable). A fourth rune type changes every setup.")
				.doneWhenItem(ItemID.DIVINE_RUNE_POUCH).build());
		put("blue-moon-armour",
			step("Run Moons of Peril in Cam Torum (Perilous Moons quest), Blue Moon only — the other 2 sets are inefficient on a UIM. You need 3 pieces: helm, chestplate, tassets.")
				.at(1440, 3130, "Cam Torum").npc("Blue Moon").build(),
			step("Complete the 3-piece Blue Moon set and store it in a STASH unit between uses: 0 permanent inventory slots.")
				.doneWhenItem(ItemID.BLUE_MOON_CHESTPLATE).build());
		put("bowfa-crystal",
			step("Train to 80 Ranged, 70 Agility, 70 Defence, then learn the Gauntlet in Prifddinas on normal mode first. Corrupted Gauntlet pays double seeds per completion and is the route once you can clear it reliably — normal mode while learning is not wasted time.")
				.at(3033, 6121, "The Gauntlet").build(),
			step("Grind Corrupted Gauntlet: enhanced crystal weapon seed is 1/400 per completion (1/2,000 normal — never grind normal for it), crystal armour seed 1/50. Full armour needs 6 armour seeds (helm 1, legs 2, body 3), about 300 completions expected; the enhanced seed averages 400 completions, half of players have it by 277. At about 6 completions/hour that is roughly 65 hours expected. The overlay counts Hunllef KC and dry streak.")
				.npc("Corrupted Hunllef").build(),
			step("Sing the bow for 100 crystal shards at a singing bowl: 82 Smithing + 82 Crafting (boostable). Armour pieces also cost shards on top of their seeds. Untradeable — bowfa and crystal armour live in your inventory, not the looting bag, so plan every setup around them.")
				.doneWhenItem(ItemID.BOW_OF_FAERDHINEN).build());
		put("toxic-blowpipe",
			step("Kill Zulrah for a tanzanite fang. Scales from the same boss keep it charged.")
				.at(2200, 3055, "Zulrah's shrine").npc("Zulrah").build(),
			step("Make the blowpipe at 78 Fletching (boostable), wield at 75 Ranged. Zulrah drops 100-299 scales per kill to keep it charged; dismantling a spare fang/visage gives 20,000 scales. Low-defence DPS and a healing special.")
				.doneWhenItem(ItemID.TOXIC_BLOWPIPE).build());
		put("zamorakian-hasta",
			step("Kill K'ril Tsutsaroth in the God Wars Dungeon for a zamorakian spear (about 1/127). Entry needs 70 Hitpoints and 40 prayer points to enter the stronghold.")
				.at(2925, 5330, "God Wars Dungeon").npc("K'ril Tsutsaroth").build(),
			step("Convert the spear to a hasta at Otto's Grotto for 300,000 coins. It later becomes the dragon hunter lance with Hydra's claw (1/1,001).")
				.doneWhenItem(ItemID.ZAMORAKIAN_HASTA).build());
		put("infernal-cape",
			step("Enter the Inferno in Mor Ul Rek when stats and gear are ready. Sacrificing 1 fire cape unlocks it permanently; attempts after that are free. Bring 8 prayer potions (4-dose) minimum for learning runs, plus brews/food you made yourself.")
				.at(2492, 5110, "The Inferno")
				.needsSupply(ItemID.PRAYER_POTION4, 8, "prayer potions (4-dose)",
					"Make them: 38 Herblore, 1 ranarr + 1 snape grass per potion (ranarr from herb runs/contracts, snape grass from Waterbirth Island). Nothing here is buyable on a UIM.")
				.altSupply(ItemID.SUPER_RESTORE4, "super restores (4-dose)")
				.build(),
			step("69 waves to TzKal-Zuk. The cape is best-in-slot melee and has no storage, so it joins your permanent inventory.")
				.doneWhenItem(ItemID.INFERNAL_CAPE).build());
		put("poh-max-hub",
			step("Reach 84 Construction. With a crystal saw (+3) and a +5 spicy stew you can build the crystalline portal nexus (92), ornate rejuvenation pool (90) and ornate jewellery box (91). Rooms needed: superior garden 65, portal nexus 72, achievement gallery 80 — the saw does not boost room creation.")
				.doneWhenLevel(Skill.CONSTRUCTION, 84).targetLevel(Skill.CONSTRUCTION, 84).build(),
			step("Fairy ring (85 Construction) and spirit tree (75 Construction + 83 Farming) are garden plants: stew only, no crystal saw, so build them in separate superior gardens. The combined spirit tree & fairy ring needs 95 Construction (90 base with +5 stew) — do not plan on it at 84. Add the occult altar for spellbook swaps. Home is now full restore plus every teleport.")
				.at(2953, 3225, "House portal").build());
		put("abyssal-whip",
			step("At 85 Slayer, kill abyssal demons in the Slayer Tower until a whip drops.")
				.at(3428, 3537, "Slayer Tower").npc("Abyssal demon")
				.doneWhenItem(ItemID.ABYSSAL_WHIP).build());
		put("trident-of-the-seas",
			step("At 87 Slayer, kill cave kraken or Kraken for an uncharged trident.")
				.at(2280, 10016, "Kraken Cove").npc("Kraken")
				.doneWhenItem(ItemID.TRIDENT_OF_THE_SEAS).build());
		put("occult-necklace",
			step("At 93 Slayer, kill smoke devils on task (Thermonuclear smoke devil included) for the occult necklace.")
				.at(2404, 9415, "Smoke Devil Dungeon").npc("Smoke devil")
				.doneWhenItem(ItemID.OCCULT_NECKLACE).build());
		put("quest-cape",
			step("Complete every quest. The highest gates move as quests release — check the quest list, not a quest-point total.").build(),
			step("Buy the cape from the Wise Old Man in Draynor for 99k. Unlimited Legends' Guild teleport, next to a fairy ring.")
				.at(3088, 3255, "Wise Old Man, Draynor").npc("Wise Old Man")
				.doneWhenItem(ItemID.QUEST_POINT_CAPE).build());
		put("max-cape",
			step("99 in all 24 skills, Sailing included: 2,376 total level. The pathway's upgrades are what make each 99 efficient.").build(),
			step("Buy the max cape for 2,376,000 coins. Every cape perk combined — and finally a home for Dizana's quiver.")
				.doneWhenItem(ItemID.MAX_CAPE).build());
		put("reagent-pouch",
			step("Unlock Mastering Mixology: 60 Herblore (unboostable) + Children of the Sun. At 81 Herblore every recipe unlocks and resin rates peak, so earn this while training Herblore, not as a separate grind.")
				.doneWhenLevel(Skill.HERBLORE, 60).targetLevel(Skill.HERBLORE, 60).build(),
			step("Earn exactly 13,800 mox, 11,200 aga and 15,100 lye resin (40,100 total) from potion orders, then buy the reagent pouch. It holds 26 of each Herblore secondary in 1 slot.")
				.targetVarbit("Mox resin", VarbitID.MM_AVAILABLE_MOX, 13800)
				.doneWhenItem(ItemID.REAGENT_POUCH).build());
		put("chugging-barrel",
			step("Same Mixology entry: 60 Herblore (unboostable) + Children of the Sun; 81 Herblore for all recipes. Earn the reagent pouch first — this is the later reward.")
				.doneWhenLevel(Skill.HERBLORE, 60).targetLevel(Skill.HERBLORE, 60).build(),
			step("Earn exactly 17,250 mox, 14,000 aga and 18,600 lye resin (49,850 total) and buy the disassembled chugging barrel. Assembled it holds 5 potion types at 100 doses each; disassembled it fits in the looting bag.")
				.targetVarbit("Mox resin", VarbitID.MM_AVAILABLE_MOX, 17250)
				.doneWhenItem(ItemID.CHUGGING_BARREL).build());
		put("deadeye-vigour",
			step("Fight the Royal Titans (Branda + Eldric, no quest requirement). Loot Eldric for the Deadeye scroll and Branda for the Mystic Vigour scroll: each is 1/75 solo, so about 75 kills expected per scroll, and you must alternate which Titan you loot.")
				.build(),
			step("Read both scrolls: Deadeye needs 62 Prayer (+18% ranged attack/strength), Mystic Vigour needs 63 Prayer (+18% magic attack, +3% magic damage). Scrolls stop dropping once read.").build());
		put("twinflame-staff",
			step("Kill the Royal Titans and loot both sides: fire element staff crown from Branda and ice element staff crown from Eldric, each 1/75 solo. Expect about 150 kills total across both loot choices; crowns can drop on the same kills as the prayer scrolls.")
				.build(),
			step("Combine both crowns with 1 battlestaff. The twinflame staff needs 60 Magic, gives unlimited fire + water runes and +10% standard-spell accuracy and damage.")
				.doneWhenItem(ItemID.TWINFLAME_STAFF).build());
		put("blade-of-saeldor",
			step("Second enhanced crystal weapon seed from Corrupted Gauntlet: 1/400 per completion. Do not grind normal Gauntlet for it (1/2,000). Armour seeds (1/50) will pile up on the way — keep 6 for a spare set.")
				.at(3033, 6121, "The Gauntlet").npc("Corrupted Hunllef").build(),
			step("Sing the blade for 100 crystal shards at 82 Smithing + 82 Crafting (boostable). It lives in your inventory like the bowfa — plan setups around both.")
				.doneWhenItem(ItemID.BLADE_OF_SAELDOR).build());
		put("crystal-tools",
			step("Kill Zalcano in Prifddinas for crystal tool seeds: 1/200 per kill. You need 3 seeds (axe, pickaxe, harpoon), so about 600 kills expected for all three; take them as they come during Mining training.")
				.build(),
			step("Sing each seed onto its dragon tool (dragon axe, dragon pickaxe, dragon harpoon) with 120 crystal shards at 76 Crafting + 76 Smithing. Crystal tools are the fastest gathering tools for the 99s.")
				.doneWhenItem(ItemID.CRYSTAL_PICKAXE).build());
		put("ardougne-cloak-4",
			step("Complete Ardougne Elite diary: 94 Magic, 91 Cooking, 91 Smithing, 85 Farming among the gates. Every task must be done; boosts count where the diary allows them.")
				.at(2661, 3310, "Ardougne market").build(),
			step("Claim cloak 4 from Two-pints: unlimited Ardougne farm-patch teleports, replacing the 5/day limit of cloak 3.")
				.npc("Two-pints").build());
		put("desert-amulet-4",
			step("Complete Desert Elite diary: 95 Fletching, 94 Magic, 91 Thieving among the gates.")
				.at(3428, 2918, "Nardah").build(),
			step("Claim amulet 4: unlimited Nardah and Kalphite Lair teleports plus desert heat immunity.").build());
		put("fremennik-boots-4",
			step("Complete Fremennik Elite diary: 83 Slayer, 82 Runecraft, all 3 Dagannoth Kings and all 4 God Wars generals among the tasks.")
				.at(2628, 3686, "Rellekka").build(),
			step("Claim boots 4: unlimited Rellekka teleports and noted Dagannoth King bones.").build());
		put("silklined-herb-sack",
			step("Kill Sarachnis for pristine spider silk: 1/50 per kill, about 50 kills expected. It is Sarachnis, not Araxxor. Spider Slayer tasks can cover this.")
				.npc("Sarachnis").build(),
			step("Use the silk on your herb sack: capacity rises from 30 to 100 of each grimy herb, no extra level needed.")
				.doneWhenItem(ItemID.SILKLINED_HERB_SACK).build());
		put("master-scroll-book",
			step("Do Treasure Trails you would do anyway. Any non-beginner casket can roll the book instead of a teleport scroll: about 1/333 master, 1/355 elite, 1/374 Entrana easy/medium, 1/596 hard, 1/750 medium, 1/792 easy. Never grind clues only for this.")
				.build(),
			step("When it drops, load every teleport scroll into it: all scrolls in 1 slot.")
				.doneWhenItem(ItemID.MASTER_SCROLL_BOOK).build());
		put("cerberus-boots",
			step("At 91 Slayer, kill Cerberus on hellhound tasks. Each crystal (primordial, pegasian, eternal) and the smouldering stone are about 1/512 each, so expect roughly 512 kills per specific crystal; take all 3 boot upgrades as they come.")
				.npc("Cerberus").build(),
			step("Combine crystals with their bases: primordial + dragon boots, pegasian + ranger boots, eternal + infinity boots. Best-in-slot boots until Avernic treads.")
				.doneWhenItem(ItemID.PRIMORDIAL_BOOTS).build());
		put("dragon-hunter-lance",
			step("At 95 Slayer, kill Alchemical Hydra on hydra tasks (Konar/Mortimer). Hydra's claw is 1/1,001 and hydra leather 1/514, so the claw is the long pole: about 1,001 kills expected.")
				.npc("Alchemical Hydra").build(),
			step("Attach the claw to your zamorakian hasta for the dragon hunter lance (Dragon Slayer II done), and make ferocious gloves from the leather. Both replace Barrows-era gear for melee.")
				.doneWhenItem(ItemID.DRAGON_HUNTER_LANCE).build());
		put("emberlight",
			step("Complete While Guthix Sleeps chain for Tormented Demon access, then kill Tormented Demons for synapse drops: burning claw is 1/501, and emberlight needs 3 synapses total (arclight + 2 more). Expect several hundred kills.")
				.npc("Tormented Demon").build(),
			step("Upgrade arclight to emberlight. It is the demonbane weapon that makes Yama practical.")
				.doneWhenItem(ItemID.EMBERLIGHT).build());
		put("amulet-of-rancour",
			step("At 92 Slayer, kill Araxxor. Araxyte fang makes the amulet of rancour; halberd pieces (3 parts) make the noxious halberd. Expect a few hundred kills for both.")
				.npc("Araxxor").build(),
			step("Make the rancour (best melee neck) and noxious halberd. Keep the fang/halberd pieces in the looting bag between trips.")
				.doneWhenItem(ItemID.AMULET_OF_RANCOUR).build());
		put("preserve",
			step("Run Chambers of Xeric: torn prayer scroll unlocks Preserve at 55 Prayer. It is a raid unique, so expect it during the Rigour/Augury grind, not as a solo target.")
				.build(),
			step("Read the scroll: boosts last 20% longer at zero inventory cost, forever.").build());
		put("rigour-augury",
			step("Run Chambers of Xeric for dexterous (Rigour, 74 Prayer + 70 Defence) and arcane (Augury, 77 Prayer + 70 Defence) prayer scrolls. Both are raid uniques; plan on dozens of raids, and Preserve usually arrives on the way.")
				.build(),
			step("Read both scrolls. Rigour and Augury are the endgame ranged/magic prayers for every boss after.").build());
		put("avernic-defender",
			step("Run Theatre of Blood for the avernic hilt, a raid unique — plan on dozens of raids. Bring your dragon defender (60 Defence): the hilt attaches to it.")
				.build(),
			step("Attach the hilt: best off-hand in the game, +8 Strength over the dragon defender you already own.")
				.doneWhenItem(ItemID.AVERNIC_DEFENDER).build());
		put("osmumtens-fang",
			step("Run Tombs of Amascut (82 Attack to wield the fang). Osmumten's fang is a raid unique; entry-mode runs for the divine pouch do not count toward this grind — normal/expert invo levels do.")
				.build(),
			step("The fang is the accurate stab weapon for raids and high-defence bosses.")
				.doneWhenItem(ItemID.OSMUMTENS_FANG).build());
		put("lightbearer",
			step("Run Tombs of Amascut for the lightbearer ring, a raid unique from the same chest as the fang and shadow. Normal/expert invocations, not entry mode.")
				.build(),
			step("Lightbearer doubles special-attack regeneration (1% per 15 seconds instead of 30): it changes DWH and claw rotations everywhere.")
				.doneWhenItem(ItemID.LIGHTBEARER).build());
		put("dt2-rings",
			step("Complete Desert Treasure II, then kill its 4 bosses: Vardorvis (Ultor), Duke Sucellus (Magus), Leviathan (Venator), Whisperer (Bellator). Each ring is a boss unique; expect a few hundred kills per boss.")
				.doneWhenQuest(Quest.DESERT_TREASURE_II__THE_FALLEN_EMPIRE).build(),
			step("Virtus armour and the soulreaper axe come from the same 4 bosses. Take rings in the order your styles need.")
				.doneWhenItem(ItemID.ULTOR_RING).build());
		put("oathplate",
			step("Kill Yama (A Kingdom Divided for access, Emberlight recommended). Oathplate helm, chest and legs are 3 boss uniques; expect a few hundred kills for the set.")
				.npc("Yama").build(),
			step("The set also upgrades Death Charge via the rite of vile transference. Melee armour until Torva tier.")
				.doneWhenItem(ItemID.OATHPLATE_CHEST).build());
		put("mokhaiotl-rewards",
			step("Kill Doom of Mokhaiotl for Eye of Ayak, confliction gauntlets and Avernic treads: 3 uniques from one boss, deeper floors pay better rates. Expect a few hundred kills.")
				.build(),
			step("Eye of Ayak is the endgame magic weapon, gauntlets the magic gloves, treads the melee boots. Take them as they drop.")
				.doneWhenItem(ItemID.EYE_OF_AYAK).build());
		put("dizanas-quiver",
			step("Complete Children of the Sun, then run Fortis Colosseum and beat Sol Heredit (75 Ranged to wear the quiver). Learning waves 1-12 is the grind; expect dozens of attempts before the first clear.")
				.build(),
			step("Dizana's quiver is best ranged cape but has no storage until max cape — it taxes 1 inventory slot forever, which is why it sits late.")
				.doneWhenItem(ItemID.DIZANAS_QUIVER).build());
		put("scythe-of-vitur",
			step("Run Theatre of Blood (80 Attack + 90 Strength to wield). Scythe of vitur is a raid unique; plan on dozens of raids with a team that clears consistently.")
				.build(),
			step("Multi-hit melee best-in-slot for large targets. It lives in your inventory — plan setups around it.")
				.doneWhenItem(ItemID.SCYTHE_OF_VITUR).build());
		put("twisted-bow",
			step("Run Chambers of Xeric (85 Ranged to wield). Twisted bow is a raid unique from the same chest as Rigour/Augury scrolls and ancestral.")
				.build(),
			step("Ranged best-in-slot against high-magic targets. No storage until max cape combinations — inventory item.")
				.doneWhenItem(ItemID.TWISTED_BOW).build());
		put("tumekens-shadow",
			step("Run Tombs of Amascut at higher invocation levels (85 Magic to wield). Tumeken's shadow is the rarest ToA unique; expect dozens of raids.")
				.build(),
			step("Magic best-in-slot: it triples your magic attack and damage bonuses from gear.")
				.doneWhenItem(ItemID.TUMEKENS_SHADOW).build());
		put("endgame-armour",
			step("Three raid sets, 3 pieces each: Masori from Tombs of Amascut, ancestral from Chambers of Xeric, Torva from Nex. Each piece is a unique; full sets are dozens of raids each. Take pieces in the order your raids need them.")
				.build(),
			step("Each set is also a storage decision on a UIM: untradeable pieces live in inventory or STASH/costume storage where supported.")
				.doneWhenItem(ItemID.MASORI_BODY_F).build());
		put("diary-cape",
			step("Complete all 12 achievement diaries, all 4 tiers each: 48 diary completions. Elite gates include 95+ in several skills; do elites as stats allow during the max grind, not after it.")
				.build(),
			step("Claim the achievement diary cape. It trims the quest cape and teleports to diary masters.")
				.doneWhenItem(ItemID.ACHIEVEMENT_DIARY_CAPE).build());

	}

	private GuideData()
	{
	}

	private static GuideStep.Builder step(String text)
	{
		return GuideStep.b(text);
	}

	private static void put(String upgradeId, GuideStep... steps)
	{
		GUIDES.put(upgradeId, Arrays.asList(steps));
	}

	static boolean hasHandGuide(String upgradeId)
	{
		return GUIDES.containsKey(upgradeId);
	}

	static int handGuideCount()
	{
		return GUIDES.size();
	}

	/** Every varbit a guide target reads live (points currencies). */
	static java.util.Set<Integer> targetVarbits()
	{
		java.util.Set<Integer> out = new java.util.HashSet<>();
		for (List<GuideStep> steps : GUIDES.values())
		{
			for (GuideStep step : steps)
			{
				if (step.targetVarbit >= 0)
				{
					out.add(step.targetVarbit);
				}
			}
		}
		return out;
	}

	/** All hand-written guides, for the exact-numbers audit test. */
	static Map<String, List<GuideStep>> allGuides()
	{
		return GUIDES;
	}

	/**
	 * The guide for an upgrade: hand-written where one exists, otherwise
	 * generated from prerequisites, how-to and the counter target.
	 */
	static List<GuideStep> guideFor(Upgrade upgrade, Engine.Eval eval)
	{
		return guideFor(upgrade, eval, null);
	}

	/**
	 * Guide adapted to the actual account: supply steps check the live
	 * inventory (exact shortfall obtain steps inserted, owned
	 * alternatives named), and a travel line names the best transport
	 * the account has actually unlocked. Never instructs using an item
	 * the account does not have without a preceding obtain step.
	 */
	static List<GuideStep> guideFor(Upgrade upgrade, Engine.Eval eval,
		AccountState state)
	{
		List<GuideStep> hand = GUIDES.get(upgrade.id);
		if (hand != null)
		{
			return state == null ? hand : adapt(hand, state);
		}
		List<GuideStep> steps = new ArrayList<>();
		if (eval != null && !eval.missing.isEmpty())
		{
			steps.add(GuideStep.b("Prerequisites first: "
				+ String.join(", ", eval.missing) + ".").build());
		}
		if (!upgrade.how.isEmpty())
		{
			steps.add(GuideStep.b(upgrade.how).build());
		}
		switch (upgrade.counter)
		{
			case XP:
				steps.add(GuideStep.b("Train " + upgrade.counterSkill.getName()
					+ " to " + upgrade.counterLevel
					+ ". Set this as your goal and the overlay counts XP, units and ETA.")
					.doneWhenLevel(upgrade.counterSkill, upgrade.counterLevel).build());
				break;
			case KC:
				steps.add(GuideStep.b("Set this as your goal: the overlay counts kills, "
					+ "dry streak and KC/hour while you grind"
					+ (upgrade.kcNpcs.length > 0
						? " " + String.join(" / ", upgrade.kcNpcs) : "") + ".")
					.npc(upgrade.kcNpcs.length > 0 ? upgrade.kcNpcs[0] : null).build());
				break;
			case DROP:
			case ITEM:
				steps.add(GuideStep.b("Set this as your goal: the overlay detects the "
					+ "item the moment it reaches your inventory, equipment or looting bag.").build());
				break;
			case GP:
				steps.add(GuideStep.b("Set this as your goal: the overlay tracks your "
					+ "coin stack, GP/hour and ETA to " + Engine.fmt(upgrade.gpTarget) + " GP.").build());
				break;
			default:
				break;
		}
		steps.add(GuideStep.b("Mark it owned in the Upgrades tab when it is done "
			+ "if detection has not caught it (for example while it sits in a STASH unit).").build());
		return state == null ? steps : adapt(steps, state);
	}

	static List<GuideStep> adapt(List<GuideStep> steps, AccountState state)
	{
		List<GuideStep> out = new ArrayList<>();
		String transport = bestTransport(state);
		boolean hasDestination = false;
		for (GuideStep step : steps)
		{
			if (step.destination != null)
			{
				hasDestination = true;
				break;
			}
		}
		if (transport != null && hasDestination)
		{
			out.add(GuideStep.b("Your best unlocked transport for this: "
				+ transport + ".").build());
		}
		for (GuideStep step : steps)
		{
			if (step.supplyItem > 0 && step.supplyQty > 0)
			{
				int owned = state.itemCounts.getOrDefault(step.supplyItem, 0);
				if (owned < step.supplyQty)
				{
					int altOwned = step.altItem > 0
						? state.itemCounts.getOrDefault(step.altItem, 0) : 0;
					if (altOwned > 0)
					{
						out.add(GuideStep.b("You have " + altOwned + " "
							+ step.altName + " — use those instead of "
							+ step.supplyName + " for the next step.")
							.items(step.altItem).build());
					}
					else
					{
						int shortfall = step.supplyQty - owned;
						out.add(GuideStep.b("First get " + Engine.fmt(shortfall)
							+ " more " + step.supplyName + " (you have "
							+ Engine.fmt(owned) + " / " + Engine.fmt(step.supplyQty)
							+ " needed). " + step.obtainText)
							.items(step.supplyItem)
							.targetItem(step.supplyName + " held",
								step.supplyItem, step.supplyQty)
							.build());
					}
				}
			}
			out.add(step);
		}
		return out;
	}

	/** Best transport the account has unlocked, or null. */
	static String bestTransport(AccountState state)
	{
		if (state.hasItem(ItemID.ROYAL_SEED_POD))
		{
			return "royal seed pod (unlimited Grand Tree teleport)";
		}
		if (state.varbits.getOrDefault(VarbitID.FAIRYRING_PERMISSION, 0) > 0)
		{
			return state.hasItem(ItemID.DRAMEN_STAFF)
				|| state.hasItem(ItemID.LUNAR_STAFF)
				? "fairy rings with your dramen/lunar staff"
				: "fairy rings — first get a dramen staff from Lost City, rings need one wielded";
		}
		if (state.finishedQuests.contains(Quest.TREE_GNOME_VILLAGE))
		{
			return "spirit tree network";
		}
		if (state.diaryVarbits.contains(VarbitID.ARDOUGNE_DIARY_EASY_COMPLETE))
		{
			return "Ardougne cloak 1 Monastery teleport";
		}
		return null;
	}

	/** Exact missing supplies for an upgrade's guide, for Advisor28. */
	static List<String> missingSupplies(String upgradeId, AccountState state)
	{
		List<String> out = new ArrayList<>();
		List<GuideStep> steps = GUIDES.get(upgradeId);
		if (steps == null || state == null)
		{
			return out;
		}
		for (GuideStep step : steps)
		{
			if (step.supplyItem > 0 && step.supplyQty > 0)
			{
				int owned = state.itemCounts.getOrDefault(step.supplyItem, 0);
				int altOwned = step.altItem > 0
					? state.itemCounts.getOrDefault(step.altItem, 0) : 0;
				if (owned < step.supplyQty && altOwned == 0)
				{
					out.add(Engine.fmt(step.supplyQty - owned) + " more "
						+ step.supplyName + " (have " + Engine.fmt(owned)
						+ " / " + Engine.fmt(step.supplyQty) + ")");
				}
			}
		}
		return out;
	}
}
