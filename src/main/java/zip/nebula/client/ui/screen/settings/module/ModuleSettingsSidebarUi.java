package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.ExtendedAsyncTask;
import zip.nebula.client.ui.screen.settings.ModuleSettingsListUi;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ModuleSettingsSidebarUi {

    private ModuleSettingsSidebarUi() {
    }

    private static int dirtyListSlot0Bit(Composer composer, List list, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(list) : composer.changedInstance(list);
        return changed ? 4 : 2;
    }

    private static int dirtyListSlot2Bit(Composer composer, List list, int idx) {
        boolean changed = (idx & 512) == 0 ? composer.changed(list) : composer.changedInstance(list);
        return changed ? 256 : 128;
    }

    private static int dirtySetSlot1Bit(Composer composer, Set set, int idx) {
        boolean changed = (idx & 64) == 0 ? composer.changed(set) : composer.changedInstance(set);
        return changed ? 32 : 16;
    }

    private static int dirtySetSlot3Bit(Composer composer, Set set, int idx) {
        boolean changed = (idx & 4096) == 0 ? composer.changed(set) : composer.changedInstance(set);
        return changed ? 2048 : 1024;
    }

    private static boolean readBoolState(State state) {
        return (Boolean) state.getValue();
    }

    private static long readColorState(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static Unit drawRightBorder(long borderColor, ContentDrawScope contentDrawScope) {
        contentDrawScope.drawContent();
        float widthPx = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(
                contentDrawScope, ComposeUnits.dp(1.0F)
        );
        long rawSize = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        float canvasW = Float.intBitsToFloat((int) (rawSize >> 32));
        float canvasH = Float.intBitsToFloat((int) (rawSize & 0xFFFFFFFFL));
        long offsetX = (long) Float.floatToRawIntBits(canvasW - widthPx);
        long offsetY = (long) Float.floatToRawIntBits(0.0F);
        long rectOffset = ComposeUnits.offset((offsetX << 32) | (offsetY & 0xFFFFFFFFL));
        long sizeW = (long) Float.floatToRawIntBits(widthPx);
        long sizeH = (long) Float.floatToRawIntBits(canvasH);
        long rectSize = ComposeUnits.sizeRaw((sizeW << 32) | (sizeH & 0xFFFFFFFFL));
        ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(
                contentDrawScope, borderColor, rectOffset, rectSize, 0.0F, null, null, 0, 120, null
        );
        return Unit.INSTANCE;
    }

    public static Unit drawIndicatorRail(
            long railColor, Set visibleSet, String selectedGroup, long indicatorColor,
            Animatable offsetAnim, Animatable heightAnim, MutableState readyState, DrawScope drawScope
    ) {
        float railWidthPx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(1.0F));
        long rawSize = ComposeGraphics.drawScopeSize(drawScope);
        float totalHeight = Float.intBitsToFloat((int) (rawSize & 0xFFFFFFFFL));
        long railWBits = (long) Float.floatToRawIntBits(railWidthPx);
        long railHBits = (long) Float.floatToRawIntBits(totalHeight);
        ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(
                drawScope, railColor, 0L,
                ComposeUnits.sizeRaw((railWBits << 32) | (railHBits & 0xFFFFFFFFL)),
                0.0F, null, null, 0, 122, null
        );
        if (ModuleSettingsListUi.isUiStatePrimary(readyState) && CollectionsKt.contains(visibleSet, selectedGroup)) {
            float barWidthPx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(2.0F));
            float barX = (railWidthPx - barWidthPx) / 2.0F;
            float barY = KotlinReflectBridge.unboxFloat(offsetAnim.getValue());
            long xBits = (long) Float.floatToRawIntBits(barX);
            long yBits = (long) Float.floatToRawIntBits(barY);
            long barOffset = ComposeUnits.offset((xBits << 32) | (yBits & 0xFFFFFFFFL));
            float barH = KotlinReflectBridge.unboxFloat(heightAnim.getValue());
            long wBits = (long) Float.floatToRawIntBits(barWidthPx);
            long hBits = (long) Float.floatToRawIntBits(barH);
            ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(
                    drawScope, indicatorColor, barOffset,
                    ComposeUnits.sizeRaw((wBits << 32) | (hBits & 0xFFFFFFFFL)),
                    0.0F, null, null, 0, 120, null
            );
        }
        return Unit.INSTANCE;
    }

    public static Unit recordCategoryBounds(
            SnapshotStateMap boundsMap, String categoryName, LayoutCoordinates layoutCoordinates
    ) {
        long posInParent = LayoutCoordinatesKt.positionInParent(layoutCoordinates);
        Float topY = Float.intBitsToFloat((int) (posInParent & 0xFFFFFFFFL));
        long rawSize = ComposeUiReflectBridge.LayoutCoordinates_getSize_YbymL2g(layoutCoordinates);
        Pair bounds = TuplesKt.to(topY, (float) ((int) (rawSize & 0xFFFFFFFFL)));
        if (!Objects.equals(boundsMap.get(categoryName), bounds)) {
            boundsMap.put(categoryName, bounds);
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderModuleHeaderSummary(String str, String str2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1478961109);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            long primary = ThemeColors.INSTANCE.primary(composer2, 6);
            List gradientColors = CollectionsKt.listOf(
                    ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(primary, 0.07F)),
                    ComposeGraphics.colorBox(ComposeGraphics.colorTransparent())
            );
            Modifier gradBg = ComposeUiReflectBridge.BackgroundKt_background$default(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeGraphicsReflectBridge.Brush$Companion_verticalGradient_8A_3gB4$default(
                            Brush.Companion, gradientColors, 0.0F, 0.0F, 0, 14, null
                    ),
                    null, 0.0F, 6, null
            );
            Modifier headerMod = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(
                    gradBg, ModuleSettingsListUi.PRIMARY_FACTOR, ComposeUnits.dp(22.0F),
                    ComposeUnits.dp(20.0F), ComposeUnits.dp(18.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, headerMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str, null, ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(19),
                    null, null, null, 0L, null, null, TextUnitKt.getSp(24),
                    ComposeGraphics.textOverflowEllipsis(), false, 2, 0, null,
                    NebulaTypography.INSTANCE.getTITLE_STYLE(), composer2, 24576 | (14 & index), 25008, 108522
            );
            long descColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str2, null, descColor, null, TextUnitKt.getSp(12), null, null, null, 0L, null, null,
                    TextUnitKt.getSp(17), ComposeGraphics.textOverflowEllipsis(), false, 4, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576 | (14 & (index >> 3)), 25008, 108522
            );
            composer2.endNode();

            Modifier dividerMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(
                            ComposeLayout.paddingHVDefault(Modifier.Companion, ComposeUnits.dp(20.0F), 0.0F, 2),
                            0.0F, 1
                    ),
                    ComposeUnits.dp(1.0F)
            );
            BoxKt.Box(
                    ComposeGraphics.backgroundDefault(dividerMod, ThemeColors.INSTANCE.divider(composer2, 6), null, 2),
                    composer2, 0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsListUi.renderContent(
                            str, str2, idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderCategoriesSidebar(
            String str, String str2, List list, Set set, String str3, Function1 callback,
            Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1648548249);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= dirtyListSlot2Bit(composer2, list, idx);
        }
        if ((idx & 3072) == 0) {
            index |= dirtySetSlot3Bit(composer2, set, idx);
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(str3) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(modifier) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            long dividerColor = ThemeColors.INSTANCE.divider(composer2, 6);
            Modifier bgMod = ComposeGraphics.backgroundDefault(
                    modifier, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.35F),
                    null, 2
            );
            boolean borderChanged = composer2.changed(dividerColor);
            Object rememberedBorderDraw = composer2.rememberedValue();
            if (borderChanged || rememberedBorderDraw == Composer.Companion.getEmpty()) {
                rememberedBorderDraw = (Function1) (scope -> ModuleSettingsListUi.resolveTimestamp(
                        dividerColor, (ContentDrawScope) scope
                ));
                composer2.updateRememberedValue(rememberedBorderDraw);
            }
            Modifier sidebarMod = DrawModifierKt.drawWithContent(bgMod, (Function1) rememberedBorderDraw);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, sidebarMod);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            renderModuleHeaderSummary(str, str2, composer2, (14 & index) | (112 & index));
            Modifier labelMod = ComposeLayout.paddingLTRB(
                    Modifier.Companion, ModuleSettingsListUi.PRIMARY_FACTOR,
                    ComposeUnits.dp(14.0F), 0.0F, ComposeUnits.dp(6.0F), 4
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "CATEGORIES", labelMod,
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F),
                    null, TextUnitKt.getSp(11), null, FontWeight.Companion.getBold(), null,
                    TextUnitKt.getSp(1), null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 102260790, 0, 130728
            );

            Modifier listBoxMod = ComposeLayout.fillMaxWidth(
                    ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, listBoxMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            Modifier scrollMod = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(
                    ComposeLayout.verticalScroll(
                            ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                            scrollState, false, null, false, 14
                    ),
                    ModuleSettingsListUi.PRIMARY_FACTOR, ComposeUnits.dp(4.0F),
                    ComposeUnits.dp(12.0F), ComposeUnits.dp(16.0F)
            );
            renderCategoryListWithIndicator(
                    list, set, str3, callback, scrollState, scrollMod, composer2,
                    (14 & (index >> 6)) | (112 & (index >> 6)) | (896 & (index >> 6)) | (7168 & (index >> 6)), 0
            );
            ThemedScrollbars.renderVerticalScrollStateBar(
                    boxScope, scrollState, null, null, 0.0F, ComposeUnits.dp(2.0F), composer2, 196614, 14
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier cMod = modifier;
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsListUi.renderContent(
                            str, str2, list, set, str3, callback, cMod, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderCategoryItem(String str, boolean flag, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1467422426);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object rememberedInteraction = composer2.rememberedValue();
            if (rememberedInteraction == Composer.Companion.getEmpty()) {
                rememberedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(rememberedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);

            long targetColor;
            if (flag) {
                composer2.startReplaceGroup(1443688487);
                targetColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if (readBoolState(hoveredState)) {
                composer2.startReplaceGroup(1443690117);
                targetColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1443691527);
                targetColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            State textColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    targetColor, null, null, null, composer2, 0, 14
            );
            Modifier sizedMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(32.0F)
            );
            Modifier itemMod = ComposeLayout.paddingLTRB(
                    ComposeInteraction.clickable(
                            ComposeInteraction.pointerHoverIcon(sizedMod, PointerIcon.Companion.getHand(), false, 2),
                            interactionSource, null, false, null, null, action, 28
                    ),
                    ComposeUnits.dp(14.0F), 0.0F, ComposeUnits.dp(4.0F), 0.0F, 10
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, itemMod);
            FontWeight weight = flag ? FontWeight.Companion.getMedium() : FontWeight.Companion.getNormal();
            MarqueeTextWidget.renderSection(
                    str, readBoolState(hoveredState),
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    NebulaTypography.INSTANCE.getBODY_STYLE(), readColorState(textColorState),
                    TextUnitKt.getSp(13), weight, 0.0F, 0.0F, composer2, 196992 | (14 & index), 384
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsListUi.renderContentAlt(
                            str, flag, action, idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderCategoryListWithIndicator(
            List list, Set set, String str, Function1 callback, ScrollState scrollState,
            Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(1917614338);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyListSlot0Bit(composer2, list, idx);
        }
        if ((idx & 48) == 0) {
            index |= dirtySetSlot1Bit(composer2, set, idx);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(scrollState) ? 16384 : 8192;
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
            long railColor = ThemeColors.INSTANCE.divider(composer2, 6);
            long indicatorColor = ThemeColors.INSTANCE.primary(composer2, 6);
            Density density = (Density) composer2.consume(CompositionLocalsKt.getLocalDensity());

            Object rememberedBoundsMap = composer2.rememberedValue();
            if (rememberedBoundsMap == Composer.Companion.getEmpty()) {
                rememberedBoundsMap = SnapshotStateKt.mutableStateMapOf();
                composer2.updateRememberedValue(rememberedBoundsMap);
            }
            SnapshotStateMap boundsMap = (SnapshotStateMap) rememberedBoundsMap;
            Pair activeBounds = str != null ? (Pair) boundsMap.get(str) : null;

            Object rememberedOffsetAnim = composer2.rememberedValue();
            if (rememberedOffsetAnim == Composer.Companion.getEmpty()) {
                rememberedOffsetAnim = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(rememberedOffsetAnim);
            }
            Animatable offsetAnim = (Animatable) rememberedOffsetAnim;
            Animatable heightAnim = (Animatable) ComposeStateUtils.remember(
                    composer2, () -> ComposeInteraction.animatable(0.0F, 0.0F, 2)
            );

            Object rememberedReady = composer2.rememberedValue();
            if (rememberedReady == Composer.Companion.getEmpty()) {
                rememberedReady = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(rememberedReady);
            }
            MutableState readyState = (MutableState) rememberedReady;

            boolean animTaskChanged = composer2.changed(activeBounds)
                    | composer2.changedInstance(offsetAnim)
                    | composer2.changedInstance(heightAnim)
                    | composer2.changed(density)
                    | ((index & 57344) == 16384);
            Object rememberedTask = composer2.rememberedValue();
            if (animTaskChanged || rememberedTask == Composer.Companion.getEmpty()) {
                rememberedTask = new ExtendedAsyncTask(
                        activeBounds, offsetAnim, heightAnim, density, scrollState, readyState, null
                );
                composer2.updateRememberedValue(rememberedTask);
            }
            EffectsKt.LaunchedEffect(activeBounds, (Function2) rememberedTask, composer2, 0);

            boolean drawChanged = composer2.changed(railColor)
                    | ((index & 112) == 32 || ((index & 64) != 0 && composer2.changedInstance(set)))
                    | ((index & 896) == 256)
                    | composer2.changed(indicatorColor)
                    | composer2.changedInstance(offsetAnim)
                    | composer2.changedInstance(heightAnim);
            Object rememberedDrawBehind = composer2.rememberedValue();
            if (drawChanged || rememberedDrawBehind == Composer.Companion.getEmpty()) {
                rememberedDrawBehind = (Function1) (scope -> ModuleSettingsListUi.resolveTimestamp(
                        railColor, set, str, indicatorColor, offsetAnim, heightAnim, readyState, (DrawScope) scope
                ));
                composer2.updateRememberedValue(rememberedDrawBehind);
            }
            Modifier listMod = DrawModifierKt.drawBehind(modifier, (Function1) rememberedDrawBehind);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, listMod);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            composer2.startReplaceGroup(24724593);
            for (Object item : list) {
                String categoryName = (String) item;
                composer2.startMovableGroup(954206905, categoryName);
                boolean isVisible = set.contains(categoryName);
                EnterTransition enter = ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(
                        null, null, false, null, 15, null
                ).plus(ComposeInteraction.fadeIn(null, 0.0F, 3));
                ExitTransition exit = ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(
                        null, null, false, null, 15, null
                ).plus(ComposeInteraction.fadeOut(null, 0.0F, 3));
                boolean nameChanged = composer2.changed(categoryName);
                Function1 onPositioned = (Function1) ComposeStateUtils.remember(
                        composer2, nameChanged,
                        () -> (Function1) (coords -> ModuleSettingsListUi.resolveObservableMap(
                                boundsMap, categoryName, (LayoutCoordinates) coords
                        ))
                );
                Modifier posMod = OnGloballyPositionedModifierKt.onGloballyPositioned(
                        Modifier.Companion, onPositioned
                );
                Function3 itemLambda = ComposableLambdaKt.rememberComposableLambda(
                        -1092610217, true,
                        (Function3) (scope, c, num) -> ModuleSettingsListUi.renderContentExtra(
                                categoryName, str, callback,
                                (AnimatedVisibilityScope) scope, (Composer) c, ((Number) num).intValue()
                        ),
                        composer2, 54
                );
                AnimatedVisibilityKt.AnimatedVisibility(
                        columnScope, isVisible, posMod, enter, exit, null, itemLambda, composer2, 1600518, 16
                );
                composer2.endMovableGroup();
            }
            composer2.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier cMod = modifier;
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsListUi.renderContent(
                            list, set, str, callback, scrollState, cMod, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }
}
