package zip.nebula.client.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import dev.rollczi.litecommands.argument.parser.input.ParseableInput;
import dev.rollczi.litecommands.argument.suggester.input.SuggestionInput;
import dev.rollczi.litecommands.command.CommandRoute;
import dev.rollczi.litecommands.command.executor.CommandExecutor;
import dev.rollczi.litecommands.input.raw.RawCommand;
import dev.rollczi.litecommands.invocation.Invocation;
import dev.rollczi.litecommands.permission.PermissionService;
import dev.rollczi.litecommands.platform.AbstractPlatform;
import dev.rollczi.litecommands.platform.Platform;
import dev.rollczi.litecommands.platform.PlatformInvocationListener;
import dev.rollczi.litecommands.platform.PlatformSender;
import dev.rollczi.litecommands.platform.PlatformSenderFactory;
import dev.rollczi.litecommands.platform.PlatformSuggestionListener;
import dev.rollczi.litecommands.suggestion.Suggestion;
import dev.rollczi.litecommands.suggestion.SuggestionResult;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.network.chat.Component;

public abstract class FabricCommandPlatform extends AbstractPlatform implements Platform {
   public static boolean enabled = true;
   public final Map lookupMap = new HashMap();
   public final PermissionService permissionService;

   @Override
   public PlatformSenderFactory getSenderFactory() {
      throw new AbstractMethodError(
         "Method zip/nebula/client/command/FabricCommandPlatform.getSenderFactory()Ldev/rollczi/litecommands/platform/PlatformSenderFactory; is abstract"
      );
   }

   @Override
   public PlatformSender createSender(Object obj) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/command/FabricCommandPlatform.createSender(Ljava/lang/Object;)Ldev/rollczi/litecommands/platform/PlatformSender; is abstract"
      );
   }

   @Override
   public void unhook(CommandRoute commandRoute) {
      this.lookupMap.remove(commandRoute.getUniqueId());
   }

   public abstract void registerPlatformHooks();

   public FabricCommandPlatform.BrigadierRouteRegistrar createCommandAdapter(CommandRoute commandRoute, PlatformInvocationListener platformInvocationListener, PlatformSuggestionListener platformSuggestionListener, PermissionService permissionService2) {
      return new FabricCommandPlatform.BrigadierRouteRegistrar(this.getSenderFactory(), (FabricPlatformSettings)this.settings, commandRoute, platformInvocationListener, platformSuggestionListener, permissionService2);
   }

   public FabricCommandPlatform(FabricPlatformSettings fabricPlatformSettings, PermissionService permissionService2) {
      super(fabricPlatformSettings);
      this.permissionService = permissionService2;
      this.registerPlatformHooks();
   }

   static {
      try {
         Class.forName("net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback");
      } catch (ClassNotFoundException ex) {
         enabled = false;
      }
   }

   @Override
   public void hook(CommandRoute commandRoute, PlatformInvocationListener platformInvocationListener, PlatformSuggestionListener platformSuggestionListener) {
      this.lookupMap.put(commandRoute.getUniqueId(), this.createCommandAdapter(commandRoute, platformInvocationListener, platformSuggestionListener, this.permissionService));
   }

   public void registerAllCommands(CommandDispatcher commandDispatcher) {

      for (FabricCommandPlatform.BrigadierRouteRegistrar brigadierRouteRegistrar : ((Iterable<FabricCommandPlatform.BrigadierRouteRegistrar>)(this.lookupMap.values()))) {
         LiteralCommandNode literalCommandNode = commandDispatcher.register(brigadierRouteRegistrar.buildLiteralNode());

         for (String str : ((Iterable<java.lang.String>)(brigadierRouteRegistrar.getCommandRoute().getAliases()))) {
            commandDispatcher.register((LiteralArgumentBuilder)LiteralArgumentBuilder.literal(str).redirect(literalCommandNode));
         }
      }
   }

   public static class BrigadierRouteRegistrar {
      public final PlatformSenderFactory senderFactory;
      public final FabricPlatformSettings platformSettings;
      public final CommandRoute rootRoute;
      public final PlatformInvocationListener invocationListener;
      public final PlatformSuggestionListener suggestionListener;
      public final PermissionService permissionService;

      private Suggestions buildSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
         String input = commandContext.getInput();
         RawCommand rawCommand = RawCommand.from(input);
         SuggestionInput suggestionInput = rawCommand.toSuggestionInput();
         PlatformSender platformSender = this.senderFactory.create(commandContext.getSource());
         Invocation invocation = new Invocation(platformSender, this.rootRoute.getName(), rawCommand.getLabel(), suggestionInput);
         SuggestionResult suggestionResult = this.suggestionListener.suggest(invocation, suggestionInput);
         List list = suggestionInput.asList();
         int idx = input.length() - ((String)list.get(list.size() - 1)).length();
         SuggestionsBuilder suggestionsBuilder2 = suggestionsBuilder.createOffset(idx);

         for (Suggestion getSuggestion : suggestionResult.getSuggestions()) {
            suggestionsBuilder2.suggest(getSuggestion.multilevel(), this.toComponentOrNull(getSuggestion.tooltip()));
         }

         return suggestionsBuilder2.build();
      }

      public LiteralArgumentBuilder buildLiteralNode() {
         LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)((LiteralArgumentBuilder)LiteralArgumentBuilder.literal(this.rootRoute.getName())
               .requires(((java.util.function.Predicate) arg -> (this).hasLiteralRequirement(arg))))
            .executes(((com.mojang.brigadier.Command) arg -> (this).executeCommand(arg)));
         this.registerRouteTree(literalArgumentBuilder, this.rootRoute);
         return literalArgumentBuilder;
      }

      private RequiredArgumentBuilder createGreedyArgument(CommandRoute commandRoute) {
         return ((RequiredArgumentBuilder)((RequiredArgumentBuilder)RequiredArgumentBuilder.argument(this.platformSettings.getMessage(), StringArgumentType.greedyString())
                  .requires(((java.util.function.Predicate) arg -> (this).hasArgumentRequirement(commandRoute, arg))))
               .executes(((com.mojang.brigadier.Command) arg -> (this).executeArgumentsCommand(arg))))
            .suggests(((com.mojang.brigadier.suggestion.SuggestionProvider) (arg, suggestionsBuilder) -> (this).suggestCommandArguments(arg, suggestionsBuilder)));
      }

      public CommandRoute getCommandRoute() {
         return this.rootRoute;
      }

      public int executeCommand(CommandContext commandContext) {
         RawCommand rawCommand = RawCommand.from(commandContext.getInput());
         ParseableInput parseableInput = rawCommand.toParseableInput();
         PlatformSender platformSender = this.senderFactory.create(commandContext.getSource());
         Invocation invocation = new Invocation(platformSender, this.rootRoute.getName(), rawCommand.getLabel(), parseableInput);
         this.invocationListener.execute(invocation, parseableInput);
         return 1;
      }

      public Component toComponentOrNull(String str) {
         return str != null && !str.isEmpty() ? Component.nullToEmpty(str) : null;
      }

      public boolean hasLiteralRequirement(Object obj) {
         return !this.platformSettings.isSuccess() || this.permissionService.isPermitted(this.senderFactory.create(obj), this.rootRoute);
      }

      public BrigadierRouteRegistrar(
         PlatformSenderFactory senderFactory2,
         FabricPlatformSettings platformSettings2,
         CommandRoute rootRoute2,
         PlatformInvocationListener invocationListener2,
         PlatformSuggestionListener suggestionListener2,
         PermissionService permissionService2
      ) {
         this.senderFactory = senderFactory2;
         this.platformSettings = platformSettings2;
         this.rootRoute = rootRoute2;
         this.invocationListener = invocationListener2;
         this.suggestionListener = suggestionListener2;
         this.permissionService = permissionService2;
      }

      public boolean hasArgumentRequirement(CommandRoute commandRoute, Object obj) {
         return this.hasRoutePermission(obj, commandRoute);
      }

      public boolean hasRouteRequirement(CommandRoute commandRoute, Object obj) {
         return this.hasRoutePermission(obj, commandRoute);
      }

      public CompletableFuture suggestCommandArguments(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
         return this.suggestAsync(commandContext, suggestionsBuilder);
      }

      public int executeRouteCommand(CommandContext commandContext) {
         return this.executeCommand(commandContext);
      }

      public int executeArgumentsCommand(CommandContext commandContext) {
         return this.executeCommand(commandContext);
      }

      private CompletableFuture suggestAsync(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
         try {
            return CompletableFuture.completedFuture(this.buildSuggestions(commandContext, suggestionsBuilder));
         } catch (RuntimeException ex) {
            return CompletableFuture.failedFuture(ex);
         }
      }

      private void registerRouteTree(LiteralArgumentBuilder literalArgumentBuilder, CommandRoute commandRoute) {
         boolean flag = commandRoute == this.rootRoute;
         LiteralArgumentBuilder literalArgumentBuilder2 = flag
            ? literalArgumentBuilder
            : (LiteralArgumentBuilder)((LiteralArgumentBuilder)LiteralArgumentBuilder.literal(commandRoute.getName())
                  .requires(((java.util.function.Predicate) arg -> (this).hasRouteRequirement(commandRoute, arg))))
               .executes(((com.mojang.brigadier.Command) arg -> (this).executeRouteCommand(arg)));
         literalArgumentBuilder2.then(this.createGreedyArgument(commandRoute));

         for (CommandRoute commandRoute2 : ((Iterable<dev.rollczi.litecommands.command.CommandRoute>)(commandRoute.getChildren()))) {
            this.registerRouteTree(literalArgumentBuilder2, commandRoute2);
         }

         if (!flag) {
            literalArgumentBuilder.then(literalArgumentBuilder2);
         }
      }

      private boolean hasRoutePermission(Object obj, CommandRoute commandRoute) {
         PlatformSender platformSender = this.senderFactory.create(obj);

         for (CommandExecutor commandExecutor : ((Iterable<dev.rollczi.litecommands.command.executor.CommandExecutor>)(commandRoute.getExecutors()))) {
            if (this.permissionService.isPermitted(platformSender, commandExecutor)) {
               return true;
            }
         }

         for (CommandRoute commandRoute2 : ((Iterable<dev.rollczi.litecommands.command.CommandRoute>)(commandRoute.getChildren()))) {
            if (this.hasRoutePermission(obj, commandRoute2)) {
               return true;
            }
         }

         return false;
      }
   }
}
