package zip.nebula.client.feature.combat.diana;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.DianaMacroFeature;
import zip.nebula.client.feature.combat.core.ShurikenThrowTask;
public final class DianaUtilityItemManager {
   public static final DianaUtilityItemManager INSTANCE = new DianaUtilityItemManager();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final OrderableMultiSelectSetting fireFreezeMobsSetting = SettingCategory.invokeWithDefaultsAlt(
      DianaMacroFeature.INSTANCE.getSettingCategory(),
      new int[0],
      "Fire Freeze Staff Mobs",
      null,
      DianaMacroFeature.INSTANCE.getTEXT_ARRAY(),
      CollectionsKt.listOf(new IconSource("diana")),
      null,
      null,
      100,
      null
   );
   public static final OrderableMultiSelectSetting iceSprayMobsSetting = SettingCategory.invokeWithDefaultsAlt(
      DianaMacroFeature.INSTANCE.getSettingCategory(),
      new int[0],
      "Ice Spray Wand Mobs",
      null,
      DianaMacroFeature.INSTANCE.getTEXT_ARRAY(),
      CollectionsKt.listOf(new IconSource("diana")),
      null,
      null,
      100,
      null
   );
   public static final OrderableMultiSelectSetting shurikenMobsSetting = SettingCategory.invokeWithDefaultsAlt(
      DianaMacroFeature.INSTANCE.getSettingCategory(),
      new int[0],
      "Extremely Real Shuriken Mobs",
      null,
      DianaMacroFeature.INSTANCE.getTEXT_ARRAY(),
      CollectionsKt.listOf(new IconSource("diana")),
      null,
      null,
      100,
      null
   );
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
   public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(1, DurationUnit.SECONDS);
   public static LivingEntity livingEntity;
   public static final ArrayDeque queue = new ArrayDeque();
   public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();

   private void updateUtilityItem() {
      this.resetUtilityItem();
      DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
   }

   public final void handleLivingEntity(LivingEntity livingEntity2, int idx) {
      if ((!(livingEntity != null) || (!livingEntity.isAlive())) || queue.isEmpty()) {
         this.resetUtilityItem();
         Pair[] pairs = new Pair[]{
            TuplesKt.to("FIRE_FREEZE_STAFF", this.getFireFreezeMobs()),
            TuplesKt.to("ICE_SPRAY_WAND", this.getIceSprayMobs()),
            TuplesKt.to("FAKE_SHURIKEN", this.getShurikenMobs())
         };
         List list = CollectionsKt.listOf(pairs);
         Iterable iterable = list;
         ArrayDeque arrayDeque = queue;
         Collection list2 = new ArrayList();

         for (Object item : iterable) {
            boolean matched;
            label58: {
               Pair pair = (Pair)item;
               String str = (String)pair.component1();
               int[] idxs = (int[])pair.component2();
               if (ArraysKt.contains(idxs, idx)) {
                  String[] strs = new String[]{str};
                  if (SkyBlockMenuHelper.INSTANCE.resolveCount(strs) != null) {
                     matched = true;
                     break label58;
                  }
               }

               matched = false;
            }

            if (matched) {
               list2.add(item);
            }
         }

         Iterable iterable2 = (List)list2;
         list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item2 : iterable2) {
            Pair pair2 = (Pair)item2;
            list2.add((String)pair2.getFirst());
         }

         arrayDeque.addAll((List)list2);
         if (!queue.isEmpty()) {
            livingEntity = livingEntity2;
            NebulaChatLogger.logText(
               DianaMacroFeature.INSTANCE.getMacroName(),
               "Stun combo queued: " + KotlinStdlib.joinToString(queue, null, null, null, 0, null, null, 63)
            );
         }
      }
   }

   public final void updateUtilityItemNow() {
      LivingEntity livingEntity2;
      if (livingEntity != null) {
         LivingEntity livingEntity3 = livingEntity;
         livingEntity2 = livingEntity3.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity3) ? livingEntity3 : null;
      } else {
         livingEntity2 = null;
      }

      LivingEntity livingEntity4 = livingEntity2;
      if (livingEntity4 != null && !queue.isEmpty()) {
         String str = (String)queue.first();
         if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), TIMEOUT_DURATION) > 0
            )
          {
            NebulaChatLogger.logText(
               DianaMacroFeature.INSTANCE.getMacroName(),
               "Couldn't use " + str + " within " + KotlinStdlib.durationToString(TIMEOUT_DURATION) + ", skipping it"
            );
            this.updateUtilityItemSafe();
         } else {
            String[] strs = new String[]{str};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
            if (intVal != null) {
               int idx = intVal;
               if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
                  if (DianaMacroFeature.INSTANCE.shouldDianaMacroNow()) {
                     HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
                  }
               } else if (Objects.equals(str, "FAKE_SHURIKEN")) {
                  if (ShurikenThrowTask.INSTANCE
                     .canLivingEntityNow(livingEntity4, new AimSettings(0.3), DianaMacroFeature.INSTANCE.getMacroName())) {
                     DianaMacroFeature.INSTANCE.getCooldownTimer().rewindByDuration(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
                     this.updateUtilityItemSafe();
                  }
               } else if ((double)livingEntity4.distanceTo(MinecraftAccessor.getPlayer()) > 4.0) {
                  if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), ACTIVE_TIMEOUT_DURATION)
                     > 0) {
                     NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "The mob stayed out of range of " + str + ", skipping it");
                     this.updateUtilityItemSafe();
                  }
               } else if (!RotationController.INSTANCE.isRunning()) {
                  RotationController.invokeWithDefaults(
                     RotationController.INSTANCE,
                     new EntityAim(livingEntity4, 4.0),
                     new AimSettings(0.3, true, false, null, null, ((Runnable) () -> DianaUtilityItemManager.handleLivingEntity(livingEntity4, str, idx)), 24, null),
                     false,
                     4,
                     null
                  );
               }
            } else {
               this.updateUtilityItemSafe();
            }
         }
      } else {
         this.updateUtilityItem();
      }
   }

   public final boolean hasUtilityItem() {
      boolean flag;
      if (livingEntity != null) {
         LivingEntity livingEntity2 = livingEntity;
         flag = livingEntity2.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity2);
      } else {
         flag = false;
      }

      if (flag && !queue.isEmpty()) {
         lastTriggeredAt = System.INSTANCE.now();
         return true;
      } else {
         this.resetUtilityItem();
         return false;
      }
   }

   private void updateUtilityItemSafe() {
      queue.removeFirst();
      lastTriggeredAt = System.INSTANCE.now();
      if (queue.isEmpty()) {
         this.updateUtilityItem();
      }
   }

   private int[] getIceSprayMobs() {
      return (int[])iceSprayMobsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(DianaUtilityItemManager.class, "fireFreezeMobs", "getFireFreezeMobs()[I", 0),
         new PropertyReference1Impl(DianaUtilityItemManager.class, "iceSprayMobs", "getIceSprayMobs()[I", 0),
         new PropertyReference1Impl(DianaUtilityItemManager.class, "shurikenMobs", "getShurikenMobs()[I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private int[] getShurikenMobs() {
      return (int[])shurikenMobsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final void handleLivingEntity(LivingEntity livingEntity2, String str, int idx) {
      INSTANCE.handleLivingEntityNow(livingEntity2, str, idx);
   }

   public final void resetUtilityItem() {
      livingEntity = null;
      ShurikenThrowTask.INSTANCE.updateShurikenThrow();
      queue.clear();
   }

   private int[] getFireFreezeMobs() {
      return (int[])fireFreezeMobsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private void handleLivingEntityNow(LivingEntity livingEntity2, String str, int idx) {
      if (DianaMacroFeature.INSTANCE.getMacroState() == DianaMacroFeature.MacroState.USING_STUN_ITEMS
         && Objects.equals(queue.firstOrNull(), str)
         && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == idx) {
         InputController.INSTANCE.rightClick();
         NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Used " + str);
         DianaMacroFeature.INSTANCE.getCooldownTimer().rewindByDuration(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
         this.updateUtilityItemSafe();
      }
   }
}
