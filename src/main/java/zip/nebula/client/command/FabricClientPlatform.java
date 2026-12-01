package zip.nebula.client.command;

import com.mojang.brigadier.CommandDispatcher;
import dev.rollczi.litecommands.identifier.Identifier;
import dev.rollczi.litecommands.permission.PermissionService;
import dev.rollczi.litecommands.platform.AbstractPlatformSender;
import dev.rollczi.litecommands.platform.PlatformSender;
import dev.rollczi.litecommands.platform.PlatformSenderFactory;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBuildContext;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public class FabricClientPlatform extends FabricCommandPlatform {
   @Override
   public PlatformSenderFactory getSenderFactory() {
      return new dev.rollczi.litecommands.platform.PlatformSenderFactory() {
         @Override
         public dev.rollczi.litecommands.platform.PlatformSender create(java.lang.Object obj) {
            try {
               return (FabricClientPlatform.this).wrapSender(((net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource) obj));
            } catch (Throwable _t) {
               throw KotlinResultUtils.sneakyThrow(_t);
            }
         }
      };
   }

   @Override
   public PlatformSender createSender(Object obj) {
      return this.wrapSender((FabricClientCommandSource)obj);
   }

   public void registerClientCommands(CommandDispatcher commandDispatcher, CommandBuildContext commandBuildContext) {
      this.registerAllCommands(commandDispatcher);
   }

   @Override
   public void registerPlatformHooks() {
      if (!enabled) {
         throw new UnsupportedOperationException("The current 'fabric-api' does not include fabric-command-api-v2. Please update 'fabric-api'");
      } else {
         ClientCommandRegistrationCallback.EVENT.register(((net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback) (arg, commandBuildContext) -> (this).registerClientCommands(arg, commandBuildContext)));
      }
   }

   public FabricClientPlatform(FabricPlatformSettings fabricPlatformSettings, PermissionService permissionService2) {
      super(fabricPlatformSettings, permissionService2);
   }

   public PlatformSender wrapSender(FabricClientCommandSource fabricClientCommandSource) {
      return new FabricClientPlatform.FabricCommandSender(fabricClientCommandSource);
   }

   public static class FabricCommandSender extends AbstractPlatformSender {
      public final FabricClientCommandSource source;
      public static int senderGuardToken;

      public static int getSenderGuardToken() {
         return senderGuardToken;
      }

      public static void setSenderGuardToken(int idx) {
         senderGuardToken = idx;
      }


      @Override
      public String getName() {
         return this.source.getPlayer().getGameProfile().name();
      }

      public FabricCommandSender(FabricClientCommandSource source2) {
         this.source = source2;
      }

      static {
         if (getSenderGuardToken() == 0) {
            setSenderGuardToken(110);
         }
      }

      @Override
      public Object getHandle() {
         return this.source;
      }

      @Override
      public Identifier getIdentifier() {
         return Identifier.of(this.source.getEntity().getUUID());
      }
   }
}
