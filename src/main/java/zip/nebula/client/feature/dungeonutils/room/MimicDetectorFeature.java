package zip.nebula.client.feature.dungeonutils.room;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.dungeonutils.qol.DungeonRuntimeFlags;
public final class MimicDetectorFeature implements FeatureBase {
   public static final MimicDetectorFeature INSTANCE = new MimicDetectorFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mimicDetectorCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Mimic Detector", null, 2, null);
   public static final ToggleSetting mimicMessageSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Mimic Message", null, null, null, 28, null);
   public static final TextSetting mimicMessageTextSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE, "Mimic Killed", "Mimic Message Text", null, 0, ((kotlin.jvm.functions.Function0) MimicDetectorFeature::shouldDetectorReady), null, 44, null
   );
   public static long timestamp;
   public static BlockPos blockPos;
   public static final IntRange intRange = new IntRange(-13, -1);
   public static final IntRange secondaryIntRange = new IntRange(-13, -1);

   public final void updateMimicDetector() {
      if (!DungeonTabTracker.INSTANCE.isSecondaryUi()) {
         DungeonTabTracker.INSTANCE.setSecondaryUi(true);
         if (this.getMimicMessage()) {
            NebulaChatLogger.valueWithDefaults("/pc " + this.getMimicMessageText(), false, 2, null);
         }
      }
   }

   public final boolean canHandleEntity(Entity entity) {
      return entity instanceof Zombie && ((Zombie)entity).isBaby();
   }



   public static final boolean shouldDetectorReady() {
      return !INSTANCE.getMimicMessage();
   }



   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      if (this.isDetectorReady() && pre.getPacket() instanceof ClientboundBlockUpdatePacket) {
         if (Objects.equals(
               WorldUtils.getLoadedBlockState(((ClientboundBlockUpdatePacket)pre.getPacket()).getPos()).getBlock(), Blocks.TRAPPED_CHEST
            )
            && ((ClientboundBlockUpdatePacket)pre.getPacket()).getBlockState().isAir()) {
            timestamp = System.currentTimeMillis();
            blockPos = ((ClientboundBlockUpdatePacket)pre.getPacket()).getPos();
         }
      }
   }

   public final String getIntRange() {
      Iterable iterable = intRange;
      Collection list = new ArrayList();
      Iterator it = iterable.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         int index = idx;
         Iterable iterable2 = secondaryIntRange;
         Collection list2 = new ArrayList();
         Iterator it2 = iterable2.iterator();

         while (it2.hasNext()) {
            Collection collection;
            label77: {
               int index2 = ((IntIterator)it2).nextInt();
               LevelChunk levelChunk = DungeonRoomCatalog.INSTANCE.resolveLevelChunk(index << 4, index2 << 4);
               if (levelChunk != null) {
                  Map blockEntities = levelChunk.getBlockEntities();
                  if (blockEntities != null) {
                     collection = blockEntities.values();
                     break label77;
                  }
               }

               collection = null;
            }

            if (collection == null) {
               collection = CollectionsKt.emptyList();
            }

            Iterable iterable3 = collection;
            CollectionsKt.addAll(list2, iterable3);
         }

         Iterable iterable4 = (List)list2;
         CollectionsKt.addAll(list, iterable4);
      }

      iterable = (List)list;
      list = new ArrayList();

      for (Object item : iterable) {
         if (item instanceof TrappedChestBlockEntity) {
            list.add(item);
         }
      }

      List list3 = (List)list;
      iterable = list3;
      Map map = GroupingKt.eachCount(new MimicDetectorFeature.EntryAlt(iterable));

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
         DungeonRoomNameUtil key = (DungeonRoomNameUtil)entry.getKey();
         int index3 = ((Number)entry.getValue()).intValue();
         if (key != null) {
            DungeonRoomNameUtil dungeonRoomNameUtil = !Objects.equals(key.getRoom().getData().getName(), "Unknown")
                  && key.getRoom().getData().getTrappedChests() < index3
               ? key
               : null;
            if (dungeonRoomNameUtil != null) {
               DungeonRoomNameUtil dungeonRoomNameUtil2 = dungeonRoomNameUtil;
               dungeonRoomNameUtil2.setEnabled(true);
               DungeonRuntimeFlags.INSTANCE.setActive(true);
               return dungeonRoomNameUtil2.getUnknown();
            }
         }
      }

      return null;
   }

   public final void setTimestamp(long longVal) {
      timestamp = longVal;
   }

   private String getMimicMessageText() {
      return (String)mimicMessageTextSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private boolean getMimicMessage() {
      return (Boolean)mimicMessageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final boolean isDetectorReady() {
      if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         Integer[] intVals = new Integer[]{6, 7};
         if (NebulaRuntime.isPayloadAlt(secondaryUi, intVals) && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
            return true;
         }
      }

      return false;
   }


   public final void updateTimestamp() {
      if (this.isDetectorReady() && !DungeonTabTracker.INSTANCE.isSecondaryUi()) {
         if (timestamp != 0L && blockPos != null) {
            if (System.currentTimeMillis() - timestamp >= 750L) {
               if (WorldUtils.distanceToBlockCorner(MinecraftAccessor.getPlayer().position(), blockPos) < 400.0) {
                  Vec3 vec = WorldUtils.centerOf(blockPos);
                  double value = 64.0;
                  AABB bounds = new AABB(
                     vec.x - value - (double)1,
                     vec.y - value - (double)1,
                     vec.z - value - (double)1,
                     vec.x + value + (double)1,
                     vec.y + value + (double)1,
                     vec.z + value + (double)1
                  );
                  Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                  Sequence sequence2 = SequencesKt.filter(
                     SequencesKt.filter(sequence, MimicDetectorFeature.ActionCallback.INSTANCE), new MimicDetectorFeature.SecondaryActionCallback(vec, value)
                  );
                  Iterator it = sequence2.iterator();

                  boolean matched;
                  matched = true;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     Entity entity = (Entity)obj;
                     if (this.canHandleEntity(entity)) {
                        matched = false;
                        break;
                     }
                  }

                  if (matched) {
                     this.updateMimicDetector();
                  }
               }
            }
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mimicDetectorCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MimicDetectorFeature.class, "mimicMessage", "getMimicMessage()Z", 0),
         new PropertyReference1Impl(MimicDetectorFeature.class, "mimicMessageText", "getMimicMessageText()Ljava/lang/String;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public final void setBlockPos(BlockPos pos) {
      blockPos = pos;
   }


   public static final class ActionCallback implements Function1 {
      public static final MimicDetectorFeature.ActionCallback INSTANCE = new MimicDetectorFeature.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof Zombie;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }

   public static final class SecondaryActionCallback implements Function1 {
      public final Vec3 position;
      public final double amount;

      public SecondaryActionCallback(Vec3 position2, double amount2) {
         this.position = position2;
         this.amount = amount2;
      }

      public final Boolean computeDistance(Entity entity) {
         return entity.position().distanceTo(this.position) < this.amount;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeDistance((Entity)obj);
      }
   }

   public static final class EntryAlt implements Grouping {
      public final Iterable items;

      public EntryAlt(Iterable items2) {
         this.items = items2;
      }

      @Override
      public Iterator sourceIterator() {
         return this.items.iterator();
      }

      @Override
      public Object keyOf(Object obj) {
         TrappedChestBlockEntity trappedChestBlockEntity = (TrappedChestBlockEntity)obj;
         DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(trappedChestBlockEntity.getBlockPos());
         return dungeonRoom != null ? dungeonRoom.getUnknown() : null;
      }
   }
}
