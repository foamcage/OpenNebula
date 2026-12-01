package zip.nebula.client.module.dungeons;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.quoted.Quoted;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.optionals.OptionalsKt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import zip.nebula.client.feature.dungeonsolvers.puzzle.LividSolverFeature;
import zip.nebula.client.feature.dungeonutils.qol.AutoCloseChestFeature;
import zip.nebula.client.feature.dungeonutils.leap.AutoLeapFeature;
import zip.nebula.client.feature.dungeonutils.qol.AutoMageGyroFeature;
import zip.nebula.client.feature.dungeonutils.qol.AutoRequeueFeature;
import zip.nebula.client.feature.dungeonutils.qol.AutoSellFeature;
import zip.nebula.client.feature.dungeonutils.m7.BloodCampHelperFeature;
import zip.nebula.client.feature.dungeonutils.qol.BonzoHelperFeature;
import zip.nebula.client.feature.dungeonutils.brush.BrushFeature;
import zip.nebula.client.feature.dungeonutils.m7.CrystalAuraFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerFeature;
import zip.nebula.client.feature.dungeonutils.brush.DungeonBrushSelection;
import zip.nebula.client.feature.dungeonutils.brush.DungeonBrushStorage;
import zip.nebula.client.feature.dungeonutils.qol.DungeonCooldownFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonListener;
import zip.nebula.client.feature.dungeonutils.map.DungeonMapCoordinateMapper;
import zip.nebula.client.feature.dungeonutils.map.DungeonMapHudFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomTravelController;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteEditorManager;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteExecutor;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteRecorder;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteStorage;
import zip.nebula.client.feature.dungeonutils.route.DungeonRoutesCommand;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.secret.DungeonSecretDetector;
import zip.nebula.client.feature.dungeonutils.room.DungeonSplitsFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.DungeonTabTracker;
import zip.nebula.client.feature.dungeonutils.qol.DungeonUtilsCommand;
import zip.nebula.client.feature.dungeonutils.qol.EspFeature;
import zip.nebula.client.feature.dungeonutils.m7.F7TitlesFeature;
import zip.nebula.client.feature.dungeonutils.m7.FireFreezeTimerFeature;
import zip.nebula.client.feature.dungeonutils.qol.GyroRadiusFeature;
import zip.nebula.client.feature.dungeonutils.qol.ItemTimersFeature;
import zip.nebula.client.feature.dungeonutils.m7.LastBreathHelperFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7ArrivalCounterFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7ArrowStackGuideFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonReportsFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonSplitsFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonTimerFormatter;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonTimersHud;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonVisualsFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7P5TimingFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7RelicHelperFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7SpawnTimersFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7VisualCleanupFeature;
import zip.nebula.client.feature.dungeonutils.room.MimicDetectorFeature;
import zip.nebula.client.feature.dungeonutils.m7.RagnarockFeature;
import zip.nebula.client.feature.dungeonutils.brush.ReplaceDioriteFeature;
import zip.nebula.client.feature.dungeonutils.secret.RoomEtherwarpFeature;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.feature.dungeonutils.route.RoutesFeature;
import zip.nebula.client.feature.dungeonutils.room.ScoreCalculationFeature;
import zip.nebula.client.feature.dungeonutils.secret.SecretAuraFeature;
import zip.nebula.client.feature.dungeonutils.secret.SecretWaypointsFeature;
import zip.nebula.client.feature.dungeonutils.leap.SpiritLeapFeature;
import zip.nebula.client.feature.dungeonutils.leap.SpiritLeapMenuFeature;
import zip.nebula.client.feature.dungeonutils.leap.SpiritLeapOverlay;
import zip.nebula.client.feature.dungeonutils.secret.SuperboomSwapFeature;
import zip.nebula.client.feature.dungeonutils.qol.TerminatorClickerFeature;
import zip.nebula.client.feature.dungeonutils.qol.TickTimersFeature;
import zip.nebula.client.feature.dungeonutils.qol.UltimateNotificationsFeature;
import zip.nebula.client.feature.dungeonutils.m7.WitherDoorEspFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class DungeonUtilsModule extends FeatureModule {
   public static final DungeonUtilsModule INSTANCE = new DungeonUtilsModule();
   public static final String DICES_LABEL = "dices";
   public static final long timestamp = ColorKt.Color(4292895836L);
   public static final Role requiredRole = Role.Premium;
   public static List items;
   public static List secondaryItems;
   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }

   @Override
   public void registerFeatures() {
      super.registerFeatures();
      if (this.isAccessible()) {
         SpiritLeapFeature.INSTANCE.updateSecondaryActive();
         DungeonBrushStorage.INSTANCE.updateActive();
         DungeonRouteStorage.INSTANCE.updateActive();
         DungeonBreakerFeature.INSTANCE.updateActiveSecondary();
      }
   }

   @Override
   public String getIconName() {
      return DICES_LABEL;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return items;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTimestamp());
   }

   @Override
   public void unregisterFeatures() {
      SpiritLeapOverlay.INSTANCE.updateChestMenu();
      super.unregisterFeatures();
      DungeonBrushStorage.INSTANCE.updateActiveSecondary();
      DungeonRouteStorage.INSTANCE.updateActiveSecondary();
      DungeonBreakerFeature.INSTANCE.updateActive();
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return secondaryItems;
   }

   @Override
   public List getCommands() {
      return M7DragonTimersHud.getItems();
   }

   public DungeonUtilsModule() {
      super("Dungeons", "Dungeon Utils", "General dungeon helpers, from clearing and secrets up to the M7 boss fight.");
   }


   public long getTimestamp() {
      return timestamp;
   }

   @Command(
      name = "nebula dungeonUtils brush"
   )
   public final static class DungeonBrushCommand {
      public static final DungeonUtilsModule.DungeonBrushCommand INSTANCE = new DungeonUtilsModule.DungeonBrushCommand();

      public static final boolean canHandleHandler(Function1 callback, Object obj) {
         return (Boolean)callback.invoke(obj);
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "rotate"
      )
      public final void executeRotate(@Arg("degrees") int idx) {
         if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
            NebulaChatLogger.processTextSecondary("Brush", "You must be in a dungeon");
         } else if (idx % 90 != 0) {
            NebulaChatLogger.processTextSecondary("Brush", "Degrees must be a multiple of 90");
         } else {
            Object companion = BrushFeature.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
            if (companion == null) {
               NebulaChatLogger.processTextSecondary("Brush", "Failed to get current brush context");
            } else {
               BrushFeature.Companion companion2 = ((BrushFeature.Companion) companion);
               LinkedHashMap map = new LinkedHashMap();
               RoomTransform roomTransform = new RoomTransform(BlockPos.ZERO, idx);
               Map blockOverrides = companion2.getBlockOverrides();

               for (Entry entry : ((Iterable<java.util.Map.Entry>)(blockOverrides.entrySet()))) {
                  BlockState key = (BlockState)entry.getKey();
                  Set value = (Set)entry.getValue();
                  BlockState blockState = roomTransform.localToWorldBlockState(key);
                  Iterable iterable = value;
                  Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

                  for (Object item : iterable) {
                     BlockPos pos = (BlockPos)item;
                     list.add(roomTransform.localToWorldPos(pos));
                  }

                  Set set = CollectionsKt.toMutableSet((List)list);
                  Map map2 = map;
                  Object obj = map2.get(blockState);
                  if (obj == null) {
                     Object set2 = new LinkedHashSet();
                     map2.put(blockState, ((Set) set2));
                     companion = ((set2));
                  } else {
                     companion = obj;
                  }

                  ((Set)companion).addAll(set);
               }

               companion2.getBlockOverrides().clear();
               companion2.getBlockOverrides().putAll(map);
               DungeonBrushStorage.INSTANCE.updateActiveSecondary();
               if (companion2 instanceof BrushFeature.Companion.DungeonBrushContext) {
                  BrushFeature.INSTANCE.pruneEntriesMap(((BrushFeature.Companion.DungeonBrushContext)companion2).getRoom());
               }

               NebulaChatLogger.processTextAlternate("Brush", "Rotated blocks by " + idx + "\u00b0 in " + companion2.getRoomName());
            }
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "save"
      )
      public final void executeSave() {
         DungeonBrushStorage.INSTANCE.updateActiveSecondary();
         NebulaChatLogger.processTextAlternate("Brush", "Saved");
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "clear"
      )
      public final void executeClear(@Arg("radius") Optional optional) {
         Integer orNull = (Integer)OptionalsKt.getOrNull(optional);
         BrushFeature.Companion companion = BrushFeature.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
         if (companion == null) {
            NebulaChatLogger.processTextSecondary("Brush", "Failed to get current brush context");
         } else {
            BrushFeature.Companion companion2 = companion;
            if (orNull == null) {
               companion2.getBlockOverrides().clear();
            } else {
               final kotlin.jvm.functions.Function1 captured1 = entry -> DungeonUtilsModule.DungeonBrushCommand.removeEntry(companion2, orNull, (java.util.Map.Entry) entry);
               companion2.getBlockOverrides().entrySet().removeIf(((java.util.function.Predicate) arg -> DungeonUtilsModule.DungeonBrushCommand.canHandleHandlerSecondary(captured1, arg)));
            }

            DungeonBrushStorage.INSTANCE.updateActiveSecondary();
            if (companion2 instanceof BrushFeature.Companion.DungeonBrushContext) {
               BrushFeature.INSTANCE.pruneEntriesMap(((BrushFeature.Companion.DungeonBrushContext)companion2).getRoom());
            }

            String roomName = companion2.getRoomName();
            String str = orNull != null ? " within " + orNull + " blocks" : "";
            String text = roomName;
            NebulaChatLogger.processTextAlternate("Brush", "Cleared blocks in " + text + str);
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute
      public final void updateBrushCommand() {
         DungeonBrushStorage.INSTANCE.updateActiveSecondary();
         DungeonBrushSelection.INSTANCE.setActive(!DungeonBrushSelection.INSTANCE.isActive());
         if (DungeonBrushSelection.INSTANCE.isActive()) {
            NebulaChatLogger.processTextAlternate("Brush", "Enabled edit mode");
         } else {
            NebulaChatLogger.processTextSecondary("Brush", "Disabled edit mode");
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "load"
      )
      public final void executeLoad() {
         DungeonBrushStorage.INSTANCE.updateActive();
         NebulaChatLogger.processTextAlternate("Brush", "Loaded");
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "select"
      )
      public final void executeSelect(@Arg("block") @Quoted String str) {
         ResourceKey resourceKey = ResourceKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(str));
         Block value = (Block)BuiltInRegistries.BLOCK.getValue(resourceKey);
         DungeonBrushSelection.INSTANCE.updateBlockState(value, null);
      }

      public static final boolean canHandleEntry(BrushFeature.Companion companion, Integer intVal, BlockPos pos) {
         return WorldUtils.distanceFromCorner(companion.transformBlockPos(pos), MinecraftAccessor.getPlayer().position()) <= (double)intVal.intValue();
      }

      public static final boolean canHandleHandlerSecondary(Function1 callback, Object obj) {
         return (Boolean)callback.invoke(obj);
      }

      public static final boolean removeEntry(BrushFeature.Companion companion, Integer intVal, Entry entry) {
         Set value = (Set)entry.getValue();
         final kotlin.jvm.functions.Function1 captured2 = pos -> DungeonUtilsModule.DungeonBrushCommand.canHandleEntry(companion, intVal, (BlockPos) pos);
         value.removeIf(((java.util.function.Predicate) arg -> DungeonUtilsModule.DungeonBrushCommand.canHandleHandler(captured2, arg)));
         return value.isEmpty();
      }
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         Object[] objs = new Object[]{
            DungeonBossPhaseTracker.INSTANCE,
            DungeonSecretDetector.INSTANCE,
            DungeonSwapQueue.INSTANCE,
            DungeonScannerFeature.INSTANCE,
            DungeonMapCoordinateMapper.INSTANCE,
            MimicDetectorFeature.INSTANCE,
            DungeonTabTracker.INSTANCE,
            BrushFeature.INSTANCE,
            DungeonBrushSelection.INSTANCE,
            RoutesFeature.INSTANCE,
            DungeonRouteEditorManager.INSTANCE,
            DungeonRouteRecorder.INSTANCE,
            DungeonRouteExecutor.INSTANCE,
            DungeonRoomTravelController.INSTANCE,
            SpiritLeapFeature.INSTANCE,
            SpiritLeapMenuFeature.INSTANCE,
            AutoLeapFeature.INSTANCE,
            WitherDoorEspFeature.INSTANCE,
            EspFeature.INSTANCE,
            ScoreCalculationFeature.INSTANCE,
            SecretAuraFeature.INSTANCE,
            SecretWaypointsFeature.INSTANCE,
            DungeonBreakerFeature.INSTANCE,
            AutoCloseChestFeature.INSTANCE,
            AutoSellFeature.INSTANCE,
            AutoRequeueFeature.INSTANCE,
            CrystalAuraFeature.INSTANCE,
            ReplaceDioriteFeature.INSTANCE,
            GyroRadiusFeature.INSTANCE,
            AutoMageGyroFeature.INSTANCE,
            FireFreezeTimerFeature.INSTANCE,
            LividSolverFeature.INSTANCE,
            UltimateNotificationsFeature.INSTANCE,
            SuperboomSwapFeature.INSTANCE,
            BonzoHelperFeature.INSTANCE,
            BloodCampHelperFeature.INSTANCE,
            ItemTimersFeature.INSTANCE,
            DungeonCooldownFeature.INSTANCE,
            TickTimersFeature.INSTANCE,
            F7TitlesFeature.INSTANCE,
            RoomEtherwarpFeature.INSTANCE,
            DungeonSplitsFeature.INSTANCE,
            DungeonMapHudFeature.INSTANCE,
            LastBreathHelperFeature.INSTANCE,
            RagnarockFeature.INSTANCE,
            TerminatorClickerFeature.INSTANCE,
            DungeonListener.INSTANCE,
            M7DragonSplitsFeature.INSTANCE,
            M7SpawnTimersFeature.INSTANCE,
            M7DragonVisualsFeature.INSTANCE,
            M7DragonReportsFeature.INSTANCE,
            M7ArrowStackGuideFeature.INSTANCE,
            M7RelicHelperFeature.INSTANCE,
            M7VisualCleanupFeature.INSTANCE,
            M7ArrivalCounterFeature.INSTANCE,
            M7P5TimingFeature.INSTANCE,
            M7DragonTimerFormatter.INSTANCE
         };
         items = CollectionsKt.listOf(objs);
         objs = new Object[]{DungeonUtilsCommand.INSTANCE, DungeonUtilsModule.DungeonBrushCommand.INSTANCE, DungeonRoutesCommand.INSTANCE};
         secondaryItems = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
