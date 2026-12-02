package zip.nebula.client.module.general;

import io.ktor.client.plugins.websocket.BuildersKt;
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.UtilsKt;
import io.ktor.websocket.CloseReason;
import io.ktor.websocket.Frame;
import io.ktor.websocket.FrameCommonKt;
import java.awt.Color;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.DelayKt;
import kotlinx.coroutines.JobKt;
import kotlinx.coroutines.channels.ChannelIterator;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.network.chat.MutableComponent;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.auction.AuctionFlip;
import zip.nebula.client.feature.economy.auction.AuctionMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.network.dto.feature.AuctionWebSocketMessage;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;

final class AuctionNovaHandler {
    private static final String NOVA_WS_URL = "ws://23.158.232.8:8090";
    private static final String NOVA_ANSI_PREFIX =
        "\u001b[0;38;2;255;85;255mN\u001b[0;38;2;224;58;235mo\u001b[0;38;2;192;31;215mv\u001b[0;38;2;161;4;195ma\u001b[0;38;2;85;85;255m \u00bb \u001b[0m";
    private static final Color MUTED_TEXT_COLOR = new Color(148, 186, 186);
    private static final Color PRICE_TEXT_COLOR = new Color(255, 144, 8);
    private static final Color PROFIT_TEXT_COLOR = new Color(0, 213, 124);

    private AuctionNovaHandler() {
    }

    static void handleNovaFrame(AuctionHelperModule module, String rawFrame) {
        AuctionWebSocketMessage envelope = decodeEnvelope(rawFrame);
        if (envelope == null) {
            return;
        }

        String type = envelope.getType();
        if (Objects.equals(type, "authenticated")) {
            if (!AuctionHelperModule.connected) {
                AuctionHelperModule.setConnected(true);
                module.sendNovaChatNotice("\u00a73Connected!");
            }
            return;
        }
        if (Objects.equals(type, "flip")) {
            handleFlipMessage(envelope);
            return;
        }
        if (Objects.equals(type, "text")) {
            handleTextMessage(module, envelope);
        }
    }

    private static AuctionWebSocketMessage decodeEnvelope(String rawFrame) {
        try {
            Json json = NebulaRuntime.getJSON();
            json.getSerializersModule();
            return (AuctionWebSocketMessage) json.decodeFromString(
                AuctionWebSocketMessage.COMPANION.serializer(JsonElement.Companion.serializer()),
                rawFrame
            );
        } catch (Throwable ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to decode Nova websocket envelope", ex);
            return null;
        }
    }

    private static void handleFlipMessage(AuctionWebSocketMessage envelope) {
        if (!AuctionHelperModule.connected) {
            return;
        }
        AuctionFlip flip = decodeFlip((JsonElement) envelope.getData());
        if (flip == null) {
            return;
        }

        AuctionMacroFeature.INSTANCE.handleIncomingFlip(flip);
        NebulaChatLogger.processDisplayComponentPrimary(buildFlipChatComponent(flip));
    }

    private static AuctionFlip decodeFlip(JsonElement element) {
        try {
            Json json = NebulaRuntime.getJSON();
            json.getSerializersModule();
            return (AuctionFlip) json.decodeFromJsonElement(AuctionFlip.COMPANION.serializer(), element);
        } catch (Throwable ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to decode Nova auction flip", ex);
            return null;
        }
    }

    private static MutableComponent buildFlipChatComponent(AuctionFlip flip) {
        long estimatedProfit = flip.getTarget() - flip.getStartingBid();
        String viewCommand = "/viewauction " + flip.getId();
        String openHover = "Click to open this auction";

        MutableComponent prefix = ChatComponentBuilder.buildDefault(
            NebulaChatLogger.resolveChatPrefix(flip.getFinder()),
            null,
            1,
            null
        );
        ChatComponentBuilder body = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        appendSegment(body, flip.getItemName(), Color.MAGENTA, true, viewCommand, openHover);
        body.appendText(" ");
        appendSegment(body, "for", MUTED_TEXT_COLOR, false, viewCommand, openHover);
        body.appendText(" ");
        appendSegment(body, NebulaRuntime.formatTextExtra(flip.getStartingBid()), PRICE_TEXT_COLOR, true, viewCommand, openHover);
        body.appendText(" ");
        appendSegment(body, "coins", MUTED_TEXT_COLOR, false, viewCommand, openHover);
        body.appendText(" ");
        appendSegment(body, "(" + NebulaRuntime.formatTextExtra(estimatedProfit) + " estimated profit)", PROFIT_TEXT_COLOR, false, viewCommand, openHover);
        body.appendText(" ");
        appendSegment(body, "[REPORT]", Color.RED, true, "/nebula auction report " + flip.getId(), "Report this flip");
        return prefix.append(ChatComponentBuilder.buildDefault(body, null, 1, null));
    }

    private static void appendSegment(
        ChatComponentBuilder parent,
        String text,
        Color color,
        boolean bold,
        String command,
        String hoverText
    ) {
        ChatComponentBuilder segment = new ChatComponentBuilder(
            parent.getColor(),
            parent.isBold(),
            parent.isItalic(),
            parent.getClickEvent(),
            parent.getHoverEvent(),
            parent.getInsertion(),
            parent.getCustomFont()
        );
        segment.setText(text);
        segment.setColor(color);
        if (bold) {
            segment.setBold(true);
        }
        segment.setClickEvent(new RunCommand(command));
        segment.setHoverEvent(new ShowText(Component.literal(hoverText)));
        parent.append(segment);
    }

    private static void handleTextMessage(AuctionHelperModule module, AuctionWebSocketMessage envelope) {
        try {
            Json json = NebulaRuntime.getJSON();
            json.getSerializersModule();
            String text = (String) json.decodeFromJsonElement(StringSerializer.INSTANCE, (JsonElement) envelope.getData());
            if (text != null) {
                module.sendNovaChatNotice(StringsKt.removePrefix(text, NOVA_ANSI_PREFIX));
            }
        } catch (Throwable ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to decode Nova text notice", ex);
        }
    }

    static void processCloseReason(CloseReason closeReason, BooleanRef stopReconnectRef) {
        if (closeReason == null) {
            return;
        }
        short code = closeReason.getCode();
        if (code == 4401) {
            stopReconnectRef.element = true;
            AuctionHelperModule.INSTANCE.sendNovaChatNotice("\u00a7cNebula session is invalid. Restart Nova to sign in.");
        } else if (code == 4403) {
            if (AuctionHelperModule.INSTANCE.getRequiredRole() == Role.Alpha) {
                stopReconnectRef.element = true;
                AuctionHelperModule.INSTANCE.sendNovaChatNotice("\u00a7cNova requires an active Nebula account with Dev access or above.");
            }
        } else if (code == 1013) {
            AuctionHelperModule.INSTANCE.sendNovaChatNotice("\u00a7cNebula verification is temporarily unavailable. Retrying in 30 seconds.");
        }
    }

    static final class NovaSocketLoopCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object spilledToken;
        public Object spilledFlag;
        public int reconnectAttempt;

        NovaSocketLoopCoroutine(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object result) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            String token = null;
            BooleanRef authFailed = null;
            boolean resumingFromSocket = false;

            switch (this.reconnectAttempt) {
                case 0, 2 -> ResultKt.throwOnFailure(result);
                case 1 -> {
                    authFailed = (BooleanRef) this.spilledFlag;
                    token = (String) this.spilledToken;
                    resumingFromSocket = true;
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            while (resumingFromSocket || JobKt.isActive(this.getContext())) {
                if (!resumingFromSocket) {
                    token = NebulaClient.INSTANCE.getSessionStatus();
                    if (token == null || StringsKt.isBlank(token)) {
                        AuctionHelperModule.INSTANCE.sendNovaChatNotice("\u00a7cNebula session is invalid. Restart Nova to sign in.");
                        break;
                    }
                    authFailed = new BooleanRef();
                }

                if (connectOnceOrSuspend(result, coroutineSuspended, token, authFailed, resumingFromSocket)) {
                    return coroutineSuspended;
                }
                resumingFromSocket = false;

                if (authFailed.element) {
                    break;
                }

                this.spilledToken = null;
                this.spilledFlag = null;
                this.reconnectAttempt = 2;
                if (DelayKt.delay(30_000L, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }
            return Unit.INSTANCE;
        }

        private boolean connectOnceOrSuspend(
            Object resumeResult,
            Object coroutineSuspended,
            String bearerToken,
            BooleanRef authFailed,
            boolean resumingFromSocket
        ) {
            try {
                if (resumingFromSocket) {
                    ResultKt.throwOnFailure(resumeResult);
                } else {
                    this.spilledToken = null;
                    this.spilledFlag = authFailed;
                    this.reconnectAttempt = 1;
                    Object outcome = BuildersKt.webSocket(
                        NebulaRuntime.getHTTP_CLIENT(),
                        NOVA_WS_URL,
                        builder -> attachBearerAuth(bearerToken, (HttpRequestBuilder) builder),
                        new NovaMessageHandlerCoroutine(authFailed, null),
                        this
                    );
                    if (outcome == coroutineSuspended) {
                        return true;
                    }
                }
            } catch (CancellationException ex) {
                AuctionHelperModule.setActiveSocketSession(null);
                AuctionHelperModule.setConnected(false);
                throw ex;
            } catch (Throwable ex) {
                if (!authFailed.element) {
                    AuctionHelperModule.INSTANCE.sendNovaChatNotice("\u00a7cNova connection failed :( retrying in 30 seconds");
                }
            } finally {
                AuctionHelperModule.setActiveSocketSession(null);
                AuctionHelperModule.setConnected(false);
            }
            return false;
        }

        public static Unit attachBearerAuth(String token, HttpRequestBuilder builder) {
            UtilsKt.bearerAuth(builder, token);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object value, Continuation continuation) {
            return new NovaSocketLoopCoroutine(continuation);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return ((NovaSocketLoopCoroutine) this.create(scope, (Continuation) continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    static final class NovaMessageHandlerCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object spilledSession;
        public int label;
        public Object receiver;
        public final BooleanRef shouldReconnectRef;

        NovaMessageHandlerCoroutine(BooleanRef shouldReconnectRef, Continuation continuation) {
            super(2, continuation);
            this.shouldReconnectRef = shouldReconnectRef;
        }

        @Override
        public final Object invokeSuspend(Object result) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            DefaultClientWebSocketSession session = (DefaultClientWebSocketSession) this.receiver;
            ChannelIterator iterator;
            Throwable failure = null;

            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(result);
                    AuctionHelperModule.setActiveSocketSession(session);
                    try {
                        iterator = session.getIncoming().iterator();
                    } catch (Throwable ex) {
                        return awaitCloseAfterLoop(session, ex, coroutineSuspended);
                    }
                }
                case 1 -> {
                    iterator = (ChannelIterator) this.spilledSession;
                    try {
                        ResultKt.throwOnFailure(result);
                        if (!((Boolean) result)) {
                            return awaitCloseAfterLoop(session, null, coroutineSuspended);
                        }
                        consumeFrame((Frame) iterator.next());
                    } catch (Throwable ex) {
                        return awaitCloseAfterLoop(session, ex, coroutineSuspended);
                    }
                }
                case 2 -> {
                    ResultKt.throwOnFailure(result);
                    processCloseReason((CloseReason) result, this.shouldReconnectRef);
                    return Unit.INSTANCE;
                }
                case 3 -> {
                    failure = (Throwable) this.spilledSession;
                    ResultKt.throwOnFailure(result);
                    processCloseReason((CloseReason) result, this.shouldReconnectRef);
                    throw KotlinResultUtils.sneakyThrow(failure);
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            while (true) {
                Object hasNext;
                try {
                    this.receiver = session;
                    this.spilledSession = iterator;
                    this.label = 1;
                    hasNext = iterator.hasNext(this);
                } catch (Throwable ex) {
                    failure = ex;
                    break;
                }
                if (hasNext == coroutineSuspended) {
                    return coroutineSuspended;
                }
                try {
                    if (!((Boolean) hasNext)) {
                        break;
                    }
                    consumeFrame((Frame) iterator.next());
                } catch (Throwable ex) {
                    failure = ex;
                    break;
                }
            }
            return awaitCloseAfterLoop(session, failure, coroutineSuspended);
        }

        private static void consumeFrame(Frame frame) {
            if (frame instanceof Frame.Text textFrame) {
                AuctionHelperModule.dispatchIncomingMessage(
                    AuctionHelperModule.INSTANCE,
                    FrameCommonKt.readText(textFrame)
                );
            }
        }

        private Object awaitCloseAfterLoop(DefaultClientWebSocketSession session, Throwable failure, Object coroutineSuspended) {
            AuctionHelperModule.setConnected(false);
            Deferred closeDeferred = session.getCloseReason();
            this.receiver = SpillingKt.nullOutSpilledVariable(session);
            this.spilledSession = failure;
            this.label = failure != null ? 3 : 2;
            Object awaited = closeDeferred.await(this);
            if (awaited == coroutineSuspended) {
                return coroutineSuspended;
            }
            processCloseReason((CloseReason) awaited, this.shouldReconnectRef);
            if (failure != null) {
                throw KotlinResultUtils.sneakyThrow(failure);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object value, Continuation continuation) {
            NovaMessageHandlerCoroutine coroutine = new NovaMessageHandlerCoroutine(this.shouldReconnectRef, continuation);
            coroutine.receiver = value;
            return coroutine;
        }

        @Override
        public Object invoke(Object session, Object continuation) {
            return ((NovaMessageHandlerCoroutine) this.create(session, (Continuation) continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    static final class ReportFlipCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object spilledState;
        public int label;
        public Object receiver;
        public final DefaultClientWebSocketSession session;
        public final String encodedPayload;
        public final String auctionId;

        ReportFlipCoroutine(DefaultClientWebSocketSession session, String encodedPayload, String auctionId, Continuation continuation) {
            super(2, continuation);
            this.session = session;
            this.encodedPayload = encodedPayload;
            this.auctionId = auctionId;
        }

        @Override
        public final Object invokeSuspend(Object result) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            try {
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(result);
                        CoroutineScope scope = (CoroutineScope) this.receiver;
                        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                        this.spilledState = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        if (this.session.send(new Frame.Text(this.encodedPayload), this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case 1 -> ResultKt.throwOnFailure(result);
                    default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
            } catch (Throwable ex) {
                NebulaClient.INSTANCE.getLOGGER().warn("Could not report auction " + this.auctionId + " to Nova", ex);
                NebulaChatLogger.processTextPrimary("Could not report the flip to Nova.");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object value, Continuation continuation) {
            ReportFlipCoroutine coroutine = new ReportFlipCoroutine(this.session, this.encodedPayload, this.auctionId, continuation);
            coroutine.receiver = value;
            return coroutine;
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return ((ReportFlipCoroutine) this.create(scope, (Continuation) continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    static final class SendPayloadCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object spilledState;
        public int label;
        public Object receiver;
        public final DefaultClientWebSocketSession session;
        public final String payloadJson;

        SendPayloadCoroutine(DefaultClientWebSocketSession session, String payloadJson, Continuation continuation) {
            super(2, continuation);
            this.session = session;
            this.payloadJson = payloadJson;
        }

        @Override
        public final Object invokeSuspend(Object result) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            try {
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(result);
                        CoroutineScope scope = (CoroutineScope) this.receiver;
                        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                        this.spilledState = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        if (this.session.send(new Frame.Text(this.payloadJson), this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case 1 -> ResultKt.throwOnFailure(result);
                    default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
            } catch (Throwable ex) {
                NebulaClient.INSTANCE.getLOGGER().warn("Could not sent to Nova", ex);
                NebulaChatLogger.processTextPrimary("Could not send to Nova.");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object value, Continuation continuation) {
            SendPayloadCoroutine coroutine = new SendPayloadCoroutine(this.session, this.payloadJson, continuation);
            coroutine.receiver = value;
            return coroutine;
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return ((SendPayloadCoroutine) this.create(scope, (Continuation) continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }
}
