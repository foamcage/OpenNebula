package zip.nebula.client.feature.autonucleus.setup.ui;

import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.setup.LobbySetupFeature;
import zip.nebula.client.feature.autonucleus.setup.NucleusLeg;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteLabelHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusSetupPanel;
import zip.nebula.client.feature.autonucleus.setup.NucleusTravelMode;
import zip.nebula.client.feature.autonucleus.temple.TempleSkipController;
import zip.nebula.client.feature.routes.editor.RouteEditorOverlayUi;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;

public final class NucleusSetupZoneRows {

    private NucleusSetupZoneRows() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderZoneSection(
        NucleusRouteValidator validator,
        CrystalZoneState zoneState,
        int zoneIndex,
        boolean selected,
        boolean compactMode,
        Composer composer,
        int changed
    ) {
        composer = composer.startRestartGroup(1589214771);
        int dirty = resolveZoneSectionDirtyFlags(composer, validator, zoneState, zoneIndex, selected, compactMode, changed);
        if (composer.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            CompositionLocal densityLocal = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) composer.consume(densityLocal);
            float rowStepPx = ComposeUnits.densityToPx(density, NucleusSetupPanel.extraFactor);

            boolean indexChanged = (dirty & 896) == 256;
            Object cachedSelect = composer.rememberedValue();
            if (indexChanged || cachedSelect == Composer.Companion.getEmpty()) {
                Function0 selectAction = () -> selectZoneIndex(zoneIndex);
                composer.updateRememberedValue(selectAction);
                cachedSelect = selectAction;
            }

            Function3 headerContent = (rowScope, innerComposer, number) -> NucleusSetupZoneRows.renderZoneHeaderRow(
                compactMode,
                validator,
                zoneState,
                rowStepPx,
                zoneIndex,
                (RowScope) rowScope,
                (Composer) innerComposer,
                ((Number) number).intValue()
            );
            NucleusSetupWidgets.renderSelectableRow(
                selected,
                (Function0) cachedSelect,
                ComposableLambdaKt.rememberComposableLambda(256842874, true, headerContent, composer, 54),
                composer,
                384 | (14 & (dirty >> 9))
            );

            if (!compactMode) {
                composer.startReplaceGroup(-1772876440);
                renderLegRow(
                    validator,
                    zoneIndex,
                    composer,
                    NucleusRouteValidator.COMPOSE_STABILITY | (14 & dirty) | (112 & (dirty >> 3))
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(875425391);
                composer.endReplaceGroup();
            }

            if (!compactMode
                && zoneState.getZone() == NucleusCrystalStage.JUNGLE_TEMPLE
                && AutoNucleusFeature.INSTANCE.getTempleSkip()) {
                composer.startReplaceGroup(-1772872542);
                renderTempleSkipRow(validator, composer, NucleusRouteValidator.COMPOSE_STABILITY | (14 & dirty));
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(875540463);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                NucleusSetupZoneRows.recomposeZoneSection(
                    validator,
                    zoneState,
                    zoneIndex,
                    selected,
                    compactMode,
                    changed,
                    (Composer) recomposeComposer,
                    ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderZoneHeaderRow(
        boolean compactMode,
        NucleusRouteValidator validator,
        CrystalZoneState zoneState,
        float rowStepPx,
        int zoneIndex,
        RowScope rowScope,
        Composer composer,
        int changed
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty |= composer.changed(rowScope) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            Modifier badgeBase = ComposeGraphics.backgroundDefault(
                ClipKt.clip(
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(16.0F)),
                    RoundedCornerShapeKt.getCircleShape()
                ),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.1F),
                null,
                2
            );
            Modifier dragModifier;
            if (compactMode) {
                composer.startReplaceGroup(2012875138);
                composer.endReplaceGroup();
                dragModifier = Modifier.Companion;
            } else {
                composer.startReplaceGroup(2012886488);
                Modifier pointerModifier = ComposeInteraction.pointerHoverIcon(
                    Modifier.Companion,
                    PointerIcon.Companion.getHand(),
                    false,
                    2
                );
                Object[] pointerKeys = new Object[] { validator, zoneState.getZone(), rowStepPx };
                boolean handlerChanged = composer.changedInstance(validator)
                    | composer.changed(rowStepPx)
                    | composer.changedInstance(zoneState);
                Object cachedHandler = composer.rememberedValue();
                if (handlerChanged || cachedHandler == Composer.Companion.getEmpty()) {
                    PointerInputEventHandler dragHandler = new NucleusSetupPanel.StateSnapshot(validator, rowStepPx, zoneState);
                    composer.updateRememberedValue(dragHandler);
                    cachedHandler = dragHandler;
                }
                dragModifier = SuspendingPointerInputFilterKt.pointerInput(
                    pointerModifier,
                    pointerKeys,
                    (PointerInputEventHandler) cachedHandler
                );
                composer.endReplaceGroup();
            }
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, badgeBase.then(dragModifier));
            RouteEditorOverlayUi.renderSection(
                String.valueOf(zoneIndex + 1),
                TextUnitKt.getSp(9.5),
                ThemeColors.INSTANCE.hudTextSecondary(composer, 6),
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                null,
                composer,
                48,
                16
            );
            composer.endNode();

            boolean invalidOrder = validator.isReady() && NucleusSetupPanel.entries.contains(zoneState.getZone());
            long labelColor;
            if (invalidOrder) {
                composer.startReplaceGroup(2012939873);
                composer.endReplaceGroup();
                labelColor = NucleusSetupPanel.altTimestamp;
            } else {
                composer.startReplaceGroup(2012940680);
                labelColor = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                composer.endReplaceGroup();
            }
            RouteEditorOverlayUi.renderSection(
                zoneState.getZone().getLabel(),
                TextUnitKt.getSp(12),
                labelColor,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                composer,
                48,
                0
            );
            NucleusSetupWidgets.renderReadinessBadge(zoneState.getReadinessStatus(), composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderTempleSkipRow(NucleusRouteValidator validator, Composer composer, int idx) {
        composer = composer.startRestartGroup(-2077574468);
        int dirty = NucleusSetupWidgets.resolveObjectDirtyFlags(composer, validator, idx);
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(4.0F));
            Modifier rowHeight = ComposeLayout.height(Modifier.Companion, NucleusSetupPanel.fallbackFactor);
            Modifier rowModifier = ComposeLayout.paddingLTRB(rowHeight, ComposeUnits.dp(28.0F), 0.0F, 0.0F, 0.0F, 14);
            int rowFlags = (14 & (438 >> 3)) | (112 & (438 >> 3));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(spacing, centerVertically, composer, rowFlags);
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowModifier);
            RouteEditorOverlayUi.renderSection(
                "skip",
                TextUnitKt.getSp(10),
                ThemeColors.INSTANCE.hudTextMuted(composer, 6),
                null,
                null,
                composer,
                54,
                24
            );
            RouteEditorOverlayUi.renderSection(
                "\u00b7",
                TextUnitKt.getSp(10),
                ThemeColors.INSTANCE.hudTextMuted(composer, 6),
                null,
                null,
                composer,
                54,
                24
            );
            composer.startReplaceGroup(2125898830);
            for (Object item : TempleSkipController.FirstKind.getEntries()) {
                TempleSkipController.FirstKind skipPoint = (TempleSkipController.FirstKind) item;
                boolean isSet = validator.getUiStatePrimary().containsKey(skipPoint);
                boolean ordinalChanged = composer.changed(skipPoint.ordinal());
                Object remembered = ComposeStateUtils.remember(
                    composer, ordinalChanged, () -> (Function0) () -> assignSkipPoint(skipPoint)
                );
                NucleusSetupWidgets.renderChipButton(skipPoint.getText(), isSet, (Function0) remembered, composer, 0);
            }
            composer.endReplaceGroup();
            if (validator.getUiStatePrimary().isEmpty()) {
                composer.startReplaceGroup(1478610538);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(2125905050);
                boolean validatorChanged = (dirty & 14) == 4
                    || ((dirty & 8) != 0 && composer.changedInstance(validator));
                Object cachedReset = composer.rememberedValue();
                if (validatorChanged || cachedReset == Composer.Companion.getEmpty()) {
                    Function0 resetAction = () -> clearSkipPoints(validator);
                    composer.updateRememberedValue(resetAction);
                    cachedReset = resetAction;
                }
                NucleusSetupWidgets.renderChipButton("Reset", false, (Function0) cachedReset, composer, 54);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                NucleusSetupZoneRows.recomposeTempleSkipRow(validator, idx, (Composer) recomposeComposer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderLegRow(NucleusRouteValidator validator, int legIndex, Composer composer, int changed) {
        composer = composer.startRestartGroup(-155580948);
        int dirty = NucleusSetupWidgets.resolveValidatorAndIndexDirtyFlags(composer, validator, legIndex, changed);
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            NucleusLeg leg = validator.resolveLegForCount(legIndex);
            boolean firstLeg = legIndex == 0;
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(4.0F));
            Modifier rowHeight = ComposeLayout.height(Modifier.Companion, NucleusSetupPanel.fallbackFactor);
            Modifier rowModifier = ComposeLayout.paddingLTRB(rowHeight, ComposeUnits.dp(28.0F), 0.0F, 0.0F, 0.0F, 14);
            int rowFlags = (14 & (438 >> 3)) | (112 & (438 >> 3));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(spacing, centerVertically, composer, rowFlags);
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowModifier);
            String startLabel = resolveLegStartLabel(validator, leg, legIndex);
            if (firstLeg) {
                composer.startReplaceGroup(-1008877828);
                RouteEditorOverlayUi.renderSection(
                    startLabel,
                    TextUnitKt.getSp(10),
                    ThemeColors.INSTANCE.hudTextMuted(composer, 6),
                    null,
                    null,
                    composer,
                    48,
                    24
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1008875953);
                boolean indexChanged = (dirty & 112) == 32;
                Object cachedToggle = composer.rememberedValue();
                if (indexChanged || cachedToggle == Composer.Companion.getEmpty()) {
                    Function0 toggleAction = () -> toggleLegStartMode(legIndex);
                    composer.updateRememberedValue(toggleAction);
                    cachedToggle = toggleAction;
                }
                NucleusSetupWidgets.renderChipButton(startLabel, false, (Function0) cachedToggle, composer, 48);
                composer.endReplaceGroup();
            }
            RouteEditorOverlayUi.renderSection(
                "\u00b7",
                TextUnitKt.getSp(10),
                ThemeColors.INSTANCE.hudTextMuted(composer, 6),
                null,
                null,
                composer,
                54,
                24
            );
            String travelLabel = NucleusRouteLabelHelper.resolveText(leg.getTravel());
            boolean indexChanged = (dirty & 112) == 32;
            Object cachedRouteClick = composer.rememberedValue();
            if (indexChanged || cachedRouteClick == Composer.Companion.getEmpty()) {
                Function0 routeClickAction = () -> clickLegTravel(legIndex);
                composer.updateRememberedValue(routeClickAction);
                cachedRouteClick = routeClickAction;
            }
            NucleusSetupWidgets.renderChipButton(travelLabel, true, (Function0) cachedRouteClick, composer, 48);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                NucleusSetupZoneRows.recomposeLegRow(
                    validator,
                    legIndex,
                    changed,
                    (Composer) recomposeComposer,
                    ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderReturnSection(NucleusRouteValidator validator, boolean selected, Composer composer, int idx) {
        composer = composer.startRestartGroup(-1950538769);
        int dirty = resolveValidatorAndBooleanDirtyFlags(composer, validator, selected, idx);
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            boolean validatorChanged = (dirty & 14) == 4
                || ((dirty & 8) != 0 && composer.changedInstance(validator));
            Object cachedSelect = composer.rememberedValue();
            if (validatorChanged || cachedSelect == Composer.Companion.getEmpty()) {
                Function0 selectReturn = () -> selectZoneIndex(validator.getStateList().size());
                composer.updateRememberedValue(selectReturn);
                cachedSelect = selectReturn;
            }
            NucleusSetupWidgets.renderSelectableRow(
                selected,
                (Function0) cachedSelect,
                ReturnToNucleusLabel.INSTANCE.getComposableContent(),
                composer,
                384 | (14 & (dirty >> 3))
            );
            renderLegRow(
                validator,
                validator.getStateList().size(),
                composer,
                NucleusRouteValidator.COMPOSE_STABILITY | (14 & dirty)
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                NucleusSetupZoneRows.recomposeReturnSection(
                    validator,
                    selected,
                    idx,
                    (Composer) recomposeComposer,
                    ((Number) number).intValue()
                )
            );
        }
    }

    private static String resolveLegStartLabel(NucleusRouteValidator validator, NucleusLeg leg, int legIndex) {
        if (leg.getStart() != NucleusTravelMode.NUCLEUS) {
            return "direct";
        }
        return legIndex == validator.getStateList().size() ? "/warp nucleus" : "from Nucleus";
    }

    private static Unit selectZoneIndex(int index) {
        LobbySetupFeature.INSTANCE.setMutableInt(index);
        return Unit.INSTANCE;
    }

    private static Unit assignSkipPoint(TempleSkipController.FirstKind skipPoint) {
        LobbySetupFeature.INSTANCE.setEntry(skipPoint);
        return Unit.INSTANCE;
    }

    private static Unit clearSkipPoints(NucleusRouteValidator validator) {
        validator.setUiStatePrimary(MapsKt.emptyMap());
        return Unit.INSTANCE;
    }

    private static Unit toggleLegStartMode(int legIndex) {
        LobbySetupFeature.INSTANCE.setCountSecondary(legIndex);
        return Unit.INSTANCE;
    }

    private static Unit clickLegTravel(int legIndex) {
        LobbySetupFeature.INSTANCE.setCount(legIndex);
        return Unit.INSTANCE;
    }

    private static int resolveZoneSectionDirtyFlags(
        Composer composer,
        NucleusRouteValidator validator,
        CrystalZoneState zoneState,
        int zoneIndex,
        boolean selected,
        boolean compactMode,
        int changed
    ) {
        int dirty = NucleusSetupWidgets.resolveObjectDirtyFlags(composer, validator, changed);
        if ((changed & 48) == 0) {
            boolean stateChanged;
            if ((changed & 64) == 0) {
                stateChanged = composer.changed(zoneState);
            } else {
                stateChanged = composer.changedInstance(zoneState);
            }
            dirty |= stateChanged ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(zoneIndex) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changed(selected) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            dirty |= composer.changed(compactMode) ? 16384 : 8192;
        }
        return dirty;
    }

    private static int resolveValidatorAndBooleanDirtyFlags(
        Composer composer,
        NucleusRouteValidator validator,
        boolean flag,
        int changed
    ) {
        int dirty = NucleusSetupWidgets.resolveObjectDirtyFlags(composer, validator, changed);
        if ((changed & 48) == 0) {
            dirty |= composer.changed(flag) ? 32 : 16;
        }
        return dirty;
    }

    public static Unit recomposeZoneSection(
        NucleusRouteValidator validator,
        CrystalZoneState zoneState,
        int zoneIndex,
        boolean selected,
        boolean compactMode,
        int originalChanged,
        Composer composer,
        int changed
    ) {
        renderZoneSection(
            validator,
            zoneState,
            zoneIndex,
            selected,
            compactMode,
            composer,
            RecomposeScopeImplKt.updateChangedFlags(originalChanged | 1)
        );
        return Unit.INSTANCE;
    }

    public static Unit recomposeTempleSkipRow(NucleusRouteValidator validator, int idx, Composer composer, int changed) {
        renderTempleSkipRow(validator, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeLegRow(
        NucleusRouteValidator validator,
        int legIndex,
        int originalChanged,
        Composer composer,
        int changed
    ) {
        renderLegRow(validator, legIndex, composer, RecomposeScopeImplKt.updateChangedFlags(originalChanged | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeReturnSection(
        NucleusRouteValidator validator,
        boolean selected,
        int idx,
        Composer composer,
        int changed
    ) {
        renderReturnSection(validator, selected, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final class ReturnToNucleusLabel {

        public static final ReturnToNucleusLabel INSTANCE = new ReturnToNucleusLabel();
        public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(
            1034954870,
            false,
            (Function3) (rowScope, composer, number) -> ReturnToNucleusLabel.renderPanel(
                (RowScope) rowScope,
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public final Function3 getComposableContent() {
            return composableContent;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderPanel(RowScope rowScope, Composer composer, int idx) {
            int dirty = idx;
            if ((idx & 6) == 0) {
                dirty |= composer.changed(rowScope) ? 4 : 2;
            }
            if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
                BoxKt.Box(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(16.0F)), composer, 6);
                RouteEditorOverlayUi.renderSection(
                    "Back to Nucleus",
                    TextUnitKt.getSp(12),
                    ThemeColors.INSTANCE.hudTextPrimary(composer, 6),
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    composer,
                    54,
                    0
                );
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
