package zip.nebula.client.feature.hunting;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.Arrays;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.mining.AutoDrillRefuelTask;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.visuals.hud.LagDetectorFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.engine.StaticSpatialTarget;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AntMacroFeature extends MacroBase implements FeatureBase {

    public static final AntMacroFeature INSTANCE = new AntMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final Role role = Role.Premium;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final List ANT_STATS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Ant Stats", null, ((kotlin.jvm.functions.Function0) AntMacroFeature::shouldAntMacro), null, AntMacroFeature.AntHudSingletons.INSTANCE.getComposableContent(), 10, null));

    public static final MacroStatsTracker.NamedEntry antsKilledStat = INSTANCE.getSessionStats().getText("Ants Killed");

    public static final MacroStatsTracker.NamedEntry queensKilledStat = INSTANCE.getSessionStats().getText("Queens Killed");

    public static final MacroStatsTracker.NamedEntry antShardsStat = INSTANCE.getSessionStats().getText("Ant Shards");

    public static final MacroStatsTracker.NamedEntry queenAntShardsStat = INSTANCE.getSessionStats().getText("Queen Ant Shards");

    public static final KeybindSetting toggleAntMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Ant Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> AntMacroFeature.handleAntMacro(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final Regex DURATION_SECONDS_REGEX = new Regex("CHARM! You charmed the (Queen Ant|Ant) and received (\\d+) \\1 Shards?!");

    public static ArmorStand armorStand;

    public static ArmorStand activeArmorStand;

    public static boolean active;

    public static BlockPos targetPos;

    public static int waitingForAnts = -1;

    public static CooldownTimer cooldownTimer;

    public static final Map ENTRIES_BY_KEY = new LinkedHashMap();

    public static final Map ACTIVE_ENTRIES_BY_KEY = new LinkedHashMap();

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));

    public static final Unit handleBlockPos(BlockPos pos, String str) {
        INSTANCE.handleBlockPosNow(pos, "Couldn't walk to the anthill: " + str);
        return Unit.INSTANCE;
    }

    public final String getText() {
        String fightingPrimal = PrimalFearHandlerFeature.INSTANCE.getFightingPrimal();
        if (fightingPrimal == null) {
            fightingPrimal = JerryHandlerFeature.INSTANCE.getKillingJerry();
            if (fightingPrimal == null) {
                if (this.isPaused()) {
                    fightingPrimal = "Paused";
                } else if (AutoDrillRefuelTask.INSTANCE.isRunning()) {
                    fightingPrimal = "Refueling";
                } else if (cooldownTimer != null) {
                    fightingPrimal = "Waiting for Ants";
                } else if (activeArmorStand != null) {
                    fightingPrimal = "Clearing Queen's Ants";
                } else {
                    boolean flag;
                    if (armorStand != null) {
                        ArmorStand armorStand2 = armorStand;
                        flag = INSTANCE.hasArmorStand(armorStand2, "321fcf90d9090de8fd720cb2817a4dfdc2283e828fd44f8bfdc7ff9a8505cc");
                    } else {
                        flag = false;
                    }
                    fightingPrimal = flag ? (active ? "Approaching Queen Ant" : "Vacuuming Queen Ant") : (active ? "Approaching Ant" : (armorStand != null ? "Vacuuming Ant" : (waitingForAnts == -1 ? "Waiting for Ants" : (BlockMiningController.INSTANCE.isRunning() ? "Mining Anthill" : (targetPos != null ? "Approaching Anthill" : "Searching")))));
                }
            }
        }
        return fightingPrimal;
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    public static final Sequence collectSequence(ArmorStand armorStand2, LocalPlayer player, double doubleVal) {
        return SequencesKt.mapNotNull(CollectionsKt.asSequence(RangesKt.until(0, 24)), ((kotlin.jvm.functions.Function1) number -> AntMacroFeature.resolvePosition(armorStand2, doubleVal, player, ((java.lang.Number) number).intValue())));
    }

    private boolean hasArmorStand(ArmorStand armorStand2, String str) {
        String text = MobHeadTextureUtil.resolveLabelForEntity(armorStand2, null, 1, null);
        boolean flag;
        if (text != null) {
            String text2 = text;
            Object obj;
            try {
                byte[] byteVals = Base64.getDecoder().decode(text2);
                Charset UTF_8 = Charsets.UTF_8;
                obj = KotlinResultUtils.of(KotlinStdlib.containsSeq(new String(byteVals, UTF_8), str, false, 2));
            } catch (Throwable throwable) {
                obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            Boolean boolVal = false;
            flag = (Boolean) (KotlinResultUtils.isFailure(obj) ? boolVal : obj);
        } else {
            flag = false;
        }
        return flag;
    }

    public final MacroStatsTracker.NamedEntry getQueenAntShardsStat() {
        return queenAntShardsStat;
    }

    private void handleBlockPosNow(BlockPos pos, String str) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (((level != null) && (level.isLoaded(pos))) && !Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.POINTED_DRIPSTONE)) {
            this.updateAntMacro();
        } else {
            Map map = ACTIVE_ENTRIES_BY_KEY;
            CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
            map.put(pos, cooldownTimer2);
            targetPos = null;
            this.updateAntMacroNow();
            HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
            NebulaChatLogger.logText(this.getMacroName(), str + " Skipping it for 10 seconds.");
        }
    }


    public final MacroStatsTracker.NamedEntry getQueensKilledStat() {
        return queensKilledStat;
    }

    private boolean canItemStack(ItemStack stack) {
        return SkyBlockItemUtils.resolveCount(stack) >= 6;
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd7fd0} ({@code Java_zip_nebula_client_lllIlllllllIlIIllIlIlIIlllIIlIIIllllllllIlllIlIlllIlllllIIlllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIlllllllIlIIllIlIlIIlllIIlIIIllllllllIlllIlIlllIlllllIIlllllI}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();



    private void handleArmorStand(ArmorStand armorStand2) {
        boolean flag = false;
        PathfindingEngine pathfindingEngine = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Integer infinivacuum = PestVacuumController.INSTANCE.getINFINIVACUUM();
        if (infinivacuum == null) {
            this.handleText("You don't have any vacuum in the hotbar!");
        } else {
            int idx = infinivacuum;
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, this.getMacroName(), null, 4, null);
            if (player.getInventory().getSelectedSlot() == idx && !HotbarSwapManager.INSTANCE.isState()) {
                double value;
                double value2;
                Vec3 vec;
                double value3;
                boolean matched;
                label145: {
                    value = this.resolveItemStack(player.getInventory().getItem(idx));
                    value2 = RangesKt.coerceAtMost(RangesKt.coerceIn(value / 2.0, 3.0, 7.0), value);
                    vec = armorStand2.position().add(0.0, 0.5, 0.0);
                    value3 = this.computeArmorStand(armorStand2);
                    matched = this.computePosition(player.getEyePosition(), vec);
                    HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                    EntityHitResult entityHitResult = hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null;
                    if (hitResult instanceof EntityHitResult) {
                        Entity entity = entityHitResult.getEntity();
                        if (entity != null) {
                            Entity entity2 = entity;
                            flag = INSTANCE.canEntity(entity2);
                            break label145;
                        }
                    }
                    flag = false;
                }
                boolean matched2 = flag;
                if (value3 < value && !matched && !matched2) {
                    InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
                } else {
                    InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
                }
                if (value3 >= value) {
                    active = true;
                }
                if (value3 < value2) {
                    active = false;
                }
                if (active && value3 > 7.0) {
                    RotationHandle rotationHandle = RotationController.INSTANCE.getRotationHandle();
                    if (rotationHandle != null) {
                        RotationHandle rotationHandle2 = rotationHandle;
                        RotationHandle rotationHandle3 = rotationHandle2.getClientInterface() instanceof PositionAim ? rotationHandle2 : null;
                        if (rotationHandle3 != null) {
                            rotationHandle3.processTarget();
                        }
                    }
                } else if (Rotation.COMPANION.getRotationSecondary().computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null)) >= 15.0F) {
                    RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(vec, 0.5), new AimSettings(0.7, false), false, 4, null);
                }
                if (!active && !matched) {
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                    MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
                } else {
                    Vec3 vec2 = this.resolvePosition(armorStand2, value2);
                    if (vec2 == null) {
                        this.handleArmorStandNow(armorStand2, "No safe vacuum position near the Ant.");
                        return;
                    }
                    StaticSpatialTarget staticSpatialTarget;
                    label115: {
                        Vec3 vec3 = vec2;
                        pathfindingEngine = PathfindingEngine.INSTANCE;
                        staticSpatialTarget = MovementPathExecutor.INSTANCE.getPathGoal();
                        if (staticSpatialTarget != null) {
                            StaticSpatialTarget staticSpatialTarget2 = staticSpatialTarget;
                            PathfindingEngine pathfindingEngine2 = pathfindingEngine;
                            boolean matched3 = PathfindingEngine.INSTANCE.hasPathfindingEngine() && staticSpatialTarget2.getTargetPosition().distanceTo(vec3) <= 1.0 && staticSpatialTarget2.getTargetPosition().add(0.0, (double) player.getEyeHeight(), 0.0).distanceTo(vec) < value2 - 0.5 && PathGeometryHelper.INSTANCE.hasStandingClearance(staticSpatialTarget2.getTargetPosition());
                            pathfindingEngine = pathfindingEngine2;
                            staticSpatialTarget = matched3 ? staticSpatialTarget2 : null;
                            if ((matched3 ? staticSpatialTarget2 : null) != null) {
                                break label115;
                            }
                        }
                        staticSpatialTarget = SpatialTargetFactory.fromVec3(vec3);
                    }
                    SpatialTarget spatialTarget = staticSpatialTarget;
                    WalkSettings walkSettings = new WalkSettings(value3 <= 7.0);
                    PathfindingEngine.handlePathfindingEngine(pathfindingEngine, spatialTarget, null, new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> AntMacroFeature.handleArmorStand(armorStand2, (java.lang.String) str)), 0.4, walkSettings), 2, null);
                }
            } else {
                this.updateAntMacroNow();
            }
        }
    }

    @Override
    public void clearRuntimeState() {
        armorStand = null;
        boolean flag;
        if (targetPos != null) {
            BlockPos pos = targetPos;
            ClientLevel level = MinecraftAccessor.getLevel();
            flag = ((level != null) && (level.isLoaded(pos))) && !Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.POINTED_DRIPSTONE);
        } else {
            flag = false;
        }
        if (flag) {
            this.updateAntMacro();
        } else {
            this.updateAntMacroNow();
        }
        HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
    }

    public static final Unit handleArmorStand(ArmorStand armorStand2, String str) {
        INSTANCE.handleArmorStandNow(armorStand2, "Couldn't reach the Ant: " + str);
        return Unit.INSTANCE;
    }

    private void handleText(String str) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    private Integer resolveAntMacro() {
        Object obj = null;
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        Integer selectedSlot = inventory.getSelectedSlot();
        int idx = selectedSlot.intValue();
        Integer intVal = INSTANCE.canItemStack(inventory.getItem(idx)) ? selectedSlot : null;
        if (intVal == null) {
            Iterable intRange = new IntRange(0, 7);
            Iterator it = intRange.iterator();
            obj = null;
            while (it.hasNext()) {
                Object item = it.next();
                int index = ((Number) item).intValue();
                if (INSTANCE.canItemStack(inventory.getItem(index))) {
                    obj = item;
                    break;
                }
            }
            intVal = (Integer) obj;
        }
        return intVal;
    }

    private double computeArmorStand(ArmorStand armorStand2) {
        return MinecraftAccessor.getPlayer().getEyePosition().distanceTo(armorStand2.position().add(0.0, 0.5, 0.0));
    }

    private Vec3 resolvePosition(ArmorStand armorStand2, double doubleVal) {
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            Double[] doubleVals = new Double[] { doubleVal - 1.0, doubleVal / 2.0 };
            Sequence sequence = SequencesKt.filter(SequencesKt.flatMap(CollectionsKt.asSequence(CollectionsKt.listOf(doubleVals)), ((kotlin.jvm.functions.Function1) number -> AntMacroFeature.collectSequence(armorStand2, player2, ((java.lang.Number) number).doubleValue()))), ((kotlin.jvm.functions.Function1) vec -> AntMacroFeature.collectLocalPlayer(player2, armorStand2, doubleVal, (Vec3) vec)));
            Iterator it = sequence.iterator();
            if (!it.hasNext()) {
                player = null;
            } else {
                Object obj = it.next();
                if (!it.hasNext()) {
                    player = obj;
                } else {
                    Vec3 vec2 = (Vec3) obj;
                    double value = vec2.distanceTo(player2.position()) + Math.abs(vec2.y - player2.getY()) * 2.5;
                    do {
                        Object item = it.next();
                        Vec3 vec3 = (Vec3) item;
                        double value2 = vec3.distanceTo(player2.position()) + Math.abs(vec3.y - player2.getY()) * 2.5;
                        if (Double.compare(value, value2) > 0) {
                            obj = item;
                            value = value2;
                        }
                    } while (it.hasNext());
                    player = obj;
                }
            }
            return (Vec3)(player);
        }
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleAntMacroSetting;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd7fd0} ({@code Java_zip_nebula_client_lllIlllllllIlIIllIlIlIIlllIIlIIIllllllllIlllIlIlllIlllllIIlllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIlllllllIlIIllIlIlIIlllIIlIIIllllllllIlllIlIlllIlllllIIlllllI}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    public static final boolean shouldAntMacro() {
        return INSTANCE.getShowHud();
    }

    public static final Vec3 resolvePosition(BlockPos pos) {
        return PathGeometryHelper.findGroundBelowDefault(PathGeometryHelper.INSTANCE, WorldUtils.topCenterOf(pos), 0, 2, null);
    }

    public static final boolean collectLocalPlayer(LocalPlayer player, ArmorStand armorStand2, double doubleVal, Vec3 vec) {
        Vec3 vec2 = vec.add(0.0, (double) player.getEyeHeight(), 0.0);
        Vec3 vec3 = armorStand2.position().add(0.0, 0.5, 0.0);
        return vec2.distanceTo(vec3) < doubleVal - 0.5 && !INSTANCE.computePosition(vec2, vec3);
    }

    public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }


    public static final void handleBlockPos(BlockPos pos) {
        INSTANCE.handleBlockPosNow(pos, "Couldn't mine the targeted anthill.");
    }

    public static final boolean canEntry(Entry entry) {
        return CooldownTimer.hasElapsedWithDefaults((CooldownTimer) entry.getValue(), false, 1, null);
    }

    public static final Unit handleAntMacro(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    private void updateAntMacro() {
        targetPos = null;
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(15, DurationUnit.SECONDS));
        this.updateAntMacroNow();
        HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }





    @Override
    public Role getRequiredRole() {
        return role;
    }






    @Override
    public List getFeatureSettings() {
        return ANT_STATS;
    }

    public static final boolean collectBlockPos(BlockPos pos, LocalPlayer player, Vec3 vec) {
        return Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, 4.0, vec.add(0.0, (double) player.getEyeHeight(), 0.0), false, false, false, false, false, false, false, null, 2024, null) != null;
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        Object obj = null;
        boolean flag = false;
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            this.clearRuntimeState();
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            if (!AutoDrillRefuelTask.INSTANCE.isRunning()) {
                label416: {
                    Screen screen = MinecraftAccessor.getInstance().gui.screen();
                    if (screen != null) {
                        Component title = screen.getTitle();
                        if (title != null) {
                            String text = title.getString();
                            if (text != null) {
                                obj = NebulaRuntime.parseTextSecondary(text);
                                break label416;
                            }
                        }
                    }
                    obj = null;
                }
                if (Objects.equals(obj, "Ant")) {
                    SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                    this.clearRuntimeState();
                } else if (MinecraftAccessor.getInstance().gui.screen() == null && !InventoryTaskManager.INSTANCE.isRunning()) {
                    if (armorStand != null) {
                        ArmorStand armorStand2 = armorStand;
                        if (armorStand2.isAlive() && !armorStand2.isRemoved() && MobHeadTextureUtil.matchesEntityAlt(armorStand2)) {
                            if (armorStand2.distanceToSqr(player2) > 1024.0) {
                                boolean matched;
                                if (activeArmorStand != null) {
                                    ArmorStand armorStand3 = activeArmorStand;
                                    matched = armorStand2.distanceToSqr(armorStand3) <= 64.0;
                                } else {
                                    matched = false;
                                }
                                if (!matched) {
                                    INSTANCE.clearRuntimeState();
                                }
                            }
                        } else {
                            if (MinecraftAccessor.getInstance().options.keyUse.isDown() && armorStand2.level() == MinecraftAccessor.getLevel() && armorStand2.distanceToSqr(player2) <= 1024.0) {
                                antsKilledStat.applyDistance(1.0);
                                if (INSTANCE.hasArmorStand(armorStand2, "321fcf90d9090de8fd720cb2817a4dfdc2283e828fd44f8bfdc7ff9a8505cc")) {
                                    queensKilledStat.applyDistance(1.0);
                                }
                            }
                            INSTANCE.clearRuntimeState();
                        }
                    }
                    final kotlin.jvm.functions.Function1 captured1 = entry -> AntMacroFeature.canEntryNow((java.util.Map.Entry) entry);
                    ENTRIES_BY_KEY.entrySet().removeIf(((java.util.function.Predicate) arg -> AntMacroFeature.dispatchHandlerCallbackNow(captured1, arg)));
                    final kotlin.jvm.functions.Function1 captured2 = entry -> AntMacroFeature.canEntry((java.util.Map.Entry) entry);
                    ACTIVE_ENTRIES_BY_KEY.entrySet().removeIf(((java.util.function.Predicate) arg -> AntMacroFeature.dispatchHandlerCallback(captured2, arg)));
                    boolean matched2;
                    if (activeArmorStand != null) {
                        ArmorStand armorStand4 = activeArmorStand;
                        matched2 = !armorStand4.isAlive() || armorStand4.isRemoved() || !MobHeadTextureUtil.matchesEntityAlt(armorStand4) || armorStand4.level() != MinecraftAccessor.getLevel() || armorStand4.distanceToSqr(player2) > 1024.0;
                    } else {
                        matched2 = false;
                    }
                    if (matched2) {
                        activeArmorStand = null;
                    }
                    Sequence sequence = MobHeadTextureUtil.getSequence();
                    List list = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(sequence, AntMacroFeature.ArmorStandFilter.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> AntMacroFeature.canArmorStand((ArmorStand) armorStand))));
                    if (activeArmorStand != null) {
                        ArmorStand armorStand5 = activeArmorStand;
                        Iterable iterable = list;
                        boolean matched3;
                        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                            matched3 = true;
                        } else {
                            Iterator it = iterable.iterator();
                            matched3 = true;
                            while (it.hasNext()) {
                                Object item4 = it.next();
                                ArmorStand armorStand6 = (ArmorStand) item4;
                                if (INSTANCE.hasArmorStand(armorStand6, "88a51208885548fbbe08271148db3691f59e275a8d723be094b44d34ccfd9c85") && armorStand6.distanceToSqr(armorStand5) <= 25.0) {
                                    matched3 = false;
                                    break;
                                }
                            }
                        }
                        if (matched3) {
                            activeArmorStand = null;
                            INSTANCE.clearRuntimeState();
                            if (!ENTRIES_BY_KEY.containsKey(armorStand5)) {
                                armorStand = armorStand5;
                            }
                        } else {
                            boolean matched4;
                            if (armorStand != null) {
                                double distSq = armorStand.distanceToSqr(armorStand5);
                                matched4 = distSq > 25.0;
                            } else {
                                matched4 = false;
                            }
                            if (matched4) {
                                INSTANCE.clearRuntimeState();
                            }
                        }
                    }
                    Iterable iterable2 = list;
                    Collection list2 = new ArrayList();
                    for (Object item : iterable2) {
                        label367: {
                            ArmorStand armorStand7 = (ArmorStand) item;
                            if (armorStand7.tickCount >= 5 && !ENTRIES_BY_KEY.containsKey(armorStand7)) {
                                boolean matched5;
                                if (activeArmorStand != null) {
                                    ArmorStand armorStand8 = activeArmorStand;
                                    matched5 = INSTANCE.hasArmorStand(armorStand7, "88a51208885548fbbe08271148db3691f59e275a8d723be094b44d34ccfd9c85") && armorStand7.distanceToSqr(armorStand8) <= 25.0;
                                } else {
                                    matched5 = armorStand7.distanceToSqr(player2) <= 1024.0;
                                }
                                if (matched5) {
                                    flag = true;
                                    break label367;
                                }
                            }
                            flag = false;
                        }
                        if (flag) {
                            list2.add(item);
                        }
                    }
                    List list3 = (List) list2;
                    Object armorStand9;
                    if (armorStand != null) {
                        ArmorStand armorStand10 = armorStand;
                        Integer infinivacuum = PestVacuumController.INSTANCE.getINFINIVACUUM();
                        if (infinivacuum != null) {
                            int idx = infinivacuum.intValue();
                            double value = INSTANCE.resolveItemStack(player2.getInventory().getItem(idx));
                            if (INSTANCE.computeArmorStand(armorStand10) <= value + 3.0) {
                                armorStand9 = null;
                            } else {
                                Iterable iterable3 = list3;
                                Collection list4 = new ArrayList();
                                for (Object item2 : iterable3) {
                                    ArmorStand armorStand11 = (ArmorStand) item2;
                                    if (armorStand11 != armorStand10 && INSTANCE.computeArmorStand(armorStand11) < value && player2.hasLineOfSight(armorStand11)) {
                                        list4.add(item2);
                                    }
                                }
                                iterable3 = (List) list4;
                                Iterator it2 = iterable3.iterator();
                                if (!it2.hasNext()) {
                                    player = null;
                                } else {
                                    Object item5 = it2.next();
                                    if (!it2.hasNext()) {
                                        player = item5;
                                    } else {
                                        ArmorStand armorStand12 = (ArmorStand) item5;
                                        double distSq2 = armorStand12.distanceToSqr(player2);
                                        do {
                                            Object item6 = it2.next();
                                            ArmorStand armorStand13 = (ArmorStand) item6;
                                            double distSq3 = armorStand13.distanceToSqr(player2);
                                            if (Double.compare(distSq2, distSq3) > 0) {
                                                item5 = item6;
                                                distSq2 = distSq3;
                                            }
                                        } while (it2.hasNext());
                                        player = item5;
                                    }
                                }
                                armorStand9 = (player);
                            }
                        } else {
                            armorStand9 = null;
                        }
                    } else {
                        armorStand9 = null;
                    }
                    ArmorStand armorStand14 = ((ArmorStand) armorStand9);
                    ArmorStand armorStand15 = armorStand14;
                    if (armorStand14 == null) {
                        armorStand15 = armorStand;
                        if (armorStand == null) {
                            Iterable iterable4 = list3;
                            Comparator distanceComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            ArmorStand cmpArmorStand2 = (ArmorStand) _cmpB1;
            Iterable cmpItems2 = (list);
            int cmpIdx;
            if (cmpItems2 instanceof Collection && ((Collection) cmpItems2).isEmpty()) {
                cmpIdx = 0;
            } else {
                int cmpIdx2 = 0;
                for (Object cmpItem : cmpItems2) {
                    ArmorStand cmpArmorStand3 = (ArmorStand) cmpItem;
                    if (cmpArmorStand3 != cmpArmorStand2 && cmpArmorStand3.distanceToSqr(cmpArmorStand2) <= 4.0) {
                        if (++cmpIdx2 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                cmpIdx = cmpIdx2;
            }
            Comparable cmpComparable = cmpIdx;
            cmpArmorStand2 = (ArmorStand) _cmpA1;
            Comparable cmpComparable2 = cmpComparable;
            cmpItems2 = (list);
            if (cmpItems2 instanceof Collection && ((Collection) cmpItems2).isEmpty()) {
                cmpIdx = 0;
            } else {
                int cmpIdx3 = 0;
                for (Object cmpItem2 : cmpItems2) {
                    ArmorStand cmpArmorStand4 = (ArmorStand) cmpItem2;
                    if (cmpArmorStand4 != cmpArmorStand2 && cmpArmorStand4.distanceToSqr(cmpArmorStand2) <= 4.0) {
                        if (++cmpIdx3 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                cmpIdx = cmpIdx3;
            }
            return ComparisonsKt.compareValues(cmpComparable2, cmpIdx);
        });
                            armorStand15 = (ArmorStand) CollectionsKt.minWithOrNull(iterable4, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
            int cmpIdx4 = (distanceComparator).compare(_cmpA2, _cmpB2);
            int cmpIdx22;
            if (cmpIdx4 != 0) {
                cmpIdx22 = cmpIdx4;
            } else {
                ArmorStand cmpArmorStand22 = (ArmorStand) _cmpA2;
                Comparable cmpComparable3 = cmpArmorStand22.distanceToSqr((player2));
                cmpArmorStand22 = (ArmorStand) _cmpB2;
                Comparable cmpComparable22 = cmpComparable3;
                cmpIdx22 = ComparisonsKt.compareValues(cmpComparable22, cmpArmorStand22.distanceToSqr((player2)));
            }
            return cmpIdx22;
        }));
                        }
                    }
                    ArmorStand armorStand16 = armorStand15;
                    if (armorStand16 != null) {
                        if (!Objects.equals(armorStand, armorStand16)) {
                            this.updateAntMacroNow();
                            targetPos = null;
                            cooldownTimer = null;
                            armorStand = armorStand16;
                        }
                        this.handleArmorStand(armorStand16);
                    } else {
                        if (activeArmorStand == null) {
                            Iterable iterable5 = list;
                            boolean matched6;
                            if (iterable5 instanceof Collection && ((Collection) iterable5).isEmpty()) {
                                matched6 = false;
                            } else {
                                label452: {
                                    for (Object item3 : iterable5) {
                                        ArmorStand armorStand17 = (ArmorStand) item3;
                                        if (armorStand17.distanceToSqr(player2) <= 1024.0) {
                                            matched6 = true;
                                            break label452;
                                        }
                                    }
                                    matched6 = false;
                                }
                            }
                            if (!matched6) {
                                CooldownTimer cooldownTimer2 = cooldownTimer;
                                if (cooldownTimer2 == null) {
                                    if (PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
                                        PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
                                        return;
                                    }
                                    if (JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
                                        JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
                                        return;
                                    }
                                    if (waitingForAnts == -1) {
                                        this.updateAntMacroNow();
                                        return;
                                    }
                                    this.updateAntMacroSafe();
                                    return;
                                }
                                if (!LagDetectorFeature.INSTANCE.isUiState() && !ServerTickTracker.INSTANCE.isLaggingOverMs(300L) && !(ServerPingTracker.INSTANCE.getDistancePrimary() > 500.0)) {
                                    float averageTps = ServerTickTracker.INSTANCE.getAverageTps();
                                    if (!(2.0F <= averageTps) || (!(averageTps <= 16.0F))) {
                                        if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer2, false, 1, null)) {
                                            INSTANCE.handleText("No Ant spawned within 15 seconds of breaking the anthill.");
                                        }
                                        return;
                                    }
                                }
                                cooldownTimer2.reset();
                                return;
                            }
                        }
                        this.updateAntMacroNow();
                    }
                } else {
                    this.clearRuntimeState();
                }
            }
        }
    }

    public static final boolean canEntryNow(Entry entry) {
        return CooldownTimer.hasElapsedWithDefaults((CooldownTimer) entry.getValue(), false, 1, null) || !MobHeadTextureUtil.matchesEntityAlt((Entity) entry.getKey());
    }

    private void updateAntMacroNow() {
        active = false;
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        BlockMiningController.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
    }

    public static final boolean dispatchHandlerCallbackNow(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final MacroStatsTracker.NamedEntry getAntsKilledStat() {
        return antsKilledStat;
    }

    public AntMacroFeature() {
        super("Ant Macro", HuntingModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(AntMacroFeature.class, "showHud", "getShowHud()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfd7fd0}
     * JNI Export: {@code Java_zip_nebula_client_lllIlllllllIlIIllIlIlIIlllIIlIIIllllllllIlllIlIlllIlllllIIlllllI__00024obliqa}
     * Original Class: {@code zip/nebula/client/lllIlllllllIlIIllIlIlIIlllIIlIIIllllllllIlllIlIlllIlllllIIlllllI}
     */
    private static native void $obliqa();

    private boolean computePosition(Vec3 vec, Vec3 vec2) {
        Vec3 vec3 = vec.add(vec2.subtract(vec).normalize().scale(Math.min(vec.distanceTo(vec2), MinecraftAccessor.getPlayer().entityInteractionRange())));
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(new AABB(vec, vec3).inflate(1.0));
        Iterator it = sequence.iterator();
        boolean flag;
        flag = false;
        while (it.hasNext()) {
            Object obj = it.next();
            Entity entity = (Entity) obj;
            AABB bounds = entity.getBoundingBox().inflate((double) entity.getPickRadius());
            if (INSTANCE.canEntity(entity) && (bounds.contains(vec) || bounds.clip(vec, vec3).isPresent())) {
                flag = true;
                break;
            }
        }
        return flag;
    }

    public static final void handleBlockPosNow(BlockPos pos) {
        if (Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.POINTED_DRIPSTONE) && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, 4.5, null, false, false, false, false, false, false, false, null, 2028, null) == null) {
            INSTANCE.handleBlockPosNow(pos, "Can't reach the anthill from the mining position.");
        }
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private double resolveItemStack(ItemStack stack) {
        return PestVacuumController.INSTANCE.resolveDistance(stack) - 2.0;
    }

    private boolean canEntity(Entity entity) {
        return entity instanceof RemotePlayer && !MobHeadTextureUtil.matchesPlayerPrimary((Player) entity);
    }

    private void handleArmorStandNow(ArmorStand armorStand2, String str) {
        Map map = ENTRIES_BY_KEY;
        CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
        map.put(armorStand2, cooldownTimer2);
        this.clearRuntimeState();
        NebulaChatLogger.logText(this.getMacroName(), str + " Skipping it for 10 seconds.");
    }

    private void updateAntMacroSafe() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
        int idx = waitingForAnts;
        if (((0 <= idx) && (idx < 9)) && !player.getInventory().getItem(waitingForAnts).isEmpty()) {
            if (targetPos == null) {
                if (!ACTIVE_ENTRIES_BY_KEY.isEmpty() && !CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                    return;
                }
                timeoutTimer.reset();
                Vec3 vec2 = player.position();
                double value = 32.0;
                List list = new ArrayList();
                Vec3 vec3 = vec2;
                int index = (int) value + 1;
                int x = (int) vec2.x;
                int y = (int) vec2.y;
                int z = (int) vec2.z;
                double value2 = value * value;
                int index2 = x - index;
                int index3 = y - index;
                int index4 = z - index;
                int index5 = x + index;
                int index6 = y + index;
                int index7 = z + index;
                CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index2, index3, index4, index5, index6, index7, mutableBlockEntry -> {
                    boolean matched;
                    label331: {
                        BlockState blockState = mutableBlockEntry.state;

                        BlockPos pos2 = mutableBlockEntry.pos;
                        double value3 = (double) pos2.getX() + 0.5 - vec3.x;
                        double value4 = (double) pos2.getY() + 0.5 - vec3.y;
                        double value5 = (double) pos2.getZ() + 0.5 - vec3.z;
                        if (value3 * value3 + value4 * value4 + value5 * value5 <= value2) {
                            if (Objects.equals(blockState.getBlock(), Blocks.POINTED_DRIPSTONE) && MinecraftAccessor.getLevel().isLoaded(pos2)) {
                                matched = true;
                                break label331;
                            }
                        }
                        matched = false;
                    }
                    if (matched) {
                        list.add(mutableBlockEntry.toImmutablePos());
                    }
                });
                if (list.isEmpty()) {
                    if (!ACTIVE_ENTRIES_BY_KEY.isEmpty()) {
                        return;
                    }
                    this.handleText("No pointed anthill found within 32 blocks.");
                    return;
                }
                Iterable iterable = list;
                Collection list2 = new ArrayList();
                for (Object item : iterable) {
                    BlockPos pos3 = (BlockPos) item;
                    if (!ACTIVE_ENTRIES_BY_KEY.containsKey(pos3)) {
                        list2.add(item);
                    }
                }
                Iterable iterable2 = (List) list2;
                Iterator it = iterable2.iterator();
                Object obj;
                if (!it.hasNext()) {
                    obj = null;
                } else {
                    Object item2 = it.next();
                    if (!it.hasNext()) {
                        obj = item2;
                    } else {
                        BlockPos pos4 = (BlockPos) item2;
                        double value6 = pos4.distToCenterSqr(player.position());
                        do {
                            Object item3 = it.next();
                            BlockPos pos5 = (BlockPos) item3;
                            double value7 = pos5.distToCenterSqr(player.position());
                            if (Double.compare(value6, value7) > 0) {
                                item2 = item3;
                                value6 = value7;
                            }
                        } while (it.hasNext());
                        obj = item2;
                    }
                }
                targetPos = (BlockPos) obj;
            }
            if (targetPos != null) {
                BlockPos pos6 = targetPos;
                if (!MinecraftAccessor.getLevel().isLoaded(pos6)) {
                    this.handleBlockPosNow(pos6, "The targeted anthill is no longer loaded.");
                } else if (!Objects.equals(WorldUtils.getBlockStateOrCached(pos6).getBlock(), Blocks.POINTED_DRIPSTONE)) {
                    this.updateAntMacro();
                } else {
                    HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, waitingForAnts, this.getMacroName(), null, 4, null);
                    if (player.getInventory().getSelectedSlot() != waitingForAnts || HotbarSwapManager.INSTANCE.isState()) {
                        this.updateAntMacroNow();
                    } else if (!this.canItemStack(player.getInventory().getItem(waitingForAnts))) {
                        this.handleText("The mining tool is no longer in the hotbar.");
                    } else if (SkyBlockItemUtils.resolveText(player.getInventory().getSelectedItem()).contains("DRILL") && AutoDrillRefuelTask.INSTANCE.canHandleCount(0)) {
                        this.updateAntMacroFast();
                    } else if (!BlockMiningController.INSTANCE.isRunning()) {
                        if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos6, 4.5, null, false, false, false, false, false, false, false, null, 2028, null) != null) {
                            this.updateAntMacroNow();
                            BlockMiningController.INSTANCE.executeNativeBlockPos(pos6, new BlockMiningController.MiningSettings(((Runnable) AntMacroFeature::updateAntMacroDirect), ((Runnable) () -> AntMacroFeature.handleBlockPos(pos6))));
                        } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                            Vec3 vec4 = WorldUtils.centerOf(pos6);
                            double value8 = 4.5;
                            List list3 = new ArrayList();
                            Vec3 vec5 = vec4;
                            int index8 = (int) value8 + 1;
                            int x2 = (int) vec4.x;
                            int y2 = (int) vec4.y;
                            int z2 = (int) vec4.z;
                            double value9 = value8 * value8;
                            int index9 = x2 - index8;
                            int index10 = y2 - index8;
                            int index11 = z2 - index8;
                            int index12 = x2 + index8;
                            int index13 = y2 + index8;
                            int index14 = z2 + index8;
                            CachedBlockAccessor cachedBlockAccessor2 = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                            BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor2, index9, index10, index11, index12, index13, index14, mutableBlockEntry2 -> {
                                boolean matched2;
                                label248: {
                                    BlockState blockState2 = mutableBlockEntry2.state;

                                    BlockPos pos7 = mutableBlockEntry2.pos;
                                    double value10 = (double) pos7.getX() + 0.5 - vec5.x;
                                    double value11 = (double) pos7.getY() + 0.5 - vec5.y;
                                    double value12 = (double) pos7.getZ() + 0.5 - vec5.z;
                                    if (value10 * value10 + value11 * value11 + value12 * value12 <= value9) {
                                        if (MinecraftAccessor.getLevel().isLoaded(pos7) && !blockState2.getCollisionShape(MinecraftAccessor.getLevel(), pos7).isEmpty()) {
                                            matched2 = true;
                                            break label248;
                                        }
                                    }
                                    matched2 = false;
                                }
                                if (matched2) {
                                    list3.add(mutableBlockEntry2.toImmutablePos());
                                }
                            });
                            Sequence sequence = SequencesKt.filter(SequencesKt.mapNotNull(CollectionsKt.asSequence(list3), ((kotlin.jvm.functions.Function1) pos -> AntMacroFeature.resolvePosition((BlockPos) pos))), ((kotlin.jvm.functions.Function1) vec -> AntMacroFeature.collectBlockPos(pos6, player, (Vec3) vec)));
                            Iterator it2 = sequence.iterator();
                            Object item4;
                            if (!it2.hasNext()) {
                                item4 = null;
                            } else {
                                Object item5 = it2.next();
                                if (!it2.hasNext()) {
                                    item4 = item5;
                                } else {
                                    Vec3 vec6 = (Vec3) item5;
                                    double distance = vec6.distanceTo(player.position());
                                    do {
                                        Object item6 = it2.next();
                                        Vec3 vec7 = (Vec3) item6;
                                        double distance2 = vec7.distanceTo(player.position());
                                        if (Double.compare(distance, distance2) > 0) {
                                            item5 = item6;
                                            distance = distance2;
                                        }
                                    } while (it2.hasNext());
                                    item4 = item5;
                                }
                            }
                            item4 = (Vec3) item4;
                            if ((Vec3) item4 == null) {
                                this.handleBlockPosNow(pos6, "No reachable mining position for the anthill.");
                            } else {
                                Vec3 vec8 = (Vec3) item4;
                                item4 = PathfindingEngine.INSTANCE;
                                SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec8);
                                Runnable task = () -> AntMacroFeature.handleBlockPosNow(pos6);
                                PathfindingEngine.handlePathfindingEngineAlt((PathfindingEngine) item4, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> AntMacroFeature.handleBlockPos(pos6, (java.lang.String) str)), 0.4), null, 10, null);
                            }
                        }
                    }
                }
            }
        } else {
            this.handleText("The mining tool is no longer in the hotbar.");
        }
    }

    public static final Vec3 resolvePosition(ArmorStand armorStand2, double doubleVal, LocalPlayer player, int idx) {
        double value = (Math.PI * 2) * (double) idx / (double) 24;
        Vec3 vec = armorStand2.position().add(doubleVal * Math.cos(value), 0.0, doubleVal * Math.sin(value));
        if (!MinecraftAccessor.getLevel().isLoaded(WorldUtils.toBlockPos(vec))) {
            return null;
        } else {
            Vec3 vec2 = PathGeometryHelper.INSTANCE.findGroundBelow(vec.add(0.0, 1.0, 0.0), 4);
            if (vec2 == null) {
                vec2 = !WorldUtils.getBlockStateOrCached(WorldUtils.toBlockPos(vec)).getFluidState().isEmpty() && MinecraftAccessor.getLevel().noCollision(player, player.getBoundingBox().move(vec.subtract(player.position())).inflate(0.03, 0.0, 0.03)) ? vec : null;
            }
            return vec2;
        }
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (!this.isPaused()) {
            MatchResult match = DURATION_SECONDS_REGEX.matchEntire(str);
            if (match != null) {
                MatchResult match2 = match;
                Integer parsedInt = StringsKt.toIntOrNull((String) match2.getGroupValues().get(2));
                if (parsedInt != null) {
                    int idx = parsedInt;
                    (Objects.equals(match2.getGroupValues().get(1), "Queen Ant") ? queenAntShardsStat : antShardsStat).applyDistance((double) idx);
                }
            }
        }
        if (str.startsWith("You need a tool with a Breaking Power of")) {
            this.handleText(str);
        } else {
            if (!this.isPaused() && str.startsWith("The Ants are protecting their Queen! You'll have to kill them first!") && armorStand != null) {
                ArmorStand armorStand2 = armorStand;
                ArmorStand armorStand3 = INSTANCE.hasArmorStand(armorStand2, "321fcf90d9090de8fd720cb2817a4dfdc2283e828fd44f8bfdc7ff9a8505cc") ? armorStand2 : null;
                if (armorStand3 != null) {
                    ArmorStand armorStand4 = armorStand3;
                    activeArmorStand = armorStand4;
                    INSTANCE.clearRuntimeState();
                }
            }
            if (!this.isPaused() && !AutoDrillRefuelTask.INSTANCE.isRunning()) {
                boolean matched;
                label70: {
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if (player != null) {
                        Inventory inventory = player.getInventory();
                        if (inventory != null) {
                            matched = inventory.getSelectedSlot() == waitingForAnts;
                            break label70;
                        }
                    }
                    matched = false;
                }
                if (matched && SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem()).contains("DRILL") && AutoDrillRefuelTask.INSTANCE.canHandleLabel(str)) {
                    this.updateAntMacroFast();
                }
            }
        }
    }

    public static final void updateAntMacroDirect() {
        INSTANCE.updateAntMacro();
    }

    public static final boolean canArmorStand(ArmorStand armorStand2) {
        return armorStand2.isAlive() && !armorStand2.isRemoved() && (INSTANCE.hasArmorStand(armorStand2, "88a51208885548fbbe08271148db3691f59e275a8d723be094b44d34ccfd9c85") || INSTANCE.hasArmorStand(armorStand2, "321fcf90d9090de8fd720cb2817a4dfdc2283e828fd44f8bfdc7ff9a8505cc"));
    }

    private void updateAntMacroFast() {
        this.updateAntMacroNow();
        HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            this.handleText("The drill is out of fuel. A Booster Cookie is required to refuel using the Bazaar.");
        } else {
            AutoDrillRefuelTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, new AutoDrillRefuelTask.Settings("", true, waitingForAnts));
        }
    }


    public final MacroStatsTracker.NamedEntry getAntShardsStat() {
        return antShardsStat;
    }


    public static final class ArmorStandFilter implements Function1 {

        public static final AntMacroFeature.ArmorStandFilter INSTANCE = new AntMacroFeature.ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }


   public final static class AntHudSingletons {
      public static final AntMacroFeature.AntHudSingletons INSTANCE = new AntMacroFeature.AntHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-1147062408, false, ((kotlin.jvm.functions.Function2) (composer, number) -> AntMacroFeature.AntHudSingletons.renderAntHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderAntHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            AntMacroHudOverlay.renderAntMacro(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }

    public static final class AntMacroHudOverlay {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderAntMacro(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(-931843119);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
             Object obj = composer2.consume(local_hud_edit_mode);
             boolean matched = (Boolean)obj;
             HudLayoutRegistry.INSTANCE.getTimestamp();
             String str = matched ? "Vacuuming Ant" : AntMacroFeature.INSTANCE.getText();
             String text = "Ant Macro";
             String text2 = "infini_vacuum_hooverius.png";
             Object item = null;
             String text3 = str;
             long val = 0L;
             obj = composer2.rememberedValue();
             Object item2;
             if (obj == Composer.Companion.getEmpty()) {
                long val2 = 0L;
                Object item3 = null;
                String text4 = "infini_vacuum_hooverius.png";
                String text5 = "Ant Macro";
                Function0 action = AntMacroHudOverlay::resolveMacroHud;
                text = text5;
                text2 = text4;
                item = item3;
                text3 = str;
                val = val2;
                composer2.updateRememberedValue(action);
                item2 = action;
             } else {
                item2 = obj;
             }

             MacroHudComponents.renderSection(
                text,
                text2,
                (Painter)item,
                text3,
                val,
                (Function0)item2,
                "BETA",
                0.0F,
                true,
                false,
                ComposableLambdaKt.rememberComposableLambda(860860528, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> AntMacroHudOverlay.renderAntMacro(matched, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                composer2,
                102432822,
                6,
                660
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> AntMacroHudOverlay.renderAntMacro(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final float resolveMacroHud() {
          return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Hunting);
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderAntMacro(boolean flag, ColumnScope columnScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             String str;
             if (flag) {
                str = "252";
             } else {
                String text = "%,.0f";
                Object[] objs = new Object[]{AntMacroFeature.INSTANCE.getAntShardsStat().getDistancePrimary() + AntMacroFeature.INSTANCE.getQueenAntShardsStat().getDistancePrimary()};
                str = String.format(text, objs);
             }

             MacroHudComponents.renderSection("Shards / HR", str, 0L, composer, 6, 4);
             HudStat[] hudStats = new HudStat[4];
             HudStat hudStat = null;
             String text2;
             if (flag) {
                text2 = "36";
             } else {
                String text3 = "%,.0f";
                Object[] objs2 = new Object[]{AntMacroFeature.INSTANCE.getAntShardsStat().getDistance()};
                text2 = String.format(text3, objs2);
             }

             hudStat = new HudStat("Ant Shards", text2);
             hudStats[0] = hudStat;
             if (flag) {
                text2 = "90";
             } else {
                String text4 = "%,.0f";
                Object[] objs3 = new Object[]{AntMacroFeature.INSTANCE.getAntsKilledStat().getDistance()};
                text2 = String.format(text4, objs3);
             }

             hudStat = new HudStat("Ants Killed", text2);
             hudStats[1] = hudStat;
             hudStats[2] = MacroHudComponents.rememberUiValuePrimary(AntMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
             hudStats[3] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Hunting);
             List list = CollectionsKt.listOf(hudStats);
             hudStats = new HudStat[4];
             HudStat hudStat2 = null;
             String text5;
             if (flag) {
                text5 = "6";
             } else {
                String text6 = "%,.0f";
                Object[] objs4 = new Object[]{AntMacroFeature.INSTANCE.getQueenAntShardsStat().getDistance()};
                text5 = String.format(text6, objs4);
             }

             hudStat2 = new HudStat("Queen Ant Shards", text5);
             hudStats[0] = hudStat2;
             if (flag) {
                text5 = "3";
             } else {
                String text7 = "%,.0f";
                Object[] objs5 = new Object[]{AntMacroFeature.INSTANCE.getQueensKilledStat().getDistance()};
                text5 = String.format(text7, objs5);
             }

             hudStat2 = new HudStat("Queens Killed", text5);
             hudStats[1] = hudStat2;
             hudStats[2] = flag
                ? new HudStat("Session Time", "10m 00s")
                : MacroHudComponents.createSessionTime(AntMacroFeature.INSTANCE.getSessionStats());
             hudStats[3] = flag ? new HudStat("Next Break", "15m 00s") : MacroHudComponents.resolveTarget();
             MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       public static final Unit renderAntMacro(int idx, Composer composer, int changed) {
          renderAntMacro(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }
    }
}
