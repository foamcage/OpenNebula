package zip.nebula.client.ui.widget.input;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.interaction.FocusInteractionKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.key.Key;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
public final class SearchInputField {
   public static final void renderSection(String str, Function1 callback, String str2, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(145555300);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(callback) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(str2) ? 256 : 128;
      }

      if ((defaultFlags & 8) != 0) {
         index |= 3072;
      } else if ((idx & 3072) == 0) {
         index |= composer2.changed(modifier) ? 2048 : 1024;
      }

      if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
         if ((defaultFlags & 4) != 0) {
            str2 = "Search...";
         }

         if ((defaultFlags & 8) != 0) {
            modifier = Modifier.Companion;
         }

         Object obj = composer2.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
            composer2.updateRememberedValue(mutableInteractionSource);
            item = mutableInteractionSource;
         } else {
            item = obj;
         }

         MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource)item;
         androidx.compose.runtime.State state = FocusInteractionKt.collectIsFocusedAsState(mutableInteractionSource2, composer2, 6);
         androidx.compose.runtime.State state2 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
         obj = CompositionLocalsKt.getLocalFocusManager();
         byte sizeDp = 0;
         Object item2 = composer2.consume((CompositionLocal)obj);
         FocusManager focusManager = (FocusManager)item2;
         long val;
         if (isStateHolder(state)) {
            composer2.startReplaceGroup(-1855261711);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            composer2.endReplaceGroup();
            val = color;
         } else if (isStateHolderPrimary(state2)) {
            composer2.startReplaceGroup(-1855259626);
            long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
            composer2.endReplaceGroup();
            val = color2;
         } else {
            composer2.startReplaceGroup(-1855258005);
            long color3 = ThemeColors.INSTANCE.divider(composer2, 6);
            composer2.endReplaceGroup();
            val = color3;
         }

         obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
         TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getBODY_STYLE(),
            ThemeColors.INSTANCE.onBackground(composer2, 6),
            TextUnitKt.getSp(13),
            null,
            null,
            null,
            null,
            null,
            0L,
            null,
            null,
            null,
            0L,
            null,
            null,
            null,
            0,
            0,
            TextUnitKt.getSp(16),
            null,
            null,
            null,
            0,
            0,
            null,
            16646140,
            null
         );
         item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), null, 2);
         sizeDp = 1;
         item = ComposeInteraction.hoverable(ComposeGraphics.border((Modifier)item, ComposeUnits.dp((float)sizeDp), resolveTimestamp((androidx.compose.runtime.State)obj), NebulaUiPrimitives.getCORNER_SHAPE()), mutableInteractionSource2, false, 2);
         sizeDp = 10;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         sizeDp = 4;
         Modifier modifier2 = ComposeLayout.paddingLTRB((Modifier)item, dpSize, 0.0F, ComposeUnits.dp((float)sizeDp), 0.0F, 10);
         Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp2 = 8;
         item2 = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
         Horizontal horizontal = (Horizontal)item2;
         short mask = 432;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
         int index2 = 6 | 112 & mask >> 6;
         RowScope rowScope = RowScopeInstance.INSTANCE;
         Painter painter = ComposeImageResources.rememberIconPainter("search", composer2, 6);
         long val2;
         if (!isStateHolder(state) && str.length() <= 0) {
            composer2.startReplaceGroup(-1009097102);
            long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
            composer2.endReplaceGroup();
            val2 = color4;
         } else {
            composer2.startReplaceGroup(-1009098547);
            long color5 = ThemeColors.INSTANCE.primary(composer2, 6);
            composer2.endReplaceGroup();
            val2 = color5;
         }

         long val3 = val2;
         item = Modifier.Companion;
         byte sizeDp3 = 13;
         Modifier modifier4 = ComposeLayout.size((Modifier)item, ComposeUnits.dp((float)sizeDp3));
         ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Search", modifier4, val3, composer2, 432 | Painter.$stable, 0);
         SolidColor solidColor = KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer2, 6), null);
         item = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         boolean flag = composer2.changedInstance(focusManager);
         Object cachedValue = composer2.rememberedValue();
         Object item3;
         if (!flag && cachedValue != Composer.Companion.getEmpty()) {
            item3 = cachedValue;
         } else {
            Modifier modifier5 = (Modifier)item;
            Function1 holder = new SearchInputField.Holder(focusManager);
            item = modifier5;
            Function1 callback2 = holder;
            composer2.updateRememberedValue(callback2);
            item3 = callback2;
         }

         Modifier modifier6 = KeyInputModifierKt.onPreviewKeyEvent((Modifier)item, (Function1)item3);
         final java.lang.String captured1 = str2;
         BasicTextFieldKt.BasicTextField(
            str,
            callback,
            modifier6,
            false,
            false,
            textStyle,
            null,
            null,
            true,
            0,
            0,
            null,
            null,
            mutableInteractionSource2,
            solidColor,
            ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-1573653469, true, ((kotlin.jvm.functions.Function3) (block, composer, number) -> SearchInputField.renderContent(str, textStyle, captured1, (kotlin.jvm.functions.Function2) block, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            100663296 | 14 & index | 112 & index,
            199680,
            7896
         );
         AnimatedVisibilityKt.AnimatedVisibility(
            rowScope,
            str.length() > 0,
            null,
            ComposeInteraction.fadeIn(null, 0.0F, 3),
            ComposeInteraction.fadeOut(null, 0.0F, 3),
            null,
            ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-1136104280, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> SearchInputField.renderStringVar(callback, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            1600512 | 14 & index2,
            18
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final java.lang.String captured2 = str2;
         final androidx.compose.ui.Modifier captured3 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SearchInputField.renderContent(str, callback, captured2, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final boolean isStateHolder(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   public static final Unit resolveTransformCallback(Function1 callback) {
      callback.invoke("");
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(String str, Function1 callback, String str2, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderSection(str, callback, str2, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit renderStringVar(Function1 callback, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         String str = "x";
         String text = "Clear";
         boolean flag = composer.changed(callback);
         Object obj = composer.rememberedValue();
         Object item;
         if (!flag && obj != Composer.Companion.getEmpty()) {
            item = obj;
         } else {
            String text2 = "Clear";
            String text3 = "x";
            Function0 action = () -> SearchInputField.resolveTransformCallback(callback);
            str = text3;
            text = text2;
            composer.updateRememberedValue(action);
            item = action;
         }

         item = (Function0)item;
         byte sizeDp = 24;
         flag = false;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         sizeDp = 12;
         flag = false;
         NebulaUiPrimitives.renderSectionAlt(
            str,
            text,
            (Function0)item,
            null,
            false,
            false,
            false,
            dpSize,
            ComposeUnits.dp((float)sizeDp),
            composer,
            113246262,
            120
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   private static final long resolveTimestamp(androidx.compose.runtime.State state) {
      return ComposeGraphics.colorUnbox((Color)state.getValue());
   }

   private static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   public static final Unit renderContent(String str, TextStyle textStyle, String str2, Function2 block, Composer composer, int idx) {
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer.changedInstance(block) ? 4 : 2);
      }

      if (composer.shouldExecute((index & 19) != 18, index & 1)) {
         Alignment centerStart = Alignment.Companion.getCenterStart();
         byte sizeDp = 48;
         Modifier Companion = Modifier.Companion;
         boolean flag = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(centerStart, flag);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
         if (str.length() == 0) {
            composer.startReplaceGroup(-1957297789);
            TextStyle textStyle2 = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
               textStyle,
               ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.5F),
               0L,
               null,
               null,
               null,
               null,
               null,
               0L,
               null,
               null,
               null,
               0L,
               null,
               null,
               null,
               0,
               0,
               0L,
               null,
               null,
               null,
               0,
               0,
               null,
               16777214,
               null
            );
            Modifier modifier2 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               str2, modifier2, 0L, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer, 48, 24576, 114684
            );
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(-1956997275);
            composer.endReplaceGroup();
         }

         block.invoke(composer, 14 & index);
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final class Holder implements Function1 {
      public final FocusManager focusManager;

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent)obj));
      }

      public Holder(FocusManager focusManager2) {
         this.focusManager = focusManager2;
      }

      public final Boolean resolveActive(Object obj) {
         boolean flag;
         if (!ComposeUiReflectBridge.KeyEventType_equals_impl0(
               ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(obj),
               ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion)
            )
            || !ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(obj), ComposeKeys.Enter)
               && !ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(obj), ComposeKeys.NumPadEnter)) {
            flag = false;
         } else {
            ComposeUiReflectBridge.FocusManager_clearFocus$default(this.focusManager, false, 1, null);
            flag = true;
         }

         return flag;
      }
   }
}
