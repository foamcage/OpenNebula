package zip.nebula.client.feature.slayer.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.CombatMacroFeature;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.weapons.CombatTargetClassifier;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.engine.RouteExecutionFallback;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.HypixelEntityData;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.slayer.inferno.BlazeDemonTracker;
public final class SlayerAreaRegistry {
   public static final SlayerAreaRegistry INSTANCE = new SlayerAreaRegistry();
   public static final AABB BOUNDS = new AABB(-390.0, 40.0, -1100.0, -200.0, 130.0, -930.0);
   public static final List items;
   public static final List itemsPrimary;
   public static final List itemsSecondary;
   public static final SpatialRegion context = SpatialRegion.FACTORY
      .boxBetweenBlocks(new BlockPos(114, 75, 37), new BlockPos(177, 82, 96));
   public static final List itemsFallback;

   public static final double resolveDistanceForEntity(LivingEntity livingEntity) {
      if (livingEntity instanceof EnderMan) {
         BlockState carriedBlock = ((EnderMan)livingEntity).getCarriedBlock();
         if (Objects.equals(carriedBlock != null ? carriedBlock.getBlock() : null, Blocks.END_PORTAL_FRAME)) {
            return -2.1474836E9F;
         }
      }

      return 0.0;
   }

   public static final boolean isHowlingCave() {
      return Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Howling Cave")
         || AABB.encapsulatingFullBlocks(new BlockPos(-405, 76, -89), new BlockPos(-364, 94, -41))
            .contains(MinecraftAccessor.getPlayer().position());
   }

   public final List getItems() {
      Iterable iterable = itemsFallback;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         CombatPreset combatPreset = (CombatPreset)item;
         list.add(combatPreset.getName());
      }

      return (List)list;
   }

   public static final double resolveDistanceForEntityPrimary(LivingEntity livingEntity) {
      if (livingEntity instanceof EnderMan) {
         BlockState carriedBlock = ((EnderMan)livingEntity).getCarriedBlock();
         if (Objects.equals(carriedBlock != null ? carriedBlock.getBlock() : null, Blocks.END_PORTAL_FRAME)) {
            return -2.1474836E9F;
         }
      }

      return 0.0;
   }

   public static final boolean isReady() {
      if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getPlayer().position().z > -600.0) {
         if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "The End")) {
            return true;
         }

         if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Zealot Bruiser Hideout")) {
            Iterable iterable = items;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = true;
            } else {
               Iterator it = iterable.iterator();

               flag = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  SpatialRegion spatialRegion = (SpatialRegion)obj;
                  if (spatialRegion.containsPoint(MinecraftAccessor.getPlayer().position())) {
                     flag = false;
                     break;
                  }
               }
            }

            if (flag) {
               return true;
            }
         }
      }

      return false;
   }

   public static final double resolveDistanceForEntitySecondary(LivingEntity livingEntity) {
      if (livingEntity instanceof EnderMan) {
         BlockState carriedBlock = ((EnderMan)livingEntity).getCarriedBlock();
         if (Objects.equals(carriedBlock != null ? carriedBlock.getBlock() : null, Blocks.END_PORTAL_FRAME)) {
            return -2.1474836E9F;
         }
      }

      return 0.0;
   }

   public static final boolean isRuins() {
      return Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Ruins")
         && MinecraftAccessor.getPlayer() != null
         && MinecraftAccessor.getPlayer().position().distanceTo(new Vec3(-240.0, 93.0, 79.0)) < 60.0
         && !SpatialRegion.FACTORY
            .boxBetweenBlocks(new BlockPos(-251, 110, 41), new BlockPos(-244, 140, 48))
            .containsPoint(MinecraftAccessor.getPlayer().position());
   }

   public static final boolean matchesEntity(LivingEntity livingEntity) {
      return livingEntity instanceof Wolf
         && !((Wolf)livingEntity).isInvisible()
         && AABB.encapsulatingFullBlocks(new BlockPos(-484, 96, -98), new BlockPos(-442, 123, -34))
            .contains(livingEntity.position());
   }

   public static final boolean matchesEntityPrimary(LivingEntity livingEntity) {
      if (livingEntity instanceof EnderMan && !((EnderMan)livingEntity).isInvisible() && !((EnderMan)livingEntity).isBaby()) {
         double value = MobHeadTextureUtil.resolveDistanceForEntity(livingEntity);
         if ((1000.0 <= value) && (value <= 15000.0)) {
            Iterable iterable = itemsPrimary;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  SpatialRegion spatialRegion = (SpatialRegion)obj;
                  if (spatialRegion.containsPoint(livingEntity.position())) {
                     flag = true;
                     break;
                  }
               }
            }

            if (flag) {
               return true;
            }
         }
      }

      return CombatMacroFeature.INSTANCE.getTargetSeers()
            && CombatTargetClassifier.isTargetEntity(livingEntity, (HypixelEntityData)HypixelEntityData.COMPANION.getPresetsById().get("seer"))
         || CombatMacroFeature.INSTANCE.getTargetObsidianDefenders()
            && CombatTargetClassifier.isTargetEntity(livingEntity, (HypixelEntityData)HypixelEntityData.COMPANION.getPresetsById().get("obsidian_defender"));
   }

   public static final boolean matchesEntitySecondary(LivingEntity livingEntity) {
      if (livingEntity instanceof Blaze && !((Blaze)livingEntity).isInvisible()) {
         String str = BlazeDemonTracker.INSTANCE.resolveTextAlt(livingEntity);
         if ((str != null) && (str.contains("Smoldering Blaze"))) {
            return true;
         }
      }

      return false;
   }

   public static final boolean matchesEntityFallback(LivingEntity livingEntity) {
      if (livingEntity instanceof Zombie && !((Zombie)livingEntity).isInvisible() && !((Zombie)livingEntity).isBaby()) {
         double value = MobHeadTextureUtil.resolveDistanceForEntity(livingEntity);
         if ((50.0 <= value) && (value <= 500.0)) {
            return true;
         }
      }

      return false;
   }

   public static final boolean isReadyPrimary() {
      return MinecraftAccessor.getPlayer() != null
         && SpatialRegion.FACTORY
            .boxBetweenBlocks(new BlockPos(107, 75, 30), new BlockPos(180, 110, 98))
            .containsPoint(MinecraftAccessor.getPlayer().position());
   }

   public static final double resolveDistanceForEntityFallback(LivingEntity livingEntity) {
      if (livingEntity instanceof EnderMan) {
         BlockState carriedBlock = ((EnderMan)livingEntity).getCarriedBlock();
         if (Objects.equals(carriedBlock != null ? carriedBlock.getBlock() : null, Blocks.END_PORTAL_FRAME)) {
            return -2.1474836E9F;
         }
      }

      return 0.0;
   }

   public static final boolean matchesEntityExtra(LivingEntity livingEntity) {
      if (livingEntity instanceof EnderMan && !INSTANCE.canHandleEntity(livingEntity) && !((EnderMan)livingEntity).isInvisible() && !((EnderMan)livingEntity).isBaby()) {
         double value = MobHeadTextureUtil.resolveDistanceForEntity(livingEntity);
         if (!(50000.0 <= value) || (!(value <= 800000.0))) {
            BlockState carriedBlock = ((EnderMan)livingEntity).getCarriedBlock();
            if (!Objects.equals(carriedBlock != null ? carriedBlock.getBlock() : null, Blocks.END_PORTAL_FRAME)) {
               return false;
            }
         }

         Iterable iterable = items;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               SpatialRegion spatialRegion = (SpatialRegion)obj;
               if (spatialRegion.containsPoint(livingEntity.position())) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final boolean isReadySecondary() {
      if (MinecraftAccessor.getPlayer() != null) {
         Iterable iterable = items;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               SpatialRegion spatialRegion = (SpatialRegion)obj;
               if (spatialRegion.containsPoint(MinecraftAccessor.getPlayer().position())) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final boolean matchesEntityAux(LivingEntity livingEntity) {
      return (livingEntity instanceof Spider || livingEntity instanceof Silverfish && CombatMacroFeature.INSTANCE.getTargetSilverfish())
         && !((Monster)livingEntity).isInvisible()
         && !((Monster)livingEntity).isBaby();
   }

   public static final boolean matchesEntityNext(LivingEntity livingEntity) {
      return livingEntity instanceof Wolf
         && !((Wolf)livingEntity).isInvisible()
         && AABB.encapsulatingFullBlocks(new BlockPos(-405, 76, -89), new BlockPos(-364, 101, -41))
            .contains(livingEntity.position());
   }

   public static final boolean matchesEntityAlt(LivingEntity livingEntity) {
      if (livingEntity instanceof EnderMan && !INSTANCE.canHandleEntity(livingEntity) && !((EnderMan)livingEntity).isInvisible() && !((EnderMan)livingEntity).isBaby()) {
         double value = MobHeadTextureUtil.resolveDistanceForEntity(livingEntity);
         if (!(500000.0 <= value) || (!(value <= 8000000.0))) {
            BlockState carriedBlock = ((EnderMan)livingEntity).getCarriedBlock();
            if (!Objects.equals(carriedBlock != null ? carriedBlock.getBlock() : null, Blocks.END_PORTAL_FRAME)) {
               return false;
            }
         }

         Iterable iterable = itemsSecondary;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               SpatialRegion spatialRegion = (SpatialRegion)obj;
               if (spatialRegion.containsPoint(livingEntity.position())) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag && livingEntity.distanceToSqr(new Vec3(-567.5, 7.0, -319.5)) > 25.0) {
            return true;
         }
      }

      return false;
   }

   public static final boolean isBurningDesert() {
      return Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Burning Desert")
         || Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Dragontail")
         || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE
            && MinecraftAccessor.getPlayer() != null
            && MinecraftAccessor.getPlayer().position().distanceTo(new Vec3(-491.0, 84.0, -866.0)) < 36.0;
   }

   public static final boolean isReadyFallback() {
      if (MinecraftAccessor.getPlayer() != null) {
         Iterable iterable = itemsPrimary;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               SpatialRegion spatialRegion = (SpatialRegion)obj;
               if (spatialRegion.containsPoint(MinecraftAccessor.getPlayer().position())) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final boolean isReadyExtra() {
      if (MinecraftAccessor.getPlayer() != null) {
         Iterable iterable = itemsSecondary;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               SpatialRegion spatialRegion = (SpatialRegion)obj;
               if (spatialRegion.containsPoint(MinecraftAccessor.getPlayer().position())) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final boolean matchesEntityActive(LivingEntity livingEntity) {
      return livingEntity instanceof Spider && !((Spider)livingEntity).isInvisible() && !((Spider)livingEntity).isBaby();
   }

   public final CombatPreset resolveCombatPresetForLabel(String str) {
      Iterable iterable = itemsFallback;
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            CombatPreset combatPreset = (CombatPreset)item;
            if (!Objects.equals(combatPreset.getName(), str)) {
               continue;
            }

            obj = item;
            break;
         }

      return (CombatPreset)obj;
   }

   public static final boolean matchesEntityCached(LivingEntity livingEntity) {
      if (livingEntity instanceof EnderMan && !((EnderMan)livingEntity).isInvisible() && !((EnderMan)livingEntity).isBaby()) {
         double value = MobHeadTextureUtil.resolveDistanceForEntity(livingEntity);
         if (((1000.0 <= value) && (value <= 15000.0)) && livingEntity.position().z > -595.0) {
            Iterable iterable = items;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = true;
            } else {
               Iterator it = iterable.iterator();

               flag = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  SpatialRegion spatialRegion = (SpatialRegion)obj;
                  if (spatialRegion.containsPoint(livingEntity.position())) {
                     flag = false;
                     break;
                  }
               }
            }

            if (flag) {
               return true;
            }
         }
      }

      return false;
   }

   static {
      SpatialRegion[] spatialRegions = new SpatialRegion[]{
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-539, 37, -331), new BlockPos(-502, 60, -282)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-537, 37, -282), new BlockPos(-500, 54, -214)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-541, 37, -253), new BlockPos(-537, 54, -218)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-553, 51, -247), new BlockPos(-541, 60, -222)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-598, 50, -250), new BlockPos(-547, 72, -217)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-622, 54, -228), new BlockPos(-598, 93, -188)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-598, 62, -220), new BlockPos(-560, 81, -188)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-598, 51, -217), new BlockPos(-568, 63, -192)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-541, 53, -252), new BlockPos(-529, 58, -233)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-598, 77, -216), new BlockPos(-573, 89, -187))
      };
      items = CollectionsKt.listOf(spatialRegions);
      spatialRegions = new SpatialRegion[]{
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-626, 4, -335), new BlockPos(-618, 20, -200)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-618, 4, -327), new BlockPos(-603, 12, -298)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-618, 7, -253), new BlockPos(-611, 13, -222)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-750, 2, -354), new BlockPos(-626, 30, -201))
      };
      itemsPrimary = CollectionsKt.listOf(spatialRegions);
      spatialRegions = new SpatialRegion[]{
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-598, 38, -370), new BlockPos(-544, 66, -304)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-584, 39, -304), new BlockPos(-546, 57, -293)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-620, 8, -372), new BlockPos(-573, 22, -329)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-599, 6, -329), new BlockPos(-572, 22, -292)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-592, 9, -292), new BlockPos(-578, 19, -288)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-557, 20, -297), new BlockPos(-538, 31, -293)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-559, 18, -331), new BlockPos(-528, 32, -297)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-573, 10, -361), new BlockPos(-552, 26, -331)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-600, 19, -365), new BlockPos(-536, 39, -313)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-583, 30, -362), new BlockPos(-545, 38, -352)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-606, 25, -345), new BlockPos(-598, 43, -320)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-572, 6, -324), new BlockPos(-568, 18, -311)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-568, 6, -324), new BlockPos(-565, 18, -315)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-565, 6, -323), new BlockPos(-563, 18, -318))
      };
      itemsSecondary = CollectionsKt.listOf(spatialRegions);
      CombatPreset[] combatPresets = new CombatPreset[15];
      combatPresets[0] = new CombatPreset("Zombie (Graveyard)", new IslandRoute(
            "Zombie_Graveyard",
            SkyBlockProfileTracker.Stage.HUB,
            CollectionsKt.listOf(new WalkWaypoint(new BlockPos(-118, 71, -103), null, null, null, 0.0, 30, null))
         ), SkyBlockProfileTracker.Stage.HUB, SetsKt.setOf("Graveyard"), ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityFallback((LivingEntity) livingEntity)), CollectionsKt.listOf(SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-167, 70, -122), 5.0)));
      combatPresets[1] = new CombatPreset("Zombie (Crypts)", new IslandRoute(
            "Zombie_Crypts",
            SkyBlockProfileTracker.Stage.HUB,
            CollectionsKt.listOf(new WalkWaypoint(new BlockPos(-151, 57, -104), null, null, null, 0.0, 30, null))
         ), SkyBlockProfileTracker.Stage.HUB, SetsKt.setOf("Crypts"), ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityCurrent((LivingEntity) livingEntity)), CollectionsKt.listOf(SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-167, 70, -122), 5.0)));
      combatPresets[2] = new CombatPreset("Spider (Spider Mound)", new IslandRoute(
            "Spider_SpiderMound",
            SkyBlockProfileTracker.Stage.SPIDERS_DEN,
            CollectionsKt.listOf(new WalkWaypoint(new BlockPos(-191, 106, -309), null, null, null, 0.0, 30, null))
         ), SkyBlockProfileTracker.Stage.SPIDERS_DEN, SetsKt.setOf("Spider Mound"), ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityAux((LivingEntity) livingEntity)), CollectionsKt.listOf(SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-329, 89, -204), 10.0)));
      NamedSettingOption islandRoute = new IslandRoute(
         "Spider_ArachnesBurrow",
         SkyBlockProfileTracker.Stage.SPIDERS_DEN,
         CollectionsKt.listOf(new WalkWaypoint(new BlockPos(-325, 78, -238)))
      );
      SkyBlockProfileTracker.Stage SPIDERS_DEN = SkyBlockProfileTracker.Stage.SPIDERS_DEN;
      String[] strs = new String[]{"Arachne's Burrow", "Arachne's Sanctuary"};
      combatPresets[3] = new CombatPreset("Spider (Arachne's Burrow)", islandRoute, SPIDERS_DEN, SetsKt.setOf(strs), ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityLocal((LivingEntity) livingEntity)), CollectionsKt.listOf(SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-329, 89, -204), 10.0)));
      islandRoute = new IslandRoute(
         "Spider_BurningDesert",
         SkyBlockProfileTracker.Stage.CRIMSON_ISLE,
         CollectionsKt.listOf(new WalkWaypoint(new BlockPos(-485, 93, -720)))
      );
      SPIDERS_DEN = SkyBlockProfileTracker.Stage.CRIMSON_ISLE;
      strs = new String[]{"Burning Desert", "Dragontail"};
      combatPresets[4] = new CombatPreset("Spider (Burning Desert)", islandRoute, SPIDERS_DEN, SetsKt.setOf(strs), ((kotlin.jvm.functions.Function0) SlayerAreaRegistry::isBurningDesert), ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityActive((LivingEntity) livingEntity)), CollectionsKt.emptyList());
      islandRoute = new IslandRoute(
         "Zealot_MainArea",
         SkyBlockProfileTracker.Stage.THE_END,
         CollectionsKt.listOf(new WalkWaypoint(new BlockPos(-523, 100, -270)))
      );
      SPIDERS_DEN = SkyBlockProfileTracker.Stage.THE_END;
      strs = new String[]{"The End", "Zealot Bruiser Hideout"};
      Set set = SetsKt.setOf(strs);
      Function0 action = SlayerAreaRegistry::isReady;
      Predicate predicate = livingEntity -> SlayerAreaRegistry.matchesEntityCached((LivingEntity) livingEntity);
      SpatialRegion[] spatialRegions2 = new SpatialRegion[]{
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-619, 8, -296), new BlockPos(-601, 28, -255)),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-597, 23, -276), 5.0)
      };
      combatPresets[5] = new CombatPreset(
         "Zealot (Main Area)", islandRoute, SPIDERS_DEN, set, action, predicate, CollectionsKt.listOf(spatialRegions2), ((kotlin.jvm.functions.Function1) livingEntity -> SlayerAreaRegistry.resolveDistanceForEntity((LivingEntity) livingEntity))
      );
      islandRoute = new IslandRoute(
         "Zealot_DragonsNest",
         SkyBlockProfileTracker.Stage.THE_END,
         CollectionsKt.listOf(new WalkWaypoint(new BlockPos(-652, 4, -268)))
      );
      SPIDERS_DEN = SkyBlockProfileTracker.Stage.THE_END;
      set = SetsKt.setOf("Dragon's Nest");
      action = ((kotlin.jvm.functions.Function0) SlayerAreaRegistry::isReadyFallback);
      predicate = ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityPrimary((LivingEntity) livingEntity));
      SpatialRegion[] spatialRegions3 = new SpatialRegion[]{
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-619, 8, -296), new BlockPos(-601, 28, -255)),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-597, 23, -276), 5.0)
      };
      combatPresets[6] = new CombatPreset(
         "Zealot (Dragon's Nest)", islandRoute, SPIDERS_DEN, set, action, predicate, CollectionsKt.listOf(spatialRegions3), ((kotlin.jvm.functions.Function1) livingEntity -> SlayerAreaRegistry.resolveDistanceForEntityFallback((LivingEntity) livingEntity))
      );
      SkyBlockProfileTracker.Stage THE_END = SkyBlockProfileTracker.Stage.THE_END;
      RouteWaypoint[] routeWaypoints = new RouteWaypoint[]{
         new WalkWaypoint(new BlockPos(-617, 4, -270)),
         new WaitForPositionWaypoint(new BlockPos(-617, 84, -204), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS)),
         new WalkWaypoint(new BlockPos(-616, 84, -204))
      };
      islandRoute = new IslandRoute("Zealot_Hideout", THE_END, CollectionsKt.listOf(routeWaypoints));
      SPIDERS_DEN = SkyBlockProfileTracker.Stage.THE_END;
      set = SetsKt.setOf("Zealot Bruiser Hideout");
      action = ((kotlin.jvm.functions.Function0) SlayerAreaRegistry::isReadySecondary);
      predicate = ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityExtra((LivingEntity) livingEntity));
      SpatialRegion[] spatialRegions4 = new SpatialRegion[]{
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-573, 62, -211), new BlockPos(-577, 67, -205)),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-618, 84, -208), new BlockPos(-621, 94, -200))
      };
      combatPresets[7] = new CombatPreset(
         "Zealot (Hideout)", islandRoute, SPIDERS_DEN, set, action, predicate, CollectionsKt.listOf(spatialRegions4), ((kotlin.jvm.functions.Function1) livingEntity -> SlayerAreaRegistry.resolveDistanceForEntitySecondary((LivingEntity) livingEntity))
      );
      SkyBlockProfileTracker.Stage THE_END2 = SkyBlockProfileTracker.Stage.THE_END;
      RouteWaypoint[] routeWaypoints2 = new RouteWaypoint[]{
         new WalkWaypoint(new BlockPos(-563, 6, -313), true, 1.0),
         new WalkWaypoint(new BlockPos(-563, 6, -315)),
         new WaitForPositionWaypoint(new BlockPos(-569, 6, -319), 2.0, DurationKt.toDuration(2, DurationUnit.SECONDS), new RouteExecutionFallback(new WalkWaypoint(new BlockPos(-563, 6, -313), null, null, null, 0.0, 30, null), true)),
         new WalkWaypoint(new BlockPos(-584, 9, -308))
      };
      combatPresets[8] = new CombatPreset(
         "Zealot (Void Sepulture)",
         new IslandRoute("Zealot_VoidSepulture", THE_END2, CollectionsKt.listOf(routeWaypoints2)),
         SkyBlockProfileTracker.Stage.THE_END,
         SetsKt.setOf("Void Sepulture"),
         ((kotlin.jvm.functions.Function0) SlayerAreaRegistry::isReadyExtra),
         ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityAlt((LivingEntity) livingEntity)),
         CollectionsKt.emptyList(),
         ((kotlin.jvm.functions.Function1) livingEntity -> SlayerAreaRegistry.resolveDistanceForEntityPrimary((LivingEntity) livingEntity))
      );
      combatPresets[9] = new CombatPreset("Ghost (The Mist - small area)", new WarpRoute(
            "Ghost_MistSmall",
            "forge",
            SkyBlockProfileTracker.Stage.DWARVEN_MINES,
            CollectionsKt.listOf(new WalkWaypoint(new BlockPos(144, 75, 63), null, null, null, 0.0, 30, null))
         ), SkyBlockProfileTracker.Stage.DWARVEN_MINES, SetsKt.setOf("The Mist"), ((kotlin.jvm.functions.Function0) SlayerAreaRegistry::isReadyPrimary), ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityFinal((LivingEntity) livingEntity)), CollectionsKt.emptyList());
      combatPresets[10] = new CombatPreset("Wolf (Ruins)", new IslandRoute(
            "Wolf_Ruins", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.listOf(new WalkWaypoint(new BlockPos(-233, 92, 98), null, null, null, 0.0, 30, null))
         ), SkyBlockProfileTracker.Stage.HUB, SetsKt.setOf("Ruins"), ((kotlin.jvm.functions.Function0) SlayerAreaRegistry::isRuins), ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityPending((LivingEntity) livingEntity)), CollectionsKt.listOf(SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-245, 99, 84), 2.0)));
      SkyBlockProfileTracker.Stage THE_PARK = SkyBlockProfileTracker.Stage.THE_PARK;
      RouteWaypoint[] routeWaypoints3 = new RouteWaypoint[]{
         new WalkWaypoint(new BlockPos(-314, 80, -10)),
         new WaitForPositionWaypoint(new BlockPos(-349, 89, -5), 2.0, DurationKt.toDuration(5, DurationUnit.SECONDS)),
         new WalkWaypoint(new BlockPos(-364, 89, -18)),
         new WaitForPositionWaypoint(new BlockPos(-381, 97, -39), 2.0, DurationKt.toDuration(5, DurationUnit.SECONDS)),
         new WalkWaypoint(new BlockPos(-390, 96, -63)),
         new ItemPlaceWaypoint(new BlockPos(-392, 98, -63), "SUPERBOOM_TNT"),
         new WaitTimeWaypoint(new BlockPos(-390, 96, -63), DurationKt.toDuration(1, DurationUnit.SECONDS), null),
         new WalkWaypoint(new BlockPos(-384, 80, -72)),
         new WaitTimeWaypoint(new BlockPos(-384, 80, -72), DurationKt.toDuration(4, DurationUnit.SECONDS), null)
      };
      combatPresets[11] = new CombatPreset("Wolf (Dark Oak)", new WarpRoute("Wolf_DarkOak", "park", THE_PARK, CollectionsKt.listOf(routeWaypoints3)), SkyBlockProfileTracker.Stage.THE_PARK, SetsKt.setOf("Howling Cave"), ((kotlin.jvm.functions.Function0) SlayerAreaRegistry::isHowlingCave), ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityNext((LivingEntity) livingEntity)));
      SkyBlockProfileTracker.Stage THE_PARK2 = SkyBlockProfileTracker.Stage.THE_PARK;
      RouteWaypoint[] routeWaypoints4 = new RouteWaypoint[]{
         new WalkWaypoint(new BlockPos(-314, 80, -10)),
         new WaitForPositionWaypoint(new BlockPos(-349, 89, -5), 2.0, DurationKt.toDuration(5, DurationUnit.SECONDS)),
         new WalkWaypoint(new BlockPos(-364, 89, -18)),
         new WaitForPositionWaypoint(new BlockPos(-381, 97, -39), 2.0, DurationKt.toDuration(5, DurationUnit.SECONDS)),
         new WalkWaypoint(new BlockPos(-400, 97, -35)),
         new WaitForPositionWaypoint(new BlockPos(-419, 109, -13), 2.0, DurationKt.toDuration(5, DurationUnit.SECONDS)),
         new WalkWaypoint(new BlockPos(-436, 106, 46)),
         new ItemPlaceWaypoint(new BlockPos(-437, 108, 48), "SUPERBOOM_TNT"),
         new WaitTimeWaypoint(new BlockPos(-436, 106, 46), DurationKt.toDuration(1, DurationUnit.SECONDS), null),
         new WalkWaypoint(new BlockPos(-426, 97, 46)),
         new WaitTimeWaypoint(new BlockPos(-426, 97, 46), DurationKt.toDuration(4, DurationUnit.SECONDS), null)
      };
      combatPresets[12] = new CombatPreset("Wolf (Savanna)", new WarpRoute("Wolf_Savanna", "park", THE_PARK2, CollectionsKt.listOf(routeWaypoints4)), SkyBlockProfileTracker.Stage.THE_PARK, SetsKt.setOf("Soul Cave"), ((kotlin.jvm.functions.Function0) SlayerAreaRegistry::isSoulCave), ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntityInitial((LivingEntity) livingEntity)));
      SkyBlockProfileTracker.Stage THE_PARK3 = SkyBlockProfileTracker.Stage.THE_PARK;
      RouteWaypoint[] routeWaypoints5 = new RouteWaypoint[]{
         new WalkWaypoint(new BlockPos(-314, 80, -10)),
         new WaitForPositionWaypoint(new BlockPos(-349, 89, -5), 2.0, DurationKt.toDuration(5, DurationUnit.SECONDS)),
         new WalkWaypoint(new BlockPos(-364, 89, -18)),
         new WaitForPositionWaypoint(new BlockPos(-381, 97, -39), 2.0, DurationKt.toDuration(5, DurationUnit.SECONDS)),
         new WalkWaypoint(new BlockPos(-400, 97, -35)),
         new WaitForPositionWaypoint(new BlockPos(-419, 109, -13), 2.0, DurationKt.toDuration(5, DurationUnit.SECONDS)),
         new WalkWaypoint(new BlockPos(-439, 110, -17)),
         new WaitForPositionWaypoint(new BlockPos(-463, 120, -33), 2.0, DurationKt.toDuration(5, DurationUnit.SECONDS)),
         new WalkWaypoint(new BlockPos(-462, 118, -81)),
         new ItemPlaceWaypoint(new BlockPos(-463, 120, -81), "SUPERBOOM_TNT"),
         new WaitTimeWaypoint(new BlockPos(-462, 118, -81), DurationKt.toDuration(1, DurationUnit.SECONDS), null),
         new WalkWaypoint(new BlockPos(-450, 107, -89)),
         new WaitTimeWaypoint(new BlockPos(-450, 107, -89), DurationKt.toDuration(4, DurationUnit.SECONDS), null)
      };
      combatPresets[13] = new CombatPreset("Wolf (Jungle)", new WarpRoute("Wolf_Savanna", "park", THE_PARK3, CollectionsKt.listOf(routeWaypoints5)), SkyBlockProfileTracker.Stage.THE_PARK, SetsKt.setOf("Spirit Cave"), ((kotlin.jvm.functions.Function0) SlayerAreaRegistry::isSpiritCave), ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntity((LivingEntity) livingEntity)));
      combatPresets[14] = new CombatPreset("Blaze (Smoldering Tomb)", new IslandRoute(
            "Blaze_SmolderingTomb",
            SkyBlockProfileTracker.Stage.CRIMSON_ISLE,
            CollectionsKt.listOf(new WalkWaypoint(new BlockPos(-291, 124, -998), null, null, null, 0.0, 30, null))
         ), SkyBlockProfileTracker.Stage.CRIMSON_ISLE, SetsKt.setOf("Smoldering Tomb"), ((kotlin.jvm.functions.Function0) SlayerAreaRegistry::isReadyAux), ((java.util.function.Predicate) livingEntity -> SlayerAreaRegistry.matchesEntitySecondary((LivingEntity) livingEntity)));
      itemsFallback = CollectionsKt.listOf(combatPresets);
   }

   public static final boolean isSpiritCave() {
      return Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Spirit Cave")
         || AABB.encapsulatingFullBlocks(new BlockPos(-484, 96, -98), new BlockPos(-442, 115, -34))
            .contains(MinecraftAccessor.getPlayer().position());
   }

   public final CombatPreset resolveCombatPresetForCount(int idx) {
      return (CombatPreset)CollectionsKt.getOrNull(itemsFallback, idx);
   }

   public static final boolean isReadyAux() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Vec3 vec = player.position();
         if (vec != null) {
            Vec3 vec2 = vec;
            AABB bounds = BOUNDS;
            return bounds.contains(vec2);
         }
      }

      return false;
   }

   public static final boolean isSoulCave() {
      return Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Soul Cave")
         || AABB.encapsulatingFullBlocks(new BlockPos(-450, 89, -8), new BlockPos(-404, 105, 56))
            .contains(MinecraftAccessor.getPlayer().position());
   }

   public static final boolean matchesEntityPending(LivingEntity livingEntity) {
      return livingEntity instanceof Wolf && !((Wolf)livingEntity).isInvisible() && livingEntity.position().distanceTo(new Vec3(-240.0, 93.0, 79.0)) < 55.0;
   }

   private boolean canHandleEntity(LivingEntity livingEntity) {
      ArmorStand armorStand = MobHeadTextureUtil.resolveArmorStandForEntity(livingEntity);
      if (armorStand != null) {
         Component customName = armorStand.getCustomName();
         if (customName != null) {
            String text = customName.getString();
            if (text != null) {
               String str = NebulaRuntime.parseTextSecondary(text);
               if (str != null) {
                  return str.contains("Voidgloom Seraph");
               }
            }
         }
      }

      return false;
   }

   public static final boolean matchesEntityCurrent(LivingEntity livingEntity) {
      if (livingEntity instanceof Zombie && !((Zombie)livingEntity).isInvisible() && !((Zombie)livingEntity).isBaby()) {
         double value = MobHeadTextureUtil.resolveDistanceForEntity(livingEntity);
         if ((500.0 <= value) && (value <= 13000.0)) {
            return true;
         }
      }

      return false;
   }

   public static final boolean matchesEntityInitial(LivingEntity livingEntity) {
      return livingEntity instanceof Wolf
         && !((Wolf)livingEntity).isInvisible()
         && AABB.encapsulatingFullBlocks(new BlockPos(-450, 89, -8), new BlockPos(-404, 111, 56))
            .contains(livingEntity.position());
   }

   public static final boolean matchesEntityFinal(LivingEntity livingEntity) {
      return livingEntity instanceof Creeper && ((Creeper)livingEntity).isPowered() && livingEntity.position().y < 80.0 && context.containsPoint(livingEntity.position());
   }

   public static final boolean matchesEntityLocal(LivingEntity livingEntity) {
      return (livingEntity instanceof Spider || livingEntity instanceof Silverfish && CombatMacroFeature.INSTANCE.getTargetSilverfish())
         && !((Monster)livingEntity).isInvisible()
         && !((Monster)livingEntity).isBaby();
   }
}
