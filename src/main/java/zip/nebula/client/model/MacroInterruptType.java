package zip.nebula.client.model;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.player.InputReleaseMode;

public enum MacroInterruptType {
   BREAK(false, null, 2, null),
   AUTO_SELL(false, null, 2, null),
   AUTO_FORGE(false, null, 2, null),
   CONSUMABLES(false, null, 2, null),
   TUBA(false, null, 2, null),
   SKILL_CHECK(false, null, 2, null),
   VAMPIRE_IMPEL(false, null, 2, null),
   ARROW_REFILL(false, null, 2, null),
   GUMMY_BEAR(false, null, 2, null),
   SALT(false, null, 2, null),
   GRAPPLESHOT(false, null, 2, null),
   SHURIKEN(false, null, 2, null),
   TAP(false, null, 2, null),
   MISSING_SLAYER_INFO(false, null, 2, null),
   PRIMAL_FEAR(false, null, 2, null),
   JERRY(false, null, 2, null),
   BEACON(false, null, 2, null),
   TRAVEL(true, null, 2, null),
   LOBBY_SWAP(true, null, 2, null),
   SCHEDULER(true, null, 2, null),
   RECONNECT(true, null, 2, null),
   BANWAVE(true, null, 2, null),
   GUI_CHECK(true, InputReleaseMode.RELEASE_CLICKS),
   ITEM_CHECK(true, InputReleaseMode.SOFT),
   GRIEFER(true, null, 2, null),
   GUEST(true, null, 2, null),
   REACTION(true, null, 2, null),
   ARENA(true, InputReleaseMode.SOFT);

   public final boolean enabled;
   public final InputReleaseMode inputReleaseMode;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final InputReleaseMode getInputReleaseMode() {
      return this.inputReleaseMode;
   }


   private MacroInterruptType(boolean enabled2, InputReleaseMode inputReleaseMode2) {
      this.enabled = enabled2;
      this.inputReleaseMode = inputReleaseMode2;
   }

   MacroInterruptType(boolean flag, InputReleaseMode inputReleaseMode2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         inputReleaseMode2 = InputReleaseMode.FULL;
      }

      this(flag, inputReleaseMode2);
   }
}
