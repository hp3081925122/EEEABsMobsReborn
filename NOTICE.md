# NOTICE / 修改与版权声明

## Original Work / 原作声明

- **Original Project**: EEEAB's Mobs (`https://www.curseforge.com/minecraft/mc-mods/eeeabs-mobs`)
- **Original Repository**: `https://github.com/EEEAB/EEEABsMobs`
- **Original Author**: EEEAB (Copyright holder of the original code, lore, models, animations, textures, and structures)
- **Original License**: GNU Lesser General Public License v3.0 (`LGPL-3.0`), see `LICENSE.txt`.

### Third-Party Attributions Preserved from Original Work / 沿用原作的第三方致谢

- **Mowzie's Mobs (Bob Mowzie)**: Camera shake system, advanced particle system, and beam/laser entity rendering inspirations.
- **BGM Credits**:
  - `Evan King - Guardians`
  - `Makai Symphony - The army of minotaur`
  - `Realmwarden OST: "The Only Edict"` (generated via Suno AI Pro; stated by the original author as free to use in Minecraft mods and derivative content)

## Modifications in This Unofficial Port / 本非官方移植版的主要修改

- **Ported & Maintained by**: hp3081925122 (`EEEAB's Mobs Reborn`)
- **Date**: 2026-12-05
- **Source Code**: `https://github.com/hp3081925122/EEEABsMobsReborn`
- **Summary of Changes**:
  1. Ported the mod codebase (based on original `master` commit `ec2d95d`) from Minecraft 1.20.1 Forge to Minecraft 1.21.1 NeoForge (Java 21), migrating registries, DataComponents, Attachments, Payloads, Jukebox Songs, Enchantments, Recipes, Loot Tables, Advancements, rendering, and optional Curios/JEI/Jade integrations.
  2. Restored the classic Guling structure (`eeeabsmobs:guling`) and its associated content from original commit `43fc9ab9`: Guling Sentinel (`eeeabsmobs:guling_sentinel`), Heavy Guling Sentinel (`eeeabsmobs:guling_sentinel_heavy`), Soul Light (`eeeabsmobs:soul_light`), Eye of Guling (`eeeabsmobs:guling_eye`), ancient tomb chest loot tables, entity loot tables, and advancements, with anti-overlap `structure_set` placement against `eeeabsmobs:coreforge_ruins`.
  3. Cleaned legacy Forge entity attributes in structure NBT templates, fixed 1.21.1 billboard orientation and frenzy overlay alpha blending, added one-time config attribute application guards (`eeeabsmobs_config_applied`), and adapted knockback resistance handling.
  4. Ported the full mod (including all 22 mobs, 4 bosses, restored Guling content, skeletal animation library, custom particle/ribbon system, 3D weapons via `SpecialModelRenderer`, custom Ghost Warrior armor via `EquipmentAsset`, structures, datapacks, and optional Curios 15.0.0/JEI/Jade integrations) to Minecraft 26.1.2 NeoForge (Java 25), adding `ADDITIVE_EYES_PIPELINE` for faithful additive glow rendering and automatic `block_pos` relocation for legacy Guling item frames.
  5. Ported the full mod to Minecraft 26.2 NeoForge (`26.2.0.95` / Java 25) with Curios `16.0.0+26.2` / JEI / Jade compatibility, adapting all 6 custom `RenderPipeline` definitions for 26.2 Reversed-Z (`CompareOp.GREATER_THAN_OR_EQUAL`), `BindGroupLayouts`, `BlendFactor`, dual-pass `RenderTypes.entityGlint()` foil rendering, `EntitySubPredicates` advancement JSON schema, `StructureProcessor` / `ProtectedBlockProcessor(HolderSet<Block>)`, `Level.getNextEntityId()` multipart entity IDs, and 26.2 `TagsProvider` / `TreeConfiguration` datagen APIs.
  6. Ported the full mod to Minecraft 26.3 NeoForge (`26.3.0.119` / Java 25) with Curios `17.0.2-26.3` / JEI `31.24.0.132` / Jade `26.3.5` compatibility: migrated all 6 custom pipelines to RenderPearl (`com.mojang.renderpearl.api.pipeline.*`, preserving Reversed-Z & additive glow), adapted `PoseStack.rotate(...)`, single-pass glint `RenderTypes`, `FirstPersonHandsAndItemsRenderer`, `ICurioRenderer.register`, `ModConfig.Type.LOCAL`, axe `Item.Properties.axe(...)` & `BlockRotatedPillar` stripping, `MaterialRules`, `DensityFunction`, `NoiseRouter`, `TreeFeature`/`OreFeature`/`TreeGrower`, dual-layer `DatapackBuiltinEntriesProvider` datagen, 26.3 loot table/advancement/processor_list/worldgen feature JSON schemas, and native 26.3 data-driven Frenzy Potion brewing recipes.

This derivative work continues to be distributed under the **GNU Lesser General Public License v3.0 (LGPL-3.0)**. This unofficial port is not created, endorsed, or supported by EEEAB.
