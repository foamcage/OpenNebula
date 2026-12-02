package zip.nebula.client.feature.dungeonsolvers.puzzle;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
public final class BlazeSolverFeature implements FeatureBase {
   public static final BlazeSolverFeature INSTANCE = new BlazeSolverFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(BlazeSolverFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "auto", "getAuto()Z", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "autoMode", "getAutoMode()I", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "shotDelay", "getShotDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "retryDelay", "getRetryDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "renderType", "getRenderType()I", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "firstBlazeColor", "getFirstBlazeColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "secondBlazeColor", "getSecondBlazeColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "thirdBlazeColor", "getThirdBlazeColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "throughWalls", "getThroughWalls()Z", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "edgesWidth", "getEdgesWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "outlineThickness", "getOutlineThickness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "outlineInnerThickness", "getOutlineInnerThickness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "glowRadius", "getGlowRadius()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "glowIntensity", "getGlowIntensity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "glowFalloff", "getGlowFalloff()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "connectingLines", "getConnectingLines()Z", 0),
         new PropertyReference1Impl(BlazeSolverFeature.class, "lineWidth", "getLineWidth()Ljava/lang/Number;", 0)
      };
   public static final SettingCategory blazeSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Blaze Solver", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Blaze Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> BlazeSolverFeature.handleBlazeSolverSafe(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Blaze", null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverMain), ((kotlin.jvm.functions.Function1) boolVal -> BlazeSolverFeature.handleBlazeSolverAlt(((java.lang.Boolean) boolVal).booleanValue())), 4, null
   );
   public static final DropdownSetting autoModeDelegate;
   public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverInternal), null, 324, null
   );
   public static final SliderSetting shotDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 500, "Shot Delay", null, 150, 1000, 0, null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverDirect), null, 356, null
   );
   public static final SliderSetting retryDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1000, "Retry Delay", null, 500, 3000, 0, null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverPrimary), null, 356, null
   );
   public static final DropdownSetting renderTypeDelegate;
   public static final ColorSetting firstBlazeColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.GREEN, "First Blaze Color", null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverActive), null, 20, null
   );
   public static final ColorSetting secondBlazeColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 165, 0), "Second Blaze Color", null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolver), null, 20, null
   );
   public static final ColorSetting thirdBlazeColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.RED, "Third Blaze Color", null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverCore), null, 20, null
   );
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverFast), null, 20, null
   );
   public static final SliderSetting edgesWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Edges Width", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverStep), null, 324, null
   );
   public static final SliderSetting outlineThicknessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.0, "Outline Thickness", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverSafe), null, 324, null
   );
   public static final SliderSetting outlineInnerThicknessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Outline Inner Thickness", null, 0.0, 5.0, 1, null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverCached), null, 324, null
   );
   public static final SliderSetting glowRadiusSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 16, "Glow Radius", null, 1, 16, 0, null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverFallback), null, 356, null
   );
   public static final SliderSetting glowIntensitySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Glow Intensity", null, 0.1, 4.0, 1, null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverNow), null, 324, null
   );
   public static final SliderSetting glowFalloffSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.0, "Glow Falloff", null, 0.1, 8.0, 1, null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverDetail), null, 324, null
   );
   public static final ToggleSetting connectingLinesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Connecting Lines", null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverPass), null, 20, null
   );
   public static final SliderSetting lineWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Line Width", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverLocal), null, 324, null
   );
   public static final Regex MOB_NAMETAG_REGEX = new Regex("^\\[Lv\\d+].*\\bBlaze [\\d,]+/([\\d,]+)\u2764$");
   public static List items = CollectionsKt.emptyList();
   public static DungeonRoom aimState;
   public static RoomTransform roomTransform;
   public static boolean active;
   public static boolean currentActive;
   public static BlazeSolverFeature.BlazeAutoShooter blazeAutoShooter;
   public static boolean primaryActive;
   public static final List ITEMS;
   public static final List ACTIVE_ITEMS;
   public static final List CURRENT_ITEMS;

   private Number getShotDelay() {
      return (Number)shotDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private void updateBlazeSolver() {
      this.updateBlazeSolverNow();
      items = CollectionsKt.emptyList();
      aimState = null;
      roomTransform = null;
      active = false;
      currentActive = false;
   }

   public static final Unit handleBlazeSolver(int idx) {
      INSTANCE.updateBlazeSolverNow();
      return Unit.INSTANCE;
   }

   public static final boolean shouldBlazeSolver() {
      return !INSTANCE.getEnabled();
   }

   private List collectItems(DungeonRoom dungeonRoom) {
      return Objects.equals(dungeonRoom.getData().getName(), DungeonPuzzleType.HIGHER_BLAZE.getLabel()) ? ACTIVE_ITEMS : CURRENT_ITEMS;
   }

   private Number getGlowFalloff() {
      return (Number)glowFalloffSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
   }

   public static final int resolveShootableBlaze(BlazeSolverFeature.ShootableBlaze shootableBlaze) {
      return shootableBlaze.getEntity().getId();
   }

   public static final Rotation resolveRotation(
      BlazeSolverFeature blazeSolverFeature, DungeonRoom dungeonRoom, Vec3 vec, BlazeSolverFeature.ShootableBlaze shootableBlaze, List list, BowStats bowStats
   ) {
      return blazeSolverFeature.resolveRotation(dungeonRoom, vec, shootableBlaze, list, bowStats);
   }

   private int getRenderType() {
      return ((Number)renderTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      if (post.getPacket() instanceof ClientboundPlayerPositionPacket && aimState != null && this.resolveAimState() == aimState) {
         RoomTransform roomTransform2;
         label29: {
            if (aimState != null) {
               DungeonRoomNameUtil unknown = aimState.getUnknown();
               if (unknown != null) {
                  roomTransform2 = unknown.getRoomTransform();
                  break label29;
               }
            }

            roomTransform2 = null;
         }

         if (Objects.equals(roomTransform2, roomTransform)) {
            if (blazeAutoShooter != null) {
               blazeAutoShooter.validateCurrentAim();
            }

            return;
         }
      }
   }

   public static final List collectItems(BlazeSolverFeature blazeSolverFeature, BlockPos pos, Function1 callback, Function1 callback2) {
      return blazeSolverFeature.collectItems(pos, callback, callback2);
   }

   public static final boolean shouldBlazeSolverNow() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   public static final int resolveBlazeSolverFeature(BlazeSolverFeature blazeSolverFeature) {
      return blazeSolverFeature.getAutoMode();
   }


   private Number getGlowIntensity() {
      return (Number)glowIntensitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
   }

   public static final boolean canBlaze(Blaze blaze) {
      return blaze.isAlive() && !blaze.isRemoved();
   }

   private int getAutoMode() {
      return ((Number)autoModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }


   @Subscribe
   public final void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
      if (this.getRenderType() != 0 && entityRenderStateEvent.getEntity() instanceof Blaze) {
         List list = this.collectItems();
         int idx = 0;
         Iterator it = list.iterator();

         int index;
         index = -1;
         while (it.hasNext()) {

            Object obj = it.next();
            BlazeSolverFeature.ShootableBlaze shootableBlaze = (BlazeSolverFeature.ShootableBlaze)obj;
            if (shootableBlaze.getEntity() == entityRenderStateEvent.getEntity()) {
               index = idx;
               break;
            }

            idx++;
         }

         int index2 = index;
         if (index2 != -1) {
            EntityOutlineEffect entityOutlineEffect;
            switch (this.getRenderType()) {
               case 1:
                  entityOutlineEffect = new EntityOutlineEffect.Stroke(this.getOutlineThickness().floatValue(), this.getOutlineInnerThickness().floatValue());
                  break;
               case 2:
                  entityOutlineEffect = new EntityOutlineEffect.Glow(this.getGlowRadius().floatValue(), this.getGlowIntensity().floatValue(), this.getGlowFalloff().floatValue());
                  break;
               default:
                  return;
            }

            EntityOutlineEffect entityOutlineEffect2 = entityOutlineEffect;
            EntityOutlineRenderer.processEntityRenderState(
               entityRenderStateEvent.getRenderState(), new EntityOutlineStyle(this.resolveColor(index2).getRGB(), entityOutlineEffect2, this.getThroughWalls())
            );
         }
      }
   }



   private Number getGlowRadius() {
      return (Number)glowRadiusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      DungeonRoom dungeonRoom = this.resolveAimState();
      if (dungeonRoom == null) {
         this.updateBlazeSolver();
      } else {
         DungeonRoom dungeonRoom2 = dungeonRoom;
         DungeonRoomNameUtil unknown = dungeonRoom2.getUnknown();
         RoomTransform roomTransform2 = unknown != null ? unknown.getRoomTransform() : null;
         if (aimState != dungeonRoom2 || !Objects.equals(roomTransform, roomTransform2)) {
            this.updateBlazeSolver();
            aimState = dungeonRoom2;
            roomTransform = roomTransform2;
         }

         if (!this.canDungeonRoom(dungeonRoom2)) {
            items = CollectionsKt.emptyList();
            handleBlazeSolverFeature(this, false, 1, null);
         } else {
            AABB bounds = new AABB(
               (double)dungeonRoom2.getGridX() - 15.0,
               (double)MinecraftAccessor.getLevel().getMinY(),
               (double)dungeonRoom2.getGridZ() - 15.0,
               (double)dungeonRoom2.getGridX() + 17.0,
               (double)MinecraftAccessor.getLevel().getMaxY() + 1.0,
               (double)dungeonRoom2.getGridZ() + 17.0
            );
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            List list = SequencesKt.toList(
               SequencesKt.distinctBy(
                  SequencesKt.mapNotNull(
                     SequencesKt.filter(SequencesKt.filter(sequence, BlazeSolverFeature.ArmorStandFilter.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> BlazeSolverFeature.isDungeonRoom(dungeonRoom2, (ArmorStand) armorStand))),
                     ((kotlin.jvm.functions.Function1) armorStand -> BlazeSolverFeature.resolveShootableBlazeAlt((ArmorStand) armorStand))
                  ),
                  ((kotlin.jvm.functions.Function1) shootableBlaze -> BlazeSolverFeature.resolveShootableBlaze((BlazeSolverFeature.ShootableBlaze) shootableBlaze))
               )
            );
            Comparator comparator = Objects.equals(dungeonRoom2.getData().getName(), DungeonPuzzleType.LOWER_BLAZE.getLabel())
               ? ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BlazeSolverFeature.ShootableBlaze cmpShootableBlaze = (BlazeSolverFeature.ShootableBlaze)_cmpB1;
         Comparable cmpMaxHealth = cmpShootableBlaze.getMaxHealth();
         cmpShootableBlaze = (BlazeSolverFeature.ShootableBlaze)_cmpA1;
         Comparable cmpComparable = cmpMaxHealth;
         return ComparisonsKt.compareValues(cmpComparable, cmpShootableBlaze.getMaxHealth());
      })
               : ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         BlazeSolverFeature.ShootableBlaze cmpShootableBlaze2 = (BlazeSolverFeature.ShootableBlaze)_cmpA2;
         Comparable cmpMaxHealth2 = cmpShootableBlaze2.getMaxHealth();
         cmpShootableBlaze2 = (BlazeSolverFeature.ShootableBlaze)_cmpB2;
         Comparable cmpComparable2 = cmpMaxHealth2;
         return ComparisonsKt.compareValues(cmpComparable2, cmpShootableBlaze2.getMaxHealth());
      });
            items = CollectionsKt.sortedWith(list, ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         int cmpIdx = (comparator).compare(_cmpA3, _cmpB3);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            BlazeSolverFeature.ShootableBlaze cmpShootableBlaze3 = (BlazeSolverFeature.ShootableBlaze)_cmpA3;
            Comparable cmpId = cmpShootableBlaze3.getEntity().getId();
            cmpShootableBlaze3 = (BlazeSolverFeature.ShootableBlaze)_cmpB3;
            Comparable cmpComparable3 = cmpId;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable3, cmpShootableBlaze3.getEntity().getId());
         }

         return cmpIdx2;
      }));
            Iterable iterable = CollectionsKt.zipWithNext(items);
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               label123: {
                  for (Object item : iterable) {
                     Pair pair = (Pair)item;
                     BlazeSolverFeature.ShootableBlaze shootableBlaze2 = (BlazeSolverFeature.ShootableBlaze)pair.component1();
                     BlazeSolverFeature.ShootableBlaze shootableBlaze3 = (BlazeSolverFeature.ShootableBlaze)pair.component2();
                     if (shootableBlaze2.getMaxHealth() == shootableBlaze3.getMaxHealth()) {
                        flag = true;
                        break label123;
                     }
                  }

                  flag = false;
               }
            }

            currentActive = flag;
            if (!active && currentActive) {
               active = true;
               NebulaChatLogger.processText("Two blazes show the same HP, so the shooting order is unclear. Auto Blaze is paused.");
            }

            if (blazeAutoShooter != null) {
               blazeAutoShooter.clearExpiredTarget();
            }

            if (!this.getAuto() || primaryActive || currentActive || items.isEmpty()) {
               handleBlazeSolverFeature(this, false, 1, null);
            }

            if (MinecraftAccessor.getInstance().gui.screen() != null || MinecraftAccessor.getInstance().gui.overlay() != null) {
               if (blazeAutoShooter != null) {
                  ShortbowEtherwarpSolver.releaseControlsDefault(blazeAutoShooter, false, 1, null);
               }
            }
         }
      }
   }

   private ShortbowBallisticsSolver.BallisticsQuery resolveArmorStandFilter(DungeonRoom dungeonRoom, BlazeSolverFeature.ShootableBlaze shootableBlaze, List list) {
      int idx = 0;
      Iterator it = list.iterator();

      int index;
      index = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         BlazeSolverFeature.ShootableBlaze shootableBlaze2 = (BlazeSolverFeature.ShootableBlaze)obj;
         if (shootableBlaze2.getEntity() == shootableBlaze.getEntity()) {
            index = idx;
            break;
         }

         idx++;
      }

      int index2 = index;
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         BlazeSolverFeature.ShootableBlaze shootableBlaze3 = (BlazeSolverFeature.ShootableBlaze)item;
         list2.add(shootableBlaze3.getEntity().getBoundingBox());
      }

      List list3 = (List)list2;
      Function1 callback = vec -> BlazeSolverFeature.canDungeonRoom(dungeonRoom, (Vec3) vec);
      Function1 callback2 = multiTargetHit -> BlazeSolverFeature.isProjectileTrace(index2, (BowTrajectorySolver.MultiTargetHit) multiTargetHit);
      Function1 callback3 = multiTargetHit -> BlazeSolverFeature.canProjectileTrace((BowTrajectorySolver.MultiTargetHit) multiTargetHit);
      Iterable iterable2 = list3;
      Function1 callback4 = callback3;
      Function1 callback5 = callback2;
      Function1 callback6 = callback;
      list2 = new ArrayList();
      int index3 = 0;

      for (Object item2 : iterable2) {
         int index4 = index3++;
         if (index4 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         if (index4 != index2) {
            list2.add(item2);
         }
      }

      List list4 = (List)list2;
      return new ShortbowBallisticsSolver.BallisticsQuery(list3, callback6, callback5, callback4, list4);
   }

   public static final boolean canDungeonRoom(DungeonRoom dungeonRoom, Vec3 vec) {
      return INSTANCE.canDungeonRoomNow(dungeonRoom, vec);
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final boolean isProjectileTrace(int idx, BowTrajectorySolver.MultiTargetHit multiTargetHit) {
      return multiTargetHit.getTargetIndex() == idx;
   }

   private boolean canDungeonRoom(DungeonRoom dungeonRoom) {
      int idx = dungeonRoom.getGridX() - 15 >> 4;
      int index = dungeonRoom.getGridX() + 16 >> 4;
      for (; idx <= index; idx++) {
            int index2 = dungeonRoom.getGridZ() - 15 >> 4;
            int index3 = dungeonRoom.getGridZ() + 16 >> 4;
            for (; index2 <= index3; index2++) {
                  if (!DungeonRoomCatalog.INSTANCE.canHandleCount(idx << 4, index2 << 4)) {
                     return false;
                  }

            }

      }

      return true;
   }

   public static final BlazeSolverFeature.ShootableBlaze resolveShootableBlazeAlt(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            String str = NebulaRuntime.parseTextSecondary(text);
            if (str != null) {
               String text2 = str;
               MatchResult match = MOB_NAMETAG_REGEX.matchEntire(text2);
               if (match == null) {
                  return null;
               }

               MatchResult match2 = match;
               Integer parsedInt = StringsKt.toIntOrNull(((String)match2.getGroupValues().get(1)).replace(",", ""));
               if (parsedInt != null) {
                  int idx = parsedInt.intValue();
                  Integer intVal = idx > 0 ? parsedInt : null;
                  if (intVal != null) {
                     int index = intVal;
                     AABB bounds = armorStand.getBoundingBox().expandTowards(0.0, -2.0, 0.0);
                     Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                     Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, BlazeSolverFeature.BlazeFilter.INSTANCE), ((kotlin.jvm.functions.Function1) blaze -> BlazeSolverFeature.canBlaze((Blaze) blaze)));
                     Iterator it = sequence2.iterator();
                     Object obj;
                     if (!it.hasNext()) {
                        obj = null;
                     } else {
                        Object item = it.next();
                        if (!it.hasNext()) {
                           obj = item;
                        } else {
                           Blaze blaze2 = (Blaze)item;
                           double distSq = blaze2.distanceToSqr(armorStand.position());

                           do {
                              Object item2 = it.next();
                              Blaze blaze3 = (Blaze)item2;
                              double distSq2 = blaze3.distanceToSqr(armorStand.position());
                              if (Double.compare(distSq, distSq2) > 0) {
                                 item = item2;
                                 distSq = distSq2;
                              }
                           } while (it.hasNext());

                           obj = item;
                        }
                     }

                     obj = (Blaze)obj;
                     if ((Blaze)obj == null) {
                        return null;
                     }

                     Blaze blaze4 = (Blaze)obj;
                     return new BlazeSolverFeature.ShootableBlaze(blaze4, armorStand, index);
                  }
               }

               return null;
            }
         }
      }

      return null;
   }

   public static final Unit handleBlazeSolverAlt(boolean flag) {
      INSTANCE.updateBlazeSolverNow();
      return Unit.INSTANCE;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.handleBlazeSolverNow(false);
      this.updateBlazeSolver();
   }

   public static final boolean shouldBlazeSolverSafe() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 1;
   }

   public static void handleBlazeSolverFeature(BlazeSolverFeature blazeSolverFeature, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      blazeSolverFeature.handleBlazeSolverNow(flag);
   }

   public static final boolean isDungeonRoom(DungeonRoom dungeonRoom, ArmorStand armorStand) {
      return armorStand.isAlive() && !armorStand.isRemoved() && DungeonRoomCatalog.INSTANCE.resolveEntry(armorStand.blockPosition()) == dungeonRoom;
   }


   private Color getSecondBlazeColor() {
      return (Color)secondBlazeColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public static final boolean shouldBlazeSolverDirect() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   public static final boolean shouldBlazeSolverFast() {
      return !INSTANCE.getEnabled();
   }

   private Number getOutlineInnerThickness() {
      return (Number)outlineInnerThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   public static final boolean shouldBlazeSolverCached() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 1;
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return blazeSolverCategory;
   }









   private Number getOutlineThickness() {
      return (Number)outlineThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }



   private Number getEdgesWidth() {
      return (Number)edgesWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   private boolean getConnectingLines() {
      return (Boolean)connectingLinesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
   }

   public static final Number resolveAmount(BlazeSolverFeature blazeSolverFeature) {
      return blazeSolverFeature.getShotDelay();
   }

   public static final Number resolveAmountNow(BlazeSolverFeature blazeSolverFeature) {
      return blazeSolverFeature.getRetryDelay();
   }

   public static final boolean shouldBlazeSolverActive() {
      return !INSTANCE.getEnabled();
   }

   static {
FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Legit", "Silent"};
      autoModeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Auto Mode", null, strs, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverNext), ((kotlin.jvm.functions.Function1) number -> BlazeSolverFeature.handleBlazeSolver(KotlinReflectBridge.unboxInt(number))), 4, null
      );
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Bounding Box", "Outline", "Glow"};
      renderTypeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Render Type", null, strs2, ((kotlin.jvm.functions.Function0) BlazeSolverFeature::shouldBlazeSolverHelper), null, 36, null);
      Vec3[] vecs = new Vec3[]{
         Vec3.ZERO,
         new Vec3(0.0, 0.25, 0.0),
         new Vec3(0.0, -0.25, 0.0),
         new Vec3(0.2, 0.0, 0.0),
         new Vec3(-0.2, 0.0, 0.0),
         new Vec3(0.0, 0.0, 0.2),
         new Vec3(0.0, 0.0, -0.2)
      };
      ITEMS = CollectionsKt.listOf(vecs);
      BlockPos[] posArr = new BlockPos[]{new BlockPos(10, 94, 19), new BlockPos(22, 88, 17), new BlockPos(10, 112, 19), new BlockPos(20, 85, 11)};
      ACTIVE_ITEMS = CollectionsKt.listOf(posArr);
      BlockPos[] posArr2 = new BlockPos[]{
         new BlockPos(21, 57, 18),
         new BlockPos(9, 45, 18),
         new BlockPos(12, 61, 21),
         new BlockPos(20, 21, 19),
         new BlockPos(13, 50, 8),
         new BlockPos(24, 48, 17)
      };
      CURRENT_ITEMS = CollectionsKt.listOf(posArr2);
   }

   private Number getRetryDelay() {
      return (Number)retryDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final boolean shouldBlazeSolverNext() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   private void updateBlazeSolverNow() {
      handleBlazeSolverFeature(this, false, 1, null);
      primaryActive = false;
   }

   public static final boolean shouldBlazeSolverFallback() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   public static final boolean shouldBlazeSolverInternal() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getAutoMode() != 0;
   }

   private void handleText(String str) {
      primaryActive = true;
      handleBlazeSolverFeature(this, false, 1, null);
      NebulaChatLogger.processTextSecondary("Auto Blaze", str + ". Toggle Auto Blaze to retry.");
   }

   public static final boolean shouldBlazeSolverLocal() {
      return !INSTANCE.getEnabled() || !INSTANCE.getConnectingLines();
   }

   public static final List getItems() {
      return items;
   }

   private void handleBlazeSolverNow(boolean flag) {
      if (blazeAutoShooter != null) {
         BlazeSolverFeature.BlazeAutoShooter blazeAutoShooter2 = blazeAutoShooter;
         blazeAutoShooter = null;
         blazeAutoShooter2.resetSolver(flag);
      }
   }

   private Color getFirstBlazeColor() {
      return (Color)firstBlazeColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public static final boolean shouldBlazeSolverHelper() {
      return !INSTANCE.getEnabled();
   }

   private Color getThirdBlazeColor() {
      return (Color)thirdBlazeColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public static final Number resolveAmountSafe(BlazeSolverFeature blazeSolverFeature) {
      return blazeSolverFeature.getRotationDurationMultiplier();
   }

   public static final Unit handleBlazeSolverSafe(boolean flag) {
      if (!flag) {
         INSTANCE.updateBlazeSolver();
      }

      return Unit.INSTANCE;
   }

   private boolean getAuto() {
      return (Boolean)autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private DungeonRoom resolveAimState() {
      if (this.getEnabled()
         && DungeonBossPhaseTracker.INSTANCE.isActive()
         && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
         && MinecraftAccessor.getLevel() != null
         && MinecraftAccessor.getPlayer() != null) {
         if (!Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.HIGHER_BLAZE), true)
            && !Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.LOWER_BLAZE), true)) {
            DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
            if (dungeonRoom == null) {
               return null;
            } else {
               DungeonRoom dungeonRoom2 = dungeonRoom;
               if (!Objects.equals(dungeonRoom2.getData().getName(), DungeonPuzzleType.HIGHER_BLAZE.getLabel())
                  && !Objects.equals(dungeonRoom2.getData().getName(), DungeonPuzzleType.LOWER_BLAZE.getLabel())) {
                  return null;
               } else {
                  return dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.GREEN && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.CLEARED && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.FAILED
                     ? dungeonRoom2
                     : null;
               }
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private Color resolveColor(int idx) {
      return switch (idx) {
         case 0 -> this.getFirstBlazeColor();
         case 1 -> this.getSecondBlazeColor();
         default -> this.getThirdBlazeColor();
      };
   }

   public static final boolean shouldBlazeSolverStep() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 0;
   }

   @Subscribe
   public final void onPre(HandleKeybindsEvent.Pre pre) {
      if (aimState != null) {
         DungeonRoom dungeonRoom = aimState;
         if (roomTransform != null) {
            RoomTransform roomTransform2 = roomTransform;
            if (this.getAuto() && !primaryActive && !currentActive && !items.isEmpty() && this.resolveAimState() == dungeonRoom) {
               DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
               if (Objects.equals(unknown != null ? unknown.getRoomTransform() : null, roomTransform2)
                  && this.canDungeonRoom(dungeonRoom)
                  && MinecraftAccessor.getInstance().gui.screen() == null
                  && MinecraftAccessor.getInstance().gui.overlay() == null) {
                  if (!DungeonSwapQueue.INSTANCE.isEntry()
                     && !HotbarSwapManager.INSTANCE.isState()
                     && !MinecraftAccessor.getInstance().gameMode.isDestroying()
                     && !MinecraftAccessor.getPlayer().isHandsBusy()) {
                     if (blazeAutoShooter == null) {
                        Vec3 vec = MinecraftAccessor.getPlayer()
                           .position()
                           .add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer(), null, 1, null), 0.0);
                        Iterable iterable = this.collectItems(dungeonRoom);
                        boolean flag;
                        if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                           flag = true;
                        } else {
                           label121: {
                              for (Object item : iterable) {
                                 BlockPos pos = (BlockPos)item;
                                 if (Rotation.Companion.applyWithDefaults(
                                       Rotation.COMPANION, roomTransform2.localToWorldPos(pos), vec, false, 0.0, 0.0F, 28, null
                                    )
                                    != null) {
                                    flag = false;
                                    break label121;
                                 }
                              }

                              flag = true;
                           }
                        }

                        if (flag) {
                           return;
                        }

                        blazeAutoShooter = new BlazeSolverFeature.BlazeAutoShooter(dungeonRoom, roomTransform2);
                     }

                     if (blazeAutoShooter != null) {
                        blazeAutoShooter.saveOriginalHotbarSlot();
                     }

                     return;
                  }

                  return;
               }
            }
         }
      }
   }

   public static final boolean shouldBlazeSolverPass() {
      return !INSTANCE.getEnabled();
   }

   private boolean canDungeonRoomNow(DungeonRoom dungeonRoom, Vec3 vec) {
      double value = (double)dungeonRoom.getGridX() - 15.0;
      double value2 = (double)dungeonRoom.getGridX() + 17.0;
      double x = vec.x;
      if ((value <= x) && (x <= value2)) {
         value = (double)dungeonRoom.getGridZ() - 15.0;
         value2 = (double)dungeonRoom.getGridZ() + 17.0;
         x = vec.z;
         if ((value <= x) && (x <= value2)) {
            value = (double)MinecraftAccessor.getLevel().getMinY();
            value2 = (double)MinecraftAccessor.getLevel().getMaxY() + 1.0;
            x = vec.y;
            if ((value <= x) && (x <= value2)) {
               return true;
            }
         }
      }

      return false;
   }

   public static final boolean canProjectileTrace(BowTrajectorySolver.MultiTargetHit multiTargetHit) {
      return multiTargetHit.getTargetIndex() >= 0;
   }

   private List collectItems(BlockPos pos, Function1 callback, Function1 callback2) {
      ArrayDeque arrayDeque = new ArrayDeque();
      HashMap map = new HashMap();
      arrayDeque.addLast(pos);
      map.put(pos, pos);
      BlockPos pos2 = null;
      int idx = 0;

      while (!arrayDeque.isEmpty()) {
         BlockPos pos3 = (BlockPos)arrayDeque.removeFirst();
         int index = ((Number)callback2.invoke(pos3)).intValue();
         if (index > idx) {
            pos2 = pos3;
            idx = index;
         }

         for (BlockPos pos4 : ((Iterable<BlockPos>)((List)callback.invoke(pos3)))) {
            if (!map.containsKey(pos4)) {
               map.put(pos4, pos3);
               arrayDeque.addLast(pos4);
            }
         }
      }

      if (pos2 == null) {
         return null;
      } else {
         BlockPos pos5 = pos2;

         ArrayDeque arrayDeque2;
         for (arrayDeque2 = new ArrayDeque(); !Objects.equals(pos5, pos); pos5 = (BlockPos)MapsKt.getValue(map, pos5)) {
            arrayDeque2.addFirst(pos5);
         }

         return CollectionsKt.toList(arrayDeque2);
      }
   }

   public static final boolean shouldBlazeSolverDetail() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   public static final List collectItems(BlazeSolverFeature blazeSolverFeature, DungeonRoom dungeonRoom) {
      return blazeSolverFeature.collectItems(dungeonRoom);
   }

   public static final boolean shouldBlazeSolverCore() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldBlazeSolverMain() {
      return !INSTANCE.getEnabled();
   }

   public static final void handleBlazeSolverFeature(BlazeSolverFeature blazeSolverFeature, String str) {
      blazeSolverFeature.handleText(str);
   }

   private Number getLineWidth() {
      return (Number)lineWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
   }


   public static final boolean shouldBlazeSolverPrimary() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   public static final ShortbowBallisticsSolver.BallisticsQuery resolveArmorStandFilter(BlazeSolverFeature blazeSolverFeature, DungeonRoom dungeonRoom, BlazeSolverFeature.ShootableBlaze shootableBlaze, List list) {
      return blazeSolverFeature.resolveArmorStandFilter(dungeonRoom, shootableBlaze, list);
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      List list = this.collectItems();
      if (!list.isEmpty()) {
         Iterable iterable = list;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            BlazeSolverFeature.ShootableBlaze shootableBlaze = (BlazeSolverFeature.ShootableBlaze)item;
            list2.add(MobHeadTextureUtil.resolveBoundsForEntity(shootableBlaze.getEntity(), render3DEvent.getTickDelta()));
         }

         List list3 = (List)list2;
         if (this.getRenderType() == 0) {
            iterable = list3;
            int idx = 0;

            for (Object item2 : iterable) {
               int index = idx++;
               if (index < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               AABB bounds = (AABB)item2;
               Color color = INSTANCE.resolveColor(index);
               WorldRender3D.INSTANCE
                  .handleRenderDEvent(
                     render3DEvent,
                     bounds,
                     ColorUtil.withAlpha(color, color.getAlpha() / 4),
                     color,
                     INSTANCE.getEdgesWidth().doubleValue(),
                     !INSTANCE.getThroughWalls(),
                     !INSTANCE.getThroughWalls()
                  );
            }
         }

         if (this.getConnectingLines()) {
            iterable = list3;
            list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item3 : iterable) {
               AABB bounds2 = (AABB)item3;
               list2.add(bounds2.getCenter());
            }

            List list4 = (List)list2;
            iterable = CollectionsKt.getIndices(list3);
            list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            Iterator it = iterable.iterator();

            while (it.hasNext()) {
               int index2 = ((IntIterator)it).nextInt();
               list2.add(this.resolveColor(index2));
            }

            List list5 = (List)list2;
            WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, list4, list5, this.getLineWidth().doubleValue(), !this.getThroughWalls());
         }
      }
   }

   private List collectItems() {
      if (aimState == null) {
         return CollectionsKt.emptyList();
      } else {
         DungeonRoom dungeonRoom = aimState;
         if (this.resolveAimState() != dungeonRoom) {
            return CollectionsKt.emptyList();
         } else {
            Iterable iterable = items;
            Collection list = new ArrayList();

            for (Object item : iterable) {
               BlazeSolverFeature.ShootableBlaze shootableBlaze = (BlazeSolverFeature.ShootableBlaze)item;
               if (shootableBlaze.getEntity().isAlive() && !shootableBlaze.getEntity().isRemoved()) {
                  list.add(item);
               }
            }

            return CollectionsKt.take((List)list, 3);
         }
      }
   }

   private Rotation resolveRotation(DungeonRoom dungeonRoom, Vec3 vec, BlazeSolverFeature.ShootableBlaze shootableBlaze, List list, BowStats bowStats) {
      AABB boundingBox = shootableBlaze.getEntity().getBoundingBox();
      Iterable iterable = ITEMS;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         Vec3 vec2 = (Vec3)item;
         list2.add(boundingBox.getCenter().add(vec2.x * boundingBox.getXsize(), vec2.y * boundingBox.getYsize(), vec2.z * boundingBox.getZsize()));
      }

      List list3 = (List)list2;
      return ShortbowBallisticsSolver.INSTANCE.resolveRotation(vec, list3, bowStats, this.resolveArmorStandFilter(dungeonRoom, shootableBlaze, list));
   }

   public static final class ArmorStandFilter implements Function1 {
      public static final BlazeSolverFeature.ArmorStandFilter INSTANCE = new BlazeSolverFeature.ArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }

   public static final class BlazeAutoShooter extends ShortbowEtherwarpSolver {
      public final DungeonRoom aimState;
      public final List items;
      public final boolean active;
      public BlazeSolverFeature.BlazeAutoShooter.BlazeTargetShot blazeTargetShot;

      @Override
      public void logDebugMessage(String str) {
         BlazeSolverFeature.handleBlazeSolverFeature(BlazeSolverFeature.INSTANCE, str);
      }

      @Override
      public boolean isTargetValid(Object obj) {
         Blaze blaze = (Blaze)obj;
         return !blaze.isAlive() || blaze.isRemoved() || !MobHeadTextureUtil.matchesEntityAlt(blaze);
      }

      @Override
      public boolean isAutoModeEnabled() {
         return BlazeSolverFeature.resolveBlazeSolverFeature(BlazeSolverFeature.INSTANCE) == 0;
      }

      private List collectItems(BlockPos pos2, Vec3 vec, List list, BowStats bowStats) {
         Iterable indices = CollectionsKt.getIndices(list);
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(indices, 10));
         Iterator it = indices.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            list2.add(CollectionsKt.drop(list, idx));
         }

         List list3 = (List)list2;
         return BlazeSolverFeature.collectItems(
            BlazeSolverFeature.INSTANCE,
            pos2,
            ((kotlin.jvm.functions.Function1) pos -> BlazeSolverFeature.BlazeAutoShooter.collectItemsAlt(this, pos2, vec, (BlockPos) pos)),
            ((kotlin.jvm.functions.Function1) pos -> BlazeSolverFeature.BlazeAutoShooter.resolveBlazeAutoShooter(this, list3, pos2, vec, bowStats, (BlockPos) pos))
         );
      }

      @Override
      public double getAimSpeed() {
         return BlazeSolverFeature.resolveAmountSafe(BlazeSolverFeature.INSTANCE).doubleValue();
      }

      @Override
      public ShortbowEtherwarpSolver.SolverAction selectNextTarget(Vec3 vec, Set set) {
         Iterable items2 = BlazeSolverFeature.getItems();
         Collection list = new ArrayList();

         for (Object item : items2) {
            BlazeSolverFeature.ShootableBlaze shootableBlaze = (BlazeSolverFeature.ShootableBlaze)item;
            if (!set.contains(shootableBlaze.getEntity())) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         BlazeSolverFeature.ShootableBlaze shootableBlaze2 = (BlazeSolverFeature.ShootableBlaze)CollectionsKt.firstOrNull(list2);
         if (shootableBlaze2 == null) {
            return null;
         } else {
            BlazeSolverFeature.ShootableBlaze shootableBlaze3 = shootableBlaze2;
            BowStats heldBowType = this.getHeldBowType();
            if (heldBowType == null) {
               return new ShortbowEtherwarpSolver.SolverAction.AbortAction("No shortbow in your hotbar");
            } else {
               BowStats bowStats = heldBowType;
               BlockPos pos = BlockPos.containing(vec).below();
               Vec3 vec2 = vec.add(0.0, 1.62, 0.0);
               BlazeSolverFeature.BlazeAutoShooter.BlazeTargetShot blazeTargetShot2;
               if (this.blazeTargetShot != null) {
                  BlazeSolverFeature.BlazeAutoShooter.BlazeTargetShot blazeTargetShot3 = this.blazeTargetShot;
                  blazeTargetShot2 = blazeTargetShot3.getBlaze() == shootableBlaze3.getEntity() ? blazeTargetShot3 : null;
               } else {
                  blazeTargetShot2 = null;
               }

               BlazeSolverFeature.BlazeAutoShooter.BlazeTargetShot blazeTargetShot4 = blazeTargetShot2;
               if (blazeTargetShot4 != null) {
                  List list3 = CollectionsKt.drop(blazeTargetShot4.getItems(), blazeTargetShot4.getItems().indexOf(pos) + 1);
                  ShortbowEtherwarpSolver.SolverAction solverAction = list3.isEmpty()
                     ? this.resolveEntryComparator(vec2, shootableBlaze3, list2, bowStats)
                     : this.collectBlazeFilter((BlockPos)CollectionsKt.first(list3), vec);
                  if (solverAction != null) {
                     return solverAction;
                  }

                  this.blazeTargetShot = null;
               } else if (!this.canPosition(vec)) {
                  ShortbowEtherwarpSolver.SolverAction.ShootAction shootAction = this.resolveEntryComparator(vec2, shootableBlaze3, list2, bowStats);
                  if (shootAction != null) {
                     return shootAction;
                  }
               }

               List list4 = this.collectItems(pos, vec, list2, bowStats);
               if (list4 == null) {
                  return new ShortbowEtherwarpSolver.SolverAction.AbortAction("No reachable spot has a clear shot at the next blaze");
               } else {
                  List list5 = list4;
                  if (list5.isEmpty()) {
                     return null;
                  } else {
                     this.blazeTargetShot = new BlazeSolverFeature.BlazeAutoShooter.BlazeTargetShot(shootableBlaze3.getEntity(), list5);
                     return this.collectBlazeFilter((BlockPos)CollectionsKt.first(list5), vec);
                  }
               }
            }
         }
      }

      @Override
      public Object getCurrentTargetKey() {
         return this.getItems();
      }

      @Override
      public int getShootDelayMs() {
         return BlazeSolverFeature.resolveAmountNow(BlazeSolverFeature.INSTANCE).intValue();
      }

      public static final int resolveBlazeAutoShooter(BlazeSolverFeature.BlazeAutoShooter blazeAutoShooter2, List list, BlockPos pos, Vec3 vec, BowStats bowStats, BlockPos pos2) {
         Vec3 vec2 = collectPosition(pos, vec, pos2);
         int idx;
         if (blazeAutoShooter2.canPosition(vec2.subtract(0.0, 1.62, 0.0))) {
            idx = 0;
         } else {
            Iterable iterable = list;
            ArrayList list2 = new ArrayList();

            for (Object item : iterable) {
               List list3 = (List)item;
               if (BlazeSolverFeature.resolveRotation(
                     BlazeSolverFeature.INSTANCE, blazeAutoShooter2.aimState, vec2, (BlazeSolverFeature.ShootableBlaze)CollectionsKt.first(list3), list3, bowStats
                  )
                  == null) {
                  break;
               }

               list2.add(item);
            }

            idx = list2.size();
         }

         return idx;
      }

      private static final Vec3 resolvePosition(BlockPos pos, Vec3 vec, BlockPos pos2) {
         Vec3 vec2 = Objects.equals(pos2, pos) ? vec : WorldUtils.offsetFromCorner(pos2, 0.5, 1.0, 0.5);
         return vec2.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer(), vec2), 0.0);
      }

      private static final Vec3 collectPosition(BlockPos pos, Vec3 vec, BlockPos pos2) {
         return Objects.equals(pos2, pos) ? vec.add(0.0, 1.62, 0.0) : WorldUtils.offsetFromCorner(pos2, 0.5, 2.62, 0.5);
      }

      public BlazeAutoShooter(DungeonRoom aimState2, RoomTransform roomTransform2) {
         this.aimState = aimState2;
         Iterable iterable = BlazeSolverFeature.collectItems(BlazeSolverFeature.INSTANCE, this.aimState);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            list.add(roomTransform2.localToWorldPos(pos));
         }

         this.items = (List)list;
         this.active = Objects.equals(this.aimState.getData().getName(), DungeonPuzzleType.HIGHER_BLAZE.getLabel());
      }

      @Override
      public int getSwapDelayMs() {
         return BlazeSolverFeature.resolveAmount(BlazeSolverFeature.INSTANCE).intValue();
      }

      public static final List collectItemsAlt(BlazeSolverFeature.BlazeAutoShooter blazeAutoShooter2, BlockPos pos, Vec3 vec, BlockPos pos2) {
         Vec3 vec2 = resolvePosition(pos, vec, pos2);
         Iterable items2 = blazeAutoShooter2.items;
         Collection list = new ArrayList();

         for (Object item : items2) {
            BlockPos pos3 = (BlockPos)item;
            if (!Objects.equals(pos3, pos2)
               && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos3, vec2, false, 0.0, 0.0F, 28, null) != null) {
               list.add(item);
            }
         }

         return (List)list;
      }

      public List getItems() {
         Iterable items2 = BlazeSolverFeature.getItems();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));

         for (Object item : items2) {
            BlazeSolverFeature.ShootableBlaze shootableBlaze = (BlazeSolverFeature.ShootableBlaze)item;
            list.add(shootableBlaze.getEntity().getId());
         }

         return (List)list;
      }

      private ShortbowEtherwarpSolver.SolverAction.ShootAction resolveEntryComparator(Vec3 vec2, BlazeSolverFeature.ShootableBlaze shootableBlaze, List list, BowStats bowStats) {
         Rotation rotation2 = BlazeSolverFeature.resolveRotation(BlazeSolverFeature.INSTANCE, this.aimState, vec2, shootableBlaze, list, bowStats);
         if (rotation2 == null) {
            return null;
         } else {
            Rotation rotation3 = rotation2;
            return new ShortbowEtherwarpSolver.SolverAction.ShootAction(
               shootableBlaze.getEntity(), rotation3, vec2.distanceTo(shootableBlaze.getEntity().position()), ((kotlin.jvm.functions.Function2) (vec, rotation) -> BlazeSolverFeature.BlazeAutoShooter.hasBlazeAutoShooter(this, shootableBlaze, (Vec3) vec, (Rotation) rotation))
            );
         }
      }

      private boolean canPosition(Vec3 vec) {
         return this.active && vec.y <= 75.0;
      }

      private ShortbowEtherwarpSolver.SolverAction.EtherwarpAction collectBlazeFilter(BlockPos pos, Vec3 vec) {
         Vec3 vec2 = vec.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer(), vec), 0.0);
         Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, vec2, false, 0.0, 0.0F, 28, null);
         ShortbowEtherwarpSolver.SolverAction.EtherwarpAction etherwarpAction;
         if (rotation != null) {
            Rotation rotation2 = rotation;
            etherwarpAction = new ShortbowEtherwarpSolver.SolverAction.EtherwarpAction(pos, rotation2);
         } else {
            etherwarpAction = null;
         }

         return etherwarpAction;
      }

      public static final boolean hasBlazeAutoShooter(BlazeSolverFeature.BlazeAutoShooter blazeAutoShooter2, BlazeSolverFeature.ShootableBlaze shootableBlaze, Vec3 vec, Rotation rotation) {
         BowStats heldBowType = blazeAutoShooter2.getHeldBowType();
         return heldBowType != null
            && ShortbowBallisticsSolver.INSTANCE
               .canPosition(
                  vec, rotation, heldBowType, BlazeSolverFeature.resolveArmorStandFilter(BlazeSolverFeature.INSTANCE, blazeAutoShooter2.aimState, shootableBlaze, BlazeSolverFeature.getItems())
               );
      }

      public static final class BlazeTargetShot {
         public final Blaze blaze;
         public final List items;

         public BlazeTargetShot(Blaze blaze2, List items2) {
            this.blaze = blaze2;
            this.items = items2;
         }

         public final Blaze getBlaze() {
            return this.blaze;
         }

         public final List getItems() {
            return this.items;
         }
      }
   }

   public static final class ShootableBlaze {
      public final Blaze entity;
      public final ArmorStand stand;
      public final int maxHealth;

      public ShootableBlaze(Blaze entity2, ArmorStand stand2, int maxHealth2) {
         this.entity = entity2;
         this.stand = stand2;
         this.maxHealth = maxHealth2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BlazeSolverFeature.ShootableBlaze)) {
            return false;
         } else {
            BlazeSolverFeature.ShootableBlaze shootableBlaze = (BlazeSolverFeature.ShootableBlaze)other;
            if (!Objects.equals(this.entity, shootableBlaze.entity)) {
               return false;
            } else {
               return (Objects.equals(this.stand, shootableBlaze.stand)) && (this.maxHealth == shootableBlaze.maxHealth);
            }
         }
      }

      @Override
      public String toString() {
         int maxHealth2 = this.maxHealth;
         ArmorStand stand2 = this.stand;
         Blaze entity2 = this.entity;
         return "ShootableBlaze(entity=" + entity2 + ", stand=" + stand2 + ", maxHealth=" + maxHealth2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.entity.hashCode();
         idx = idx * 31 + this.stand.hashCode();
         return idx * 31 + Integer.hashCode(this.maxHealth);
      }

      public final Blaze getEntity() {
         return this.entity;
      }

      public final int getMaxHealth() {
         return this.maxHealth;
      }
   }

   public static final class BlazeFilter implements Function1 {
      public static final BlazeSolverFeature.BlazeFilter INSTANCE = new BlazeSolverFeature.BlazeFilter();

      public final Boolean canBlazeFilter(Object obj) {
         return obj instanceof Blaze;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canBlazeFilter(obj);
      }
   }



}
