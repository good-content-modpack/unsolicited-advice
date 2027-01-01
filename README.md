# Unsolicited Advice

Forge 1.20.1 / Java 17. No campaign, shared machine or settlement blame; correspondence follows personal events. T1/T2/T4 have 12/80/8 cases respectively in `Circular.java`. The 60 utility referrals are split evenly over five Spiritmongers. They use personal pickup, placement, crafting, eating or smelting events (separate actions, not stack sizes). They share the usual cooldown and never influence stock. Representatives do not trade. The two stairs follow-ups are variants. `Incidents.java` watches provider events, inventory interactions and damage. It does not know a player's intentions: e.g. an onion is a joke, the container count is measured. Dispatch expires after two minutes of failed attempts. No queued catch-up after logout. The runner recoils instead of moving the player.

## Outstanding Action Items

After Scout Your Spawn finalizes a player's first kit and releases them from spectator mode, give them one ordinary Create clipboard with seven unchecked entries sampled without replacement from [100 teasers](authoring/clipboard-sources.md). Other players can draw overlapping lists. Edit it normally or craft it alone to clear it. No objectives are tracked. No retroactive login grants. A full inventory delays delivery; a separate Lineage receipt prevents replacement after disposal, death or reconnect. A successor generation gets fresh paperwork after its kit is finalized. As with other cross-save grants, a crash between receipt commit and inventory save can lose the item rather than duplicate it.

Set `starterClipboard = false` in `serverconfig/unsolicited_advice-server.toml` to disable issuance independently of visits. Existing clipboards remain usable. Check two fresh players through actual kit selection, an inventory-full start, editing, clearing, reconnect, death and a successor generation before claiming live qualification.

## Build and proofread

From this checkout, supply `BC_CUSTOM_MOD_JAR_DIR` pointing at the matching provider jars (or build the sibling providers in `build.gradle.kts`), then `./gradlew verifyFast stageRuntimeJar`. Use only `build/libs/unsolicited-advice-0.1.0.jar` for a future approved deployment. `authoring/art.py` regenerates the sprites with Pillow. Print the text and advertiser colours without launching Minecraft:

```sh
javac -encoding UTF-8 -d build/proof src/main/java/com/goodcontent/advice/Circular.java authoring/Proof.java
java -cp build/proof com.goodcontent.advice.Proof > build/proof.html
```

## Before activation

This adds registry entries. Use matching client/server candidates and disposable worlds. Test spawn paths, approach/retreat and combat vetoes, sign placement/removal across unloaded chunks and restarts, right-click layout at narrow and wide scales, toss/fire and item frames, chest counts, direct drinking vs Curios, repair suppression, runner kills without spirit or XP rewards, two-player cooldown isolation, Lineage persistence, and accumulated drop/render cost. Flame disposal means a tossed copy destroyed in fire, not inferring who fuelled an automated furnace. Inventory and condition signals are evidence, not proof of ignorance. Verify with actual providers before relying on event order, especially cancelled flint strikes. Do not alter ordinary wandering trader configuration.

Rollback for an existing world: set `visits = false` in `serverconfig/unsolicited_advice-server.toml` with the server stopped. Retain the mod and its registered blocks/items. Restore backups instead of loading a world containing new registry content on an old build.
