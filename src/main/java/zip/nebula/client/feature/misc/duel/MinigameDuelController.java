package zip.nebula.client.feature.misc.duel;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.combat.core.DuelMessage;
import zip.nebula.client.network.irc.IrcMinigameType;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class MinigameDuelController {
   public final String localPlayerId;
   public final String localPlayerName;
   public final Function0 clockMsProvider;
   public final Function2 messageSender;
   public final Function1 statusNotifier;
   public MinigameDuelController.Invitation pendingInvitation;
   public MinigameDuelController.ActiveMatch activeMatch;
   public boolean backendConnected;
   public long nextKeepaliveAtMs;
   public final LinkedHashMap endedDuels;

   private boolean reconcileBoardHistory(MinigameDuelController.ActiveMatch activeMatch2, List list, String str) {

      Object obj;
      try {
         obj = this;
         obj = KotlinResultUtils.of(new DuelMatchState(activeMatch2.getGame(), list));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      DuelMatchState duelMatchState = (DuelMatchState)(KotlinResultUtils.isFailure(obj) ? null : obj);
      if (duelMatchState == null) {
         return false;
      } else {
         DuelMatchState duelMatchState2 = duelMatchState;
         if (str != null && !Objects.equals(str, duelMatchState2.getText())) {
            return false;
         } else {
            List items = activeMatch2.getBoard().getItems();
            if (!Objects.equals(CollectionsKt.take(items, Math.min(items.size(), list.size())), CollectionsKt.take(list, Math.min(items.size(), list.size())))
               )
             {
               return false;
            } else {
               if (list.size() > items.size()) {
                  DuelMatchState duelMatchState3 = new DuelMatchState(activeMatch2.getGame(), items);
                  obj = CollectionsKt.drop(list, items.size()).iterator();

                  java.util.Iterator var7It = (java.util.Iterator)obj;
                  while (var7It.hasNext()) {
                     int idx = ((Number)var7It.next()).intValue();
                     if (duelMatchState3.getCountPrimary() == activeMatch2.getLocalPlayerSlot() || !duelMatchState3.isCountPrimary(idx)) {
                        return false;
                     }
                  }

                  activeMatch2.setBoard(duelMatchState2);
                  activeMatch2.setLastMoveCount(-1);
               }

               return true;
            }
         }
      }
   }

   private void recordPeerActivity(MinigameDuelController.ActiveMatch activeMatch2) {
      activeMatch2.setLastActivityAtMs(KotlinReflectBridge.unboxLong(this.clockMsProvider.invoke()));
      activeMatch2.setDisconnectStartedAtMs(null);
   }

   public final void cancelOrDeclineInvitation() {
      if (this.pendingInvitation == null) {
         this.statusNotifier.invoke("No pending duel request.");
      } else {
         MinigameDuelController.Invitation pendingInvitation2 = this.pendingInvitation;
         sendEndPacketDefault(this, pendingInvitation2.getId(), pendingInvitation2.getPeer(), pendingInvitation2.isOutgoing() ? "cancelled" : "declined", null, false, 24, null);
         this.pendingInvitation = null;
         this.statusNotifier.invoke("Duel request " + (pendingInvitation2.isOutgoing() ? "cancelled" : "declined") + ".");
      }
   }

   private void startMatchFromInvitation(MinigameDuelController.Invitation invitation, int idx) {
      MinigameDuelController.ActiveMatch activeMatch2 = new MinigameDuelController.ActiveMatch(invitation.getId(), invitation.getPeer(), invitation.getName(), invitation.getGame(), idx);
      activeMatch2.setLastActivityAtMs(KotlinReflectBridge.unboxLong(this.clockMsProvider.invoke()));
      activeMatch2.setDisconnectStartedAtMs((Long)this.clockMsProvider.invoke());
      this.activeMatch = activeMatch2;
      this.pendingInvitation = null;
      this.nextKeepaliveAtMs = 0L;
   }

   public final void setBackendConnected(boolean flag) {
      if (this.backendConnected != flag) {
         this.backendConnected = flag;
         this.nextKeepaliveAtMs = 0L;
         if (this.activeMatch != null) {
            MinigameDuelController.ActiveMatch activeMatch2 = this.activeMatch;
            activeMatch2.setDisconnectStartedAtMs(flag ? (Long)this.clockMsProvider.invoke() : null);
            activeMatch2.setSyncedMoveCount(-1);
         }

         if (flag) {
            Iterable iterable = CollectionsKt.toList(this.endedDuels.values());

            for (Object item : iterable) {
               MinigameDuelController.EndedDuel endedDuel = (MinigameDuelController.EndedDuel)item;
               this.messageSender.invoke(endedDuel.getPeer(), endedDuel.getMessage());
            }
         }
      }
   }

   public final void closeOrResignDuel() {
      MinigameDuelController.ActiveMatch activeMatch2 = this.activeMatch;
      if (activeMatch2 == null) {
         if (this.pendingInvitation != null) {
            this.cancelOrDeclineInvitation();
         }
      } else {
         sendEndPacketDefault(
            this,
            activeMatch2.getId(),
            activeMatch2.getPeerId(),
            activeMatch2.getBoard().isState() ? "completed" : (activeMatch2.getEndReasonMessage() != null ? "closed" : "resigned"),
            activeMatch2.getBoard().getItems(),
            false,
            16,
            null
         );
         this.activeMatch = null;
      }
   }

   public static void sendEndPacketDefault(MinigameDuelController minigameDuelController, String str, String str2, String str3, List list, boolean flag, int idx, Object obj) {
      if ((idx & 8) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((idx & 16) != 0) {
         flag = true;
      }

      minigameDuelController.sendEndPacket(str, str2, str3, list, flag);
   }

   public final void submitLocalMove(int idx) {
      if (this.activeMatch != null) {
         MinigameDuelController.ActiveMatch activeMatch2 = this.activeMatch;
         if (this.canSubmitLocalMove()) {
            String text = activeMatch2.getBoard().getText();
            int count = activeMatch2.getBoard().getCount();
            if (activeMatch2.getBoard().isCountPrimary(idx)) {
               activeMatch2.setLastMoveCount(activeMatch2.getBoard().getCount());
               this.messageSender
                  .invoke(activeMatch2.getPeerId(), new DuelMessage("move", activeMatch2.getId(), count, text, idx));
            }
         }
      }
   }

   private void abortDueToSyncError(MinigameDuelController.ActiveMatch activeMatch2) {
      activeMatch2.setEndReasonMessage("Duel ended: boards could not be synchronized.");
      sendEndPacketDefault(this, activeMatch2.getId(), activeMatch2.getPeerId(), "sync_error", activeMatch2.getBoard().getItems(), false, 16, null);
   }

   public final void sendChallenge(String str, String str2, IrcMinigameType ircMinigameType) {
      if (!this.backendConnected) {
         this.statusNotifier.invoke("Connect to the backend before sending a duel request.");
      } else if (Objects.equals(str, this.localPlayerId)) {
         this.statusNotifier.invoke("You cannot duel yourself.");
      } else if (this.activeMatch == null && this.pendingInvitation == null) {
         this.pendingInvitation = new MinigameDuelController.Invitation(java.util.UUID.randomUUID().toString(), str, str2, ircMinigameType, true, KotlinReflectBridge.unboxLong(this.clockMsProvider.invoke()) + (long)30000);
         this.resendPendingInvitationSignal();
         this.statusNotifier.invoke("Challenged " + str2 + " to " + ircMinigameType.getLabelPrimary() + ". Waiting for a response...");
      } else {
         this.statusNotifier.invoke("Finish or cancel your current duel request first.");
      }
   }

   private void sendMatchControlPacket(MinigameDuelController.ActiveMatch activeMatch2, String str) {
      this.messageSender
         .invoke(
            activeMatch2.getPeerId(),
            new DuelMessage(str, activeMatch2.getId(), activeMatch2.getBoard().getCount(), activeMatch2.getBoard().getText(), Objects.equals(str, "sync") ? activeMatch2.getBoard().getItems() : CollectionsKt.emptyList())
         );
   }

   public final boolean isBackendConnected() {
      return this.backendConnected;
   }

   private String formatEndReason(String str) {
      switch (str.hashCode()) {
         case -1309235419:
            if (str.equals("expired")) {
               return "expired";
            }
            break;
         case 3035641:
            if (str.equals("busy")) {
               return "opponent busy";
            }
            break;
         case 48636469:
            if (str.equals("unsupported")) {
               return "game unsupported";
            }
            break;
         case 568196142:
            if (str.equals("declined")) {
               return "declined";
            }
      }

      return "cancelled";
   }

   public final void acceptPendingInvitation() {
      if (this.pendingInvitation == null) {
         this.statusNotifier.invoke("No pending duel request.");
      } else {
         MinigameDuelController.Invitation pendingInvitation2 = this.pendingInvitation;
         if (pendingInvitation2.isOutgoing()) {
            this.statusNotifier.invoke("Waiting for " + pendingInvitation2.getName() + " to accept.");
         } else if (this.backendConnected && KotlinReflectBridge.unboxLong(this.clockMsProvider.invoke()) < pendingInvitation2.getExpires()) {
            pendingInvitation2.setAccepted(true);
            pendingInvitation2.setAcceptedSince((Long)this.clockMsProvider.invoke());
            this.messageSender.invoke(pendingInvitation2.getPeer(), new DuelMessage("accept", pendingInvitation2.getId()));
            this.statusNotifier.invoke("Accepting " + pendingInvitation2.getName() + "'s " + pendingInvitation2.getGame().getLabelPrimary() + " challenge...");
         } else {
            this.statusNotifier.invoke("This request is unavailable or expired.");
         }
      }
   }

   public final void handleIncomingPacket(String str, DuelMessage duelMessage) {
      if (this.backendConnected && !Objects.equals(str, this.localPlayerId)) {
         MinigameDuelController.EndedDuel endedDuel = (MinigameDuelController.EndedDuel)this.endedDuels.get(duelMessage.getDuelId());
         if (endedDuel != null) {
            if (Objects.equals(str, endedDuel.getPeer()) && !Objects.equals(duelMessage.getType(), "end")) {
               this.messageSender.invoke(str, endedDuel.getMessage());
            }
         } else if (Objects.equals(duelMessage.getType(), "invite")) {
            this.handleInvitePacket(str, duelMessage);
         } else {
            MinigameDuelController.Invitation pendingInvitation2 = this.pendingInvitation;
            if (pendingInvitation2 != null && Objects.equals(pendingInvitation2.getId(), duelMessage.getDuelId()) && Objects.equals(pendingInvitation2.getPeer(), str)) {
               if (KotlinReflectBridge.unboxLong(this.clockMsProvider.invoke()) >= pendingInvitation2.getExpires()) {
                  this.tick();
               } else {
                  String type = duelMessage.getType();
                  switch (type.hashCode()) {
                     case -1423461112:
                        if (type.equals("accept") && pendingInvitation2.isOutgoing()) {
                           this.startMatchFromInvitation(pendingInvitation2, 1);
                           this.messageSender
                              .invoke(
                                 str,
                                 new DuelMessage("start", pendingInvitation2.getId(), pendingInvitation2.getGame().getLabelAlt())
                              );
                        }
                        break;
                     case 100571:
                        if (type.equals("end")) {
                           sendEndPacketDefault(this, pendingInvitation2.getId(), str, "closed", null, false, 8, null);
                           this.pendingInvitation = null;
                           this.statusNotifier.invoke("Duel request ended: " + this.formatEndReason(duelMessage.getReason()) + ".");
                        }
                        break;
                     case 109757538:
                        if (type.equals("start")
                           && !pendingInvitation2.isOutgoing()
                           && pendingInvitation2.isAccepted()
                           && Objects.equals(duelMessage.getGame(), pendingInvitation2.getGame().getLabelAlt())) {
                           this.startMatchFromInvitation(pendingInvitation2, 2);
                           this.sendMatchControlPacket(this.activeMatch, "sync");
                        }
                        break;
                     case 1082290744:
                        if (type.equals("receipt")) {
                           pendingInvitation2.setReceived(true);
                        }
                  }
               }
            } else if (this.activeMatch == null) {
               String[] strs = new String[]{"start", "ping", "sync", "move"};
               if (SetsKt.setOf(strs).contains(duelMessage.getType())) {
                  this.messageSender.invoke(str, new DuelMessage("end", duelMessage.getDuelId(), 0, null, null, 0, null, 0, null, "resigned", 508, null));
               }
            } else {
               MinigameDuelController.ActiveMatch activeMatch2 = this.activeMatch;
               if (Objects.equals(activeMatch2.getId(), duelMessage.getDuelId()) && Objects.equals(activeMatch2.getPeerId(), str)) {
                  if (activeMatch2.getEndReasonMessage() == null) {
                     String type2 = duelMessage.getType();
                     switch (type2.hashCode()) {
                        case -1423461112:
                           if (type2.equals("accept") && activeMatch2.getLocalPlayerSlot() == 1) {
                              this.messageSender
                                 .invoke(
                                    str,
                                    new DuelMessage("start", activeMatch2.getId(), activeMatch2.getGame().getLabelAlt())
                                 );
                           }

                           return;
                        case 96393:
                           if (!type2.equals("ack")) {
                              return;
                           }
                           break;
                        case 100571:
                           if (!type2.equals("end")) {
                              return;
                           }

                           if (Objects.equals(duelMessage.getReason(), "completed")) {
                              if (!this.reconcileBoardHistory(activeMatch2, duelMessage.getMoves(), null) || !activeMatch2.getBoard().isState()) {
                                 this.abortDueToSyncError(activeMatch2);
                                 return;
                              }

                              activeMatch2.setSyncedMoveCount(activeMatch2.getBoard().getCount());
                           } else if (!activeMatch2.getBoard().isState()) {
                              String text;
                              label178: {
                                 String reason = duelMessage.getReason();
                                 switch (reason.hashCode()) {
                                    case -1862160540:
                                       if (reason.equals("sync_error")) {
                                          text = "Duel ended: boards could not be synchronized.";
                                          break label178;
                                       }
                                       break;
                                    case -1313911455:
                                       if (reason.equals("timeout")) {
                                          text = "Duel ended after a connection timeout.";
                                          break label178;
                                       }
                                       break;
                                    case -347026673:
                                       if (reason.equals("resigned")) {
                                          text = activeMatch2.getOpponentName() + " resigned. You win.";
                                          break label178;
                                       }
                                 }

                                 text = "Opponent left the duel.";
                              }

                              activeMatch2.setEndReasonMessage(text);
                           }

                           sendEndPacketDefault(this, activeMatch2.getId(), str, "closed", null, false, 8, null);
                           return;
                        case 3357649:
                           if (type2.equals("move")) {
                              if (duelMessage.getPly() == activeMatch2.getBoard().getCount()
                                 && Objects.equals(duelMessage.getHash(), activeMatch2.getBoard().getText())
                                 && activeMatch2.getBoard().getCountPrimary() != activeMatch2.getLocalPlayerSlot()) {
                                 if (!activeMatch2.getBoard().isCountPrimary(duelMessage.getMove())) {
                                    this.abortDueToSyncError(activeMatch2);
                                    return;
                                 }

                                 activeMatch2.setLastMoveCount(activeMatch2.getBoard().getCount());
                              } else if (duelMessage.getPly() >= activeMatch2.getBoard().getCount()) {
                                 this.sendMatchControlPacket(activeMatch2, "sync");
                                 return;
                              }

                              this.recordPeerActivity(activeMatch2);
                              if (duelMessage.getPly() + 1 == activeMatch2.getBoard().getCount()) {
                                 activeMatch2.setSyncedMoveCount(activeMatch2.getBoard().getCount());
                              }

                              this.sendMatchControlPacket(activeMatch2, "ack");
                           }

                           return;
                        case 3441010:
                           if (!type2.equals("ping")) {
                              return;
                           }
                           break;
                        case 3446776:
                           if (!type2.equals("pong")) {
                              return;
                           }
                           break;
                        case 3545755:
                           if (type2.equals("sync")) {
                              if (!this.reconcileBoardHistory(activeMatch2, duelMessage.getMoves(), duelMessage.getHash())) {
                                 this.abortDueToSyncError(activeMatch2);
                                 return;
                              }

                              this.recordPeerActivity(activeMatch2);
                              if (duelMessage.getMoves().size() == activeMatch2.getBoard().getCount()) {
                                 activeMatch2.setSyncedMoveCount(activeMatch2.getBoard().getCount());
                              }

                              if (duelMessage.getMoves().size() < activeMatch2.getBoard().getCount()) {
                                 this.sendMatchControlPacket(activeMatch2, "sync");
                              } else {
                                 this.sendMatchControlPacket(activeMatch2, "ack");
                              }

                              return;
                           }

                           return;
                        case 109757538:
                           if (type2.equals("start")) {
                              this.sendMatchControlPacket(activeMatch2, "sync");
                           }

                           return;
                        default:
                           return;
                     }

                     this.recordPeerActivity(activeMatch2);
                     if (duelMessage.getPly() == activeMatch2.getBoard().getCount() && Objects.equals(duelMessage.getHash(), activeMatch2.getBoard().getText())
                        )
                      {
                        activeMatch2.setSyncedMoveCount(activeMatch2.getBoard().getCount());
                     } else if (duelMessage.getPly() >= activeMatch2.getSyncedMoveCount()) {
                        activeMatch2.setSyncedMoveCount(-1);
                        this.sendMatchControlPacket(activeMatch2, "sync");
                     }

                     if (Objects.equals(duelMessage.getType(), "ping")) {
                        this.sendMatchControlPacket(activeMatch2, "pong");
                     }
                  }
               }
            }
         }
      }
   }

   public final void tick() {
      long val = KotlinReflectBridge.unboxLong(this.clockMsProvider.invoke());
      if (this.pendingInvitation != null) {
         MinigameDuelController.Invitation pendingInvitation2 = this.pendingInvitation;
         if (val >= pendingInvitation2.getExpires()) {
            sendEndPacketDefault(this, pendingInvitation2.getId(), pendingInvitation2.getPeer(), "expired", null, false, 24, null);
            this.pendingInvitation = null;
            this.statusNotifier.invoke("Duel request expired.");
         } else if (pendingInvitation2.isAccepted()) {
            Long acceptedSince = pendingInvitation2.getAcceptedSince();
            boolean flag;
            if (acceptedSince != null) {
               long val2 = acceptedSince.longValue();
               flag = val - val2 >= 10000L;
            } else {
               flag = false;
            }

            if (flag) {
               sendEndPacketDefault(this, pendingInvitation2.getId(), pendingInvitation2.getPeer(), "unresponsive", null, false, 8, null);
               this.pendingInvitation = null;
               this.statusNotifier.invoke(pendingInvitation2.getName() + " did not respond to your accept. Duel request cancelled.");
            }
         }
      }

      if (this.activeMatch != null) {
         MinigameDuelController.ActiveMatch activeMatch2 = this.activeMatch;
         if (this.backendConnected && activeMatch2.getEndReasonMessage() == null && !activeMatch2.getBoard().isState()) {
            if (activeMatch2.getDisconnectStartedAtMs() == null && val - activeMatch2.getLastActivityAtMs() >= 15000L) {
               activeMatch2.setDisconnectStartedAtMs(val);
            }

            Long disconnectStartedAtMs = activeMatch2.getDisconnectStartedAtMs();
            boolean matched;
            if (disconnectStartedAtMs != null) {
               long val3 = disconnectStartedAtMs.longValue();
               matched = val - val3 >= 60000L;
            } else {
               matched = false;
            }

            if (matched) {
               activeMatch2.setEndReasonMessage("Opponent disconnected. You win.");
               sendEndPacketDefault(this, activeMatch2.getId(), activeMatch2.getPeerId(), "timeout", activeMatch2.getBoard().getItems(), false, 16, null);
            }
         }
      }

      if (this.backendConnected && val >= this.nextKeepaliveAtMs) {
         this.nextKeepaliveAtMs = val + (long)3000;
         this.resendPendingInvitationSignal();
         if (this.activeMatch != null) {
            MinigameDuelController.ActiveMatch activeMatch3 = this.activeMatch;
            MinigameDuelController.ActiveMatch activeMatch4 = activeMatch3.getEndReasonMessage() == null ? activeMatch3 : null;
            if (activeMatch4 != null) {
               MinigameDuelController.ActiveMatch activeMatch5 = activeMatch4;
               this.sendMatchControlPacket(activeMatch5, "ping");
            }
         }
      }
   }

   public MinigameDuelController(String localPlayerId2, String localPlayerName2, Function0 clockMsProvider2, Function2 messageSender2, Function1 statusNotifier2) {
      this.localPlayerId = localPlayerId2;
      this.localPlayerName = localPlayerName2;
      this.clockMsProvider = clockMsProvider2;
      this.messageSender = messageSender2;
      this.statusNotifier = statusNotifier2;
      this.endedDuels = new LinkedHashMap();
   }

   public final boolean canSubmitLocalMove() {
      boolean flag;
      if (this.activeMatch != null) {
         MinigameDuelController.ActiveMatch activeMatch2 = this.activeMatch;
         flag = this.backendConnected
            && activeMatch2.getEndReasonMessage() == null
            && !activeMatch2.getBoard().isState()
            && activeMatch2.getDisconnectStartedAtMs() == null
            && activeMatch2.getSyncedMoveCount() == activeMatch2.getBoard().getCount()
            && activeMatch2.getBoard().getCountPrimary() == activeMatch2.getLocalPlayerSlot();
      } else {
         flag = false;
      }

      return flag;
   }

   private void sendEndPacket(String str, String str2, String str3, List list, boolean flag) {
      DuelMessage duelMessage = new DuelMessage("end", str, list, str3);
      this.endedDuels.put(str, new MinigameDuelController.EndedDuel(str2, duelMessage));

      while (this.endedDuels.size() > 128) {
         this.endedDuels.remove(CollectionsKt.first(this.endedDuels.keySet()));
      }

      if (flag && this.backendConnected) {
         this.messageSender.invoke(str2, duelMessage);
      }
   }

   private void handleInvitePacket(String str, DuelMessage duelMessage) {
      MinigameDuelController.Invitation pendingInvitation2 = this.pendingInvitation;
      if (Objects.equals(pendingInvitation2 != null ? pendingInvitation2.getId() : null, duelMessage.getDuelId())
         && Objects.equals(pendingInvitation2.getPeer(), str)
         && !pendingInvitation2.isOutgoing()) {
         this.messageSender.invoke(str, new DuelMessage("receipt", duelMessage.getDuelId()));
         if (pendingInvitation2.isAccepted()) {
            this.messageSender.invoke(str, new DuelMessage("accept", duelMessage.getDuelId()));
         }
      } else if (!Objects.equals(this.activeMatch != null ? this.activeMatch.getId() : null, duelMessage.getDuelId())
         || !Objects.equals(this.activeMatch != null ? this.activeMatch.getPeerId() : null, str)) {
         if (pendingInvitation2 == null && this.activeMatch == null) {
            IrcMinigameType ircMinigameType = IrcMinigameType.Companion.resolveDots(duelMessage.getGame());
            if (ircMinigameType == null) {
               sendEndPacketDefault(this, duelMessage.getDuelId(), str, "unsupported", null, false, 24, null);
            } else {
               IrcMinigameType ircMinigameType2 = ircMinigameType;
               MinigameDuelController minigameDuelController = this;
               String duelId = duelMessage.getDuelId();
               String text = str;
               CharSequence name = duelMessage.getName();
               Object obj;
               if (StringsKt.isBlank(name)) {
                  String text2 = duelId;
                  String text3 = "Opponent";
                  minigameDuelController = this;
                  duelId = text2;
                  text = str;
                  obj = text3;
               } else {
                  obj = name;
               }

               obj = (String)obj;
               long val = KotlinReflectBridge.unboxLong(this.clockMsProvider.invoke()) + (long)30000;
               Object item = null;
               short mask = 448;
               Object item2 = null;
               boolean flag = false;
               boolean matched = false;
               long val2 = val;
               boolean matched2 = false;
               String text4 = (String)obj;
               String text5 = text;
               String text6 = duelId;
               minigameDuelController.pendingInvitation = new MinigameDuelController.Invitation(
                  text6, text5, text4, ircMinigameType2, matched2, val2, matched, flag, (Long)item2, mask, (DefaultConstructorMarker)item
               );
               this.messageSender.invoke(str, new DuelMessage("receipt", duelMessage.getDuelId()));
               this.statusNotifier.invoke(duelMessage.getName() + " challenged you to " + ircMinigameType2.getLabelPrimary() + ". /n duel accept or /n duel deny (30s).");
            }
         } else if ((!(pendingInvitation2 != null) || (!pendingInvitation2.isOutgoing())) || !Objects.equals(pendingInvitation2.getPeer(), str)) {
            sendEndPacketDefault(this, duelMessage.getDuelId(), str, "busy", null, false, 24, null);
         } else if (pendingInvitation2.getId().compareTo(duelMessage.getDuelId()) >= 0) {
            sendEndPacketDefault(this, pendingInvitation2.getId(), str, "mutual", null, false, 8, null);
            IrcMinigameType ircMinigameType3 = IrcMinigameType.Companion.resolveDots(duelMessage.getGame());
            if (ircMinigameType3 == null) {
               sendEndPacketDefault(this, duelMessage.getDuelId(), str, "unsupported", null, false, 24, null);
            } else {
               IrcMinigameType ircMinigameType4 = ircMinigameType3;
               String duelId2 = duelMessage.getDuelId();
               String text7 = str;
               CharSequence name2 = duelMessage.getName();
               Object item3;
               if (StringsKt.isBlank(name2)) {
                  String text8 = duelId2;
                  String text9 = "Opponent";
                  duelId2 = text8;
                  text7 = str;
                  item3 = text9;
               } else {
                  item3 = name2;
               }

               item3 = (String)item3;
               long val3 = KotlinReflectBridge.unboxLong(this.clockMsProvider.invoke()) + (long)30000;
               Object item4 = null;
               short mask2 = 448;
               Object item5 = null;
               boolean matched3 = false;
               boolean matched4 = false;
               long val4 = val3;
               boolean matched5 = false;
               String text10 = (String)item3;
               String text11 = text7;
               String text12 = duelId2;
               MinigameDuelController.Invitation invitation = new MinigameDuelController.Invitation(
                  text12, text11, text10, ircMinigameType4, matched5, val4, matched4, matched3, (Long)item5, mask2, (DefaultConstructorMarker)item4
               );
               invitation.setAccepted(true);
               this.pendingInvitation = invitation;
               this.messageSender.invoke(str, new DuelMessage("receipt", duelMessage.getDuelId()));
               this.messageSender.invoke(str, new DuelMessage("accept", duelMessage.getDuelId()));
            }
         }
      }
   }

   public final MinigameDuelController.Invitation getPendingInvitation() {
      return this.pendingInvitation;
   }

   public final MinigameDuelController.ActiveMatch getActiveMatch() {
      return this.activeMatch;
   }

   private void resendPendingInvitationSignal() {
      if (this.pendingInvitation != null) {
         MinigameDuelController.Invitation pendingInvitation2 = this.pendingInvitation;
         if (pendingInvitation2.isOutgoing() && !pendingInvitation2.isReceived()) {
            this.messageSender
               .invoke(
                  pendingInvitation2.getPeer(),
                  new DuelMessage("invite", pendingInvitation2.getId(), pendingInvitation2.getGame().getLabelAlt(), this.localPlayerName)
               );
         } else if (pendingInvitation2.isAccepted()) {
            this.messageSender.invoke(pendingInvitation2.getPeer(), new DuelMessage("accept", pendingInvitation2.getId()));
         }
      }
   }

   public static final class EndedDuel {
      public final String peer;
      public final DuelMessage message;

      public EndedDuel(String peer2, DuelMessage message2) {
         this.peer = peer2;
         this.message = message2;
      }

      public final String getPeer() {
         return this.peer;
      }

      public final DuelMessage getMessage() {
         return this.message;
      }

      @Override
      public String toString() {
         return "Ended(peer=" + this.peer + ", message=" + this.message + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.peer.hashCode();
         return idx * 31 + this.message.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MinigameDuelController.EndedDuel)) {
            return false;
         } else {
            MinigameDuelController.EndedDuel endedDuel = (MinigameDuelController.EndedDuel)other;
            return (Objects.equals(this.peer, endedDuel.peer)) && (Objects.equals(this.message, endedDuel.message));
         }
      }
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

      public Invitation(String id2, String peer2, String name2, IrcMinigameType game2, boolean outgoing2, long expires2, boolean received2, boolean accepted2, Long acceptedSince2) {
         this.id = id2;
         this.peer = peer2;
         this.name = name2;
         this.game = game2;
         this.outgoing = outgoing2;
         this.expires = expires2;
         this.received = received2;
         this.accepted = accepted2;
         this.acceptedSince = acceptedSince2;
      }

      public Invitation(
         String str,
         String str2,
         String str3,
         IrcMinigameType ircMinigameType,
         boolean flag,
         long longVal,
         boolean flag2,
         boolean flag3,
         Long longVal2,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 64) != 0) {
            flag2 = false;
         }

         if ((idx & 128) != 0) {
            flag3 = false;
         }

         if ((idx & 256) != 0) {
            longVal2 = null;
         }

         this(str, str2, str3, ircMinigameType, flag, longVal, flag2, flag3, longVal2);
      }

      public final String getId() {
         return this.id;
      }

      public final String getPeer() {
         return this.peer;
      }

      public final String getName() {
         return this.name;
      }

      public final IrcMinigameType getGame() {
         return this.game;
      }

      public final boolean isOutgoing() {
         return this.outgoing;
      }

      public final long getExpires() {
         return this.expires;
      }

      public final boolean isReceived() {
         return this.received;
      }

      public final void setReceived(boolean received2) {
         this.received = received2;
      }

      public final boolean isAccepted() {
         return this.accepted;
      }

      public final void setAccepted(boolean accepted2) {
         this.accepted = accepted2;
      }

      public final Long getAcceptedSince() {
         return this.acceptedSince;
      }

      public final void setAcceptedSince(Long acceptedSince2) {
         this.acceptedSince = acceptedSince2;
      }

      @Override
      public String toString() {
         Long acceptedSince2 = this.acceptedSince;
         boolean accepted2 = this.accepted;
         boolean received2 = this.received;
         long expires2 = this.expires;
         boolean outgoing2 = this.outgoing;
         IrcMinigameType game2 = this.game;
         String name2 = this.name;
         String peer2 = this.peer;
         String id2 = this.id;
         return "Invitation(id="
            + id2
            + ", peer="
            + peer2
            + ", name="
            + name2
            + ", game="
            + game2
            + ", outgoing="
            + outgoing2
            + ", expires="
            + expires2
            + ", received="
            + received2
            + ", accepted="
            + accepted2
            + ", acceptedSince="
            + acceptedSince2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.id.hashCode();
         idx = idx * 31 + this.peer.hashCode();
         idx = idx * 31 + this.name.hashCode();
         idx = idx * 31 + this.game.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.outgoing);
         idx = idx * 31 + Long.hashCode(this.expires);
         idx = idx * 31 + Boolean.hashCode(this.received);
         idx = idx * 31 + Boolean.hashCode(this.accepted);
         return idx * 31 + (this.acceptedSince == null ? 0 : this.acceptedSince.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MinigameDuelController.Invitation)) {
            return false;
         } else {
            MinigameDuelController.Invitation invitation = (MinigameDuelController.Invitation)other;
            if (!Objects.equals(this.id, invitation.id)) {
               return false;
            } else if (!Objects.equals(this.peer, invitation.peer)) {
               return false;
            } else if (!Objects.equals(this.name, invitation.name)) {
               return false;
            } else if (this.game != invitation.game) {
               return false;
            } else if (this.outgoing != invitation.outgoing) {
               return false;
            } else if (this.expires != invitation.expires) {
               return false;
            } else if (this.received != invitation.received) {
               return false;
            } else {
               return !(this.accepted != invitation.accepted) && (Objects.equals(this.acceptedSince, invitation.acceptedSince));
            }
         }
      }
   
      public Invitation(String str, String str2, String str3, IrcMinigameType ircMinigameType, boolean flag, long longVal) {
         this(str, str2, str3, ircMinigameType, flag, longVal, false, false, (Long) null, 448, (kotlin.jvm.internal.DefaultConstructorMarker) null);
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

      public ActiveMatch(String id2, String peerId2, String opponentName2, IrcMinigameType game2, int localPlayerSlot2) {
         this.id = id2;
         this.peerId = peerId2;
         this.opponentName = opponentName2;
         this.game = game2;
         this.localPlayerSlot = localPlayerSlot2;
         this.board = new DuelMatchState(this.game);
         this.syncedMoveCount = -1;
         this.lastMoveCount = -1;
      }

      public final String getId() {
         return this.id;
      }

      public final String getPeerId() {
         return this.peerId;
      }

      public final String getOpponentName() {
         return this.opponentName;
      }

      public final IrcMinigameType getGame() {
         return this.game;
      }

      public final int getLocalPlayerSlot() {
         return this.localPlayerSlot;
      }

      public final DuelMatchState getBoard() {
         return this.board;
      }

      public final void setBoard(DuelMatchState board2) {
         this.board = board2;
      }

      public final int getSyncedMoveCount() {
         return this.syncedMoveCount;
      }

      public final void setSyncedMoveCount(int syncedMoveCount2) {
         this.syncedMoveCount = syncedMoveCount2;
      }

      public final int getLastMoveCount() {
         return this.lastMoveCount;
      }

      public final void setLastMoveCount(int lastMoveCount2) {
         this.lastMoveCount = lastMoveCount2;
      }

      public final long getLastActivityAtMs() {
         return this.lastActivityAtMs;
      }

      public final void setLastActivityAtMs(long lastActivityAtMs2) {
         this.lastActivityAtMs = lastActivityAtMs2;
      }

      public final Long getDisconnectStartedAtMs() {
         return this.disconnectStartedAtMs;
      }

      public final void setDisconnectStartedAtMs(Long disconnectStartedAtMs2) {
         this.disconnectStartedAtMs = disconnectStartedAtMs2;
      }

      public final String getEndReasonMessage() {
         return this.endReasonMessage;
      }

      public final void setEndReasonMessage(String endReasonMessage2) {
         this.endReasonMessage = endReasonMessage2;
      }
   }
}
