package zip.nebula.client.ui.screen.settings;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.core.CubicBezierEasing;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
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
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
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
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.IntrinsicMeasureScope;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowCollector;
import kotlinx.coroutines.flow.FlowKt;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.compose.input.ScrollHostCompositionLocal;
import zip.nebula.client.ui.compose.runtime.SuspendEditGuard;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.surface.SettingHeaderTag;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ModuleSettingsView {

    public static final CubicBezierEasing EASING_CURVE = new CubicBezierEasing(0.2F, 0.0F, 0.0F, 1.0F);

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final void renderSection(String str, boolean flag, Modifier modifier, Function2 block, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-308860458);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(block) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                block = null;
            }
            long val;
            if (flag) {
                composer2.startReplaceGroup(-462148637);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-462147647);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12);
            if (flag) {
                composer2.startReplaceGroup(-462141304);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
                val = color3;
            } else {
                composer2.startReplaceGroup(-462139256);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.divider(composer2, 6), 0.5F);
                composer2.endReplaceGroup();
                val = color4;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12);
            Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 12;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long val2 = computeTimestamp(state);
            long sp = TextUnitKt.getSp(18);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, title_style, composer2, 24576 | 14 & index, 0, 131050);
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            double value = 0.5;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier4, ComposeUnits.dp((float) value + 0.0F)), computeTimestampSecondary(state2), null, 2), composer2, 0);
            if (block == null) {
                composer2.startReplaceGroup(-1108878721);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-728506942);
                block.invoke(composer2, 14 & index >> 9);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            final kotlin.jvm.functions.Function2 captured2 = block;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsView.composeContentExtra(str, flag, captured1, captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final ModuleBase resolveModuleBaseForUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (ModuleBase) state2.getValue();
    }

    public static final int transformCount(int idx, int index) {
        return -idx * index / 16;
    }

    private static final void renderSection(String str, Map map, LazyListState lazyListState, String str2, ModuleBase moduleBase, Function1 callback, Function2 block, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-264492547);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(map) : composer2.changedInstance(map)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(lazyListState) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(str2) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= ((idx & 32768) == 0 ? composer2.changed(moduleBase) : composer2.changedInstance(moduleBase)) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(block) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changed(modifier) ? 8388608 : 4194304;
        }
        if (composer2.shouldExecute((index & 4793491) != 4793490, index & 1)) {
            if ((defaultFlags & 128) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier modifier2 = ComposeLayout.fillMaxSize(modifier, 0.0F, 1);
            byte sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            int index2 = 6 | 112 & sizeDp >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            if (!StringsKt.isBlank(str)) {
                composer2.startReplaceGroup(-2024476610);
                GlobalSettingsSearchUi.renderSection(str, moduleBase, callback, block, null, composer2, 14 & index | ModuleBase.STABILITY_FLAGS << 3 | 112 & index >> 9 | 896 & index >> 9 | 7168 & index >> 9, 16);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-2024124791);
                Modifier modifier4 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                byte sizeDp2 = 24;
                byte sizeDp3 = 0;
                PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_0680j_4(ComposeUnits.dp((float) sizeDp2));
                sizeDp3 = 24;
                boolean matched = false;
                HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
                Modifier modifier5 = modifier4;
                LazyListState lazyListState2 = lazyListState;
                PaddingValues paddingValues2 = paddingValues;
                boolean matched2 = false;
                androidx.compose.foundation.layout.Arrangement.Vertical vertical = horizontalOrVertical;
                Object obj = null;
                Object item = null;
                boolean matched3 = false;
                Object item2 = null;
                Object item3 = null;
                matched = ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(map)) | (index & 7168) == 2048 | ((index & 57344) == 16384 || (index & 32768) != 0 && composer2.changedInstance(moduleBase)) | (index & 458752) == 131072;
                Object cachedValue = composer2.rememberedValue();
                Object item4;
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    item4 = cachedValue;
                } else {
                    Object item5 = null;
                    Object item6 = null;
                    boolean matched4 = false;
                    Object item7 = null;
                    Object item8 = null;
                    androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = vertical;
                    boolean matched5 = false;
                    Function1 callback2 = lazyListScope -> ModuleSettingsView.onLookupMap(map, str2, moduleBase, callback, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                    modifier5 = modifier4;
                    lazyListState2 = lazyListState;
                    paddingValues2 = paddingValues;
                    matched2 = matched5;
                    vertical = vertical2;
                    obj = item8;
                    item = item7;
                    matched3 = matched4;
                    item2 = item6;
                    item3 = item5;
                    composer2.updateRememberedValue(callback2);
                    item4 = callback2;
                }
                LazyDslKt.LazyColumn(modifier5, lazyListState2, paddingValues2, matched2, vertical, (androidx.compose.ui.Alignment.Horizontal) obj, (FlingBehavior) item, matched3, (OverscrollEffect) item2, (LazyLayoutCacheWindow) item3, (Function1) item4, composer2, 24966 | 112 & index >> 3, 0, 1000);
                ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer2, 14 & index2 | 112 & index >> 3, 62);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured3 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsView.composeContent(str, map, lazyListState, str2, moduleBase, callback, block, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void renderSection(ModuleBase moduleBase, boolean flag, boolean flag2, Function0 action, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1111748121);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(moduleBase) : composer2.changedInstance(moduleBase)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(modifier) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                flag = false;
            }
            if ((defaultFlags & 4) != 0) {
                flag2 = false;
            }
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            matched = !moduleBase.getConfigManager().getCategories().isEmpty();
            long val = resolveTimestampForModuleBase(moduleBase, composer2, ModuleBase.STABILITY_FLAGS | 14 & index);
            long val2;
            if (flag || flag2) {
                composer2.startReplaceGroup(1056929081);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(val, 0.6F);
            } else if (matchesSnakeMessage(state)) {
                composer2.startReplaceGroup(1056930713);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(val, 0.4F);
            } else {
                composer2.startReplaceGroup(1056932334);
                long color = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12);
            long val3;
            if (flag || flag2) {
                composer2.startReplaceGroup(1056938906);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorWithAlpha(val, 0.08F);
            } else if (matchesSnakeMessage(state)) {
                composer2.startReplaceGroup(1056940986);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.02F);
                composer2.endReplaceGroup();
                val3 = color2;
            } else {
                composer2.startReplaceGroup(1056942450);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12);
            byte sizeDp = 110;
            remembered = ComposeGraphics.backgroundDefault(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), CORNER_SHAPE), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.5F), null, 2), computeTimestampPrimary(state3), null, 2);
            sizeDp = 1;
            remembered = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) remembered, ComposeUnits.dp((float) sizeDp), computeTimestampFallback(state2), CORNER_SHAPE), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 16;
            Modifier modifier2 = ComposeLayout.paddingAll((Modifier) remembered, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Modifier modifier4 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp3 = 8;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 54;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            Modifier modifier6 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp5 = 8;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 438;
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier6);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier Companion = Modifier.Companion;
            byte sizeDp6 = 16;
            renderSection(moduleBase, ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp6)), val, composer2, 48 | ModuleBase.STABILITY_FLAGS | 14 & index, 0);
            String moduleName = moduleBase.getModuleName();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(15);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier8 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(moduleName, modifier8, color3, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_medium_style, composer2, 24576, 24960, 110568);
            if (matched) {
                composer2.startReplaceGroup(-1799770686);
                Painter painter = ComposeImageResources.rememberIconPainter("setting", composer2, 6);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
                remembered = Modifier.Companion;
                byte sizeDp7 = 14;
                Modifier modifier9 = ComposeLayout.size((Modifier) remembered, ComposeUnits.dp((float) sizeDp7));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Settings", modifier9, color4, composer2, 432 | Painter.$stable, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1799482789);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            CharSequence description = moduleBase.getDescription();
            if (description.length() == 0) {
                remembered = "No description provided.";
            } else {
                remembered = description;
            }
            String str = (String) remembered;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            long sp2 = TextUnitKt.getSp(12);
            long sp3 = TextUnitKt.getSp(16);
            int index3 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color5, null, sp2, null, null, null, 0L, null, null, sp3, index3, false, 2, 0, null, body_style, composer2, 24576, 25008, 108522);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean captured4 = flag;
            final boolean captured5 = flag2;
            final androidx.compose.ui.Modifier captured6 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsView.composeContent(moduleBase, captured4, captured5, action, captured6, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final long computeTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final void processUiState(MutableState state, String str) {
        processUiStatePrimaryAlt(state, str);
    }

    private static final long computeTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final CubicBezierEasing getEASING_CURVE() {
        return EASING_CURVE;
    }

    private static final boolean matchesSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit composeContent(String str, List list, String str2, ModuleBase moduleBase, Function1 callback, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderSectionAlt(str, list, Objects.equals(str2, str), moduleBase, callback, composer, ModuleBase.STABILITY_FLAGS << 9);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final ModuleBase resolveModuleBaseForUiStatePrimary(MutableState state) {
        return resolveModuleBaseForUiStateSecondary(state);
    }

    public static final Unit onLookupMap(Map map, String str, ModuleBase moduleBase, Function1 callback, LazyListScope lazyListScope) {
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            String key = (String) entry.getKey();
            List value = (List) entry.getValue();
            ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, key, null, ComposableLambdaKt.composableLambdaInstance(1872884853, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> ModuleSettingsView.composeContent(key, value, str, moduleBase, callback, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 2, null);
        }
        return Unit.INSTANCE;
    }

    private static final String resolveLabelForUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final void renderSection(ModuleBase moduleBase, Modifier modifier, long longVal, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1510340771);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(moduleBase) : composer2.changedInstance(moduleBase)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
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
                    modifier = Modifier.Companion;
                }
                if ((defaultFlags & 4) != 0) {
                    longVal = resolveTimestampForModuleBase(moduleBase, composer2, ModuleBase.STABILITY_FLAGS | 14 & index);
                    index &= -897;
                }
            }
            composer2.endDefaults();
            String iconName = moduleBase.getIconName();
            if (iconName == null) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    final androidx.compose.ui.Modifier captured7 = modifier;
                    final long captured8 = longVal;
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsView.composeContentPrimary(moduleBase, captured7, captured8, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            String str = iconName;
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(ComposeImageResources.rememberIconPainter("modules/" + str, composer2, 0), null, modifier, longVal, composer2, 48 | Painter.$stable | 896 & index << 3 | 7168 & index << 3, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            final androidx.compose.ui.Modifier captured9 = modifier;
            final long captured10 = longVal;
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsView.composeContent(moduleBase, captured9, captured10, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Pair resolvePairForLazyListState(LazyListState lazyListState) {
        return TuplesKt.to(lazyListState.getFirstVisibleItemIndex(), lazyListState.getFirstVisibleItemScrollOffset());
    }

    public static final Unit composeContent(ModuleBase moduleBase, Modifier modifier, long longVal, int idx, int index, Composer composer, int changed) {
        renderSection(moduleBase, modifier, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(ModuleBase moduleBase, Modifier modifier, long longVal, int idx, int index, Composer composer, int changed) {
        renderSection(moduleBase, modifier, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Object resolvePayloadForModuleBase(ModuleBase moduleBase) {
        return moduleBase != null;
    }

    public static final Unit composeContentAlt(String str, List list, boolean flag, ModuleBase moduleBase, Function1 callback, int idx, Composer composer, int changed) {
        renderSectionAlt(str, list, flag, moduleBase, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final long computeTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final int transformCountPrimary(int idx, int index) {
        return idx * index / 12;
    }

    public static final Unit composeContent(ModuleBase moduleBase, boolean flag, boolean flag2, Function0 action, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(moduleBase, flag, flag2, action, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final ModuleBase resolveModuleBaseForUiStateSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (ModuleBase) state2.getValue();
    }

    public static final Unit composeContent(String str, LinkedHashMap map, LazyListState lazyListState, ModuleNavigationState moduleNavigationState, List list, MutableState state, MutableState state2, AnimatedContentScope animatedContentScope, ModuleBase moduleBase, Composer composer, int idx) {
        int index = idx;
        if ((idx & 48) == 0) {
            index = idx | (((idx & 64) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase)) ? 32 : 16);
        }
        if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            if (moduleBase == null) {
                composer.startReplaceGroup(1009514533);
                String text = str;
                Map map2 = map;
                LazyListState lazyListState2 = lazyListState;
                String text2 = resolveLabelForUiState(state);
                ModuleBase moduleBase2 = resolveModuleBaseForUiState(state2);
                boolean flag = composer.changedInstance(moduleNavigationState);
                Object obj = composer.rememberedValue();
                Object item;
                if (!flag && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    ModuleBase moduleBase3 = moduleBase2;
                    String text3 = text2;
                    Map map3 = map2;
                    Function1 openRefSecondary = ((kotlin.jvm.functions.Function1) objVal -> { ModuleNavigationState.openModuleDefault((ModuleNavigationState) moduleNavigationState, ((ModuleBase) objVal), null, 2, null); return kotlin.Unit.INSTANCE; });
                    text = str;
                    map2 = map3;
                    lazyListState2 = lazyListState;
                    text2 = text3;
                    moduleBase2 = moduleBase3;
                    composer.updateRememberedValue(openRefSecondary);
                    item = openRefSecondary;
                }
                item = (Function1) item;
                flag = composer.changedInstance(moduleNavigationState);
                Object remembered = ComposeStateUtils.remember(composer, flag, () -> ((kotlin.jvm.functions.Function2) (objVal, obj2) -> { ((ModuleNavigationState) moduleNavigationState).openModule(((ModuleBase) objVal), ((Setting) obj2)); return kotlin.Unit.INSTANCE; }));
                renderSection(text, map2, lazyListState2, text2, moduleBase2, (Function1) item, (Function2) remembered, null, composer, ModuleBase.STABILITY_FLAGS << 12, 128);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1009952222);
                ModuleBase moduleBase5 = moduleBase;
                List list2 = list;
                boolean changed = composer.changedInstance(moduleNavigationState);
                Object cachedValue = composer.rememberedValue();
                Object item2;
                if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    Function1 openRefPrimary = ((kotlin.jvm.functions.Function1) objVal -> { ModuleNavigationState.openModuleDefault((ModuleNavigationState) moduleNavigationState, ((ModuleBase) objVal), null, 2, null); return kotlin.Unit.INSTANCE; });
                    moduleBase5 = moduleBase;
                    list2 = list;
                    composer.updateRememberedValue(openRefPrimary);
                    item2 = openRefPrimary;
                }
                item2 = (Function1) item2;
                changed = composer.changedInstance(moduleNavigationState);
                Object remembered2 = ComposeStateUtils.remember(composer, changed, () -> ((kotlin.jvm.functions.Function0) () -> { ((ModuleNavigationState) moduleNavigationState).closeModule(); return kotlin.Unit.INSTANCE; }));
                ModuleSettingsBodyUi.renderSection(moduleBase5, list2, (Function1) item2, (Function0) remembered2, composer, ModuleBase.STABILITY_FLAGS | 14 & index >> 3);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static {
        byte byteVal = 12;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
    }

    public static final void processUiStateAlt(MutableState state, ModuleBase moduleBase) {
        processUiStateSecondary(state, moduleBase);
    }

    private static final void processUiStatePrimary(MutableState state, ModuleBase moduleBase) {
        state.setValue(moduleBase);
    }

    public static final long resolveTimestampForModuleBase(ModuleBase moduleBase, Composer composer, int idx) {
        Color accentColor = moduleBase.getAccentColor();
        if (accentColor == null) {
            composer.startReplaceGroup(1632364742);
            long color = ThemeColors.INSTANCE.primary(composer, 6);
            composer.endReplaceGroup();
            return color;
        } else {
            composer.startReplaceGroup(1022487942);
            composer.endReplaceGroup();
            long val = ComposeGraphics.colorUnbox(accentColor);
            return ComposeGraphicsReflectBridge.ColorKt_luminance_8_81llA(ThemeColors.INSTANCE.background(composer, 6)) > 0.5F ? ComposeGraphicsReflectBridge.ColorKt_lerp_jxsXWHM(val, ComposeGraphics.colorBlack(), 0.35F) : val;
        }
    }

    public static final void renderSectionAlt(List list, boolean flag, ModuleBase moduleBase, Function1 callback, float floatVal, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1668672167);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(moduleBase) : composer2.changedInstance(moduleBase)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(floatVal) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                short mask = 240;
                floatVal = ComposeUnits.dp((float) mask);
            }
            boolean matched = (index & 57344) == 16384;
            final float capturedFloatVal = floatVal;
            Object remembered = ComposeStateUtils.remember(composer2, matched, () -> new ModuleSettingsView.LayoutMeasurePolicy(capturedFloatVal));
            MeasurePolicy measurePolicy = (MeasurePolicy) remembered;
            Modifier Companion = Modifier.Companion;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Composer composer4 = composer2;
            composer2.startReplaceGroup(-1165142421);
            Iterable iterable = list;
            for (Object item : iterable) {
                ModuleBase moduleBase2 = (ModuleBase) item;
                remembered = moduleBase2;
                boolean matched2 = flag;
                boolean matched3 = moduleBase == moduleBase2;
                boolean matched4 = (index & 7168) == 2048 | composer2.changedInstance(moduleBase2);
                Object cachedValue = composer4.rememberedValue();
                Object item2;
                if (!matched4 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    boolean matched5 = matched3;
                    Function0 action = () -> ModuleSettingsView.onFunction(callback, moduleBase2);
                    remembered = moduleBase2;
                    matched2 = flag;
                    matched3 = matched5;
                    composer4.updateRememberedValue(action);
                    item2 = action;
                }
                renderSection((ModuleBase) remembered, matched2, matched3, (Function0) item2, null, composer4, ModuleBase.STABILITY_FLAGS | 112 & index, 16);
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final float captured11 = floatVal;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsView.composeContentAlt(list, flag, moduleBase, callback, captured11, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final long computeTimestampFallback(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final ContentTransform computeContentTransform(AnimatedContentTransitionScope animatedContentTransitionScope) {
        int idx = animatedContentTransitionScope.getTargetState() != null ? 1 : -1;
        return animatedContentTransitionScope.using(AnimatedContentKt.togetherWith(EnterExitTransitionKt.slideInHorizontally(ComposeInteraction.tween(380, 0, EASING_CURVE, 2), ((kotlin.jvm.functions.Function1) number -> ModuleSettingsView.transformCountPrimary(idx, KotlinReflectBridge.unboxInt(number)))).plus(ComposeInteraction.fadeIn(ComposeInteraction.tween(260, 60, null, 4), 0.0F, 2)), EnterExitTransitionKt.slideOutHorizontally(ComposeInteraction.tween(260, 0, EASING_CURVE, 2), ((kotlin.jvm.functions.Function1) number -> ModuleSettingsView.transformCount(idx, KotlinReflectBridge.unboxInt(number)))).plus(ComposeInteraction.fadeOut(ComposeInteraction.tween(160, 0, null, 6), 0.0F, 2))), null);
    }

    public static final ContentTransform computeContentTransformPrimary(AnimatedContentTransitionScope animatedContentTransitionScope) {
        return computeContentTransform(animatedContentTransitionScope);
    }

    public static final void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-711082311);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            CompositionLocal local_search_query = GuiNavigationLocals.getLOCAL_SEARCH_QUERY();
            Object obj = composer2.consume(local_search_query);
            String str = (String) obj;
            CompositionLocal local_scroll_host = ScrollHostCompositionLocal.getLOCAL_SCROLL_HOST();
            Object item5 = composer2.consume(local_scroll_host);
            ModuleNavigationState moduleNavigationState = (ModuleNavigationState) item5;
            ModuleBase selectedModule = moduleNavigationState.getSelectedModule();
            Object cachedValue = composer2.rememberedValue();
            boolean matched = false;
            Object item6;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state);
                item6 = state;
            } else {
                item6 = cachedValue;
            }
            MutableState state2 = (MutableState) item6;
            Object cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 != Composer.Companion.getEmpty()) {
                item6 = cachedValue2;
            } else {
                Iterable registered_modules = ModuleRegistry.INSTANCE.getREGISTERED_MODULES();
                Collection list = new ArrayList();
                for (Object item : registered_modules) {
                    ModuleBase moduleBase2 = (ModuleBase) item;
                    if (moduleBase2.isAccessible()) {
                        list.add(item);
                    }
                }
                List list2 = (List) list;
                composer2.updateRememberedValue(list2);
                item6 = list2;
            }
            List list3 = (List) item6;
            boolean changed = composer2.changed(list3);
            matched = false;
            Object cachedValue3 = composer2.rememberedValue();
            boolean matched2 = false;
            if (!changed && cachedValue3 != Composer.Companion.getEmpty()) {
                item6 = cachedValue3;
            } else {
                Iterable iterable = list3;
                Map map = new LinkedHashMap();
                for (Object item2 : iterable) {
                    ModuleBase moduleBase3 = (ModuleBase) item2;
                    String categoryName = moduleBase3.getCategoryName();
                    Object item7 = map.get(categoryName);
                    if (item7 == null) {
                        List list4 = new ArrayList();
                        map.put(categoryName, list4);
                        item6 = list4;
                    } else {
                        item6 = item7;
                    }
                    List list5 = (List) item6;
                    list5.add(item2);
                }
                List list6 = CollectionsKt.flatten(map.values());
                composer2.updateRememberedValue(list6);
                item6 = list6;
            }
            obj = (List) item6;
            matched = composer2.changed(list3);
            Object cachedValue4 = composer2.rememberedValue();
            if (!matched && cachedValue4 != Composer.Companion.getEmpty()) {
                item6 = cachedValue4;
            } else {
                LinkedHashMap map2 = new LinkedHashMap();
                Iterable iterable2 = list3;
                for (Object item3 : iterable2) {
                    ModuleBase moduleBase4 = (ModuleBase) item3;
                    Map map3 = map2;
                    String categoryName2 = moduleBase4.getCategoryName();
                    Object item8 = map3.get(categoryName2);
                    if (item8 == null) {
                        List list7 = new ArrayList();
                        map3.put(categoryName2, list7);
                        item6 = list7;
                    } else {
                        item6 = item8;
                    }
                    ((List) item6).add(moduleBase4);
                }
                composer2.updateRememberedValue(map2);
                item6 = map2;
            }
            item5 = (LinkedHashMap) item6;
            cachedValue = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            matched2 = composer2.changed(item5);
            Object cachedValue5 = composer2.rememberedValue();
            boolean matched3 = false;
            if (!matched2 && cachedValue5 != Composer.Companion.getEmpty()) {
                item6 = cachedValue5;
            } else {
                Iterable iterable3 = CollectionsKt.withIndex((Iterable) ((Map) item5).keySet());
                int index = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable3, 10)), 16);
                Map map4 = new LinkedHashMap(index);
                for (Object item4 : iterable3) {
                    IndexedValue indexed = (IndexedValue) item4;
                    int index2 = indexed.component1();
                    String text = (String) indexed.component2();
                    Pair pair = TuplesKt.to(text, index2);
                    map4.put(pair.getFirst(), pair.getSecond());
                }
                composer2.updateRememberedValue(map4);
                item6 = map4;
            }
            Map map5 = (Map) item6;
            item6 = ComposeStateUtils.remember(composer2, () -> new SuspendEditGuard());
            SuspendEditGuard suspendEditGuard2 = (SuspendEditGuard) item6;
            boolean changed2 = composer2.changed(cachedValue);
            matched3 = false;
            Object cachedValue6 = composer2.rememberedValue();
            boolean matched4 = false;
            if (!changed2 && cachedValue6 != Composer.Companion.getEmpty()) {
                item6 = cachedValue6;
            } else {
                final androidx.compose.foundation.lazy.LazyListState captured12 = (LazyListState) cachedValue;
                Function0 action = () -> ModuleSettingsView.resolvePairForLazyListState(captured12);
                composer2.updateRememberedValue(action);
                item6 = action;
            }
            Function0 action2 = (Function0) item6;
            matched3 = false;
            Object cachedValue7 = composer2.rememberedValue();
            boolean matched5 = false;
            if (cachedValue7 == Composer.Companion.getEmpty()) {
                SettingHeaderTag categoryScrollRequest = moduleNavigationState.getCategoryScrollRequest();
                composer2.updateRememberedValue(categoryScrollRequest);
                item6 = categoryScrollRequest;
            } else {
                item6 = cachedValue7;
            }
            SettingHeaderTag settingHeaderTag = (SettingHeaderTag) item6;
            item6 = moduleNavigationState.getCategoryScrollRequest();
            matched3 = composer2.changedInstance(moduleNavigationState) | composer2.changedInstance(settingHeaderTag) | composer2.changedInstance(map5) | composer2.changedInstance(suspendEditGuard2) | composer2.changed(action2) | composer2.changed(cachedValue);
            Object cachedValue8 = composer2.rememberedValue();
            matched5 = false;
            Object item9;
            if (!matched3 && cachedValue8 != Composer.Companion.getEmpty()) {
                item9 = cachedValue8;
            } else {
                SettingHeaderTag settingHeaderTag2 = (SettingHeaderTag) item6;
                item9 = new ModuleSettingsView.AsyncTask(moduleNavigationState, settingHeaderTag, map5, suspendEditGuard2, action2, state2, (LazyListState) cachedValue, null);
                item6 = settingHeaderTag2;
                Function2 block = (Function2) item9;
                composer2.updateRememberedValue(block);
                item9 = block;
            }
            EffectsKt.LaunchedEffect(item6, (Function2) item9, composer2, SettingHeaderTag.STABILITY_FLAGS);
            item6 = cachedValue;
            matched3 = composer2.changedInstance(item5) | composer2.changed(action2) | composer2.changedInstance(suspendEditGuard2) | composer2.changedInstance(moduleNavigationState);
            Object cachedValue9 = composer2.rememberedValue();
            matched5 = false;
            if (!matched3 && cachedValue9 != Composer.Companion.getEmpty()) {
                item9 = cachedValue9;
            } else {
                item9 = new ModuleSettingsView.OrderedMapTask((LinkedHashMap) item5, action2, suspendEditGuard2, moduleNavigationState, null);
                item6 = cachedValue;
                Function2 block2 = (Function2) item9;
                composer2.updateRememberedValue(block2);
                item9 = block2;
            }
            EffectsKt.LaunchedEffect(item6, (Function2) item9, composer2, 0);
            matched4 = false;
            item6 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(selectedModule));
            cachedValue5 = (MutableState) item6;
            matched4 = false;
            matched5 = false;
            Object cachedValue10 = composer2.rememberedValue();
            byte sizeDp = 0;
            if (cachedValue10 == Composer.Companion.getEmpty()) {
                MutableState state4 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state4);
                item6 = state4;
            } else {
                item6 = cachedValue10;
            }
            MutableState state5 = (MutableState) item6;
            item6 = selectedModule;
            matched4 = composer2.changedInstance(selectedModule);
            matched5 = false;
            Object cachedValue11 = composer2.rememberedValue();
            sizeDp = 0;
            if (!matched4 && cachedValue11 != Composer.Companion.getEmpty()) {
                item9 = cachedValue11;
            } else {
                item9 = new ModuleSettingsView.ModuleBaseTask(selectedModule, (MutableState) cachedValue5, state5, null);
                item6 = selectedModule;
                Function2 block3 = (Function2) item9;
                composer2.updateRememberedValue(block3);
                item9 = block3;
            }
            EffectsKt.LaunchedEffect(item6, (Function2) item9, composer2, ModuleBase.STABILITY_FLAGS);
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched5 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched5);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier modifier3 = ClipKt.clipToBounds(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1));
            item6 = selectedModule;
            item9 = modifier3;
            Object cachedValue12 = composer2.rememberedValue();
            Object item10;
            if (cachedValue12 == Composer.Companion.getEmpty()) {
                Function1 callback = animatedContentTransitionScope -> ModuleSettingsView.computeContentTransformPrimary((androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
                item6 = selectedModule;
                item9 = modifier3;
                composer2.updateRememberedValue(callback);
                item10 = callback;
            } else {
                item10 = cachedValue12;
            }
            item10 = (Function1) item10;
            Object item11 = null;
            String text2 = "ModulesView";
            cachedValue12 = composer2.rememberedValue();
            Object item12;
            if (cachedValue12 == Composer.Companion.getEmpty()) {
                String text3 = "ModulesView";
                Object item13 = null;
                Function1 callback2 = (Function1) item10;
                Modifier modifier4 = (Modifier) item9;
                ModuleBase moduleBase5 = (ModuleBase) item6;
                Function1 callback3 = moduleBase -> ModuleSettingsView.resolvePayloadForModuleBase((ModuleBase) moduleBase);
                item6 = moduleBase5;
                item9 = modifier4;
                item10 = callback2;
                item11 = item13;
                text2 = text3;
                composer2.updateRememberedValue(callback3);
                item12 = callback3;
            } else {
                item12 = cachedValue12;
            }
            final java.util.LinkedHashMap captured13 = (LinkedHashMap) item5;
            final androidx.compose.foundation.lazy.LazyListState captured14 = (LazyListState) cachedValue;
            final java.util.List captured15 = (List) obj;
            AnimatedContentKt.AnimatedContent(item6, (Modifier) item9, (Function1) item10, (Alignment) item11, text2, (Function1) item12, ((kotlin.jvm.functions.Function4)(ComposableLambdaKt.rememberComposableLambda(536490308, true, ((kotlin.jvm.functions.Function4) (animatedContentScope, moduleBase, composer, number) -> ModuleSettingsView.composeContent(str, captured13, captured14, moduleNavigationState, captured15, state2, state5, (androidx.compose.animation.AnimatedContentScope) animatedContentScope, (ModuleBase) moduleBase, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1794480 | ModuleBase.STABILITY_FLAGS, 8);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit composeContentAlt(List list, boolean flag, ModuleBase moduleBase, Function1 callback, float floatVal, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(list, flag, moduleBase, callback, floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(String str, boolean flag, Modifier modifier, Function2 block, int idx, int index, Composer composer, int changed) {
        renderSection(str, flag, modifier, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(String str, Map map, LazyListState lazyListState, String str2, ModuleBase moduleBase, Function1 callback, Function2 block, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(str, map, lazyListState, str2, moduleBase, callback, block, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final void processUiStatePrimaryAlt(MutableState state, String str) {
        state.setValue(str);
    }

    public static final void renderSectionAlt(String str, List list, boolean flag, ModuleBase moduleBase, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1011242173);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= ((idx & 4096) == 0 ? composer2.changed(moduleBase) : composer2.changedInstance(moduleBase)) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 16;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 54;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            renderSection(str, flag, null, null, composer2, 14 & index | 112 & index >> 3, 12);
            renderSectionAlt(list, flag, moduleBase, callback, 0.0F, composer2, 14 & index >> 3 | 112 & index >> 3 | ModuleBase.STABILITY_FLAGS << 6 | 896 & index >> 3 | 7168 & index >> 3, 16);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsView.composeContentAlt(str, list, flag, moduleBase, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void processUiStateSecondary(MutableState state, ModuleBase moduleBase) {
        state.setValue(moduleBase);
    }

    public static final void processUiStateFallback(MutableState state, ModuleBase moduleBase) {
        processUiStatePrimary(state, moduleBase);
    }

    public static final Unit onFunction(Function1 callback, ModuleBase moduleBase) {
        callback.invoke(moduleBase);
        return Unit.INSTANCE;
    }

    public static final class ModuleBaseTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object coroutineSlot;

        public int label;

        public final ModuleBase moduleBase;

        public final MutableState uiState;

        public final MutableState uiStatePrimary;

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ModuleBase moduleBase2 = ModuleSettingsView.resolveModuleBaseForUiStatePrimary(this.uiState);
                    ModuleSettingsView.processUiStateFallback(this.uiState, this.moduleBase);
                    if (this.moduleBase != null || moduleBase2 == null) {
                        return Unit.INSTANCE;
                    }
                    ModuleSettingsView.processUiStateAlt(this.uiStatePrimary, moduleBase2);
                    long val = DurationKt.toDuration(450, DurationUnit.MILLISECONDS);
                    Continuation continuation = this;
                    this.coroutineSlot = SpillingKt.nullOutSpilledVariable(moduleBase2);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ModuleBase coroutineSlot2 = (ModuleBase) this.coroutineSlot;
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ModuleSettingsView.processUiStateAlt(this.uiStatePrimary, null);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public ModuleBaseTask(ModuleBase moduleBase2, MutableState uiState2, MutableState uiStatePrimary2, Continuation continuation) {
            super(2, continuation);
            this.moduleBase = moduleBase2;
            this.uiState = uiState2;
            this.uiStatePrimary = uiStatePrimary2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleSettingsView.ModuleBaseTask(this.moduleBase, this.uiState, this.uiStatePrimary, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ModuleSettingsView.ModuleBaseTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object coroutineSlot;

        public Object coroutineSlotPrimary;

        public int coroutineLabel;

        public int label;

        public final ModuleNavigationState context;

        public final SettingHeaderTag contextPrimary;

        public final Map lookupMap;

        public final SuspendEditGuard contextSecondary;

        public final Function0 function;

        public final MutableState uiState;

        public final LazyListState lazyListState;

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ModuleSettingsView.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            MutableState state;
            label37: {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                SettingHeaderTag settingHeaderTag;
                int idx;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        SettingHeaderTag categoryScrollRequest = this.context.getCategoryScrollRequest();
                        if (categoryScrollRequest == null) {
                            return Unit.INSTANCE;
                        }
                        settingHeaderTag = categoryScrollRequest;
                        if (settingHeaderTag == this.contextPrimary || this.context.getSelectedModule() != null) {
                            return Unit.INSTANCE;
                        }
                        Integer intVal = (Integer) this.lookupMap.get(settingHeaderTag.getText());
                        if (intVal == null) {
                            return Unit.INSTANCE;
                        }
                        Integer intVal2 = intVal;
                        SuspendEditGuard contextSecondary2 = this.contextSecondary;
                        Function0 function2 = this.function;
                        state = this.uiState;
                        LazyListState lazyListState2 = this.lazyListState;
                        idx = intVal2.intValue();
                        boolean flag = false;
                        ModuleSettingsView.processUiState(state, settingHeaderTag.getText());
                        Function1 lazyListStateTask = new ModuleSettingsView.AsyncTask.LazyListStateTask(lazyListState2, idx, null);
                        this.coroutineSlot = SpillingKt.nullOutSpilledVariable(settingHeaderTag);
                        this.coroutineSlotPrimary = state;
                        this.coroutineLabel = idx;
                        this.label = 1;
                        if (contextSecondary2.runGuarded(function2, lazyListStateTask, this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        boolean matched = false;
                        idx = this.coroutineLabel;
                        state = (MutableState) this.coroutineSlotPrimary;
                        settingHeaderTag = (SettingHeaderTag) this.coroutineSlot;
                        ResultKt.throwOnFailure(obj);
                        break;
                    case 2:
                        boolean matched2 = false;
                        idx = this.coroutineLabel;
                        state = (MutableState) this.coroutineSlotPrimary;
                        settingHeaderTag = (SettingHeaderTag) this.coroutineSlot;
                        ResultKt.throwOnFailure(obj);
                        break label37;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                long val = DurationKt.toDuration(1, DurationUnit.SECONDS);
                this.coroutineSlot = SpillingKt.nullOutSpilledVariable(settingHeaderTag);
                this.coroutineSlotPrimary = state;
                this.coroutineLabel = idx;
                this.label = 2;
                if (KotlinStdlib.delayDuration(val, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }
            ModuleSettingsView.processUiState(state, null);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(ModuleNavigationState context2, SettingHeaderTag contextPrimary2, Map lookupMap2, SuspendEditGuard contextSecondary2, Function0 function2, MutableState uiState2, LazyListState lazyListState2, Continuation continuation) {
            super(2, continuation);
            this.context = context2;
            this.contextPrimary = contextPrimary2;
            this.lookupMap = lookupMap2;
            this.contextSecondary = contextSecondary2;
            this.function = function2;
            this.uiState = uiState2;
            this.lazyListState = lazyListState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleSettingsView.AsyncTask(this.context, this.contextPrimary, this.lookupMap, this.contextSecondary, this.function, this.uiState, this.lazyListState, continuation);
        }

        public static final class LazyListStateTask extends SuspendLambda implements Function1<Object, Object> {

            public int label;

            public final LazyListState lazyListState;

            public final int coroutineLabel;

            public LazyListStateTask(LazyListState lazyListState2, int coroutineLabel2, Continuation continuation) {
                super(1, continuation);
                this.lazyListState = lazyListState2;
                this.coroutineLabel = coroutineLabel2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        LazyListState lazyListState2 = this.lazyListState;
                        int coroutineLabel2 = this.coroutineLabel;
                        Continuation continuation = this;
                        this.label = 1;
                        if (ComposeUiReflectBridge.LazyListState_animateScrollToItem$default(lazyListState2, coroutineLabel2, 0, continuation, 2, null) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Continuation continuation) {
                return new ModuleSettingsView.AsyncTask.LazyListStateTask(this.lazyListState, this.coroutineLabel, continuation);
            }

            public final Object executeAsync(Continuation continuation) {
                return ((ModuleSettingsView.AsyncTask.LazyListStateTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj) {
                return this.executeAsync((Continuation) obj);
            }
        }
    }


    public static final class OrderedMapTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object coroutineSlot;

        public int label;

        public final LinkedHashMap orderedMap;

        public final Function0 function;

        public final SuspendEditGuard context;

        public final ModuleNavigationState contextPrimary;

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    List list = CollectionsKt.toList(this.orderedMap.keySet());
                    Flow flow = FlowKt.drop(SnapshotStateKt.snapshotFlow(this.function), 1);
                    FlowCollector eventCollector = new ModuleSettingsView.OrderedMapTask.EventCollector(this.context, list, this.contextPrimary);
                    Continuation continuation = this;
                    this.coroutineSlot = SpillingKt.nullOutSpilledVariable(list);
                    this.label = 1;
                    if (flow.collect(eventCollector, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    List coroutineSlot2 = (List) this.coroutineSlot;
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public OrderedMapTask(LinkedHashMap orderedMap2, Function0 function2, SuspendEditGuard context2, ModuleNavigationState contextPrimary2, Continuation continuation) {
            super(2, continuation);
            this.orderedMap = orderedMap2;
            this.function = function2;
            this.context = context2;
            this.contextPrimary = contextPrimary2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleSettingsView.OrderedMapTask(this.orderedMap, this.function, this.context, this.contextPrimary, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ModuleSettingsView.OrderedMapTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final class EventCollector implements FlowCollector {

            public final SuspendEditGuard context;

            public final List items;

            public final ModuleNavigationState contextPrimary;

            public final Object executeAsync(Pair pair, Continuation continuation) {
                if (!this.context.consumeExternalChange(pair)) {
                    return Unit.INSTANCE;
                } else {
                    String orNull = (String) CollectionsKt.getOrNull(this.items, ((Number) pair.getFirst()).intValue());
                    if (orNull != null) {
                        String str = orNull;
                        ModuleNavigationState contextPrimary2 = this.contextPrimary;
                        contextPrimary2.setSelectedCategory(str);
                    }
                    return Unit.INSTANCE;
                }
            }

            public EventCollector(SuspendEditGuard context2, List items2, ModuleNavigationState contextPrimary2) {
                this.context = context2;
                this.items = items2;
                this.contextPrimary = contextPrimary2;
            }

            @Override
            public Object emit(Object obj, Continuation continuation) {
                return this.executeAsync((Pair) obj, continuation);
            }
        }
    }

    public static final class LayoutMeasurePolicy extends zip.nebula.client.ui.compose.adapter.MeasurePolicyAdapter {

        public final float ratio;

        @Override
        public int minIntrinsicWidth(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.minIntrinsicWidth(intrinsicMeasureScope, list, idx);
        }

        @Override
        public int minIntrinsicHeight(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.minIntrinsicHeight(intrinsicMeasureScope, list, idx);
        }

        @Override
        public int maxIntrinsicWidth(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.maxIntrinsicWidth(intrinsicMeasureScope, list, idx);
        }

        @Override
        public int maxIntrinsicHeight(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.maxIntrinsicHeight(intrinsicMeasureScope, list, idx);
        }

        public final MeasureResult measure_3p2s80s(MeasureScope measureScope, List list, long longVal) {
            int idx = 16;
            int index = 0;
            int index2 = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp((float) idx));
            index = (byte) 16;
            int index3 = 0;
            idx = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp((float) index));
            index = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, this.ratio);
            index3 = RangesKt.coerceAtLeast((ComposeUnits.constraintsMaxWidth(longVal) + index2) / (index + index2), 1);
            int index4 = (ComposeUnits.constraintsMaxWidth(longVal) - (index3 - 1) * index2) / index3;
            Iterable iterable = list;
            int index5 = 0;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                Measurable measurable = (Measurable) item;
                list2.add(ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(longVal, index4, index4, 0, 0, 12, null)));
            }
            List list3 = (List) list2;
            int index6 = (int) Math.ceil((double) list3.size() / (double) index3);
            index5 = list3.isEmpty() ? 0 : index6 * ((Placeable) list3.get(0)).getHeight() + (index6 - 1) * idx;
            final int captured16 = index3;
            final int captured17 = idx;
            return ComposeLayout.layout(measureScope, ComposeUnits.constraintsMaxWidth(longVal), index5, null, ((kotlin.jvm.functions.Function1) placementScope -> ModuleSettingsView.LayoutMeasurePolicy.onItems(list3, captured16, index4, index2, captured17, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
        }

        public static final Unit onItems(List list, int idx, int offset, int step, int cursor, PlacementScope placementScope) {
            Iterable iterable = list;
            int index = 0;
            for (Object item : iterable) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                Placeable placeable = (Placeable) item;
                int index3 = index2 / idx;
                int index4 = index2 % idx;
                int index5 = index4 * (offset + step);
                int index6 = index3 * (placeable.getHeight() + cursor);
                ComposeUiReflectBridge.Placeable$PlacementScope_placeRelative$default(placementScope, placeable, index5, index6, 0.0F, 4, null);
            }
            return Unit.INSTANCE;
        }

        public LayoutMeasurePolicy(float ratio2) {
            this.ratio = ratio2;
        }
    }



}
