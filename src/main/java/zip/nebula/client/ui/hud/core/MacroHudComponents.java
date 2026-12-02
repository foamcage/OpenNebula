package zip.nebula.client.ui.hud.core;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.ProvidableCompositionLocal;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.feature.mining.powder.PowderSessionTracker;
import zip.nebula.client.feature.misc.general.SchedulerFeature;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
public final class MacroHudComponents {
   public static final long TIMESTAMP = ColorKt.Color(4287328767L);
   public static final float FACTOR;
   public static final ProvidableCompositionLocal COMPOSITION_LOCAL = CompositionLocalKt.staticCompositionLocalOf(MacroHudComponents.Holder.INSTANCE);
   public static final long PRIMARY_TIMESTAMP = ColorKt.Color(4293240139L);

   public static final HudStat createText(String str, MacroStatsTracker.NamedEntry namedEntry) {
      String text = "%,d";
      Object[] objs = new Object[]{(long)namedEntry.getDistance()};
      return new HudStat(str, String.format(text, objs));
   }

   public static final HudStat resolveHR(String str, MacroStatsTracker.NamedEntry namedEntry) {
      String text = str + " / HR";
      String text2 = "%,.0f";
      Object[] objs = new Object[]{namedEntry.getDistancePrimary()};
      return new HudStat(text, String.format(text2, objs));
   }

   public static final void renderSection(
      String str,
      String str2,
      Painter painter,
      String str3,
      long longVal,
      Function0 action,
      String str4,
      float floatVal,
      boolean flag,
      boolean flag2,
      Function3 content,
      Composer composer2,
      int idx,
      int changed,
      int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(29296291);
      int index = idx;
      int index2 = changed;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(str2) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= ((idx & 512) == 0 ? composer2.changed(painter) : composer2.changedInstance(painter)) ? 256 : 128;
      }

      if ((defaultFlags & 8) != 0) {
         index |= 3072;
      } else if ((idx & 3072) == 0) {
         index |= composer2.changed(str3) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= (defaultFlags & 16) == 0 && composer2.changed(longVal) ? 16384 : 8192;
      }

      if ((defaultFlags & 32) != 0) {
         index |= 196608;
      } else if ((idx & 196608) == 0) {
         index |= composer2.changedInstance(action) ? 131072 : 65536;
      }

      if ((defaultFlags & 64) != 0) {
         index |= 1572864;
      } else if ((idx & 1572864) == 0) {
         index |= composer2.changed(str4) ? 1048576 : 524288;
      }

      if ((defaultFlags & 128) != 0) {
         index |= 12582912;
      } else if ((idx & 12582912) == 0) {
         index |= composer2.changed(floatVal) ? 8388608 : 4194304;
      }

      if ((defaultFlags & 256) != 0) {
         index |= 100663296;
      } else if ((idx & 100663296) == 0) {
         index |= composer2.changed(flag) ? 67108864 : 33554432;
      }

      if ((defaultFlags & 512) != 0) {
         index |= 805306368;
      } else if ((idx & 805306368) == 0) {
         index |= composer2.changed(flag2) ? 536870912 : 268435456;
      }

      if ((changed & 6) == 0) {
         index2 = changed | (composer2.changedInstance(content) ? 4 : 2);
      }

      if (composer2.shouldExecute((index & 306783379) != 306783378 || (index2 & 3) != 2, index & 1)) {
         composer2.startDefaults();
         if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
            composer2.skipToGroupEnd();
            if ((defaultFlags & 16) != 0) {
               index &= -57345;
            }
         } else {
            if ((defaultFlags & 4) != 0) {
               painter = null;
            }

            if ((defaultFlags & 8) != 0) {
               str3 = null;
            }

            if ((defaultFlags & 16) != 0) {
               CompositionLocal compositionLocal = COMPOSITION_LOCAL;
               Object obj = composer2.consume(compositionLocal);
               longVal = ComposeGraphics.colorUnbox((Color)obj);
               index &= -57345;
            }

            if ((defaultFlags & 32) != 0) {
               action = null;
            }

            if ((defaultFlags & 64) != 0) {
               str4 = null;
            }

            if ((defaultFlags & 128) != 0) {
               floatVal = FACTOR;
            }

            if ((defaultFlags & 256) != 0) {
               flag = false;
            }

            if ((defaultFlags & 512) != 0) {
               flag2 = true;
            }
         }

         composer2.endDefaults();
         final float captured1 = floatVal;
         final boolean captured2 = flag2;
         final androidx.compose.ui.graphics.painter.Painter captured3 = painter;
         final java.lang.String captured4 = str3;
         final kotlin.jvm.functions.Function0 captured5 = action;
         final java.lang.String captured6 = str4;
         final boolean captured7 = flag;
         CompositionLocalKt.CompositionLocalProvider(
            COMPOSITION_LOCAL.provides(ComposeGraphics.colorBox(longVal)),
            ((kotlin.jvm.functions.Function2)(ComposableLambdaKt.rememberComposableLambda(
               1318599139, true, ((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContent(captured1, captured2, str, captured3, str2, captured4, captured5, captured6, content, captured7, (androidx.compose.runtime.Composer) composer, KotlinReflectBridge.unboxInt(number))), composer2, 54
            ))),
            composer2,
            48 | ProvidedValue.$stable
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.graphics.painter.Painter captured8 = painter;
         final java.lang.String captured9 = str3;
         final long captured10 = longVal;
         final kotlin.jvm.functions.Function0 captured11 = action;
         final java.lang.String captured12 = str4;
         final float captured13 = floatVal;
         final boolean captured14 = flag;
         final boolean captured15 = flag2;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContent(str, str2, captured8, captured9, captured10, captured11, captured12, captured13, captured14, captured15, content, idx, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderContent(String str, Function3 content, int idx, Composer composer, int changed) {
      renderSectionSecondary(str, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   private static final MacroStatsTracker.NamedEntry getMacroStatsTracker(MacroStatsTracker macroStatsTracker, HotmPowderType hotmPowderType) {
      return (MacroStatsTracker.NamedEntry)macroStatsTracker.getObservableMap().get(PowderSessionTracker.INSTANCE.resolveLabelForHotmPowderType(hotmPowderType));
   }

   public static final void renderSection(Modifier modifier, float floatVal, float floatVal2, Function3 content, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(631515798);
      int index = idx;
      if ((defaultFlags & 1) != 0) {
         index = idx | 6;
      } else if ((idx & 6) == 0) {
         index = idx | (composer2.changed(modifier) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(floatVal) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(floatVal2) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= composer2.changedInstance(content) ? 2048 : 1024;
      }

      if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
         if ((defaultFlags & 1) != 0) {
            modifier = Modifier.Companion;
         }

         if ((defaultFlags & 2) != 0) {
            byte sizeDp = 10;
            floatVal = ComposeUnits.dp((float)sizeDp);
         }

         if ((defaultFlags & 4) != 0) {
            floatVal2 = 0.55F;
         }

         byte sizeDp2 = 1;
         BlurContainers.frostedPanel(
            ComposeGraphics.border(modifier, ComposeUnits.dp((float)sizeDp2), ThemeColors.INSTANCE.hudBorder(composer2, 6), ComposeGraphics.roundedCornerShape(floatVal)),
            floatVal,
            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudBackground(composer2, 6), floatVal2),
            20.0F,
            null,
            content,
            composer2,
            3072 | 112 & index | 458752 & index << 6,
            16
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured16 = modifier;
         final float captured17 = floatVal;
         final float captured18 = floatVal2;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContent(captured16, captured17, captured18, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderContent(float floatVal, int idx, Composer composer, int changed) {
      renderSectionExtra(floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderContentAlt(MacroStatsTracker macroStatsTracker, int idx, Composer composer, int changed) {
      renderSection(macroStatsTracker, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final HudStat rememberUiValue(MacroStatsTracker macroStatsTracker, HotmPowderType hotmPowderType, Composer composer, int idx, int defaultFlags) {
      composer.startReplaceGroup(-272159128);
      if ((defaultFlags & 2) != 0) {
         hotmPowderType = PowderSessionTracker.INSTANCE.getHotmPowderType();
      }

      String str = hotmPowderType.getLabel() + " Powder";
      CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
      Object obj = composer.consume(local_hud_edit_mode);
      if ((Boolean)obj) {
         HudStat hudStat = new HudStat(str, "41,230");
         composer.endReplaceGroup();
         return hudStat;
      } else {
         String text = "%,d";
         Object[] objs = new Object[1];
         MacroStatsTracker.NamedEntry macroStatsTracker2 = getMacroStatsTracker(macroStatsTracker, hotmPowderType);
         objs[0] = macroStatsTracker2 != null ? (long)macroStatsTracker2.getDistance() : 0L;
         HudStat hudStat2 = new HudStat(str, String.format(text, objs));
         composer.endReplaceGroup();
         return hudStat2;
      }
   }

   public static final void renderSection(MacroStatsTracker macroStatsTracker, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(210675509);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(macroStatsTracker) : composer2.changedInstance(macroStatsTracker)) ? 4 : 2);
      }

      if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
         CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
         Object obj = composer2.consume(local_hud_edit_mode);
         String str;
         if ((Boolean)obj) {
            str = "2,500,000";
         } else {
            String text = "%,.0f";
            Object[] objs = new Object[1];
            MacroStatsTracker.NamedEntry profit = getProfit(macroStatsTracker);
            objs[0] = profit != null ? profit.getDistancePrimary() : 0.0;
            str = String.format(text, objs);
         }

         renderSection("Profit / HR", str, 0L, composer2, 6, 4);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContentAlt(macroStatsTracker, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderContent(
      float floatVal,
      boolean flag,
      String str,
      Painter painter,
      String str2,
      String str3,
      Function0 action,
      String str4,
      Function3 content,
      boolean flag2,
      Composer composer2,
      int idx
   ) {
      if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
         HudResizeLayout.hudResizeContainer(
            null,
            null,
            ComposableLambdaKt.rememberComposableLambda(
               -260212357, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> MacroHudComponents.renderContent(floatVal, flag, str, painter, str2, str3, action, str4, content, flag2, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, KotlinReflectBridge.unboxInt(number))), composer2, 54
            ),
            composer2,
            384,
            3
         );
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final ProvidableCompositionLocal getCOMPOSITION_LOCAL() {
      return COMPOSITION_LOCAL;
   }

   public static final HudStat rememberUiValue(MacroStatsTracker macroStatsTracker, Composer composer, int idx) {
      composer.startReplaceGroup(1599510696);
      CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
      Object obj = composer.consume(local_hud_edit_mode);
      if ((Boolean)obj) {
         HudStat hudStat = new HudStat("Total Profit", "1.25M");
         composer.endReplaceGroup();
         return hudStat;
      } else {
         MacroStatsTracker.NamedEntry profit = getProfit(macroStatsTracker);
         HudStat hudStat2 = new HudStat("Total Profit", NebulaRuntime.computeText(Math.rint(profit != null ? profit.getDistance() : 0.0)));
         composer.endReplaceGroup();
         return hudStat2;
      }
   }

   public static final void renderSection(String str, String str2, long longVal, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(-325164860);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(str2) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= (defaultFlags & 4) == 0 && composer2.changed(longVal) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         composer2.startDefaults();
         if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
            composer2.skipToGroupEnd();
            if ((defaultFlags & 4) != 0) {
               index &= -897;
            }
         } else if ((defaultFlags & 4) != 0) {
            longVal = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
            index &= -897;
         }

         composer2.endDefaults();
         byte sizeDp = 2;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         byte sizeDp2 = 48;
         Modifier Companion = Modifier.Companion;
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
         String text = str.toUpperCase(Locale.ROOT);
         TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
         long sp = TextUnitKt.getSp(10);
         FontWeight bold = FontWeight.Companion.getBold();
         long color = ThemeColors.INSTANCE.hudTextMuted(composer2, 6);
         long sp2 = TextUnitKt.getSp(1);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            text, null, color, null, sp, null, bold, null, sp2, null, null, 0L, 0, false, 1, 0, null, body_style, composer2, 102260736, 24576, 114346
         );
         TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
         long sp3 = TextUnitKt.getSp(32);
         FontWeight semiBold = FontWeight.Companion.getSemiBold();
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str2,
            null,
            longVal,
            null,
            sp3,
            null,
            semiBold,
            null,
            0L,
            null,
            null,
            0L,
            0,
            false,
            1,
            0,
            null,
            title_style,
            composer2,
            1597440 | 14 & index >> 3 | 896 & index,
            24576,
            114602
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final long captured19 = longVal;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContentPrimary(str, str2, captured19, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final long getTIMESTAMP() {
      return TIMESTAMP;
   }

   public static final float resolveFactor(float floatVal) {
      return RangesKt.coerceIn(floatVal, 0.0F, 1.0F);
   }

   private static final MacroStatsTracker.NamedEntry getProfit(MacroStatsTracker macroStatsTracker) {
      return (MacroStatsTracker.NamedEntry)macroStatsTracker.getObservableMap().get("Profit");
   }

   public static final HudStat resolveTarget() {
      Duration duration;
      HudStat hudStat;
      String str;
      label20: {
         HudLayoutRegistry.INSTANCE.getTimestampSecondary();
         duration = SchedulerFeature.INSTANCE.getDuration();
         if (duration != null) {
            str = NebulaRuntime.resolveTextExtra(KotlinStdlib.durationUnbox(duration));
            if (str != null) {
               break label20;
            }
         }

         str = "N/A";
      }

      hudStat = new HudStat("Next Break", str, duration != null && KotlinStdlib.durationInWholeSeconds(KotlinStdlib.durationUnbox(duration)) < 60L);
      return hudStat;
   }

   public static final Unit renderContent(
      String str, Painter painter, String str2, String str3, Function0 action, String str4, Function3 content, boolean flag, BoxScope boxScope, Composer composer, int idx
   ) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 12;
         byte sizeDp2 = 0;
         Modifier modifier = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float)sizeDp));
         sizeDp2 = 8;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
         byte sizeDp3 = 54;
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         int index = 6 | 112 & sizeDp3 >> 6;
         ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
         String text = str;
         Painter painter2;
         if (painter == null) {
            composer.startReplaceGroup(-1926473311);
            if (str2 == null) {
               composer.startReplaceGroup(-1926473312);
               composer.endReplaceGroup();
               painter2 = null;
            } else {
               composer.startReplaceGroup(-1926473311);
               painter2 = ComposeImageResources.rememberImagePainter(str2, ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion), composer, 0, 0);
               text = str;
               Painter painter3 = painter2;
               composer.endReplaceGroup();
               painter2 = painter3;
            }

            Painter painter4 = painter2;
            composer.endReplaceGroup();
            painter2 = painter4;
         } else {
            composer.startReplaceGroup(1461875702);
            composer.endReplaceGroup();
            painter2 = painter;
         }

         renderSectionAlt(text, painter2, str3, action, str4, composer, Painter.$stable << 3);
         content.invoke(columnScope, composer, 14 & index);
         if (flag) {
            composer.startReplaceGroup(1461881217);
            TopProfitItemsWidget.renderSection(composer, 0);
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(-1926305229);
            composer.endReplaceGroup();
         }

         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderContent(String str, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderSectionAlt(str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final void renderSection(float floatVal, String str, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(-2092151618);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(floatVal) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(str) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         if ((defaultFlags & 2) != 0) {
            str = null;
         }

         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp = 8;
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         short mask = 432;
         Modifier Companion = Modifier.Companion;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         boolean flag = (index & 14) == 4;
         Object remembered = ComposeStateUtils.remember(composer2, flag, () -> (Function0) (() -> MacroHudComponents.resolveFactor(floatVal)));

         remembered = (Function0)remembered;
         Modifier modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         byte sizeDp2 = 4;
         flag = false;
         modifier2 = ComposeLayout.height(modifier2, ComposeUnits.dp((float)sizeDp2));
         sizeDp2 = 2;
         flag = false;
         modifier2 = ClipKt.clip(
            modifier2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp2))
         );
         CompositionLocal compositionLocal = COMPOSITION_LOCAL;
         Object item = composer2.consume(compositionLocal);
         ComposeUiReflectBridge.ProgressIndicatorKt_LinearProgressIndicator_GJbTh5U(
            (Function0)remembered,
            modifier2,
            ComposeGraphics.colorUnbox((Color)item),
            ThemeColors.INSTANCE.progressTrack(composer2, 6),
            ComposeGraphics.strokeCapRound(),
            0.0F,
            null,
            composer2,
            0,
            96
         );
         if (str != null) {
            composer2.startReplaceGroup(1356769896);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(10);
            long color = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               str, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index >> 3, 0, 131050
            );
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(1356956640);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final java.lang.String captured20 = str;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContentAlt(floatVal, captured20, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderContent(String str, String str2, long longVal, int idx, int index, Composer composer, int changed) {
      renderSectionPrimary(str, str2, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(Modifier modifier, float floatVal, float floatVal2, Function3 content, int idx, int index, Composer composer, int changed) {
      renderSection(modifier, floatVal, floatVal2, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final void renderSection(MacroStatsTracker macroStatsTracker, HotmPowderType hotmPowderType, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(134299727);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(macroStatsTracker) : composer2.changedInstance(macroStatsTracker)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(hotmPowderType.ordinal()) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         String str = hotmPowderType.getLabel() + " Powder / HR";
         CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
         Object obj = composer2.consume(local_hud_edit_mode);
         String text;
         if ((Boolean)obj) {
            text = "412,345";
         } else {
            String text2 = "%,.0f";
            Object[] objs = new Object[1];
            MacroStatsTracker.NamedEntry macroStatsTracker2 = getMacroStatsTracker(macroStatsTracker, hotmPowderType);
            objs[0] = macroStatsTracker2 != null ? macroStatsTracker2.getDistancePrimary() : 0.0;
            text = String.format(text2, objs);
         }

         renderSection(str, text, 0L, composer2, 0, 4);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContentAlt(macroStatsTracker, hotmPowderType, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderContent(
      float floatVal,
      boolean flag,
      String str,
      Painter painter,
      String str2,
      String str3,
      Function0 action,
      String str4,
      Function3 content,
      boolean flag2,
      BoxScope boxScope2,
      Composer composer2,
      int idx
   ) {
      if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
         byte sizeDp = 6;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         byte sizeDp2 = 48;
         Modifier Companion = Modifier.Companion;
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
         renderSection(
            ComposeLayout.width(Modifier.Companion, floatVal),
            0.0F,
            0.0F,
            ComposableLambdaKt.rememberComposableLambda(
               -1255466203, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> MacroHudComponents.renderContent(str, painter, str2, str3, action, str4, content, flag2, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, KotlinReflectBridge.unboxInt(number))), composer2, 54
            ),
            composer2,
            3072,
            6
         );
         if (flag) {
            composer2.startReplaceGroup(-837641368);
            renderSectionExtra(floatVal, composer2, 0);
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(-197056527);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderContentPrimary(float floatVal, int idx, Composer composer, int changed) {
      renderSectionExtra(floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   private static final void renderSectionAlt(HudStat hudStat, Horizontal horizontal, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1454501924);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(hudStat) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(horizontal) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         int index2 = 896 & index << 3;
         Modifier Companion = Modifier.Companion;
         Vertical top = Arrangement.INSTANCE.getTop();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, horizontal, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
         renderSectionAlt(hudStat.getLabel(), null, composer2, 0, 2);
         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp = 5;
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         short mask = 432;
         Modifier Companion2 = Modifier.Companion;
         MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion2);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         String value = hudStat.getValue();
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long sp = TextUnitKt.getSp(13);
         long val;
         if (hudStat.isWarning()) {
            composer2.startReplaceGroup(-1545146040);
            long color2 = ThemeColors.INSTANCE.error(composer2, 6);
            composer2.endReplaceGroup();
            val = color2;
         } else {
            composer2.startReplaceGroup(-654851208);
            Color color = hudStat.getColor();
            if (color == null) {
               composer2.startReplaceGroup(-1545144080);
               long color3 = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
               composer2.endReplaceGroup();
               val = color3;
            } else {
               composer2.startReplaceGroup(-1545144886);
               composer2.endReplaceGroup();
               val = ComposeGraphics.colorUnbox(color);
            }

            long val2 = val;
            composer2.endReplaceGroup();
            val = val2;
         }

         long val3 = val;
         int index3 = ComposeGraphics.textOverflowEllipsis();
         Modifier modifier3 = rowScope.weight(Modifier.Companion, 1.0F, false);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            value, modifier3, val3, null, sp, null, null, null, 0L, null, null, 0L, index3, false, 1, 0, null, body_medium_style, composer2, 24576, 24960, 110568
         );
         if (hudStat.getBadge() != null) {
            composer2.startReplaceGroup(-1545136869);
            renderSectionAlt(hudStat.getBadge(), composer2, 0);
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(-654578656);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContentExtra(hudStat, horizontal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final HudStat createSessionTime(MacroStatsTracker macroStatsTracker) {
      return new HudStat("Session Time", macroStatsTracker.getText());
   }

   public static final void renderSectionPrimary(String str, String str2, long longVal, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(912971806);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(str2) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= (defaultFlags & 4) == 0 && composer2.changed(longVal) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         composer2.startDefaults();
         if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
            composer2.skipToGroupEnd();
            if ((defaultFlags & 4) != 0) {
               index &= -897;
            }
         } else {
            if ((defaultFlags & 2) != 0) {
               str2 = null;
            }

            if ((defaultFlags & 4) != 0) {
               longVal = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
               index &= -897;
            }
         }

         composer2.endDefaults();
         Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp = 8;
         HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
         short mask = 438;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
         long sp = TextUnitKt.getSp(11);
         long color = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
         int index2 = ComposeGraphics.textOverflowEllipsis();
         Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str, modifier3, color, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_style, composer2, 24576 | 14 & index, 24960, 110568
         );
         if (str2 != null) {
            composer2.startReplaceGroup(-1958996284);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp2 = TextUnitKt.getSp(11);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               str2,
               null,
               longVal,
               null,
               sp2,
               null,
               null,
               null,
               0L,
               null,
               null,
               0L,
               0,
               false,
               1,
               0,
               null,
               body_medium_style,
               composer2,
               24576 | 14 & index >> 3 | 896 & index,
               24576,
               114666
            );
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(-1958798008);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final java.lang.String captured21 = str2;
         final long captured22 = longVal;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContent(str, captured21, captured22, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final void renderSectionAlt(String str, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-2082122197);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
         CompositionLocal compositionLocal = COMPOSITION_LOCAL;
         Object obj = composer2.consume(compositionLocal);
         long val = ComposeGraphics.colorUnbox((Color)obj);
         String text = str.toUpperCase(Locale.ROOT);
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long sp = TextUnitKt.getSp(8);
         long sp2 = TextUnitKt.getSp(10);
         FontWeight bold = FontWeight.Companion.getBold();
         long sp3 = TextUnitKt.getSp(0.5);
         Modifier Companion = Modifier.Companion;
         long color = ComposeGraphics.colorWithAlpha(val, 0.16F);
         byte sizeDp = 4;
         Companion = ComposeGraphics.background(Companion, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp)));
         sizeDp = 5;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         sizeDp = 1;
         Modifier modifier = ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float)sizeDp));
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            text, modifier, val, null, sp, null, bold, null, sp3, null, null, sp2, 0, false, 1, 0, null, body_medium_style, composer2, 102260736, 24624, 112296
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContentExtra(str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final float resolveFactor() {
      return 0.0F;
   }

   public static final Unit renderContentAlt(MacroStatsTracker macroStatsTracker, HotmPowderType hotmPowderType, int idx, Composer composer, int changed) {
      renderSection(macroStatsTracker, hotmPowderType, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final HudStat getState(SkillXpTracker.CombatOption combatOption) {
      SkillXpTracker.DataHolder dataHolder = (SkillXpTracker.DataHolder)SkillXpTracker.INSTANCE.getSnapshotStateMap().get(combatOption);
      if (dataHolder == null) {
         return new HudStat("Next Level", "N/A");
      } else {
         SkillXpTracker.DataHolder dataHolder2 = dataHolder;
         return dataHolder2.getCountPrimary() >= combatOption.getCount()
            ? new HudStat("Next Level", "Maxed")
            : new HudStat("Next Level", dataHolder2.resolveMax());
      }
   }

   static {
      short shortVal = 270;
      FACTOR = ComposeUnits.dp((float)shortVal);
   }

   public static final Unit renderContentExtra(String str, int idx, Composer composer, int changed) {
      renderSectionAlt(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final void renderSectionExtra(List list, List list2, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1365464208);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= ((idx & 64) == 0 ? composer2.changed(list2) : composer2.changedInstance(list2)) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
         byte sizeDp = 12;
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         byte sizeDp2 = 54;
         androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         byte sizeDp3 = 8;
         byte sizeDp4 = 0;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp3));
         byte sizeDp5 = 48;
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
         Composer composer5 = composer2;
         composer2.startReplaceGroup(1217744391);
         Iterable iterable = list;

         for (Object item : iterable) {
            HudStat hudStat = (HudStat)item;
            renderSectionAlt(hudStat, Alignment.Companion.getStart(), composer5, 48);
         }

         composer5.endReplaceGroup();
         composer2.endNode();
         Horizontal end = Alignment.Companion.getEnd();
         sizeDp4 = 8;
         Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp4));
         short mask = 432;
         Modifier Companion = Modifier.Companion;
         MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical2, end, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion);
         Composer composer7 = composer2;
         composer2.startReplaceGroup(2033294);
         Iterable iterable2 = list2;

         for (Object item2 : iterable2) {
            HudStat hudStat2 = (HudStat)item2;
            renderSectionAlt(hudStat2, Alignment.Companion.getEnd(), composer7, 48);
         }

         composer7.endReplaceGroup();
         composer2.endNode();
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContentSecondary(list, list2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final void renderSectionExtra(float floatVal, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1602219255);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(floatVal) ? 4 : 2);
      }

      if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
         CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
         Object obj = composer2.consume(local_hud_edit_mode);
         if ((Boolean)obj) {
            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContentPrimary(floatVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         Pair pair = MacroLifecycleManager.INSTANCE.getPair();
         if (pair == null) {
            ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
            if (scopeUpdateScope2 != null) {
               scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContentSecondary(floatVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         Pair pair2 = pair;
         int index2 = ((Number)pair2.component1()).intValue();
         long val = KotlinReflectBridge.unboxLong(pair2.component2());
         double value = (double)val / (double)KotlinStdlib.durationInWholeMillis(DurationKt.toDuration(index2, DurationUnit.HOURS));
         if (value <= 0.3) {
            ScopeUpdateScope scopeUpdateScope3 = composer2.endRestartGroup();
            if (scopeUpdateScope3 != null) {
               scopeUpdateScope3.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContentAlternate(floatVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         boolean flag = value > 0.4;
         long val2;
         if (flag) {
            composer2.startReplaceGroup(2134422077);
            long color = ThemeColors.INSTANCE.error(composer2, 6);
            composer2.endReplaceGroup();
            val2 = color;
         } else {
            composer2.startReplaceGroup(2134422476);
            composer2.endReplaceGroup();
            val2 = PRIMARY_TIMESTAMP;
         }

         long val3 = val2;
         long val4 = KotlinReflectBridge.Duration_getInWholeMinutes_impl(DurationKt.toDuration(val, DurationUnit.MILLISECONDS));
         long val5 = val4 % (long)60;
         long val6 = val4 / (long)60;
         String str = "You macroed " + val6 + "h " + val5 + "m in the last " + index2 + "h.";
         String text = flag
            ? str + " You may not pass staff checks, and this many hours will likely get you flagged in a banwave."
            : str + " Macroing much longer will likely get you flagged in a banwave.";
         Modifier modifier = ComposeLayout.width(Modifier.Companion, floatVal);
         long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudBackground(composer2, 6), 0.85F);
         byte sizeDp = 8;
         Modifier modifier2 = ComposeGraphics.background(modifier, color2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp)));
         color2 = ComposeGraphics.colorWithAlpha(val3, 0.14F);
         sizeDp = 8;
         Modifier modifier3 = ComposeGraphics.background(modifier2, color2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp)));
         sizeDp = 1;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         long color3 = ComposeGraphics.colorWithAlpha(val3, 0.6F);
         sizeDp = 8;
         Modifier modifier4 = ComposeGraphics.border(modifier3, dpSize, color3, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp)));
         sizeDp = 10;
         float dpSize2 = ComposeUnits.dp((float)sizeDp);
         sizeDp = 8;
         Modifier modifier5 = ComposeLayout.paddingHV(modifier4, dpSize2, ComposeUnits.dp((float)sizeDp));
         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp2 = 10;
         HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
         short mask = 432;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier5);
         Painter painter = ComposeImageResources.rememberIconPainter("alert-triangle", composer2, 6);
         Modifier Companion = Modifier.Companion;
         byte sizeDp3 = 24;
         Modifier modifier7 = ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp3));
         ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier7, val3, composer2, 432 | Painter.$stable, 0);
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long sp = TextUnitKt.getSp(11);
         long sp2 = TextUnitKt.getSp(14);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            text, null, val3, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 48, 129002
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope4 = composer2.endRestartGroup();
      if (scopeUpdateScope4 != null) {
         scopeUpdateScope4.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContent(floatVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final void renderSectionAlt(String str, Painter painter, String str2, Function0 action, String str3, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(827910260);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= ((idx & 64) == 0 ? composer2.changed(painter) : composer2.changedInstance(painter)) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changed(str2) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= composer2.changedInstance(action) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= composer2.changed(str3) ? 16384 : 8192;
      }

      if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
         CompositionLocal compositionLocal = COMPOSITION_LOCAL;
         byte sizeDp = 6;
         Object obj = composer2.consume(compositionLocal);
         long val = ComposeGraphics.colorUnbox((Color)obj);
         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         sizeDp = 12;
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         short mask = 432;
         Modifier Companion = Modifier.Companion;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         if (painter != null) {
            composer2.startReplaceGroup(-1878585221);
            Alignment center = Alignment.Companion.getCenter();
            Object Companion2 = Modifier.Companion;
            byte sizeDp2 = 42;
            Modifier modifier2 = ComposeLayout.size(((Modifier) Companion2), ComposeUnits.dp((float)sizeDp2));
            byte sizeDp3 = 54;
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier2);
            Function0 action2;
            if (action == null) {
               composer2.startReplaceGroup(884488781);
               Object cachedValue = composer2.rememberedValue();
               if (cachedValue == Composer.Companion.getEmpty()) {
                  Object action3 = (kotlin.jvm.functions.Function0) (MacroHudComponents::resolveFactor);
                  composer2.updateRememberedValue(action3);
                  Companion2 = ((action3));
               } else {
                  Companion2 = cachedValue;
               }

               Function0 action4 = (Function0)Companion2;
               composer2.endReplaceGroup();
               action2 = action4;
            } else {
               composer2.startReplaceGroup(998362849);
               composer2.endReplaceGroup();
               action2 = action;
            }

            Function0 action5 = action2;
            Companion2 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp4 = 2;
            Modifier modifier4 = ComposeLayout.paddingAll(((Modifier) Companion2), ComposeUnits.dp((float)sizeDp4));
            long color = ThemeColors.INSTANCE.progressTrack(composer2, 6);
            int index2 = 3;
            float dpSize = ComposeUnits.dp((float)index2);
            index2 = ComposeGraphics.strokeCapRound();
            ComposeUiReflectBridge.ProgressIndicatorKt_CircularProgressIndicator_IyT6zlY(action5, modifier4, val, dpSize, color, index2, 0.0F, composer2, 3120, 64);
            Modifier Companion3 = Modifier.Companion;
            byte sizeDp5 = 20;
            Companion3 = ComposeLayout.size(Companion3, ComposeUnits.dp((float)sizeDp5));
            byte sizeDp6 = 4;
            ImageKt.Image(
               painter,
               null,
               ClipKt.clip(Companion3, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp6))),
               null,
               null,
               0.0F,
               null,
               composer2,
               48 | Painter.$stable | 14 & index >> 3,
               120
            );
            composer2.endNode();
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(-1877938158);
            composer2.endReplaceGroup();
         }

         Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         byte sizeDp7 = 0;
         Vertical top = Arrangement.INSTANCE.getTop();
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
         androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
         byte sizeDp8 = 6;
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp8));
         short mask2 = 432;
         Modifier Companion4 = Modifier.Companion;
         MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, Companion4);
         RowScope rowScope2 = RowScopeInstance.INSTANCE;
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long sp = TextUnitKt.getSp(14);
         long sp2 = TextUnitKt.getSp(16);
         int index3 = ComposeGraphics.textOverflowEllipsis();
         Modifier modifier8 = rowScope2.weight(Modifier.Companion, 1.0F, false);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str,
            modifier8,
            val,
            null,
            sp,
            null,
            null,
            null,
            0L,
            null,
            null,
            sp2,
            index3,
            false,
            1,
            0,
            null,
            body_medium_style,
            composer2,
            24576 | 14 & index,
            25008,
            108520
         );
         if (str3 != null) {
            composer2.startReplaceGroup(-800602166);
            renderSectionAlt(str3, composer2, 14 & index >> 12);
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(951155852);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
         if (str2 != null) {
            composer2.startReplaceGroup(-236549382);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp3 = TextUnitKt.getSp(11);
            long sp4 = TextUnitKt.getSp(13);
            long color2 = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
            int index4 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               str2,
               null,
               color2,
               null,
               sp3,
               null,
               null,
               null,
               0L,
               null,
               null,
               sp4,
               index4,
               false,
               1,
               0,
               null,
               body_style,
               composer2,
               24576 | 14 & index >> 6,
               25008,
               108522
            );
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(-236214520);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContentAlt(str, painter, str2, action, str3, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final HudStat rememberUiValuePrimary(MacroStatsTracker macroStatsTracker, Composer composer, int idx) {
      composer.startReplaceGroup(-190462800);
      CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
      Object obj = composer.consume(local_hud_edit_mode);
      if ((Boolean)obj) {
         HudStat hudStat = new HudStat("Profit", "1.25M (2.5M/h)");
         composer.endReplaceGroup();
         return hudStat;
      } else {
         MacroStatsTracker.NamedEntry profit = getProfit(macroStatsTracker);
         HudStat hudStat2 = new HudStat("Profit", NebulaRuntime.computeText(Math.rint(profit != null ? profit.getDistance() : 0.0))
               + " ("
               + NebulaRuntime.computeText(Math.rint(profit != null ? profit.getDistancePrimary() : 0.0))
               + "/h)");
         composer.endReplaceGroup();
         return hudStat2;
      }
   }

   public static final Unit renderContentSecondary(float floatVal, int idx, Composer composer, int changed) {
      renderSectionExtra(floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderContentPrimary(String str, String str2, long longVal, int idx, int index, Composer composer, int changed) {
      renderSection(str, str2, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(
      String str,
      String str2,
      Painter painter,
      String str3,
      long longVal,
      Function0 action,
      String str4,
      float floatVal,
      boolean flag,
      boolean flag2,
      Function3 content,
      int idx,
      int index,
      int offset,
      Composer composer,
      int changed
   ) {
      renderSection(
         str,
         str2,
         painter,
         str3,
         longVal,
         action,
         str4,
         floatVal,
         flag,
         flag2,
         content,
         composer,
         RecomposeScopeImplKt.updateChangedFlags(idx | 1),
         RecomposeScopeImplKt.updateChangedFlags(index),
         offset
      );
      return Unit.INSTANCE;
   }

   public static final HudStat resolveText(String str, MacroStatsTracker.NamedEntry namedEntry) {
      String text = "%,d (%,.0f/h)";
      Object[] objs = new Object[]{(long)namedEntry.getDistance(), namedEntry.getDistancePrimary()};
      return new HudStat(str, String.format(text, objs));
   }

   public static final Unit renderContentExtra(HudStat hudStat, Horizontal horizontal, int idx, Composer composer, int changed) {
      renderSectionAlt(hudStat, horizontal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final void renderSectionSecondary(String str, Function3 content, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(702402349);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(content) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         byte sizeDp = 3;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         byte sizeDp2 = 48;
         Modifier Companion = Modifier.Companion;
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
         int index2 = 6 | 112 & sizeDp2 >> 6;
         ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
         renderSectionAlt(str, null, composer2, 14 & index, 2);
         content.invoke(columnScope, composer2, 14 & index2 | 112 & index);
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContent(str, content, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final HudStat rememberUiValuePrimary(MacroStatsTracker macroStatsTracker, HotmPowderType hotmPowderType, Composer composer, int idx, int defaultFlags) {
      composer.startReplaceGroup(889582568);
      if ((defaultFlags & 2) != 0) {
         hotmPowderType = PowderSessionTracker.INSTANCE.getHotmPowderType();
      }

      String str = hotmPowderType.getLabel() + " / HR";
      CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
      Object obj = composer.consume(local_hud_edit_mode);
      if ((Boolean)obj) {
         HudStat hudStat = new HudStat(str, "40,112");
         composer.endReplaceGroup();
         return hudStat;
      } else {
         String text = "%,.0f";
         Object[] objs = new Object[1];
         MacroStatsTracker.NamedEntry macroStatsTracker2 = getMacroStatsTracker(macroStatsTracker, hotmPowderType);
         objs[0] = macroStatsTracker2 != null ? macroStatsTracker2.getDistancePrimary() : 0.0;
         HudStat hudStat2 = new HudStat(str, String.format(text, objs));
         composer.endReplaceGroup();
         return hudStat2;
      }
   }

   public static final Unit renderContentAlt(float floatVal, String str, int idx, int index, Composer composer, int changed) {
      renderSection(floatVal, str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit renderContentAlternate(float floatVal, int idx, Composer composer, int changed) {
      renderSectionExtra(floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final HudStat resolveLevel(SkillXpTracker.CombatOption combatOption) {
      String str = combatOption.name() + " Level";
      SkillXpTracker.DataHolder dataHolder = (SkillXpTracker.DataHolder)SkillXpTracker.INSTANCE.getSnapshotStateMap().get(combatOption);
      if (dataHolder == null) {
         return new HudStat(str, "N/A");
      } else {
         SkillXpTracker.DataHolder dataHolder2 = dataHolder;
         return dataHolder2.getCountPrimary() >= combatOption.getCount()
            ? new HudStat(str, combatOption.name() + " " + dataHolder2.getCountPrimary())
            : new HudStat(str, dataHolder2.resolveMaxPrimary());
      }
   }

   public static final float getFactor(SkillXpTracker.CombatOption combatOption) {
      SkillXpTracker.DataHolder dataHolder = (SkillXpTracker.DataHolder)SkillXpTracker.INSTANCE.getSnapshotStateMap().get(combatOption);
      if (dataHolder == null) {
         return 1.0F;
      } else {
         SkillXpTracker.DataHolder dataHolder2 = dataHolder;
         if (dataHolder2.getCountPrimary() >= dataHolder2.getCombatOption().getCount()) {
            return 1.0F;
         } else {
            float amount = RangesKt.coerceAtLeast((float)(dataHolder2.getDistancePrimary() + dataHolder2.getUiStatePrimary()), 1.0F);
            return RangesKt.coerceIn((float)dataHolder2.getUiStatePrimary() / amount, 0.0F, 1.0F);
         }
      }
   }

   public static final Unit renderContentAlt(String str, Painter painter, String str2, Function0 action, String str3, int idx, Composer composer, int changed) {
      renderSectionAlt(str, painter, str2, action, str3, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final void renderSectionAlt(String str, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(619247429);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(modifier) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         if ((defaultFlags & 2) != 0) {
            modifier = Modifier.Companion;
         }

         String text = str.toUpperCase(Locale.ROOT);
         TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
         long sp = TextUnitKt.getSp(9);
         FontWeight bold = FontWeight.Companion.getBold();
         long color = ThemeColors.INSTANCE.hudTextMuted(composer2, 6);
         long sp2 = TextUnitKt.getSp(0.5);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            text, modifier, color, null, sp, null, bold, null, sp2, null, null, 0L, 0, false, 1, 0, null, body_style, composer2, 102260736 | 112 & index, 24576, 114344
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured23 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroHudComponents.renderContent(str, captured23, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderContentSecondary(List list, List list2, int idx, Composer composer, int changed) {
      renderSectionExtra(list, list2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final class Holder implements Function0 {
      public static final MacroHudComponents.Holder INSTANCE = new MacroHudComponents.Holder();

      public final long getTimestamp() {
         return MacroHudComponents.getTIMESTAMP();
      }

      @Override
      public Object invoke() {
         return ComposeGraphics.colorBox(this.getTimestamp());
      }
   }
}
