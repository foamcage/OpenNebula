package zip.nebula.client.feature.misc;

import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.json.JsonArray;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.feature.qol.FairySoulMacroFeature;
import zip.nebula.client.feature.qol.fairysoul.FairySoulClickStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulDigStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulNodeCatalog;
import zip.nebula.client.feature.qol.fairysoul.FairySoulRotateStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulRouteStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulSkipReason;
import zip.nebula.client.feature.qol.fairysoul.FairySoulTollStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulWalkStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulWarpStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulWaypoint;

public abstract class FairySoulStep {
    private static final double DEFAULT_TRAVEL_RADIUS = 1.0;

    public static final FairySoulStep.Companion COMPANION = new FairySoulStep.Companion(null);
    @JvmField
    public static final int COMPOSE_STABILITY = 8;

    public final FairySoulSkipReason skipReason;

    public FairySoulStep(FairySoulSkipReason skipReason) {
        this.skipReason = skipReason;
    }

    public FairySoulStep(FairySoulSkipReason skipReason, int mask, DefaultConstructorMarker defaultMarker) {
        this((mask & 1) != 0 ? FairySoulSkipReason.UNREACHABLE : skipReason);
    }

    public FairySoulStep() {
        this(null, 1, null);
    }

    public final FairySoulSkipReason getStepType() {
        return this.skipReason;
    }

    public abstract FairySoulStep.StepStatus tickStep();

    public void cancelStep() {
    }

    public void onChatComponent(Component component) {
    }

    public static boolean isGuardActive() {
        return true;
    }

    public static final class Companion {
        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final FairySoulStep createFromConfig(FairySoulWaypoint waypoint, FairySoulNodeCatalog nodeCatalog) {
            try {
                JsonObject args = nodeCatalog.getArgs();
                return switch (nodeCatalog.getName()) {
                    case "aura_click" -> new FairySoulWarpStep(
                        waypoint,
                        this.readOptionalBoolean(args, "sneak"),
                        this.readOptionalBoolean(args, "left")
                    );
                    case "jump_click" -> new FairySoulClickStep(waypoint);
                    case "jump_forward" -> new FairySoulRotateStep(this.readRequiredFloat(args, "yaw"));
                    case "mine_blocks" -> this.createMineBlocksStep(waypoint, args);
                    case "pay_toll" -> new FairySoulTollStep(
                        this.readRequiredString(args, "npc"),
                        this.readBlockPos(args, "pos"),
                        this.readRequiredInt(args, "coins")
                    );
                    case "superboom_wall" -> new FairySoulMacroFeature.SuperboomTntAction(this.readBlockPos(args, "block"));
                    case "travel_to" -> this.createTravelToStep(args);
                    case "walk_to" -> new FairySoulWarpStep.FairySoulApproachStep(
                        this.readVec3(args, "target"),
                        this.readOptionalBoolean(args, "sneak"),
                        waypoint
                    );
                    case "warp" -> new FairySoulRouteStep(this.readRequiredString(args, "command"));
                    default -> null;
                };
            } catch (RuntimeException ex) {
                NebulaClient.INSTANCE.getLOGGER().debug("Failed to parse FairySoulStep config node '{}'", nodeCatalog.getName(), ex);
                return null;
            }
        }

        private FairySoulDigStep createMineBlocksStep(FairySoulWaypoint waypoint, JsonObject args) {
            BlockPos from = this.readBlockPos(args, "from");
            BlockPos to = this.readBlockPos(args, "to");
            List<String> blocks = args.containsKey("blocks") ? this.readStringList(args, "blocks") : CollectionsKt.emptyList();
            JsonElement powerElement = args.get("power");
            int power = powerElement != null ? JsonElementKt.getInt(JsonElementKt.getJsonPrimitive(powerElement)) : 0;
            return new FairySoulDigStep(from, to, blocks, waypoint, power);
        }

        private FairySoulWalkStep createTravelToStep(JsonObject args) {
            BlockPos pos = this.readBlockPos(args, "pos");
            JsonElement radiusElement = args.get("radius");
            double radius = radiusElement != null
                ? JsonElementKt.getDouble(JsonElementKt.getJsonPrimitive(radiusElement))
                : DEFAULT_TRAVEL_RADIUS;
            return new FairySoulWalkStep(pos, radius);
        }

        private boolean readOptionalBoolean(JsonObject args, String key) {
            JsonElement element = args.get(key);
            return element != null && JsonElementKt.getBoolean(JsonElementKt.getJsonPrimitive(element));
        }

        private String readRequiredString(JsonObject args, String key) {
            JsonElement element = (JsonElement) MapsKt.getValue(args, key);
            return JsonElementKt.getJsonPrimitive(element).getContent();
        }

        private int readRequiredInt(JsonObject args, String key) {
            JsonElement element = (JsonElement) MapsKt.getValue(args, key);
            return JsonElementKt.getInt(JsonElementKt.getJsonPrimitive(element));
        }

        private float readRequiredFloat(JsonObject args, String key) {
            JsonElement element = (JsonElement) MapsKt.getValue(args, key);
            return JsonElementKt.getFloat(JsonElementKt.getJsonPrimitive(element));
        }

        private Vec3 readVec3(JsonObject jsonObj, String key) {
            JsonArray jsonArray = JsonElementKt.getJsonArray((JsonElement) MapsKt.getValue(jsonObj, key));
            double x = JsonElementKt.getDouble(JsonElementKt.getJsonPrimitive(jsonArray.get(0)));
            double y = JsonElementKt.getDouble(JsonElementKt.getJsonPrimitive(jsonArray.get(1)));
            double z = JsonElementKt.getDouble(JsonElementKt.getJsonPrimitive(jsonArray.get(2)));
            return new Vec3(x, y, z);
        }

        private BlockPos readBlockPos(JsonObject jsonObj, String key) {
            JsonArray jsonArray = JsonElementKt.getJsonArray((JsonElement) MapsKt.getValue(jsonObj, key));
            int x = JsonElementKt.getInt(JsonElementKt.getJsonPrimitive(jsonArray.get(0)));
            int y = JsonElementKt.getInt(JsonElementKt.getJsonPrimitive(jsonArray.get(1)));
            int z = JsonElementKt.getInt(JsonElementKt.getJsonPrimitive(jsonArray.get(2)));
            return new BlockPos(x, y, z);
        }

        private List<String> readStringList(JsonObject jsonObj, String key) {
            JsonArray jsonArray = JsonElementKt.getJsonArray((JsonElement) MapsKt.getValue(jsonObj, key));
            List<String> values = new ArrayList<>(jsonArray.size());
            for (JsonElement element : jsonArray) {
                values.add(JsonElementKt.getJsonPrimitive(element).getContent());
            }
            return values;
        }
    }

    public enum StepStatus {
        RUNNING,
        DONE,
        RETRY,
        SKIP,
        CLICKED;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
