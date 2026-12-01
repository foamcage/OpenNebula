package zip.nebula.client.feature.dungeonutils.secret;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.SecretCollectedEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomData;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
public final class SecretWaypointsFeature implements FeatureBase {
   public static final SecretWaypointsFeature INSTANCE = new SecretWaypointsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory secretWaypointsCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Secret Waypoints", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Secret Waypoints", null, null, null, 28, null);
   public static final ToggleSetting hideCollectedSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Hide Collected Secrets", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReadyFallback), null, 20, null
   );
   public static final ToggleSetting nearestOnlySetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Only Nearest Secret", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReadyLatest), null, 20, null
   );
   public static final ToggleSetting showTracersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Show Tracers", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReadyAlt), null, 20, null
   );
   public static final ToggleSetting distanceTextSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Show Distance", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReadyAuxiliary), null, 20, null
   );
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "See Through Walls", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReadyPending), null, 20, null
   );
   public static final ColorSetting chestColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 80, 220), "Chest Color", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReadyDeferred), null, 20, null
   );
   public static final ColorSetting itemColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(80, 220, 255), "Item Color", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReadyExtra), null, 20, null
   );
   public static final ColorSetting batColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(80, 255, 100), "Bat Color", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReadyNext), null, 20, null
   );
   public static final ColorSetting essenceColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(200, 200, 220), "Wither Essence Color", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReadySecondary), null, 20, null
   );
   public static final ColorSetting keyColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 70, 70), "Redstone Key Color", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReadyExtended), null, 20, null
   );
   public static final ColorSetting textColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.WHITE, "Distance Text Color", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReadyCached), null, 20, null
   );
   public static final ColorSetting textBackgroundColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(0, 0, 0, 100), "Distance Background Color", null, ((kotlin.jvm.functions.Function0) SecretWaypointsFeature::shouldWaypointsReady), null, 20, null
   );
   public static DungeonRoomNameUtil entry;
   public static RoomData roomData;
   public static RoomTransform secondaryEntry;
   public static List entriesList = CollectionsKt.emptyList();
   public static final Set trackedSet = new LinkedHashSet();

   private Color getKeyColor() {
      return (Color)keyColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final boolean shouldWaypointsReady() {
      return !INSTANCE.getEnabled() || !INSTANCE.getDistanceText();
   }

   public static final boolean shouldWaypointsReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldWaypointsReadyAlt() {
      return !INSTANCE.getEnabled();
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean shouldWaypointsReadyFallback() {
      return !INSTANCE.getEnabled();
   }

   private Color getTextColor() {
      return (Color)textColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   public static final boolean shouldWaypointsReadyExtra() {
      return !INSTANCE.getEnabled();
   }

   private void updateItems(List list, DungeonSecretKind dungeonSecretKind, Vec3 vec, double doubleVal) {
      Sequence sequence = SequencesKt.filter(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) waypoint -> SecretWaypointsFeature.canHandleChest(dungeonSecretKind, (SecretWaypointsFeature.Waypoint) waypoint)));
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            SecretWaypointsFeature.Waypoint waypoint2 = (SecretWaypointsFeature.Waypoint)item;
            double distSq = WorldUtils.centerOf(waypoint2.getPos()).distanceToSqr(vec);

            do {
               Object item2 = it.next();
               SecretWaypointsFeature.Waypoint waypoint3 = (SecretWaypointsFeature.Waypoint)item2;
               double distSq2 = WorldUtils.centerOf(waypoint3.getPos()).distanceToSqr(vec);
               if (Double.compare(distSq, distSq2) > 0) {
                  item = item2;
                  distSq = distSq2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      SecretWaypointsFeature.Waypoint waypoint4 = (SecretWaypointsFeature.Waypoint)obj;
      if (waypoint4 != null) {
         SecretWaypointsFeature.Waypoint waypoint5 = WorldUtils.centerOf(waypoint4.getPos()).distanceToSqr(vec) <= doubleVal * doubleVal ? waypoint4 : null;
         if (waypoint5 != null) {
            Set set = trackedSet;
            set.add(waypoint5);
         }
      }
   }


   private Color getBatColor() {
      return (Color)batColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }




   public static final boolean shouldWaypointsReadyAuxiliary() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onSecretCollectedEvent(SecretCollectedEvent secretCollectedEvent) {
      List list = invokeWithDefaults(this, false, 1, null);
      if (!list.isEmpty()) {
         switch (secretCollectedEvent.getType()) {
            case ITEM:
               this.updateItems(list, secretCollectedEvent.getType(), secretCollectedEvent.getPos(), 5.0);
               break;
            case BAT:
               this.updateItems(list, secretCollectedEvent.getType(), secretCollectedEvent.getPos(), 12.0);
               break;
            default:
               BlockPos pos = BlockPos.containing(secretCollectedEvent.getPos());
               Iterable iterable = list;
               Set set = trackedSet;
               boolean flag = false;
               Collection list2 = new ArrayList();
               boolean matched = false;

               for (Object item : iterable) {
                  SecretWaypointsFeature.Waypoint waypoint = (SecretWaypointsFeature.Waypoint)item;
                  if (waypoint.component2() == secretCollectedEvent.getType() && Objects.equals(waypoint.getPos(), pos)) {
                     list2.add(item);
                  }
               }

               set.addAll((List)list2);
         }
      }
   }

   public static final boolean shouldWaypointsReadyExtended() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldWaypointsReadyDeferred() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldWaypointsReadyPending() {
      return !INSTANCE.getEnabled();
   }

   private boolean getHideCollected() {
      return (Boolean)hideCollectedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   private boolean getNearestOnly() {
      return (Boolean)nearestOnlySetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean shouldWaypointsReadyCached() {
      return !INSTANCE.getEnabled() || !INSTANCE.getDistanceText();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return secretWaypointsCategory;
   }











   public static List invokeWithDefaults(SecretWaypointsFeature secretWaypointsFeature, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      return secretWaypointsFeature.resolveItems(flag);
   }

   public static final boolean shouldWaypointsReadyLatest() {
      return !INSTANCE.getEnabled();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(SecretWaypointsFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "hideCollected", "getHideCollected()Z", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "nearestOnly", "getNearestOnly()Z", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "showTracers", "getShowTracers()Z", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "distanceText", "getDistanceText()Z", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "throughWalls", "getThroughWalls()Z", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "chestColor", "getChestColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "itemColor", "getItemColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "batColor", "getBatColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "essenceColor", "getEssenceColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "keyColor", "getKeyColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "textColor", "getTextColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(SecretWaypointsFeature.class, "textBackgroundColor", "getTextBackgroundColor()Ljava/awt/Color;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private Color getEssenceColor() {
      return (Color)essenceColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   private Color getItemColor() {
      return (Color)itemColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      entry = null;
      roomData = null;
      secondaryEntry = null;
      entriesList = CollectionsKt.emptyList();
      trackedSet.clear();
   }

   private boolean shouldWaypointsReadyPrevious() {
      return this.getEnabled()
         && DungeonBossPhaseTracker.INSTANCE.isActive()
         && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
         && !DungeonScannerFeature.CannotRenameState.INSTANCE.isDungeonScanner();
   }

   private boolean getDistanceText() {
      return (Boolean)distanceTextSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final boolean shouldWaypointsReadyNext() {
      return !INSTANCE.getEnabled();
   }

   private static final void processItems(List list, RoomTransform roomTransform, List list2, DungeonSecretKind dungeonSecretKind) {
      Iterable iterable = list2;

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         list.add(new SecretWaypointsFeature.Waypoint(roomTransform.localToWorldPos(pos), dungeonSecretKind));
      }
   }

   private boolean canHandleEntry(SecretWaypointsFeature.Waypoint waypoint) {
      if (waypoint.component2() != DungeonSecretKind.REDSTONE_KEY) {
         return true;
      } else {
         LevelChunk levelChunk = DungeonRoomCatalog.INSTANCE.resolveLevelChunk(waypoint.getPos().getX(), waypoint.getPos().getZ());
         if (levelChunk == null) {
            return true;
         } else {
            LevelChunk levelChunk2 = levelChunk;
            return Objects.equals(levelChunk2.getBlockState(waypoint.getPos()).getBlock(), Blocks.PLAYER_HEAD);
         }
      }
   }

   private boolean getShowTracers() {
      return (Boolean)showTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private Color getChestColor() {
      return (Color)chestColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private List resolveItems(boolean flag) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return CollectionsKt.emptyList();
      } else {
         LocalPlayer player2 = player;
         DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(player2.blockPosition());
         if (dungeonRoom != null) {
            DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
            if (unknown != null) {
               DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
               RoomTransform roomTransform = dungeonRoomNameUtil.getRoomTransform();
               if (roomTransform == null) {
                  return CollectionsKt.emptyList();
               }

               RoomTransform roomTransform2 = roomTransform;
               RoomData data = dungeonRoomNameUtil.getRoom().getData();
               if (entry != dungeonRoomNameUtil || roomData != data || !Objects.equals(secondaryEntry, roomTransform2)) {
                  entry = dungeonRoomNameUtil;
                  roomData = data;
                  secondaryEntry = roomTransform2;
                  List listBuilder = CollectionsKt.createListBuilder();
                  processItems(listBuilder, roomTransform2, data.getSecretCoords().getChest(), DungeonSecretKind.CHEST);
                  processItems(listBuilder, roomTransform2, data.getSecretCoords().getItem(), DungeonSecretKind.ITEM);
                  processItems(listBuilder, roomTransform2, data.getSecretCoords().getBat(), DungeonSecretKind.BAT);
                  processItems(listBuilder, roomTransform2, data.getSecretCoords().getWither(), DungeonSecretKind.WITHER_ESSENCE);
                  processItems(listBuilder, roomTransform2, data.getSecretCoords().getRedstoneKey(), DungeonSecretKind.REDSTONE_KEY);
                  entriesList = CollectionsKt.distinct(CollectionsKt.build(listBuilder));
               }

               if (dungeonRoomNameUtil.getRoom().getCheckmark() == DungeonRoomCheckmark.GREEN) {
                  trackedSet.addAll(entriesList);
               }

               List list;
               if (flag) {
                  list = entriesList;
               } else {
                  Iterable iterable = entriesList;
                  Collection list2 = new ArrayList();

                  for (Object item : iterable) {
                     SecretWaypointsFeature.Waypoint waypoint = (SecretWaypointsFeature.Waypoint)item;
                     if (!trackedSet.contains(waypoint)) {
                        list2.add(item);
                     }
                  }

                  list = (List)list2;
               }

               return list;
            }
         }

         return CollectionsKt.emptyList();
      }
   }

   public static final boolean canHandleChest(DungeonSecretKind dungeonSecretKind, SecretWaypointsFeature.Waypoint waypoint) {
      return waypoint.component2() == dungeonSecretKind;
   }


   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.shouldWaypointsReadyPrevious()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Vec3 vec = player.position();
            if (vec != null) {
               Vec3 vec2 = vec;
               Iterable iterable = this.resolveItems(!this.getHideCollected());
               Collection list = new ArrayList();

               for (Object item : iterable) {
                  SecretWaypointsFeature.Waypoint waypoint = (SecretWaypointsFeature.Waypoint)item;
                  if (!INSTANCE.getHideCollected() || INSTANCE.canHandleEntry(waypoint)) {
                     list.add(item);
                  }
               }

               List list2 = (List)list;
               List list3;
               if (this.getNearestOnly()) {
                  Iterable iterable2 = list2;
                  Iterator it = iterable2.iterator();
                  Object obj;
                  if (!it.hasNext()) {
                     obj = null;
                  } else {
                     Object item2 = it.next();
                     if (!it.hasNext()) {
                        obj = item2;
                     } else {
                        SecretWaypointsFeature.Waypoint waypoint2 = (SecretWaypointsFeature.Waypoint)item2;
                        double distSq = WorldUtils.centerOf(waypoint2.getPos()).distanceToSqr(vec2);

                        do {
                           Object item3 = it.next();
                           SecretWaypointsFeature.Waypoint waypoint3 = (SecretWaypointsFeature.Waypoint)item3;
                           double distSq2 = WorldUtils.centerOf(waypoint3.getPos()).distanceToSqr(vec2);
                           if (Double.compare(distSq, distSq2) > 0) {
                              item2 = item3;
                              distSq = distSq2;
                           }
                        } while (it.hasNext());

                        obj = item2;
                     }
                  }

                  list3 = CollectionsKt.listOfNotNull(obj);
               } else {
                  list3 = list2;
               }

               for (SecretWaypointsFeature.Waypoint waypoint4 : ((Iterable<SecretWaypointsFeature.Waypoint>)(list3))) {
                  BlockPos pos = waypoint4.component22();
                  DungeonSecretKind type = waypoint4.getType();

                  Color color = switch (type) {
                     case CHEST -> this.getChestColor();
                     case ITEM -> this.getItemColor();
                     case BAT -> this.getBatColor();
                     case WITHER_ESSENCE -> this.getEssenceColor();
                     case REDSTONE_KEY -> this.getKeyColor();
                     default -> throw new NoWhenBranchMatchedException();
                  };
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     new AABB(pos),
                     ColorUtil.withAlpha(color, color.getAlpha() / 4),
                     color,
                     0.0,
                     !this.getThroughWalls(),
                     !this.getThroughWalls(),
                     8,
                     null
                  );
                  if (this.getShowTracers()) {
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE, render3DEvent, WorldUtils.centerOf(pos), color, 0.0, !this.getThroughWalls(), 4, null
                     );
                  }

                  if (this.getDistanceText()) {
                     Vec3 vec3 = WorldUtils.centerOf(pos);
                     int idx = MathKt.roundToInt(vec3.distanceTo(vec2));
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        vec3.add(0.0, 0.85, 0.0),
                        Component.literal(idx + "m"),
                        this.getTextColor(),
                        !this.getThroughWalls(),
                        0.8,
                        false,
                        0.0F,
                        this.getTextBackgroundColor(),
                        96,
                        null
                     );
                  }
               }

               return;
            }
         }
      }
   }

   private Color getTextBackgroundColor() {
      return (Color)textBackgroundColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   public static final class Waypoint {
      public final BlockPos pos;
      public final DungeonSecretKind type;

      public final BlockPos getPos() {
         return this.pos;
      }

      public final DungeonSecretKind getType() {
         return this.type;
      }

      public final DungeonSecretKind component2() {
         return this.type;
      }

      public Waypoint(BlockPos pos2, DungeonSecretKind type2) {
         this.pos = pos2;
         this.type = type2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SecretWaypointsFeature.Waypoint)) {
            return false;
         } else {
            SecretWaypointsFeature.Waypoint waypoint = (SecretWaypointsFeature.Waypoint)other;
            return (Objects.equals(this.pos, waypoint.pos)) && (this.type == waypoint.type);
         }
      }

      @Override
      public String toString() {
         return "Waypoint(pos=" + this.pos + ", type=" + this.type + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.pos.hashCode();
         return idx * 31 + this.type.hashCode();
      }

      public final BlockPos component22() {
         return this.pos;
      }
   }

   
}
