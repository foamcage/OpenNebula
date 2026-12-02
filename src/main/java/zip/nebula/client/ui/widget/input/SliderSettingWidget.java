package zip.nebula.client.ui.widget.input;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Collection;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.SlotListSettingState;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
public final class SliderSettingWidget {
   public static final float FACTOR;

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderSection(SlotListSettingState slotListSettingState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(-510545344);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(slotListSettingState) : composer2.changedInstance(slotListSettingState)) ? 4 : 2);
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

         androidx.compose.runtime.State state = slotListSettingState.observeAsState(composer2, SlotListSettingState.STABILITY_FLAGS | 14 & index);
         Object obj = composer2.rememberedValue();
         boolean matched = false;
         Object item3;
         if (obj == Composer.Companion.getEmpty()) {
            MutableIntState intState = SnapshotIntStateKt.mutableIntStateOf(0);
            composer2.updateRememberedValue(intState);
            item3 = intState;
         } else {
            item3 = obj;
         }

         MutableIntState intState2 = (MutableIntState)item3;
         item3 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));

         MutableState state3 = (MutableState)item3;
         CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
         matched = false;
         Object item4 = composer2.consume(localFocusManager);
         FocusManager focusManager = (FocusManager)item4;
         matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(slotListSettingState);
         item4 = composer2.rememberedValue();
         byte sizeDp = 0;
         if (!matched && item4 != Composer.Companion.getEmpty()) {
            item3 = item4;
         } else {
            Function2 block = (number, intVal) -> SliderSettingWidget.resolveTarget(slotListSettingState, KotlinReflectBridge.unboxInt(number), (java.lang.Integer) intVal);
            composer2.updateRememberedValue(block);
            item3 = block;
         }

         Function2 block2 = (Function2)item3;
         obj = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
         sizeDp = 0;
         Vertical top = Arrangement.INSTANCE.getTop();
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier)obj);
         SettingRowContainer.renderSection(
            slotListSettingState.getSetting().getName(),
            slotListSettingState.getSetting().getDescription(),
            null,
            slotListSettingState,
            SliderSettingWidget.ComposableSingletons.INSTANCE.getEmptySlotLambda(),
            composer2,
            24576 | SlotListSettingState.STABILITY_FLAGS << 9 | 7168 & index << 9,
            4
         );
         item3 = Modifier.Companion;
         byte sizeDp2 = 20;
         float dpSize = ComposeUnits.dp((float)sizeDp2);
         sizeDp2 = 20;
         float dpSize2 = ComposeUnits.dp((float)sizeDp2);
         sizeDp2 = 14;
         Modifier modifier3 = ComposeLayout.paddingLTRB((Modifier)item3, dpSize, 0.0F, dpSize2, ComposeUnits.dp((float)sizeDp2), 2);
         byte sizeDp3 = 6;
         Vertical top2 = Arrangement.INSTANCE.getTop();
         Horizontal start2 = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top2, start2, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
         int index2 = 6 | 112 & sizeDp3 >> 6;
         ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
         Vertical vertical = ComposeLayout.spacedBy(FACTOR);
         byte sizeDp4 = 48;
         Modifier Companion = Modifier.Companion;
         Horizontal start3 = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical, start3, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion);
         Composer composer6 = composer2;
         composer2.startReplaceGroup(-1751522999);
         Iterable iterable = CollectionsKt.chunked(ArraysKt.getIndices(slotListSettingState.getSlotLabels()), slotListSettingState.getColumns());

         for (Object item : iterable) {
            List list = (List)item;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(FACTOR);
            byte sizeDp5 = 48;
            Modifier Companion2 = Modifier.Companion;
            androidx.compose.ui.Alignment.Vertical top3 = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(horizontal, top3, composer6, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer6, measurePolicy4, Companion2);
            Composer composer8 = composer6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            composer6.startReplaceGroup(1084897763);
            Iterable iterable2 = list;

            for (Object item2 : iterable2) {
               int index3 = ((Number)item2).intValue();
               item3 = slotListSettingState.getSlotLabels()[index3];
               Integer orNull = (Integer)CollectionsKt.getOrNull(getItems(state), index3);
               String emptyLabel = slotListSettingState.getEmptyLabel();
               boolean matched2 = isUiState(state3) && resolveCount(intState2) == index3;
               boolean changed = composer8.changed(index3);
               Object remembered = ComposeStateUtils.remember(composer8, changed, () -> (Function0) (() -> SliderSettingWidget.resolveCount(index3, state3, intState2)));

               renderSection(
                  (String)item3,
                  orNull,
                  emptyLabel,
                  matched2,
                  (Function0)remembered,
                  ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                  composer8,
                  0,
                  0
               );
            }

            composer8.endReplaceGroup();
            composer8.startReplaceGroup(1084924726);
            int index4 = slotListSettingState.getColumns() - list.size();

            for (byte sizeDp6 = 0; sizeDp6 < index4; sizeDp6 += 1) {
               SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer8, 0);
            }

            composer8.endReplaceGroup();
            composer6.endNode();
         }

         composer6.endReplaceGroup();
         composer2.endNode();
         AnimatedVisibilityKt.AnimatedVisibility(
            columnScope,
            isUiState(state3),
            null,
            ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null)
               .plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
            ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null)
               .plus(ComposeInteraction.fadeOut(null, 0.0F, 3)),
            null,
            ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(1816223492, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> SliderSettingWidget.renderContent(intState2, state, slotListSettingState, block2, focusManager, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            1600512 | 14 & index2,
            18
         );
         composer2.endNode();
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SliderSettingWidget.renderContent(slotListSettingState, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderSection(
      String str, Integer intVal, String str2, boolean flag, Function0 action, Modifier modifier, Composer composer2, int idx, int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(1803261841);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(intVal) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changed(str2) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= composer2.changed(flag) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= composer2.changedInstance(action) ? 16384 : 8192;
      }

      if ((defaultFlags & 32) != 0) {
         index |= 196608;
      } else if ((idx & 196608) == 0) {
         index |= composer2.changed(modifier) ? 131072 : 65536;
      }

      if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
         if ((defaultFlags & 32) != 0) {
            modifier = Modifier.Companion;
         }

         Object obj = composer2.rememberedValue();
         byte sizeDp = 0;
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
            composer2.updateRememberedValue(mutableInteractionSource);
            item = mutableInteractionSource;
         } else {
            item = obj;
         }

         MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource)item;
         androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
         long val;
         if (flag) {
            composer2.startReplaceGroup(2062821412);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.12F);
            composer2.endReplaceGroup();
            val = color;
         } else if (isStateHolder(state)) {
            composer2.startReplaceGroup(2062823428);
            long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
            composer2.endReplaceGroup();
            val = color2;
         } else {
            composer2.startReplaceGroup(2062825348);
            long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
            composer2.endReplaceGroup();
            val = color3;
         }

         androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
         long val2;
         if (flag) {
            composer2.startReplaceGroup(2062829374);
            long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
            composer2.endReplaceGroup();
            val2 = color4;
         } else if (isStateHolder(state)) {
            composer2.startReplaceGroup(2062831395);
            long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
            composer2.endReplaceGroup();
            val2 = color5;
         } else {
            composer2.startReplaceGroup(2062833016);
            long color6 = ThemeColors.INSTANCE.divider(composer2, 6);
            composer2.endReplaceGroup();
            val2 = color6;
         }

         androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
         item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE()), resolveTimestamp(state2), null, 2);
         sizeDp = 1;
         item = ComposeInteraction.clickable(ComposeInteraction.pointerHoverIcon(ComposeGraphics.border((Modifier)item, ComposeUnits.dp((float)sizeDp), resolveTimestampPrimary(state3), NebulaUiPrimitives.getCORNER_SHAPE()), PointerIcon.Companion.getHand(), false, 2), mutableInteractionSource2, null, false, null, null, action, 28);
         sizeDp = 10;
         obj = ComposeLayout.paddingHVDefault((Modifier)item, ComposeUnits.dp((float)sizeDp), 0.0F, 2);
         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp2 = 8;
         HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
         short mask = 432;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier)obj);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         boolean isStateHolder = isStateHolder(state);
         TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
         long val3;
         if (!flag && !isStateHolder(state)) {
            composer2.startReplaceGroup(-533487750);
            long color7 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            composer2.endReplaceGroup();
            val3 = color7;
         } else {
            composer2.startReplaceGroup(-533488680);
            long color8 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            composer2.endReplaceGroup();
            val3 = color8;
         }

         label114: {
            long val4 = val3;
            long sp = TextUnitKt.getSp(12);
            Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MarqueeTextWidget.renderSection(str, isStateHolder, modifier3, body_style, val4, sp, null, 0.0F, 0.0F, composer2, 196608 | 14 & index, 448);
            if (intVal != null) {
               item = String.valueOf(intVal.intValue());
               if (item != null) {
                  break label114;
               }
            }

            item = str2;
            if (str2 == null) {
               item = "";
            }
         }

         String text = (String)item;
         body_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long val5;
         if (intVal == null) {
            composer2.startReplaceGroup(-533478017);
            long color9 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
            composer2.endReplaceGroup();
            val5 = color9;
         } else if (flag) {
            composer2.startReplaceGroup(-533476134);
            long color10 = ThemeColors.INSTANCE.primary(composer2, 6);
            composer2.endReplaceGroup();
            val5 = color10;
         } else {
            composer2.startReplaceGroup(-533474536);
            long color11 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            composer2.endReplaceGroup();
            val5 = color11;
         }

         long val6 = val5;
         long sp2 = TextUnitKt.getSp(12);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            text, null, val6, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_style, composer2, 24576, 24576, 114666
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured2 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SliderSettingWidget.renderContent(str, intVal, str2, flag, action, captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final List getItems(androidx.compose.runtime.State state) {
      return (List)state.getValue();
   }

   private static final int resolveCount(MutableIntState intState) {
      IntState intState2 = intState;
      return intState2.getIntValue();
   }

   private static final void resetCounterState(MutableIntState intState, int idx) {
      intState.setIntValue(idx);
   }

   private static final boolean isUiState(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (Boolean)state2.getValue();
   }

   private static final void resetUiState(MutableState state, boolean flag) {
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   private static final boolean isStateHolder(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   private static final long resolveTimestamp(androidx.compose.runtime.State state) {
      return ComposeGraphics.colorUnbox((Color)state.getValue());
   }

   private static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
      return ComposeGraphics.colorUnbox((Color)state.getValue());
   }

   public static final Unit resolveTarget(SlotListSettingState slotListSettingState, int idx, Integer intVal) {
      List list = CollectionsKt.toMutableList((Collection)slotListSettingState.getSetting().getValue());
      list.set(idx, intVal);
      slotListSettingState.updateValue(list);
      return Unit.INSTANCE;
   }

   public static final Unit resolveCount(int idx, MutableState state, MutableIntState intState) {
      if (isUiState(state) && resolveCount(intState) == idx) {
         resetUiState(state, false);
      } else {
         resetCounterState(intState, idx);
         resetUiState(state, true);
      }

      return Unit.INSTANCE;
   }

   public static final Unit resolveComposableContent(Function2 block, MutableIntState intState, double doubleVal) {
      block.invoke(resolveCount(intState), MathKt.roundToInt(doubleVal));
      return Unit.INSTANCE;
   }

   public static final Unit resolveFocusManager(FocusManager focusManager, Function2 block, Integer intVal, SlotListSettingState slotListSettingState, MutableIntState intState) {
      ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
      block.invoke(resolveCount(intState), intVal == null ? slotListSettingState.getMinSlotIndex() : null);
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(
      MutableIntState intState,
      androidx.compose.runtime.State state,
      SlotListSettingState slotListSettingState,
      Function2 block,
      FocusManager focusManager,
      AnimatedVisibilityScope animatedVisibilityScope,
      Composer composer,
      int idx
   ) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         composer.startMovableGroup(1634055578, resolveCount(intState));
         Integer orNull = (Integer)CollectionsKt.getOrNull(getItems(state), resolveCount(intState));
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 10;
         Modifier modifier = ComposeLayout.paddingLTRB(Companion, 0.0F, ComposeUnits.dp((float)sizeDp), 0.0F, 0.0F, 13);
         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp2 = 10;
         HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
         short mask = 438;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         double value = (double)(orNull != null ? orNull : slotListSettingState.getMinSlotIndex());
         double minSlotIndex = (double)slotListSettingState.getMinSlotIndex();
         double maxSlotIndex = (double)slotListSettingState.getMaxSlotIndex();
         byte sizeDp3 = 0;
         Object obj = null;
         boolean flag = composer.changed(block);
         Object cachedValue = composer.rememberedValue();
         Object item;
         if (!flag && cachedValue != Composer.Companion.getEmpty()) {
            item = cachedValue;
         } else {
            Object item2 = null;
            byte sizeDp4 = 0;
            double value2 = maxSlotIndex;
            double value3 = minSlotIndex;
            double value4 = value;
            Function1 callback = number -> SliderSettingWidget.resolveComposableContent(block, intState, KotlinReflectBridge.unboxDouble(number));
            value = value4;
            minSlotIndex = value3;
            maxSlotIndex = value2;
            sizeDp3 = sizeDp4;
            obj = item2;
            composer.updateRememberedValue(callback);
            item = callback;
         }

         NumberInputWidget.renderSection(value, minSlotIndex, maxSlotIndex, sizeDp3, (DurationUnit)obj, (Function1)item, null, composer, 27648, 64);
         String emptyLabel = slotListSettingState.getEmptyLabel();
         if (emptyLabel == null) {
            composer.startReplaceGroup(-1235349940);
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(-1235349939);
            String str = emptyLabel;
            boolean matched = composer.changedInstance(focusManager) | composer.changed(block) | composer.changed(orNull) | composer.changedInstance(slotListSettingState);
            Object cachedValue2 = composer.rememberedValue();
            Object item3;
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
               item3 = cachedValue2;
            } else {
               Function0 action = () -> SliderSettingWidget.resolveFocusManager(focusManager, block, orNull, slotListSettingState, intState);
               str = emptyLabel;
               Function0 action2 = action;
               composer.updateRememberedValue(action2);
               item3 = action2;
            }

            NebulaUiPrimitives.renderSection(str, (Function0)item3, null, null, orNull == null ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary, false, composer, 0, 44);
            composer.endReplaceGroup();
         }

         composer.endNode();
         composer.endMovableGroup();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderContent(SlotListSettingState slotListSettingState, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderSection(slotListSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(
      String str, Integer intVal, String str2, boolean flag, Function0 action, Modifier modifier, int idx, int index, Composer composer, int changed
   ) {
      renderSection(str, intVal, str2, flag, action, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   static {
      byte byteVal = 6;
      FACTOR = ComposeUnits.dp((float)byteVal);
   }

   public final static class ComposableSingletons {
      public static final SliderSettingWidget.ComposableSingletons INSTANCE = new SliderSettingWidget.ComposableSingletons();
      public static Function2 emptySlotLambda = ComposableLambdaKt.composableLambdaInstance(1408678794, false, ((kotlin.jvm.functions.Function2) (composer, number) -> SliderSettingWidget.ComposableSingletons.renderEmptySlot((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getEmptySlotLambda() {
         return emptySlotLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderEmptySlot(Composer composer, int idx) {
         if (!composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
