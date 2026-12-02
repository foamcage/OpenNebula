package zip.nebula.client.ui.widget.input;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.ScrollState;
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
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.unit.Velocity;
import androidx.compose.ui.unit.VelocityKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
public final class RouteDropdownMenu {

    public static final void renderPanel(String str, String str2, boolean flag, Function0 action, boolean flag2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-977076876);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(flag2) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                flag2 = false;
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
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (flag2) {
                composer2.startReplaceGroup(1626969914);
                long color = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1626970689);
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(canHandleSnakeMessage(state) && flag ? ComposeGraphics.colorWithAlpha(val2, 0.1F) : ComposeGraphics.colorTransparent(), null, null, null, composer2, 0, 14);
            long val3;
            if (!flag) {
                composer2.startReplaceGroup(1626979078);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val3 = color3;
            } else if (!canHandleSnakeMessage(state) && !flag2) {
                composer2.startReplaceGroup(1626982049);
                long color4 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color4;
            } else {
                composer2.startReplaceGroup(1626980794);
                composer2.endReplaceGroup();
                val3 = val2;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, null, null, null, composer2, 0, 14);
            item = Modifier.Companion;
            byte sizeDp = 30;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 6;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), resolveTimestampAlt((androidx.compose.runtime.State) obj), null, 2), mutableInteractionSource2, null, flag, null, null, action, 24), flag ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
            sizeDp = 10;
            Modifier modifier = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 6;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Painter painter = ComposeImageResources.rememberIconPainter(str2, composer2, 14 & index >> 3);
            long val4 = resolveTimestamp(state2);
            item = Modifier.Companion;
            byte sizeDp3 = 12;
            Modifier modifier3 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier3, val4, composer2, 432 | Painter.$stable, 0);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            val4 = resolveTimestamp(state2);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val4, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index, 0, 131050);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean captured1 = flag2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteDropdownMenu.renderPanelAlt(str, str2, flag, action, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderPanel(Modifier modifier, Function3 content, int idx, int index, Composer composer, int changed) {
        renderPanel(modifier, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(Function2 block, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 20;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 20;
            float dpSize2 = ComposeUnits.dp((float) sizeDp);
            sizeDp = 14;
            Modifier modifier = ComposeLayout.paddingLTRB(Companion, dpSize, 0.0F, dpSize2, ComposeUnits.dp((float) sizeDp), 2);
            byte sizeDp2 = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            block.invoke(composer, 0);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderPanel(String str, boolean flag, String str2, boolean flag2, boolean flag3, Function0 action, float floatVal, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(str, flag, str2, flag2, flag3, action, floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final long resolveTimestampAlt(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final void renderPanel(Modifier modifier, Function3 content, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(2096800776);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            byte sizeDp = 10;
            byte sizeDp2 = 0;
            modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.02F), null, 2);
            sizeDp = 1;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            long color = ThemeColors.INSTANCE.divider(composer2, 6);
            sizeDp = 10;
            sizeDp2 = 0;
            modifier2 = ComposeGraphics.border(modifier2, dpSize, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            sizeDp = 10;
            sizeDp2 = 0;
            Modifier modifier3 = ComposeLayout.paddingAll(modifier2, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 10;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            int index2 = 48 | 7168 & index << 6;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            content.invoke(ColumnScopeInstance.INSTANCE, composer2, 6 | 112 & index2 >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteDropdownMenu.renderPanel(captured2, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void renderPanel(String str, String str2, boolean flag, Function2 block, Function2 block2, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1451336813);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(block) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(block2) ? 16384 : 8192;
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
            Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            byte sizeDp = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            int index2 = 6 | 112 & sizeDp >> 6;
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            SettingRowContainer.renderSection(str, str2, null, null, ComposableLambdaKt.rememberComposableLambda(-1281655625, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RouteDropdownMenu.renderContent(block, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576 | 14 & index | 112 & index, 12);
            AnimatedVisibilityKt.AnimatedVisibility(columnScope, flag, null, ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)), ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-1170824773, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> RouteDropdownMenu.renderContent(block2, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1600512 | 14 & index2 | 112 & index >> 3, 18);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured3 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteDropdownMenu.renderPanel(str, str2, flag, block, block2, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final boolean canHandleSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderPanel(String str, String str2, boolean flag, Function2 block, Function2 block2, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanel(str, str2, flag, block, block2, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveSnakeMessage(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setRotationZ(resolveFactor(state));
        return Unit.INSTANCE;
    }

    public static final void renderPanelAlt(String str, boolean flag, String str2, boolean flag2, boolean flag3, Function0 action, float floatVal, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(118355549);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(flag2) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(flag3) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(action) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(floatVal) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                short mask = 300;
                floatVal = ComposeUnits.dp((float) mask);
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
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (!flag3 && !canHandleSnakeMessageSecondary(state)) {
                composer2.startReplaceGroup(2070548656);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(2070547247);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(2070552202);
                long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            } else {
                composer2.startReplaceGroup(2070553194);
                long color4 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            obj = AnimateAsStateKt.animateFloatAsState(flag3 ? 180.0F : 0.0F, null, 0.0F, null, null, composer2, 0, 30);
            item = ComposeLayout.width(Modifier.Companion, floatVal);
            byte sizeDp = 32;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 6;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), resolveTimestampFallback(state2), null, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 6;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            Modifier modifier = ComposeLayout.paddingLTRB((Modifier) item, dpSize, 0.0F, ComposeUnits.dp((float) sizeDp), 0.0F, 10);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Horizontal horizontal = horizontalOrVertical;
            short mask2 = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = Modifier.Companion;
            byte sizeDp3 = 4;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3))), ComposeGraphics.colorWithAlpha(resolveTimestampSecondary(state3), 0.12F), null, 2);
            sizeDp3 = 6;
            dpSize = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 2;
            Modifier modifier3 = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 0;
            int index2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val3 = resolveTimestampSecondary(state3);
            long sp = TextUnitKt.getSp(11);
            long sp2 = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val3, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index, 48, 129002);
            composer2.endNode();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val4;
            if (flag2) {
                composer2.startReplaceGroup(-1425980981);
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
                val4 = color5;
            } else {
                composer2.startReplaceGroup(-1425979836);
                long color6 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color6;
            }
            long val5 = val4;
            long sp3 = TextUnitKt.getSp(13);
            index2 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, modifier5, val5, null, sp3, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_style, composer2, 24576 | 14 & index >> 6, 24960, 110568);
            Painter painter = ComposeImageResources.rememberIconPainter("chevron-down", composer2, 6);
            String text = flag3 ? "Collapse" : "Expand";
            long color7 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            item = Modifier.Companion;
            byte sizeDp5 = 10;
            item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp5));
            boolean changed = composer2.changed(obj);
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier6 = (Modifier) item;
                final androidx.compose.runtime.State captured4 = (androidx.compose.runtime.State) obj;
                Function1 callback = graphicsLayerScope -> RouteDropdownMenu.resolveSnakeMessage(captured4, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                item = modifier6;
                Function1 callback2 = callback;
                composer2.updateRememberedValue(callback2);
                item2 = callback2;
            }
            Modifier modifier7 = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, text, modifier7, color7, composer2, Painter.$stable, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final float captured5 = floatVal;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteDropdownMenu.renderPanel(str, flag, str2, flag2, flag3, action, captured5, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(Function2 block, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            block.invoke(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final float resolveFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    private static final long resolveTimestampFallback(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Modifier renderPanel(Modifier modifier, ScrollState scrollState, Composer composer, int idx) {
        boolean flag = (idx & 112 ^ 48) > 32 && composer.changed(scrollState) || (idx & 48) == 32;
        boolean matched = false;
        Object remembered = ComposeStateUtils.remember(composer, flag, () -> new RouteDropdownMenu.SecondaryEntry(scrollState));
        RouteDropdownMenu.SecondaryEntry secondaryEntry2 = (RouteDropdownMenu.SecondaryEntry) remembered;
        remembered = modifier;
        ScrollState scrollState2 = scrollState;
        matched = (idx & 112 ^ 48) > 32 && composer.changed(scrollState) || (idx & 48) == 32;
        Object cachedValue = composer.rememberedValue();
        Object item;
        if (!matched && cachedValue != Composer.Companion.getEmpty()) {
            item = cachedValue;
        } else {
            PointerInputEventHandler entry = new RouteDropdownMenu.Entry(scrollState);
            remembered = modifier;
            scrollState2 = scrollState;
            composer.updateRememberedValue(entry);
            item = entry;
        }
        return ComposeUiReflectBridge.NestedScrollModifierKt_nestedScroll$default(SuspendingPointerInputFilterKt.pointerInput((Modifier) remembered, scrollState2, (PointerInputEventHandler) item), secondaryEntry2, null, 2, null);
    }

    public static final Unit renderPanelAlt(String str, String str2, boolean flag, Function0 action, boolean flag2, int idx, int index, Composer composer, int changed) {
        renderPanel(str, str2, flag, action, flag2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final class Entry implements PointerInputEventHandler {

        public final ScrollState scrollState;

        public Entry(ScrollState scrollState2) {
            this.scrollState = scrollState2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(new RouteDropdownMenu.Entry.ActionCallback(this.scrollState, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final class ActionCallback extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final ScrollState scrollState;

            public ActionCallback(ScrollState scrollState2, Continuation continuation) {
                super(2, continuation);
                this.scrollState = scrollState2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item2;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        PointerEventPass Main = PointerEventPass.Main;
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.label = 1;
                        item2 = receiver2.awaitPointerEvent(Main, continuation);
                        if (item2 == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        item2 = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) item2;
                    if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(PointerEventType.Companion)) && this.scrollState.getMaxValue() != 0) {
                        Iterable changes = pointerEvent.getChanges();
                        for (Object item : changes) {
                            PointerInputChange pointerInputChange = (PointerInputChange) item;
                            long val = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0(pointerInputChange);
                            int idx = (int) (val & 4294967295L);
                            if (Float.intBitsToFloat(idx) != 0.0F) {
                                pointerInputChange.consume();
                            }
                        }
                    }
                    PointerEventPass Main2 = PointerEventPass.Main;
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.label = 1;
                    item2 = receiver2.awaitPointerEvent(Main2, continuation2);
                } while (item2 != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                RouteDropdownMenu.Entry.ActionCallback actionCallback = new RouteDropdownMenu.Entry.ActionCallback(this.scrollState, continuation);
                actionCallback.receiver = obj;
                return actionCallback;
            }

            public final Object invokeCoroutine(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((RouteDropdownMenu.Entry.ActionCallback) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class SecondaryEntry implements NestedScrollConnection {

        public final ScrollState scrollState;

        public SecondaryEntry(ScrollState scrollState2) {
            this.scrollState = scrollState2;
        }

        public long onPostScroll_DzOQY0M(long longVal, long longVal2, int idx) {
            long val;
            if (this.scrollState.getMaxValue() > 0) {
                float amount = 0.0F;
                int index = (int) (longVal2 & 4294967295L);
                float amount2 = Float.intBitsToFloat(index);
                long val2 = (long) Float.floatToRawIntBits(amount);
                long val3 = (long) Float.floatToRawIntBits(amount2);
                val = ComposeUnits.offset(val2 << 32 | val3 & 4294967295L);
            } else {
                val = ComposeUnits.offsetZero();
            }
            return val;
        }

        public Object onPostFling_RZ2iAVY(long longVal, long longVal2, Continuation continuation) {
            return ComposeTextUnitReflectBridge.Velocity_box_impl(this.scrollState.getMaxValue() > 0 ? VelocityKt.Velocity(0.0F, ComposeTextUnitReflectBridge.Velocity_getY_impl(longVal2)) : ComposeTextUnitReflectBridge.Velocity$Companion_getZero_9UxMQ8M(Velocity.Companion));
        }

        public long onPreScroll_OzD1aCk(long longVal, int idx) {
            return KotlinReflectBridge.super_NestedScrollConnection_onPreScroll_OzD1aCk(this, longVal, idx);
        }

        public Object onPreFling_QWom1Mo(long longVal, Continuation continuation) {
            return KotlinReflectBridge.super_NestedScrollConnection_onPreFling_QWom1Mo(this, longVal, continuation);
        }
    }
}
