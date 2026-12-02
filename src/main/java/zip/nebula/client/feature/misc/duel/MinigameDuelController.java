package zip.nebula.client.feature.misc.duel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.combat.core.DuelMessage;
import zip.nebula.client.network.irc.IrcMinigameType;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class MinigameDuelController {
    public final String localPlayerId;
    public final String localPlayerName;
    public final Function0 clockMsProvider;
    public final Function2 messageSender;
    public final Function1 statusNotifier;
    public Invitation pendingInvitation;
    public ActiveMatch activeMatch;
    public boolean backendConnected;
    public long nextKeepaliveAtMs;
    public final LinkedHashMap<String, EndedDuel> endedDuels;

    public MinigameDuelController(
        String localPlayerId, String localPlayerName, Function0 clockMsProvider,
        Function2 messageSender, Function1 statusNotifier
    ) {
        this.localPlayerId = localPlayerId;
        this.localPlayerName = localPlayerName;
        this.clockMsProvider = clockMsProvider;
        this.messageSender = messageSender;
        this.statusNotifier = statusNotifier;
        this.endedDuels = new LinkedHashMap<>();
    }

    private long currentTimeMs() {
        return KotlinReflectBridge.unboxLong(this.clockMsProvider.invoke());
    }

    private void recordPeerActivity(ActiveMatch match) {
        match.setLastActivityAtMs(this.currentTimeMs());
        match.setDisconnectStartedAtMs(null);
    }

    public final void cancelOrDeclineInvitation() {
        Invitation invitation = this.pendingInvitation;
        if (invitation == null) {
            this.statusNotifier.invoke("No pending duel request.");
            return;
        }
        String reason = invitation.isOutgoing() ? "cancelled" : "declined";
        sendEndPacketDefault(this, invitation.getId(), invitation.getPeer(), reason, null, false, 24, null);
        this.pendingInvitation = null;
        this.statusNotifier.invoke("Duel request " + reason + ".");
    }

    private void startMatchFromInvitation(Invitation invitation, int localPlayerSlot) {
        ActiveMatch match = new ActiveMatch(
            invitation.getId(), invitation.getPeer(), invitation.getName(), invitation.getGame(), localPlayerSlot
        );
        long now = this.currentTimeMs();
        match.setLastActivityAtMs(now);
        match.setDisconnectStartedAtMs(now);
        this.activeMatch = match;
        this.pendingInvitation = null;
        this.nextKeepaliveAtMs = 0L;
    }

    public final void setBackendConnected(boolean connected) {
        if (this.backendConnected == connected) {
            return;
        }
        this.backendConnected = connected;
        this.nextKeepaliveAtMs = 0L;
        if (this.activeMatch != null) {
            this.activeMatch.setDisconnectStartedAtMs(connected ? this.currentTimeMs() : null);
            this.activeMatch.setSyncedMoveCount(-1);
        }
        if (connected) {
            for (EndedDuel endedDuel : List.copyOf(this.endedDuels.values())) {
                this.messageSender.invoke(endedDuel.getPeer(), endedDuel.getMessage());
            }
        }
    }

    public final void closeOrResignDuel() {
        ActiveMatch match = this.activeMatch;
        if (match == null) {
            if (this.pendingInvitation != null) {
                this.cancelOrDeclineInvitation();
            }
            return;
        }
        String endReason = MinigameDuelPacketHelper.resolveLocalCloseReason(match);
        sendEndPacketDefault(
            this, match.getId(), match.getPeerId(), endReason, match.getBoard().getItems(), false, 16, null
        );
        this.activeMatch = null;
    }

    public static void sendEndPacketDefault(
        MinigameDuelController controller, String duelId, String peerId, String reason,
        List moves, boolean sendImmediately, int mask, Object superCallMarker
    ) {
        List resolvedMoves = (mask & 8) != 0 ? CollectionsKt.emptyList() : moves;
        boolean resolvedSendNow = (mask & 16) != 0 || sendImmediately;
        controller.sendEndPacket(duelId, peerId, reason, resolvedMoves, resolvedSendNow);
    }

    public final void submitLocalMove(int moveIndex) {
        ActiveMatch match = this.activeMatch;
        if (match == null || !this.canSubmitLocalMove()) {
            return;
        }
        String preMoveHash = match.getBoard().getText();
        int preMovePly = match.getBoard().getCount();
        if (match.getBoard().isCountPrimary(moveIndex)) {
            match.setLastMoveCount(match.getBoard().getCount());
            this.messageSender.invoke(
                match.getPeerId(), new DuelMessage("move", match.getId(), preMovePly, preMoveHash, moveIndex)
            );
        }
    }

    private void abortDueToSyncError(ActiveMatch match) {
        match.setEndReasonMessage("Duel ended: boards could not be synchronized.");
        sendEndPacketDefault(
            this, match.getId(), match.getPeerId(), "sync_error", match.getBoard().getItems(), false, 16, null
        );
    }

    public final void sendChallenge(String targetPeerId, String targetName, IrcMinigameType gameType) {
        if (!this.backendConnected) {
            this.statusNotifier.invoke("Connect to the backend before sending a duel request.");
            return;
        }
        if (Objects.equals(targetPeerId, this.localPlayerId)) {
            this.statusNotifier.invoke("You cannot duel yourself.");
            return;
        }
        if (this.activeMatch != null || this.pendingInvitation != null) {
            this.statusNotifier.invoke("Finish or cancel your current duel request first.");
            return;
        }
        this.pendingInvitation = new Invitation(
            UUID.randomUUID().toString(), targetPeerId, targetName, gameType, true,
            this.currentTimeMs() + MinigameDuelPacketHelper.INVITATION_TTL_MS
        );
        this.resendPendingInvitationSignal();
        this.statusNotifier.invoke(
            "Challenged " + targetName + " to " + gameType.getLabelPrimary() + ". Waiting for a response..."
        );
    }

    public final boolean isBackendConnected() {
        return this.backendConnected;
    }

    public final void acceptPendingInvitation() {
        Invitation invitation = this.pendingInvitation;
        if (invitation == null) {
            this.statusNotifier.invoke("No pending duel request.");
            return;
        }
        if (invitation.isOutgoing()) {
            this.statusNotifier.invoke("Waiting for " + invitation.getName() + " to accept.");
            return;
        }
        long now = this.currentTimeMs();
        if (!this.backendConnected || now >= invitation.getExpires()) {
            this.statusNotifier.invoke("This request is unavailable or expired.");
            return;
        }
        invitation.setAccepted(true);
        invitation.setAcceptedSince(now);
        this.messageSender.invoke(invitation.getPeer(), new DuelMessage("accept", invitation.getId()));
        this.statusNotifier.invoke(
            "Accepting " + invitation.getName() + "'s " + invitation.getGame().getLabelPrimary() + " challenge..."
        );
    }

    public final void handleIncomingPacket(String senderPeerId, DuelMessage duelMessage) {
        if (!this.backendConnected || Objects.equals(senderPeerId, this.localPlayerId)) {
            return;
        }
        EndedDuel endedDuel = this.endedDuels.get(duelMessage.getDuelId());
        if (endedDuel != null) {
            if (Objects.equals(senderPeerId, endedDuel.getPeer()) && !Objects.equals(duelMessage.getType(), "end")) {
                this.messageSender.invoke(senderPeerId, endedDuel.getMessage());
            }
            return;
        }
        if (Objects.equals(duelMessage.getType(), "invite")) {
            this.handleInvitePacket(senderPeerId, duelMessage);
            return;
        }
        Invitation invitation = this.pendingInvitation;
        if (invitation != null
            && Objects.equals(invitation.getId(), duelMessage.getDuelId())
            && Objects.equals(invitation.getPeer(), senderPeerId)) {
            this.handlePendingInvitationPacket(senderPeerId, invitation, duelMessage);
            return;
        }
        ActiveMatch match = this.activeMatch;
        if (match == null) {
            if (MinigameDuelPacketHelper.ACTIVE_MATCH_PACKET_TYPES.contains(duelMessage.getType())) {
                this.messageSender.invoke(
                    senderPeerId,
                    new DuelMessage("end", duelMessage.getDuelId(), 0, null, null, 0, null, 0, null, "resigned", 508, null)
                );
            }
            return;
        }
        if (Objects.equals(match.getId(), duelMessage.getDuelId())
            && Objects.equals(match.getPeerId(), senderPeerId)
            && match.getEndReasonMessage() == null) {
            this.handleActiveMatchPacket(senderPeerId, match, duelMessage);
        }
    }

    private void handlePendingInvitationPacket(String senderPeerId, Invitation invitation, DuelMessage duelMessage) {
        if (this.currentTimeMs() >= invitation.getExpires()) {
            this.tick();
            return;
        }
        switch (duelMessage.getType()) {
            case "accept" -> {
                if (invitation.isOutgoing()) {
                    this.startMatchFromInvitation(invitation, 1);
                    this.messageSender.invoke(
                        senderPeerId, new DuelMessage("start", invitation.getId(), invitation.getGame().getLabelAlt())
                    );
                }
            }
            case "end" -> {
                sendEndPacketDefault(this, invitation.getId(), senderPeerId, "closed", null, false, 8, null);
                this.pendingInvitation = null;
                String label = MinigameDuelPacketHelper.formatInvitationEndReason(duelMessage.getReason());
                this.statusNotifier.invoke("Duel request ended: " + label + ".");
            }
            case "start" -> {
                if (!invitation.isOutgoing()
                    && invitation.isAccepted()
                    && Objects.equals(duelMessage.getGame(), invitation.getGame().getLabelAlt())) {
                    this.startMatchFromInvitation(invitation, 2);
                    MinigameDuelPacketHelper.sendMatchControlPacket(this.messageSender, this.activeMatch, "sync");
                }
            }
            case "receipt" -> invitation.setReceived(true);
            default -> {
            }
        }
    }

    private void handleActiveMatchPacket(String senderPeerId, ActiveMatch match, DuelMessage duelMessage) {
        switch (duelMessage.getType()) {
            case "accept" -> {
                if (match.getLocalPlayerSlot() == 1) {
                    this.messageSender.invoke(
                        senderPeerId, new DuelMessage("start", match.getId(), match.getGame().getLabelAlt())
                    );
                }
            }
            case "end" -> this.handleMatchEndPacket(senderPeerId, match, duelMessage);
            case "move" -> this.handleMatchMovePacket(match, duelMessage);
            case "sync" -> this.handleMatchSyncPacket(match, duelMessage);
            case "start" -> MinigameDuelPacketHelper.sendMatchControlPacket(this.messageSender, match, "sync");
            case "ack", "ping", "pong" -> this.handleHeartbeatSync(match, duelMessage);
            default -> {
            }
        }
    }

    private void handleMatchEndPacket(String senderPeerId, ActiveMatch match, DuelMessage duelMessage) {
        if (Objects.equals(duelMessage.getReason(), "completed")) {
            if (!MinigameDuelPacketHelper.reconcileBoardHistory(match, duelMessage.getMoves(), null)
                || !match.getBoard().isState()) {
                this.abortDueToSyncError(match);
                return;
            }
            match.setSyncedMoveCount(match.getBoard().getCount());
        } else if (!match.getBoard().isState()) {
            match.setEndReasonMessage(MinigameDuelPacketHelper.resolvePeerEndMessage(match, duelMessage.getReason()));
        }
        sendEndPacketDefault(this, match.getId(), senderPeerId, "closed", null, false, 8, null);
    }

    private void handleMatchMovePacket(ActiveMatch match, DuelMessage duelMessage) {
        int currentPly = match.getBoard().getCount();
        if (duelMessage.getPly() == currentPly
            && Objects.equals(duelMessage.getHash(), match.getBoard().getText())
            && match.getBoard().getCountPrimary() != match.getLocalPlayerSlot()) {
            if (!match.getBoard().isCountPrimary(duelMessage.getMove())) {
                this.abortDueToSyncError(match);
                return;
            }
            match.setLastMoveCount(match.getBoard().getCount());
        } else if (duelMessage.getPly() >= currentPly) {
            MinigameDuelPacketHelper.sendMatchControlPacket(this.messageSender, match, "sync");
            return;
        }
        this.recordPeerActivity(match);
        if (duelMessage.getPly() + 1 == match.getBoard().getCount()) {
            match.setSyncedMoveCount(match.getBoard().getCount());
        }
        MinigameDuelPacketHelper.sendMatchControlPacket(this.messageSender, match, "ack");
    }

    private void handleMatchSyncPacket(ActiveMatch match, DuelMessage duelMessage) {
        if (!MinigameDuelPacketHelper.reconcileBoardHistory(match, duelMessage.getMoves(), duelMessage.getHash())) {
            this.abortDueToSyncError(match);
            return;
        }
        this.recordPeerActivity(match);
        int localPly = match.getBoard().getCount();
        if (duelMessage.getMoves().size() == localPly) {
            match.setSyncedMoveCount(localPly);
        }
        String responseType = duelMessage.getMoves().size() < localPly ? "sync" : "ack";
        MinigameDuelPacketHelper.sendMatchControlPacket(this.messageSender, match, responseType);
    }

    private void handleHeartbeatSync(ActiveMatch match, DuelMessage duelMessage) {
        this.recordPeerActivity(match);
        if (duelMessage.getPly() == match.getBoard().getCount()
            && Objects.equals(duelMessage.getHash(), match.getBoard().getText())) {
            match.setSyncedMoveCount(match.getBoard().getCount());
        } else if (duelMessage.getPly() >= match.getSyncedMoveCount()) {
            match.setSyncedMoveCount(-1);
            MinigameDuelPacketHelper.sendMatchControlPacket(this.messageSender, match, "sync");
        }
        if (Objects.equals(duelMessage.getType(), "ping")) {
            MinigameDuelPacketHelper.sendMatchControlPacket(this.messageSender, match, "pong");
        }
    }

    public final void tick() {
        long now = this.currentTimeMs();
        this.tickPendingInvitation(now);
        this.tickActiveMatchTimeouts(now);
        this.tickKeepalive(now);
    }

    private void tickPendingInvitation(long now) {
        Invitation invitation = this.pendingInvitation;
        if (invitation == null) {
            return;
        }
        if (now >= invitation.getExpires()) {
            sendEndPacketDefault(this, invitation.getId(), invitation.getPeer(), "expired", null, false, 24, null);
            this.pendingInvitation = null;
            this.statusNotifier.invoke("Duel request expired.");
            return;
        }
        Long acceptedSince = invitation.getAcceptedSince();
        if (invitation.isAccepted()
            && acceptedSince != null
            && now - acceptedSince >= MinigameDuelPacketHelper.ACCEPT_RESPONSE_TIMEOUT_MS) {
            sendEndPacketDefault(this, invitation.getId(), invitation.getPeer(), "unresponsive", null, false, 8, null);
            this.pendingInvitation = null;
            this.statusNotifier.invoke(
                invitation.getName() + " did not respond to your accept. Duel request cancelled."
            );
        }
    }

    private void tickActiveMatchTimeouts(long now) {
        ActiveMatch match = this.activeMatch;
        if (match == null || !this.backendConnected || match.getEndReasonMessage() != null || match.getBoard().isState()) {
            return;
        }
        if (match.getDisconnectStartedAtMs() == null
            && now - match.getLastActivityAtMs() >= MinigameDuelPacketHelper.DISCONNECT_GRACE_START_MS) {
            match.setDisconnectStartedAtMs(now);
        }
        Long disconnectStarted = match.getDisconnectStartedAtMs();
        if (disconnectStarted != null && now - disconnectStarted >= MinigameDuelPacketHelper.DISCONNECT_FORFEIT_MS) {
            match.setEndReasonMessage("Opponent disconnected. You win.");
            sendEndPacketDefault(
                this, match.getId(), match.getPeerId(), "timeout", match.getBoard().getItems(), false, 16, null
            );
        }
    }

    private void tickKeepalive(long now) {
        if (!this.backendConnected || now < this.nextKeepaliveAtMs) {
            return;
        }
        this.nextKeepaliveAtMs = now + MinigameDuelPacketHelper.KEEPALIVE_INTERVAL_MS;
        this.resendPendingInvitationSignal();
        ActiveMatch match = this.activeMatch;
        if (match != null && match.getEndReasonMessage() == null) {
            MinigameDuelPacketHelper.sendMatchControlPacket(this.messageSender, match, "ping");
        }
    }

    public final boolean canSubmitLocalMove() {
        ActiveMatch match = this.activeMatch;
        return match != null
            && this.backendConnected
            && match.getEndReasonMessage() == null
            && !match.getBoard().isState()
            && match.getDisconnectStartedAtMs() == null
            && match.getSyncedMoveCount() == match.getBoard().getCount()
            && match.getBoard().getCountPrimary() == match.getLocalPlayerSlot();
    }

    private void sendEndPacket(String duelId, String peerId, String reason, List moves, boolean sendImmediately) {
        DuelMessage duelMessage = new DuelMessage("end", duelId, moves, reason);
        this.endedDuels.put(duelId, new EndedDuel(peerId, duelMessage));
        while (this.endedDuels.size() > MinigameDuelPacketHelper.MAX_ENDED_DUELS_HISTORY) {
            this.endedDuels.remove(CollectionsKt.first(this.endedDuels.keySet()));
        }
        if (sendImmediately && this.backendConnected) {
            this.messageSender.invoke(peerId, duelMessage);
        }
    }

    private void handleInvitePacket(String senderPeerId, DuelMessage duelMessage) {
        Invitation currentInvite = this.pendingInvitation;
        if (currentInvite != null
            && Objects.equals(currentInvite.getId(), duelMessage.getDuelId())
            && Objects.equals(currentInvite.getPeer(), senderPeerId)
            && !currentInvite.isOutgoing()) {
            this.messageSender.invoke(senderPeerId, new DuelMessage("receipt", duelMessage.getDuelId()));
            if (currentInvite.isAccepted()) {
                this.messageSender.invoke(senderPeerId, new DuelMessage("accept", duelMessage.getDuelId()));
            }
            return;
        }
        ActiveMatch currentMatch = this.activeMatch;
        if (currentMatch != null
            && Objects.equals(currentMatch.getId(), duelMessage.getDuelId())
            && Objects.equals(currentMatch.getPeerId(), senderPeerId)) {
            return;
        }
        if (currentInvite == null && currentMatch == null) {
            this.acceptFreshIncomingInvite(senderPeerId, duelMessage);
            return;
        }
        if (currentInvite == null || !currentInvite.isOutgoing() || !Objects.equals(currentInvite.getPeer(), senderPeerId)) {
            sendEndPacketDefault(this, duelMessage.getDuelId(), senderPeerId, "busy", null, false, 24, null);
            return;
        }
        if (currentInvite.getId().compareTo(duelMessage.getDuelId()) >= 0) {
            this.resolveMutualInviteTiebreak(senderPeerId, currentInvite, duelMessage);
        }
    }

    private void acceptFreshIncomingInvite(String senderPeerId, DuelMessage duelMessage) {
        IrcMinigameType gameType = IrcMinigameType.Companion.resolveDots(duelMessage.getGame());
        if (gameType == null) {
            sendEndPacketDefault(this, duelMessage.getDuelId(), senderPeerId, "unsupported", null, false, 24, null);
            return;
        }
        this.pendingInvitation = MinigameDuelPacketHelper.createIncomingInvitation(
            senderPeerId, duelMessage, gameType, this.currentTimeMs()
        );
        this.messageSender.invoke(senderPeerId, new DuelMessage("receipt", duelMessage.getDuelId()));
        this.statusNotifier.invoke(
            duelMessage.getName() + " challenged you to " + gameType.getLabelPrimary()
                + ". /n duel accept or /n duel deny (30s)."
        );
    }

    private void resolveMutualInviteTiebreak(
        String senderPeerId, Invitation outgoingInvite, DuelMessage incomingMessage
    ) {
        sendEndPacketDefault(this, outgoingInvite.getId(), senderPeerId, "mutual", null, false, 8, null);
        IrcMinigameType gameType = IrcMinigameType.Companion.resolveDots(incomingMessage.getGame());
        if (gameType == null) {
            sendEndPacketDefault(this, incomingMessage.getDuelId(), senderPeerId, "unsupported", null, false, 24, null);
            return;
        }
        Invitation acceptedInvite = MinigameDuelPacketHelper.createIncomingInvitation(
            senderPeerId, incomingMessage, gameType, this.currentTimeMs()
        );
        acceptedInvite.setAccepted(true);
        this.pendingInvitation = acceptedInvite;
        this.messageSender.invoke(senderPeerId, new DuelMessage("receipt", incomingMessage.getDuelId()));
        this.messageSender.invoke(senderPeerId, new DuelMessage("accept", incomingMessage.getDuelId()));
    }

    public final Invitation getPendingInvitation() { return this.pendingInvitation; }
    public final ActiveMatch getActiveMatch() { return this.activeMatch; }

    private void resendPendingInvitationSignal() {
        Invitation invitation = this.pendingInvitation;
        if (invitation == null) {
            return;
        }
        if (invitation.isOutgoing() && !invitation.isReceived()) {
            this.messageSender.invoke(
                invitation.getPeer(),
                new DuelMessage("invite", invitation.getId(), invitation.getGame().getLabelAlt(), this.localPlayerName)
            );
        } else if (invitation.isAccepted()) {
            this.messageSender.invoke(invitation.getPeer(), new DuelMessage("accept", invitation.getId()));
        }
    }

    public record EndedDuel(String peer, DuelMessage message) {
        public String getPeer() { return this.peer; }
        public DuelMessage getMessage() { return this.message; }
    }

    public static final class Invitation {
        public final String id;
        public final String peer;
        public final String name;
        public final IrcMinigameType game;
        public final boolean outgoing;
        public final long expires;
        public boolean received;
        public boolean accepted;
        public Long acceptedSince;

        public Invitation(
            String id, String peer, String name, IrcMinigameType game,
            boolean outgoing, long expires, boolean received, boolean accepted, Long acceptedSince
        ) {
            this.id = id;
            this.peer = peer;
            this.name = name;
            this.game = game;
            this.outgoing = outgoing;
            this.expires = expires;
            this.received = received;
            this.accepted = accepted;
            this.acceptedSince = acceptedSince;
        }

        public Invitation(
            String id, String peer, String name, IrcMinigameType game, boolean outgoing, long expires,
            boolean received, boolean accepted, Long acceptedSince, int mask, DefaultConstructorMarker defaultMarker
        ) {
            this(
                id, peer, name, game, outgoing, expires,
                (mask & 64) == 0 && received,
                (mask & 128) == 0 && accepted,
                (mask & 256) != 0 ? null : acceptedSince
            );
        }

        public Invitation(String id, String peer, String name, IrcMinigameType game, boolean outgoing, long expires) {
            this(id, peer, name, game, outgoing, expires, false, false, null);
        }

        public final String getId() { return this.id; }
        public final String getPeer() { return this.peer; }
        public final String getName() { return this.name; }
        public final IrcMinigameType getGame() { return this.game; }
        public final boolean isOutgoing() { return this.outgoing; }
        public final long getExpires() { return this.expires; }
        public final boolean isReceived() { return this.received; }
        public final void setReceived(boolean received) { this.received = received; }
        public final boolean isAccepted() { return this.accepted; }
        public final void setAccepted(boolean accepted) { this.accepted = accepted; }
        public final Long getAcceptedSince() { return this.acceptedSince; }
        public final void setAcceptedSince(Long acceptedSince) { this.acceptedSince = acceptedSince; }

        @Override
        public String toString() {
            return "Invitation(id=" + this.id + ", peer=" + this.peer + ", name=" + this.name
                + ", game=" + this.game + ", outgoing=" + this.outgoing + ", expires=" + this.expires
                + ", received=" + this.received + ", accepted=" + this.accepted
                + ", acceptedSince=" + this.acceptedSince + ")";
        }

        @Override
        public int hashCode() {
            return Objects.hash(
                this.id, this.peer, this.name, this.game, this.outgoing,
                this.expires, this.received, this.accepted, this.acceptedSince
            );
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Invitation that)) {
                return false;
            }
            return this.outgoing == that.outgoing
                && this.expires == that.expires
                && this.received == that.received
                && this.accepted == that.accepted
                && this.game == that.game
                && Objects.equals(this.id, that.id)
                && Objects.equals(this.peer, that.peer)
                && Objects.equals(this.name, that.name)
                && Objects.equals(this.acceptedSince, that.acceptedSince);
        }
    }

    public static final class ActiveMatch {
        public final String id;
        public final String peerId;
        public final String opponentName;
        public final IrcMinigameType game;
        public final int localPlayerSlot;
        public DuelMatchState board;
        public int syncedMoveCount;
        public int lastMoveCount;
        public long lastActivityAtMs;
        public Long disconnectStartedAtMs;
        public String endReasonMessage;

        public ActiveMatch(String id, String peerId, String opponentName, IrcMinigameType game, int localPlayerSlot) {
            this.id = id;
            this.peerId = peerId;
            this.opponentName = opponentName;
            this.game = game;
            this.localPlayerSlot = localPlayerSlot;
            this.board = new DuelMatchState(this.game);
            this.syncedMoveCount = -1;
            this.lastMoveCount = -1;
        }

        public final String getId() { return this.id; }
        public final String getPeerId() { return this.peerId; }
        public final String getOpponentName() { return this.opponentName; }
        public final IrcMinigameType getGame() { return this.game; }
        public final int getLocalPlayerSlot() { return this.localPlayerSlot; }
        public final DuelMatchState getBoard() { return this.board; }
        public final void setBoard(DuelMatchState board) { this.board = board; }
        public final int getSyncedMoveCount() { return this.syncedMoveCount; }
        public final void setSyncedMoveCount(int syncedMoveCount) { this.syncedMoveCount = syncedMoveCount; }
        public final int getLastMoveCount() { return this.lastMoveCount; }
        public final void setLastMoveCount(int lastMoveCount) { this.lastMoveCount = lastMoveCount; }
        public final long getLastActivityAtMs() { return this.lastActivityAtMs; }
        public final void setLastActivityAtMs(long lastActivityAtMs) { this.lastActivityAtMs = lastActivityAtMs; }
        public final Long getDisconnectStartedAtMs() { return this.disconnectStartedAtMs; }
        public final void setDisconnectStartedAtMs(Long disconnectStartedAtMs) { this.disconnectStartedAtMs = disconnectStartedAtMs; }
        public final String getEndReasonMessage() { return this.endReasonMessage; }
        public final void setEndReasonMessage(String endReasonMessage) { this.endReasonMessage = endReasonMessage; }
    }
}
