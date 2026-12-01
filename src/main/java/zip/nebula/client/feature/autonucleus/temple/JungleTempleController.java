package zip.nebula.client.feature.autonucleus.temple;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.combat.bal.BalBossFightTask;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.miningqol.MetalDetectorMacroFeature;
import zip.nebula.client.feature.miningqol.metaldetector.MetalDetectorMacroTask;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalAcquisitionState;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsConstants;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPedestalType;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPlacementTracker;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalMineStep;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.setup.NucleusAcquireItemStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusInteractionHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusItemHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusNpcTalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusPathWalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRetrieveItemStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusRunSettings;
import zip.nebula.client.feature.autonucleus.setup.NucleusSlotQueue;
import zip.nebula.client.feature.autonucleus.setup.NucleusTargetWalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointRole;
import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointSorter;
import zip.nebula.client.feature.autonucleus.setup.ZoneSpot;
public final class JungleTempleController {

    public static final JungleTempleController INSTANCE = new JungleTempleController();

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(1500, DurationUnit.MILLISECONDS);

    public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);

    public static final Regex MATCH_PATTERN = new Regex("^\\[NPC] (Keeper of \\w+): (?:Excellent! You have returned|You have already restored|You found all of the items!|You haven't collected the Jade Crystal yet!)");

    public static long timestamp;

    public static final HashSet trackedSet = new HashSet();

    public static boolean active;

    public static boolean secondaryActive;

    public static final HashSet secondaryTrackedSet = new HashSet();

    private boolean matchesText(String str) {
        return str.endsWith("The Goblin King's foul stench has dissipated!") || str.endsWith("Whew! That was a close one, better get out of here...");
    }

    public static final List resolveItems(Function1 callback) {
        return CollectionsKt.listOf(callback.invoke(false));
    }

    public static final String resolveText(String str) {
        return str.contains("This temple does not have the treasure you are seeking at this time.") ? "The temple stays locked while the Amethyst crystal is found, it opens again after a loot bundle." : null;
    }

    public static final List resolveJungleTemple(Function0 action, NucleusRunSettings nucleusRunSettings, Function0 action2) {
        return CollectionsKt.listOf(new JungleTempleController.Helper("Jungle Temple", ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveItemsExtra(action, nucleusRunSettings, action2))));
    }

    public final List resolveTimeoutDuration(NucleusRouteValidator nucleusRouteValidator, CrystalZoneState crystalZoneState, NucleusRunSettings nucleusRunSettings, boolean flag) {
        return switch(crystalZoneState.getZone()) {
            case KING_YOLKAR ->
                this.checkTimestamp() ? CollectionsKt.emptyList() : invokeWithDefaults(this, crystalZoneState, null, 2, null);
            case GOBLIN_QUEENS_DEN ->
                CollectionsKt.listOf(this.resolveEntry(crystalZoneState, nucleusRouteValidator.computeAutoNucleus(NucleusCrystalStage.KING_YOLKAR), nucleusRunSettings));
            case MINES_OF_DIVAN ->
                CollectionsKt.listOf(new NucleusTargetWalkStep("Mines of Divan", ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveItemsExtra(crystalZoneState, nucleusRunSettings))));
            case JUNGLE_TEMPLE ->
                CollectionsKt.listOf(this.resolveEntryAlt(crystalZoneState, nucleusRunSettings));
            case LOST_PRECURSOR_CITY ->
                this.resolveItemsAltAlt(crystalZoneState);
            case KHAZAD_DUM ->
                CollectionsKt.listOf(this.resolveEntryAlt(crystalZoneState, nucleusRunSettings, flag));
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    public static final BlockPos resolveBlockPos(CrystalZoneState crystalZoneState, Function0 action) {
        BlockPos spotPosition = crystalZoneState.getSpotPosition(NucleusWaypointRole.CRYSTAL);
        if (spotPosition == null) {
            spotPosition = (BlockPos) action.invoke();
        }
        return spotPosition;
    }

    public static List invokeWithDefaults(JungleTempleController jungleTempleController, CrystalZoneState crystalZoneState, MacroTravelSettings macroTravelSettings, int idx, Object obj) {
        if ((idx & 2) != 0) {
            macroTravelSettings = null;
        }
        return jungleTempleController.resolveItems(crystalZoneState, macroTravelSettings);
    }

    public static final BlockPos resolveBlockPosSecondary(CrystalZoneState crystalZoneState, Function0 action) {
        BlockPos spotPosition = crystalZoneState.getSpotPosition(NucleusWaypointRole.CRYSTAL);
        if (spotPosition == null) {
            spotPosition = (BlockPos) action.invoke();
        }
        return spotPosition;
    }

    private JungleTempleController.RetryingWalkStep resolveRetryingWalk(String str, NucleusItemHelper.EggKind eggKind, String str2, NucleusRunSettings nucleusRunSettings, Function0 action, Function0 action2) {
        return new JungleTempleController.RetryingWalkStep(str, action, ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveItemsAlt(nucleusRunSettings, action2, eggKind)), str2, ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveLeftAnother(eggKind, nucleusRunSettings)), secondaryTrackedSet);
    }

    public static final boolean matchesTrackedSet(CrystalPedestalType crystalPedestalType) {
        return trackedSet.contains(crystalPedestalType.getText());
    }

    public static final List resolveItems(boolean flag, NucleusRunSettings nucleusRunSettings, Function1 callback) {
        NucleusTaskStep[] nucleusTaskSteps = new NucleusTaskStep[] { flag ? new JungleTempleController.CheckingBalSpec() : null, nucleusRunSettings.getBalLoadout() > 0 ? new JungleTempleController.SwappingLoadoutState(nucleusRunSettings.getBalLoadout()) : null, new NucleusRetrieveItemStep("shortbow", nucleusRunSettings.getBowSlot(), ((kotlin.jvm.functions.Function1) stack -> JungleTempleController.shouldTimeoutDuration((ItemStack) stack))), nucleusRunSettings.isWitherCloak() ? new NucleusRetrieveItemStep("WITHER_CLOAK", "Wither Cloak Sword") : null, new JungleTempleController.KillingBalSpec(nucleusRunSettings), (NucleusTaskStep) callback.invoke(true), nucleusRunSettings.getMainLoadout() > 0 ? new JungleTempleController.SwappingLoadoutState(nucleusRunSettings.getMainLoadout()) : null };
        return CollectionsKt.listOfNotNull(nucleusTaskSteps);
    }

    private NucleusTaskStep resolveEntry(CrystalZoneState crystalZoneState, CrystalZoneState crystalZoneState2, NucleusRunSettings nucleusRunSettings) {
        Function0 action = () -> JungleTempleController.resolveBlockPosAuxiliary(crystalZoneState);
        Function0 action2 = () -> JungleTempleController.resolveEntry(action, crystalZoneState);
        return this.resolveRetryingWalk("Goblin Queen's Den", NucleusItemHelper.EggKind.EGG, "The King's Scent wore off.", nucleusRunSettings, ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveItemsExtra(action2)), ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveItemsAlt(crystalZoneState2, action2)));
    }

    public static final boolean isActive() {
        return active;
    }

    public static final long getTIMEOUT_DURATION() {
        return TIMEOUT_DURATION;
    }

    public static final BlockPos resolveBlockPos(CrystalZoneState crystalZoneState) {
        return crystalZoneState.getSpotPosition(NucleusWaypointRole.CENTER);
    }

    public static final JungleTempleController.GoblinQueenSpec resolveEntry(Function0 action, CrystalZoneState crystalZoneState) {
        return new JungleTempleController.GoblinQueenSpec(((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveCheckingKing(action, crystalZoneState)));
    }

    public static final String resolveKingScent() {
        return INSTANCE.checkTimestamp() ? null : "The King's Scent wore off.";
    }

    public static final BlockPos resolveBlockPosAlt(CrystalZoneState crystalZoneState, Function0 action) {
        BlockPos spotPosition = crystalZoneState.getSpotPosition(NucleusWaypointRole.CRYSTAL);
        if (spotPosition == null) {
            spotPosition = (BlockPos) action.invoke();
            spotPosition = spotPosition != null ? spotPosition.offset(CrystalHollowsConstants.getJUNGLE_TEMPLE_ENTITY_OFFSET()) : null;
        }
        return spotPosition;
    }

    public static final List resolveItemsAlt(CrystalZoneState crystalZoneState) {
        return INSTANCE.resolveItemsSecondary(crystalZoneState);
    }

    public static final String resolveLeftAnother(NucleusItemHelper.EggKind eggKind, NucleusRunSettings nucleusRunSettings) {
        String str = "No " + eggKind.getSecondaryText() + " left for another try.";
        return nucleusRunSettings.getMaxSupplyPrice() == null && SkyBlockMenuHelper.INSTANCE.resolveCount(eggKind.getText(), true) == 0 ? str : null;
    }

    public static final long getALT_TIMEOUT_DURATION() {
        return ALT_TIMEOUT_DURATION;
    }

    public static final boolean canHandleJungleTemple(JungleTempleController jungleTempleController, String str) {
        return jungleTempleController.matchesText(str);
    }

    private List resolveItems(CrystalZoneState crystalZoneState, MacroTravelSettings macroTravelSettings) {
        Function0 action = () -> JungleTempleController.resolveBlockPosFallback(crystalZoneState);
        NucleusTaskStep[] nucleusTaskSteps = new NucleusTaskStep[] { new NucleusPathWalkStep("King Yolkar", action, 3.0, macroTravelSettings), new NucleusRetrieveItemStep(NucleusItemHelper.EggKind.EGG.getText(), NucleusItemHelper.EggKind.EGG.getSecondaryText()), new NucleusNpcTalkStep("King Yolkar", action, ((kotlin.jvm.functions.Function0) JungleTempleController::shouldTempleReady), NucleusItemHelper.EggKind.EGG) };
        return CollectionsKt.listOf(nucleusTaskSteps);
    }

    public static final List resolveItemsAlt(NucleusRunSettings nucleusRunSettings, Function0 action, NucleusItemHelper.EggKind eggKind) {
        Double maxSupplyPrice = nucleusRunSettings.getMaxSupplyPrice();
        NucleusAcquireItemStep nucleusAcquireItemStep;
        if (maxSupplyPrice != null) {
            double value = maxSupplyPrice.doubleValue();
            nucleusAcquireItemStep = new NucleusAcquireItemStep(eggKind, value, nucleusRunSettings.getSupplyAmount());
        } else {
            nucleusAcquireItemStep = null;
        }
        return CollectionsKt.plus(CollectionsKt.listOfNotNull(nucleusAcquireItemStep), (Iterable) action.invoke());
    }

    private void clearState() {
        trackedSet.clear();
        active = false;
        secondaryActive = false;
        secondaryTrackedSet.clear();
    }

    public static final List resolveCheckingKing(Function0 action, CrystalZoneState crystalZoneState) {
        NucleusTaskStep[] nucleusTaskSteps = new NucleusTaskStep[] { new JungleTempleController.CallbackActionStep("Checking the King's Scent", ((kotlin.jvm.functions.Function0) JungleTempleController::resolveKingScent)), new NucleusPathWalkStep("the Goblin Queen's Den crystal", action, 12.0, AutoNucleusFeature.INSTANCE.getTravelConfig()), new NucleusCrystalMineStep("Amber", action, ((kotlin.jvm.functions.Function0) () -> JungleTempleController.canHandleAutoNucleus(crystalZoneState))) };
        return CollectionsKt.listOf(nucleusTaskSteps);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        timestamp = 0L;
        this.clearState();
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (str.contains("I'm covering you in my foul stench as we speak.")) {
            timestamp = System.currentTimeMillis();
            NebulaChatLogger.logText("Auto Nucleus", "King's Scent started");
        } else if (str.contains("You must hurry! Get to the Goblin Queen before my stench escapes you!") && !this.checkTimestamp()) {
            timestamp = System.currentTimeMillis();
            NebulaChatLogger.logText("Auto Nucleus", "King's Scent already on");
        } else if (this.matchesText(str)) {
            timestamp = 0L;
            NebulaChatLogger.logText("Auto Nucleus", "King's Scent gone: " + str);
        } else if (str.contains("A Jungle Key! I will open the door for you.") || str.contains("The door is open, go in!")) {
            active = true;
            NebulaChatLogger.logText("Auto Nucleus", "Temple door open: " + str);
        } else if (str.contains("You've brought me all of the components!") || str.contains("Wait a minute. This will work just fine.")) {
            secondaryActive = true;
            NebulaChatLogger.logText("Auto Nucleus", "Professor Robot took the apparatus");
        } else if (Objects.equals(str, "CRYSTAL NUCLEUS LOOT BUNDLE")) {
            NebulaChatLogger.logText("Auto Nucleus", "Loot bundle earned, forgetting the run");
            this.clearState();
        } else {
            MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
            if (match != null) {
                MatchResult match2 = match;
                trackedSet.add(match2.getGroupValues().get(1));
                NebulaChatLogger.logText("Auto Nucleus", match2.getGroupValues().get(1) + " restored, done: " + KotlinStdlib.joinToString(trackedSet, null, null, null, 0, null, null, 63));
            }
        }
    }

    public static final List resolveActive(Function0 action) {
        active = false;
        return (List) action.invoke();
    }

    public static final boolean canHandleAutoNucleus(CrystalZoneState crystalZoneState) {
        ZoneSpot zoneSpot = (ZoneSpot) crystalZoneState.getSpots().get(NucleusWaypointRole.CRYSTAL);
        return (zoneSpot != null) && (zoneSpot.isVerified());
    }

    public static final BlockPos resolveBlockPosExtra(Function1 callback, CrystalPedestalType crystalPedestalType) {
        return (BlockPos) callback.invoke(crystalPedestalType);
    }

    public final boolean getActiveComponent() {
        return active;
    }

    public static final boolean canHandleAutoNucleusSecondary(CrystalZoneState crystalZoneState) {
        return INSTANCE.canHandleAutoNucleusFallback(crystalZoneState);
    }

    public final BlockPos resolveBlockPosSecondary(CrystalZoneState crystalZoneState) {
        ZoneSpot zoneSpot = this.resolveEntry(crystalZoneState);
        return zoneSpot != null ? zoneSpot.getPos() : null;
    }

    public static final boolean shouldTempleReady() {
        return INSTANCE.checkTimestamp();
    }

    public static final BlockPos resolveBlockPosAlt(CrystalZoneState crystalZoneState) {
        return crystalZoneState.getSpotPosition(NucleusWaypointRole.NPC);
    }

    public static final BlockPos resolveBlockPosFallback(CrystalZoneState crystalZoneState) {
        return crystalZoneState.getSpotPosition(NucleusWaypointRole.NPC);
    }

    public final boolean isSecondaryActive() {
        return secondaryActive;
    }

    public static final boolean canHandleAutoNucleusAlt(CrystalZoneState crystalZoneState) {
        ZoneSpot zoneSpot = (ZoneSpot) crystalZoneState.getSpots().get(NucleusWaypointRole.CRYSTAL);
        return (zoneSpot != null) && (zoneSpot.isVerified());
    }

    public static final List resolveItemsAlt(CrystalZoneState crystalZoneState, Function0 action) {
        return CollectionsKt.plus(INSTANCE.resolveItems(crystalZoneState, AutoNucleusFeature.INSTANCE.getTravelConfig()), action.invoke());
    }

    public static final List resolveItemsExtra(Function0 action) {
        return CollectionsKt.listOf(action.invoke());
    }

    public static final BlockPos resolveBlockPosSecondaryAlt(Function1 callback, CrystalPedestalType crystalPedestalType) {
        return (BlockPos) callback.invoke(crystalPedestalType);
    }

    public static final BlockPos resolveBlockPosExtra(CrystalZoneState crystalZoneState) {
        return crystalZoneState.getSpotPosition(NucleusWaypointRole.CRYSTAL);
    }

    private List resolveItemsSecondary(CrystalZoneState crystalZoneState) {
        Function0 action = () -> JungleTempleController.resolveBlockPos(crystalZoneState);
        Function1 callback = crystalPedestalType -> JungleTempleController.resolveBlockPos(crystalZoneState, action, (CrystalPedestalType) crystalPedestalType);
        List list;
        if (this.canHandleAutoNucleusFallback(crystalZoneState)) {
            list = CollectionsKt.emptyList();
        } else {
            Iterable entries = CrystalPedestalType.getEntries();
            Collection list2 = new ArrayList();
            for (Object item : entries) {
                CrystalPedestalType crystalPedestalType2 = (CrystalPedestalType) item;
                if (!trackedSet.contains(crystalPedestalType2.getText())) {
                    list2.add(item);
                }
            }
            list = (List) list2;
        }
        List list3;
        BlockPos pos;
        label38: {
            list3 = list;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                pos = player.blockPosition();
                if (pos != null) {
                    break label38;
                }
            }
            pos = BlockPos.ZERO;
        }
        List list4 = NucleusWaypointSorter.resolveItems(list3, pos, callback);
        Iterable iterable = list4;
        Collection list5 = new ArrayList();
        for (Object item2 : iterable) {
            CrystalPedestalType crystalPedestalType3 = (CrystalPedestalType) item2;
            NucleusTaskStep[] nucleusTaskSteps = new NucleusTaskStep[] { new NucleusPathWalkStep(crystalPedestalType3.getText(), ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveBlockPosSecondaryAlt(callback, crystalPedestalType3)), 3.0, AutoNucleusFeature.INSTANCE.getTravelConfig()), new NucleusNpcTalkStep(crystalPedestalType3.getText(), ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveBlockPosExtra(callback, crystalPedestalType3)), ((kotlin.jvm.functions.Function0) () -> JungleTempleController.matchesTrackedSet(crystalPedestalType3)), crystalPedestalType3.getText() + " never spawned, this lobby can't do the Mines of Divan.") };
            Iterable iterable2 = CollectionsKt.listOf(nucleusTaskSteps);
            CollectionsKt.addAll(list5, iterable2);
        }
        List list6 = (List) list5;
        return CollectionsKt.plus(list6, new NucleusCrystalMineStep("Jade", ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveBlockPosSecondary(crystalZoneState, action))));
    }

    public static final BlockPos resolveBlockPosAuxiliary(CrystalZoneState crystalZoneState) {
        return crystalZoneState.getSpotPosition(NucleusWaypointRole.CRYSTAL);
    }

    public static final BlockPos resolveBlockPos(CrystalZoneState crystalZoneState, Function0 action, CrystalPedestalType crystalPedestalType) {
        BlockPos spotPosition = crystalZoneState.getSpotPosition(crystalPedestalType.getNpc());
        if (spotPosition == null) {
            spotPosition = (BlockPos) action.invoke();
            spotPosition = spotPosition != null ? spotPosition.subtract(crystalPedestalType.getOffset()) : null;
        }
        return spotPosition;
    }

    private NucleusTaskStep resolveEntryAlt(CrystalZoneState crystalZoneState, NucleusRunSettings nucleusRunSettings) {
        Function0 action = () -> JungleTempleController.resolveBlockPosAlt(crystalZoneState);
        Function0 action2 = () -> JungleTempleController.resolveBlockPosAlt(crystalZoneState, action);
        Function0 action3 = () -> JungleTempleController.resolveJungleTemple(action, nucleusRunSettings, action2);
        return this.resolveRetryingWalk("Jungle Temple", NucleusItemHelper.EggKind.KEY, "Fell in the temple lava.", nucleusRunSettings, action3, ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveActive(action3)));
    }

    public final ZoneSpot resolveEntry(CrystalZoneState crystalZoneState) {
        ZoneSpot zoneSpot = (ZoneSpot) crystalZoneState.getSpots().get(NucleusWaypointRole.CENTER);
        if (zoneSpot == null) {
            Iterator it = crystalZoneState.getZone().getItems().iterator();
            zoneSpot = null;
            while (it.hasNext()) {
                NucleusWaypointRole nucleusWaypointRole = (NucleusWaypointRole) it.next();
                ZoneSpot zoneSpot2 = (ZoneSpot) crystalZoneState.getSpots().get(nucleusWaypointRole);
                if (zoneSpot2 != null) {
                    zoneSpot = zoneSpot2;
                    break;
                }
            }
        }
        return zoneSpot;
    }

    private List resolveItemsAltAlt(CrystalZoneState crystalZoneState) {
        Function0 action = () -> JungleTempleController.resolveBlockPosExtended(crystalZoneState);
        NucleusTaskStep[] nucleusTaskSteps = new NucleusTaskStep[] { new NucleusPathWalkStep("Professor Robot", action, 3.0, null, 8, null), new NucleusRetrieveItemStep(NucleusItemHelper.EggKind.APPARATUS.getText(), NucleusItemHelper.EggKind.APPARATUS.getSecondaryText()), new NucleusNpcTalkStep("Professor Robot", action, ((kotlin.jvm.functions.Function0) JungleTempleController::getSecondaryActiveComponent), NucleusItemHelper.EggKind.APPARATUS) };
        List list = CollectionsKt.listOf(nucleusTaskSteps);
        return CollectionsKt.plus(secondaryActive ? CollectionsKt.emptyList() : list, new NucleusCrystalMineStep("Sapphire", ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveBlockPos(crystalZoneState, action)), 24));
    }

    public static List invokeWithDefaults(JungleTempleController jungleTempleController, NucleusRouteValidator nucleusRouteValidator, CrystalZoneState crystalZoneState, NucleusRunSettings nucleusRunSettings, boolean flag, int idx, Object obj) {
        if ((idx & 8) != 0) {
            flag = false;
        }
        return jungleTempleController.resolveTimeoutDuration(nucleusRouteValidator, crystalZoneState, nucleusRunSettings, flag);
    }

    public static final BlockPos resolveBlockPosExtended(CrystalZoneState crystalZoneState) {
        return crystalZoneState.getSpotPosition(NucleusWaypointRole.NPC);
    }

    public static final List resolveItemsExtra(Function0 action, NucleusRunSettings nucleusRunSettings, Function0 action2) {
        NucleusTaskStep[] nucleusTaskSteps = new NucleusTaskStep[] { new NucleusPathWalkStep("the Kalhuiki Door Guardian", action, 3.0, null, 8, null), new NucleusRetrieveItemStep(NucleusItemHelper.EggKind.KEY.getText(), NucleusItemHelper.EggKind.KEY.getSecondaryText()), new NucleusNpcTalkStep("Kalhuiki Door Guardian", action, ((kotlin.jvm.functions.Function0) JungleTempleController::isActive), NucleusItemHelper.EggKind.KEY, ((kotlin.jvm.functions.Function1) str -> JungleTempleController.resolveText((java.lang.String) str))) };
        List list = CollectionsKt.listOf(nucleusTaskSteps);
        List list2 = nucleusRunSettings.isTempleSkip() && !TempleSkipController.INSTANCE.isActive() ? CollectionsKt.listOf(new JungleTempleController.TempleSkipSpec(action)) : CollectionsKt.emptyList();
        return CollectionsKt.plus(CollectionsKt.plus(active ? CollectionsKt.emptyList() : list, list2), new JungleTempleController.JungleTempleState(action2));
    }

    public final long getTimestamp() {
        return timestamp;
    }

    public final boolean checkTimestamp() {
        return timestamp != 0L && System.currentTimeMillis() - timestamp < 1200000L;
    }

    public static final boolean shouldTimeoutDuration(ItemStack stack) {
        return ShortbowEtherwarpSolver.COMPANION.isShortbow(stack);
    }

    private boolean canHandleAutoNucleusFallback(CrystalZoneState crystalZoneState) {
        boolean flag = false;
        Object obj = null;
        BlockPos spotPosition = crystalZoneState.getSpotPosition(NucleusWaypointRole.CRYSTAL);
        if (spotPosition == null) {
            spotPosition = crystalZoneState.getSpotPosition(NucleusWaypointRole.CENTER);
            if (spotPosition == null) {
                return false;
            }
        }
        BlockPos pos = spotPosition;
        AABB bounds = new AABB(pos).inflate(12.0);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(sequence, JungleTempleController.ActionCallback.INSTANCE);
        Iterator it = sequence2.iterator();
        flag = false;
        while (it.hasNext()) {
            label38: {
                Object item = it.next();
                ArmorStand armorStand = (ArmorStand) item;
                Component customName = armorStand.getCustomName();
                if (customName != null) {
                    String text = customName.getString();
                    if (text != null) {
                        String str = NebulaRuntime.parseTextSecondary(text);
                        if (str != null) {
                            obj = StringsKt.trim(str).toString();
                            break label38;
                        }
                    }
                }
                obj = null;
            }
            if (Objects.equals(obj, "Jade Crystal")) {
                flag = true;
                break;
            }
        }
        return flag;
    }

    public static final List resolveItemsExtra(CrystalZoneState crystalZoneState, NucleusRunSettings nucleusRunSettings) {
        return INSTANCE.resolveDwarvenMetal(crystalZoneState, nucleusRunSettings);
    }

    private List resolveDwarvenMetal(CrystalZoneState crystalZoneState, NucleusRunSettings nucleusRunSettings) {
        NucleusTaskStep[] nucleusTaskSteps = new NucleusTaskStep[] { new NucleusRetrieveItemStep("DWARVEN_METAL_DETECTOR", "Metal Detector"), null };
        nucleusTaskSteps[1] = new JungleTempleController.HuntingKeepersSpec(((kotlin.jvm.functions.Function0) () -> JungleTempleController.canHandleAutoNucleusSecondary(crystalZoneState)));
        List list = CollectionsKt.listOf(nucleusTaskSteps);
        return CollectionsKt.plus(nucleusRunSettings.isHuntTools() && !NucleusItemHelper.INSTANCE.getItems().isEmpty() && !this.canHandleAutoNucleusFallback(crystalZoneState) ? list : CollectionsKt.emptyList(), new NucleusTargetWalkStep("The keepers", ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveItemsAlt(crystalZoneState))));
    }

    public static final NucleusCrystalMineStep resolveTopaz(CrystalZoneState crystalZoneState, boolean flag) {
        return new NucleusCrystalMineStep("Topaz", ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveBlockPosExtra(crystalZoneState)), ((kotlin.jvm.functions.Function0) () -> JungleTempleController.canHandleAutoNucleusAlt(crystalZoneState)), 16, flag);
    }

    public static final boolean getSecondaryActiveComponent() {
        return secondaryActive;
    }

    public final HashSet getTrackedSet() {
        return trackedSet;
    }

    private NucleusTaskStep resolveEntryAlt(CrystalZoneState crystalZoneState, NucleusRunSettings nucleusRunSettings, boolean flag) {
        Function1 callback = boolVal -> JungleTempleController.resolveTopaz(crystalZoneState, ((java.lang.Boolean) boolVal).booleanValue());
        return new JungleTempleController.RetryingWalkStep("Khazad-d\u00fbm", ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveItems(callback)), ((kotlin.jvm.functions.Function0) () -> JungleTempleController.resolveItems(flag, nucleusRunSettings, callback)), "The crystal isn't earned yet.");
    }

    public static final class HuntingKeepersSpec extends NucleusTaskStep {

        public final Function0 callback;

        public HuntingKeepersSpec(Function0 callback2) {
            super("Hunting the keepers' tools");
            this.callback = callback2;
        }

        @Override
        public String getStatusLabel() {
            return MetalDetectorMacroTask.INSTANCE.getText();
        }

        @Override
        public void tickStep() {
            if (!NucleusItemHelper.INSTANCE.getItems().isEmpty() && !(Boolean) this.callback.invoke()) {
                MetalDetectorMacroTask.INSTANCE.handleResultNow(Unit.INSTANCE, new MetalDetectorMacroTask.Settings(AutoNucleusFeature.INSTANCE.getTravelConfig(), MetalDetectorMacroFeature.INSTANCE.getRotationSpeed().doubleValue(), ((kotlin.jvm.functions.Function1) str -> JungleTempleController.HuntingKeepersSpec.resolveEntry(this, (java.lang.String) str))));
            } else {
                this.completeStep();
            }
        }

        @Override
        public void onStepStop() {
            MetalDetectorMacroTask.INSTANCE.stopIfRunning();
        }

        public static final Unit resolveEntry(JungleTempleController.HuntingKeepersSpec huntingKeepersSpec, String str) {
            huntingKeepersSpec.failStep(str);
            return Unit.INSTANCE;
        }
    }

    public static class Helper extends NucleusTargetWalkStep {

        public Helper(String str, Function0 action) {
            super(str, action);
        }

        @Override
        public void tickStep() {
            FailsafeWarpDetector.INSTANCE.setCooldownTimer(1000L);
            super.tickStep();
        }
    }

    public static final class ArrowsFlyState {

        public final String text;

        public final HashMap lookupMap;

        public final HashSet trackedSet;

        public Vec3 position;

        public long timestamp;

        public long secondaryTimestamp;

        public long altTimestamp;

        public long fallbackTimestamp;

        public ArrowsFlyState(String text2) {
            this.text = text2;
            this.lookupMap = new HashMap();
            this.trackedSet = new HashSet();
            this.secondaryTimestamp = 2535L;
        }

        public final void updatePosition(LocalPlayer player) {
            Level level = player.level();
            long nowMs = System.currentTimeMillis();
            if (!(this.position != null) || (!this.position.closerThan(player.position(), 6.0))) {
                this.position = player.position();
                int count = this.lookupMap.size();
                BlockPos pos = player.blockPosition();
                for (BlockPos pos2 : BlockPos.betweenClosed(pos.offset(-20, -6, -20), pos.offset(20, 6, 20))) {
                    BlockState blockState = level.getBlockState(pos2);
                    if (blockState.is(Blocks.DISPENSER) && ((Direction) blockState.getValue(DispenserBlock.FACING)).getAxis().isHorizontal()) {
                        updateLookupMap(this, level, pos2.immutable(), (Direction) blockState.getValue(DispenserBlock.FACING));
                    }
                }
                if (this.lookupMap.size() != count) {
                    NebulaChatLogger.logText(this.text, "Arrows fly " + this.lookupMap.size() + " ways around " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos));
                }
            }
            AABB bounds = player.getBoundingBox().inflate(24.0);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            int idx = 0;
            for (Projectile projectile : ((Iterable<Projectile>)(KotlinResultUtils.iterable(SequencesKt.filter(sequence, JungleTempleController.ArrowsFlyState.ActionCallback.INSTANCE))))) {
                Vec3 deltaMovement = projectile.getDeltaMovement();
                if (Objects.equals(projectile.getType(), EntityTypes.ARROW) && !Objects.equals(projectile.getOwner(), player) && this.trackedSet.add(projectile.getId()) && !(deltaMovement.horizontalDistance() < 0.5)) {
                    Direction approximateNearest = Direction.getApproximateNearest(deltaMovement.x, 0.0, deltaMovement.z);
                    updateLookupMap(this, level, BlockPos.containing(projectile.position()).relative(approximateNearest.getOpposite()), approximateNearest);
                    if (nowMs - this.timestamp >= 500L) {
                        idx = MathKt.roundToInt((double) (nowMs - this.timestamp) / (double) this.secondaryTimestamp);
                        if (((1 <= idx) && (idx < 9)) && Math.abs((nowMs - this.timestamp) / (long) idx - 2535L) < 150L) {
                            this.secondaryTimestamp = (nowMs - this.timestamp) / (long) idx;
                        }
                        String text2 = this.text;
                        String str = this.timestamp == 0L ? "" : " " + (nowMs - this.timestamp) + " ms after the last ones";
                        long secondaryTimestamp2 = this.secondaryTimestamp;
                        String text4 = canHandleLocalPlayer(player, this, player.position()) ? "in their way" : "out of it";
                        String text5 = PowderMacroLogger.INSTANCE.resolveText(player.position());
                        String text6 = text4;
                        long val = secondaryTimestamp2;
                        String text7 = str;
                        NebulaChatLogger.logText(text2, "Arrows shot" + text7 + ", a volley every " + val + " ms, the player " + text6 + " at " + text5);
                        this.timestamp = nowMs;
                    }
                }
            }
            PathResult walkRoute = PathfindingEngine.INSTANCE.getWalkRoute();
            if (walkRoute != null && PathfindingEngine.INSTANCE.hasPathfindingEngine() && player.onGround() && !PathfindingEngine.INSTANCE.shouldPathfindingEngineSafe() && nowMs >= this.fallbackTimestamp && !canHandleLocalPlayer(player, this, player.position())) {
                List keynodes = walkRoute.getKeynodes();
                boolean[] flags = walkRoute.computeCornerCutMask();
                ArrayList list = new ArrayList();
                Vec3 vec = player.position();
                int index = 0;
                index = PathfindingEngine.INSTANCE.getPathfindingEngineNow();
                for (boolean flag = ((1 <= index) && (index <= CollectionsKt.getLastIndex(keynodes))) && canHandleItems(keynodes, flags, index - 1) && ((KeyNode) keynodes.get(index - 1)).createPosition().closerThan(vec, 1.5); index <= CollectionsKt.getLastIndex(keynodes) && list.size() < 24; vec = ((JungleTempleController.ArrowsFlyState.PositionState) CollectionsKt.last(list)).getSecondaryPosition()) {
                    Iterable jumps = walkRoute.getJumps();
                    Iterator it = jumps.iterator();
                    Object obj;
                    obj = null;
                    while (it.hasNext()) {
                        Object item = it.next();
                        RouteJump routeJump = (RouteJump) item;
                        if (routeJump.getLaunch() < index && index <= routeJump.getLanding()) {
                            obj = item;
                            break;
                        }
                    }
                    RouteJump routeJump2 = (RouteJump) obj;
                    if (routeJump2 != null) {
                        obj = !list.isEmpty() || !(vec.distanceToSqr(routeJump2.getJump().getLandingFeet()) < vec.distanceToSqr(routeJump2.getJump().getTakeoff())) ? routeJump2 : null;
                    } else {
                        obj = null;
                    }
                    RouteJump routeJump3 = (RouteJump) obj;
                    if (routeJump3 == null) {
                        list.add(new JungleTempleController.ArrowsFlyState.PositionState(vec, ((KeyNode) keynodes.get(index)).createPosition(), null, canHandleItems(keynodes, flags, index), flag));
                        flag = canHandleItems(keynodes, flags, index);
                        index++;
                    } else {
                        list.add(new JungleTempleController.ArrowsFlyState.PositionState(vec, routeJump3.getJump().getTakeoff(), null, canHandleItems(keynodes, flags, routeJump3.getLaunch()), flag));
                        list.add(new JungleTempleController.ArrowsFlyState.PositionState(routeJump3.getJump().getTakeoff(), routeJump3.getJump().getLandingFeet(), routeJump3.getJump().getAirTicks(), false, false));
                        flag = canHandleItems(keynodes, flags, routeJump3.getLanding());
                        index = routeJump3.getLanding() + 1;
                    }
                }
                if (list.isEmpty()) {
                    this.updateAltTimestamp();
                } else {
                    double value = 0.0;
                    double value2 = 0.0;
                    double value3 = 0.0;
                    Double value4 = null;
                    Double value5 = null;
                    double value6 = 0.0;
                    Double value7 = null;
                    label362: for (JungleTempleController.ArrowsFlyState.PositionState positionState : ((Iterable<JungleTempleController.ArrowsFlyState.PositionState>)(list))) {
                        double distance = positionState.getPosition().distanceTo(positionState.getSecondaryPosition());
                        Integer count2 = positionState.getCount();
                        double value8 = count2 != null ? (double) count2.intValue() : distance / 0.33;
                        count2 = positionState.getCount();
                        double value9 = count2 != null ? (double) count2.intValue() : distance / 0.25;
                        int index2 = RangesKt.coerceAtLeast((int) Math.ceil(distance / 0.25), 1);
                        int index3 = 0;
                        for (; index3 <= index2; index3++) {
                                double value10 = (double) index3 / (double) index2;
                                boolean matched = canHandleLocalPlayer(player, this, positionState.getPosition().lerp(positionState.getSecondaryPosition(), value10));
                                boolean matched2 = !matched && positionState.getCount() == null && (positionState.isEnabled() || index3 == 0 && positionState.isSecondaryEnabled());
                                if (value5 == null && matched) {
                                    value5 = value2 + value10 * value8;
                                    value6 = value + value10 * distance;
                                } else if (value5 == null && matched2) {
                                    value4 = value + value10 * distance;
                                } else if (value5 != null && matched2) {
                                    value7 = value3 + value10 * value9;
                                    break label362;
                                }
                                                        }
                        value += distance;
                        value2 += value8;
                        value3 += value9;
                    }
                    if (value5 == null) {
                        this.updateAltTimestamp();
                    } else {
                        int index4 = player.getDeltaMovement().horizontalDistance() < 0.05 ? 5 : 0;
                        long val2 = (long) ((value5 + (double) index4) * (double) 50);
                        long val3 = (long) (((value7 != null ? value7 : value3) + (double) index4) * (double) 50);
                        boolean matched3 = this.timestamp != 0L && nowMs - this.timestamp < (long) 8 * this.secondaryTimestamp;
                        long val4 = (nowMs - this.timestamp) % this.secondaryTimestamp;
                        boolean matched4 = matched3 && val4 + val2 >= 600L && (val4 + val3 <= this.secondaryTimestamp - 250L || val4 + val2 < 900L);
                        if (!matched4 && (this.altTimestamp == 0L || nowMs - this.altTimestamp <= (matched3 ? 6000L : 3000L))) {
                            if (this.altTimestamp == 0L) {
                                if (!((JungleTempleController.ArrowsFlyState.PositionState) CollectionsKt.first(list)).isEnabled() && !((JungleTempleController.ArrowsFlyState.PositionState) CollectionsKt.first(list)).isSecondaryEnabled() || value4 == null || value4 > 4.5 || value6 < 0.75) {
                                    return;
                                }
                                this.altTimestamp = nowMs;
                                PathfindingEngine.INSTANCE.setPathfindingEngine(DurationKt.toDuration(7000L, DurationUnit.MILLISECONDS));
                                String text3 = this.text;
                                String text8 = PowderMacroLogger.INSTANCE.resolveText(player.position());
                                String text9 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value6, 0, 1, null);
                                String text10 = matched3 ? val4 + " ms behind a volley" : "no volley seen yet";
                                String text11 = text9;
                                String text12 = text8;
                                NebulaChatLogger.logText(text3, "Waiting at " + text12 + " for the arrows " + text11 + " blocks ahead, " + text10 + ", " + val3 + " ms through their way");
                            }
                            MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, false, true, false, 95, null);
                        } else {
                            if (this.altTimestamp != 0L) {
                                this.fallbackTimestamp = nowMs + val3 + 500L;
                                long val5 = nowMs - this.altTimestamp;
                                String text13 = matched3 ? val4 + " ms behind a volley" : "with no volley seen";
                                long val6 = val5;
                                NebulaChatLogger.logText(this.text, "Going on after " + val6 + " ms, " + text13 + ", " + val2 + " ms to the arrows' way and " + val3 + " ms through it");
                            }
                            this.updateAltTimestamp();
                        }
                    }
                }
            } else {
                this.updateAltTimestamp();
            }
        }

        public final void updateAltTimestamp() {
            if (this.altTimestamp != 0L) {
                this.altTimestamp = 0L;
                PathfindingEngine.INSTANCE.setPathfindingEngine(KotlinStdlib.durationZero());
                MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, false, null, 95, null);
            }
        }

        private static final void updateLookupMap(JungleTempleController.ArrowsFlyState arrowsFlyState, Level level, BlockPos pos2, Direction direction) {
            if (!arrowsFlyState.lookupMap.containsKey(pos2)) {
                List list = SequencesKt.toList(SequencesKt.takeWhile(SequencesKt.take(SequencesKt.generateSequence(pos2.relative(direction), ((kotlin.jvm.functions.Function1) pos -> JungleTempleController.ArrowsFlyState.resolveBlockPos(direction, (BlockPos) pos))), 16), ((kotlin.jvm.functions.Function1) pos -> JungleTempleController.ArrowsFlyState.canHandleLevel(level, (BlockPos) pos))));
                if (!list.isEmpty()) {
                    arrowsFlyState.lookupMap.put(pos2, AABB.encapsulatingFullBlocks((BlockPos) CollectionsKt.first(list), (BlockPos) CollectionsKt.last(list)).inflate(0.5).expandTowards(0.0, -1.5, 0.0));
                }
            }
        }

        private static final boolean canHandleLocalPlayer(LocalPlayer player, JungleTempleController.ArrowsFlyState arrowsFlyState, Vec3 vec) {
            AABB bounds = player.getBoundingBox().move(vec.subtract(player.position()));
            Iterable values = arrowsFlyState.lookupMap.values();
            AABB bounds2 = bounds;
            boolean flag;
            if (values instanceof Collection && ((Collection) values).isEmpty()) {
                flag = false;
            } else {
                Iterator it = values.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    AABB bounds3 = (AABB) obj;
                    if (bounds2.intersects(bounds3)) {
                        flag = true;
                        break;
                    }
                }
            }
            return flag;
        }

        private static final boolean canHandleItems(List list, boolean[] flags, int idx) {
            return idx == CollectionsKt.getLastIndex(list) || flags[idx];
        }

        public static final BlockPos resolveBlockPos(Direction direction, BlockPos pos) {
            return pos.relative(direction);
        }

        public static final boolean canHandleLevel(Level level, BlockPos pos) {
            return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
        }

        public static final class PositionState {

            public final Vec3 position;

            public final Vec3 secondaryPosition;

            public final Integer count;

            public final boolean enabled;

            public final boolean secondaryEnabled;

            public PositionState(Vec3 position2, Vec3 secondaryPosition2, Integer count2, boolean enabled2, boolean secondaryEnabled2) {
                this.position = position2;
                this.secondaryPosition = secondaryPosition2;
                this.count = count2;
                this.enabled = enabled2;
                this.secondaryEnabled = secondaryEnabled2;
            }

            public final Vec3 getPosition() {
                return this.position;
            }

            public final Vec3 getSecondaryPosition() {
                return this.secondaryPosition;
            }

            public final Integer getCount() {
                return this.count;
            }

            public final boolean isEnabled() {
                return this.enabled;
            }

            public final boolean isSecondaryEnabled() {
                return this.secondaryEnabled;
            }
        }

        public static final class ActionCallback implements Function1 {

            public static final JungleTempleController.ArrowsFlyState.ActionCallback INSTANCE = new JungleTempleController.ArrowsFlyState.ActionCallback();

            public final Boolean resolveFlag(Object obj) {
                return obj instanceof Projectile;
            }

            @Override
            public Object invoke(Object obj) {
                return this.resolveFlag(obj);
            }
        }
    }

    public static final class GoblinQueenSpec extends JungleTempleController.Helper {

        public GoblinQueenSpec(Function0 action) {
            super("Goblin Queen's Den", action);
        }

        @Override
        public void onChatMessage(String str) {
            if (JungleTempleController.canHandleJungleTemple(JungleTempleController.INSTANCE, str) && CrystalPlacementTracker.INSTANCE.computeSecondaryEntries("Amber") == CrystalAcquisitionState.NOT_FOUND) {
                this.failStep("The King's Scent wore off.");
            } else {
                super.onChatMessage(str);
            }
        }
    }

    public static final class JungleTempleState extends NucleusTargetWalkStep {

        public Vec3 position;

        public final JungleTempleController.ArrowsFlyState entry = new JungleTempleController.ArrowsFlyState(this.getStepName());

        public JungleTempleState(Function0 action) {
            super("Jungle Temple", ((kotlin.jvm.functions.Function0) () -> JungleTempleController.JungleTempleState.resolveAmethyst(action)));
        }

        @Override
        public void onStepStart() {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            this.position = player != null ? player.position() : null;
            super.onStepStart();
        }

        @Override
        public void tickStep() {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                double value = this.position != null ? this.position.distanceTo(player2.position()) : 0.0;
                this.position = player2.position();
                if (value > 10.0) {
                    this.failStep("Fell in the temple lava.");
                } else {
                    this.entry.updatePosition(player2);
                    super.tickStep();
                }
            }
        }

        @Override
        public void onStepStop() {
            this.entry.updateAltTimestamp();
            super.onStepStop();
        }

        public static final List resolveAmethyst(Function0 action) {
            return CollectionsKt.listOf(new NucleusCrystalMineStep("Amethyst", action, true));
        }
    }

    public static final class TempleSkipSpec extends NucleusTargetWalkStep {

        public TempleSkipSpec(Function0 action) {
            super("Temple Skip", ((kotlin.jvm.functions.Function0) () -> JungleTempleController.TempleSkipSpec.resolveItems(action)));
        }

        @Override
        public void onStepStart() {
            TempleSkipController.INSTANCE.setSecondaryActive(true);
            this.getTargetNavigator().processItems((List) this.getTargetsProvider().invoke(), ((kotlin.jvm.functions.Function0) () -> JungleTempleController.TempleSkipSpec.resolveEntry(this)), ((kotlin.jvm.functions.Function1) str -> JungleTempleController.TempleSkipSpec.resolveEntry(this, (java.lang.String) str)));
        }

        @Override
        public void onStepStop() {
            TempleSkipController.INSTANCE.setSecondaryActive(false);
            super.onStepStop();
        }

        public static final List resolveItems(Function0 action) {
            return TempleSkipController.INSTANCE.resolveItems(action, AutoNucleusFeature.INSTANCE.getTravelConfig());
        }

        public static final Unit resolveEntry(JungleTempleController.TempleSkipSpec templeSkipSpec) {
            templeSkipSpec.completeStep();
            return Unit.INSTANCE;
        }

        public static final Unit resolveEntry(JungleTempleController.TempleSkipSpec templeSkipSpec, String str) {
            NucleusInteractionHelper.setIsInteractionActive(false);
            TempleSkipController.INSTANCE.setActive(true);
            NebulaChatLogger.processTextPrimary("Auto Nucleus", "The Temple Skip can't be set up in this lobby, running the parkour instead. " + str);
            NucleusSlotQueue.INSTANCE.setText("Temple Skip failed: " + str);
            templeSkipSpec.completeStep();
            return Unit.INSTANCE;
        }
    }

    public static final class ActionCallback implements Function1 {

        public static final JungleTempleController.ActionCallback INSTANCE = new JungleTempleController.ActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class CheckingBalSpec extends NucleusTaskStep {

        public int count;

        public CheckingBalSpec() {
            super("Checking on Bal");
        }

        @Override
        public void tickStep() {
            Long bossFightNow = BalBossFightTask.INSTANCE.getBossFightNow();
            int bossFight = BalBossFightTask.INSTANCE.getBossFight();
            if (bossFightNow != null) {
                if (bossFightNow > 15000L) {
                    this.updateBalAway("it rises in " + bossFightNow / (long) 1000 + "s");
                } else {
                    this.completeStep();
                }
            } else if (bossFight < 10) {
                this.updateBalAway("it's under the lava and its spawn line hasn't come");
            } else if (bossFight >= 26) {
                this.completeStep();
            } else if (this.count == 0) {
                this.count = bossFight;
            } else if (bossFight > this.count) {
                this.completeStep();
            } else if (bossFight < this.count) {
                this.updateBalAway("it's sinking");
            } else if (KotlinStdlib.durationCompare(this.getElapsedDuration(), JungleTempleController.getTIMEOUT_DURATION()) > 0) {
                this.completeStep();
            }
        }

        private void updateBalAway(String str) {
            NebulaChatLogger.logText(this.getStepName(), "Bal is away (" + str + "), the run goes on and comes back for it");
            this.failStep("Bal isn't up yet.");
        }

        @Override
        public String describeProgress() {
            int bossFight = BalBossFightTask.INSTANCE.getBossFight();
            int count2 = this.count;
            Long bossFightNow = BalBossFightTask.INSTANCE.getBossFightNow();
            int idx = count2;
            int index = bossFight;
            return "biggest cube " + index + ", first seen " + idx + ", rises in " + bossFightNow;
        }
    }

    public static final class SwappingLoadoutState extends NucleusTaskStep {

        public final int count;

        @JvmField
        public static final int secondaryCount = NucleusTaskStep.COUNT;

        public SwappingLoadoutState(int count2) {
            super("Swapping to loadout " + count2);
            this.count = count2;
        }

        @Override
        public void onStepStart() {
            LoadoutSwapperTask.INSTANCE.applyCountPrimary(this.count, new LoadoutSwapperTask.LoadoutSettings(((kotlin.jvm.functions.Function0) () -> JungleTempleController.SwappingLoadoutState.resolveEntry(this)), ((kotlin.jvm.functions.Function0) () -> JungleTempleController.SwappingLoadoutState.loadData(this))));
        }

        @Override
        public void tickStep() {
            if (KotlinStdlib.durationCompare(this.getElapsedDuration(), JungleTempleController.getALT_TIMEOUT_DURATION()) > 0) {
                this.failStep("Couldn't swap to loadout " + this.count + " in time.");
            }
        }

        @Override
        public String describeProgress() {
            return "swapper running " + LoadoutSwapperTask.INSTANCE.isRunning();
        }

        @Override
        public void onStepStop() {
            LoadoutSwapperTask.INSTANCE.stopIfRunning();
        }

        public static final Unit resolveEntry(JungleTempleController.SwappingLoadoutState swappingLoadoutState) {
            swappingLoadoutState.completeStep();
            return Unit.INSTANCE;
        }

        public static final Unit loadData(JungleTempleController.SwappingLoadoutState swappingLoadoutState) {
            swappingLoadoutState.failStep("Couldn't swap to loadout " + swappingLoadoutState.count + ".");
            return Unit.INSTANCE;
        }
    }

    public static final class KillingBalSpec extends NucleusTaskStep {

        public final NucleusRunSettings nucleusRunSettings;

        public KillingBalSpec(NucleusRunSettings nucleusRunSettings2) {
            super("Killing Bal");
            this.nucleusRunSettings = nucleusRunSettings2;
        }

        @Override
        public String getStatusLabel() {
            return BalBossFightTask.INSTANCE.getFightPhase().getLabel();
        }

        @Override
        public String describeProgress() {
            return BalBossFightTask.INSTANCE.getText();
        }

        @Override
        public void tickStep() {
            if (CrystalPlacementTracker.INSTANCE.computeSecondaryEntries("Topaz") != CrystalAcquisitionState.NOT_FOUND) {
                this.completeStep();
            }
        }

        @Override
        public void onStepStart() {
            BalBossFightTask.INSTANCE.handleResult(Unit.INSTANCE, new BalBossFightTask.Settings(this.nucleusRunSettings.getBowSlot(), "Auto Nucleus", AutoNucleusFeature.INSTANCE.getTravelConfig(), this.nucleusRunSettings.isWitherCloak(), this.nucleusRunSettings.getArrows(), true, ((Runnable) () -> JungleTempleController.KillingBalSpec.updateEntry(this)), ((kotlin.jvm.functions.Function1) str -> JungleTempleController.KillingBalSpec.resolveEntry(this, (java.lang.String) str))));
        }

        @Override
        public void onStepStop() {
            BalBossFightTask.INSTANCE.stopIfRunning();
        }

        public static final void updateEntry(JungleTempleController.KillingBalSpec killingBalSpec) {
            killingBalSpec.completeStep();
        }

        public static final Unit resolveEntry(JungleTempleController.KillingBalSpec killingBalSpec, String str) {
            killingBalSpec.failStep(str);
            return Unit.INSTANCE;
        }
    }

    

   public final static class CallbackActionStep extends NucleusTaskStep {
      public final Function0 callback;

      public CallbackActionStep(String str, Function0 callback2) {
         super(str);
         this.callback = callback2;
      }

      @Override
      public void onStepStart() {
         String str = (String)this.callback.invoke();
         if (str != null) {
            this.failStep(str);
         } else {
            this.completeStep();
         }
      }
   }

   public final static class RetryingWalkStep extends NucleusTargetWalkStep {
      public final Function0 callback;
      public final String text;
      public final Function0 secondaryCallback;
      public final Set entries;
      public boolean enabled;

      public RetryingWalkStep(String str, Function0 action, Function0 callback2, String text2, Function0 secondaryCallback2, Set entries2) {
         super(str, action);
         this.callback = callback2;
         this.text = text2;
         this.secondaryCallback = secondaryCallback2;
         this.entries = entries2;
      }

      public RetryingWalkStep(String str, Function0 action, Function0 action2, String str2, Function0 action3, Set set, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 16) != 0) {
            action3 = ((kotlin.jvm.functions.Function0) JungleTempleController.RetryingWalkStep::resolveText);
         }

         if ((idx & 32) != 0) {
            set = null;
         }

         this(str, action, action2, str2, action3, set);
      }

      @Override
      public void onStepStart() {
         this.enabled = ((this.entries != null) && (this.entries.contains(this.getStepName())));
         this.getTargetNavigator().processItems((List)this.getTargetsProvider().invoke(), ((kotlin.jvm.functions.Function0) () -> JungleTempleController.RetryingWalkStep.resolveRetryingWalk(this)), ((kotlin.jvm.functions.Function1) (_a0) -> { JungleTempleController.RetryingWalkStep.updateRetryingWalk((JungleTempleController.RetryingWalkStep)(this), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; }));
      }

      private void updateEnabled(String str) {
         if (!this.enabled && Objects.equals(str, this.text)) {
            String text2 = (String)this.secondaryCallback.invoke();
            if (text2 != null) {
               this.failStep(str + " " + text2);
            } else {
               this.enabled = true;
               if (this.entries != null) {
                  this.entries.add(this.getStepName());
               }

               NebulaChatLogger.logText(this.getStepName(), "Trying again: " + str);
               NucleusSlotQueue.INSTANCE.setText(this.getStepName() + " failed: " + str);
               this.getTargetNavigator().processItems((List)this.callback.invoke(), ((kotlin.jvm.functions.Function0) () -> JungleTempleController.RetryingWalkStep.resolveRetryingWalkSecondary(this)), ((kotlin.jvm.functions.Function1) (_a0) -> { JungleTempleController.RetryingWalkStep.updateRetryingWalk((JungleTempleController.RetryingWalkStep)(this), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; }));
            }
         } else {
            this.failStep(str);
         }
      }

      @Override
      public String describeProgress() {
         return "retried " + this.enabled + ", " + super.describeProgress();
      }

      public static final String resolveText() {
         return null;
      }

      public static final Unit resolveRetryingWalk(JungleTempleController.RetryingWalkStep retryingWalkStep) {
         retryingWalkStep.completeStep();
         return Unit.INSTANCE;
      }

      public static final Unit resolveRetryingWalkSecondary(JungleTempleController.RetryingWalkStep retryingWalkStep) {
         retryingWalkStep.completeStep();
         return Unit.INSTANCE;
      }

      public static final void updateRetryingWalk(JungleTempleController.RetryingWalkStep retryingWalkStep, String str) {
         retryingWalkStep.updateEnabled(str);
      }


   
      public RetryingWalkStep(String str, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, String str2) {
         this(str, action, action2, str2, (kotlin.jvm.functions.Function0) null, (java.util.Set) null, 48, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
