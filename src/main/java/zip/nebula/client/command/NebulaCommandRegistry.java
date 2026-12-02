package zip.nebula.client.command;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.permission.Permission;
import dev.rollczi.litecommands.platform.PlatformSender;
import java.awt.Color;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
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
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Util;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.config.sharing.ConfigSharingScreen;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.ReceiveIrcEvent;
import zip.nebula.client.feature.debug.BugReportCollector;
import zip.nebula.client.feature.debug.DebugLogStore;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.misc.duel.DuelSessionManager;
import zip.nebula.client.network.irc.IrcMinigameType;
import zip.nebula.client.network.packet.IrcAndChatPackets.IrcMessagePacket;
import zip.nebula.client.network.packet.IrcAndChatPackets.IrcReceivePacket;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.network.ws.BackendConnectionManager;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.screen.ClientGuiScreen;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class NebulaCommandRegistry {
    public static final NebulaCommandRegistry INSTANCE = new NebulaCommandRegistry();
    public static final LinkedList REGISTERED_COMMANDS = new LinkedList();

    public static final boolean hasCommandPermission(PlatformSender platformSender, String str) {
        if (str == null) {
            return true;
        }
        return switch (str) {
            case "nebula.alpha" -> NebulaClient.INSTANCE.isAlphaUser();
            case "nebula.beta" -> NebulaClient.INSTANCE.isBetaUser();
            case "nebula.dev" -> NebulaClient.INSTANCE.isDevUser();
            default -> true;
        };
    }

    public final void registerCommand(Object obj) {
        REGISTERED_COMMANDS.add(obj);
    }

    public final void initializeCommands() {
        NebulaCommandRegistrar.initializeAllCommands(REGISTERED_COMMANDS);
    }

    @Command(name = "nebula irc")
    public static final class IrcCommand {
        public static final NebulaCommandRegistry.IrcCommand INSTANCE = new NebulaCommandRegistry.IrcCommand();

        @Execute
        public final void sendIrcMessage(@Join("message") String str) {
            if (!ClientGeneralSettings.INSTANCE.getShowIrc()) {
                NebulaChatLogger.processTextPrimary("IRC is disabled!");
                return;
            }
            NebulaCommandRegistry.IrcChatCommand.INSTANCE.applyIRCIs(str);
        }

        @Execute
        public final void toggleIrcChat() {
            if (!ClientGeneralSettings.INSTANCE.getShowIrc()) {
                NebulaCommandRegistry.IrcChatCommand.INSTANCE.setEnabled(false);
                NebulaChatLogger.processTextPrimary("IRC is disabled!");
                return;
            }
            boolean nextEnabled = !NebulaCommandRegistry.IrcChatCommand.INSTANCE.isEnabled();
            NebulaCommandRegistry.IrcChatCommand.INSTANCE.setEnabled(nextEnabled);
            if (nextEnabled) {
                NebulaChatLogger.processTextInternal("Entered IRC chat");
            } else {
                NebulaChatLogger.processTextPrimary("Quit IRC chat");
            }
        }
    }

    @Command(name = "nebula", aliases = {"nebulaclient", "n"})
    public static final class NebulaRootCommand {
        public static final NebulaCommandRegistry.NebulaRootCommand INSTANCE = new NebulaCommandRegistry.NebulaRootCommand();

        @Execute(name = "files")
        public final void executeFiles() {
            Util.getPlatform().openFile(NebulaClient.INSTANCE.getConfigDir());
        }

        @Execute(name = "macro", aliases = {"toggleMacro"})
        public final void executeMacro(@Join("name") String str) {
            MacroBase found = null;
            for (Object item : MacroBase.COMPANION.getRegisteredMacros()) {
                MacroBase candidate = (MacroBase) item;
                if (StringsKt.equals(candidate.getMacroName(), str, true)) {
                    found = candidate;
                    break;
                }
            }
            if (found == null) {
                NebulaChatLogger.processTextPrimary("No macro with name \"" + str + "\" found!");
                return;
            }
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, found, null, 2, null);
        }

        @Execute(name = "ping")
        public final void executePing() {
            double avgPing = NebulaRuntime.computeDistance(ServerPingTracker.INSTANCE.getDistancePrimary(), 2);
            double currentPing = NebulaRuntime.computeDistance(ServerPingTracker.INSTANCE.getDistanceAlt(), 2);
            NebulaChatLogger.processTextInternal("Ping: " + currentPing + ", AVG: " + avgPing);
        }

        @Execute(name = "localbugreport")
        @Permission({"nebula.dev"})
        public final void executeLocalbugreport() {
            CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new NebulaCommandRegistry.NebulaRootCommand.SaveLocalBugReportTask(null));
        }

        @Execute
        public final void openClientGui() {
            NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, ClientGuiScreen.INSTANCE);
        }

        @Execute(name = "tps")
        public final void executeTps() {
            NebulaChatLogger.processTextInternal("TPS: " + NebulaRuntime.computeFactor(ServerTickTracker.INSTANCE.getAverageTps(), 2));
        }

        @Execute(name = "reportbug", aliases = {"bugreport"})
        public final void executeReportbug() {
            BugReportCollector.INSTANCE.submitBugReport();
        }

        @Execute(name = "resetMiningSpeed", aliases = {"rms"})
        public final void executeResetminingspeed() {
            MiningStatsFetcher.INSTANCE.setEnabled(false);
            NebulaChatLogger.processTextInternal("Mining Speed data cleared. Restart the macro to fetch it again.");
        }

        public static final class SaveLocalBugReportTask extends SuspendLambda implements Function2<Object, Object, Object> {
            private static final DateTimeFormatter TIMESTAMP_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
            public Object spilledScope;
            public Object reportFile;
            public Object outputFile;
            public int label;
            public Object receiver;

            public SaveLocalBugReportTask(Continuation continuation) {
                super(2, continuation);
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                CoroutineScope scope = (CoroutineScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object outcome;

                try {
                    File reportTarget;
                    File writeTarget;
                    Object zipBytes;
                    switch (this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            DebugLogStore.INSTANCE.getDebugLogs().mkdirs();
                            reportTarget = FilesKt.resolve(
                                DebugLogStore.INSTANCE.getDebugLogs(),
                                "bugreport-" + LocalDateTime.now().format(TIMESTAMP_FMT) + ".zip"
                            );
                            writeTarget = reportTarget;
                            this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                            this.spilledScope = SpillingKt.nullOutSpilledVariable(scope);
                            this.reportFile = reportTarget;
                            this.outputFile = reportTarget;
                            this.label = 1;
                            zipBytes = BugReportCollector.INSTANCE.buildBugReportZip(this);
                            if (zipBytes == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            writeTarget = (File) this.outputFile;
                            reportTarget = (File) this.reportFile;
                            ResultKt.throwOnFailure(obj);
                            zipBytes = obj;
                            break;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    FilesKt.writeBytes(writeTarget, (byte[]) zipBytes);
                    outcome = KotlinResultUtils.of(reportTarget);
                } catch (Throwable t) {
                    outcome = KotlinResultUtils.of(ResultKt.createFailure(t));
                }

                dispatchOutcomeCallbacks(outcome);
                return Unit.INSTANCE;
            }

            private static void dispatchOutcomeCallbacks(Object outcome) {
                if (KotlinStdlib.resultIsSuccess(outcome)) {
                    File savedFile = (File) outcome;
                    NebulaRuntime.processCompletionCallbackSecondary(
                        () -> SaveLocalBugReportTask.notifySaveSuccess(savedFile)
                    );
                }
                Throwable failure = KotlinResultUtils.exceptionOrNull(outcome);
                if (failure != null) {
                    NebulaRuntime.processCompletionCallbackSecondary(
                        () -> SaveLocalBugReportTask.notifySaveFailure(failure)
                    );
                }
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                SaveLocalBugReportTask task = new SaveLocalBugReportTask(continuation);
                task.receiver = obj;
                return task;
            }

            public final Object invokeSuspendCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((SaveLocalBugReportTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            public static final void notifySaveSuccess(File file) {
                NebulaChatLogger.processTextInternal("Bug report saved to " + file.getAbsolutePath());
            }

            public static final void notifySaveFailure(Throwable ex) {
                String message = ex.getMessage();
                NebulaChatLogger.processTextPrimary(message != null ? message : "Failed to save bug report.");
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeSuspendCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }
        }
    }

    @Command(name = "nebula config")
    public static final class ConfigShareCommand {
        public static final NebulaCommandRegistry.ConfigShareCommand INSTANCE = new NebulaCommandRegistry.ConfigShareCommand();

        @Execute(name = "export")
        public final void executeExport() {
            ConfigSharingScreen.INSTANCE.stopTarget();
            NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, ConfigSharingScreen.INSTANCE);
        }

        @Execute(name = "import")
        public final void executeImport() {
            ConfigSharingScreen.INSTANCE.stopTargetPrimary();
            NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, ConfigSharingScreen.INSTANCE);
        }
    }

    @Command(name = "nebula duel")
    public static final class DuelCommand {
        public static final NebulaCommandRegistry.DuelCommand INSTANCE = new NebulaCommandRegistry.DuelCommand();

        @Execute(name = "accept")
        public final void executeAccept() {
            DuelSessionManager.INSTANCE.processTargetPrimary();
        }

        @Execute(name = "resign")
        public final void executeResign() {
            DuelSessionManager.INSTANCE.processTarget();
        }

        @Execute(name = "cancel")
        public final void executeCancel() {
            DuelSessionManager.INSTANCE.processTargetSecondary();
        }

        @Execute
        public final void processTarget(@Arg("game") NebulaCommandRegistry.DuelCommand.Mode mode, @Arg("username") String str) {
            DuelSessionManager.INSTANCE.startTICTACTOEEnum(mode.getTICTACTOE(), str);
        }

        @Execute(name = "deny")
        public final void executeDeny() {
            DuelSessionManager.INSTANCE.processTargetSecondary();
        }

        public enum Mode {
            TicTacToe(IrcMinigameType.TIC_TAC_TOE),
            Connect4(IrcMinigameType.CONNECT_FOUR),
            Gomoku(IrcMinigameType.GOMOKU),
            DotsAndBoxes(IrcMinigameType.DOTS_AND_BOXES),
            Reversi(IrcMinigameType.REVERSI),
            Hex(IrcMinigameType.HEX);

            public final IrcMinigameType tICTACTOE;
            public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

            Mode(IrcMinigameType tICTACTOE2) {
                this.tICTACTOE = tICTACTOE2;
            }

            public final IrcMinigameType getTICTACTOE() {
                return this.tICTACTOE;
            }
        }
    }

    public static final class IrcChatCommand {
        public static final NebulaCommandRegistry.IrcChatCommand INSTANCE = new NebulaCommandRegistry.IrcChatCommand();
        public static final ChatComponentBuilder chatPrefix = NebulaChatLogger.resolveChatPrefix("Nebula IRC");
        public static boolean enabled;

        @Subscribe
        public final void onSend(ChatEvent.Send send) {
            if (!ClientGeneralSettings.INSTANCE.getShowIrc() || !enabled || send.isCommand()) {
                return;
            }
            if (!send.getMessage().startsWith("/")) {
                send.cancel();
                BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new IrcMessagePacket(send.getMessage()));
            }
        }

        @Subscribe
        public final void onReceiveIrcEvent(ReceiveIrcEvent receiveIrcEvent) {
            if (!ClientGeneralSettings.INSTANCE.getShowIrc() || MinecraftAccessor.getPlayer() == null) {
                return;
            }
            IrcReceivePacket packet = receiveIrcEvent.getPacket();
            ChatComponentBuilder body = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
            body.setText(packet.getName());
            body.setColor(new Color(16755200));
            if (packet.getReplyingTo() != null && !Objects.equals(packet.getReplyingTo(), "null")) {
                body.appendColored(" replying to ", new Color(16733695));
                body.appendText(packet.getReplyingTo());
            }
            body.appendText(": ");
            String cleanText = NebulaRuntime.parseTextSecondary(
                KotlinStdlib.replaceString(packet.getMessage(), "&", "\u00a7", false, 4)
            ).replace("\u00a7", "&");
            body.appendColored(cleanText, new Color(16777215));
            MutableComponent rendered = ChatComponentBuilder.buildDefault(body, null, 1, null);
            NebulaChatLogger.processDisplayComponentPrimary(
                ChatComponentBuilder.buildDefault(chatPrefix, null, 1, null).append(rendered)
            );
        }

        public final void applyIRCIs(String str) {
            if (!ClientGeneralSettings.INSTANCE.getShowIrc()) {
                NebulaChatLogger.processTextPrimary("IRC is disabled!");
                return;
            }
            BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new IrcMessagePacket(str));
        }

        public final void setEnabled(boolean flag) {
            enabled = flag;
        }

        public final boolean isEnabled() {
            return enabled;
        }
    }
}
