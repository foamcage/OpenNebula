package zip.nebula.client.feature.dungeonutils.secret;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult.Fail;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.SecretClickedEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.SecretCollectedEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteExecutor;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteRecorder;
public final class SecretAuraFeature implements FeatureBase {
   public static final SecretAuraFeature INSTANCE = new SecretAuraFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory secretAuraCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Secret Aura", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Secret Aura", null, null, null, 28, null);
   public static final KeybindSetting toggleSecretAuraKeybindSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Secret Aura Keybind", null, ((kotlin.jvm.functions.Function1) boolVal -> SecretAuraFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final DropdownSetting modeDelegate;
   public static final SliderSetting normalReachSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 5.0, "Normal Reach", null, 2.0, 6.0, 3, null, ((kotlin.jvm.functions.Function0) SecretAuraFeature::shouldAuraReadyDeferred), null, 324, null
   );
   public static final SliderSetting witherEssenceReachSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      4.5,
      "Wither Essence Reach",
      "Reach for wither essence (player head) blocks.",
      2.0,
      6.0,
      3,
      null,
      ((kotlin.jvm.functions.Function0) SecretAuraFeature::shouldAuraReadySecondary),
      null,
      320,
      null
   );
   public static final SliderSetting auraFovSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 180, "Aura FOV", null, 1, 360, 0, null, ((kotlin.jvm.functions.Function0) SecretAuraFeature::shouldAuraReady), null, 324, null
   );
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Allow Through Walls", null, ((kotlin.jvm.functions.Function0) SecretAuraFeature::shouldAuraReadyFallback), null, 20, null
   );
   public static final ToggleSetting doorsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Allow Clicking Doors", null, ((kotlin.jvm.functions.Function0) SecretAuraFeature::shouldAuraReadyAlt), null, 20, null
   );
   public static final ToggleSetting playSoundSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Play Sound on Click", null, ((kotlin.jvm.functions.Function0) SecretAuraFeature::shouldAuraReadyAuxiliary), null, 20, null
   );
   public static final TextSetting onlyWhenHoldingItemSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE, "", "Only When Holding Item", "Leave empty for any item.", 0, ((kotlin.jvm.functions.Function0) SecretAuraFeature::shouldAuraReadyExtended), null, 40, null
   );
   public static final TextSetting autoSwapToItemSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE, "", "Auto Swap To Item", "Leave empty to never swap.", 0, ((kotlin.jvm.functions.Function0) SecretAuraFeature::shouldAuraReadyExtra), null, 40, null
   );
   public static final HashMap entriesMap = new HashMap();
   public static final HashMap secondaryEntriesMap = new HashMap();
   public static boolean active;
   public static final Set entries = SequencesKt.toSet(BlockQueryUtil.boxPositions(new BlockPos(62, 136, 142), new BlockPos(58, 133, 142)));

   private void setEnabled(boolean flag) {
      enabledSetting.setValueDelegate(this, DELEGATED_PROPERTIES[0], Boolean.valueOf(flag));
   }

   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive() && pre.getPacket() instanceof ClientboundSoundPacket) {
         if ((((ClientboundSoundPacket)pre.getPacket()).getSound().getRegisteredName()).contains(".click")
            )
          {
            BlockPos pos = BlockPos.containing(
               ((ClientboundSoundPacket)pre.getPacket()).getX(),
               ((ClientboundSoundPacket)pre.getPacket()).getY(),
               ((ClientboundSoundPacket)pre.getPacket()).getZ()
            );
            SecretAuraFeature.ClickedBlock clickedBlock = (SecretAuraFeature.ClickedBlock)entriesMap.get(pos);
            if (clickedBlock != null) {
               clickedBlock.setOpened(true);
            }
         }
      }
   }

   public static final boolean shouldAuraReady() {
      return !INSTANCE.getEnabled() || INSTANCE.getMode() != 0;
   }

   private boolean matchesTextArray(String... strs) {
      DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
      if (dungeonRoom != null) {
         DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
         if (unknown != null) {
            String unknown2 = unknown.getUnknown();
            if (unknown2 != null) {
               return NebulaRuntime.valueWithDefaultsAlt(unknown2, ArraysKt.toList(strs), false, 2, null);
            }
         }
      }

      return false;
   }

   private Number getAuraFov() {
      return (Number)auraFovSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private void updateSecretAura() {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
         RaycastUtil.INSTANCE,
         eyePosition,
         Rotation.COMPANION.getRotationSecondary(),
         this.resolveAmount(),
         false,
         false,
         false,
         false,
         (Function2)(this.getThroughWalls() ? ((kotlin.jvm.functions.Function2) (_a0, _a1) -> SecretAuraFeature.canHandleSecretAura((SecretAuraFeature)(this), ((BlockPos) _a0), ((BlockState) _a1))) : null),
         120,
         null
      );
      if (blockHitResult.getType() == Type.BLOCK) {
         BlockPos blockPos = blockHitResult.getBlockPos();
         BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(blockPos);
         if (this.matchesBlockPosSecondary(blockPos, blockStateOrCached)) {
            double value = this.resolveAmount(blockStateOrCached);
            if (!(eyePosition.distanceTo(blockHitResult.getLocation()) > value)) {
               this.updateBlockPos(blockPos, blockHitResult);
            }
         }
      }
   }

   private BlockPos resolveBlockPos(BlockPos pos) {
      int y = pos.getY();
      if (!(69 <= y) || (y >= 73)) {
         return null;
      } else {
         int x = pos.getX();
         int idx = 16;
         int index = x % idx;
         y = index + (idx & ((index ^ idx) & (index | -index)) >> 31) - 7;
         idx = pos.getZ();
         byte sizeDp = 16;
         int index2 = idx % sizeDp;
         x = index2 + (sizeDp & ((index2 ^ sizeDp) & (index2 | -index2)) >> 31) - 7;
         return ((-1 <= y) && (y < 2)) && ((-1 <= x) && (x < 2)) ? new BlockPos(pos.getX() - y, 70, pos.getZ() - x) : null;
      }
   }

   public static final boolean shouldAuraReadySecondary() {
      return !INSTANCE.getEnabled();
   }


   @Subscribe
   private void onSecretCollectedEvent(SecretCollectedEvent secretCollectedEvent) {
      if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive()) {
         if (secretCollectedEvent.getType() != DungeonSecretKind.ITEM && secretCollectedEvent.getType() != DungeonSecretKind.BAT) {
            SecretAuraFeature.ClickedBlock clickedBlock = (SecretAuraFeature.ClickedBlock)entriesMap.get(BlockPos.containing(secretCollectedEvent.getPos()));
            if (clickedBlock != null) {
               clickedBlock.setOpened(true);
            }
         }
      }
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean shouldAuraReadyAlt() {
      return !INSTANCE.getEnabled();
   }

   private void updateBlockPos(BlockPos pos, BlockHitResult blockHitResult) {
      if (this.getAutoSwapToItem().length() > 0) {
         String[] strs = new String[]{this.getAutoSwapToItem()};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
         if (intVal == null) {
            return;
         }

         int idx = intVal;
         if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
            int count = HotbarSwapManager.INSTANCE.getCount();
            if (!DungeonSwapQueue.INSTANCE.shouldPendingQueue(idx)) {
               return;
            }

            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, count, false, null, 6, null);
         }
      }

      Block block = WorldUtils.getBlockStateOrCached(pos).getBlock();
      Block[] blocks = new Block[]{Blocks.COAL_BLOCK, (Block)Blocks.DYED_TERRACOTTA.red()};
      BlockPos pos2 = NebulaRuntime.isPayloadAlt(block, blocks) ? this.resolveBlockPos(pos) : null;
      if (!(PlayerInteractionUtil.interactBlockDefault(blockHitResult, null, 2, null) instanceof Fail)) {
         if (pos2 != null) {
            Map map = secondaryEntriesMap;
            Object obj = map.get(pos2);
            Object item;
            if (obj == null) {
               CooldownTimer cooldownTimer = new CooldownTimer(DurationKt.toDuration(400, DurationUnit.MILLISECONDS));
               map.put(pos2, cooldownTimer);
               item = cooldownTimer;
            } else {
               item = obj;
            }

            ((CooldownTimer)item).reset();
         } else {
            label77: {
               SecretAuraFeature.ClickedBlock clickedBlock = (SecretAuraFeature.ClickedBlock)entriesMap.get(pos);
               if (clickedBlock != null) {
                  CooldownTimer timer = clickedBlock.getTimer();
                  if (timer != null) {
                     timer.reset();
                     break label77;
                  }
               }

               CooldownTimer cooldownTimer2 = !Objects.equals(block, Blocks.PLAYER_HEAD) && !Objects.equals(block, Blocks.LEVER)
                  ? new CooldownTimer(DurationKt.toDuration(400, DurationUnit.MILLISECONDS))
                  : new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
               entriesMap.put(pos, new SecretAuraFeature.ClickedBlock(cooldownTimer2));
            }
         }

         if (this.getPlaySound()) {
            MinecraftAccessor.getPlayer().playSound((SoundEvent)SoundEvents.NOTE_BLOCK_PLING.value(), 1.0F, 2.0F);
         }

         new SecretClickedEvent(pos.immutable()).postEvent();
      }
   }


   private boolean getDoors() {
      return (Boolean)doorsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }


   public static final boolean shouldAuraReadyFallback() {
      return !INSTANCE.getEnabled();
   }


   public static final boolean matchesBlockPos(BlockPos pos, BlockPos pos2, BlockState blockState) {
      return Objects.equals(pos2, pos);
   }

   public static final boolean shouldAuraReadyExtra() {
      return !INSTANCE.getEnabled();
   }

   private String getAutoSwapToItem() {
      return (String)autoSwapToItemSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final boolean shouldAuraReadyAuxiliary() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldAuraReadyExtended() {
      return !INSTANCE.getEnabled();
   }

   private void updateSecretAuraSecondary() {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      double value = this.resolveAmount() + (double)1;
      BlockPos pos2 = null;
      double value2 = 0.0;
      value2 = Double.MAX_VALUE;
      Vec3 vec = eyePosition;
      int idx = (int)value + 1;
      int x = (int)eyePosition.x;
      int y = (int)eyePosition.y;
      int z = (int)eyePosition.z;
      double value3 = value * value;
      int index = x - idx;
      int index2 = y - idx;
      int index3 = z - idx;
      int index4 = x + idx;
      int index5 = y + idx;
      int index6 = z + idx;
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      final double[] doubleVal2Box = new double[]{ value2 };
      final BlockPos[] pos2Box = new BlockPos[]{ pos2 };
      BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
          boolean flag;
          label105: {
             BlockState blockState2 = mutableBlockEntry.state;

             BlockPos pos3 = mutableBlockEntry.pos;
             double value4 = (double)pos3.getX() + 0.5 - vec.x;
             double value5 = (double)pos3.getY() + 0.5 - vec.y;
             double value6 = (double)pos3.getZ() + 0.5 - vec.z;
             if (value4 * value4 + value5 * value5 + value6 * value6 <= value3) {
                if (INSTANCE.matchesBlockPosSecondary(pos3, blockState2) && INSTANCE.matchesBlockPosAlt(pos3, blockState2)) {
                   flag = true;
                   break label105;
                }
             }

             flag = false;
          }
          if (flag) {
             BlockPos pos4 = mutableBlockEntry.pos;
             double distance = eyePosition.distanceTo(WorldUtils.centerOf(pos4));
             if (distance < doubleVal2Box[0]) {
                doubleVal2Box[0] = distance;
                pos2Box[0] = mutableBlockEntry.toImmutablePos();
             }
          }
      });
      value2 = doubleVal2Box[0];
      pos2 = pos2Box[0];

      if (pos2 != null) {
         BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos2);
         double value7 = this.resolveAmount(blockStateOrCached);
         Rotation rotation = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, pos2, value7, eyePosition, true, false, false, false, false, false, false, null, 2032, null
         );
         BlockHitResult blockHitResult;
         if (rotation == null) {
            if (!this.getThroughWalls()) {
               return;
            }

            Vec3 vec2 = this.resolvePosition(pos2, blockStateOrCached, eyePosition);
            if (vec2 == null) {
               return;
            }

            Vec3 vec3 = vec2;
            rotation = Rotation.COMPANION.resolveRotationSecondary(vec3, eyePosition);
            final BlockPos captured1 = pos2;
            blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
               RaycastUtil.INSTANCE, eyePosition, rotation, value7, false, false, false, false, ((kotlin.jvm.functions.Function2) (pos, blockState) -> SecretAuraFeature.matchesBlockPos(captured1, (BlockPos) pos, (BlockState) blockState)), 120, null
            );
         } else {
            blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, eyePosition, rotation, value7, false, false, false, false, null, 248, null);
         }

         BlockHitResult blockHitResult2 = blockHitResult;
         if (blockHitResult2.getType() != Type.MISS && Objects.equals(blockHitResult2.getBlockPos(), pos2)) {
            this.updateBlockPos(pos2, blockHitResult2);
         }
      }
   }


   private double resolveAmount(BlockState blockState) {
      return Objects.equals(blockState.getBlock(), Blocks.PLAYER_HEAD) ? this.getWitherEssenceReach().doubleValue() : this.getNormalReach().doubleValue();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return secretAuraCategory;
   }


   public final boolean matchesBlockPos(BlockPos pos, BlockState blockState) {
      Block block = blockState.getBlock();
      boolean flag;
      if (Objects.equals(block, Blocks.CHEST)) {
         label123:
         if (((ChestBlockEntity)MinecraftAccessor.getLevel().getBlockEntity(pos, BlockEntityTypes.CHEST).get()).getOpenNess(1.0F) == 0.0F) {
            if (!(MinecraftAccessor.getPlayer().position().y >= 78.0)) {
               String[] strs = new String[]{"Mushroom"};
               if (this.matchesTextArray(strs)) {
                  break label123;
               }
            }

            String[] strs2 = new String[]{"Three Weirdos"};
            if (!this.matchesTextArray(strs2)) {
               return true;
            }
         }

         flag = false;
      } else if (Objects.equals(block, Blocks.TRAPPED_CHEST)) {
         if (((TrappedChestBlockEntity)MinecraftAccessor.getLevel().getBlockEntity(pos, BlockEntityTypes.TRAPPED_CHEST).get()).getOpenNess(1.0F)
            == 0.0F) {
            String[] strs3 = new String[]{"Dueces", "Three Weirdos"};
            if (!this.matchesTextArray(strs3)) {
               return true;
            }
         }

         flag = false;
      } else if (Objects.equals(block, Blocks.PLAYER_HEAD)) {
         flag = DungeonSecretDetector.INSTANCE.resolveChest(pos) != null;
      } else if (Objects.equals(block, Blocks.LEVER)) {
         String[] strs4 = new String[]{"Water Board"};
         flag = !this.matchesTextArray(strs4) && !entries.contains(pos);
      } else if (Objects.equals(block, Blocks.REDSTONE_BLOCK)) {
         String[] strs5 = new String[]{"Redstone Key", "Golden Oasis"};
         flag = this.matchesTextArray(strs5);
      } else if (!Objects.equals(block, Blocks.COAL_BLOCK) && !Objects.equals(block, Blocks.DYED_TERRACOTTA.red())) {
         flag = false;
      } else {
         if (this.getDoors() && DungeonScannerFeature.CannotRenameState.INSTANCE.getExtraCount() > 0) {
            BlockPos pos2 = this.resolveBlockPos(pos);
            if (pos2 != null) {
               BlockPos pos3 = pos2;
               CooldownTimer cooldownTimer = (CooldownTimer)secondaryEntriesMap.get(pos3);
               flag = (!(cooldownTimer != null) || (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)));
            } else {
               flag = false;
            }

            if (flag) {
               return true;
            }
         }

         flag = false;
      }

      return flag;
   }










   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      entriesMap.clear();
      secondaryEntriesMap.clear();
      active = false;
   }

   private boolean matchesBlockPosSecondary(BlockPos pos, BlockState blockState) {
      SecretAuraFeature.ClickedBlock clickedBlock = (SecretAuraFeature.ClickedBlock)entriesMap.get(pos);
      if (clickedBlock != null && clickedBlock.isBlockReady()) {
         return false;
      } else {
         return !(DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && !Objects.equals(blockState.getBlock(), Blocks.LEVER)) && (this.matchesBlockPos(pos, blockState));
      }
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         INSTANCE.setEnabled(!INSTANCE.getEnabled());
         if (INSTANCE.getEnabled()) {
            NebulaChatLogger.processTextAlternate("Secret Aura", "Enabled");
         } else {
            NebulaChatLogger.processTextSecondary("Secret Aura", "Disabled");
         }
      }

      return Unit.INSTANCE;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new MutablePropertyReference1Impl(SecretAuraFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(
            SecretAuraFeature.class, "keybind", "getKeybind()Lzip/nebula/client/config/setting/Keybind;", 0
         ),
         new PropertyReference1Impl(SecretAuraFeature.class, "mode", "getMode()I", 0),
         new PropertyReference1Impl(SecretAuraFeature.class, "normalReach", "getNormalReach()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SecretAuraFeature.class, "witherEssenceReach", "getWitherEssenceReach()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SecretAuraFeature.class, "auraFov", "getAuraFov()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SecretAuraFeature.class, "throughWalls", "getThroughWalls()Z", 0),
         new PropertyReference1Impl(SecretAuraFeature.class, "doors", "getDoors()Z", 0),
         new PropertyReference1Impl(SecretAuraFeature.class, "playSound", "getPlaySound()Z", 0),
         new PropertyReference1Impl(SecretAuraFeature.class, "onlyWhenHoldingItem", "getOnlyWhenHoldingItem()Ljava/lang/String;", 0),
         new PropertyReference1Impl(SecretAuraFeature.class, "autoSwapToItem", "getAutoSwapToItem()Ljava/lang/String;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Aura", "Triggerbot"};
      modeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Secret Aura Mode", null, strs, ((kotlin.jvm.functions.Function0) SecretAuraFeature::shouldAuraReadyPending), null, 36, null);
   }

   private boolean getPlaySound() {
      return (Boolean)playSoundSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private Number getWitherEssenceReach() {
      return (Number)witherEssenceReachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   @Subscribe
   private void onPreAlt(HandleKeybindsEvent.Pre pre) {
      if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive()) {
         if (!DungeonRouteRecorder.INSTANCE.isEntry() && !DungeonRouteExecutor.INSTANCE.isExtendedActive()) {
            if (!active) {
               Integer altUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
               byte sizeDp = 3;
               if (altUi != null && altUi == sizeDp) {
                  entriesMap.clear();
                  secondaryEntriesMap.clear();
                  active = true;
               }
            }

            if (this.getOnlyWhenHoldingItem().length() <= 0
               || MinecraftAccessor.getPlayer().getInventory().getSelectedItem().getHoverName().getString().contains(this.getOnlyWhenHoldingItem())) {
               switch (this.getMode()) {
                  case 0:
                     this.updateSecretAuraSecondary();
                     break;
                  case 1:
                     this.updateSecretAura();
               }
            }
         }
      }
   }

   public static final boolean shouldAuraReadyDeferred() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean canHandleSecretAura(SecretAuraFeature secretAuraFeature, BlockPos pos, BlockState blockState) {
      return secretAuraFeature.matchesBlockPosSecondary(pos, blockState);
   }

   private int getMode() {
      return ((Number)modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   private String getOnlyWhenHoldingItem() {
      return (String)onlyWhenHoldingItemSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   private Number getNormalReach() {
      return (Number)normalReachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private double resolveAmount() {
      return Math.max(this.getNormalReach().doubleValue(), this.getWitherEssenceReach().doubleValue());
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private Vec3 resolvePosition(BlockPos pos, BlockState blockState, Vec3 vec) {
      Vec3 vec2 = WorldUtils.lowerCornerOf(pos);
      Vec3 vec3 = (Vec3)blockState.getShape(MinecraftAccessor.getLevel(), pos).closestPointTo(vec.subtract(vec2)).orElse(null);
      return vec3 != null ? vec3.add(vec2) : null;
   }

   public static final boolean shouldAuraReadyPending() {
      return !INSTANCE.getEnabled();
   }


   private boolean matchesBlockPosAlt(BlockPos pos, BlockState blockState) {
      if (this.getAuraFov().floatValue() >= 360.0F) {
         return true;
      } else {
         Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
         Vec3 vec = this.resolvePosition(pos, blockState, eyePosition);
         if (vec == null) {
            return false;
         } else {
            Vec3 vec2 = vec;
            if (eyePosition.distanceToSqr(vec2) == 0.0) {
               return true;
            } else {
               Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(vec2, eyePosition);
               return Rotation.COMPANION.getRotationSecondary().computeDistance(rotation) <= this.getAuraFov().floatValue() / 2.0F;
            }
         }
      }
   }

   public static final class ClickedBlock {
      public final CooldownTimer timer;
      public boolean opened;

      public ClickedBlock(CooldownTimer timer2, boolean opened2) {
         this.timer = timer2;
         this.opened = opened2;
      }

      public ClickedBlock(CooldownTimer cooldownTimer, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            flag = false;
         }

         this(cooldownTimer, flag);
      }

      public final CooldownTimer getTimer() {
         return this.timer;
      }

      public final void setOpened(boolean opened2) {
         this.opened = opened2;
      }

      public final boolean isBlockReady() {
         return this.opened || !CooldownTimer.hasElapsedWithDefaults(this.timer, false, 1, null);
      }

      @Override
      public String toString() {
         return "ClickedBlock(timer=" + this.timer + ", opened=" + this.opened + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.timer.hashCode();
         return idx * 31 + Boolean.hashCode(this.opened);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SecretAuraFeature.ClickedBlock)) {
            return false;
         } else {
            SecretAuraFeature.ClickedBlock clickedBlock = (SecretAuraFeature.ClickedBlock)other;
            return (Objects.equals(this.timer, clickedBlock.timer)) && (this.opened == clickedBlock.opened);
         }
      }
   
      public ClickedBlock(CooldownTimer cooldownTimer) {
         this(cooldownTimer, false, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

}
