package zip.nebula.client.feature.autonucleus;

import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.AutoNucleusModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.autonucleus.crystal.CrystalAcquisitionState;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsRegion;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPlacementTracker;
import zip.nebula.client.feature.autonucleus.crystal.CrystalRunCoordinator;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.setup.AutoNucleusHudRenderer;
import zip.nebula.client.feature.autonucleus.setup.LobbySetupFeature;
import zip.nebula.client.feature.autonucleus.setup.NucleusAcquireItemStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusInteractionHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusItemHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusLeg;
import zip.nebula.client.feature.autonucleus.setup.NucleusPathWalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteSource;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusRunSettings;
import zip.nebula.client.feature.autonucleus.setup.NucleusSlotQueue;
import zip.nebula.client.feature.autonucleus.setup.NucleusTargetWalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskQueue;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusTravelMode;
import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointRole;
import zip.nebula.client.feature.autonucleus.setup.ZoneSpot;
import zip.nebula.client.feature.autonucleus.temple.JungleTempleController;
import zip.nebula.client.feature.autonucleus.temple.TempleSkipController;
public final class AutoNucleusFeature extends SkyblockMacroBase implements FeatureBase {

    public static final AutoNucleusFeature INSTANCE = new AutoNucleusFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory autoNucleusCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto Nucleus", null, 2, null);

    public static final MacroTravelSettings travelMode = new MacroTravelSettings(INSTANCE);

    public static final Role requiredRole = Role.Alpha;

    public static final NamedSettingOption entry = new WarpRoute("Nucleus", "nucleus", SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS, CollectionsKt.emptyList());

    public static final AreaRequirement secondaryEntry = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS);

    public static final boolean enabled = false;

    public static final KeybindSetting toggleAutoNucleusSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Auto Nucleus", null, ((kotlin.jvm.functions.Function1) boolVal -> AutoNucleusFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final SliderSetting bowSlotSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Bow Slot", "The hotbar slot your shortbow for Bal (Terminator, Juju...) is in, or is moved into from the rest of your inventory before the fight.", 1.0, 9.0, 0, null, null, null, 448, null);

    public static final SliderSetting balLoadoutSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0, "Bal Loadout", "Loadout slot swapped in when Bal has to be killed for the Topaz crystal. 0 disables swapping.", 0, 27, 0, null, null, null, 480, null);

    public static final SliderSetting mainLoadoutSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0, "Main Loadout", "Loadout slot swapped back in after Bal and after claiming the rewards. 0 disables swapping.", 0, 27, 0, null, null, null, 480, null);

    public static final SliderSetting placingLoadoutSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0, "Placing Loadout", "Loadout slot swapped in before placing the crystals and claiming the rewards. 0 disables swapping.", 0, 27, 0, null, null, null, 480, null);

    public static final ToggleSetting witherCloakSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Use Wither Cloak", "Turns on the Wither Cloak Sword's Creeper Veil when shooting at Bal starts and off again when it stops. Needs the sword in your inventory.", null, null, 24, null);

    public static final ToggleSetting autoRefillArrowsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Refill Arrows", "Automatically refill arrows via Jax when arrow count drops below 64.", null, null, 24, null);

    public static final DropdownSetting arrowTypeSetting = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Arrow Type", "Arrow type to refill via Jax.", ArrowQuiverRefillTask.INSTANCE.getLabelArray(), ((kotlin.jvm.functions.Function0) AutoNucleusFeature::shouldNucleusReadySecondary), null, 32, null);

    public static final ToggleSetting arrowMaterialsFromSacksSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Use Items From Sacks", "Skip buying materials on the Bazaar and fill the quiver at Jax straight from your sacks.", ((kotlin.jvm.functions.Function0) AutoNucleusFeature::shouldNucleusReadyFallback), null, 16, null);

    public static final ToggleSetting templeSkipSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Temple Skip", "Gets into the Jungle Temple's crystal room through its wall instead of running the parkour, after giving the guardian the key. The first time in a lobby it digs the way to the wall and builds the skip's spot there, which takes cobblestone in your inventory (a stack does). After that it etherwarps there, with Etherwarp among the travel modes. The lobby setup shows the two blocks it etherwarps onto, and its panel moves either one onto the block you stand on. Needs a fishing rod and a pickaxe or drill in your inventory, and Autopet rules that swap your Armadillo in and out on each rod cast.", null, null, 24, null);

    public static final ToggleSetting buySuppliesSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Buy Supplies", "Buys the Green Goblin Egg, Jungle Key or Precursor Apparatus a run is missing on the Bazaar. Needs a Booster Cookie.", null, null, 24, null);

    public static final SliderSetting maxSupplyPriceSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 5.0, "Max Supply Price", "The most one supply may cost, in millions of coins.", 0.1, 100.0, 1, null, ((kotlin.jvm.functions.Function0) AutoNucleusFeature::shouldNucleusReadyExtra), null, 320, null);

    public static final SliderSetting supplyAmountSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1, "Supply Amount", "How many of a supply are bought at once when a run has none left: enough for that many runs, with no trip to the Bazaar in between.", 1, 64, 0, null, ((kotlin.jvm.functions.Function0) AutoNucleusFeature::shouldNucleusReady), null, 352, null);

    public static final ToggleSetting suppliesFromStorageSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Supplies From Storage", "Takes the Goblin Egg, Jungle Key, Precursor Apparatus, keepers' tools and Metal Detector a run is missing out of your Ender Chest and backpacks, before any of it is bought or hunted for. It knows what's in there from the Storage overlay (Inventory QoL), so open your storage once with the overlay on.", null, null, 24, null);

    public static final ToggleSetting huntForToolsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Hunt Missing Tools", "Runs the Metal Detector Macro at the Mines of Divan until you have the keepers' tools, then goes on with the run. Needs a Metal Detector in your inventory.", null, null, 24, null);

    public static final ToggleSetting showHudSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), true, "Show Stats HUD", null, null, null, 28, null);

    public static final List ITEMS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Auto Nucleus Stats", null, ((kotlin.jvm.functions.Function0) AutoNucleusFeature::shouldNucleusReadyAlt), null, AutoNucleusFeature.HudContentHolder.INSTANCE.getComposableContent(), 10, null));

    public static final Vec3 position = Vec3.atBottomCenterOf(CrystalHollowsRegion.Companion.getBlockPos().above());

    public static final MacroStatsTracker.NamedEntry altEntry = INSTANCE.getSessionStats().getText("Runs");

    public static long timestamp;

    public static long secondaryTimestamp;

    public static long altTimestamp;

    public static long fallbackTimestamp;

    public static final NucleusTaskQueue idle = new NucleusTaskQueue(INSTANCE.getMacroName());

    public static AutoNucleusFeature.Stage fallbackEntry = AutoNucleusFeature.Stage.START;

    public static boolean active;

    public static boolean secondaryActive;

    public static boolean altActive;

    public static int count;

    public static int secondaryCount;

    private Number getBalLoadout() {
        return (Number) balLoadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private String resolveText(NucleusRouteValidator nucleusRouteValidator) {
        if (!CrystalPlacementTracker.INSTANCE.isSecondaryActive()) {
            return "Show the Crystals widget in your tab list (/widgets), it tells which crystals are done.";
        } else {
            Iterable iterable = this.resolveItems(nucleusRouteValidator);
            int idx = 0;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            int index = 0;
            for (Object item : iterable) {
                CrystalZoneState crystalZoneState = (CrystalZoneState) item;
                list.add(crystalZoneState.getZone());
            }
            List list2 = (List) list;
            List list3 = NucleusItemHelper.INSTANCE.resolveItems(list2, this.getBuySupplies(), this.getHuntForTools(), this.getSuppliesFromStorage());
            if (!list3.isEmpty()) {
                return "Missing " + KotlinStdlib.joinToString(list3, null, null, null, 0, null, null, 63) + ".";
            } else if (this.getWitherCloak() && list2.contains(NucleusCrystalStage.KHAZAD_DUM) && SkyBlockMenuHelper.INSTANCE.resolveCount("WITHER_CLOAK", true) == 0) {
                return "Use Wither Cloak is on, but there's no Wither Cloak Sword in your inventory.";
            } else {
                if (this.getTempleSkip() && list2.contains(NucleusCrystalStage.JUNGLE_TEMPLE)) {
                    String text = TempleSkipController.INSTANCE.getText();
                    if (text != null) {
                        index = 0;
                        return "Temple Skip is on, but there's no " + text + " in your inventory.";
                    }
                }
                int index2;
                if (this.getBuySupplies()) {
                    Iterable iterable2 = NucleusItemHelper.INSTANCE.resolveItems(list2);
                    if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                        index2 = 0;
                    } else {
                        index = 0;
                        for (Object item2 : iterable2) {
                            NucleusItemHelper.EggKind eggKind = (NucleusItemHelper.EggKind) item2;
                            if (SkyBlockMenuHelper.INSTANCE.resolveCount(eggKind.getText(), true) == 0) {
                                if (++index < 0) {
                                    CollectionsKt.throwCountOverflow();
                                }
                            }
                        }
                        index2 = index;
                    }
                } else {
                    index2 = 0;
                }
                idx = index2;
                int index3 = list2.contains(NucleusCrystalStage.MINES_OF_DIVAN) ? NucleusItemHelper.INSTANCE.getItems().size() : 0;
                int countSecondary = SkyBlockMenuHelper.INSTANCE.getCountSecondary();
                if (countSecondary < idx + index3) {
                    int index4 = idx + index3;
                    return "Only " + countSecondary + " free inventory slots, the run needs " + index4 + ": " + idx + " for supplies, " + index3 + " for the keepers' tools.";
                } else {
                    return null;
                }
            }
        }
    }

    public final long getFallbackTimestamp() {
        return fallbackTimestamp;
    }

    private List resolveItems(NucleusRouteValidator nucleusRouteValidator) {
        Iterable stateList = nucleusRouteValidator.getStateList();
        Collection list = new ArrayList();
        for (Object item : stateList) {
            CrystalZoneState crystalZoneState = (CrystalZoneState) item;
            if (CrystalPlacementTracker.INSTANCE.computeSecondaryEntries(crystalZoneState.getZone().getLabelPrimary()) == CrystalAcquisitionState.NOT_FOUND) {
                list.add(item);
            }
        }
        return (List) list;
    }

    private Number getSupplyAmount() {
        return (Number) supplyAmountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public static final boolean shouldNucleusReady() {
        return !INSTANCE.getBuySupplies();
    }

    public final String getStarting() {
        String text = idle.getText();
        if (text == null) {
            text = "Starting";
        }
        return text;
    }

    public static final Vec3 resolvePosition(Function0 action, Function0 action2) {
        return (action != null ? (BlockPos) action.invoke() : null) == null ? (Vec3) action2.invoke() : null;
    }

    public static final List resolveItems(NucleusLeg nucleusLeg, CrystalZoneState crystalZoneState, Function0 action, NucleusRouteValidator nucleusRouteValidator, NucleusRunSettings nucleusRunSettings) {
        return CollectionsKt.plus(applyWithDefaults(INSTANCE, nucleusLeg, crystalZoneState.getZone().getLabel(), ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolveBlockPosSecondary(crystalZoneState)), action, true, null, null, null, 224, null), JungleTempleController.invokeWithDefaults(JungleTempleController.INSTANCE, nucleusRouteValidator, crystalZoneState, nucleusRunSettings, false, 8, null));
    }

    public static final boolean canHandleAutoNucleus(CrystalZoneState crystalZoneState) {
        return crystalZoneState.getZone() == NucleusCrystalStage.MINES_OF_DIVAN && StringsKt.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), crystalZoneState.getZone().getLabel(), true);
    }

    public static final boolean shouldNucleusReadySecondary() {
        return !INSTANCE.getAutoRefillArrows();
    }

    @Override
    public void onFullPause() {
        NebulaChatLogger.logText(this.getMacroName(), "Pausing at " + idle.getIdle() + ", the run starts over after");
        idle.processTargetPrimary();
        fallbackEntry = AutoNucleusFeature.Stage.START;
    }

    public final long getSecondaryTimestamp() {
        return secondaryTimestamp;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return secondaryEntry;
    }

    public static final double resolveAmount() {
        return 4.0;
    }

    private void updateAltEntry() {
        altEntry.applyDistance(1.0);
        secondaryTimestamp = System.currentTimeMillis() - fallbackTimestamp;
        timestamp = timestamp + secondaryTimestamp;
        if (altTimestamp == 0L || secondaryTimestamp < altTimestamp) {
            altTimestamp = secondaryTimestamp;
        }
        fallbackTimestamp = 0L;
        NebulaChatLogger.processTextAlternate(this.getMacroName(), "Run done, " + CrystalRunCoordinator.INSTANCE.getCount() + " loot stacks picked up.");
        fallbackEntry = AutoNucleusFeature.Stage.START;
        count = 0;
        secondaryCount = 0;
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (Objects.equals(str, "You are entering the jungle temple, your speed is reduced and your jump boost will not work!")) {
            active = true;
        }
        idle.applyText(str);
    }

    private List resolveItems(NucleusLeg nucleusLeg, String str, Function0 action, Function0 action2, boolean flag, Function0 action3, Function0 action4, CrystalZoneState crystalZoneState) {
        NucleusRouteSource travel = nucleusLeg.getTravel();
        Function0 action5 = () -> AutoNucleusFeature.shouldActive(action3);
        Function0 action6 = nucleusLeg.getStart() == NucleusTravelMode.NUCLEUS ? ((kotlin.jvm.functions.Function0) AutoNucleusFeature::getPosition) : (crystalZoneState != null ? ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolvePosition(crystalZoneState)) : ((kotlin.jvm.functions.Function0) AutoNucleusFeature::resolvePosition));
        if (!(travel instanceof NucleusRouteSource.Recorded) || nucleusLeg.getStart() != NucleusTravelMode.NUCLEUS && flag) {
            NucleusTaskStep[] nucleusTaskSteps = new NucleusTaskStep[] { nucleusLeg.getStart() == NucleusTravelMode.NUCLEUS ? new AutoNucleusFeature.WarpToNucleusStep() : null, null, null };
            NucleusTaskStep[] nucleusTaskSteps2 = nucleusTaskSteps;
            byte sizeDp = 1;
            NucleusTargetWalkStep nucleusTargetWalkStep;
            if (action3 != null) {
                byte sizeDp2 = 1;
                NucleusTargetWalkStep nucleusTargetWalkStep2 = new NucleusTargetWalkStep("On the way to " + str, ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolveItemsAlt(action3, str, action5, action, action2)));
                nucleusTaskSteps2 = nucleusTaskSteps;
                sizeDp = sizeDp2;
                nucleusTargetWalkStep = nucleusTargetWalkStep2;
            } else {
                nucleusTargetWalkStep = null;
            }
            nucleusTaskSteps2[sizeDp] = nucleusTargetWalkStep;
            nucleusTaskSteps[2] = new NucleusPathWalkStep(str, action, action2, this.getTravelConfig(), action5, action4, ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolvePosition(action3, action6)));
            return CollectionsKt.listOfNotNull(nucleusTaskSteps);
        } else {
            return CollectionsKt.listOf(new AutoNucleusFeature.FollowRouteStep(((NucleusRouteSource.Recorded) travel).getRoute(), action4));
        }
    }

    public final String getIdle() {
        String idle2 = idle.getIdle();
        AutoNucleusFeature.Stage stage = fallbackEntry;
        String str = fallbackTimestamp == 0L ? "-" : (System.currentTimeMillis() - fallbackTimestamp) / (long) 1000 + "s";
        int distance = (int) altEntry.getDistance();
        String text = str;
        AutoNucleusFeature.Stage stage2 = stage;
        return idle2 + ", state " + stage2 + ", run time " + text + ", runs " + distance;
    }

    public final boolean getTempleSkip() {
        return (Boolean) templeSkipSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }


    public static final double resolveAmount(CrystalZoneState crystalZoneState) {
        ZoneSpot zoneSpot = JungleTempleController.INSTANCE.resolveEntry(crystalZoneState);
        return ((zoneSpot != null) && (!zoneSpot.isVerified())) ? 12.0 : (zoneSpot != null && Objects.equals(zoneSpot, crystalZoneState.getSpots().get(NucleusWaypointRole.CRYSTAL)) ? 12.0 : 4.0);
    }

    public static final List resolveItemsAlt(Function0 action, String str, Function0 action2, Function0 action3, Function0 action4) {
        return action.invoke() == null ? CollectionsKt.emptyList() : CollectionsKt.listOf(new NucleusPathWalkStep(str, ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolveBlockPos(action, action3)), ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolveAmount(action, action4)), INSTANCE.getTravelConfig(), action2, null, null, 96, null));
    }

    public static final boolean shouldActive(Function0 action) {
        return action != null && active;
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf99f90} ({@code Java_zip_nebula_client_IlIIlIIIlIIllIIIllIllIIIIIlIllllllIlIIlIllIllIlIIIIllIIIlllIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIlIIIlIIllIIIllIllIIIIIlIllllllIlIIlIllIllIlIIIIllIIIlllIlIII}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();



    @Override
    public boolean shouldReturnBack() {
        return enabled;
    }

    public static final BlockPos resolveBlockPos(CrystalZoneState crystalZoneState) {
        ZoneSpot zoneSpot = (ZoneSpot) crystalZoneState.getSpots().get(NucleusWaypointRole.NPC);
        if (zoneSpot != null) {
            ZoneSpot zoneSpot2 = zoneSpot;
            zoneSpot = !zoneSpot2.isVerified() && !active ? zoneSpot2 : null;
            if (zoneSpot != null) {
                BlockPos pos = zoneSpot.getPos();
                if (pos != null) {
                    return pos.offset(0, 0, -50);
                }
            }
        }
        return null;
    }

    private boolean getWitherCloak() {
        return (Boolean) witherCloakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final Vec3 getPosition() {
        return position;
    }

    public static final double resolveAmountSecondary() {
        return 4.0;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleAutoNucleusSetting;
    }

    private boolean getArrowMaterialsFromSacks() {
        return (Boolean) arrowMaterialsFromSacksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public static final CharSequence resolveTextAlt(CrystalZoneState crystalZoneState) {
        return crystalZoneState.getZone().getLabel();
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf99f90} ({@code Java_zip_nebula_client_IlIIlIIIlIIllIIIllIllIIIIIlIllllllIlIIlIllIllIlIIIIllIIIlllIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIlIIIlIIllIIIllIllIIIIIlIllllllIlIIlIllIllIlIIIIllIIIlllIlIII}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    private Number getMaxSupplyPrice() {
        return (Number) maxSupplyPriceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public static final void updateAutoNucleus() {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE)) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
        }
    }

    public static final void updateAutoNucleus(AutoNucleusFeature autoNucleusFeature, String str) {
        autoNucleusFeature.updateText(str);
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return entry;
    }

    private Number getPlacingLoadout() {
        return (Number) placingLoadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private boolean getHuntForTools() {
        return (Boolean) huntForToolsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }


    @Override
    public void onSchedulerBreakStart() {
    }

    public static List applyWithDefaults(AutoNucleusFeature autoNucleusFeature, NucleusLeg nucleusLeg, String str, Function0 action, Function0 action2, boolean flag, Function0 action3, Function0 action4, CrystalZoneState crystalZoneState, int idx, Object obj) {
        if ((idx & 32) != 0) {
            action3 = null;
        }
        if ((idx & 64) != 0) {
            action4 = ((kotlin.jvm.functions.Function0) AutoNucleusFeature::isDisabled);
        }
        if ((idx & 128) != 0) {
            crystalZoneState = null;
        }
        return autoNucleusFeature.resolveItems(nucleusLeg, str, action, action2, flag, action3, action4, crystalZoneState);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return autoNucleusCategory;
    }





    @Override
    public Role getRequiredRole() {
        return requiredRole;
    }






    public static final Vec3 resolvePosition() {
        return null;
    }

    public static final List resolveSecondaryActive(ObjectRef objectRef) {
        List list;
        if (secondaryActive && CrystalPlacementTracker.INSTANCE.computeSecondaryEntries(NucleusCrystalStage.KHAZAD_DUM.getLabelPrimary()) == CrystalAcquisitionState.NOT_FOUND) {
            list = (Function0) objectRef.element != null ? (List) ((Function0) objectRef.element).invoke() : null;
            if (list == null) {
                list = CollectionsKt.emptyList();
            }
        } else {
            list = CollectionsKt.emptyList();
        }
        return list;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    public static final BlockPos resolveBlockPosSecondary(CrystalZoneState crystalZoneState) {
        return JungleTempleController.INSTANCE.resolveBlockPosSecondary(crystalZoneState);
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        NucleusRouteValidator uiState = LobbySetupFeature.INSTANCE.getUiState();
        if (uiState != null && (StringsKt.isBlank(SkyBlockProfileTracker.INSTANCE.getTEXT()) || StringsKt.isBlank(uiState.getLabel()) || Objects.equals(uiState.getLabel(), SkyBlockProfileTracker.INSTANCE.getTEXT()))) {
            switch(fallbackEntry) {
                case START:
                    this.updateTheTrip(uiState);
                    break;
                case RUN:
                    idle.processTargetSecondary();
                case STOPPING:
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        } else {
            this.updateFallbackEntry("Lobby changed, set up the new lobby.");
        }
    }

    public static final double resolveAmount(Function0 action, Function0 action2) {
        return action.invoke() != null ? 20.0 : ((Number) action2.invoke()).doubleValue();
    }

    public AutoNucleusFeature() {
        super("Auto Nucleus", AutoNucleusModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(AutoNucleusFeature.class, "bowSlot", "getBowSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "balLoadout", "getBalLoadout()Ljava/lang/Number;", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "mainLoadout", "getMainLoadout()Ljava/lang/Number;", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "placingLoadout", "getPlacingLoadout()Ljava/lang/Number;", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "witherCloak", "getWitherCloak()Z", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "autoRefillArrows", "getAutoRefillArrows()Z", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "arrowType", "getArrowType()I", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "arrowMaterialsFromSacks", "getArrowMaterialsFromSacks()Z", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "templeSkip", "getTempleSkip()Z", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "buySupplies", "getBuySupplies()Z", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "maxSupplyPrice", "getMaxSupplyPrice()Ljava/lang/Number;", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "supplyAmount", "getSupplyAmount()Ljava/lang/Number;", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "suppliesFromStorage", "getSuppliesFromStorage()Z", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "huntForTools", "getHuntForTools()Z", 0), new PropertyReference1Impl(AutoNucleusFeature.class, "showHud", "getShowHud()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xf99f90}
     * JNI Export: {@code Java_zip_nebula_client_IlIIlIIIlIIllIIIllIllIIIIIlIllllllIlIIlIllIllIlIIIIllIIIlllIlIII__00024obliqa}
     * Original Class: {@code zip/nebula/client/IlIIlIIIlIIllIIIllIllIIIIIlIllllllIlIIlIllIllIlIIIIllIIIlllIlIII}
     */
    private static native void $obliqa();

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelMode;
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    private Number getMainLoadout() {
        return (Number) mainLoadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public static final BlockPos resolveBlockPos() {
        return CrystalHollowsRegion.Companion.getBlockPos();
    }

    public static final Unit resolveEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    private void updateText(String str) {
        Iterable items = CrystalPlacementTracker.INSTANCE.getItems();
        int idx;
        if (items instanceof Collection && ((Collection) items).isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Object item : items) {
                String text = (String) item;
                if (CrystalPlacementTracker.INSTANCE.computeSecondaryEntries(text) != CrystalAcquisitionState.NOT_FOUND) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index;
        }
        int index2 = idx;
        if (index2 > secondaryCount) {
            count = 0;
        }
        secondaryCount = index2;
        if (!NucleusInteractionHelper.isInteractionActive() && count < 2) {
            int index3 = count++;
            NucleusSlotQueue.INSTANCE.setAutoNucleus("Restarting: " + str);
            NebulaChatLogger.processTextPrimary(this.getMacroName(), str + " Restarting from the Nucleus, try " + count + " of 2.");
            altActive = true;
            fallbackEntry = AutoNucleusFeature.Stage.START;
        } else {
            this.updateFallbackEntry(str);
        }
    }

    private void updateTheTrip(NucleusRouteValidator nucleusRouteValidator) {
        int idx = 0;
        String str = this.resolveText(nucleusRouteValidator);
        if (str != null) {
            INSTANCE.updateFallbackEntry(str);
        } else {
            fallbackEntry = AutoNucleusFeature.Stage.RUN;
            active = false;
            secondaryActive = false;
            NucleusInteractionHelper.setIsInteractionActive(false);
            boolean flag = altActive;
            altActive = false;
            if (fallbackTimestamp == 0L) {
                fallbackTimestamp = System.currentTimeMillis();
            }
            NucleusRunSettings nucleusRunSettings = new NucleusRunSettings(this.getBowSlot().intValue() - 1, this.getBalLoadout().intValue(), this.getMainLoadout().intValue(), this.getPlacingLoadout().intValue(), this.getBuySupplies() ? this.getMaxSupplyPrice().doubleValue() * 1000000.0 : null, this.getSupplyAmount().intValue(), this.getHuntForTools(), this.getWitherCloak(), this.getAutoRefillArrows() ? new ArrowQuiverRefillTask.Settings(ArrowQuiverRefillTask.INSTANCE.resolveFlintOptionForCount(this.getArrowType()), this.getArrowMaterialsFromSacks()) : null, this.getTempleSkip());
            List list = this.resolveItems(nucleusRouteValidator);
            Object macroName2 = this.getMacroName();
            CharSequence formatted = KotlinStdlib.joinToString(list, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) crystalZoneState -> AutoNucleusFeature.resolveTextAlt((CrystalZoneState) crystalZoneState)), 31);
            Object obj;
            if (formatted.length() == 0) {
                String text = ((String) macroName2);
                obj = "placing only";
                macroName2 = text;
            } else {
                obj = formatted;
            }
            int index = this.getBowSlot().intValue();
            int balLoadout = nucleusRunSettings.getBalLoadout();
            int mainLoadout = nucleusRunSettings.getMainLoadout();
            int placingLoadout = nucleusRunSettings.getPlacingLoadout();
            String text2 = NucleusSlotQueue.INSTANCE.resolveWalk(this.getTravelConfig());
            int index2 = placingLoadout;
            int index3 = mainLoadout;
            int index4 = balLoadout;
            int index5 = index;
            Object item6 = obj;
            NebulaChatLogger.logText(((String) macroName2), "Run: " + item6 + ", settings bow slot " + index5 + ", Bal loadout " + index4 + ", main loadout " + index3 + ", placing loadout " + index2 + ", travel " + text2);
            NucleusSlotQueue.INSTANCE.setAutoNucleus("Run start");
            Object crystalZoneState2;
            if (flag) {
                crystalZoneState2 = null;
            } else {
                Iterable iterable = list;
                Iterator it = iterable.iterator();
                macroName2 = null;
                while (it.hasNext()) {
                    Object item7 = it.next();
                    CrystalZoneState crystalZoneState3 = (CrystalZoneState) item7;
                    if (crystalZoneState3.getZone() == NucleusCrystalStage.MINES_OF_DIVAN && StringsKt.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), crystalZoneState3.getZone().getLabel(), true)) {
                        macroName2 = item7;
                        break;
                    }
                }
                crystalZoneState2 = (macroName2);
            }
            CrystalZoneState crystalZoneState4 = ((CrystalZoneState) crystalZoneState2);
            Function1 callback = crystalZoneState -> AutoNucleusFeature.matchesItems(list, crystalZoneState4, (CrystalZoneState) crystalZoneState);
            Iterable indices = CollectionsKt.getIndices(nucleusRouteValidator.getStateList());
            Collection list2 = new ArrayList();
            for (Object item : indices) {
                int index6 = ((Number) item).intValue();
                if ((Boolean) callback.invoke(nucleusRouteValidator.getStateList().get(index6))) {
                    list2.add(item);
                }
            }
            List list3 = (List) list2;
            int index7 = 0;
            Iterator it2 = list3.iterator();
            idx = -1;
            while (it2.hasNext()) {
                Object item8 = it2.next();
                int index8 = ((Number) item8).intValue();
                if (((CrystalZoneState) nucleusRouteValidator.getStateList().get(index8)).getZone() == NucleusCrystalStage.KHAZAD_DUM) {
                    idx = index7;
                    break;
                }
                index7++;
            }
            int index9 = idx;
            Integer intVal;
            if (index9 >= 0 && index9 != CollectionsKt.getLastIndex(list3)) {
                Iterable intRange = new IntRange(index9 + 1, CollectionsKt.getLastIndex(list3));
                Iterator it3 = intRange.iterator();
                int index10;
                do {
                    if (!it3.hasNext()) {
                        throw new NoSuchElementException("Collection contains no element matching the predicate.");
                    }
                    index10 = ((IntIterator) it3).nextInt();
                } while (index10 != CollectionsKt.getLastIndex(list3) && nucleusRouteValidator.resolveLegForCount(((Number) list3.get(index10 + 1)).intValue()).getStart() != NucleusTravelMode.NUCLEUS);
                intVal = ((Number) list3.get(index10)).intValue();
            } else {
                intVal = null;
            }
            Integer intVal2 = intVal;
            ObjectRef objectRef = new ObjectRef();
            List listBuilder = CollectionsKt.createListBuilder();
            List list4 = listBuilder;
            if (flag) {
                listBuilder.add(new AutoNucleusFeature.WarpToNucleusStep());
            }
            if (INSTANCE.getSuppliesFromStorage()) {
                Iterable iterable2 = list;
                Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                for (Object item2 : iterable2) {
                    CrystalZoneState crystalZoneState5 = (CrystalZoneState) item2;
                    list5.add(crystalZoneState5.getZone());
                }
                List list6 = (List) list5;
                List list7 = NucleusItemHelper.INSTANCE.resolveItems(list6, INSTANCE.getHuntForTools());
                listBuilder.add(new NucleusStorageRestockStep(list7));
            }
            Double maxSupplyPrice = nucleusRunSettings.getMaxSupplyPrice();
            if (maxSupplyPrice != null) {
                double value = maxSupplyPrice.doubleValue();
                Iterable iterable3 = list;
                Collection list8 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));
                for (Object item3 : iterable3) {
                    CrystalZoneState crystalZoneState6 = (CrystalZoneState) item3;
                    list8.add(crystalZoneState6.getZone());
                }
                iterable3 = NucleusItemHelper.INSTANCE.resolveItems((List) list8);
                for (Object item4 : iterable3) {
                    NucleusItemHelper.EggKind eggKind = (NucleusItemHelper.EggKind) item4;
                    list4.add(new NucleusAcquireItemStep(eggKind, value, nucleusRunSettings.getSupplyAmount()));
                }
            } else {
                macroName2 = null;
            }
            if (crystalZoneState4 != null) {
                Boolean.valueOf(list4.addAll(JungleTempleController.invokeWithDefaults(JungleTempleController.INSTANCE, nucleusRouteValidator, crystalZoneState4, nucleusRunSettings, false, 8, null)));
            } else {
                macroName2 = null;
            }
            Iterable stateList = nucleusRouteValidator.getStateList();
            boolean matched = false;
            int index11 = 0;
            for (Object item5 : stateList) {
                int index12 = index11++;
                if (index12 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                CrystalZoneState crystalZoneState7 = (CrystalZoneState) item5;
                if ((Boolean) callback.invoke(crystalZoneState7)) {
                    boolean matched2 = index12 > 0 && !(Boolean) callback.invoke(nucleusRouteValidator.getStateList().get(index12 - 1));
                    Function0 action = () -> AutoNucleusFeature.resolveAmount(crystalZoneState7);
                    Function0 action2 = crystalZoneState7.getZone() == NucleusCrystalStage.JUNGLE_TEMPLE ? ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolveBlockPos(crystalZoneState7)) : null;
                    Function0 action3 = () -> AutoNucleusFeature.canHandleAutoNucleus(crystalZoneState7);
                    CrystalZoneState orNull = (CrystalZoneState) CollectionsKt.getOrNull(nucleusRouteValidator.getStateList(), index12 - 1);
                    CrystalZoneState crystalZoneState8;
                    if (orNull != null) {
                        CrystalZoneState crystalZoneState9 = orNull;
                        crystalZoneState8 = !matched2 ? crystalZoneState9 : null;
                    } else {
                        crystalZoneState8 = null;
                    }
                    CrystalZoneState crystalZoneState10 = crystalZoneState8;
                    list4.addAll(INSTANCE.resolveItems(nucleusRouteValidator.resolveLegForCount(index12), crystalZoneState7.getZone().getLabel(), ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolveBlockPosAlt(crystalZoneState7)), action, matched2, action2, action3, crystalZoneState10));
                    if (intVal2 != null && crystalZoneState7.getZone() == NucleusCrystalStage.KHAZAD_DUM) {
                        String label = crystalZoneState7.getZone().getLabel();
                        Function0 action4 = () -> AutoNucleusFeature.resolveItems(nucleusRouteValidator, crystalZoneState7, nucleusRunSettings);
                        list4.add(new AutoNucleusFeature.BalIsnState(nucleusRouteValidator, intVal2, label, action4));
                        NucleusLeg nucleusLeg = nucleusRouteValidator.resolveLegForCount(index12);
                        NucleusLeg nucleusLeg2 = nucleusLeg.getStart() == NucleusTravelMode.NUCLEUS ? nucleusLeg : null;
                        if (nucleusLeg2 == null) {
                            nucleusLeg2 = new NucleusLeg(null, null, 3, null);
                        }
                        NucleusLeg nucleusLeg3 = nucleusLeg2;
                        objectRef.element = ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolveItems(nucleusLeg3, crystalZoneState7, action, nucleusRouteValidator, nucleusRunSettings));
                    } else {
                        Boolean.valueOf(list4.addAll(JungleTempleController.invokeWithDefaults(JungleTempleController.INSTANCE, nucleusRouteValidator, crystalZoneState7, nucleusRunSettings, false, 8, null)));
                    }
                    if (intVal2 != null && index12 == intVal2) {
                        list4.add(new NucleusTargetWalkStep("Back to Khazad-d\u00fbm", ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolveSecondaryActive(objectRef))));
                    }
                }
            }
            label303: {
                CrystalZoneState crystalZoneState11 = (CrystalZoneState) CollectionsKt.lastOrNull(nucleusRouteValidator.getStateList());
                matched = crystalZoneState11 != null && !(Boolean) callback.invoke(crystalZoneState11);
                if (intVal2 != null) {
                    index11 = ((Number) CollectionsKt.last(list3)).intValue();
                    if (intVal2 == index11) {
                        final boolean captured1 = matched;
                        list4.add(new NucleusTargetWalkStep("Back to the Nucleus", ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolveNucleus(nucleusRouteValidator, captured1))));
                        break label303;
                    }
                }
                List list9 = list4;
                obj = INSTANCE;
                NucleusLeg uiState = nucleusRouteValidator.getUiState();
                String text3 = "the Nucleus";
                Function0 action5 = AutoNucleusFeature::resolveBlockPosSecondary;
                Function0 action6 = AutoNucleusFeature::resolveAmountSecondary;
                boolean matched3 = matched;
                Object item9 = null;
                Object item10 = null;
                CrystalZoneState crystalZoneState12;
                if (crystalZoneState11 != null) {
                    Object item11 = null;
                    Object item12 = null;
                    Function0 action7 = action6;
                    Function0 action8 = action5;
                    String text4 = "the Nucleus";
                    NucleusLeg nucleusLeg4 = uiState;
                    AutoNucleusFeature autoNucleusFeature = (AutoNucleusFeature) obj;
                    list9 = list4;
                    obj = autoNucleusFeature;
                    uiState = nucleusLeg4;
                    text3 = text4;
                    action5 = action8;
                    action6 = action7;
                    matched3 = matched;
                    item9 = item12;
                    item10 = item11;
                    crystalZoneState12 = !matched ? crystalZoneState11 : null;
                } else {
                    crystalZoneState12 = null;
                }
                list9.addAll(applyWithDefaults((AutoNucleusFeature) obj, uiState, text3, action5, action6, matched3, (Function0) item9, (Function0) item10, crystalZoneState12, 96, null));
            }
            list4.add(new NucleusTargetWalkStep("Placing the crystals", ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.resolveItemsAlt(nucleusRunSettings))));
            List list10 = CollectionsKt.build(listBuilder);
            NebulaChatLogger.logText(this.getMacroName(), "Steps: " + KotlinStdlib.joinToString(list10, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) nucleusTaskStep -> AutoNucleusFeature.resolveTextExtra((NucleusTaskStep) nucleusTaskStep)), 31));
            idle.processItems(list10, ((kotlin.jvm.functions.Function0) () -> { AutoNucleusFeature.updateAutoNucleus((AutoNucleusFeature) (this)); return kotlin.Unit.INSTANCE; }), ((kotlin.jvm.functions.Function1) (_a0) -> { AutoNucleusFeature.updateAutoNucleus((AutoNucleusFeature) (this), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; }));
        }
    }

    private boolean getBuySupplies() {
        return (Boolean) buySuppliesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public static final boolean shouldNucleusReadyAlt() {
        return INSTANCE.getShowHud();
    }

    public static final boolean shouldNucleusReadyFallback() {
        return !INSTANCE.getAutoRefillArrows() || ArrowQuiverRefillTask.INSTANCE.resolveFlintOptionForCount(INSTANCE.getArrowType()).getIngredient() == null;
    }

    public static final List resolveItems(NucleusRouteValidator nucleusRouteValidator, CrystalZoneState crystalZoneState, NucleusRunSettings nucleusRunSettings) {
        return JungleTempleController.INSTANCE.resolveTimeoutDuration(nucleusRouteValidator, crystalZoneState, nucleusRunSettings, true);
    }

    private boolean getAutoRefillArrows() {
        return (Boolean) autoRefillArrowsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public static final List resolveNucleus(NucleusRouteValidator nucleusRouteValidator, boolean flag) {
        return applyWithDefaults(INSTANCE, nucleusRouteValidator.getUiState(), "the Nucleus", ((kotlin.jvm.functions.Function0) AutoNucleusFeature::resolveBlockPos), ((kotlin.jvm.functions.Function0) AutoNucleusFeature::resolveAmount), flag || secondaryActive, null, null, null, 224, null);
    }

    public static final boolean isDisabled() {
        return false;
    }

    public static final BlockPos resolveBlockPos(Function0 action, Function0 action2) {
        BlockPos pos = (BlockPos) action.invoke();
        if (pos == null) {
            pos = (BlockPos) action2.invoke();
        }
        return pos;
    }

    public static final BlockPos resolveBlockPosAlt(CrystalZoneState crystalZoneState) {
        return JungleTempleController.INSTANCE.resolveBlockPosSecondary(crystalZoneState);
    }

    public static final CharSequence resolveTextExtra(NucleusTaskStep nucleusTaskStep) {
        return nucleusTaskStep.getStepName();
    }

    private Number getBowSlot() {
        return (Number) bowSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final void setSecondaryActive(boolean flag) {
        secondaryActive = flag;
    }

    public static final boolean shouldNucleusReadyExtra() {
        return !INSTANCE.getBuySupplies();
    }

    public final long getTimestamp() {
        return timestamp;
    }

    public final MacroStatsTracker.NamedEntry getAltEntry() {
        return altEntry;
    }

    public static final void updateAutoNucleus(AutoNucleusFeature autoNucleusFeature) {
        autoNucleusFeature.updateAltEntry();
    }

    public static final List resolveItemsAlt(NucleusRunSettings nucleusRunSettings) {
        return CrystalRunCoordinator.INSTANCE.resolveItems(nucleusRunSettings);
    }

    public static final boolean matchesItems(List list, CrystalZoneState crystalZoneState, CrystalZoneState crystalZoneState2) {
        return list.contains(crystalZoneState2) && crystalZoneState2 != crystalZoneState;
    }

    public static final Vec3 resolvePosition(CrystalZoneState crystalZoneState) {
        BlockPos pos = JungleTempleController.INSTANCE.resolveBlockPosSecondary(crystalZoneState);
        Vec3 vec;
        if (pos != null) {
            Vec3i vec3i = pos;
            vec = Vec3.atBottomCenterOf(vec3i);
        } else {
            vec = null;
        }
        return vec;
    }

    private boolean getSuppliesFromStorage() {
        return (Boolean) suppliesFromStorageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public final long getAltTimestamp() {
        return altTimestamp;
    }

    private void updateFallbackEntry(String str) {
        if (fallbackEntry != AutoNucleusFeature.Stage.STOPPING) {
            fallbackEntry = AutoNucleusFeature.Stage.STOPPING;
            NucleusSlotQueue.INSTANCE.setAutoNucleus("Stopping: " + str + ", at " + idle.getIdle());
            idle.processTargetPrimary();
            NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) AutoNucleusFeature::updateAutoNucleus));
        }
    }

    public static final BlockPos resolveBlockPosSecondary() {
        return CrystalHollowsRegion.Companion.getBlockPos();
    }


    private int getArrowType() {
        return ((Number) arrowTypeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
    }

    public static enum Stage {

        START, RUN, STOPPING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class BalIsnState extends NucleusTargetWalkStep {

        public final NucleusRouteValidator theTripBack;

        public final Integer count;

        public BalIsnState(NucleusRouteValidator theTripBack2, Integer count2, String str, Function0 action) {
            super(str, action);
            this.theTripBack = theTripBack2;
            this.count = count2;
        }

        @Override
        public void onStepStart() {
            this.getTargetNavigator().processItems((List) this.getTargetsProvider().invoke(), ((kotlin.jvm.functions.Function0) () -> AutoNucleusFeature.BalIsnState.resolveEntry(this)), ((kotlin.jvm.functions.Function1) str -> AutoNucleusFeature.BalIsnState.resolveBalIsn(this, this.theTripBack, this.count, (java.lang.String) str)));
        }

        public static final Unit resolveEntry(AutoNucleusFeature.BalIsnState balIsnState) {
            balIsnState.completeStep();
            return Unit.INSTANCE;
        }

        public static final Unit resolveBalIsn(AutoNucleusFeature.BalIsnState balIsnState, NucleusRouteValidator nucleusRouteValidator, Integer intVal, String str) {
            if (!Objects.equals(str, "Bal isn't up yet.")) {
                balIsnState.failStep(str);
                return Unit.INSTANCE;
            } else {
                AutoNucleusFeature.setSecondaryActive(true);
                NebulaChatLogger.logText(AutoNucleusFeature.INSTANCE.getMacroName(), "Leaving Khazad-d\u00fbm with Bal away, back after " + ((CrystalZoneState) nucleusRouteValidator.getStateList().get(intVal)).getZone().getLabel());
                balIsnState.completeStep();
                return Unit.INSTANCE;
            }
        }
    }

    



   public final static class HudContentHolder {
      public static final AutoNucleusFeature.HudContentHolder INSTANCE = new AutoNucleusFeature.HudContentHolder();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-1188183473, false, ((kotlin.jvm.functions.Function2) (composer, number) -> AutoNucleusFeature.HudContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            AutoNucleusHudRenderer.renderContent(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

   public final static class FollowRouteStep extends NucleusTaskStep {
      public final RouteBase routeBase;
      public final Function0 callback;

      public FollowRouteStep(RouteBase routeBase2, Function0 callback2) {
         super("Following " + KotlinStringUtils.substringAfterLast(routeBase2.getDisplayName(), '/'));
         this.routeBase = routeBase2;
         this.callback = callback2;
      }

      @Override
      public void onStepStart() {
         if ((Boolean)this.callback.invoke()) {
            this.completeStep();
         } else {
            RouteExecutor.INSTANCE.processTarget();
            NamedSettingOption routeBase2 = this.routeBase;
            boolean flag = this.routeBase instanceof WarpRoute;
            Runnable task = () -> AutoNucleusFeature.FollowRouteStep.updateFollowRoute(this);
            Runnable task2 = () -> AutoNucleusFeature.FollowRouteStep.updateRecordedRoute(this);
            RouteExecutor.INSTANCE.processTarget(
               routeBase2, new RouteExecutor.RouteExecutorSettings(false, flag, task, task2)
            );
         }
      }

      @Override
      public void tickStep() {
         if ((Boolean)this.callback.invoke()) {
            NebulaChatLogger.logText(this.getStepName(), "There already, " + this.describeProgress());
            this.completeStep();
         }
      }

      @Override
      public String describeProgress() {
         return RouteExecutor.INSTANCE.isRunning()
            ? "waypoint " + (RouteExecutor.INSTANCE.getCount() + 1) + "/" + RouteExecutor.INSTANCE.getRouteData().getWaypoints().size()
            : "executor idle";
      }

      @Override
      public void onStepStop() {
         RouteExecutor.INSTANCE.stopIfRunning();
      }

      public static final void updateFollowRoute(AutoNucleusFeature.FollowRouteStep followRouteStep) {
         followRouteStep.completeStep();
      }

      public static final void updateRecordedRoute(AutoNucleusFeature.FollowRouteStep followRouteStep) {
         followRouteStep.failStep(
            "The recorded route " + KotlinStringUtils.substringAfterLast(followRouteStep.routeBase.getDisplayName(), '/') + " failed."
         );
      }
   }

   public final static class WarpToNucleusStep extends NucleusTaskStep {
      public final CooldownTimer timeoutDuration = NucleusInteractionHelper.createCooldownTimerDefault(DurationKt.toDuration(3, DurationUnit.SECONDS), 0L, 2, null);
      public int count;
      public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);

      public WarpToNucleusStep() {
         super("Warping to the Nucleus");
      }

      @Override
      public void onStepStart() {
         boolean flag;
         label22: {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               Vec3 vec = player.position();
               if (vec != null) {
                  Vec3 vec2 = vec;
                  flag = CrystalHollowsRegion.CompanionHandler.matchesContext(CrystalHollowsRegion.Companion, vec2, 0.0, 2, null);
                  break label22;
               }
            }

            flag = false;
         }

         if (flag) {
            this.completeStep();
         }
      }

      @Override
      public void tickStep() {
         boolean flag = NucleusInteractionHelper.distanceToPlayerBridge(Vec3.atBottomCenterOf(CrystalHollowsRegion.Companion.getBlockPos())) < 3.0;
         if (flag && MinecraftAccessor.getPlayer().onGround()) {
            this.completeStep();
         } else if (KotlinStdlib.durationCompare(this.getElapsedDuration(), TIMEOUT_DURATION) > 0) {
            this.failStep("Couldn't warp to the Nucleus.");
         } else if (!flag && this.timeoutDuration.hasElapsed(true)) {
            int idx = this.count++;
            NebulaChatLogger.valueWithDefaults("/warp nucleus", false, 2, null);
         }
      }

      @Override
      public String describeProgress() {
         return "sent "
            + this.count
            + " times, "
            + PowderMacroLogger.invokeWithDefaults(
               PowderMacroLogger.INSTANCE, NucleusInteractionHelper.distanceToPlayerBridge(Vec3.atBottomCenterOf(CrystalHollowsRegion.Companion.getBlockPos())), 0, 1, null
            )
            + " from the warp";
      }

      @Override
      public void onChatMessage(String str) {
         if (str.startsWith("You haven't unlocked this fast travel destination")) {
            this.abortStepWithReset("Unlock /warp nucleus with the Crystal Nucleus Travel Scroll.");
         }
      }

   }

    public static final class NucleusStorageRestockStep extends NucleusTaskStep {
       public final List items;
       public List secondaryItems;
       public static final long TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);

       public NucleusStorageRestockStep(List items2) {
          super("Getting supplies from storage");
          this.items = items2;
          this.secondaryItems = CollectionsKt.emptyList();
       }

       @Override
       public String getStatusLabel() {
          return this.secondaryItems.isEmpty()
             ? this.getStepName()
             : "Getting the "
                + KotlinStdlib.joinToString(this.secondaryItems, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) actionEntry -> NucleusStorageRestockStep.resolveText((BackpackStorageTask.ActionEntry) actionEntry)), 31)
                + " from storage";
       }

       @Override
       public void onStepStart() {
          Iterable items2 = this.items;
          Collection list = new ArrayList();

          for (Object item : items2) {
             NucleusItemHelper.StateSnapshot stateSnapshot = (NucleusItemHelper.StateSnapshot)item;
             if ((Boolean)stateSnapshot.getCallback().invoke()) {
                list.add(item);
             }
          }

          items2 = (List)list;
          list = new ArrayList();

          for (Object item2 : items2) {
             NucleusItemHelper.StateSnapshot stateSnapshot2 = (NucleusItemHelper.StateSnapshot)item2;
             StoragePageKey storagePageKey = StoragePresetsFeature.INSTANCE.resolvePageKeyForFunction(stateSnapshot2.getHandler());
             BackpackStorageTask.ActionEntry actionEntry2;
             if (storagePageKey != null) {
                StoragePageKey storagePageKey2 = storagePageKey;
                actionEntry2 = new BackpackStorageTask.ActionEntry(stateSnapshot2.getText(), storagePageKey2, stateSnapshot2.getHandler());
             } else {
                actionEntry2 = null;
             }

             if (actionEntry2 != null) {
                BackpackStorageTask.ActionEntry actionEntry3 = actionEntry2;
                list.add(actionEntry3);
             }
          }

          List list2 = (List)list;
          if (list2.isEmpty()) {
             this.completeStep();
          } else if (BackpackStorageTask.INSTANCE.isRunning()) {
             NebulaChatLogger.logText(this.getStepName(), "The stasher is busy with something else, going on without storage");
             this.completeStep();
          } else {
             this.secondaryItems = list2;
             NebulaChatLogger.logText(
                this.getStepName(),
                "Taking " + KotlinStdlib.joinToString(list2, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) actionEntry -> NucleusStorageRestockStep.resolveTextSecondary((BackpackStorageTask.ActionEntry) actionEntry)), 31)
             );
             BackpackStorageTask.INSTANCE
                .processItems(
                   CollectionsKt.emptyList(),
                   list2,
                   new BackpackStorageTask.PrimaryActionEntry(((kotlin.jvm.functions.Function0) () -> { NucleusStorageRestockStep.updateNucleusStorage((NucleusStorageRestockStep)(this)); return kotlin.Unit.INSTANCE; }), ((kotlin.jvm.functions.Function1) str -> NucleusStorageRestockStep.resolveStasherGave(this, (java.lang.String) str)))
                );
          }
       }

       private void updateSecondaryItems() {
          this.secondaryItems = CollectionsKt.emptyList();
          Iterable items2 = this.items;
          Collection list = new ArrayList();

          for (Object item : items2) {
             NucleusItemHelper.StateSnapshot stateSnapshot = (NucleusItemHelper.StateSnapshot)item;
             if ((Boolean)stateSnapshot.getCallback().invoke() && StoragePresetsFeature.INSTANCE.resolvePageKeyForFunction(stateSnapshot.getHandler()) != null) {
                list.add(item);
             }
          }

          items2 = (List)list;

          for (Object item2 : items2) {
             NucleusItemHelper.StateSnapshot stateSnapshot2 = (NucleusItemHelper.StateSnapshot)item2;
             NebulaChatLogger.logText(this.getStepName(), "The " + stateSnapshot2.getText() + " didn't come out of storage");
          }

          this.completeStep();
       }

       @Override
       public void tickStep() {
          if (!this.secondaryItems.isEmpty() && KotlinStdlib.durationCompare(this.getElapsedDuration(), TIMEOUT_DURATION) >= 0) {
             NebulaChatLogger.logText(this.getStepName(), "Storage took too long, going on without the rest");
             this.completeStep();
          }
       }

       @Override
       public String describeProgress() {
          return "taking "
             + KotlinStdlib.joinToString(this.secondaryItems, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) actionEntry -> NucleusStorageRestockStep.resolveTextAlt((BackpackStorageTask.ActionEntry) actionEntry)), 31)
             + ", stasher running "
             + BackpackStorageTask.INSTANCE.isRunning();
       }

       @Override
       public void onStepStop() {
          if (!this.secondaryItems.isEmpty()) {
             BackpackStorageTask.INSTANCE.stopIfRunning();
          }
       }

       public static final CharSequence resolveText(BackpackStorageTask.ActionEntry actionEntry) {
          return actionEntry.getText();
       }

       public static final CharSequence resolveTextSecondary(BackpackStorageTask.ActionEntry actionEntry) {
          return "the " + actionEntry.getText() + " out of " + actionEntry.getStoragePage().getDisplayName();
       }

       public static final Unit resolveStasherGave(NucleusStorageRestockStep nucleusStorageRestockStep, String str) {
          NebulaChatLogger.logText(nucleusStorageRestockStep.getStepName(), "The stasher gave up: " + str);
          nucleusStorageRestockStep.updateSecondaryItems();
          return Unit.INSTANCE;
       }

       public static final CharSequence resolveTextAlt(BackpackStorageTask.ActionEntry actionEntry) {
          return actionEntry.getText();
       }

       public static final void updateNucleusStorage(NucleusStorageRestockStep nucleusStorageRestockStep) {
          nucleusStorageRestockStep.updateSecondaryItems();
       }


    }
}
