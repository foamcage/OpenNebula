package zip.nebula.client.module.general;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.permission.Permission;
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlinx.coroutines.Job;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.auction.AuctionMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.network.dto.feature.AuctionWebSocketMessage;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AuctionHelperModule extends FeatureModule {
    public static final AuctionHelperModule INSTANCE = new AuctionHelperModule();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(AuctionHelperModule.class, "active", "getActive()Z", 0)
    };
    public static final String ICON_NAME = "gavel";
    public static final long ACCENT_COLOR = ColorKt.Color(0xFFE8B84AL);
    public static final Role REQUIRED_ROLE = Role.Alpha;
    public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getConfigManager(),
        "General",
        null,
        2,
        null
    );
    public static final ToggleSetting activeSetting = SettingCategory.invokeWithDefaults(
        generalCategory,
        false,
        "Active",
        null,
        null,
        boolVal -> onActiveSettingChanged((Boolean) boolVal),
        12,
        null
    );

    public static volatile boolean connected;
    public static volatile DefaultClientWebSocketSession activeSocketSession;
    public static Job socketJob;
    public static List FEATURES;
    public static List COMMANDS;
    private static volatile boolean listsInitialized;

    public AuctionHelperModule() {
        super("General", "Auction Helper", "Live auction flips from Nebula's flip finder, with optional auto-buy.");
    }

    public long getACCENT_COLOR() {
        return ACCENT_COLOR;
    }

    @Override
    public Role getRequiredRole() {
        return REQUIRED_ROLE;
    }

    @Override
    public String getIconName() {
        return ICON_NAME;
    }

    @Override
    public Color getAccentColor() {
        return ComposeGraphics.colorBox(this.getACCENT_COLOR());
    }

    @Override
    public List getEventListeners() {
        ensureListsInitialized();
        return FEATURES;
    }

    @Override
    public List getFeatures() {
        ensureListsInitialized();
        return COMMANDS;
    }

    @Override
    public void registerFeatures() {
        super.registerFeatures();
        if (this.isAccessible() && this.getActive()) {
            this.connectNovaSocket();
        }
    }

    @Override
    public void unregisterFeatures() {
        this.disconnectNovaSocket();
        super.unregisterFeatures();
    }

    private boolean getActive() {
        return (Boolean) activeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static Unit onActiveSettingChanged(boolean enabled) {
        if (enabled) {
            INSTANCE.connectNovaSocket();
        } else {
            INSTANCE.disconnectNovaSocket();
        }
        return Unit.INSTANCE;
    }

    private void connectNovaSocket() {
        Job job = socketJob;
        if (job != null && job.isActive()) {
            return;
        }
        this.disconnectNovaSocket();
        socketJob = CoroutineUtils.launch(
            NebulaRuntime.getCLIENT_SCOPE(),
            new AuctionNovaHandler.NovaSocketLoopCoroutine(null)
        );
    }

    private void disconnectNovaSocket() {
        if (socketJob != null) {
            KotlinStdlib.cancelJob(socketJob, null, 1);
        }
        socketJob = null;
        activeSocketSession = null;
        connected = false;
    }

    public static void setActiveSocketSession(DefaultClientWebSocketSession session) {
        activeSocketSession = session;
    }

    public static void setConnected(boolean flag) {
        connected = flag;
    }

    public static void dispatchIncomingMessage(AuctionHelperModule module, String message) {
        AuctionNovaHandler.handleNovaFrame(module, message);
    }

    public final void sendNovaChatNotice(String notice) {
        NebulaChatLogger.processDisplayComponentPrimary(
            ChatComponentBuilder.buildDefault(NebulaChatLogger.resolveChatPrefix("Nova"), null, 1, null).append(notice)
        );
    }

    public final void sendNovaMessage(String auctionId) {
        DefaultClientWebSocketSession session = activeSocketSession;
        if (!connected || session == null) {
            NebulaChatLogger.processTextPrimary("Nova is not connected.");
            return;
        }

        String currentLabel = NebulaClient.INSTANCE.getUserProfile().getCurrentLabel();
        if (currentLabel == null) {
            currentLabel = "";
        }

        AuctionReport report = new AuctionReport(auctionId, currentLabel);
        AuctionWebSocketMessage message = new AuctionWebSocketMessage("report", report);
        Json json = NebulaRuntime.getJSON();
        json.getSerializersModule();
        String encoded = json.encodeToString(
            AuctionWebSocketMessage.COMPANION.serializer(AuctionReport.COMPANION.serializer()),
            message
        );
        CoroutineUtils.launch(
            NebulaRuntime.getCLIENT_SCOPE(),
            new AuctionNovaHandler.ReportFlipCoroutine(session, encoded, auctionId, null)
        );
    }

    public final void reportAuctionFlip(String input) {
        DefaultClientWebSocketSession session = activeSocketSession;
        if (!connected || session == null) {
            NebulaChatLogger.processTextPrimary("Nova is not connected.");
            return;
        }

        List parts = StringsKt.split(input, new String[]{" "}, false, 2);
        String commandType = (String) parts.get(0);
        String payloadArg = (String) CollectionsKt.getOrNull(parts, 1);
        Json json = NebulaRuntime.getJSON();
        AuctionWebSocketMessage message = new AuctionWebSocketMessage(commandType, payloadArg);
        json.getSerializersModule();
        String encoded = json.encodeToString(
            AuctionWebSocketMessage.COMPANION.serializer(BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE)),
            message
        );
        CoroutineUtils.launch(
            NebulaRuntime.getCLIENT_SCOPE(),
            new AuctionNovaHandler.SendPayloadCoroutine(session, encoded, null)
        );
    }

    private static synchronized void ensureListsInitialized() {
        if (listsInitialized) {
            return;
        }
        FEATURES = CollectionsKt.listOf(AuctionMacroFeature.INSTANCE);
        COMMANDS = CollectionsKt.listOf(AuctionReportCommand.INSTANCE);
        listsInitialized = true;
    }

    @Command(name = "nebula auction")
    public static final class AuctionReportCommand {
        public static final AuctionReportCommand INSTANCE = new AuctionReportCommand();

        @Execute
        @Permission({"nebula.alpha"})
        public final void reportAuctionMessage(@Join("message") String message) {
            AuctionHelperModule.INSTANCE.reportAuctionFlip(message);
        }

        @Execute(name = "report")
        @Permission({"nebula.alpha"})
        public final void executeReport(@Arg String auctionId) {
            AuctionHelperModule.INSTANCE.sendNovaMessage(auctionId);
        }
    }

    @Serializable
    public static final class AuctionReport {
        public static final Companion COMPANION = new Companion(null);
        public final String auctionId;
        public final String user;

        public AuctionReport(String auctionId, String user) {
            this.auctionId = auctionId;
            this.user = user;
        }

        public AuctionReport(int seenMask, String auctionId, String user, SerializationConstructorMarker serializationMarker) {
            if (3 != (3 & seenMask)) {
                PluginExceptionsKt.throwMissingFieldException(seenMask, 3, Serializer.INSTANCE.getDescriptor());
            }
            this.auctionId = auctionId;
            this.user = user;
        }

        @JvmStatic
        public static final void writeSelf(AuctionReport self, CompositeEncoder output, SerialDescriptor serialDesc) {
            output.encodeStringElement(serialDesc, 0, self.auctionId);
            output.encodeStringElement(serialDesc, 1, self.user);
        }

        @Override
        public String toString() {
            return "AuctionReport(auctionId=" + this.auctionId + ", user=" + this.user + ")";
        }

        @Override
        public int hashCode() {
            return this.auctionId.hashCode() * 31 + this.user.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof AuctionReport report)) {
                return false;
            }
            return Objects.equals(this.auctionId, report.auctionId) && Objects.equals(this.user, report.user);
        }

        public static final class Companion {
            public Companion() {
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }

            public final KSerializer serializer() {
                return Serializer.INSTANCE;
            }
        }

        @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
        )
        public static final class Serializer implements GeneratedSerializer {
            public static final Serializer INSTANCE = new Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            static {
                PluginGeneratedSerialDescriptor descriptor = new PluginGeneratedSerialDescriptor(
                    "zip.nebula.client.module.general.AuctionHelperModule$AuctionReport",
                    INSTANCE,
                    2
                );
                descriptor.addElement("auctionId", false);
                descriptor.addElement("user", false);
                DESCRIPTOR = descriptor;
            }

            @Override
            public final SerialDescriptor getDescriptor() {
                return DESCRIPTOR;
            }

            @Override
            public final KSerializer[] childSerializers() {
                return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE};
            }

            public final void serializeTyped(Encoder encoder, AuctionReport value) {
                SerialDescriptor descriptor = DESCRIPTOR;
                CompositeEncoder composite = encoder.beginStructure(descriptor);
                AuctionReport.writeSelf(value, composite, descriptor);
                composite.endStructure(descriptor);
            }

            public final AuctionReport deserializeTyped(Decoder decoder) {
                SerialDescriptor descriptor = DESCRIPTOR;
                CompositeDecoder composite = decoder.beginStructure(descriptor);
                int seenMask = 0;
                String auctionId = null;
                String user = null;
                if (composite.decodeSequentially()) {
                    auctionId = composite.decodeStringElement(descriptor, 0);
                    seenMask |= 1;
                    user = composite.decodeStringElement(descriptor, 1);
                    seenMask |= 2;
                } else {
                    boolean reading = true;
                    while (reading) {
                        int index = composite.decodeElementIndex(descriptor);
                        switch (index) {
                            case -1 -> reading = false;
                            case 0 -> {
                                auctionId = composite.decodeStringElement(descriptor, 0);
                                seenMask |= 1;
                            }
                            case 1 -> {
                                user = composite.decodeStringElement(descriptor, 1);
                                seenMask |= 2;
                            }
                            default -> throw new UnknownFieldException(index);
                        }
                    }
                }
                composite.endStructure(descriptor);
                return new AuctionReport(seenMask, auctionId, user, null);
            }

            @Override
            public void serialize(Encoder encoder, Object value) {
                this.serializeTyped(encoder, (AuctionReport) value);
            }

            @Override
            public Object deserialize(Decoder decoder) {
                return this.deserializeTyped(decoder);
            }
        }
    }
}
