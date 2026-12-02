package zip.nebula.client.feature.routes;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.Json;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.feature.routes.engine.MultiRoute;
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

   private final void registerRouteDirectory(ManagedFile managedFile) {
      try {
         if (!managedFile.exists()) {
            NebulaRuntime.valueWithDefaults("Failed to read route file " + FilesKt.toRelativeString(managedFile, routeCollection), null, 2, null);
            return;
         }
         String jsonText = FilesKt.readText(managedFile, StandardCharsets.UTF_8);
         RouteBase route;
         try {
            Json json = NebulaRuntime.getJSON();
            json.getSerializersModule();
            route = (RouteBase)json.decodeFromString(RouteBase.COMPANION.createSerializerSecondary(), jsonText);
         } catch (Throwable parseEx) {
            NebulaClient.INSTANCE.getLOGGER().error("Failed to read " + managedFile.getName() + " file!", parseEx);
            NebulaRuntime.valueWithDefaults("Failed to read route file " + FilesKt.toRelativeString(managedFile, routeCollection), null, 2, null);
            return;
         }
         String displayName = route.getDisplayName();
         entryMap.put(displayName, route);
         if (displayName.contains("/")) {
            primaryEntryMap.put(StringsKt.substringAfterLast(displayName, "/", displayName), route);
         }
      } catch (Throwable ex) {
         NebulaRuntime.resetText("Failed to load route " + FilesKt.toRelativeString(managedFile, routeCollection), ex);
      }
   }

   public final void removeActionCallback(Function0 action) {
      orderedSet.remove(action);
   }

   public final void reloadAllRoutes() {
      entryMap.clear();
      primaryEntryMap.clear();
      this.unloadRouteCollection(routeCollection);
      this.processTarget();
   }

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

   public final void initializeDefaultRoutes() {
      for (Object value : entryMap.values()) {
         if (value instanceof RouteBase route) {
            this.writeRouteToFile(route, FilesKt.resolve(routeCollection, route.getDisplayName() + ".json"));
         } else if (value instanceof MultiRoute multiRoute) {
            File multiDir = FilesKt.resolve(routeCollection, multiRoute.getDisplayName() + ".route");
            for (Object subObj : multiRoute.getRoutes()) {
               if (subObj instanceof RouteBase subRoute) {
                  this.writeRouteToFile(subRoute, FilesKt.resolve(multiDir, subRoute.getDisplayName() + ".json"));
               }
            }
         }
      }
   }

   public final int getCount() {
      return entryMap.size();
   }

   public final SimpleRoute createDefault(BlockPos pos) {
      return new SimpleRoute("Default", CollectionsKt.listOf(new WalkWaypoint(pos)));
   }

   public final void registerActionCallback(Function0 action) {
      orderedSet.add(action);
   }

   private final void loadRouteCollection(ManagedDirectory managedDirectory) {
      try {
         LinkedList<RouteBase> loadedRoutes = new LinkedList<>();
         File[] files = managedDirectory.listFiles();
         if (files != null) {
            for (File file : files) {
               if (!file.isFile()) {
                  continue;
               }
               ManagedFile managedFile = new ManagedFile(file.getAbsolutePath());
               if (!managedFile.exists()) {
                  NebulaRuntime.valueWithDefaults("Failed to read route file " + FilesKt.toRelativeString(file, routeCollection), null, 2, null);
                  continue;
               }
               try {
                  String jsonText = FilesKt.readText(managedFile, StandardCharsets.UTF_8);
                  Json json = NebulaRuntime.getJSON();
                  json.getSerializersModule();
                  RouteBase decoded = (RouteBase)json.decodeFromString(RouteBase.COMPANION.createSerializerSecondary(), jsonText);
                  loadedRoutes.add(decoded);
               } catch (Throwable parseEx) {
                  NebulaClient.INSTANCE.getLOGGER().error("Failed to read " + managedFile.getName() + " file!", parseEx);
                  NebulaRuntime.valueWithDefaults("Failed to read route file " + FilesKt.toRelativeString(file, routeCollection), null, 2, null);
               }
            }
         }
         if (loadedRoutes.isEmpty()) {
            NebulaRuntime.valueWithDefaults("Multi route " + managedDirectory.getName() + " is empty!", null, 2, null);
            return;
         }
         MultiRoute multiRoute = new MultiRoute(StringsKt.removeSuffix(managedDirectory.getName(), ".route"), loadedRoutes);
         String displayName = multiRoute.getDisplayName();
         entryMap.put(displayName, multiRoute);
         if (displayName.contains("/")) {
            primaryEntryMap.put(StringsKt.substringAfterLast(displayName, "/", displayName), multiRoute);
         }
      } catch (Throwable ex) {
         NebulaRuntime.resetText("Failed to load multi route " + FilesKt.toRelativeString(managedDirectory, routeCollection), ex);
      }
   }

   static {
      INSTANCE.unloadRouteCollection(routeCollection);
      ShutdownHookManager.INSTANCE.registerCloseHook(new RouteRegistry.CoroutineTask(null));
   }

   public final void saveRouteDefinition(NamedSettingOption namedSettingOption) {
      String displayName = namedSettingOption.getDisplayName();
      entryMap.put(displayName, namedSettingOption);
      if (displayName.contains("/")) {
         primaryEntryMap.put(StringsKt.substringAfterLast(displayName, "/", displayName), namedSettingOption);
      }
      String parentPath = StringsKt.substringBeforeLast(displayName, "/", "");
      if (parentPath.endsWith(".route")) {
         File multiDirFile = FilesKt.resolve(routeCollection, parentPath);
         this.loadRouteCollection(new ManagedDirectory(multiDirFile.getAbsolutePath()));
      }
      this.processTarget();
   }

   public final void deleteRouteDefinition(NamedSettingOption namedSettingOption) {
      entryMap.values().remove(namedSettingOption);
      primaryEntryMap.values().remove(namedSettingOption);
      File targetFile = namedSettingOption instanceof MultiRoute
         ? FilesKt.resolve(routeCollection, namedSettingOption.getDisplayName() + ".route")
         : FilesKt.resolve(routeCollection, namedSettingOption.getDisplayName() + ".json");
      if (targetFile.exists()) {
         FilesKt.deleteRecursively(targetFile);
      }
      this.processTarget();
   }

   private final void unloadRouteCollection(ManagedDirectory managedDirectory) {
      File[] files = managedDirectory.listFiles();
      if (files == null) {
         return;
      }
      for (File file : files) {
         if (file.isFile()) {
            this.registerRouteDirectory(new ManagedFile(file.getAbsolutePath()));
         } else {
            ManagedDirectory childDir = new ManagedDirectory(file.getAbsolutePath());
            if (file.getName().endsWith(".route")) {
               this.loadRouteCollection(childDir);
            }
            this.unloadRouteCollection(childDir);
         }
      }
   }

   private final void writeRouteToFile(RouteBase routeBase, File file) {
      File parent = file.getParentFile();
      if (parent != null && !parent.exists()) {
         parent.mkdirs();
      }
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      String encoded = json.encodeToString(RouteBase.COMPANION.createSerializerSecondary(), routeBase);
      FilesKt.writeText(file, encoded, StandardCharsets.UTF_8);
   }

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
