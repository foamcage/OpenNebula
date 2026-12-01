package zip.nebula.client.command;

import com.mojang.authlib.GameProfile;
import dev.rollczi.litecommands.LiteCommandsAdvanced;
import dev.rollczi.litecommands.LiteCommandsBuilder;
import dev.rollczi.litecommands.LiteCommandsFactory;
import dev.rollczi.litecommands.LiteCommandsInternal;
import dev.rollczi.litecommands.argument.Argument;
import dev.rollczi.litecommands.argument.parser.ParseResult;
import dev.rollczi.litecommands.argument.resolver.ArgumentResolver;
import dev.rollczi.litecommands.context.ContextProvider;
import dev.rollczi.litecommands.context.ContextResult;
import dev.rollczi.litecommands.message.MessageRegistry;
import dev.rollczi.litecommands.platform.Platform;
import dev.rollczi.litecommands.reflect.type.TypeRange;
import dev.rollczi.litecommands.suggestion.SuggestionContext;
import dev.rollczi.litecommands.suggestion.SuggestionResult;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.entity.player.Player;
import zip.nebula.client.event.ClientEvent;
import dev.obliqa.ObliqaBootstrapGuard;
import dev.rollczi.litecommands.LiteCommandsBaseBuilder;
import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.permission.Permission;
import dev.rollczi.litecommands.handler.result.ResultHandlerChain;
import dev.rollczi.litecommands.invalidusage.InvalidUsage;
import dev.rollczi.litecommands.invalidusage.InvalidUsageHandler;
import dev.rollczi.litecommands.invocation.Invocation;
import dev.rollczi.litecommands.permission.MissingPermissions;
import dev.rollczi.litecommands.permission.MissingPermissionsHandler;
import dev.rollczi.litecommands.permission.PermissionResolver;
import dev.rollczi.litecommands.platform.PlatformSender;
import dev.rollczi.litecommands.schematic.Schematic;
import dev.rollczi.litecommands.schematic.SchematicFormat;
import java.awt.Color;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.ClickEvent.OpenFile;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Util;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.ReceiveIrcEvent;
import zip.nebula.client.feature.debug.BugReportCollector;
import zip.nebula.client.feature.debug.DebugLogStore;
import zip.nebula.client.feature.debug.JfrProfiler;
import zip.nebula.client.feature.economy.auction.AuctionBuyerTask;
import zip.nebula.client.feature.economy.auction.AuctionSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSellSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.economy.MuseumAuctionCatalog;
import zip.nebula.client.feature.economy.bazaar.NpcSellSettings;
import zip.nebula.client.feature.economy.bazaar.NpcSellTarget;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.misc.general.AutoSellSource;
import zip.nebula.client.feature.misc.duel.DuelSessionManager;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.network.irc.IrcMinigameType;
import zip.nebula.client.network.packet.IrcAndChatPackets.IrcMessagePacket;
import zip.nebula.client.network.packet.IrcAndChatPackets.IrcReceivePacket;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.network.ws.BackendConnectionManager;
import zip.nebula.client.skyblock.item.ItemRarity;
import zip.nebula.client.skyblock.menu.TradesMenuHelper;
import zip.nebula.client.ui.screen.ClientGuiScreen;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NebulaCommandRegistry {
   public static final NebulaCommandRegistry INSTANCE = new NebulaCommandRegistry();
   public static final LinkedList REGISTERED_COMMANDS = new LinkedList();

   public static final boolean hasCommandPermission(PlatformSender platformSender, String str) {
      if (str != null) {
         switch (str.hashCode()) {
            case -2043175441:
               if (str.equals("nebula.alpha")) {
                  return NebulaClient.INSTANCE.isAlphaUser();
               }
               break;
            case -1867001025:
               if (str.equals("nebula.beta")) {
                  return NebulaClient.INSTANCE.isBetaUser();
               }
               break;
            case 632512742:
               if (str.equals("nebula.dev")) {
                  return NebulaClient.INSTANCE.isDevUser();
               }
         }
      }

      return true;
   }



   public final void registerCommand(Object obj) {
      REGISTERED_COMMANDS.add(obj);
   }

   static {
   }

   public final void initializeCommands() {
      LiteCommandsBaseBuilder liteCommandsBaseBuilder = FabricClientCommands.createBuilder();
      Object[] objs = new Object[]{
         NebulaCommandRegistry.NebulaRootCommand.INSTANCE,
         NebulaCommandRegistry.IrcCommand.INSTANCE,
         NebulaCommandRegistry.MarketCommand.INSTANCE,
         NebulaCommandRegistry.ProfilerCommand.INSTANCE,
         NebulaCommandRegistry.ConfigShareCommand.INSTANCE,
         NebulaCommandRegistry.DuelCommand.INSTANCE,
         REGISTERED_COMMANDS
      };
      liteCommandsBaseBuilder.commands(objs)
         .schematicGenerator(SchematicFormat.builder().build())
         .permissionResolver(PermissionResolver.createDefault(((java.util.function.BiPredicate) (platformSender, str) -> NebulaCommandRegistry.hasCommandPermission((dev.rollczi.litecommands.platform.PlatformSender) platformSender, (java.lang.String) str))))
         .missingPermission(NebulaCommandRegistry.MissingPermissionsCommandHandler.INSTANCE)
         .invalidUsage(NebulaCommandRegistry.InvalidUsageCommandHandler.INSTANCE)
         .build();
   }


   public static final class InvalidUsageCommandHandler implements InvalidUsageHandler {
      public static final NebulaCommandRegistry.InvalidUsageCommandHandler INSTANCE = new NebulaCommandRegistry.InvalidUsageCommandHandler();

      public void handleInvalidUsage(Invocation invocation, InvalidUsage invalidUsage, ResultHandlerChain resultHandlerChain) {
         Schematic schematic = invalidUsage.getSchematic();
         if (schematic.isOnlyFirst()) {
            NebulaChatLogger.processTextAlternate("&4Invalid usage of command! &7(" + schematic.first() + ")");
         } else {
            NebulaChatLogger.processTextAlternate("&4Invalid usage of command!");

            for (String str : schematic.all()) {
               NebulaChatLogger.processTextExtended("&8 - &7" + str);
            }
         }
      }

      @Override
      public void handle(Invocation invocation, Object obj, ResultHandlerChain resultHandlerChain) {
         this.handleInvalidUsage(invocation, (InvalidUsage)obj, resultHandlerChain);
      }
   }

   @Command(
      name = "nebula irc"
   )
   public static final class IrcCommand {
      public static final NebulaCommandRegistry.IrcCommand INSTANCE = new NebulaCommandRegistry.IrcCommand();

      @dev.rollczi.litecommands.annotations.execute.Execute
      public final void sendIrcMessage(@Join("message") String str) {
         if (!ClientGeneralSettings.INSTANCE.getShowIrc()) {
            NebulaChatLogger.processTextPrimary("IRC is disabled!");
         } else {
            NebulaCommandRegistry.IrcChatCommand.INSTANCE.applyIRCIs(str);
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute
      public final void toggleIrcChat() {
         if (!ClientGeneralSettings.INSTANCE.getShowIrc()) {
            NebulaCommandRegistry.IrcChatCommand.INSTANCE.setEnabled(false);
            NebulaChatLogger.processTextPrimary("IRC is disabled!");
         } else {
            NebulaCommandRegistry.IrcChatCommand.INSTANCE.setEnabled(!NebulaCommandRegistry.IrcChatCommand.INSTANCE.isEnabled());
            if (NebulaCommandRegistry.IrcChatCommand.INSTANCE.isEnabled()) {
               NebulaChatLogger.processTextInternal("Entered IRC chat");
            } else {
               NebulaChatLogger.processTextPrimary("Quit IRC chat");
            }
         }
      }
   }

   @Command(
      name = "nebula market"
   )
   public static final class MarketCommand {
      public static final NebulaCommandRegistry.MarketCommand INSTANCE = new NebulaCommandRegistry.MarketCommand();

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "npcsell"
      )
      public final void executeNpcsell(@Join("items") String str) {
         if (MacroLifecycleManager.INSTANCE.hasState()) {
            NebulaChatLogger.processTextSecondary("Market", "Cannot use market commands while a macro is running.");
         } else {
            CharSequence text = str;
            String[] strs = new String[]{","};
            Iterable iterable = KotlinStdlib.splitStrings(text, strs, false, 0, 6);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               String text2 = (String)item;
               list.add(StringsKt.trim(text2).toString());
            }

            Iterable iterable2 = (List)list;
            list = new ArrayList();

            for (Object item2 : iterable2) {
               String text3 = (String)item2;
               if (text3.length() > 0) {
                  list.add(item2);
               }
            }

            List list2 = (List)list;
            if (list2.isEmpty()) {
               NebulaChatLogger.processTextSecondary("Market", "No item names provided.");
            } else {
               TradesMenuHelper.INSTANCE.applyNPCSellTarget(new NpcSellTarget(list2), new NpcSellSettings(ItemRarity.LEGENDARY));
               NebulaChatLogger.processTextAlternate(
                  "Market",
                  "Selling items matching: "
                     + KotlinStringUtils.joinToString(list2, ", ")
                     + " to NPC..."
               );
            }
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "auction"
      )
      public final void executeAuction(@Join("item") String str) {
         if (MacroLifecycleManager.INSTANCE.hasState()) {
            NebulaChatLogger.processTextSecondary("Market", "Cannot use market commands while a macro is running.");
         } else {
            SkyBlockItemApiClient.INSTANCE.updateActive();
            SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveSecondaryEntries(str);
            if (apiItem == null) {
               NebulaChatLogger.processTextSecondary("Market", "Item (" + str + ") not found");
            } else {
               SkyBlockItemApiClient.ApiItem apiItem2 = apiItem;
               String id = apiItem2.getId();
               MuseumAuctionCatalog.SkyblockItem skyblockItem = new MuseumAuctionCatalog.SkyblockItem(id, str);
               AuctionBuyerTask.INSTANCE
                  .handleAuctionBuyer(skyblockItem, new AuctionSettings(Double.MAX_VALUE, Long.MAX_VALUE, "d84a7e6ffb5945fcbb527d9d011d23c4"));
               NebulaChatLogger.processTextAlternate("Market", "Buying " + str + " from Auction House...");
            }
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "sell"
      )
      public final void executeSell() {
         if (MacroLifecycleManager.INSTANCE.hasState()) {
            NebulaChatLogger.processTextSecondary("Market", "Cannot use market commands while a macro is running.");
         } else {
            BazaarInstantSeller.INSTANCE.startInstantSell(SetsKt.setOf(AutoSellSource.INVENTORY), new BazaarInstantSellSettings(null, null, null, 7, null));
            NebulaChatLogger.processTextAlternate("Market", "Selling inventory to Bazaar...");
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "sellsacks"
      )
      public final void executeSellsacks() {
         if (MacroLifecycleManager.INSTANCE.hasState()) {
            NebulaChatLogger.processTextSecondary("Market", "Cannot use market commands while a macro is running.");
         } else {
            BazaarInstantSeller.INSTANCE.startInstantSell(SetsKt.setOf(AutoSellSource.SACKS), new BazaarInstantSellSettings(null, null, null, 7, null));
            NebulaChatLogger.processTextAlternate("Market", "Selling sacks to Bazaar...");
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "bazaar"
      )
      public final void executeBazaar(@Arg int idx, @Join("item") String str) {
         if (MacroLifecycleManager.INSTANCE.hasState()) {
            NebulaChatLogger.processTextSecondary("Market", "Cannot use market commands while a macro is running.");
         } else {
            BazaarAutomationManager.INSTANCE.start(new BazaarTarget(str, BazaarOrderSide.BUY, idx), new BazaarSettings(null, null, null, null, 15, null));
            NebulaChatLogger.processTextAlternate("Market", "Buying " + idx + "x " + str + " from Bazaar...");
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "reset"
      )
      public final void executeReset() {
         if (BazaarAutomationManager.INSTANCE.isRunning()) {
            BazaarAutomationManager.INSTANCE.stopTask();
            NebulaChatLogger.processTextAlternate("Market", "Bazaar operation cancelled.");
         } else if (BazaarInstantSeller.INSTANCE.isRunning()) {
            BazaarInstantSeller.INSTANCE.stopTask();
            NebulaChatLogger.processTextAlternate("Market", "Bazaar sell cancelled.");
         } else if (TradesMenuHelper.INSTANCE.isRunning()) {
            TradesMenuHelper.INSTANCE.stopTask();
            NebulaChatLogger.processTextAlternate("Market", "NPC Sell operation cancelled.");
         } else {
            NebulaChatLogger.processTextSecondary("Market", "No market operation is running.");
         }
      }
   }

   @Command(
      name = "nebula profiler"
   )
   public static final class ProfilerCommand {
      public static final NebulaCommandRegistry.ProfilerCommand INSTANCE = new NebulaCommandRegistry.ProfilerCommand();

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "start"
      )
      public final void executeStart() {
         if (JfrProfiler.INSTANCE.isRecording()) {
            NebulaChatLogger.processTextPrimary("Profiler is already running!");
         } else {
            JfrProfiler.startRecordingDefault(JfrProfiler.INSTANCE, null, 1, null);
            NebulaChatLogger.processTextInternal("Profiler started. Use /n profiler stop to save the recording.");
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "stop"
      )
      public final void executeStop() {
         if (!JfrProfiler.INSTANCE.isRecording()) {
            NebulaChatLogger.processTextPrimary("Profiler is not running!");
         } else {
            File file = FilesKt.resolve(JfrProfiler.INSTANCE.getProfilerDirectory(), JfrProfiler.INSTANCE.generateRecordingFilename());
            JfrProfiler.INSTANCE.stopAndSaveRecording(file.toPath(), ((kotlin.jvm.functions.Function2) (inputStream, outputStream) -> { try { return NebulaCommandRegistry.ProfilerCommand.encryptProfilerStream((java.io.InputStream) inputStream, (java.io.OutputStream) outputStream); } catch (Throwable _ex) { throw KotlinResultUtils.sneakyThrow(_ex); } }));
            File parentFile = file.getParentFile();
            ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
            chatComponentBuilder.setText("Performance profiling file saved to ");
            chatComponentBuilder.setColor(Color.GREEN);
            ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
            chatComponentBuilder2.setText(FilesKt.toRelativeString(parentFile, MinecraftAccessor.getInstance().gameDirectory.getParentFile()));
            chatComponentBuilder2.setBold(true);
            chatComponentBuilder2.setItalic(true);
            chatComponentBuilder2.setClickEvent(new OpenFile(parentFile));
            chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Click to open folder")));
            chatComponentBuilder.append(chatComponentBuilder2);
            NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
         }
      }

      public static final Unit encryptProfilerStream(InputStream inputStream, OutputStream outputStream) {
         JfrProfiler.INSTANCE.encryptStream(inputStream, outputStream, JfrProfiler.INSTANCE.getAES_KEY());
         return Unit.INSTANCE;
      }
   }

   public static final class MissingPermissionsCommandHandler implements MissingPermissionsHandler {
      public static final NebulaCommandRegistry.MissingPermissionsCommandHandler INSTANCE = new NebulaCommandRegistry.MissingPermissionsCommandHandler();

      @Override
      public void handle(Invocation invocation, MissingPermissions missingPermissions, ResultHandlerChain resultHandlerChain) {
         String str = missingPermissions.asJoinedText();
         NebulaChatLogger.processTextPrimary("You don't have permission to use this command! (" + str + ")");
      }

      @Override
      public void handle(Invocation invocation, Object obj, ResultHandlerChain resultHandlerChain) {
         this.handle(invocation, (MissingPermissions)obj, resultHandlerChain);
      }
   }

   @Command(
      name = "nebula",
      aliases = {"nebulaclient", "n"}
   )
   public static final class NebulaRootCommand {
      public static final NebulaCommandRegistry.NebulaRootCommand INSTANCE = new NebulaCommandRegistry.NebulaRootCommand();

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "files"
      )
      public final void executeFiles() {
         Util.getPlatform().openFile(NebulaClient.INSTANCE.getConfigDir());
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "macro",
         aliases = {"toggleMacro"}
      )
      public final void executeMacro(@Join("name") String str) {
         Iterable registeredMacros = MacroBase.COMPANION.getRegisteredMacros();
         Iterator it = registeredMacros.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               MacroBase macroBase = (MacroBase)item;
               if (!StringsKt.equals(macroBase.getMacroName(), str, true)) {
                  continue;
               }

               obj = item;
               break;
            }

         obj = (MacroBase)obj;
         if ((MacroBase)obj == null) {
            NebulaChatLogger.processTextPrimary("No macro with name \"" + str + "\" found!");
         } else {
            MacroBase macroBase2 = (MacroBase)obj;
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, macroBase2, null, 2, null);
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "ping"
      )
      public final void executePing() {
         double value = NebulaRuntime.computeDistance(ServerPingTracker.INSTANCE.getDistancePrimary(), 2);
         double value2 = NebulaRuntime.computeDistance(ServerPingTracker.INSTANCE.getDistanceAlt(), 2);
         NebulaChatLogger.processTextInternal("Ping: " + value2 + ", AVG: " + value);
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "localbugreport"
      )
      @Permission({"nebula.dev"})
      public final void executeLocalbugreport() {
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new NebulaCommandRegistry.NebulaRootCommand.SaveLocalBugReportTask(null));
      }

      @dev.rollczi.litecommands.annotations.execute.Execute
      public final void openClientGui() {
         NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, ClientGuiScreen.INSTANCE);
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "tps"
      )
      public final void executeTps() {
         NebulaChatLogger.processTextInternal("TPS: " + NebulaRuntime.computeFactor(ServerTickTracker.INSTANCE.getAverageTps(), 2));
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "reportbug",
         aliases = {"bugreport"}
      )
      public final void executeReportbug() {
         BugReportCollector.INSTANCE.submitBugReport();
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "resetMiningSpeed",
         aliases = {"rms"}
      )
      public final void executeResetminingspeed() {
         MiningStatsFetcher.INSTANCE.setEnabled(false);
         NebulaChatLogger.processTextInternal("Mining Speed data cleared. Restart the macro to fetch it again.");
      }

      public static final class SaveLocalBugReportTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public Object spilledScope;
         public Object reportFile;
         public Object outputFile;
         public int label;
         public Object receiver;

         public SaveLocalBugReportTask(Continuation continuation) {
            super(2, continuation);
         }

         // $VF: Handled exception range with multiple entry points by splitting it
         // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
         @Override
         public final Object invokeSuspend(Object obj) {
            Object item;
            label47: {
               Object ex;
               label46: {
                  CoroutineScope receiver2 = (CoroutineScope)this.receiver;
                  Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                  File file;
                  File file2;
                  switch (this.label) {
                     case 0:
                        ResultKt.throwOnFailure(obj);
                        CoroutineScope scope = receiver2;

                        try {
                           DebugLogStore.INSTANCE.getDebugLogs().mkdirs();
                           file = FilesKt.resolve(
                              DebugLogStore.INSTANCE.getDebugLogs(),
                              "bugreport-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".zip"
                           );
                           file2 = file;
                           this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                           this.spilledScope = SpillingKt.nullOutSpilledVariable(scope);
                           this.reportFile = file;
                           this.outputFile = file;
                           this.label = 1;
                           ex = BugReportCollector.INSTANCE.buildBugReportZip(this);
                        } catch (Throwable throwable) {
                           ex = throwable;
                           break label46;
                        }

                        if (ex == coroutineSuspended) {
                           return coroutineSuspended;
                        }
                        break;
                     case 1:
                        boolean flag = false;
                        file2 = (File)this.outputFile;
                        file = (File)this.reportFile;
                        item = (CoroutineScope)this.spilledScope;

                        try {
                           ResultKt.throwOnFailure(obj);
                           ex = obj;
                           break;
                        } catch (Throwable throwable2) {
                           ex = throwable2;
                           break label46;
                        }
                     default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                  }

                  try {
                     FilesKt.writeBytes(file2, (byte[])(ex));
                     item = KotlinResultUtils.of(file);
                     break label47;
                  } catch (Throwable throwable3) {
                     ex = throwable3;
                  }
               }

               Throwable ex2 = ((Throwable) ex);
               item = KotlinResultUtils.of(ResultKt.createFailure(ex2));
            }

            if (KotlinStdlib.resultIsSuccess(item)) {
               item = (File)item;
               final java.io.File captured1 = (File)item;
               NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> NebulaCommandRegistry.NebulaRootCommand.SaveLocalBugReportTask.notifySaveSuccess(captured1)));
            }

            Throwable ex3 = KotlinResultUtils.exceptionOrNull(item);
            if (ex3 != null) {
               item = ex3;
               final java.lang.Throwable captured2 = (Throwable)item;
               NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> NebulaCommandRegistry.NebulaRootCommand.SaveLocalBugReportTask.notifySaveFailure(captured2)));
            }

            return Unit.INSTANCE;
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            NebulaCommandRegistry.NebulaRootCommand.SaveLocalBugReportTask saveLocalBugReportTask = new NebulaCommandRegistry.NebulaRootCommand.SaveLocalBugReportTask(continuation);
            saveLocalBugReportTask.receiver = obj;
            return saveLocalBugReportTask;
         }

         public final Object invokeSuspendCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((NebulaCommandRegistry.NebulaRootCommand.SaveLocalBugReportTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         public static final void notifySaveSuccess(File file) {
            NebulaChatLogger.processTextInternal("Bug report saved to " + file.getAbsolutePath());
         }

         public static final void notifySaveFailure(Throwable ex) {
            String message = ex.getMessage();
            if (message == null) {
               message = "Failed to save bug report.";
            }

            NebulaChatLogger.processTextPrimary(message);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendCoroutine((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }

   @Command(
      name = "nebula config"
   )
   public final static class ConfigShareCommand {
      public static final NebulaCommandRegistry.ConfigShareCommand INSTANCE = new NebulaCommandRegistry.ConfigShareCommand();

      /** @jniSymbol {@code IIIIIIIlIIIlIlIllIIIIIIlIllIllIlIIlIIIIIIIlIIlIlIIIIlIllIlllIlll} */
      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "export"
      )
      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc56c0} ({@code Java_zip_nebula_client_lIlllIllllIlIIlllIIllIlIlllllIllllllIIlIIlIlllIIIIllllIIlIIIllIl__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIlllIllllIlIIlllIIllIlIlllllIllllllIIlIIlIlllIIIIllllIIlIIIllIl}
       */
      public final native void executeExport();

      /** @jniSymbol {@code llIIIlIIlIIlIIllIIIIllIIIlIlIllllIIlIIlIIIIlIllIIllIIIlIIlIlllIl} */
      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "import"
      )
      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc56c0} ({@code Java_zip_nebula_client_lIlllIllllIlIIlllIIllIlIlllllIllllllIIlIIlIlllIIIIllllIIlIIIllIl__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIlllIllllIlIIlllIIllIlIlllllIllllllIIlIIlIlllIIIIllllIIlIIIllIl}
       */
      public final native void executeImport();

      static {
         ObliqaBootstrapGuard.ensureBootstrapped();
         $obliqa();
      }

      /**
       * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * RVA: {@code 0xfc56c0}
       * JNI Export: {@code Java_zip_nebula_client_lIlllIllllIlIIlllIIllIlIlllllIllllllIIlIIlIlllIIIIllllIIlIIIllIl__00024obliqa}
       * Original Class: {@code zip/nebula/client/lIlllIllllIlIIlllIIllIlIlllllIllllllIIlIIlIlllIIIIllllIIlIIIllIl}
       */
      private static native void $obliqa();
   }

   @Command(
      name = "nebula duel"
   )
   public final static class DuelCommand {
      public static final NebulaCommandRegistry.DuelCommand INSTANCE = new NebulaCommandRegistry.DuelCommand();

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "accept"
      )
      public final void executeAccept() {
         DuelSessionManager.INSTANCE.processTargetPrimary();
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "resign"
      )
      public final void executeResign() {
         DuelSessionManager.INSTANCE.processTarget();
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "cancel"
      )
      public final void executeCancel() {
         DuelSessionManager.INSTANCE.processTargetSecondary();
      }

      @dev.rollczi.litecommands.annotations.execute.Execute
      public final void processTarget(@Arg("game") NebulaCommandRegistry.DuelCommand.Mode mode, @Arg("username") String str) {
         DuelSessionManager.INSTANCE.startTICTACTOEEnum(mode.getTICTACTOE(), str);
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "deny"
      )
      public final void executeDeny() {
         DuelSessionManager.INSTANCE.processTargetSecondary();
      }

      public static enum Mode {
         TicTacToe(IrcMinigameType.TIC_TAC_TOE),
         Connect4(IrcMinigameType.CONNECT_FOUR),
         Gomoku(IrcMinigameType.GOMOKU),
         DotsAndBoxes(IrcMinigameType.DOTS_AND_BOXES),
         Reversi(IrcMinigameType.REVERSI),
         Hex(IrcMinigameType.HEX);

         public final IrcMinigameType tICTACTOE;
         public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

         private Mode(IrcMinigameType tICTACTOE2) {
            this.tICTACTOE = tICTACTOE2;
         }

         public final IrcMinigameType getTICTACTOE() {
            return this.tICTACTOE;
         }

      }
   }

   public final static class IrcChatCommand {
      public static final NebulaCommandRegistry.IrcChatCommand INSTANCE = new NebulaCommandRegistry.IrcChatCommand();
      public static final ChatComponentBuilder chatPrefix = NebulaChatLogger.resolveChatPrefix("Nebula IRC");
      public static boolean enabled;

      @Subscribe
      private void onSend(ChatEvent.Send send) {
         if (ClientGeneralSettings.INSTANCE.getShowIrc() && enabled && !send.isCommand()) {
            if (!send.getMessage().startsWith("/")) {
               send.cancel();
               BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new IrcMessagePacket(send.getMessage()));
            }
         }
      }

      @Subscribe
      private void onReceiveIrcEvent(ReceiveIrcEvent receiveIrcEvent) {
         if (ClientGeneralSettings.INSTANCE.getShowIrc() && MinecraftAccessor.getPlayer() != null) {
            IrcReceivePacket packet = receiveIrcEvent.getPacket();
            ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
            chatComponentBuilder.setText(packet.getName());
            chatComponentBuilder.setColor(new Color(16755200));
            if (packet.getReplyingTo() != null && !Objects.equals(packet.getReplyingTo(), "null")) {
               chatComponentBuilder.appendColored(" replying to ", new Color(16733695));
               chatComponentBuilder.appendText(packet.getReplyingTo());
            }

            chatComponentBuilder.appendText(": ");
            String str = (NebulaRuntime.parseTextSecondary(KotlinStdlib.replaceString(packet.getMessage(), "&", "\u00a7", false, 4))).replace("\u00a7", "&");
            chatComponentBuilder.appendColored(str, new Color(16777215));
            MutableComponent mutableComponent = ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null);
            NebulaChatLogger.processDisplayComponentPrimary(ChatComponentBuilder.buildDefault(chatPrefix, null, 1, null).append(mutableComponent));
         }
      }

      public final void applyIRCIs(String str) {
         if (!ClientGeneralSettings.INSTANCE.getShowIrc()) {
            NebulaChatLogger.processTextPrimary("IRC is disabled!");
         } else {
            BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new IrcMessagePacket(str));
         }
      }

      public final void setEnabled(boolean flag) {
         enabled = flag;
      }

      public final boolean isEnabled() {
         return enabled;
      }
   }

    public static final class FabricClientCommands {
       public static void sendStringResult(Invocation invocation, String str, ResultHandlerChain resultHandlerChain) {
          ((FabricClientCommandSource)invocation.sender()).sendFeedback(Component.nullToEmpty(str));
       }

       public static Platform createClientPlatform(LiteCommandsInternal liteCommandsInternal) {
          return new FabricClientPlatform(new FabricPlatformSettings(), liteCommandsInternal.getPermissionService());
       }

       public static void sendComponentResult(Invocation invocation, Component component, ResultHandlerChain resultHandlerChain) {
          ((FabricClientCommandSource)invocation.sender()).sendFeedback(component);
       }

       public static boolean checkClientPermission(PlatformSender platformSender, String str) {
          return true;
       }

       public static void configureClientBuilder(LiteCommandsBuilder liteCommandsBuilder, LiteCommandsInternal liteCommandsInternal) {
          MessageRegistry messageRegistry = liteCommandsInternal.getMessageRegistry();
          ((LiteCommandsAdvanced)((LiteCommandsAdvanced)((LiteCommandsAdvanced)((LiteCommandsAdvanced)liteCommandsBuilder.advanced()
                         .permissionResolver(PermissionResolver.createDefault(((java.util.function.BiPredicate) (platformSender, str) -> FabricClientCommands.checkClientPermission((dev.rollczi.litecommands.platform.PlatformSender) platformSender, (java.lang.String) str)))))
                      .context(LocalPlayer.class, new FabricClientCommands.PlayerContextProvider(((java.util.function.Function) fabricClientCommandSource -> ((net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource) fabricClientCommandSource).getPlayer()), messageRegistry)))
                   .argument(TypeRange.upwards(Player.class), new FabricClientCommands.ClientPlayerArgumentResolver(messageRegistry))
                   .scheduler(new FabricClientCommands.ClientThreadScheduler()))
                .result(String.class, new dev.rollczi.litecommands.handler.result.ResultHandler() {
             @Override
             public void handle(dev.rollczi.litecommands.invocation.Invocation invocation, java.lang.Object obj, dev.rollczi.litecommands.handler.result.ResultHandlerChain resultHandlerChain) {
                try {
                   FabricClientCommands.sendStringResult(invocation, ((java.lang.String) obj), resultHandlerChain);
                } catch (Throwable _t) {
                   throw KotlinResultUtils.sneakyThrow(_t);
                }
             }
          }))
             .result(Component.class, new dev.rollczi.litecommands.handler.result.ResultHandler() {
             @Override
             public void handle(dev.rollczi.litecommands.invocation.Invocation invocation2, java.lang.Object obj2, dev.rollczi.litecommands.handler.result.ResultHandlerChain resultHandlerChain2) {
                try {
                   FabricClientCommands.sendComponentResult(invocation2, ((Component) obj2), resultHandlerChain2);
                } catch (Throwable _t) {
                   throw KotlinResultUtils.sneakyThrow(_t);
                }
             }
          });
       }

       public static LiteCommandsBaseBuilder createBuilder() {
          return (LiteCommandsBaseBuilder)LiteCommandsFactory.builder(FabricClientCommandSource.class, new dev.rollczi.litecommands.platform.PlatformFactory() {
             @Override
             public dev.rollczi.litecommands.platform.Platform createPlatform(dev.rollczi.litecommands.LiteCommandsInternal liteCommandsInternal) {
                try {
                   return FabricClientCommands.createClientPlatform(liteCommandsInternal);
                } catch (Throwable _t) {
                   throw KotlinResultUtils.sneakyThrow(_t);
                }
             }
          })
             .self(new dev.rollczi.litecommands.processor.LiteBuilderAction() {
             @Override
             public void process(dev.rollczi.litecommands.LiteCommandsBuilder liteCommandsBuilder, dev.rollczi.litecommands.LiteCommandsInternal liteCommandsInternal2) {
                try {
                   FabricClientCommands.configureClientBuilder(liteCommandsBuilder, liteCommandsInternal2);
                } catch (Throwable _t) {
                   throw KotlinResultUtils.sneakyThrow(_t);
                }
             }
          });
       }

       public static class ClientThreadScheduler extends MinecraftCommandScheduler {
          @Override
          public ReentrantBlockableEventLoop getEventLoop() {
             return Minecraft.getInstance();
          }
       }

       public static class PlayerContextProvider implements ContextProvider {
          public final Function playerExtractor;
          public final MessageRegistry messageRegistry;

          public static Player supplyPlayer(Player player) {
             return player;
          }


          public PlayerContextProvider(Function playerExtractor2, MessageRegistry messageRegistry2) {
             this.playerExtractor = playerExtractor2;
             this.messageRegistry = messageRegistry2;
          }

          static {
          }

          @Override
          public ContextResult provide(Invocation invocation) {
             Player player = (Player)this.playerExtractor.apply(invocation.sender());
             return player != null
                ? ContextResult.ok(((java.util.function.Supplier) () -> FabricClientCommands.PlayerContextProvider.supplyPlayer(player)))
                : ContextResult.error(this.messageRegistry.get(CommandMessageProvider.onlyplayer, invocation));
          }

       }

       public static class ClientPlayerArgumentResolver extends ArgumentResolver {
          public final MessageRegistry messageRegistry;

          @Override
          public SuggestionResult suggest(Invocation invocation, Argument argument, SuggestionContext suggestionContext) {
             return (SuggestionResult)((FabricClientCommandSource)invocation.sender())
                .getLevel()
                .players()
                .stream()
                .map(((java.util.function.Function) player -> ((Player) player).getGameProfile()))
                .collect(SuggestionResult.collector(((java.util.function.Function) gameProfile -> ((com.mojang.authlib.GameProfile) gameProfile).name()), ((java.util.function.Function) gameProfile -> FabricClientCommands.ClientPlayerArgumentResolver.formatPlayerSuggestion((com.mojang.authlib.GameProfile) gameProfile))));
          }

          public static String formatPlayerSuggestion(GameProfile gameProfile) {
             return gameProfile.id().toString();
          }



          public ClientPlayerArgumentResolver(MessageRegistry messageRegistry2) {
             this.messageRegistry = messageRegistry2;
          }

          static {
          }

          @Override
          public ParseResult parse(Invocation invocation, Argument argument, String str) {
             AbstractClientPlayer abstractClientPlayer2 = (AbstractClientPlayer)((FabricClientCommandSource)invocation.sender())
                .getLevel()
                .players()
                .stream()
                .filter(((java.util.function.Predicate) abstractClientPlayer -> FabricClientCommands.ClientPlayerArgumentResolver.matchesPlayerName(str, (AbstractClientPlayer) abstractClientPlayer)))
                .findFirst()
                .orElse(null);
             return abstractClientPlayer2 != null ? ParseResult.success(abstractClientPlayer2) : ParseResult.failure(this.messageRegistry.get(CommandMessageProvider.playernotfound, invocation, str));
          }

          public static boolean matchesPlayerName(String str, AbstractClientPlayer abstractClientPlayer) {
             return abstractClientPlayer.getGameProfile().name().equalsIgnoreCase(str);
          }
       }
    }
}
