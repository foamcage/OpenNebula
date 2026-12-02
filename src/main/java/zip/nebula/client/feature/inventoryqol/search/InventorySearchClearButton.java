package zip.nebula.client.feature.inventoryqol.search;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.text.input.TextFieldValue;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class InventorySearchClearButton {

    public static final InventorySearchClearButton INSTANCE = new InventorySearchClearButton();
    public static Function2 function = ComposableLambdaKt.composableLambdaInstance(
            658234255,
            false,
            (Function2) (composer, number) -> InventorySearchClearButton.composeContent((Composer) composer, ((Number) number).intValue())
    );

    public final Function2 getFunction() {
        return function;
    }

    public static final Unit runCallback() {
        TextFieldValue cleared = KotlinReflectBridge.newSynthetic(
                TextFieldValue.class,
                "(Landroidx/compose/ui/text/AnnotatedString;JLandroidx/compose/ui/text/TextRange;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                "", 0L, null, 6, null
        );
        InventorySearchFeature.processInventorySearchFeatureExtra(InventorySearchFeature.INSTANCE, cleared);
        int currentCount = InventorySearchFeature.computeCount(InventorySearchFeature.INSTANCE);
        InventorySearchFeature.processInventorySearchFeatureAlt(InventorySearchFeature.INSTANCE, currentCount + 1);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            if (!InventorySearchFeature.computeTextFieldValue(InventorySearchFeature.INSTANCE).getText().isEmpty()) {
                composer.startReplaceGroup(-1363880095);
                Object cachedAction = composer.rememberedValue();
                if (cachedAction == Composer.Companion.getEmpty()) {
                    cachedAction = (Function0) InventorySearchClearButton::runCallback;
                    composer.updateRememberedValue(cachedAction);
                }
                NebulaUiPrimitives.renderSectionAlt(
                        "x",
                        "Clear",
                        (Function0) cachedAction,
                        null,
                        false,
                        false,
                        false,
                        ComposeUnits.dp(20.0F),
                        ComposeUnits.dp(10.0F),
                        composer,
                        113246646,
                        120
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1363494765);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
