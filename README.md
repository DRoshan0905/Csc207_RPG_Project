CSC207 RPG Project
Team Information
Team Members
- Ryder Lin
- Roshan Dahal
- Nina Li
- Sadiqn
Project Description
Domain
A Java Swing turn-based role-playing game (RPG) battle application. A party selected from five heroes (Warrior, Paladin, Mage, Bowman, and Wizard) faces three randomly drawn enemies in ordinary waves. Each slot can be a Slime, Bat, or Mushroom, so a species can appear more than once. Fighters have HP, attack, defense, and speed statistics. Players select combat actions and enemy targets while the game manages turn order, damage, defending, and battle outcomes.

The application includes animated sprites and effects, fighter portraits and HP displays, a turn-order tracker, and an inventory system with healing, revival, hero-buffing, enemy-weakening, and status-effect items. Assets are retrieved from Sparklin Labs' Superpowers asset packs and cached locally.
### Team formation bonuses

The team builder shows each active pair and its bonus as you edit the lineup. When two hero types have pairs, it also shows their combined percentages.

Every two heroes of the same type grant one team-wide bonus, regardless of position. Three of a type give one pair; four or five give two. Bonuses use the selected lineup for the whole run, including defeated heroes.

| Hero pair | Bonus per pair |
|---|---|
| Warrior | +10% attack |
| Paladin | +10% defense |
| Mage | +10% skill damage |
| Bowman | +10% speed |
| Wizard | +5% attack and +5% skill damage |

Percentages for the same stat add together before rounding down. Attack and defense bonuses use the hero's base stat including wave and finishing-blow gains; item bonuses keep their own amounts and caps. Skill damage bonuses apply to the resolved skill hit. Formation bonuses are derived again when loading a save.

User Stories

Team Member	MVP Use Case
Roshan Dahal	Combat actions, targeting, damage, defending, skills, and battle presentation
Ryder Lin	To be confirmed
Nina Li	To be confirmed
sadiqn	View available fighters and confirm the battle party


Entities
Fighter
Represents a hero or monster with a name, team affiliation, maximum/current HP, attack, defense, speed, and guarding state. Provides behavior for taking damage, healing, defending, and checking whether the fighter is alive.
Battle
Maintains hero and enemy teams, speed-based turn order, the active fighter, attacks, defending, turn advancement, and win/loss state.
Inventory
Stores items and quantities available to the party.
Item
Common item abstraction used by consumable item implementations.
HealingItem
Restores an eligible target's HP.
ReviveItem
Revives an eligible defeated target.
BuffItem
Raises a hero's ATK or DEF for the rest of the battle (Power Tonic ATK +25%, Iron Skin DEF +30%). Uses stack, up to +50% of the base value; buffed stats show in green with ↑ on the hero's card.
WeakenItem
Lowers an enemy's ATK or DEF for the rest of the battle. Uses stack, but a stat never drops below half of its base value.
StatusEffect / PoisonEffect / StatusEffectItem
Effects that last several turns. Poison Vial poisons an enemy for 3 turns, dealing 8% of its max HP at the start of each of its turns; active effects and turns left show under the enemy (e.g. "Poison 2"). New effects implement StatusEffect without changing Battle.
ItemTarget
Interface for entities that can be targeted by an item.
Stat / TargetSide
The stats items can change (ATK, DEF) and which side an item is used on (heroes or enemies).
API Usage
API / Asset Source: Sparklin Labs — Superpowers Asset Packs (GitHub-hosted files)

Repository: https://github.com/sparklinlabs/superpowers-asset-packs

How it is used in the program: GameDataAccessObject downloads publicly hosted character sprites, enemy sprites, animations, backgrounds, and item artwork. The assets are cached in superpowers-cache/ for reuse. Downloads use standard HTTP requests; no authentication or API key is required. The GitHub raw-content service is an asset host, not a gameplay API.

Credits: Original artwork is attributed to Pixel-boy / Sparklin Labs. See the asset repository for its CC0 licensing information.
Design Diagrams
UML Class Diagram
To be added after reviewing the final code structure. Key classes include Battle, Fighter, Combat, Inventory, the item entities, GameDataAccessObject, BattleView, and the item use-case/controller/presenter classes.
Sequence Diagrams
To be added. Recommended sequences: Attack a Target, Defend, and Use Item.
Architecture
The project organizes code into the following packages:
src/main/java/
├── app/                 # Application entry point and wiring
├── entity/              # Battle, Fighter, Inventory, Item entities
├── use_case/            # Combat, item, run, next-turn and other application logic
├── interface_adapter/   # Combat, item, run, results, drop, status-effect and next-turn controllers, presenters, view models
├── data_access/         # Asset loading, caching, item catalog, drop tables
└── view/                # Swing interface and battle rendering
The application is being refined toward Clean Architecture and SOLID principles. The combat controller, presenter and BattleViewModel live in interface_adapter/combat, so the use_case layer no longer depends on the view (checked by DependencyRuleTest). Views never change game state directly: ending a turn goes through the NextTurn use case, and RunInteractor counts the escaping turn itself. CleanArchitectureTest enforces this, along with the layer rules for interface_adapter and data_access and the boundary wiring of the item, run, results, drop, status-effect and next-turn features. BattleView still reads entities such as Fighter to draw HP bars and stats; that read-only dependency points inward and is allowed by the Dependency Rule.
How to Run
Requirements
- JDK 11 or newer
- Maven, or IntelliJ IDEA with Maven support
- Internet access for assets that are not already cached
Steps
1. Clone this repository and open the project in IntelliJ IDEA.
2. Allow Maven to import the pom.xml project.
3. Run src/main/java/app/Main.java (the app.Main class).
4. Choose **New Game** to view the five available heroes and their starting HP, attack, defense, and speed. Select a hero card and use **Add to Team** to fill the first empty slot. Use **Place in Slot** to choose any of the five positions; choosing an occupied slot replaces that hero. To exchange two teammates, click the first, choose **Swap Slots**, then click the second. Empty slots are skipped when battle starts. Build a team of one to five, including repeated hero types. The top slot is the front battle position. Click a filled slot and use **Remove from Team** to close the gap. Press **Start Battle** to use your team in slot order. **Next Wave** carries this party forward, **Continue** restores the saved lineup, and **Play Again** opens a fresh picker.

   Select an action in the battle window. For Attack or Skill, select a living enemy target. Use Defend to guard, Items to open the inventory, or Run to try to escape. In the item menu, use Up/Down (or the ▲/▼ buttons) to move through the list and Enter to pick an item; then choose its target with Left/Right or the mouse and press Enter, just like an attack. Escape goes back a step. Escape chance depends on your party's speed compared to the enemies' (20–90%); a failed attempt uses the hero's turn, and you can't run from a boss.
5. When a battle ends, a results screen shows victory, defeat or escape, with turns taken, items used, heroes standing and enemies defeated. After a victory, click **Next Wave** to continue; your party and remaining items carry forward. **Play Again** starts a new run from wave 1, and **Quit** closes the game.
6. Defeated enemies may drop an item (for example "Slime dropped a Potion!"), which goes straight into the party's inventory and carries over between waves. Each enemy type has its own drop table in `DropTableCatalog`, and bosses always drop a Super Potion or Revive.
7. Use **Save** or **Save & Exit** to write a checkpoint to `~/.rpg-project/save.json`.
   A save requested during an action waits for the turn to finish. **Battle Log** shows
   your combat history across waves.
8. On the title screen, **Continue** restores the saved battle and **View Saved Log**
   opens its combat history. Version 2 and 3 Superpowers saves are readable. Starting
   a new game keeps the previous save until you confirm replacing it.

Run the Maven build from the project root:
mvn clean test
The tests in `src/test/java/` cover wave advancement, stat scaling, and inventory carryover.
Notes
- HeroDefinition supplies the five selectable heroes and their starting stats. The Encounter use case pairs the chosen party with three independent enemy draws on ordinary waves. Even waves draw one species for the boss.
- Each new encounter draws one of the 24 battle backgrounds. Continue restores the saved enemies and background.
- Skills currently use the same attack damage method as regular attacks, although they have distinct animation handling.
- The project currently supports item inventory and item use; the older README's statement that Items is only a placeholder is outdated.
- New changes should be tracked with issues, reviewed via pull requests, and accompanied by appropriate unit tests and manual UI verification.
