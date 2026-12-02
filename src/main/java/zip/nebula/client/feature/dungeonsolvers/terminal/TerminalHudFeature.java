package zip.nebula.client.feature.dungeonsolvers.terminal;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.theme.ThemeColors;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.MatchResult.Destructured;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.DungeonSectionCompletionEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.duel.MelodyState;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class TerminalHudFeature implements FeatureBase, SettingsOwner {
   public static final TerminalHudFeature INSTANCE = new TerminalHudFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(TerminalHudFeature.class, "sectionHud", "getSectionHud()Z", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "detailedHud", "getDetailedHud()Z", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "melodyHud", "getMelodyHud()Z", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "titleMode", "getTitleMode()I", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "titleTypes", "getTitleTypes()[I", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "ownTitlesOnly", "getOwnTitlesOnly()Z", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "titleFormat", "getTitleFormat()Ljava/lang/String;", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "subtitle", "getSubtitle()Z", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "textSize", "getTextSize()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "clickSound", "getClickSound()Z", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "completionSound", "getCompletionSound()Z", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "melodyAnnounce", "getMelodyAnnounce()Z", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "melodyMessage", "getMelodyMessage()Ljava/lang/String;", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "melodyProgress", "getMelodyProgress()Z", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "progressFormat", "getProgressFormat()I", 0),
         new PropertyReference1Impl(TerminalHudFeature.class, "compactMessages", "getCompactMessages()I", 0)
      };
   public static final SettingCategory terminalQolCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Terminal QoL", null, 2, null);
   public static final List ITEMS;
   public static final ToggleSetting sectionHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Terminal Section HUD", null, null, null, 28, null);
   public static final ToggleSetting detailedHudSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Detailed Terminal HUD", null, ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHudNext), null, 20, null
   );
   public static final ToggleSetting melodyHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Teammate Melody HUD", null, null, null, 28, null);
   public static final DropdownSetting titleModeDelegate;
   public static final OrderableMultiSelectSetting titleTypesDelegate;
   public static final ToggleSetting ownTitlesOnlySetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Customize Own Titles Only", null, ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHudSafe), null, 20, null
   );
   public static final TextSetting titleFormatSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE,
      "{name}: {type} {current}/{total}",
      "Terminal Title Format",
      "Placeholders: {name}, {action}, {type}, {current}, {total}.",
      0,
      ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHudHelper),
      null,
      40,
      null
   );
   public static final ToggleSetting subtitleSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Terminal Title As Subtitle", null, ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHudCached), null, 20, null
   );
   public static final SliderSetting textSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Title Text Size", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHudNow), null, 324, null
   );
   public static final ToggleSetting clickSoundSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Terminal Click Sound", null, null, null, 28, null);
   public static final ToggleSetting completionSoundSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Terminal Completion Sound", null, null, null, 28, null
   );
   public static final ToggleSetting melodyAnnounceSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Announce Melody", "Send a party message when opening Melody.", null, null, 24, null
   );
   public static final TextSetting melodyMessageSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE, "Melody", "Melody Opening Message", null, 0, ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHudActive), null, 44, null
   );
   public static final ToggleSetting melodyProgressSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Announce Melody Progress", null, ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHudFallback), null, 20, null
   );
   public static final DropdownSetting progressFormatDelegate;
   public static final DropdownSetting compactMessagesDelegate;
   public static final TerminalHudFeature.MelodyProgressTracker melodyProgressTracker = new TerminalHudFeature.MelodyProgressTracker();
   public static final TerminalHudFeature.TerminalTimingTracker terminalTimingTracker = new TerminalHudFeature.TerminalTimingTracker();
   public static final Regex MATCH_REGEX = new Regex("^Party > (?:\\[[^]]+] )?(\\w{1,16}): (.+)$");
   public static final List ACTIVE_ITEMS = new ArrayList();
   public static long lastTimestamp = -1L;

   public final boolean getMelodyHud() {
      return (Boolean)melodyHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private void updateSectionHud() {
      if (this.getCompletionSound()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7F, 1.5F);
         }
      }
   }

   public static final boolean shouldSectionHud() {
      return INSTANCE.getSectionHud();
   }

   private void handleComponent(OverlayTitleEvent overlayTitleEvent, Component component) {
      if (TerminalSolverFeature.INSTANCE.shouldTerminalSolverNext() && this.getTitleMode() != 0) {
         String str = NebulaRuntime.parseTextSecondary(component.getString());
         MatchResult match = DungeonBossPhaseTracker.INSTANCE.getPATTERN().matchEntire(str);
         if (match != null) {
            MatchResult match2 = match;
            Destructured destructured = match2.getDestructured();
            String text = (String)destructured.getMatch().getGroupValues().get(1);
            String text2 = (String)destructured.getMatch().getGroupValues().get(2);
            String text3 = (String)destructured.getMatch().getGroupValues().get(3);
            String text4 = (String)destructured.getMatch().getGroupValues().get(4);
            String text5 = (String)destructured.getMatch().getGroupValues().get(5);
            int[] titleTypes = this.getTitleTypes();
            String[] strs = new String[]{"terminal", "lever", "device"};
            if (ArraysKt.contains(titleTypes, CollectionsKt.listOf(strs).indexOf(text3))) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               boolean flag = (player != null) && (MobHeadTextureUtil.matchesPlayerPrimary(player, text));
               if (this.getTitleMode() == 3) {
                  if (!flag) {
                     overlayTitleEvent.cancel();
                  }
               } else if (this.getTitleMode() != 1 || !this.getOwnTitlesOnly() || flag) {
                  overlayTitleEvent.cancel();
                  if (this.getTitleMode() == 1) {
                     CharSequence text6 = (KotlinStdlib.replaceString(KotlinStdlib.replaceString(KotlinStdlib.replaceString(KotlinStdlib.replaceString(this.getTitleFormat(), "{name}", text, false, 4), "{action}", text2, false, 4), "{type}", text3, false, 4), "{current}", text4, false, 4)).replace("{total}", text5);
                     Regex regex = new Regex("&([0-9a-fk-or])", RegexOption.IGNORE_CASE);
                     String text7 = "\u00a7$1";
                     String text8 = regex.replace(text6, text7);
                     ScreenTitleManager.showTitleDefault(
                        ScreenTitleManager.INSTANCE,
                        this,
                        text8,
                        this.getSubtitle() ? ScreenTitleManager.TitlePosition.BELOW : ScreenTitleManager.TitlePosition.ABOVE,
                        40,
                        this.getTextSize().floatValue(),
                        -1,
                        false,
                        null,
                        192,
                        null
                     );
                  }
               }
            }
         }
      }
   }

   private void handlePairValue(Pair pair) {
      if (this.getMelodyAnnounce() && this.getMelodyProgress() && pair != null) {
         int idx = ((Number)pair.component1()).intValue();
         int index = ((Number)pair.component2()).intValue();
         String str = this.getProgressFormat() == 0 ? idx + "/" + index : idx * 100 / index + "%";
         NebulaChatLogger.valueWithDefaults("/pc Melody " + str, false, 2, null);
      }
   }

   private int getTitleMode() {
      return ((Number)titleModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
   }

   private String getTitleFormat() {
      return (String)titleFormatSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   @Subscribe
   public final void onDungeonSectionCompletionEvent(DungeonSectionCompletionEvent dungeonSectionCompletionEvent) {
      if (Objects.equals(dungeonSectionCompletionEvent.getType(), "terminal")) {
         melodyProgressTracker.handleText(dungeonSectionCompletionEvent.getName(), TerminalSolverFeature.INSTANCE.getTerminalSolver());
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if ((player != null) && (MobHeadTextureUtil.matchesPlayerPrimary(player, dungeonSectionCompletionEvent.getName()))) {
            this.handlePairValue(TerminalHudFeature.TerminalTimingTracker.resolvePairValue(terminalTimingTracker, TerminalSolverFeature.INSTANCE.getTerminalSolver(), 0L, 2, null));
            CollectionsKt.removeAll(ACTIVE_ITEMS, ((kotlin.jvm.functions.Function1) number -> TerminalHudFeature.canSectionHud(KotlinReflectBridge.unboxLong(number))));
            if (ACTIVE_ITEMS.isEmpty()) {
               TerminalStateTracker terminalSessionAlt = TerminalSolverFeature.INSTANCE.getTerminalSessionAlt();
               if (terminalSessionAlt != null) {
                  TerminalStateTracker terminalStateTracker = terminalSessionAlt;
                  TerminalStateTracker terminalStateTracker2 = terminalStateTracker.getFirstClickAtMs() != null ? terminalStateTracker : null;
                  if (terminalStateTracker2 != null) {
                     TerminalStateTracker terminalStateTracker3 = terminalStateTracker2;
                     lastTimestamp = terminalStateTracker3.getOpenedAtMs();
                  }
               }

               this.updateSectionHud();
            } else {
               ACTIVE_ITEMS.remove(0);
            }
         }
      }
   }


   public final boolean getClickSound() {
      return (Boolean)clickSoundSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public static final boolean shouldSectionHudNow() {
      return INSTANCE.getTitleMode() != 1;
   }

   public static final boolean isSectionHud() {
      return INSTANCE.getTitleMode() == 0;
   }




   public final void updateSectionHudNow() {
      ScreenTitleManager.INSTANCE.removeTitle(this);
      melodyProgressTracker.updateMelodyProgress();
      terminalTimingTracker.updateTerminalTiming();
      ACTIVE_ITEMS.clear();
      lastTimestamp = -1L;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateSectionHudNow();
   }

   public static final boolean shouldSectionHudSafe() {
      return INSTANCE.getTitleMode() != 1;
   }

   public static final boolean canSectionHud(long longVal) {
      return TerminalSolverFeature.INSTANCE.getTerminalSolver() - longVal > 5000L;
   }

   private boolean getSubtitle() {
      return (Boolean)subtitleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private int getCompactMessages() {
      return ((Number)compactMessagesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15])).intValue();
   }

   public static final boolean shouldSectionHudDirect() {
      return !INSTANCE.getMelodyAnnounce();
   }

   public static final boolean shouldSectionHudFast() {
      return TerminalSolverFeature.INSTANCE.shouldTerminalSolverNext();
   }


   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
      if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         byte sizeDp = 7;
         if (secondaryUi != null && secondaryUi == sizeDp) {
            if (Objects.equals(str, "[BOSS] Goldor: Who dares trespass into my domain?")) {
               this.updateSectionHudNow();
            }

            if (!TerminalSolverFeature.INSTANCE.shouldTerminalSolverNext()) {
               return;
            }

            if (Objects.equals(str, "The Core entrance is opening!")) {
               melodyProgressTracker.updateMelodyProgress();
               terminalTimingTracker.updateTerminalTiming();
               return;
            }

            MatchResult match = MATCH_REGEX.matchEntire(str);
            if (match == null) {
               return;
            }

            MatchResult match2 = match;
            Destructured destructured = match2.getDestructured();
            String text = (String)destructured.getMatch().getGroupValues().get(1);
            String text2 = (String)destructured.getMatch().getGroupValues().get(2);
            MelodyPlayer melodyPlayer = melodyProgressTracker.resolveTerminalProgress(text, text2, TerminalSolverFeature.INSTANCE.getTerminalSolver());
            if (melodyPlayer != null) {
               String progress = melodyPlayer.getProgress();
               if (progress != null) {
                  String text3 = progress;
                  if (this.getCompactMessages() == 0) {
                     return;
                  }

                  receive.cancel();
                  if (this.getCompactMessages() == 1) {
                     String text4 = "Melody \u2022 " + text + ":";
                     NebulaChatLogger.processTextDirect(text4);
                     NebulaChatLogger.processTextExtended(text4 + " " + text3);
                  }

                  return;
               }
            }

            return;
         }
      }
   }

   private boolean getCompletionSound() {
      return (Boolean)completionSoundSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final boolean shouldSectionHudCached() {
      return INSTANCE.getTitleMode() != 1;
   }

   public final boolean getDetailedHud() {
      return (Boolean)detailedHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private boolean getMelodyProgress() {
      return (Boolean)melodyProgressSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   public final boolean getSectionHud() {
      return (Boolean)sectionHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return terminalQolCategory;
   }





   private int getProgressFormat() {
      return ((Number)progressFormatDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14])).intValue();
   }







   private String getMelodyMessage() {
      return (String)melodyMessageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public static final boolean shouldSectionHudActive() {
      return !INSTANCE.getMelodyAnnounce();
   }

   static {
HudPanelEntry[] hudPanelEntrys = new HudPanelEntry[]{
         new HudPanelEntry("Terminal Section", ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHud), ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHudFast), TerminalHudFeature.SectionHudSingletons.INSTANCE.getComposableContent()),
         new HudPanelEntry("Terminal Melody", ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHudLocal), ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHudInternal), TerminalHudFeature.SectionHudSingletons.INSTANCE.getActiveComposableContent())
      };
      ITEMS = CollectionsKt.listOf(hudPanelEntrys);
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Vanilla", "Custom", "Hide All", "Only Own"};
      titleModeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Terminal Completion Titles", null, strs, null, null, 52, null);
      featureBase = INSTANCE;
      int[] idxs = new int[]{0, 1, 2};
      String[] strs2 = new String[]{"Terminal", "Lever", "Device"};
      titleTypesDelegate = FeatureBase.multiSelectorSettingWithDefaults(
         featureBase, idxs, "Completion Title Types", null, strs2, null, ((kotlin.jvm.functions.Function0) TerminalHudFeature::isSectionHud), null, 84, null
      );
      featureBase = INSTANCE;
      String[] strs3 = new String[]{"Fraction", "Percent"};
      progressFormatDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Melody Progress Format", null, strs3, ((kotlin.jvm.functions.Function0) TerminalHudFeature::shouldSectionHudDirect), null, 36, null);
      featureBase = INSTANCE;
      String[] strs4 = new String[]{"Normal", "Compact", "Hide"};
      compactMessagesDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Melody Party Messages", null, strs4, null, null, 52, null);
   }

   private int[] getTitleTypes() {
      return (int[])titleTypesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   @Subscribe
   public final void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
      this.handleComponent(subTitle, subTitle.getText());
   }

   @Subscribe
   public final void onTitle(OverlayTitleEvent.Title title) {
      this.handleComponent(title, title.getText());
   }

   public final void setTerminalSession(TerminalStateTracker terminalStateTracker) {
      if (terminalTimingTracker.isTerminalSession(terminalStateTracker, TerminalSolverFeature.INSTANCE.getTerminalSolver()) && this.getMelodyAnnounce()) {
         NebulaChatLogger.valueWithDefaults("/pc " + StringsKt.take(this.getMelodyMessage(), 100), false, 2, null);
      }
   }

   public final void setTerminalSessionNow(TerminalStateTracker terminalStateTracker) {
      this.handlePairValue(terminalTimingTracker.resolvePairValue(TerminalSolverFeature.INSTANCE.getTerminalSolver(), terminalStateTracker.getOpenedAtMs()));
      if (terminalStateTracker.getOpenedAtMs() != lastTimestamp) {
         ACTIVE_ITEMS.add(TerminalSolverFeature.INSTANCE.getTerminalSolver());
         this.updateSectionHud();
      }
   }

   public static final boolean shouldSectionHudNext() {
      return !INSTANCE.getSectionHud();
   }

   public static final boolean shouldSectionHudFallback() {
      return !INSTANCE.getMelodyAnnounce();
   }

   public final void handleTerminalSession(TerminalStateTracker terminalStateTracker, TerminalSolution terminalSolution) {
      this.handlePairValue(terminalTimingTracker.resolvePairValue(terminalStateTracker, terminalSolution, TerminalSolverFeature.INSTANCE.getTerminalSolver()));
   }

   public final List getItems() {
      return melodyProgressTracker.getItems();
   }

   @Subscribe
   public final void onEnd(ClientTickEvent.End end) {
      if (this.getTitleMode() != 1 || !TerminalSolverFeature.INSTANCE.shouldTerminalSolverNext()) {
         ScreenTitleManager.INSTANCE.removeTitle(this);
      }

      if (TerminalSolverFeature.INSTANCE.shouldTerminalSolverNext()) {
         melodyProgressTracker.setMelodyProgress(TerminalSolverFeature.INSTANCE.getTerminalSolver());
      } else {
         melodyProgressTracker.updateMelodyProgress();
         terminalTimingTracker.updateTerminalTiming();
      }
   }

   public static final boolean shouldSectionHudInternal() {
      return TerminalSolverFeature.INSTANCE.shouldTerminalSolverNext() && !INSTANCE.getItems().isEmpty();
   }

   private boolean getMelodyAnnounce() {
      return (Boolean)melodyAnnounceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   public static final boolean shouldSectionHudLocal() {
      return INSTANCE.getMelodyHud();
   }

   public static final boolean shouldSectionHudHelper() {
      return INSTANCE.getTitleMode() != 1;
   }


   private Number getTextSize() {
      return (Number)textSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private boolean getOwnTitlesOnly() {
      return (Boolean)ownTitlesOnlySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public final static class SectionHudSingletons {
      public static final TerminalHudFeature.SectionHudSingletons INSTANCE = new TerminalHudFeature.SectionHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(155600457, false, ((kotlin.jvm.functions.Function2) (composer, number) -> TerminalHudFeature.SectionHudSingletons.renderSectionHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 activeComposableContent = ComposableLambdaKt.composableLambdaInstance(337333706, false, ((kotlin.jvm.functions.Function2) (composer, number) -> TerminalHudFeature.SectionHudSingletons.renderSectionHudNow((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderSectionHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            SectionHudOverlay.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public final Function2 getActiveComposableContent() {
         return activeComposableContent;
      }

      public static final Unit renderSectionHudNow(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            SectionHudOverlay.renderSectionNow(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

   public final static class TerminalTimingTracker {
      public long lastTimestamp = -1L;
      public int counter;
      public int activeCounter;
      public long activeLastTimestamp;

      public final boolean isTerminalSession(TerminalStateTracker terminalStateTracker, long longVal) {
         if (terminalStateTracker.getOpenedAtMs() == this.lastTimestamp) {
            return false;
         } else {
            this.updateTerminalTiming();
            if (terminalStateTracker.getTerminalType() != FloorSevenTerminalType.MELODY) {
               return false;
            } else {
               this.lastTimestamp = terminalStateTracker.getOpenedAtMs();
               this.counter = TerminalPuzzleSolver.INSTANCE.resolveTerminalBoard(terminalStateTracker.getServerBoard());
               this.activeLastTimestamp = longVal + (long)20000;
               return true;
            }
         }
      }

      public final Pair resolvePairValue(TerminalStateTracker terminalStateTracker, TerminalSolution terminalSolution, long longVal) {
         if (terminalStateTracker.getOpenedAtMs() == this.lastTimestamp && terminalSolution.isValid()) {
            this.activeLastTimestamp = longVal + (long)20000;
            if (terminalSolution.isSolved()) {
               return this.resolvePairValue(longVal, terminalStateTracker.getOpenedAtMs());
            } else {
               MelodyState melody = terminalSolution.getMelody();
               if (melody != null) {
                  MelodyState melodyState = melody;
                  int idx = melodyState.getRow() - 1;
                  if (idx <= this.activeCounter) {
                     return null;
                  } else {
                     this.activeCounter = idx;
                     return TuplesKt.to(idx, this.counter);
                  }
               } else {
                  return null;
               }
            }
         } else {
            return null;
         }
      }

      public final void updateTerminalTiming() {
         this.lastTimestamp = -1L;
         this.counter = 0;
         this.activeCounter = 0;
         this.activeLastTimestamp = 0L;
      }

      public static Pair resolvePairValue(TerminalHudFeature.TerminalTimingTracker terminalTimingTracker2, long longVal, long longVal2, int idx, Object obj) {
         if ((idx & 2) != 0) {
            longVal2 = terminalTimingTracker2.lastTimestamp;
         }

         return terminalTimingTracker2.resolvePairValue(longVal, longVal2);
      }

      public final Pair resolvePairValue(long longVal, long longVal2) {
         if (this.lastTimestamp == longVal2) {
            int counter2 = this.counter;
            if (((3 <= counter2) && (counter2 < 5)) && this.activeCounter < this.counter && longVal < this.activeLastTimestamp) {
               this.activeCounter = this.counter;
               return TuplesKt.to(this.counter, this.counter);
            }
         }

         return null;
      }
   }

   public final static class MelodyProgressTracker {
      public final MutableState mutableState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
      public final Regex regex = new Regex("(?<!\\d)([0-4]/[34]|(?:100|[0-9]{1,2})%)(?!\\d)");

      public final void updateMelodyProgress() {
         this.handleItems(CollectionsKt.emptyList());
      }

      public final MelodyPlayer resolveTerminalProgress(String str, String str2, long longVal) {
         Iterable items = this.getItems();
         Iterator it = items.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item = it.next();
            MelodyPlayer melodyPlayer = (MelodyPlayer)item;
            if (StringsKt.equals(melodyPlayer.getName(), str, true) && melodyPlayer.getExpiresAt() > longVal) {
               obj = (MatchResult)item;
               break;
            }
         }

         MelodyPlayer melodyPlayer2 = (MelodyPlayer)obj;
         obj = KotlinStringUtils.regexFind(this.regex, str2);
         String text = obj != null ? ((MatchResult) obj).getValue() : null;
         if (StringsKt.contains(str2, "melody", true) || melodyPlayer2 != null && text != null && Objects.equals(StringsKt.trim(str2).toString(), text)) {
            if (Objects.equals(melodyPlayer2 != null ? melodyPlayer2.getProgress() : null, "100%") && text != null) {
               return melodyPlayer2;
            } else {
               String[] strs = new String[]{"3/3", "4/4", "100%"};
               boolean flag = CollectionsKt.contains(SetsKt.setOf(strs), text);
               MelodyPlayer melodyPlayer3 = null;
               String text2;
               if (flag) {
                  text2 = "100%";
               } else {
                  text2 = text;
                  if (text == null) {
                     text2 = "Opened";
                  }
               }

               melodyPlayer3 = new MelodyPlayer(str, text2, longVal + (long)(flag ? 2000 : 20000));
               return this.resolveTerminalProgress(melodyPlayer3);
            }
         } else {
            return null;
         }
      }

      public final void setMelodyProgress(long longVal) {
         Iterable items = this.getItems();
         Collection list = new ArrayList();

         for (Object item : items) {
            MelodyPlayer melodyPlayer = (MelodyPlayer)item;
            if (melodyPlayer.getExpiresAt() > longVal) {
               list.add(item);
            }
         }

         this.handleItems((List)list);
      }

      private MelodyPlayer resolveTerminalProgress(MelodyPlayer melodyPlayer) {
         Iterable items = this.getItems();
         Collection list = new ArrayList();

         for (Object item : items) {
            MelodyPlayer melodyPlayer2 = (MelodyPlayer)item;
            if (!StringsKt.equals(melodyPlayer2.getName(), melodyPlayer.getName(), true)) {
               list.add(item);
            }
         }

         this.handleItems(CollectionsKt.plus((List)list, melodyPlayer));
         return melodyPlayer;
      }

      private void handleItems(List list) {
         MutableState mutableState2 = this.mutableState;
         mutableState2.setValue(list);
      }

      public final void handleText(String str, long longVal) {
         Iterable items = this.getItems();
         Iterator it = items.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item = it.next();
            MelodyPlayer melodyPlayer = (MelodyPlayer)item;
            if (StringsKt.equals(melodyPlayer.getName(), str, true) && melodyPlayer.getExpiresAt() > longVal) {
               obj = item;
               break;
            }
         }

         obj = (MelodyPlayer)obj;
         if ((MelodyPlayer)obj != null) {
            MelodyPlayer melodyPlayer2 = (MelodyPlayer)obj;
            if (!Objects.equals(melodyPlayer2.getProgress(), "100%")) {
               this.resolveTerminalProgress(MelodyPlayer.copyWithDefaults(melodyPlayer2, null, "100%", longVal + (long)2000, 1, null));
            }
         }
      }

      public final List getItems() {
         androidx.compose.runtime.State mutableState2 = this.mutableState;
         return (List)mutableState2.getValue();
      }
   }

    public static final class SectionHudOverlay {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderSection(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(1076274608);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
             Object obj = composer2.consume(local_hud_edit_mode);
             DungeonBossPhaseTracker.Section section = (Boolean)obj ? new DungeonBossPhaseTracker.Section(2, 1, 3) : DungeonBossPhaseTracker.INSTANCE.getFallbackUi();
             List list;
             if (!TerminalHudFeature.INSTANCE.getDetailedHud()) {
                int number2 = section.getNumber();
                int total = section.getTotal();
                int done = section.getDone();
                int index = number2;
                list = CollectionsKt.listOf("Section " + index + ": " + done + "/" + total);
             } else {
                String[] strs = new String[]{
                   "Section " + section.getNumber(),
                   "Terminals: " + section.getTerminals() + "/" + (section.getNumber() == 2 ? 5 : 4),
                   "Levers: " + section.getLevers() + "/2",
                   "Device: " + (section.isDevice() ? "Done" : "Waiting"),
                   "Gate: " + (section.isGate() ? "Open" : "Closed")
                };
                list = CollectionsKt.listOf(strs);
             }

             List list2 = list;
             renderSection(list2, composer2, 0);
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SectionHudOverlay.renderSectionAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderSectionNow(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(29774513);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
             Object obj = composer2.consume(local_hud_edit_mode);
             List list;
             if ((Boolean)obj) {
                list = CollectionsKt.listOf("Melody \u2022 Player: 2/3");
             } else {
                Iterable items = TerminalHudFeature.INSTANCE.getItems();
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));

                for (Object item : items) {
                   MelodyPlayer melodyPlayer = (MelodyPlayer)item;
                   list2.add("Melody \u2022 " + melodyPlayer.getName() + ": " + melodyPlayer.getProgress());
                }

                list = (List)list2;
             }

             List list3 = list;
             renderSection(list3, composer2, 0);
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SectionHudOverlay.renderSectionNow(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       private static final void renderSection(List list, Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(-910430936);
          int index = idx;
          if ((idx & 6) == 0) {
             index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
          }

          if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
             HudResizeLayout.hudResizeContainer(
                null, null, ComposableLambdaKt.rememberComposableLambda(489860288, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> SectionHudOverlay.renderSection(list, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SectionHudOverlay.renderSectionAlt(list, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final Unit renderSectionAlt(int idx, Composer composer, int changed) {
          renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public static final Unit renderSectionNow(int idx, Composer composer, int changed) {
          renderSectionNow(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderSection(List list, BoxScope boxScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             byte sizeDp = 2;
             Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
             byte sizeDp2 = 48;
             Modifier Companion = Modifier.Companion;
             Horizontal start = Alignment.Companion.getStart();
             MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
             int index = 112 & sizeDp2 << 3;
             int index2 = 896 & index << 6;
             ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
             Composer composer3 = composer;
             composer.startReplaceGroup(-1036701941);
             Iterable iterable = list;

             for (Object item : iterable) {
                String str = (String)item;
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long color = ThemeColors.INSTANCE.onBackground(composer3, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                   str, null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer3, 0, 0, 131066
                );
             }

             composer3.endReplaceGroup();
             composer.endNode();
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       public static final Unit renderSectionAlt(List list, int idx, Composer composer, int changed) {
          renderSection(list, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }
    }
}
