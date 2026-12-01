package zip.nebula.client.ui.compose.runtime;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.BorderStroke;
import androidx.compose.foundation.ContextMenuItem;
import androidx.compose.foundation.ContextMenuRepresentation;
import androidx.compose.foundation.ContextMenuState;
import androidx.compose.foundation.ContextMenuState.Status;
import androidx.compose.foundation.ContextMenuState.Status.Closed;
import androidx.compose.foundation.ContextMenuState.Status.Open;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.LayoutDirection;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.window.PopupPositionProvider;
import androidx.compose.ui.window.Popup_skikoKt;
import java.util.List;
import kotlin.Deprecated;
import kotlin.ReplaceWith;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.adapter.PopupPositionProviderAdapter;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class NebulaContextMenuRepresentation implements ContextMenuRepresentation {
   public static final NebulaContextMenuRepresentation INSTANCE = new NebulaContextMenuRepresentation();

   private void renderMenuRepresentation(String str, Function0 action, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(2091779325);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(action) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         byte sizeDp = 0;
         Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());

         MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource)remembered;
         androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
         remembered = ComposeInteraction.hoverable(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), mutableInteractionSource2, false, 2);
         long val;
         if (canUiState(state)) {
            composer2.startReplaceGroup(155249904);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
            composer2.endReplaceGroup();
            val = color;
         } else {
            composer2.startReplaceGroup(155250888);
            composer2.endReplaceGroup();
            val = ComposeGraphics.colorTransparent();
         }

         remembered = ComposeUiReflectBridge.ClickableKt_clickable_oSLSa3U$default(
            ComposeGraphics.backgroundDefault((Modifier)remembered, val, null, 2), false, null, null, null, action, 15, null
         );
         sizeDp = 12;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         sizeDp = 8;
         Modifier modifier = ComposeLayout.paddingHV((Modifier)remembered, dpSize, ComposeUnits.dp((float)sizeDp));
         Alignment centerStart = Alignment.Companion.getCenterStart();
         byte sizeDp2 = 48;
         boolean matched = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(centerStart, matched);
         int index2 = 112 & sizeDp2 << 3;
         int index3 = 896 & index2 << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         long sp = TextUnitKt.getSp(13);
         long val2;
         if (canUiState(state)) {
            composer2.startReplaceGroup(-382473500);
            long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
            composer2.endReplaceGroup();
            val2 = color2;
         } else {
            composer2.startReplaceGroup(-382472510);
            long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            composer2.endReplaceGroup();
            val2 = color3;
         }

         long val3 = val2;
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str, null, val3, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, null, composer2, 24576 | 14 & index, 0, 262122
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaContextMenuRepresentation.renderMenuRepresentationAlt(this, str, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Override
   public void Representation(ContextMenuState contextMenuState, Function0 action, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-2043369569);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(contextMenuState) : composer2.changedInstance(contextMenuState)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(action) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         Status status = contextMenuState.getStatus();
         if (!(status instanceof Open)) {
            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaContextMenuRepresentation.renderMenuRepresentation(this, contextMenuState, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         long val = ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(((Open)status).getRect());
         boolean flag = composer2.changed(val);
         Object remembered = ComposeStateUtils.remember(composer2, flag, () -> new NebulaContextMenuRepresentation.ContextMenuPositionProvider(ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(((Open)status).getRect()), null));

         remembered = (PopupPositionProvider)remembered;
         boolean matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(contextMenuState);
         Object remembered2 = ComposeStateUtils.remember(composer2, matched, () -> ((kotlin.jvm.functions.Function0) () -> NebulaContextMenuRepresentation.handleContextMenuState(contextMenuState)));

         Popup_skikoKt.Popup(
            (PopupPositionProvider)remembered,
            (Function0)remembered2,
            null,
            (((kotlin.jvm.functions.Function2) ComposableLambdaKt.rememberComposableLambda(-1967797311, true, ((kotlin.jvm.functions.Function2) (composer, number) -> NebulaContextMenuRepresentation.renderMenuRepresentationNow(action, contextMenuState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            3072,
            4
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
      if (scopeUpdateScope2 != null) {
         scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaContextMenuRepresentation.renderMenuRepresentationNow(this, contextMenuState, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderMenuRepresentationAlt(Function0 action, ContextMenuState contextMenuState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 4;
         Modifier modifier = IntrinsicKt.width(
            ComposeLayout.paddingHVDefault(Companion, 0.0F, ComposeUnits.dp((float)sizeDp), 1),
            IntrinsicSize.Max
         );
         byte sizeDp2 = 6;
         Vertical top = Arrangement.INSTANCE.getTop();
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         int index = 112 & sizeDp2 << 3;
         int index2 = 896 & index << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         Composer composer3 = composer;
         composer.startReplaceGroup(-1833885562);
         Iterable iterable = (Iterable)action.invoke();

         for (Object item : iterable) {
            ContextMenuItem contextMenuItem = (ContextMenuItem)item;
            NebulaContextMenuRepresentation nebulaContextMenuRepresentation = INSTANCE;
            String label = contextMenuItem.getLabel();
            boolean flag = composer3.changedInstance(contextMenuItem) | composer3.changedInstance(contextMenuState);
            Object remembered = ComposeStateUtils.remember(composer3, flag, () -> (Function0) (() -> NebulaContextMenuRepresentation.dispatchContextMenuItem(contextMenuItem, contextMenuState)));

            nebulaContextMenuRepresentation.renderMenuRepresentation(label, (Function0)remembered, composer3, 384);
         }

         composer3.endReplaceGroup();
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderMenuRepresentation(NebulaContextMenuRepresentation nebulaContextMenuRepresentation, ContextMenuState contextMenuState, Function0 action, int idx, Composer composer, int changed) {
      nebulaContextMenuRepresentation.Representation(contextMenuState, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderMenuRepresentationNow(NebulaContextMenuRepresentation nebulaContextMenuRepresentation, ContextMenuState contextMenuState, Function0 action, int idx, Composer composer, int changed) {
      nebulaContextMenuRepresentation.Representation(contextMenuState, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderMenuRepresentationNow(Function0 action, ContextMenuState contextMenuState, Composer composer2, int idx) {
      if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
         byte sizeDp = 8;
         RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp));
         long color = ThemeColors.INSTANCE.surface(composer2, 6);
         byte sizeDp2 = 1;
         byte sizeDp3 = 0;
         BorderStroke borderStroke = ComposeUiReflectBridge.BorderStrokeKt_BorderStroke_cXLIe8U(
            ComposeUnits.dp((float)sizeDp2), ThemeColors.INSTANCE.divider(composer2, 6)
         );
         sizeDp3 = 8;
         float dpSize = ComposeUnits.dp((float)sizeDp3);
         ComposeUiReflectBridge.SurfaceKt_Surface_T9BRK9s(
            null,
            roundedCornerShape,
            color,
            0L,
            0.0F,
            dpSize,
            borderStroke,
            ComposableLambdaKt.rememberComposableLambda(1539645468, true, ((kotlin.jvm.functions.Function2) (composer, number) -> NebulaContextMenuRepresentation.renderMenuRepresentationAlt(action, contextMenuState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            12779520,
            25
         );
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit handleContextMenuState(ContextMenuState contextMenuState) {
      contextMenuState.setStatus(Closed.INSTANCE);
      return Unit.INSTANCE;
   }

   public static final Unit dispatchContextMenuItem(ContextMenuItem contextMenuItem, ContextMenuState contextMenuState) {
      contextMenuItem.getOnClick().invoke();
      contextMenuState.setStatus(Closed.INSTANCE);
      return Unit.INSTANCE;
   }

   public static final Unit renderMenuRepresentationAlt(NebulaContextMenuRepresentation nebulaContextMenuRepresentation, String str, Function0 action, int idx, Composer composer, int changed) {
      nebulaContextMenuRepresentation.renderMenuRepresentation(str, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   private static final boolean canUiState(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   public static final class ContextMenuPositionProvider extends PopupPositionProviderAdapter {
      public final long lastTimestamp;

      public ContextMenuPositionProvider(long lastTimestamp2) {
         this.lastTimestamp = lastTimestamp2;
      }

      public long calculatePosition_llwVHH4(IntRect intRect, long longVal, LayoutDirection layoutDirection, long longVal2) {
         float left = (float)intRect.getLeft();
         long lastTimestamp2 = this.lastTimestamp;
         int idx = 0;
         int index = (int)(lastTimestamp2 >> 32);
         int index2 = 0;
         float amount = left + Float.intBitsToFloat(index);
         left = (float)intRect.getTop();
         long lastTimestamp3 = this.lastTimestamp;
         index2 = (int)(lastTimestamp3 & 4294967295L);
         float amount2 = left + Float.intBitsToFloat(index2);
         left = amount + (float)((int)(longVal2 >> 32));
         if (left > (float)((int)(longVal >> 32) - 4)) {
            amount -= (float)((int)(longVal2 >> 32));
         }

         left = amount2 + (float)((int)(longVal2 & 4294967295L));
         if (left > (float)((int)(longVal & 4294967295L) - 4)) {
            amount2 -= (float)((int)(longVal2 & 4294967295L));
         }

         amount = RangesKt.coerceAtLeast(amount, 4.0F);
         float amount3 = RangesKt.coerceAtLeast(amount2, 4.0F);
         int index3 = MathKt.roundToInt(amount);
         idx = MathKt.roundToInt(amount3);
         return ComposeUnits.intOffset((long)index3 << 32 | (long)idx & 4294967295L);
      }

      public ContextMenuPositionProvider(long longVal, DefaultConstructorMarker defaultMarker) {
         this(longVal);
      }
   }
}
