package zip.nebula.client.feature.dungeonutils.qol;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.LongState;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.math.CooldownTimer;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class DungeonCooldownFeature implements FeatureBase, SettingsOwner {
   public static final DungeonCooldownFeature INSTANCE = new DungeonCooldownFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory dungeonCooldownCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Dungeon Cooldown", null, 2, null);
   public static final List ITEMS = CollectionsKt.listOf(
      new HudPanelEntry("Dungeon Cooldown", ((kotlin.jvm.functions.Function0) DungeonCooldownFeature::shouldCooldownReady), ((kotlin.jvm.functions.Function0) DungeonCooldownFeature::shouldCooldownReadySecondary), DungeonCooldownFeature.HudContentHolder.INSTANCE.getComposableContent())
   );
   public static final Regex MATCH_PATTERN = new Regex("^-+\\n(?:\\[[^ *]+] )?\\w{1,16} entered (?:MM )?The Catacombs, Floor [VI]+!\\n-+$");
   public static CooldownTimer cooldownTimer;
   public static final MutableLongState mutableLongState = SnapshotLongStateKt.mutableLongStateOf(0L);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Dungeon Cooldown", "Shows the 30-second cooldown before starting another dungeon run.", null, null, 24, null
   );





   public static final boolean shouldCooldownReady() {
      return INSTANCE.getEnabled();
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private void updateMutableLong(long longVal) {
      MutableLongState mutableLongState2 = mutableLongState;
      mutableLongState2.setLongValue(longVal);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return dungeonCooldownCategory;
   }











   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(DungeonCooldownFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean shouldCooldownReadySecondary() {
      return INSTANCE.getCooldownTimer() > 0L;
   }

   public final long getMutableLong() {
      LongState longState = mutableLongState;
      return longState.getLongValue();
   }

   @Subscribe
   private void onPre(MinecraftTickEvent.Pre pre) {
      if (cooldownTimer != null) {
         CooldownTimer cooldownTimer2 = cooldownTimer;
         this.updateMutableLong(KotlinStdlib.durationInWholeMillis(cooldownTimer2.getRemainingDuration()));
         if (this.getMutableLong() <= 0L) {
            cooldownTimer = null;
         }
      }
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.getEnabled() && MATCH_PATTERN.matches(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()))) {
         cooldownTimer = new CooldownTimer(DurationKt.toDuration(30, DurationUnit.SECONDS));
         this.updateMutableLong(KotlinStdlib.durationInWholeMillis(DurationKt.toDuration(30, DurationUnit.SECONDS)));
      }
   }

   public final long getCooldownTimer() {
      return cooldownTimer != null ? KotlinStdlib.durationInWholeMillis(cooldownTimer.getRemainingDuration()) : 0L;
   }


   public final static class HudContentHolder {
      public static final DungeonCooldownFeature.HudContentHolder INSTANCE = new DungeonCooldownFeature.HudContentHolder();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(685994763, false, ((kotlin.jvm.functions.Function2) (composer, number) -> DungeonCooldownFeature.HudContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            DungeonTimerHudRenderer.renderContent(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
