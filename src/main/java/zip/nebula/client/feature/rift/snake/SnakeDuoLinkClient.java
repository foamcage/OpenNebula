package zip.nebula.client.feature.rift.snake;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ChatEvents.ReceiveMessageEvent;
import zip.nebula.client.network.http.MojangProfileLookup;
import zip.nebula.client.network.packet.IrcAndChatPackets.DirectSendMessagePacket;
import zip.nebula.client.network.ws.BackendConnectionManager;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
public final class SnakeDuoLinkClient {
   public static final SnakeDuoLinkClient INSTANCE = new SnakeDuoLinkClient();
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);
   public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(1, DurationUnit.SECONDS);
   public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(250, DurationUnit.MILLISECONDS);
   public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(60, DurationUnit.SECONDS);
   public static final ConcurrentLinkedQueue pendingQueue = new ConcurrentLinkedQueue();
   public static boolean active;
   public static int counter;
   public static boolean currentActive;
   public static TimeMark lastMarkedAt;
   public static java.util.UUID uuidSerializer;
   public static String label = "";
   public static SnakeMessage uiState;
   public static TimeMark activeLastMarkedAt;
   public static boolean primaryActive;
   public static SnakeMessage activeUiState;
   public static TimeMark currentLastMarkedAt;

   private void handleSnakeLink(java.util.UUID uuid, String str) {
      uuidSerializer = uuid;
      label = str;
      NebulaChatLogger.logText("Snake Link", "Partner " + str + " is " + uuid);
   }

   public final SnakeMessage getUiState() {
      return uiState;
   }

   public final String getText() {
      return !BackendConnectionManager.INSTANCE.isBackendConnected()
         ? "Backend offline"
         : (
            uuidSerializer == null
               ? (currentActive ? "Looking up" : "Unknown player")
               : (
                  primaryActive
                     ? "Stopped"
                     : (
                        !this.hasLinkClient()
                           ? "Not answering"
                           : (
                              !Objects.equals(uiState != null ? uiState.getServer() : null, SkyBlockProfileTracker.INSTANCE.getTEXT())
                                 ? (SnakePartnerWarpManager.INSTANCE.hasPartnerWarp() ? "Warping" : "Other lobby")
                                 : ((!(uiState != null) || (!uiState.isReady())) ? "Not ready" : "Linked")
                           )
                     )
               )
         );
   }

   private String formatText(SnakeMessage snakeMessage) {
      StringBuilder sb = new StringBuilder();
      sb.append(snakeMessage.getRole() + " on " + snakeMessage.getServer() + ", " + snakeMessage.getMode());
      if (!snakeMessage.isInCave()) {
         sb.append(", out of the cave");
      }

      if (!snakeMessage.isReady()) {
         sb.append(", not ready");
      }

      if (snakeMessage.isBusy()) {
         sb.append(", busy");
      }

      if (snakeMessage.isCalming()) {
         sb.append(", calming");
      }

      if (snakeMessage.isInPlace()) {
         sb.append(", in place");
      }

      BlockPos pos = (BlockPos)CollectionsKt.firstOrNull(snakeMessage.getItems());
      if (pos != null) {
         BlockPos pos2 = pos;
         sb.append(", snake of " + snakeMessage.getSnake().size() / 3 + " at " + pos2.toShortString());
      }

      pos = snakeMessage.getBlockPos();
      if (pos != null) {
         BlockPos pos3 = pos;
         sb.append(", stands at " + pos3.toShortString());
      }

      pos = snakeMessage.getBlockPosSecondary();
      if (pos != null) {
         BlockPos pos4 = pos;
         sb.append(", gave up the snake at " + pos4.toShortString());
      }

      return sb.toString();
   }

   public static final void setCurrentActive(boolean flag) {
      currentActive = flag;
   }

   public final java.util.UUID getUuidSerializer() {
      return uuidSerializer;
   }

   public final void setSnakeMessage(SnakeMessage snakeMessage) {
      if (uuidSerializer != null) {
         java.util.UUID uuid = uuidSerializer;
         if (BackendConnectionManager.INSTANCE.isBackendConnected()) {
            try {
               BackendConnectionManager.INSTANCE
                  .dispatchIncomingPacket(
                     new DirectSendMessagePacket(MinecraftAccessor.getInstance().getUser().getProfileId(), uuid, snakeMessage.encodeJsonCodec(), "LivingSnakes")
                  );
            } catch (Exception ex) {
               NebulaClient.INSTANCE.getLOGGER().error("Failed to send a snake link message", ex);
            }
         }
      }
   }

   public static final void handleSnakeDuoLinkClient(SnakeDuoLinkClient snakeDuoLinkClient, java.util.UUID uuid, String str) {
      snakeDuoLinkClient.handleSnakeLink(uuid, str);
   }

   public final void setText(String str) {
      this.updateLinkClientNow();
      active = true;
      label = str;
      this.updateLinkClient();
   }

   public static final int getCounter() {
      return counter;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (active) {
         if (uuidSerializer == null && !currentActive) {
            boolean flag;
            if (lastMarkedAt != null) {
               TimeMark timeMark = lastMarkedAt;
               flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), PRIMARY_TIMEOUT_DURATION) < 0;
            } else {
               flag = false;
            }

            if (!flag) {
               this.updateLinkClient();
            }
         }

         this.updateLinkClientSafe();
         SnakeMessage uiState2 = LivingMetalSnakeMacroFeature.INSTANCE.getUiState();
         SnakeMessage snakeMessage = activeUiState;
         Duration duration = currentLastMarkedAt != null ? KotlinStdlib.durationBox(KotlinStdlib.timeMarkElapsedNow(currentLastMarkedAt)) : null;
         if (duration == null
            || KotlinStdlib.durationCompare(KotlinStdlib.durationUnbox(duration), ACTIVE_TIMEOUT_DURATION) >= 0
            || !Objects.equals(uiState2, snakeMessage)
               && KotlinStdlib.durationCompare(KotlinStdlib.durationUnbox(duration), CURRENT_TIMEOUT_DURATION) >= 0) {
            if (snakeMessage == null || !this.canSnakeMessage(snakeMessage, uiState2)) {
               NebulaChatLogger.logText("Snake Link", "Sent " + this.formatText(uiState2));
            }

            this.setSnakeMessage(uiState2);
            activeUiState = uiState2;
            currentLastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
         }
      }
   }

   public final void updateBye() {
      if (active) {
         this.setSnakeMessage(new SnakeMessage("bye"));
      }

      this.updateLinkClientNow();
   }

   public final boolean isPrimaryActive() {
      return primaryActive;
   }

   public final boolean hasLinkClient() {
      if (!primaryActive) {
         boolean flag;
         if (activeLastMarkedAt != null) {
            TimeMark timeMark = activeLastMarkedAt;
            flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), TIMEOUT_DURATION) < 0;
         } else {
            flag = false;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public final String getLabel() {
      return label;
   }

   private boolean canSnakeMessage(SnakeMessage snakeMessage, SnakeMessage snakeMessage2) {
      return Objects.equals(
         SnakeMessage.copyWithDefaults(
            snakeMessage,
            null,
            0,
            null,
            null,
            false,
            false,
            false,
            null,
            false,
            false,
            CollectionsKt.take(snakeMessage.getSnake(), 3),
            false,
            CollectionsKt.emptyList(),
            null,
            11263,
            null
         ),
         SnakeMessage.copyWithDefaults(
            snakeMessage2,
            null,
            0,
            null,
            null,
            false,
            false,
            false,
            null,
            false,
            false,
            CollectionsKt.take(snakeMessage2.getSnake(), 3),
            false,
            CollectionsKt.emptyList(),
            null,
            11263,
            null
         )
      );
   }

   private void handleSnakeMessage(SnakeMessage snakeMessage) {
      String type = snakeMessage.getType();
      switch (type.hashCode()) {
         case 98030:
            if (type.equals("bye")) {
               NebulaChatLogger.logText("Snake Link", label + " stopped their macro");
               primaryActive = true;
               uiState = uiState != null
                  ? SnakeMessage.copyWithDefaults(uiState, null, 0, null, null, false, false, false, null, false, false, null, false, null, null, 15551, null)
                  : null;
            }
            break;
         case 3641992:
            if (type.equals("warp")) {
               NebulaChatLogger.logText("Snake Link", label + " is party warping us");
               NebulaChatLogger.processText(LivingMetalSnakeMacroFeature.INSTANCE.getMacroName(), label + " is pulling you into their lobby.");
            }
            break;
         case 109757585:
            if (type.equals("state")) {
               SnakeMessage snakeMessage2 = uiState;
               if (!this.hasLinkClient()) {
                  NebulaChatLogger.processTextAlternate(LivingMetalSnakeMacroFeature.INSTANCE.getMacroName(), "Linked with " + label + ".");
               }

               if (snakeMessage2 == null || !this.canSnakeMessage(snakeMessage2, snakeMessage)) {
                  NebulaChatLogger.logText("Snake Link", "Got " + this.formatText(snakeMessage));
               }

               uiState = snakeMessage;
               activeLastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
               primaryActive = false;
            }
      }
   }

   private void updateLinkClient() {
      String str;
      PlayerInfo playerInfo;
      label34: {
         str = label;
         ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
         if (connection != null) {
            Collection onlinePlayers = connection.getOnlinePlayers();
            if (onlinePlayers != null) {
               Iterable iterable = onlinePlayers;
               Iterator it = iterable.iterator();

               playerInfo = null;
               while (it.hasNext()) {

                  Object obj = it.next();
                  PlayerInfo playerInfo2 = (PlayerInfo)obj;
                  if (StringsKt.equals(playerInfo2.getProfile().name(), str, true)) {
                     playerInfo = (PlayerInfo)obj;
                     break;
                  }
               }

               break label34;
            }
         }

         playerInfo = null;
      }

      PlayerInfo playerInfo3 = playerInfo;
      if (playerInfo3 != null) {
         this.handleSnakeLink(playerInfo3.getProfile().id(), playerInfo3.getProfile().name());
      } else {
         currentActive = true;
         counter++;
         int idx = counter;
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new SnakeDuoLinkClient.AsyncFetchCoroutine(str, idx, null));
      }
   }

   @Subscribe
   public final void onReceiveMessageEvent(ReceiveMessageEvent receiveMessageEvent) {
      DirectSendMessagePacket message = receiveMessageEvent.getMessage();
      if (Objects.equals(message.getName(), "LivingSnakes") && pendingQueue.size() < 64) {
         pendingQueue.add(message);
      }
   }

   private void updateLinkClientNow() {
      active = false;
      int idx = counter++;
      currentActive = false;
      lastMarkedAt = null;
      uuidSerializer = null;
      uiState = null;
      activeLastMarkedAt = null;
      primaryActive = false;
      activeUiState = null;
      currentLastMarkedAt = null;
      pendingQueue.clear();
   }

   public static final void setLastMarkedAt(TimeMark timeMark) {
      lastMarkedAt = timeMark;
   }

   private void updateLinkClientSafe() {
      java.util.UUID profileId = MinecraftAccessor.getInstance().getUser().getProfileId();
      byte sizeDp = 64;

      for (int i = 0; i < sizeDp; i++) {
         DirectSendMessagePacket directSendMessagePacket = (DirectSendMessagePacket)pendingQueue.poll();
         if (directSendMessagePacket == null) {
            return;
         }

         DirectSendMessagePacket directSendMessagePacket2 = directSendMessagePacket;
         if (Objects.equals(directSendMessagePacket2.getTo(), profileId) && Objects.equals(directSendMessagePacket2.getFrom(), uuidSerializer)) {
            SnakeMessage snakeMessage = SnakeMessage.COMPANION.resolveSnakeMessage(directSendMessagePacket2.getMessage());
            if (snakeMessage != null) {
               SnakeMessage snakeMessage2 = snakeMessage;
               INSTANCE.handleSnakeMessage(snakeMessage2);
            }
         }
      }
   }

   public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object value;
      public int label;
      public Object receiver;
      public final String activeLabel;
      public final int counter;

      public AsyncFetchCoroutine(String activeLabel2, int counter2, Continuation continuation) {
         super(2, continuation);
         this.activeLabel = activeLabel2;
         this.counter = counter2;
      }

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      @Override
      public final Object invokeSuspend(Object obj) {
         Object item;
         label37: {
            Object ex;
            label36: {
               CoroutineScope receiver2 = (CoroutineScope)this.receiver;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     CoroutineScope scope = receiver2;
                     String activeLabel2 = this.activeLabel;

                     try {
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.value = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        ex = MojangProfileLookup.INSTANCE.resolveText(activeLabel2, this);
                     } catch (Throwable throwable) {
                        ex = throwable;
                        break label36;
                     }

                     if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     boolean flag = false;
                     item = (CoroutineScope)this.value;

                     try {
                        ResultKt.throwOnFailure(obj);
                        ex = obj;
                        break;
                     } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label36;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  item = KotlinResultUtils.of((MojangProfileLookup.Profile)(ex));
                  break label37;
               } catch (Throwable throwable3) {
                  ex = throwable3;
               }
            }

            Throwable ex2 = ((Throwable) ex);
            item = KotlinResultUtils.of(ResultKt.createFailure(ex2));
         }

         final java.lang.Object captured1 = item;
         MinecraftAccessor.getInstance().execute(((Runnable) () -> SnakeDuoLinkClient.AsyncFetchCoroutine.handleText(this.counter, captured1, this.activeLabel)));
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         SnakeDuoLinkClient.AsyncFetchCoroutine asyncFetchCoroutine = new SnakeDuoLinkClient.AsyncFetchCoroutine(this.activeLabel, this.counter, continuation);
         asyncFetchCoroutine.receiver = obj;
         return asyncFetchCoroutine;
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((SnakeDuoLinkClient.AsyncFetchCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void handleText(int idx, Object obj, String str) {
         if (idx == SnakeDuoLinkClient.getCounter()) {
            SnakeDuoLinkClient.setCurrentActive(false);
            Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
            if (ex == null) {
               MojangProfileLookup.Profile profile = (MojangProfileLookup.Profile)obj;
               SnakeDuoLinkClient.handleSnakeDuoLinkClient(SnakeDuoLinkClient.INSTANCE, profile.getUuid(), profile.getName());
            } else {
               Throwable ex2 = ex;
               SnakeDuoLinkClient.setLastMarkedAt(
                  KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow())
               );
               String macroName = LivingMetalSnakeMacroFeature.INSTANCE.getMacroName();
               String message = ex2.getMessage();
               if (message == null) {
                  message = "lookup failed";
               }

               NebulaChatLogger.processTextPrimary(macroName, "Couldn't look up " + str + ": " + message);
            }
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
