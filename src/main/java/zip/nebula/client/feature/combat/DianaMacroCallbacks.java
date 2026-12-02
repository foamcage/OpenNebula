package zip.nebula.client.feature.combat;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.combat.diana.DianaBurrowDigController;
import zip.nebula.client.feature.combat.diana.DianaLifecycleHelper;
import zip.nebula.client.feature.combat.diana.DianaMacroHudOverlay;
import zip.nebula.client.feature.combat.diana.DianaMobSpawnController;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class DianaMacroCallbacks {
    private DianaMacroCallbacks() {
    }

    public static void updateDianaMacroNow() {
        DianaMacroFeature.counter = 0;
        DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.DIG_BURROW);
    }

    public static void updateDianaMacroCustom() {
        DianaMacroFeature.INSTANCE.updateDianaMacro();
    }

    public static void updateDianaMacroMain() {
        DianaMacroTasks.updateDianaMacroMain();
    }

    public static Unit updateDianaMacroDirect() {
        if (DianaMacroFeature.INSTANCE.getRestoreWardrobeSlot().intValue() != 0) {
            DianaMacroFeature.currentActive = true;
        }
        return Unit.INSTANCE;
    }

    public static Unit updateDianaMacroActive() {
        return updateDianaMacroDirect();
    }

    public static Unit updateDianaMacroCached() {
        NebulaChatLogger.processTextSecondary(DianaMacroFeature.INSTANCE.getMacroName(), "Failed to change setup.");
        return Unit.INSTANCE;
    }

    public static Unit updateDianaMacroLocal() {
        return updateDianaMacroCached();
    }

    public static Unit updateDianaMacroCore() {
        DianaMacroFeature.currentActive = false;
        return Unit.INSTANCE;
    }

    public static Unit updateDianaMacroSecondary() {
        DianaMacroFeature.currentActive = false;
        NebulaChatLogger.processTextSecondary(DianaMacroFeature.INSTANCE.getMacroName(), "Failed to restore setup.");
        return Unit.INSTANCE;
    }

    public static Unit handleDianaMacroAlt(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, DianaMacroFeature.INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static void handleDianaMacroFeature(DianaMacroFeature feature, BlockPos pos) {
        feature.handleBlockPos(pos);
    }

    public static void handleDianaMacroFeature(DianaMacroFeature feature) {
        feature.updateDianaMacroStep();
    }

    public static void handlePacket(Packet<?> packet) {
        DianaLifecycleHelper.handleParticlePacketOnMainThread(packet);
    }

    public static void handleDianaMacroNow(int entityId) {
        DianaLifecycleHelper.handleHurtPacketOnMainThread(entityId);
    }

    public static void handleBlockPosNow(BlockPos pos) {
        if (DianaMacroFeature.macroState == DianaMacroFeature.MacroState.DIG_BURROW) {
            NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Can't aim at burrow " + pos + ", moving to another spot");
            DianaMacroFeature.secondaryLookupCache.put(
                MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer()),
                Unit.INSTANCE
            );
            DianaMacroFeature.rotationHandle = null;
            DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
        }
    }

    public static Unit handleBlockPos(BlockPos pos, String error) {
        return DianaBurrowDigController.onPathfindFailed(DianaMacroFeature.INSTANCE, pos);
    }

    public static boolean dispatchHandlerCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static boolean dispatchHandlerCallbackNow(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static String formatText(ArmorStand armorStand) {
        Component customName = armorStand.getCustomName();
        return customName != null ? customName.getString() : null;
    }

    public static CharSequence formatCharSequence(HypixelMobTracker.MobCategory mobCategory) {
        return mobCategory.name();
    }

    public static boolean canCat(Cat cat) {
        return DianaMacroFeature.INSTANCE.canLivingEntity(cat);
    }

    public static boolean canLivingEntityNow(LivingEntity entity) {
        return entity.isDeadOrDying();
    }

    public static boolean isLivingEntity(LivingEntity removed, LivingEntity candidate) {
        return candidate.isDeadOrDying()
            || candidate.getId() == removed.getId()
            || !DianaMacroFeature.INSTANCE.canLivingEntity(candidate);
    }

    public static boolean computeBlockPos(BlockPos pos, Cat cat) {
        return cat.tickCount <= 10
            && cat.position().distanceTo(WorldUtils.centerOf(pos)) <= 2.0
            && DianaMacroFeature.INSTANCE.canLivingEntity(cat)
            && HypixelMobTracker.isTrackableMobDefault(HypixelMobTracker.INSTANCE, cat, null, 1, null);
    }

    public static boolean canPosition(Vec3 targetVec, BlockPos burrowPos, BlockPos standPos) {
        return DianaBurrowDigController.canStandAndSeeBurrow(targetVec, burrowPos, standPos);
    }

    public static boolean canPosition(Vec3 origin, LivingEntity entity) {
        return DianaLifecycleHelper.canEngageNearOrigin(DianaMacroFeature.INSTANCE, origin, entity);
    }

    public static boolean isDianaMacro() {
        return DianaMacroFeature.INSTANCE.getSecondaryWeaponType() == 0;
    }

    public static boolean isDianaMacroNow() {
        return isDianaMacro();
    }

    public static boolean shouldDianaMacroSafe() {
        return !DianaMacroFeature.INSTANCE.getSwapWardrobeDuringFight();
    }

    public static boolean shouldDianaMacroDirect() {
        return DianaMacroFeature.INSTANCE.getShowHud();
    }

    public static boolean shouldDianaMacroFast() {
        int secType = DianaMacroFeature.INSTANCE.getSecondaryWeaponType();
        return secType < 2
            || secType >= 4
            || !ArraysKt.contains(
                DianaMacroFeature.INSTANCE.getSecondaryWeaponMobs(),
                ArraysKt.indexOf(DianaMacroFeature.TEXT_ARRAY, "King Minos")
            );
    }

    public static boolean shouldDianaMacroCached() {
        return DianaMacroFeature.INSTANCE.hasRequiredRole();
    }

    public static final class LivingEntityFilter implements Function1 {
        public static final LivingEntityFilter INSTANCE = new LivingEntityFilter();

        public final Boolean canEntityFilter(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canEntityFilter(obj);
        }
    }

    public static final class CatFilter implements Function1 {
        public static final CatFilter INSTANCE = new CatFilter();

        public final Boolean canCatFilter(Object obj) {
            return obj instanceof Cat;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canCatFilter(obj);
        }
    }

    public static final class ActiveCatFilter implements Function1 {
        public final Vec3 targetPosition;
        public final double threshold;

        public ActiveCatFilter(Vec3 targetPosition, double threshold) {
            this.targetPosition = targetPosition;
            this.threshold = threshold;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }

    public static final class CurrentCatFilter implements Function1 {
        public static final CurrentCatFilter INSTANCE = new CurrentCatFilter();

        public final Boolean canCatFilter(Object obj) {
            return obj instanceof Cat;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canCatFilter(obj);
        }
    }

    public static final class ConditionPredicate implements Function1 {
        public final Vec3 targetPosition;
        public final double threshold;

        public ConditionPredicate(Vec3 targetPosition, double threshold) {
            this.targetPosition = targetPosition;
            this.threshold = threshold;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }

    public static final class CretanBullWaitHandler {
        public static final CretanBullWaitHandler INSTANCE = new CretanBullWaitHandler();
        public static int selectedIndex = -1;
        public static Vec3 targetPosition;
        public static int counter;
        public static boolean active;

        public final boolean isActive() {
            return active;
        }

        public final boolean isLivingEntity(LivingEntity entity) {
            return DianaMobSpawnController.tickCretanBullWait(entity);
        }

        public final void updateBullWait() {
            if (active) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }
            selectedIndex = -1;
            targetPosition = null;
            counter = 0;
            active = false;
        }

        public static final Unit handleText(String str) {
            counter = 8;
            return Unit.INSTANCE;
        }
    }

    public static final class DianaHudSingletons {
        public static final DianaHudSingletons INSTANCE = new DianaHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -925705099,
            false,
            (Function2) (composer, number) -> renderDianaHud((Composer) composer, ((Number) number).intValue())
        );

        public static final Unit renderDianaHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                DianaMacroHudOverlay.renderDianaMacro(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public final Function2 getComposableContent() {
            return composableContent;
        }
    }
}
