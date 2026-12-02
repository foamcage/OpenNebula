package zip.nebula.client.feature.farming.pest;

import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.farming.PestMacroFeature;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class PestVacuumTrackerHelper {
    private static final String[] VACUUM_ITEM_IDS = new String[]{
        "INFINI_VACUUM_HOOVERIUS",
        "INFINI_VACUUM",
        "SKYMART_HYPER_VACUUM",
        "SKYMART_TURBO_VACUUM",
        "SKYMART_VACUUM"
    };

    private PestVacuumTrackerHelper() {
    }

    public static double resolveVacuumRange(ItemStack stack) {
        String itemId = SkyBlockItemUtils.resolveText(stack);
        return switch (itemId) {
            case "INFINI_VACUUM_HOOVERIUS" -> 15.0;
            case "INFINI_VACUUM" -> 12.5;
            case "SKYMART_HYPER_VACUUM" -> 10.0;
            case "SKYMART_TURBO_VACUUM" -> 7.5;
            default -> 5.0;
        };
    }

    public static Integer findHotbarVacuumSlot() {
        return SkyBlockMenuHelper.INSTANCE.resolveCount(VACUUM_ITEM_IDS);
    }

    public static boolean isWithinVacuumAndFov(ArmorStand stand, double fov, double vacuumRange) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 targetHead = stand.position().add(0.0, (double) stand.getBbHeight() - 0.3, 0.0);
        if (player.getEyePosition().distanceTo(targetHead) >= vacuumRange - 1.4) {
            return false;
        }
        Rotation targetRot = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION,
            stand.position(),
            null,
            2,
            null
        );
        double angleDiff = Rotation.COMPANION.getRotationSecondary().computeDistance(targetRot);
        return angleDiff <= fov / 2.0;
    }

    public static boolean canStartCleanup(PestVacuumController self, int threshold) {
        if (MinecraftAccessor.getPlayer() == null) {
            return false;
        }
        if (System.INSTANCE.now().compareTo(PestVacuumController.extendedLastUpdateInstant) < 0) {
            return false;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            return false;
        }
        if (PestVacuumController.alternateCount < threshold) {
            return false;
        }
        if (PestMacroFeature.INSTANCE.getTravelConfig().getText() != null) {
            return false;
        }
        if (self.getINFINIVACUUM() == null) {
            if (PestVacuumController.cooldownTimer.hasElapsed(true)) {
                NebulaChatLogger.processTextPrimary(
                    "Pest Macro",
                    "Pest cleanup skipped! Put your vacuum in the hotbar. It is needed to track pests even when Lasso Pests is enabled."
                );
            }
            return false;
        }
        return LassoPestsFeature.INSTANCE.getText() == null;
    }

    public static boolean tryStartOpportunisticKill(PestVacuumController self, PestVacuumController.Settings settings) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || LassoPestsFeature.INSTANCE.getEnabled()) {
            return false;
        }
        Integer vacuumSlot = self.getINFINIVACUUM();
        if (vacuumSlot == null) {
            return false;
        }
        double range = self.resolveDistance(player.getInventory().getItem(vacuumSlot.intValue()));
        if (self.resolvePair(settings.getFov(), range) == null) {
            return false;
        }
        PestVacuumController.Settings pathOnlySettings = PestVacuumController.Settings.copyWithDefaults(
            settings,
            null,
            true,
            0.0,
            5,
            null
        );
        self.processUnit(kotlin.Unit.INSTANCE, pathOnlySettings);
        return self.isRunning();
    }

    public static void startVacuumSession(PestVacuumController self, PestVacuumController.Settings settings) {
        self.stopIfRunning();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            Runnable callback = settings.getCallback();
            if (callback != null) {
                callback.run();
            }
            return;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            self.logPestMacro(settings, "Not in the garden!");
            return;
        }
        String travelBlocker = PestMacroFeature.INSTANCE.getTravelConfig().getText();
        if (travelBlocker != null) {
            self.logPestMacro(settings, travelBlocker);
            return;
        }
        Integer vacuumSlot = self.getINFINIVACUUM();
        if (vacuumSlot == null) {
            self.logPestMacro(settings, "You don't have any vacuum in the hotbar!");
            return;
        }
        PestVacuumController.primaryCount = vacuumSlot.intValue();
        PestVacuumController.distance = self.resolveDistance(player.getInventory().getItem(PestVacuumController.primaryCount));
        PestVacuumController.primaryEnabled = LassoPestsFeature.INSTANCE.getEnabled() && !settings.isPathOnly();
        if (PestVacuumController.primaryEnabled) {
            String lassoBlocker = LassoPestsFeature.INSTANCE.getText();
            if (lassoBlocker != null) {
                self.logPestMacro(settings, lassoBlocker);
                return;
            }
            LassoPestsFeature.INSTANCE.processTarget();
        }
        activateSessionState(self, settings);
    }

    private static void activateSessionState(PestVacuumController self, PestVacuumController.Settings settings) {
        PestVacuumController.primaryNestedState = settings;
        PestVacuumController.count = PestVacuumController.alternateCount;
        self.resolveMACROREOCCURRINGSTATS().processTargetSecondary();
        MacroStatsTracker.invokeWithDefaults(self.resolveMACROREOCCURRINGSTATS(), false, 1, null);
        PestVacuumController.secondaryLastUpdateInstant = System.INSTANCE.now();
        PestVacuumController.Mode initialMode = settings.isPathOnly()
            ? PestVacuumController.Mode.KILLING
            : PestVacuumController.Mode.TRACKING;
        self.logPestMacroExtra(initialMode);
        self.setRunning(true);
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, PestVacuumController.primaryCount, "pest-macro", null, 4, null);
        NebulaChatLogger.logText(
            "Pest Macro",
            "Starting with " + PestVacuumController.alternateCount + " pests, vacuum range " + PestVacuumController.distance
        );
    }

    public static boolean isLassoActiveForCurrentTarget() {
        if (!PestVacuumController.primaryEnabled) {
            return false;
        }
        Integer currentTargetId = null;
        if (PestVacuumController.pair != null) {
            ArmorStand target = (ArmorStand) PestVacuumController.pair.getFirst();
            if (target != null) {
                currentTargetId = target.getId();
            }
        }
        return !CollectionsKt.contains(PestVacuumController.itemSet, currentTargetId);
    }

    public static Pair findNearestPestTarget(double fov, double maxDistance) {
        Sequence entities = MobHeadTextureUtil.getSequence();
        Sequence armorStands = SequencesKt.filter(entities, PestVacuumController.PrimaryHolder.INSTANCE);
        Sequence matureStands = SequencesKt.filter(armorStands, (Function1) stand -> PestVacuumController.isArmorStand((ArmorStand) stand));
        Sequence mappedPairs = SequencesKt.mapNotNull(matureStands, (Function1) stand -> PestVacuumController.resolvePair((ArmorStand) stand));
        Sequence inRangePairs = SequencesKt.filter(
            mappedPairs,
            (Function1) pair -> PestVacuumController.isDistance(fov, maxDistance, (Pair) pair)
        );
        Function1[] comparators = new Function1[]{
            (Function1) pair -> PestVacuumController.getComparable((Pair) pair),
            (Function1) pair -> PestVacuumController.resolveComparable((Pair) pair)
        };
        return (Pair) SequencesKt.minWithOrNull(inRangePairs, ComparisonsKt.compareBy(comparators));
    }

    public static PestType matchPestType(ArmorStand stand) {
        String textureLabel = MobHeadTextureUtil.resolveLabelForEntity(stand, null, 1, null);
        String headItemId = SkyBlockItemUtils.resolveText(stand.getItemBySlot(EquipmentSlot.HEAD));
        for (Object item : PestType.getEntries()) {
            PestType pestType = (PestType) item;
            String[] skins = pestType.getSkinTextures();
            if (ArraysKt.contains(skins, textureLabel) || ArraysKt.contains(skins, headItemId)) {
                return pestType;
            }
        }
        return null;
    }

    public static Vec3 extrapolateTrackerPosition() {
        List recentPoints = CollectionsKt.takeLast(PestVacuumController.secondaryItems, 5);
        if (recentPoints.size() != 5) {
            return null;
        }
        Iterator it = recentPoints.iterator();
        if (!it.hasNext()) {
            throw new UnsupportedOperationException("Empty collection can't be reduced.");
        }
        Vec3 sum = (Vec3) it.next();
        while (it.hasNext()) {
            sum = sum.add((Vec3) it.next());
        }
        Vec3 centroid = sum.scale(1.0 / (double) recentPoints.size());
        Vec3 startMid = ((Vec3) recentPoints.get(0)).add((Vec3) recentPoints.get(1)).scale(0.5);
        Vec3 endMid = ((Vec3) recentPoints.get(3)).add((Vec3) recentPoints.get(4)).scale(0.5);
        return centroid.add(endMid.subtract(startMid).scale(1.25));
    }

    public static void recordTrackerParticle(PestVacuumController self, Vec3 particlePos) {
        if (!self.isRunning()) {
            return;
        }
        long elapsed = KotlinStdlib.instantMinus(System.INSTANCE.now(), PestVacuumController.primaryLastUpdateInstant);
        long window = DurationKt.toDuration(2.5, DurationUnit.SECONDS);
        if (KotlinStdlib.durationCompare(elapsed, window) >= 0) {
            return;
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        Vec3 previousPoint = self.resolvePositionPrimary();
        if (previousPoint == null) {
            if (particlePos.distanceTo(playerPos) > 5.0) {
                return;
            }
            NebulaChatLogger.logText("Pest Macro", "Pest Tracker found " + particlePos);
        } else {
            Vec3 step = particlePos.subtract(previousPoint);
            double stepLen = step.length();
            if (!(0.02 <= stepLen && stepLen <= 3.0)) {
                return;
            }
            if (step.normalize().dot(previousPoint.subtract(playerPos).normalize()) < -0.25) {
                return;
            }
        }
        PestVacuumController.secondaryItems.add(particlePos);
    }

    public static void syncTabListPests() {
        if (MinecraftAccessor.getPlayer() == null || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            PestVacuumController.alternateItems = null;
            PestVacuumController.alternateCount = 0;
            PestVacuumController.primaryItemSet = SetsKt.emptySet();
            return;
        }
        List strippedLines = TabListManager.INSTANCE.getStrippedLines();
        if (strippedLines == PestVacuumController.alternateItems) {
            return;
        }
        GardenPestTabSnapshot snapshot = GardenPestTracker.resolveEntry(strippedLines);
        Integer alive = snapshot.getAlive();
        if (alive == null) {
            return;
        }
        int aliveCount = alive.intValue();
        if (isStaleZeroTransition(aliveCount)) {
            return;
        }
        PestVacuumController.alternateItems = strippedLines;
        PestVacuumController.alternateCount = aliveCount;
        PestVacuumController.primaryItemSet = aliveCount == 0 ? SetsKt.emptySet() : snapshot.getPlots();
    }

    private static boolean isStaleZeroTransition(int aliveCount) {
        if (PestVacuumController.alternateCount != 0 || aliveCount <= 0) {
            return false;
        }
        List previousLines = PestVacuumController.alternateItems != null
            ? PestVacuumController.alternateItems
            : CollectionsKt.emptyList();
        Integer previousAlive = GardenPestTracker.resolveEntry(previousLines).getAlive();
        if (previousAlive == null || aliveCount != previousAlive.intValue()) {
            return false;
        }
        Iterable scoreboardLines = TabListStateTracker.INSTANCE.getSecondaryItems();
        return anyLineContainsGlyph(scoreboardLines, '\ue067') && !anyLineContainsGlyph(scoreboardLines, '\ue07f');
    }

    private static boolean anyLineContainsGlyph(Iterable lines, char glyph) {
        if (lines instanceof Collection && ((Collection) lines).isEmpty()) {
            return false;
        }
        for (Object obj : lines) {
            if (KotlinStdlib.containsChar((String) obj, glyph, false, 2)) {
                return true;
            }
        }
        return false;
    }

    public static void onScoreboardUpdate(ScoreboardUpdateEvent event) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            return;
        }
        if (!anyLineContainsGlyph(event.getPrimaryItems(), '\ue07f')) {
            return;
        }
        Iterable currentLines = TabListStateTracker.INSTANCE.getSecondaryItems();
        if (!anyLineContainsGlyph(currentLines, '\ue067')) {
            return;
        }
        if (!anyLineContainsGlyph(currentLines, '\ue07f')) {
            NebulaChatLogger.logText("Pest Macro", "Scoreboard cleared the last pest indicator");
            PestVacuumController.alternateCount = 0;
            PestVacuumController.primaryItemSet = SetsKt.emptySet();
        }
    }

    public static void onRender3D(PestVacuumController self, Render3DEvent event) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            return;
        }
        Sequence stands = SequencesKt.filter(MobHeadTextureUtil.getSequence(), PestVacuumController.Holder.INSTANCE);
        for (Object item : KotlinResultUtils.iterable(stands)) {
            ArmorStand stand = (ArmorStand) item;
            if (self.resolveBeetleEnum(stand) != null) {
                Vec3 markerPos = MobHeadTextureUtil.resolveVecForEntity(stand, event.getTickDelta())
                    .add(0.0, (double) stand.getBbHeight() - 0.3, 0.0);
                WorldRender3D.handleWorldRender(
                    WorldRender3D.INSTANCE,
                    event,
                    markerPos,
                    self.resolveAccentColor(stand),
                    2.0,
                    false,
                    8,
                    null
                );
            }
        }
    }

    public static void onEntityRenderState(PestVacuumController self, EntityRenderStateEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof ArmorStand stand)) {
            return;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            return;
        }
        if (self.resolveBeetleEnum(stand) != null) {
            EntityOutlineStyle style = new EntityOutlineStyle(
                self.resolveAccentColor(stand).getRGB(),
                new EntityOutlineEffect.Stroke(3.0F),
                true,
                false
            );
            EntityOutlineRenderer.processEntityRenderState(event.getRenderState(), style);
        }
    }

    public static void onChatReceive(PestVacuumController self, ChatEvent.Receive receive) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            return;
        }
        String rawText = receive.getMessage().getString();
        if (rawText.contains("for killing a")) {
            self.resolvePestsKilled().applyDistance(1.0);
        }
        String stripped = NebulaRuntime.parseTextSecondary(rawText);
        if (self.isRunning()) {
            MatchResult shardMatch = KotlinStringUtils.regexFind(PestVacuumController.PRIMARY_MATCH_PATTERN, stripped);
            if (shardMatch != null) {
                Double parsed = StringsKt.toDoubleOrNull((String) shardMatch.getGroupValues().get(1));
                self.resolvePestShards().applyDistance(parsed != null ? parsed.doubleValue() : 1.0);
            }
        }
        handleSpawnAndTeleportChat(self, rawText, stripped);
    }

    private static void handleSpawnAndTeleportChat(PestVacuumController self, String rawText, String stripped) {
        MatchResult spawnMatch = KotlinStringUtils.regexFind(PestVacuumController.MATCH_PATTERN, stripped);
        if (spawnMatch != null) {
            Integer parsed = StringsKt.toIntOrNull((String) spawnMatch.getGroupValues().get(1));
            PestVacuumController.alternateCount += parsed != null ? parsed.intValue() : 1;
            long delay = DurationKt.toDuration(Random.Default.nextLong(500L, 3000L), DurationUnit.MILLISECONDS);
            Instant delayedUntil = KotlinStdlib.instantPlus(System.INSTANCE.now(), delay);
            PestVacuumController.extendedLastUpdateInstant = (Instant) ComparisonsKt.maxOf(
                PestVacuumController.extendedLastUpdateInstant,
                delayedUntil
            );
        }
        if (PestVacuumController.secondaryNestedState != PestVacuumController.Mode.WAITING_FOR_TELEPORT) {
            return;
        }
        if (rawText.contains("Teleported you to The Barn!")) {
            NebulaChatLogger.logText("Pest Macro", "Barn teleport complete");
            completeTeleportCooldown(self);
        } else if (rawText.startsWith("Teleported you to Plot")) {
            NebulaChatLogger.logText("Pest Macro", "Plot teleport complete");
            completeTeleportCooldown(self);
        }
    }

    private static void completeTeleportCooldown(PestVacuumController self) {
        long settleDelay = DurationKt.toDuration(2, DurationUnit.SECONDS);
        PestVacuumController.alternateLastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), settleDelay);
        self.logPestMacroExtra(PestVacuumController.Mode.TRACKING);
    }

    public static void onParticlePacket(PacketEvent.Receive receive) {
        Packet packet = receive.getPacket();
        if (!(packet instanceof ClientboundLevelParticlesPacket particles)) {
            return;
        }
        boolean isAngryVillagerPoint = Objects.equals(particles.getParticle().getType(), ParticleTypes.ANGRY_VILLAGER.getType())
            && particles.getCount() == 1
            && particles.getMaxSpeed() == 0.0F
            && particles.getXDist() == 0.0F
            && particles.getYDist() == 0.0F
            && particles.getZDist() == 0.0F;
        if (isAngryVillagerPoint) {
            Vec3 pos = new Vec3(particles.getX(), particles.getY(), particles.getZ());
            NebulaRuntime.processCompletionCallbackSecondary(() -> PestVacuumController.processPosition(pos));
        }
    }

    public static Color resolveAccentColor(ArmorStand stand) {
        if (PestVacuumController.pair != null && Objects.equals(PestVacuumController.pair.getFirst(), stand)) {
            return Color.MAGENTA;
        }
        return Color.LIGHT_GRAY;
    }

    public static float computeProgressFactor(PestVacuumController self) {
        if (PestVacuumController.count == 0) {
            return 0.0F;
        }
        int completedCount = LassoPestsFeature.INSTANCE.getEnabled()
            ? PestVacuumController.count - PestVacuumController.alternateCount
            : self.getCountPrimary();
        return RangesKt.coerceIn((float) completedCount / (float) PestVacuumController.count, 0.0F, 1.0F);
    }
}
