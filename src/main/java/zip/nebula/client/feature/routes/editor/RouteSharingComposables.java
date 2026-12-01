package zip.nebula.client.feature.routes.editor;

import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function5;
import zip.nebula.client.config.sharing.SharingEntry;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.feature.routes.RouteSharingCodec;
import zip.nebula.client.feature.routes.engine.RouteBase;
public final class RouteSharingComposables {
   public static final RouteSharingComposables INSTANCE = new RouteSharingComposables();
   public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1387997493, false, ((kotlin.jvm.functions.Function2) (composer, number) -> RouteSharingComposables.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
   public static Function5 composableLambda = ComposableLambdaKt.composableLambdaInstance(453925232, false, ((kotlin.jvm.functions.Function5) (rowScope, sharingEntry, boolVal, composer, number) -> RouteSharingComposables.renderContent((androidx.compose.foundation.layout.RowScope) rowScope, (SharingEntry) sharingEntry, ((java.lang.Boolean) boolVal).booleanValue(), (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
   public static Function5 primaryComposableLambda = ComposableLambdaKt.composableLambdaInstance(695792389, false, ((kotlin.jvm.functions.Function5) (rowScope, sharingEntry, boolVal, composer, number) -> RouteSharingComposables.renderContentPrimary((androidx.compose.foundation.layout.RowScope) rowScope, (SharingEntry) sharingEntry, ((java.lang.Boolean) boolVal).booleanValue(), (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

   public final Function2 getComposableContent() {
      return composableContent;
   }

   public final Function5 getComposableLambda() {
      return composableLambda;
   }

   public final Function5 getPrimaryComposableLambda() {
      return primaryComposableLambda;
   }

   private static final MutableTransitionState getMutableTransitionState(androidx.compose.runtime.State state) {
      return (MutableTransitionState)state.getValue();
   }

   public static final Unit resolveTarget() {
      MinecraftAccessor.getInstance().gui.setScreen(null);
      return Unit.INSTANCE;
   }

   public static final Unit resolveTargetPrimary() {
      MinecraftAccessor.getInstance().gui.setScreen(null);
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         androidx.compose.runtime.State transitionState = RouteSharingScreen.INSTANCE.getTransitionState();
         composer.startMovableGroup(-1869232870, getMutableTransitionState(transitionState));
         switch (RouteSharingScreen.resolveRouteSharingScreen(RouteSharingScreen.INSTANCE)) {
            case EXPORT:
               composer.startReplaceGroup(-1869230456);
               boolean flag = false;
               boolean matched = false;
               Object obj = composer.rememberedValue();
               boolean matched2 = false;
               Object item;
               if (obj == Composer.Companion.getEmpty()) {
                  Function0 action = RouteSharingComposables::resolveTarget;
                  composer.updateRememberedValue(action);
                  item = action;
               } else {
                  item = obj;
               }

               RouteSharingCodec.renderSectionPrimary((Function0)item, composer, 6);
               composer.endReplaceGroup();
               break;
            case IMPORT:
               composer.startReplaceGroup(-1869227570);
               if (!RouteSharingScreen.resolveItems(RouteSharingScreen.INSTANCE).isEmpty()) {
                  composer.startReplaceGroup(-2111450029);
                  List list = RouteSharingScreen.resolveItems(RouteSharingScreen.INSTANCE);
                  Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function0) RouteSharingComposables::resolveTargetPrimary));

                  RouteSharingCodec.renderSectionPrimary(list, (Function0)remembered, composer, 48);
                  composer.endReplaceGroup();
               } else {
                  composer.startReplaceGroup(-2111332787);
                  composer.endReplaceGroup();
               }

               composer.endReplaceGroup();
               break;
            default:
               composer.startReplaceGroup(-1869231768);
               composer.endReplaceGroup();
               throw new NoWhenBranchMatchedException();
         }

         composer.endMovableGroup();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(RowScope rowScope, SharingEntry sharingEntry, boolean flag, Composer composer, int idx) {
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer.changed(rowScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= ((idx & 64) == 0 ? composer.changed(sharingEntry) : composer.changedInstance(sharingEntry)) ? 32 : 16;
      }

      if (composer.shouldExecute((index & 1043) != 1042, index & 1)) {
         RouteSharingCodec.renderSectionPrimaryAlt(rowScope, sharingEntry, composer, 14 & index | (SharingEntry.STABLE_MASK | RouteBase.count) << 3 | 112 & index);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContentPrimary(RowScope rowScope, SharingEntry sharingEntry, boolean flag, Composer composer, int idx) {
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer.changed(rowScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= ((idx & 64) == 0 ? composer.changed(sharingEntry) : composer.changedInstance(sharingEntry)) ? 32 : 16;
      }

      if (composer.shouldExecute((index & 1043) != 1042, index & 1)) {
         RouteSharingCodec.renderSectionPrimaryAlt(rowScope, sharingEntry, composer, 14 & index | (SharingEntry.STABLE_MASK | RouteBase.count) << 3 | 112 & index);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   
}
