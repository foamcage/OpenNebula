package zip.nebula.client.feature.dungeonutils.m7;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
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
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.M7DragonDeathTracker;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.room.DungeonListener;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
public final class M7DragonSplitsFeature implements FeatureBase {
   public static final M7DragonSplitsFeature INSTANCE = new M7DragonSplitsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory m7DragonSplitsCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "M7 Dragon Splits", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable M7 Dragon Splits", null, null, null, 28, null);
   public static final TextSetting tieOrderSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE,
      "robpg",
      "Same Tick Priority",
      "Decides between dragons that spawn on the same tick. Each color once: r, o, g, b, p.",
      5,
      ((kotlin.jvm.functions.Function0) M7DragonSplitsFeature::shouldSplitsReadyExtra),
      null,
      32,
      null
   );
   public static final DropdownSetting soloClassDelegate;
   public static final ToggleSetting soloFirstOnlySetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Solo First Dragons Only",
      "The solo class only splits off on the first two dragons.",
      ((kotlin.jvm.functions.Function0) M7DragonSplitsFeature::shouldSplitsReadyAuxiliary),
      null,
      16,
      null
   );
   public static final DropdownSetting classOverrideDelegate;
   public static final ToggleSetting alertSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Assignment Alert", null, ((kotlin.jvm.functions.Function0) M7DragonSplitsFeature::shouldSplitsReadyCached), null, 20, null
   );
   public static final ToggleSetting laterAlertsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Later Spawn Alerts", null, ((kotlin.jvm.functions.Function0) M7DragonSplitsFeature::shouldSplitsReadyFallback), null, 20, null
   );
   public static final ToggleSetting alertSoundSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Assignment Sound", null, ((kotlin.jvm.functions.Function0) M7DragonSplitsFeature::shouldSplitsReadySecondary), null, 20, null
   );
   public static final SliderSetting alertDurationSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.0, "Alert Seconds", null, 0.5, 5, 1, null, ((kotlin.jvm.functions.Function0) M7DragonSplitsFeature::shouldSplitsReadyAlt), null, 324, null
   );
   public static final SliderSetting textSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Title Text Size", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) M7DragonSplitsFeature::shouldSplitsReadyDeferred), null, 324, null
   );
   public static final ToggleSetting decisionHudSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Decision HUD", null, ((kotlin.jvm.functions.Function0) M7DragonSplitsFeature::shouldSplitsReady), null, 20, null
   );
   public static M7DragonType red;
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf("");
   public static String TEXT = "";
   public static String ALT_TEXT = "";
   public static List entriesList = CollectionsKt.emptyList();
   public static long timestamp;
   public static String SECONDARY_TEXT = "";

   private String getTieOrder() {
      return (String)tieOrderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean shouldSplitsReady() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldSplitsReadySecondary() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAlert();
   }

   private boolean getAlertSound() {
      return (Boolean)alertSoundSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private int getClassOverride() {
      return ((Number)classOverrideDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
   }

   public static final boolean shouldSplitsReadyAlt() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAlert();
   }

   @Subscribe
   private void onRender2DEvent(Render2DEvent render2DEvent) {
      if (this.getEnabled() && this.getAlert() && DungeonListener.INSTANCE.isHealth() && System.nanoTime() < timestamp) {
         ScreenTitleManager.showTitleDefault(
            ScreenTitleManager.INSTANCE,
            this,
            SECONDARY_TEXT,
            ScreenTitleManager.TitlePosition.ABOVE,
            null,
            this.getTextSize().floatValue(),
            Color.WHITE.getRGB(),
            false,
            null,
            200,
            null
         );
      } else {
         ScreenTitleManager.INSTANCE.removeTitle(this);
      }
   }

   public static final boolean shouldSplitsReadyFallback() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAlert();
   }


   public static final CharSequence resolveText(M7DragonAttempt m7DragonAttempt) {
      return m7DragonAttempt.getColor().getLabel();
   }




   public static final boolean shouldSplitsReadyExtra() {
      return !INSTANCE.getEnabled();
   }

   public final M7DragonType getRed() {
      return red;
   }

   public static final boolean shouldSplitsReadyAuxiliary() {
      return !INSTANCE.getEnabled() || INSTANCE.getSoloClass() == 0;
   }

   private Number getAlertDuration() {
      return (Number)alertDurationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }


   public static final boolean shouldSplitsReadyExtended() {
      return !INSTANCE.getEnabled();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return m7DragonSplitsCategory;
   }





   public static final boolean shouldSplitsReadyDeferred() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAlert();
   }





   public final boolean getDecisionHud() {
      return (Boolean)decisionHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }



   public static final CharSequence resolveTextSecondary(M7DragonAttempt m7DragonAttempt) {
      return m7DragonAttempt.getColor() + ":" + m7DragonAttempt.getAttemptNumber();
   }

   public static final boolean shouldSplitsReadyPending() {
      return !INSTANCE.getEnabled();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(M7DragonSplitsFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(M7DragonSplitsFeature.class, "tieOrder", "getTieOrder()Ljava/lang/String;", 0),
         new PropertyReference1Impl(M7DragonSplitsFeature.class, "soloClass", "getSoloClass()I", 0),
         new PropertyReference1Impl(M7DragonSplitsFeature.class, "soloFirstOnly", "getSoloFirstOnly()Z", 0),
         new PropertyReference1Impl(M7DragonSplitsFeature.class, "classOverride", "getClassOverride()I", 0),
         new PropertyReference1Impl(M7DragonSplitsFeature.class, "alert", "getAlert()Z", 0),
         new PropertyReference1Impl(M7DragonSplitsFeature.class, "laterAlerts", "getLaterAlerts()Z", 0),
         new PropertyReference1Impl(M7DragonSplitsFeature.class, "alertSound", "getAlertSound()Z", 0),
         new PropertyReference1Impl(M7DragonSplitsFeature.class, "alertDuration", "getAlertDuration()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(M7DragonSplitsFeature.class, "textSize", "getTextSize()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(M7DragonSplitsFeature.class, "decisionHud", "getDecisionHud()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"None", "Healer", "Tank"};
      soloClassDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Solo Class", "This class takes the dragon that spawns later instead.", strs, ((kotlin.jvm.functions.Function0) M7DragonSplitsFeature::shouldSplitsReadyPending), null, 32, null
      );
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Automatic", "Archer", "Berserk", "Healer", "Mage", "Tank"};
      classOverrideDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Class Override", null, strs2, ((kotlin.jvm.functions.Function0) M7DragonSplitsFeature::shouldSplitsReadyExtended), null, 36, null);
   }

   private void updateUiState(String str) {
      MutableState state = uiState;
      state.setValue(str);
   }

   private boolean getSoloFirstOnly() {
      return (Boolean)soloFirstOnlySetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private Number getTextSize() {
      return (Number)textSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled() && DungeonListener.INSTANCE.isHealth()) {
         M7DragonDeathTracker health = DungeonListener.INSTANCE.getHealth();
         String str = KotlinStdlib.joinToString(health.getOrderedMap().values(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) m7DragonAttempt -> M7DragonSplitsFeature.resolveTextSecondary((M7DragonAttempt) m7DragonAttempt)), 31);
         if (!Objects.equals(str, ALT_TEXT)) {
            ALT_TEXT = str;
            entriesList = health.getItems();
         }

         List list = entriesList;
         Iterable iterable = list;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            label156: {
               for (Object item : iterable) {
                  M7DragonAttempt m7DragonAttempt2 = (M7DragonAttempt)item;
                  if (m7DragonAttempt2.getState() == M7DragonLifecycleState.SPAWNING) {
                     flag = false;
                     break label156;
                  }
               }

               flag = true;
            }
         }

         if (!flag) {
            List list2 = M7DragonType.Companion.resolveItemsForLabel(this.getTieOrder());
            boolean soloFirstOnly = this.getSoloFirstOnly();
            int soloClass = this.getSoloClass();
            DungeonListener.INSTANCE.recordEntriesMap("priority-input", "order=" + list2 + " solo=" + soloClass + " firstOnly=" + soloFirstOnly);
            if (list2 == null) {
               this.updateUiState("Invalid dragon priority. Use each of r, o, g, b, p once.");
               red = null;
            } else {
               Iterable iterable2 = list;
               Function1[] callbacks = new Function1[]{((kotlin.jvm.functions.Function1) m7DragonAttempt -> M7DragonSplitsFeature.resolveComparable((M7DragonAttempt) m7DragonAttempt)), ((kotlin.jvm.functions.Function1) m7DragonAttempt -> M7DragonSplitsFeature.resolveComparable(list2, (M7DragonAttempt) m7DragonAttempt))};
               List list3 = CollectionsKt.sortedWith(iterable2, ComparisonsKt.compareBy(callbacks));
               DungeonPlayer.ArcherKind archerKind = this.getClassOverride() == 0
                  ? DungeonListener.INSTANCE.getEntry()
                  : (DungeonPlayer.ArcherKind)DungeonPlayer.ArcherKind.getEntries().get(this.getClassOverride() - 1);
               Iterable values = health.getOrderedMap().values();
               int idx = 0;

               for (Object item2 : values) {
                  M7DragonAttempt m7DragonAttempt3 = (M7DragonAttempt)item2;
                  int attemptNumber = m7DragonAttempt3.getAttemptNumber();
                  idx += attemptNumber;
               }

               boolean matched = idx <= 2;

               DungeonPlayer.ArcherKind archerKind2 = switch (this.getSoloClass()) {
                  case 1 -> DungeonPlayer.ArcherKind.Healer;
                  case 2 -> DungeonPlayer.ArcherKind.Tank;
                  default -> null;
               };
               boolean matched2 = list3.size() > 1 && archerKind == archerKind2 && (matched || !this.getSoloFirstOnly());
               M7DragonType color = (matched2 ? (M7DragonAttempt)CollectionsKt.last(list3) : (M7DragonAttempt)CollectionsKt.first(list3)).getColor();
               red = color;
               this.updateUiState(
                  KotlinStringUtils.joinToString(list3, " then ", ((kotlin.jvm.functions.Function1) m7DragonAttempt -> M7DragonSplitsFeature.resolveText((M7DragonAttempt) m7DragonAttempt)))
                     + " | "
                     + (matched2 ? "Solo" : "First")
                     + " \u2192 "
                     + color.getLabel()
               );
               String text = KotlinStdlib.joinToString(list3, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) m7DragonAttempt -> M7DragonSplitsFeature.resolveTextAlt((M7DragonAttempt) m7DragonAttempt)), 31)
                  + "/"
                  + color
                  + "/"
                  + matched2
                  + "/"
                  + archerKind;
               if (!Objects.equals(text, TEXT)) {
                  TEXT = text;
                  NebulaChatLogger.logText("M7/Split", text + " " + this.getUiState());
                  M7DragonAttempt value = (M7DragonAttempt)MapsKt.getValue(health.getOrderedMap(), color);
                  if (this.getAlert() && (this.getLaterAlerts() || matched)) {
                     SECONDARY_TEXT = color.getLabelSecondary() + color.getLabel() + (value.isHighSpawn() ? " HIGH" : "");
                     timestamp = System.nanoTime() + (long)(this.getAlertDuration().doubleValue() * 1.0E9);
                     if (this.getAlertSound()) {
                        LocalPlayer player = MinecraftAccessor.getPlayer();
                        if (player != null) {
                           player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
                        }
                     }
                  }
               }
            }
         }
      } else {
         red = null;
         TEXT = "";
         ALT_TEXT = "";
         entriesList = CollectionsKt.emptyList();
      }
   }

   private boolean getAlert() {
      return (Boolean)alertSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private boolean getLaterAlerts() {
      return (Boolean)laterAlertsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public final void updateRed() {
      ScreenTitleManager.INSTANCE.removeTitle(this);
      red = null;
      TEXT = "";
      ALT_TEXT = "";
      entriesList = CollectionsKt.emptyList();
      this.updateUiState("");
      timestamp = 0L;
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final String getUiState() {
      State state = uiState;
      return (String)state.getValue();
   }

   public static final boolean shouldSplitsReadyCached() {
      return !INSTANCE.getEnabled();
   }

   public static final CharSequence resolveTextAlt(M7DragonAttempt m7DragonAttempt) {
      return m7DragonAttempt.getColor() + ":" + m7DragonAttempt.getAttemptNumber();
   }

   public static final Comparable resolveComparable(List list, M7DragonAttempt m7DragonAttempt) {
      return list.indexOf(m7DragonAttempt.getColor());
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateRed();
   }


   private int getSoloClass() {
      return ((Number)soloClassDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   public static final Comparable resolveComparable(M7DragonAttempt m7DragonAttempt) {
      return m7DragonAttempt.getWarningTick();
   }
}
