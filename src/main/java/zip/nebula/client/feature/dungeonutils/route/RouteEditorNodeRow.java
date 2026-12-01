package zip.nebula.client.feature.dungeonutils.route;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.Modifier.Companion;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class RouteEditorNodeRow {

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    private static final void renderPanel(Function3 content, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-676073754);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(content) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            int index2 = 6 | 112 & sizeDp >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier modifier3 = ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14);
            byte sizeDp2 = 7;
            byte sizeDp3 = 0;
            Modifier modifier4 = ComposeLayout.paddingLTRB(modifier3, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp2), 0.0F, 11);
            sizeDp3 = 6;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            int index3 = 48 | 7168 & index << 9;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & index3 >> 3 | 112 & index3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            content.invoke(ColumnScopeInstance.INSTANCE, composer2, 6 | 112 & index3 >> 6);
            composer2.endNode();
            sizeDp2 = 0;
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, ComposeUnits.dp((float) sizeDp2), composer2, 196608 | 14 & index2, 14);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorNodeRow.renderPanelAlt(content, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(421972100);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.outline(composer2, 6), 0.25F), null, 2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorNodeRow.renderPanelAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    private static final void renderPanel(DungeonNodeType dungeonNodeType, String str, String str2, Function0 action, Function2 block, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(851522575);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(dungeonNodeType.ordinal()) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(block) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                block = null;
            }
            long val = resolveTimestamp(dungeonNodeType);
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(ComposeGraphics.colorWithAlpha(val, canHandleSnakeMessage(state) ? 0.13F : 0.045F), null, "Node row background", null, composer2, 384, 10);
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(ComposeGraphics.colorWithAlpha(val, canHandleSnakeMessage(state) ? 0.7F : 0.32F), null, "Node row border", null, composer2, 384, 10);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 7;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), resolveTimestampAlt(state2), null, 2);
            byte sizeDp2 = 1;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            long val2 = resolveTimestampSecondary(state3);
            byte sizeDp3 = 7;
            obj = ComposeGraphics.border((Modifier) item, dpSize, val2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3)));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 384;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp4 = 56;
            byte sizeDp5 = 0;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeInteraction.hoverable(ComposeLayout.heightIn((Modifier) item, ComposeUnits.dp((float) sizeDp4), 0.0F, 2), mutableInteractionSource2, false, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp4 = 9;
            sizeDp5 = 0;
            Modifier modifier2 = ComposeLayout.paddingAll((Modifier) item, ComposeUnits.dp((float) sizeDp4));
            androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            byte sizeDp6 = 9;
            byte sizeDp7 = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask2 = 432;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier2);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            renderPanel(resolveMilestone(dungeonNodeType), val, composer2, 0);
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp8 = 2;
            byte sizeDp9 = 0;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp8));
            byte sizeDp10 = 48;
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp10 >> 3 | 112 & sizeDp10 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier4);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_medium_style, composer2, 24576 | 14 & index >> 3, 24960, 110570);
            body_medium_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            sp = TextUnitKt.getSp(11);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index >> 6, 0, 131050);
            composer2.endNode();
            Painter painter = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
            item = Modifier.Companion;
            sizeDp9 = 12;
            Modifier modifier6 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp9));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier6, val, composer2, 432 | Painter.$stable, 0);
            composer2.endNode();
            if (block != null) {
                composer2.startReplaceGroup(-357606396);
                Companion Companion = Modifier.Companion;
                sizeDp5 = 2;
                byte sizeDp11 = 0;
                float dpSize2 = ComposeUnits.dp((float) sizeDp5);
                sizeDp11 = 9;
                sizeDp7 = 0;
                float dpSize3 = ComposeUnits.dp((float) sizeDp11);
                sizeDp7 = 9;
                byte sizeDp12 = 0;
                float dpSize4 = ComposeUnits.dp((float) sizeDp7);
                sizeDp12 = 9;
                float dpSize5 = ComposeUnits.dp((float) sizeDp12);
                modifier2 = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(Companion, dpSize2, dpSize4, dpSize3, dpSize5);
                sizeDp7 = 0;
                Alignment topStart = Alignment.Companion.getTopStart();
                boolean matched = false;
                MeasurePolicy measurePolicy4 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
                int index3 = 112 & sizeDp7 << 3;
                int index4 = 896 & index3 << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier2);
                block.invoke(composer2, 14 & index >> 12);
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1799189143);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final kotlin.jvm.functions.Function2 captured1 = block;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorNodeRow.renderPanel(dungeonNodeType, str, str2, action, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanel(String str, long longVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1868365554);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 32;
            Companion = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp));
            long color = ComposeGraphics.colorWithAlpha(longVal, 0.13F);
            sizeDp = 6;
            Modifier modifier = ComposeGraphics.background(Companion, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Painter painter = ComposeImageResources.rememberIconPainter(str, composer2, 14 & index);
            Companion = Modifier.Companion;
            byte sizeDp3 = 16;
            Modifier modifier3 = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier3, longVal, composer2, 432 | Painter.$stable | 7168 & index << 6, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorNodeRow.renderPanel(str, longVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanelAlt(String str, String str2, long longVal, boolean flag, Function0 action, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(643608234);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= (defaultFlags & 4) == 0 && composer2.changed(longVal) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(flag) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(action) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    index &= -897;
                }
            } else {
                if ((defaultFlags & 4) != 0) {
                    longVal = ThemeColors.INSTANCE.onSurface(composer2, 6);
                    index &= -897;
                }
                if ((defaultFlags & 8) != 0) {
                    flag = false;
                }
            }
            composer2.endDefaults();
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
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(ComposeGraphics.colorWithAlpha(longVal, canHandleSnakeMessageSecondary(state) ? 0.23F : 0.12F), null, "Editor button background", null, composer2, 384, 10);
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(ComposeGraphics.colorWithAlpha(longVal, canHandleSnakeMessageSecondary(state) ? 0.75F : 0.4F), null, "Editor button border", null, composer2, 384, 10);
            item = Modifier.Companion;
            sizeDp = 34;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 6;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), resolveTimestampAltAlt(state2), null, 2);
            sizeDp = 1;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            long val = resolveTimestampFallback(state3);
            sizeDp = 6;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeInteraction.hoverable(ComposeGraphics.border((Modifier) item, dpSize, val, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), mutableInteractionSource2, false, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            if (flag) {
                sizeDp = 9;
                dpSize = ComposeUnits.dp((float) sizeDp);
            } else {
                sizeDp = 11;
                dpSize = ComposeUnits.dp((float) sizeDp);
            }
            obj = ComposeLayout.paddingHVDefault((Modifier) item, dpSize, 0.0F, 2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 6;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            Painter painter = ComposeImageResources.rememberIconPainter(str2, composer2, 14 & index >> 3);
            String text = flag ? str : null;
            item = Modifier.Companion;
            byte sizeDp3 = 14;
            Modifier modifier2 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, text, modifier2, longVal, composer2, 384 | Painter.$stable | 7168 & index << 3, 0);
            if (!flag) {
                composer2.startReplaceGroup(-2090099343);
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long sp = TextUnitKt.getSp(12);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, longVal, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index | 896 & index, 0, 131050);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-2090027268);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final long captured2 = longVal;
            final boolean captured3 = flag;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorNodeRow.renderPanelAlt(str, str2, captured2, captured3, action, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final long resolveTimestamp(DungeonNodeType dungeonNodeType) {
        return switch(dungeonNodeType) {
            case ETHERWARP ->
                ColorKt.Color(4289894645L);
            case ROTATE ->
                ColorKt.Color(4284528872L);
            case LEFT_CLICK ->
                ColorKt.Color(4293308008L);
            case RIGHT_CLICK ->
                ColorKt.Color(4293760184L);
            case WALK ->
                ColorKt.Color(4285908638L);
            case MOVEMENT_RECORDER ->
                ColorKt.Color(4285908638L);
            case SWAP_ITEM ->
                ColorKt.Color(4293308008L);
            case DUNGEON_BREAKER ->
                ColorKt.Color(4293234033L);
            case CHAT ->
                ColorKt.Color(4285909452L);
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    private static final String resolveMilestone(DungeonNodeType dungeonNodeType) {
        return switch(dungeonNodeType) {
            case ETHERWARP ->
                "milestone";
            case ROTATE ->
                "crosshair";
            case LEFT_CLICK ->
                "arrow-down";
            case RIGHT_CLICK ->
                "arrow-up";
            case WALK ->
                "chevron-right";
            case MOVEMENT_RECORDER ->
                "chevron-right";
            case SWAP_ITEM ->
                "arrow-up";
            case DUNGEON_BREAKER ->
                "cube";
            case CHAT ->
                "caption";
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    private static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long resolveTimestampAlt(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final boolean canHandleSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long resolveTimestampAltAlt(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final long resolveTimestampFallback(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderPanelAlt(Function3 content, int idx, Composer composer, int changed) {
        renderPanel(content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(DungeonNodeType dungeonNodeType, String str, String str2, Function0 action, Function2 block, int idx, int index, Composer composer, int changed) {
        renderPanel(dungeonNodeType, str, str2, action, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(String str, long longVal, int idx, Composer composer, int changed) {
        renderPanel(str, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(String str, String str2, long longVal, boolean flag, Function0 action, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(str, str2, longVal, flag, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final long resolveTimestampSecondaryAlt(DungeonNodeType dungeonNodeType) {
        return resolveTimestamp(dungeonNodeType);
    }

    public static final void renderPanelSecondary(String str, String str2, long longVal, boolean flag, Function0 action, Composer composer, int idx, int defaultFlags) {
        renderPanelAlt(str, str2, longVal, flag, action, composer, idx, defaultFlags);
    }

    public static final void renderPanelSecondary(String str, long longVal, Composer composer, int idx) {
        renderPanel(str, longVal, composer, idx);
    }

    public static final void renderPanel(Composer composer, int idx) {
        renderContent(composer, idx);
    }

    public static final void renderPanelSecondary(Function3 content, Composer composer, int idx) {
        renderPanel(content, composer, idx);
    }

    public static final void renderPanelSecondaryAlt(DungeonNodeType dungeonNodeType, String str, String str2, Function0 action, Function2 block, Composer composer, int idx, int defaultFlags) {
        renderPanel(dungeonNodeType, str, str2, action, block, composer, idx, defaultFlags);
    }

    
}
