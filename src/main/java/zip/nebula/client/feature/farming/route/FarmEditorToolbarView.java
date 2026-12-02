package zip.nebula.client.feature.farming.route;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.painter.Painter;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class FarmEditorToolbarView {
    public static final FarmEditorToolbarView INSTANCE = new FarmEditorToolbarView();
    public static Function2 function = ComposableLambdaKt.composableLambdaInstance(
        1700243983,
        false,
        (Function2) (composer, number) -> FarmEditorToolbarView.composeContent((Composer) composer, ((Number) number).intValue())
    );
    public static Function2 functionPrimary = ComposableLambdaKt.composableLambdaInstance(
        1307245038,
        false,
        (Function2) (composer, number) -> FarmEditorToolbarView.composeContentPrimary((Composer) composer, ((Number) number).intValue())
    );
    public static Function2 functionSecondary = ComposableLambdaKt.composableLambdaInstance(
        709623141,
        false,
        (Function2) (composer, number) -> FarmEditorToolbarView.composeContentSecondary((Composer) composer, ((Number) number).intValue())
    );
    public static Function2 functionFallback = ComposableLambdaKt.composableLambdaInstance(
        1049336348,
        false,
        (Function2) (composer, number) -> FarmEditorToolbarView.composeContentFallback((Composer) composer, ((Number) number).intValue())
    );
    public static Function2 functionExtra = ComposableLambdaKt.composableLambdaInstance(
        1452409428,
        false,
        (Function2) (composer, number) -> FarmEditorToolbarView.composeContentExtra((Composer) composer, ((Number) number).intValue())
    );
    public static Function2 functionAux = ComposableLambdaKt.composableLambdaInstance(
        -1730449141,
        false,
        (Function2) (composer, number) -> FarmEditorToolbarView.composeContentAux((Composer) composer, ((Number) number).intValue())
    );
    public static Function2 functionNext = ComposableLambdaKt.composableLambdaInstance(
        547711600,
        false,
        (Function2) (composer, number) -> FarmEditorToolbarView.composeContentNext((Composer) composer, ((Number) number).intValue())
    );

    public final Function2 getFunction() {
        return function;
    }

    public final Function2 getFunctionPrimary() {
        return functionPrimary;
    }

    public final Function2 getFunctionSecondary() {
        return functionSecondary;
    }

    public final Function2 getFunctionFallback() {
        return functionFallback;
    }

    public final Function2 getFunctionExtra() {
        return functionExtra;
    }

    public final Function2 getFunctionAux() {
        return functionAux;
    }

    public final Function2 getFunctionNext() {
        return functionNext;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object remembered = ComposeStateUtils.remember(composer, () -> (Function0) () -> {
                FarmEditorFeature.INSTANCE.updateStatePending();
                return Unit.INSTANCE;
            });
            float dpSize = ComposeUnits.dp(28.0F);
            boolean isUiStateAux = FarmEditorFeature.INSTANCE.isUiStateAux();
            NebulaUiPrimitives.renderSectionAlt("rotate-ccw", "Undo", (Function0) remembered, null, isUiStateAux, false, false, dpSize, 0.0F, composer, 12582966, 360);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentPrimary(Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Function0 closeRef = () -> {
                    FarmEditorFeature.INSTANCE.resetStatePrimary();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(closeRef);
                item = closeRef;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSectionAlt("x", "Close", (Function0) item, null, false, false, false, ComposeUnits.dp(28.0F), 0.0F, composer, 12582966, 376);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit runCallback() {
        FarmEditorFeature.INSTANCE.applyEnabledFallback(true);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Function0 action = FarmEditorToolbarView::runCallback;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = obj;
            }
            ButtonStyleVariant style = FarmEditorFeature.INSTANCE.canHandleEnabled(true)
                ? ButtonStyleVariant.Primary
                : ButtonStyleVariant.Secondary;
            NebulaUiPrimitives.renderSection(
                "Flip sideways",
                (Function0) item,
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                "flip-horizontal-2",
                style,
                false,
                composer,
                3510,
                32
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit runCallbackPrimary() {
        FarmEditorFeature.INSTANCE.applyEnabledFallback(false);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentFallback(Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Function0 action = FarmEditorToolbarView::runCallbackPrimary;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = obj;
            }
            ButtonStyleVariant style = FarmEditorFeature.INSTANCE.canHandleEnabled(false)
                ? ButtonStyleVariant.Primary
                : ButtonStyleVariant.Secondary;
            NebulaUiPrimitives.renderSection(
                "Flip lengthwise",
                (Function0) item,
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                "flip-vertical-2",
                style,
                false,
                composer,
                3510,
                32
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Painter painter = ComposeImageResources.rememberIconPainter("lock", composer, 6);
            long color = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
            Modifier modifier = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(11.0F));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Locked", modifier, color, composer, 432 | Painter.$stable, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAux(Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    FarmEditorFeature.INSTANCE.updateStatePrimary();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(
                "Use current",
                (Function0) item,
                ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(24.0F)),
                "refresh-cw",
                null,
                false,
                composer,
                3462,
                48
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentNext(Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Painter painter = ComposeImageResources.rememberIconPainter("info", composer, 6);
            long color = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
            Modifier modifier = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Info", modifier, color, composer, 432 | Painter.$stable, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
