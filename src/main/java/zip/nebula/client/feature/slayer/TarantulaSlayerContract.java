package zip.nebula.client.feature.slayer;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.core.TarantulaBoss;
import zip.nebula.client.feature.slayer.hud.SlayerMinibossTracker;

public interface TarantulaSlayerContract {

        public static final class GiantsSwordBats implements TarantulaSlayerContract {

            public final LivingEntity boss;


            public GiantsSwordBats(LivingEntity boss2) {
                this.boss = boss2;
            }

            public final LivingEntity getBoss() {
                return this.boss;
            }

            @Override
            public String toString() {
                return "GiantsSwordBats(boss=" + this.boss + ")";
            }

            @Override
            public int hashCode() {
                return this.boss.hashCode();
            }

            @Override
            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                } else if (!(other instanceof TarantulaSlayerContract.GiantsSwordBats)) {
                    return false;
                } else {
                    TarantulaSlayerContract.GiantsSwordBats giantsSwordBats = (TarantulaSlayerContract.GiantsSwordBats) other;
                    return Objects.equals(this.boss, giantsSwordBats.boss);
                }
            }
        }

        public static final class WaitForEggSpin implements TarantulaSlayerContract {

            public final LivingEntity boss;

            public static final int count;

            public static int secondaryCount;

            public final LivingEntity getBoss() {
                return this.boss;
            }


            public WaitForEggSpin(LivingEntity boss2) {
                this.boss = boss2;
            }

            static {
                if (getSecondaryCount() != 0) {
                    setSecondaryCount(40);
                }
                count = 8;
            }

            @Override
            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                } else if (!(other instanceof TarantulaSlayerContract.WaitForEggSpin)) {
                    return false;
                } else {
                    TarantulaSlayerContract.WaitForEggSpin waitForEggSpin = (TarantulaSlayerContract.WaitForEggSpin) other;
                    return Objects.equals(this.boss, waitForEggSpin.boss);
                }
            }

            @Override
            public String toString() {
                return "WaitForEggSpin(boss=" + this.boss + ")";
            }

            @Override
            public int hashCode() {
                return this.boss.hashCode();
            }

            public static void setSecondaryCount(int idx) {
                secondaryCount = idx;
            }

            public static int getSecondaryCount() {
                return secondaryCount;
            }
        }

        public static final class PressureBoss implements TarantulaSlayerContract {

            public final LivingEntity boss;


            public PressureBoss(LivingEntity boss2) {
                this.boss = boss2;
            }

            @Override
            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                } else if (!(other instanceof TarantulaSlayerContract.PressureBoss)) {
                    return false;
                } else {
                    TarantulaSlayerContract.PressureBoss pressureBoss = (TarantulaSlayerContract.PressureBoss) other;
                    return Objects.equals(this.boss, pressureBoss.boss);
                }
            }

            @Override
            public String toString() {
                return "PressureBoss(boss=" + this.boss + ")";
            }

            @Override
            public int hashCode() {
                return this.boss.hashCode();
            }

            public final LivingEntity getBoss() {
                return this.boss;
            }
        }

        public static final class FinishHatchlingSpec implements TarantulaSlayerContract {

            public static final TarantulaSlayerContract.FinishHatchlingSpec INSTANCE = new TarantulaSlayerContract.FinishHatchlingSpec();

            @Override
            public String toString() {
                return "FinishHatchlingPhase";
            }

            @Override
            public int hashCode() {
                return 620854429;
            }

            @Override
            public boolean equals(Object other) {
                return (this == other) || (other instanceof TarantulaSlayerContract.FinishHatchlingSpec);
            }
        }

        public static final class DoNothingSpec implements TarantulaSlayerContract {

            public static final TarantulaSlayerContract.DoNothingSpec INSTANCE = new TarantulaSlayerContract.DoNothingSpec();

            @Override
            public String toString() {
                return "DoNothing";
            }

            @Override
            public int hashCode() {
                return 680083357;
            }

            @Override
            public boolean equals(Object other) {
                return (this == other) || (other instanceof TarantulaSlayerContract.DoNothingSpec);
            }
        }

        public static final class KillBat implements TarantulaSlayerContract {

            public final Bat bat;


            public KillBat(Bat bat2) {
                this.bat = bat2;
            }

            @Override
            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                } else if (!(other instanceof TarantulaSlayerContract.KillBat)) {
                    return false;
                } else {
                    TarantulaSlayerContract.KillBat killBat = (TarantulaSlayerContract.KillBat) other;
                    return Objects.equals(this.bat, killBat.bat);
                }
            }

            @Override
            public String toString() {
                return "KillBat(bat=" + this.bat + ")";
            }

            @Override
            public int hashCode() {
                return this.bat.hashCode();
            }

            public final Bat getBat() {
                return this.bat;
            }
        }

        public static final class FlamingFlayBoss implements TarantulaSlayerContract {

            public final LivingEntity boss;


            public final LivingEntity getBoss() {
                return this.boss;
            }

            public FlamingFlayBoss(LivingEntity boss2) {
                this.boss = boss2;
            }

            @Override
            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                } else if (!(other instanceof TarantulaSlayerContract.FlamingFlayBoss)) {
                    return false;
                } else {
                    TarantulaSlayerContract.FlamingFlayBoss flamingFlayBoss = (TarantulaSlayerContract.FlamingFlayBoss) other;
                    return Objects.equals(this.boss, flamingFlayBoss.boss);
                }
            }

            @Override
            public String toString() {
                return "FlamingFlayBoss(boss=" + this.boss + ")";
            }

            @Override
            public int hashCode() {
                return this.boss.hashCode();
            }
        }

        public static final class ShootHatchlings implements TarantulaSlayerContract {

            public final List hatchlings;


            public ShootHatchlings(List hatchlings2) {
                this.hatchlings = hatchlings2;
            }

            @Override
            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                } else if (!(other instanceof TarantulaSlayerContract.ShootHatchlings)) {
                    return false;
                } else {
                    TarantulaSlayerContract.ShootHatchlings shootHatchlings = (TarantulaSlayerContract.ShootHatchlings) other;
                    return Objects.equals(this.hatchlings, shootHatchlings.hatchlings);
                }
            }

            @Override
            public String toString() {
                return "ShootHatchlings(hatchlings=" + this.hatchlings + ")";
            }

            @Override
            public int hashCode() {
                return this.hatchlings.hashCode();
            }

            public final List getHatchlings() {
                return this.hatchlings;
            }
        }

        public static final class ClearNearbyMob implements TarantulaSlayerContract {

            public final LivingEntity mob;


            public ClearNearbyMob(LivingEntity mob2) {
                this.mob = mob2;
            }

            @Override
            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                } else if (!(other instanceof TarantulaSlayerContract.ClearNearbyMob)) {
                    return false;
                } else {
                    TarantulaSlayerContract.ClearNearbyMob clearNearbyMob = (TarantulaSlayerContract.ClearNearbyMob) other;
                    return Objects.equals(this.mob, clearNearbyMob.mob);
                }
            }

            @Override
            public String toString() {
                return "ClearNearbyMob(mob=" + this.mob + ")";
            }

            @Override
            public int hashCode() {
                return this.mob.hashCode();
            }

            public final LivingEntity getMob() {
                return this.mob;
            }
        }
    }
