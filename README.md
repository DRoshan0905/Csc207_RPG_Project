# CSC207 RPG Project

A Java Swing turn-based RPG battle game. You build a party of up to five heroes from six characters (Warrior, Warrior 2, Paladin, Mage, Bowman, Wizard) and fight wave after wave of randomly drawn monsters (Slime, Bat, Mushroom), with a boss every second wave. Fighters have HP, attack, defense and speed. You choose actions and targets; the game handles turn order, damage, items, status effects and battle outcomes. Runs can be saved and continued later.

## Team

| Member | GitHub | Owns |
|---|---|---|
| Ryder Lin | Ryder-Lin1 | Items, running away, battle results, enemy drops, status effects, turn flow |
| Roshan Dahal | DRoshan0905 | Combat system: attack, defend, hero skills, targeting, speed-based turn order, combat animations|
| Nina Li | numanuma01 | Waves, bosses, finishing-blow rewards, save and continue, battle log |
| Sadiq | nezhadiseyedsadiq | Party management, character selection, team formation and synergy, random encounters, battle music |

## User stories

- **Roshan:** As a player, I want to attack, defend or use a hero's skill on the enemy I choose, with faster fighters acting first.
- **Ryder:** As a player, I want to use items, run from a fight, and see a summary when a battle ends.
- **Nina:** As a player, I want to fight harder waves and bosses, and save my run to continue later.
- **Sadiq:** As a player, I want to customize my party, arrange hero formations, and unlock team synergies to develop different strategies against randomized enemies.

## Use cases

Each use case lives in its own `use_case` package with an interactor, input and output boundaries, and matching controller, presenter and view model in `interface_adapter`.

### Roshan: combat

| Use case | What the player gets | Code |
|---|---|---|
| Attack, Skill, Defend | Hit an enemy, use a hero's special skill, or guard to take 80% less damage | `use_case/Combat` (`Combat.Attack`, `Skill`, `Defend`) |
| Select a target | Pick a target with Left/Right, the mouse or Enter; only valid targets can be chosen | `use_case/targeting` (`TargetSelection`, `TargetRules`) |
| Speed-based turn order | Faster fighters act first; the tracker shows who is next | `entity/TurnScheduler`, `SpeedTurnOrderPolicy` |
| Battlefield presentation | Action buttons, attack/skill animations, target highlighting and turn preview cards| `view/BattleView`, `CombatAnimation`, `BattleCardRenderer`, `TargetSilhouette`, `TurnOrderTracker` |

### Ryder: items and battle flow

| Use case | What the player gets | Code |
|---|---|---|
| View items | The item menu, with items nobody can use right now dimmed | `use_case/view_items` |
| Use an item | Heal, revive, buff a hero, weaken or poison an enemy, with an effect on the target | `use_case/use_item` |
| Collect enemy drops | Defeated enemies may drop an item straight into the inventory | `use_case/enemy_drops` |
| Apply status effects | Poison deals damage at the start of the poisoned fighter's turn | `use_case/status_effects` |
| End a turn | Drops, the next turn and status effects happen in the right order | `use_case/end_turn`, `use_case/next_turn` |
| Enemy turn | Each enemy attacks a random living hero | `use_case/enemy_turn` |
| Run from battle | Escape based on party speed (20–90%); no running from bosses | `use_case/run` |
| Show battle results | Victory, defeat or escape, with turns taken, items used and fighters left | `use_case/battle_results` |

### Nina: progression and saving

| Use case | What the player gets | Code |
|---|---|---|
| Advance to the next wave | Stronger enemies each wave and a boss every second wave; the party and items carry over | `use_case/WaveProgression` |
| Finishing-blow rewards | A hero who defeats an enemy gets a small random stat boost | `entity/Battle`, `entity/Fighter` |
| Save the game | Save or Save & Exit writes the whole run to `~/.rpg-project/save.json` | `use_case/save_load` (`SaveGameInteractor`) |
| Continue a saved game | Restore the saved battle, party, enemies, background and turn | `use_case/save_load` (`LoadGameInteractor`) |
| View the battle log | Combat history across waves, live or from the save | `use_case/battle_log` |

### Sadiq: character selection, team formation and encounters

| Use case | What the player gets | Code |
|---|---|---|
| Select characters | Inspect each hero's portrait, HP, attack, defense and speed. Choose up to five distinct heroes from six. | `use_case/party_management`, `interface_adapter/party`, `view/PartyPicker` |
| Arrange the formation | Drag a hero into the front or a later slot. Inserting or removing a hero keeps the rest in order. | `view/PartyPicker`, `PartyInteractor` |
| Activate team synergies | Warrior + Warrior 2 grants the team +10% attack. Mage + Wizard grants +10% skill damage. Both bonuses can apply together. | `entity/HeroDefinition`, `Battle`, `Fighter` |
| Read party and battle cues | The acting hero's card rises for their turn. PR #101 adds a buff summary, green slot bonuses and battle stat chevrons. PR #102 grays out heroes already on the team. | `view/PartyPicker`, `BattleView`, `HeroPortraitCue` |
| Load battle artwork | Sprites, animations, backgrounds and icons are cached locally after retrieval through the GitHub Contents REST API. | `data_access/GameDataAccessObject`, `GitHubAssetClient` |
| Generate an encounter | Three random enemies (one species for bosses) and one of 24 backgrounds | `use_case/encounter` |
| Play battle music | Each background has its own theme. Boss fights use the boss theme on every background. | `use_case/music` |

#### Design diagrams

- [Party picker class diagram](docs/uml/party-picker.puml) ([PNG](docs/screenshots/uml-party-picker.png))
- [Team selection sequence](docs/uml/party-selection-flow.puml) ([PNG](docs/screenshots/uml-party-selection-flow.png))
- [Battle music class diagram](docs/uml/battle-music.puml) ([PNG](docs/screenshots/uml-battle-music.png))

The party diagrams follow hero IDs from the picker through formation previews and validation to encounter creation. The music diagram shows how a boss overrides the background theme and how the playback worker loops and releases the selected WAV.

## Pull requests

Every feature goes through a pull request using our PR template (description, design principles, tests, screenshot) and is reviewed by a teammate before merging.

### Roshan

| Area | PRs |
|---|---|
| Project setup and README | #1, #39 |
| Clean Architecture refactor | #11 |
| Hero skills and action buttons (OCP, SRP) | #13, #48 |
| Combat integration/rollback, attack and defend damage policies | #43, #46 |
| Speed-based turn system and turn tracker | #56 |
| Reusable target selection and visual indicators | #57 |
| Battle card rendering (SRP, regression tests) | #106 |

### Ryder

| Area | PRs |
|---|---|
| Items: healing, revive, weaken, buff, poison | #2, #15, #18, #54, #55 |
| Item menu: target selection, keyboard and scroll arrows, dimmed unusable items | #60, #74 |
| Items and Run button icons, item effects | #65, #66 |
| Run from battle | #51 |
| Battle results screen | #52 |
| Enemy item drops | #53 |
| Clean Architecture: moving adapters, NextTurn, EnemyTurn, EndTurn, `Battle` encapsulation, architecture tests | #50, #59, #81 |
| Repository cleanup and a test fix | #16, #58 |

### Nina

| Area | PRs |
|---|---|
| Wave progression and boss waves | #40, #42, #47 |
| Finishing-blow rewards | #41 |
| Save, continue and battle log | #49, #61, #62 |
| Save/load and combat tests | #67, #68 |
| Clean Architecture: save/load boundaries, BattleView dependencies | #69, #70 |

### Sadiq

| Area | PRs |
|---|---|
| Party management and character-selection boundaries | [#73](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/73), [#91](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/91) |
| Random encounters and backgrounds | [#75](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/75) |
| Original slot placement, formation bonuses, synergy display and raised-card work (merged into feature branches) | [#76](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/76), [#77](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/77), [#78](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/78), [#79](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/79) |
| Background and boss music, Java soundtrack renderer | [#80](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/80), [#89](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/89) |
| GitHub Contents REST API for assets | [#90](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/90) |
| Keyboard focus styling | [#92](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/92) |
| Drag-and-drop party formation and active hero battle card | [#98](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/98), [#99](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/99) |
| Warrior 2, unique heroes and class-pair bonuses | [#100](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/100) |
| Team and battle buff indicators, unavailable roster cards | [#101](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/101), [#102](https://github.com/DRoshan0905/Csc207_RPG_Project/pull/102) |

## Architecture

```
src/main/java/
├── app/                 # Entry point and wiring of every use case
├── entity/              # Battle, Fighter, Inventory, items, status effects, turn order, damage policies
├── use_case/            # One package per use case: interactor, boundaries, input/output data
├── interface_adapter/   # Controllers, presenters and view models
├── data_access/         # Asset download and cache, item catalog, drop tables, JSON save file
└── view/                # Swing windows, battle rendering, item menu, party picker
```

The core dependency rule is enforced by architecture tests:

- `DependencyRuleTest` fails the build if an entity imports anything outside `entity`, or a use case imports `interface_adapter`, `view`, `data_access` or `app`.
- `CleanArchitectureTest` checks the outer layers and how each feature is wired:
    - `interface_adapter` and `data_access` never import the view.
    - Views never change the battle directly, and they don't make enemy decisions or run the end-of-turn steps.
    - Every interactor implements its input boundary, every presenter its output boundary, and controllers only know the input boundary.
- `TurnArchitectureTest` and `TargetingArchitectureTest` guard the turn order and targeting designs.

`BattleView` still reads entities such as `Fighter` to draw HP bars and stats. That dependency points inward, so it follows the Dependency Rule. However, the view model exposes mutable Fighter references and the combat controller receives an Action and Fighter directly; dedicated boundary data objects would improve isolation.

### Design highlights

- **Strategy pattern:** `DamagePolicy` (`BasicDamagePolicy`, `HeroSkillDamage`) decides damage, and `TurnOrderPolicy` (`SpeedTurnOrderPolicy`) decides turn order. `Battle` and `TurnScheduler` only call the interface.
- **Open/Closed:** new hero damage strategies can be registered in `SkillRegistry` without changing `Battle` or the damaging-action template. Status effects implement `StatusEffect`; persistence may also need updates for new effect types.
- **Template Method:** `Combat.DamagingAction.execute()` is final and handles attacker/target checks and result reporting; `Attack` and `Skill` supply the damage policy.
- **Single Responsibility:** `BattleCardRenderer` draws stat cards, `CombatAnimation` calculates positions and selects sprite frames, and `BattleView` coordinates animation timing and controller calls.
- **Dependency Inversion:** use cases own their storage interfaces (`GameSaveRepository`, `ItemDataAccessInterface`), and `data_access` implements them.
- **Encapsulation:** `Battle` keeps its teams and state private. Other code reads read-only lists through `getPlayers()`, `getEnemies()` and `isEnded()`.

## Design diagrams

### Nina — Wave progression, bosses, and saving

- [Wave progression and finishing-blow rewards](docs/uml/wave-progression.puml) ([PNG](docs/screenshots/uml-wave-progression.png))
- [Boss wave selection and enemy scaling](docs/uml/boss-waves.puml) ([PNG](docs/screenshots/uml-boss-waves.png))
- [Save and continue](docs/uml/save-load.puml) ([PNG](docs/screenshots/uml-save-load.png))

These diagrams show how Next Wave carries the party, inventory and battle log forward, and how every second wave scales one enemy into a boss. The save and continue diagram shows how a battle checkpoint passes through `GameSaveRepository`, the interface shared by the save and load use cases.

### Roshan — Combat system

- [Combat and damage policies](docs/uml/combat-damage.puml)
- [Target selection and turn ordering](docs/uml/targeting-turn-order.puml)

These diagrams illustrate the combat action hierarchy, damage strategies, target selection and speed-based turn scheduling.

### Ryder — Items and battle flow

- [Items, status effects and drops](docs/uml/items-status-effects.puml)
- [End of turn, enemy turn, running and results](docs/uml/turn-flow-run-results.puml)

These diagrams illustrate the item hierarchy and the `ItemTarget` interface items act on, status effects, inventory and drop tables, and how `EndTurnInteractor` runs drops, the next turn and status effects in order.

## Entities

| Entity | Responsibility |
|---|---|
| `Fighter` | A hero or monster: HP, attack, defense, speed, guarding, buffs, debuffs and status effects |
| `Battle` | Both teams, turn order, attacks, defending, escape, battle log and win/loss state |
| `HeroDefinition` | The six selectable heroes and their starting stats |
| `TurnScheduler`, `TurnOrderPolicy` | Whose turn it is, in an order set by the policy |
| `DamagePolicy` | How much damage an attack or skill deals |
| `Inventory`, `Item`, `ItemKind` | Items and quantities; each item says what kind it is (healing, revive, buff, weaken, status effect) |
| `HealingItem`, `ReviveItem` | Restore HP, or revive a defeated hero at half HP |
| `BuffItem`, `WeakenItem` | Raise a hero's or lower an enemy's ATK or DEF for the battle; uses stack within limits |
| `StatusEffect`, `PoisonEffect`, `StatusEffectItem` | Effects that last several turns, such as Poison Vial (8% of max HP for 3 turns) |
| `DropTable`, `ItemDrop` | What each enemy type can drop |

## API usage

The game uses the `rpg-battle-system` and `medieval-fantasy` packs from the [Superpowers Asset Packs repository](https://github.com/sparklinlabs/superpowers-asset-packs). For example, the client sends a `GET` request for the [battle effects directory](https://api.github.com/repos/sparklinlabs/superpowers-asset-packs/contents/rpg-battle-system/fx?ref=master) with `Accept: application/vnd.github+json` and `User-Agent: CSC207-RPG`.

`GameDataAccessObject` checks `superpowers-cache/` first. On a miss, `GitHubAssetClient` requests the asset's directory from the [GitHub Contents REST API](https://docs.github.com/en/rest/repos/contents#get-repository-content) on the asset repository's `master` branch. It reads the file's `download_url` with Gson and checks the download against GitHub's byte count and blob hash. The DAO validates the image before saving it. Sibling files share one directory lookup. Cached assets work offline, and no API key is required. Original artwork by Pixel-boy / Sparklin Labs, licensed CC0.

**Presentation demo.** Start a battle once from the repository root to warm the cache, then close the game. Rename `superpowers-cache/fx/5.gif` to `5.gif.demo-backup` in the same folder. Restart the game and start a battle. Every battle loads this attack effect. The run console prints `Loading asset metadata: https://api.github.com/repos/sparklinlabs/superpowers-asset-packs/contents/rpg-battle-system/fx?ref=master`, and a fresh `5.gif` appears. Open that URL in a browser to show the JSON entry and its `download_url`. Restart with the same encounter using Continue to demonstrate a cache hit. If the network is unavailable during the demo, rename the backup to `5.gif` to restore the cached effect.

## How to run

**Requirements:** JDK 11 or newer; Maven, or IntelliJ IDEA with Maven support; internet access for assets that aren't cached yet.

1. Clone the repository and open it in IntelliJ IDEA. Let Maven import `pom.xml`.
2. Run `app.Main` (`src/main/java/app/Main.java`).
3. Choose **New Game**. Click a hero in the middle column to inspect their stats on the right, or drag their portrait directly into **Your team** on the left. The top slot is the front battle position.
    - Drop on a filled slot to insert the hero there. Drop on an empty slot or use **Add to Team** to fill the next available position.
    - Choose one to five distinct heroes. Bring both Warriors for +10% team attack, Mage and Wizard for +10% team skill damage, or both pairs for both bonuses.
    - To remove a hero, click their slot and choose **Remove from Team**. Once at least one slot is filled, choose **Start Battle**.

4. In battle, pick an action:
    - **Attack** or **Skill**, then choose a living enemy.
    - **Defend** to guard.
    - **Items** to open the inventory. Move with Up/Down or the ▲/▼ buttons, press Enter to pick an item, choose its target with Left/Right or the mouse, and press Enter again. Escape goes back a step.
    - **Run** to try to escape. The chance depends on your party's speed against the enemies' (20–90%), a failed attempt uses the hero's turn, and you can't run from a boss.
5. Defeated enemies may drop an item, which goes straight into the inventory. Each enemy type has its own drop table, and bosses always drop a Super Potion or Revive.
6. When a battle ends, the results screen shows victory, defeat or escape. After a victory, **Next Wave** continues with your party and items. **Play Again** starts a new run, and **Quit** closes the game.
7. **Save** or **Save & Exit** writes a checkpoint to `~/.rpg-project/save.json`; a save requested during an action waits for the turn to finish. **Battle Log** shows the combat history across waves.
8. On the title screen, **Continue** restores the saved battle and **View Saved Log** opens its history. Starting a new game keeps the old save until you confirm replacing it.

## Testing

```
mvn clean test
```

The JUnit tests cover entities, every use case, presenters and controllers, save files, Swing interaction for the item menu and party picker, and the architecture rules above.

## Code style (Checkstyle)

Every Maven build runs [Checkstyle](https://checkstyle.org/) before compiling, on both `src/main` and `src/test`. Any violation fails the build, so `mvn test` only passes on code that follows the team style. To check style on its own:

```
mvn checkstyle:check
```

- **Rules:** `config/checkstyle/checkstyle.xml`, covering imports (no star or unused imports), naming, braces, whitespace, line length (120), method length, parameter count and field visibility.
- **Known exceptions:** `config/checkstyle/suppressions.xml` lists the few files we have not refactored yet, with the reason for each, such as the long painting methods in `BattleView`. Remove an entry once that code is fixed.
- **IntelliJ:** install the CheckStyle-IDEA plugin and add `config/checkstyle/checkstyle.xml` as the active configuration to see violations while you type.

## Battle music

Each of the 24 battle backgrounds has its own instrumental loop, and boss fights use a faster boss theme. Music stops at the results screen or when the window closes. Playback uses Java Sound and works offline.

The soundtrack is original music synthesized for this project. The game plays the bundled WAV files in `src/main/resources/music/`. To render all 25 tracks, run `java tools/RenderSoundtrack.java` from the repository root with JDK 11 or later. The output goes to `target/rendered-soundtrack/`. See the [renderer instructions](tools/README.md) for details.
