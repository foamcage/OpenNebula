package zip.nebula.client.feature.dungeonutils.qol;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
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
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.feature.dungeonutils.map.DungeonCountdownHud;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
public final class TickTimersFeature implements FeatureBase, SettingsOwner {
   public static final TickTimersFeature INSTANCE = new TickTimersFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory tickTimersCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Tick Timers", null, 2, null);
   public static final List ITEMS = CollectionsKt.listOf(
      new HudPanelEntry("Dungeon Tick Timers", ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadyAlt), ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadyNext), TickTimersFeature.HudContentHolder.INSTANCE.getComposableContent())
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Enable Tick Timers",
      "Shows active server tick countdowns together in a movable HUD.",
      null,
      ((kotlin.jvm.functions.Function1) boolVal -> TickTimersFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      8,
      null
   );
   public static final ToggleSetting inTicksSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Display In Ticks", null, ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadyLatest), null, 20, null
   );
   public static final ToggleSetting prefixSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Show Prefix", null, ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadyPrevious), null, 20, null
   );
   public static final ToggleSetting suffixSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Show Suffix", null, ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadyCached), null, 20, null
   );
   public static final ToggleSetting maxorSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Maxor Start", null, ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadyAuxiliary), null, 20, null
   );
   public static final ToggleSetting stormSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Storm Start", null, ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadyExtra), null, 20, null
   );
   public static final ToggleSetting goldorSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Goldor Start", null, ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadySecondary), null, 20, null
   );
   public static final ToggleSetting necronSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Necron Start", null, ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadyFallback), null, 20, null
   );
   public static final ToggleSetting goldorDeathSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Goldor Death Ticks", null, ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadyExtended), null, 20, null
   );
   public static final ToggleSetting padSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Storm Pad Timer", null, ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadyDeferred), null, 20, null
   );
   public static final ToggleSetting pySetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Storm PY Timer", null, ((kotlin.jvm.functions.Function0) TickTimersFeature::shouldTimersReadyPending), null, 20, null
   );
   public static final Map entriesMap = new LinkedHashMap();
   public static final Set trackedSet = new LinkedHashSet();
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());

   private boolean shouldTimersReady() {
      return this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive() && !DungeonScannerFeature.CannotRenameState.INSTANCE.isDungeonScanner();
   }

   public static final boolean shouldTimersReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldTimersReadyAlt() {
      return INSTANCE.getEnabled();
   }

   private void updateText(String str, long longVal, Set set) {
      TickTimersFeature.Stage stage;
      label69: {
         label68: {
            switch (str.hashCode()) {
               case -2036348223:
                  if (!str.equals("[BOSS] Necron: You went further than any human before, congratulations.")) {
                     return;
                  }
                  break;
               case -1915193917:
                  if (!str.equals("[BOSS] Maxor: WELL! WELL! WELL! LOOK WHO'S HERE!")) {
                     return;
                  }

                  stage = TickTimersFeature.Stage.MAXOR_START;
                  break label69;
               case 480059775:
                  if (!str.equals("[BOSS] Maxor: I'M TOO YOUNG TO DIE AGAIN!")) {
                     return;
                  }

                  stage = TickTimersFeature.Stage.STORM_START;
                  break label69;
               case 1048052375:
                  if (!str.equals("[BOSS] Goldor: Who dares trespass into my domain?")) {
                     return;
                  }

                  stage = TickTimersFeature.Stage.GOLDOR;
                  break label69;
               case 1055248455:
                  if (str.equals("The Core entrance is opening!")) {
                     entriesMap.remove(TickTimersFeature.Stage.GOLDOR);
                     return;
                  }

                  return;
               case 1139555476:
                  if (!str.equals("[BOSS] Storm: Pathetic Maxor, just like expected.")) {
                     return;
                  }

                  stage = TickTimersFeature.Stage.PAD;
                  break label69;
               case 1158638813:
                  if (!str.equals("[BOSS] Necron: I'm afraid, your journey ends now.")) {
                     return;
                  }
                  break;
               case 1535767461:
                  if (!str.equals("[BOSS] Storm: I should have known that I stood no chance.")) {
                     return;
                  }

                  entriesMap.remove(TickTimersFeature.Stage.PAD);
                  entriesMap.remove(TickTimersFeature.Stage.PY);
                  stage = TickTimersFeature.Stage.GOLDOR_START;
                  break label69;
               case 1762069141:
                  if (!str.equals("[BOSS] Storm: THUNDER LET ME BE YOUR CATALYST!")) {
                     return;
                  }
                  break label68;
               case 1840155999:
                  if (!str.equals("[BOSS] Storm: ENERGY HEED MY CALL!")) {
                     return;
                  }
                  break label68;
               default:
                  return;
            }

            stage = TickTimersFeature.Stage.NECRON_START;
            break label69;
         }

         stage = TickTimersFeature.Stage.PY;
      }

      TickTimersFeature.Stage stage2 = stage;
      if (set.contains(stage2) && trackedSet.add(stage2)) {
         entriesMap.put(stage2, longVal + (long)stage2.getCount());
      }
   }

   public final boolean getSuffix() {
      return (Boolean)suffixSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final boolean shouldTimersReadyFallback() {
      return !INSTANCE.getEnabled();
   }

   public final List getUiState() {
      State state = uiState;
      return (List)state.getValue();
   }


   private List resolveItems(long longVal) {
      Iterable entries = TickTimersFeature.Stage.getEntries();
      Collection list = new ArrayList();

      for (Object item : entries) {
         TickTimersFeature.DungeonTimerLine dungeonTimerLine;
         TickTimersFeature.Stage stage = (TickTimersFeature.Stage)item;
         Long val = (Long)entriesMap.get(stage);
         label33:
         if (val != null) {
            long val2 = val;
            int idx;
            if (stage.isEnabled()) {
               idx = stage.getCount() - (int)Math.floorMod(longVal - val2, (long)stage.getCount());
            } else {
               long val3 = val2 - longVal;
               if (val3 < 0L) {
                  entriesMap.remove(stage);
                  dungeonTimerLine = null;
                  break label33;
               }

               idx = (int)val3;
            }

            int index = idx;
            dungeonTimerLine = new TickTimersFeature.DungeonTimerLine(stage, index);
         } else {
            dungeonTimerLine = null;
         }

         if (dungeonTimerLine != null) {
            TickTimersFeature.DungeonTimerLine dungeonTimerLine2 = dungeonTimerLine;
            list.add(dungeonTimerLine2);
         }
      }

      return (List)list;
   }




   public static final boolean shouldTimersReadyExtra() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.clearState();
   }

   private boolean getPy() {
      return (Boolean)pySetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final boolean shouldTimersReadyAuxiliary() {
      return !INSTANCE.getEnabled();
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private boolean getGoldor() {
      return (Boolean)goldorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private Set resolveEntries() {
      Set set = SetsKt.createSetBuilder();
      if (INSTANCE.getMaxor()) {
         set.add(TickTimersFeature.Stage.MAXOR_START);
      }

      if (INSTANCE.getStorm()) {
         set.add(TickTimersFeature.Stage.STORM_START);
      }

      if (INSTANCE.getGoldor()) {
         set.add(TickTimersFeature.Stage.GOLDOR_START);
      }

      if (INSTANCE.getNecron()) {
         set.add(TickTimersFeature.Stage.NECRON_START);
      }

      if (INSTANCE.getGoldorDeath()) {
         set.add(TickTimersFeature.Stage.GOLDOR);
      }

      if (INSTANCE.getPad()) {
         set.add(TickTimersFeature.Stage.PAD);
      }

      if (INSTANCE.getPy()) {
         set.add(TickTimersFeature.Stage.PY);
      }

      return SetsKt.build(set);
   }

   public static final boolean shouldTimersReadyExtended() {
      return !INSTANCE.getEnabled();
   }

   private void clearState() {
      entriesMap.clear();
      trackedSet.clear();
      this.updateUiState(CollectionsKt.emptyList());
   }

   @Subscribe(
      priority = -100
   )
   private void onStart(ClientTickEvent.Start start) {
      if (!this.shouldTimersReady()) {
         this.clearState();
      } else {
         this.updateEntriesMap();
      }
   }


   @Subscribe(
      priority = -100
   )
   private void onReceive(ChatEvent.Receive receive) {
      if (this.shouldTimersReady()) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         byte sizeDp = 7;
         if (secondaryUi != null && secondaryUi == sizeDp && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
            this.updateText(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()), ServerTickTracker.INSTANCE.getTotalServerTicks(), this.resolveEntriesSecondary());
            this.updateEntriesMap();
            return;
         }
      }
   }

   public static final boolean shouldTimersReadyDeferred() {
      return !INSTANCE.getEnabled();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return tickTimersCategory;
   }









   private void updateEntriesMap() {
      entriesMap.keySet().retainAll(this.resolveEntriesSecondary());
      this.updateUiState(this.resolveItems(ServerTickTracker.INSTANCE.getTotalServerTicks()));
   }



   public final boolean getInTicks() {
      return (Boolean)inTicksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(TickTimersFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(TickTimersFeature.class, "inTicks", "getInTicks()Z", 0),
         new PropertyReference1Impl(TickTimersFeature.class, "prefix", "getPrefix()Z", 0),
         new PropertyReference1Impl(TickTimersFeature.class, "suffix", "getSuffix()Z", 0),
         new PropertyReference1Impl(TickTimersFeature.class, "maxor", "getMaxor()Z", 0),
         new PropertyReference1Impl(TickTimersFeature.class, "storm", "getStorm()Z", 0),
         new PropertyReference1Impl(TickTimersFeature.class, "goldor", "getGoldor()Z", 0),
         new PropertyReference1Impl(TickTimersFeature.class, "necron", "getNecron()Z", 0),
         new PropertyReference1Impl(TickTimersFeature.class, "goldorDeath", "getGoldorDeath()Z", 0),
         new PropertyReference1Impl(TickTimersFeature.class, "pad", "getPad()Z", 0),
         new PropertyReference1Impl(TickTimersFeature.class, "py", "getPy()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean shouldTimersReadyPending() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldTimersReadyCached() {
      return !INSTANCE.getEnabled();
   }

   private boolean getNecron() {
      return (Boolean)necronSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private boolean getMaxor() {
      return (Boolean)maxorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (!flag) {
         INSTANCE.clearState();
      }

      return Unit.INSTANCE;
   }

   public final boolean getPrefix() {
      return (Boolean)prefixSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean shouldTimersReadyLatest() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldTimersReadyPrevious() {
      return !INSTANCE.getEnabled();
   }

   private boolean getStorm() {
      return (Boolean)stormSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private boolean getGoldorDeath() {
      return (Boolean)goldorDeathSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private boolean getPad() {
      return (Boolean)padSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   private void updateUiState(List list) {
      MutableState state = uiState;
      state.setValue(list);
   }

   private Set resolveEntriesSecondary() {
      if (this.shouldTimersReady() && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         byte sizeDp = 7;
         if (secondaryUi != null && secondaryUi == sizeDp) {
            Integer altUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
            byte sizeDp2 = 1;
            Set set;
            if (altUi != null && altUi == sizeDp2) {
               TickTimersFeature.Stage[] stages = new TickTimersFeature.Stage[]{
                  TickTimersFeature.Stage.MAXOR_START, TickTimersFeature.Stage.STORM_START
               };
               set = SetsKt.setOf(stages);
            } else {
               sizeDp2 = 2;
               if (altUi != null && altUi == sizeDp2) {
                  TickTimersFeature.Stage[] stages2 = new TickTimersFeature.Stage[]{
                     TickTimersFeature.Stage.STORM_START, TickTimersFeature.Stage.GOLDOR_START, TickTimersFeature.Stage.PY, TickTimersFeature.Stage.PAD
                  };
                  set = SetsKt.setOf(stages2);
               } else {
                  sizeDp2 = 3;
                  if (altUi != null && altUi == sizeDp2) {
                     TickTimersFeature.Stage[] stages3 = new TickTimersFeature.Stage[]{
                        TickTimersFeature.Stage.GOLDOR_START, TickTimersFeature.Stage.GOLDOR, TickTimersFeature.Stage.NECRON_START
                     };
                     set = SetsKt.setOf(stages3);
                  } else {
                     sizeDp2 = 4;
                     set = altUi != null && altUi == sizeDp2 ? SetsKt.setOf(TickTimersFeature.Stage.NECRON_START) : SetsKt.emptySet();
                  }
               }
            }

            Set set2 = set;
            return CollectionsKt.intersect(set2, this.resolveEntries());
         }
      }

      return SetsKt.emptySet();
   }


   public static final boolean shouldTimersReadyNext() {
      return !INSTANCE.getUiState().isEmpty();
   }

   public static enum Stage {
      MAXOR_START("Maxor Start", 83, 0, false, 12, null),
      STORM_START("Storm Start", 28, 0, false, 12, null),
      GOLDOR_START("Goldor Start", 17, 0, false, 12, null),
      NECRON_START("Necron Start", 60, 0, false, 12, null),
      GOLDOR("Goldor", 60, 0, true, 4, null),
      PY("PY", 62, 0, false, 12, null),
      PAD("Pad", 20, 0, true, 4, null);

      public final String text;
      public final int count;
      public final int secondaryCount;
      public final boolean enabled;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
      public static int altCount;

      public final int getCount() {
         return this.count;
      }

      public final String getText() {
         return this.text;
      }


      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      private Stage(String text2, int count2, int secondaryCount2, boolean enabled2) {
         this.text = text2;
         this.count = count2;
         this.secondaryCount = secondaryCount2;
         this.enabled = enabled2;
      }

      Stage(String str, int idx, int index, boolean flag, int offset, DefaultConstructorMarker defaultMarker) {
         if ((offset & 4) != 0) {
            index = idx;
         }

         if ((offset & 8) != 0) {
            flag = false;
         }

         this(str, idx, index, flag);
      }

      static {
         if (getAltCount() != 0) {
            setAltCount(47);
         }
      }


      public final boolean isEnabled() {
         return this.enabled;
      }

      public static int getAltCount() {
         return altCount;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

      public static void setAltCount(int idx) {
         altCount = idx;
      }
   }

   public static final class DungeonTimerLine {
      public final TickTimersFeature.Stage timer;
      public final int remaining;

      public DungeonTimerLine(TickTimersFeature.Stage timer2, int remaining2) {
         this.timer = timer2;
         this.remaining = remaining2;
      }

      public final TickTimersFeature.Stage getTimer() {
         return this.timer;
      }

      public final int getRemaining() {
         return this.remaining;
      }

      @Override
      public String toString() {
         return "DungeonTimerLine(timer=" + this.timer + ", remaining=" + this.remaining + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.timer.hashCode();
         return idx * 31 + Integer.hashCode(this.remaining);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TickTimersFeature.DungeonTimerLine)) {
            return false;
         } else {
            TickTimersFeature.DungeonTimerLine dungeonTimerLine = (TickTimersFeature.DungeonTimerLine)other;
            return !(this.timer != dungeonTimerLine.timer) && (this.remaining == dungeonTimerLine.remaining);
         }
      }
   }

   public final static class HudContentHolder {
      public static final TickTimersFeature.HudContentHolder INSTANCE = new TickTimersFeature.HudContentHolder();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1669566731, false, ((kotlin.jvm.functions.Function2) (composer, number) -> TickTimersFeature.HudContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            DungeonCountdownHud.renderContent(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
