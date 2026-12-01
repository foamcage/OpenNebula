package zip.nebula.client.feature.dojo;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.UUID;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.model.StatusColorTier;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.world.WorldUtils;
public final class MasteryChallengeFeature implements FeatureBase {
   public static final MasteryChallengeFeature INSTANCE = new MasteryChallengeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory masteryChallengeCategory = ConfigManager.getOrCreateCategoryWithDefaults(DojoModule.INSTANCE.getConfigManager(), "Mastery Challenge", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Aimbot", "Auto-aims and shoots wool targets.", null, null, 24, null
   );
   public static final SliderSetting rotSpeedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.6, "Rotation Speed", "Lower = faster aim. 0.6 matches the original 1.8.9 default.", 0.1, 1.0, 1, null, null, null, 448, null
   );
   public static final DropdownSetting targetSelectionDelegate;
   public static final SliderSetting shootInAdvanceSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      250.0,
      "Shoot In Advance",
      "Time in ms to start aiming before a wool turns into a shootable colour.",
      0.0,
      1000.0,
      0,
      null,
      null,
      null,
      480,
      null
   );
   public static final Regex MATCH_PATTERN = new Regex("(\\d):(\\d{3})");
   public static final CooldownTimer context = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
   public static final Map lookupMap = new LinkedHashMap();
   public static boolean enabled;
   public static MasteryChallengeFeature.MasteryTarget masteryTarget;
   public static UUID uuidSerializer;
   public static RotationHandle contextPrimary;
   public static BlockPos blockPos;
   public static int count = -1;

   private void applyMasteryTarget(MasteryChallengeFeature.MasteryTarget masteryTarget2) {
      if (!RotationController.INSTANCE.isRunning()) {
         contextPrimary = RotationController.INSTANCE
            .computeRotationHandle(
               new ViewAim(this.computeRotation(masteryTarget2), 0.5F, 2.0F),
               new AimSettings(this.getRotSpeed().doubleValue(), true, false, null, ((Runnable) () -> MasteryChallengeFeature.processMasteryTarget(masteryTarget2)), null, 44, null),
               !Objects.equals(masteryTarget2.getPos(), blockPos)
            );
         blockPos = masteryTarget2.getPos();
      }
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled() && DojoArenaState.INSTANCE.isEnabled() && DojoArenaState.INSTANCE.getDojoChallengeType() == DojoChallengeType.Mastery) {
         enabled = true;
         if (count != this.getTargetSelection()) {
            if (count != -1) {
               this.updateState();
            }

            count = this.getTargetSelection();
         }

         int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
         if (selectedSlot == 8) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
         } else if (selectedSlot != 0) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, 0, false, null, 6, null);
         } else {
            MasteryChallengeFeature.MasteryTarget masteryTarget2 = masteryTarget;
            if (masteryTarget2 != null) {
               if (!masteryTarget2.getTimeEntity().isRemoved() && this.resolveGreenEnumForBlockPos(masteryTarget2.getPos()) != null) {
                  this.applyMasteryTarget(masteryTarget2);
                  if ((contextPrimary != null) && (contextPrimary.isState())) {
                     ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(0);
                     if (itemStack.getItem() instanceof BowItem) {
                        float powerForTime = BowItem.getPowerForTime(MinecraftAccessor.getPlayer().getTicksUsingItem());
                        if (!(powerForTime <= 0.9F)) {
                           lookupMap.put(masteryTarget2.getTimeEntity().getUUID(), System.currentTimeMillis());
                           masteryTarget = null;
                           context.reset();
                           InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
                        }
                     }
                  }
               } else {
                  masteryTarget = null;
                  RotationController.INSTANCE.stopTask();
                  InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
               }
            } else if (CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)
               && MinecraftAccessor.getPlayer().getMainHandItem().getItem() instanceof BowItem) {
               InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
               final kotlin.jvm.functions.Function1 captured1 = entry -> MasteryChallengeFeature.matchesEntry((java.util.Map.Entry) entry);
               lookupMap.entrySet().removeIf(((java.util.function.Predicate) arg -> MasteryChallengeFeature.matchesFunction(captured1, arg)));
               List items = this.getItems();
               UUID uuid = uuidSerializer;
               if (uuid != null) {
                  Iterable iterable = items;
                  Iterator it = iterable.iterator();

                  Object obj;
                  obj = null;
                  while (it.hasNext()) {

                     Object item = it.next();
                     MasteryChallengeFeature.MasteryTarget masteryTarget3 = (MasteryChallengeFeature.MasteryTarget)item;
                     if (Objects.equals(masteryTarget3.getTimeEntity().getUUID(), uuid)) {
                        obj = item;
                        break;
                     }
                  }

                  MasteryChallengeFeature.MasteryTarget masteryTarget4 = (MasteryChallengeFeature.MasteryTarget)obj;
                  if (masteryTarget4 != null) {
                     if (this.checkNativeMasteryTarget(masteryTarget4)) {
                        uuidSerializer = null;
                        masteryTarget = masteryTarget4;
                        this.applyMasteryTarget(masteryTarget4);
                     } else {
                        this.applyMasteryTarget(masteryTarget4);
                     }

                     return;
                  }

                  uuidSerializer = null;
                  RotationController.INSTANCE.stopTask();
               }

               if (!RotationController.INSTANCE.isRunning()) {
                  MasteryChallengeFeature.MasteryTarget masteryTarget5 = this.resolveMasteryTargetForItems(items);
                  if (masteryTarget5 == null) {
                     MasteryChallengeFeature.MasteryTarget masteryTarget6 = this.resolveMasteryTargetForItemsPrimary(items);
                     if (masteryTarget6 == null) {
                     } else {
                        MasteryChallengeFeature.MasteryTarget masteryTarget7 = masteryTarget6;
                        uuidSerializer = masteryTarget7.getTimeEntity().getUUID();
                        this.applyMasteryTarget(masteryTarget7);
                     }
                  } else {
                     masteryTarget = masteryTarget5;
                     this.applyMasteryTarget(masteryTarget5);
                  }
               }
            }
         }
      } else {
         if (enabled) {
            this.updateStatePrimary();
         }
      }
   }

   public static final boolean matchesFunction(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }


   private MasteryChallengeFeature.MasteryTarget resolveMasteryTargetForItems(List list) {
      Iterable iterable = list;
      Collection list2 = new ArrayList();
      int idx = 0;

      for (Object item : iterable) {
         MasteryChallengeFeature.MasteryTarget masteryTarget2 = (MasteryChallengeFeature.MasteryTarget)item;
         if (this.checkNativeMasteryTarget(masteryTarget2)) {
            list2.add(item);
         }
      }

      iterable = (List)list2;
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item2 = it.next();
         if (!it.hasNext()) {
            obj = item2;
         } else {
            MasteryChallengeFeature.MasteryTarget masteryTarget3 = (MasteryChallengeFeature.MasteryTarget)item2;
            idx = masteryTarget3.getCount();

            do {
               Object item3 = it.next();
               MasteryChallengeFeature.MasteryTarget masteryTarget4 = (MasteryChallengeFeature.MasteryTarget)item3;
               int count2 = masteryTarget4.getCount();
               if (idx > count2) {
                  item2 = item3;
                  idx = count2;
               }
            } while (it.hasNext());

            obj = item2;
         }
      }

      return (MasteryChallengeFeature.MasteryTarget)obj;
   }


   private void updateState() {
      if (masteryTarget != null || uuidSerializer != null) {
         RotationController.INSTANCE.stopTask();
      }

      if (contextPrimary != null) {
         contextPrimary.processTarget();
      }

      contextPrimary = null;
      blockPos = null;
      masteryTarget = null;
      uuidSerializer = null;
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
   }



   private int getTargetSelection() {
      return ((Number)targetSelectionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      if (MinecraftAccessor.getPlayer() != null
         && this.getEnabled()
         && DojoArenaState.INSTANCE.isEnabled()
         && DojoArenaState.INSTANCE.getDojoChallengeType() == DojoChallengeType.Mastery) {
         if (MinecraftAccessor.getInstance().options.keyUse.isDown()) {
            int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
            Packet packet = receive.getPacket();
            switch ((Object) (packet)) {
               case ClientboundContainerSetSlotPacket _ -> {
      if (((ClientboundContainerSetSlotPacket)packet).getContainerId() != 0) {
                     return;
                  }
      if (((ClientboundContainerSetSlotPacket)packet).getSlot() - 36 != selectedSlot) {
                     return;
                  }
      if (!(((ClientboundContainerSetSlotPacket)packet).getItem().getItem() instanceof BowItem)) {
                     return;
                  }
      receive.cancel();
               }
               case ClientboundContainerSetContentPacket _ -> {
      if (((ClientboundContainerSetContentPacket)packet).containerId() != 0) {
                     return;
                  }
      int idx = 36 + selectedSlot;
      if (idx >= ((ClientboundContainerSetContentPacket)packet).items().size()) {
                     return;
                  }
      if (!(((ItemStack)((ClientboundContainerSetContentPacket)packet).items().get(idx)).getItem() instanceof BowItem)) {
                     return;
                  }
      ((ClientboundContainerSetContentPacket)packet).items().set(idx, MinecraftAccessor.getPlayer().getInventory().getItem(selectedSlot));
               }
               case null, default -> {}
            }
         }
      }
   }

   public static final void processMasteryTarget(MasteryChallengeFeature.MasteryTarget masteryTarget2) {
      if (Objects.equals(masteryTarget, masteryTarget2)) {
         masteryTarget = null;
      }
   }


   private Number getShootInAdvance() {
      return (Number)shootInAdvanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private List getItems() {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      double value = 30.0;
      AABB bounds = new AABB(
         vec.x - value - (double)1,
         vec.y - value - (double)1,
         vec.z - value - (double)1,
         vec.x + value + (double)1,
         vec.y + value + (double)1,
         vec.z + value + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      return SequencesKt.toList(
         SequencesKt.mapNotNull(
            SequencesKt.filter(
               SequencesKt.filter(SequencesKt.filter(sequence, MasteryChallengeFeature.ConsumerCallbackPrimary.INSTANCE), new MasteryChallengeFeature.ConsumerCallback(vec, value)),
               ((kotlin.jvm.functions.Function1) armorStand -> MasteryChallengeFeature.matchesArmorStand((ArmorStand) armorStand))
            ),
            ((kotlin.jvm.functions.Function1) armorStand -> MasteryChallengeFeature.computeMasteryTarget((ArmorStand) armorStand))
         )
      );
   }

   @Override
   public SettingCategory getSettingCategory() {
      return masteryChallengeCategory;
   }











   private MasteryChallengeFeature.MasteryTarget resolveMasteryTargetForItemsPrimary(List list) {
      return switch (this.getTargetSelection()) {
         case 0 -> {
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            int idx = 0;

            for (Object item : iterable) {
               MasteryChallengeFeature.MasteryTarget masteryTarget2 = (MasteryChallengeFeature.MasteryTarget)item;
               if (masteryTarget2.getColor() != StatusColorTier.Red) {
                  list2.add(item);
               }
            }

            iterable = (List)list2;
            Iterator it = iterable.iterator();
            Object obj;
            if (!it.hasNext()) {
               obj = null;
            } else {
               Object item3 = it.next();
               if (!it.hasNext()) {
                  obj = item3;
               } else {
                  MasteryChallengeFeature.MasteryTarget masteryTarget3 = (MasteryChallengeFeature.MasteryTarget)item3;
                  idx = masteryTarget3.getCount();

                  do {
                     Object item4 = it.next();
                     MasteryChallengeFeature.MasteryTarget masteryTarget4 = (MasteryChallengeFeature.MasteryTarget)item4;
                     int count2 = masteryTarget4.getCount();
                     if (idx > count2) {
                        item3 = item4;
                        idx = count2;
                     }
                  } while (it.hasNext());

                  obj = item3;
               }
            }

            yield (MasteryChallengeFeature.MasteryTarget)obj;
         }
         case 1 -> {
            Iterable iterable2 = list;
            Collection list3 = new ArrayList();
            int index = 0;

            for (Object item2 : iterable2) {
               MasteryChallengeFeature.MasteryTarget masteryTarget5 = (MasteryChallengeFeature.MasteryTarget)item2;
               if (masteryTarget5.getColor() == StatusColorTier.Green) {
                  list3.add(item2);
               }
            }

            iterable2 = (List)list3;
            Iterator it2 = iterable2.iterator();
            Object item5;
            if (!it2.hasNext()) {
               item5 = null;
            } else {
               Object item6 = it2.next();
               if (!it2.hasNext()) {
                  item5 = item6;
               } else {
                  MasteryChallengeFeature.MasteryTarget masteryTarget6 = (MasteryChallengeFeature.MasteryTarget)item6;
                  index = masteryTarget6.getCount();

                  do {
                     Object item7 = it2.next();
                     MasteryChallengeFeature.MasteryTarget masteryTarget7 = (MasteryChallengeFeature.MasteryTarget)item7;
                     int count3 = masteryTarget7.getCount();
                     if (index > count3) {
                        item6 = item7;
                        index = count3;
                     }
                  } while (it2.hasNext());

                  item5 = item6;
               }
            }

            yield (MasteryChallengeFeature.MasteryTarget)item5;
         }
         case 2 -> {
            Iterable iterable3 = list;
            Iterator it3 = iterable3.iterator();
            Object item8;
            if (!it3.hasNext()) {
               item8 = null;
            } else {
               Object item9 = it3.next();
               if (!it3.hasNext()) {
                  item8 = item9;
               } else {
                  MasteryChallengeFeature.MasteryTarget masteryTarget8 = (MasteryChallengeFeature.MasteryTarget)item9;
                  int count4 = masteryTarget8.getCount();

                  do {
                     Object item10 = it3.next();
                     MasteryChallengeFeature.MasteryTarget masteryTarget9 = (MasteryChallengeFeature.MasteryTarget)item10;
                     int count5 = masteryTarget9.getCount();
                     if (count4 > count5) {
                        item9 = item10;
                        count4 = count5;
                     }
                  } while (it3.hasNext());

                  item8 = item9;
               }
            }

            yield (MasteryChallengeFeature.MasteryTarget)item8;
         }
         default -> null;
      };
   }

   private long computeTimestamp(MasteryChallengeFeature.MasteryTarget masteryTarget2) {
      return RangesKt.coerceIn(
         MathKt.roundToLong(
            (float)Math.pow(
                  (double)Rotation.COMPANION
                     .getRotationSecondary()
                     .computeDistance(
                        Rotation.Companion.invokeWithDefaultsSecondary(
                           Rotation.COMPANION, WorldUtils.centerOf(masteryTarget2.getPos()), null, 2, null
                        )
                     ),
                  (double)0.9F
               )
               * (float)8
         ),
         2L,
         500L
      );
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MasteryChallengeFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(MasteryChallengeFeature.class, "rotSpeed", "getRotSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(MasteryChallengeFeature.class, "targetSelection", "getTargetSelection()I", 0),
         new PropertyReference1Impl(MasteryChallengeFeature.class, "shootInAdvance", "getShootInAdvance()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Only Red", "Red + Yellow", "All"};
      targetSelectionDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Target Selection", "Which wool stages to target. Lower = safer scoring, higher = more shots per round.", strs, null, null, 48, null
      );
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfdc290}
    * JNI Export: {@code Java_zip_nebula_client_llllllIIlllIlIIIIIIllIIIIllIIlIIIIIIllIlllIIllllIIlllIIIlIlIlllI__00024obliqa}
    * Original Class: {@code zip/nebula/client/llllllIIlllIlIIIIIIllIIIIllIIlIIIIIIllIlllIIllllIIlllIIIlIlIlllI}
    */
   private static native void $obliqa();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfdc290} ({@code Java_zip_nebula_client_llllllIIlllIlIIIIIIllIIIIllIIlIIIIIIllIlllIIllllIIlllIIIlIlIlllI__00024obliqa})
    * Original Class: {@code zip/nebula/client/llllllIIlllIlIIIIIIllIIIIllIIlIIIIIIllIlllIIllllIIlllIIIlIlIlllI}
    * @jniSymbol {@code lIllIIIIllIIlIlIIlllIIIIIlIIlIIlIlllIllllllIIlIIIlIlllIlIlllIlIl}
    */
   private final native boolean checkNativeMasteryTarget(MasteryChallengeFeature.MasteryTarget masteryTarget2);

   private Number getRotSpeed() {
      return (Number)rotSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean matchesArmorStand(ArmorStand armorStand) {
      return !lookupMap.containsKey(armorStand.getUUID());
   }

   public static final MasteryChallengeFeature.MasteryTarget computeMasteryTarget(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            String str = text;
            MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
            if (match == null) {
               return null;
            }

            MatchResult match2 = match;
            Integer parsedInt = StringsKt.toIntOrNull((String)match2.getGroupValues().get(1));
            if (parsedInt == null) {
               return null;
            }

            int idx = parsedInt;
            Integer parsedInt2 = StringsKt.toIntOrNull((String)match2.getGroupValues().get(2));
            if (parsedInt2 == null) {
               return null;
            }

            int index = parsedInt2;
            BlockPos pos = armorStand.blockPosition();
            BlockPos pos2 = null;
            double MAX_VALUE = Double.MAX_VALUE;

            for (int i = -1; i < 2; i++) {
               for (int j = -1; j < 2; j++) {
                  for (int k = 1; k < 4; k++) {
                     BlockPos pos3 = pos.offset(i, k, j);
                     if (MinecraftAccessor.getLevel().getBlockState(pos3).is(BlockTags.WOOL)) {
                        double distSq = armorStand.position().distanceToSqr(WorldUtils.centerOf(pos3));
                        if (distSq < MAX_VALUE) {
                           pos2 = pos3;
                           MAX_VALUE = distSq;
                        }
                     }
                  }
               }
            }

            if (pos2 == null) {
               return null;
            }

            StatusColorTier statusColorTier = INSTANCE.resolveGreenEnumForBlockPos(pos2);
            if (statusColorTier == null) {
               return null;
            }

            StatusColorTier statusColorTier2 = statusColorTier;
            return new MasteryChallengeFeature.MasteryTarget(statusColorTier2, pos2, idx * 1000 + index, armorStand);
         }
      }

      return null;
   }

   private Rotation computeRotation(MasteryChallengeFeature.MasteryTarget masteryTarget2) {
      Vec3 vec = WorldUtils.centerOf(masteryTarget2.getPos());
      double value = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) / 20.0;
      return Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec.add(0.0, value, 0.0), null, 2, null);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (enabled) {
         this.updateStatePrimary();
      }

      lookupMap.clear();
   }

   private void updateStatePrimary() {
      this.updateState();
      count = -1;
      enabled = false;
   }

   private StatusColorTier resolveGreenEnumForBlockPos(BlockPos pos) {
      Block block = MinecraftAccessor.getLevel().getBlockState(pos).getBlock();
      return Objects.equals(block, Blocks.WOOL.lime())
         ? StatusColorTier.Green
         : (Objects.equals(block, Blocks.WOOL.yellow()) ? StatusColorTier.Yellow : (Objects.equals(block, Blocks.WOOL.red()) ? StatusColorTier.Red : null));
   }


   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean matchesEntry(Entry entry) {
      return System.currentTimeMillis() - ((Number)entry.getValue()).longValue() > 3000L;
   }

   public static final class ConsumerCallback implements Function1 {
      public final Vec3 vec;
      public final double distance;

      public ConsumerCallback(Vec3 vec2, double distance2) {
         this.vec = vec2;
         this.distance = distance2;
      }

      public final Boolean resolveFlagForEntity(Entity entity) {
         return entity.position().distanceTo(this.vec) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForEntity((Entity)obj);
      }
   }

   public static final class ConsumerCallbackPrimary implements Function1 {
      public static final MasteryChallengeFeature.ConsumerCallbackPrimary INSTANCE = new MasteryChallengeFeature.ConsumerCallbackPrimary();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public final static class MasteryTarget {
      public final StatusColorTier color;
      public final BlockPos pos;
      public final int timeLeft;
      public final ArmorStand timeEntity;

      public final ArmorStand getTimeEntity() {
         return this.timeEntity;
      }

      public final StatusColorTier getColor() {
         return this.color;
      }

      public final int getCount() {
         return this.timeLeft + this.color.getCount();
      }

      public MasteryTarget(StatusColorTier color2, BlockPos pos2, int timeLeft2, ArmorStand timeEntity2) {
         this.color = color2;
         this.pos = pos2;
         this.timeLeft = timeLeft2;
         this.timeEntity = timeEntity2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MasteryChallengeFeature.MasteryTarget)) {
            return false;
         } else {
            MasteryChallengeFeature.MasteryTarget masteryTarget2 = (MasteryChallengeFeature.MasteryTarget)other;
            if (this.color != masteryTarget2.color) {
               return false;
            } else if (!Objects.equals(this.pos, masteryTarget2.pos)) {
               return false;
            } else {
               return !(this.timeLeft != masteryTarget2.timeLeft) && (Objects.equals(this.timeEntity, masteryTarget2.timeEntity));
            }
         }
      }

      @Override
      public String toString() {
         ArmorStand timeEntity2 = this.timeEntity;
         int timeLeft2 = this.timeLeft;
         BlockPos pos2 = this.pos;
         StatusColorTier color2 = this.color;
         return "MasteryTarget(color=" + color2 + ", pos=" + pos2 + ", timeLeft=" + timeLeft2 + ", timeEntity=" + timeEntity2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.color.hashCode();
         idx = idx * 31 + this.pos.hashCode();
         idx = idx * 31 + Integer.hashCode(this.timeLeft);
         return idx * 31 + this.timeEntity.hashCode();
      }

      public final BlockPos getPos() {
         return this.pos;
      }

      public final int getTimeLeft() {
         return this.timeLeft;
      }
   }
}
