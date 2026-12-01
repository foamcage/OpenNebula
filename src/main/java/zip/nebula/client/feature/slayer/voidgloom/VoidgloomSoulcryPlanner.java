package zip.nebula.client.feature.slayer.voidgloom;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.healing.AutoHealPolicy;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.util.world.WorldUtils;

import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.feature.slayer.VoidgloomSummonController;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
public final class VoidgloomSoulcryPlanner {

    public static final VoidgloomSoulcryPlanner INSTANCE = new VoidgloomSoulcryPlanner();

    public static VoidgloomSoulcryPlanner.Phase currentPhase = VoidgloomSoulcryPlanner.Phase.MELEE;

    public static VoidgloomBeamController.ShieldBowKind switchMappings;

    public static VoidgloomBeamController.ShieldBowKind switchMappingsPrimary;

    public static Vec3 vec;

    public static Vec3 vecPrimary;

    public static boolean enabled = true;

    public static Vec3 vecSecondary;

    public static int tickCounter;

    public static Long elapsedMs;

    public static boolean enabledPrimary;

    public static ArmorStand armorStand;

    public static long timestamp;

    public static boolean enabledSecondary;

    public final VoidgloomSoulcryPlanner.Phase getCurrentPhase() {
        return currentPhase;
    }

    public final VoidgloomBeamController.ShieldBowKind getSwitchMappings() {
        return switchMappings;
    }

    public final VoidgloomBeamController.ShieldBowKind getSwitchMappingsPrimary() {
        return switchMappingsPrimary;
    }

    public final Vec3 getVec() {
        return vec;
    }

    public final Vec3 getVecPrimary() {
        return vecPrimary;
    }

    public final VoidgloomEscapePlanner.BowKind getSwitchMappingsAlt() {
        return vec != null ? VoidgloomEscapePlanner.BowKind.HIDE : (vecPrimary != null ? VoidgloomEscapePlanner.BowKind.WINDOW : (currentPhase == VoidgloomSoulcryPlanner.Phase.BOW && switchMappingsPrimary != VoidgloomBeamController.ShieldBowKind.KEEP ? (VoidgloomSlayerMacroFeature.INSTANCE.getKeepCloserDistance() ? VoidgloomEscapePlanner.BowKind.BOW_NEAR : VoidgloomEscapePlanner.BowKind.BOW) : (currentPhase != VoidgloomSoulcryPlanner.Phase.BOW && currentPhase != VoidgloomSoulcryPlanner.Phase.CLOAKED ? VoidgloomEscapePlanner.BowKind.MELEE : VoidgloomEscapePlanner.BowKind.KEEP)));
    }

    public final boolean isReady() {
        return this.canHandleSwitchMappings(VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption()) && currentPhase != VoidgloomSoulcryPlanner.Phase.CLOAKED;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final Vec3 getVecSecondary() {
        return vecSecondary;
    }

    public final int getTickCounter() {
        return tickCounter;
    }

    public final boolean isLasers() {
        return currentPhase == VoidgloomSoulcryPlanner.Phase.LASERS || currentPhase == VoidgloomSoulcryPlanner.Phase.LASERS_CLOSE;
    }

    public final boolean isSpawn() {
        return currentPhase == VoidgloomSoulcryPlanner.Phase.SPAWN;
    }

    public final boolean isReadyPrimary() {
        VoidgloomBeamController.ShieldBowKind shieldBowKind = switchMappings;
        return shieldBowKind != null && shieldBowKind != VoidgloomBeamController.ShieldBowKind.KEEP && shieldBowKind != VoidgloomBeamController.ShieldBowKind.BEAMS;
    }

    public final boolean isReadySecondary() {
        return VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption() == VoidgloomBossTracker.UnknownOption.BEAMS && ServerTickClock.INSTANCE.getTimestamp() - VoidgloomBossTracker.INSTANCE.getTimestamp() >= 20L && VoidgloomBossTracker.INSTANCE.getItemsSecondary().isEmpty() && !VoidgloomBossTracker.INSTANCE.isReady();
    }

    public final void updateState() {
        VoidgloomBossTracker.UnknownOption currentUnknownOption = VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption();
        VoidgloomBossTracker.UnknownOption switchMappingsPrimaryAlt = this.getSwitchMappingsPrimaryAlt();
        Long timestamp2 = VoidgloomLaserTracker.INSTANCE.getTimestamp();
        boolean flag = timestamp2 != null && timestamp2 <= 20L;
        switchMappings = this.transformSwitchMappings(flag && !this.canHandleSwitchMappings(switchMappingsPrimaryAlt) ? switchMappingsPrimaryAlt : currentUnknownOption);
        VoidgloomBeamController.ShieldBowKind shieldBowKind = switchMappings == VoidgloomBeamController.ShieldBowKind.BEAMS ? this.transformSwitchMappings(switchMappingsPrimaryAlt) : switchMappings;
        this.applyPhase(this.isReadyNext() ? (this.isReadyAlt() ? VoidgloomSoulcryPlanner.Phase.LASERS_CLOSE : VoidgloomSoulcryPlanner.Phase.LASERS) : (VoidgloomSummonController.INSTANCE.isSecondaryActive() || VoidgloomSummonController.INSTANCE.isExtraTimestamp() ? VoidgloomSoulcryPlanner.Phase.CLOAKED : (VoidgloomBossTracker.INSTANCE.isReadyPrimary() ? VoidgloomSoulcryPlanner.Phase.SPAWN : (this.isReadyActive() ? (currentPhase != VoidgloomSoulcryPlanner.Phase.FINISH && !this.isReadyPending() ? VoidgloomSoulcryPlanner.Phase.CLOSE_IN : VoidgloomSoulcryPlanner.Phase.FINISH) : (((shieldBowKind != null) && (shieldBowKind.isEnabled())) ? VoidgloomSoulcryPlanner.Phase.BOW : VoidgloomSoulcryPlanner.Phase.MELEE)))));
        if (currentPhase == VoidgloomSoulcryPlanner.Phase.FINISH) {
            switchMappings = VoidgloomBeamController.ShieldBowKind.SHIELD_MELEE;
        }
        if (currentPhase == VoidgloomSoulcryPlanner.Phase.CLOAKED) {
            switchMappings = VoidgloomBeamController.ShieldBowKind.KEEP;
        }
        switchMappingsPrimary = currentPhase == VoidgloomSoulcryPlanner.Phase.BOW ? shieldBowKind : null;
        this.updateStatePrimary();
        this.applySwitchMappings(currentUnknownOption);
        this.applyEnabled((currentUnknownOption != VoidgloomBossTracker.UnknownOption.BEAMS || flag) && currentPhase != VoidgloomSoulcryPlanner.Phase.CLOAKED);
        this.updateStateSecondary();
    }

    public final VoidgloomBossTracker.UnknownOption getSwitchMappingsPrimaryAlt() {
        return VoidgloomBossTracker.INSTANCE.getIndex() != null ? VoidgloomBossTracker.UnknownOption.SHIELD : VoidgloomBossTracker.UnknownOption.DAMAGE;
    }

    public final HealingPolicy transformHealingPolicy(HealingPolicy healingPolicy) {
        boolean flag = VoidgloomSlayerMacroFeature.INSTANCE.getBeaconMode() == 1 && VoidgloomSummonController.INSTANCE.getWitherCloak() != null;
        int idx = flag ? 50 : healingPolicy.getVitalityReserve();
        HealingPolicy healingPolicy2 = HealingPolicy.copyWithDefaults(healingPolicy, 0.0, 0.0, idx, this.transformAutoHealPolicy(healingPolicy.getWitherShield()), 3, null);
        return VoidgloomSummonController.INSTANCE.isSecondaryActive() ? null : (!VoidgloomGlyphCloakPlanner.INSTANCE.isPlannerReady() && !this.isReadyAux() ? (VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption() == VoidgloomBossTracker.UnknownOption.BEAMS ? HealingPolicy.copyWithDefaults(healingPolicy2, 0.99, 0.0, 0, null, 14, null) : healingPolicy2) : HealingPolicy.copyWithDefaults(healingPolicy2, healingPolicy2.getEmergencyBelow(), 0.0, 0, null, 14, null));
    }

    private AutoHealPolicy transformAutoHealPolicy(AutoHealPolicy autoHealPolicy) {
        return VoidgloomGlyphCloakPlanner.INSTANCE.isPlannerReady() || !VoidgloomBossTracker.INSTANCE.getItemsSecondary().isEmpty() || VoidgloomBossTracker.INSTANCE.isReady() ? AutoHealPolicy.OFF : (!this.isReadyAux() && vecSecondary == null ? autoHealPolicy : (AutoHealPolicy) ComparisonsKt.minOf(autoHealPolicy, AutoHealPolicy.EMERGENCY));
    }

    public final boolean isReadyFallback() {
        SlayerQuestStage uiState = SlayerQuestTracker.INSTANCE.getUiState();
        boolean flag = uiState == SlayerQuestStage.BossSpawning || uiState == SlayerQuestStage.BossSpawned || SlayerQuestTracker.INSTANCE.getCountSecondary() >= 80;
        if (flag && !enabledPrimary) {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Plan: holding Soulcry for the boss (quest " + SlayerQuestTracker.INSTANCE.getCountSecondary() + "%)");
        }
        enabledPrimary = flag;
        return !flag;
    }

    public final void resetState() {
        currentPhase = VoidgloomSoulcryPlanner.Phase.MELEE;
        switchMappings = null;
        switchMappingsPrimary = null;
        vec = null;
        vecPrimary = null;
        enabled = true;
        elapsedMs = null;
        vecSecondary = null;
        armorStand = null;
        enabledSecondary = false;
    }

    private VoidgloomBeamController.ShieldBowKind transformSwitchMappings(VoidgloomBossTracker.UnknownOption unknownOption) {
        return switch(unknownOption) {
            case SHIELD ->
                VoidgloomSlayerMacroFeature.INSTANCE.getHitPhaseMode() == 3 ? (VoidgloomBossTracker.INSTANCE.isEnabled() ? VoidgloomBeamController.ShieldBowKind.KEEP : VoidgloomBeamController.ShieldBowKind.SHIELD_MELEE) : (VoidgloomSummonController.INSTANCE.getCount() == null ? VoidgloomBeamController.ShieldBowKind.SHIELD_MELEE : (VoidgloomSlayerMacroFeature.INSTANCE.getHitPhaseMode() == 2 ? VoidgloomBeamController.ShieldBowKind.SHIELD_EXPLOSIVE : VoidgloomBeamController.ShieldBowKind.SHIELD_BOW));
            case DAMAGE, WINDOW ->
                SlayerMainFeature.INSTANCE.getKillingBossWeaponType() == 1 ? VoidgloomBeamController.ShieldBowKind.DAMAGE_BOW : VoidgloomBeamController.ShieldBowKind.DAMAGE_MELEE;
            case BEAMS ->
                VoidgloomBeamController.ShieldBowKind.BEAMS;
            case UNKNOWN ->
                null;
        };
    }

    private boolean isReadyExtra() {
        VoidgloomBossTracker.TimestampHolderPrimary timestampHolderPrimary = VoidgloomBossTracker.INSTANCE.getTimestampHolderPrimary();
        return (timestampHolderPrimary != null) && (timestampHolderPrimary.isEnabled());
    }

    private boolean isReadyAux() {
        if (this.isReadyExtra()) {
            VoidgloomBossTracker.UnknownOption currentUnknownOption = VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption();
            if (currentUnknownOption == VoidgloomBossTracker.UnknownOption.WINDOW || currentUnknownOption == VoidgloomBossTracker.UnknownOption.DAMAGE) {
                return true;
            }
        }
        return false;
    }

    private boolean canHandleSwitchMappings(VoidgloomBossTracker.UnknownOption unknownOption) {
        return (unknownOption == VoidgloomBossTracker.UnknownOption.DAMAGE || unknownOption == VoidgloomBossTracker.UnknownOption.WINDOW) && SlayerMainFeature.INSTANCE.getKillingBossWeaponType() == 2;
    }

    private boolean isReadyNext() {
        VoidgloomLaserTracker.PrimaryStateData primaryNestedState = VoidgloomLaserTracker.INSTANCE.getPrimaryNestedState();
        return (VoidgloomLaserTracker.INSTANCE.getNestedState() != null) || ((!(primaryNestedState == null) && ((this.isLasers() ? true : (this.isReadyExtra() ? false : this.canHandlePhase(primaryNestedState))))));
    }

    private boolean canHandlePhase(VoidgloomLaserTracker.PrimaryStateData primaryStateData) {
        double value = this.resolveDistanceForPhase(primaryStateData);
        double value2 = SlayerVoidgloomLaserTracker.INSTANCE.resolveAmount(primaryStateData);
        boolean flag = value <= 10.0 + value2;
        if (VoidgloomBossTracker.INSTANCE.getIndex() != null) {
            return flag;
        } else {
            VoidgloomBossTracker.TimestampHolderPrimary timestampHolderPrimary = VoidgloomBossTracker.INSTANCE.getTimestampHolderPrimary();
            if (flag && timestampHolderPrimary != null) {
                Long val = elapsedMs;
                long timestamp2 = timestampHolderPrimary.getTimestamp();
                if (val == null || val != timestamp2) {
                    elapsedMs = timestampHolderPrimary.getTimestamp();
                    String macroName = VoidgloomSlayerMacroFeature.INSTANCE.getMacroName();
                    double value3 = NebulaRuntime.computeDistance(value, 0);
                    double value4 = NebulaRuntime.computeDistance(timestampHolderPrimary.getDistance(), 1);
                    double value5 = value3;
                    NebulaChatLogger.logText(macroName, "Plan: staying in melee for the shield (walls here in " + value5 + "t, hp " + value4 + "% at the mount)");
                }
            }
            return value <= value2;
        }
    }

    private double resolveDistanceForPhase(VoidgloomLaserTracker.PrimaryStateData primaryStateData) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return primaryStateData.resolveDistance(player.getX(), player.getZ(), player.getY(), ServerTickClock.INSTANCE.getTimestampAlt());
    }

    private void applySwitchMappings(VoidgloomBossTracker.UnknownOption unknownOption) {
        LocalPlayer player;
        Vec3 vec2;
        label56: {
            player = MinecraftAccessor.getPlayer();
            VoidgloomLaserTracker.PrimaryStateData primaryNestedState = VoidgloomLaserTracker.INSTANCE.getPrimaryNestedState();
            if (primaryNestedState != null) {
                VoidgloomLaserTracker.PrimaryStateData primaryStateData = primaryNestedState;
                VoidgloomLaserTracker.PrimaryStateData primaryStateData2 = unknownOption == VoidgloomBossTracker.UnknownOption.WINDOW && currentPhase == VoidgloomSoulcryPlanner.Phase.MELEE && !INSTANCE.isReadyExtra() ? primaryStateData : null;
                if (primaryStateData2 != null) {
                    VoidgloomLaserTracker.PrimaryStateData primaryStateData3 = primaryStateData2;
                    double value = Math.toRadians(primaryStateData3.resolveDistance(3.0, primaryStateData3.computeDistancePrimary(player.getX(), player.getZ())));
                    vec2 = new Vec3(primaryStateData3.getDistance() + Math.cos(value) * 3.0, primaryStateData3.getSecondaryDistance(), primaryStateData3.getPrimaryDistance() + Math.sin(value) * 3.0);
                    break label56;
                }
            }
            vec2 = null;
        }
        Vec3 vec3 = vec2;
        if (vec3 != null != (vecPrimary != null)) {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), vec3 != null ? "Plan: window spot where the lasers come last (" + NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(player.position(), vec3), 1) + " away)" : "Plan: done with the window spot");
        }
        vecPrimary = vec3;
    }

    private void updateStatePrimary() {
        EnderMan enderMan = VoidgloomBossTracker.INSTANCE.getEnderMan();
        Vec3 vec2 = VoidgloomBossTracker.INSTANCE.getVec();
        double value = enderMan != null && vec2 != null && currentPhase == VoidgloomSoulcryPlanner.Phase.BOW && switchMappings == VoidgloomBeamController.ShieldBowKind.KEEP ? WorldUtils.horizontalDistance(vec2, enderMan.position()) : 0.0;
        Vec3 vec3 = value >= 3.0 && (vec != null || VoidgloomBossTracker.INSTANCE.resolveDistanceForVec(MinecraftAccessor.getPlayer().position()) >= 0.1) ? vec2 : null;
        if (vec3 != null != (vec != null)) {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), vec3 != null ? "Plan: hiding behind the summons (boss " + NebulaRuntime.computeDistance(value, 1) + " from them)" : "Plan: done hiding behind the summons");
        }
        vec = vec3;
    }

    private boolean isReadyAlt() {
        if (VoidgloomBossTracker.INSTANCE.getIndex() == null) {
            Long timestamp2 = VoidgloomLaserTracker.INSTANCE.getTimestamp();
            if (timestamp2 != null && timestamp2 <= 50L) {
                return true;
            }
        }
        return false;
    }

    private boolean isReadyActive() {
        boolean flag = switchMappings == VoidgloomBeamController.ShieldBowKind.SHIELD_BOW || switchMappings == VoidgloomBeamController.ShieldBowKind.SHIELD_EXPLOSIVE;
        boolean matched = switchMappings == VoidgloomBeamController.ShieldBowKind.KEEP || flag && !VoidgloomSlayerMacroFeature.INSTANCE.getKeepCloserDistance();
        boolean matched2 = SlayerMainFeature.INSTANCE.getKillingBossWeaponType() == 0;
        Double score = VoidgloomBossTracker.INSTANCE.getScore();
        if (!matched2) {
            return false;
        } else if (matched) {
            return currentPhase == VoidgloomSoulcryPlanner.Phase.CLOSE_IN || currentPhase == VoidgloomSoulcryPlanner.Phase.FINISH || score != null && score <= 15.0;
        } else {
            Integer index = VoidgloomBossTracker.INSTANCE.getIndex();
            boolean matched3 = score != null && score <= 2.5 && index != null && index <= 4;
            return flag && (currentPhase == VoidgloomSoulcryPlanner.Phase.FINISH || matched3 && this.isReadyPending());
        }
    }

    private void updateStateSecondary() {
        if (!this.isReadyCached()) {
            long timestampAlt = ServerTickClock.INSTANCE.getTimestampAlt();
            VoidgloomBossTracker.UnknownOption currentUnknownOption = VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption();
            ArmorStand armorStand2 = armorStand;
            if (armorStand2 != null && VoidgloomNukekubiTracker.INSTANCE.getItems().contains(armorStand2)) {
                if (timestampAlt - timestamp < 40L) {
                    vecSecondary = VoidgloomNukekubiTracker.INSTANCE.registerPosition(armorStand2);
                } else {
                    VoidgloomNukekubiTracker.INSTANCE.pruneEntriesList(armorStand2);
                }
            }
            boolean flag = currentUnknownOption == VoidgloomBossTracker.UnknownOption.BEAMS || currentPhase == VoidgloomSoulcryPlanner.Phase.MELEE || currentPhase == VoidgloomSoulcryPlanner.Phase.BOW;
            boolean matched = currentUnknownOption == VoidgloomBossTracker.UnknownOption.WINDOW && this.isReadyExtra();
            ArmorStand armorStand3 = VoidgloomSlayerMacroFeature.INSTANCE.getLookAtNukekubiHeads() && VoidgloomBossTracker.INSTANCE.getItemsSecondary().isEmpty() && flag && !matched ? (armorStand2 != null && VoidgloomNukekubiTracker.INSTANCE.getItems().contains(armorStand2) ? armorStand2 : this.getArmorStand()) : null;
            if (armorStand3 != armorStand2 && this.canHandleEnabled(armorStand2 != null && !VoidgloomNukekubiTracker.INSTANCE.getItems().contains(armorStand2))) {
                if (armorStand2 != null) {
                    NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Plan: done with a Nukekubi head after " + (timestampAlt - timestamp) + "t");
                }
                armorStand = armorStand3;
                timestamp = timestampAlt;
                Vec3 vec2;
                if (armorStand3 != null) {
                    vec2 = VoidgloomNukekubiTracker.INSTANCE.registerPosition(armorStand3);
                } else {
                    vec2 = null;
                }
                vecSecondary = vec2;
                int idx = tickCounter++;
                if (armorStand3 != null) {
                    NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Plan: looking at a Nukekubi head (" + VoidgloomNukekubiTracker.INSTANCE.getItems().size() + " alive, " + currentUnknownOption.name().toLowerCase(Locale.ROOT) + ")");
                }
            }
        }
    }

    private boolean isReadyCached() {
        if (currentPhase != VoidgloomSoulcryPlanner.Phase.CLOAKED) {
            if (!enabledSecondary) {
                return false;
            } else {
                enabledSecondary = false;
                vecSecondary = null;
                int idx = tickCounter++;
                return false;
            }
        } else {
            if (!enabledSecondary) {
                enabledSecondary = true;
                armorStand = null;
                int index = tickCounter++;
            }
            EnderMan enderMan = VoidgloomBossTracker.INSTANCE.getEnderMan();
            if (enderMan == null) {
                return true;
            } else {
                EnderMan enderMan2 = enderMan;
                Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
                vecSecondary = eyePosition.add(new Vec3(eyePosition.x - enderMan2.getX(), 0.0, eyePosition.z - enderMan2.getZ()).normalize().scale(8.0));
                return true;
            }
        }
    }

    private ArmorStand getArmorStand() {
        boolean flag = false;
        List items = VoidgloomNukekubiTracker.INSTANCE.getItems();
        Iterable iterable = items;
        Iterator it = iterable.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
                obj = item2;
            } else {
                ArmorStand armorStand2 = (ArmorStand) item2;
                float amount = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, VoidgloomNukekubiTracker.INSTANCE.registerPosition(armorStand2), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                do {
                    Object item3 = it.next();
                    ArmorStand armorStand3 = (ArmorStand) item3;
                    float amount2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, VoidgloomNukekubiTracker.INSTANCE.registerPosition(armorStand3), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                    if (Float.compare(amount, amount2) > 0) {
                        item2 = item3;
                        amount = amount2;
                    }
                } while (it.hasNext());
                obj = item2;
            }
        }
        obj = (ArmorStand) obj;
        if ((ArmorStand) obj == null) {
            return null;
        } else {
            ArmorStand armorStand4;
            armorStand4 = (ArmorStand) obj;
            label87: if (VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption() == VoidgloomBossTracker.UnknownOption.BEAMS) {
                if (SlayerVoidgloomLaserTracker.INSTANCE.isActive()) {
                    Long timestamp2 = VoidgloomLaserTracker.INSTANCE.getTimestamp();
                    if (timestamp2 != null && timestamp2 >= 90L) {
                        flag = true;
                        break label87;
                    }
                }
                flag = false;
            } else {
                label77: {
                    if (items.size() < 2) {
                        Iterable iterable2 = items;
                        boolean matched;
                        if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                            matched = false;
                        } else {
                            label106: {
                                for (Object item : iterable2) {
                                    ArmorStand armorStand5 = (ArmorStand) item;
                                    if (armorStand5.tickCount >= 100) {
                                        matched = true;
                                        break label106;
                                    }
                                }
                                matched = false;
                            }
                        }
                        if (!matched) {
                            flag = false;
                            break label77;
                        }
                    }
                    flag = true;
                }
            }
            boolean matched2 = flag;
            return matched2 ? armorStand4 : null;
        }
    }

    private boolean canHandleEnabled(boolean flag) {
        if (!SlayerVoidgloomLaserTracker.INSTANCE.isActive()) {
            return true;
        } else {
            int count = SlayerVoidgloomLaserTracker.INSTANCE.getCount();
            if (MinecraftAccessor.getPlayer().onGround()) {
                return flag ? count > 0 : count >= 10;
            } else {
                return flag && !VoidgloomSightTracker.INSTANCE.isEntry();
            }
        }
    }

    private boolean isReadyPending() {
        EnderMan enderMan = VoidgloomBossTracker.INSTANCE.getEnderMan();
        if (enderMan == null) {
            return false;
        } else {
            EnderMan enderMan2 = enderMan;
            double amount = VoidgloomEscapePlanner.INSTANCE.getAmount();
            return enderMan2.getBoundingBox().distanceToSqr(MinecraftAccessor.getPlayer().getEyePosition()) <= amount * amount;
        }
    }

    private void applyPhase(VoidgloomSoulcryPlanner.Phase phase) {
        if (phase != currentPhase) {
            currentPhase = phase;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Plan: " + phase + " (" + this.resolveLabelForPhase(phase) + ")");
        }
    }

    private String resolveLabelForPhase(VoidgloomSoulcryPlanner.Phase phase) {
        return switch(phase) {
            case LASERS ->
                {
                    VoidgloomLaserTracker.PrimaryStateData primaryNestedState = VoidgloomLaserTracker.INSTANCE.getPrimaryNestedState();
                    if (primaryNestedState != null) {
                        VoidgloomLaserTracker.PrimaryStateData primaryStateData = primaryNestedState;
                        double value = NebulaRuntime.computeDistance(primaryStateData.getCachedDistance() - (double) ServerTickClock.INSTANCE.getTimestampAlt(), 0);
                        double value2 = NebulaRuntime.computeDistance(INSTANCE.resolveDistanceForPhase(primaryStateData), 0);
                        String str = VoidgloomBossTracker.INSTANCE.getIndex() != null ? "shield up" : "no shield";
                        double value3 = value2;
                        double value4 = value;
                        yield "lasers in " + value4 + "t, walls here in " + value3 + "t, " + str;
                    }
                    yield "lasers up";
                }
            case LASERS_CLOSE ->
                "lasers end in " + VoidgloomLaserTracker.INSTANCE.getTimestamp() + "t, no shield follows";
            case SPAWN ->
                "boss spawning";
            case CLOSE_IN ->
                {
                    Double score = VoidgloomBossTracker.INSTANCE.getScore();
                    yield "shield breaks in ~" + (score != null ? NebulaRuntime.computeDistance(score, 0) : null) + "t, katana next" + this.getLabel();
                }
            case FINISH ->
                "katana in reach, " + VoidgloomBossTracker.INSTANCE.getIndex() + " hits left" + this.getLabel();
            case BOW, MELEE ->
                switchMappings + " for the " + VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption().name().toLowerCase(Locale.ROOT);
            case CLOAKED ->
                "Creeper Veil cast, running from the boss until the glyph is gone";
        };
    }

    private String getLabel() {
        EnderMan enderMan = VoidgloomBossTracker.INSTANCE.getEnderMan();
        if (enderMan == null) {
            return "";
        } else {
            EnderMan enderMan2 = enderMan;
            return ", d=" + NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), enderMan2.position()), 1);
        }
    }

    private void applyEnabled(boolean flag) {
        if (flag != enabled) {
            enabled = flag;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), flag ? "Plan: Soulcry free" : "Plan: holding Soulcry");
        }
    }

    public static enum Phase {

        SPAWN,
        MELEE,
        BOW,
        CLOSE_IN,
        FINISH,
        LASERS,
        LASERS_CLOSE,
        CLOAKED;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
