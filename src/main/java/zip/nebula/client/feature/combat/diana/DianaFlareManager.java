package zip.nebula.client.feature.combat.diana;

import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.feature.fishing.FishingTargetScanner;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.DianaMacroFeature;
public final class DianaFlareManager {
   public static final DianaFlareManager INSTANCE = new DianaFlareManager();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final OrderableMultiSelectSetting selectedMobsSetting = SettingCategory.invokeWithDefaultsAlt(
      DianaMacroFeature.INSTANCE.getSettingCategory(),
      new int[0],
      "Flare Mobs",
      "Deploys the any flare in the hotbar when these mobs spawn and no flare is nearby.",
      DianaMacroFeature.INSTANCE.getTEXT_ARRAY(),
      CollectionsKt.listOf(new IconSource("diana")),
      null,
      null,
      96,
      null
   );
   public static boolean active;
   public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();

   public final void setYouDug(String str) {
      if (str.contains("You dug out")) {
         String[] text_array = DianaMacroFeature.INSTANCE.getTEXT_ARRAY();
         int idx = 0;
         int length = text_array.length;

         int index;
         index = -1;
         for (; idx < length; idx++) {

            String text = text_array[idx];
            if (str.contains(text)) {
               index = idx;
               break;
            }

            }

         int index2 = index;
         if (index2 != -1 && ArraysKt.contains(this.getSelectedMobs(), index2)) {
            active = true;
            NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), DianaMacroFeature.INSTANCE.getTEXT_ARRAY()[index2] + " spawned, placing Flare");
         }
      }
   }

   public final void updateDianaFlare() {
      active = false;
   }

   public final boolean shouldDianaFlare() {
      if (!active) {
         return false;
      } else {
         if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), DurationKt.toDuration(5, DurationUnit.SECONDS))
            > 0) {
            String[] strs = new String[]{"_FLARE"};
            if (SkyBlockMenuHelper.INSTANCE.resolveCount(strs) != null && !FishingTargetScanner.INSTANCE.isState()) {
               return true;
            }
         }

         active = false;
         return false;
      }
   }

   private int[] getSelectedMobs() {
      return (int[])selectedMobsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(DianaFlareManager.class, "selectedMobs", "getSelectedMobs()[I", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   public final void updateDianaFlareNow() {
      String[] strs = new String[]{"_FLARE"};
      Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
      if (intVal == null) {
         active = false;
         DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
      } else if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != intVal) {
         if (DianaMacroFeature.INSTANCE.shouldDianaMacroNow()) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, null, 6, null);
         }
      } else if (!HotbarSwapManager.INSTANCE.isState()) {
         InputController.INSTANCE.rightClick();
         lastTriggeredAt = System.INSTANCE.now();
         active = false;
         DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
      }
   }
}
