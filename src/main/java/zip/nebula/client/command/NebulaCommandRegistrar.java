package zip.nebula.client.command;

import com.mojang.authlib.GameProfile;
import dev.rollczi.litecommands.LiteCommandsAdvanced;
import dev.rollczi.litecommands.LiteCommandsBaseBuilder;
import dev.rollczi.litecommands.LiteCommandsBuilder;
import dev.rollczi.litecommands.LiteCommandsFactory;
import dev.rollczi.litecommands.LiteCommandsInternal;
import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.argument.Argument;
import dev.rollczi.litecommands.argument.parser.ParseResult;
import dev.rollczi.litecommands.argument.resolver.ArgumentResolver;
import dev.rollczi.litecommands.context.ContextProvider;
import dev.rollczi.litecommands.context.ContextResult;
import dev.rollczi.litecommands.handler.result.ResultHandler;
import dev.rollczi.litecommands.handler.result.ResultHandlerChain;
import dev.rollczi.litecommands.invalidusage.InvalidUsage;
import dev.rollczi.litecommands.invalidusage.InvalidUsageHandler;
import dev.rollczi.litecommands.invocation.Invocation;
import dev.rollczi.litecommands.message.MessageRegistry;
import dev.rollczi.litecommands.permission.MissingPermissions;
import dev.rollczi.litecommands.permission.MissingPermissionsHandler;
import dev.rollczi.litecommands.permission.PermissionResolver;
import dev.rollczi.litecommands.platform.Platform;
import dev.rollczi.litecommands.platform.PlatformFactory;
import dev.rollczi.litecommands.platform.PlatformSender;
import dev.rollczi.litecommands.processor.LiteBuilderAction;
import dev.rollczi.litecommands.reflect.type.TypeRange;
import dev.rollczi.litecommands.schematic.Schematic;
import dev.rollczi.litecommands.schematic.SchematicFormat;
import dev.rollczi.litecommands.suggestion.SuggestionContext;
import dev.rollczi.litecommands.suggestion.SuggestionResult;
import java.awt.Color;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent.OpenFile;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.entity.player.Player;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.debug.JfrProfiler;
import zip.nebula.client.feature.economy.MuseumAuctionCatalog;
import zip.nebula.client.feature.economy.auction.AuctionBuyerTask;
import zip.nebula.client.feature.economy.auction.AuctionSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSellSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.economy.bazaar.NpcSellSettings;
import zip.nebula.client.feature.economy.bazaar.NpcSellTarget;
import zip.nebula.client.feature.misc.general.AutoSellSource;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.skyblock.item.ItemRarity;
import zip.nebula.client.skyblock.menu.TradesMenuHelper;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class NebulaCommandRegistrar {
    private static final String AUCTION_SESSION_ID = "d84a7e6ffb5945fcbb527d9d011d23c4";

    private NebulaCommandRegistrar() {
    }

    static void initializeAllCommands(Collection<?> dynamicCommands) {
        LiteCommandsBaseBuilder builder = FabricClientCommands.createBuilder();
        Object[] commandSources = new Object[]{
            NebulaCommandRegistry.NebulaRootCommand.INSTANCE,
            NebulaCommandRegistry.IrcCommand.INSTANCE,
            MarketCommand.INSTANCE,
            ProfilerCommand.INSTANCE,
            NebulaCommandRegistry.ConfigShareCommand.INSTANCE,
            NebulaCommandRegistry.DuelCommand.INSTANCE,
            dynamicCommands
        };
        builder.commands(commandSources)
            .schematicGenerator(SchematicFormat.builder().build())
            .permissionResolver(PermissionResolver.createDefault(
                (BiPredicate) (sender, perm) -> NebulaCommandRegistry.hasCommandPermission((PlatformSender) sender, (String) perm)
            ))
            .missingPermission(MissingPermissionsCommandHandler.INSTANCE)
            .invalidUsage(InvalidUsageCommandHandler.INSTANCE)
            .build();
    }

    public static final class InvalidUsageCommandHandler implements InvalidUsageHandler {
        public static final InvalidUsageCommandHandler INSTANCE = new InvalidUsageCommandHandler();

        public void handleInvalidUsage(Invocation invocation, InvalidUsage invalidUsage, ResultHandlerChain resultHandlerChain) {
            Schematic schematic = invalidUsage.getSchematic();
            if (schematic.isOnlyFirst()) {
                NebulaChatLogger.processTextAlternate("&4Invalid usage of command! &7(" + schematic.first() + ")");
                return;
            }
            NebulaChatLogger.processTextAlternate("&4Invalid usage of command!");
            for (String line : schematic.all()) {
                NebulaChatLogger.processTextExtended("&8 - &7" + line);
            }
        }

        @Override
        public void handle(Invocation invocation, Object obj, ResultHandlerChain resultHandlerChain) {
            this.handleInvalidUsage(invocation, (InvalidUsage) obj, resultHandlerChain);
        }
    }

    public static final class MissingPermissionsCommandHandler implements MissingPermissionsHandler {
        public static final MissingPermissionsCommandHandler INSTANCE = new MissingPermissionsCommandHandler();

        @Override
        public void handle(Invocation invocation, MissingPermissions missingPermissions, ResultHandlerChain resultHandlerChain) {
            String joined = missingPermissions.asJoinedText();
            NebulaChatLogger.processTextPrimary("You don't have permission to use this command! (" + joined + ")");
        }

        @Override
        public void handle(Invocation invocation, Object obj, ResultHandlerChain resultHandlerChain) {
            this.handle(invocation, (MissingPermissions) obj, resultHandlerChain);
        }
    }

    @Command(name = "nebula market")
    public static final class MarketCommand {
        public static final MarketCommand INSTANCE = new MarketCommand();

        @Execute(name = "npcsell")
        public final void executeNpcsell(@Join("items") String rawItems) {
            if (MacroLifecycleManager.INSTANCE.hasState()) {
                NebulaChatLogger.processTextSecondary("Market", "Cannot use market commands while a macro is running.");
                return;
            }
            Iterable parts = KotlinStdlib.splitStrings(rawItems, new String[]{","}, false, 0, 6);
            List<String> itemNames = new ArrayList<>();
            for (Object part : parts) {
                String trimmed = StringsKt.trim((String) part).toString();
                if (!trimmed.isEmpty()) {
                    itemNames.add(trimmed);
                }
            }
            if (itemNames.isEmpty()) {
                NebulaChatLogger.processTextSecondary("Market", "No item names provided.");
                return;
            }
            TradesMenuHelper.INSTANCE.applyNPCSellTarget(new NpcSellTarget(itemNames), new NpcSellSettings(ItemRarity.LEGENDARY));
            NebulaChatLogger.processTextAlternate(
                "Market",
                "Selling items matching: " + KotlinStringUtils.joinToString(itemNames, ", ") + " to NPC..."
            );
        }

        @Execute(name = "auction")
        public final void executeAuction(@Join("item") String itemName) {
            if (MacroLifecycleManager.INSTANCE.hasState()) {
                NebulaChatLogger.processTextSecondary("Market", "Cannot use market commands while a macro is running.");
                return;
            }
            SkyBlockItemApiClient.INSTANCE.updateActive();
            SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveSecondaryEntries(itemName);
            if (apiItem == null) {
                NebulaChatLogger.processTextSecondary("Market", "Item (" + itemName + ") not found");
                return;
            }
            MuseumAuctionCatalog.SkyblockItem skyblockItem = new MuseumAuctionCatalog.SkyblockItem(apiItem.getId(), itemName);
            AuctionBuyerTask.INSTANCE.handleAuctionBuyer(
                skyblockItem,
                new AuctionSettings(Double.MAX_VALUE, Long.MAX_VALUE, AUCTION_SESSION_ID)
            );
            NebulaChatLogger.processTextAlternate("Market", "Buying " + itemName + " from Auction House...");
        }

        @Execute(name = "sell")
        public final void executeSell() {
            if (MacroLifecycleManager.INSTANCE.hasState()) {
                NebulaChatLogger.processTextSecondary("Market", "Cannot use market commands while a macro is running.");
                return;
            }
            BazaarInstantSeller.INSTANCE.startInstantSell(
                SetsKt.setOf(AutoSellSource.INVENTORY),
                new BazaarInstantSellSettings(null, null, null, 7, null)
            );
            NebulaChatLogger.processTextAlternate("Market", "Selling inventory to Bazaar...");
        }

        @Execute(name = "sellsacks")
        public final void executeSellsacks() {
            if (MacroLifecycleManager.INSTANCE.hasState()) {
                NebulaChatLogger.processTextSecondary("Market", "Cannot use market commands while a macro is running.");
                return;
            }
            BazaarInstantSeller.INSTANCE.startInstantSell(
                SetsKt.setOf(AutoSellSource.SACKS),
                new BazaarInstantSellSettings(null, null, null, 7, null)
            );
            NebulaChatLogger.processTextAlternate("Market", "Selling sacks to Bazaar...");
        }

        @Execute(name = "bazaar")
        public final void executeBazaar(@Arg int amount, @Join("item") String itemName) {
            if (MacroLifecycleManager.INSTANCE.hasState()) {
                NebulaChatLogger.processTextSecondary("Market", "Cannot use market commands while a macro is running.");
                return;
            }
            BazaarAutomationManager.INSTANCE.start(
                new BazaarTarget(itemName, BazaarOrderSide.BUY, amount),
                new BazaarSettings(null, null, null, null, 15, null)
            );
            NebulaChatLogger.processTextAlternate("Market", "Buying " + amount + "x " + itemName + " from Bazaar...");
        }

        @Execute(name = "reset")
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

    @Command(name = "nebula profiler")
    public static final class ProfilerCommand {
        public static final ProfilerCommand INSTANCE = new ProfilerCommand();

        @Execute(name = "start")
        public final void executeStart() {
            if (JfrProfiler.INSTANCE.isRecording()) {
                NebulaChatLogger.processTextPrimary("Profiler is already running!");
                return;
            }
            JfrProfiler.startRecordingDefault(JfrProfiler.INSTANCE, null, 1, null);
            NebulaChatLogger.processTextInternal("Profiler started. Use /n profiler stop to save the recording.");
        }

        @Execute(name = "stop")
        public final void executeStop() {
            if (!JfrProfiler.INSTANCE.isRecording()) {
                NebulaChatLogger.processTextPrimary("Profiler is not running!");
                return;
            }
            File file = FilesKt.resolve(JfrProfiler.INSTANCE.getProfilerDirectory(), JfrProfiler.INSTANCE.generateRecordingFilename());
            JfrProfiler.INSTANCE.stopAndSaveRecording(
                file.toPath(),
                (Function2) (in, out) -> {
                    try {
                        return ProfilerCommand.encryptProfilerStream((InputStream) in, (OutputStream) out);
                    } catch (Throwable ex) {
                        throw KotlinResultUtils.sneakyThrow(ex);
                    }
                }
            );
            NebulaChatLogger.processDisplayComponent(buildSavedMessage(file.getParentFile()));
        }

        private static Component buildSavedMessage(File parentFile) {
            ChatComponentBuilder root = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
            root.setText("Performance profiling file saved to ");
            root.setColor(Color.GREEN);

            ChatComponentBuilder link = new ChatComponentBuilder(
                root.getColor(),
                root.isBold(),
                root.isItalic(),
                root.getClickEvent(),
                root.getHoverEvent(),
                root.getInsertion(),
                root.getCustomFont()
            );
            link.setText(FilesKt.toRelativeString(parentFile, MinecraftAccessor.getInstance().gameDirectory.getParentFile()));
            link.setBold(true);
            link.setItalic(true);
            link.setClickEvent(new OpenFile(parentFile));
            link.setHoverEvent(new ShowText(Component.literal("Click to open folder")));
            root.append(link);
            return ChatComponentBuilder.buildDefault(root, null, 1, null);
        }

        public static final Unit encryptProfilerStream(InputStream inputStream, OutputStream outputStream) {
            JfrProfiler.INSTANCE.encryptStream(inputStream, outputStream, JfrProfiler.INSTANCE.getAES_KEY());
            return Unit.INSTANCE;
        }
    }

    public static final class FabricClientCommands {
        public static void sendStringResult(Invocation invocation, String str, ResultHandlerChain resultHandlerChain) {
            ((FabricClientCommandSource) invocation.sender()).sendFeedback(Component.nullToEmpty(str));
        }

        public static Platform createClientPlatform(LiteCommandsInternal liteCommandsInternal) {
            return new FabricClientPlatform(new FabricPlatformSettings(), liteCommandsInternal.getPermissionService());
        }

        public static void sendComponentResult(Invocation invocation, Component component, ResultHandlerChain resultHandlerChain) {
            ((FabricClientCommandSource) invocation.sender()).sendFeedback(component);
        }

        public static boolean checkClientPermission(PlatformSender platformSender, String str) {
            return true;
        }

        public static void configureClientBuilder(LiteCommandsBuilder builder, LiteCommandsInternal internal) {
            MessageRegistry messages = internal.getMessageRegistry();
            LiteCommandsAdvanced adv = builder.advanced();
            adv = (LiteCommandsAdvanced) adv.permissionResolver(PermissionResolver.createDefault(
                (BiPredicate) (sender, perm) -> FabricClientCommands.checkClientPermission((PlatformSender) sender, (String) perm)
            ));
            adv = (LiteCommandsAdvanced) adv.context(
                LocalPlayer.class,
                new PlayerContextProvider((Function) src -> ((FabricClientCommandSource) src).getPlayer(), messages)
            );
            adv = (LiteCommandsAdvanced) adv.argument(TypeRange.upwards(Player.class), new ClientPlayerArgumentResolver(messages))
                .scheduler(new ClientThreadScheduler());
            adv = (LiteCommandsAdvanced) adv.result(String.class, (ResultHandler) (inv, obj, chain) -> {
                try {
                    FabricClientCommands.sendStringResult(inv, (String) obj, chain);
                } catch (Throwable t) {
                    throw KotlinResultUtils.sneakyThrow(t);
                }
            });
            adv.result(Component.class, (ResultHandler) (inv, obj, chain) -> {
                try {
                    FabricClientCommands.sendComponentResult(inv, (Component) obj, chain);
                } catch (Throwable t) {
                    throw KotlinResultUtils.sneakyThrow(t);
                }
            });
        }

        public static LiteCommandsBaseBuilder createBuilder() {
            PlatformFactory platformFactory = internal -> {
                try {
                    return FabricClientCommands.createClientPlatform(internal);
                } catch (Throwable t) {
                    throw KotlinResultUtils.sneakyThrow(t);
                }
            };
            LiteBuilderAction builderAction = (builder, internal) -> {
                try {
                    FabricClientCommands.configureClientBuilder(builder, internal);
                } catch (Throwable t) {
                    throw KotlinResultUtils.sneakyThrow(t);
                }
            };
            return (LiteCommandsBaseBuilder) LiteCommandsFactory.builder(FabricClientCommandSource.class, platformFactory)
                .self(builderAction);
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

            public PlayerContextProvider(Function playerExtractor, MessageRegistry messageRegistry) {
                this.playerExtractor = playerExtractor;
                this.messageRegistry = messageRegistry;
            }

            public static Player supplyPlayer(Player player) {
                return player;
            }

            @Override
            public ContextResult provide(Invocation invocation) {
                Player player = (Player) this.playerExtractor.apply(invocation.sender());
                if (player != null) {
                    return ContextResult.ok((Supplier) () -> PlayerContextProvider.supplyPlayer(player));
                }
                return ContextResult.error(this.messageRegistry.get(CommandMessageProvider.onlyplayer, invocation));
            }
        }

        public static class ClientPlayerArgumentResolver extends ArgumentResolver {
            public final MessageRegistry messageRegistry;

            public ClientPlayerArgumentResolver(MessageRegistry messageRegistry) {
                this.messageRegistry = messageRegistry;
            }

            @Override
            public SuggestionResult suggest(Invocation invocation, Argument argument, SuggestionContext suggestionContext) {
                return (SuggestionResult) ((FabricClientCommandSource) invocation.sender())
                    .getLevel()
                    .players()
                    .stream()
                    .map((Function) player -> ((Player) player).getGameProfile())
                    .collect(SuggestionResult.collector(
                        (Function) profile -> ((GameProfile) profile).name(),
                        (Function) profile -> ClientPlayerArgumentResolver.formatPlayerSuggestion((GameProfile) profile)
                    ));
            }

            public static String formatPlayerSuggestion(GameProfile gameProfile) {
                return gameProfile.id().toString();
            }

            @Override
            public ParseResult parse(Invocation invocation, Argument argument, String str) {
                AbstractClientPlayer found = (AbstractClientPlayer) ((FabricClientCommandSource) invocation.sender())
                    .getLevel()
                    .players()
                    .stream()
                    .filter((Predicate) p -> ClientPlayerArgumentResolver.matchesPlayerName(str, (AbstractClientPlayer) p))
                    .findFirst()
                    .orElse(null);
                if (found != null) {
                    return ParseResult.success(found);
                }
                return ParseResult.failure(this.messageRegistry.get(CommandMessageProvider.playernotfound, invocation, str));
            }

            public static boolean matchesPlayerName(String str, AbstractClientPlayer abstractClientPlayer) {
                return abstractClientPlayer.getGameProfile().name().equalsIgnoreCase(str);
            }
        }
    }
}
