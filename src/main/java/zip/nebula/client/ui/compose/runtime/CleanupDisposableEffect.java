package zip.nebula.client.ui.compose.runtime;

import androidx.compose.runtime.DisposableEffectResult;
import zip.nebula.client.ui.hud.layout.HudEditorState;

public final class CleanupDisposableEffect implements DisposableEffectResult {
   @Override
   public void dispose() {
      HudEditorState.INSTANCE.setInspectorPanelBounds(null);
   }
}
