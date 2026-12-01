package zip.nebula.client.feature.farming.route;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.painter.Painter;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.reflect.KFunction;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class FarmEditorToolbarView {
   public static final FarmEditorToolbarView INSTANCE = new FarmEditorToolbarView();
   public static Function2 function = ComposableLambdaKt.composableLambdaInstance(1700243983, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmEditorToolbarView.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
   public static Function2 functionPrimary = ComposableLambdaKt.composableLambdaInstance(1307245038, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmEditorToolbarView.composeContentPrimary((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
   public static Function2 functionSecondary = ComposableLambdaKt.composableLambdaInstance(709623141, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmEditorToolbarView.composeContentSecondary((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
   public static Function2 functionFallback = ComposableLambdaKt.composableLambdaInstance(1049336348, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmEditorToolbarView.composeContentFallback((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
   public static Function2 functionExtra = ComposableLambdaKt.composableLambdaInstance(1452409428, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmEditorToolbarView.composeContentExtra((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
   public static Function2 functionAux = ComposableLambdaKt.composableLambdaInstance(-1730449141, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmEditorToolbarView.composeContentAux((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
   public static Function2 functionNext = ComposableLambdaKt.composableLambdaInstance(547711600, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmEditorToolbarView.composeContentNext((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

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
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit composeContent(Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function0) () -> { ((FarmEditorFeature)FarmEditorFeature.INSTANCE).updateStatePending(); return kotlin.Unit.INSTANCE; }));

         KFunction kFunction = (KFunction)remembered;
         byte sizeDp = 28;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         boolean isUiStateAux = FarmEditorFeature.INSTANCE.isUiStateAux();
         NebulaUiPrimitives.renderSectionAlt("rotate-ccw", "Undo", (Function0)kFunction, null, isUiStateAux, false, false, dpSize, 0.0F, composer, 12582966, 360);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit composeContentPrimary(Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         String str = "x";
         String text = "Close";
         Object obj = composer.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            String text2 = "Close";
            String text3 = "x";
            kotlin.jvm.functions.Function0 closeRef = ((kotlin.jvm.functions.Function0) () -> { ((FarmEditorFeature)FarmEditorFeature.INSTANCE).resetStatePrimary(); return kotlin.Unit.INSTANCE; });
            str = text3;
            text = text2;
            composer.updateRememberedValue(closeRef);
            item = closeRef;
         } else {
            item = obj;
         }

         item = (Function0)item;
         byte sizeDp = 28;
         NebulaUiPrimitives.renderSectionAlt(
            str, text, (Function0)item, null, false, false, false, ComposeUnits.dp((float)sizeDp), 0.0F, composer, 12582966, 376
         );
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
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit composeContentSecondary(Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         String str = "Flip sideways";
         Object obj = composer.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            String text = "Flip sideways";
            item = ((kotlin.jvm.functions.Function0) FarmEditorToolbarView::runCallback);
            str = text;
            Function0 action = (Function0)item;
            composer.updateRememberedValue(action);
            item = action;
         } else {
            item = obj;
         }

         NebulaUiPrimitives.renderSection(
            str,
            (Function0)item,
            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
            "flip-horizontal-2",
            FarmEditorFeature.INSTANCE.canHandleEnabled(true) ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary,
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
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit composeContentFallback(Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         String str = "Flip lengthwise";
         Object obj = composer.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            String text = "Flip lengthwise";
            item = ((kotlin.jvm.functions.Function0) FarmEditorToolbarView::runCallbackPrimary);
            str = text;
            Function0 action = (Function0)item;
            composer.updateRememberedValue(action);
            item = action;
         } else {
            item = obj;
         }

         NebulaUiPrimitives.renderSection(
            str,
            (Function0)item,
            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
            "flip-vertical-2",
            FarmEditorFeature.INSTANCE.canHandleEnabled(false) ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary,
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
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit composeContentExtra(Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         Painter painter = ComposeImageResources.rememberIconPainter("lock", composer, 6);
         long color = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 11;
         Modifier modifier = ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp));
         ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Locked", modifier, color, composer, 432 | Painter.$stable, 0);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit composeContentAux(Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         String str = "Use current";
         Object obj = composer.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            String text = "Use current";
            item = ((kotlin.jvm.functions.Function0) () -> { ((FarmEditorFeature)(FarmEditorFeature.INSTANCE)).updateStatePrimary(); return kotlin.Unit.INSTANCE; });
            str = text;
            Object kFunction = item;
            composer.updateRememberedValue(kFunction);
            item = kFunction;
         } else {
            item = obj;
         }

         item = (Function0)item;
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 24;
         NebulaUiPrimitives.renderSection(
            str,
            (Function0)item,
            ComposeLayout.height(Companion, ComposeUnits.dp((float)sizeDp)),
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
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit composeContentNext(Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         Painter painter = ComposeImageResources.rememberIconPainter("info", composer, 6);
         long color = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 13;
         Modifier modifier = ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp));
         ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Info", modifier, color, composer, 432 | Painter.$stable, 0);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }



}
