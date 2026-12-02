package zip.nebula.client.ui.widget.surface;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.Reflection;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.CommandBindsManager;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.PriorityListSettingState;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorFieldWidgets;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorItemPicker;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorNodeTypeSelector;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorToggleRow;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;
import zip.nebula.client.ui.compose.runtime.BooleanSettingState;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;
import zip.nebula.client.ui.compose.runtime.InfoSettingState;
import zip.nebula.client.ui.compose.runtime.MultiSelectSettingState;
import zip.nebula.client.ui.compose.runtime.SelectorSettingState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.DurationSettingDescriptor;
import zip.nebula.client.ui.widget.core.ForgeSetupSettingState;
import zip.nebula.client.ui.widget.core.GridSettingDescriptor;
import zip.nebula.client.ui.widget.core.NumberRangeSettingDescriptor;
import zip.nebula.client.ui.widget.core.PriorityListSettingWidget;
import zip.nebula.client.ui.widget.core.RouteSettingDescriptor;
import zip.nebula.client.ui.widget.core.SlotListSettingState;
import zip.nebula.client.ui.widget.core.StringListSettingState;
import zip.nebula.client.ui.widget.core.StringSettingState;
import zip.nebula.client.ui.widget.input.ColorPickerWidget;
import zip.nebula.client.ui.widget.input.ColorSettingDescriptor;
import zip.nebula.client.ui.widget.input.GridSelectorWidget;
import zip.nebula.client.ui.widget.input.ItemPickerDialogWidget;
import zip.nebula.client.ui.widget.input.KeybindCaptureWidget;
import zip.nebula.client.ui.widget.input.KeybindConflictBanner;
import zip.nebula.client.ui.widget.input.KeybindSettingState;
import zip.nebula.client.ui.widget.input.MultiSelectDropdownWidget;
import zip.nebula.client.ui.widget.input.NumberInputWidget;
import zip.nebula.client.ui.widget.input.NumberRangeInputWidget;
import zip.nebula.client.ui.widget.input.RouteSelectorWidget;
import zip.nebula.client.ui.widget.input.SliderSettingWidget;
public final class SettingPanelRenderer {
   public static final float ROW_CORNER_RADIUS;

   private static final void setKeybindConflict(MutableState state, ConflictInfo conflictInfo) {
      state.setValue(conflictInfo);
   }

   public static final Object getItemKey(List list, int idx, SettingUiState settingUiState) {
      return list.get(idx);
   }

   private static final Keybind readKeybindState(androidx.compose.runtime.State state) {
      return (Keybind)state.getValue();
   }

   public static final Unit recomposeSettingWidget(SettingUiState settingUiState, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderSettingWidget(settingUiState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   private static final long readHighlightColor(androidx.compose.runtime.State state) {
      return ComposeGraphics.colorUnbox((Color)state.getValue());
   }

   public static final Unit renderAnimatedSettingRow(List list, int idx, SettingUiState settingUiState, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int changed) {
      if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
         Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
         byte sizeDp = 6;
         Vertical top = Arrangement.INSTANCE.getTop();
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         List list2 = CollectionsKt.take(list, idx);
         boolean flag = false;
         ListIterator listIterator = list2.listIterator(list2.size());

         int index;
         label62: {
            while (listIterator.hasPrevious()) {
               SettingUiState settingUiState2 = (SettingUiState)listIterator.previous();
               if (!settingUiState2.getSetting().isHidden()) {
                  index = listIterator.nextIndex();
                  break label62;
               }
            }

            index = -1;
         }

         int index2 = index;
         boolean matched = index2 != -1;
         flag = settingUiState instanceof BannerSettingState;
         boolean matched2 = matched && list.get(index2) instanceof BannerSettingState;
         if (matched && !flag && !matched2) {
            composer.startReplaceGroup(-1717191848);
            Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 1;
            Modifier modifier4 = ComposeLayout.height(modifier3, ComposeUnits.dp((float)sizeDp2));
            sizeDp2 = 20;
            BoxKt.Box(
               ComposeGraphics.backgroundDefault(ComposeLayout.paddingHVDefault(modifier4, ComposeUnits.dp((float)sizeDp2), 0.0F, 2), ThemeColors.INSTANCE.divider(composer, 6), null, 2),
               composer,
               0
            );
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(-1716797838);
            composer.endReplaceGroup();
         }

         renderSettingWidget(settingUiState, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), composer, 48, 0);
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderMinMaxWidget(SettingUiState settingUiState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         NumberRangeInputWidget.renderSection((NumberRangeSettingDescriptor)settingUiState, null, composer, NumberRangeSettingDescriptor.STABILITY_FLAGS, 2);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final void renderSettingColumn(List list, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(-163545148);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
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

         composer2.startReplaceGroup(1746908521);
         Iterable iterable = list;
         byte sizeDp = 0;

         for (Object item : iterable) {
            SettingUiState settingUiState = (SettingUiState)item;
            settingUiState.observeAsState(composer2, 0).getValue();
         }

         composer2.endReplaceGroup();
         Iterable iterable2 = list;
         boolean matched;
         if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
            matched = false;
         } else {
            label127: {
               for (Object item2 : iterable2) {
                  SettingUiState settingUiState2 = (SettingUiState)item2;
                  if (!settingUiState2.getSetting().isHidden()) {
                     matched = true;
                     break label127;
                  }
               }

               matched = false;
            }
         }

         boolean matched2 = matched;
         if (matched2) {
            composer2.startReplaceGroup(-1680221874);
            Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            sizeDp = 12;
            Modifier modifier3 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F), null, 2);
            sizeDp = 1;
            float dpSize = ComposeUnits.dp((float)sizeDp);
            long color = ThemeColors.INSTANCE.divider(composer2, 6);
            sizeDp = 12;
            Modifier modifier4 = ComposeGraphics.border(modifier3, dpSize, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp)));
            byte sizeDp2 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier4);
            int index2 = 6 | 112 & sizeDp2 >> 6;
            Composer composer4 = composer2;
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            composer2.startReplaceGroup(-135660999);
            Iterable iterable3 = list;
            int index3 = 0;

            for (Object item3 : iterable3) {
               int index4 = index3++;
               if (index4 < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               SettingUiState settingUiState3 = (SettingUiState)item3;
               composer4.startMovableGroup(-1197666711, settingUiState3.getSetting().getName());
               boolean matched3 = !settingUiState3.getSetting().isHidden();
               AnimatedVisibilityKt.AnimatedVisibility(
                  columnScope,
                  matched3,
                  null,
                  ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null)
                     .plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
                  ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null)
                     .plus(ComposeInteraction.fadeOut(null, 0.0F, 3)),
                  null,
                  ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-236185210, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> SettingPanelRenderer.renderAnimatedSettingRow(list, index4, settingUiState3, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer4, 54))),
                  composer4,
                  1600512 | 14 & index2,
                  18
               );
               composer4.endMovableGroup();
            }

            composer4.endReplaceGroup();
            composer2.endNode();
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(-1678146114);
            composer2.endReplaceGroup();
         }
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.recomposeSettingColumn(list, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final void accessSetKeybindConflict(MutableState state, ConflictInfo conflictInfo) {
      setKeybindConflict(state, conflictInfo);
   }

   private static final ConflictInfo getKeybindConflict(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (ConflictInfo)state2.getValue();
   }

   public static final Unit recomposeSettingColumn(List list, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderSettingColumn(list, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit onKeybindConflictDetected(MutableState state, ConflictInfo conflictInfo) {
      setKeybindConflict(state, conflictInfo);
      return Unit.INSTANCE;
   }

   public static void appendSettingItemsWithDefaults(LazyListScope lazyListScope, String str, List list, float floatVal, Setting setting, int idx, Object obj) {
      if ((idx & 4) != 0) {
         byte sizeDp = 0;
         floatVal = ComposeUnits.dp((float)sizeDp);
      }

      if ((idx & 8) != 0) {
         setting = null;
      }

      appendSettingItems(lazyListScope, str, list, floatVal, setting);
   }

   public static final Unit renderKeybindWidget(SettingUiState settingUiState, ConflictInfo conflictInfo2, MutableState state, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         KeybindSettingState keybindSettingState = (KeybindSettingState)settingUiState;
         Object obj = null;
         ConflictInfo conflictInfo3 = conflictInfo2;
         boolean flag = composer.changedInstance(settingUiState);
         Object cachedValue = composer.rememberedValue();
         Object item2;
         if (!flag && cachedValue != Composer.Companion.getEmpty()) {
            item2 = cachedValue;
         } else {
            Object item3 = null;
            KeybindSettingState keybindSettingState2 = keybindSettingState;
            Function1 callback = keybind -> SettingPanelRenderer.findKeybindConflict(settingUiState, (Keybind) keybind);
            keybindSettingState = keybindSettingState2;
            obj = item3;
            conflictInfo3 = conflictInfo2;
            composer.updateRememberedValue(callback);
            item2 = callback;
         }

         item2 = (Function1)item2;
         flag = false;
         Object remembered = ComposeStateUtils.remember(composer, () -> (Function1) (conflictInfo -> SettingPanelRenderer.onKeybindConflictDetected(state, (ConflictInfo) conflictInfo)));

         KeybindCaptureWidget.renderSection(
            keybindSettingState,
            (Modifier)obj,
            conflictInfo3,
            (Function1)item2,
            (Function1)remembered,
            composer,
            24576 | KeybindSettingState.COMPOSE_STABILITY | ConflictInfo.COMPOSE_STABILITY << 6,
            2
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final void appendSettingItems(LazyListScope lazyListScope, String str, List list, float floatVal, Setting setting) {
      HashMap map = new HashMap();
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         SettingUiState settingUiState2 = (SettingUiState)item;
         String name = settingUiState2.getSetting().getName();
         list2.add(
            new SettingPanelRenderer.SettingItemKey(str, name, KotlinReflectBridge.unboxInt(map.merge(name, 1, ((java.util.function.BiFunction) (arg, obj) -> SettingPanelRenderer.mergeDuplicateKeyCount(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)))))
         );
      }

      List list3 = (List)list2;
      Function2 block = (number, settingUiState) -> SettingPanelRenderer.getItemKey(list3, KotlinReflectBridge.unboxInt(number), (SettingUiState) settingUiState);
      lazyListScope.items(
         list.size(),
         block != null ? new SettingPanelRenderer.SettingItemKeyLambda(block, list) : null,
         new SettingPanelRenderer.SettingContentTypeLambda(list),
         (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(2039820996, true, new SettingPanelRenderer.SettingItemsIndexedLambda(list, list, setting, floatVal))))
      );
   }

   public static final Unit renderSelectorWidget(SettingUiState settingUiState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         RouteEditorNodeTypeSelector.renderPanel((SelectorSettingState)settingUiState, null, composer, SelectorSettingState.COMPOSE_STABILITY, 2);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   private static final void renderSettingCardContainer(
      boolean flag, boolean flag2, boolean flag3, boolean flag4, Modifier modifier, Function2 block, Composer composer2, int idx, int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(-786332562);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(flag) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(flag2) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changed(flag3) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= composer2.changed(flag4) ? 2048 : 1024;
      }

      if ((defaultFlags & 16) != 0) {
         index |= 24576;
      } else if ((idx & 24576) == 0) {
         index |= composer2.changed(modifier) ? 16384 : 8192;
      }

      if ((idx & 196608) == 0) {
         index |= composer2.changedInstance(block) ? 131072 : 65536;
      }

      if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
         if ((defaultFlags & 16) != 0) {
            modifier = Modifier.Companion;
         }

         float amount;
         if (flag) {
            amount = ROW_CORNER_RADIUS;
         } else {
            byte sizeDp = 0;
            amount = ComposeUnits.dp((float)sizeDp);
         }

         float amount2 = amount;
         if (flag2) {
            amount = ROW_CORNER_RADIUS;
         } else {
            byte sizeDp2 = 0;
            amount = ComposeUnits.dp((float)sizeDp2);
         }

         float amount3 = amount;
         RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShapeCorners(amount2, amount2, amount3, amount3);
         long color = ThemeColors.INSTANCE.divider(composer2, 6);
         long val;
         if (flag4) {
            composer2.startReplaceGroup(248670368);
            long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.1F);
            composer2.endReplaceGroup();
            val = color2;
         } else {
            composer2.startReplaceGroup(248671321);
            composer2.endReplaceGroup();
            val = ComposeGraphics.colorTransparent();
         }

         androidx.compose.runtime.State state = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
            val, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12
         );
         Modifier modifier2 = ComposeGraphics.backgroundDefault(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), roundedCornerShape), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F), null, 2), readHighlightColor(state), null, 2);
         boolean matched = (index & 14) == 4 | (index & 112) == 32 | composer2.changed(color);
         Object obj = composer2.rememberedValue();
         byte sizeDp3 = 0;
         Object item2;
         if (!matched && obj != Composer.Companion.getEmpty()) {
            item2 = obj;
         } else {
            Modifier modifier3 = modifier2;
            item2 = ((kotlin.jvm.functions.Function1) contentDrawScope -> SettingPanelRenderer.drawCardSideBorders(flag, flag2, color, (androidx.compose.ui.graphics.drawscope.ContentDrawScope) contentDrawScope));
            modifier2 = modifier3;
            Function1 callback = (Function1)item2;
            composer2.updateRememberedValue(callback);
            item2 = callback;
         }

         Modifier modifier4 = DrawModifierKt.drawWithContent(modifier2, (Function1)item2);
         sizeDp3 = 0;
         Vertical top = Arrangement.INSTANCE.getTop();
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier4);
         if (flag3) {
            composer2.startReplaceGroup(-1082915280);
            Modifier modifier6 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp4 = 1;
            Modifier modifier7 = ComposeLayout.height(modifier6, ComposeUnits.dp((float)sizeDp4));
            sizeDp4 = 20;
            BoxKt.Box(
               ComposeGraphics.backgroundDefault(ComposeLayout.paddingHVDefault(modifier7, ComposeUnits.dp((float)sizeDp4), 0.0F, 2), ThemeColors.INSTANCE.divider(composer2, 6), null, 2),
               composer2,
               0
            );
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(-1082675030);
            composer2.endReplaceGroup();
         }

         block.invoke(composer2, 14 & index >> 15);
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured2 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.recomposeSettingCardContainer(flag, flag2, flag3, flag4, captured2, block, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderToggleWidget(SettingUiState settingUiState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         RouteEditorToggleRow.renderPanel((BooleanSettingState)settingUiState, null, composer, BooleanSettingState.COMPOSE_STABILITY, 2);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderNumberWidget(SettingUiState settingUiState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         NumberInputWidget.renderSection((DurationSettingDescriptor)settingUiState, null, composer, DurationSettingDescriptor.STABILITY_FLAGS, 2);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final ConflictInfo findKeybindConflict(SettingUiState settingUiState, Keybind keybind) {
      ConflictInfo conflictInfo = CommandBindsManager.INSTANCE.resolveTarget((KeybindSetting)((KeybindSettingState)settingUiState).getSetting(), keybind);
      ConflictInfo conflictInfo2;
      if (conflictInfo != null) {
         conflictInfo2 = conflictInfo.getSeverity() == HotmValidationSeverity.BLOCKED ? conflictInfo : null;
      } else {
         conflictInfo2 = null;
      }

      return conflictInfo2;
   }

   static {
      byte byteVal = 12;
      ROW_CORNER_RADIUS = ComposeUnits.dp((float)byteVal);
   }

   public static final Integer mergeDuplicateKeyCount(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   public static final Unit renderRouteSelectorWidget(SettingUiState settingUiState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         RouteSelectorWidget.renderSection((RouteSettingDescriptor)settingUiState, null, composer, 0, 2);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final void renderSettingWidget(SettingUiState settingUiState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(1654221073);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(settingUiState) : composer2.changedInstance(settingUiState)) ? 4 : 2);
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

         switch ((Object) (settingUiState)) {
            case zip.nebula.client.ui.widget.surface.BannerSettingState _ -> {
      composer2.startReplaceGroup(445394780);
      BannerSettingState bannerSettingState = (BannerSettingState)settingUiState;
      byte sizeDp = 16;
      float dpSize = ComposeUnits.dp((float)sizeDp);
      sizeDp = 12;
      NoticeBannerWidget.renderSectionAlt(
                  bannerSettingState,
                  ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float)sizeDp)),
                  composer2,
                  BannerSettingState.STABILITY_FLAGS | 14 & index,
                  0
               );
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.compose.runtime.BooleanSettingState _ -> {
      composer2.startReplaceGroup(445706857);
      SettingRowContainer.renderSection(
                  ((BooleanSettingState)settingUiState).getSetting().getName(),
                  ((BooleanSettingState)settingUiState).getSetting().getDescription(),
                  modifier,
                  settingUiState,
                  ComposableLambdaKt.rememberComposableLambda(869037564, true, ((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.renderToggleWidget(settingUiState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  24576 | 896 & index << 3 | BooleanSettingState.COMPOSE_STABILITY << 9 | 7168 & index << 9,
                  0
               );
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.widget.core.DurationSettingDescriptor _ -> {
      composer2.startReplaceGroup(446066922);
      SettingRowContainer.renderSection(
                  ((DurationSettingDescriptor)settingUiState).getSetting().getName(),
                  ((DurationSettingDescriptor)settingUiState).getSetting().getDescription(),
                  modifier,
                  settingUiState,
                  ComposableLambdaKt.rememberComposableLambda(903861501, true, ((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.renderNumberWidget(settingUiState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  24576 | 896 & index << 3 | DurationSettingDescriptor.STABILITY_FLAGS << 9 | 7168 & index << 9,
                  0
               );
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.widget.core.NumberRangeSettingDescriptor _ -> {
      composer2.startReplaceGroup(446426026);
      SettingRowContainer.renderSection(
                  ((NumberRangeSettingDescriptor)settingUiState).getSetting().getName(),
                  ((NumberRangeSettingDescriptor)settingUiState).getSetting().getDescription(),
                  modifier,
                  settingUiState,
                  ComposableLambdaKt.rememberComposableLambda(938685438, true, ((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.renderMinMaxWidget(settingUiState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  24576 | 896 & index << 3 | NumberRangeSettingDescriptor.STABILITY_FLAGS << 9 | 7168 & index << 9,
                  0
               );
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.widget.core.StringSettingState _ -> {
      composer2.startReplaceGroup(446783084);
      SettingRowContainer.renderSection(
                  ((StringSettingState)settingUiState).getSetting().getName(),
                  ((StringSettingState)settingUiState).getSetting().getDescription(),
                  modifier,
                  settingUiState,
                  ComposableLambdaKt.rememberComposableLambda(973509375, true, ((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.renderTextInputWidget(settingUiState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  24576 | 896 & index << 3 | StringSettingState.COMPOSE_STABILITY << 9 | 7168 & index << 9,
                  0
               );
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.widget.core.RouteSettingDescriptor _ -> {
      composer2.startReplaceGroup(447139243);
      SettingRowContainer.renderSection(
                  ((RouteSettingDescriptor)settingUiState).getSetting().getName(),
                  ((RouteSettingDescriptor)settingUiState).getSetting().getDescription(),
                  modifier,
                  settingUiState,
                  ComposableLambdaKt.rememberComposableLambda(1008333312, true, ((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.renderRouteSelectorWidget(settingUiState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  24576 | 896 & index << 3 | 7168 & index << 9,
                  0
               );
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.widget.core.StringListSettingState _ -> {
      composer2.startReplaceGroup(447489450);
      RouteEditorItemPicker.renderPanelAlt((StringListSettingState)settingUiState, modifier, composer2, StringListSettingState.STABILITY_FLAGS | 14 & index | 112 & index, 0);
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.compose.runtime.HotmPlanSettingState _ -> {
      composer2.startReplaceGroup(447664321);
      SettingRowContainer.renderSection(
                  ((HotmPlanSettingState)settingUiState).getSetting().getName(),
                  ((HotmPlanSettingState)settingUiState).getSetting().getDescription(),
                  modifier,
                  null,
                  ComposableLambdaKt.rememberComposableLambda(1077981186, true, ((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.renderTokenPathWidget(settingUiState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  24576 | 896 & index << 3,
                  8
               );
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.widget.core.ForgeSetupSettingState _ -> {
      composer2.startReplaceGroup(568639838);
      ItemPickerDialogWidget.renderSection((ForgeSetupSettingState)settingUiState, modifier, composer2, ForgeSetupSettingState.STABILITY_FLAGS | 14 & index | 112 & index, 0);
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.compose.runtime.SelectorSettingState _ -> {
      composer2.startReplaceGroup(448055944);
      SettingRowContainer.renderSection(
                  ((SelectorSettingState)settingUiState).getSetting().getName(),
                  ((SelectorSettingState)settingUiState).getSetting().getDescription(),
                  modifier,
                  settingUiState,
                  ComposableLambdaKt.rememberComposableLambda(1147629060, true, ((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.renderSelectorWidget(settingUiState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  24576 | 896 & index << 3 | SelectorSettingState.COMPOSE_STABILITY << 9 | 7168 & index << 9,
                  0
               );
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.compose.runtime.MultiSelectSettingState _ -> {
      composer2.startReplaceGroup(448418241);
      MultiSelectDropdownWidget.renderSection((MultiSelectSettingState)settingUiState, modifier, composer2, MultiSelectSettingState.COMPOSE_STABILITY | 14 & index | 112 & index, 0);
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.config.setting.PriorityListSettingState _ -> {
      composer2.startReplaceGroup(448597638);
      PriorityListSettingWidget.renderPrioritySetting((PriorityListSettingState)settingUiState, modifier, composer2, PriorityListSettingState.COMPOSE_STABILITY | 14 & index | 112 & index, 0);
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.widget.core.GridSettingDescriptor _ -> {
      composer2.startReplaceGroup(448771393);
      SettingRowContainer.renderSection(
                  ((GridSettingDescriptor)settingUiState).getSetting().getName(),
                  ((GridSettingDescriptor)settingUiState).getSetting().getDescription(),
                  modifier,
                  null,
                  ComposableLambdaKt.rememberComposableLambda(-542553404, true, ((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.renderGridScaleWidget(settingUiState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  24576 | 896 & index << 3,
                  8
               );
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.widget.core.SlotListSettingState _ -> {
      composer2.startReplaceGroup(568674426);
      SliderSettingWidget.renderSection((SlotListSettingState)settingUiState, modifier, composer2, SlotListSettingState.STABILITY_FLAGS | 14 & index | 112 & index, 0);
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.widget.input.KeybindSettingState _ -> {
      composer2.startReplaceGroup(449160350);
      androidx.compose.runtime.State state = ((KeybindSettingState)settingUiState).observeAsState(composer2, KeybindSettingState.COMPOSE_STABILITY | 14 & index);
      Keybind keybind = readKeybindState(state);
      boolean changed = composer2.changed(keybind);
      Object obj = composer2.rememberedValue();
      Object item2;
      if (!changed && obj != Composer.Companion.getEmpty()) {
                  item2 = obj;
               } else {
                  ConflictInfo conflictInfo = CommandBindsManager.INSTANCE.resolveTarget((KeybindSetting)((KeybindSettingState)settingUiState).getSetting());
                  composer2.updateRememberedValue(conflictInfo);
                  item2 = conflictInfo;
               }
      ConflictInfo conflictInfo2 = (ConflictInfo)item2;
      changed = false;
      obj = composer2.rememberedValue();
      if (obj == Composer.Companion.getEmpty()) {
                  MutableState state2 = ComposeStateUtils.mutableStateOf(null);
                  composer2.updateRememberedValue(state2);
                  item2 = state2;
               } else {
                  item2 = obj;
               }
      MutableState state3 = (MutableState)item2;
      item2 = readKeybindState(state);
      changed = false;
      obj = composer2.rememberedValue();
      Object item3;
      if (obj == Composer.Companion.getEmpty()) {
                  Keybind keybind2 = (Keybind)item2;
                  item3 = new SettingPanelRenderer.ConflictClearEffect(state3, null);
                  item2 = keybind2;
                  Function2 block = (Function2)item3;
                  composer2.updateRememberedValue(block);
                  item3 = block;
               } else {
                  item3 = obj;
               }
      EffectsKt.LaunchedEffect(item2, (Function2)item3, composer2, Keybind.STABILITY_FLAGS);
      item2 = conflictInfo2;
      if (conflictInfo2 == null) {
                  item2 = getKeybindConflict(state3);
               }
      ConflictInfo conflictInfo3 = (ConflictInfo)item2;
      Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
      byte sizeDp2 = 0;
      Vertical top = Arrangement.INSTANCE.getTop();
      obj = Alignment.Companion.getStart();
      MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, (Horizontal)obj, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
      ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
      ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
      SettingRowContainer.renderSection(
                  ((KeybindSettingState)settingUiState).getSetting().getName(),
                  ((KeybindSettingState)settingUiState).getSetting().getDescription(),
                  null,
                  null,
                  ComposableLambdaKt.rememberComposableLambda(1178482236, true, ((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.renderKeybindWidget(settingUiState, conflictInfo3, state3, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  24576,
                  12
               );
      if (conflictInfo3 != null) {
                  composer2.startReplaceGroup(344601386);
                  KeybindConflictBanner.renderConflictBanner(conflictInfo3, 0.0F, composer2, ConflictInfo.COMPOSE_STABILITY, 2);
                  composer2.endReplaceGroup();
               } else {
                  composer2.startReplaceGroup(344678266);
                  composer2.endReplaceGroup();
               }
      composer2.endNode();
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.widget.input.ColorSettingDescriptor _ -> {
      composer2.startReplaceGroup(450667787);
      SettingRowContainer.renderSection(
                  ((ColorSettingDescriptor)settingUiState).getSetting().getName(),
                  ((ColorSettingDescriptor)settingUiState).getSetting().getDescription(),
                  modifier,
                  settingUiState,
                  ComposableLambdaKt.rememberComposableLambda(-438081593, true, ((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.renderColorPickerWidget(settingUiState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  24576 | 896 & index << 3 | ColorSettingDescriptor.STABILITY_FLAGS << 9 | 7168 & index << 9,
                  0
               );
      composer2.endReplaceGroup();
            }
            case zip.nebula.client.ui.compose.runtime.InfoSettingState _ -> {
      composer2.startReplaceGroup(451024597);
      SettingRowContainer.renderSection(
                  ((InfoSettingState)settingUiState).getSetting().getName(),
                  ((InfoSettingState)settingUiState).getSetting().getDescription(),
                  modifier,
                  null,
                  ComposableLambdaKt.rememberComposableLambda(-403257656, true, ((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.renderInfoBannerWidget(settingUiState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  24576 | 896 & index << 3,
                  8
               );
      composer2.endReplaceGroup();
            }
            case null, default -> {
      composer2.startReplaceGroup(568560792);
      composer2.endReplaceGroup();
      throw new NoWhenBranchMatchedException();
            }
         }
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured3 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SettingPanelRenderer.recomposeSettingWidget(settingUiState, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit drawCardSideBorders(boolean flag, boolean flag2, long longVal, ContentDrawScope contentDrawScope) {
      contentDrawScope.drawContent();
      byte sizeDp = 1;
      float amount = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(contentDrawScope, ComposeUnits.dp((float)sizeDp));
      float amount2 = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(contentDrawScope, ROW_CORNER_RADIUS);
      float amount3 = flag ? 0.0F : (float)-2 * amount2;
      float amount4;
      if (flag2) {
         long val = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
         int idx = (int)(val & 4294967295L);
         amount4 = Float.intBitsToFloat(idx);
      } else {
         long val2 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
         int index = (int)(val2 & 4294967295L);
         amount4 = Float.intBitsToFloat(index) + (float)2 * amount2;
      }

      float amount5 = amount4;
      DrawScope drawScope = contentDrawScope;
      float amount6 = amount / (float)2;
      float amount7 = amount3 + amount / (float)2;
      long val3 = (long)Float.floatToRawIntBits(amount6);
      long val4 = (long)Float.floatToRawIntBits(amount7);
      long val5 = ComposeUnits.offset(val3 << 32 | val4 & 4294967295L);
      long val6 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
      int index2 = (int)(val6 >> 32);
      amount6 = Float.intBitsToFloat(index2) - amount;
      amount7 = amount5 - amount3 - amount;
      val3 = (long)Float.floatToRawIntBits(amount6);
      val4 = (long)Float.floatToRawIntBits(amount7);
      long val7 = ComposeUnits.sizeRaw(val3 << 32 | val4 & 4294967295L);
      amount6 = amount2 - amount / (float)2;
      val3 = (long)Float.floatToRawIntBits(amount6);
      val4 = (long)Float.floatToRawIntBits(amount6);
      ComposeGraphics.drawRoundRect(drawScope, longVal, val5, val7, ComposeUnits.cornerRadius(val3 << 32 | val4 & 4294967295L), KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", amount, 0.0F, 0, 0, null, 30, null), 0.0F, null, 0, 224);
      return Unit.INSTANCE;
   }

   public static final Unit renderGridScaleWidget(SettingUiState settingUiState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         GridSelectorWidget.renderSection((GridSettingDescriptor)settingUiState, null, composer, GridSettingDescriptor.STABILITY_FLAGS, 2);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderInfoBannerWidget(SettingUiState settingUiState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         NoticeBannerWidget.renderSection((InfoSettingState)settingUiState, null, composer, InfoSettingState.COMPOSE_STABILITY, 2);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderColorPickerWidget(SettingUiState settingUiState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         ColorPickerWidget.renderSection((ColorSettingDescriptor)settingUiState, null, composer, ColorSettingDescriptor.STABILITY_FLAGS, 2);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final void accessRenderSettingCardContainer(
      boolean flag, boolean flag2, boolean flag3, boolean flag4, Modifier modifier, Function2 block, Composer composer, int idx, int defaultFlags
   ) {
      renderSettingCardContainer(flag, flag2, flag3, flag4, modifier, block, composer, idx, defaultFlags);
   }

   public static final Unit renderTokenPathWidget(SettingUiState settingUiState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         HotmTreePlannerView.renderSection((HotmPlanSettingState)settingUiState, null, composer, HotmPlanSettingState.COMPOSE_STABILITY, 2);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderTextInputWidget(SettingUiState settingUiState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         RouteEditorFieldWidgets.renderPanel((StringSettingState)settingUiState, null, composer, StringSettingState.COMPOSE_STABILITY, 2);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit recomposeSettingCardContainer(
      boolean flag, boolean flag2, boolean flag3, boolean flag4, Modifier modifier, Function2 block, int idx, int index, Composer composer, int changed
   ) {
      renderSettingCardContainer(flag, flag2, flag3, flag4, modifier, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final class ConflictClearEffect extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final MutableState conflictState;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               SettingPanelRenderer.accessSetKeybindConflict(this.conflictState, null);
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchConflictClear((CoroutineScope)obj, (Continuation)obj2);
      }

      public ConflictClearEffect(MutableState conflictState2, Continuation continuation) {
         super(2, continuation);
         this.conflictState = conflictState2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new SettingPanelRenderer.ConflictClearEffect(this.conflictState, continuation);
      }

      public final Object launchConflictClear(CoroutineScope scope, Continuation continuation) {
         return ((SettingPanelRenderer.ConflictClearEffect)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }
   }


   public static final class SettingContentTypeLambda implements Function1 {
      public final List items;

      public final Object getContentTypeAt(int idx) {
         SettingUiState settingUiState = (SettingUiState)this.items.get(idx);
         return Reflection.getOrCreateKotlinClass(settingUiState.getClass());
      }

      @Override
      public Object invoke(Object obj) {
         return this.getContentTypeAt(((Number)obj).intValue());
      }

      public SettingContentTypeLambda(List items2) {
         this.items = items2;
      }
   }

   public static final class SettingItemKeyLambda implements Function1 {
      public final Function2 keyFactory;
      public final List items;

      @Override
      public Object invoke(Object obj) {
         return this.getKeyAt(((Number)obj).intValue());
      }

      public SettingItemKeyLambda(Function2 keyFactory2, List items2) {
         this.keyFactory = keyFactory2;
         this.items = items2;
      }

      public final Object getKeyAt(int idx) {
         return this.keyFactory.invoke(idx, this.items.get(idx));
      }
   }

   public static final class SettingItemSlotLambda implements Function2 {
      public final SettingUiState item;

      public final void renderSlot(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            SettingPanelRenderer.renderSettingWidget(this.item, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), composer, 48, 0);
         } else {
            composer.skipToGroupEnd();
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         this.renderSlot((Composer)obj, ((Number)obj2).intValue());
         return Unit.INSTANCE;
      }

      public SettingItemSlotLambda(SettingUiState item2) {
         this.item = item2;
      }
   }

   public static final class SettingItemsIndexedLambda implements Function4 {
      public final List items;
      public final List visibleItems;
      public final Setting highlightedSetting;
      public final float horizontalPadding;

      @Override
      public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
         this.renderIndexedSettingItem((LazyItemScope)obj, ((Number)obj2).intValue(), (Composer)obj3, ((Number)obj4).intValue());
         return Unit.INSTANCE;
      }

      public SettingItemsIndexedLambda(List items2, List visibleItems2, Setting highlightedSetting2, float horizontalPadding2) {
         this.items = items2;
         this.visibleItems = visibleItems2;
         this.highlightedSetting = highlightedSetting2;
         this.horizontalPadding = horizontalPadding2;
      }

      public final void renderIndexedSettingItem(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
         int index = changed;
         if ((changed & 6) == 0) {
            index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
         }

         if ((changed & 48) == 0) {
            index |= composer.changed(idx) ? 32 : 16;
         }

         if (composer.shouldExecute((index & 147) != 146, index & 1)) {
            if (ComposerKt.isTraceInProgress()) {
               ComposerKt.traceEventStart(2039820996, index, -1, "androidx.compose.foundation.lazy.itemsIndexed.<anonymous> (LazyDsl.kt:215)");
            }

            Object obj = this.items.get(idx);
            SettingUiState settingUiState = (SettingUiState)obj;
            composer.startReplaceGroup(-537118079);
            SettingUiState orNull = (SettingUiState)CollectionsKt.getOrNull(this.visibleItems, idx - 1);
            boolean flag = idx == CollectionsKt.getLastIndex(this.visibleItems);
            boolean matched = idx == 0;
            boolean matched2 = orNull != null && !(settingUiState instanceof BannerSettingState) && !(orNull instanceof BannerSettingState);
            boolean matched3 = settingUiState.getSetting() == this.highlightedSetting;
            Modifier modifier = ComposeUiReflectBridge.LazyItemScope_animateItem$default(lazyItemScope, Modifier.Companion, null, null, null, 7, null);
            float amount;
            if (flag) {
               amount = this.horizontalPadding;
            } else {
               byte sizeDp = 0;
               amount = ComposeUnits.dp((float)sizeDp);
            }

            SettingPanelRenderer.accessRenderSettingCardContainer(
               matched,
               flag,
               matched2,
               matched3,
               ComposeLayout.paddingLTRB(modifier, 0.0F, 0.0F, 0.0F, amount, 7),
               ComposableLambdaKt.rememberComposableLambda(56360697, true, new SettingPanelRenderer.SettingItemSlotLambda(settingUiState), composer, 54),
               composer,
               196608,
               0
            );
            composer.endReplaceGroup();
            if (ComposerKt.isTraceInProgress()) {
               ComposerKt.traceEventEnd();
            }
         } else {
            composer.skipToGroupEnd();
         }
      }
   }

   public final static class SettingItemKey {
      public final String group;
      public final String name;
      public final int occurrence;

      public SettingItemKey(String group2, String name2, int occurrence2) {
         this.group = group2;
         this.name = name2;
         this.occurrence = occurrence2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SettingPanelRenderer.SettingItemKey)) {
            return false;
         } else {
            SettingPanelRenderer.SettingItemKey settingItemKey = (SettingPanelRenderer.SettingItemKey)other;
            if (!Objects.equals(this.group, settingItemKey.group)) {
               return false;
            } else {
               return (Objects.equals(this.name, settingItemKey.name)) && (this.occurrence == settingItemKey.occurrence);
            }
         }
      }

      @Override
      public String toString() {
         int occurrence2 = this.occurrence;
         String name2 = this.name;
         String group2 = this.group;
         return "SettingItemKey(group=" + group2 + ", name=" + name2 + ", occurrence=" + occurrence2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.group.hashCode();
         idx = idx * 31 + this.name.hashCode();
         return idx * 31 + Integer.hashCode(this.occurrence);
      }
   }
}
