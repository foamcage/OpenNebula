package zip.nebula.client.feature.dungeonsolvers.puzzle;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.time.DurationUnit;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.json.Json;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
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
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
public final class CreeperBeamSolverFeature implements FeatureBase {
   public static final CreeperBeamSolverFeature INSTANCE = new CreeperBeamSolverFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(CreeperBeamSolverFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(CreeperBeamSolverFeature.class, "auto", "getAuto()Z", 0),
         new PropertyReference1Impl(CreeperBeamSolverFeature.class, "autoMode", "getAutoMode()I", 0),
         new PropertyReference1Impl(CreeperBeamSolverFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CreeperBeamSolverFeature.class, "shotDelay", "getShotDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CreeperBeamSolverFeature.class, "retryDelay", "getRetryDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CreeperBeamSolverFeature.class, "connectingLines", "getConnectingLines()Z", 0),
         new PropertyReference1Impl(CreeperBeamSolverFeature.class, "lineWidth", "getLineWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CreeperBeamSolverFeature.class, "throughWalls", "getThroughWalls()Z", 0)
      };
   public static final SettingCategory creeperBeamSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Creeper Beam Solver", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Creeper Beam Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> CreeperBeamSolverFeature.handleBeamSolverNow(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Creeper Beam", null, ((kotlin.jvm.functions.Function0) CreeperBeamSolverFeature::shouldBeamSolverNow), ((kotlin.jvm.functions.Function1) boolVal -> CreeperBeamSolverFeature.handleBeamSolver(((java.lang.Boolean) boolVal).booleanValue())), 4, null
   );
   public static final DropdownSetting autoModeDelegate;
   public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, ((kotlin.jvm.functions.Function0) CreeperBeamSolverFeature::shouldBeamSolver), null, 324, null
   );
   public static final SliderSetting shotDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 500, "Shot Delay", null, 150, 1000, 0, null, ((kotlin.jvm.functions.Function0) CreeperBeamSolverFeature::shouldBeamSolverFast), null, 356, null
   );
   public static final SliderSetting retryDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1000, "Retry Delay", null, 500, 3000, 0, null, ((kotlin.jvm.functions.Function0) CreeperBeamSolverFeature::shouldBeamSolverSafe), null, 356, null
   );
   public static final ToggleSetting connectingLinesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Connecting Lines", null, ((kotlin.jvm.functions.Function0) CreeperBeamSolverFeature::shouldBeamSolverDirect), null, 20, null
   );
   public static final SliderSetting lineWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.0, "Line Width", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) CreeperBeamSolverFeature::shouldBeamSolverNext), null, 324, null
   );
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) CreeperBeamSolverFeature::shouldBeamSolverCached), null, 20, null
   );
   public static final List ITEMS;
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) CreeperBeamSolverFeature::collectItemsNow));
   public static final List ACTIVE_ITEMS;
   public static final List CURRENT_ITEMS;
   public static DungeonRoom aimState;
   public static RoomTransform roomTransform;
   public static List items;
   public static List activeItems;
   public static final Set TRACKED_SET;
   public static CreeperBeamSolverFeature.BeamAutoShooter beamAutoShooter;
   public static boolean active;

   public static final boolean shouldBeamSolver() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getAutoMode() != 0;
   }

   public static final boolean shouldBeamSolverNow() {
      return !INSTANCE.getEnabled();
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private void handleText(String str) {
      active = true;
      handleCreeperBeamSolverFeature(this, false, 1, null);
      NebulaChatLogger.processTextSecondary("Auto Creeper Beam", str + ". Toggle Auto Creeper Beam to retry.");
   }

   public static final Unit handleBeamSolver(boolean flag) {
      INSTANCE.updateBeamSolver();
      return Unit.INSTANCE;
   }

   public static final boolean shouldBeamSolverSafe() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   public static final List getActiveItems() {
      return activeItems;
   }

   public static final Set collectTrackedSet(CreeperBeamSolverFeature creeperBeamSolverFeature) {
      return creeperBeamSolverFeature.collectTrackedSet();
   }

   private boolean canBlock(Block block) {
      return Objects.equals(block, Blocks.PRISMARINE) || Objects.equals(block, Blocks.SEA_LANTERN);
   }

   public static final boolean canCreeperBeamSolverFeature(CreeperBeamSolverFeature creeperBeamSolverFeature, DungeonRoom dungeonRoom, Vec3 vec) {
      return creeperBeamSolverFeature.canDungeonRoom(dungeonRoom, vec);
   }

   public static final Number resolveAmount(CreeperBeamSolverFeature creeperBeamSolverFeature) {
      return creeperBeamSolverFeature.getShotDelay();
   }

   public static final List getCURRENT_ITEMS() {
      return CURRENT_ITEMS;
   }


   public static final Unit handleBeamSolverNow(boolean flag) {
      if (!flag) {
         INSTANCE.updateBeamSolverNow();
      }

      return Unit.INSTANCE;
   }

   private DungeonRoom resolveAimState() {
      if (this.getEnabled()
         && DungeonBossPhaseTracker.INSTANCE.isActive()
         && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
         && MinecraftAccessor.getLevel() != null
         && MinecraftAccessor.getPlayer() != null) {
         if (Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.CREEPER_BEAMS), true)) {
            return null;
         } else {
            DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
            if (dungeonRoom == null) {
               return null;
            } else {
               DungeonRoom dungeonRoom2 = dungeonRoom;
               if (!Objects.equals(dungeonRoom2.getData().getName(), DungeonPuzzleType.CREEPER_BEAMS.getLabel())) {
                  return null;
               } else {
                  return dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.GREEN && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.CLEARED && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.FAILED
                     ? dungeonRoom2
                     : null;
               }
            }
         }
      } else {
         return null;
      }
   }

   private void handleBeamSolverSafe(boolean flag) {
      if (beamAutoShooter != null) {
         CreeperBeamSolverFeature.BeamAutoShooter beamAutoShooter2 = beamAutoShooter;
         beamAutoShooter = null;
         beamAutoShooter2.resetSolver(flag);
      }
   }

   private boolean getAuto() {
      return (Boolean)autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }




   private void updateBeamSolver() {
      handleCreeperBeamSolverFeature(this, false, 1, null);
      active = false;
   }

   private boolean getConnectingLines() {
      return (Boolean)connectingLinesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private Number getShotDelay() {
      return (Number)shotDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final void handleCreeperBeamSolverFeature(CreeperBeamSolverFeature creeperBeamSolverFeature, String str) {
      creeperBeamSolverFeature.handleText(str);
   }

   public static final boolean shouldBeamSolverDirect() {
      return !INSTANCE.getEnabled();
   }

   private List collectItems() {
      Lazy lazy = lazyValue;
      return (List)lazy.getValue();
   }

   public static void handleCreeperBeamSolverFeature(CreeperBeamSolverFeature creeperBeamSolverFeature, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      creeperBeamSolverFeature.handleBeamSolverSafe(flag);
   }

   private int getAutoMode() {
      return ((Number)autoModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      DungeonRoom dungeonRoom = this.resolveAimState();
      if (dungeonRoom == null) {
         this.updateBeamSolverNow();
      } else {
         DungeonRoom dungeonRoom2 = dungeonRoom;
         DungeonRoomNameUtil unknown = dungeonRoom2.getUnknown();
         if (unknown != null) {
            RoomTransform roomTransform2 = unknown.getRoomTransform();
            if (roomTransform2 != null) {
               RoomTransform roomTransform3 = roomTransform2;
               if (aimState != dungeonRoom2 || !Objects.equals(roomTransform, roomTransform3)) {
                  this.updateBeamSolverNow();
                  aimState = dungeonRoom2;
                  roomTransform = roomTransform3;
                  Iterable iterable = this.collectItems();
                  Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

                  for (Object item : iterable) {
                     CreeperBeamSolverFeature.BeamPair beamPair = (CreeperBeamSolverFeature.BeamPair)item;
                     list.add(
                        CreeperBeamSolverFeature.BeamPair.copyWithDefaults(
                           beamPair, roomTransform3.localToWorldPos(beamPair.getFirst()), roomTransform3.localToWorldPos(beamPair.getSecond()), null, 4, null
                        )
                     );
                  }

                  items = (List)list;
               }

               if (!this.canDungeonRoom(dungeonRoom2)) {
                  activeItems = CollectionsKt.emptyList();
                  handleCreeperBeamSolverFeature(this, false, 1, null);
                  return;
               }

               Iterable iterable2 = items;
               Collection list2 = new ArrayList();

               for (Object item2 : iterable2) {
                  CreeperBeamSolverFeature.BeamPair beamPair2 = (CreeperBeamSolverFeature.BeamPair)item2;
                  Block block = WorldUtils.getLoadedBlockState(beamPair2.getFirst()).getBlock();
                  Block block2 = WorldUtils.getLoadedBlockState(beamPair2.getSecond()).getBlock();
                  if (INSTANCE.canBlock(block)
                     && INSTANCE.canBlock(block2)
                     && (Objects.equals(block, Blocks.SEA_LANTERN) || Objects.equals(block2, Blocks.SEA_LANTERN))) {
                     list2.add(item2);
                  }
               }

               activeItems = (List)list2;
               if (beamAutoShooter != null) {
                  beamAutoShooter.clearExpiredTarget();
               }

               if (beamAutoShooter != null) {
                  beamAutoShooter.updateAutoShooter();
               }

               if (!this.getAuto() || active || activeItems.isEmpty()) {
                  handleCreeperBeamSolverFeature(this, false, 1, null);
               }

               if (MinecraftAccessor.getInstance().gui.screen() != null || MinecraftAccessor.getInstance().gui.overlay() != null) {
                  if (beamAutoShooter != null) {
                     ShortbowEtherwarpSolver.releaseControlsDefault(beamAutoShooter, false, 1, null);
                  }
               }

               return;
            }
         }

         this.updateBeamSolverNow();
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.handleBeamSolverSafe(false);
      this.updateBeamSolverNow();
   }

   private boolean canDungeonRoom(DungeonRoom dungeonRoom, Vec3 vec) {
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


   public static final boolean shouldBeamSolverFast() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   private boolean canDungeonRoom(DungeonRoom dungeonRoom) {
      int idx = dungeonRoom.getGridX() - 15 >> 4;
      int index = dungeonRoom.getGridX() + 15 >> 4;
      for (; idx <= index; idx++) {
            int index2 = dungeonRoom.getGridZ() - 15 >> 4;
            int index3 = dungeonRoom.getGridZ() + 15 >> 4;
            for (; index2 <= index3; index2++) {
                  if (!DungeonRoomCatalog.INSTANCE.canHandleCount(idx << 4, index2 << 4)) {
                     return false;
                  }

            }

      }

      return true;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return creeperBeamSolverCategory;
   }











   public static final boolean shouldBeamSolverCached() {
      return !INSTANCE.getEnabled();
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final Unit handleBeamSolverAlt(int idx) {
      INSTANCE.updateBeamSolver();
      return Unit.INSTANCE;
   }

   static {
FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Legit", "Silent"};
      autoModeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Auto Mode", null, strs, ((kotlin.jvm.functions.Function0) CreeperBeamSolverFeature::shouldBeamSolverActive), ((kotlin.jvm.functions.Function1) number -> CreeperBeamSolverFeature.handleBeamSolverAlt(KotlinReflectBridge.unboxInt(number))), 4, null
      );
      Color[] colors = new Color[]{
         new Color(255, 170, 0),
         new Color(85, 255, 85),
         new Color(255, 85, 255),
         new Color(0, 170, 170),
         new Color(255, 255, 85),
         new Color(170, 0, 0),
         Color.WHITE,
         new Color(170, 0, 170)
      };
      ITEMS = CollectionsKt.listOf(colors);
      Vec3[] vecs = new Vec3[]{
         Vec3.ZERO,
         new Vec3(0.25, 0.0, 0.0),
         new Vec3(-0.25, 0.0, 0.0),
         new Vec3(0.0, 0.25, 0.0),
         new Vec3(0.0, -0.25, 0.0),
         new Vec3(0.0, 0.0, 0.25),
         new Vec3(0.0, 0.0, -0.25)
      };
      ACTIVE_ITEMS = CollectionsKt.listOf(vecs);
      Iterable intRange = new IntRange(14, 16);
      Collection list = new ArrayList();
      Iterator it = intRange.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         int index = idx;
         Iterable intRange2 = new IntRange(14, 16);
         Collection list2 = new ArrayList();

         for (Object item : intRange2) {
            int offset = ((Number)item).intValue();
            if (index != 15 || offset != 15) {
               list2.add(item);
            }
         }

         intRange2 = (List)list2;
         list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange2, 10));

         for (Object item2 : intRange2) {
            int step = ((Number)item2).intValue();
            list2.add(new BlockPos(index, 74, step));
         }

         Iterable iterable = (List)list2;
         CollectionsKt.addAll(list, iterable);
      }

      CURRENT_ITEMS = (List)list;
      items = CollectionsKt.emptyList();
      activeItems = CollectionsKt.emptyList();
      TRACKED_SET = new LinkedHashSet();
   }

   private Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final List collectItemsNow() {
      List list = null;

      Object obj;
      try {
         InputStream inputStream = ((Resource)MinecraftAccessor.getInstance()
               .getResourceManager()
               .getResource(NebulaRuntime.resolveNebula("dungeons/creeper-beams-solutions.json"))
               .get())
            .open();
         Charset UTF_8 = Charsets.UTF_8;
         Reader inputStreamReader = new InputStreamReader(inputStream, UTF_8);
         short mask = 8192;
         Closeable closeable = inputStreamReader instanceof BufferedReader ? (BufferedReader)inputStreamReader : new BufferedReader(inputStreamReader, mask);
         Throwable ex = null;

         try {
            BufferedReader bufferedReader = (BufferedReader)closeable;
            Json json = NebulaRuntime.getJSON();
            String str = TextStreamsKt.readText(bufferedReader);
            json.getSerializersModule();
            list = (List)json.decodeFromString(new ArrayListSerializer(new ArrayListSerializer(IntSerializer.INSTANCE)), str);
         } catch (Throwable throwable) {
            ex = throwable;
            throw throwable;
         } finally {
            CloseableKt.closeFinally(closeable, ex);
         }

         Iterable iterable = list;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
         int idx = 0;

         for (Object item : iterable) {
            int index = idx++;
            if (index < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            List list3 = (List)item;
            if (list3.size() != 6) {
               String text = "A beam pair must contain two block positions";
               throw new IllegalArgumentException(text.toString());
            }

            list2.add(
               new CreeperBeamSolverFeature.BeamPair(
                  new BlockPos(((Number)list3.get(0)).intValue(), ((Number)list3.get(1)).intValue(), ((Number)list3.get(2)).intValue()),
                  new BlockPos(((Number)list3.get(3)).intValue(), ((Number)list3.get(4)).intValue(), ((Number)list3.get(5)).intValue()),
                  (Color)ITEMS.get(index % ITEMS.size())
               )
            );
         }

         obj = KotlinResultUtils.of((List)list2);
      } catch (Throwable throwable2) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
      }

      Throwable ex2 = KotlinResultUtils.exceptionOrNull(obj);
      Object resultVal;
      if (ex2 == null) {
         resultVal = obj;
      } else {
         obj = ex2;
         NebulaClient.INSTANCE.getLOGGER().error("Error loading Creeper Beam solutions.", (Throwable)obj);
         resultVal = CollectionsKt.emptyList();
      }

      return (List)resultVal;
   }

   public static final Number resolveAmountNow(CreeperBeamSolverFeature creeperBeamSolverFeature) {
      return creeperBeamSolverFeature.getRetryDelay();
   }

   private Number getRetryDelay() {
      return (Number)retryDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final List getACTIVE_ITEMS() {
      return ACTIVE_ITEMS;
   }

   private Number getLineWidth() {
      return (Number)lineWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   @Subscribe
   public final void onPre(HandleKeybindsEvent.Pre pre) {
      if (aimState != null) {
         DungeonRoom dungeonRoom = aimState;
         if (this.getAuto() && !active && this.resolveAimState() == dungeonRoom) {
            DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
            if (Objects.equals(unknown != null ? unknown.getRoomTransform() : null, roomTransform)
               && this.canDungeonRoom(dungeonRoom)
               && MinecraftAccessor.getInstance().gui.screen() == null
               && MinecraftAccessor.getInstance().gui.overlay() == null) {
               if (!activeItems.isEmpty()
                  && !DungeonSwapQueue.INSTANCE.isEntry()
                  && !HotbarSwapManager.INSTANCE.isState()
                  && !MinecraftAccessor.getInstance().gameMode.isDestroying()
                  && !MinecraftAccessor.getPlayer().isHandsBusy()) {
                  if (beamAutoShooter != null || MinecraftAccessor.getPlayer().getY() == 75.0 && MinecraftAccessor.getPlayer().onGround()) {
                     CreeperBeamSolverFeature.BeamAutoShooter beamAutoShooter2 = beamAutoShooter;
                     if (beamAutoShooter == null) {
                        CreeperBeamSolverFeature.BeamAutoShooter beamAutoShooter3 = new CreeperBeamSolverFeature.BeamAutoShooter(dungeonRoom, roomTransform);
                        beamAutoShooter = beamAutoShooter3;
                        beamAutoShooter2 = beamAutoShooter3;
                     }

                     CreeperBeamSolverFeature.BeamAutoShooter beamAutoShooter4 = beamAutoShooter2;
                     beamAutoShooter4.saveOriginalHotbarSlot();
                     return;
                  }

                  return;
               }

               return;
            }
         }
      }
   }

   public static final boolean shouldBeamSolverActive() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (aimState != null) {
         DungeonRoom dungeonRoom = aimState;
         if (this.resolveAimState() == dungeonRoom) {
            DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
            if (Objects.equals(unknown != null ? unknown.getRoomTransform() : null, roomTransform) && this.canDungeonRoom(dungeonRoom)) {
               for (CreeperBeamSolverFeature.BeamPair beamPair : ((Iterable<CreeperBeamSolverFeature.BeamPair>)(activeItems))) {
                  BlockPos firstComponent = beamPair.getFirstComponent();
                  BlockPos secondComponent = beamPair.getSecondComponent();
                  Color color = beamPair.getColor();
                  BlockPos[] posArr = new BlockPos[]{firstComponent, secondComponent};

                  for (BlockPos pos : CollectionsKt.listOf(posArr)) {
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        new AABB(pos),
                        ColorUtil.withAlpha(color, 80),
                        color,
                        0.0,
                        !this.getThroughWalls(),
                        !this.getThroughWalls(),
                        8,
                        null
                     );
                  }

                  if (this.getConnectingLines()) {
                     WorldRender3D.INSTANCE
                        .handleRenderDEventExtra(
                           render3DEvent,
                           WorldUtils.centerOf(firstComponent),
                           WorldUtils.centerOf(secondComponent),
                           color,
                           this.getLineWidth().doubleValue(),
                           !this.getThroughWalls()
                        );
                  }
               }

               return;
            }
         }
      }
   }

   private Set collectTrackedSet() {
      Iterable iterable = activeItems;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         CreeperBeamSolverFeature.BeamPair beamPair = (CreeperBeamSolverFeature.BeamPair)item;
         BlockPos[] posArr = new BlockPos[]{beamPair.getFirst(), beamPair.getSecond()};
         Iterable iterable2 = CollectionsKt.listOf(posArr);
         CollectionsKt.addAll(list, iterable2);
      }

      iterable = (List)list;
      list = new ArrayList();

      for (Object item2 : iterable) {
         BlockPos pos = (BlockPos)item2;
         if (Objects.equals(WorldUtils.getLoadedBlockState(pos).getBlock(), Blocks.SEA_LANTERN)) {
            list.add(item2);
         }
      }

      return CollectionsKt.toSet((List)list);
   }

   private void updateBeamSolverNow() {
      this.updateBeamSolver();
      aimState = null;
      roomTransform = null;
      items = CollectionsKt.emptyList();
      activeItems = CollectionsKt.emptyList();
      TRACKED_SET.clear();
   }

   public static final Number resolveAmountSafe(CreeperBeamSolverFeature creeperBeamSolverFeature) {
      return creeperBeamSolverFeature.getRotationDurationMultiplier();
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      if (this.resolveAimState() == aimState && aimState != null) {
         RoomTransform roomTransform2;
         label35: {
            if (aimState != null) {
               DungeonRoomNameUtil unknown = aimState.getUnknown();
               if (unknown != null) {
                  roomTransform2 = unknown.getRoomTransform();
                  break label35;
               }
            }

            roomTransform2 = null;
         }

         if (Objects.equals(roomTransform2, roomTransform)) {
            Packet packet = post.getPacket();
            switch ((Object) (packet)) {
               case ClientboundSoundPacket _ -> {
      if (beamAutoShooter != null) {
                     beamAutoShooter.setClientboundSoundPacket((ClientboundSoundPacket)packet);
                  }
               }
               case ClientboundPlayerPositionPacket _ -> {
      if (beamAutoShooter != null) {
                     beamAutoShooter.validateCurrentAim();
                  }
               }
               case null, default -> {}
            }

            return;
         }
      }
   }

   public static final int resolveCreeperBeamSolverFeature(CreeperBeamSolverFeature creeperBeamSolverFeature) {
      return creeperBeamSolverFeature.getAutoMode();
   }

   public static final Set getTRACKED_SET() {
      return TRACKED_SET;
   }


   public static final boolean shouldBeamSolverNext() {
      return !INSTANCE.getEnabled() || !INSTANCE.getConnectingLines();
   }

   public static final class BeamPair {
      public final BlockPos first;
      public final BlockPos second;
      public final Color color;

      public BeamPair(BlockPos first2, BlockPos second2, Color color2) {
         this.first = first2;
         this.second = second2;
         this.color = color2;
      }

      public final BlockPos getFirst() {
         return this.first;
      }

      public final BlockPos getSecond() {
         return this.second;
      }

      public final BlockPos getFirstComponent() {
         return this.first;
      }

      public final BlockPos getSecondComponent() {
         return this.second;
      }

      public final Color getColor() {
         return this.color;
      }

      public final CreeperBeamSolverFeature.BeamPair resolveBeamPair(BlockPos pos, BlockPos pos2, Color color2) {
         return new CreeperBeamSolverFeature.BeamPair(pos, pos2, color2);
      }

      public static CreeperBeamSolverFeature.BeamPair copyWithDefaults(CreeperBeamSolverFeature.BeamPair beamPair, BlockPos pos, BlockPos pos2, Color color2, int idx, Object obj) {
         if ((idx & 1) != 0) {
            pos = beamPair.first;
         }

         if ((idx & 2) != 0) {
            pos2 = beamPair.second;
         }

         if ((idx & 4) != 0) {
            color2 = beamPair.color;
         }

         return beamPair.resolveBeamPair(pos, pos2, color2);
      }

      @Override
      public String toString() {
         Color color2 = this.color;
         BlockPos second2 = this.second;
         BlockPos first2 = this.first;
         return "BeamPair(first=" + first2 + ", second=" + second2 + ", color=" + color2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.first.hashCode();
         idx = idx * 31 + this.second.hashCode();
         return idx * 31 + this.color.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CreeperBeamSolverFeature.BeamPair)) {
            return false;
         } else {
            CreeperBeamSolverFeature.BeamPair beamPair = (CreeperBeamSolverFeature.BeamPair)other;
            if (!Objects.equals(this.first, beamPair.first)) {
               return false;
            } else {
               return (Objects.equals(this.second, beamPair.second)) && (Objects.equals(this.color, beamPair.color));
            }
         }
      }
   }

   public static final class BeamAutoShooter extends ShortbowEtherwarpSolver {
      public final DungeonRoom aimState;
      public final List items;
      public CreeperBeamSolverFeature.BeamPair beamPair;
      public BlockPos targetPos;

      @Override
      public void logDebugMessage(String str) {
         CreeperBeamSolverFeature.handleCreeperBeamSolverFeature(CreeperBeamSolverFeature.INSTANCE, str);
      }

      public static final boolean hasBeamAutoShooter(CreeperBeamSolverFeature.BeamAutoShooter beamAutoShooter2, BlockPos pos, Vec3 vec, Rotation rotation) {
         BowStats heldBowType = beamAutoShooter2.getHeldBowType();
         return heldBowType != null
            && ShortbowBallisticsSolver.INSTANCE.canPosition(vec, rotation, heldBowType, beamAutoShooter2.resolveBeamPair(pos, CreeperBeamSolverFeature.collectTrackedSet(CreeperBeamSolverFeature.INSTANCE)));
      }

      public final void updateAutoShooter() {
         if (this.beamPair != null) {
            CreeperBeamSolverFeature.BeamPair beamPair2 = this.beamPair;
            if (this.canBlockPos(beamPair2.getFirst()) && this.canBlockPos(beamPair2.getSecond())) {
               this.updateAutoShooterNow();
            } else if (!CreeperBeamSolverFeature.getActiveItems().contains(beamPair2)) {
               CreeperBeamSolverFeature.handleCreeperBeamSolverFeature(CreeperBeamSolverFeature.INSTANCE, "The active beam blocks are no longer available");
            }
         }
      }

      @Override
      public boolean isTargetValid(Object obj) {
         BlockPos pos = (BlockPos)obj;
         Iterable tracked_set = CreeperBeamSolverFeature.getTRACKED_SET();
         boolean flag;
         if (tracked_set instanceof Collection && ((Collection)tracked_set).isEmpty()) {
            flag = false;
         } else {
            Iterator it = tracked_set.iterator();

            flag = false;
            while (it.hasNext()) {

               Object item = it.next();
               CreeperBeamSolverFeature.BeamPair beamPair2 = (CreeperBeamSolverFeature.BeamPair)item;
               if (Objects.equals(pos, beamPair2.getFirst()) || Objects.equals(pos, beamPair2.getSecond())) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         } else if (this.beamPair == null) {
            return false;
         } else {
            CreeperBeamSolverFeature.BeamPair beamPair3 = this.beamPair;
            return this.canBlockPos(pos)
               && (
                  this.targetPos != null
                     || Objects.equals(WorldUtils.getLoadedBlockState(this.resolveBlockPos(beamPair3, pos)).getBlock(), Blocks.SEA_LANTERN)
               );
         }
      }

      @Override
      public boolean isAutoModeEnabled() {
         return CreeperBeamSolverFeature.resolveCreeperBeamSolverFeature(CreeperBeamSolverFeature.INSTANCE) == 0;
      }

      public static final boolean canBlockPos(BlockPos pos, BowTrajectorySolver.MultiTargetHit multiTargetHit) {
         return Objects.equals(multiTargetHit.getHitBlock(), pos);
      }

      @Override
      public double getAimSpeed() {
         return CreeperBeamSolverFeature.resolveAmountSafe(CreeperBeamSolverFeature.INSTANCE).doubleValue();
      }

      public static final boolean canBeamAutoShooter(CreeperBeamSolverFeature.BeamAutoShooter beamAutoShooter2, Vec3 vec) {
         return CreeperBeamSolverFeature.canCreeperBeamSolverFeature(CreeperBeamSolverFeature.INSTANCE, beamAutoShooter2.aimState, vec);
      }

      @Override
      public ShortbowEtherwarpSolver.SolverAction selectNextTarget(Vec3 vec, Set set) {
         CreeperBeamSolverFeature.BeamPair beamPair2 = null;
         beamPair2 = this.beamPair;
         BlockPos targetPos2 = this.targetPos;
         CreeperBeamSolverFeature.BeamPair beamPair3 = null;
         if (beamPair2 != null) {
            Set set2 = SetsKt.setOfNotNull(targetPos2);
            Iterable iterable = set;
            Set set3 = set2;
            Collection list = new ArrayList();

            for (Object item : iterable) {
               if (Objects.equals(item, beamPair2.getFirst()) || Objects.equals(item, beamPair2.getSecond())) {
                  list.add(item);
               }
            }

            iterable = (List)list;
            list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item2 : iterable) {
               list.add((BlockPos)item2);
            }

            Set set4 = SetsKt.plus(set3, (List)list);
            if (set4.contains(beamPair2.getFirst()) && set4.contains(beamPair2.getSecond())) {
               beamPair3 = beamPair2;
               beamPair2 = null;
               targetPos2 = null;
            } else {
               targetPos2 = (BlockPos)CollectionsKt.firstOrNull(set4);
            }
         }

         if (beamPair2 == null) {
            Iterable activeItems2 = CreeperBeamSolverFeature.getActiveItems();
            Iterator it = activeItems2.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {

               Object item5 = it.next();
               CreeperBeamSolverFeature.BeamPair beamPair4 = (CreeperBeamSolverFeature.BeamPair)item5;
               if (!CreeperBeamSolverFeature.getTRACKED_SET().contains(beamPair4)
                  && !Objects.equals(beamPair4, beamPair3)
                  && Objects.equals(WorldUtils.getLoadedBlockState(beamPair4.getFirst()).getBlock(), Blocks.SEA_LANTERN)
                  && Objects.equals(WorldUtils.getLoadedBlockState(beamPair4.getSecond()).getBlock(), Blocks.SEA_LANTERN)) {
                  obj = item5;
                  break;
               }
            }

            obj = (CreeperBeamSolverFeature.BeamPair)obj;
            if ((CreeperBeamSolverFeature.BeamPair)obj == null) {
               return null;
            }

            beamPair2 = (CreeperBeamSolverFeature.BeamPair)obj;
            if (set.isEmpty()) {
               this.beamPair = beamPair2;
            }
         }

         BowStats heldBowType = this.getHeldBowType();
         if (heldBowType == null) {
            return new ShortbowEtherwarpSolver.SolverAction.AbortAction("No shortbow in your hotbar");
         } else {
            BowStats bowStats = heldBowType;
            Set set5 = CreeperBeamSolverFeature.collectTrackedSet(CreeperBeamSolverFeature.INSTANCE);
            Iterable iterable2 = set;
            Set set6 = set5;
            Collection list2 = new ArrayList();

            for (Object item3 : iterable2) {
               if (item3 instanceof BlockPos) {
                  list2.add(item3);
               }
            }

            Set set7 = SetsKt.minus(set6, CollectionsKt.toSet((List)list2));
            List list3;
            if (targetPos2 == null) {
               BlockPos[] posArr = new BlockPos[]{beamPair2.getFirst(), beamPair2.getSecond()};
               list3 = CollectionsKt.listOf(posArr);
            } else {
               list3 = CollectionsKt.listOf(this.resolveBlockPos(beamPair2, targetPos2));
            }

            List list4 = list3;
            Iterable items2 = this.items;
            boolean matched;
            if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
               matched = false;
            } else {
               Iterator it2 = items2.iterator();

               matched = false;
               while (it2.hasNext()) {

                  Object item6 = it2.next();
                  BlockPos pos = (BlockPos)item6;
                  if (ShortbowEtherwarpSolver.COMPANION.isStandingOnBlock(vec, pos)) {
                     matched = true;
                     break;
                  }
               }
            }

            if (matched) {
               Vec3 vec2 = vec.add(0.0, 1.62, 0.0);

               for (BlockPos pos2 : ((Iterable<BlockPos>)(list4))) {
                  ShortbowEtherwarpSolver.SolverAction.ShootAction shootAction = this.resolveComponent(vec2, pos2, set7, bowStats);
                  if (shootAction != null) {
                     return shootAction;
                  }
               }
            }

            Vec3 vec3 = vec.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer(), vec), 0.0);
            Iterable items3 = this.items;
            Collection list5 = new ArrayList();

            for (Object item4 : items3) {
               BlockPos pos3 = (BlockPos)item4;
               if (!ShortbowEtherwarpSolver.COMPANION.isStandingOnBlock(vec, pos3) && !WorldUtils.getLoadedBlockState(pos3).isAir()) {
                  list5.add(item4);
               }
            }

            Iterable iterable3 = (List)list5;
            List list6 = CollectionsKt.sortedWith(iterable3, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            BlockPos cmpPos = (BlockPos)_cmpA1;
            Comparable cmpComparable = (vec).distanceToSqr(WorldUtils.centerOf(cmpPos));
            cmpPos = (BlockPos)_cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, (vec).distanceToSqr(WorldUtils.centerOf(cmpPos)));
         }));

            for (BlockPos pos4 : ((Iterable<BlockPos>)(list4))) {
               for (BlockPos pos5 : ((Iterable<BlockPos>)(list6))) {
                  if (this.resolveRotation(WorldUtils.offsetFromCorner(pos5, 0.5, 2.62, 0.5), pos4, set7, bowStats) != null) {
                     Rotation rotation = Rotation.Companion.applyWithDefaults(
                        Rotation.COMPANION, pos5, vec3, false, 0.0, 0.0F, 28, null
                     );
                     if (rotation != null) {
                        return new ShortbowEtherwarpSolver.SolverAction.EtherwarpAction(pos5, rotation);
                     }
                  }
               }
            }

            return new ShortbowEtherwarpSolver.SolverAction.AbortAction("No platform spot to etherwarp to has a clear shot");
         }
      }

      private ShortbowBallisticsSolver.BallisticsQuery resolveBeamPair(BlockPos pos, Set set) {
         AABB bounds = new AABB(
            (double)this.aimState.getGridX() - 15.0,
            (double)MinecraftAccessor.getLevel().getMinY(),
            (double)this.aimState.getGridZ() - 15.0,
            (double)this.aimState.getGridX() + 17.0,
            (double)MinecraftAccessor.getLevel().getMaxY() + 1.0,
            (double)this.aimState.getGridZ() + 17.0
         );
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         List list = SequencesKt.toList(
            SequencesKt.map(
               SequencesKt.filter(SequencesKt.filter(sequence, CreeperBeamSolverFeature.BeamAutoShooter.CreeperFilter.INSTANCE), ((kotlin.jvm.functions.Function1) creeper -> CreeperBeamSolverFeature.BeamAutoShooter.canCreeper((Creeper) creeper))),
               ((kotlin.jvm.functions.Function1) creeper -> CreeperBeamSolverFeature.BeamAutoShooter.resolveBounds((Creeper) creeper))
            )
         );
         return new ShortbowBallisticsSolver.BallisticsQuery(list, ((kotlin.jvm.functions.Function1) vec -> CreeperBeamSolverFeature.BeamAutoShooter.canBeamAutoShooter(this, (Vec3) vec)), ((kotlin.jvm.functions.Function1) multiTargetHit -> CreeperBeamSolverFeature.BeamAutoShooter.canBlockPos(pos, (BowTrajectorySolver.MultiTargetHit) multiTargetHit)), ((kotlin.jvm.functions.Function1) multiTargetHit -> CreeperBeamSolverFeature.BeamAutoShooter.matchesTrackedSet(set, (BowTrajectorySolver.MultiTargetHit) multiTargetHit)));
      }

      @Override
      public Object getCurrentTargetKey() {
         return this.getTriple();
      }

      public Triple getTriple() {
         return new Triple(this.beamPair, this.targetPos, CreeperBeamSolverFeature.collectTrackedSet(CreeperBeamSolverFeature.INSTANCE));
      }

      public static final boolean matchesTrackedSet(Set set, BowTrajectorySolver.MultiTargetHit multiTargetHit) {
         return CollectionsKt.contains(set, multiTargetHit.getHitBlock());
      }

      private BlockPos resolveBlockPos(CreeperBeamSolverFeature.BeamPair beamPair2, BlockPos pos) {
         return Objects.equals(pos, beamPair2.getFirst()) ? beamPair2.getSecond() : beamPair2.getFirst();
      }

      @Override
      public int getShootDelayMs() {
         return CreeperBeamSolverFeature.resolveAmountNow(CreeperBeamSolverFeature.INSTANCE).intValue();
      }

      private boolean canBlockPos(BlockPos pos) {
         return Objects.equals(WorldUtils.getLoadedBlockState(pos).getBlock(), Blocks.PRISMARINE);
      }

      public BeamAutoShooter(DungeonRoom aimState2, RoomTransform roomTransform2) {
         super();
         this.aimState = aimState2;
         Iterable current_items = CreeperBeamSolverFeature.getCURRENT_ITEMS();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(current_items, 10));

         for (Object item : current_items) {
            BlockPos pos = (BlockPos)item;
            list.add(roomTransform2.localToWorldPos(pos));
         }

         this.items = (List)list;
      }

      @Override
      public int getSwapDelayMs() {
         return CreeperBeamSolverFeature.resolveAmount(CreeperBeamSolverFeature.INSTANCE).intValue();
      }

      private ShortbowEtherwarpSolver.SolverAction.ShootAction resolveComponent(Vec3 vec2, BlockPos pos, Set set, BowStats bowStats) {
         Rotation rotation2 = this.resolveRotation(vec2, pos, set, bowStats);
         if (rotation2 == null) {
            return null;
         } else {
            Rotation rotation3 = rotation2;
            return new ShortbowEtherwarpSolver.SolverAction.ShootAction(
               pos, rotation3, vec2.distanceTo(WorldUtils.centerOf(pos)), ((kotlin.jvm.functions.Function2) (vec, rotation) -> CreeperBeamSolverFeature.BeamAutoShooter.hasBeamAutoShooter(this, pos, (Vec3) vec, (Rotation) rotation))
            );
         }
      }

      public static final AABB resolveBounds(Creeper creeper) {
         return creeper.getBoundingBox();
      }

      private void updateAutoShooterNow() {
         if (this.beamPair != null) {
            CreeperBeamSolverFeature.BeamPair beamPair2 = this.beamPair;
            Set tracked_set = CreeperBeamSolverFeature.getTRACKED_SET();
            tracked_set.add(beamPair2);
         }

         this.beamPair = null;
         this.targetPos = null;
      }

      @Override
      public void onTargetShot(Object obj) {
         if (this.beamPair != null) {
            CreeperBeamSolverFeature.BeamPair beamPair2 = this.beamPair;
            if (Objects.equals(obj, beamPair2.getFirst()) || Objects.equals(obj, beamPair2.getSecond())) {
               if (this.targetPos == null) {
                  this.targetPos = (BlockPos)obj;
               } else if (!Objects.equals(obj, this.targetPos)) {
                  this.updateAutoShooterNow();
               }
            }
         }
      }

      @Override
      public boolean shouldWaitBeforeShot(Set set, ShortbowEtherwarpSolver.SolverAction.ShootAction shootAction) {
         if (this.beamPair == null) {
            return false;
         } else {
            CreeperBeamSolverFeature.BeamPair beamPair2 = this.beamPair;
            Object obj = CollectionsKt.singleOrNull(set);
            if (!(obj instanceof BlockPos)) {
               return false;
            } else {
               BlockPos pos = (obj instanceof BlockPos ? (BlockPos)obj : null);
               return this.targetPos == null
                  && (Objects.equals(pos, beamPair2.getFirst()) || Objects.equals(pos, beamPair2.getSecond()))
                  && Objects.equals(shootAction.getTargetKey(), this.resolveBlockPos(beamPair2, pos));
            }
         }
      }

      private Rotation resolveRotation(Vec3 vec, BlockPos pos, Set set, BowStats bowStats) {
         Vec3 vec2 = WorldUtils.centerOf(pos);
         Iterable active_items = CreeperBeamSolverFeature.getACTIVE_ITEMS();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(active_items, 10));

         for (Object item : active_items) {
            Vec3 vec3 = (Vec3)item;
            list.add(vec2.add(vec3));
         }

         List list2 = (List)list;
         return ShortbowBallisticsSolver.INSTANCE.resolveRotation(vec, list2, bowStats, this.resolveBeamPair(pos, set));
      }

      public final void setClientboundSoundPacket(ClientboundSoundPacket clientboundSoundPacket) {
         if (Objects.equals(((SoundEvent)clientboundSoundPacket.getSound().value()).location().toString(), "minecraft:entity.elder_guardian.hurt")) {
            BlockPos pos = BlockPos.containing(clientboundSoundPacket.getX(), clientboundSoundPacket.getY(), clientboundSoundPacket.getZ());
            if (this.beamPair != null) {
               CreeperBeamSolverFeature.BeamPair beamPair2 = this.beamPair;
               if (Objects.equals(pos, beamPair2.getFirst()) || Objects.equals(pos, beamPair2.getSecond())) {
                  float amount = this.targetPos == null ? 1.3968254F : 2.0F;
                  if (Math.abs(clientboundSoundPacket.getPitch() - amount) < 0.01F) {
                     this.markTargetCompleted(pos);
                  }
               }
            }
         }
      }

      public static final boolean canCreeper(Creeper creeper) {
         return creeper.isAlive();
      }

      public static final class CreeperFilter implements Function1 {
         public static final CreeperBeamSolverFeature.BeamAutoShooter.CreeperFilter INSTANCE = new CreeperBeamSolverFeature.BeamAutoShooter.CreeperFilter();

         public final Boolean canCreeperFilter(Object obj) {
            return obj instanceof Creeper;
         }

         @Override
         public Object invoke(Object obj) {
            return this.canCreeperFilter(obj);
         }
      }

   }
}
