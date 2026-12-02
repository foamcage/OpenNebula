package zip.nebula.client.feature.autonucleus.setup;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.gestures.DragGestureDetectorKt;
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
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Ref.FloatRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.reflect.KFunction;
import zip.nebula.client.feature.routes.editor.RouteEditorOverlayUi;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPedestalType;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStatus;
import zip.nebula.client.feature.autonucleus.temple.TempleSkipController;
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

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-754126335);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            boolean flag = false;
            int index = 0;
            Object obj = composer2.consume(local_hud_edit_mode);
            boolean matched = (Boolean) obj;
            NucleusRouteValidator nucleusRouteValidator;
            if (matched) {
                composer2.startReplaceGroup(796374470);
                index = 0;
                Object cachedValue = composer2.rememberedValue();
                if (cachedValue == Composer.Companion.getEmpty()) {
                    NucleusRouteValidator nucleusRouteValidator2 = resolveMini();
                    composer2.updateRememberedValue(nucleusRouteValidator2);
                    nucleusRouteValidator = nucleusRouteValidator2;
                } else {
                    nucleusRouteValidator = (NucleusRouteValidator) cachedValue;
                }
                NucleusRouteValidator nucleusRouteValidator3 = nucleusRouteValidator;
                composer2.endReplaceGroup();
                nucleusRouteValidator = nucleusRouteValidator3;
            } else {
                composer2.startReplaceGroup(796407237);
                nucleusRouteValidator = LobbySetupFeature.INSTANCE.getUiState();
                if (nucleusRouteValidator == null) {
                    composer2.endReplaceGroup();
                    ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                    if (scopeUpdateScope != null) {
                        scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanelExtra(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                    }
                    return;
                }
                NucleusRouteValidator nucleusRouteValidator4 = nucleusRouteValidator;
                composer2.endReplaceGroup();
                nucleusRouteValidator = nucleusRouteValidator4;
            }
            NucleusRouteValidator nucleusRouteValidator5 = nucleusRouteValidator;
            int index2 = matched ? 2 : LobbySetupFeature.INSTANCE.getMutableInt();
            flag = !matched && !LobbySetupFeature.INSTANCE.isAltUi();
            obj = nucleusRouteValidator5.getStateList();
            int index3;
            if (obj instanceof Collection && ((Collection) obj).isEmpty()) {
                index3 = 0;
            } else {
                int index4 = 0;
                for (Object item : ((Iterable)(obj))) {
                    CrystalZoneState crystalZoneState = (CrystalZoneState) item;
                    if (Objects.equals(crystalZoneState.getReadinessStatus(), NucleusCrystalStatus.Ready.INSTANCE)) {
                        if (++index4 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index3 = index4;
            }
            index = index3;
            Iterable stateList = nucleusRouteValidator5.getStateList();
            int index5;
            if (stateList instanceof Collection && ((Collection) stateList).isEmpty()) {
                index5 = 0;
            } else {
                int index6 = 0;
                for (Object item2 : stateList) {
                    CrystalZoneState crystalZoneState2 = (CrystalZoneState) item2;
                    if (crystalZoneState2.getReadinessStatus() instanceof NucleusCrystalStatus.Approximate) {
                        if (++index6 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index5 = index6;
            }
            int index7 = index5;
            final boolean captured1 = flag;
            final int captured2 = index;
            HudResizeLayout.hudResizeContainer(null, null, ComposableLambdaKt.rememberComposableLambda(-1401692311, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> NucleusSetupPanel.renderContentSecondary(captured1, nucleusRouteValidator5, captured2, index7, index2, matched, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanelSecondary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanel(NucleusRouteValidator nucleusRouteValidator, CrystalZoneState crystalZoneState, int idx, boolean flag, boolean flag2, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1589214771);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(nucleusRouteValidator) : composer2.changedInstance(nucleusRouteValidator)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? composer2.changed(crystalZoneState) : composer2.changedInstance(crystalZoneState)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changed(flag) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changed(flag2) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            float pxValue = ComposeUnits.densityToPx(density, extraFactor);
            boolean matched = flag;
            boolean matched2 = (index & 896) == 256;
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Function0 action = () -> NucleusSetupPanel.resolveCount(idx);
                matched = flag;
                composer2.updateRememberedValue(action);
                item = action;
            }
            renderPanel(matched, (Function0) item, ComposableLambdaKt.rememberComposableLambda(256842874, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> NucleusSetupPanel.renderPanel(flag2, nucleusRouteValidator, crystalZoneState, pxValue, idx, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384 | 14 & index >> 9);
            if (!flag2) {
                composer2.startReplaceGroup(-1772876440);
                renderPanel(nucleusRouteValidator, idx, composer2, NucleusRouteValidator.COMPOSE_STABILITY | 14 & index | 112 & index >> 3);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(875425391);
                composer2.endReplaceGroup();
            }
            if (!flag2 && crystalZoneState.getZone() == NucleusCrystalStage.JUNGLE_TEMPLE && AutoNucleusFeature.INSTANCE.getTempleSkip()) {
                composer2.startReplaceGroup(-1772872542);
                renderPanel(nucleusRouteValidator, composer2, NucleusRouteValidator.COMPOSE_STABILITY | 14 & index);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(875540463);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanelAlt(nucleusRouteValidator, crystalZoneState, idx, flag, flag2, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanel(NucleusRouteValidator nucleusRouteValidator, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-2077574468);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(nucleusRouteValidator) : composer2.changedInstance(nucleusRouteValidator)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 4;
            byte sizeDp2 = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Modifier modifier = ComposeLayout.height(Modifier.Companion, fallbackFactor);
            sizeDp2 = 28;
            Modifier modifier2 = ComposeLayout.paddingLTRB(modifier, ComposeUnits.dp((float) sizeDp2), 0.0F, 0.0F, 0.0F, 14);
            Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Composer composer4 = composer2;
            RouteEditorOverlayUi.renderSection("skip", TextUnitKt.getSp(10), ThemeColors.INSTANCE.hudTextMuted(composer2, 6), null, null, composer2, 54, 24);
            RouteEditorOverlayUi.renderSection("\u00b7", TextUnitKt.getSp(10), ThemeColors.INSTANCE.hudTextMuted(composer2, 6), null, null, composer2, 54, 24);
            composer2.startReplaceGroup(2125898830);
            Iterable entries2 = TempleSkipController.FirstKind.getEntries();
            boolean flag = false;
            for (Object item : entries2) {
                TempleSkipController.FirstKind firstKind = (TempleSkipController.FirstKind) item;
                String text = firstKind.getText();
                boolean matched = nucleusRouteValidator.getUiStatePrimary().containsKey(firstKind);
                boolean changed = composer4.changed(firstKind.ordinal());
                Object remembered = ComposeStateUtils.remember(composer4, changed, () -> (Function0) (() -> NucleusSetupPanel.resolveEntry(firstKind)));
                renderPanelAlt(text, matched, (Function0) remembered, composer4, 0);
            }
            composer4.endReplaceGroup();
            if (nucleusRouteValidator.getUiStatePrimary().isEmpty()) {
                composer4.startReplaceGroup(1478610538);
                composer4.endReplaceGroup();
            } else {
                composer4.startReplaceGroup(2125905050);
                String text2 = "Reset";
                boolean matched2 = false;
                flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(nucleusRouteValidator);
                Object cachedValue = composer4.rememberedValue();
                Object item2;
                if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    boolean matched3 = false;
                    String text3 = "Reset";
                    Function0 action2 = () -> NucleusSetupPanel.resolveTheTrip(nucleusRouteValidator);
                    text2 = text3;
                    matched2 = matched3;
                    composer4.updateRememberedValue(action2);
                    item2 = action2;
                }
                renderPanelAlt(text2, matched2, (Function0) item2, composer4, 54);
                composer4.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanelAltAlt(nucleusRouteValidator, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanelAlt(NucleusCrystalStatus nucleusCrystalStatus, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1309882998);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(nucleusCrystalStatus) : composer2.changedInstance(nucleusCrystalStatus)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if (Objects.equals(nucleusCrystalStatus, NucleusCrystalStatus.Ready.INSTANCE)) {
                composer2.startReplaceGroup(1348528224);
                Painter painter = ComposeImageResources.rememberIconPainter("check", composer2, 6);
                long val = timestamp;
                Modifier Companion = Modifier.Companion;
                byte sizeDp = 12;
                Modifier modifier = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Ready", modifier, val, composer2, 3504 | Painter.$stable, 0);
                composer2.endReplaceGroup();
            } else if (nucleusCrystalStatus instanceof NucleusCrystalStatus.Approximate) {
                composer2.startReplaceGroup(-372137332);
                RouteEditorOverlayUi.renderSection("~ " + ((NucleusCrystalStatus.Approximate) nucleusCrystalStatus).getText(), TextUnitKt.getSp(10.5), secondaryTimestamp, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer2, 432, 16);
                composer2.endReplaceGroup();
            } else {
                if (!Objects.equals(nucleusCrystalStatus, NucleusCrystalStatus.NotFound.INSTANCE)) {
                    composer2.startReplaceGroup(-372142021);
                    composer2.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
                composer2.startReplaceGroup(-372134459);
                RouteEditorOverlayUi.renderSection("not found", TextUnitKt.getSp(10.5), altTimestamp, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer2, 438, 16);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanelExtra(nucleusCrystalStatus, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanel(NucleusRouteValidator nucleusRouteValidator, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-155580948);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(nucleusRouteValidator) : composer2.changedInstance(nucleusRouteValidator)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            NucleusLeg nucleusLeg = nucleusRouteValidator.resolveLegForCount(idx);
            boolean flag = idx == 0;
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 4;
            byte sizeDp2 = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Modifier modifier = ComposeLayout.height(Modifier.Companion, fallbackFactor);
            sizeDp2 = 28;
            Modifier modifier2 = ComposeLayout.paddingLTRB(modifier, ComposeUnits.dp((float) sizeDp2), 0.0F, 0.0F, 0.0F, 14);
            Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            String str = idx == nucleusRouteValidator.getStateList().size() ? (nucleusLeg.getStart() == NucleusTravelMode.NUCLEUS ? "/warp nucleus" : "direct") : (nucleusLeg.getStart() == NucleusTravelMode.NUCLEUS ? "from Nucleus" : "direct");
            if (flag) {
                composer2.startReplaceGroup(-1008877828);
                RouteEditorOverlayUi.renderSection(str, TextUnitKt.getSp(10), ThemeColors.INSTANCE.hudTextMuted(composer2, 6), null, null, composer2, 48, 24);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1008875953);
                String text = str;
                boolean matched = false;
                boolean matched2 = (index & 112) == 32;
                Object obj = composer2.rememberedValue();
                Object item;
                if (!matched2 && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    boolean matched3 = false;
                    Function0 action = () -> NucleusSetupPanel.resolveCountSecondary(idx);
                    text = str;
                    matched = matched3;
                    composer2.updateRememberedValue(action);
                    item = action;
                }
                renderPanelAlt(text, matched, (Function0) item, composer2, 48);
                composer2.endReplaceGroup();
            }
            RouteEditorOverlayUi.renderSection("\u00b7", TextUnitKt.getSp(10), ThemeColors.INSTANCE.hudTextMuted(composer2, 6), null, null, composer2, 54, 24);
            String text2 = NucleusRouteLabelHelper.resolveText(nucleusLeg.getTravel());
            boolean matched4 = true;
            boolean matched5 = (index & 112) == 32;
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (!matched5 && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                boolean matched6 = true;
                String text3 = text2;
                Function0 action2 = () -> NucleusSetupPanel.resolveCountAlt(idx);
                text2 = text3;
                matched4 = matched6;
                composer2.updateRememberedValue(action2);
                item2 = action2;
            }
            renderPanelAlt(text2, matched4, (Function0) item2, composer2, 48);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanelExtra(nucleusRouteValidator, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanelAlt(NucleusRouteValidator nucleusRouteValidator, boolean flag, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1950538769);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(nucleusRouteValidator) : composer2.changedInstance(nucleusRouteValidator)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            boolean matched = flag;
            boolean matched2 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(nucleusRouteValidator);
            Object obj = composer2.rememberedValue();
            Object item;
            if (!matched2 && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Function0 action = () -> NucleusSetupPanel.resolveTheTripSecondary(nucleusRouteValidator);
                matched = flag;
                composer2.updateRememberedValue(action);
                item = action;
            }
            renderPanel(matched, (Function0) item, NucleusSetupPanel.ReturnToNucleusLabel.INSTANCE.getComposableContent(), composer2, 384 | 14 & index >> 3);
            renderPanel(nucleusRouteValidator, nucleusRouteValidator.getStateList().size(), composer2, NucleusRouteValidator.COMPOSE_STABILITY | 14 & index);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanelSecondary(nucleusRouteValidator, flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanelSecondary(NucleusRouteValidator nucleusRouteValidator, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1752726145);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(nucleusRouteValidator) : composer2.changedInstance(nucleusRouteValidator)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            boolean flag = (0 <= idx) && (idx < nucleusRouteValidator.getStateList().size());
            byte sizeDp = 6;
            byte sizeDp2 = 0;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String str = "Set here";
            Modifier modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            String text = "crosshair";
            boolean matched = false;
            boolean matched2 = false;
            boolean matched3 = flag;
            LobbySetupFeature lobbySetupFeature = LobbySetupFeature.INSTANCE;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                boolean matched4 = false;
                boolean matched5 = false;
                String text2 = "crosshair";
                Modifier modifier3 = modifier2;
                String text3 = "Set here";
                KFunction setHereRef = new NucleusSetupPanel.SetHereRef(lobbySetupFeature);
                str = text3;
                modifier2 = modifier3;
                text = text2;
                matched = matched5;
                matched2 = matched4;
                matched3 = flag;
                composer2.updateRememberedValue(setHereRef);
                item = setHereRef;
            } else {
                item = obj;
            }
            RouteEditorOverlayUi.renderSectionAlt(str, modifier2, text, matched, matched2, matched3, (Function0) item, composer2, 390, 24);
            str = "Route";
            modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            text = "map-plus";
            matched = false;
            matched2 = false;
            matched3 = false;
            boolean matched6 = (index & 112) == 32;
            Object cachedValue = composer2.rememberedValue();
            if (!matched6 && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                boolean matched7 = false;
                boolean matched8 = false;
                boolean matched9 = false;
                String text4 = "map-plus";
                Modifier modifier4 = modifier2;
                String text5 = "Route";
                Function0 action = () -> NucleusSetupPanel.resolveCountFallback(idx);
                str = text5;
                modifier2 = modifier4;
                text = text4;
                matched = matched9;
                matched2 = matched8;
                matched3 = matched7;
                composer2.updateRememberedValue(action);
                item = action;
            }
            RouteEditorOverlayUi.renderSectionAlt(str, modifier2, text, matched, matched2, matched3, (Function0) item, composer2, 390, 56);
            str = "Start";
            modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            text = "power";
            matched = true;
            matched2 = false;
            matched3 = nucleusRouteValidator.isReadyPrimary();
            lobbySetupFeature = LobbySetupFeature.INSTANCE;
            obj = composer2.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                boolean matched10 = matched3;
                boolean matched11 = false;
                boolean matched12 = true;
                String text6 = "power";
                Modifier modifier5 = modifier2;
                String text7 = "Start";
                KFunction startRef = new NucleusSetupPanel.StartRef(lobbySetupFeature);
                str = text7;
                modifier2 = modifier5;
                text = text6;
                matched = matched12;
                matched2 = matched11;
                matched3 = matched10;
                composer2.updateRememberedValue(startRef);
                item = startRef;
            } else {
                item = obj;
            }
            RouteEditorOverlayUi.renderSectionAlt(str, modifier2, text, matched, matched2, matched3, (Function0) item, composer2, 3462, 16);
            composer2.endNode();
            sizeDp = 6;
            sizeDp2 = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Modifier Companion2 = Modifier.Companion;
            sizeDp2 = 4;
            Modifier modifier6 = ComposeLayout.paddingLTRB(Companion2, 0.0F, ComposeUnits.dp((float) sizeDp2), 0.0F, 0.0F, 13);
            Horizontal horizontal2 = horizontalOrVertical;
            byte sizeDp3 = 54;
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal2, top, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            matched6 = false;
            str = "Export";
            modifier2 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
            text = "upload";
            matched = false;
            matched2 = false;
            matched3 = false;
            Object cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                boolean matched13 = false;
                boolean matched14 = false;
                boolean matched15 = false;
                String text8 = "upload";
                Modifier modifier8 = modifier2;
                String text9 = "Export";
                kotlin.jvm.functions.Function0 exportRef = ((kotlin.jvm.functions.Function0) () -> { ((AutoNucleusShareCodec) AutoNucleusShareCodec.INSTANCE).updateShareCodec(); return kotlin.Unit.INSTANCE; });
                str = text9;
                modifier2 = modifier8;
                text = text8;
                matched = matched15;
                matched2 = matched14;
                matched3 = matched13;
                composer2.updateRememberedValue(exportRef);
                item = exportRef;
            } else {
                item = cachedValue2;
            }
            RouteEditorOverlayUi.renderSectionAlt(str, modifier2, text, matched, matched2, matched3, (Function0) item, composer2, 390, 56);
            str = "Import";
            modifier2 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
            text = "download";
            matched = false;
            matched2 = false;
            matched3 = false;
            cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                boolean matched16 = false;
                boolean matched17 = false;
                boolean matched18 = false;
                String text10 = "download";
                Modifier modifier9 = modifier2;
                String text11 = "Import";
                kotlin.jvm.functions.Function0 importRef = ((kotlin.jvm.functions.Function0) () -> { ((AutoNucleusShareCodec) AutoNucleusShareCodec.INSTANCE).updateShareCodecSecondary(); return kotlin.Unit.INSTANCE; });
                str = text11;
                modifier2 = modifier9;
                text = text10;
                matched = matched18;
                matched2 = matched17;
                matched3 = matched16;
                composer2.updateRememberedValue(importRef);
                item = importRef;
            } else {
                item = cachedValue2;
            }
            RouteEditorOverlayUi.renderSectionAlt(str, modifier2, text, matched, matched2, matched3, (Function0) item, composer2, 390, 56);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanelSecondaryAlt(nucleusRouteValidator, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderContentSecondary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(752650974);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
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
            Alignment center = Alignment.Companion.getCenter();
            item = Modifier.Companion;
            byte sizeDp = 20;
            item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 5;
            item = ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2)));
            long val;
            if (canHandleSnakeMessage(state)) {
                composer2.startReplaceGroup(1743091920);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1743092873);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            item = ComposeGraphics.backgroundDefault((Modifier) item, val, null, 2);
            MutableInteractionSource mutableInteractionSource3 = mutableInteractionSource2;
            Object item2 = null;
            boolean matched = false;
            Object item3 = null;
            Object item4 = null;
            obj = LobbySetupFeature.INSTANCE;
            boolean matched2 = false;
            Object cachedValue = composer2.rememberedValue();
            Object item5;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item6 = null;
                Object item7 = null;
                boolean matched3 = false;
                Object item8 = null;
                Modifier modifier = (Modifier) item;
                KFunction closeRef = new NucleusSetupPanel.CloseRef(obj);
                item = modifier;
                mutableInteractionSource3 = mutableInteractionSource2;
                item2 = item8;
                matched = matched3;
                item3 = item7;
                item4 = item6;
                composer2.updateRememberedValue(closeRef);
                item5 = closeRef;
            } else {
                item5 = cachedValue;
            }
            obj = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable((Modifier) item, mutableInteractionSource3, (Indication) item2, matched, (String) item3, (Role) item4, (Function0) item5, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp3 = 48;
            matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            Painter painter = ComposeImageResources.rememberIconPainter("x", composer2, 6);
            long color2 = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
            item = Modifier.Companion;
            byte sizeDp4 = 11;
            Modifier modifier3 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp4));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Close the setup", modifier3, color2, composer2, 432 | Painter.$stable, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanelAltAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderContentAlt(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-690373959);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 5;
            Companion = ComposeLayout.fillMaxWidth(ComposeLayout.paddingHVDefault(Companion, 0.0F, ComposeUnits.dp((float) sizeDp), 1), 0.0F, 1);
            sizeDp = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F), null, 2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanelFallback(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    private static final void renderPanel(boolean flag, Function0 action, Function3 content, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-990833264);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(content) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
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
            obj = MacroHudComponents.getCOMPOSITION_LOCAL();
            byte sizeDp2 = 0;
            Object item2 = composer2.consume((CompositionLocal) obj);
            long val = ComposeGraphics.colorUnbox((Color) item2);
            sizeDp = 6;
            obj = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp2 = 7;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            item = ClipKt.clip(ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), altFactor), (Shape) obj);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(1291993315);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(val, 0.14F);
            } else if (canHandleSnakeMessageSecondary(state)) {
                composer2.startReplaceGroup(1291995651);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val2 = color;
            } else {
                composer2.startReplaceGroup(1291997371);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorTransparent();
            }
            item = ComposeGraphics.backgroundDefault((Modifier) item, val2, null, 2);
            byte sizeDp3 = 1;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp3), flag ? ComposeGraphics.colorWithAlpha(val, 0.4F) : ComposeGraphics.colorTransparent(), (Shape) obj), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp4 = 6;
            item2 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp4), 0.0F, 2);
            Horizontal horizontal = horizontalOrVertical;
            int index2 = 432 | 7168 & index << 3;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) item2);
            content.invoke(RowScopeInstance.INSTANCE, composer2, 6 | 112 & index2 >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanel(flag, action, content, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanelAlt(String str, boolean flag, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1972783171);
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
            obj = MacroHudComponents.getCOMPOSITION_LOCAL();
            byte sizeDp = 0;
            Object item2 = composer2.consume((CompositionLocal) obj);
            long val = ComposeGraphics.colorUnbox((Color) item2);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(1764060174);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(val, canHandleSnakeMessageAlt(state) ? 0.3F : 0.2F);
            } else {
                composer2.startReplaceGroup(1764062864);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), canHandleSnakeMessageAlt(state) ? 0.12F : 0.06F);
                composer2.endReplaceGroup();
                val2 = color;
            }
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            Alignment center = Alignment.Companion.getCenter();
            item = ComposeLayout.height(Modifier.Companion, auxFactor);
            sizeDp = 5;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), resolveTimestamp((androidx.compose.runtime.State) obj), null, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 5;
            Modifier modifier = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            byte sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            long sp = TextUnitKt.getSp(9.5);
            long val3;
            if (flag) {
                composer2.startReplaceGroup(1372085987);
                composer2.endReplaceGroup();
                val3 = val;
            } else {
                composer2.startReplaceGroup(1372086765);
                long color2 = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color2;
            }
            RouteEditorOverlayUi.renderSection(str, sp, val3, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer2, 48 | 14 & index, 16);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NucleusSetupPanel.renderPanelAlt(str, flag, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final NucleusRouteValidator resolveMini() {
        NucleusRouteValidator nucleusRouteValidator = new NucleusRouteValidator("mini12A");
        Function2 block = (number, number2) -> NucleusSetupPanel.resolveEntry(KotlinReflectBridge.unboxInt(number), KotlinReflectBridge.unboxInt(number2));
        nucleusRouteValidator.computeAutoNucleus(NucleusCrystalStage.KING_YOLKAR).recordSpot(NucleusWaypointRole.NPC, (ZoneSpot) block.invoke(226, 665));
        nucleusRouteValidator.computeAutoNucleus(NucleusCrystalStage.GOBLIN_QUEENS_DEN).recordSpot(NucleusWaypointRole.CRYSTAL, (ZoneSpot) block.invoke(300, 700));
        nucleusRouteValidator.applyCount(nucleusRouteValidator.computeCount(NucleusCrystalStage.GOBLIN_QUEENS_DEN), new NucleusLeg(NucleusTravelMode.DIRECT, new NucleusRouteSource.Recorded(new SimpleRoute("Auto Nucleus/queen tunnel", CollectionsKt.emptyList()))));
        CrystalZoneState crystalZoneState = nucleusRouteValidator.computeAutoNucleus(NucleusCrystalStage.MINES_OF_DIVAN);
        CrystalPedestalType[] crystalPedestalTypes = new CrystalPedestalType[] { CrystalPedestalType.EMERALD, CrystalPedestalType.DIAMOND, CrystalPedestalType.LAPIS };
        Iterable iterable = CollectionsKt.listOf(crystalPedestalTypes);
        for (Object item : iterable) {
            CrystalPedestalType crystalPedestalType = (CrystalPedestalType) item;
            crystalZoneState.recordSpot(crystalPedestalType.getNpc(), (ZoneSpot) block.invoke(700, 250));
        }
        nucleusRouteValidator.computeAutoNucleus(NucleusCrystalStage.LOST_PRECURSOR_CITY).recordSpot(NucleusWaypointRole.NPC, (ZoneSpot) block.invoke(665, 685));
        nucleusRouteValidator.computeAutoNucleus(NucleusCrystalStage.KHAZAD_DUM).recordSpot(NucleusWaypointRole.CRYSTAL, (ZoneSpot) block.invoke(500, 300));
        return nucleusRouteValidator;
    }

    private static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final boolean canHandleSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final boolean canHandleSnakeMessageAlt(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderPanelExtra(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(boolean flag, NucleusRouteValidator nucleusRouteValidator, int idx, int offset, int step, boolean flag2, BoxScope boxScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier Companion = Modifier.Companion;
            float amount;
            if (flag) {
                byte sizeDp = 10;
                amount = ComposeUnits.dp((float) sizeDp);
            } else {
                byte sizeDp2 = 12;
                amount = ComposeUnits.dp((float) sizeDp2);
            }
            Modifier modifier = ComposeLayout.paddingAll(Companion, amount);
            byte sizeDp3 = 2;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            Composer composer3 = composer;
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 384;
            int index = 0;
            Modifier Companion2 = Modifier.Companion;
            Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, Companion2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            long sp = TextUnitKt.getSp(13);
            CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
            Object obj = composer.consume(composition_local);
            RouteEditorOverlayUi.renderSection("Nucleus Setup", sp, ComposeGraphics.colorUnbox((Color) obj), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 54, 0);
            if (!flag) {
                composer.startReplaceGroup(523361180);
                renderContentSecondary(composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-955660109);
                composer.endReplaceGroup();
            }
            composer.endNode();
            String label = nucleusRouteValidator.getLabel();
            String str = offset > 0 ? ", " + offset + " approx." : "";
            String text = label;
            RouteEditorOverlayUi.renderSection("Lobby " + text + " \u00b7 " + idx + " ready" + str, TextUnitKt.getSp(10.5), ThemeColors.INSTANCE.hudTextMuted(composer, 6), null, null, composer, 48, 24);
            renderContentAlt(composer, 0);
            composer.startReplaceGroup(916587022);
            Iterable stateList = nucleusRouteValidator.getStateList();
            int index2 = 0;
            for (Object item : stateList) {
                index = index2++;
                if (index < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                CrystalZoneState crystalZoneState = (CrystalZoneState) item;
                composer3.startMovableGroup(-1212413450, crystalZoneState.getZone());
                renderPanel(nucleusRouteValidator, crystalZoneState, index, step == index, flag, composer3, NucleusRouteValidator.COMPOSE_STABILITY | CrystalZoneState.COMPOSE_STABILITY << 3);
                composer3.endMovableGroup();
            }
            composer3.endReplaceGroup();
            if (!flag) {
                composer3.startReplaceGroup(916594104);
                renderPanelAlt(nucleusRouteValidator, step == nucleusRouteValidator.getStateList().size(), composer3, NucleusRouteValidator.COMPOSE_STABILITY);
                composer3.endReplaceGroup();
            } else {
                composer3.startReplaceGroup(-1650310601);
                composer3.endReplaceGroup();
            }
            String labelAlt = nucleusRouteValidator.getLabelAlt();
            if (labelAlt == null) {
                composer3.startReplaceGroup(-1650273805);
                composer3.endReplaceGroup();
            } else {
                composer3.startReplaceGroup(-1650273804);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long sp2 = TextUnitKt.getSp(10.5);
                long val = altTimestamp;
                Companion = Modifier.Companion;
                byte sizeDp5 = 4;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(labelAlt, ComposeLayout.paddingLTRB(Companion, 0.0F, ComposeUnits.dp((float) sizeDp5), 0.0F, 0.0F, 13), val, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer3, 25008, 0, 131048);
                composer3.endReplaceGroup();
            }
            renderContentAlt(composer3, 0);
            if (flag) {
                composer3.startReplaceGroup(916603703);
                RouteEditorOverlayUi.renderSection("Hold " + (flag2 ? "L-Alt" : LobbySetupFeature.INSTANCE.getText()) + " to edit", TextUnitKt.getSp(10), ThemeColors.INSTANCE.hudTextMuted(composer3, 6), null, null, composer3, 48, 24);
                composer3.endReplaceGroup();
            } else {
                composer3.startReplaceGroup(916607778);
                renderPanelSecondary(nucleusRouteValidator, step, composer3, NucleusRouteValidator.COMPOSE_STABILITY);
                composer3.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentSecondary(boolean flag, NucleusRouteValidator nucleusRouteValidator, int idx, int index, int offset, boolean flag2, BoxScope boxScope2, Composer composer2, int changed) {
        if (composer2.shouldExecute((changed & 17) != 16, changed & 1)) {
            MacroHudComponents.renderSection(ComposeLayout.width(Modifier.Companion, flag ? secondaryFactor : factor), 0.0F, 0.0F, ComposableLambdaKt.rememberComposableLambda(184474165, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> NucleusSetupPanel.renderContent(flag, nucleusRouteValidator, idx, index, offset, flag2, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3072, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCount(int idx) {
        LobbySetupFeature.INSTANCE.setMutableInt(idx);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderPanel(boolean flag, NucleusRouteValidator nucleusRouteValidator, CrystalZoneState crystalZoneState, float floatVal, int idx, RowScope rowScope, Composer composer, int changed) {
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Alignment center = Alignment.Companion.getCenter();
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 16;
            Companion = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp)), RoundedCornerShapeKt.getCircleShape()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.1F), null, 2);
            Modifier modifier;
            if (flag) {
                composer.startReplaceGroup(2012875138);
                composer.endReplaceGroup();
                modifier = Modifier.Companion;
            } else {
                composer.startReplaceGroup(2012886488);
                modifier = ComposeInteraction.pointerHoverIcon(Modifier.Companion, PointerIcon.Companion.getHand(), false, 2);
                Object[] objs = new Object[] { nucleusRouteValidator, crystalZoneState.getZone(), floatVal };
                Object[] objs2 = objs;
                boolean matched = composer.changedInstance(nucleusRouteValidator) | composer.changed(floatVal) | composer.changedInstance(crystalZoneState);
                Object obj = composer.rememberedValue();
                Object item;
                if (!matched && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    Modifier modifier2 = modifier;
                    Modifier modifier3 = Companion;
                    PointerInputEventHandler stateSnapshot = new NucleusSetupPanel.StateSnapshot(nucleusRouteValidator, floatVal, crystalZoneState);
                    Companion = modifier3;
                    modifier = modifier2;
                    objs2 = objs;
                    composer.updateRememberedValue(stateSnapshot);
                    item = stateSnapshot;
                }
                Modifier modifier4 = SuspendingPointerInputFilterKt.pointerInput(modifier, objs2, (PointerInputEventHandler) item);
                composer.endReplaceGroup();
                modifier = modifier4;
            }
            Modifier modifier5 = Companion.then(modifier);
            byte sizeDp2 = 48;
            boolean matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier5);
            RouteEditorOverlayUi.renderSection(String.valueOf(idx + 1), TextUnitKt.getSp(9.5), ThemeColors.INSTANCE.hudTextSecondary(composer, 6), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer, 48, 16);
            composer.endNode();
            boolean matched3 = nucleusRouteValidator.isReady() && entries.contains(crystalZoneState.getZone());
            String label = crystalZoneState.getZone().getLabel();
            long sp = TextUnitKt.getSp(12);
            long val;
            if (matched3) {
                composer.startReplaceGroup(2012939873);
                composer.endReplaceGroup();
                val = altTimestamp;
            } else {
                composer.startReplaceGroup(2012940680);
                long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                composer.endReplaceGroup();
                val = color;
            }
            RouteEditorOverlayUi.renderSection(label, sp, val, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 48, 0);
            renderPanelAlt(crystalZoneState.getReadinessStatus(), composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(NucleusRouteValidator nucleusRouteValidator, CrystalZoneState crystalZoneState, int idx, boolean flag, boolean flag2, int index, Composer composer, int changed) {
        renderPanel(nucleusRouteValidator, crystalZoneState, idx, flag, flag2, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveEntry(TempleSkipController.FirstKind firstKind) {
        LobbySetupFeature.INSTANCE.setEntry(firstKind);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTheTrip(NucleusRouteValidator nucleusRouteValidator) {
        nucleusRouteValidator.setUiStatePrimary(MapsKt.emptyMap());
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAltAlt(NucleusRouteValidator nucleusRouteValidator, int idx, Composer composer, int changed) {
        renderPanel(nucleusRouteValidator, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(NucleusCrystalStatus nucleusCrystalStatus, int idx, Composer composer, int changed) {
        renderPanelAlt(nucleusCrystalStatus, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountSecondary(int idx) {
        LobbySetupFeature.INSTANCE.setCountSecondary(idx);
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountAlt(int idx) {
        LobbySetupFeature.INSTANCE.setCount(idx);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(NucleusRouteValidator nucleusRouteValidator, int idx, int index, Composer composer, int changed) {
        renderPanel(nucleusRouteValidator, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTheTripSecondary(NucleusRouteValidator nucleusRouteValidator) {
        LobbySetupFeature.INSTANCE.setMutableInt(nucleusRouteValidator.getStateList().size());
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(NucleusRouteValidator nucleusRouteValidator, boolean flag, int idx, Composer composer, int changed) {
        renderPanelAlt(nucleusRouteValidator, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountFallback(int idx) {
        LobbySetupFeature.INSTANCE.setCountAlt(idx);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondaryAlt(NucleusRouteValidator nucleusRouteValidator, int idx, int index, Composer composer, int changed) {
        renderPanelSecondary(nucleusRouteValidator, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAltAlt(int idx, Composer composer, int changed) {
        renderContentSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelFallback(int idx, Composer composer, int changed) {
        renderContentAlt(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(boolean flag, Function0 action, Function3 content, int idx, Composer composer, int changed) {
        renderPanel(flag, action, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(String str, boolean flag, Function0 action, int idx, Composer composer, int changed) {
        renderPanelAlt(str, flag, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final ZoneSpot resolveEntry(int idx, int index) {
        return new ZoneSpot(new BlockPos(idx, 100, index), WaypointDiscoverySource.SEEN);
    }

    static {
        short shortVal = 280;
        factor = ComposeUnits.dp((float) shortVal);
        shortVal = 210;
        secondaryFactor = ComposeUnits.dp((float) shortVal);
        byte byteVal = 22;
        altFactor = ComposeUnits.dp((float) byteVal);
        byteVal = 16;
        fallbackFactor = ComposeUnits.dp((float) byteVal);
        float floatVal = altFactor;
        float floatVal2 = fallbackFactor;
        extraFactor = ComposeUnits.dp(floatVal + floatVal2 + 0.0F);
        byteVal = 16;
        auxFactor = ComposeUnits.dp((float) byteVal);
        NucleusCrystalStage[] nucleusCrystalStages = new NucleusCrystalStage[] { NucleusCrystalStage.KING_YOLKAR, NucleusCrystalStage.GOBLIN_QUEENS_DEN };
        entries = SetsKt.setOf(nucleusCrystalStages);
    }


    public static final class StartRef extends FunctionReferenceImpl implements Function0 {

        public StartRef(Object obj) {
            super(0, obj, LobbySetupFeature.class, "start", "start()V", 0);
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

        public CloseRef(Object obj) {
            super(0, obj, LobbySetupFeature.class, "close", "close()V", 0);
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

        public SetHereRef(Object obj) {
            super(0, obj, LobbySetupFeature.class, "setHere", "setHere()V", 0);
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

    public static final class StateSnapshot implements PointerInputEventHandler {

        public final NucleusRouteValidator theTripBack;

        public final float factor;

        public final CrystalZoneState autoNucleus;

        public StateSnapshot(NucleusRouteValidator theTripBack2, float factor2, CrystalZoneState autoNucleus2) {
            this.theTripBack = theTripBack2;
            this.factor = factor2;
            this.autoNucleus = autoNucleus2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            FloatRef floatRef = new FloatRef();
            ObjectRef objectRef = new ObjectRef();
            objectRef.element = this.theTripBack.getLookupMap();
            Object obj = DragGestureDetectorKt.detectDragGestures(pointerInputScope, ((kotlin.jvm.functions.Function1) offset -> NucleusSetupPanel.StateSnapshot.resolveFloatRef(floatRef, objectRef, this.theTripBack, (androidx.compose.ui.geometry.Offset) offset)), ((kotlin.jvm.functions.Function0) () -> NucleusSetupPanel.StateSnapshot.resolveTheTrip(this.theTripBack, objectRef)), ((kotlin.jvm.functions.Function0) () -> NucleusSetupPanel.StateSnapshot.resolveTheTripSecondary(this.theTripBack, objectRef)), ((kotlin.jvm.functions.Function2) (pointerInputChange, offset) -> NucleusSetupPanel.StateSnapshot.resolveFloatRef(floatRef, this.factor, this.theTripBack, this.autoNucleus, (androidx.compose.ui.input.pointer.PointerInputChange) pointerInputChange, (androidx.compose.ui.geometry.Offset) offset)), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolveFloatRef(FloatRef floatRef, ObjectRef objectRef, NucleusRouteValidator nucleusRouteValidator, Offset offset) {
            floatRef.element = 0.0F;
            objectRef.element = nucleusRouteValidator.getLookupMap();
            return Unit.INSTANCE;
        }

        public static final Unit resolveTheTrip(NucleusRouteValidator nucleusRouteValidator, ObjectRef objectRef) {
            nucleusRouteValidator.applyLookupMap((Map) objectRef.element);
            return Unit.INSTANCE;
        }

        public static final Unit resolveTheTripSecondary(NucleusRouteValidator nucleusRouteValidator, ObjectRef objectRef) {
            nucleusRouteValidator.applyLookupMap((Map) objectRef.element);
            return Unit.INSTANCE;
        }

        public static final Unit resolveFloatRef(FloatRef floatRef, float floatVal, NucleusRouteValidator nucleusRouteValidator, CrystalZoneState crystalZoneState, PointerInputChange pointerInputChange, Offset offset) {
            pointerInputChange.consume();
            float element = floatRef.element;
            long val = ComposeUnits.offsetUnbox(offset);
            int idx = 0;
            int index = (int) (val & 4294967295L);
            floatRef.element = element + Float.intBitsToFloat(index);
            int index2 = floatRef.element > floatVal / (float) 2 ? 1 : (floatRef.element < -floatVal / (float) 2 ? -1 : 0);
            int index3 = nucleusRouteValidator.getStateList().indexOf(crystalZoneState);
            idx = index3 + index2;
            if (index2 != 0 && ((0 <= idx) && (idx < nucleusRouteValidator.getStateList().size()))) {
                nucleusRouteValidator.applyCountAlt(index3, idx);
                LobbySetupFeature.INSTANCE.setMutableInt(idx);
                floatRef.element -= (float) index2 * floatVal;
            }
            return Unit.INSTANCE;
        }
    }


   public final static class ReturnToNucleusLabel {
      public static final NucleusSetupPanel.ReturnToNucleusLabel INSTANCE = new NucleusSetupPanel.ReturnToNucleusLabel();
      public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(1034954870, false, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> NucleusSetupPanel.ReturnToNucleusLabel.renderPanel((androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getComposableContent() {
         return composableContent;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderPanel(RowScope rowScope, Composer composer, int idx) {
         int index = idx;
         if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
         }

         if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 16;
            BoxKt.Box(ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp)), composer, 6);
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
