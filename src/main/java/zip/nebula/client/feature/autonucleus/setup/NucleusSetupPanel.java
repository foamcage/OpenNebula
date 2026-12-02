package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.foundation.gestures.DragGestureDetectorKt;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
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
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Ref.FloatRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPedestalType;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStatus;
import zip.nebula.client.feature.autonucleus.setup.ui.NucleusSetupWidgets;
import zip.nebula.client.feature.autonucleus.setup.ui.NucleusSetupZoneRows;
import zip.nebula.client.feature.routes.editor.RouteEditorOverlayUi;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NucleusSetupPanel {

    public static final float factor;

    public static final float secondaryFactor;

    public static final float altFactor;

    public static final float fallbackFactor;

    public static final float extraFactor;

    public static final float auxFactor;

    public static final long timestamp = ColorKt.Color(4283215696L);

    public static final long secondaryTimestamp = ColorKt.Color(4293240139L);

    public static final long altTimestamp = ColorKt.Color(4294923605L);

    public static final Set entries;

    static {
        factor = ComposeUnits.dp(280.0F);
        secondaryFactor = ComposeUnits.dp(210.0F);
        altFactor = ComposeUnits.dp(22.0F);
        fallbackFactor = ComposeUnits.dp(16.0F);
        extraFactor = ComposeUnits.dp(altFactor + fallbackFactor + 0.0F);
        auxFactor = ComposeUnits.dp(16.0F);
        entries = SetsKt.setOf(new NucleusCrystalStage[] {
            NucleusCrystalStage.KING_YOLKAR,
            NucleusCrystalStage.GOBLIN_QUEENS_DEN
        });
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderContent(Composer composer, int idx) {
        composer = composer.startRestartGroup(-754126335);
        if (composer.shouldExecute(idx != 0, idx & 1)) {
            CompositionLocal editModeLocal = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            boolean editMode = (Boolean) composer.consume(editModeLocal);
            NucleusRouteValidator validator;
            if (editMode) {
                composer.startReplaceGroup(796374470);
                Object cachedPreview = composer.rememberedValue();
                if (cachedPreview == Composer.Companion.getEmpty()) {
                    cachedPreview = resolveMini();
                    composer.updateRememberedValue(cachedPreview);
                }
                validator = (NucleusRouteValidator) cachedPreview;
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(796407237);
                validator = LobbySetupFeature.INSTANCE.getUiState();
                if (validator == null) {
                    composer.endReplaceGroup();
                    ScopeUpdateScope earlyScope = composer.endRestartGroup();
                    if (earlyScope != null) {
                        earlyScope.updateScope((Function2) (recomposeComposer, number) ->
                            NucleusSetupPanel.renderPanelExtra(idx, (Composer) recomposeComposer, ((Number) number).intValue())
                        );
                    }
                    return;
                }
                composer.endReplaceGroup();
            }

            NucleusRouteValidator activeValidator = validator;
            int selectedIndex = editMode ? 2 : LobbySetupFeature.INSTANCE.getMutableInt();
            boolean compactMode = !editMode && !LobbySetupFeature.INSTANCE.isAltUi();
            int readyCount = countReadyZones(activeValidator);
            int approximateCount = countApproximateZones(activeValidator);

            Function3 containerBody = (boxScope, innerComposer, number) -> NucleusSetupPanel.renderContentSecondary(
                compactMode,
                activeValidator,
                readyCount,
                approximateCount,
                selectedIndex,
                editMode,
                (BoxScope) boxScope,
                (Composer) innerComposer,
                ((Number) number).intValue()
            );
            HudResizeLayout.hudResizeContainer(
                null,
                null,
                ComposableLambdaKt.rememberComposableLambda(-1401692311, true, containerBody, composer, 54),
                composer,
                384,
                3
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                NucleusSetupPanel.renderPanelSecondary(idx, (Composer) recomposeComposer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentSecondary(
        boolean compactMode,
        NucleusRouteValidator validator,
        int readyCount,
        int approximateCount,
        int selectedIndex,
        boolean editMode,
        BoxScope boxScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            float panelWidth = compactMode ? secondaryFactor : factor;
            Function3 sectionBody = (innerBoxScope, innerComposer, number) -> NucleusSetupPanel.renderContent(
                compactMode,
                validator,
                readyCount,
                approximateCount,
                selectedIndex,
                editMode,
                (BoxScope) innerBoxScope,
                (Composer) innerComposer,
                ((Number) number).intValue()
            );
            MacroHudComponents.renderSection(
                ComposeLayout.width(Modifier.Companion, panelWidth),
                0.0F,
                0.0F,
                ComposableLambdaKt.rememberComposableLambda(184474165, true, sectionBody, composer, 54),
                composer,
                3072,
                6
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(
        boolean compactMode,
        NucleusRouteValidator validator,
        int readyCount,
        int approximateCount,
        int selectedIndex,
        boolean editMode,
        BoxScope boxScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            float paddingDp = compactMode ? ComposeUnits.dp(10.0F) : ComposeUnits.dp(12.0F);
            Modifier columnModifier = ComposeLayout.paddingAll(Modifier.Companion, paddingDp);
            Arrangement.Vertical verticalSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(2.0F));
            int columnFlags = (14 & (48 >> 3)) | (112 & (48 >> 3));
            MeasurePolicy columnPolicy = ColumnKt.columnMeasurePolicy(
                verticalSpacing,
                Alignment.Companion.getStart(),
                composer,
                columnFlags
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, columnPolicy, columnModifier);

            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            Horizontal rowStart = Arrangement.INSTANCE.getStart();
            int headerRowFlags = (14 & (384 >> 3)) | (112 & (384 >> 3));
            MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(rowStart, centerVertically, composer, headerRowFlags);
            ComposeLayoutHelpers.beginLayoutNode(composer, headerRowPolicy, Modifier.Companion);
            RowScope headerRowScope = RowScopeInstance.INSTANCE;
            CompositionLocal accentLocal = MacroHudComponents.getCOMPOSITION_LOCAL();
            long accentColor = ComposeGraphics.colorUnbox((Color) composer.consume(accentLocal));
            RouteEditorOverlayUi.renderSection(
                "Nucleus Setup",
                TextUnitKt.getSp(13),
                accentColor,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                ComposeLayout.rowWeight(headerRowScope, Modifier.Companion, 1.0F, false, 2),
                composer,
                54,
                0
            );
            if (!compactMode) {
                composer.startReplaceGroup(523361180);
                NucleusSetupWidgets.renderCloseButton(composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-955660109);
                composer.endReplaceGroup();
            }
            composer.endNode();

            String approxSuffix = approximateCount > 0 ? ", " + approximateCount + " approx." : "";
            RouteEditorOverlayUi.renderSection(
                "Lobby " + validator.getLabel() + " \u00b7 " + readyCount + " ready" + approxSuffix,
                TextUnitKt.getSp(10.5),
                ThemeColors.INSTANCE.hudTextMuted(composer, 6),
                null,
                null,
                composer,
                48,
                24
            );
            NucleusSetupWidgets.renderDivider(composer, 0);

            composer.startReplaceGroup(916587022);
            int counter = 0;
            for (Object item : validator.getStateList()) {
                int zoneIndex = counter++;
                if (zoneIndex < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                CrystalZoneState zoneState = (CrystalZoneState) item;
                composer.startMovableGroup(-1212413450, zoneState.getZone());
                NucleusSetupZoneRows.renderZoneSection(
                    validator,
                    zoneState,
                    zoneIndex,
                    selectedIndex == zoneIndex,
                    compactMode,
                    composer,
                    NucleusRouteValidator.COMPOSE_STABILITY | (CrystalZoneState.COMPOSE_STABILITY << 3)
                );
                composer.endMovableGroup();
            }
            composer.endReplaceGroup();

            if (!compactMode) {
                composer.startReplaceGroup(916594104);
                NucleusSetupZoneRows.renderReturnSection(
                    validator,
                    selectedIndex == validator.getStateList().size(),
                    composer,
                    NucleusRouteValidator.COMPOSE_STABILITY
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1650310601);
                composer.endReplaceGroup();
            }

            String warningMessage = validator.getLabelAlt();
            if (warningMessage == null) {
                composer.startReplaceGroup(-1650273805);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1650273804);
                TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    warningMessage,
                    ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, ComposeUnits.dp(4.0F), 0.0F, 0.0F, 13),
                    altTimestamp,
                    null,
                    TextUnitKt.getSp(10.5),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    0L,
                    0,
                    false,
                    0,
                    0,
                    null,
                    bodyStyle,
                    composer,
                    25008,
                    0,
                    131048
                );
                composer.endReplaceGroup();
            }

            NucleusSetupWidgets.renderDivider(composer, 0);
            if (compactMode) {
                composer.startReplaceGroup(916603703);
                String keyText = editMode ? "L-Alt" : LobbySetupFeature.INSTANCE.getText();
                RouteEditorOverlayUi.renderSection(
                    "Hold " + keyText + " to edit",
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
                composer.startReplaceGroup(916607778);
                NucleusSetupWidgets.renderActionFooter(validator, selectedIndex, composer, NucleusRouteValidator.COMPOSE_STABILITY);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static int countReadyZones(NucleusRouteValidator validator) {
        Iterable stateList = validator.getStateList();
        if (stateList instanceof Collection && ((Collection) stateList).isEmpty()) {
            return 0;
        }
        int ready = 0;
        for (Object item : stateList) {
            CrystalZoneState zoneState = (CrystalZoneState) item;
            if (Objects.equals(zoneState.getReadinessStatus(), NucleusCrystalStatus.Ready.INSTANCE) && ++ready < 0) {
                CollectionsKt.throwCountOverflow();
            }
        }
        return ready;
    }

    private static int countApproximateZones(NucleusRouteValidator validator) {
        Iterable stateList = validator.getStateList();
        if (stateList instanceof Collection && ((Collection) stateList).isEmpty()) {
            return 0;
        }
        int approximate = 0;
        for (Object item : stateList) {
            CrystalZoneState zoneState = (CrystalZoneState) item;
            if (zoneState.getReadinessStatus() instanceof NucleusCrystalStatus.Approximate && ++approximate < 0) {
                CollectionsKt.throwCountOverflow();
            }
        }
        return approximate;
    }

    private static NucleusRouteValidator resolveMini() {
        NucleusRouteValidator validator = new NucleusRouteValidator("mini12A");
        Function2 spotFactory = (x, z) -> NucleusSetupPanel.resolveEntry(
            KotlinReflectBridge.unboxInt(x),
            KotlinReflectBridge.unboxInt(z)
        );
        validator.computeAutoNucleus(NucleusCrystalStage.KING_YOLKAR)
            .recordSpot(NucleusWaypointRole.NPC, (ZoneSpot) spotFactory.invoke(226, 665));
        validator.computeAutoNucleus(NucleusCrystalStage.GOBLIN_QUEENS_DEN)
            .recordSpot(NucleusWaypointRole.CRYSTAL, (ZoneSpot) spotFactory.invoke(300, 700));
        validator.applyCount(
            validator.computeCount(NucleusCrystalStage.GOBLIN_QUEENS_DEN),
            new NucleusLeg(
                NucleusTravelMode.DIRECT,
                new NucleusRouteSource.Recorded(new SimpleRoute("Auto Nucleus/queen tunnel", CollectionsKt.emptyList()))
            )
        );
        CrystalZoneState minesState = validator.computeAutoNucleus(NucleusCrystalStage.MINES_OF_DIVAN);
        CrystalPedestalType[] keepers = new CrystalPedestalType[] {
            CrystalPedestalType.EMERALD,
            CrystalPedestalType.DIAMOND,
            CrystalPedestalType.LAPIS
        };
        for (CrystalPedestalType keeper : keepers) {
            minesState.recordSpot(keeper.getNpc(), (ZoneSpot) spotFactory.invoke(700, 250));
        }
        validator.computeAutoNucleus(NucleusCrystalStage.LOST_PRECURSOR_CITY)
            .recordSpot(NucleusWaypointRole.NPC, (ZoneSpot) spotFactory.invoke(665, 685));
        validator.computeAutoNucleus(NucleusCrystalStage.KHAZAD_DUM)
            .recordSpot(NucleusWaypointRole.CRYSTAL, (ZoneSpot) spotFactory.invoke(500, 300));
        return validator;
    }

    public static final ZoneSpot resolveEntry(int x, int z) {
        return new ZoneSpot(new BlockPos(x, 100, z), WaypointDiscoverySource.SEEN);
    }

    public static final Unit renderPanelExtra(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public record StateSnapshot(
        NucleusRouteValidator theTripBack,
        float factor,
        CrystalZoneState autoNucleus
    ) implements PointerInputEventHandler {

        public NucleusRouteValidator getTheTripBack() {
            return this.theTripBack;
        }

        public float getFactor() {
            return this.factor;
        }

        public CrystalZoneState getAutoNucleus() {
            return this.autoNucleus;
        }

        @Override
        public Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            FloatRef dragOffsetRef = new FloatRef();
            ObjectRef initialOrderRef = new ObjectRef();
            initialOrderRef.element = this.theTripBack.getLookupMap();
            Object result = DragGestureDetectorKt.detectDragGestures(
                pointerInputScope,
                (Function1) offset -> StateSnapshot.resolveFloatRef(dragOffsetRef, initialOrderRef, this.theTripBack, (Offset) offset),
                (Function0) () -> StateSnapshot.resolveTheTrip(this.theTripBack, initialOrderRef),
                (Function0) () -> StateSnapshot.resolveTheTripSecondary(this.theTripBack, initialOrderRef),
                (Function2) (change, offset) -> StateSnapshot.resolveFloatRef(
                    dragOffsetRef,
                    this.factor,
                    this.theTripBack,
                    this.autoNucleus,
                    (PointerInputChange) change,
                    (Offset) offset
                ),
                continuation
            );
            return result == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? result : Unit.INSTANCE;
        }

        public static Unit resolveFloatRef(FloatRef dragOffsetRef, ObjectRef initialOrderRef, NucleusRouteValidator validator, Offset offset) {
            dragOffsetRef.element = 0.0F;
            initialOrderRef.element = validator.getLookupMap();
            return Unit.INSTANCE;
        }

        public static Unit resolveTheTrip(NucleusRouteValidator validator, ObjectRef initialOrderRef) {
            validator.applyLookupMap((Map) initialOrderRef.element);
            return Unit.INSTANCE;
        }

        public static Unit resolveTheTripSecondary(NucleusRouteValidator validator, ObjectRef initialOrderRef) {
            validator.applyLookupMap((Map) initialOrderRef.element);
            return Unit.INSTANCE;
        }

        public static Unit resolveFloatRef(
            FloatRef dragOffsetRef,
            float rowStepPx,
            NucleusRouteValidator validator,
            CrystalZoneState zoneState,
            PointerInputChange pointerInputChange,
            Offset offset
        ) {
            pointerInputChange.consume();
            long packedOffset = ComposeUnits.offsetUnbox(offset);
            int rawDeltaY = (int) (packedOffset & 0xFFFFFFFFL);
            dragOffsetRef.element += Float.intBitsToFloat(rawDeltaY);
            int stepDelta = resolveDragStepDelta(dragOffsetRef.element, rowStepPx / 2.0F);
            int currentIndex = validator.getStateList().indexOf(zoneState);
            int targetIndex = currentIndex + stepDelta;
            if (stepDelta != 0 && targetIndex >= 0 && targetIndex < validator.getStateList().size()) {
                validator.applyCountAlt(currentIndex, targetIndex);
                LobbySetupFeature.INSTANCE.setMutableInt(targetIndex);
                dragOffsetRef.element -= (float) stepDelta * rowStepPx;
            }
            return Unit.INSTANCE;
        }

        private static int resolveDragStepDelta(float dragOffset, float threshold) {
            if (dragOffset > threshold) {
                return 1;
            }
            if (dragOffset < -threshold) {
                return -1;
            }
            return 0;
        }
    }
}
