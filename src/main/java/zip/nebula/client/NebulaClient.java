package zip.nebula.client;

import dev.obliqa.ObliqaBootstrapGuard;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Objects;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.Charsets;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.server.packs.resources.IoSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.identity.IdentityService;
import zip.nebula.client.identity.UserProfile;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.nativebridge.KeepNative;
import zip.nebula.client.nativebridge.NativeBridge;
import zip.nebula.client.network.proxy.ProxyStore;
import zip.nebula.client.ui.screen.AltMainMenuScreen;
import zip.nebula.client.ui.screen.ClientGuiScreen;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class NebulaClient {
   public static final NebulaClient INSTANCE = new NebulaClient();
   public static final String VERSION;
   public static final String BRANCH;
   public static final String COMMIT_HASH;
   public static volatile boolean devMode;
   public static final Logger LOGGER = LoggerFactory.getLogger("NebulaClient");
   public static final Lazy CONFIG_DIR_LAZY = LazyKt.lazy(((kotlin.jvm.functions.Function0) NebulaClient::resolveConfigDirectory));
   public static String sessionStatus;
   public static final Lazy USER_PROFILE_LAZY;
   public static final Lazy NATIVE_LOADED_LAZY;

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      Object resource = INSTANCE.getClass().getResource("/nebulaclient.json");
      Charset UTF_8 = Charsets.UTF_8;
      byte[] byteVals = TextStreamsKt.readBytes(((URL) resource));
      String str = new String(byteVals, UTF_8);
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      JsonObject jsonObj = (JsonObject)json.decodeFromString(JsonObject.Companion.serializer(), str);
      VERSION = JsonElementKt.getJsonPrimitive((JsonElement)KotlinReflectBridge.JsonObject_get(jsonObj, "version")).getContent();
      BRANCH = JsonElementKt.getJsonPrimitive((JsonElement)KotlinReflectBridge.JsonObject_get(jsonObj, "branch")).getContent();
      COMMIT_HASH = JsonElementKt.getJsonPrimitive((JsonElement)KotlinReflectBridge.JsonObject_get(jsonObj, "commit")).getContent();

      try {
         resource = KotlinResultUtils.of(Class.forName("zip.nebula.loader.Key").getDeclaredField("key").get(null).toString());
      } catch (Throwable throwable) {
         resource = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      sessionStatus = (java.lang.String)((KotlinResultUtils.isFailure(resource) ? null : resource));
      USER_PROFILE_LAZY = LazyKt.lazy(((kotlin.jvm.functions.Function0) NebulaClient::loadUserProfileOrFallback));
      NATIVE_LOADED_LAZY = LazyKt.lazy(((kotlin.jvm.functions.Function0) NebulaClient::checkNativeLoaded));
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfb1c60}
    * JNI Export: {@code Java_zip_nebula_client_NebulaClient__00024obliqa}
    * Original Class: {@code zip/nebula/client/NebulaClient}
    */
   private static native void $obliqa();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfb1c60} ({@code Java_zip_nebula_client_NebulaClient__00024obliqa})
    * Original Class: {@code zip/nebula/client/NebulaClient}
    */
   @KeepNative
   public final native void earlyLoad();

   public final Logger getLOGGER() {
      return LOGGER;
   }

   public final String getSessionStatus() {
      return sessionStatus;
   }

   public final String getBRANCH() {
      return BRANCH;
   }

   public final UserProfile getUserProfile() {
      Lazy lazy = USER_PROFILE_LAZY;
      return (UserProfile)lazy.getValue();
   }

   public final boolean hasRole(Role role) {
      return NativeBridge.nativeCheckAccessFlag(role.ordinal());
   }

   public final File getConfigDir() {
      Lazy lazy = CONFIG_DIR_LAZY;
      return (File)lazy.getValue();
   }

   public final boolean isNativeInitialized() {
      Lazy lazy = NATIVE_LOADED_LAZY;
      return (Boolean)lazy.getValue();
   }

   public final boolean isDevUser() {
      return this.hasRole(Role.NoPermDev);
   }

   public final String getVERSION() {
      return VERSION;
   }

   public final String getCOMMIT_HASH() {
      return COMMIT_HASH;
   }

   public final boolean isDevMode() {
      return devMode;
   }

   public static final InputStream openIconStream32() {
      return INSTANCE.getClass().getResourceAsStream("/assets/nebula/images/icons/branding/nebula32.png");
   }

   public static final InputStream openIconStream48() {
      return INSTANCE.getClass().getResourceAsStream("/assets/nebula/images/icons/branding/nebula48.png");
   }

   public static final UserProfile loadUserProfileOrFallback() {
      try {
         return IdentityService.INSTANCE.getUserProfileBlocking();
      } catch (Throwable throwable) {
         LOGGER.error("Failed to fetch user data. Please check your internet connection.");
         System.exit(1);
         throw new RuntimeException("System.exit returned normally, while it was supposed to halt JVM.");
      }
   }

   public static final boolean checkNativeLoaded() {

      Object obj;
      try {
         obj = KotlinResultUtils.of(Class.forName("zip.nebula.client.DevEnvEntrypoint"));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      return KotlinReflectBridge.Result_isSuccess_impl(obj);
   }

   public static final InputStream openIconStream16() {
      return INSTANCE.getClass().getResourceAsStream("/assets/nebula/images/icons/branding/nebula16.png");
   }

   public final boolean isAlphaUser() {
      return this.hasRole(Role.Alpha);
   }

   public final List getWindowIconSuppliers() {
      IoSupplier[] ioSuppliers = new IoSupplier[]{
         ((net.minecraft.server.packs.resources.IoSupplier) NebulaClient::openIconStream16),
         ((net.minecraft.server.packs.resources.IoSupplier) NebulaClient::openIconStream32),
         ((net.minecraft.server.packs.resources.IoSupplier) NebulaClient::openIconStream48),
         ((net.minecraft.server.packs.resources.IoSupplier) NebulaClient::openIconStream128),
         ((net.minecraft.server.packs.resources.IoSupplier) NebulaClient::openIconStream256)
      };
      return CollectionsKt.listOf(ioSuppliers);
   }

   @Subscribe
   private final void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      if (Objects.equals(screenOpenEvent.getScreen(), ClientGuiScreen.INSTANCE) || screenOpenEvent.getScreen() instanceof PauseScreen) {
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            MacroBase macroBase = activeMacro;
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.USER);
         }
      }

      if ((screenOpenEvent.getScreen() instanceof TitleScreen || screenOpenEvent.getScreen() == null && MinecraftAccessor.getLevel() == null)
         && !(Boolean)ClientGeneralSettings.INSTANCE.getDisableMainMenu().getValue()) {
         screenOpenEvent.cancel();
         MinecraftAccessor.getInstance().gui.setScreen(AltMainMenuScreen.INSTANCE);
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfb1c60} ({@code Java_zip_nebula_client_NebulaClient__00024obliqa})
    * Original Class: {@code zip/nebula/client/NebulaClient}
    * @jniSymbol {@code llIlIIIlIIIlIlllIllIIlIIIIIllIlllIIIllIlIllIlIIlIlIIIlIlllIlIIll}
    */
   public final native void initializeClient();

   public static final InputStream openIconStream256() {
      return INSTANCE.getClass().getResourceAsStream("/assets/nebula/images/icons/branding/nebula256.png");
   }

   public static final InputStream openIconStream128() {
      return INSTANCE.getClass().getResourceAsStream("/assets/nebula/images/icons/branding/nebula128.png");
   }

   public final boolean isBetaUser() {
      return this.hasRole(Role.Beta);
   }

   public static final File resolveConfigDirectory() {
      return FilesKt.resolve(MinecraftAccessor.getInstance().gameDirectory, "Nebula");
   }

   public static final class NativeInitCoroutine extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      public final Object invokeCoroutine(Continuation continuation) {
         return ((NebulaClient.NativeInitCoroutine)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         NativeBridge.getText();
         IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               IdentityService.INSTANCE.shutdownAuthScope();
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeCoroutine((Continuation)obj);
      }

      public NativeInitCoroutine(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new NebulaClient.NativeInitCoroutine(continuation);
      }
   }

   public static final class ShutdownHookCoroutine extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         NativeBridge.getText();
         IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               ModuleRegistry.INSTANCE.registerAllModules();
               ProxyStore.INSTANCE.updateStatePrimary();
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object invokeCoroutine(Continuation continuation) {
         return ((NebulaClient.ShutdownHookCoroutine)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeCoroutine((Continuation)obj);
      }

      public ShutdownHookCoroutine(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new NebulaClient.ShutdownHookCoroutine(continuation);
      }
   }
}
