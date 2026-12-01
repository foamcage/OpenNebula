package zip.nebula.client.util.entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket.AttributeSnapshot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team.Visibility;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.SkyBlockEvents.HypixelMobSpawnEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.fishing.tasks.BlackHoleTracker;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.scores.Team;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class HypixelMobTracker {

    public static final HypixelMobTracker INSTANCE = new HypixelMobTracker();

    public static final Regex STANDARD_NAMETAG_REGEX = new Regex("\\[Lv(\\d+)] (.+?) (.+?) ([\\d,.]+[kMB]?)/([\\d,.]+[kMB]?)\u2764");

    public static final Regex JERRY_NAMETAG_REGEX = new Regex("\\[Lv(\\d+)] .+ (Green|Blue|Purple|Golden) Jerry \\d+ Hits");

    public static final Regex SKULL_HEALTH_REGEX = new Regex("^(.+) (\u2620+)$");

    public static final KeySetView pendingEntityIds = ConcurrentHashMap.newKeySet();

    public static final ConcurrentHashMap spawnPositions = new ConcurrentHashMap();

    public static final ConcurrentHashMap observedMaxHealth = new ConcurrentHashMap();

    public static final Set IGNORED_NAMETAG_PREFIXES;

    public final String getMobName(LivingEntity livingEntity) {
        HypixelMobTracker.MobNametag mobNametag = this.findBestNametag(livingEntity, MobHeadTextureUtil.resolveSequenceForEntity(livingEntity));
        return mobNametag != null ? mobNametag.getMobName() : null;
    }

    public static final boolean isDistinctFromEntity(LivingEntity livingEntity, ArmorStand armorStand) {
        return !Objects.equals(armorStand, livingEntity);
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        Packet packet = post.getPacket();
        switch ((Object) (packet)) {
           case ClientboundAddEntityPacket _ -> {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
                    return;
                }
      LocalPlayer player2 = player;
      Vec3 vec = new Vec3(((ClientboundAddEntityPacket) packet).getX(), ((ClientboundAddEntityPacket) packet).getY(), ((ClientboundAddEntityPacket) packet).getZ());
      if (player2.position().distanceTo(vec) >= 60.0 || ((ClientboundAddEntityPacket) packet).getId() == player2.getId()) {
                    return;
                }
      pendingEntityIds.add(((ClientboundAddEntityPacket) packet).getId());
      spawnPositions.put(((ClientboundAddEntityPacket) packet).getId(), vec);
           }
           case ClientboundUpdateAttributesPacket _ -> {
      if (!pendingEntityIds.contains(((ClientboundUpdateAttributesPacket) packet).getEntityId())) {
                    return;
                }
      Iterable values = ((ClientboundUpdateAttributesPacket) packet).getValues();
      Iterator it = values.iterator();
      Object obj;
      obj = null;
      while (it.hasNext()) {
                    Object item = it.next();
                    AttributeSnapshot attributeSnapshot = (AttributeSnapshot) item;
                    if (Objects.equals(attributeSnapshot.attribute(), Attributes.MAX_HEALTH)) {
                        obj = (AttributeSnapshot) item;
                        break;
                    }
                }
      if (obj == null) {
                    return;
                }
      double value = ((AttributeSnapshot) obj).base();
      final kotlin.jvm.functions.Function2 captured1 = (doubleVal, doubleVal2) -> HypixelMobTracker.selectMaxHealth((java.lang.Double) doubleVal, (java.lang.Double) doubleVal2);
      observedMaxHealth.merge(((ClientboundUpdateAttributesPacket) packet).getEntityId(), value, ((java.util.function.BiFunction) (arg, obj3) -> HypixelMobTracker.invokeHealthMerger(captured1, arg, obj3)));
           }
           case null, default -> {}
        }
    }

    private HypixelMobTracker.MobNametag parseMobNametag(ArmorStand armorStand) {
        Component customName = armorStand.getCustomName();
        if (customName != null) {
            String text = customName.getString();
            if (text != null) {
                String str = text;
                MatchResult match = KotlinStringUtils.regexFind(STANDARD_NAMETAG_REGEX, str);
                if (match != null) {
                    String text2 = StringsKt.trim((String) match.getGroupValues().get(2)).toString();
                    Integer parsedInt = StringsKt.toIntOrNull((String) match.getGroupValues().get(1));
                    if (parsedInt != null) {
                        int idx = parsedInt;
                        String text3 = StringsKt.trim((String) match.getGroupValues().get(3)).toString();
                        Double value = INSTANCE.parseCompactNumber((String) match.getGroupValues().get(5));
                        Iterable entries = HypixelMobTracker.MobCategory.getEntries();
                        Double value2 = value;
                        String text4 = text3;
                        int index = idx;
                        Collection list = new ArrayList();
                        for (Object item : entries) {
                            HypixelMobTracker.MobCategory mobCategory = (HypixelMobTracker.MobCategory) item;
                            if (text2.contains(mobCategory.getSymbol())) {
                                list.add(item);
                            }
                        }
                        List list2 = (List) list;
                        return new HypixelMobTracker.MobNametag(armorStand, index, text4, value2, list2);
                    }
                    return null;
                }
                match = KotlinStringUtils.regexFind(JERRY_NAMETAG_REGEX, str);
                if (match != null) {
                    HypixelMobTracker.MobNametag mobNametag = null;
                    Integer parsedInt2 = StringsKt.toIntOrNull((String) match.getGroupValues().get(1));
                    if (parsedInt2 != null) {
                        mobNametag = new HypixelMobTracker.MobNametag(armorStand, parsedInt2, match.getGroupValues().get(2) + " Jerry", null, CollectionsKt.listOf(HypixelMobTracker.MobCategory.HUMANOID));
                        return mobNametag;
                    }
                    return null;
                }
                match = KotlinStringUtils.regexFind(SKULL_HEALTH_REGEX, str);
                if (match != null) {
                    return new HypixelMobTracker.MobNametag(armorStand, 0, StringsKt.trim((String) match.getGroupValues().get(1)).toString(), (double) ((String) match.getGroupValues().get(2)).length(), CollectionsKt.emptyList());
                }
                return null;
            }
        }
        return null;
    }

    public static final CharSequence formatMobCategoryName(HypixelMobTracker.MobCategory mobCategory) {
        return mobCategory.name();
    }

    public static final Double selectMaxHealth(Double doubleVal, Double doubleVal2) {
        return Math.max(doubleVal, doubleVal2);
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        boolean flag = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
                ClientLevel level2 = level;
                for (Integer intVal : ((Iterable<java.lang.Integer>)(CollectionsKt.toList(pendingEntityIds)))) {
                    Entity entity = level2.getEntity(intVal);
                    LivingEntity livingEntity = entity instanceof LivingEntity ? (LivingEntity) entity : null;
                    if (!(entity instanceof LivingEntity)) {
                        pendingEntityIds.remove(intVal);
                        spawnPositions.remove(intVal);
                        observedMaxHealth.remove(intVal);
                    } else {
                        LivingEntity livingEntity2 = livingEntity;
                        if (livingEntity2.isAlive() && livingEntity2.tickCount <= 10) {
                            Double value = (Double) observedMaxHealth.get(intVal);
                            if (!(player2.distanceTo(livingEntity2) >= 60.0F) && livingEntity2.getId() != player2.getId() && this.isTrackableMob(livingEntity2, value)) {
                                Vec3 vec = (Vec3) spawnPositions.get(intVal);
                                if (vec == null) {
                                    vec = livingEntity2.position();
                                }
                                Vec3 vec2 = vec;
                                AABB bounds = new AABB(vec2.x - 1.0, vec2.y - 0.5, vec2.z - 1.0, vec2.x + 1.0, vec2.y + 3.0, vec2.z + 1.0).minmax(livingEntity2.getBoundingBox().inflate(1.0, 2.0, 1.0));
                                Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                                Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, HypixelMobTracker.ArmorStandFilter.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> HypixelMobTracker.isDistinctFromEntity(livingEntity2, (ArmorStand) armorStand)));
                                HypixelMobTracker.MobNametag mobNametag = this.findBestNametag(livingEntity2, sequence2);
                                if (mobNametag != null) {
                                    HypixelMobTracker.MobNametag mobNametag2 = mobNametag;
                                    Iterator it = sequence2.iterator();
                                    while (true) {
                                        boolean matched;
                                        if (it.hasNext()) {
                                            label117: {
                                                Object obj = it.next();
                                                ArmorStand armorStand2 = (ArmorStand) obj;
                                                Component customName = armorStand2.getCustomName();
                                                if (customName != null) {
                                                    String text = customName.getString();
                                                    if (text != null) {
                                                        String str = text;
                                                        flag = str.startsWith("Spawned by: ") && !MobHeadTextureUtil.matchesPlayerPrimary(player2, StringsKt.removePrefix(str, "Spawned by: "));
                                                        break label117;
                                                    }
                                                }
                                                flag = false;
                                            }
                                            if (!flag) {
                                                continue;
                                            }
                                            matched = true;
                                        } else {
                                            matched = false;
                                        }
                                        if (!matched) {
                                            pendingEntityIds.remove(intVal);
                                            spawnPositions.remove(intVal);
                                            observedMaxHealth.remove(intVal);
                                            double value2;
                                            if (value != null) {
                                                value2 = value;
                                            } else {
                                                Double maxHealth = mobNametag2.getMaxHealth();
                                                value2 = maxHealth != null ? maxHealth : MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity2);
                                            }
                                            double value3 = value2;
                                            if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)) {
                                                String mobName = mobNametag2.getMobName();
                                                int level3 = mobNametag2.getLevel();
                                                String text2 = NebulaRuntime.resolveTextEntry(vec2);
                                                String formatted = KotlinStdlib.joinToString(mobNametag2.getMobTypes(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) mobCategory -> HypixelMobTracker.formatMobCategoryName((HypixelMobTracker.MobCategory) mobCategory)), 31);
                                                String text3 = text2;
                                                int idx = level3;
                                                String text4 = mobName;
                                                NebulaChatLogger.logText("Detected mob spawn: " + text4 + "/" + intVal + " (Level " + idx + ", Max Health " + value3 + ", Pos: " + text3 + ", Types: " + formatted + ")");
                                            }
                                            new HypixelMobSpawnEvent(livingEntity2, mobNametag2.getStand(), vec2, mobNametag2.getMobName(), mobNametag2.getLevel(), value3, mobNametag2.getMobTypes()).postEvent();
                                        }
                                        break;
                                    }
                                }
                            }
                        } else {
                            pendingEntityIds.remove(intVal);
                            spawnPositions.remove(intVal);
                            observedMaxHealth.remove(intVal);
                        }
                    }
                }
            }
        }
    }

    private Double parseCompactNumber(String str) {
        Character character = StringsKt.lastOrNull(str);
        byte sizeDp = 107;
        double value;
        if (character != null && character == sizeDp) {
            value = 1000.0;
        } else {
            sizeDp = 77;
            if (character != null && character == sizeDp) {
                value = 1000000.0;
            } else {
                sizeDp = 66;
                value = character != null && character == sizeDp ? 1.0E9 : 1.0;
            }
        }
        double value2 = value;
        char[] chs = new char[] { 'k', 'M', 'B' };
        Double parsedDouble = StringsKt.toDoubleOrNull((StringsKt.trimEnd(str, chs)).replace(",", ""));
        return parsedDouble != null ? parsedDouble * value2 : null;
    }

    static {
        String[] strs = new String[] { "CLICK", "SEASONAL SKINS", "GATE KEEPER", "BLACKSMITH", "SHOP", "TREASURES", "QUEST", "'s Water Hydra", "'s Tank Zombie", "'s The Emperor", "Black Hole" };
        IGNORED_NAMETAG_PREFIXES = SetsKt.setOf(strs);
    }

    private HypixelMobTracker.MobNametag findBestNametag(LivingEntity livingEntity, Sequence sequence) {
        Sequence sequence2 = SequencesKt.mapNotNull(sequence, ((kotlin.jvm.functions.Function1) armorStand -> HypixelMobTracker.parseNametagLambda((ArmorStand) armorStand)));
        Comparator freshEntityComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         HypixelMobTracker.MobNametag cmpMobNametag = (HypixelMobTracker.MobNametag)_cmpA1;
         Comparable cmpComparable = cmpMobNametag.getStand().tickCount <= 10 ? 0 : 1;
         cmpMobNametag = (HypixelMobTracker.MobNametag)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpMobNametag.getStand().tickCount <= 10 ? 0 : 1);
      });
        return (HypixelMobTracker.MobNametag) SequencesKt.minWithOrNull(sequence2, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
            int cmpIdx = (freshEntityComparator).compare(_cmpA2, _cmpB2);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                HypixelMobTracker.MobNametag cmpMobNametag2 = (HypixelMobTracker.MobNametag) _cmpA2;
                Comparable cmpComparable3 = (livingEntity).distanceToSqr(cmpMobNametag2.getStand());
                cmpMobNametag2 = (HypixelMobTracker.MobNametag) _cmpB2;
                Comparable cmpComparable22 = cmpComparable3;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, (livingEntity).distanceToSqr(cmpMobNametag2.getStand()));
            }
            return cmpIdx2;
        }));
    }

    public final boolean isTrackableMob(LivingEntity livingEntity, Double doubleVal) {
        double value = Math.max((double) livingEntity.getHealth(), MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity));
        if ((!(livingEntity instanceof Villager) || value != 20.0) && (!(livingEntity instanceof WitherBoss) || value != 300.0) && (!(livingEntity instanceof Witch) || ((Witch) livingEntity).getId() > 500) && (!(livingEntity instanceof Cow) || ((Cow) livingEntity).getId() > 500) && (!(livingEntity instanceof Pig) || ((Pig) livingEntity).getId() > 600) && (!(livingEntity instanceof SnowGolem) || ((SnowGolem) livingEntity).getId() > 500) && (!(livingEntity instanceof RemotePlayer) || !MobHeadTextureUtil.matchesPlayerPrimary((Player) livingEntity)) && (!(livingEntity instanceof RemotePlayer) || ((RemotePlayer) livingEntity).getYRot() != 0.0F || ((RemotePlayer) livingEntity).getXRot() != 0.0F || livingEntity.yHeadRot != 0.0F || livingEntity.yBodyRot != 0.0F || livingEntity.onGround() || ((RemotePlayer) livingEntity).getDeltaMovement().lengthSqr() != 0.0) && (!(livingEntity instanceof MagmaCube) || !(value <= 20.0) || !((MagmaCube) livingEntity).isBaby() || !((MagmaCube) livingEntity).isInvisible())) {
            if (livingEntity instanceof MagmaCube && ((MagmaCube) livingEntity).getHealth() <= 1.0F) {
                Sequence sequence = MobHeadTextureUtil.resolveSequenceForEntity(livingEntity);
                Iterator it = sequence.iterator();
                boolean flag;
                while (true) {
                    if (!it.hasNext()) {
                        flag = false;
                        break;
                    }
                    label381: {
                        Object obj = it.next();
                        ArmorStand armorStand = (ArmorStand) obj;
                        Component customName = armorStand.getCustomName();
                        if (customName != null) {
                            String text = customName.getString();
                            if (text != null) {
                                label376: {
                                    String str = text;
                                    if (str.length() > 0) {
                                        CharSequence text5 = str;
                                        label372: {
                                            for (int i = 0; i < text5.length(); i++) {
                                                char ch = text5.charAt(i);
                                                if (ch != 9608) {
                                                    flag = false;
                                                    break label372;
                                                }
                                            }
                                            flag = true;
                                        }
                                        if (flag) {
                                            flag = true;
                                            break label376;
                                        }
                                    }
                                    flag = false;
                                }
                                break label381;
                            }
                        }
                        flag = false;
                    }
                    if (flag) {
                        flag = true;
                        break;
                    }
                }
                if (flag) {
                    return false;
                }
            }
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if ((!(player != null) || (livingEntity.getId() != player.getId())) && !(livingEntity instanceof Bat) && !(livingEntity instanceof SkeletonHorse)) {
                Sequence sequence2 = MobHeadTextureUtil.resolveSequenceForEntity(livingEntity);
                Iterator it2 = sequence2.iterator();
                boolean matched;
                while (true) {
                    if (!it2.hasNext()) {
                        matched = false;
                        break;
                    }
                    Object item = it2.next();
                    ArmorStand armorStand2 = (ArmorStand) item;
                    Iterable iterable = IGNORED_NAMETAG_PREFIXES;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched = false;
                    } else {
                        Iterator it3 = iterable.iterator();
                        while (true) {
                            if (!it3.hasNext()) {
                                matched = false;
                                break;
                            }
                            label338: {
                                Object item2 = it3.next();
                                String text6 = (String) item2;
                                Component customName2 = armorStand2.getCustomName();
                                if (customName2 != null) {
                                    String text2 = customName2.getString();
                                    if (text2 != null) {
                                        matched = text2.startsWith(text6);
                                        break label338;
                                    }
                                }
                                matched = false;
                            }
                            if (matched) {
                                matched = true;
                                break;
                            }
                        }
                    }
                    if (matched) {
                        matched = true;
                        break;
                    }
                }
                if (matched) {
                    return false;
                }
                if (livingEntity instanceof ArmorStand && BlackHoleTracker.INSTANCE.isBlackHoleOrLinkedStand((ArmorStand) livingEntity)) {
                    return false;
                }
                double value2 = doubleVal != null ? doubleVal : value;
                if ((int) value2 == livingEntity.invulnerableTime) {
                    return false;
                }
                Iterable ENTRIES = HypixelMobTracker.EquipmentSlotEntries.ENTRIES;
                if (ENTRIES instanceof Collection && ((Collection) ENTRIES).isEmpty()) {
                    matched = true;
                } else {
                    Iterator it4 = ENTRIES.iterator();
                    matched = true;
                    while (it4.hasNext()) {
                        Object item3 = it4.next();
                        EquipmentSlot equipmentSlot = (EquipmentSlot) item3;
                        if (!livingEntity.getItemBySlot(equipmentSlot).isEmpty()) {
                            matched = false;
                            break;
                        }
                    }
                }
                boolean matched2 = matched;
                if (livingEntity instanceof ArmorStand && matched2) {
                    return false;
                }
                if (livingEntity instanceof ArmorStand && !livingEntity.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                    label306: {
                        Component customName3 = ((ArmorStand) livingEntity).getCustomName();
                        if (customName3 != null) {
                            String text3 = customName3.getString();
                            if (text3 != null) {
                                CharSequence text7 = text3;
                                String[] strs = new String[] { "\u2764", "\u2727", "\u2588" };
                                matched = NebulaRuntime.valueWithDefaults(text7, strs, false, 2, null);
                                break label306;
                            }
                        }
                        matched = false;
                    }
                    if (!matched) {
                        return false;
                    }
                }
                if (livingEntity instanceof ArmorStand) {
                    label299: {
                        Component customName4 = ((ArmorStand) livingEntity).getCustomName();
                        if (customName4 != null) {
                            String text4 = customName4.getString();
                            if (text4 != null) {
                                CharSequence text8 = text4;
                                String[] strs2 = new String[] { "\u2764", "\u2727", "\u2588" };
                                matched = NebulaRuntime.valueWithDefaults(text8, strs2, false, 2, null);
                                break label299;
                            }
                        }
                        matched = false;
                    }
                    if (matched) {
                        return false;
                    }
                }
                if (livingEntity instanceof Creeper && ((Creeper) livingEntity).isPowered()) {
                    return true;
                }
                PlayerTeam team = livingEntity.getTeam();
                if (team == null) {
                    return true;
                }
                PlayerTeam playerTeam = team;
                return playerTeam.getNameTagVisibility() == Visibility.NEVER || playerTeam.getNameTagVisibility() == Visibility.HIDE_FOR_OTHER_TEAMS && livingEntity.getTeam() != playerTeam;
            }
        }
        return false;
    }

    public static boolean isTrackableMobDefault(HypixelMobTracker hypixelMobTracker, LivingEntity livingEntity, Double doubleVal, int idx, Object obj) {
        if ((idx & 1) != 0) {
            doubleVal = null;
        }
        return hypixelMobTracker.isTrackableMob(livingEntity, doubleVal);
    }

    public static final Double invokeHealthMerger(Function2 block, Object obj, Object obj2) {
        return (Double) block.invoke(obj, obj2);
    }

    public static final HypixelMobTracker.MobNametag parseNametagLambda(ArmorStand armorStand) {
        return INSTANCE.parseMobNametag(armorStand);
    }

    public static final class EquipmentSlotEntries {

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(EquipmentSlot.values());
    }

    public static final class MobNametag {

        public final ArmorStand stand;

        public final int level;

        public final String mobName;

        public final Double maxHealth;

        public final List mobTypes;

        public final Double getMaxHealth() {
            return this.maxHealth;
        }

        public MobNametag(ArmorStand stand2, int level2, String mobName2, Double maxHealth2, List mobTypes2) {
            this.stand = stand2;
            this.level = level2;
            this.mobName = mobName2;
            this.maxHealth = maxHealth2;
            this.mobTypes = mobTypes2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof HypixelMobTracker.MobNametag)) {
                return false;
            } else {
                HypixelMobTracker.MobNametag mobNametag = (HypixelMobTracker.MobNametag) other;
                if (!Objects.equals(this.stand, mobNametag.stand)) {
                    return false;
                } else if (this.level != mobNametag.level) {
                    return false;
                } else if (!Objects.equals(this.mobName, mobNametag.mobName)) {
                    return false;
                } else {
                    return (Intrinsics.areEqual(this.maxHealth, mobNametag.maxHealth)) && (Objects.equals(this.mobTypes, mobNametag.mobTypes));
                }
            }
        }

        @Override
        public String toString() {
            List mobTypes2 = this.mobTypes;
            Double maxHealth2 = this.maxHealth;
            String mobName2 = this.mobName;
            int level2 = this.level;
            ArmorStand stand2 = this.stand;
            return "MobNametag(stand=" + stand2 + ", level=" + level2 + ", mobName=" + mobName2 + ", maxHealth=" + maxHealth2 + ", mobTypes=" + mobTypes2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.stand.hashCode();
            idx = idx * 31 + Integer.hashCode(this.level);
            idx = idx * 31 + this.mobName.hashCode();
            idx = idx * 31 + (this.maxHealth == null ? 0 : this.maxHealth.hashCode());
            return idx * 31 + this.mobTypes.hashCode();
        }

        public final int getLevel() {
            return this.level;
        }

        public final String getMobName() {
            return this.mobName;
        }

        public final ArmorStand getStand() {
            return this.stand;
        }

        public final List getMobTypes() {
            return this.mobTypes;
        }
    }

    public static enum MobCategory {

        AIRBORNE("\u2708"),
        ANIMAL("\u262e"),
        AQUATIC("\u2693"),
        ARCANE("\u2643"),
        ARTHROPOD("\u0416"),
        CONSTRUCT("\u2699"),
        CUBIC("\u2682"),
        ELUSIVE("\u2663"),
        ENDER("\u2299"),
        FROZEN("\u2603"),
        GLACIAL("\u2744"),
        HUMANOID("\u2730"),
        INFERNAL("\u2668"),
        MAGMATIC("\u2646"),
        MYTHOLOGICAL("\u273f"),
        PEST("\u0d60"),
        SHIELDED("\u26e8"),
        SKELETAL("\ud83e\uddb4"),
        SPOOKY("\u263d"),
        SUBTERRANEAN("\u26cf"),
        UNDEAD("\u0f15"),
        WITHER("\u2620"),
        WOODLAND("\u2e19");

        public final String symbol;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        private MobCategory(String symbol2) {
            this.symbol = symbol2;
        }

        public final String getSymbol() {
            return this.symbol;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }

    }

    public static final class ArmorStandFilter implements Function1 {

        public static final HypixelMobTracker.ArmorStandFilter INSTANCE = new HypixelMobTracker.ArmorStandFilter();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }


}
