package zip.nebula.client.feature.dojo;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class StaminaChallengeFeature implements FeatureBase {

    public static final StaminaChallengeFeature INSTANCE = new StaminaChallengeFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] { new PropertyReference1Impl(StaminaChallengeFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(StaminaChallengeFeature.class, "showPlan", "getShowPlan()Z", 0) };

    public static final SettingCategory staminaChallengeCategory = ConfigManager.getOrCreateCategoryWithDefaults(DojoModule.INSTANCE.getConfigManager(), "Stamina Challenge", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Wall Dodge", "Moves through the holes in the Stamina challenge's walls.", null, null, 24, null);

    public static final ToggleSetting showPlanSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Plan", "Marks the hole to go through in each wall coming, the other holes, and where to wait for it, with or without Wall Dodge.", null, null, 24, null);

    public static final List items;

    public static final Color TINT_COLOR = new Color(60, 255, 120, 70);

    public static final Color TINT_COLOR_PRIMARY = new Color(60, 255, 120);

    public static final Color TINT_COLOR_SECONDARY = new Color(255, 200, 0, 25);

    public static final Color TINT_COLOR_FALLBACK = new Color(255, 200, 0, 140);

    public static final Color TINT_COLOR_EXTRA = new Color(0, 200, 255, 90);

    public static final Color TINT_COLOR_AUX = new Color(0, 200, 255);

    public static final Set itemSet;

    public static final MutableBlockPos mutableBlockPos = new MutableBlockPos();

    public static final HashSet seenSet = new HashSet();

    public static final ArrayList entries = new ArrayList();

    public static final HashMap cacheMap = new HashMap();

    public static StaminaChallengeFeature.DataHolderSecondary dataHolderSecondary;

    public static List itemsPrimary = CollectionsKt.emptyList();

    public static final HashMap cacheMapPrimary = new HashMap();

    public static final HashMap cacheMapSecondary = new HashMap();

    public static boolean enabled;

    public static boolean enabledPrimary;

    public static boolean enabledSecondary;

    public static boolean enabledFallback;

    public static BlockPos blockPos;

    public static int count;

    public static IntRange intRange = new IntRange(0, 0);

    public static IntRange intRangePrimary = new IntRange(0, 0);

    public static int tickCounter = 1;

    public static long timestamp;

    public static double distance = 10.0;

    public static Float factor;

    public static Rotation rotation;

    public static long timestampPrimary = Long.MIN_VALUE;

    public static List itemsSecondary = CollectionsKt.emptyList();

    public static double distancePrimary;

    public static StaminaChallengeFeature.DataHolderPrimary dataHolderPrimary;

    public static boolean enabledExtra;

    public static StaminaChallengeFeature.Launch launch;

    public static long timestampSecondary;

    public static int countPrimary = -1;

    public static int countSecondary;

    public static int countFallback = -1;

    public static int countExtra = -1;

    public static int tickCounterPrimary;

    public static int tickCounterSecondary;

    public static final ArrayDeque queue = new ArrayDeque();

    StaminaChallengeFeature.Trial resolveTrialForPlayer(LocalPlayer player, StaminaChallengeFeature.Pass pass, StaminaChallengeFeature.Opening opening, int idx, boolean flag, double doubleVal, double doubleVal2) {
        return StaminaChallengeTasks.resolveTrialForPlayer(this, player, pass, opening, idx, flag, doubleVal, doubleVal2);
    }

    void updateState() {
        if (enabledFallback) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            enabledFallback = false;
        }
    }

    double resolveDistanceForPlayer(LocalPlayer player, StaminaChallengeFeature.Option option, double doubleVal) {
        return StaminaChallengeTasks.resolveDistanceForPlayer(this, player, option, doubleVal);
    }

    StaminaChallengeFeature.Window resolveWindowForPlayer(LocalPlayer player, DataHolderFallback dataHolderFallback) {
        return this.computeWindow(dataHolderFallback, this.resolveDistanceForPlayerSecondary(player, dataHolderFallback.getOption()));
    }

    final boolean checkNativePlayer(LocalPlayer player) {
        if (!player.onGround()) {
            return false;
        }
        net.minecraft.client.multiplayer.ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return false;
        }
        BlockPos playerPos = player.blockPosition();
        BlockPos bestCenter = null;
        double bestDistSq = Double.MAX_VALUE;
        for (int dx = -10; dx <= 10; dx++) {
            for (int dy = -5; dy <= 5; dy++) {
                for (int dz = -10; dz <= 10; dz++) {
                    mutableBlockPos.set(playerPos.getX() + dx, playerPos.getY() + dy, playerPos.getZ() + dz);
                    if (level.getBlockState(mutableBlockPos).is(net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS)) {
                        double dSq = mutableBlockPos.distSqr(playerPos);
                        if (bestCenter == null || dSq < bestDistSq) {
                            bestCenter = mutableBlockPos.immutable();
                            bestDistSq = dSq;
                        }
                    }
                }
            }
        }
        if (bestCenter == null) {
            return false;
        }
        blockPos = bestCenter;
        count = bestCenter.getY() + 1;
        int minX = bestCenter.getX();
        int maxX = bestCenter.getX();
        int minZ = bestCenter.getZ();
        int maxZ = bestCenter.getZ();
        while (minX > bestCenter.getX() - 20 && this.canHandleCount(minX - 1, bestCenter.getY(), bestCenter.getZ())) minX--;
        while (maxX < bestCenter.getX() + 20 && this.canHandleCount(maxX + 1, bestCenter.getY(), bestCenter.getZ())) maxX++;
        while (minZ > bestCenter.getZ() - 20 && this.canHandleCount(bestCenter.getX(), bestCenter.getY(), minZ - 1)) minZ--;
        while (maxZ < bestCenter.getZ() + 20 && this.canHandleCount(bestCenter.getX(), bestCenter.getY(), maxZ + 1)) maxZ++;
        intRange = new IntRange(minX, maxX);
        intRangePrimary = new IntRange(minZ, maxZ);
        return true;
    }

    double computeDistance(DataHolderFallback dataHolderFallback, int idx, double doubleVal, double doubleVal2) {
        return this.resolveDistanceForCount(dataHolderFallback.getCountPrimary() + idx * this.computeCount(dataHolderFallback, doubleVal, doubleVal2), idx);
    }

    public static final boolean matchesDataHolderFallback(DataHolderFallback dataHolderFallback, StaminaChallengeFeature.Pass pass) {
        return pass.getWall() == dataHolderFallback;
    }

    boolean canHandleDataHolderFallback(DataHolderFallback dataHolderFallback, int idx, int index) {
        return dataHolderFallback.getOption() == StaminaChallengeFeature.Option.X ? this.canHandleCount(dataHolderFallback.getCountPrimary(), count + index, idx) : this.canHandleCount(idx, count + index, dataHolderFallback.getCountPrimary());
    }

    void updateStatePrimary() {
        if (!enabledSecondary) {
            enabledSecondary = true;
            int count2 = DojoArenaState.INSTANCE.getCount();
            Integer index = DojoArenaState.INSTANCE.getIndex();
            long val = timestamp;
            Integer intVal = index;
            NebulaChatLogger.logText("Dojo Stamina", count2 + " points reach " + intVal + " on tick " + val + ", standing still for a wall to end the test");
        }
        dataHolderSecondary = null;
        itemsPrimary = CollectionsKt.emptyList();
        this.updateState();
    }

    String resolveLabelForPlayer(LocalPlayer player, DataHolderFallback dataHolderFallback) {
        return StaminaChallengeTasks.resolveLabelForPlayer(this, player, dataHolderFallback);
    }

    void applyLabel(String str) {
        StaminaChallengeTasks.applyLabel(this, str);
    }

    public static final Integer resolveIndexForFunction(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final boolean matchesFunction(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    void applyPlayer(LocalPlayer player) {
        StaminaChallengeTasks.applyPlayer(this, player);
    }

    static final Comparable resolveComparableForHole(StaminaChallengeFeature.Hole hole) {
        return hole.getOpening() != null;
    }

    public static final boolean matchesFunctionPrimary(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    long resolveTimestampForCount(int idx, int index) {
        return (long) idx << 32 | (long) index & 4294967295L;
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        StaminaChallengeTasks.onRender3DEvent(this, render3DEvent);
    }

    boolean canHandleDataHolderFallback(DataHolderFallback dataHolderFallback, int idx) {
        return StaminaChallengeTasks.canHandleDataHolderFallback(this, dataHolderFallback, idx);
    }

    public static final boolean matchesOption(StaminaChallengeFeature.Option option, LocalPlayer player, double doubleVal, DataHolderFallback dataHolderFallback) {
        return dataHolderFallback.getOption() == option && !dataHolderFallback.isEnabledPrimary() && INSTANCE.computeCount(dataHolderFallback) != 0 && INSTANCE.canHandlePlayer(player, dataHolderFallback, doubleVal);
    }


    double resolveDistanceForCount(int idx, int index) {
        return index < 0 ? (double) idx : -((double) (idx + 1));
    }

    void applyOption(StaminaChallengeFeature.Option option) {
        StaminaChallengeTasks.applyOption(this, option);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (enabled) {
            this.applyLabelPrimary("the world changed");
        }
    }

    Pair resolvePairForPlayer(LocalPlayer player, Pair pair) {
        return TuplesKt.to(this.resolveDistanceForPlayer(player, StaminaChallengeFeature.Option.X, ((Number) pair.getFirst()).doubleValue()), this.resolveDistanceForPlayer(player, StaminaChallengeFeature.Option.Z, ((Number) pair.getSecond()).doubleValue()));
    }

    double getDistance() {
        return ServerPingTracker.INSTANCE.getDistancePrimary() / 50.0;
    }

    List resolveItemsForPlayer(LocalPlayer player, DataHolderFallback dataHolderFallback) {
        ArrayList list = new ArrayList();
        Integer intVal = null;
        StaminaChallengeFeature.Opening opening = null;
        IntRange intRange2 = this.resolveIntRangeForOption(dataHolderFallback.getOption());
        int first = intRange2.getFirst();
        int idx = intRange2.getLast() + 1;
        for (; first <= idx; first++) {
                boolean flag = first <= intRange2.getLast() && this.canHandlePlayerAlt(player, dataHolderFallback.getOption(), first) && this.canHandleDataHolderFallback(dataHolderFallback, first);
                StaminaChallengeFeature.Opening opening2 = flag ? this.computeOpening(dataHolderFallback, first) : null;
                if (intVal != null && (!flag || !Objects.equals(opening2, opening))) {
                    list.add(new StaminaChallengeFeature.Hole(RangesKt.until(intVal, first), opening));
                    intVal = null;
                }
                if (flag && intVal == null) {
                    intVal = first;
                    opening = opening2;
                }
        }
        return list;
    }

    boolean canHandlePlayer(LocalPlayer player, Rotation rotation2) {
        Rotation rotation3 = rotation;
        boolean flag = rotation3 == null || Math.abs(Mth.wrapDegrees(rotation3.getYaw() - rotation2.getYaw())) > 0.5F || Math.abs(rotation3.getPitch() - rotation2.getPitch()) > 2.0F;
        if (flag || timestamp - timestampPrimary >= 40L) {
            rotation = rotation2;
            timestampPrimary = timestamp;
            RotationController.invokeWithDefaults(RotationController.INSTANCE, new ExactAim(rotation2), new AimSettings(false), false, 4, null);
        }
        if (Math.abs(Mth.wrapDegrees(player.getYRot() - rotation2.getYaw())) <= 3.0F) {
            return true;
        } else {
            this.updateState();
            return false;
        }
    }

    int computeCount(DataHolderFallback dataHolderFallback, double doubleVal, double doubleVal2) {
        return doubleVal < (double) dataHolderFallback.getTimestamp() + doubleVal2 ? 0 : (int) Math.floor((doubleVal - (double) dataHolderFallback.getTimestamp()) / doubleVal2);
    }


    boolean canHandlePlayer(LocalPlayer player, DataHolderFallback dataHolderFallback, double doubleVal) {
        return StaminaChallengeTasks.canHandlePlayer(this, player, dataHolderFallback, doubleVal);
    }



    boolean canHandlePlayerAlt(LocalPlayer player, StaminaChallengeFeature.Option option, int idx) {
        int index = Mth.floor(this.resolveDistanceForPlayerSecondary(player, option));
        return option == StaminaChallengeFeature.Option.X ? seenSet.contains(this.resolveTimestampForCount(index, idx)) : seenSet.contains(this.resolveTimestampForCount(idx, index));
    }

    int resolveCountForTimestamp(long longVal) {
        return (int) longVal;
    }

    public static final CharSequence computeText(DataHolderFallback dataHolderFallback, int idx, int index) {
        return INSTANCE.canHandleDataHolderFallbackPrimary(dataHolderFallback, index, idx) ? "#" : ".";
    }

    StaminaChallengeFeature.DataHolder resolveDataHolderForPlayer(LocalPlayer player, StaminaChallengeFeature.Pass pass, StaminaChallengeFeature.Opening opening) {
        return StaminaChallengeTasks.resolveDataHolderForPlayer(this, player, pass, opening);
    }

    AABB computeBounds(DataHolderFallback dataHolderFallback, StaminaChallengeFeature.Hole hole) {
        StaminaChallengeFeature.Opening opening = hole.getOpening();
        IntRange intRange2;
        if (opening != null) {
            StaminaChallengeFeature.Opening opening2 = opening;
            intRange2 = new IntRange(opening2.getBottom(), Math.min(opening2.getTop(), opening2.getBottom() + 3));
        } else {
            intRange2 = new IntRange(0, 1);
        }
        IntRange intRange3 = intRange2;
        double value = (double) (count + intRange3.getFirst());
        double value2 = (double) (count + intRange3.getLast() + 1);
        double first = (double) hole.getColumns().getFirst();
        double value3 = (double) hole.getColumns().getLast() + 1.0;
        return dataHolderFallback.getOption() == StaminaChallengeFeature.Option.X ? new AABB((double) dataHolderFallback.getCountPrimary(), value, first, (double) dataHolderFallback.getCountPrimary() + 1.0, value2, value3) : new AABB(first, value, (double) dataHolderFallback.getCountPrimary(), value3, value2, (double) dataHolderFallback.getCountPrimary() + 1.0);
    }

    static final double resolveDistanceForItems(List list, double doubleVal, double doubleVal2) {
        double value = transformDistance(doubleVal, doubleVal2);
        Iterable iterable = list;
        double value2 = value;
        Iterator it = iterable.iterator();
        Double value3;
        if (!it.hasNext()) {
            value3 = null;
        } else {
            double value4 = ((Number) it.next()).doubleValue();
            value4 = Math.abs(value4 - doubleVal2);
            while (it.hasNext()) {
                double value5 = ((Number) it.next()).doubleValue();
                value5 = Math.abs(value5 - doubleVal2);
                value4 = Math.min(value4, value5);
            }
            value3 = value4;
        }
        Double value6 = value3;
        return value2 + (value6 != null ? value6 : 0.0) / (double) 2;
    }

    boolean canHandlePlayerExtra(LocalPlayer player, double doubleVal, double doubleVal2) {
        double value = doubleVal - player.getX();
        double value2 = doubleVal2 - player.getZ();
        if (Math.hypot(value, value2) <= 1.2) {
            return false;
        } else if (!this.canHandlePlayer(player, new Rotation((float) Math.toDegrees(Math.atan2(-value, value2)), player.getXRot()))) {
            return true;
        } else {
            enabledFallback = true;
            this.applyEnabled(false, false, true);
            return true;
        }
    }

    int resolveCountForTimestampPrimary(long longVal) {
        return (int) (longVal >> 32);
    }

    void applyOption(StaminaChallengeFeature.Option option, Set set) {
        StaminaChallengeTasks.applyOption(this, option, set);
    }

    int computeCount(DataHolderFallback dataHolderFallback) {
        if (dataHolderFallback.getCountSecondary() != 0) {
            return dataHolderFallback.getCountSecondary();
        } else {
            BlockPos pos = blockPos;
            return MathKt.getSign((dataHolderFallback.getOption() == StaminaChallengeFeature.Option.X ? pos.getX() : pos.getZ()) - dataHolderFallback.getCountPrimary());
        }
    }

    StaminaChallengeFeature.Opening computeOpening(DataHolderFallback dataHolderFallback, int idx) {
        return StaminaChallengeTasks.computeOpening(this, dataHolderFallback, idx);
    }

    StaminaChallengeFeature.TimestampHolder computeTimestampHolder(LocalPlayer player, StaminaChallengeFeature.Option option, double doubleVal) {
        return StaminaChallengeTasks.computeTimestampHolder(this, player, option, doubleVal);
    }

    String computeLabel(DataHolderFallback dataHolderFallback, int idx, int index) {
        return !this.canHandleDataHolderFallback(dataHolderFallback, idx, index) ? null : BuiltInRegistries.BLOCK.getKey(MinecraftAccessor.getLevel().getBlockState(mutableBlockPos).getBlock()).getPath();
    }

    void applyDataHolderFallback(DataHolderFallback dataHolderFallback, int idx) {
        StaminaChallengeTasks.applyDataHolderFallback(this, dataHolderFallback, idx);
    }

    void applyDataHolderFallback(DataHolderFallback dataHolderFallback, int idx, boolean flag, boolean flag2) {
        enabledFallback = true;
        enabledExtra = !flag;
        this.applyEnabled(flag, false, true);
        if (flag) {
            dataHolderPrimary = new StaminaChallengeFeature.DataHolderPrimary(dataHolderFallback, idx, flag2, timestamp);
        }
    }

    public static final Integer resolveIndexForFunctionPrimary(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final Pair resolvePairForPlayerAlt(LocalPlayer player, DataHolderFallback dataHolderFallback) {
        StaminaChallengeFeature.Window window = INSTANCE.resolveWindowForPlayer(player, dataHolderFallback);
        Pair pair;
        if (window != null) {
            StaminaChallengeFeature.Window window2 = window;
            pair = TuplesKt.to(dataHolderFallback, window2);
        } else {
            pair = null;
        }
        return pair;
    }

    void applyPlayerPrimary(LocalPlayer player) {
        StaminaChallengeTasks.applyPlayerPrimary(this, player);
    }

    boolean canHandleCount(int idx, int index, int offset) {
        BlockState blockState = MinecraftAccessor.getLevel().getBlockState(mutableBlockPos.set(idx, index, offset));
        return !blockState.isAir() && blockState.getFluidState().isEmpty();
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (Objects.equals(str, "Test of Stamina OBJECTIVES")) {
            enabledPrimary = false;
        }
        if (enabled && itemSet.contains(str)) {
            this.applyLabelPrimary(str.toLowerCase(Locale.ROOT));
        }
    }


    void applyDataHolderFallback(DataHolderFallback dataHolderFallback) {
        StaminaChallengeTasks.applyDataHolderFallback(this, dataHolderFallback);
    }

    double resolveDistanceForPlayer(LocalPlayer player, StaminaChallengeFeature.Option option) {
        return option == StaminaChallengeFeature.Option.X ? player.getZ() : player.getX();
    }

    int resolveCountForDistance(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
        double value = doubleVal - doubleVal2;
        if (Math.abs(value) <= doubleVal4) {
            return 0;
        } else {
            double value2 = doubleVal3 * value > 0.0 ? Math.abs(doubleVal3) / 0.45399999999999996 : 0.0;
            return value2 >= Math.abs(value) - doubleVal4 / (double) 2 ? 0 : (int) Math.signum(value);
        }
    }

    boolean canHandlePlayerAlt(LocalPlayer player, float floatVal) {
        if (Math.abs(Mth.wrapDegrees(player.getYRot() - floatVal)) <= 3.0F) {
            return true;
        } else {
            this.updateState();
            if (!Intrinsics.areEqual(factor, floatVal) || timestamp - timestampPrimary >= 40L) {
                factor = floatVal;
                timestampPrimary = timestamp;
                RotationController.invokeWithDefaults(RotationController.INSTANCE, new ExactAim(new Rotation(floatVal, player.getXRot())), new AimSettings(false), false, 4, null);
            }
            return false;
        }
    }

    void handleDojoStamina() {
        enabled = true;
        timestamp = 0L;
        NebulaChatLogger.logText("Dojo Stamina", "Stamina started, ping " + MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistancePrimary()) + " ms \u00b1 " + MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistance()));
    }

    boolean canHandleOption(StaminaChallengeFeature.Option option, int idx, double doubleVal, double doubleVal2) {
        int index = Mth.floor(doubleVal2);
        Double[] doubleVals = new Double[] { doubleVal, doubleVal + 1.0 };
        Iterable iterable = CollectionsKt.listOf(doubleVals);
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = true;
        } else {
            for (Object item : iterable) {
                double value = ((Number) item).doubleValue();
                int index2 = Mth.floor((double) (-idx) * value);
                if (option == StaminaChallengeFeature.Option.X ? !seenSet.contains(INSTANCE.resolveTimestampForCount(index2, index)) : !seenSet.contains(INSTANCE.resolveTimestampForCount(index, index2))) {
                    return false;
                }
            }
            flag = true;
        }
        return flag;
    }

    static final Comparable resolveComparableForItems(List list, double doubleVal, StaminaChallengeFeature.Hole hole) {
        return resolveDistanceForItems(list, doubleVal, hole.getDistance());
    }

    @Override
    public SettingCategory getSettingCategory() {
        return staminaChallengeCategory;
    }





    public static final Integer resolveIndexForFunctionSecondary(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }





    boolean getShowPlan() {
        return (Boolean) showPlanSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }



    double resolveDistanceForPlayerPrimary(LocalPlayer player, StaminaChallengeFeature.Option option) {
        return option == StaminaChallengeFeature.Option.X ? player.getDeltaMovement().z : player.getDeltaMovement().x;
    }

    void applyEnabled(boolean flag, boolean flag2, boolean flag3) {
        MovementController.OverrideClientInput.INSTANCE.setOverrides(true, false, false, false, flag, flag2, flag3);
    }

    IntRange resolveIntRangeForOption(StaminaChallengeFeature.Option option) {
        BlockPos pos = blockPos;
        int idx = option == StaminaChallengeFeature.Option.X ? pos.getZ() : pos.getX();
        return new IntRange(idx - 15, idx + 15);
    }

    void applyPlayer(LocalPlayer player, int idx, int index, boolean flag) {
        double value = Math.toRadians((double) player.getYRot());
        double value2 = (double) (-idx) * Math.sin(value) + (double) index * Math.cos(value);
        double value3 = (double) idx * Math.cos(value) + (double) index * Math.sin(value);
        MovementController.OverrideClientInput.INSTANCE.setOverrides(value2 > 0.5, value2 < -0.5, value3 > 0.5, value3 < -0.5, false, flag, false);
    }

    boolean canHandleCount(int idx, int index) {
        return this.canHandleCount(idx, count - 1, index);
    }

    static final double transformDistance(double doubleVal, double doubleVal2) {
        return Math.abs(doubleVal2 - doubleVal);
    }

    void applyDataHolderFallbackPrimary(DataHolderFallback dataHolderFallback) {
        Iterable iterable = this.resolveIntRangeForOption(dataHolderFallback.getOption());
        LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
        Map map2 = map;
        for (Object item : iterable) {
            int idx = ((Number) item).intValue();
            int index = 0;
            boolean[] flags;
            for (flags = new boolean[10]; index < 10; index++) {
                flags[index] = INSTANCE.canHandleDataHolderFallback(dataHolderFallback, idx, index);
            }
            map2.put(item, flags);
        }
        dataHolderFallback.setLookupMap(map2);
    }

    static {
Double[] doubleVals = new Double[] { 0.92, 1.06 };
        items = CollectionsKt.listOf(doubleVals);
        String[] strs = new String[] { "CHALLENGE COMPLETED", "CHALLENGE FAILED" };
        itemSet = SetsKt.setOf(strs);
    }

public static final CharSequence resolveTextForIntRange(IntRange intRange2, DataHolderFallback dataHolderFallback, int idx) {
        return KotlinStringUtils.joinToString(intRange2, "", ((kotlin.jvm.functions.Function1) number -> StaminaChallengeFeature.computeText(dataHolderFallback, idx, KotlinReflectBridge.unboxInt(number))));
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && DojoArenaState.INSTANCE.isEnabled() && DojoArenaState.INSTANCE.getDojoChallengeType() == DojoChallengeType.Stamina) {
            if (!enabledPrimary) {
                if (!enabled) {
                    this.handleDojoStamina();
                }
                int idx = ((int)(timestamp++));
                if (blockPos != null || this.checkNativePlayer(player)) {
                    BlockPos pos = blockPos;
                    if (Math.hypot(player.getX() - (double) pos.getX() - 0.5, player.getZ() - (double) pos.getZ() - 0.5) > 18.0) {
                        this.applyLabelPrimary("teleported out of the arena");
                    } else {
                        queue.addLast(timestamp + " " + this.resolveLabelForDistance(player.getX()) + "," + this.resolveLabelForDistance(player.getY() - (double) count) + "," + this.resolveLabelForDistance(player.getZ()) + (player.onGround() ? "" : " air"));
                        if (queue.size() > 20) {
                            queue.removeFirst();
                        }
                        this.applyPlayer(player);
                        this.applyPlayerSecondary(player);
                        if (DojoArenaState.INSTANCE.isReady()) {
                            this.updateStatePrimary();
                        } else {
                            StaminaChallengeFeature.DataHolderSecondary dataHolderSecondary2 = !this.getEnabled() && !this.getShowPlan() ? null : this.computeDataHolderSecondary(player);
                            dataHolderSecondary = dataHolderSecondary2;
                            if (this.getShowPlan()) {
                                itemsPrimary = this.resolveItemsForPlayer(player);
                            }
                            if (this.getEnabled() && dataHolderSecondary2 != null && MinecraftAccessor.getInstance().gui.screen() == null) {
                                this.applyPlayer(player, dataHolderSecondary2);
                            } else {
                                this.updateState();
                            }
                        }
                    }
                }
            }
        } else {
            if (enabled) {
                this.applyLabel("the scoreboard dropped the test");
            }
            enabledPrimary = false;
        }
    }

    Rotation resolveRotationForPlayer(LocalPlayer player, StaminaChallengeFeature.Pass pass, int idx, StaminaChallengeFeature.Opening opening) {
        DataHolderFallback wall = pass.getWall();
        double value = (idx < 0 ? (double) wall.getCountPrimary() + 1.0 : (double) wall.getCountPrimary()) - (double) idx * 2.0;
        double value2 = (double) count + (double) (opening.getBottom() + Math.min(opening.getTop() + 1, opening.getBottom() + 3)) / 2.0;
        Pair pair = wall.getOption() == StaminaChallengeFeature.Option.X ? TuplesKt.to(value, pass.getDistance()) : TuplesKt.to(pass.getDistance(), value);
        double value3 = ((Number) pair.component1()).doubleValue();
        double value4 = ((Number) pair.component2()).doubleValue();
        Vec3 eyePosition = player.getEyePosition();
        double value5 = value3 - eyePosition.x;
        double value6 = value4 - eyePosition.z;
        return new Rotation((float) Math.toDegrees(Math.atan2(-value5, value6)), (float) (-Math.toDegrees(Math.atan2(value2 - eyePosition.y, Math.hypot(value5, value6)))));
    }

    public static final boolean matchesOption(StaminaChallengeFeature.Option option, DataHolderFallback dataHolderFallback) {
        return dataHolderFallback.getOption() == option && INSTANCE.computeCount(dataHolderFallback) != 0 && !dataHolderFallback.isEnabledPrimary();
    }

    final StaminaChallengeFeature.Pass computeNativePlayer(LocalPlayer player, DataHolderFallback dataHolderFallback, StaminaChallengeFeature.Window window, DataHolderFallback dataHolderFallback2) {
        double playerAlong = this.resolveDistanceForPlayerSecondary(player, dataHolderFallback.getOption());
        double ticksUntilWall = Math.max(0.0, (double) window.getEnter() - (double) timestamp - this.getDistancePrimary());
        List holes = this.resolveItemsForPlayer(player, dataHolderFallback);
        if (holes.isEmpty()) {
            return null;
        }
        List nextCenters = new ArrayList();
        if (dataHolderFallback2 != null) {
            for (Object hObj : this.resolveItemsForPlayer(player, dataHolderFallback2)) {
                StaminaChallengeFeature.Hole nextHole = (StaminaChallengeFeature.Hole) hObj;
                if (nextHole.getOpening() != null) {
                    nextCenters.add(nextHole.getDistance());
                }
            }
        }
        Comparator cmp = ComparisonsKt.compareBy(new Function1[] {
            hole -> resolveComparableForPlayer(player, dataHolderFallback, ticksUntilWall, (StaminaChallengeFeature.Hole) hole),
            hole -> resolveComparableForHole((StaminaChallengeFeature.Hole) hole),
            hole -> resolveComparableForHoleSecondary((StaminaChallengeFeature.Hole) hole),
            hole -> resolveComparableForHolePrimary((StaminaChallengeFeature.Hole) hole),
            hole -> resolveComparableForItems(nextCenters, playerAlong, (StaminaChallengeFeature.Hole) hole)
        });
        StaminaChallengeFeature.Hole bestHole = (StaminaChallengeFeature.Hole) CollectionsKt.minWithOrThrow(holes, cmp);
        return new StaminaChallengeFeature.Pass(dataHolderFallback, bestHole, window);
    }

    void applyDataHolderFallbackSecondary(DataHolderFallback dataHolderFallback) {
        StaminaChallengeTasks.applyDataHolderFallbackSecondary(this, dataHolderFallback);
    }

    String resolveLabelForPlayerPrimary(LocalPlayer player, DataHolderFallback dataHolderFallback) {
        double value = this.resolveDistanceForPlayer(player, dataHolderFallback.getOption());
        double value2 = player.getY() - (double) count;
        double value3 = player.isCrouching() ? 1.5 : 1.8;
        int idx = Mth.floor(value - 0.3);
        int index = Mth.floor(value + 0.3 - 1.0E-6);
        for (; idx <= index; idx++) {
                int index2 = Math.max(0, Mth.floor(value2));
                int index3 = Mth.floor(value2 + value3 - 1.0E-6);
                for (; index2 <= index3; index2++) {
                        if (this.canHandleDataHolderFallbackPrimary(dataHolderFallback, idx, index2)) {
                            String labelPrimary = dataHolderFallback.getOption().getLabelPrimary();
                            String str = this.resolveLabelForDistance(value2);
                            String text = this.resolveLabelForDistance(value);
                            String text2 = str;
                            return labelPrimary + " column " + idx + " row " + index2 + " with the feet " + text2 + " up and " + text + " across";
                        }
                }
        }
        return null;
    }

    StaminaChallengeFeature.DataHolderSecondary computeDataHolderSecondary(LocalPlayer player) {
        return StaminaChallengeTasks.computeDataHolderSecondary(this, player);
    }

    void applyBlockPos(BlockPos pos) {
        BlockPos pos2 = blockPos;
        ArrayDeque arrayDeque = new ArrayDeque(CollectionsKt.listOf(Long.valueOf(this.resolveTimestampForCount(pos.getX(), pos.getZ()))));
        while (!arrayDeque.isEmpty()) {
            long val = ((Number) arrayDeque.removeFirst()).longValue();
            int idx = this.resolveCountForTimestampPrimary(val);
            int index = this.resolveCountForTimestamp(val);
            if (!seenSet.contains(val) && Math.abs(idx - pos2.getX()) <= 15 && Math.abs(index - pos2.getZ()) <= 15 && this.canHandleCount(idx, index)) {
                seenSet.add(val);
                arrayDeque.add(this.resolveTimestampForCount(idx + 1, index));
                arrayDeque.add(this.resolveTimestampForCount(idx - 1, index));
                arrayDeque.add(this.resolveTimestampForCount(idx, index + 1));
                arrayDeque.add(this.resolveTimestampForCount(idx, index - 1));
            }
        }
    }

    Integer computeIndex(DataHolderFallback dataHolderFallback, Set set) {
        return StaminaChallengeTasks.computeIndex(this, dataHolderFallback, set);
    }

    void applyPlayer(LocalPlayer player, StaminaChallengeFeature.DataHolderSecondary dataHolderSecondary2) {
        StaminaChallengeTasks.applyPlayer(this, player, dataHolderSecondary2);
    }

    double resolveDistanceForPlayerSecondary(LocalPlayer player, StaminaChallengeFeature.Option option) {
        return option == StaminaChallengeFeature.Option.X ? player.getX() : player.getZ();
    }

    public static final boolean matchesDataHolderFallbackPrimary(DataHolderFallback dataHolderFallback, StaminaChallengeFeature.Pass pass) {
        return pass.getWall() == dataHolderFallback;
    }

    boolean canHandlePlayer(LocalPlayer player, StaminaChallengeFeature.Pass pass, StaminaChallengeFeature.Opening opening, int idx, boolean flag) {
        return StaminaChallengeTasks.canHandlePlayer(this, player, pass, opening, idx, flag);
    }

    static final Comparable resolveComparableForHolePrimary(StaminaChallengeFeature.Hole hole) {
        return -CollectionsKt.count(hole.getColumns());
    }

    public static final StaminaChallengeFeature.TimestampHolder computeTimestampHolder(int idx, LocalPlayer player, double doubleVal, DataHolderFallback dataHolderFallback) {
        int index = INSTANCE.computeCount(dataHolderFallback);
        if (index != idx) {
            StaminaChallengeFeature.Window window = INSTANCE.resolveWindowForPlayer(player, dataHolderFallback);
            StaminaChallengeFeature.TimestampHolder timestampHolder;
            if (window != null) {
                StaminaChallengeFeature.Window window2 = window;
                timestampHolder = new StaminaChallengeFeature.TimestampHolder(window2.getLeave(), true);
            } else {
                timestampHolder = null;
            }
            return timestampHolder;
        } else {
            double value = index > 0 ? (double) dataHolderFallback.getCountPrimary() : (double) dataHolderFallback.getCountPrimary() + 1.0;
            int index2 = RangesKt.coerceAtLeast(Mth.ceil((double) index * (doubleVal - value) + 0.3), 0);
            long timestamp2 = dataHolderFallback.getTimestamp();
            double value2 = (double) index2;
            Double score = dataHolderFallback.getScore();
            return new StaminaChallengeFeature.TimestampHolder(timestamp2 + MathKt.roundToLong(value2 * (score != null ? score : distance)), false);
        }
    }

    StaminaChallengeFeature.Pass resolvePassForPlayer(LocalPlayer player, StaminaChallengeFeature.Option option) {
        boolean flag = false;
        StaminaChallengeFeature.Pass pass = null;
        Sequence sequence = SequencesKt.mapNotNull(SequencesKt.filter(CollectionsKt.asSequence(entries), ((kotlin.jvm.functions.Function1) dataHolderFallback -> StaminaChallengeFeature.matchesOption(option, (DataHolderFallback) dataHolderFallback))), ((kotlin.jvm.functions.Function1) dataHolderFallback -> StaminaChallengeFeature.resolvePairForPlayerAlt(player, (DataHolderFallback) dataHolderFallback)));
        List list = SequencesKt.toList(SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpA1;
         Comparable cmpEnter = ((StaminaChallengeFeature.Window)cmpPair.getSecond()).getEnter();
         cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable = cmpEnter;
         return ComparisonsKt.compareValues(cmpComparable, ((StaminaChallengeFeature.Window)cmpPair.getSecond()).getEnter());
      })));
        if (list.isEmpty()) {
            cacheMap.remove(option);
            return null;
        } else {
            Pair pair;
            label192: {
                Pair pair2 = (Pair) CollectionsKt.first(list);
                StaminaChallengeFeature.Pass pass2 = (StaminaChallengeFeature.Pass) cacheMap.get(option);
                if (pass2 != null) {
                    StaminaChallengeFeature.Pass pass3 = pass2;
                    Iterable iterable = list;
                    label188: {
                        for (Object item : iterable) {
                            Pair pair3 = (Pair) item;
                            if (pair3.getFirst() == pass3.getWall()) {
                                pair = (Pair) item;
                                break label188;
                            }
                        }
                        pair = null;
                    }
                    if (pair == null) {
                        pair = null;
                    } else {
                        Pair pair4 = pair;
                        pair = pair4 != pair2 && INSTANCE.computeCount((DataHolderFallback) pair4.getFirst()) == -INSTANCE.computeCount((DataHolderFallback) pair2.getFirst()) && Math.abs(pass3.getDistance() - INSTANCE.resolveDistanceForPlayer(player, option)) <= 1.2 ? pair4 : null;
                    }
                    if (pair != null) {
                        break label192;
                    }
                }
                pair = pair2;
            }
            Pair pair5 = pair;
            DataHolderFallback dataHolderFallback2 = (DataHolderFallback) pair5.component1();
            StaminaChallengeFeature.Window window = (StaminaChallengeFeature.Window) pair5.component2();
            Iterable iterable2 = list;
            Iterator it = iterable2.iterator();
            pair = null;
            while (it.hasNext()) {
                Object obj = it.next();
                Pair pair6 = (Pair) obj;
                if (pair6 != pair5 && ((StaminaChallengeFeature.Window) pair6.getSecond()).getEnter() - window.getLeave() <= 40L) {
                    pair = (Pair) obj;
                    break;
                }
            }
            DataHolderFallback dataHolderFallback3;
            label153: {
                dataHolderFallback3 = (Pair) pair != null ? (DataHolderFallback) pair.getFirst() : null;
                StaminaChallengeFeature.Pass pass4 = (StaminaChallengeFeature.Pass) cacheMap.get(option);
                if (pass4 != null) {
                    label150: {
                        StaminaChallengeFeature.Pass pass5 = pass4;
                        if (pass4.getWall() == dataHolderFallback2) {
                            Iterable columns = pass4.getHole().getColumns();
                            boolean matched;
                            if (columns instanceof Collection && ((Collection) columns).isEmpty()) {
                                matched = true;
                            } else {
                                Iterator it2 = columns.iterator();
                                matched = true;
                                while (it2.hasNext()) {
                                    int idx = ((IntIterator) it2).nextInt();
                                    if (!INSTANCE.canHandleDataHolderFallback(dataHolderFallback2, idx) || !Objects.equals(INSTANCE.computeOpening(dataHolderFallback2, idx), pass5.getOpening())) {
                                        matched = false;
                                        break;
                                    }
                                }
                            }
                            if (matched) {
                                flag = true;
                                break label150;
                            }
                        }
                        flag = false;
                    }
                    StaminaChallengeFeature.Pass pass6 = flag ? pass4 : null;
                    if (pass6 != null) {
                        pass = StaminaChallengeFeature.Pass.copyWithDefaults(pass6, null, null, window, 3, null);
                        break label153;
                    }
                }
                pass = null;
            }
            StaminaChallengeFeature.Pass pass7 = pass;
            StaminaChallengeFeature.Pass pass8 = pass7;
            if (pass7 == null) {
                pass8 = this.computeNativePlayer(player, dataHolderFallback2, window, dataHolderFallback3);
            }
            StaminaChallengeFeature.Pass pass9 = pass8;
            String str;
            if (pass9 != null) {
                str = (pass9.getOpening() == null ? "standing" : "jumping through rows " + pass9.getOpening().getBottom() + ".." + pass9.getOpening().getTop()) + " at " + option.getLabelPrimary() + " " + INSTANCE.resolveLabelForDistance(pass9.getDistance());
            } else {
                str = null;
            }
            String text = str;
            if (pass7 == null && !Objects.equals(cacheMapPrimary.get(option), dataHolderFallback2.getCount() + " " + text)) {
                cacheMapPrimary.put(option, dataHolderFallback2.getCount() + " " + text);
                int count2 = dataHolderFallback2.getCount();
                String label = option.getLabel();
                int countPrimary2 = dataHolderFallback2.getCountPrimary();
                long val = window.getEnter() - timestamp;
                long val2 = window.getLeave() - window.getEnter();
                String text2 = text;
                if (text == null) {
                    text2 = "no way through anywhere";
                }
                String text3 = this.resolveLabelForDistance(this.resolveDistanceForPlayer(player, option));
                String text4 = text2;
                long val3 = val2;
                long val4 = val;
                int index = countPrimary2;
                String text5 = label;
                int index2 = count2;
                NebulaChatLogger.logText("Dojo Stamina", "Wall " + index2 + " at " + text5 + " " + index + " covers the player in " + val4 + " ticks for " + val3 + ": " + text4 + ", the player at " + text3);
            }
            if (pass9 == null) {
                cacheMap.remove(option);
            } else {
                cacheMap.put(option, pass9);
            }
            return pass9;
        }
    }

    StaminaChallengeFeature.Window computeWindow(DataHolderFallback dataHolderFallback, double doubleVal) {
        int idx = this.computeCount(dataHolderFallback);
        int index = 0;
        int index2 = 0;
        if (idx > 0) {
            index = Mth.floor(doubleVal - (double) 1 - 0.3) + 1;
            index2 = Mth.ceil(doubleVal + 0.3) - 1;
            if (dataHolderFallback.getCountPrimary() > index2) {
                return null;
            }
        } else {
            index = Mth.ceil(doubleVal + 0.3) - 1;
            index2 = Mth.floor(doubleVal - (double) 1 - 0.3) + 1;
            if (dataHolderFallback.getCountPrimary() < index2) {
                return null;
            }
        }
        Double score = dataHolderFallback.getScore();
        double value = score != null ? score : distance;
        int index3 = Math.max(0, (index - dataHolderFallback.getCountPrimary()) * idx);
        int index4 = (index2 - dataHolderFallback.getCountPrimary()) * idx + 1;
        return new StaminaChallengeFeature.Window(dataHolderFallback.getTimestamp() + MathKt.roundToLong((double) index3 * value), dataHolderFallback.getTimestamp() + MathKt.roundToLong((double) index4 * value));
    }

    void applyPlayer(LocalPlayer player, double doubleVal, double doubleVal2, boolean flag, boolean flag2) {
        enabledFallback = true;
        boolean matched = player.onGround();
        double value = flag ? 0.08 : 0.5;
        double value2 = flag2 ? 0.08 : 0.5;
        double value3 = Math.abs(doubleVal - player.getX());
        double value4 = Math.abs(doubleVal2 - player.getZ());
        boolean matched2 = (flag || value3 <= value) && (flag2 || value4 <= value2);
        boolean matched3 = flag && ((value <= value3) && (value3 <= 0.6)) || flag2 && ((value2 <= value4) && (value4 <= 0.6));
        this.applyPlayer(player, matched ? this.resolveCountForDistance(doubleVal, player.getX(), player.getDeltaMovement().x, value) : 0, matched ? this.resolveCountForDistance(doubleVal2, player.getZ(), player.getDeltaMovement().z, value2) : 0, matched && matched2 && matched3 && value3 <= 0.6 && value4 <= 0.6);
    }

    double getDistancePrimary() {
        return ServerPingTracker.INSTANCE.getDistance() / 50.0 + (double) 1;
    }

    public static StaminaChallengeFeature.Trial computeTrial(StaminaChallengeFeature staminaChallengeFeature, LocalPlayer player, StaminaChallengeFeature.Pass pass, StaminaChallengeFeature.Opening opening, int idx, boolean flag, double doubleVal, double doubleVal2, int index, Object obj) {
        if ((index & 64) != 0) {
            doubleVal2 = 0.0;
        }
        return staminaChallengeFeature.resolveTrialForPlayer(player, pass, opening, idx, flag, doubleVal, doubleVal2);
    }

    void applyPlayerAlt(LocalPlayer player, StaminaChallengeFeature.DataHolderPrimary dataHolderPrimary2) {
        StaminaChallengeTasks.applyPlayerAlt(this, player, dataHolderPrimary2);
    }

    static final Comparable resolveComparableForHoleSecondary(StaminaChallengeFeature.Hole hole) {
        StaminaChallengeFeature.Opening opening = hole.getOpening();
        int idx;
        if (opening != null) {
            StaminaChallengeFeature.Opening opening2 = opening;
            idx = opening2.getTop() - opening2.getBottom();
        } else {
            idx = 0;
        }
        return -idx;
    }

    double resolveDistanceForPlayer(LocalPlayer player, StaminaChallengeFeature.Option option, double doubleVal, double doubleVal2) {
        double value = Math.abs(doubleVal - this.resolveDistanceForPlayerSecondary(player, option)) / doubleVal2;
        StaminaChallengeFeature.TimestampHolder timestampHolder = this.computeTimestampHolder(player, option, doubleVal);
        if (timestampHolder == null) {
            return value;
        } else {
            StaminaChallengeFeature.TimestampHolder timestampHolder2 = timestampHolder;
            double value2 = RangesKt.coerceAtLeast((double) (timestampHolder2.getTimestamp() - timestamp), 0.0);
            return timestampHolder2.isEnabled() ? value2 + value : Math.max(value2, value);
        }
    }

    static final Comparable resolveComparableForPlayer(LocalPlayer player, DataHolderFallback dataHolderFallback, double doubleVal, StaminaChallengeFeature.Hole hole) {
        return !matchesPlayer(player, dataHolderFallback, doubleVal, hole.getDistance());
    }

    String resolveLabelForDistance(double doubleVal) {
        Locale ROOT = Locale.ROOT;
        String str = "%.2f";
        Object[] objs = new Object[] { doubleVal };
        return String.format(ROOT, str, objs);
    }

    void applyPlayerSecondary(LocalPlayer player) {
        StaminaChallengeTasks.applyPlayerSecondary(this, player);
    }

    boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    void applyLabelPrimary(String str) {
        this.applyLabel(str);
        enabledPrimary = true;
    }

    List computeItems(DataHolderFallback dataHolderFallback, int idx) {
        ArrayList list = new ArrayList();
        int index = -1;
        for (int i = 0; i < 11; i++) {
            boolean flag = i < 10 && !this.canHandleDataHolderFallbackPrimary(dataHolderFallback, idx, i);
            if (flag && index < 0) {
                index = i;
            }
            if (!flag && index >= 0) {
                list.add(new IntRange(index, i == 10 ? 64 : i - 1));
                index = -1;
            }
        }
        return list;
    }

    Pair resolvePairForPlayer(LocalPlayer player, StaminaChallengeFeature.Pass pass, int idx) {
        return StaminaChallengeTasks.resolvePairForPlayer(this, player, pass, idx);
    }

    List resolveItemsForPlayer(LocalPlayer player) {
        return StaminaChallengeTasks.resolveItemsForPlayer(this, player);
    }

    static final boolean matchesPlayer(LocalPlayer player, DataHolderFallback dataHolderFallback, double doubleVal, double doubleVal2) {
        return INSTANCE.resolveDistanceForPlayer(player, dataHolderFallback.getOption().getOption(), doubleVal2, 0.2) + (double) 6 <= doubleVal;
    }


    boolean canHandleDataHolderFallbackPrimary(DataHolderFallback dataHolderFallback, int idx, int index) {
        Map lookupMap = dataHolderFallback.getLookupMap();
        if (lookupMap != null) {
            Map map = lookupMap;
            boolean[] flags = (boolean[]) map.get(idx);
            return (flags != null) && (Objects.equals(ArraysKt.getOrNull(flags, index), true));
        } else {
            return this.canHandleDataHolderFallback(dataHolderFallback, idx, index);
        }
    }

    void applyPlayer(LocalPlayer player, StaminaChallengeFeature.Pass pass, Pair pair) {
        StaminaChallengeTasks.applyPlayer(this, player, pass, pair);
    }

    public static final class DataHolder {

        public final StaminaChallengeFeature.Launch launch;

        public final StaminaChallengeFeature.Launch launchPrimary;

        public final int count;

        public final Map lookupMap;

        public final StaminaChallengeFeature.Launch getLaunchPrimary() {
            return this.launchPrimary;
        }

        public final Map getLookupMap() {
            return this.lookupMap;
        }

        public final int getCount() {
            return this.count;
        }

        public final StaminaChallengeFeature.Launch getLaunch() {
            return this.launch;
        }

        public DataHolder(StaminaChallengeFeature.Launch launch2, StaminaChallengeFeature.Launch launchPrimary2, int count2, Map lookupMap2) {
            this.launch = launch2;
            this.launchPrimary = launchPrimary2;
            this.count = count2;
            this.lookupMap = lookupMap2;
        }
    }

    public static final class DataHolderPrimary {

        public final DataHolderFallback dataHolderFallback;

        public final int count;

        public final boolean enabled;

        public final long timestamp;

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final int getCount() {
            return this.count;
        }

        public final DataHolderFallback getDataHolderFallback() {
            return this.dataHolderFallback;
        }

        public DataHolderPrimary(DataHolderFallback dataHolderFallback2, int count2, boolean enabled2, long timestamp2) {
            this.dataHolderFallback = dataHolderFallback2;
            this.count = count2;
            this.enabled = enabled2;
            this.timestamp = timestamp2;
        }
    }

    public static final class Trial {

        public final int ticks;

        public final StaminaChallengeFeature.BlockedOption miss;

        public final StaminaChallengeFeature.BlockedOption getMiss() {
            return this.miss;
        }

        public final int getTicks() {
            return this.ticks;
        }

        public Trial(int ticks2, StaminaChallengeFeature.BlockedOption miss2) {
            this.ticks = ticks2;
            this.miss = miss2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof StaminaChallengeFeature.Trial)) {
                return false;
            } else {
                StaminaChallengeFeature.Trial trial = (StaminaChallengeFeature.Trial) other;
                return !(this.ticks != trial.ticks) && (this.miss == trial.miss);
            }
        }

        @Override
        public String toString() {
            return "Trial(ticks=" + this.ticks + ", miss=" + this.miss + ")";
        }

        @Override
        public int hashCode() {
            int idx = Integer.hashCode(this.ticks);
            return idx * 31 + (this.miss == null ? 0 : this.miss.hashCode());
        }
    }

    public static final class DataHolderSecondary {

        public final StaminaChallengeFeature.Pass pass;

        public final Pair pair;

        public final StaminaChallengeFeature.Pass passPrimary;

        public final boolean enabled;

        public final boolean enabledPrimary;

        public final Pair getPair() {
            return this.pair;
        }

        public final StaminaChallengeFeature.Pass getPassPrimary() {
            return this.passPrimary;
        }

        public final StaminaChallengeFeature.Pass getPass() {
            return this.pass;
        }

        public final boolean isEnabledPrimary() {
            return this.enabledPrimary;
        }

        public DataHolderSecondary(StaminaChallengeFeature.Pass pass2, Pair pair2, StaminaChallengeFeature.Pass passPrimary2, boolean enabled2, boolean enabledPrimary2) {
            this.pass = pass2;
            this.pair = pair2;
            this.passPrimary = passPrimary2;
            this.enabled = enabled2;
            this.enabledPrimary = enabledPrimary2;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }
    }

    public static final class Window {

        public final long enter;

        public final long leave;

        public final long getEnter() {
            return this.enter;
        }

        public Window(long enter2, long leave2) {
            this.enter = enter2;
            this.leave = leave2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof StaminaChallengeFeature.Window)) {
                return false;
            } else {
                StaminaChallengeFeature.Window window = (StaminaChallengeFeature.Window) other;
                return !(this.enter != window.enter) && (this.leave == window.leave);
            }
        }

        @Override
        public String toString() {
            long leave2 = this.leave;
            long enter2 = this.enter;
            return "Window(enter=" + enter2 + ", leave=" + leave2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = Long.hashCode(this.enter);
            return idx * 31 + Long.hashCode(this.leave);
        }

        public final long getLeave() {
            return this.leave;
        }
    }

    public static enum BlockedOption {

        BLOCKED, TOUCHED, OFF_PLATFORM, NOT_PAST;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class Hole {

        public final IntRange columns;

        public final StaminaChallengeFeature.Opening opening;

        public final double distance;

        public final double getDistance() {
            return this.distance;
        }

        public final IntRange getColumns() {
            return this.columns;
        }

        public Hole(IntRange columns2, StaminaChallengeFeature.Opening opening2) {
            this.columns = columns2;
            this.opening = opening2;
            this.distance = (double) (this.columns.getFirst() + this.columns.getLast() + 1) / 2.0;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof StaminaChallengeFeature.Hole)) {
                return false;
            } else {
                StaminaChallengeFeature.Hole hole = (StaminaChallengeFeature.Hole) other;
                return (Objects.equals(this.columns, hole.columns)) && (Objects.equals(this.opening, hole.opening));
            }
        }

        @Override
        public String toString() {
            return "Hole(columns=" + this.columns + ", opening=" + this.opening + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.columns.hashCode();
            return idx * 31 + (this.opening == null ? 0 : this.opening.hashCode());
        }

        public final StaminaChallengeFeature.Opening getOpening() {
            return this.opening;
        }
    }

    public static final class Launch {

        public final int runUp;

        public final boolean crouch;

        public final int ticks;

        public Launch(int runUp2, boolean crouch2, int ticks2) {
            this.runUp = runUp2;
            this.crouch = crouch2;
            this.ticks = ticks2;
        }

        public final int getRunUp() {
            return this.runUp;
        }

        public final boolean isCrouch() {
            return this.crouch;
        }

        public final int getTicks() {
            return this.ticks;
        }

        @Override
        public String toString() {
            int ticks2 = this.ticks;
            boolean crouch2 = this.crouch;
            int runUp2 = this.runUp;
            return "Launch(runUp=" + runUp2 + ", crouch=" + crouch2 + ", ticks=" + ticks2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = Integer.hashCode(this.runUp);
            idx = idx * 31 + Boolean.hashCode(this.crouch);
            return idx * 31 + Integer.hashCode(this.ticks);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof StaminaChallengeFeature.Launch)) {
                return false;
            } else {
                StaminaChallengeFeature.Launch launch2 = (StaminaChallengeFeature.Launch) other;
                if (this.runUp != launch2.runUp) {
                    return false;
                } else {
                    return !(this.crouch != launch2.crouch) && (this.ticks == launch2.ticks);
                }
            }
        }
    }


    public static final class TimestampHolder {

        public final long timestamp;

        public final boolean enabled;

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public TimestampHolder(long timestamp2, boolean enabled2) {
            this.timestamp = timestamp2;
            this.enabled = enabled2;
        }
    }

    public static final class Pass {

        public final DataHolderFallback wall;

        public final StaminaChallengeFeature.Hole hole;

        public final StaminaChallengeFeature.Window window;

        public final double distance;

        public final StaminaChallengeFeature.Opening opening;

        public final StaminaChallengeFeature.Opening getOpening() {
            return this.opening;
        }

        public final StaminaChallengeFeature.Hole getHole() {
            return this.hole;
        }

        public static StaminaChallengeFeature.Pass copyWithDefaults(StaminaChallengeFeature.Pass pass, DataHolderFallback dataHolderFallback, StaminaChallengeFeature.Hole hole2, StaminaChallengeFeature.Window window2, int idx, Object obj) {
            if ((idx & 1) != 0) {
                dataHolderFallback = pass.wall;
            }
            if ((idx & 2) != 0) {
                hole2 = pass.hole;
            }
            if ((idx & 4) != 0) {
                window2 = pass.window;
            }
            return pass.computePass(dataHolderFallback, hole2, window2);
        }

        public final double getDistance() {
            return this.distance;
        }

        public final StaminaChallengeFeature.Pass computePass(DataHolderFallback dataHolderFallback, StaminaChallengeFeature.Hole hole2, StaminaChallengeFeature.Window window2) {
            return new StaminaChallengeFeature.Pass(dataHolderFallback, hole2, window2);
        }

        public Pass(DataHolderFallback wall2, StaminaChallengeFeature.Hole hole2, StaminaChallengeFeature.Window window2) {
            this.wall = wall2;
            this.hole = hole2;
            this.window = window2;
            this.distance = this.hole.getDistance();
            this.opening = this.hole.getOpening();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof StaminaChallengeFeature.Pass)) {
                return false;
            } else {
                StaminaChallengeFeature.Pass pass = (StaminaChallengeFeature.Pass) other;
                if (!Objects.equals(this.wall, pass.wall)) {
                    return false;
                } else {
                    return (Objects.equals(this.hole, pass.hole)) && (Objects.equals(this.window, pass.window));
                }
            }
        }

        @Override
        public String toString() {
            StaminaChallengeFeature.Window window2 = this.window;
            StaminaChallengeFeature.Hole hole2 = this.hole;
            DataHolderFallback wall2 = this.wall;
            return "Pass(wall=" + wall2 + ", hole=" + hole2 + ", window=" + window2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.wall.hashCode();
            idx = idx * 31 + this.hole.hashCode();
            return idx * 31 + this.window.hashCode();
        }

        public final StaminaChallengeFeature.Window getWindow() {
            return this.window;
        }

        public final DataHolderFallback getWall() {
            return this.wall;
        }
    }

    public static enum Option {

        X("x", "z"), Z("z", "x");

        public final String label;

        public final String labelPrimary;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public final String getLabel() {
            return this.label;
        }

        public final String getLabelPrimary() {
            return this.labelPrimary;
        }


        private Option(String label2, String labelPrimary2) {
            this.label = label2;
            this.labelPrimary = labelPrimary2;
        }

        public final StaminaChallengeFeature.Option getOption() {
            return this == X ? Z : X;
        }
    }

    public static final class PlusRef extends FunctionReferenceImpl implements Function2 {

        public static final StaminaChallengeFeature.PlusRef INSTANCE = new StaminaChallengeFeature.PlusRef();

        public PlusRef() {
            super(2, int.class, "plus", "plus(I)I", 0);
        }

        public final Integer resolveIndexForCount(int idx, int index) {
            return idx + index;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveIndexForCount(((Number) obj).intValue(), ((Number) obj2).intValue());
        }
    }

    public static final class PlusRef2 extends FunctionReferenceImpl implements Function2 {

        public static final StaminaChallengeFeature.PlusRef2 INSTANCE = new StaminaChallengeFeature.PlusRef2();

        public PlusRef2() {
            super(2, int.class, "plus", "plus(I)I", 0);
        }

        public final Integer resolveIndexForCount(int idx, int index) {
            return idx + index;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveIndexForCount(((Number) obj).intValue(), ((Number) obj2).intValue());
        }
    }

    public static final class Opening {

        public final int bottom;

        public final int top;

        public final int getBottom() {
            return this.bottom;
        }

        public final int getTop() {
            return this.top;
        }

        public Opening(int bottom2, int top2) {
            this.bottom = bottom2;
            this.top = top2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof StaminaChallengeFeature.Opening)) {
                return false;
            } else {
                StaminaChallengeFeature.Opening opening = (StaminaChallengeFeature.Opening) other;
                return !(this.bottom != opening.bottom) && (this.top == opening.top);
            }
        }

        @Override
        public String toString() {
            return "Opening(bottom=" + this.bottom + ", top=" + this.top + ")";
        }

        @Override
        public int hashCode() {
            int idx = Integer.hashCode(this.bottom);
            return idx * 31 + Integer.hashCode(this.top);
        }
    }

    public static final class PlusRef3 extends FunctionReferenceImpl implements Function2 {

        public static final StaminaChallengeFeature.PlusRef3 INSTANCE = new StaminaChallengeFeature.PlusRef3();

        public PlusRef3() {
            super(2, int.class, "plus", "plus(I)I", 0);
        }

        public final Integer resolveIndexForCount(int idx, int index) {
            return idx + index;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveIndexForCount(((Number) obj).intValue(), ((Number) obj2).intValue());
        }
    }

}
