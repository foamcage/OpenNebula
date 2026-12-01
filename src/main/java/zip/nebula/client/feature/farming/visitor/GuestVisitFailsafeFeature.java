package zip.nebula.client.feature.farming.visitor;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.failsafes.reaction.FailsafeAlertsFeature;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.failsafes.detector.FailsafeFlashOverlay;
import zip.nebula.client.feature.failsafes.detector.LowBpsFailsafe;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.farming.FarmingModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class GuestVisitFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final GuestVisitFailsafeFeature INSTANCE = new GuestVisitFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String GUEST_VISIT = "Guest Visit";
   public static final SettingCategory guestVisitFailsafeCategory = ConfigManager.getOrCreateCategoryWithDefaults(FarmingModule.INSTANCE.getConfigManager(), "Guest Visit Failsafe", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Pause On Guest Visit", "Pauses farming while a guest is in your Garden", null, null, 24, null
   );
   public static final ToggleSetting flashSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Flash The Screen", null, ((kotlin.jvm.functions.Function0) GuestVisitFailsafeFeature::isInactivePrimary), null, 20, null
   );
   public static final ToggleSetting soundSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Play Sound", null, ((kotlin.jvm.functions.Function0) GuestVisitFailsafeFeature::isInactiveSecondary), null, 20, null
   );
   public static final ToggleSetting notificationSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Send System Notification", null, ((kotlin.jvm.functions.Function0) GuestVisitFailsafeFeature::isInactive), null, 20, null
   );
   public static final StringListSetting ignoredGuestsSetting = FeatureBase.listSettingWithDefaults(
      INSTANCE, CollectionsKt.emptyList(), "Ignored Guests", "Usernames that don't pause farming", 0, 0, ((kotlin.jvm.functions.Function0) GuestVisitFailsafeFeature::isInactiveFallback), null, 88, null
   );
   public static final Regex MATCH_PATTERN = new Regex("\\[SkyBlock] (.+) is visiting Your Garden!");
   public static final Regex GUESTS_PATTERN = new Regex("Guests \\((\\d+)\\)");
   public static final CooldownTimer context = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));

   @Override
   public String getFailsafeName() {
      return GUEST_VISIT;
   }


   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getEnabled();
   }

   private boolean getFlash() {
      return (Boolean)flashSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }



   @Override
   public void triggerFailsafe(Object obj) {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         MacroBase macroBase = activeMacro;
         if (!macroBase.isPaused() && !macroBase.isPausedOrTravelling()) {
            macroBase.pause(MacroInterruptType.GUEST);
            context.reset();
            String str = obj + " is visiting your Garden, pausing until they leave.";
            NebulaChatLogger.processTextPrimary(this.getFailsafeName(), str);
            if (this.getFlash()) {
               FailsafeFlashOverlay.INSTANCE.startFlash();
            }

            if (this.getSound()) {
               FailsafeAlertsFeature.INSTANCE.updateFailsafeAlerts();
            }

            if (this.getNotification()) {
               DesktopNotificationService.INSTANCE.processText(this.getFailsafeName() + " - " + MinecraftAccessor.getInstance().getUser().getName(), str);
            }
         }
      }
   }




   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      MatchResult match = MATCH_PATTERN.matchEntire(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()));
      if (match != null) {
         List groups = match.getGroupValues();
         if (groups != null) {
            String str = (String)groups.get(1);
            if (str != null) {
               String text = str;
               if (!this.canHandleLabel(text)) {
                  this.triggerFailsafe(text);
               }

               return;
            }
         }
      }
   }

   private boolean getNotification() {
      return (Boolean)notificationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         MacroBase macroBase = activeMacro;
         if (!SkyBlockProfileTracker.INSTANCE.isProfileReady()) {
            int count = this.getCount();
            if (macroBase.getPauseReason() != MacroInterruptType.GUEST) {
               if (count > 0) {
                  this.triggerFailsafe("A guest");
               }
            } else if (count <= 0 && CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
               NebulaChatLogger.processText(this.getFailsafeName(), "The guests left, resuming.");
               macroBase.unpause(MacroInterruptType.GUEST);
            }
         }
      }
   }

   private boolean canHandleLabel(String str) {
      CharSequence text = str;
      char[] chs = new char[]{' '};
      Iterable iterable = KotlinReflectBridge.StringsKt_split$default_2(text, chs, false, 0, 6, null);
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         while (true) {
            if (!it.hasNext()) {
               flag = false;
               break;
            }

            Object obj = it.next();
            String text2 = (String)obj;
            CharSequence text3 = text2;
            int idx = 0;
            int index = text3.length() - 1;
            boolean matched = false;

            while (idx <= index) {
               int index2 = !matched ? idx : index;
               char ch = text3.charAt(index2);
               boolean matched2 = !Character.isLetterOrDigit(ch) && ch != '_';
               if (!matched) {
                  if (!matched2) {
                     matched = true;
                  } else {
                     idx++;
                  }
               } else {
                  if (!matched2) {
                     break;
                  }

                  index--;
               }
            }

            String text4 = text3.subSequence(idx, index + 1).toString();
            Iterable ignoredGuests = INSTANCE.getIgnoredGuests();
            if (ignoredGuests instanceof Collection && ((Collection)ignoredGuests).isEmpty()) {
               flag = false;
            } else {
               Iterator it2 = ignoredGuests.iterator();

               flag = false;
               while (it2.hasNext()) {

                  Object item = it2.next();
                  String text5 = (String)item;
                  if (StringsKt.equals(StringsKt.trim(text5).toString(), text4, true)) {
                     flag = true;
                     break;
                  }
               }
            }

            if (flag) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }


   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getEnabled();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return guestVisitFailsafeCategory;
   }












   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEnabled();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(GuestVisitFailsafeFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(GuestVisitFailsafeFeature.class, "flash", "getFlash()Z", 0),
         new PropertyReference1Impl(GuestVisitFailsafeFeature.class, "sound", "getSound()Z", 0),
         new PropertyReference1Impl(GuestVisitFailsafeFeature.class, "notification", "getNotification()Z", 0),
         new PropertyReference1Impl(GuestVisitFailsafeFeature.class, "ignoredGuests", "getIgnoredGuests()Ljava/util/List;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getSound() {
      return (Boolean)soundSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private List getIgnoredGuests() {
      return (List)ignoredGuestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }


   private int getCount() {
      Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();
      int idx = 0;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(strippedLines, 10));
      int index = 0;

      for (Object item : strippedLines) {
         String str = (String)item;
         list.add(StringsKt.trim(str).toString());
      }

      List list2 = (List)list;
      int index2 = 0;
      Iterator it = list2.iterator();

      int index3;
      index3 = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         String text = (String)obj;
         if (GUESTS_PATTERN.matches(text)) {
            index3 = index2;
            break;
         }

         index2++;
      }

      int index4 = index3;
      if (index4 < 0) {
         return 0;
      } else {
         idx = Integer.parseInt((String)GUESTS_PATTERN.matchEntire((CharSequence)list2.get(index4)).getGroupValues().get(1));
         Iterable iterable = CollectionsKt.drop(list2, index4 + 1);
         ArrayList list3 = new ArrayList();

         for (Object item2 : iterable) {
            String text2 = (String)item2;
            if (text2.length() <= 0) {
               break;
            }

            list3.add(item2);
         }

         List list4 = list3;
         Iterable iterable2 = list4;
         if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
            index3 = 0;
         } else {
            index = 0;

            for (Object item3 : iterable2) {
               String text3 = (String)item3;
               if (this.canHandleLabel(text3)) {
                  if (++index < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            index3 = index;
         }

         int index5 = index3;
         return idx - index5;
      }
   }
}
