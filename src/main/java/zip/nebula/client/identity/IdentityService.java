package zip.nebula.client.identity;

import java.util.UUID;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.jvm.functions.Function0;
import kotlinx.coroutines.CoroutineName;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.Dispatchers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.assets.AssetRepository;
import zip.nebula.client.model.Role;
import zip.nebula.client.util.kotlin.CoroutineUtils;

/**
 * Local open-source session/profile provider backed by the active Minecraft user.
 */
public final class IdentityService {
    public static final IdentityService INSTANCE = new IdentityService();
    public static final CoroutineScope AUTH_SCOPE = CoroutineScopeKt.CoroutineScope(
        Dispatchers.getIO().plus(CoroutineUtils.supervisorJob()).plus(new CoroutineName("OpenNebula startup"))
    );
    public static final Lazy SOUNDS_DEFERRED_LAZY = LazyKt.lazy(
        (Function0) IdentityService::preloadAlertSounds
    );

    private IdentityService() {
    }

    public final void shutdownAuthScope() {
        CoroutineUtils.cancel(AUTH_SCOPE);
    }

    public final void startPreloadTasks() {
        try {
            this.resolveSoundsDeferred().start();
        } catch (Exception ex) {
            if (ex instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to start preload tasks", ex);
        }
    }

    public final void awaitBootstrapComplete() {
    }

    public final void awaitSessionToken() {
    }

    public final void blockUntilVerified() {
    }

    private Deferred resolveSoundsDeferred() {
        return (Deferred) SOUNDS_DEFERRED_LAZY.getValue();
    }

    public static final Deferred getSoundsDeferred(IdentityService identityService) {
        return identityService.resolveSoundsDeferred();
    }

    public static final Deferred preloadAlertSounds() {
        String[] sounds = new String[]{"scream.wav", "metal-pipe.wav", "kuudra-lego.wav"};
        return AssetRepository.INSTANCE.prefetchAssetsAsync(AUTH_SCOPE, sounds);
    }

    public final UserProfile getUserProfileBlocking() {
        String uuidStr = new UUID(0L, 0L).toString();
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null) {
                User user = mc.getUser();
                if (user != null && user.getProfileId() != null) {
                    uuidStr = user.getProfileId().toString();
                }
            }
        } catch (Exception ex) {
            if (ex instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to resolve active Minecraft user profile", ex);
        }
        return new UserProfile(Role.Dev, uuidStr, "Admin", null, null);
    }
}
