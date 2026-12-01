package zip.nebula.client.feature.routes.editor;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class RouteSharingScreen extends ComposeScreen {
   public static final RouteSharingScreen INSTANCE = new RouteSharingScreen();
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(RouteSharingScreen.Mode.EXPORT);
   public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());

   public RouteSharingScreen() {
      super("route-sharing", true);
   }

   private RouteSharingScreen.Mode resolveTarget() {
      androidx.compose.runtime.State state = uiState;
      return (RouteSharingScreen.Mode)state.getValue();
   }

   private void updateState(RouteSharingScreen.Mode mode) {
      MutableState state = uiState;
      state.setValue(mode);
   }

   private List resolveItems() {
      androidx.compose.runtime.State state = primaryUiState;
      return (List)state.getValue();
   }

   private void updateItems(List list) {
      MutableState state = primaryUiState;
      state.setValue(list);
   }

   public final void processTarget() {
      this.updateState(RouteSharingScreen.Mode.EXPORT);
      this.updateItems(CollectionsKt.emptyList());
   }

   public final void applyItems(List list) {
      this.updateState(RouteSharingScreen.Mode.IMPORT);
      this.updateItems(list);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1569482673);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         NebulaTheme.provideTheme(null, null, null, RouteSharingComposables.INSTANCE.getComposableContent(), composer2, 3072, 7);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteSharingScreen.renderContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderContent(RouteSharingScreen routeSharingScreen, int idx, Composer composer, int changed) {
      routeSharingScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final RouteSharingScreen.Mode resolveRouteSharingScreen(RouteSharingScreen routeSharingScreen) {
      return routeSharingScreen.resolveTarget();
   }

   public static final List resolveItems(RouteSharingScreen routeSharingScreen) {
      return routeSharingScreen.resolveItems();
   }

   public static enum Mode {
      EXPORT,
      IMPORT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
