package zip.nebula.client.feature.routes;

import dev.obliqa.ObliqaBootstrapGuard;
import java.io.File;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.module.misc.RoutesModule;
import zip.nebula.client.util.io.ClientFileStore;
import zip.nebula.client.util.io.ManagedDirectory;
import zip.nebula.client.util.io.ManagedFile;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
public final class RouteRegistry {
   public static final RouteRegistry INSTANCE = new RouteRegistry();
   public static final ManagedDirectory routeCollection = ClientFileStore.INSTANCE.resolveDirectory(RoutesModule.INSTANCE.getConfigManager().getBaseDir(), "routes");
   public static final HashMap entryMap = new HashMap();
   public static final HashMap primaryEntryMap = new HashMap();
   public static final LinkedHashSet orderedSet = new LinkedHashSet();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfabb00} ({@code Java_zip_nebula_client_IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI}
    * @jniSymbol {@code lllIlllllllIlIIllIlIlIIlllIIlIIIllllllllIlllIlIlllIlllllIIlllllI}
    */
   private final native void registerRouteDirectory(ManagedFile managedFile);

   public final void removeActionCallback(Function0 action) {
      orderedSet.remove(action);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfabb00} ({@code Java_zip_nebula_client_IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI}
    * @jniSymbol {@code IIIllIIlllIlIlIIlIIIlIIlllIIIIIIlIIIllIllIlIlIIllllllIIIIIlIllII}
    */
   public final native void reloadAllRoutes();

   public final NamedSettingOption getText(String str) {
      NamedSettingOption namedSettingOption = (NamedSettingOption)entryMap.get(str);
      if (namedSettingOption == null) {
         namedSettingOption = (NamedSettingOption)primaryEntryMap.get(str);
      }

      return namedSettingOption;
   }

   public final List getItems() {
      return CollectionsKt.toList(entryMap.values());
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfabb00} ({@code Java_zip_nebula_client_IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI}
    * @jniSymbol {@code IIIllIIlIlIIllIlllllIlllIlllllIIIlIIlllIlllllllIlIlIIIIllIIlIllI}
    */
   public final native void initializeDefaultRoutes();

   public final int getCount() {
      return entryMap.size();
   }

   public final SimpleRoute createDefault(BlockPos pos) {
      return new SimpleRoute("Default", CollectionsKt.listOf(new WalkWaypoint(pos)));
   }

   public final void registerActionCallback(Function0 action) {
      orderedSet.add(action);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfabb00} ({@code Java_zip_nebula_client_IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI}
    * @jniSymbol {@code IlIllIIIIIllIIIllIIIlIlllIllllIllllIlllIlIIlIIlIlIIllIIlIIlIllll}
    */
   private final native void loadRouteCollection(ManagedDirectory managedDirectory);

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      INSTANCE.unloadRouteCollection(routeCollection);
      ShutdownHookManager.INSTANCE.registerCloseHook(new RouteRegistry.CoroutineTask(null));
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfabb00}
    * JNI Export: {@code Java_zip_nebula_client_IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI__00024obliqa}
    * Original Class: {@code zip/nebula/client/IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI}
    */
   private static native void $obliqa();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfabb00} ({@code Java_zip_nebula_client_IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI}
    * @jniSymbol {@code IIlIlIllIlIlIlIlIIIlIIlIllllllIllIIlllIllllIlIIlIllllIIIlIIIIIII}
    */
   public final native void saveRouteDefinition(NamedSettingOption namedSettingOption);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfabb00} ({@code Java_zip_nebula_client_IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI}
    * @jniSymbol {@code llllIlllIllIIllllIIlIIlIlllIlllIllIIIIlIlIIIlIlllIIIlIIIIlIllIlI}
    */
   public final native void deleteRouteDefinition(NamedSettingOption namedSettingOption);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfabb00} ({@code Java_zip_nebula_client_IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI}
    * @jniSymbol {@code IlIIIllIlIIIIIIlIlIlIIlIlIllIlIlIlIIlIlIIllllIIIIIIlllIlllllIIII}
    */
   private final native void unloadRouteCollection(ManagedDirectory managedDirectory);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfabb00} ({@code Java_zip_nebula_client_IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIlIlllIllIIIlIIllIIIllIlIlllIlIllIIlIllIIIllIlIllIllIIllIlI}
    * @jniSymbol {@code IIllllIllIIIllIlIlIIIIlIIIllIlIIlIIIllIlIIIIlllIlllIlIllIlIIIlII}
    */
   private final native void writeRouteToFile(RouteBase routeBase, File file);

   private void processTarget() {
      Iterable iterable = CollectionsKt.toList(orderedSet);

      for (Object item : iterable) {
         Function0 action = (Function0)item;
         action.invoke();
      }
   }

   public static final class CoroutineTask extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      public final Object invokeSuspendBody(Continuation continuation) {
         return ((RouteRegistry.CoroutineTask)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               RouteRegistry.INSTANCE.initializeDefaultRoutes();
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeSuspendBody((Continuation)obj);
      }

      public CoroutineTask(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new RouteRegistry.CoroutineTask(continuation);
      }
   }
}
