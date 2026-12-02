package zip.nebula.client.feature.farming.route;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.Indication;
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
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.Modifier.Companion;
import androidx.compose.ui.draw.AlphaKt;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.LineHeightStyle;
import androidx.compose.ui.text.style.LineHeightStyle.Trim;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.LayoutDirection;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.window.PopupPositionProvider;
import androidx.compose.ui.window.Popup_skikoKt;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.adapter.PopupPositionProviderAdapter;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;

/** Extracted helper routines for {@link FarmRouteEditorView}. */
final class FarmRouteEditorViewSections {
    private FarmRouteEditorViewSections() {}

    static void renderSectionExtra(FarmEditorFeature.Node node, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1058139420);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(node) : composer2.changedInstance(node)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            FarmingInput farmingInput = FarmEditorFeature.INSTANCE.getFarmingInput();
            byte sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp3 = 6;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            short mask = 432;
            Modifier Companion2 = Modifier.Companion;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            int index2 = 112 & mask << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            MacroHudComponents.renderSectionAlt(node instanceof FarmEditorFeature.Node.NodePrimary ? "Keys of this node" : "Keys of the next lane", null, composer2, 0, 2);
            composer2.endNode();
            centerVertically = Alignment.Companion.getBottom();
            sizeDp3 = 12;
            Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            mask = 432;
            Modifier Companion3 = Modifier.Companion;
            measurePolicy2 = RowKt.rowMeasurePolicy(horizontal2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            index2 = 112 & mask << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion3);
            rowScope = RowScopeInstance.INSTANCE;
            androidx.compose.ui.Alignment.Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
            byte sizeDp4 = 4;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            short mask2 = 432;
            Modifier Companion4 = Modifier.Companion;
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical2, centerHorizontally, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion4);
            String str = "W";
            boolean isForward = farmingInput.isForward();
            float amount = 0.0F;
            byte sizeDp5 = ((composer2.changedInstance(farmingInput)) ? (byte) 1 : (byte) 0);
            Object obj = composer2.rememberedValue();
            byte sizeDp6 = 0;
            Object item;
            if (((sizeDp5) == 0) && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                float amount2 = 0.0F;
                boolean matched = isForward;
                String text = "W";
                Function0 action = () -> FarmRouteEditorView.onFarmingInput(farmingInput);
                str = text;
                isForward = matched;
                amount = amount2;
                composer2.updateRememberedValue(action);
                item = action;
            }
            FarmRouteEditorView.renderSection(str, isForward, amount, (Function0) item, composer2, 6, 4);
            sizeDp5 = 4;
            Horizontal horizontal3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            sizeDp6 = 48;
            int index4 = 0;
            Modifier Companion5 = Modifier.Companion;
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(horizontal3, top, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, Companion5);
            boolean matched2 = false;
            str = "A";
            isForward = farmingInput.isLeft();
            amount = 0.0F;
            boolean changed = composer2.changedInstance(farmingInput);
            Object cachedValue = composer2.rememberedValue();
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                float amount3 = 0.0F;
                boolean matched3 = isForward;
                String text2 = "A";
                Function0 action2 = () -> FarmRouteEditorView.onFarmingInputPrimary(farmingInput);
                str = text2;
                isForward = matched3;
                amount = amount3;
                composer2.updateRememberedValue(action2);
                item = action2;
            }
            FarmRouteEditorView.renderSection(str, isForward, amount, (Function0) item, composer2, 6, 4);
            str = "S";
            isForward = farmingInput.isBackward();
            amount = 0.0F;
            changed = composer2.changedInstance(farmingInput);
            cachedValue = composer2.rememberedValue();
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                float amount4 = 0.0F;
                boolean matched4 = isForward;
                String text3 = "S";
                Function0 action3 = () -> FarmRouteEditorView.onFarmingInputSecondary(farmingInput);
                str = text3;
                isForward = matched4;
                amount = amount4;
                composer2.updateRememberedValue(action3);
                item = action3;
            }
            FarmRouteEditorView.renderSection(str, isForward, amount, (Function0) item, composer2, 6, 4);
            str = "D";
            isForward = farmingInput.isRight();
            amount = 0.0F;
            changed = composer2.changedInstance(farmingInput);
            cachedValue = composer2.rememberedValue();
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                float amount5 = 0.0F;
                boolean matched5 = isForward;
                String text4 = "D";
                Function0 action4 = () -> FarmRouteEditorView.onFarmingInputFallback(farmingInput);
                str = text4;
                isForward = matched5;
                amount = amount5;
                composer2.updateRememberedValue(action4);
                item = action4;
            }
            FarmRouteEditorView.renderSection(str, isForward, amount, (Function0) item, composer2, 6, 4);
            composer2.endNode();
            composer2.endNode();
            byte sizeDp7 = 4;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
            byte sizeDp8 = 48;
            Modifier Companion6 = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy5 = ColumnKt.columnMeasurePolicy(vertical3, start2, composer2, 14 & sizeDp8 >> 3 | 112 & sizeDp8 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, Companion6);
            byte sizeDp9 = 4;
            Horizontal horizontal4 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp9));
            sizeDp5 = 48;
            obj = Modifier.Companion;
            Vertical top2 = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy6 = RowKt.rowMeasurePolicy(horizontal4, top2, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            index4 = 112 & sizeDp5 << 3;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy6, (Modifier) obj);
            str = "Sprint";
            isForward = farmingInput.isSprint();
            byte sizeDp10 = 52;
            matched2 = false;
            amount = ComposeUnits.dp((float) sizeDp10);
            matched2 = composer2.changedInstance(farmingInput);
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                item = cachedValue2;
            } else {
                float amount6 = amount;
                boolean matched6 = isForward;
                String text5 = "Sprint";
                cachedValue = ((kotlin.jvm.functions.Function0) () -> FarmRouteEditorView.onFarmingInputExtra(farmingInput));
                str = text5;
                isForward = matched6;
                amount = amount6;
                composer2.updateRememberedValue(cachedValue);
                item = cachedValue;
            }
            FarmRouteEditorView.renderSection(str, isForward, amount, (Function0) item, composer2, 390, 0);
            str = "Sneak";
            isForward = farmingInput.isSneak();
            sizeDp10 = 52;
            matched2 = false;
            amount = ComposeUnits.dp((float) sizeDp10);
            matched2 = composer2.changedInstance(farmingInput);
            cachedValue2 = composer2.rememberedValue();
            if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                item = cachedValue2;
            } else {
                float amount7 = amount;
                boolean matched7 = isForward;
                String text6 = "Sneak";
                cachedValue = ((kotlin.jvm.functions.Function0) () -> FarmRouteEditorView.onFarmingInputAux(farmingInput));
                str = text6;
                isForward = matched7;
                amount = amount7;
                composer2.updateRememberedValue(cachedValue);
                item = cachedValue;
            }
            FarmRouteEditorView.renderSection(str, isForward, amount, (Function0) item, composer2, 390, 0);
            composer2.endNode();
            str = "Jump";
            isForward = farmingInput.isJump();
            byte sizeDp11 = 108;
            amount = ComposeUnits.dp((float) sizeDp11);
            boolean changed2 = composer2.changedInstance(farmingInput);
            Object rememberedJump = composer2.rememberedValue();
            if (!changed2 && rememberedJump != Composer.Companion.getEmpty()) {
                item = rememberedJump;
            } else {
                float amount8 = amount;
                boolean matched8 = isForward;
                String text7 = "Jump";
                Function0 action5 = () -> FarmRouteEditorView.onFarmingInputNext(farmingInput);
                str = text7;
                isForward = matched8;
                amount = amount8;
                composer2.updateRememberedValue(action5);
                item = action5;
            }
            FarmRouteEditorView.renderSection(str, isForward, amount, (Function0) item, composer2, 390, 0);
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentSecondary(node, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(FarmSetup farmSetup2, Rotation rotation, Composer composer2, int idx) {
        Rotation rotation2 = null;
        boolean flag = false;
        composer2 = composer2.startRestartGroup(1769808177);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(farmSetup2) : composer2.changedInstance(farmSetup2)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(rotation) : composer2.changedInstance(rotation)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Object farmingRotation;
            label203: {
                FarmingNode farmingNode = (FarmingNode) CollectionsKt.firstOrNull(farmSetup2.getNodes());
                if (farmingNode != null) {
                    farmingRotation = farmingNode.getRotation();
                    if (farmingRotation != null) {
                        FarmingRotation farmingRotation2 = ((FarmingRotation) farmingRotation);
                        farmingRotation = farmSetup2.isSameRotation() ? farmingRotation2 : null;
                        break label203;
                    }
                }
                farmingRotation = null;
            }
            FarmingRotation farmingRotation3;
            label198: {
                farmingRotation3 = ((FarmingRotation) farmingRotation);
                if (farmingRotation3 != null) {
                    rotation2 = farmingRotation3.getRotation();
                    if (rotation2 != null) {
                        break label198;
                    }
                }
                rotation2 = rotation;
            }
            Rotation rotation3;
            label226: {
                rotation3 = rotation2;
                if (farmingRotation3 != null) {
                    float amount = Rotation.COMPANION.resolveFactorAlt(rotation.getYaw() - farmingRotation3.getYaw());
                    if (amount > 0.5F || amount < -0.5F || Math.abs(rotation.getPitch() - farmingRotation3.getPitch()) > 0.5F) {
                        flag = true;
                        break label226;
                    }
                }
                flag = false;
            }
            boolean matched = flag;
            byte sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp3 = 6;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            short mask = 432;
            Modifier Companion2 = Modifier.Companion;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            int index2 = 112 & mask << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            MacroHudComponents.renderSectionAlt("Rotation", null, composer2, 6, 2);
            if (farmingRotation3 != null) {
                composer2.startReplaceGroup(-1647965849);
                FarmRouteEditorView.renderSectionSecondary("Every lane uses node 1's rotation", null, FarmEditorToolbarView.INSTANCE.getFunctionExtra(), composer2, 390, 2);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(452846903);
                composer2.endReplaceGroup();
            }
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            if (matched) {
                composer2.startReplaceGroup(-1647957177);
                FarmRouteEditorView.renderSectionSecondary("You're looking elsewhere. Save where you look as the farm's rotation", null, FarmEditorToolbarView.INSTANCE.getFunctionAux(), composer2, 390, 2);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(453146487);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp3 = 6;
            Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            mask = 432;
            Modifier Companion3 = Modifier.Companion;
            measurePolicy2 = RowKt.rowMeasurePolicy(horizontal2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            index2 = 112 & mask << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion3);
            rowScope = RowScopeInstance.INSTANCE;
            Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            byte sizeDp4 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            Companion Companion4 = Modifier.Companion;
            boolean matched2 = false;
            short mask2 = 0;
            Object obj = composer2.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                Object mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                farmingRotation = ((mutableInteractionSource));
            } else {
                farmingRotation = obj;
            }
            Object mutableInteractionSource2 = (farmingRotation);
            Modifier modifier3 = Companion4;
            MutableInteractionSource mutableInteractionSource3 = ((MutableInteractionSource) mutableInteractionSource2);
            Object item = null;
            boolean matched3 = false;
            Object item2 = null;
            Object item3 = null;
            matched2 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(farmSetup2);
            mask2 = 0;
            obj = composer2.rememberedValue();
            Object item4;
            if (!matched2 && obj != Composer.Companion.getEmpty()) {
                item4 = obj;
            } else {
                Object item5 = null;
                Object item6 = null;
                boolean matched4 = false;
                Object item7 = null;
                Modifier modifier4 = modifier3;
                Function0 action = () -> FarmRouteEditorView.onFarmSetup(farmSetup2);
                modifier3 = modifier4;
                mutableInteractionSource3 = ((MutableInteractionSource) mutableInteractionSource2);
                item = item7;
                matched3 = matched4;
                item2 = item6;
                item3 = item5;
                composer2.updateRememberedValue(action);
                item4 = action;
            }
            Modifier modifier5 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(modifier3, mutableInteractionSource3, (Indication) item, matched3, (String) item2, (Role) item3, (Function0) item4, 28), PointerIcon.Companion.getHand(), false, 2);
            Horizontal horizontal3 = horizontalOrVertical;
            mask2 = 432;
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal3, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
            NebulaUiPrimitives.renderSection(farmSetup2.isSameRotation(), null, null, false, false, composer2, 48, 28);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(12);
            long color = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Same rotation for every lane", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24582, 0, 131050);
            composer2.endNode();
            FarmRouteEditorView.renderSectionSecondary(farmSetup2.isSameRotation() ? "Every lane turns to node 1's rotation. Uncheck it if lanes need different rotations." : "Each node keeps the rotation it was placed with.", null, FarmEditorToolbarView.INSTANCE.getFunctionNext(), composer2, 384, 2);
            composer2.endNode();
            byte sizeDp5 = 6;
            Horizontal horizontal4 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            byte sizeDp6 = 48;
            Modifier Companion5 = Modifier.Companion;
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(horizontal4, top, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, Companion5);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            String str = "Yaw";
            float amount2 = Rotation.COMPANION.resolveFactorAlt(rotation3.getYaw());
            Object cachedValue = composer2.rememberedValue();
            if (cachedValue == Composer.Companion.getEmpty()) {
                float amount3 = amount2;
                String text = "Yaw";
                obj = ((kotlin.jvm.functions.Function1) (_a0) -> { ((FarmEditorFeature) (FarmEditorFeature.INSTANCE)).applyEnabledPrimary(((Boolean) _a0).booleanValue()); return kotlin.Unit.INSTANCE; });
                str = text;
                amount2 = amount3;
                composer2.updateRememberedValue(obj);
                item = obj;
            } else {
                item = cachedValue;
            }
            FarmRouteEditorView.renderSection(str, amount2, (Function1) item, farmingRotation3 == null, ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0);
            String text2 = "Pitch";
            float pitch = rotation3.getPitch();
            Object cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                float amount4 = pitch;
                String text3 = "Pitch";
                obj = ((kotlin.jvm.functions.Function1) (_a0) -> { ((FarmEditorFeature) (FarmEditorFeature.INSTANCE)).applyEnabled(((Boolean) _a0).booleanValue()); return kotlin.Unit.INSTANCE; });
                text2 = text3;
                pitch = amount4;
                composer2.updateRememberedValue(obj);
                item = obj;
            } else {
                item = cachedValue2;
            }
            FarmRouteEditorView.renderSection(text2, pitch, (Function1) item, farmingRotation3 == null, ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0);
            composer2.endNode();
            SkyblockCropType farmType = farmSetup2.getFarmType();
            if (farmingRotation3 == null && farmType != null) {
                composer2.startReplaceGroup(1061225031);
                FarmRouteEditorView.renderSectionSecondary("Look at the pitch most " + farmType.getLabel() + " farms use, keeping your yaw", ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposableLambdaKt.rememberComposableLambda(-1528736848, true, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentAlt(farmType, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 432, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1461301125);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentAlt(farmSetup2, rotation, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(FarmSetup farmSetup2, FarmEditorFeature.Node node, boolean flag, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1022567239);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(farmSetup2) : composer2.changedInstance(farmSetup2)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(node) : composer2.changedInstance(node)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            boolean isInputReadySecondary = FarmEditorFeature.INSTANCE.getFarmingInput().isInputReadySecondary();
            Pair pair;
            if (Objects.equals(node, FarmEditorFeature.Node.OutsideEntry.INSTANCE)) {
                pair = TuplesKt.to("Go to the Garden", "earth");
            } else if (Objects.equals(node, FarmEditorFeature.Node.StartEntry.INSTANCE)) {
                pair = TuplesKt.to("Set start here", "crosshair");
            } else if (Objects.equals(node, FarmEditorFeature.Node.AppendEntry.INSTANCE)) {
                pair = TuplesKt.to("Add lane change", "plus");
            } else if (node instanceof FarmEditorFeature.Node.Lane) {
                pair = TuplesKt.to("Insert corner here", "plus");
            } else if (node instanceof FarmEditorFeature.Node.NodePrimary) {
                pair = TuplesKt.to("Update node " + (((FarmEditorFeature.Node.NodePrimary) node).getIndex() + 1), "refresh-cw");
            } else {
                if (!Objects.equals(node, FarmEditorFeature.Node.CloseLoopEntry.INSTANCE)) {
                    throw new NoWhenBranchMatchedException();
                }
                pair = TuplesKt.to("Close loop here", "check");
            }
            Pair pair2 = pair;
            String str = (String) pair2.component1();
            String text = (String) pair2.component2();
            boolean matched = !Objects.equals(node, FarmEditorFeature.Node.OutsideEntry.INSTANCE) && (Objects.equals(node, FarmEditorFeature.Node.CloseLoopEntry.INSTANCE) || isInputReadySecondary);
            byte sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            byte sizeDp3 = 6;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 432;
            Modifier Companion2 = Modifier.Companion;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String text2 = str;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                item = ((kotlin.jvm.functions.Function0) () -> { ((FarmEditorFeature) (FarmEditorFeature.INSTANCE)).updateStateSecondary(); return kotlin.Unit.INSTANCE; });
                text2 = str;
                Object kFunction = item;
                composer2.updateRememberedValue(kFunction);
                item = kFunction;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(text2, (Function0) item, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), text, ButtonStyleVariant.Primary, matched, composer2, 24576, 0);
            if (!(node instanceof FarmEditorFeature.Node.NodePrimary)) {
                composer2.startReplaceGroup(-1712974399);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-332355437);
                String text3 = "trash-2";
                item = "Remove node " + (((FarmEditorFeature.Node.NodePrimary) node).getIndex() + 1);
                boolean matched2 = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(node);
                Object cachedValue = composer2.rememberedValue();
                Object item2;
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    String text4 = (String) item;
                    String text5 = "trash-2";
                    Function0 action = () -> FarmRouteEditorView.onFunctionTask(node);
                    text3 = text5;
                    item = text4;
                    composer2.updateRememberedValue(action);
                    item2 = action;
                }
                NebulaUiPrimitives.renderSectionAlt(text3, (String) item, (Function0) item2, null, false, true, false, 0.0F, 0.0F, composer2, 196614, 472);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            if (!farmSetup2.getNodes().isEmpty() && farmSetup2.getRewarp() == null && !farmSetup2.isSetupReady() && !Objects.equals(node, FarmEditorFeature.Node.OutsideEntry.INSTANCE)) {
                composer2.startReplaceGroup(-941328859);
                String text6 = "Auto-detect the rest";
                Object cachedValue2 = composer2.rememberedValue();
                if (cachedValue2 == Composer.Companion.getEmpty()) {
                    String text7 = "Auto-detect the rest";
                    item = ((kotlin.jvm.functions.Function0) () -> { ((FarmEditorFeature) (FarmEditorFeature.INSTANCE)).updateStateAux(); return kotlin.Unit.INSTANCE; });
                    text6 = text7;
                    Object kFunction2 = item;
                    composer2.updateRememberedValue(kFunction2);
                    item = kFunction2;
                } else {
                    item = cachedValue2;
                }
                NebulaUiPrimitives.renderSection(text6, (Function0) item, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "modules/route", null, false, composer2, 3462, 48);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(883676389);
                composer2.endReplaceGroup();
            }
            if (farmSetup2.getNodes().size() >= 2 && !Objects.equals(node, FarmEditorFeature.Node.OutsideEntry.INSTANCE)) {
                composer2.startReplaceGroup(883748960);
                String text8 = flag ? "Remove warp point" : (farmSetup2.getRewarp() != null ? "Move warp point here" : "Set warp point here");
                Object cachedValue3 = composer2.rememberedValue();
                if (cachedValue3 == Composer.Companion.getEmpty()) {
                    String text9 = text8;
                    item = ((kotlin.jvm.functions.Function0) () -> { ((FarmEditorFeature) (FarmEditorFeature.INSTANCE)).updateState(); return kotlin.Unit.INSTANCE; });
                    text8 = text9;
                    Object kFunction3 = item;
                    composer2.updateRememberedValue(kFunction3);
                    item = kFunction3;
                } else {
                    item = cachedValue3;
                }
                NebulaUiPrimitives.renderSection(text8, (Function0) item, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "milestone", flag ? ButtonStyleVariant.Danger : ButtonStyleVariant.Secondary, false, composer2, 3456, 32);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(884153541);
                composer2.endReplaceGroup();
            }
            if (!matched && !Objects.equals(node, FarmEditorFeature.Node.OutsideEntry.INSTANCE)) {
                composer2.startReplaceGroup(884215820);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long sp = TextUnitKt.getSp(11);
                long color = ThemeColors.INSTANCE.hudTextMuted(composer2, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Pick at least one key first.", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24582, 0, 131050);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(884332101);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContent(farmSetup2, node, flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit composeContent(boolean flag, FarmSetup farmSetup2, boolean flag2, FarmEditorFeature.Guide guide, FarmEditorFeature.Node node, BoxScope boxScope, Composer composer, int idx) {
        FarmSetup farmSetup3 = null;
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Object Companion = Modifier.Companion;
            byte sizeDp = 12;
            byte sizeDp2 = 0;
            Modifier modifier = ComposeLayout.paddingAll(((Modifier) Companion), ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 10;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 54;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            Object obj = composer.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                Object state = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(state);
                Companion = ((state));
            } else {
                Companion = obj;
            }
            FarmEditorFeature.FarmCopy farmCopy;
            MutableState state2;
            Object str;
            label100: {
                state2 = (MutableState) Companion;
                farmCopy = flag ? null : FarmEditorFeature.INSTANCE.getUiStateNext();
                farmSetup3 = farmSetup2;
                if (farmCopy != null) {
                    str = "Copying '" + farmCopy.getSource().getName() + "'";
                    farmSetup3 = farmSetup2;
                    if (str != null) {
                        break label100;
                    }
                }
                str = farmSetup2.getName();
            }
            boolean matched = FarmRouteEditorView.matchesUiState(state2);
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (cachedValue == Composer.Companion.getEmpty()) {
                boolean matched2 = matched;
                String text2 = ((String) str);
                FarmSetup farmSetup4 = farmSetup3;
                final androidx.compose.runtime.MutableState captured5 = state2;
                Function0 action = () -> FarmRouteEditorView.onUiState(captured5);
                farmSetup3 = farmSetup4;
                str = text2;
                matched = matched2;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = cachedValue;
            }
            FarmRouteEditorView.renderSection(farmSetup3, ((String) str), matched, (Function0) item, composer, 3072 | FarmSetup.COMPOSE_STABILITY);
            if (farmCopy != null) {
                composer.startReplaceGroup(211072152);
                FarmRouteEditorView.renderSectionPrimary(composer, 0);
                composer.endReplaceGroup();
            } else if (FarmRouteEditorView.matchesUiState(state2) && flag2) {
                composer.startReplaceGroup(211074333);
                FarmSetup farmSetup5 = farmSetup2;
                List items = FarmingRouteStore.INSTANCE.getItems();
                FarmSetup farmSetup6 = FarmingRouteStore.INSTANCE.getFarmSetup();
                String text3 = farmSetup6 != null ? farmSetup6.getName() : null;
                Object cachedValue2 = composer.rememberedValue();
                if (cachedValue2 == Composer.Companion.getEmpty()) {
                    String text4 = text3;
                    List list = items;
                    final androidx.compose.runtime.MutableState captured6 = state2;
                    Function0 action2 = () -> FarmRouteEditorView.onUiStatePrimary(captured6);
                    farmSetup5 = farmSetup2;
                    items = list;
                    text3 = text4;
                    composer.updateRememberedValue(action2);
                    item = action2;
                } else {
                    item = cachedValue2;
                }
                FarmRouteEditorView.renderSectionAlt(farmSetup5, items, text3, (Function0) item, composer, 3072 | FarmSetup.COMPOSE_STABILITY);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2046470958);
                FarmRouteEditorView.renderSection(guide.getSteps(), composer, 0);
                String text = guide.getText();
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long sp = TextUnitKt.getSp(12);
                long sp2 = TextUnitKt.getSp(16);
                long val;
                if (guide.isReady()) {
                    composer.startReplaceGroup(211088697);
                    long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                    composer.endReplaceGroup();
                    val = color;
                } else {
                    composer.startReplaceGroup(211089723);
                    long color2 = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
                    composer.endReplaceGroup();
                    val = color2;
                }
                long val2 = val;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, val2, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer, 24576, 48, 129002);
                FarmRouteEditorView.renderSectionAlt(farmSetup2, composer, FarmSetup.COMPOSE_STABILITY);
                FarmRouteEditorView.renderSection(farmSetup2, flag ? new Rotation(90.0F, -58.5F) : Rotation.COMPANION.getRotationSecondary(), composer, FarmSetup.COMPOSE_STABILITY | Rotation.COMPOSE_STABILITY << 3);
                FarmRouteEditorView.renderSectionExtra(node, composer, 0);
                FarmRouteEditorView.renderSectionPrimary(node, composer, 0);
                FarmRouteEditorView.renderSection(farmSetup2, node, !flag && FarmEditorFeature.INSTANCE.isReadyNext(), composer, FarmSetup.COMPOSE_STABILITY);
                if (guide.isReady() && !flag) {
                    composer.startReplaceGroup(211102890);
                    String text5 = "Start macro";
                    Object cachedValue3 = composer.rememberedValue();
                    if (cachedValue3 == Composer.Companion.getEmpty()) {
                        String text6 = "Start macro";
                        KFunction startMacroRef = new FarmRouteEditorView.StartMacroRef(FarmEditorFeature.INSTANCE);
                        text5 = text6;
                        Object kFunction = startMacroRef;
                        composer.updateRememberedValue(kFunction);
                        str = ((kFunction));
                    } else {
                        str = cachedValue3;
                    }
                    NebulaUiPrimitives.renderSection(text5, (kotlin.jvm.functions.Function0)(str), ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "power", ButtonStyleVariant.Primary, false, composer, 28038, 32);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-2045622953);
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            }
            if (!flag2) {
                composer.startReplaceGroup(211108533);
                FarmRouteEditorView.renderSectionSecondary(composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2045560457);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSection(List list, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-515649152);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
            int index2 = 0;
            Object obj = composer2.consume(composition_local);
            long val = ComposeGraphics.colorUnbox((Color) obj);
            index2 = 0;
            int index3;
            label126: {
                for (Object item : list) {
                    FarmEditorFeature.Step step = (FarmEditorFeature.Step) item;
                    if (!step.isDone()) {
                        index3 = index2;
                        break label126;
                    }
                    index2++;
                }
                index3 = -1;
            }
            int index4 = index3;
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 384;
            Modifier Companion = Modifier.Companion;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Composer composer4 = composer2;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            composer2.startReplaceGroup(1273713348);
            Iterable iterable = list;
            int index5 = 0;
            for (Object item2 : iterable) {
                int index6 = index5++;
                if (index6 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                FarmEditorFeature.Step step2 = (FarmEditorFeature.Step) item2;
                if (index6 > 0) {
                    composer4.startReplaceGroup(1828935466);
                    Modifier modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                    byte sizeDp = 4;
                    Modifier modifier3 = ComposeLayout.paddingHVDefault(modifier2, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
                    sizeDp = 1;
                    Modifier modifier4 = ComposeLayout.height(modifier3, ComposeUnits.dp((float) sizeDp));
                    long val2;
                    if (step2.isDone()) {
                        composer4.startReplaceGroup(1828938229);
                        composer4.endReplaceGroup();
                        val2 = val;
                    } else {
                        composer4.startReplaceGroup(1828938998);
                        long color = ThemeColors.INSTANCE.divider(composer4, 6);
                        composer4.endReplaceGroup();
                        val2 = color;
                    }
                    BoxKt.Box(ComposeGraphics.backgroundDefault(modifier4, val2, null, 2), composer4, 0);
                    composer4.endReplaceGroup();
                } else {
                    composer4.startReplaceGroup(862542803);
                    composer4.endReplaceGroup();
                }
                Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
                byte sizeDp2 = 4;
                Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
                short mask2 = 432;
                Modifier Companion2 = Modifier.Companion;
                MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically2, composer4, 14 & mask2 >> 3 | 112 & mask2 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer4, measurePolicy2, Companion2);
                Alignment center = Alignment.Companion.getCenter();
                Modifier Companion3 = Modifier.Companion;
                byte sizeDp3 = 14;
                Modifier modifier6 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Companion3, ComposeUnits.dp((float) sizeDp3)), RoundedCornerShapeKt.getCircleShape()), step2.isDone() ? val : ComposeGraphics.colorTransparent(), null, 2);
                double value = 1.5;
                boolean matched = false;
                float dpSize = ComposeUnits.dp((float) value + 0.0F);
                long val3;
                if (!step2.isDone() && index6 != index4) {
                    composer4.startReplaceGroup(-1738977729);
                    long color2 = ThemeColors.INSTANCE.hudTextMuted(composer4, 6);
                    composer4.endReplaceGroup();
                    val3 = color2;
                } else {
                    composer4.startReplaceGroup(-1738978503);
                    composer4.endReplaceGroup();
                    val3 = val;
                }
                Modifier modifier7 = ComposeGraphics.border(modifier6, dpSize, val3, RoundedCornerShapeKt.getCircleShape());
                byte sizeDp4 = 48;
                matched = false;
                MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer4, measurePolicy3, modifier7);
                if (step2.isDone()) {
                    composer4.startReplaceGroup(-1580458111);
                    Painter painter = ComposeImageResources.rememberIconPainter("check", composer4, 6);
                    long color3 = ThemeColors.INSTANCE.onPrimary(composer4, 6);
                    Modifier Companion4 = Modifier.Companion;
                    byte sizeDp5 = 10;
                    Modifier modifier9 = ComposeLayout.size(Companion4, ComposeUnits.dp((float) sizeDp5));
                    ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier9, color3, composer4, 432 | Painter.$stable, 0);
                    composer4.endReplaceGroup();
                } else {
                    composer4.startReplaceGroup(-1580358167);
                    composer4.endReplaceGroup();
                }
                composer4.endNode();
                String name = step2.getName();
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long sp = TextUnitKt.getSp(10);
                long val4;
                if (!step2.isDone() && index6 != index4) {
                    composer4.startReplaceGroup(-1738962913);
                    long color4 = ThemeColors.INSTANCE.hudTextMuted(composer4, 6);
                    composer4.endReplaceGroup();
                    val4 = color4;
                } else {
                    composer4.startReplaceGroup(-1738963935);
                    long color5 = ThemeColors.INSTANCE.hudTextPrimary(composer4, 6);
                    composer4.endReplaceGroup();
                    val4 = color5;
                }
                long val5 = val4;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, val5, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_medium_style, composer4, 24576, 24576, 114666);
                composer4.endNode();
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentAlt(list, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(String str, boolean flag, float floatVal, Function0 action, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(556669011);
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
            index |= composer2.changed(floatVal) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                byte sizeDp = 28;
                floatVal = ComposeUnits.dp((float) sizeDp);
            }
            Object obj = composer2.rememberedValue();
            byte sizeDp2 = 0;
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
            obj = MacroHudComponents.getCOMPOSITION_LOCAL();
            Object item2 = composer2.consume((CompositionLocal) obj);
            long val = ComposeGraphics.colorUnbox((Color) item2);
            sizeDp2 = 6;
            obj = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2));
            long val2;
            if (flag) {
                composer2.startReplaceGroup(-1911979904);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(val, FarmRouteEditorView.matchesSnakeMessagePrimary(state) ? 0.32F : 0.24F);
            } else if (FarmRouteEditorView.matchesSnakeMessagePrimary(state)) {
                composer2.startReplaceGroup(-1911977019);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val2 = color;
            } else {
                composer2.startReplaceGroup(-1911975130);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
                val2 = color2;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            Alignment center = Alignment.Companion.getCenter();
            item = Modifier.Companion;
            byte sizeDp3 = 28;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.sizeWH((Modifier) item, floatVal, ComposeUnits.dp((float) sizeDp3)), (Shape) obj), FarmRouteEditorView.computeTimestampPrimary(state2), null, 2);
            byte sizeDp4 = 1;
            float dpSize = ComposeUnits.dp((float) sizeDp4);
            long val3;
            if (flag) {
                composer2.startReplaceGroup(-1911967111);
                composer2.endReplaceGroup();
                val3 = val;
            } else {
                composer2.startReplaceGroup(-1911966342);
                long color3 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color3;
            }
            item2 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) item, dpSize, val3, (Shape) obj), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp5 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) item2);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val4 = str.length() == 1 ? TextUnitKt.getSp(13) : TextUnitKt.getSp(11);
            long val5;
            if (flag) {
                composer2.startReplaceGroup(-928977377);
                composer2.endReplaceGroup();
                val5 = val;
            } else {
                composer2.startReplaceGroup(-928976599);
                long color4 = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
                composer2.endReplaceGroup();
                val5 = color4;
            }
            long val6 = val5;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val6, null, val4, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_medium_style, composer2, 14 & index, 24576, 114666);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final float captured3 = floatVal;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentExtra(str, flag, captured3, action, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
