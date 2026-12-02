package zip.nebula.client.ui.screen.core;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.Dp;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import net.minecraft.util.Util;
import net.minecraft.util.Util.OS;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindConflictSummary;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.screen.mainmenu.KeyboardKeyCapRenderer;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.KeyboardInteractionState;
import zip.nebula.client.ui.widget.input.KeyboardLayoutBuilder;
import zip.nebula.client.ui.widget.input.KeyboardLayoutStandard;
import zip.nebula.client.ui.widget.input.KeycapRoundedShape;
import zip.nebula.client.ui.widget.input.VirtualKeyCap;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class KeyboardLayoutVisualizer {
    public static final float FACTOR = ComposeUnits.dp(44.0F);
    public static final long TIMESTAMP = ColorKt.Color(4281908728L);
    public static final String TEXT = Util.getPlatform() == OS.WINDOWS ? "W" : "M";

    private KeyboardLayoutVisualizer() {
    }

    public static final long rememberUiValue(Composer composer, int idx) {
        if (ComposeGraphicsReflectBridge.ColorKt_luminance_8_81llA(ThemeColors.INSTANCE.background(composer, 6)) > 0.5F) {
            return ComposeGraphicsReflectBridge.ColorKt_lerp_jxsXWHM(TIMESTAMP, ComposeGraphics.colorBlack(), 0.35F);
        }
        return TIMESTAMP;
    }

    public static final void renderSection(
            KeyboardLayoutStandard layoutStandard,
            Map conflictMap,
            List extraKeys,
            KeyboardInteractionState interactionState,
            Map boundsMap,
            Function1 onKeySelected,
            Modifier modifier,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(1148810435);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(layoutStandard.ordinal()) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= KeyboardKeyCapRenderer.dirtyObjectBit(composer, conflictMap, changed, 64, 32, 16);
        }
        if ((changed & 384) == 0) {
            dirty |= KeyboardKeyCapRenderer.dirtyObjectBit(composer, extraKeys, changed, 512, 256, 128);
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changedInstance(interactionState) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            dirty |= KeyboardKeyCapRenderer.dirtyObjectBit(composer, boundsMap, changed, 32768, 16384, 8192);
        }
        if ((changed & 196608) == 0) {
            dirty |= composer.changedInstance(onKeySelected) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            dirty |= 1572864;
        } else if ((changed & 1572864) == 0) {
            dirty |= composer.changed(modifier) ? 1048576 : 524288;
        }
        if (composer.shouldExecute((dirty & 599187) != 599186, dirty & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            List keycaps = KeyboardLayoutBuilder.INSTANCE.getKeycapsForLayout(layoutStandard);
            BoxWithConstraintsKt.BoxWithConstraints(
                    ComposeLayout.fillMaxWidth(modifier, 0.0F, 1),
                    null,
                    false,
                    (Function3) ComposableLambdaKt.rememberComposableLambda(
                            -1273790803,
                            true,
                            (Function3) (constraintsScope, innerComposer, innerChanged) -> renderBoardWithConstraints(
                                    extraKeys,
                                    conflictMap,
                                    interactionState,
                                    boundsMap,
                                    onKeySelected,
                                    keycaps,
                                    (BoxWithConstraintsScope) constraintsScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    3072,
                    6
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedMod = modifier;
            scope.updateScope((Function2) (c, n) -> {
                renderSection(
                        layoutStandard,
                        conflictMap,
                        extraKeys,
                        interactionState,
                        boundsMap,
                        onKeySelected,
                        capturedMod,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1),
                        defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static Unit renderBoardWithConstraints(
            List extraKeys,
            Map conflictMap,
            KeyboardInteractionState interactionState,
            Map boundsMap,
            Function1 onKeySelected,
            List keycaps,
            BoxWithConstraintsScope constraintsScope,
            Composer composer,
            int changed
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(constraintsScope) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            float maxWidth = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(constraintsScope);
            float unitDp = ComposeUnits.dpUnbox(
                    (Dp) ComparisonsKt.minOf(
                            ComposeUnits.dpBox(ComposeUnits.dp(maxWidth / 25.75F)),
                            ComposeUnits.dpBox(FACTOR)
                    )
            );
            float gapDp = ComposeUnits.dp(unitDp * 0.11F);
            Modifier outerMod = constraintsScope.align(Modifier.Companion, Alignment.Companion.getTopCenter());
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(unitDp * 0.35F)),
                    Alignment.Companion.getStart(),
                    composer,
                    0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, outerMod);
            Modifier boardMod = ComposeLayout.sizeWH(
                    Modifier.Companion,
                    ComposeUnits.dp(unitDp * 25.75F),
                    ComposeUnits.dp(unitDp * 6.25F)
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, boardMod);
            renderMouseSilhouette(unitDp, gapDp, composer, 0);
            composer.startReplaceGroup(-1895291979);
            float halfGap = ComposeUnits.dp(gapDp / 2.0F);
            for (Object item : keycaps) {
                VirtualKeyCap keyCap = (VirtualKeyCap) item;
                composer.startMovableGroup(883119244, keyCap.getKey());
                KeybindConflictSummary summary = (KeybindConflictSummary) conflictMap.get(keyCap.getKey());
                boolean clickInvalid = composer.changed(onKeySelected) | composer.changedInstance(keyCap);
                Object onClick = composer.rememberedValue();
                if (clickInvalid || onClick == Composer.Companion.getEmpty()) {
                    Function0 action = () -> {
                        onKeySelected.invoke(keyCap.getKey());
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(action);
                    onClick = action;
                }
                float xDp = ComposeUnits.dp(ComposeUnits.dp(unitDp * keyCap.getColumnOffset()) + halfGap);
                float yDp = ComposeUnits.dp(ComposeUnits.dp(unitDp * keyCap.getRowOffset()) + halfGap);
                float wDp = ComposeUnits.dp(ComposeUnits.dp(unitDp * keyCap.getWidthUnits()) - gapDp);
                float hDp = ComposeUnits.dp(ComposeUnits.dp(unitDp * keyCap.getHeightUnits()) - gapDp);
                Modifier capMod = ComposeLayout.sizeWH(
                        ComposeLayout.offsetDp(Modifier.Companion, xDp, yDp),
                        wDp,
                        hDp
                );
                KeyboardKeyCapRenderer.renderKeyCap(
                        keyCap,
                        unitDp,
                        summary,
                        interactionState,
                        boundsMap,
                        (Function0) onClick,
                        capMod,
                        0.0F,
                        composer,
                        VirtualKeyCap.STABILITY_FLAGS,
                        128
                );
                composer.endMovableGroup();
            }
            composer.endReplaceGroup();
            composer.endNode();
            if (!extraKeys.isEmpty()) {
                composer.startReplaceGroup(191807844);
                renderExtraKeysRow(
                        extraKeys,
                        unitDp,
                        gapDp,
                        conflictMap,
                        interactionState,
                        boundsMap,
                        onKeySelected,
                        composer,
                        0
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(191906827);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static void renderMouseSilhouette(float unitDp, float gapDp, Composer composer, int changed) {
        composer = composer.startRestartGroup(-881756007);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(unitDp) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(gapDp) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            float topRadius = ComposeUnits.dp(unitDp * 0.8F);
            float bottomRadius = ComposeUnits.dp(unitDp * 1.0F);
            boolean unitChanged = (dirty & 14) == 4;
            KeycapRoundedShape mouseShape = (KeycapRoundedShape) ComposeStateUtils.remember(
                    composer,
                    unitChanged,
                    () -> new KeycapRoundedShape(topRadius, topRadius, bottomRadius, bottomRadius, null)
            );
            float halfGap = ComposeUnits.dp(gapDp / 2.0F);
            float offsetX = ComposeUnits.dp(ComposeUnits.dp(unitDp * 23.5F) + halfGap);
            float offsetY = ComposeUnits.dp(ComposeUnits.dp(unitDp * 1.25F) + halfGap);
            float widthDp = ComposeUnits.dp(ComposeUnits.dp(unitDp * 2.25F) - gapDp);
            float heightDp = ComposeUnits.dp(ComposeUnits.dp(unitDp * 3.75F) - gapDp);
            Modifier mouseMod = ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                    ComposeLayout.sizeWH(
                                            ComposeLayout.offsetDp(Modifier.Companion, offsetX, offsetY),
                                            widthDp,
                                            heightDp
                                    ),
                                    mouseShape
                            ),
                            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.03F),
                            null,
                            2
                    ),
                    ComposeUnits.dp(1.0F),
                    ThemeColors.INSTANCE.divider(composer, 6),
                    mouseShape
            );
            BoxKt.Box(mouseMod, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderMouseSilhouette(unitDp, gapDp, (Composer) c, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    private static void renderExtraKeysRow(
            List extraKeys,
            float unitDp,
            float gapDp,
            Map conflictMap,
            KeyboardInteractionState interactionState,
            Map boundsMap,
            Function1 onKeySelected,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(1193046970);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | KeyboardKeyCapRenderer.dirtyObjectBit(composer, extraKeys, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(unitDp) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(gapDp) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= KeyboardKeyCapRenderer.dirtyObjectBit(composer, conflictMap, changed, 4096, 2048, 1024);
        }
        if ((changed & 24576) == 0) {
            dirty |= composer.changedInstance(interactionState) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            dirty |= KeyboardKeyCapRenderer.dirtyObjectBit(composer, boundsMap, changed, 262144, 131072, 65536);
        }
        if ((changed & 1572864) == 0) {
            dirty |= composer.changedInstance(onKeySelected) ? 1048576 : 524288;
        }
        if (composer.shouldExecute((dirty & 599187) != 599186, dirty & 1)) {
            boolean keysChanged = (dirty & 14) == 4 || (dirty & 8) != 0 && composer.changed(extraKeys);
            Object rememberedCaps = composer.rememberedValue();
            if (keysChanged || rememberedCaps == Composer.Companion.getEmpty()) {
                List<VirtualKeyCap> built = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(extraKeys, 10));
                for (Object item : extraKeys) {
                    Key key = (Key) item;
                    built.add(new VirtualKeyCap(key, 0.0F, 0.0F, new Keybind(key, 0, 2, null).getText()));
                }
                composer.updateRememberedValue(built);
                rememberedCaps = built;
            }
            List<?> extraCaps = (List<?>) rememberedCaps;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(gapDp),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, Modifier.Companion);
            NebulaUiPrimitives.renderSection(
                    "Other keys",
                    ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, 0.0F, ComposeUnits.dp(6.0F), 0.0F, 11),
                    composer,
                    54,
                    0
            );
            composer.startReplaceGroup(-519843444);
            for (Object item : extraCaps) {
                VirtualKeyCap keyCap = (VirtualKeyCap) item;
                composer.startMovableGroup(242160499, keyCap.getKey());
                KeybindConflictSummary summary = (KeybindConflictSummary) conflictMap.get(keyCap.getKey());
                boolean clickInvalid = (dirty & 3670016) == 1048576 | composer.changedInstance(keyCap);
                Object onClick = composer.rememberedValue();
                if (clickInvalid || onClick == Composer.Companion.getEmpty()) {
                    Function0 action = () -> {
                        onKeySelected.invoke(keyCap.getKey());
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(action);
                    onClick = action;
                }
                Modifier capMod = ComposeLayout.widthIn(
                        ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(unitDp - gapDp)),
                        ComposeUnits.dp(unitDp * 1.5F),
                        0.0F,
                        2
                );
                int childDirty = 12582912
                        | VirtualKeyCap.STABILITY_FLAGS
                        | 112 & dirty
                        | 7168 & dirty >> 3
                        | 57344 & dirty >> 3;
                KeyboardKeyCapRenderer.renderKeyCap(
                        keyCap,
                        unitDp,
                        summary,
                        interactionState,
                        boundsMap,
                        (Function0) onClick,
                        capMod,
                        ComposeUnits.dp(8.0F),
                        composer,
                        childDirty,
                        0
                );
                composer.endMovableGroup();
            }
            composer.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderExtraKeysRow(
                        extraKeys,
                        unitDp,
                        gapDp,
                        conflictMap,
                        interactionState,
                        boundsMap,
                        onKeySelected,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static final class StateData implements DisposableEffectResult {
        public final Map lookupMap;
        public final VirtualKeyCap clientClass;

        public StateData(Map lookupMap, VirtualKeyCap clientClass) {
            this.lookupMap = lookupMap;
            this.clientClass = clientClass;
        }

        @Override
        public void dispose() {
            this.lookupMap.remove(this.clientClass.getKey());
        }
    }
}
