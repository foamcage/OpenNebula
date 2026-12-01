package zip.nebula.client.feature.combat.crimson;

import java.util.Iterator;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
public final class FactionTravelHelper {


    public final MacroTravelSettings travelController;

    public Function0 actionCallback;

    public String label;


    public static final Unit handleFactionTravelHelper(FactionTravelHelper factionTravelHelper, BlockPathTarget blockPathTarget, PathfindingEngine.Settings settings) {
        factionTravelHelper.handlePathOptions(blockPathTarget, settings);
        return Unit.INSTANCE;
    }

    public final void handleBlockPos(BlockPos pos, PathfindingEngine.Settings settings) {
        this.actionCallback = null;
        this.label = null;
        if (this.hasFactionTravel() && !VolcanoStateTracker.INSTANCE.getREGION_BOUNDS().contains(WorldUtils.topCenterOf(pos))) {
            this.handleFactionTrip(pos, settings);
        } else {
            BlockPathTarget blockPathTarget = SpatialTargetFactory.fromBlockPos(pos);
            BlockPathTarget blockPathTarget2 = SpatialTargetFactory.fromBlockPos(FactionQuestData.INSTANCE.getDOJO_EXIT_POS());
            boolean flag = Objects.equals(pos, FactionQuestData.INSTANCE.getDOJO_ENTRANCE_POS());
            String str = "To " + pos.toShortString() + " from " + PlayerLocationFormatter.INSTANCE.getNoPlayer();
            if (this.shouldDojo() && flag) {
                NebulaChatLogger.logText("Faction Trip", str + ": on foot, inside the Dojo");
                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, blockPathTarget, null, settings, null, 10, null);
            } else if (this.shouldDojo()) {
                NebulaChatLogger.logText("Faction Trip", str + ": on foot to the Dojo's exit first");
                this.actionCallback = ((kotlin.jvm.functions.Function0) () -> FactionTravelHelper.handleFactionTravelHelper(this, blockPathTarget, settings));
                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, blockPathTarget2, null, PathfindingEngine.Settings.copyWithDefaults(settings, ((Runnable) () -> FactionTravelHelper.handleFactionTravelHelperNow(this)), null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131070, null), null, 10, null);
            } else if (flag) {
                NebulaChatLogger.logText("Faction Trip", str + ": to the Dojo's exit first, then on foot");
                this.handlePathOptions(blockPathTarget2, PathfindingEngine.Settings.copyWithDefaults(settings, ((Runnable) () -> FactionTravelHelper.handleFactionTripExtra(blockPathTarget, settings)), null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131070, null));
            } else {
                NebulaChatLogger.logText("Faction Trip", str + ": straight there");
                this.handlePathOptions(blockPathTarget, settings);
            }
        }
    }

    private void handleFactionTrip(BlockPos pos, PathfindingEngine.Settings settings) {
        NebulaChatLogger.logText("Faction Trip", "To " + pos.toShortString() + " from " + PlayerLocationFormatter.INSTANCE.getNoPlayer() + ": out of the crater by its rim first");
        this.actionCallback = ((kotlin.jvm.functions.Function0) () -> FactionTravelHelper.handleFactionTravelHelperAlt(this, pos, settings));
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(VolcanoStateTracker.INSTANCE.getANCHOR_POS()), VolcanoStateTracker.INSTANCE.getTravelModes(), PathfindingEngine.Settings.copyWithDefaults(settings, ((Runnable) () -> FactionTravelHelper.handleFactionTravelHelper(this)), ((kotlin.jvm.functions.Function1) str -> FactionTravelHelper.handleFactionTripAlt(this, (java.lang.String) str)), null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, PathfindingEngine.FallbackAction.FAIL, null, false, 114684, null), null, 8, null);
    }

    private boolean hasFactionTravel() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean flag;
        if (player != null) {
            LocalPlayer player2 = player;
            flag = VolcanoStateTracker.INSTANCE.getREGION_BOUNDS().contains(player2.position());
        } else {
            flag = false;
        }
        return flag;
    }

    public static final Unit handleFactionTripAlt(FactionTravelHelper factionTravelHelper, String str) {
        NebulaChatLogger.logText("Faction Trip", "Couldn't get out of the crater from " + PlayerLocationFormatter.INSTANCE.getNoPlayer() + ": " + str);
        factionTravelHelper.label = str;
        return Unit.INSTANCE;
    }

    public final void updateFactionTravel() {
        this.actionCallback = null;
    }

    private void handlePathOptions(SpatialTarget spatialTarget, PathfindingEngine.Settings settings) {
        Function0 action = () -> FactionTravelHelper.handleFactionTrip(spatialTarget, this, settings);
        if (!this.isFactionTravel()) {
            action.invoke();
        } else {
            NebulaChatLogger.logText("Faction Trip", "Next to an NPC, on foot until clear of it");
            this.actionCallback = action;
            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, PathfindingEngine.Settings.copyWithDefaults(settings, null, ((kotlin.jvm.functions.Function1) str -> FactionTravelHelper.handleFactionTravelHelper(this, (java.lang.String) str)), null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131069, null), null, 10, null);
        }
    }

    public static final Unit handleFactionTravelHelperAlt(FactionTravelHelper factionTravelHelper, BlockPos pos, PathfindingEngine.Settings settings) {
        factionTravelHelper.handleBlockPos(pos, settings);
        return Unit.INSTANCE;
    }

    public final String getLabel() {
        return this.label;
    }

    private boolean shouldDojo() {
        return SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT().contains("Dojo");
    }

    public static final Unit handleFactionTravelHelper(FactionTravelHelper factionTravelHelper, String str) {
        factionTravelHelper.handleFactionTrip("the walk away from the NPC failed: " + str);
        return Unit.INSTANCE;
    }

    public final void updateFactionTravelNow() {
        if (this.actionCallback != null && !this.shouldDojo() && !this.hasFactionTravel() && !this.isFactionTravel()) {
            this.handleFactionTrip("clear of the Dojo, the crater and NPCs");
        }
    }

    public static final void handleFactionTravelHelper(FactionTravelHelper factionTravelHelper) {
        factionTravelHelper.handleFactionTrip("at the crater's rim");
    }

    public FactionTravelHelper(MacroTravelSettings travelController2) {
        this.travelController = travelController2;
    }

    public static final void handleFactionTripExtra(BlockPathTarget blockPathTarget, PathfindingEngine.Settings settings) {
        NebulaChatLogger.logText("Faction Trip", "At the Dojo's exit, " + PlayerLocationFormatter.INSTANCE.getNoPlayer() + ", on foot to Master Tao");
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, blockPathTarget, null, settings, null, 10, null);
    }

    public static final Unit handleFactionTrip(SpatialTarget spatialTarget, FactionTravelHelper factionTravelHelper, PathfindingEngine.Settings settings) {
        NebulaChatLogger.logText("Faction Trip", "Travelling with the macro's travel modes from " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
        PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, spatialTarget, factionTravelHelper.travelController, settings, null, 8, null);
        return Unit.INSTANCE;
    }

    private boolean isFactionTravel() {
        boolean flag = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            Vec3 vec = player2.position();
            double value = player2.entityInteractionRange() + 1.5;
            AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, FactionTravelHelper.LivingEntityFilter.INSTANCE), new FactionTravelHelper.ConditionPredicate(vec, value));
            Iterator it = sequence2.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                LivingEntity livingEntity = (LivingEntity) obj;
                if (!Objects.equals(livingEntity, player2) && !(livingEntity instanceof ArmorStand) && (!(livingEntity instanceof Player) || (!MobHeadTextureUtil.matchesPlayerPrimary(livingEntity instanceof Player ? (Player) livingEntity : null)))) {
                    flag = true;
                    break;
                }
            }
            return flag;
        }
    }

    private void handleFactionTrip(String str) {
        if (this.actionCallback != null) {
            Function0 actionCallback2 = this.actionCallback;
            NebulaChatLogger.logText("Faction Trip", "Going on from " + PlayerLocationFormatter.INSTANCE.getNoPlayer() + ": " + str);
            this.actionCallback = null;
            actionCallback2.invoke();
        }
    }

    public static final void handleFactionTravelHelperNow(FactionTravelHelper factionTravelHelper) {
        factionTravelHelper.handleFactionTrip("at the Dojo's exit");
    }

    public static final class LivingEntityFilter implements Function1 {

        public static final FactionTravelHelper.LivingEntityFilter INSTANCE = new FactionTravelHelper.LivingEntityFilter();

        public final Boolean canEntityFilter(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canEntityFilter(obj);
        }
    }


    public static final class ConditionPredicate implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public ConditionPredicate(Vec3 targetPosition2, double threshold2) {
            this.targetPosition = targetPosition2;
            this.threshold = threshold2;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }
}
