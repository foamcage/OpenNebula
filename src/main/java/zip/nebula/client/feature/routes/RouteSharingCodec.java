package zip.nebula.client.feature.routes;

import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import java.util.Base64;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.sharing.SharingEntry;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.engine.ForagingRoute;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class RouteSharingCodec {

    static String resolveRouteTypeName(RouteBase routeBase) {
        return switch (routeBase) {
            case SimpleRoute _ -> "Simple";
            case WarpRoute _ -> "Warp";
            case IslandRoute _ -> "Island";
            case MiningRoute _ -> "Mining";
            case ForagingRoute _ -> "Foraging";
            case null, default -> throw new NoWhenBranchMatchedException();
        };
    }

    private static String formatPlural(int count, String singular, String plural) {
        return count + " " + (count == 1 ? singular : plural);
    }

    public static String valueWithDefaults(int count, String singular, String plural, int mask, Object marker) {
        String resolvedPlural = (mask & 4) != 0 ? singular + "s" : plural;
        return formatPlural(count, singular, resolvedPlural);
    }

    static void exportRoutesToClipboard(List list) {
        String encodedShareString;
        try {
            byte[] cborBytes = NebulaRuntime.getCBOR().encodeToByteArray(
                BuiltinSerializersKt.ListSerializer(RouteBase.COMPANION.createSerializerSecondary()),
                list
            );
            byte[] compressed = ConfigShareDialog.saveData(cborBytes);
            encodedShareString = "nbroutes:" + Base64.getUrlEncoder().withoutPadding().encodeToString(compressed);
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to export routes to clipboard", ex);
            NebulaChatLogger.processTextSecondary("Routes", "Failed to export: " + ex.getMessage());
            return;
        }
        MinecraftAccessor.getInstance().keyboardHandler.setClipboard(encodedShareString);
        int totalWaypoints = countTotalWaypoints(list);
        NebulaChatLogger.processTextAlternate(
            "Routes",
            "Exported " + list.size() + " route(s) to clipboard (" + totalWaypoints + " waypoints)"
        );
    }

    static void importDecodedRoutes(List list) {
        for (Object item : list) {
            RouteRegistry.INSTANCE.saveRouteDefinition((RouteBase) item);
        }
        RouteRegistry.INSTANCE.initializeDefaultRoutes();
        int totalWaypoints = countTotalWaypoints(list);
        NebulaChatLogger.processTextAlternate(
            "Routes",
            "Imported " + list.size() + " route(s) (" + totalWaypoints + " waypoints)"
        );
    }

    private static int countTotalWaypoints(List list) {
        int totalWaypoints = 0;
        for (Object item : list) {
            totalWaypoints += ((RouteBase) item).getWaypoints().size();
        }
        return totalWaypoints;
    }

    public static List decodeRouteShareString(String shareString) {
        String trimmed = StringsKt.trim(shareString).toString();
        boolean isMulti;
        String payloadPart;
        if (trimmed.startsWith("nbroutes:")) {
            isMulti = true;
            payloadPart = StringsKt.removePrefix(trimmed, "nbroutes:");
        } else if (trimmed.startsWith("nbroute:")) {
            isMulti = false;
            payloadPart = StringsKt.removePrefix(trimmed, "nbroute:");
        } else {
            NebulaChatLogger.processTextSecondary(
                "Routes",
                "Invalid route data. Expected string starting with 'nbroutes:' or 'nbroute:'"
            );
            return null;
        }

        byte[] decompressed = decodeAndDecompressPayload(payloadPart);
        if (decompressed == null) {
            return null;
        }
        List decodedRoutes = deserializeRoutesPayload(decompressed, isMulti);
        if (decodedRoutes == null || decodedRoutes.isEmpty()) {
            if (decodedRoutes != null) {
                NebulaChatLogger.processTextSecondary("Routes", "No routes found in share data");
            }
            return null;
        }
        return decodedRoutes;
    }

    private static byte[] decodeAndDecompressPayload(String payloadPart) {
        byte[] decodedBase64;
        try {
            decodedBase64 = Base64.getUrlDecoder().decode(payloadPart);
        } catch (IllegalArgumentException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Invalid Base64 in route share string", ex);
            NebulaChatLogger.processTextSecondary("Routes", "Failed to decode: invalid Base64");
            return null;
        }

        try {
            return ConfigShareDialog.applyWithDefaults(decodedBase64, 0, 2, null);
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to decompress route share payload", ex);
            NebulaChatLogger.processTextSecondary("Routes", "Failed to decompress: " + ex.getMessage());
            return null;
        }
    }

    private static List deserializeRoutesPayload(byte[] decompressed, boolean isMulti) {
        try {
            if (isMulti) {
                return (List) NebulaRuntime.getCBOR().decodeFromByteArray(
                    BuiltinSerializersKt.ListSerializer(RouteBase.COMPANION.createSerializerSecondary()),
                    decompressed
                );
            }
            RouteBase single = (RouteBase) NebulaRuntime.getCBOR().decodeFromByteArray(
                RouteBase.COMPANION.createSerializerSecondary(),
                decompressed
            );
            return CollectionsKt.listOf(single);
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to deserialize CBOR route share payload", ex);
            NebulaChatLogger.processTextSecondary("Routes", "Failed to parse route data: " + ex.getMessage());
            return null;
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionPrimary(Function0 action, Composer composer, int idx) {
        RouteShareDialogUi.renderExportSection(action, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionPrimary(List list, Function0 action, Composer composer, int idx) {
        RouteShareDialogUi.renderImportSection(list, action, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionPrimaryAlt(RowScope rowScope, SharingEntry sharingEntry, Composer composer, int idx) {
        RouteShareDialogUi.renderRouteRow(rowScope, sharingEntry, composer, idx);
    }

    public record RouteShareSummary(
        RouteBase route,
        String typeName,
        int waypointCount,
        String multiRoute,
        boolean replacesExisting
    ) {
        public RouteShareSummary(
            RouteBase routeBase,
            String typeName,
            int waypointCount,
            String multiRoute,
            boolean replacesExisting,
            int mask,
            DefaultConstructorMarker defaultMarker
        ) {
            if ((mask & 8) != 0) {
                multiRoute = null;
            }
            if ((mask & 16) != 0) {
                replacesExisting = false;
            }
            this(routeBase, typeName, waypointCount, multiRoute, replacesExisting);
        }

        public RouteShareSummary(RouteBase routeBase, String typeName, int waypointCount) {
            this(routeBase, typeName, waypointCount, null, false);
        }

        public RouteShareSummary(RouteBase routeBase, String typeName, int waypointCount, String multiRoute) {
            this(routeBase, typeName, waypointCount, multiRoute, false);
        }

        public RouteShareSummary(RouteBase routeBase, String typeName, int waypointCount, boolean replacesExisting) {
            this(routeBase, typeName, waypointCount, null, replacesExisting);
        }

        public RouteBase getRoute() {
            return this.route;
        }

        public String getTypeName() {
            return this.typeName;
        }

        public int getWaypointCount() {
            return this.waypointCount;
        }

        public String getMultiRoute() {
            return this.multiRoute;
        }

        public boolean isReplacesExisting() {
            return this.replacesExisting;
        }
    }
}
