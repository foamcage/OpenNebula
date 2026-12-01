package zip.nebula.client.command;

import dev.rollczi.litecommands.message.LiteMessages;
import dev.rollczi.litecommands.message.MessageKey;

public class CommandMessageProvider extends LiteMessages {
   public static final MessageKey worldnotexist = MessageKey.of("world-not-exist", ((java.util.function.Function) str -> CommandMessageProvider.msgLambda_0((java.lang.String) str)));
   public static final MessageKey playernotfound = MessageKey.of("player-not-found", ((java.util.function.Function) str -> CommandMessageProvider.msgLambda_1((java.lang.String) str)));
   public static final MessageKey onlyplayer = MessageKey.of("only-player", ((java.util.function.Function) voidVal -> CommandMessageProvider.msgLambda_2((java.lang.Void) voidVal)));

   public static Object msgLambda_2(Void voidVal) {
      return "\u00a7cOnly player can execute this command! (PLAYER_ONLY)";
   }

   public static Object msgLambda_1(String str) {
      return "\u00a7cPlayer " + str + " not found! (PLAYER_NOT_FOUND)";
   }

   public static Object msgLambda_0(String str) {
      return "\u00a7cWorld " + str + " doesn't exist! (WORLD_NOT_EXIST)";
   }
}
