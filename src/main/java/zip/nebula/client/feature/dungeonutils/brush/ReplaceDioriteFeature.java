package zip.nebula.client.feature.dungeonutils.brush;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;

import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
public final class ReplaceDioriteFeature implements FeatureBase {
   public static final ReplaceDioriteFeature INSTANCE = new ReplaceDioriteFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory replaceDioriteCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Replace Diorite", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Replace Diorite", "Replaces P2 diorite pillars with colored glass.", null, null, 24, null
   );
   public static final List items;





   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive() && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         byte sizeDp = 7;
         if (secondaryUi != null && secondaryUi == sizeDp) {
            secondaryUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
            sizeDp = 2;
            if (secondaryUi != null && secondaryUi == sizeDp) {
               for (ReplaceDioriteFeature.PositionState positionState : ((Iterable<ReplaceDioriteFeature.PositionState>)(items))) {
                  if (MinecraftAccessor.getLevel().getChunkSource().hasChunk(positionState.getBlockPos().getX() >> 4, positionState.getBlockPos().getZ() >> 4)) {
                     int idx = Math.min(positionState.getSecondaryBlockPos().getX(), positionState.getAltBlockPos().getX());
                     int index = Math.min(positionState.getSecondaryBlockPos().getY(), positionState.getAltBlockPos().getY());
                     int index2 = Math.min(positionState.getSecondaryBlockPos().getZ(), positionState.getAltBlockPos().getZ());
                     int index3 = Math.max(positionState.getSecondaryBlockPos().getX(), positionState.getAltBlockPos().getX());
                     int index4 = Math.max(positionState.getSecondaryBlockPos().getY(), positionState.getAltBlockPos().getY());
                     int index5 = Math.max(positionState.getSecondaryBlockPos().getZ(), positionState.getAltBlockPos().getZ());
                     CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                     BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, idx, index, index2, index3, index4, index5, mutableBlockEntry -> {
                         BlockState blockState = mutableBlockEntry.state;
                         Block block = blockState.getBlock();
                         Block[] blocks = new Block[]{Blocks.DIORITE, Blocks.POLISHED_DIORITE};
                         if (NebulaRuntime.isPayloadAlt(block, blocks)) {
                            BlockPos pos = mutableBlockEntry.getPos();
                            MinecraftAccessor.getLevel().setBlock(pos, positionState.getBlockStateSerializer(), 0, 0);
                         }
                     });
                  }
               }

               return;
            }
         }
      }
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return replaceDioriteCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(ReplaceDioriteFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
      ReplaceDioriteFeature.PositionState[] positionStates = new ReplaceDioriteFeature.PositionState[]{
         new ReplaceDioriteFeature.PositionState(new BlockPos(46, 169, 41), ((Block)Blocks.STAINED_GLASS.lime()).defaultBlockState()),
         new ReplaceDioriteFeature.PositionState(new BlockPos(46, 169, 65), ((Block)Blocks.STAINED_GLASS.yellow()).defaultBlockState()),
         new ReplaceDioriteFeature.PositionState(new BlockPos(100, 169, 65), ((Block)Blocks.STAINED_GLASS.purple()).defaultBlockState()),
         new ReplaceDioriteFeature.PositionState(new BlockPos(100, 169, 41), ((Block)Blocks.STAINED_GLASS.red()).defaultBlockState())
      };
      items = CollectionsKt.listOf(positionStates);
   }


   public static final class PositionState {
      public final BlockPos blockPos;
      public final BlockState blockStateSerializer;
      public final BlockPos secondaryBlockPos;
      public final BlockPos altBlockPos;

      public final BlockState getBlockStateSerializer() {
         return this.blockStateSerializer;
      }

      public final BlockPos getSecondaryBlockPos() {
         return this.secondaryBlockPos;
      }

      public PositionState(BlockPos blockPos2, BlockState blockStateSerializer2) {
         this.blockPos = blockPos2;
         this.blockStateSerializer = blockStateSerializer2;
         this.secondaryBlockPos = this.blockPos.offset(-3, 0, -3);
         this.altBlockPos = this.blockPos.offset(3, 37, 3);
      }

      public final BlockPos getBlockPos() {
         return this.blockPos;
      }

      public final BlockPos getAltBlockPos() {
         return this.altBlockPos;
      }
   }
}
