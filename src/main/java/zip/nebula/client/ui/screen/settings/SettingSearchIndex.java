package zip.nebula.client.ui.screen.settings;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.SpringSpec;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.gestures.ScrollExtensionsKt;
import androidx.compose.foundation.gestures.ScrollableState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListItemInfo;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Brush.Companion;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowCollector;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.ui.compose.runtime.SuspendEditGuard;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.SettingChangeTracker;
import zip.nebula.client.ui.widget.surface.SettingPanelRenderer;
import zip.nebula.client.ui.widget.surface.SettingSectionModel;
import zip.nebula.client.ui.widget.core.SettingWidgetFactory;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

public final class SettingSearchIndex {
      public static final SettingSearchIndex.CompanionAlt COMPANION = new SettingSearchIndex.CompanionAlt(null);
      public final List groups;
      public final List groupNames;
      public final Map groupStartIndices;
      public final List groupByFlatIndex;

      public final List getGroups() {
         return this.groups;
      }

      public SettingSearchIndex(List groups2) {
         this.groups = groups2;
         Iterable groups3 = this.groups;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(groups3, 10));

         for (Object item : groups3) {
            FilteredModuleSettingsSection filteredModuleSettingsSection = (FilteredModuleSettingsSection)item;
            list.add(filteredModuleSettingsSection.getTitle());
         }

         this.groupNames = (List)list;
         HashMap map = new HashMap();
         ArrayList list2 = new ArrayList();
         Iterable groups4 = this.groups;

         for (Object item2 : groups4) {
            FilteredModuleSettingsSection filteredModuleSettingsSection2 = (FilteredModuleSettingsSection)item2;
            map.put(filteredModuleSettingsSection2.getTitle(), list2.size());
            int idx = filteredModuleSettingsSection2.getEntries().size() + 1;

            for (int i = 0; i < idx; i++) {
               list2.add(filteredModuleSettingsSection2.getTitle());
            }
         }

         this.groupStartIndices = map;
         this.groupByFlatIndex = list2;
      }

      public final Integer findSettingFlatIndex(Setting setting) {
         int idx = 0;
         Iterable groups2 = this.groups;

         for (Object item : groups2) {
            FilteredModuleSettingsSection filteredModuleSettingsSection = (FilteredModuleSettingsSection)item;
            List entries = filteredModuleSettingsSection.getEntries();
            int index = 0;

            int index2;
            label32: {
               for (Object item2 : entries) {
                  SettingUiState settingUiState = (SettingUiState)item2;
                  if (settingUiState.getSetting() == setting) {
                     index2 = index;
                     break label32;
                  }

                  index++;
               }

               index2 = -1;
            }

            int index3 = index2;
            if (index3 >= 0) {
               return idx + 1 + index3;
            }

            idx += filteredModuleSettingsSection.getEntries().size() + 1;
         }

         return null;
      }

      public final List getGroupByFlatIndex() {
         return this.groupByFlatIndex;
      }

      public final List getGroupNames() {
         return this.groupNames;
      }

      public final Map getGroupStartIndices() {
         return this.groupStartIndices;
      }

      public static final class CompanionAlt {
         public final SettingSearchIndex buildFromQuery(List list, String str) {
            Iterable iterable = list;
            Collection list2 = new ArrayList();

            for (Object item : iterable) {
               SettingSectionModel settingSectionModel = (SettingSectionModel)item;
               FilteredModuleSettingsSection filteredModuleSettingsSection;
               if (settingSectionModel.getSettingCategory().isStateFallback()) {
                  filteredModuleSettingsSection = null;
               } else {
                  List items = settingSectionModel.getItems();
                  List list3;
                  if (str.length() == 0) {
                     list3 = items;
                  } else {
                     Iterable iterable2 = items;
                     Collection list4 = new ArrayList();

                     for (Object item2 : iterable2) {
                        SettingUiState settingUiState = (SettingUiState)item2;
                        if (ModuleSettingsListUi.isSetting(settingUiState.getSetting(), str)) {
                           list4.add(item2);
                        }
                     }

                     list3 = (List)list4;
                  }

                  List list5 = list3;
                  filteredModuleSettingsSection = list5.isEmpty() ? null : new FilteredModuleSettingsSection(settingSectionModel.getText(), list5);
               }

               if (filteredModuleSettingsSection != null) {
                  FilteredModuleSettingsSection filteredModuleSettingsSection2 = filteredModuleSettingsSection;
                  list2.add(filteredModuleSettingsSection2);
               }
            }

            List list6 = (List)list2;
            return new SettingSearchIndex(list6);
         }

         public CompanionAlt(DefaultConstructorMarker defaultMarker) {
            this();
         }

         public CompanionAlt() {
         }
      }
   }
