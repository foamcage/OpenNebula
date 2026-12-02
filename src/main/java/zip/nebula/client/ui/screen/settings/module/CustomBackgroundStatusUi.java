package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.CustomBackgroundManager;
import zip.nebula.client.ui.screen.settings.CustomBackgroundSettingsUi;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class CustomBackgroundStatusUi {

    private CustomBackgroundStatusUi() {
    }

    private static int dirtyContractBit(Composer composer, CustomBackgroundManager.Contract contract, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(contract) : composer.changedInstance(contract);
        return changed ? 4 : 2;
    }

    private static float readFloatState(State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    private static CustomBackgroundManager.Contract resolveVisibleContract(CustomBackgroundManager.Contract contract) {
        if (contract instanceof CustomBackgroundManager.Contract.Failed) {
            return contract;
        }
        if (Objects.equals(contract, CustomBackgroundManager.Contract.Loading.INSTANCE)) {
            return contract;
        }
        return null;
    }

    private static String resolveStatusMessage(CustomBackgroundManager.Contract.Failed failed) {
        if (failed != null && failed.getMessage() != null) {
            return failed.getMessage();
        }
        return "Loading background...";
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderStatusSection(CustomBackgroundManager.Contract contract, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1512119934);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyContractBit(composer2, contract, idx);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            CustomBackgroundManager.Contract visibleContract = resolveVisibleContract(contract);
            Function3 statusContent = ComposableLambdaKt.rememberComposableLambda(
                    -1280930650,
                    true,
                    (Function3) (scope, c, num) -> renderStatusRowContent(
                            visibleContract, (AnimatedVisibilityScope) scope, (Composer) c, ((Number) num).intValue()
                    ),
                    composer2,
                    54
            );
            AnimatedVisibilityKt.AnimatedVisibility(
                    visibleContract != null,
                    null,
                    ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(
                            null, null, false, null, 15, null
                    ).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
                    ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(
                            null, null, false, null, 15, null
                    ).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)),
                    null,
                    statusContent,
                    composer2,
                    200064,
                    18
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> CustomBackgroundSettingsUi.renderContentExtra(
                            contract, idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderStatusRowContent(
            CustomBackgroundManager.Contract contract,
            AnimatedVisibilityScope animatedVisibilityScope,
            Composer composer,
            int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            MutableState cachedContractState = (MutableState) ComposeStateUtils.remember(
                    composer, () -> ComposeStateUtils.mutableStateOf(contract)
            );
            if (contract != null) {
                cachedContractState.setValue(contract);
            }
            CustomBackgroundManager.Contract activeContract =
                    (CustomBackgroundManager.Contract) cachedContractState.getValue();
            CustomBackgroundManager.Contract.Failed failed =
                    activeContract instanceof CustomBackgroundManager.Contract.Failed f ? f : null;

            long statusColor;
            if (failed != null) {
                composer.startReplaceGroup(1681267916);
                statusColor = ThemeColors.INSTANCE.error(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1681268691);
                statusColor = ThemeColors.INSTANCE.onSurface(composer, 6);
                composer.endReplaceGroup();
            }

            float alpha;
            if (failed == null) {
                composer.startReplaceGroup(579781174);
                InfiniteTransition infiniteTransition =
                        InfiniteTransitionKt.rememberInfiniteTransition(null, composer, 0, 1);
                State animatedAlpha = InfiniteTransitionKt.animateFloat(
                        infiniteTransition,
                        1.0F,
                        0.4F,
                        ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(
                                ComposeInteraction.tween(600, 0, null, 6), RepeatMode.Reverse, 0L, 4, null
                        ),
                        null,
                        composer,
                        432 | InfiniteTransition.$stable | (InfiniteRepeatableSpec.$stable << 9),
                        8
                );
                alpha = readFloatState(animatedAlpha);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1645330680);
                composer.endReplaceGroup();
                alpha = 1.0F;
            }

            boolean alphaChanged = composer.changed(alpha);
            Object rememberedLayerBlock = composer.rememberedValue();
            if (alphaChanged || rememberedLayerBlock == Composer.Companion.getEmpty()) {
                rememberedLayerBlock = (Function1) (layer -> CustomBackgroundSettingsUi.resolveFactor(
                        alpha, (GraphicsLayerScope) layer
                ));
                composer.updateRememberedValue(rememberedLayerBlock);
            }
            Modifier rowModifier = GraphicsLayerModifierKt.graphicsLayer(
                    Modifier.Companion, (Function1) rememberedLayerBlock
            );
            MeasurePolicy statusRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, statusRowPolicy, rowModifier);
            Painter iconPainter = ComposeImageResources.rememberIconPainter(
                    failed != null ? "alert-triangle" : "refresh-cw", composer, 0
            );
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    iconPainter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(12.0F)),
                    statusColor, composer, 432 | Painter.$stable, 0
            );
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    resolveStatusMessage(failed), null, statusColor, null, TextUnitKt.getSp(11), null, null, null,
                    0L, null, null, TextUnitKt.getSp(14), ComposeGraphics.textOverflowEllipsis(), false, 2, 0,
                    null, bodyStyle, composer, 24576, 25008, 108522
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static void renderSettingRow(
            String str, String str2, Function2 block, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(-208641608);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(block) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier rowModifier = ComposeLayout.paddingHV(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(16.0F), ComposeUnits.dp(10.0F)
            );
            Horizontal spacing = ComposeLayout.spacedBy(ComposeUnits.dp(12.0F));
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                    spacing, Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, rowModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            renderSettingTextColumn(
                    str, str2, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    composer2, (14 & index) | (112 & index), 0
            );
            block.invoke(composer2, 14 & (index >> 6));
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> CustomBackgroundSettingsUi.renderContent(
                            str, str2, block, idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSettingTextColumn(
            String str, String str2, Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(335434500);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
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
            Vertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(1.0F));
            int colFlags = 48 | (14 & (index >> 6));
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(
                    spacing, Alignment.Companion.getStart(), composer2,
                    (14 & (colFlags >> 3)) | (112 & (colFlags >> 3))
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str, null, ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(13),
                    null, null, null, 0L, null, null, TextUnitKt.getSp(17), 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576 | (14 & index), 48, 129002
            );
            long subColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str2, null, subColor, null, TextUnitKt.getSp(11), null, null, null, 0L, null, null,
                    TextUnitKt.getSp(14), 0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2, 24576 | (14 & (index >> 3)), 48, 129002
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope(
                    (composer, number) -> CustomBackgroundSettingsUi.renderContent(
                            str, str2, capturedModifier, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }
}
