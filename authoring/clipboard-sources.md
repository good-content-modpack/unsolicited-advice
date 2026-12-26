# Outstanding Action Items · editorial source notes

100 optional teasers for Good Content. The [runtime text file](../src/main/resources/outstanding-action-items.txt) has just the copy, in this order. The explanations and identifiers below are for review, not for the player. Build 185 is the evidence baseline for the objectives, not the build introducing the clipboard.

**Scope.** Build 185, server ZIP SHA-256 `157d8a0efbfa07a4d4bdc54958ab0c0db5c1f520913d15afc9f911ceb491e758`. References were checked against the packaged files, including pack recipe overrides. `mod:recipe` means `data/mod/recipes/recipe.json` in a mod JAR. Other `data/` paths name a pack or mod resource; JS paths start at `kubejs/server_scripts/`. Dotted references are compiled classes or English translation keys. The text sometimes proposes a player-built combination, such as using a fission turbine to drive a flour mill, not a single named feature. Quantities are targets, not guarantees. These are content checks, not 100 completed survival runs or proof of every prerequisite.

**Editorial rules.** A player can attempt each alone. No shared attendance, external story, cosmic horror, compulsory order or rewards. A mix of ambitious and trivial assignments is intentional. Sample seven different entries per person, with no category weighting or cross-player exclusions. Wiping the clipboard is an intended use.

**Fit check.** Estimated from Create 6.0.8 `ClipboardScreen.validateTextForEntry`, 150 px wrap and a total under 185 px. The seven tallest entries together are estimated at 147 px in Minecraft 1.20.1 default ASCII, plain text, no icons or heading. This is not a screenshot or a test of other fonts.

### 01. Reassign a shovel to the defence budget.

The Tinkers Battle Spade is a buildable combat tool with a pack-owned shovel definition.

`tinkers_battle_spades:battle_spade` · `data/tinkers_battle_spades/tinkering/tool_definitions/battle_spade.json`

### 02. Conduct a site visit to Venus. Keep it brief.

Venus is a direct destination from Earth orbit, not a Font.

`data/creatingspace/creatingspace/rocket_accessible_dimension/earth_orbit.json` · `data/creatingspace/creatingspace/rocket_accessible_dimension/venus.json`

### 03. Use a computer to authorise a single lamp.

An OC2R computer can emit a redstone signal through its Redstone Interface.

`data/oc2r/recipes/computer.json` · `data/oc2r/recipes/redstone_interface.json` · `block.oc2r.redstone_interface.desc`

### 04. Reclassify a potato as live ammunition.

The Potato Cannon fires produce. Create has an advancement for defeating an enemy with it.

`create:mechanical_crafting/potato_cannon` · `advancement.create.potato_cannon.desc`

### 05. Source a bird rated for eight mid-air jumps.

A black moa egg hatches into a moa with eight mid-air jumps. This colour is rare.

`aether:incubator` · `aether:black_moa_incubation` · `lore.item.aether.black_moa_egg`

### 06. Secure onion imports from the bee dimension.

Collect onion seeds from a Bumblezone Living Pollen Nursery. No actual diplomacy system required.

`data/seed_nurseries/tags/blocks/origin/bumblezone.json` · `item.seed_nurseries.farmersdelight_onion_seeds` · `com.goodcontent.seednurseries.LivingPollenNurseryBlockEntity`

### 07. Submit a bespoke rocket engine design by hand.

The Rocket Engineer Table generates a blueprint from player-specified engine properties.

`creatingspace:crafting/machines/rocket_engineer_table` · `block.creatingspace.rocket_engineer_table.tooltip.behaviour1`

### 08. Certify one rat to bottle water.

A Bottler rat on Harvest can fill glass bottles with water. This is not purification.

`rats:upgrades/bottler_upgrade` · `item.rats.rat_upgrade_bottler.desc`

### 09. Establish a freight corridor across a pond.

Give a Little Logistics tug a route between two docks on the same pond.

`littlelogistics:tug_route` · `data/littlelogistics/recipes/tug_dock.json` · `data/littlelogistics/recipes/barrel_barge.json`

### 10. Take the rocket to the Twilight Forest.

The pack adds the Twilight Forest to the rocket destinations from Earth orbit.

`data/creatingspace/creatingspace/rocket_accessible_dimension/earth_orbit.json` · `data/twilightforest/creatingspace/rocket_accessible_dimension/twilight_forest.json`

### 11. Delegate lunch to your backpack.

The Feeding Upgrade feeds its wearer from inventory. The pack gates it behind AE2.

`compat/retained/refactor__balance__169_backpack_post_ae2_utility_gates.js:28` · `item.sophisticatedbackpacks.feeding_upgrade.tooltip`

### 12. Make air available in liquid form.

The pack retains the Air Liquefier but adds its aerospace casing requirement.

`progression/60_aerospace.js:90` · `creatingspace:crafting/machines/air_liquefier`

### 13. Computerise the measurement of workplace stress.

The OC2R bridge exposes Create Stressometer readings to software. This measures mechanical stress.

`com.goodcontent.oc2rmachinecontrols.api.devices.StressometerDevice` · `create:crafting/kinetics/stressometer_from_conversion`

### 14. Submit the same photograph in triplicate.

Exposure has a native photograph-copying recipe. Keep the original and make copies.

`exposure:photograph_copying`

### 15. Consolidate four worms into one senior worm.

Four ordinary Starcatcher worms craft into one Almighty Worm.

`starcatcher:almighty_worm`

### 16. Run an empty train to a strict timetable.

Use a mob driver and a Train Schedule, without any freight or passengers.

`create:crafting/kinetics/schedule` · `create:crafting/kinetics/track_station` · `advancement.create.conductor.desc`

### 17. End reliance on a single dragon for steel.

The three Dragonforge recipes produce fire, ice and lightning Dragonsteel. These are variants, not ranked tiers.

`iceandfire:dragonforge/dragonsteel_fire_ingot` · `iceandfire:dragonforge/dragonsteel_ice_ingot` · `iceandfire:dragonforge/dragonsteel_lightning_ingot`

### 18. Certify a flying pig for passenger use.

Put a saddle on an Aether Phyg and ride it. No second player needed.

`aether:aether_saddle` · `aether.pro_tips.line.aether.phyg_saddle`

### 19. Increase seating capacity from zero to one.

A Create seat works as stationary furniture.

`create:crafting/kinetics/white_seat` · `block.create.seat.tooltip.summary`

### 20. Require the drill to advance without supervision.

Create's Mechanical Drill can be mounted on a powered moving contraption to excavate.

`data/create/recipes/crafting/kinetics/mechanical_drill.json` · `data/create/recipes/crafting/kinetics/gantry_carriage.json`

### 21. Automate production of manual crafting tables.

An AE2 Molecular Assembler can craft from a pattern for the vanilla table.

`data/ae2/recipes/network/crafting/molecular_assembler.json` · `data/ae2/recipes/network/blocks/pattern_providers_interface.json`

### 22. Raise freight capacity to 64 items per rat.

A Platter rat carries a full stack. Choose ordinary 64-stack goods.

`rats:upgrades/platter_upgrade` · `advancement.rats.rat_upgrade_platter.desc`

### 23. Procure a second sky for indoor bees.

The Mellarium has its own Skybox component; the pack supplies the fitted recipe.

`data/complicated_bees/recipes/mellarium_skybox.json`

### 24. Reclassify a blank wall as a computer monitor.

OC2R's Projector displays images on surfaces in front of it.

`data/oc2r/recipes/projector.json` · `block.oc2r.projector.desc`

### 25. Spend eight Control Spirits on stationery.

A Control Spiritmonger can roll a Create Clipboard. Stock rotates and isn't reserved.

`data/spirit_shard_trading/spiritcommerce/wandering_pool.json` · `entity.spirit_shard_trading.wandering_trader.control`

### 26. Extend oxygen coverage to the entire room.

Creating Space's Oxygen Sealer is designed to fill a room with oxygen.

`creatingspace:crafting/machines/oxygen_sealer` · `block.creatingspace.oxygen_sealer.tooltip.summary`

### 27. Make a clock large enough to see from a train.

A Create Clockwork Bearing drives player-built clock hands. Build the dial by the track.

`data/create/recipes/crafting/kinetics/clockwork_bearing.json` · `create:crafting/kinetics/track_station`

### 28. Specify lightning dragonsteel for a spade handle.

The pack makes this material craftable, assigns handle stats and gives the Battle Spade a Tinkers handle slot.

`data/kubejs/recipes/tconstruct/materials/dragonsteel_lightning.json` · `data/kubejs/tinkering/materials/definition/dragonsteel_lightning.json` · `data/kubejs/tinkering/materials/stats/dragonsteel_lightning.json` · `data/tinkers_battle_spades/tinkering/tool_definitions/battle_spade.json`

### 29. Supply the space programme with trousers.

Basic spacesuit leggings use Creating Space's sequenced fabric.

`creatingspace:basic_spacesuit_fabric` · `creatingspace:crafting/armor/basic_spacesuit_leggings`

### 30. Provide reserved parking for flying brooms.

Hexerei has broom stands and several craftable flying brooms.

`hexerei:mahogany_broom_from_mixing_cauldron` · `hexerei:mahogany_broom_stand`

### 31. Pressure the drone team. Target: 5 bar.

The pack's programmable PneumaticCraft drone has a 5.0-bar Pressure Chamber recipe.

`progression/81_pneumaticcraft_progression.js:47`

### 32. Promote a rat to head chef.

A Chef rat cooks held food and has its own confit byaldi recipe.

`rats:upgrades/chef_upgrade` · `rats:chef/confit_byaldi`

### 33. Maintain one sandwich in reserve at all times.

Farmer's Delight has both chicken and bacon sandwiches. Make two of either.

`farmersdelight:chicken_sandwich` · `farmersdelight:bacon_sandwich`

### 34. Give the apiary a diamond quota.

Breed Dimantic bees, then centrifuge their diamond combs. Diamonds are a chance output.

`data/complicated_bees/complicated_bees/mutation/mineral/dimantic.json` · `data/complicated_bees/complicated_bees/species/dimantic.json` · `complicated_bees:centrifuge/diamond_comb`

### 35. Reduce the visual impact of turrets. Use pink.

TaCZ Turrets has a Cherry camo using cherry leaves and pink dye. The pack gates its turret workbench electrically.

`tacz_turrets:cherry_camo` · `compat/retained/refactor__balance__174_tacz_turrets_electrical_gate.js:17`

### 36. Introduce a formal Bonking procedure.

Tinkers' Bonking ability lets an eligible charged tool launch a foe.

`tconstruct:tools/modifiers/ability/bonking` · `modifier.tconstruct.bonking.description`

### 37. Extend both arms without increasing headcount.

Dual-wield two Extendo Grips for extra reach. Create explicitly recognises the pairing.

`create:mechanical_crafting/extendo_grip` · `advancement.create.extendo_grip_dual.desc`

### 38. Commission a cannon to build a shed.

A Schematicannon places a saved schematic using supplied building materials.

`data/create/recipes/crafting/schematics/schematicannon.json`

### 39. Convert unsolicited mail into process heat.

Unsolicited Advice leaflets provide 100 furnace ticks each. Several can fuel a job.

`com.goodcontent.advice.Advice$Leaflet`

### 40. Sink a boat for the benefit of one fish.

Starcatcher accepts boats as aquarium decorations. Use a miniature, not a shipwreck.

`starcatcher:aquarium` · `emi.info.starcatcher.aquarium.1`

### 41. Convert one meteor crystal into eight pipes.

Meteor Certus is an input for Pretty Pipes logistics. These are item pipes, not water pipes.

`progression/20_meteor_logistics.js:26`

### 42. Give the fish a calendar of their own.

Paper and a fish make the Fish of the Day Calendar.

`starcatcher:fish_of_the_day_calendar`

### 43. Justify the wok purchase with pineapple fried rice.

The pack ports pineapple fried rice to a wok recipe with a bowl and feast output.

`progression/84_cooking_recipes.js:69`

### 44. Ensure the shed is served by a lift.

An Elevator Pulley serves floors marked by contacts; a two-storey shed is sufficient.

`data/create/recipes/crafting/kinetics/elevator_pulley.json` · `create.ponder.elevator_pulley.text_16`

### 45. Make pebbles a core part of nuclear policy.

The installed NuclearCraft fork supports a pebble-bed reactor, distinct from its solid and molten-salt families.

`fission_reactors:fabrication/pebble_bed_fission_controller`

### 46. Convert blood and gunk into forestry stock.

A Blood Altar converts Blighted Gunk into Soulwood Growth for 2,000 LP.

`data/kubejs/recipes/malum/soulwood_growth_from_blighted_gunk.json`

### 47. Obtain a dragon headshot. Use a camera.

Photograph an Ice and Fire dragon in the wild; this does not require a tame dragon.

`data/iceandfire/loot_tables/chest/fire_dragon_female_cave.json` · `exposure:camera` · `exposure:color_film`

### 48. Establish a lunar presence. One chair will do.

Creating Space connects Earth orbit to lunar orbit and the Moon. Place a Create seat there.

`data/creatingspace/creatingspace/rocket_accessible_dimension/earth_orbit.json` · `data/creatingspace/creatingspace/rocket_accessible_dimension/moon_orbit.json` · `create:crafting/kinetics/blue_seat`

### 49. Put the railway on a blood budget.

The Rail Beetle can use a Lifeforce Ram fuelled with Blood Magic Life Essence.

`data/kubejs/recipes/transport/precision_factory/rail_beetle/lifeforce_ram.json` · `tooltip.rail_beetle.engine.lifeforce_ram`

### 50. Transport water across water by water.

Tow a water-filled Fluid Tank Barge across a body of water.

`data/littlelogistics/recipes/fluid_barge.json` · `data/littlelogistics/recipes/tug.json`

### 51. Source the office coffee directly from Hell.

Farmer's Respite wild coffee bushes generate in the Nether's Basalt Deltas.

`data/farmersrespite/forge/biome_modifier/patch_coffee_bush.json` · `data/farmersrespite/loot_tables/blocks/wild_coffee_bush.json`

### 52. Pipe liquid chocolate into the boardroom.

The heated mixer produces fluid chocolate. Pump it to a tank in any designated room.

`create:mixing/chocolate` · `data/create/recipes/crafting/kinetics/mechanical_pump.json` · `data/create/recipes/crafting/kinetics/fluid_tank.json`

### 53. Keep a sample of the rain for our records.

Collect rainwater in the water mod's Rain Collector. No claim that raw water is safe.

`water_collection:rain_collector`

### 54. Reduce time spent on stairs. Fund jet boots.

The pack retains PneumaticCraft's Jet Boots upgrade chain, including tier three.

`progression/81_pneumaticcraft_progression.js:90`

### 55. Move all door-to-door sales 64 blocks away.

The No Soliciting sign blocks advertising runners in a 64-block radius, not traders.

`unsolicited_advice:no_soliciting` · `com.goodcontent.advice.Exclusions`

### 56. Summon a spirit to deal with the litter.

Occultism has a Foliot Cleaner ritual and a corresponding Book of Calling, separate from closed occult storage.

`occultism:ritual/summon_foliot_cleaner` · `occultism:crafting/book_of_calling_foliot_cleaner`

### 57. Photograph the Wastelands for the brochure.

The Fallout Wastelands are a rocket destination. Bring an Exposure camera and film.

`data/creatingspace/creatingspace/rocket_accessible_dimension/earth_orbit.json` · `data/fallout_wastelands_/creatingspace/rocket_accessible_dimension/wastelands.json` · `exposure:camera` · `exposure:black_and_white_film`

### 58. Equip the magic department with a mining laser.

Goety's Burrowing Focus fires a mining laser; the pack requires Demon Slates.

`goety:focus/burrowing_focus` · `item.goety.burrowing_focus.info`

### 59. Eliminate this paperwork. Retain the clipboard.

The native shapeless recipe takes one written clipboard and returns a blank one.

`create:crafting/appliances/clipboard_clear`

### 60. File one bucket of water electronically.

An AE2 fluid storage cell stores the water itself. It is not just a bucket in an item cell.

`ae2:network/cells/fluid_storage_cell_1k` · `data/ae2/recipes/network/blocks/storage_drive.json`

### 61. Source protective clothing from a very large snake.

The Twilight Forest Naga supplies the scales for a Naga Chestplate. Its recipe includes Fire Protection III.

`data/twilightforest/advancements/progress_naga.json` · `twilightforest:equipment/naga_chestplate` · `data/twilightforest/creatingspace/rocket_accessible_dimension/twilight_forest.json`

### 62. Have a machine move one potato to the left.

A powered Mechanical Arm moves items between assigned depots. Put its output on the left.

`data/create/recipes/crafting/kinetics/mechanical_arm.json` · `progression/20_powered_works.js:63`

### 63. Relocate the fire. Leave the boiler where it is.

Heat Pipes carry process heat to the Boiler Heater that serves a Create boiler.

`data/heat_pipes/recipes/heat_pipe.json` · `progression/85_dimension_font_ecology.js:27` · `com.goodcontent.heatpipes.content.heat.BoilerHeaterBlockEntity`

### 64. Reduce crew on the fishing barge to zero.

Little Logistics' Auto-Fishing Barge fishes when towed. No human angler required.

`data/littlelogistics/recipes/fishing_barge.json` · `data/littlelogistics/recipes/tug.json` · `item.littlelogistics.fishing_barge`

### 65. Obtain a bucket of extra time for Hell.

Nether Font Libation is mixed by the bucket. An overhead Font Pourer replenishes an active visit.

`progression/85_dimension_font_ecology.js:10` · `progression/85_dimension_font_ecology.js:4` · `com.goodcontent.timedexpeditions.content.FontPourerBlockEntity`

### 66. Retain the axe. Replace its head.

Field maintenance swaps one compatible Tinkers part. It consumes the old part rather than refunding it.

`part_affixes:field_maintenance` · `com.goodcontent.partaffixes.FieldMaintenance`

### 67. Complete a genetic audit of one bee.

The Analyzer reads inherited traits, including active and inactive genes.

`complicated_bees:analyzer` · `advancements.complicated_bees.analyzer.description`

### 68. Consolidate 100 potions into one jar.

An Ars Potion Jar holds up to 100 potions. Use one kind.

`ars_nouveau:potion_jar` · `ars_nouveau.page.potion_jar`

### 69. Deliver the Impossible on a 100,000 Source budget.

The Impossible Support Matrix costs 100,000 Source and is consumed by the ME Energy Acceptor.

`progression/70_transition_components.js:158` · `progression/20_meteor_logistics.js:154`

### 70. Upgrade soap on a rope to a diamond grappling hook.

The pack uses Soap on a Rope in the Iron Hook and the Iron Hook in the Diamond Hook. This is a chain, not a one-step craft.

`utility/21_starter_hook_loot.js:15` · `utility/hooks_drones_gates.js:43` · `utility/hooks_drones_gates.js:66`

### 71. Mechanise the sauce department.

The Automatic Sauce Maker mechanises batches; inputs and power still need supplying.

`spices_and_seasoning:automatic_sauce_maker`

### 72. Put horseradish through the heavy machinery.

The spice mod supplies a dedicated Create processing recipe for grated horseradish.

`spices_and_seasoning:cultivation/create_grated_horseradish`

### 73. Award the bridge contract to a single beetle.

Supply supports and rails to a Rail Beetle at a suitable short gap. Trestle modules expand its reach.

`data/rail_beetle/recipes/rail_beetle.json` · `data/kubejs/recipes/transport/precision_factory/rail_beetle/trestle_erector_1.json` · `tooltip.rail_beetle.module.trestle_erector_1`

### 74. Return spent steam to the water budget.

The fission turbine's exhaust goes to its condenser for water recovery.

`fission_reactors:fabrication/condenser_controller` · `com.goodcontent.fissionreactors.turbine.SteamCycle`

### 75. Send an urgent memo to an empty building.

Two OC2R computers with Wireless Cards can exchange topic messages without another player.

`oc2r_wireless:wireless_card` · `item.oc2r_wireless.wireless_card.desc`

### 76. Install a steam whistle for the lunch break.

A whistle on a heated tank sounds on a redstone signal. A button will do.

`create:crafting/kinetics/steam_whistle` · `create.ponder.steam_whistle.text_3`

### 77. Make the wheat farm pay rent in magic.

An Agronomic Sourcelink gains Source as nearby crops and trees grow.

`ars_nouveau:agronomic_sourcelink` · `ars_nouveau.page.agronomic_sourcelink`

### 78. Run a flour mill on nuclear power.

The fission turbine's Create output can drive a Millstone. This is shaft power, not an FE generator.

`fission_reactors:fabrication/create_turbine_rotor_bearing` · `com.goodcontent.fissionreactors.turbine.SteamCycle` · `create:milling/wheat`

### 79. Keep a chunk open for business on compressed air.

The Pressure Chunk Anchor is one of the pack's active powered chunk loaders.

`compat/retained/refactor__move_to_mod__95_arcane_chunkloader_recipes.js:8`

### 80. Cut the servant's commute to one spell.

Goety's Call Focus teleports a bound servant to its caster, not another player.

`goety:focus/call_focus` · `item.goety.call_focus.info`

### 81. Delegate the harvest to the wind.

A Create windmill can power a rotating Mechanical Harvester assembly. The harvester has a Bumblezone gate.

`create:crafting/kinetics/windmill_bearing` · `progression/85_dimension_font_ecology.js:67`

### 82. Launch a ship larger than its home office.

Eureka helms assemble player-built ships. The home office can be a very small hut.

`vs_eureka:oak_ship_helm`

### 83. Reduce luggage by putting one bag in another.

The Inception Upgrade specifically enables backpack nesting.

`sophisticatedbackpacks:inception_upgrade` · `item.sophisticatedbackpacks.inception_upgrade.tooltip`

### 84. Bring uranium quality control in-house.

The installed fission mod adds uranium assay processing.

`fission_reactors:compacting/uranium_assay` · `fission_reactors:crushing/uranium_assay`

### 85. Extend hammock provision to rodents.

White rat hammocks take cheese, string and wool.

`rats:hammocks/rat_hammock_white`

### 86. Set a yield of eight redstone dust per spirit.

Malum's Spirit Crucible has a pack-adjusted redstone recipe using Control.

`malum:spirit_crucible/redstone` · `compat/reviewed/malum_selection.js:20`

### 87. Recover a blueprint from a lunar write-off.

Creating Space has crashed rockets on the Moon and preserves their blueprint loot.

`data/creatingspace/worldgen/structure/moon/crashed_rocket.json` · `data/creatingspace/loot_tables/chests/crashed_rocket_loot.json` · `progression/60_aerospace.js:1`

### 88. Transfer gunpowder stocks to Fisheries.

Starcatcher has a native Gunpowder Bait recipe, not a claim about TNT fishing.

`starcatcher:gunpowder_bait`

### 89. Introduce radar coverage for local fish.

Starcatcher's Fish Radar displays nearby fish; it can also appear in the Control market.

`starcatcher:fish_radar` · `tooltip.starcatcher.fish_radar.0` · `data/spirit_shard_trading/spiritcommerce/wandering_pool.json`

### 90. Give a computer veto power over belt speed.

The OC2R speed controller API sets the target speed on a powered Create line.

`com.goodcontent.oc2rmachinecontrols.api.devices.RotationSpeedControllerDevice` · `data/create/recipes/crafting/kinetics/rotation_speed_controller.json` · `data/create/recipes/crafting/kinetics/belt_connector.json`

### 91. Appoint a rat to head Archaeology.

Rats' Archeologist upgrade has a pack recipe using cheese and amethyst. No trip to Ratlantis.

`progression/21_rat_archeology.js:13`

### 92. Put the entire floral budget in one pot.

Bouquet Designer lets a player arrange multiple flowers and pot the result.

`bouquet_designer:bouquet_grid` · `bouquet_designer:potted_bouquet`

### 93. Return a sample of Mars to the filing cabinet.

Use the Mars orbit and surface links to collect a local block, then file it in a cabinet back home.

`data/creatingspace/creatingspace/rocket_accessible_dimension/mars_orbit.json` · `data/creatingspace/creatingspace/rocket_accessible_dimension/mars.json` · `farmersdelight:oak_cabinet`

### 94. Bring sunrise forward to meet the deadline.

The Ars Nouveau Sunrise ritual advances to morning; the pack adds a magic gate.

`ars_nouveau:ritual_sunrise` · `compat/retained/refactor__balance__125_magic_power_spike_gates.js:49`

### 95. Increase RPM by showing a Starbuncle some gold.

A gold block in front of the Ars Creo Starbuncle Wheel increases RPM.

`ars_creo:starbuncle_wheel` · `ars_creo.page.starbuncle_wheel`

### 96. Digitise one potato at considerable expense.

Store a potato on an AE2 item storage cell in a powered ME system.

`ae2:network/cells/item_storage_cell_1k` · `data/ae2/recipes/network/blocks/storage_drive.json` · `progression/20_meteor_logistics.js:157`

### 97. Provide breathing equipment for pond inspections.

Pair a charged Copper Backtank with a Copper Diving Helmet for underwater air.

`create:crafting/appliances/copper_backtank` · `create:crafting/appliances/copper_diving_helmet`

### 98. Publish train arrivals before the trains arrive.

Use a Display Link and Display Board at a station. Create has an advancement for forecasting arrivals.

`create:crafting/kinetics/display_board` · `create:crafting/logistics/display_link` · `advancement.create.display_board_0.desc`

### 99. Cap icing at 250 mB of lava per Blaze Cake.

A Create spout spends 250 mB of lava on one Blaze Cake Base. This is burner fuel, not food.

`create:filling/blaze_cake` · `data/create/recipes/crafting/kinetics/spout.json`

### 100. Stabilise the emergency supply of dried rabbit.

Raw rabbit on a Hexerei drying rack produces Heat Pipes dried rabbit.

`progression/82_food_drying.js:13`
