# UIM Bank

A bank window for Ultimate Ironmen. Click the chest button on screen and
"The Bank of *your username*" opens: everything you own in one
bank-style window, with a tab for each place your items are stored.

## How it works

- **Chest button** — click to open/close the window, drag to move it
  (position is saved). The window itself can be dragged by its title bar.
- **Tabs** — ∞ shows everything combined; the other tabs are your
  storages: inventory, equipment, looting bag, rune pouch, costume room
  furniture (armour case, magic wardrobe, fancy dress box, cape rack,
  toy box, treasure chest), bookcase, STASH units, tool leprechaun,
  seed box, tackle box and death storage. A storage only gets a tab
  when it holds something.
- **Search** — click the search box and type to filter the current tab
  by item name. Esc clears, Enter unfocuses.
- **Hover** an item to see its name, total quantity, and which
  storages hold it.
- The title shows your total wealth at Grand Exchange prices, and the
  top-left number is your distinct item count, like a real bank.

## Detection, honestly

Inventory and equipment are read live. Every other storage can only be
read by the game while its interface is open, so UIM Bank **remembers
the last contents it saw** for each one (saved per account profile) and
updates them every time you open that storage in game. Open your
looting bag, costume room furniture, STASH units etc. once with the
plugin on and they appear; after that they stay up to date whenever you
open them again. If you change a storage's contents without opening
its interface (for example dying with a deathbank full), the tab can be
stale until you next open it.

Viewing and search only — nothing here can withdraw items, and the
plugin is read-only: no automation, no input simulation, no network.

## Author

Toinou974
