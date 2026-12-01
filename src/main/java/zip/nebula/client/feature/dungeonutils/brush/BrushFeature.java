package zip.nebula.client.feature.dungeonutils.brush;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.level.block.state.BlockState;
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
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomData;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
public final class BrushFeature implements FeatureBase {
   public static final BrushFeature INSTANCE = new BrushFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory brushCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Brush", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Brush", null, null, null, 28, null);
   public static final ToggleSetting globalSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Brush Outside of Dungeons", null, ((kotlin.jvm.functions.Function0) BrushFeature::shouldBrushReady), null, 20, null
   );
   public static final SliderSetting updateDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0, "Update Delay", null, 0, 20, 0, null, ((kotlin.jvm.functions.Function0) BrushFeature::shouldBrushReadySecondary), null, 356, null
   );
   public static final LinkedHashMap entriesMap = new LinkedHashMap();
   public static int count;

   private Number getUpdateDelay() {
      return (Number)updateDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public final void pruneEntriesMap(DungeonRoomNameUtil dungeonRoomNameUtil) {
      entriesMap.remove(dungeonRoomNameUtil.getUnknown());
      RoomTransform roomTransform = dungeonRoomNameUtil.getRoomTransform();
      if (roomTransform != null) {
         RoomTransform roomTransform2 = roomTransform;
         BrushData brushData = (BrushData)DungeonBrushStorage.INSTANCE.getSecondaryEntriesMap().get(dungeonRoomNameUtil.getUnknown());
         if (brushData != null) {
            BrushData brushData2 = brushData;
            Map map = entriesMap;
            String unknown = dungeonRoomNameUtil.getUnknown();
            Iterable entries = brushData2.getPreBlocks().entrySet();
            int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries, 10)), 16);
            Map map2 = new LinkedHashMap(idx);

            for (Object item : entries) {
               Entry entry = (Entry)item;
               BlockState key = (BlockState)entry.getKey();
               Set value = (Set)entry.getValue();
               BlockState blockState = roomTransform2.localToWorldBlockState(key);
               Iterable iterable = value;
               BlockState blockState2 = blockState;
               Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

               for (Object item2 : iterable) {
                  BlockPos pos = (BlockPos)item2;
                  list.add(roomTransform2.localToWorldPos(pos));
               }

               Pair pair = TuplesKt.to(blockState2, CollectionsKt.toSet((List)list));
               map2.put(pair.getFirst(), pair.getSecond());
            }

            map.put(unknown, map2);
         }
      }
   }

   private boolean matchesBlockPos(BlockPos pos) {
      DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos);
      if (dungeonRoom != null) {
         RoomData data = dungeonRoom.getData();
         if (data != null) {
            String name = data.getName();
            if (name != null) {
               Map map = (Map)entriesMap.get(name);
               boolean flag;
               if (map != null) {
                  Map map2 = map;
                  if (map2.isEmpty()) {
                     flag = false;
                  } else {
                     Iterator it = map2.entrySet().iterator();

                     flag = false;
                     while (it.hasNext()) {

                        Entry entry = (Entry)it.next();
                        if (((Set)entry.getValue()).contains(pos)) {
                           flag = true;
                           break;
                        }
                     }
                  }
               } else {
                  flag = false;
               }

               return flag;
            }
         }
      }

      String text = this.getText();
      if (text == null) {
         return false;
      } else {
         String str = text;
         Map map3 = (Map)DungeonBrushStorage.INSTANCE.getEntriesMap().get(str);
         if (map3 != null) {
            Set entries = map3.entrySet();
            if (entries != null) {
               Iterable iterable = entries;
               if (!(iterable instanceof Collection) || !((Collection)iterable).isEmpty()) {
                  for (Object item : iterable) {
                     Entry entry2 = (Entry)item;
                     if (((Set)entry2.getValue()).contains(pos)) {
                        return true;
                     }
                  }

                  return false;
               }

               return false;
            }
         }

         return false;
      }
   }


   public final void clearState() {
      entriesMap.clear();
   }

   public final void updateCount() {
      int idx = count++;
      if (idx >= this.getUpdateDelay().intValue()) {
         count = 0;
         DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
         if (dungeonRoom == null) {
            this.setText(String.valueOf(DungeonBossPhaseTracker.INSTANCE.getSecondaryUi().intValue()));
         } else {
            DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
            if (unknown == null) {
               return;
            }

            DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
            if (DungeonBrushSelection.INSTANCE.isActive()) {
               this.pruneEntriesMap(dungeonRoomNameUtil);
            }

            Map map = (Map)entriesMap.get(dungeonRoomNameUtil.getUnknown());
            if (map != null) {
               Map map2 = map;

               for (Entry entry : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
                  BlockState key = (BlockState)entry.getKey();
                  Set value = (Set)entry.getValue();
                  Iterable iterable = value;

                  for (Object item : iterable) {
                     BlockPos pos = (BlockPos)item;
                     INSTANCE.updateBlockPos(pos, key);
                  }
               }
            }
         }
      }
   }


   public final BrushFeature.Companion resolveEntry(BlockPos pos) {
      BrushFeature.Companion companion;
      if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
         if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive() || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.UNKNOWN) {
            return null;
         }

         String text = SkyBlockProfileTracker.INSTANCE.getEntry().getText();
         String str = text;
         Map entriesMap2 = DungeonBrushStorage.INSTANCE.getEntriesMap();
         Object obj = entriesMap2.get(text);
         Object item;
         if (obj == null) {
            item = new LinkedHashMap();
            str = text;
            Map map = (Map)item;
            entriesMap2.put(text, map);
            item = map;
         } else {
            item = obj;
         }

         Map map2 = (Map)item;
         String text2 = str;
         companion = new BrushFeature.Companion.GlobalBrushContext(text2, map2, pos);
      } else {
         DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos);
         if (dungeonRoom == null) {
            if (DungeonBossPhaseTracker.INSTANCE.getSecondaryUi() == null) {
               return null;
            }

            String text3 = String.valueOf(DungeonBossPhaseTracker.INSTANCE.getSecondaryUi().intValue());
            String text4 = text3;
            Map entriesMap3 = DungeonBrushStorage.INSTANCE.getEntriesMap();
            Object item2 = entriesMap3.get(text3);
            Object item3;
            if (item2 == null) {
               item3 = new LinkedHashMap();
               text4 = text3;
               Map map3 = (Map)item3;
               entriesMap3.put(text3, map3);
               item3 = map3;
            } else {
               item3 = item2;
            }

            Map map4 = (Map)item3;
            String text5 = text4;
            companion = new BrushFeature.Companion.GlobalBrushContext(text5, map4, pos);
         } else {
            DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
            if (unknown == null) {
               return null;
            }

            DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
            RoomTransform roomTransform = dungeonRoomNameUtil.getRoomTransform();
            if (roomTransform == null) {
               return null;
            }

            RoomTransform roomTransform2 = roomTransform;
            DungeonRoomNameUtil dungeonRoomNameUtil2 = dungeonRoomNameUtil;
            Map secondaryEntriesMap = DungeonBrushStorage.INSTANCE.getSecondaryEntriesMap();
            String unknown2 = dungeonRoomNameUtil.getUnknown();
            Object item4 = secondaryEntriesMap.get(unknown2);
            Object item5;
            if (item4 == null) {
               item5 = new BrushData(null, 1, null);
               dungeonRoomNameUtil2 = dungeonRoomNameUtil;
               BrushData brushData = (BrushData)item5;
               secondaryEntriesMap.put(unknown2, brushData);
               item5 = brushData;
            } else {
               item5 = item4;
            }

            item5 = ((BrushData)item5).getPreBlocks();
            BlockPos pos2 = roomTransform2.worldToLocalPos(pos);
            Map map5 = (Map)item5;
            DungeonRoomNameUtil dungeonRoomNameUtil3 = dungeonRoomNameUtil2;
            companion = new BrushFeature.Companion.DungeonBrushContext(dungeonRoomNameUtil3, map5, pos2, roomTransform2);
         }
      }

      return companion;
   }



   public final String getText() {
      String str;
      if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
         if (DungeonBossPhaseTracker.INSTANCE.getSecondaryUi() == null) {
            return null;
         }

         str = String.valueOf(DungeonBossPhaseTracker.INSTANCE.getSecondaryUi().intValue());
      } else {
         if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.UNKNOWN) {
            return null;
         }

         str = SkyBlockProfileTracker.INSTANCE.getEntry().getText();
      }

      return str;
   }

   public static final void clearStateSecondary() {
      entriesMap.clear();
      Iterable printDungeon = DungeonScannerFeature.CannotRenameState.INSTANCE.getPrintDungeon();

      for (Object item : printDungeon) {
         DungeonRoomNameUtil dungeonRoomNameUtil = (DungeonRoomNameUtil)item;
         INSTANCE.pruneEntriesMap(dungeonRoomNameUtil);
      }
   }

   private void updateBlockPos(BlockPos pos, BlockState blockState) {
      if (MinecraftAccessor.getLevel().getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
         MinecraftAccessor.getLevel().setBlock(pos, blockState, 0, 0);
      }
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final boolean getGlobal() {
      return (Boolean)globalSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   public final void updateBrush() {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) BrushFeature::clearStateSecondary));
   }

   @Override
   public SettingCategory getSettingCategory() {
      return brushCategory;
   }











   public final void updateCountSecondary() {
      int idx = count++;
      if (idx >= this.getUpdateDelay().intValue()) {
         count = 0;
         if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.UNKNOWN) {
            this.setText(SkyBlockProfileTracker.INSTANCE.getEntry().getText());
         }
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(BrushFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(BrushFeature.class, "global", "getGlobal()Z", 0),
         new PropertyReference1Impl(BrushFeature.class, "updateDelay", "getUpdateDelay()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean shouldBrushReady() {
      return !INSTANCE.getEnabled();
   }

   public final void setText(String str) {
      Map map = (Map)DungeonBrushStorage.INSTANCE.getEntriesMap().get(str);
      if (map != null) {
         Map map2 = map;

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
            BlockState key = (BlockState)entry.getKey();
            Set value = (Set)entry.getValue();
            Iterable iterable = value;

            for (Object item : iterable) {
               BlockPos pos = (BlockPos)item;
               INSTANCE.updateBlockPos(pos, key);
            }
         }
      }
   }

   public static final boolean shouldBrushReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      if (receive.getPacket() instanceof ClientboundBlockUpdatePacket) {
         if (this.getEnabled() && this.matchesBlockPos(((ClientboundBlockUpdatePacket)receive.getPacket()).getPos())) {
            receive.cancel();
         }
      }
   }


   public abstract static class Companion {
      public static final int count;
      public static int[] brushSetting;

      public abstract String getRoomName();

      public abstract RoomTransform getRotationTransform();

      public static void setBrush(int[] idxs) {
         brushSetting = idxs;
      }

      public abstract Map getBlockOverrides();

      public final BlockState transformBlockState(BlockState blockState) {
         RoomTransform rotationTransform = this.getRotationTransform();
         if (rotationTransform != null) {
            BlockState blockState2 = rotationTransform.worldToLocalBlockState(blockState);
            if (blockState2 != null) {
               return blockState2;
            }
         }

         return blockState;
      }

      public final BlockPos transformBlockPos(BlockPos pos) {
         RoomTransform rotationTransform = this.getRotationTransform();
         if (rotationTransform != null) {
            BlockPos pos2 = rotationTransform.localToWorldPos(pos);
            if (pos2 != null) {
               return pos2;
            }
         }

         return pos;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      static {
         if (getBrush() != null) {
            setBrush(new int[2]);
         }

         count = 8;
      }

      public static int[] getBrush() {
         return brushSetting;
      }

      public abstract BlockPos getOriginPos();

      public static final class DungeonBrushContext extends BrushFeature.Companion {
         public final DungeonRoomNameUtil room;
         public final Map blockList;
         public final BlockPos relativePos;
         public final RoomTransform transform;
         @JvmField
         public static final int enableBrushSetting = 8;

         public DungeonBrushContext(DungeonRoomNameUtil room2, Map blockList2, BlockPos relativePos2, RoomTransform transform2) {
            super(null);
            this.room = room2;
            this.blockList = blockList2;
            this.relativePos = relativePos2;
            this.transform = transform2;
         }

         public final DungeonRoomNameUtil getRoom() {
            return this.room;
         }

         @Override
         public Map getBlockOverrides() {
            return this.blockList;
         }

         @Override
         public BlockPos getOriginPos() {
            return this.relativePos;
         }

         @Override
         public RoomTransform getRotationTransform() {
            return this.transform;
         }

         @Override
         public String getRoomName() {
            return this.room.getUnknown();
         }

         @Override
         public String toString() {
            RoomTransform transform2 = this.transform;
            BlockPos relativePos2 = this.relativePos;
            Map blockList2 = this.blockList;
            DungeonRoomNameUtil room2 = this.room;
            return "DungeonBrushContext(room=" + room2 + ", blockList=" + blockList2 + ", relativePos=" + relativePos2 + ", transform=" + transform2 + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.room.hashCode();
            idx = idx * 31 + this.blockList.hashCode();
            idx = idx * 31 + this.relativePos.hashCode();
            return idx * 31 + this.transform.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof BrushFeature.Companion.DungeonBrushContext)) {
               return false;
            } else {
               BrushFeature.Companion.DungeonBrushContext dungeonBrushContext = (BrushFeature.Companion.DungeonBrushContext)other;
               if (!Objects.equals(this.room, dungeonBrushContext.room)) {
                  return false;
               } else if (!Objects.equals(this.blockList, dungeonBrushContext.blockList)) {
                  return false;
               } else {
                  return (Objects.equals(this.relativePos, dungeonBrushContext.relativePos)) && (Objects.equals(this.transform, dungeonBrushContext.transform));
               }
            }
         }
      }

      public static final class GlobalBrushContext extends BrushFeature.Companion {
         public final String name;
         public final Map blockList;
         public final BlockPos relativePos;
         public RoomTransform entry;
         @JvmField
         public static final int enableBrushSetting = 8;

         public GlobalBrushContext(String name2, Map blockList2, BlockPos relativePos2) {
            super(null);
            this.name = name2;
            this.blockList = blockList2;
            this.relativePos = relativePos2;
         }

         @Override
         public String getRoomName() {
            return this.name;
         }

         @Override
         public Map getBlockOverrides() {
            return this.blockList;
         }

         @Override
         public BlockPos getOriginPos() {
            return this.relativePos;
         }

         @Override
         public RoomTransform getRotationTransform() {
            return this.entry;
         }

         @Override
         public String toString() {
            BlockPos relativePos2 = this.relativePos;
            Map blockList2 = this.blockList;
            String name2 = this.name;
            return "GlobalBrushContext(name=" + name2 + ", blockList=" + blockList2 + ", relativePos=" + relativePos2 + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.name.hashCode();
            idx = idx * 31 + this.blockList.hashCode();
            return idx * 31 + this.relativePos.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof BrushFeature.Companion.GlobalBrushContext)) {
               return false;
            } else {
               BrushFeature.Companion.GlobalBrushContext globalBrushContext = (BrushFeature.Companion.GlobalBrushContext)other;
               if (!Objects.equals(this.name, globalBrushContext.name)) {
                  return false;
               } else {
                  return (Objects.equals(this.blockList, globalBrushContext.blockList)) && (Objects.equals(this.relativePos, globalBrushContext.relativePos));
               }
            }
         }
      }
   }
}
