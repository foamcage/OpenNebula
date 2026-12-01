package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ChatEvents.BossBarUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
public final class F7TitlesFeature implements FeatureBase {
   public static final F7TitlesFeature INSTANCE = new F7TitlesFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory f7TitlesCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "F7 Titles", null, 2, null);
   public static final ToggleSetting witherTitlesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Wither Titles", "Alerts for wither stuns, crushes, deaths and enrages on F7/M7.", null, ((kotlin.jvm.functions.Function1) boolVal -> F7TitlesFeature.resolveEnabledSecondary(((java.lang.Boolean) boolVal).booleanValue())), 8, null
   );
   public static final ToggleSetting lightningTimerSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Lightning Timer", "Replaces Storm's countdown with a server-tick timer.", null, ((kotlin.jvm.functions.Function1) boolVal -> F7TitlesFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), 8, null
   );
   public static final SliderSetting textSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Title Text Size", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) F7TitlesFeature::shouldTitlesReady), null, 324, null
   );
   public static final Object syncLock = new Object();
   public static final Regex MATCH_PATTERN = new Regex("^\u26a0 (Maxor|Storm) is enraged! \u26a0$");
   public static boolean active;
   public static boolean secondaryActive;
   public static boolean altActive;
   public static boolean fallbackActive;
   public static boolean extraActive;
   public static Long timestamp;

   public static final Unit resolveEnabled(boolean flag) {
      if (!flag) {
         INSTANCE.updateTimestamp();
      }

      return Unit.INSTANCE;
   }

   private void updateActive() {
      ScreenTitleManager.INSTANCE.removeTitle(this);
      active = false;
      secondaryActive = false;
      altActive = false;
      fallbackActive = false;
      extraActive = false;
   }

   private String resolveText(String str) {
      switch (str.hashCode()) {
         case -1672022398:
            if (str.equals("[BOSS] Maxor: THAT BEAM! IT HURTS! IT HURTS!!")) {
               return "\u00a7dMaxor Stunned!";
            }
            break;
         case 277566140:
            if (str.equals("[BOSS] Storm: Ouch, that hurt!")) {
               return "\u00a7bStorm Crushed!";
            }
            break;
         case 1055248455:
            if (str.equals("The Core entrance is opening!")) {
               fallbackActive = true;
               return null;
            }
            break;
         case 1064431682:
            if (str.equals("[BOSS] Storm: Oof")) {
               return "\u00a7bStorm Crushed!";
            }
            break;
         case 1535767461:
            if (str.equals("[BOSS] Storm: I should have known that I stood no chance.")) {
               return "\u00a7bStorm Dead!";
            }
            break;
         case 1597832984:
            if (str.equals("[BOSS] Maxor: YOU TRICKED ME!")) {
               return "\u00a7dMaxor Stunned!";
            }
            break;
         case 1683610585:
            if (str.equals("[BOSS] Necron: ARGH!")) {
               extraActive = true;
               return null;
            }
      }

      return null;
   }

   @Subscribe
   private void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
      if (!subTitle.isCancelled() && this.shouldTitlesReadySecondary() && this.getWitherTitles()) {
         String str = NebulaRuntime.parseTextSecondary(subTitle.getText().getString());
         MatchResult match = MATCH_PATTERN.matchEntire(str);
         if (match != null) {
            MatchResult match2 = match;
            subTitle.cancel();
            this.updateText((Objects.equals(match2.getGroupValues().get(1), "Storm") ? "\u00a7b" : "\u00a75") + str);
         }
      }
   }

   private Long resolveTimestamp(long longVal) {
      return timestamp != null ? timestamp - longVal : null;
   }


   private boolean matchesTimestamp(int idx, long longVal) {
      if (timestamp == null) {
         Integer[] intVals = new Integer[]{4, 6};
         if (SetsKt.setOf(intVals).contains(idx)) {
            timestamp = longVal + (long)idx * 27L;
            return true;
         }
      }

      return false;
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateTitles();
   }




   private void updateTitles() {
      this.updateActive();
      this.updateTimestamp();
   }

   @Subscribe
   private void onTitle(OverlayTitleEvent.Title title) {
      if (!title.isCancelled() && this.shouldTitlesReadySecondary() && this.getLightningTimer()) {
         Integer altUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
         int idx = 2;
         if (altUi != null && altUi == idx) {
            altUi = StringsKt.toIntOrNull(NebulaRuntime.parseTextSecondary(title.getText().getString()));
            if (altUi == null) {
               return;
            }

            idx = altUi;
            boolean flag = this.matchesTimestamp(idx, ServerTickTracker.INSTANCE.getTotalServerTicks());
            if (flag || this.resolveTimestamp(ServerTickTracker.INSTANCE.getTotalServerTicks()) != null && ((1 <= idx) && (idx < 7))) {
               title.cancel();
               this.updateTitlesSecondary();
            }

            return;
         }
      }
   }

   private boolean getWitherTitles() {
      return (Boolean)witherTitlesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   private void updateText(String str) {
      ScreenTitleManager.showTitleDefault(
         ScreenTitleManager.INSTANCE, this, str, ScreenTitleManager.TitlePosition.ABOVE, 40, this.getTextSize().floatValue(), 0, false, null, 224, null
      );
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         player.playSound((SoundEvent)SoundEvents.NOTE_BLOCK_PLING.value(), 0.25F, 1.0F);
      }
   }

   private String resolveText(String str, float floatVal, long longVal, Long longVal2) {
      if (floatVal <= 0.0F && longVal2 != null) {
         String text;
         if (str.contains("Maxor") && !active && longVal - longVal2 > 120L) {
            active = true;
            text = "\u00a7dMaxor Dead!";
         } else if (str.contains("Goldor") && !secondaryActive && fallbackActive) {
            secondaryActive = true;
            text = "\u00a77Goldor Dead!";
         } else if (str.contains("Necron") && !altActive && extraActive) {
            altActive = true;
            text = "\u00a7cNecron Dead!!";
         } else {
            text = null;
         }

         return text;
      } else {
         return null;
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return f7TitlesCategory;
   }











   private void updateTimestamp() {
      timestamp = null;
      ScreenTitleManager.INSTANCE.removeTitle(syncLock);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(F7TitlesFeature.class, "witherTitles", "getWitherTitles()Z", 0),
         new PropertyReference1Impl(F7TitlesFeature.class, "lightningTimer", "getLightningTimer()Z", 0),
         new PropertyReference1Impl(F7TitlesFeature.class, "textSize", "getTextSize()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   @Subscribe
   private void onBossBarUpdateEvent(BossBarUpdateEvent bossBarUpdateEvent) {
      if (this.shouldTitlesReadySecondary() && this.getWitherTitles()) {
         String str = this.resolveText(
            NebulaRuntime.parseTextSecondary(bossBarUpdateEvent.getTitleComponent().getString()),
            bossBarUpdateEvent.getHealthProgress(),
            ServerTickTracker.INSTANCE.getTotalServerTicks(),
            DungeonBossPhaseTracker.INSTANCE.getTimestamp()
         );
         if (str != null) {
            String text = str;
            this.updateText(text);
         }
      }
   }

   public static final boolean shouldTitlesReady() {
      return !INSTANCE.getWitherTitles() && !INSTANCE.getLightningTimer();
   }

   private boolean getLightningTimer() {
      return (Boolean)lightningTimerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private Number getTextSize() {
      return (Number)textSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   @Subscribe(
      priority = -1000
   )
   private void onStart(ClientTickEvent.Start start) {
      if (!this.shouldTitlesReadySecondary()) {
         this.updateTitles();
      } else {
         if (this.getLightningTimer()) {
            Integer altUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
            byte sizeDp = 2;
            if (altUi != null && altUi == sizeDp) {
               this.updateTitlesSecondary();
               return;
            }
         }

         this.updateTimestamp();
      }
   }

   public static final Unit resolveEnabledSecondary(boolean flag) {
      if (!flag) {
         INSTANCE.updateActive();
      }

      return Unit.INSTANCE;
   }

   private void updateTitlesSecondary() {
      Long val = this.resolveTimestamp(ServerTickTracker.INSTANCE.getTotalServerTicks());
      if (val != null) {
         long val2 = val;
         if (val2 <= 0L) {
            timestamp = null;
            ScreenTitleManager.showTitleDefault(
               ScreenTitleManager.INSTANCE,
               syncLock,
               "\u00a7aStorm's Lightning Ended!",
               ScreenTitleManager.TitlePosition.ABOVE,
               40,
               this.getTextSize().floatValue(),
               0,
               false,
               null,
               224,
               null
            );
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               player.playSound((SoundEvent)SoundEvents.NOTE_BLOCK_PLING.value(), 0.25F, 1.0F);
            }
         } else {
            Object obj = syncLock;
            String str = "%.1f";
            Object[] objs = new Object[]{(double)val2 / 20.0};
            ScreenTitleManager.showTitleDefault(
               ScreenTitleManager.INSTANCE,
               obj,
               "\u00a7c\u00a7l" + String.format(str, objs),
               ScreenTitleManager.TitlePosition.ABOVE,
               null,
               this.getTextSize().floatValue(),
               0,
               false,
               null,
               232,
               null
            );
         }
      }
   }

   private boolean shouldTitlesReadySecondary() {
      if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         byte sizeDp = 7;
         if (secondaryUi != null && secondaryUi == sizeDp && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && !DungeonScannerFeature.CannotRenameState.INSTANCE.isDungeonScanner()) {
            return true;
         }
      }

      return false;
   }

   @Subscribe(
      priority = -100
   )
   private void onReceive(ChatEvent.Receive receive) {
      if (this.shouldTitlesReadySecondary() && this.getWitherTitles()) {
         String str = this.resolveText(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()));
         if (str != null) {
            String text = str;
            this.updateText(text);
         }
      }
   }

}
