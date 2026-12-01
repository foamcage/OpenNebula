package zip.nebula.client.ui.screen.core;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.core.AnimationSpecKt;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.SearchInputField;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class HeaderSearchBar {
   public static final ContentTransform titleTransitionSpec(AnimatedContentTransitionScope animatedContentTransitionScope) {
      return AnimatedContentKt.togetherWith(
         ComposeInteraction.fadeIn(ComposeInteraction.tween(200, 0, EasingKt.getFastOutSlowInEasing(), 2), 0.0F, 2),
         ComposeInteraction.fadeOut(ComposeInteraction.tween(150, 0, EasingKt.getFastOutSlowInEasing(), 2), 0.0F, 2)
      );
   }

   public static final ContentTransform subtitleTransitionSpec(AnimatedContentTransitionScope animatedContentTransitionScope) {
      return AnimatedContentKt.togetherWith(
         ComposeInteraction.fadeIn(AnimationSpecKt.tween(200, 40, EasingKt.getFastOutSlowInEasing()), 0.0F, 2),
         ComposeInteraction.fadeOut(ComposeInteraction.tween(120, 0, EasingKt.getFastOutSlowInEasing(), 2), 0.0F, 2)
      );
   }

   public static final Unit renderSearchField(String str, Function1 callback, String str2, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier Companion = Modifier.Companion;
         short mask = 280;
         SearchInputField.renderSection(
            str, callback, str2, ComposeLayout.width(Companion, ComposeUnits.dp((float)mask)), composer, 3072, 0
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit recomposeHeaderBar(
      String str, String str2, String str3, Function1 callback, String str4, boolean flag, int idx, int index, Composer composer, int changed
   ) {
      renderHeaderBar(str, str2, str3, callback, str4, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final void renderHeaderBar(
      String str2, String str3, String str4, Function1 callback, String str5, boolean flag, Composer composer2, int idx, int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(-816926875);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str2) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(str3) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(str4) ? 256 : 128;
      }

      if ((defaultFlags & 8) != 0) {
         index |= 3072;
      } else if ((idx & 3072) == 0) {
         index |= composer2.changedInstance(callback) ? 2048 : 1024;
      }

      if ((defaultFlags & 16) != 0) {
         index |= 24576;
      } else if ((idx & 24576) == 0) {
         index |= composer2.changed(str5) ? 16384 : 8192;
      }

      if ((defaultFlags & 32) != 0) {
         index |= 196608;
      } else if ((idx & 196608) == 0) {
         index |= composer2.changed(flag) ? 131072 : 65536;
      }

      if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
         if ((defaultFlags & 2) != 0) {
            str3 = "";
         }

         if ((defaultFlags & 4) != 0) {
            str4 = "";
         }

         if ((defaultFlags & 8) != 0) {
            Object remembered = ComposeStateUtils.remember(composer2, () -> (Function1) (str -> HeaderSearchBar.noopSearchQueryChange((java.lang.String) str)));

            callback = (Function1)remembered;
         }

         if ((defaultFlags & 16) != 0) {
            str5 = "Search...";
         }

         if ((defaultFlags & 32) != 0) {
            flag = true;
         }

         Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.88F), null, 2);
         byte sizeDp = 16;
         byte sizeDp2 = 0;
         Modifier modifier2 = ComposeLayout.paddingHVDefault(modifier, ComposeUnits.dp((float)sizeDp), 0.0F, 2);
         sizeDp2 = 16;
         Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
         Vertical centerVertically = Alignment.Companion.getCenterVertically();
         short mask = 432;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
         int index2 = 6 | 112 & mask >> 6;
         RowScope rowScope = RowScopeInstance.INSTANCE;
         Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         byte sizeDp3 = 12;
         Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp3));
         Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
         short mask2 = 432;
         MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
         int index3 = 6 | 112 & mask2 >> 6;
         RowScope rowScope2 = RowScopeInstance.INSTANCE;
         Modifier modifier6 = ComposeUiReflectBridge.AnimationModifierKt_animateContentSize$default(
            Modifier.Companion, ComposeInteraction.tween(200, 0, EasingKt.getFastOutSlowInEasing(), 2), null, 2, null
         );
         byte sizeDp4 = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         boolean matched = false;
         MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier6);
         String text = str2;
         Object item = null;
         Object cachedValue = composer2.rememberedValue();
         Object item2;
         if (cachedValue == Composer.Companion.getEmpty()) {
            Object item3 = null;
            Function1 callback3 = animatedContentTransitionScope -> HeaderSearchBar.titleTransitionSpec((androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
            text = str2;
            item = item3;
            composer2.updateRememberedValue(callback3);
            item2 = callback3;
         } else {
            item2 = cachedValue;
         }

         AnimatedContentKt.AnimatedContent(
            text, (Modifier)item, (Function1)item2, null, null, null, HeaderSearchBar.AnimatedTextContent.INSTANCE.getAnimatedTitleLambda(), composer2, 1573248 | 14 & index, 58
         );
         composer2.endNode();
         final java.lang.String captured1 = str3;
         AnimatedVisibilityKt.AnimatedVisibility(
            rowScope2,
            str3.length() > 0,
            null,
            ComposeUiReflectBridge.EnterExitTransitionKt_expandHorizontally$default(
                  ComposeInteraction.tween(200, 0, EasingKt.getFastOutSlowInEasing(), 2),
                  Alignment.Companion.getStart(),
                  false,
                  null,
                  12,
                  null
               )
               .plus(ComposeInteraction.fadeIn(AnimationSpecKt.tween(200, 50, EasingKt.getFastOutSlowInEasing()), 0.0F, 2)),
            ComposeUiReflectBridge.EnterExitTransitionKt_shrinkHorizontally$default(
                  ComposeInteraction.tween(200, 0, EasingKt.getFastOutSlowInEasing(), 2),
                  Alignment.Companion.getStart(),
                  false,
                  null,
                  12,
                  null
               )
               .plus(
                  ComposeInteraction.fadeOut(ComposeInteraction.tween(150, 0, EasingKt.getFastOutSlowInEasing(), 2), 0.0F, 2)
               ),
            null,
            ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-751183675, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> HeaderSearchBar.renderTitleText(captured1, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            1572864 | 14 & index3,
            18
         );
         composer2.endNode();
         final java.lang.String captured2 = str4;
         final kotlin.jvm.functions.Function1 captured3 = callback;
         final java.lang.String captured4 = str5;
         AnimatedVisibilityKt.AnimatedVisibility(
            rowScope,
            flag,
            null,
            ComposeInteraction.fadeIn(null, 0.0F, 3)
               .plus(ComposeUiReflectBridge.EnterExitTransitionKt_expandHorizontally$default(null, Alignment.Companion.getEnd(), false, null, 13, null)),
            ComposeInteraction.fadeOut(null, 0.0F, 3)
               .plus(ComposeUiReflectBridge.EnterExitTransitionKt_shrinkHorizontally$default(null, Alignment.Companion.getEnd(), false, null, 13, null)),
            null,
            ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(520803241, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> HeaderSearchBar.renderSearchField(captured2, captured3, captured4, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            1600512 | 14 & index2 | 112 & index >> 12,
            18
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final java.lang.String captured5 = str3;
         final java.lang.String captured6 = str4;
         final kotlin.jvm.functions.Function1 captured7 = callback;
         final java.lang.String captured8 = str5;
         final boolean captured9 = flag;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HeaderSearchBar.recomposeHeaderBar(str2, captured5, captured6, captured7, captured8, captured9, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit noopSearchQueryChange(String str) {
      return Unit.INSTANCE;
   }

   public static final Unit renderTitleText(String str, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp = 12;
         Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         short mask = 432;
         Modifier Companion = Modifier.Companion;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
         Modifier Companion2 = Modifier.Companion;
         byte sizeDp2 = 16;
         Companion2 = ComposeLayout.height(Companion2, ComposeUnits.dp((float)sizeDp2));
         sizeDp2 = 1;
         BoxKt.Box(
            ComposeGraphics.backgroundDefault(ComposeLayout.width(Companion2, ComposeUnits.dp((float)sizeDp2)), ThemeColors.INSTANCE.divider(composer, 6), null, 2),
            composer,
            0
         );
         String text = str;
         Object obj = null;
         Object cachedValue = composer.rememberedValue();
         Object item;
         if (cachedValue == Composer.Companion.getEmpty()) {
            Object item2 = null;
            Function1 callback = animatedContentTransitionScope -> HeaderSearchBar.subtitleTransitionSpec((androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
            text = str;
            obj = item2;
            composer.updateRememberedValue(callback);
            item = callback;
         } else {
            item = cachedValue;
         }

         AnimatedContentKt.AnimatedContent(
            text, (Modifier)obj, (Function1)item, null, null, null, HeaderSearchBar.AnimatedTextContent.INSTANCE.getAnimatedSubtitleLambda(), composer, 1573248, 58
         );
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public final static class AnimatedTextContent {
      public static final HeaderSearchBar.AnimatedTextContent INSTANCE = new HeaderSearchBar.AnimatedTextContent();
      public static Function4 animatedTitleLambda = ComposableLambdaKt.composableLambdaInstance(1897833453, false, ((kotlin.jvm.functions.Function4) (animatedContentScope, str, composer, number) -> HeaderSearchBar.AnimatedTextContent.renderAnimatedSubtitle((androidx.compose.animation.AnimatedContentScope) animatedContentScope, (java.lang.String) str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function4 animatedSubtitleLambda = ComposableLambdaKt.composableLambdaInstance(-770566025, false, ((kotlin.jvm.functions.Function4) (animatedContentScope, str, composer, number) -> HeaderSearchBar.AnimatedTextContent.renderAnimatedTitle((androidx.compose.animation.AnimatedContentScope) animatedContentScope, (java.lang.String) str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function4 getAnimatedTitleLambda() {
         return animatedTitleLambda;
      }

      public final Function4 getAnimatedSubtitleLambda() {
         return animatedSubtitleLambda;
      }

      public static final Unit renderAnimatedTitle(AnimatedContentScope animatedContentScope, String str, Composer composer, int idx) {
         int index = idx;
         if ((idx & 48) == 0) {
            index = idx | (composer.changed(str) ? 32 : 16);
         }

         if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            long sp = TextUnitKt.getSp(14);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               str, null, color, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_style, composer, 24576 | 14 & index >> 3, 24960, 110570
            );
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public static final Unit renderAnimatedSubtitle(AnimatedContentScope animatedContentScope, String str, Composer composer, int idx) {
         int index = idx;
         if ((idx & 48) == 0) {
            index = idx | (composer.changed(str) ? 32 : 16);
         }

         if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               str, null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, title_style, composer, 14 & index >> 3, 24576, 114682
            );
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
