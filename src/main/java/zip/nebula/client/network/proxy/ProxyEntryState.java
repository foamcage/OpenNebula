package zip.nebula.client.network.proxy;

import androidx.compose.runtime.MutableState;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class ProxyEntryState {
   public final int index;
   public final MutableState statusState;

   public ProxyEntryState(int index2, ProxyEntry proxyEntry) {
      this.index = index2;
      this.statusState = ComposeStateUtils.mutableStateOf(proxyEntry);
   }

   public final int getIndex() {
      return this.index;
   }

   public final ProxyEntry getStatus() {
      androidx.compose.runtime.State statusState2 = this.statusState;
      return (ProxyEntry)statusState2.getValue();
   }

   public final void setStatus(ProxyEntry proxyEntry) {
      MutableState statusState2 = this.statusState;
      statusState2.setValue(proxyEntry);
   }
}
