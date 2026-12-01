package zip.nebula.restoration;

import java.util.Objects;
import java.util.UUID;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CompletableDeferredKt;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.JobKt;
import net.minecraft.client.User;
import net.minecraft.client.main.GameConfig;
import zip.nebula.client.identity.UserProfile;
import zip.nebula.client.model.Role;

public final class OfflineIdentity {
   public static final CompletableDeferred READY = CompletableDeferredKt.CompletableDeferred((Job)null);
   public static UUID publishedId;
   public static String publishedName;

   public static Object fromGame(Continuation continuation) {
      CoroutineContext context = ((Continuation)Objects.requireNonNull(continuation, "Continuation missing")).getContext();
      JobKt.ensureActive(context);
      return READY.await(continuation);
   }

   public static void publishFromConfig(GameConfig gameConfig) {
      User user = (User)Objects.requireNonNull(((GameConfig)Objects.requireNonNull(gameConfig, "Game configuration missing")).user.user, "Game profile missing");
      publishProfile(user.getProfileId(), user.getName());
   }

   public static synchronized void publishProfile(UUID uuid, String str) {
      if (publishedId != null) {
         if (!publishedId.equals(uuid) || !publishedName.equals(str)) {
            throw new IllegalStateException("Game profile changed during client startup");
         }
      } else {
         UserProfile userProfile = fromProfile(uuid, str, EmptyCoroutineContext.INSTANCE);
         publishedId = uuid;
         publishedName = str;
         if (!READY.complete(userProfile)) {
            throw new IllegalStateException("Local profile publication is already closed");
         } else {
            System.err.println("NEBULA_LOCAL_IDENTITY: game-config-profile-published; ordinary-user-role; no-discord-link");
         }
      }
   }

   public static UserProfile fromProfile(UUID uuid, String str, CoroutineContext context) {
      JobKt.ensureActive((CoroutineContext)Objects.requireNonNull(context, "Coroutine context missing"));
      Objects.requireNonNull(uuid, "Game profile UUID missing");
      Objects.requireNonNull(str, "Game profile name missing");
      if (!str.isBlank() && !str.codePoints().anyMatch(((java.util.function.IntPredicate) java.lang.Character::isISOControl))) {
         String str2 = "local-" + uuid;
         UserProfile userProfile = new UserProfile(Role.User, str2, str, null, null);
         JobKt.ensureActive(context);
         return userProfile;
      } else {
         throw new IllegalArgumentException("Game profile name is invalid");
      }
   }
}
