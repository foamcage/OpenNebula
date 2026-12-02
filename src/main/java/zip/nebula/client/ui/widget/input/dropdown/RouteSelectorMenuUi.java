package zip.nebula.client.ui.widget.input.dropdown;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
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
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class RouteSelectorMenuUi {

    private RouteSelectorMenuUi() {
    }

    public static Unit renderSearchHeader(
        List filteredRoutes,
        RouteOptionSetting routeOptionSetting,
        MutableState queryState,
        MutableState expandedState,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            FocusRequester focusRequester = (FocusRequester) ComposeStateUtils.remember(
                composer, () -> new FocusRequester()
            );
            Function2 requestFocusEffect = (Function2) ComposeStateUtils.remember(
                composer, () -> new RequestRouteFocusEffect(focusRequester, null)
            );
            EffectsKt.LaunchedEffect(Unit.INSTANCE, requestFocusEffect, composer, 6);

            String currentQuery = (String) queryState.getValue();
            Modifier searchMod = ComposeLayout.paddingAll(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(8.0F)
            );
            Object cachedQueryCb = composer.rememberedValue();
            if (cachedQueryCb == Composer.Companion.getEmpty()) {
                Function1 queryCb = str -> {
                    queryState.setValue((String) str);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(queryCb);
                cachedQueryCb = queryCb;
            }
            boolean submitDepsChanged = composer.changedInstance(filteredRoutes)
                | composer.changedInstance(routeOptionSetting);
            Object cachedSubmitFn = composer.rememberedValue();
            if (submitDepsChanged || cachedSubmitFn == Composer.Companion.getEmpty()) {
                Function0 submitFn = () -> {
                    NamedSettingOption single = (NamedSettingOption) CollectionsKt.singleOrNull(filteredRoutes);
                    if (single != null) {
                        routeOptionSetting.selectOptionByName(single.getDisplayName());
                        expandedState.setValue(false);
                    }
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(submitFn);
                cachedSubmitFn = submitFn;
            }
            NebulaUiPrimitives.renderSection(
                currentQuery, (Function1) cachedQueryCb, searchMod,
                "Search routes...", "search", false, false, null, 0, null, null,
                focusRequester, null, (Function0) cachedSubmitFn, composer, 28080, 48, 6112
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderMenuBody(
        boolean isValidSelection,
        String selectedOptionName,
        RouteOptionSetting routeOptionSetting,
        List filteredRoutes,
        NavController navController,
        MutableState expandedState,
        MutableState queryState,
        ColumnScope columnScope,
        Composer composer2,
        int idx
    ) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            if (!isValidSelection) {
                composer2.startReplaceGroup(-668660377);
                Modifier bannerMod = ComposeLayout.paddingHV(
                    ComposeGraphics.backgroundDefault(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer2, 6), 0.08F),
                        null, 2
                    ),
                    ComposeUnits.dp(12.0F),
                    ComposeUnits.dp(8.0F)
                );
                MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                    Alignment.Companion.getCenterVertically(),
                    composer2,
                    54
                );
                ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, bannerMod);
                Painter warnPainter = ComposeImageResources.rememberIconPainter("alert-triangle", composer2, 6);
                long errorColor = ThemeColors.INSTANCE.error(composer2, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    warnPainter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)),
                    errorColor, composer2, 432 | Painter.$stable, 0
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "This saved route no longer exists or has the wrong type.",
                    null, errorColor, null, TextUnitKt.getSp(12), null, null, null,
                    0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24582, 0, 131050
                );
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-667710475);
                composer2.endReplaceGroup();
            }

            boolean isNoneSelected = selectedOptionName.isEmpty();
            boolean routeChanged = composer2.changedInstance(routeOptionSetting);
            Object cachedClearFn = composer2.rememberedValue();
            if (routeChanged || cachedClearFn == Composer.Companion.getEmpty()) {
                Function0 clearFn = () -> {
                    routeOptionSetting.selectOptionByName("");
                    expandedState.setValue(false);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(clearFn);
                cachedClearFn = clearFn;
            }
            NebulaDropdownMenu.renderSection(
                (Function0) cachedClearFn,
                null,
                isNoneSelected,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -1175486808,
                    true,
                    (Function3) (rowScope, composer, number) -> renderNoRouteOptionRow(
                        selectedOptionName, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                24576,
                10
            );

            if (filteredRoutes.isEmpty()) {
                composer2.startReplaceGroup(-667108331);
                String rawQuery = (String) queryState.getValue();
                String emptyText = StringsKt.isBlank(rawQuery)
                    ? "No compatible routes"
                    : "No routes match \"" + StringsKt.trim(rawQuery).toString() + "\"";
                long emptyColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                Modifier emptyMod = ComposeLayout.paddingHV(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(12.0F),
                    ComposeUnits.dp(10.0F)
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    emptyText, emptyMod, emptyColor, null, TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24624, 0, 131048
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-666662830);
                for (Object item : filteredRoutes) {
                    final NamedSettingOption option = (NamedSettingOption) item;
                    boolean isSelected = Objects.equals(option.getDisplayName(), selectedOptionName);
                    boolean itemDepsChanged = composer2.changedInstance(routeOptionSetting)
                        | composer2.changedInstance(option);
                    Object cachedSelectFn = composer2.rememberedValue();
                    if (itemDepsChanged || cachedSelectFn == Composer.Companion.getEmpty()) {
                        Function0 selectFn = () -> {
                            routeOptionSetting.selectOptionByName(option.getDisplayName());
                            expandedState.setValue(false);
                            return Unit.INSTANCE;
                        };
                        composer2.updateRememberedValue(selectFn);
                        cachedSelectFn = selectFn;
                    }
                    NebulaDropdownMenu.renderSection(
                        (Function0) cachedSelectFn,
                        null,
                        isSelected,
                        null,
                        ComposableLambdaKt.rememberComposableLambda(
                            -1209264789,
                            true,
                            (Function3) (rowScope, composer, number) -> renderRouteOptionRow(
                                option, selectedOptionName,
                                (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                        ),
                        composer2,
                        24576,
                        10
                    );
                }
                composer2.endReplaceGroup();
            }

            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.height(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(1.0F)
                    ),
                    ThemeColors.INSTANCE.divider(composer2, 6),
                    null, 2
                ),
                composer2, 0
            );

            boolean navChanged = composer2.changedInstance(navController);
            Function0 openEditorFn = (Function0) ComposeStateUtils.remember(
                composer2,
                navChanged,
                () -> (Function0) (() -> {
                    expandedState.setValue(false);
                    navController.replaceRoot("routes");
                    return Unit.INSTANCE;
                })
            );
            NebulaDropdownMenu.renderSection(
                openEditorFn,
                null,
                false,
                null,
                OpenRoutesEditorButton.INSTANCE.getComposableLambda(),
                composer2,
                24576,
                14
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderNoRouteOptionRow(
        String selectedOptionName,
        RowScope rowScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long textColor;
            if (selectedOptionName.isEmpty()) {
                composer.startReplaceGroup(-66417547);
                textColor = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-66416555);
                textColor = ThemeColors.INSTANCE.onSurface(composer, 6);
                composer.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "No route selected", null, textColor, null, TextUnitKt.getSp(13),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                bodyStyle, composer, 24582, 0, 131050
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderRouteOptionRow(
        NamedSettingOption option,
        String selectedOptionName,
        RowScope rowScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String displayName = option.getDisplayName();
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long textColor;
            if (Objects.equals(displayName, selectedOptionName)) {
                composer.startReplaceGroup(1832681944);
                textColor = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1832682934);
                textColor = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                displayName, null, textColor, null, TextUnitKt.getSp(13),
                null, null, null, 0L, null, null, 0L, ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null, bodyStyle, composer, 24576, 24960, 110570
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class OpenRoutesEditorButton {

        public static final OpenRoutesEditorButton INSTANCE = new OpenRoutesEditorButton();
        public static Function3 composableLambda = ComposableLambdaKt.composableLambdaInstance(
            -817692257,
            false,
            (Function3) (rowScope, composer, number) -> renderContent(
                (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
            )
        );

        public Function3 getComposableLambda() {
            return composableLambda;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static Unit renderContent(RowScope rowScope, Composer composer, int idx) {
            if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                Painter mapPainter = ComposeImageResources.rememberIconPainter("map-plus", composer, 6);
                long primaryColor = ThemeColors.INSTANCE.primary(composer, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    mapPainter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(15.0F)),
                    primaryColor, composer, 432 | Painter.$stable, 0
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(8.0F)), composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Open Routes Editor", null, ThemeColors.INSTANCE.primary(composer, 6),
                    null, TextUnitKt.getSp(13), null, null, null, 0L, null, null, 0L,
                    0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24582, 0, 131050
                );
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }

    public static final class RequestRouteFocusEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final FocusRequester focusRequester;

        public RequestRouteFocusEffect(FocusRequester focusRequester, Continuation continuation) {
            super(2, continuation);
            this.focusRequester = focusRequester;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new RequestRouteFocusEffect(this.focusRequester, continuation);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((RequestRouteFocusEffect) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }
}
