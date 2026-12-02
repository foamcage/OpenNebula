package zip.nebula.client.ui.widget.input.picker;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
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
import zip.nebula.client.feature.miningqol.forge.ForgeRecipe;
import zip.nebula.client.feature.miningqol.forge.ForgeRecipeCatalog;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.ItemPickerDialogWidget;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ForgeRecipePickerUi {

    private ForgeRecipePickerUi() {
    }

    public static void renderRecipeDropdown(
        boolean expanded,
        String selectedId,
        double timeMultiplier,
        Function0 onDismiss,
        Function1 onSelectRecipe,
        Composer composer2,
        int idx
    ) {
        composer2 = composer2.startRestartGroup(-1218575274);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(expanded) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(selectedId) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(timeMultiplier) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(onDismiss) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(onSelectRecipe) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            MutableState queryState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf("")
            );
            String queryText = (String) queryState.getValue();
            boolean queryChanged = composer2.changed(queryText);
            Object cachedFiltered = composer2.rememberedValue();
            if (queryChanged || cachedFiltered == Composer.Companion.getEmpty()) {
                List<ForgeRecipe> filtered = filterRecipes((String) queryState.getValue());
                composer2.updateRememberedValue(filtered);
                cachedFiltered = filtered;
            }
            List filteredRecipes = (List) cachedFiltered;

            boolean expandedChanged = (index & 14) == 4;
            Function2 clearSearchEffect = (Function2) ComposeStateUtils.remember(
                composer2, expandedChanged, () -> new ClearSearchOnCloseEffect(expanded, queryState, null)
            );
            EffectsKt.LaunchedEffect(expanded, clearSearchEffect, composer2, 14 & index);

            NebulaDropdownMenu.renderSection(
                expanded,
                onDismiss,
                ItemPickerDialogWidget.SECONDARY_FACTOR,
                ComposeUnits.dp(340.0F),
                0L,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    9779160,
                    true,
                    (Function2) (composer, number) -> renderSearchHeader(
                        filteredRecipes, onSelectRecipe, queryState, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                ComposableLambdaKt.rememberComposableLambda(
                    -1948848151,
                    true,
                    (Function3) (columnScope, composer, number) -> renderRecipeList(
                        selectedId, onSelectRecipe, filteredRecipes, timeMultiplier,
                        (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                14159232 | 14 & index | 112 & index >> 6,
                48
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderRecipeDropdown(
                    expanded, selectedId, timeMultiplier, onDismiss, onSelectRecipe,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static List<ForgeRecipe> filterRecipes(String query) {
        String trimmed = StringsKt.trim(query).toString();
        boolean blank = StringsKt.isBlank(query);
        List<ForgeRecipe> result = new ArrayList<>();
        for (Object item : ForgeRecipeCatalog.INSTANCE.getITEMS()) {
            ForgeRecipe recipe = (ForgeRecipe) item;
            if (blank || StringsKt.contains(recipe.getActiveLabel(), trimmed, true)) {
                result.add(recipe);
            }
        }
        return result;
    }

    public static Unit renderSearchHeader(
        List filteredRecipes,
        Function1 onSelectRecipe,
        MutableState queryState,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            FocusRequester focusRequester = (FocusRequester) ComposeStateUtils.remember(
                composer, () -> new FocusRequester()
            );
            Function2 requestFocusEffect = (Function2) ComposeStateUtils.remember(
                composer, () -> new RequestSearchFocusEffect(focusRequester, null)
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
            boolean submitDepsChanged = composer.changedInstance(filteredRecipes) | composer.changed(onSelectRecipe);
            Object cachedSubmitFn = composer.rememberedValue();
            if (submitDepsChanged || cachedSubmitFn == Composer.Companion.getEmpty()) {
                Function0 submitFn = () -> {
                    ForgeRecipe single = (ForgeRecipe) CollectionsKt.singleOrNull(filteredRecipes);
                    if (single != null) {
                        onSelectRecipe.invoke(single.getLabel());
                    }
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(submitFn);
                cachedSubmitFn = submitFn;
            }
            NebulaUiPrimitives.renderSection(
                currentQuery, (Function1) cachedQueryCb, searchMod,
                "Search items...", "search", false, false, null, 0, null, null,
                focusRequester, null, (Function0) cachedSubmitFn, composer, 28080, 48, 6112
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderRecipeList(
        String selectedId,
        Function1 onSelectRecipe,
        List filteredRecipes,
        double timeMultiplier,
        ColumnScope columnScope,
        Composer composer2,
        int idx
    ) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            boolean isEmptySelected = selectedId == null;
            boolean cbChanged = composer2.changed(onSelectRecipe);
            Object cachedClearFn = composer2.rememberedValue();
            if (cbChanged || cachedClearFn == Composer.Companion.getEmpty()) {
                Function0 clearFn = () -> {
                    onSelectRecipe.invoke(null);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(clearFn);
                cachedClearFn = clearFn;
            }
            NebulaDropdownMenu.renderSection(
                (Function0) cachedClearFn,
                null,
                isEmptySelected,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -1475319740,
                    true,
                    (Function3) (rowScope, composer, number) -> renderEmptyOptionRow(
                        selectedId, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                24576,
                10
            );
            for (Object item : filteredRecipes) {
                final ForgeRecipe recipe = (ForgeRecipe) item;
                boolean isSelected = Objects.equals(recipe.getLabel(), selectedId);
                boolean itemDepsChanged = composer2.changed(onSelectRecipe) | composer2.changedInstance(recipe);
                Object cachedSelectFn = composer2.rememberedValue();
                if (itemDepsChanged || cachedSelectFn == Composer.Companion.getEmpty()) {
                    Function0 selectFn = () -> {
                        onSelectRecipe.invoke(recipe.getLabel());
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
                        -279477310,
                        true,
                        (Function3) (rowScope, composer, number) -> renderRecipeOptionRow(
                            recipe, isSelected, timeMultiplier,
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
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderEmptyOptionRow(String selectedId, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long textColor;
            if (selectedId == null) {
                composer.startReplaceGroup(-443057519);
                textColor = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-443056074);
                textColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F);
                composer.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Empty", null, textColor, null, TextUnitKt.getSp(13), null, null, null,
                0L, null, null, 0L, 0, false, 0, 0, null, bodyStyle, composer, 24582, 0, 131050
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderRecipeOptionRow(
        ForgeRecipe forgeRecipe,
        boolean isSelected,
        double timeMultiplier,
        RowScope rowScope,
        Composer composer,
        int idx
    ) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier iconMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(16.0F));
            boolean recipeChanged = composer.changedInstance(forgeRecipe);
            Object cachedStackFn = composer.rememberedValue();
            if (recipeChanged || cachedStackFn == Composer.Companion.getEmpty()) {
                Function0 stackFn = () -> ItemPickerGridUi.resolveItemStack(forgeRecipe.getLabel(), forgeRecipe);
                composer.updateRememberedValue(stackFn);
                cachedStackFn = stackFn;
            }
            BoxKt.Box(
                ComposeGuiBridge.invokeWithDefaultsAlt(iconMod, false, false, null, (Function0) cachedStackFn, 7, null),
                composer, 0
            );
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(8.0F)), composer, 6);

            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long nameColor;
            if (isSelected) {
                composer.startReplaceGroup(2005254383);
                nameColor = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(2005255373);
                nameColor = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
            }
            Modifier nameMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                forgeRecipe.getActiveLabel(), nameMod, nameColor, null, TextUnitKt.getSp(13),
                null, null, null, 0L, null, null, 0L, ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null, bodyStyle, composer, 24576, 24960, 110568
            );
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(8.0F)), composer, 6);

            String durationStr = KotlinStdlib.durationToString(
                ItemPickerGridUi.computeForgeDuration(forgeRecipe, timeMultiplier)
            );
            long durationColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                durationStr, null, durationColor, null, TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 24576, 114666
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class ClearSearchOnCloseEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final boolean enabled;
        public final MutableState queryState;

        public ClearSearchOnCloseEffect(boolean enabled, MutableState queryState, Continuation continuation) {
            super(2, continuation);
            this.enabled = enabled;
            this.queryState = queryState;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            if (!this.enabled) {
                this.queryState.setValue("");
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new ClearSearchOnCloseEffect(this.enabled, this.queryState, continuation);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((ClearSearchOnCloseEffect) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class RequestSearchFocusEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final FocusRequester focusRequester;

        public RequestSearchFocusEffect(FocusRequester focusRequester, Continuation continuation) {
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
            return new RequestSearchFocusEffect(this.focusRequester, continuation);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((RequestSearchFocusEffect) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }
}
