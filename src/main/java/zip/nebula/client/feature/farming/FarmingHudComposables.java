package zip.nebula.client.feature.farming;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.painter.Painter;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Stream;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.GridIntArraySetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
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
import zip.nebula.client.core.InputInterceptor;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.detector.LowBpsFailsafe;
import zip.nebula.client.feature.failsafes.RotationFailsafeFeature;
import zip.nebula.client.feature.failsafes.TeleportFailsafeFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.RunRouteAction;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.farming.FarmingModule;
import zip.nebula.client.module.farming.PestsModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.PersonalCompactorManager;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.macro.BlocksPerSecondTracker;
import zip.nebula.client.feature.farming.macro.CropFeverTracker;
import zip.nebula.client.feature.farming.macro.FarmSegmentType;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.macro.FarmingToolCatalog;
import zip.nebula.client.feature.farming.macro.JacobSContestFeature;
import zip.nebula.client.feature.farming.macro.JacobsContestTracker;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.feature.farming.macro.SqueakyMousematController;
import zip.nebula.client.feature.farming.pest.AutoPestRepellentFeature;
import zip.nebula.client.feature.farming.pest.AutoPestTrapsFeature;
import zip.nebula.client.feature.farming.pest.AutoSprayonatorFeature;
import zip.nebula.client.feature.farming.pest.LassoPestsFeature;
import zip.nebula.client.feature.farming.pest.PestExchangeTask;
import zip.nebula.client.feature.farming.pest.PestSwapSettings;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingNode;
import zip.nebula.client.feature.farming.route.FarmingPosition;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
import zip.nebula.client.feature.farming.visitor.GuestVisitFailsafeFeature;

public final class FarmingHudComposables {
      public static final FarmingHudComposables INSTANCE = new FarmingHudComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(-1315714561, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmingHudComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 functionPrimary = ComposableLambdaKt.composableLambdaInstance(1276890645, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmingHudComposables.composeContentPrimary((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            FarmingHudComposables.FarmingMacroHudView.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getFunction() {
         return function;
      }

      public final Function2 getFunctionPrimary() {
         return functionPrimary;
      }

      public static final Unit composeContentPrimary(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            FarmingHudComposables.PestMacroHudView.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final static class FarmingMacroHudView {
         @Composable
         @ComposableTarget(
            applier = "androidx.compose.ui.UiComposable"
         )
         public static final void renderSection(Composer composer2, int idx) {
            composer2 = composer2.startRestartGroup(361004955);
            if (composer2.shouldExecute(idx != 0, idx & 1)) {
               String str;
               label30: {
                  FarmSetup farmSetupPrimary = FarmingRouteStore.INSTANCE.getFarmSetupPrimary();
                  if (farmSetupPrimary != null) {
                     SkyblockCropType farmType = farmSetupPrimary.getFarmType();
                     if (farmType != null) {
                        str = farmType.getLabelPrimary();
                        if (str != null) {
                           break label30;
                        }
                     }
                  }

                  str = "golden_hoe.png";
               }

               String text = str;
               String label = FarmingMacroFeature.INSTANCE.getLabel();
               str = "Farming Macro";
               String text2 = text;
               Object obj = null;
               String text3 = label;
               long val = 0L;
               Object cachedValue = composer2.rememberedValue();
               Object item;
               if (cachedValue == Composer.Companion.getEmpty()) {
                  long val2 = 0L;
                  Object item2 = null;
                  String text4 = "Farming Macro";
                  Function0 action = FarmingHudComposables.FarmingMacroHudView::getRatio;
                  str = text4;
                  text2 = text;
                  obj = item2;
                  text3 = label;
                  val = val2;
                  composer2.updateRememberedValue(action);
                  item = action;
               } else {
                  item = cachedValue;
               }

               MacroHudComponents.renderSection(
                  str,
                  text2,
                  (Painter)obj,
                  text3,
                  val,
                  (Function0)item,
                  "BETA",
                  0.0F,
                  true,
                  false,
                  FarmingHudComposables.FarmingMacroHudView.FarmingBpsSection.INSTANCE.getFunction(),
                  composer2,
                  102432774,
                  6,
                  660
               );
            } else {
               composer2.skipToGroupEnd();
            }

            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmingHudComposables.FarmingMacroHudView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }
         }

         public static final float getRatio() {
            return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Farming);
         }

         public static final Unit composeContent(int idx, Composer composer, int changed) {
            renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
            return Unit.INSTANCE;
         }

         public final static class FarmingBpsSection {
            public static final FarmingHudComposables.FarmingMacroHudView.FarmingBpsSection INSTANCE = new FarmingHudComposables.FarmingMacroHudView.FarmingBpsSection();
            public static Function3 function = ComposableLambdaKt.composableLambdaInstance(1118039354, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> FarmingHudComposables.FarmingMacroHudView.FarmingBpsSection.composeContent((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

            public final Function3 getFunction() {
               return function;
            }

            @Composable
            @ComposableTarget(
               applier = "androidx.compose.ui.UiComposable"
            )
            public static final Unit composeContent(ColumnScope columnScope, Composer composer, int idx) {
               if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                  MacroHudComponents.renderSection(FarmingMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
                  HudStat[] hudStats = new HudStat[]{
                     MacroHudComponents.rememberUiValue(FarmingMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT), null, null
                  };
                  String str = "%.1f";
                  Object[] objs = new Object[]{FarmingMacroFeature.INSTANCE.getBPS().getDistance()};
                  hudStats[1] = new HudStat("Blocks / Sec", String.format(str, objs));
                  hudStats[2] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Farming);
                  List list = CollectionsKt.listOf(hudStats);
                  hudStats = new HudStat[]{
                     MacroHudComponents.createSessionTime(FarmingMacroFeature.INSTANCE.getSessionStats()),
                     MacroHudComponents.resolveTarget(),
                     MacroHudComponents.getState(SkillXpTracker.CombatOption.Farming)
                  };
                  MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOfNotNull(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
               } else {
                  composer.skipToGroupEnd();
               }

               return Unit.INSTANCE;
            }
         }
      }

      public final static class PestMacroHudView {
         @Composable
         @ComposableTarget(
            applier = "androidx.compose.ui.UiComposable"
         )
         public static final void renderSection(Composer composer2, int idx) {
            composer2 = composer2.startRestartGroup(1449058177);
            if (composer2.shouldExecute(idx != 0, idx & 1)) {
               long timestamp = PestsModule.INSTANCE.getTIMESTAMP();
               String text = PestVacuumController.INSTANCE.getText();
               String str = "Pest Macro";
               String text2 = "infini_vacuum_hooverius.png";
               Object obj = null;
               String text3 = text;
               long val = timestamp;
               Object cachedValue = composer2.rememberedValue();
               Object item;
               if (cachedValue == Composer.Companion.getEmpty()) {
                  Object item2 = null;
                  String text4 = "infini_vacuum_hooverius.png";
                  String text5 = "Pest Macro";
                  Function0 action = FarmingHudComposables.PestMacroHudView::getRatio;
                  str = text5;
                  text2 = text4;
                  obj = item2;
                  text3 = text;
                  val = timestamp;
                  composer2.updateRememberedValue(action);
                  item = action;
               } else {
                  item = cachedValue;
               }

               MacroHudComponents.renderSection(
                  str,
                  text2,
                  (Painter)obj,
                  text3,
                  val,
                  (Function0)item,
                  "BETA",
                  0.0F,
                  true,
                  false,
                  FarmingHudComposables.PestMacroHudView.PestStatsSection.INSTANCE.getFunction(),
                  composer2,
                  102432822,
                  6,
                  644
               );
            } else {
               composer2.skipToGroupEnd();
            }

            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmingHudComposables.PestMacroHudView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }
         }

         public static final float getRatio() {
            return PestVacuumController.INSTANCE.getFactor();
         }

         public static final Unit composeContent(int idx, Composer composer, int changed) {
            renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
            return Unit.INSTANCE;
         }

         public final static class PestStatsSection {
            public static final FarmingHudComposables.PestMacroHudView.PestStatsSection INSTANCE = new FarmingHudComposables.PestMacroHudView.PestStatsSection();
            public static Function3 function = ComposableLambdaKt.composableLambdaInstance(1955377248, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> FarmingHudComposables.PestMacroHudView.PestStatsSection.composeContent((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

            public final Function3 getFunction() {
               return function;
            }

            @Composable
            @ComposableTarget(
               applier = "androidx.compose.ui.UiComposable"
            )
            public static final Unit composeContent(ColumnScope columnScope, Composer composer, int idx) {
               if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                  byte sizeDp;
                  String str;
                  HudStat[] hudStats;
                  Object text;
                  label42: {
                     HudLayoutRegistry.INSTANCE.getTimestamp();
                     String text2 = LassoPestsFeature.INSTANCE.getEnabled() ? "Shards / HR" : "Pests / HR";
                     String text3 = "%,.0f";
                     Object[] objs = new Object[]{PestVacuumController.INSTANCE.getDistance()};
                     MacroHudComponents.renderSection(text2, String.format(text3, objs), 0L, composer, 0, 4);
                     hudStats = new HudStat[]{
                        new HudStat("Pests Remaining", String.valueOf(PestVacuumController.INSTANCE.getAlternateCount())), null, null
                     };
                     Integer count2 = PestVacuumController.INSTANCE.getCount();
                     int index = count2.intValue();
                     str = "Current Plot";
                     sizeDp = 1;
                     boolean flag = index >= 0;
                     if ((flag ? count2 : null) != null) {
                        text = String.valueOf((flag ? count2 : null).intValue());
                        if (text != null) {
                           break label42;
                        }
                     }

                     text = "Unknown";
                  }

                  Object obj = null;
                  byte sizeDp2 = 28;
                  Object item = null;
                  boolean matched = false;
                  Object item2 = null;
                  String text4 = ((String) text);
                  hudStats[sizeDp] = new HudStat(str, text4, (androidx.compose.ui.graphics.Color)item2, matched, (String)item, sizeDp2, (DefaultConstructorMarker)obj);
                  HudStat[] hudStats2 = hudStats;
                  byte sizeDp3 = 2;
                  String text5 = "Infested Plots";
                  Object formatted = KotlinStdlib.joinToString(CollectionsKt.sorted(PestVacuumController.INSTANCE.getPrimaryItemSet()), null, null, null, 0, null, null, 63);
                  if (((CharSequence) formatted).length() == 0) {
                     str = "Infested Plots";
                     sizeDp = 2;
                     String text6 = "Unknown";
                     hudStats2 = hudStats;
                     sizeDp3 = sizeDp;
                     text5 = str;
                     text = text6;
                  } else {
                     text = ((formatted));
                  }

                  text = ((String) text);
                  Object item3 = null;
                  byte sizeDp4 = 28;
                  Object item4 = null;
                  boolean matched2 = false;
                  Object item5 = null;
                  String text7 = ((String) text);
                  String text8 = text5;
                  hudStats2[sizeDp3] = new HudStat(text8, text7, (androidx.compose.ui.graphics.Color)item5, matched2, (String)item4, sizeDp4, (DefaultConstructorMarker)item3);
                  List list = CollectionsKt.listOf(hudStats);
                  hudStats = new HudStat[]{
                     new HudStat(PestVacuumController.INSTANCE.getPestShards(), String.valueOf(PestVacuumController.INSTANCE.getCountPrimary())),
                     new HudStat("Target", PestVacuumController.INSTANCE.getTextPrimary()),
                     new HudStat("Session Time", NebulaRuntime.resolveTextExtra(PestVacuumController.INSTANCE.getTimestamp()))
                  };
                  MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
               } else {
                  composer.skipToGroupEnd();
               }

               return Unit.INSTANCE;
            }
         }
      }
   }
