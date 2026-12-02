package zip.nebula.client.feature.misc.duel;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.feature.combat.core.DuelMessage;
import zip.nebula.client.feature.misc.duel.MinigameDuelController.ActiveMatch;
import zip.nebula.client.feature.misc.duel.MinigameDuelController.Invitation;
import zip.nebula.client.network.irc.IrcMinigameType;

public final class MinigameDuelPacketHelper {
    public static final long INVITATION_TTL_MS = 30_000L;
    public static final long ACCEPT_RESPONSE_TIMEOUT_MS = 10_000L;
    public static final long DISCONNECT_GRACE_START_MS = 15_000L;
    public static final long DISCONNECT_FORFEIT_MS = 60_000L;
    public static final long KEEPALIVE_INTERVAL_MS = 3_000L;
    public static final int MAX_ENDED_DUELS_HISTORY = 128;
    public static final Set<String> ACTIVE_MATCH_PACKET_TYPES = Set.of("start", "ping", "sync", "move");

    private MinigameDuelPacketHelper() {
    }

    public static boolean reconcileBoardHistory(ActiveMatch match, List moves, String expectedHash) {
        DuelMatchState candidateBoard;
        try {
            candidateBoard = new DuelMatchState(match.getGame(), moves);
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Invalid duel board move list during sync", ex);
            return false;
        }
        if (expectedHash != null && !Objects.equals(expectedHash, candidateBoard.getText())) {
            return false;
        }
        List currentMoves = match.getBoard().getItems();
        int sharedPrefixLen = Math.min(currentMoves.size(), moves.size());
        if (!Objects.equals(CollectionsKt.take(currentMoves, sharedPrefixLen), CollectionsKt.take(moves, sharedPrefixLen))) {
            return false;
        }
        if (moves.size() > currentMoves.size()) {
            DuelMatchState replayBoard = new DuelMatchState(match.getGame(), currentMoves);
            for (Object moveObj : CollectionsKt.drop(moves, currentMoves.size())) {
                int moveIndex = ((Number) moveObj).intValue();
                if (replayBoard.getCountPrimary() == match.getLocalPlayerSlot() || !replayBoard.isCountPrimary(moveIndex)) {
                    return false;
                }
            }
            match.setBoard(candidateBoard);
            match.setLastMoveCount(-1);
        }
        return true;
    }

    public static String resolveLocalCloseReason(ActiveMatch match) {
        if (match.getBoard().isState()) {
            return "completed";
        }
        return match.getEndReasonMessage() != null ? "closed" : "resigned";
    }

    public static String formatInvitationEndReason(String reason) {
        if (reason == null) {
            return "cancelled";
        }
        return switch (reason) {
            case "expired" -> "expired";
            case "busy" -> "opponent busy";
            case "unsupported" -> "game unsupported";
            case "declined" -> "declined";
            default -> "cancelled";
        };
    }

    public static String resolvePeerEndMessage(ActiveMatch match, String reason) {
        if (reason == null) {
            return "Opponent left the duel.";
        }
        return switch (reason) {
            case "sync_error" -> "Duel ended: boards could not be synchronized.";
            case "timeout" -> "Duel ended after a connection timeout.";
            case "resigned" -> match.getOpponentName() + " resigned. You win.";
            default -> "Opponent left the duel.";
        };
    }

    public static void sendMatchControlPacket(Function2 messageSender, ActiveMatch match, String packetType) {
        List moves = Objects.equals(packetType, "sync") ? match.getBoard().getItems() : CollectionsKt.emptyList();
        messageSender.invoke(
            match.getPeerId(),
            new DuelMessage(packetType, match.getId(), match.getBoard().getCount(), match.getBoard().getText(), moves)
        );
    }

    public static Invitation createIncomingInvitation(
        String senderPeerId, DuelMessage duelMessage, IrcMinigameType gameType, long nowMs
    ) {
        String opponentName = StringsKt.isBlank(duelMessage.getName()) ? "Opponent" : duelMessage.getName();
        return new Invitation(
            duelMessage.getDuelId(), senderPeerId, opponentName, gameType, false, nowMs + INVITATION_TTL_MS
        );
    }
}
