package zip.nebula.client.ui.hud.core;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.gestures.DragGestureDetectorKt;
import androidx.compose.foundation.gestures.PressGestureScope;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.BiasAlignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Brush.Companion;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Arrays;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.AlignmentAnchor;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.hud.layout.HudEditorState;
import zip.nebula.client.ui.hud.layout.HudLayout;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
public final class HudElementOverlay {
   public static final RoundedCornerShape SELECTION_CORNER_SHAPE;
   public static final float HANDLE_HITBOX_DP;

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderElementOverlay(BoxScope boxScope, HudPanelEntry hudPanelEntry, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1741851520);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(boxScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= ((idx & 64) == 0 ? composer2.changed(hudPanelEntry) : composer2.changedInstance(hudPanelEntry)) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         boolean flag = false;
         Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());

         MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource)remembered;
         androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
         flag = Objects.equals(HudEditorState.INSTANCE.getSelectedElement(), hudPanelEntry);
         long color = ThemeColors.INSTANCE.primary(composer2, 6);
         long color2 = ThemeColors.INSTANCE.secondary(composer2, 6);
         remembered = ComposeGraphics.background(ComposeInteraction.hoverable(boxScope.matchParentSize(Modifier.Companion), mutableInteractionSource2, false, 2), ComposeGraphics.colorWithAlpha(color, flag ? 0.12F : (isOverlayHovered(state) ? 0.08F : 0.03F)), SELECTION_CORNER_SHAPE);
         Modifier modifier;
         if (flag) {
            modifier = Modifier.Companion;
            double value = 1.5;
            float dpSize = ComposeUnits.dp((float)value + 0.0F);
            Companion Companion = androidx.compose.ui.graphics.Brush.Companion;
            Color[] colors = new Color[]{
               ComposeGraphics.colorBox(color2), ComposeGraphics.colorBox(color), ComposeGraphics.colorBox(color2)
            };
            modifier = ComposeGraphics.borderBrush(modifier, dpSize, ComposeGraphics.linearGradient(CollectionsKt.listOf(colors), 0L, 0L, 0, 14), SELECTION_CORNER_SHAPE);
         } else {
            modifier = Modifier.Companion;
            byte sizeDp = 1;
            modifier = ComposeGraphics.border(modifier, ComposeUnits.dp((float)sizeDp), ComposeGraphics.colorWithAlpha(color, isOverlayHovered(state) ? 0.7F : 0.3F), SELECTION_CORNER_SHAPE);
         }

         remembered = ComposeInteraction.pointerHoverIcon(((Modifier)remembered).then(modifier), PointerIcon.Companion.getHand(), false, 2);
         HudPanelEntry hudPanelEntry2 = hudPanelEntry;
         boolean matched = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(hudPanelEntry);
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (!matched && cachedValue != Composer.Companion.getEmpty()) {
            item = cachedValue;
         } else {
            Modifier modifier2 = (Modifier)remembered;
            PointerInputEventHandler tapSelectPointerHandler = new HudElementOverlay.TapSelectPointerHandler(hudPanelEntry);
            remembered = modifier2;
            hudPanelEntry2 = hudPanelEntry;
            composer2.updateRememberedValue(tapSelectPointerHandler);
            item = tapSelectPointerHandler;
         }

         remembered = SuspendingPointerInputFilterKt.pointerInput((Modifier)remembered, hudPanelEntry2, (PointerInputEventHandler)item);
         HudPanelEntry hudPanelEntry3 = hudPanelEntry;
         matched = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(hudPanelEntry);
         cachedValue = composer2.rememberedValue();
         if (!matched && cachedValue != Composer.Companion.getEmpty()) {
            item = cachedValue;
         } else {
            Modifier modifier3 = (Modifier)remembered;
            PointerInputEventHandler elementDragPointerHandler = new HudElementOverlay.ElementDragPointerHandler(hudPanelEntry);
            remembered = modifier3;
            hudPanelEntry3 = hudPanelEntry;
            composer2.updateRememberedValue(elementDragPointerHandler);
            item = elementDragPointerHandler;
         }

         remembered = SuspendingPointerInputFilterKt.pointerInput((Modifier)remembered, hudPanelEntry3, (PointerInputEventHandler)item);
         HudPanelEntry hudPanelEntry4 = hudPanelEntry;
         matched = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(hudPanelEntry);
         cachedValue = composer2.rememberedValue();
         if (!matched && cachedValue != Composer.Companion.getEmpty()) {
            item = cachedValue;
         } else {
            Modifier modifier4 = (Modifier)remembered;
            PointerInputEventHandler scrollScalePointerHandler = new HudElementOverlay.ScrollScalePointerHandler(hudPanelEntry);
            remembered = modifier4;
            hudPanelEntry4 = hudPanelEntry;
            composer2.updateRememberedValue(scrollScalePointerHandler);
            item = scrollScalePointerHandler;
         }

         BoxKt.Box(SuspendingPointerInputFilterKt.pointerInput((Modifier)remembered, hudPanelEntry4, (PointerInputEventHandler)item), composer2, 0);
         if (!isOverlayHovered(state) && !flag && !Objects.equals(HudEditorState.INSTANCE.getDraggingElement(), hudPanelEntry)) {
            composer2.startReplaceGroup(298214018);
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(1117997565);
            renderDimensionBadge(boxScope, hudPanelEntry, flag, composer2, 14 & index | HudPanelEntry.STABILITY_FLAGS << 3 | 112 & index);
            composer2.endReplaceGroup();
         }

         if (flag) {
            composer2.startReplaceGroup(298250784);
            if (hudPanelEntry.isEnabled()) {
               composer2.startReplaceGroup(298276514);
               renderEdgeResizeHandle(
                  boxScope, hudPanelEntry, Alignment.Companion.getCenterStart(), AlignmentAnchor.Start, null, composer2, 28032 | 14 & index | HudPanelEntry.STABILITY_FLAGS << 3 | 112 & index
               );
               renderEdgeResizeHandle(
                  boxScope, hudPanelEntry, Alignment.Companion.getCenterEnd(), AlignmentAnchor.End, null, composer2, 28032 | 14 & index | HudPanelEntry.STABILITY_FLAGS << 3 | 112 & index
               );
               renderEdgeResizeHandle(
                  boxScope, hudPanelEntry, Alignment.Companion.getTopCenter(), null, AlignmentAnchor.Start, composer2, 28032 | 14 & index | HudPanelEntry.STABILITY_FLAGS << 3 | 112 & index
               );
               renderEdgeResizeHandle(
                  boxScope, hudPanelEntry, Alignment.Companion.getBottomCenter(), null, AlignmentAnchor.End, composer2, 28032 | 14 & index | HudPanelEntry.STABILITY_FLAGS << 3 | 112 & index
               );
               composer2.endReplaceGroup();
            } else {
               composer2.startReplaceGroup(298584034);
               composer2.endReplaceGroup();
            }

            remembered = boxScope;
            Alignment bottomEnd = Alignment.Companion.getBottomEnd();
            matched = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(hudPanelEntry);
            cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
               item = cachedValue;
            } else {
               Alignment alignment = bottomEnd;
               Function0 action = () -> HudElementOverlay.onCornerScaleStart(hudPanelEntry);
               remembered = boxScope;
               bottomEnd = alignment;
               composer2.updateRememberedValue(action);
               item = action;
            }

            item = (Function0)item;
            matched = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(hudPanelEntry);
            Object remembered2 = ComposeStateUtils.remember(composer2, matched, () -> (Function1) (offset -> HudElementOverlay.onCornerScaleDrag(hudPanelEntry, (androidx.compose.ui.geometry.Offset) offset)));

            renderHandleDot((BoxScope)remembered, bottomEnd, (Function0)item, (Function1)remembered2, composer2, 48 | 14 & index);
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(298775490);
            composer2.endReplaceGroup();
         }
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudElementOverlay.recomposeElementOverlay(boxScope, hudPanelEntry, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderDimensionBadge(BoxScope boxScope, HudPanelEntry hudPanelEntry, boolean flag, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(366673425);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(boxScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= ((idx & 64) == 0 ? composer2.changed(hudPanelEntry) : composer2.changedInstance(hudPanelEntry)) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changed(flag) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         HudLayout state = hudPanelEntry.getState();
         float amount = state != null ? state.getScale() : 1.0F;
         String str;
         if (flag) {
            String primaryText = hudPanelEntry.getPrimaryText();
            String text = "%.2f";
            Object[] objs = new Object[]{amount};
            str = primaryText + "  \u00b7  " + String.format(text, objs) + "\u00d7";
         } else {
            str = hudPanelEntry.getPrimaryText();
         }

         String text2 = str;
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long sp = TextUnitKt.getSp(11);
         FontWeight semiBold = FontWeight.Companion.getSemiBold();
         long color = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
         Modifier modifier = boxScope.align(Modifier.Companion, Alignment.Companion.getTopStart());
         boolean matched = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(hudPanelEntry);
         Object remembered = ComposeStateUtils.remember(composer2, matched, () -> ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> HudElementOverlay.measureDimensionBadge(hudPanelEntry, (androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints)));

         Modifier modifier3 = LayoutModifierKt.layout(modifier, (Function3)remembered);
         long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.6F);
         byte sizeDp = 6;
         matched = false;
         Modifier modifier4 = ComposeGraphics.background(modifier3, color2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp)));
         sizeDp = 8;
         matched = false;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         sizeDp = 3;
         matched = false;
         Modifier modifier5 = ComposeLayout.paddingHV(modifier4, dpSize, ComposeUnits.dp((float)sizeDp));
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            text2, modifier5, color, null, sp, null, semiBold, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_medium_style, composer2, 1597440, 24576, 114600
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudElementOverlay.recomposeDimensionBadge(boxScope, hudPanelEntry, flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderEdgeResizeHandle(BoxScope boxScope, HudPanelEntry hudPanelEntry, Alignment alignment, AlignmentAnchor alignmentAnchor, AlignmentAnchor alignmentAnchor2, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1655196469);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(boxScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= ((idx & 64) == 0 ? composer2.changed(hudPanelEntry) : composer2.changedInstance(hudPanelEntry)) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changed(alignment) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= composer2.changed(alignmentAnchor == null ? -1 : alignmentAnchor.ordinal()) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= composer2.changed(alignmentAnchor2 == null ? -1 : alignmentAnchor2.ordinal()) ? 16384 : 8192;
      }

      if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
         BoxScope boxScope2 = boxScope;
         Alignment alignment2 = alignment;
         boolean flag = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(hudPanelEntry);
         Object obj = composer2.rememberedValue();
         Object item;
         if (!flag && obj != Composer.Companion.getEmpty()) {
            item = obj;
         } else {
            Function0 action = () -> HudElementOverlay.onEdgeResizeStart(hudPanelEntry);
            boxScope2 = boxScope;
            alignment2 = alignment;
            composer2.updateRememberedValue(action);
            item = action;
         }

         item = (Function0)item;
         flag = ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(hudPanelEntry)) | (index & 7168) == 2048 | (index & 57344) == 16384;
         Object remembered = ComposeStateUtils.remember(composer2, flag, () -> (Function1) (offset -> HudElementOverlay.onEdgeResizeDrag(hudPanelEntry, alignmentAnchor, alignmentAnchor2, (androidx.compose.ui.geometry.Offset) offset)));

         renderHandleDot(boxScope2, alignment2, (Function0)item, (Function1)remembered, composer2, 14 & index | 112 & index >> 3);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudElementOverlay.recomposeEdgeResizeHandle(boxScope, hudPanelEntry, alignment, alignmentAnchor, alignmentAnchor2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderHandleDot(BoxScope boxScope, Alignment alignment, Function0 action, Function1 callback, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(288255209);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(boxScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(alignment) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(action) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= composer2.changedInstance(callback) ? 2048 : 1024;
      }

      if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
         Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());

         MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource)remembered;
         androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
         long val;
         if (isHandleHovered(state)) {
            composer2.startReplaceGroup(2135357462);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            composer2.endReplaceGroup();
            val = color;
         } else {
            composer2.startReplaceGroup(2135358455);
            long color2 = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
            composer2.endReplaceGroup();
            val = color2;
         }

         long val2 = val;
         long color3 = ThemeColors.INSTANCE.scrim(composer2, 6);
         remembered = boxScope.align(Modifier.Companion, alignment);
         boolean flag = (index & 112) == 32;
         Object remembered2 = ComposeStateUtils.remember(composer2, flag, () -> ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> HudElementOverlay.measureHandleDot(alignment, (androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints)));

         remembered = ComposeInteraction.pointerHoverIcon(ComposeInteraction.hoverable(ComposeLayout.size(LayoutModifierKt.layout((Modifier)remembered, (Function3)remembered2), HANDLE_HITBOX_DP), mutableInteractionSource2, false, 2), PointerIcon.Companion.getCrosshair(), false, 2);
         flag = composer2.changed(color3) | composer2.changed(val2);
         remembered2 = ComposeStateUtils.remember(composer2, flag, () -> ((kotlin.jvm.functions.Function1) drawScope -> HudElementOverlay.drawHandleCircle(color3, val2, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)));

         remembered = DrawModifierKt.drawBehind((Modifier)remembered, (Function1)remembered2);
         remembered2 = Unit.INSTANCE;
         flag = (index & 896) == 256 | (index & 7168) == 2048;
         Object remembered3 = ComposeStateUtils.remember(composer2, flag, () -> new HudElementOverlay.HandleDragPointerHandler(action, callback));

         BoxKt.Box(SuspendingPointerInputFilterKt.pointerInput((Modifier)remembered, remembered2, (PointerInputEventHandler)remembered3), composer2, 0);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudElementOverlay.recomposeHandleDot(boxScope, alignment, action, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final boolean isOverlayHovered(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   private static final boolean isHandleHovered(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   public static final Unit onCornerScaleStart(HudPanelEntry hudPanelEntry) {
      HudEditorState.INSTANCE.beginCornerScale(hudPanelEntry);
      return Unit.INSTANCE;
   }

   public static final Unit onCornerScaleDrag(HudPanelEntry hudPanelEntry, Offset offset) {
      HudEditorState.INSTANCE.updateCornerScale(hudPanelEntry, ComposeUnits.offsetUnbox(offset));
      return Unit.INSTANCE;
   }

   public static final Unit recomposeElementOverlay(BoxScope boxScope, HudPanelEntry hudPanelEntry, int idx, Composer composer, int changed) {
      renderElementOverlay(boxScope, hudPanelEntry, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit placeBadgeOffset(Placeable placeable, int idx, PlacementScope placementScope) {
      ComposeLayout.place(placementScope, placeable, 0, idx, 0.0F, 4);
      return Unit.INSTANCE;
   }

   public static final MeasureResult measureDimensionBadge(HudPanelEntry hudPanelEntry, MeasureScope measureScope, Measurable measurable, Constraints constraints) {
      Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.ConstraintsKt_Constraints$default(0, 0, 0, 0, 15, null));
      byte sizeDp = 4;
      int idx = 0;
      int index = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp((float)sizeDp));
      Rect rect = HudLayoutRegistry.INSTANCE.resolveBoundsRect(hudPanelEntry);
      float amount = rect != null ? rect.getTop() : 0.0F;
      int index2;
      if (amount >= (float)(placeable.getHeight() + index)) {
         index2 = -placeable.getHeight() - index;
      } else {
         long timestamp = hudPanelEntry.getTimestamp();
         index2 = (int)(timestamp & 4294967295L) + index;
      }

      idx = index2;
      final int captured1 = idx;
      return ComposeLayout.layout(measureScope, 0, 0, null, ((kotlin.jvm.functions.Function1) placementScope -> HudElementOverlay.placeBadgeOffset(placeable, captured1, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
   }

   public static final Unit recomposeDimensionBadge(BoxScope boxScope, HudPanelEntry hudPanelEntry, boolean flag, int idx, Composer composer, int changed) {
      renderDimensionBadge(boxScope, hudPanelEntry, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit onEdgeResizeStart(HudPanelEntry hudPanelEntry) {
      HudEditorState.INSTANCE.beginEdgeResize(hudPanelEntry);
      return Unit.INSTANCE;
   }

   public static final Unit onEdgeResizeDrag(HudPanelEntry hudPanelEntry, AlignmentAnchor alignmentAnchor, AlignmentAnchor alignmentAnchor2, Offset offset) {
      HudEditorState.INSTANCE.updateEdgeResize(hudPanelEntry, ComposeUnits.offsetUnbox(offset), alignmentAnchor, alignmentAnchor2);
      return Unit.INSTANCE;
   }

   public static final Unit recomposeEdgeResizeHandle(BoxScope boxScope, HudPanelEntry hudPanelEntry, Alignment alignment, AlignmentAnchor alignmentAnchor, AlignmentAnchor alignmentAnchor2, int idx, Composer composer, int changed) {
      renderEdgeResizeHandle(boxScope, hudPanelEntry, alignment, alignmentAnchor, alignmentAnchor2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit placeHandleOnBorder(Alignment alignment, Placeable placeable, PlacementScope placementScope) {
      BiasAlignment biasAlignment = alignment instanceof BiasAlignment ? (BiasAlignment)alignment : null;
      int idx = (int)((biasAlignment != null ? biasAlignment.getHorizontalBias() : 0.0F) * (float)placeable.getWidth() / 2.0F);
      int index = (int)((biasAlignment != null ? biasAlignment.getVerticalBias() : 0.0F) * (float)placeable.getHeight() / 2.0F);
      ComposeLayout.place(placementScope, placeable, idx, index, 0.0F, 4);
      return Unit.INSTANCE;
   }

   public static final MeasureResult measureHandleDot(Alignment alignment, MeasureScope measureScope, Measurable measurable, Constraints constraints) {
      Placeable placeable = ComposeLayout.measure(measurable, ComposeUnits.constraintsUnbox(constraints));
      return ComposeLayout.layout(measureScope, placeable.getWidth(), placeable.getHeight(), null, ((kotlin.jvm.functions.Function1) placementScope -> HudElementOverlay.placeHandleOnBorder(alignment, placeable, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
   }

   public static final Unit drawHandleCircle(long longVal, long longVal2, DrawScope drawScope) {
      ComposeGraphics.drawCircle(drawScope, longVal, ComposeTextUnitReflectBridge.Size_getMinDimension_impl(ComposeGraphics.drawScopeSize(drawScope)) / 2.0F, 0L, 0.0F, null, null, 0, 124);
      float amount = ComposeTextUnitReflectBridge.Size_getMinDimension_impl(ComposeGraphics.drawScopeSize(drawScope)) / 2.0F;
      byte sizeDp = 1;
      ComposeGraphics.drawCircle(drawScope, longVal2, amount - ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float)sizeDp)), 0L, 0.0F, null, null, 0, 124);
      return Unit.INSTANCE;
   }

   public static final Unit recomposeHandleDot(BoxScope boxScope, Alignment alignment, Function0 action, Function1 callback, int idx, Composer composer, int changed) {
      renderHandleDot(boxScope, alignment, action, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   static {
      byte byteVal = 6;
      SELECTION_CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)byteVal));
      byteVal = 8;
      HANDLE_HITBOX_DP = ComposeUnits.dp((float)byteVal);
   }

   public static final class ScrollScalePointerHandler implements PointerInputEventHandler {
      public final HudPanelEntry element;

      public ScrollScalePointerHandler(HudPanelEntry element2) {
         this.element = element2;
      }

      @Override
      public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
         Object obj = pointerInputScope.awaitPointerEventScope(new HudElementOverlay.ScrollScalePointerHandler.ScrollAwaitLoop(this.element, null), continuation);
         return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
      }

      public static final class ScrollAwaitLoop extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public Object receiver;
         public final HudPanelEntry element;

         public ScrollAwaitLoop(HudPanelEntry element2, Continuation continuation) {
            super(2, continuation);
            this.element = element2;
         }

         // $VF: Irreducible bytecode was duplicated to produce valid code
         @Override
         public final Object invokeSuspend(Object obj) {
            AwaitPointerEventScope receiver2 = (AwaitPointerEventScope)this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object item;
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  Continuation continuation = this;
                  this.receiver = receiver2;
                  this.label = 1;
                  item = (HudEditorState)ComposeUiReflectBridge.AwaitPointerEventScope_awaitPointerEvent$default(receiver2, null, continuation, 1, null);
                  if (item == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               case 1:
                  ResultKt.throwOnFailure(obj);
                  item = (HudEditorState)obj;
                  break;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            do {
               PointerEvent pointerEvent = (PointerEvent)item;
               if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(PointerEventType.Companion))) {
                  item = (PointerInputChange)CollectionsKt.firstOrNull(pointerEvent.getChanges());
                  if (item != null) {
                     PointerInputChange pointerInputChange = (PointerInputChange)item;
                     item = HudEditorState.INSTANCE;
                     HudPanelEntry element2 = this.element;
                     long val = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0(pointerInputChange);
                     int idx = (int)(val & 4294967295L);
                     ((HudEditorState)(item)).scaleByScroll(element2, Float.intBitsToFloat(idx));
                     pointerInputChange.consume();
                  }
               }

               Continuation continuation2 = this;
               this.receiver = receiver2;
               this.label = 1;
               item = (HudEditorState)ComposeUiReflectBridge.AwaitPointerEventScope_awaitPointerEvent$default(receiver2, null, continuation2, 1, null);
            } while (item != coroutineSuspended);

            return coroutineSuspended;
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            HudElementOverlay.ScrollScalePointerHandler.ScrollAwaitLoop scrollAwaitLoop = new HudElementOverlay.ScrollScalePointerHandler.ScrollAwaitLoop(this.element, continuation);
            scrollAwaitLoop.receiver = obj;
            return scrollAwaitLoop;
         }

         public final Object awaitScrollEvents(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
            return ((HudElementOverlay.ScrollScalePointerHandler.ScrollAwaitLoop)this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.awaitScrollEvents((AwaitPointerEventScope)obj, (Continuation)obj2);
         }
      }
   }

   public static final class TapSelectPointerHandler implements PointerInputEventHandler {
      public final HudPanelEntry element;

      public TapSelectPointerHandler(HudPanelEntry element2) {
         this.element = element2;
      }

      @Override
      public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
         Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, new HudElementOverlay.TapSelectPointerHandler.PressSelectHandler(this.element, null), null, 11, continuation);
         return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
      }

      public static final class PressSelectHandler extends SuspendLambda implements Function3<Object, Object, Object, Object> {
         public int label;
         public long pressOffset;
         public final HudPanelEntry element;

         public PressSelectHandler(HudPanelEntry element2, Continuation continuation) {
            super(3, continuation);
            this.element = element2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            long pressOffset2 = this.pressOffset;
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  HudEditorState.INSTANCE.handleElementTap(this.element, pressOffset2);
                  return Unit.INSTANCE;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         public final Object onPress(PressGestureScope pressGestureScope, long longVal, Continuation continuation) {
            HudElementOverlay.TapSelectPointerHandler.PressSelectHandler pressSelectHandler = new HudElementOverlay.TapSelectPointerHandler.PressSelectHandler(this.element, continuation);
            pressSelectHandler.pressOffset = longVal;
            return pressSelectHandler.invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2, Object obj3) {
            return this.onPress((PressGestureScope)obj, ComposeUnits.offsetUnbox((Offset)obj2), (Continuation)obj3);
         }
      }
   }

   public static final class HandleDragPointerHandler implements PointerInputEventHandler {
      public final Function0 onDragStart;
      public final Function1 onDragDelta;

      public HandleDragPointerHandler(Function0 onDragStart2, Function1 onDragDelta2) {
         this.onDragStart = onDragStart2;
         this.onDragDelta = onDragDelta2;
      }

      @Override
      public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
         Object obj = DragGestureDetectorKt.detectDragGestures(
            pointerInputScope,
            ((kotlin.jvm.functions.Function1) offset -> HudElementOverlay.HandleDragPointerHandler.handleDragStart(this.onDragStart, (androidx.compose.ui.geometry.Offset) offset)),
            ((kotlin.jvm.functions.Function0) HudElementOverlay.HandleDragPointerHandler::handleDragEnd),
            ((kotlin.jvm.functions.Function0) HudElementOverlay.HandleDragPointerHandler::handleDragCancel),
            ((kotlin.jvm.functions.Function2) (pointerInputChange, offset) -> HudElementOverlay.HandleDragPointerHandler.handleDragDelta(this.onDragDelta, (androidx.compose.ui.input.pointer.PointerInputChange) pointerInputChange, (androidx.compose.ui.geometry.Offset) offset)),
            continuation
         );
         return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
      }

      public static final Unit handleDragStart(Function0 action, Offset offset) {
         action.invoke();
         return Unit.INSTANCE;
      }

      public static final Unit handleDragEnd() {
         HudEditorState.INSTANCE.endTransform();
         return Unit.INSTANCE;
      }

      public static final Unit handleDragCancel() {
         HudEditorState.INSTANCE.endTransform();
         return Unit.INSTANCE;
      }

      public static final Unit handleDragDelta(Function1 callback, PointerInputChange pointerInputChange, Offset offset) {
         pointerInputChange.consume();
         callback.invoke(offset);
         return Unit.INSTANCE;
      }
   }

   public static final class ElementDragPointerHandler implements PointerInputEventHandler {
      public final HudPanelEntry element;

      public ElementDragPointerHandler(HudPanelEntry element2) {
         this.element = element2;
      }

      @Override
      public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
         Object obj = DragGestureDetectorKt.detectDragGestures(
            pointerInputScope,
            ((kotlin.jvm.functions.Function1) offset -> HudElementOverlay.ElementDragPointerHandler.onBodyDragStart(this.element, (androidx.compose.ui.geometry.Offset) offset)),
            ((kotlin.jvm.functions.Function0) HudElementOverlay.ElementDragPointerHandler::onBodyDragEnd),
            ((kotlin.jvm.functions.Function0) HudElementOverlay.ElementDragPointerHandler::onBodyDragCancel),
            ((kotlin.jvm.functions.Function2) (pointerInputChange, offset) -> HudElementOverlay.ElementDragPointerHandler.onBodyDragDelta(this.element, (androidx.compose.ui.input.pointer.PointerInputChange) pointerInputChange, (androidx.compose.ui.geometry.Offset) offset)),
            continuation
         );
         return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
      }

      public static final Unit onBodyDragStart(HudPanelEntry hudPanelEntry, Offset offset) {
         HudEditorState.INSTANCE.beginDrag(hudPanelEntry);
         return Unit.INSTANCE;
      }

      public static final Unit onBodyDragEnd() {
         HudEditorState.INSTANCE.endTransform();
         return Unit.INSTANCE;
      }

      public static final Unit onBodyDragCancel() {
         HudEditorState.INSTANCE.endTransform();
         return Unit.INSTANCE;
      }

      public static final Unit onBodyDragDelta(HudPanelEntry hudPanelEntry, PointerInputChange pointerInputChange, Offset offset) {
         pointerInputChange.consume();
         HudEditorState.INSTANCE.updateDrag(hudPanelEntry, ComposeUnits.offsetUnbox(offset));
         return Unit.INSTANCE;
      }
   }
}
