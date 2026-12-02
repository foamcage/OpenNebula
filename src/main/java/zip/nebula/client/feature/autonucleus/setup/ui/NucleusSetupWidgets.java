package zip.nebula.client.feature.autonucleus.setup.ui;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.reflect.KFunction;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStatus;
import zip.nebula.client.feature.autonucleus.setup.AutoNucleusShareCodec;
import zip.nebula.client.feature.autonucleus.setup.LobbySetupFeature;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusSetupPanel;
import zip.nebula.client.feature.routes.editor.RouteEditorOverlayUi;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class NucleusSetupWidgets {

    private NucleusSetupWidgets() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderReadinessBadge(NucleusCrystalStatus status, Composer composer, int idx) {
        composer = composer.startRestartGroup(-1309882998);
        int dirty = resolveObjectDirtyFlags(composer, status, idx);
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            if (Objects.equals(status, NucleusCrystalStatus.Ready.INSTANCE)) {
                composer.startReplaceGroup(1348528224);
                Painter painter = ComposeImageResources.rememberIconPainter("check", composer, 6);
                Modifier iconModifier = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(12.0F));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    painter, "Ready", iconModifier, NucleusSetupPanel.timestamp, composer, 3504 | Painter.$stable, 0
                );
                composer.endReplaceGroup();
            } else if (status instanceof NucleusCrystalStatus.Approximate approximate) {
                composer.startReplaceGroup(-372137332);
                RouteEditorOverlayUi.renderSection(
                    "~ " + approximate.getText(), TextUnitKt.getSp(10.5), NucleusSetupPanel.secondaryTimestamp,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer, 432, 16
                );
                composer.endReplaceGroup();
            } else {
                if (!Objects.equals(status, NucleusCrystalStatus.NotFound.INSTANCE)) {
                    composer.startReplaceGroup(-372142021);
                    composer.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
                composer.startReplaceGroup(-372134459);
                RouteEditorOverlayUi.renderSection(
                    "not found", TextUnitKt.getSp(10.5), NucleusSetupPanel.altTimestamp,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer, 438, 16
                );
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                NucleusSetupWidgets.recomposeReadinessBadge(status, idx, (Composer) recomposeComposer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderCloseButton(Composer composer, int idx) {
        composer = composer.startRestartGroup(752650974);
        if (composer.shouldExecute(idx != 0, idx & 1)) {
            Object cachedSource = composer.rememberedValue();
            if (cachedSource == Composer.Companion.getEmpty()) {
                cachedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(cachedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedSource;
            State hoverState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);

            Modifier buttonModifier = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(20.0F));
            buttonModifier = ClipKt.clip(buttonModifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(5.0F)));
            long backgroundColor;
            if (isHovered(hoverState)) {
                composer.startReplaceGroup(1743091920);
                backgroundColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.1F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1743092873);
                composer.endReplaceGroup();
                backgroundColor = ComposeGraphics.colorTransparent();
            }
            buttonModifier = ComposeGraphics.backgroundDefault(buttonModifier, backgroundColor, null, 2);

            Object cachedCloseRef = composer.rememberedValue();
            if (cachedCloseRef == Composer.Companion.getEmpty()) {
                KFunction closeRef = new CloseRef(LobbySetupFeature.INSTANCE);
                composer.updateRememberedValue(closeRef);
                cachedCloseRef = closeRef;
            }
            Modifier clickableModifier = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(buttonModifier, interactionSource, null, false, null, null, (Function0) cachedCloseRef, 28),
                PointerIcon.Companion.getHand(), false, 2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, clickableModifier);
            Painter painter = ComposeImageResources.rememberIconPainter("x", composer, 6);
            long tintColor = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
            Modifier iconModifier = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(11.0F));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                painter, "Close the setup", iconModifier, tintColor, composer, 432 | Painter.$stable, 0
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                NucleusSetupWidgets.recomposeCloseButton(idx, (Composer) recomposeComposer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderDivider(Composer composer, int idx) {
        composer = composer.startRestartGroup(-690373959);
        if (composer.shouldExecute(idx != 0, idx & 1)) {
            Modifier padded = ComposeLayout.paddingHVDefault(Modifier.Companion, 0.0F, ComposeUnits.dp(5.0F), 1);
            Modifier fullWidth = ComposeLayout.fillMaxWidth(padded, 0.0F, 1);
            Modifier lineModifier = ComposeGraphics.backgroundDefault(
                ComposeLayout.height(fullWidth, ComposeUnits.dp(1.0F)),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.08F),
                null, 2
            );
            BoxKt.Box(lineModifier, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                NucleusSetupWidgets.recomposeDivider(idx, (Composer) recomposeComposer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static void renderSelectableRow(boolean selected, Function0 action, Function3 content, Composer composer, int idx) {
        composer = composer.startRestartGroup(-990833264);
        int dirty = resolveSelectableRowDirtyFlags(composer, selected, action, content, idx);
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            Object cachedSource = composer.rememberedValue();
            if (cachedSource == Composer.Companion.getEmpty()) {
                cachedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(cachedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedSource;
            State hoverState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            CompositionLocal accentLocal = MacroHudComponents.getCOMPOSITION_LOCAL();
            long accentColor = ComposeGraphics.colorUnbox((Color) composer.consume(accentLocal));
            Shape rowShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(7.0F));
            Modifier rowModifier = ClipKt.clip(
                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NucleusSetupPanel.altFactor),
                rowShape
            );
            long backgroundColor;
            if (selected) {
                composer.startReplaceGroup(1291993315);
                composer.endReplaceGroup();
                backgroundColor = ComposeGraphics.colorWithAlpha(accentColor, 0.14F);
            } else if (isHovered(hoverState)) {
                composer.startReplaceGroup(1291995651);
                backgroundColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.08F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1291997371);
                composer.endReplaceGroup();
                backgroundColor = ComposeGraphics.colorTransparent();
            }
            rowModifier = ComposeGraphics.backgroundDefault(rowModifier, backgroundColor, null, 2);
            long borderColor = selected ? ComposeGraphics.colorWithAlpha(accentColor, 0.4F) : ComposeGraphics.colorTransparent();
            rowModifier = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(
                    ComposeGraphics.border(rowModifier, ComposeUnits.dp(1.0F), borderColor, rowShape),
                    interactionSource, null, false, null, null, action, 28
                ),
                PointerIcon.Companion.getHand(), false, 2
            );
            Modifier paddedRow = ComposeLayout.paddingHVDefault(rowModifier, ComposeUnits.dp(6.0F), 0.0F, 2);
            int rowMask = 432 | (7168 & (dirty << 3));
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                spacing, centerVertically, composer, (14 & (rowMask >> 3)) | (112 & (rowMask >> 3))
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, paddedRow);
            content.invoke(RowScopeInstance.INSTANCE, composer, 6 | (112 & (rowMask >> 6)));
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                NucleusSetupWidgets.recomposeSelectableRow(
                    selected, action, content, idx, (Composer) recomposeComposer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderChipButton(String label, boolean active, Function0 action, Composer composer, int idx) {
        composer = composer.startRestartGroup(1972783171);
        int dirty = resolveChipDirtyFlags(composer, label, active, action, idx);
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            Object cachedSource = composer.rememberedValue();
            if (cachedSource == Composer.Companion.getEmpty()) {
                cachedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(cachedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedSource;
            State hoverState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            CompositionLocal accentLocal = MacroHudComponents.getCOMPOSITION_LOCAL();
            long accentColor = ComposeGraphics.colorUnbox((Color) composer.consume(accentLocal));
            long targetColor;
            if (active) {
                composer.startReplaceGroup(1764060174);
                composer.endReplaceGroup();
                targetColor = ComposeGraphics.colorWithAlpha(accentColor, isHovered(hoverState) ? 0.3F : 0.2F);
            } else {
                composer.startReplaceGroup(1764062864);
                targetColor = ComposeGraphics.colorWithAlpha(
                    ThemeColors.INSTANCE.overlay(composer, 6), isHovered(hoverState) ? 0.12F : 0.06F
                );
                composer.endReplaceGroup();
            }
            State animatedColor = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetColor, null, null, null, composer, 0, 14
            );
            Modifier chipModifier = ComposeLayout.height(Modifier.Companion, NucleusSetupPanel.auxFactor);
            chipModifier = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(chipModifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(5.0F))),
                        unboxAnimatedColor(animatedColor), null, 2
                    ),
                    interactionSource, null, false, null, null, action, 28
                ),
                PointerIcon.Companion.getHand(), false, 2
            );
            Modifier paddedChip = ComposeLayout.paddingHVDefault(chipModifier, ComposeUnits.dp(5.0F), 0.0F, 2);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, paddedChip);
            long textColor;
            if (active) {
                composer.startReplaceGroup(1372085987);
                composer.endReplaceGroup();
                textColor = accentColor;
            } else {
                composer.startReplaceGroup(1372086765);
                textColor = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
                composer.endReplaceGroup();
            }
            RouteEditorOverlayUi.renderSection(
                label, TextUnitKt.getSp(9.5), textColor,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer, 48 | (14 & dirty), 16
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                NucleusSetupWidgets.recomposeChipButton(
                    label, active, action, idx, (Composer) recomposeComposer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderActionFooter(NucleusRouteValidator validator, int selectedIndex, Composer composer, int changed) {
        composer = composer.startRestartGroup(1752726145);
        int dirty = resolveValidatorAndIndexDirtyFlags(composer, validator, selectedIndex, changed);
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            boolean zoneSelected = selectedIndex >= 0 && selectedIndex < validator.getStateList().size();
            Horizontal primarySpacing = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            int primaryRowFlags = (14 & (432 >> 3)) | (112 & (432 >> 3));
            MeasurePolicy primaryPolicy = RowKt.rowMeasurePolicy(primarySpacing, centerVertically, composer, primaryRowFlags);
            ComposeLayoutHelpers.beginLayoutNode(composer, primaryPolicy, Modifier.Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Modifier weightedModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Object cachedSetHere = composer.rememberedValue();
            if (cachedSetHere == Composer.Companion.getEmpty()) {
                KFunction setHereRef = new SetHereRef(LobbySetupFeature.INSTANCE);
                composer.updateRememberedValue(setHereRef);
                cachedSetHere = setHereRef;
            }
            RouteEditorOverlayUi.renderSectionAlt(
                "Set here", weightedModifier, "crosshair", false, false, zoneSelected,
                (Function0) cachedSetHere, composer, 390, 24
            );

            Modifier routeModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            boolean indexChanged = (dirty & 112) == 32;
            Object cachedRouteAction = composer.rememberedValue();
            if (indexChanged || cachedRouteAction == Composer.Companion.getEmpty()) {
                Function0 routeAction = () -> openRouteEditorForIndex(selectedIndex);
                composer.updateRememberedValue(routeAction);
                cachedRouteAction = routeAction;
            }
            RouteEditorOverlayUi.renderSectionAlt(
                "Route", routeModifier, "map-plus", false, false, false,
                (Function0) cachedRouteAction, composer, 390, 56
            );

            Modifier startModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            boolean canStart = validator.isReadyPrimary();
            Object cachedStart = composer.rememberedValue();
            if (cachedStart == Composer.Companion.getEmpty()) {
                KFunction startRef = new StartRef(LobbySetupFeature.INSTANCE);
                composer.updateRememberedValue(startRef);
                cachedStart = startRef;
            }
            RouteEditorOverlayUi.renderSectionAlt(
                "Start", startModifier, "power", true, false, canStart,
                (Function0) cachedStart, composer, 3462, 16
            );
            composer.endNode();

            Horizontal secondarySpacing = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
            Modifier secondaryRowModifier = ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, ComposeUnits.dp(4.0F), 0.0F, 0.0F, 13);
            int secondaryRowFlags = (14 & (54 >> 3)) | (112 & (54 >> 3));
            MeasurePolicy secondaryPolicy = RowKt.rowMeasurePolicy(
                secondarySpacing, Alignment.Companion.getTop(), composer, secondaryRowFlags
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, secondaryPolicy, secondaryRowModifier);
            RowScope secondaryScope = RowScopeInstance.INSTANCE;

            Modifier exportModifier = ComposeLayout.rowWeight(secondaryScope, Modifier.Companion, 1.0F, false, 2);
            Object cachedExport = composer.rememberedValue();
            if (cachedExport == Composer.Companion.getEmpty()) {
                Function0 exportAction = NucleusSetupWidgets::exportSetupShareCode;
                composer.updateRememberedValue(exportAction);
                cachedExport = exportAction;
            }
            RouteEditorOverlayUi.renderSectionAlt(
                "Export", exportModifier, "upload", false, false, false,
                (Function0) cachedExport, composer, 390, 56
            );

            Modifier importModifier = ComposeLayout.rowWeight(secondaryScope, Modifier.Companion, 1.0F, false, 2);
            Object cachedImport = composer.rememberedValue();
            if (cachedImport == Composer.Companion.getEmpty()) {
                Function0 importAction = NucleusSetupWidgets::importSetupShareCode;
                composer.updateRememberedValue(importAction);
                cachedImport = importAction;
            }
            RouteEditorOverlayUi.renderSectionAlt(
                "Import", importModifier, "download", false, false, false,
                (Function0) cachedImport, composer, 390, 56
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                NucleusSetupWidgets.recomposeActionFooter(
                    validator, selectedIndex, changed, (Composer) recomposeComposer, ((Number) number).intValue()
                )
            );
        }
    }

    private static Unit openRouteEditorForIndex(int selectedIndex) {
        LobbySetupFeature.INSTANCE.setCountAlt(selectedIndex);
        return Unit.INSTANCE;
    }

    private static Unit exportSetupShareCode() {
        AutoNucleusShareCodec.INSTANCE.updateShareCodec();
        return Unit.INSTANCE;
    }

    private static Unit importSetupShareCode() {
        AutoNucleusShareCodec.INSTANCE.updateShareCodecSecondary();
        return Unit.INSTANCE;
    }

    public static int resolveObjectDirtyFlags(Composer composer, Object value, int changed) {
        if ((changed & 6) != 0) {
            return changed;
        }
        boolean valueChanged;
        if ((changed & 8) == 0) {
            valueChanged = composer.changed(value);
        } else {
            valueChanged = composer.changedInstance(value);
        }
        return changed | (valueChanged ? 4 : 2);
    }

    public static int resolveValidatorAndIndexDirtyFlags(Composer composer, NucleusRouteValidator validator, int idx, int changed) {
        int dirty = resolveObjectDirtyFlags(composer, validator, changed);
        if ((changed & 48) == 0) {
            dirty |= composer.changed(idx) ? 32 : 16;
        }
        return dirty;
    }

    private static int resolveSelectableRowDirtyFlags(
        Composer composer, boolean selected, Function0 action, Function3 content, int changed
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty |= composer.changed(selected) ? 4 : 2;
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(action) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(content) ? 256 : 128;
        }
        return dirty;
    }

    private static int resolveChipDirtyFlags(
        Composer composer, String label, boolean active, Function0 action, int changed
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty |= composer.changed(label) ? 4 : 2;
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(active) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(action) ? 256 : 128;
        }
        return dirty;
    }

    private static boolean isHovered(State state) {
        return (Boolean) state.getValue();
    }

    private static long unboxAnimatedColor(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static Unit recomposeReadinessBadge(NucleusCrystalStatus status, int idx, Composer composer, int changed) {
        renderReadinessBadge(status, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeCloseButton(int idx, Composer composer, int changed) {
        renderCloseButton(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeDivider(int idx, Composer composer, int changed) {
        renderDivider(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeSelectableRow(
        boolean selected, Function0 action, Function3 content, int idx, Composer composer, int changed
    ) {
        renderSelectableRow(selected, action, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeChipButton(String label, boolean active, Function0 action, int idx, Composer composer, int changed) {
        renderChipButton(label, active, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeActionFooter(
        NucleusRouteValidator validator, int selectedIndex, int originalChanged, Composer composer, int changed
    ) {
        renderActionFooter(validator, selectedIndex, composer, RecomposeScopeImplKt.updateChangedFlags(originalChanged | 1));
        return Unit.INSTANCE;
    }

    public static final class StartRef extends FunctionReferenceImpl implements Function0 {

        public StartRef(Object receiver) {
            super(0, receiver, LobbySetupFeature.class, "start", "start()V", 0);
        }

        public final void updateStartRef() {
            ((LobbySetupFeature) this.receiver).updateLobbySetupExtra();
        }

        @Override
        public Object invoke() {
            this.updateStartRef();
            return Unit.INSTANCE;
        }
    }

    public static final class CloseRef extends FunctionReferenceImpl implements Function0 {

        public CloseRef(Object receiver) {
            super(0, receiver, LobbySetupFeature.class, "close", "close()V", 0);
        }

        public final void updateCloseRef() {
            ((LobbySetupFeature) this.receiver).updateLobbySetupSecondary();
        }

        @Override
        public Object invoke() {
            this.updateCloseRef();
            return Unit.INSTANCE;
        }
    }

    public static final class SetHereRef extends FunctionReferenceImpl implements Function0 {

        public SetHereRef(Object receiver) {
            super(0, receiver, LobbySetupFeature.class, "setHere", "setHere()V", 0);
        }

        public final void updateHereRef() {
            ((LobbySetupFeature) this.receiver).updateLobbySetupFallback();
        }

        @Override
        public Object invoke() {
            this.updateHereRef();
            return Unit.INSTANCE;
        }
    }
}
