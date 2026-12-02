package zip.nebula.client.ui.widget.input;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.core.LocalNavController;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.RouteSettingDescriptor;
import zip.nebula.client.ui.widget.input.dropdown.RouteSelectorMenuUi;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class RouteSelectorWidget {

    public static final float FACTOR = ComposeUnits.dp(280.0F);

    private RouteSelectorWidget() {
    }

    private static List<NamedSettingOption> collectCompatibleRoutes(RouteOptionSetting route) {
        List<NamedSettingOption> compatible = new ArrayList<>();
        for (Object item : RouteRegistry.INSTANCE.getItems()) {
            NamedSettingOption option = (NamedSettingOption) item;
            if (route.isCompatibleOption(option)) {
                compatible.add(option);
            }
        }
        Comparator<NamedSettingOption> byDisplayName = (a, b) -> ComparisonsKt.compareValues(
            a.getDisplayName().toLowerCase(Locale.ROOT),
            b.getDisplayName().toLowerCase(Locale.ROOT)
        );
        return CollectionsKt.sortedWith(compatible, byDisplayName);
    }

    private static List<NamedSettingOption> filterRoutesByQuery(Iterable compatibleRoutes, String query) {
        boolean blank = StringsKt.isBlank(query);
        List<NamedSettingOption> matching = new ArrayList<>();
        for (Object item : compatibleRoutes) {
            NamedSettingOption option = (NamedSettingOption) item;
            if (blank || StringsKt.contains(option.getDisplayName(), query, true)) {
                matching.add(option);
            }
        }
        return matching;
    }

    public static void renderSection(
        RouteSettingDescriptor routeSettingDescriptor,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(1824990644);
        int index = idx;
        if ((idx & 6) == 0) {
            boolean descChanged = (idx & 8) == 0
                ? composer2.changed(routeSettingDescriptor)
                : composer2.changedInstance(routeSettingDescriptor);
            index = idx | (descChanged ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            RouteOptionSetting route = routeSettingDescriptor.getRoute();
            CompositionLocal navLocal = LocalNavController.getCOMPOSITION_LOCAL();
            NavController navController = (NavController) composer2.consume(navLocal);
            NamedSettingOption currentOption = (NamedSettingOption) routeSettingDescriptor
                .observeAsState(composer2, 14 & index).getValue();

            Object cachedRevision = composer2.rememberedValue();
            if (cachedRevision == Composer.Companion.getEmpty()) {
                cachedRevision = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(cachedRevision);
            }
            MutableIntState registryRevisionState = (MutableIntState) cachedRevision;

            Object cachedDisposable = composer2.rememberedValue();
            if (cachedDisposable == Composer.Companion.getEmpty()) {
                Function1 disposableCb = scope -> {
                    Function0 bumpFn = () -> {
                        registryRevisionState.setIntValue(registryRevisionState.getIntValue() + 1);
                        return Unit.INSTANCE;
                    };
                    RouteRegistry.INSTANCE.registerActionCallback(bumpFn);
                    return new RegistryCallbackCleanup(bumpFn);
                };
                composer2.updateRememberedValue(disposableCb);
                cachedDisposable = disposableCb;
            }
            EffectsKt.DisposableEffect(route, (Function1) cachedDisposable, composer2, 48);

            String selectedOptionName = route.getSelectedOptionName();
            final boolean isValidSelection = route.isSelectedOptionValid();

            Object cachedExpanded = composer2.rememberedValue();
            if (cachedExpanded == Composer.Companion.getEmpty()) {
                cachedExpanded = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(cachedExpanded);
            }
            final MutableState expandedState = (MutableState) cachedExpanded;

            Object cachedQuery = composer2.rememberedValue();
            if (cachedQuery == Composer.Companion.getEmpty()) {
                cachedQuery = ComposeStateUtils.mutableStateOf("");
                composer2.updateRememberedValue(cachedQuery);
            }
            final MutableState queryState = (MutableState) cachedQuery;

            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2, () -> InteractionSourceKt.MutableInteractionSource()
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean isExpanded = (Boolean) expandedState.getValue();
            boolean isHovered = (Boolean) hoveredState.getValue();
            int revision = registryRevisionState.getIntValue();

            boolean compatibleDepsChanged = composer2.changed(route)
                | composer2.changed(selectedOptionName)
                | composer2.changed(isExpanded)
                | composer2.changed(currentOption)
                | composer2.changed(revision);
            Object cachedCompatible = composer2.rememberedValue();
            if (compatibleDepsChanged || cachedCompatible == Composer.Companion.getEmpty()) {
                cachedCompatible = collectCompatibleRoutes(route);
                composer2.updateRememberedValue(cachedCompatible);
            }

            String queryText = (String) queryState.getValue();
            boolean filterDepsChanged = composer2.changed(cachedCompatible) | composer2.changed(queryText);
            Object cachedFiltered = composer2.rememberedValue();
            if (filterDepsChanged || cachedFiltered == Composer.Companion.getEmpty()) {
                cachedFiltered = filterRoutesByQuery((Iterable) cachedCompatible, (String) queryState.getValue());
                composer2.updateRememberedValue(cachedFiltered);
            }
            List filteredRoutes = (List) cachedFiltered;

            Object cachedResetEffect = composer2.rememberedValue();
            if (cachedResetEffect == Composer.Companion.getEmpty()) {
                cachedResetEffect = new ClearRouteSearchEffect(expandedState, queryState, null);
                composer2.updateRememberedValue(cachedResetEffect);
            }
            EffectsKt.LaunchedEffect(isExpanded, (Function2) cachedResetEffect, composer2, 0);

            long bgTarget;
            if (!isExpanded && !isHovered) {
                composer2.startReplaceGroup(-1693157329);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1693224816);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgTarget, null, "RouteSelectorBg", null, composer2, 384, 10
            );

            long borderTarget;
            if (!isValidSelection) {
                composer2.startReplaceGroup(1469409466);
                borderTarget = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            } else if (isExpanded) {
                composer2.startReplaceGroup(1469410849);
                borderTarget = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if (isHovered) {
                composer2.startReplaceGroup(1469412934);
                borderTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1469414367);
                composer2.endReplaceGroup();
                borderTarget = ComposeGraphics.colorTransparent();
            }
            State borderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                borderTarget, null, "RouteSelectorBorder", null, composer2, 384, 10
            );
            State chevronRotationState = AnimateAsStateKt.animateFloatAsState(
                isExpanded ? 180.0F : 0.0F, null, 0.0F, "RouteSelectorChevron", null, composer2, 3072, 22
            );

            Modifier outerMod = ComposeLayout.width(modifier, FACTOR);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, outerMod);

            Object cachedToggleFn = composer2.rememberedValue();
            if (cachedToggleFn == Composer.Companion.getEmpty()) {
                Function0 toggleFn = () -> {
                    expandedState.setValue(!(Boolean) expandedState.getValue());
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(toggleFn);
                cachedToggleFn = toggleFn;
            }
            Modifier triggerRowMod = ComposeLayout.paddingHVDefault(
                ComposeInteraction.clickable(
                    ComposeInteraction.pointerHoverIcon(
                        ComposeGraphics.border(
                            ComposeGraphics.backgroundDefault(
                                ClipKt.clip(
                                    ComposeLayout.height(
                                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(32.0F)
                                    ),
                                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                                ),
                                ComposeGraphics.colorUnbox((Color) bgColorState.getValue()),
                                null, 2
                            ),
                            ComposeUnits.dp(1.0F),
                            ComposeGraphics.colorUnbox((Color) borderColorState.getValue()),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                        ),
                        PointerIcon.Companion.getHand(), false, 2
                    ),
                    interactionSource, null, false, null, null, (Function0) cachedToggleFn, 28
                ),
                ComposeUnits.dp(10.0F), 0.0F, 2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, triggerRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            if (!isValidSelection) {
                composer2.startReplaceGroup(-1899388064);
                Painter warnPainter = ComposeImageResources.rememberIconPainter("alert-triangle", composer2, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    warnPainter, "Invalid route",
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)),
                    ThemeColors.INSTANCE.error(composer2, 6), composer2, 432 | Painter.$stable, 0
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(7.0F)), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1899076700);
                composer2.endReplaceGroup();
            }

            String triggerText = selectedOptionName.isEmpty() ? "Select a route..." : selectedOptionName;
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long triggerTextColor;
            if (!isValidSelection) {
                composer2.startReplaceGroup(770030180);
                triggerTextColor = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            } else if (selectedOptionName.isEmpty()) {
                composer2.startReplaceGroup(770032624);
                triggerTextColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(770034505);
                triggerTextColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                triggerText,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                triggerTextColor, null, TextUnitKt.getSp(13), null, null, null, 0L, null, null, 0L,
                ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                bodyStyle, composer2, 24576, 24960, 110568
            );
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(8.0F)), composer2, 6);

            Painter chevronPainter = ComposeImageResources.rememberIconPainter("chevron-down", composer2, 6);
            long chevronTint;
            if (isValidSelection) {
                composer2.startReplaceGroup(770048203);
                chevronTint = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(770049188);
                chevronTint = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            }
            Modifier chevronSizeMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(10.0F));
            boolean rotChanged = composer2.changed(chevronRotationState);
            Object cachedRotLayer = composer2.rememberedValue();
            if (rotChanged || cachedRotLayer == Composer.Companion.getEmpty()) {
                Function1 rotLayerFn = layerScope -> {
                    ((GraphicsLayerScope) layerScope).setRotationZ(
                        KotlinReflectBridge.unboxFloat(chevronRotationState.getValue())
                    );
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(rotLayerFn);
                cachedRotLayer = rotLayerFn;
            }
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                chevronPainter, "Select route",
                GraphicsLayerModifierKt.graphicsLayer(chevronSizeMod, (Function1) cachedRotLayer),
                chevronTint, composer2, 48 | Painter.$stable, 0
            );
            composer2.endNode();

            boolean menuExpanded = (Boolean) expandedState.getValue();
            Object cachedDismissFn = composer2.rememberedValue();
            if (cachedDismissFn == Composer.Companion.getEmpty()) {
                Function0 dismissFn = () -> {
                    expandedState.setValue(false);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(dismissFn);
                cachedDismissFn = dismissFn;
            }
            NebulaDropdownMenu.renderSection(
                menuExpanded,
                (Function0) cachedDismissFn,
                FACTOR,
                ComposeUnits.dp(340.0F),
                0L,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -1544301764,
                    true,
                    (Function2) (composer, number) -> RouteSelectorMenuUi.renderSearchHeader(
                        filteredRoutes, route, queryState, expandedState,
                        (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                ComposableLambdaKt.rememberComposableLambda(
                    2061031309,
                    true,
                    (Function3) (columnScope, composer, number) -> RouteSelectorMenuUi.renderMenuBody(
                        isValidSelection, selectedOptionName, route, filteredRoutes, navController,
                        expandedState, queryState,
                        (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                14159280,
                48
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSection(
                    routeSettingDescriptor, capturedMod, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static final class RegistryCallbackCleanup implements DisposableEffectResult {

        private final Function0 actionCallback;

        public RegistryCallbackCleanup(Function0 actionCallback) {
            this.actionCallback = actionCallback;
        }

        @Override
        public void dispose() {
            RouteRegistry.INSTANCE.removeActionCallback(this.actionCallback);
        }
    }

    public static final class ClearRouteSearchEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final MutableState expandedState;
        public final MutableState queryState;

        public ClearRouteSearchEffect(
            MutableState expandedState,
            MutableState queryState,
            Continuation continuation
        ) {
            super(2, continuation);
            this.expandedState = expandedState;
            this.queryState = queryState;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            if (!(Boolean) this.expandedState.getValue()) {
                this.queryState.setValue("");
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new ClearRouteSearchEffect(this.expandedState, this.queryState, continuation);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((ClearRouteSearchEffect) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }
}
