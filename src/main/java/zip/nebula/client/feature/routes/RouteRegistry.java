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
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.Json;
import net.minecraft.core.BlockPos;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.module.misc.RoutesModule;
import zip.nebula.client.util.io.ClientFileStore;
import zip.nebula.client.util.io.ManagedDirectory;
import zip.nebula.client.util.io.ManagedFile;

public final class RouteRegistry {
    public static final RouteRegistry INSTANCE = new RouteRegistry();
    public static final ManagedDirectory routeCollection = ClientFileStore.INSTANCE.resolveDirectory(
        RoutesModule.INSTANCE.getConfigManager().getBaseDir(),
        "routes"
    );
    public static final HashMap entryMap = new HashMap();
    public static final HashMap primaryEntryMap = new HashMap();
    public static final LinkedHashSet orderedSet = new LinkedHashSet();

    static {
        INSTANCE.unloadRouteCollection(routeCollection);
        ShutdownHookManager.INSTANCE.registerCloseHook(new CoroutineTask(null));
    }

    private void registerRouteDirectory(ManagedFile managedFile) {
        try {
            RouteBase route = this.decodeRouteFile(managedFile, managedFile);
            if (route == null) {
                return;
            }
            this.indexRouteEntry(route);
        } catch (Exception ex) {
            NebulaRuntime.resetText("Failed to load route " + FilesKt.toRelativeString(managedFile, routeCollection), ex);
        }
    }

    private RouteBase decodeRouteFile(ManagedFile managedFile, File relativeSource) {
        if (!managedFile.exists()) {
            NebulaRuntime.valueWithDefaults(
                "Failed to read route file " + FilesKt.toRelativeString(relativeSource, routeCollection),
                null,
                2,
                null
            );
            return null;
        }
        try {
            String jsonText = FilesKt.readText(managedFile, StandardCharsets.UTF_8);
            Json json = NebulaRuntime.getJSON();
            json.getSerializersModule();
            return (RouteBase) json.decodeFromString(RouteBase.COMPANION.createSerializerSecondary(), jsonText);
        } catch (Exception parseEx) {
            NebulaClient.INSTANCE.getLOGGER().error("Failed to read " + managedFile.getName() + " file!", parseEx);
            NebulaRuntime.valueWithDefaults(
                "Failed to read route file " + FilesKt.toRelativeString(relativeSource, routeCollection),
                null,
                2,
                null
            );
            return null;
        }
    }

    private void indexRouteEntry(NamedSettingOption option) {
        String displayName = option.getDisplayName();
        entryMap.put(displayName, option);
        if (displayName.contains("/")) {
            primaryEntryMap.put(StringsKt.substringAfterLast(displayName, "/", displayName), option);
        }
    }

    public final void removeActionCallback(Function0 action) {
        orderedSet.remove(action);
    }

    public final void reloadAllRoutes() {
        entryMap.clear();
        primaryEntryMap.clear();
        this.unloadRouteCollection(routeCollection);
        this.notifyListeners();
    }

    public final NamedSettingOption getText(String name) {
        NamedSettingOption option = (NamedSettingOption) entryMap.get(name);
        if (option == null) {
            option = (NamedSettingOption) primaryEntryMap.get(name);
        }
        return option;
    }

    public final List getItems() {
        return CollectionsKt.toList(entryMap.values());
    }

    public final void initializeDefaultRoutes() {
        for (Object value : entryMap.values()) {
            if (value instanceof RouteBase route) {
                this.writeRouteToFile(route, FilesKt.resolve(routeCollection, route.getDisplayName() + ".json"));
            } else if (value instanceof MultiRoute multiRoute) {
                this.writeMultiRouteToDirectory(multiRoute);
            }
        }
    }

    private void writeMultiRouteToDirectory(MultiRoute multiRoute) {
        File multiDir = FilesKt.resolve(routeCollection, multiRoute.getDisplayName() + ".route");
        for (Object subObj : multiRoute.getRoutes()) {
            if (subObj instanceof RouteBase subRoute) {
                this.writeRouteToFile(subRoute, FilesKt.resolve(multiDir, subRoute.getDisplayName() + ".json"));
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

    private void loadRouteCollection(ManagedDirectory managedDirectory) {
        try {
            LinkedList<RouteBase> loadedRoutes = this.readDirectoryRoutes(managedDirectory);
            if (loadedRoutes.isEmpty()) {
                NebulaRuntime.valueWithDefaults("Multi route " + managedDirectory.getName() + " is empty!", null, 2, null);
                return;
            }
            MultiRoute multiRoute = new MultiRoute(
                StringsKt.removeSuffix(managedDirectory.getName(), ".route"),
                loadedRoutes
            );
            this.indexRouteEntry(multiRoute);
        } catch (Exception ex) {
            NebulaRuntime.resetText(
                "Failed to load multi route " + FilesKt.toRelativeString(managedDirectory, routeCollection),
                ex
            );
        }
    }

    private LinkedList<RouteBase> readDirectoryRoutes(ManagedDirectory managedDirectory) {
        LinkedList<RouteBase> loadedRoutes = new LinkedList<>();
        File[] files = managedDirectory.listFiles();
        if (files == null) {
            return loadedRoutes;
        }
        for (File file : files) {
            if (!file.isFile()) {
                continue;
            }
            RouteBase decoded = this.decodeRouteFile(new ManagedFile(file.getAbsolutePath()), file);
            if (decoded != null) {
                loadedRoutes.add(decoded);
            }
        }
        return loadedRoutes;
    }

    public final void saveRouteDefinition(NamedSettingOption namedSettingOption) {
        this.indexRouteEntry(namedSettingOption);
        String parentPath = StringsKt.substringBeforeLast(namedSettingOption.getDisplayName(), "/", "");
        if (parentPath.endsWith(".route")) {
            File multiDirFile = FilesKt.resolve(routeCollection, parentPath);
            this.loadRouteCollection(new ManagedDirectory(multiDirFile.getAbsolutePath()));
        }
        this.notifyListeners();
    }

    public final void deleteRouteDefinition(NamedSettingOption namedSettingOption) {
        entryMap.values().remove(namedSettingOption);
        primaryEntryMap.values().remove(namedSettingOption);
        String suffix = namedSettingOption instanceof MultiRoute ? ".route" : ".json";
        File targetFile = FilesKt.resolve(routeCollection, namedSettingOption.getDisplayName() + suffix);
        if (targetFile.exists()) {
            FilesKt.deleteRecursively(targetFile);
        }
        this.notifyListeners();
    }

    private void unloadRouteCollection(ManagedDirectory managedDirectory) {
        File[] files = managedDirectory.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isFile()) {
                this.registerRouteDirectory(new ManagedFile(file.getAbsolutePath()));
                continue;
            }
            ManagedDirectory childDir = new ManagedDirectory(file.getAbsolutePath());
            if (file.getName().endsWith(".route")) {
                this.loadRouteCollection(childDir);
            }
            this.unloadRouteCollection(childDir);
        }
    }

    private void writeRouteToFile(RouteBase routeBase, File file) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        Json json = NebulaRuntime.getJSON();
        json.getSerializersModule();
        String encoded = json.encodeToString(RouteBase.COMPANION.createSerializerSecondary(), routeBase);
        FilesKt.writeText(file, encoded, StandardCharsets.UTF_8);
    }

    private void notifyListeners() {
        for (Object item : CollectionsKt.toList(orderedSet)) {
            ((Function0) item).invoke();
        }
    }

    public static final class CoroutineTask extends SuspendLambda implements Function1<Object, Object> {
        public int label;

        public CoroutineTask(Continuation continuation) {
            super(1, continuation);
        }

        public final Object invokeSuspendBody(Continuation continuation) {
            return ((CoroutineTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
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
            return this.invokeSuspendBody((Continuation) obj);
        }

        @Override
        public final Continuation create(Continuation continuation) {
            return new CoroutineTask(continuation);
        }
    }
}
