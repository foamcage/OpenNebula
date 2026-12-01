package zip.nebula.client.feature.hunting;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import java.util.Map;
import kotlin.collections.Grouping;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
public final class FloorDropFeature extends MacroBase implements FeatureBase {
   public static final FloorDropFeature INSTANCE = new FloorDropFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting component = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle " + INSTANCE.getMacroName(), null, ((kotlin.jvm.functions.Function1) boolVal -> FloorDropFeature.handleFloorDrop(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Floor Drop Stats", null, ((kotlin.jvm.functions.Function0) FloorDropFeature::shouldFloorDrop), null, FloorDropFeature.FloorDropHudSingletons.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final InputController.CpsClicker entryComparator = new InputController.CpsClicker(5, 7);
   public static final Set TRACKED_SET = new LinkedHashSet();
   public static final Regex NUMERIC_REGEX = new Regex("^FLOOR DROP! You found (?:\\+([\\d,]+) )?(.+?)(?: x([\\d,]+))? on the ground!$");
   public static BlockPos targetPos;
   public static boolean active;
   public static RotationHandle rotationHandle;
   public static final SnapshotStateList snapshotStateList = SnapshotStateKt.mutableStateListOf();
   public static final MacroStatsTracker.NamedEntry shardsStat = INSTANCE.getSessionStats().getText("Shards");

   public static final boolean canFloorDropFeature(FloorDropFeature floorDropFeature, BlockPos pos) {
      return floorDropFeature.canBlockPos(pos);
   }

   @Override
   public void resetTransientState() {
      targetPos = null;
      active = false;
      TRACKED_SET.clear();
      snapshotStateList.clear();
      entryComparator.reset();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopTask();
      rotationHandle = null;
   }


   public final MacroStatsTracker.NamedEntry getShardsStat() {
      return shardsStat;
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf96a60} ({@code Java_zip_nebula_client_IlIIIIIIlIIlIIIlIlIllIlIlIIllIlIIllllIllIlllIIIIIlIIlIlllllIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIIIIIIlIIlIIIlIlIllIlIlIIllIlIIllllIllIlllIIIIIlIIlIlllllIIlII}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   @Override
   public void clearRuntimeState() {
      targetPos = null;
      active = false;
      entryComparator.reset();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopTask();
      rotationHandle = null;
   }

   private boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return component;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf96a60} ({@code Java_zip_nebula_client_IlIIIIIIlIIlIIIlIlIllIlIlIIllIlIIllllIllIlllIIIIIlIIlIlllllIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIIIIIIlIIlIIIlIlIllIlIlIIllIlIIllllIllIlllIIIIIlIIlIlllllIIlII}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   private boolean canBlockPos(BlockPos pos) {
      int x = pos.getX();
      if ((-155 <= x) && (x < -56)) {
         x = pos.getY();
         if ((0 <= x) && (x < 121)) {
            x = pos.getZ();
            if ((-115 <= x) && (x < -7)) {
               return true;
            }
         }
      }

      return false;
   }

   public static final boolean shouldFloorDrop() {
      return INSTANCE.getShowHud();
   }


   public static final Unit handleFloorDrop(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!active) {
         Set set = MudwormEspFeature.INSTANCE.collectTrackedSet(TRACKED_SET);
         if (!CollectionsKt.contains(set, targetPos)) {
            boolean flag = !this.canBlockPos(MinecraftAccessor.getPlayer().blockPosition());
            Vec3 snappedStartPos = PathGeometryHelper.INSTANCE.getSnappedStartPos();
            Iterable iterable = set;
            Comparator activeEntryComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BlockPos cmpPos = (BlockPos)_cmpA1;
         Comparable cmpComparable = (flag) && FloorDropFeature.canFloorDropFeature(FloorDropFeature.INSTANCE, cmpPos);
         cmpPos = (BlockPos)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, (flag) && FloorDropFeature.canFloorDropFeature(FloorDropFeature.INSTANCE, cmpPos));
      });
            Iterable iterable2 = CollectionsKt.take(CollectionsKt.sortedWith(iterable, new FloorDropFeature.EntryComparator(activeEntryComparator)), 5);
            Collection list = new ArrayList();

            for (Object item : iterable2) {
               BlockPos pos = (BlockPos)item;
               Pair pair;
               if (INSTANCE.collectRotation(pos) != null) {
                  pair = TuplesKt.to(pos, 0.0);
               } else {
                  label124: {
                     PathResult pathResult = PathfindingEngine.resolveWalkRoute(
                        PathfindingEngine.INSTANCE,
                        snappedStartPos,
                        WorldUtils.topCenterOf(pos),
                        DurationKt.toDuration(50, DurationUnit.MILLISECONDS),
                        null,
                        null,
                        false,
                        false,
                        88,
                        null
                     );
                     if (pathResult != null) {
                        List keynodes = pathResult.getKeynodes();
                        if (keynodes != null) {
                           List list2 = CollectionsKt.zipWithNext(keynodes);
                           if (list2 != null) {
                              Iterable iterable3 = list2;
                              double value = 0.0;

                              for (Object item2 : iterable3) {
                                 Pair pair2 = (Pair)item2;
                                 KeyNode keyNode = (KeyNode)pair2.component1();
                                 KeyNode keyNode2 = (KeyNode)pair2.component2();
                                 double distance = keyNode.createPosition().distanceTo(keyNode2.createPosition());
                                 value += distance;
                              }

                              pair = TuplesKt.to(pos, value);
                              break label124;
                           }
                        }
                     }

                     pair = null;
                  }
               }

               if (pair != null) {
                  Pair pair3 = pair;
                  list.add(pair3);
               }
            }

            iterable = (List)list;
            activeEntryComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         Pair cmpPair = (Pair)_cmpA2;
         Comparable cmpComparable3 = (flag) && FloorDropFeature.canFloorDropFeature(FloorDropFeature.INSTANCE, (BlockPos)cmpPair.getFirst());
         cmpPair = (Pair)_cmpB2;
         Comparable cmpComparable22 = cmpComparable3;
         return ComparisonsKt.compareValues(cmpComparable22, (flag) && FloorDropFeature.canFloorDropFeature(FloorDropFeature.INSTANCE, (BlockPos)cmpPair.getFirst()));
      });
            Pair pair4 = (Pair)CollectionsKt.minWithOrNull(iterable, new FloorDropFeature.CurrentEntryComparator(activeEntryComparator));
            targetPos = pair4 != null ? (BlockPos)pair4.getFirst() : null;
            entryComparator.reset();
         }

         if (targetPos == null) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
         } else {
            BlockPos pos2 = targetPos;
            Rotation rotation = this.collectRotation(pos2);
            if (rotation != null
               && MinecraftAccessor.getPlayer().onGround()
               && !MinecraftAccessor.getPlayer().onClimbable()
               && !MinecraftAccessor.getPlayer().isInWater()) {
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
               if (Objects.equals(
                     hitResult instanceof BlockHitResult
                        ? (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null).getBlockPos()
                        : null,
                     pos2
                  )
                  && entryComparator.tickLeftClick()) {
                  active = true;
               } else {
                  rotationHandle = RotationController.invokeWithDefaults(
                     RotationController.INSTANCE,
                     new BlockAim(pos2, MinecraftAccessor.getPlayer().blockInteractionRange()),
                     null,
                     false,
                     6,
                     null
                  );
               }
            } else {
               if (rotationHandle != null) {
                  rotationHandle.processTarget();
               }

               rotationHandle = null;
               PathfindingEngine.handlePathfindingEngineAlt(
                  PathfindingEngine.INSTANCE,
                  SpatialTargetFactory.fromBlockPos(pos2),
                  null,
                  new PathfindingEngine.Settings(WorldUtils.topCenterOf(pos2)),
                  null,
                  10,
                  null
               );
            }
         }
      }
   }

   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public FloorDropFeature() {
      super("Floor Drop", HuntingModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(FloorDropFeature.class, "showHud", "getShowHud()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf96a60}
    * JNI Export: {@code Java_zip_nebula_client_IlIIIIIIlIIlIIIlIlIllIlIlIIllIlIIllllIllIlllIIIIIlIIlIlllllIIlII__00024obliqa}
    * Original Class: {@code zip/nebula/client/IlIIIIIIlIIlIIIlIlIllIlIlIIllIlIIllllIllIlllIIIIIlIIlIlllllIIlII}
    */
   private static native void $obliqa();

   private Rotation collectRotation(BlockPos pos) {
      Vec3 vec = WorldUtils.topCenterOf(pos).add(0.0, -0.01, 0.0);
      if (MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) > MinecraftAccessor.getPlayer().blockInteractionRange()) {
         return null;
      } else {
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), vec, false, false, false, false, null, 124, null
         );
         Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null);
         return blockHitResult.getType() == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos) ? rotation : null;
      }
   }

   public final SnapshotStateList getSnapshotStateList() {
      return snapshotStateList;
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      Object match = NUMERIC_REGEX.matchEntire(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()));
      if (match != null) {
         MatchResult match2 = ((MatchResult) match);
         Object str = match2.getGroupValues().get(1);
         if (((CharSequence) str).length() == 0) {
            match = (((String)match2.getGroupValues().get(3)));
         } else {
            match = ((str));
         }

         Integer parsedInt = StringsKt.toIntOrNull(((java.lang.String)(match)).replace(",", ""));
         int idx = parsedInt != null ? parsedInt : 1;
         snapshotStateList.add(new FloorDropFeature.FloorDrop((String)match2.getGroupValues().get(2), idx));
         if (snapshotStateList.size() > 10) {
            snapshotStateList.removeFirst();
         }

         shardsStat.applyDistance((double)idx);
         if (active) {
            if (targetPos != null) {
               BlockPos pos = targetPos;
               Set set = TRACKED_SET;
               set.add(pos);
            }

            this.clearRuntimeState();
         }
      }
   }


   public static final class EntryComparator implements Comparator {
      public final Comparator comparator;

      public EntryComparator(Comparator comparator2) {
         this.comparator = comparator2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            BlockPos pos = (BlockPos)obj;
            Comparable comparable = pos.distToCenterSqr(MinecraftAccessor.getPlayer().position());
            pos = (BlockPos)obj2;
            Comparable comparable2 = comparable;
            index = ComparisonsKt.compareValues(comparable2, pos.distToCenterSqr(MinecraftAccessor.getPlayer().position()));
         }

         return index;
      }
   }


   public static final class CurrentEntryComparator implements Comparator {
      public final Comparator comparator;

      public CurrentEntryComparator(Comparator comparator2) {
         this.comparator = comparator2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            Pair pair = (Pair)obj;
            Comparable second = (Comparable)pair.getSecond();
            pair = (Pair)obj2;
            Comparable comparable = second;
            index = ComparisonsKt.compareValues(comparable, (Comparable)pair.getSecond());
         }

         return index;
      }
   }


   public static final class FloorDrop {
      public final String name;
      public final int amount;

      public FloorDrop(String name2, int amount2) {
         this.name = name2;
         this.amount = amount2;
      }

      public final String getName() {
         return this.name;
      }

      public final int getAmount() {
         return this.amount;
      }

      @Override
      public String toString() {
         return "FloorDrop(name=" + this.name + ", amount=" + this.amount + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         return idx * 31 + Integer.hashCode(this.amount);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FloorDropFeature.FloorDrop)) {
            return false;
         } else {
            FloorDropFeature.FloorDrop floorDrop = (FloorDropFeature.FloorDrop)other;
            return (Objects.equals(this.name, floorDrop.name)) && (this.amount == floorDrop.amount);
         }
      }
   }

   public final static class FloorDropHudSingletons {
      public static final FloorDropFeature.FloorDropHudSingletons INSTANCE = new FloorDropFeature.FloorDropHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(477323168, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FloorDropFeature.FloorDropHudSingletons.renderDropHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderDropHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            FloorDropHudOverlay.renderFloorDrop(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

    public static final class FloorDropHudOverlay {
       public static final long LAST_TIMESTAMP = ColorKt.Color(4294935552L);

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderFloorDrop(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(-1747927239);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             Iterable snapshotStateList = FloorDropFeature.INSTANCE.getSnapshotStateList();
             Grouping dropItemGrouping = new FloorDropHudOverlay.DropItemGrouping(snapshotStateList);
             Integer intVal = 0;
             Grouping grouping = dropItemGrouping;
             Map map = new LinkedHashMap();
             Iterator it = dropItemGrouping.sourceIterator();

             while (it.hasNext()) {
                Object obj = it.next();
                Object item = grouping.keyOf(obj);
                Object item2 = map.get(item);
                boolean matched = item2 == null && !map.containsKey(item);
                Object item3 = matched ? intVal : item2;
                FloorDropFeature.FloorDrop floorDrop = (FloorDropFeature.FloorDrop)obj;
                int index = ((Number)item3).intValue();
                Integer intVal2 = index + floorDrop.getAmount();
                map.put(item, intVal2);
             }

             snapshotStateList = map.entrySet();
             List list = CollectionsKt.sortedWith(snapshotStateList, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
             Entry cmpEntry = (Entry)_cmpB1;
             Comparable cmpValue = (Integer)cmpEntry.getValue();
             cmpEntry = (Entry)_cmpA1;
             Comparable cmpComparable = cmpValue;
             return ComparisonsKt.compareValues(cmpComparable, (Integer)cmpEntry.getValue());
          }));
             MacroHudComponents.renderSection(
                "Floor Drop Macro",
                "string.png",
                null,
                null,
                LAST_TIMESTAMP,
                null,
                null,
                0.0F,
                false,
                false,
                ComposableLambdaKt.rememberComposableLambda(640828760, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> FloorDropHudOverlay.renderFloorDropNow(list, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                composer2,
                24630,
                6,
                1004
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FloorDropHudOverlay.renderFloorDrop(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderFloorDrop(List list, ColumnScope columnScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             if (list.isEmpty()) {
                composer.startReplaceGroup(-1349459150);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long sp = TextUnitKt.getSp(11);
                long color = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                   "No drops yet", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24582, 0, 131050
                );
                composer.endReplaceGroup();
             } else {
                composer.startReplaceGroup(-1349224728);
                Iterable iterable = list;

                for (Object item : iterable) {
                   Entry entry = (Entry)item;
                   String key = (String)entry.getKey();
                   String str = "x%,d";
                   Object[] objs = new Object[]{entry.getValue()};
                   MacroHudComponents.renderSectionPrimary(key, String.format(str, objs), 0L, composer, 0, 4);
                }

                composer.endReplaceGroup();
             }
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderFloorDropNow(List list, ColumnScope columnScope2, Composer composer2, int idx) {
          if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
             String str = "%,d";
             Object[] objs = new Object[]{(int)FloorDropFeature.INSTANCE.getShardsStat().getDistance()};
             MacroHudComponents.renderSection("Shards", String.format(str, objs), 0L, composer2, 6, 4);
             MacroHudComponents.renderSectionExtra(
                CollectionsKt.listOf(MacroHudComponents.createSessionTime(FloorDropFeature.INSTANCE.getSessionStats())),
                CollectionsKt.listOf(MacroHudComponents.resolveTarget()),
                composer2,
                HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3
             );
             MacroHudComponents.renderSectionSecondary(
                "Recent Drops", ComposableLambdaKt.rememberComposableLambda(733347290, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> FloorDropHudOverlay.renderFloorDrop(list, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54
             );
          } else {
             composer2.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       public static final Unit renderFloorDrop(int idx, Composer composer, int changed) {
          renderFloorDrop(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public static final class DropItemGrouping implements Grouping {
          public final Iterable iterable;

          public DropItemGrouping(Iterable iterable2) {
             this.iterable = iterable2;
          }

          @Override
          public Iterator sourceIterator() {
             return this.iterable.iterator();
          }

          @Override
          public Object keyOf(Object obj) {
             FloorDropFeature.FloorDrop floorDrop = (FloorDropFeature.FloorDrop)obj;
             return floorDrop.getName();
          }
       }

    }
}
