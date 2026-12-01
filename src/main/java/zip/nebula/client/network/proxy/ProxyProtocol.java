package zip.nebula.client.network.proxy;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum ProxyProtocol {
   SOCKS5,
   SOCKS4,
   HTTP;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
