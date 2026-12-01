package zip.nebula.client.feature.misc.duel;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.InputInterceptor;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.feature.combat.core.DuelMessage;
import zip.nebula.client.network.http.MojangProfileLookup;
import zip.nebula.client.network.irc.IrcMinigameType;
import zip.nebula.client.network.packet.IrcAndChatPackets.DirectSendMessagePacket;
import zip.nebula.client.network.ws.BackendConnectionManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class DuelSessionManager {
   public static final DuelSessionManager INSTANCE = new DuelSessionManager();
   public static final ConcurrentLinkedQueue eventQueue = new ConcurrentLinkedQueue();
   public static final ConcurrentLinkedQueue primaryEventQueue = new ConcurrentLinkedQueue();
   public static final long TIMESTAMP = System.nanoTime();
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) DuelSessionManager::createCancelled));
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
   public static boolean enabled;
   public static int count;

   private long resolveTimestamp() {
      return (System.nanoTime() - TIMESTAMP) / (long)1000000;
   }

   public static final void processDuelSessionManager(DuelSessionManager duelSessionManager, String str) {
      duelSessionManager.processDuels(str);
   }

   private MinigameDuelController getCancelled() {
      Lazy lazy = lazyValue;
      return (MinigameDuelController)lazy.getValue();
   }

   public final void startTICTACTOEEnum(IrcMinigameType ircMinigameType, String str) {
      if (MinecraftAccessor.getInstance().player == null) {
         this.processDuels("Join server before starting a duel.");
      } else {
         this.getCancelled().setBackendConnected(BackendConnectionManager.INSTANCE.isBackendConnected());
         if (!this.getCancelled().isBackendConnected()) {
            this.processDuels("Connect to the backend before sending a duel request.");
         } else if (!enabled && this.getCancelled().getPendingInvitation() == null && this.getCancelled().getActiveMatch() == null) {
            enabled = true;
            count++;
            int idx = count;
            this.processDuels("Looking up " + str + "...");
            CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new DuelSessionManager.InvalidMinecraftTask(str, idx, ircMinigameType, null));
         } else {
            this.processDuels("Finish or cancel your current duel request first.");
         }
      }
   }

   public final void processTarget() {
      this.getCancelled().closeOrResignDuel();
      this.stopTarget();
   }

   public final void processTargetPrimary() {
      this.getCancelled().acceptPendingInvitation();
      this.stopTarget();
   }

   @Subscribe
   public final void onPre(MinecraftTickEvent.Pre pre) {
      while (true) {
         MinigameDuelController cancelled = this.getCancelled();
         Boolean boolVal = (Boolean)primaryEventQueue.poll();
         if (boolVal == null) {
            this.getCancelled().setBackendConnected(BackendConnectionManager.INSTANCE.isBackendConnected());

            for (int i = 0; i < 128; i++) {
               DirectSendMessagePacket directSendMessagePacket = (DirectSendMessagePacket)eventQueue.poll();
               if (directSendMessagePacket == null) {
                  break;
               }

               DirectSendMessagePacket directSendMessagePacket2 = directSendMessagePacket;
               if (Objects.equals(directSendMessagePacket2.getTo(), MinecraftAccessor.getInstance().getUser().getProfileId())) {
                  DuelMessage duelMessage = DuelSessionManager.DuelMessageCodec.INSTANCE.decode(directSendMessagePacket2.getMessage());
                  if (duelMessage != null) {
                     DuelMessage duelMessage2 = duelMessage;
                     this.getCancelled().handleIncomingPacket(directSendMessagePacket2.getFrom().toString(), duelMessage2);
                  }
               }
            }

            this.getCancelled().tick();
            this.stopTarget();
            InputInterceptor.INSTANCE.flushQueuedChatOpen();
            return;
         }

         cancelled.setBackendConnected(boolVal);
      }
   }

   public static final void setEnabled(boolean flag) {
      enabled = flag;
   }

   public final DuelSessionManager.View getState() {
      androidx.compose.runtime.State state = uiState;
      return (DuelSessionManager.View)state.getValue();
   }

   public final void processTargetSecondary() {
      if (enabled) {
         enabled = false;
         int idx = count++;
         this.processDuels("Duel request cancelled.");
      } else {
         this.getCancelled().cancelOrDeclineInvitation();
         this.stopTarget();
      }
   }

   public static final void processDuelSessionManager(DuelSessionManager duelSessionManager, String str, DuelMessage duelMessage) {
      duelSessionManager.processText(str, duelMessage);
   }

   public static final long resolveTimestamp(DuelSessionManager duelSessionManager) {
      return duelSessionManager.resolveTimestamp();
   }

   public static final MinigameDuelController createCancelled() {
      return new MinigameDuelController(
         MinecraftAccessor.getInstance().getUser().getProfileId().toString(),
         MinecraftAccessor.getInstance().getUser().getName(),
         ((kotlin.jvm.functions.Function0) () -> DuelSessionManager.resolveTimestamp((DuelSessionManager)(INSTANCE))),
         ((kotlin.jvm.functions.Function2) (_a0, _a1) -> { DuelSessionManager.processDuelSessionManager((DuelSessionManager)(INSTANCE), ((java.lang.String) _a0), ((zip.nebula.client.feature.combat.core.DuelMessage) _a1)); return kotlin.Unit.INSTANCE; }),
         ((kotlin.jvm.functions.Function1) (_a0) -> { DuelSessionManager.processDuelSessionManager((DuelSessionManager)(INSTANCE), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; })
      );
   }

   private void updateState(DuelSessionManager.View view) {
      MutableState state = uiState;
      state.setValue(view);
   }

   public final void applyCount(int idx) {
      this.getCancelled().submitLocalMove(idx);
      this.stopTarget();
   }

   public static final MinigameDuelController resolveCancelled(DuelSessionManager duelSessionManager) {
      return duelSessionManager.getCancelled();
   }

   public final void registerEnabled(boolean flag) {
      primaryEventQueue.add(flag);
   }

   public static final int getCount() {
      return count;
   }

   private void processText(String str, DuelMessage duelMessage) {
      try {
         BackendConnectionManager.INSTANCE
            .dispatchIncomingPacket(
               new DirectSendMessagePacket(
                  MinecraftAccessor.getInstance().getUser().getProfileId(),
                  java.util.UUID.fromString(str),
                  DuelSessionManager.DuelMessageCodec.INSTANCE.encode(duelMessage),
                  "Duels"
               )
            );
      } catch (Exception ex) {
         NebulaClient.INSTANCE.getLOGGER().error("Failed to send duel message", ex);
      }
   }

   private void stopTarget() {
      MinigameDuelController.ActiveMatch activeMatch = this.getCancelled().getActiveMatch();
      DuelSessionManager duelSessionManager = this;
      DuelSessionManager.View view;
      if (activeMatch != null) {
         String str;
         if (activeMatch.getEndReasonMessage() != null) {
            str = activeMatch.getEndReasonMessage();
         } else if (activeMatch.getBoard().isState()) {
            int countSecondary = activeMatch.getBoard().getCountSecondary();
            str = countSecondary == 0 ? "Draw!" : (countSecondary == activeMatch.getLocalPlayerSlot() ? "You win!" : activeMatch.getOpponentName() + " wins!");
         } else {
            str = !INSTANCE.getCancelled().isBackendConnected()
               ? "Waiting for the backend..."
               : (
                  activeMatch.getDisconnectStartedAtMs() != null
                     ? "Waiting for opponent... "
                        + RangesKt.coerceAtLeast((long)'\uea60' - (INSTANCE.resolveTimestamp() - activeMatch.getDisconnectStartedAtMs()), 0L) / (long)1000
                        + "s"
                     : (
                        activeMatch.getSyncedMoveCount() != activeMatch.getBoard().getCount()
                           ? "Waiting for move confirmation..."
                           : (activeMatch.getBoard().getCountPrimary() == activeMatch.getLocalPlayerSlot() ? "Your turn" : activeMatch.getOpponentName() + "'s turn")
                     )
               );
         }

         String text2 = str;
         view = new DuelSessionManager.View(
            activeMatch.getId(),
            activeMatch.getGame(),
            activeMatch.getOpponentName(),
            activeMatch.getLocalPlayerSlot(),
            activeMatch.getBoard().getItems(),
            text2,
            INSTANCE.getCancelled().canSubmitLocalMove(),
            activeMatch.getEndReasonMessage() != null || activeMatch.getBoard().isState(),
            activeMatch.getLastMoveCount()
         );
         duelSessionManager = this;
      } else {
         view = null;
      }

      duelSessionManager.updateState(view);
      InputInterceptor.INSTANCE.setIntercepting(this.getState() != null);
   }

   private void processDuels(String str) {
      NebulaChatLogger.processText("Duels", str);
   }

   public final void applyDuels(DirectSendMessagePacket directSendMessagePacket) {
      if (Objects.equals(directSendMessagePacket.getName(), "Duels")) {
         if (directSendMessagePacket.getMessage().length() <= 8192 && eventQueue.size() < 128) {
            eventQueue.add(directSendMessagePacket);
         }
      }
   }

   public static final void processDuelSessionManager(DuelSessionManager duelSessionManager) {
      duelSessionManager.stopTarget();
   }

   public static final class View {
      public final String id;
      public final IrcMinigameType game;
      public final String opponent;
      public final int side;
      public final List moves;
      public final String status;
      public final boolean canMove;
      public final boolean finished;
      public final int animatedPly;
      public static final int STABILITY_FLAGS = 8;

      public final String getStatus() {
         return this.status;
      }

      public final String getOpponent() {
         return this.opponent;
      }

      public final String getId() {
         return this.id;
      }

      public final int getSide() {
         return this.side;
      }

      public final List getMoves() {
         return this.moves;
      }

      public final boolean canMove() {
         return this.canMove;
      }

      public final boolean isFinished() {
         return this.finished;
      }

      public View(String id2, IrcMinigameType game2, String opponent2, int side2, List moves2, String status2, boolean canMove2, boolean finished2, int animatedPly2) {
         this.id = id2;
         this.game = game2;
         this.opponent = opponent2;
         this.side = side2;
         this.moves = moves2;
         this.status = status2;
         this.canMove = canMove2;
         this.finished = finished2;
         this.animatedPly = animatedPly2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DuelSessionManager.View)) {
            return false;
         } else {
            DuelSessionManager.View view = (DuelSessionManager.View)other;
            if (!Objects.equals(this.id, view.id)) {
               return false;
            } else if (this.game != view.game) {
               return false;
            } else if (!Objects.equals(this.opponent, view.opponent)) {
               return false;
            } else if (this.side != view.side) {
               return false;
            } else if (!Objects.equals(this.moves, view.moves)) {
               return false;
            } else if (!Objects.equals(this.status, view.status)) {
               return false;
            } else if (this.canMove != view.canMove) {
               return false;
            } else {
               return !(this.finished != view.finished) && (this.animatedPly == view.animatedPly);
            }
         }
      }

      @Override
      public String toString() {
         int animatedPly2 = this.animatedPly;
         boolean finished2 = this.finished;
         boolean canMove2 = this.canMove;
         String status2 = this.status;
         List moves2 = this.moves;
         int side2 = this.side;
         String opponent2 = this.opponent;
         IrcMinigameType game2 = this.game;
         String id2 = this.id;
         return "View(id="
            + id2
            + ", game="
            + game2
            + ", opponent="
            + opponent2
            + ", side="
            + side2
            + ", moves="
            + moves2
            + ", status="
            + status2
            + ", canMove="
            + canMove2
            + ", finished="
            + finished2
            + ", animatedPly="
            + animatedPly2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.id.hashCode();
         idx = idx * 31 + this.game.hashCode();
         idx = idx * 31 + this.opponent.hashCode();
         idx = idx * 31 + Integer.hashCode(this.side);
         idx = idx * 31 + this.moves.hashCode();
         idx = idx * 31 + this.status.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.canMove);
         idx = idx * 31 + Boolean.hashCode(this.finished);
         return idx * 31 + Integer.hashCode(this.animatedPly);
      }

      public final int getAnimatedPly() {
         return this.animatedPly;
      }

      public final IrcMinigameType getGame() {
         return this.game;
      }
   }

   public static final class InvalidMinecraftTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object payload;
      public int label;
      public Object receiver;
      public final String text;
      public final int count;
      public final IrcMinigameType tICTACTOE;

      public InvalidMinecraftTask(String text2, int count2, IrcMinigameType tICTACTOE2, Continuation continuation) {
         super(2, continuation);
         this.text = text2;
         this.count = count2;
         this.tICTACTOE = tICTACTOE2;
      }

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      @Override
      public final Object invokeSuspend(Object obj) {
         Object item;
         label36: {
            Object ex;
            label35: {
               CoroutineScope receiver2 = (CoroutineScope)this.receiver;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     CoroutineScope scope = receiver2;
                     String text2 = this.text;

                     try {
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.payload = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        ex = MojangProfileLookup.INSTANCE.resolveText(text2, this);
                     } catch (Throwable throwable) {
                        ex = throwable;
                        break label35;
                     }

                     if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     boolean flag = false;
                     item = (CoroutineScope)this.payload;

                     try {
                        ResultKt.throwOnFailure(obj);
                        ex = obj;
                        break;
                     } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label35;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  item = KotlinResultUtils.of((MojangProfileLookup.Profile)(ex));
                  break label36;
               } catch (Throwable throwable3) {
                  ex = throwable3;
               }
            }

            Throwable ex2 = ((Throwable) ex);
            item = KotlinResultUtils.of(ResultKt.createFailure(ex2));
         }

         final java.lang.Object captured1 = item;
         MinecraftAccessor.getInstance().execute(((Runnable) () -> DuelSessionManager.InvalidMinecraftTask.processCount(this.count, captured1, this.tICTACTOE)));
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         DuelSessionManager.InvalidMinecraftTask invalidMinecraftTask = new DuelSessionManager.InvalidMinecraftTask(this.text, this.count, this.tICTACTOE, continuation);
         invalidMinecraftTask.receiver = obj;
         return invalidMinecraftTask;
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((DuelSessionManager.InvalidMinecraftTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void processCount(int idx, Object obj, IrcMinigameType ircMinigameType) {
         if (idx == DuelSessionManager.getCount()) {
            DuelSessionManager.setEnabled(false);
            DuelSessionManager.resolveCancelled(DuelSessionManager.INSTANCE)
               .setBackendConnected(BackendConnectionManager.INSTANCE.isBackendConnected());
            Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
            if (ex == null) {
               MojangProfileLookup.Profile profile = (MojangProfileLookup.Profile)obj;
               DuelSessionManager.resolveCancelled(DuelSessionManager.INSTANCE).sendChallenge(profile.getUuid().toString(), profile.getName(), ircMinigameType);
            } else {
               Throwable ex2 = ex;
               String str;
               if (ex2 instanceof IllegalArgumentException) {
                  str = ex2.getMessage();
                  if (str == null) {
                     str = "Invalid Minecraft profile.";
                  }
               } else {
                  str = "Mojang profile lookup failed. Try again later.";
               }

               DuelSessionManager.processDuelSessionManager(DuelSessionManager.INSTANCE, str);
            }

            DuelSessionManager.processDuelSessionManager(DuelSessionManager.INSTANCE);
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }




   public final static class DuelMessageCodec {

       public static final DuelSessionManager.DuelMessageCodec INSTANCE = new DuelSessionManager.DuelMessageCodec();

       public final String encode(DuelMessage duelMessage) {
           return NebulaRuntime.getJSON().encodeToString(DuelMessage.COMPANION.createSerializer(), duelMessage);
       }

       public final DuelMessage decode(String str) {
           DuelMessage duelMessage = null;
           boolean flag = false;
           if (str.length() > 8192) {
               return null;
           } else {
               Object obj;
               try {
                   obj = this;
                   obj = KotlinResultUtils.of((DuelMessage) NebulaRuntime.getJSON().decodeFromString(DuelMessage.COMPANION.createSerializer(), str));
               } catch (Throwable throwable) {
                   obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
               }
               DuelMessage duelMessage2 = (DuelMessage) (KotlinResultUtils.isFailure(obj) ? null : obj);
               if (duelMessage2 != null) {
                   label47: {
                       duelMessage = duelMessage2;
                       if (duelMessage.getV() == 1 && duelMessage.getDuelId().length() == 36 && duelMessage.getMoves().size() <= 225 && duelMessage.getName().length() <= 16) {
                           int ply = duelMessage.getPly();
                           if ((0 <= ply) && (ply < 226)) {
                               flag = true;
                               break label47;
                           }
                       }
                       flag = false;
                   }
                   duelMessage2 = flag ? duelMessage : null;
               } else {
                   duelMessage2 = null;
               }
               return duelMessage2;
           }
       }
   }
}
