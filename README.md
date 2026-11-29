# VerityCareTaker_2026 – Emoji Pet

A real-time virtual pet game in Java Swing (CS310 Object Oriented Programming II, KFU).
Adopt a Smiley, Cat or Devil emoji pet in one of three save slots and keep it alive.
Its needs keep dropping in real time, even while the game is closed.

## Packages
| Package | Contents |
|---|---|
| `com.emojipet.model` | pets, stats, items, inventory, wallet, save slot, exceptions, game constants |
| `com.emojipet.engine` | game controller, clock thread, time simulator, shop, listener interface |
| `com.emojipet.data` | `SaveManager`: saves each slot as a text file |
| `com.emojipet.gui` | every screen: `Main`, `MainFrame`, slot, adopt, game, shop and death screens |

## Running
* Main class: `com.emojipet.gui.Main`
* NetBeans: add the `src` folder as the source folder, set the main class in Project Properties → Run, then **Clean and Build** to get `dist/*.jar`.
* Command line:
  ```
  javac -d bin $(find src -name "*.java")
  cp -r src/images bin/
  jar cfe EmojiPet.jar com.emojipet.gui.Main -C bin .
  java -jar EmojiPet.jar
  ```

## Notes
* Saves are stored in `EmojiPetSaves/slot1.txt … slot3.txt` in the user's home folder.
* `GameConfig.TIME_SCALE` speeds up time for testing (e.g. 60 = one game hour per real minute). It must be **1** in the submitted game.
* Pictures go in `src/images` (see `src/images/README.txt`). Any picture that has not been drawn yet is replaced by a stand-in drawn with Java 2D.
