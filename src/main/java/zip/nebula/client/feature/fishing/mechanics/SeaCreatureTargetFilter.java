package zip.nebula.client.feature.fishing.mechanics;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.sequences.Sequence;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team.Visibility;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.CombatWeaponHelper;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.fishing.tasks.BlackHoleTracker;
import zip.nebula.client.feature.fishing.tasks.FishingEntityHelper;
import zip.nebula.client.feature.hunting.LotusAtollTracersFeature;
import zip.nebula.client.feature.hunting.MoongladeMarshTracersFeature;
import zip.nebula.client.feature.hunting.TorrhusCanyonTracersFeature;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class SeaCreatureTargetFilter {

    public static final int MAX_TARGET_AGE_TICKS = 6000;
    public static final int DESPAWN_WARNING_TICKS = 5400;

    private static final int MIN_COMMON_NPC_ENTITY_ID = 500;
    private static final int MIN_PIG_ENTITY_ID = 600;
    private static final int LAVA_IGNORE_MIN_TICKS = 4;
    private static final double VILLAGER_NPC_HP = 20.0;
    private static final double WITHER_BANNER_HP = 300.0;
    private static final double BABY_MAGMA_MAX_HP = 20.0;
    private static final double TINY_MAGMA_HP = 4.0;
    private static final float TINY_MAGMA_SIZE = 1.04F;
    private static final double INVISIBLE_MAGMA_MAX_HP = 3500.0;
    private static final float GALATEA_SNIFFER_MAX_HP = 1000001.0F;
    private static final double LOTUS_FROG_MAYOR_HP = 5.0;
    private static final float LOTUS_FROG_SCALE = 4.0F;
    private static final double JERRY_MAX_HP = 6.0;
    private static final double SQUID_IGNORE_MIN_DIST = 1.5;
    private static final double WITHER_IMPACT_MAX_DIST = 5.5;
    private static final float WITHER_IMPACT_DOWN_PITCH = 90.0F;
    private static final float WITHER_IMPACT_SQUID_MIN_PITCH = 80.0F;
    private static final double FLAY_MIN_HORIZ_DIST = 3.5;

    private static final int BAYOU_NPC_MIN_X = 65;
    private static final int BAYOU_NPC_MAX_X = 68;
    private static final int BAYOU_NPC_MIN_Y = 80;
    private static final int BAYOU_NPC_MAX_Y = 84;
    private static final int BAYOU_NPC_MIN_Z = 2;
    private static final int BAYOU_NPC_MAX_Z = 5;

    public static final String SKULL_RELAPAGO_TEXTURE =
        "ewogICJ0aW1lc3RhbXAiIDogMTYyMDEyMDEyODM2OCwKICAicHJvZmlsZUlkIiA6ICJmNDY0NTcxNDNkMTU0ZmEwOTkxNjBlNGJmNzI3ZGNiOSIsCiAgInByb2ZpbGVOYW1lIiA6ICJSZWxhcGFnbzA1IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2MxZWI2ZGY0NzM2YWUyNGRkMTJhM2QwMGY5MWU2ZTNhYTdhZGU2YmJlZmIwOTc4YWZlZjJmMGY5MjQ2MTAxOGYiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==";

    public static final String SKULL_TEAM_HYDRA_TEXTURE =
        "ewogICJ0aW1lc3RhbXAiIDogMTY0MzUwNDM3MjI1NiwKICAicHJvZmlsZUlkIiA6ICI2MzMyMDgwZTY3YTI0Y2MxYjE3ZGJhNzZmM2MwMGYxZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJUZWFtSHlkcmEiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2IzMzI4ZDNlOWQ3MTA0MjAzMjI1NTViMTcyMzkzMDdmMTIyNzBhZGY4MWJmNjNhZmM1MGZhYTA0YjVjMDZlMSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9";

    public static final List<String> GRINCH_NAMES = CollectionsKt.listOf("Grinch");

    public static final Set<String> IGNORED_STAND_PREFIXES = SetsKt.setOf(
        "CLICK",
        "SEASONAL SKINS",
        "GATE KEEPER",
        "BLACKSMITH",
        "SHOP",
        "TREASURES",
        "QUEST",
        "'s Water Hydra",
        "'s Tank Zombie",
        "'s The Emperor",
        "Black Hole"
    );

    private static final String[] HEALTH_BAR_SYMBOLS = new String[]{"\u2764", "\u2727", "\u2588"};
    private static final String[] FLAY_ITEM_IDS = new String[]{"FLAMING_FLAY", "SOUL_WHIP"};
    private static final EnumEntries<EquipmentSlot> EQUIPMENT_SLOTS = EnumEntriesKt.enumEntries(EquipmentSlot.values());

    private SeaCreatureTargetFilter() {}

    public static boolean isCrystalHollowsOneHpMagma(LivingEntity entity) {
        return entity instanceof MagmaCube magma
            && magma.getHealth() == 1.0F
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS;
    }

    public static boolean isInvisibleUnresolvedMob(LivingEntity entity, String formattedLabel) {
        if (formattedLabel != null || SeaCreatureNameParser.canLivingEntity(entity) || !entity.isInvisible()) {
            return false;
        }
        return (!(entity instanceof Zombie) && !(entity instanceof Slime)) || !entity.isBaby();
    }

    public static boolean isSquidVariant(LivingEntity entity, String knownLabel) {
        if (!(entity instanceof Squid)) {
            return false;
        }
        if (!(entity instanceof GlowSquid)) {
            return true;
        }
        String resolved = knownLabel != null ? knownLabel : SeaCreatureNameParser.matchesText(entity);
        return resolved == null;
    }

    public static boolean isBlackHoleOrGalateaWeakenTarget(LivingEntity entity, String formattedLabel) {
        if (BlackHoleTracker.INSTANCE.shouldWeakenForBlackHole(entity, formattedLabel)) {
            return true;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GALATEA) {
            return false;
        }
        if (entity instanceof Strider) {
            return true;
        }
        return entity instanceof RemotePlayer rp && rp.getName().getString().startsWith("Ent");
    }

    public static boolean isLiquidBelowAtPitch(float pitch) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.TROPHY)
            || !player.onGround()
            || player.isInLiquid()) {
            return false;
        }
        BlockPos blockPos = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            player.getEyePosition(),
            new Rotation(Rotation.COMPANION.getRotationAlt().getYaw(), pitch),
            3.0,
            false,
            true,
            false,
            false,
            null,
            232,
            null
        ).getBlockPos();
        return !WorldUtils.getLoadedBlockState(blockPos).getFluidState().isEmpty();
    }

    public static boolean canWitherImpactTarget(LivingEntity entity, String formattedLabel) {
        if (isBlackHoleOrGalateaWeakenTarget(entity, formattedLabel)) {
            return false;
        }
        if (isLiquidBelowAtPitch(WITHER_IMPACT_DOWN_PITCH)) {
            NebulaChatLogger.logText(FishingMacroFeature.INSTANCE.getMacroName(), "Will Wither Impact into liquid, avoiding using it");
            return false;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (entity.position().distanceTo(player.position()) >= WITHER_IMPACT_MAX_DIST
            || entity instanceof Villager
            || (int) MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity) == entity.invulnerableTime
            || ActionBarStatsParser.INSTANCE.getCountPrimary() <= CombatWeaponHelper.INSTANCE.getCountSecondary()) {
            return false;
        }
        Component customName = entity.getCustomName();
        String name = customName != null && customName.getString() != null ? customName.getString() : entity.getName().getString();
        if (NebulaRuntime.valueWithDefaultsAlt(name, GRINCH_NAMES, false, 2, null)) {
            return false;
        }
        if (isSquidVariant(entity, null) && player.getXRot() <= WITHER_IMPACT_SQUID_MIN_PITCH) {
            return false;
        }
        return !FishingSpotFinder.INSTANCE.isSpotFinder();
    }

    public static boolean isFacingPlayerWithin45Deg(LivingEntity entity) {
        if (entity instanceof WitherBoss) {
            return true;
        }
        Rotation toEntity = Rotation.COMPANION.resolveRotationSecondary(
            MinecraftAccessor.getPlayer().getEyePosition(),
            entity.getEyePosition()
        );
        return Math.abs(Rotation.COMPANION.resolveRotationAlt(entity).resolveRotationSecondary(toEntity).getYaw()) < 45.0F;
    }

    public static boolean isNearOtherPlayerHook(LivingEntity entity) {
        Vec3 ownHookPos = FishingMacroFeature.INSTANCE.getActiveTargetPosition();
        if (ownHookPos == null) {
            return false;
        }
        double ownDist = WorldUtils.horizontalDistance(entity.position(), ownHookPos);
        Sequence<?> sequence = MobHeadTextureUtil.getSequence();
        for (Object obj : KotlinResultUtils.iterable(sequence)) {
            if (obj instanceof RemotePlayer rp && rp.fishing != null) {
                FishingHook hook = rp.fishing;
                if (WorldUtils.horizontalDistance(entity.position(), hook.position()) < ownDist) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean canUseFlayFromDistance(LivingEntity entity, String formattedLabel) {
        if (SkyBlockMenuHelper.INSTANCE.resolveCount(FLAY_ITEM_IDS) == null) {
            return false;
        }
        double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), entity.position());
        return entity instanceof Strider
            && !MobHeadTextureUtil.matchesEntityPrimaryAlt(entity)
            && !isInvisibleUnresolvedMob(entity, formattedLabel)
            && horizDist > FLAY_MIN_HORIZ_DIST;
    }

    public static boolean canTargetEntity(LivingEntity entity, String knownName, boolean allowZeroRotRemotePlayer) {
        if (isMountedJawbusFollower(entity, knownName)) {
            return false;
        }
        double baseMaxHp = MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity);
        double mayorHp = MobHeadTextureUtil.resolveDistanceForEntity(entity);
        double effectiveMaxHp = Math.max((double) entity.getHealth(), baseMaxHp);
        if (!passesBaseEntityChecks(entity, baseMaxHp, effectiveMaxHp, allowZeroRotRemotePlayer)) {
            return false;
        }
        if (hasIgnoredNametagOrSkull(entity)) {
            return false;
        }
        if (SeaCreatureNameParser.canLivingEntity(entity)) {
            return true;
        }
        if (entity instanceof ArmorStand stand && isInvalidArmorStandTarget(stand)) {
            return false;
        }
        if (!hasValidTargetTeam(entity)) {
            return false;
        }
        return passesIslandAndCombatRules(entity, knownName, baseMaxHp, mayorHp);
    }

    private static boolean isMountedJawbusFollower(LivingEntity entity, String knownName) {
        if (!(entity.getFirstPassenger() instanceof RemotePlayer)) {
            return false;
        }
        String resolved = knownName != null ? knownName : SeaCreatureNameParser.matchesText(entity);
        return Objects.equals(resolved, "Jawbus Follower");
    }

    private static boolean passesBaseEntityChecks(
        LivingEntity entity,
        double baseMaxHp,
        double effectiveMaxHp,
        boolean allowZeroRotRemotePlayer
    ) {
        if (Objects.equals(entity, MinecraftAccessor.getPlayer())
            || MobHeadTextureUtil.matchesEntityPrimaryAlt(entity)
            || entity.tickCount > MAX_TARGET_AGE_TICKS
            || PrimalFearHandlerFeature.INSTANCE.matchesEntity(entity)
            || baseMaxHp >= Float.MAX_VALUE
            || (int) baseMaxHp == entity.invulnerableTime
            || entity instanceof Bat
            || entity instanceof SkeletonHorse
            || isCrystalHollowsOneHpMagma(entity)) {
            return false;
        }
        if ((entity instanceof Villager && effectiveMaxHp == VILLAGER_NPC_HP)
            || (entity instanceof WitherBoss && effectiveMaxHp == WITHER_BANNER_HP)
            || (entity instanceof Witch witch && witch.getId() <= MIN_COMMON_NPC_ENTITY_ID)
            || (entity instanceof Cow cow && cow.getId() <= MIN_COMMON_NPC_ENTITY_ID)
            || (entity instanceof Pig pig && pig.getId() <= MIN_PIG_ENTITY_ID)
            || (entity instanceof SnowGolem golem && golem.getId() <= MIN_COMMON_NPC_ENTITY_ID)) {
            return false;
        }
        if (entity instanceof RemotePlayer rp && !isValidRemotePlayerState(rp, allowZeroRotRemotePlayer)) {
            return false;
        }
        return !(entity instanceof MagmaCube magma && isIgnoredMagmaCube(magma, effectiveMaxHp));
    }

    private static boolean isValidRemotePlayerState(RemotePlayer rp, boolean allowZeroRot) {
        if (MobHeadTextureUtil.matchesPlayerPrimary((Player) rp)) {
            return false;
        }
        return allowZeroRot
            || rp.getYRot() != 0.0F
            || rp.getXRot() != 0.0F
            || rp.yHeadRot != 0.0F
            || rp.yBodyRot != 0.0F
            || rp.onGround();
    }

    private static boolean isIgnoredMagmaCube(MagmaCube magma, double effectiveMaxHp) {
        if (effectiveMaxHp <= BABY_MAGMA_MAX_HP && magma.isBaby() && magma.isInvisible()) {
            return true;
        }
        return effectiveMaxHp == TINY_MAGMA_HP
            && magma.isInvisible()
            && magma.getBbWidth() == TINY_MAGMA_SIZE
            && magma.getBbHeight() == TINY_MAGMA_SIZE;
    }

    private static boolean hasIgnoredNametagOrSkull(LivingEntity entity) {
        if (entity instanceof ArmorStand stand && BlackHoleTracker.INSTANCE.isBlackHoleOrLinkedStand(stand)) {
            return true;
        }
        String mainhandTexture = MobHeadTextureUtil.resolveLabelForEntity(entity, EquipmentSlot.MAINHAND);
        if (Objects.equals(mainhandTexture, SKULL_TEAM_HYDRA_TEXTURE)
            || Objects.equals(mainhandTexture, SKULL_RELAPAGO_TEXTURE)) {
            return true;
        }
        Sequence<?> stands = MobHeadTextureUtil.resolveSequenceForEntity(entity);
        Iterator<?> it = stands.iterator();
        while (it.hasNext()) {
            ArmorStand stand = (ArmorStand) it.next();
            if (matchesIgnoredStandPrefix(stand)) {
                return true;
            }
            if (Objects.equals(MobHeadTextureUtil.resolveLabelForEntity(stand, null, 1, null), SKULL_RELAPAGO_TEXTURE)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesIgnoredStandPrefix(ArmorStand stand) {
        Component customName = stand.getCustomName();
        if (customName == null) {
            return false;
        }
        String text = customName.getString();
        if (text == null) {
            return false;
        }
        for (String prefix : IGNORED_STAND_PREFIXES) {
            if (text.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isInvalidArmorStandTarget(ArmorStand stand) {
        boolean allSlotsEmpty = true;
        for (EquipmentSlot slot : EQUIPMENT_SLOTS) {
            if (!stand.getItemBySlot(slot).isEmpty()) {
                allSlotsEmpty = false;
                break;
            }
        }
        if (allSlotsEmpty
            || !stand.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
            || !stand.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
            return true;
        }
        Component customName = stand.getCustomName();
        if (customName == null || customName.getString() == null) {
            return false;
        }
        return NebulaRuntime.valueWithDefaults(customName.getString(), HEALTH_BAR_SYMBOLS, false, 2, null);
    }

    private static boolean hasValidTargetTeam(LivingEntity entity) {
        if (entity instanceof Creeper creeper && creeper.isPowered()) {
            return true;
        }
        PlayerTeam team = entity.getTeam();
        if (team == null || team.getNameTagVisibility() == Visibility.NEVER) {
            return true;
        }
        return team.getNameTagVisibility() == Visibility.HIDE_FOR_OTHER_TEAMS
            && !Objects.equals(MinecraftAccessor.getPlayer().getTeam(), team);
    }

    private static boolean passesIslandAndCombatRules(
        LivingEntity entity,
        String knownName,
        double baseMaxHp,
        double mayorHp
    ) {
        if (entity instanceof Villager && baseMaxHp <= JERRY_MAX_HP) {
            String resolved = knownName != null ? knownName : SeaCreatureNameParser.matchesText(entity);
            if (resolved != null && resolved.endsWith(" Jerry")) {
                return JerryHandlerFeature.INSTANCE.getEnabled();
            }
        }
        if (BlackHoleTracker.INSTANCE.isReadyToCaptureInActiveBlackHole(entity, knownName)) {
            String display = knownName != null
                ? knownName
                : StringsKt.trim(NebulaRuntime.parseTextSecondary(entity.getName().getString())).toString();
            FishingMacroFeature.INSTANCE.setText(
                "Ignoring entity " + entity.getId() + " " + display + " at " + entity.getHealth() + "/" + baseMaxHp
                    + " (HP with Mayor: " + mayorHp + ") HP near Black Hole!"
            );
            return false;
        }
        if (entity instanceof MagmaCube magma && magma.isInvisible() && !magma.isBaby() && baseMaxHp <= INVISIBLE_MAGMA_MAX_HP) {
            return true;
        }
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (macro.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)) {
            return Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "South Reaches")
                && entity instanceof Strider
                && !FishingEntityHelper.isSuffocatingInBlocksDefault(FishingEntityHelper.INSTANCE, entity, 0.0, 2, null);
        }
        if (isIgnoredIslandEntity(entity, baseMaxHp, mayorHp)) {
            return false;
        }
        return passesLavaSquidAndBayouChecks(entity, knownName, baseMaxHp);
    }

    private static boolean isIgnoredIslandEntity(LivingEntity entity, double baseMaxHp, double mayorHp) {
        if (entity instanceof RemotePlayer rp
            && Objects.equals(rp.getName().getString(), "firemage")
            && (int) rp.getHealth() == (int) baseMaxHp) {
            return true;
        }
        if (entity instanceof Drowned drowned && drowned.getVehicle() instanceof Strider) {
            return true;
        }
        return switch (SkyBlockProfileTracker.INSTANCE.getEntry()) {
            case TORRHUS_CANYON -> TorrhusCanyonTracersFeature.INSTANCE.formatText(entity) != null;
            case GALATEA -> MoongladeMarshTracersFeature.INSTANCE.formatText(entity) != null
                || (entity instanceof Sniffer sniffer && sniffer.getHealth() <= GALATEA_SNIFFER_MAX_HP);
            case LOTUS_ATOLL -> LotusAtollTracersFeature.INSTANCE.formatText(entity) != null
                || (entity instanceof Frog frog && mayorHp == LOTUS_FROG_MAYOR_HP && frog.getScale() == LOTUS_FROG_SCALE);
            default -> false;
        };
    }

    private static boolean passesLavaSquidAndBayouChecks(LivingEntity entity, String knownName, double baseMaxHp) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (macro.getIgnoreTargetsInLava()
            && entity.tickCount > LAVA_IGNORE_MIN_TICKS
            && !macro.isFishingMode(FishingMacroFeature.FishingMode.WORM)
            && FishingEntityHelper.INSTANCE.isAboveLava(entity)
            && macro.getMacroState() != FishingMacroFeature.MacroState.USING_WITHER_IMPACT) {
            return false;
        }
        if (!macro.getAttackSquids()
            && WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), entity.position()) > SQUID_IGNORE_MIN_DIST
            && isSquidFilterMode(macro)
            && isSquidVariant(entity, knownName)) {
            return false;
        }
        if (baseMaxHp <= (double) entity.invulnerableTime
            && entity.getDeltaMovement().distanceTo(Vec3.ZERO) < 0.1
            && !entity.isPassenger()
            && entity.hurtTime == 0) {
            return false;
        }
        return !isInsideBayouNpcZone(entity.blockPosition());
    }

    private static boolean isSquidFilterMode(FishingMacroFeature macro) {
        return macro.isFishingMode(FishingMacroFeature.FishingMode.NORMAL)
            || macro.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)
            || macro.isFishingMode(FishingMacroFeature.FishingMode.BARN);
    }

    public static boolean isInsideBayouNpcZone(BlockPos pos) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.BACKWATER_BAYOU) {
            return false;
        }
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        return x >= BAYOU_NPC_MIN_X && x < BAYOU_NPC_MAX_X
            && y >= BAYOU_NPC_MIN_Y && y < BAYOU_NPC_MAX_Y
            && z >= BAYOU_NPC_MIN_Z && z < BAYOU_NPC_MAX_Z;
    }
}
