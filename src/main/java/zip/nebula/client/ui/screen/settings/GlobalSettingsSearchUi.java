package zip.nebula.client.ui.screen.settings;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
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
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.DelayKt;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.surface.BannerSettingState;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.SettingChangeTracker;
import zip.nebula.client.ui.widget.surface.SettingPanelRenderer;
import zip.nebula.client.ui.widget.surface.SettingSectionModel;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class GlobalSettingsSearchUi {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderSection(String str, ModuleBase moduleBase, Function1 callback, Function2 block, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(-1090207016);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= ((idx & 64) == 0 ? composer2.changed(moduleBase) : composer2.changedInstance(moduleBase)) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(callback) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= composer2.changedInstance(block) ? 2048 : 1024;
      }

      if ((defaultFlags & 16) != 0) {
         index |= 24576;
      } else if ((idx & 24576) == 0) {
         index |= composer2.changed(modifier) ? 16384 : 8192;
      }

      if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
         if ((defaultFlags & 16) != 0) {
            modifier = Modifier.Companion;
         }

         String text2 = StringsKt.trim(str).toString();
         boolean flag = false;
         Object obj = composer2.rememberedValue();
         Object item5;
         if (obj != Composer.Companion.getEmpty()) {
            item5 = obj;
         } else {
            Iterable registered_modules = ModuleRegistry.INSTANCE.getREGISTERED_MODULES();
            Collection list = new ArrayList();

            for (Object item : registered_modules) {
               ModuleBase moduleBase2 = (ModuleBase)item;
               if (moduleBase2.isAccessible()) {
                  list.add(item);
               }
            }

            List list2 = (List)list;
            composer2.updateRememberedValue(list2);
            item5 = list2;
         }

         List list3 = (List)item5;
         flag = composer2.changed(text2) | composer2.changed(list3);
         Object cachedValue = composer2.rememberedValue();
         boolean matched = false;
         if (!flag && cachedValue != Composer.Companion.getEmpty()) {
            item5 = cachedValue;
         } else {
            Iterable iterable = list3;
            Collection list4 = new ArrayList();

            for (Object item2 : iterable) {
               ModuleBase moduleBase3 = (ModuleBase)item2;
               if (StringsKt.contains(moduleBase3.getModuleName(), text2, true) || StringsKt.contains(moduleBase3.getDescription(), text2, true)) {
                  list4.add(item2);
               }
            }

            List list5 = (List)list4;
            composer2.updateRememberedValue(list5);
            item5 = list5;
         }

         List list6 = (List)item5;
         Object cachedValue2 = composer2.rememberedValue();
         boolean matched2 = false;
         if (cachedValue2 == Composer.Companion.getEmpty()) {
            MutableState state = ComposeStateUtils.mutableStateOf(text2);
            composer2.updateRememberedValue(state);
            item5 = state;
         } else {
            item5 = cachedValue2;
         }

         MutableState state2 = (MutableState)item5;
         item5 = text2;
         boolean changed = composer2.changed(text2);
         Object cachedValue3 = composer2.rememberedValue();
         matched2 = false;
         Object item6;
         if (!changed && cachedValue3 != Composer.Companion.getEmpty()) {
            item6 = cachedValue3;
         } else {
            item6 = new GlobalSettingsSearchUi.AsyncTask(text2, state2, null);
            item5 = text2;
            Function2 block2 = (Function2)item6;
            composer2.updateRememberedValue(block2);
            item6 = block2;
         }

         EffectsKt.LaunchedEffect(item5, (Function2)item6, composer2, 0);
         obj = resolveText(state2);
         matched = composer2.changed(obj) | composer2.changed(list3);
         matched2 = false;
         Object cachedValue4 = composer2.rememberedValue();
         byte sizeDp = 0;
         if (!matched && cachedValue4 != Composer.Companion.getEmpty()) {
            item5 = cachedValue4;
         } else {
            Iterable iterable2 = list3;
            Collection list7 = new ArrayList();

            for (Object item3 : iterable2) {
               ModuleBase moduleBase4 = (ModuleBase)item3;
               Iterable categories = moduleBase4.getConfigManager().getCategories();
               boolean matched3;
               if (categories instanceof Collection && ((Collection)categories).isEmpty()) {
                  matched3 = false;
               } else {
                  Iterator it = categories.iterator();

                  matched3 = false;
                  while (it.hasNext()) {

                     Object item7 = it.next();
                     SettingCategory settingCategory = (SettingCategory)item7;
                     boolean matched4 = matchesSettingCategory(settingCategory, resolveText(state2));
                     Iterable settings = settingCategory.getSettings();
                     boolean matched5;
                     if (settings instanceof Collection && ((Collection)settings).isEmpty()) {
                        matched5 = false;
                     } else {
                        label299: {
                           for (Object item4 : settings) {
                              Setting setting = (Setting)item4;
                              if (isSetting(setting, matched4 ? "" : resolveText(state2))) {
                                 matched5 = true;
                                 break label299;
                              }
                           }

                           matched5 = false;
                        }
                     }

                     if (matched5) {
                        matched3 = true;
                        break;
                     }
                  }
               }

               if (matched3) {
                  list7.add(item3);
               }
            }

            List list8 = (List)list7;
            composer2.updateRememberedValue(list8);
            item5 = list8;
         }

         List list9 = (List)item5;
         obj = rememberUiValue(list9, resolveText(state2), composer2, 0);
         Modifier modifier2 = ComposeLayout.fillMaxSize(modifier, 0.0F, 1);
         sizeDp = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         matched2 = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
         int index2 = 6 | 112 & sizeDp >> 6;
         BoxScope boxScope = BoxScopeInstance.INSTANCE;
         boolean matched6 = !list6.isEmpty() || !((Collection)obj).isEmpty();
         if (!matched6) {
            composer2.startReplaceGroup(1802057330);
            NebulaUiPrimitives.renderSectionAlt("search", "No results for \"" + text2 + "\"", "Try a module name, a setting, or a keyword.", null, null, composer2, 390, 24);
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(1802327960);
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            Modifier modifier4 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 24;
            boolean matched7 = false;
            PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_0680j_4(ComposeUnits.dp((float)sizeDp2));
            item5 = modifier4;
            item6 = lazyListState;
            PaddingValues paddingValues2 = paddingValues;
            boolean matched8 = false;
            Object item8 = null;
            Object item9 = null;
            Object item10 = null;
            boolean matched9 = false;
            Object item11 = null;
            Object item12 = null;
            matched7 = composer2.changedInstance(list6)
               | composer2.changedInstance(obj)
               | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(moduleBase))
               | (index & 896) == 256
               | (index & 7168) == 2048;
            Object cachedValue5 = composer2.rememberedValue();
            Object item13;
            if (!matched7 && cachedValue5 != Composer.Companion.getEmpty()) {
               item13 = cachedValue5;
            } else {
               Object item14 = null;
               Object item15 = null;
               boolean matched10 = false;
               Object item16 = null;
               Object item17 = null;
               Object item18 = null;
               boolean matched11 = false;
               final java.util.List captured1 = (List)obj;
               Function1 callback2 = lazyListScope -> GlobalSettingsSearchUi.resolveModulesHeader(list6, captured1, moduleBase, callback, block, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
               item5 = modifier4;
               item6 = lazyListState;
               paddingValues2 = paddingValues;
               matched8 = matched11;
               item8 = item18;
               item9 = item17;
               item10 = item16;
               matched9 = matched10;
               item11 = item15;
               item12 = item14;
               composer2.updateRememberedValue(callback2);
               item13 = callback2;
            }

            LazyDslKt.LazyColumn(
               (Modifier)item5,
               (LazyListState)item6,
               paddingValues2,
               matched8,
               (Vertical)item8,
               (Horizontal)item9,
               (FlingBehavior)item10,
               matched9,
               (OverscrollEffect)item11,
               (LazyLayoutCacheWindow)item12,
               (Function1)item13,
               composer2,
               390,
               0,
               1016
            );
            ThemedScrollbars.renderAutoVerticalLazyListScrollbar(boxScope, lazyListState, composer2, 14 & index2);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured2 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> GlobalSettingsSearchUi.renderContent(str, moduleBase, callback, block, captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   private static final List rememberUiValue(List list, String str, Composer composer, int idx) {
      Object obj = composer.rememberedValue();
      int index = 0;
      Object item6;
      if (obj == Composer.Companion.getEmpty()) {
         HashMap map = new HashMap();
         composer.updateRememberedValue(map);
         item6 = map;
      } else {
         item6 = obj;
      }

      HashMap map2 = (HashMap)item6;
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         ModuleBase moduleBase = (ModuleBase)item;
         Map map3 = map2;
         Object item7 = map3.get(moduleBase);
         if (item7 == null) {
            SettingChangeTracker settingChangeTracker = new SettingChangeTracker(moduleBase.getConfigManager());
            map3.put(moduleBase, settingChangeTracker);
            item6 = settingChangeTracker;
         } else {
            item6 = item7;
         }

         list2.add((SettingChangeTracker)item6);
      }

      List list3 = (List)list2;
      composer.startReplaceGroup(425056331);
      obj = list3;
      index = 0;

      for (Object item2 : ((Iterable)(obj))) {
         SettingChangeTracker settingChangeTracker2 = (SettingChangeTracker)item2;
         composer.startMovableGroup(508546304, settingChangeTracker2);
         int index2 = settingChangeTracker2.observeRevision(composer, SettingChangeTracker.STABILITY_FLAGS);
         composer.endMovableGroup();
         index += index2;
      }

      composer.endReplaceGroup();
      boolean matched = composer.changed(list3) | ((idx & 112 ^ 48) > 32 && composer.changed(str) || (idx & 48) == 32) | composer.changed(index);
      Object cachedValue = composer.rememberedValue();
      if (!matched && cachedValue != Composer.Companion.getEmpty()) {
         item6 = cachedValue;
      } else {
         Iterable iterable2 = CollectionsKt.zip(list, list3);
         Collection list4 = new ArrayList();

         for (Object item3 : iterable2) {
            Pair pair = (Pair)item3;
            ModuleBase moduleBase2 = (ModuleBase)pair.component1();
            SettingChangeTracker settingChangeTracker3 = (SettingChangeTracker)pair.component2();
            Iterable trackedSettings = settingChangeTracker3.getTrackedSettings();
            Collection list5 = new ArrayList();

            for (Object item4 : trackedSettings) {
               SettingSectionModel settingSectionModel = (SettingSectionModel)item4;
               if (!settingSectionModel.isState()) {
                  item6 = null;
               } else {
                  String text2 = matchesSettingCategory(settingSectionModel.getSettingCategory(), str) ? "" : str;
                  Iterable items = settingSectionModel.getItems();
                  Collection list6 = new ArrayList();

                  for (Object item5 : items) {
                     SettingUiState settingUiState = (SettingUiState)item5;
                     if (!(settingUiState instanceof BannerSettingState) && isSetting(settingUiState.getSetting(), text2)) {
                        list6.add(item5);
                     }
                  }

                  List list7 = (List)list6;
                  item6 = list7.isEmpty() ? null : new FilteredSettingGroup(settingSectionModel.getSettingCategory(), list7);
               }

               if (item6 != null) {
                  FilteredSettingGroup filteredSettingGroup = (FilteredSettingGroup)item6;
                  list5.add(filteredSettingGroup);
               }
            }

            List list8 = (List)list5;
            item6 = list8.isEmpty() ? null : new GlobalSettingsSearchUi.ModuleSearchGroup(moduleBase2, list8);
            if (item6 != null) {
               GlobalSettingsSearchUi.ModuleSearchGroup moduleSearchGroup = (GlobalSettingsSearchUi.ModuleSearchGroup)item6;
               list4.add(moduleSearchGroup);
            }
         }

         List list9 = (List)list4;
         composer.updateRememberedValue(list9);
         item6 = list9;
      }

      return (List)item6;
   }

   private static final void processLazyListScope(LazyListScope lazyListScope, GlobalSettingsSearchUi.ModuleSearchGroup moduleSearchGroup, boolean flag, Function0 action) {
      String moduleName = moduleSearchGroup.getModule().getModuleName();
      boolean matched = moduleSearchGroup.getSections().size() > 1;
      lazyListScope.item(
         "module/" + moduleName, "module-header", (((kotlin.jvm.functions.Function3) ComposableLambdaKt.composableLambdaInstance(-1396516466, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> GlobalSettingsSearchUi.renderContent(moduleSearchGroup, action, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())))))
      );
      Iterable sections = moduleSearchGroup.getSections();
      int idx = 0;

      for (Object item : sections) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         FilteredSettingGroup filteredSettingGroup = (FilteredSettingGroup)item;
         String str = moduleName + "/" + filteredSettingGroup.getGroup().getCategoryName();
         if (matched) {
            lazyListScope.item(
               "label/" + str, "category-label", (((kotlin.jvm.functions.Function3) ComposableLambdaKt.composableLambdaInstance(-137210421, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> GlobalSettingsSearchUi.renderContentAlt(filteredSettingGroup, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())))))
            );
         }

         boolean matched2 = index == CollectionsKt.getLastIndex(moduleSearchGroup.getSections());
         List entries = filteredSettingGroup.getEntries();
         float amount;
         if (!matched2) {
            byte sizeDp = 8;
            amount = ComposeUnits.dp((float)sizeDp);
         } else if (!flag) {
            byte sizeDp2 = 24;
            amount = ComposeUnits.dp((float)sizeDp2);
         } else {
            byte sizeDp3 = 0;
            amount = ComposeUnits.dp((float)sizeDp3);
         }

         SettingPanelRenderer.appendSettingItemsWithDefaults(lazyListScope, str, entries, amount, null, 8, null);
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderSection(ModuleBase moduleBase, Function0 action, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(1586806022);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(moduleBase) : composer2.changedInstance(moduleBase)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(action) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(modifier) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         if ((defaultFlags & 4) != 0) {
            modifier = Modifier.Companion;
         }

         Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());

         MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource)remembered;
         androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
         long val;
         if (isStateHolder(state)) {
            composer2.startReplaceGroup(207207705);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
            composer2.endReplaceGroup();
            val = color;
         } else {
            composer2.startReplaceGroup(207208689);
            composer2.endReplaceGroup();
            val = ComposeGraphics.colorTransparent();
         }

         androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
         long val2 = ModuleSettingsView.resolveTimestampForModuleBase(moduleBase, composer2, ModuleBase.STABILITY_FLAGS | 14 & index);
         long val3;
         if (isStateHolder(state)) {
            composer2.startReplaceGroup(207212428);
            composer2.endReplaceGroup();
            val3 = val2;
         } else {
            composer2.startReplaceGroup(207213203);
            long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            composer2.endReplaceGroup();
            val3 = color2;
         }

         androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, null, null, null, composer2, 0, 14);
         remembered = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip(
                     ComposeLayout.height(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), NebulaUiPrimitives.getFACTOR()),
                     NebulaUiPrimitives.getCORNER_SHAPE()
                  ), resolveTimestamp(state2), null, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
         byte sizeDp = 10;
         Modifier modifier2 = ComposeLayout.paddingHVDefault((Modifier)remembered, ComposeUnits.dp((float)sizeDp), 0.0F, 2);
         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp2 = 8;
         HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
         short mask = 432;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         Modifier Companion = Modifier.Companion;
         byte sizeDp3 = 15;
         ModuleSettingsView.renderSection(
            moduleBase,
            ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp3)),
            val2,
            composer2,
            48 | ModuleBase.STABILITY_FLAGS | 14 & index,
            0
         );
         String moduleName = moduleBase.getModuleName();
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
         long sp = TextUnitKt.getSp(14);
         int index2 = ComposeGraphics.textOverflowEllipsis();
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            moduleName, null, color3, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_medium_style, composer2, 24576, 24960, 110570
         );
         remembered = Modifier.Companion;
         sizeDp3 = 3;
         BoxKt.Box(
            ComposeGraphics.backgroundDefault(ClipKt.clip(
                  ComposeLayout.size((Modifier)remembered, ComposeUnits.dp((float)sizeDp3)),
                  RoundedCornerShapeKt.getCircleShape()
               ), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F), null, 2),
            composer2,
            0
         );
         String categoryName = moduleBase.getCategoryName();
         TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
         color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
         sp = TextUnitKt.getSp(12);
         index2 = ComposeGraphics.textOverflowEllipsis();
         Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            categoryName, modifier4, color3, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_style, composer2, 24576, 24960, 110568
         );
         renderSection(resolveTimestampPrimary(state3), null, composer2, 0, 2);
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured3 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> GlobalSettingsSearchUi.renderContentAlt(moduleBase, action, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderSection(long longVal, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(-82187004);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(longVal) ? 4 : 2);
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

         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp = 8;
         HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
         int index2 = 432 | 14 & index >> 3;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long sp = TextUnitKt.getSp(12);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            "Open", null, longVal, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24582 | 896 & index << 6, 0, 131050
         );
         Painter painter = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
         Modifier Companion = Modifier.Companion;
         byte sizeDp2 = 13;
         Modifier modifier3 = ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp2));
         ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier3, longVal, composer2, 432 | Painter.$stable | 7168 & index << 9, 0);
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured4 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> GlobalSettingsSearchUi.renderContent(longVal, captured4, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderSectionAlt(String str, int idx, Modifier modifier, Composer composer2, int changed, int defaultFlags) {
      composer2 = composer2.startRestartGroup(390898719);
      int index = changed;
      if ((changed & 6) == 0) {
         index = changed | (composer2.changed(str) ? 4 : 2);
      }

      if ((changed & 48) == 0) {
         index |= composer2.changed(idx) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((changed & 384) == 0) {
         index |= composer2.changed(modifier) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         if ((defaultFlags & 4) != 0) {
            modifier = Modifier.Companion;
         }

         Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         byte sizeDp = 12;
         HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
         short mask = 432;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
         byte sizeDp2 = 8;
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
         short mask2 = 432;
         Modifier Companion = Modifier.Companion;
         MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion);
         TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
         long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
         long sp = TextUnitKt.getSp(18);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, title_style, composer2, 24576 | 14 & index, 0, 131050
         );
         String text2 = String.valueOf(idx);
         TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
         long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
         long sp2 = TextUnitKt.getSp(13);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            text2, null, color2, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576, 0, 131050
         );
         composer2.endNode();
         Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         double value = 0.5;
         BoxKt.Box(
            ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier5, ComposeUnits.dp((float)value + 0.0F)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.divider(composer2, 6), 0.5F), null, 2),
            composer2,
            0
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured5 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> GlobalSettingsSearchUi.renderContentExtra(str, idx, captured5, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final boolean isSetting(Setting setting, String str) {
      if (setting instanceof BannerSetting) {
         return false;
      } else if (str.length() == 0) {
         return true;
      } else {
         if (!StringsKt.contains(setting.getName(), str, true)) {
            String description = setting.getDescription();
            if (!(description != null) || (!StringsKt.contains(description, str, true))) {
               return false;
            }
         }

         return true;
      }
   }

   private static final boolean matchesSettingCategory(SettingCategory settingCategory, String str) {
      return str.length() > 0 && StringsKt.contains(settingCategory.getCategoryName(), str, true);
   }

   private static final String resolveText(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (String)state2.getValue();
   }

   private static final void resetUiState(MutableState state, String str) {
      state.setValue(str);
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

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(List list, LazyItemScope lazyItemScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         int count = list.size();
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 16;
         renderSectionAlt(
            "Modules",
            count,
            ComposeLayout.paddingLTRB(Companion, 0.0F, 0.0F, 0.0F, ComposeUnits.dp((float)sizeDp), 7),
            composer,
            390,
            0
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(List list, List list2, ModuleBase moduleBase, Function1 callback, LazyItemScope lazyItemScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier Companion = Modifier.Companion;
         float amount;
         if (!list.isEmpty()) {
            byte sizeDp = 32;
            amount = ComposeUnits.dp((float)sizeDp);
         } else {
            byte sizeDp2 = 0;
            amount = ComposeUnits.dp((float)sizeDp2);
         }

         Modifier modifier = ComposeLayout.paddingLTRB(Companion, 0.0F, 0.0F, 0.0F, amount, 7);
         byte sizeDp3 = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         boolean flag = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         ModuleSettingsView.renderSectionAlt(list2, false, moduleBase, callback, 0.0F, composer, 48 | ModuleBase.STABILITY_FLAGS << 6, 16);
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderSettings(List list, LazyItemScope lazyItemScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Iterable iterable = list;
         String str = "Settings";
         int index = 0;

         for (Object item : iterable) {
            GlobalSettingsSearchUi.ModuleSearchGroup moduleSearchGroup = (GlobalSettingsSearchUi.ModuleSearchGroup)item;
            int totalMatches = moduleSearchGroup.getTotalMatches();
            index += totalMatches;
         }

         Modifier Companion = Modifier.Companion;
         byte sizeDp = 16;
         renderSectionAlt(
            str,
            index,
            ComposeLayout.paddingLTRB(Companion, 0.0F, 0.0F, 0.0F, ComposeUnits.dp((float)sizeDp), 7),
            composer,
            390,
            0
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit resolveComposableContent(Function2 block, GlobalSettingsSearchUi.ModuleSearchGroup moduleSearchGroup) {
      block.invoke(
         moduleSearchGroup.getModule(), ((SettingUiState)CollectionsKt.first(((FilteredSettingGroup)CollectionsKt.first(moduleSearchGroup.getSections())).getEntries())).getSetting()
      );
      return Unit.INSTANCE;
   }

   public static final Unit resolveModulesHeader(List list, List list2, ModuleBase moduleBase, Function1 callback, Function2 block, LazyListScope lazyListScope) {
      if (!list.isEmpty()) {
         lazyListScope.item("modules-header", "section-header", (((kotlin.jvm.functions.Function3) ComposableLambdaKt.composableLambdaInstance(-1451262048, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> GlobalSettingsSearchUi.renderContent(list, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))))));
         lazyListScope.item(
            "modules", "modules", (((kotlin.jvm.functions.Function3) ComposableLambdaKt.composableLambdaInstance(-2026041463, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> GlobalSettingsSearchUi.renderContent(list2, list, moduleBase, callback, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())))))
         );
      }

      if (!list2.isEmpty()) {
         lazyListScope.item("settings-header", "section-header", (((kotlin.jvm.functions.Function3) ComposableLambdaKt.composableLambdaInstance(-1624612471, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> GlobalSettingsSearchUi.renderSettings(list2, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))))));
         Iterable iterable = list2;
         int idx = 0;

         for (Object item : iterable) {
            int index = idx++;
            if (index < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            GlobalSettingsSearchUi.ModuleSearchGroup moduleSearchGroup = (GlobalSettingsSearchUi.ModuleSearchGroup)item;
            processLazyListScope(lazyListScope, moduleSearchGroup, index == CollectionsKt.getLastIndex(list2), ((kotlin.jvm.functions.Function0) () -> GlobalSettingsSearchUi.resolveComposableContent(block, moduleSearchGroup)));
         }
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderContent(
      String str, ModuleBase moduleBase, Function1 callback, Function2 block, Modifier modifier, int idx, int index, Composer composer, int changed
   ) {
      renderSection(str, moduleBase, callback, block, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(GlobalSettingsSearchUi.ModuleSearchGroup moduleSearchGroup, Function0 action, LazyItemScope lazyItemScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         ModuleBase module = moduleSearchGroup.getModule();
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 8;
         renderSection(
            module,
            action,
            ComposeLayout.paddingLTRB(Companion, 0.0F, 0.0F, 0.0F, ComposeUnits.dp((float)sizeDp), 7),
            composer,
            384 | ModuleBase.STABILITY_FLAGS,
            0
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContentAlt(FilteredSettingGroup filteredSettingGroup, LazyItemScope lazyItemScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         String categoryName = filteredSettingGroup.getGroup().getCategoryName();
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 10;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         sizeDp = 4;
         float dpSize2 = ComposeUnits.dp((float)sizeDp);
         sizeDp = 8;
         NebulaUiPrimitives.renderSection(
            categoryName,
            ComposeLayout.paddingLTRB(Companion, dpSize, dpSize2, 0.0F, ComposeUnits.dp((float)sizeDp), 4),
            composer,
            48,
            0
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderContentAlt(ModuleBase moduleBase, Function0 action, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderSection(moduleBase, action, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(long longVal, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderSection(longVal, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit renderContentExtra(String str, int idx, Modifier modifier, int index, int offset, Composer composer, int changed) {
      renderSectionAlt(str, idx, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
      return Unit.INSTANCE;
   }

   public static final String resolveTextPrimary(MutableState state) {
      return resolveText(state);
   }

   public static final void processUiState(MutableState state, String str) {
      resetUiState(state, str);
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final String text;
      public final MutableState uiState;

      public AsyncTask(String text2, MutableState uiState2, Continuation continuation) {
         super(2, continuation);
         this.text = text2;
         this.uiState = uiState2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               if (Objects.equals(this.text, GlobalSettingsSearchUi.resolveTextPrimary(this.uiState))) {
                  return Unit.INSTANCE;
               }

               Continuation continuation = this;
               this.label = 1;
               if (DelayKt.delay(150L, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         GlobalSettingsSearchUi.processUiState(this.uiState, this.text);
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new GlobalSettingsSearchUi.AsyncTask(this.text, this.uiState, continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((GlobalSettingsSearchUi.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public final static class ModuleSearchGroup {
      public final ModuleBase module;
      public final List sections;
      public final int totalMatches;

      public ModuleSearchGroup(ModuleBase module2, List sections2) {
         this.module = module2;
         this.sections = sections2;
         Iterable sections3 = this.sections;
         int idx = 0;

         for (Object item : sections3) {
            FilteredSettingGroup filteredSettingGroup = (FilteredSettingGroup)item;
            int count = filteredSettingGroup.getEntries().size();
            idx += count;
         }

         this.totalMatches = idx;
      }

      public final ModuleBase getModule() {
         return this.module;
      }

      public final List getSections() {
         return this.sections;
      }

      public final int getTotalMatches() {
         return this.totalMatches;
      }
   }

    public static final class FilteredSettingGroup {
       public final SettingCategory group;
       public final List entries;

       public FilteredSettingGroup(SettingCategory group2, List entries2) {
          this.group = group2;
          this.entries = entries2;
       }

       public final SettingCategory getGroup() {
          return this.group;
       }

       public final List getEntries() {
          return this.entries;
       }
    }
}
