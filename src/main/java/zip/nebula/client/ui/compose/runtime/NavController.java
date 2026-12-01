package zip.nebula.client.ui.compose.runtime;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class NavController {
   public final MutableState currentRouteState;
   public final androidx.compose.runtime.State currentRoute;
   public final SnapshotStateList backStack;
   public static final int STABLE_MASK = 0;

   public final void replaceRoot(String str) {
      this.backStack.clear();
      this.backStack.add(str);
      this.currentRouteState.setValue(str);
   }

   public final androidx.compose.runtime.State getCurrentRoute() {
      return this.currentRoute;
   }

   public NavController(String str) {
      this.currentRouteState = ComposeStateUtils.mutableStateOf(str);
      this.currentRoute = this.currentRouteState;
      String[] strs = new String[]{str};
      this.backStack = SnapshotStateKt.mutableStateListOf(strs);
   }

   public final void navigate(String str) {
      this.currentRouteState.setValue(str);
      this.backStack.add(str);
   }
}
