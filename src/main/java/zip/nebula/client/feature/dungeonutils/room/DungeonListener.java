package zip.nebula.client.feature.dungeonutils.room;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.text.MatchResult;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.M7DragonCoordinates;
import zip.nebula.client.feature.dungeonsolvers.puzzle.M7DragonDeathTracker;
import zip.nebula.client.mixins.accessor.LivingEntityHealthAccessor;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.m7.CorruptedRelicTracker;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonAttempt;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonLifecycleState;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonReportsFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonSplitsFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonType;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
public final class DungeonListener {

    public static final DungeonListener INSTANCE = new DungeonListener();

    public static final M7DragonDeathTracker health = new M7DragonDeathTracker(((kotlin.jvm.functions.Function1) str -> DungeonListener.resolveTextAlt((java.lang.String) str)));

    public static long timestamp;

    public static long secondaryTimestamp;

    public static long altTimestamp;

    public static final Map entriesMap = new LinkedHashMap();

    public static List items;

    public static Set entries = SetsKt.emptySet();

    @Subscribe(priority = 100)
    public final void onStart(ClientTickEvent.Start start) {
        int idx = ((int)(timestamp++));
        if (this.isListenerReadySecondary() && MinecraftAccessor.getPlayer() != null) {
            Object altUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
            byte sizeDp = 5;
            if (altUi != null && ((Integer) altUi) == sizeDp) {
                this.updateHealth("DungeonListener");
            }
            if (this.isHealth()) {
                List secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
                if (items != secondaryItems) {
                    items = secondaryItems;
                    Iterable entries2 = M7DragonType.getEntries();
                    Collection set = new LinkedHashSet();
                    for (Object item : entries2) {
                        M7DragonType m7DragonType = (M7DragonType) item;
                        Iterable iterable = secondaryItems;
                        boolean flag;
                        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                            flag = false;
                        } else {
                            Iterator it = iterable.iterator();
                            flag = false;
                            while (it.hasNext()) {
                                Object obj = it.next();
                                String str = (String) obj;
                                if (str.contains(m7DragonType.getLabelPrimary() + " Dragon")) {
                                    flag = true;
                                    break;
                                }
                            }
                        }
                        if (flag) {
                            set.add(item);
                        }
                    }
                    entries = (Set) set;
                }
                ClientLevel level = MinecraftAccessor.getInstance().level;
                if (level != null) {
                    ClientLevel level2 = level;
                    Iterable entries3 = M7DragonType.getEntries();
                    for (Object item2 : entries3) {
                        M7DragonType m7DragonType2 = (M7DragonType) item2;
                        if (level2.getChunkSource().hasChunk(M7DragonCoordinates.resolveBlockPos(m7DragonType2).getX() >> 4, M7DragonCoordinates.resolveBlockPos(m7DragonType2).getZ() >> 4)) {
                            health.registerREDEnum(m7DragonType2, !level2.getBlockState(M7DragonCoordinates.resolveBlockPos(m7DragonType2)).isAir());
                        }
                    }
                    Set set2 = new LinkedHashSet();
                    Iterable iterable2 = level2.entitiesForRendering();
                    Collection list = new ArrayList();
                    for (Object item3 : iterable2) {
                        if (item3 instanceof EnderDragon) {
                            list.add(item3);
                        }
                    }
                    Iterable iterable3 = (List) list;
                    for (Object item4 : iterable3) {
                        EnderDragon enderDragon = (EnderDragon) item4;
                        set2.add(enderDragon.getId());
                        Iterable values = health.getOrderedMap().values();
                        Iterator it2 = values.iterator();
                        while (true) {
                            if (!it2.hasNext()) {
                                altUi = null;
                                break;
                            }
                            Object item6 = it2.next();
                            M7DragonAttempt m7DragonAttempt = (M7DragonAttempt) item6;
                            altUi = m7DragonAttempt.getEntityId();
                            int id = enderDragon.getId();
                            if (altUi != null && ((Integer) altUi) == id) {
                                altUi = item6;
                                break;
                            }
                        }
                        Object m7DragonAttempt2 = (altUi);
                        if ((M7DragonAttempt)(altUi) != null) {
                            M7DragonAttempt m7DragonAttempt3 = ((M7DragonAttempt) m7DragonAttempt2);
                            if (m7DragonAttempt3.getState() == M7DragonLifecycleState.UNLOADED) {
                                health.getREDEnum(m7DragonAttempt3.getColor(), enderDragon.getId(), INSTANCE.getTimestampSecondary(), m7DragonAttempt3.isHighSpawn());
                            }
                            if (m7DragonAttempt3.getState() != M7DragonLifecycleState.DEAD && enderDragon.dragonDeathTime > 0) {
                                health.processTarget(m7DragonAttempt3, INSTANCE.getTimestampSecondary(), "death animation");
                            }
                        }
                    }
                    Iterable values2 = health.getOrderedMap().values();
                    for (Object item5 : values2) {
                        M7DragonAttempt m7DragonAttempt4 = (M7DragonAttempt) item5;
                        Integer entityId = m7DragonAttempt4.getEntityId();
                        if (entityId != null && !set2.contains(entityId)) {
                            health.processCount(entityId, INSTANCE.getTimestampSecondary());
                        }
                        if (m7DragonAttempt4.getState() == M7DragonLifecycleState.UNLOADED) {
                            boolean matched = entries.contains(m7DragonAttempt4.getColor());
                            INSTANCE.recordEntriesMap("unload/" + m7DragonAttempt4.getColor(), "entity=" + entityId + " scoreboard=" + matched);
                            if (matched) {
                                m7DragonAttempt4.setMissingSinceTick(null);
                            } else {
                                if (m7DragonAttempt4.getMissingSinceTick() == null) {
                                    m7DragonAttempt4.setMissingSinceTick(INSTANCE.getTimestampSecondary());
                                }
                                if (INSTANCE.getTimestampSecondary() - m7DragonAttempt4.getMissingSinceTick() >= 40L) {
                                    health.processTarget(m7DragonAttempt4, INSTANCE.getTimestampSecondary(), "unloaded and absent from scoreboard for 40 ticks");
                                }
                            }
                        }
                        if (m7DragonAttempt4.getState() == M7DragonLifecycleState.SPAWNING && INSTANCE.getTimestampSecondary() - m7DragonAttempt4.getWarningTick() > 140L) {
                            health.processTarget(m7DragonAttempt4, INSTANCE.getTimestampSecondary(), "spawn warning expired without entity");
                        }
                    }
                }
            }
        }
    }

    public final void updateItems() {
        items = null;
        entries = SetsKt.emptySet();
        health.processTarget();
        secondaryTimestamp = 0L;
        altTimestamp = 0L;
        timestamp = 0L;
        entriesMap.clear();
    }

    public final boolean isListenerReady() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if ((player != null) && (player.isAlive())) {
            Iterable values = DungeonScannerFeature.INSTANCE.getEntriesMap().values();
            boolean flag;
            if (values instanceof Collection && ((Collection) values).isEmpty()) {
                flag = false;
            } else {
                Iterator it = values.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    DungeonPlayer dungeonPlayer = (DungeonPlayer) obj;
                    if (dungeonPlayer.isExtraEnabled() && dungeonPlayer.isFallbackEnabled()) {
                        flag = true;
                        break;
                    }
                }
            }
            if (!flag) {
                return false;
            }
        }
        return true;
    }

    public final M7DragonDeathTracker getHealth() {
        return health;
    }

    public final void recordEntriesMap(String str, String str2) {
        if (!Objects.equals(entriesMap.put(str, str2), str2)) {
            NebulaChatLogger.logText("M7/" + str, str2);
        }
    }

    public static final CharSequence resolveText(Setting setting) {
        Object value = setting.getValue();
        return setting.getName() + "=" + (value instanceof int[] ? KotlinReflectBridge.ArraysKt_joinToString$default_3((int[]) value, null, null, null, 0, null, null, 63, null) : value);
    }

    public final boolean isHealth() {
        return this.isListenerReadySecondary() && health.isEnabled();
    }

    public final boolean isListenerReadySecondary() {
        return DungeonBossPhaseTracker.INSTANCE.isActive() && Objects.equals(DungeonBossPhaseTracker.INSTANCE.getText(), "M7");
    }

    public final Long getTimestamp() {
        Long secondaryTimestamp2 = DungeonBossPhaseTracker.INSTANCE.getSecondaryTimestamp();
        if (secondaryTimestamp2 != null) {
            Long val = secondaryTimestamp2 + (long) 61;
            long val2 = val.longValue();
            secondaryTimestamp2 = INSTANCE.isListenerReadySecondary() ? val : null;
        } else {
            secondaryTimestamp2 = null;
        }
        return secondaryTimestamp2;
    }

    public final long getTimestampSecondary() {
        return ServerTickTracker.INSTANCE.getTotalServerTicks();
    }

    public final long getSecondaryTimestamp() {
        return secondaryTimestamp;
    }

    public final long getAltTimestamp() {
        return altTimestamp;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateItems();
    }

    public final DungeonPlayer.ArcherKind getEntry() {
        Iterable values = DungeonScannerFeature.INSTANCE.getEntriesMap().values();
        Iterator it = values.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                DungeonPlayer dungeonPlayer = (DungeonPlayer) item;
                if (!dungeonPlayer.isExtraEnabled()) {
                    continue;
                }
                obj = (DungeonPlayer) item;
                break;
            }
        if (obj != null) {
            DungeonPlayer.ArcherKind entry = ((DungeonPlayer)(obj)).getEntry();
            if (entry != null) {
                return entry;
            }
        }
        return DungeonPlayer.ArcherKind.EMPTY;
    }

    public final M7DragonType getRed() {
        Object red = M7DragonSplitsFeature.INSTANCE.getRed();
        if (red != null) {
            M7DragonType m7DragonType = ((M7DragonType) red);
            M7DragonLifecycleState[] m7DragonLifecycleStates = new M7DragonLifecycleState[] { M7DragonLifecycleState.SPAWNING, M7DragonLifecycleState.ALIVE };
            Iterable iterable = SetsKt.setOf(m7DragonLifecycleStates);
            M7DragonAttempt m7DragonAttempt = (M7DragonAttempt) health.getOrderedMap().get(m7DragonType);
            if (CollectionsKt.contains(iterable, m7DragonAttempt != null ? m7DragonAttempt.getState() : null)) {
                return m7DragonType;
            }
        }
        Iterable values = health.getOrderedMap().values();
        Collection list = new ArrayList();
        for (Object item : values) {
            M7DragonAttempt m7DragonAttempt2 = (M7DragonAttempt) item;
            M7DragonLifecycleState[] m7DragonLifecycleStates2 = new M7DragonLifecycleState[] { M7DragonLifecycleState.SPAWNING, M7DragonLifecycleState.ALIVE };
            if (SetsKt.setOf(m7DragonLifecycleStates2).contains(m7DragonAttempt2.getState())) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Vec3 vec = player.position();
            if (vec != null) {
                Vec3 vec2 = vec;
                Iterable iterable2 = list2;
                Iterator it = iterable2.iterator();
                red = null;
                while (it.hasNext()) {
                        Object obj = it.next();
                        M7DragonAttempt m7DragonAttempt3 = (M7DragonAttempt) obj;
                        if (!M7DragonCoordinates.resolveBoundingBoxPrimary(m7DragonAttempt3.getColor()).contains(vec2)) {
                            continue;
                        }
                        red = obj;
                        break;
                    }
                Object m7DragonAttempt4 = (red);
                if ((M7DragonAttempt)(red) != null) {
                    red = ((M7DragonAttempt) m7DragonAttempt4).getColor();
                    if (red != null) {
                        return ((M7DragonType) red);
                    }
                }
                M7DragonAttempt m7DragonAttempt5 = (M7DragonAttempt) CollectionsKt.singleOrNull(list2);
                return m7DragonAttempt5 != null ? m7DragonAttempt5.getColor() : null;
            }
        }
        return null;
    }

    @Subscribe(priority = Integer.MAX_VALUE)
    public final void onPre(PacketProcessEvent.Pre pre) {
        if (this.isHealth()) {
            Packet packet = pre.getPacket();
            if (packet instanceof ClientboundLevelParticlesPacket) {
                ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket) packet : null);
                if (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.FLAME)) {
                    M7DragonType m7DragonType = M7DragonType.Companion.resolveMDragonTypeForDistance(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ(), clientboundLevelParticlesPacket.getCount(), clientboundLevelParticlesPacket.getXDist(), clientboundLevelParticlesPacket.getYDist(), clientboundLevelParticlesPacket.getZDist(), clientboundLevelParticlesPacket.getMaxSpeed());
                    if (m7DragonType == null) {
                        if (clientboundLevelParticlesPacket.getCount() == 20) {
                            double y = clientboundLevelParticlesPacket.getY();
                            if ((18.0 <= y) && (y <= 28.0)) {
                                double x = clientboundLevelParticlesPacket.getX();
                                double y2 = clientboundLevelParticlesPacket.getY();
                                double z = clientboundLevelParticlesPacket.getZ();
                                float xDist = clientboundLevelParticlesPacket.getXDist();
                                float yDist = clientboundLevelParticlesPacket.getYDist();
                                float maxSpeed = clientboundLevelParticlesPacket.getMaxSpeed();
                                float zDist = clientboundLevelParticlesPacket.getZDist();
                                float amount = yDist;
                                float amount2 = xDist;
                                double value = z;
                                double value2 = y2;
                                double value3 = x;
                                this.recordEntriesMap("spawn-signature", "Rejected flame x=" + value3 + " y=" + value2 + " z=" + value + " offsets=" + amount2 + "," + amount + "," + zDist + " speed=" + maxSpeed);
                            }
                        }
                    } else {
                        if (health.resolveREDEnum(m7DragonType, clientboundLevelParticlesPacket.getY() == 27.0, this.getTimestampSecondary()) != null) {
                            double x2 = clientboundLevelParticlesPacket.getX();
                            double y3 = clientboundLevelParticlesPacket.getY();
                            boolean isOverrideLimiter = clientboundLevelParticlesPacket.isOverrideLimiter();
                            double z2 = clientboundLevelParticlesPacket.getZ();
                            double value4 = y3;
                            double value5 = x2;
                            NebulaChatLogger.logText("M7/Spawn", "Accepted " + m7DragonType + " particle center=" + value5 + "," + value4 + "," + z2 + " force=" + isOverrideLimiter);
                        }
                    }
                }
            }
        }
    }

    @Subscribe(priority = 100)
    public final void onReceive(ChatEvent.Receive receive) {
        if (this.isListenerReadySecondary()) {
            String str;
            label53: {
                str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
                switch(str.hashCode()) {
                    case -344609556:
                        if (!str.equals("[BOSS] Wither King: Incredible. You did what I couldn't do myself.")) {
                            break label53;
                        }
                        break;
                    case -260439297:
                        if (str.equals("[BOSS] Necron: All this, for nothing...")) {
                            this.updateHealth("Necron dialogue");
                        }
                        break label53;
                    case 2116839197:
                        if (!str.equals("[BOSS] The Wither King: Incredible. You did what I couldn't do myself.")) {
                            break label53;
                        }
                        break;
                    default:
                        break label53;
                }
                if (health.isEnabled()) {
                    M7DragonReportsFeature.INSTANCE.updateDragonReports();
                    health.applyTimestamp(this.getTimestampSecondary());
                    altTimestamp = System.nanoTime();
                }
            }
            MatchResult match = CorruptedRelicTracker.INSTANCE.getMATCH_PATTERN().matchEntire(str);
            if (match != null) {
                MatchResult match2 = match;
                if (health.isEnabled()) {
                    Iterable entries2 = M7DragonType.getEntries();
                    Iterator it = entries2.iterator();
                    Object obj;
                    M7DragonType m7DragonType;
                    do {
                        if (!it.hasNext()) {
                            throw new NoSuchElementException("Collection contains no element matching the predicate.");
                        }
                        obj = it.next();
                        m7DragonType = (M7DragonType) obj;
                    } while (!Objects.equals(m7DragonType.getLabel(), match2.getGroupValues().get(2)));
                    M7DragonType m7DragonType2 = (M7DragonType) obj;
                    if (health.getPrimaryOrderedMap().put(match2.getGroupValues().get(1), m7DragonType2) != m7DragonType2) {
                        Object item = match2.getGroupValues().get(1);
                        String label = m7DragonType2.getLabel();
                        long timestampSecondary = INSTANCE.getTimestampSecondary();
                        String text = label;
                        Object item2 = item;
                        NebulaChatLogger.logText("M7/Relic", "Pickup player=" + item2 + " color=" + text + " source=chat tick=" + timestampSecondary);
                    }
                }
            }
        }
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        Object obj = null;
        if (this.isHealth()) {
            Packet packet = post.getPacket();
            switch ((Object) (packet)) {
               case ClientboundAddEntityPacket _ -> {
      if (!Objects.equals(((ClientboundAddEntityPacket) packet).getType(), EntityTypes.ENDER_DRAGON)) {
                        return;
                    }
      Iterable values = health.getOrderedMap().values();
      Iterator it = values.iterator();
      Object item4;
      while (true) {
                        if (!it.hasNext()) {
                            item4 = null;
                            break;
                        }
                        Object item5 = it.next();
                        M7DragonAttempt m7DragonAttempt = (M7DragonAttempt) item5;
                        item4 = m7DragonAttempt.getEntityId();
                        int id = ((ClientboundAddEntityPacket) packet).getId();
                        if (item4 != null && ((Number)(item4)).intValue() == id) {
                            item4 = item5;
                            break;
                        }
                    }
      M7DragonAttempt m7DragonAttempt2;
      label304: {
                        m7DragonAttempt2 = (M7DragonAttempt) item4;
                        if (m7DragonAttempt2 != null) {
                            item4 = m7DragonAttempt2.getColor();
                            if (item4 != null) {
                                break label304;
                            }
                        }
                        Iterable entries2 = M7DragonType.getEntries();
                        Iterator it2 = entries2.iterator();
                        if (!it2.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        Object item6 = it2.next();
                        if (!it2.hasNext()) {
                            item4 = item6;
                        } else {
                            M7DragonType m7DragonType = (M7DragonType) item6;
                            double value = ((ClientboundAddEntityPacket) packet).getX() - (double) m7DragonType.getCountPrimary();
                            double value2 = ((ClientboundAddEntityPacket) packet).getZ() - (double) m7DragonType.getCountSecondary();
                            double value3 = value * value + value2 * value2;
                            do {
                                Object item7 = it2.next();
                                M7DragonType m7DragonType2 = (M7DragonType) item7;
                                value2 = ((ClientboundAddEntityPacket) packet).getX() - (double) m7DragonType2.getCountPrimary();
                                double value4 = ((ClientboundAddEntityPacket) packet).getZ() - (double) m7DragonType2.getCountSecondary();
                                double value5 = value2 * value2 + value4 * value4;
                                if (Double.compare(value3, value5) > 0) {
                                    item6 = item7;
                                    value3 = value5;
                                }
                            } while (it2.hasNext());
                            item4 = item6;
                        }
                        item4 = (M7DragonType) item4;
                    }
      M7DragonType m7DragonType3 = (M7DragonType) item4;
      int id2 = ((ClientboundAddEntityPacket) packet).getId();
      double x = ((ClientboundAddEntityPacket) packet).getX();
      double y = ((ClientboundAddEntityPacket) packet).getY();
      double z = ((ClientboundAddEntityPacket) packet).getZ();
      boolean flag = m7DragonAttempt2 != null;
      double value6 = z;
      double value7 = y;
      double value8 = x;
      int idx = id2;
      NebulaChatLogger.logText("M7/Spawn", "Entity=" + idx + " position=" + value8 + "," + value7 + "," + value6 + " color=" + m7DragonType3 + " existing=" + flag);
      health.getREDEnum(m7DragonType3, ((ClientboundAddEntityPacket) packet).getId(), this.getTimestampSecondary(), ((ClientboundAddEntityPacket) packet).getY() >= 22.0);
               }
               case ClientboundSetEntityDataPacket _ -> {
      Iterable iterable = ((ClientboundSetEntityDataPacket) packet).packedItems();
      boolean matched = false;
      Object item8;
      label281: {
                        for (Object item : iterable) {
                            DataValue dataValue = (DataValue) item;
                            if (dataValue.id() == LivingEntityHealthAccessor.nebulaClient$getHealthDataAccessor().id()) {
                                item8 = (Float) item;
                                break label281;
                            }
                        }
                        item8 = null;
                    }
      Object item9 = (DataValue) item8 != null ? ((DataValue) item8).value() : null;
      item8 = item9 instanceof Float ? (Float) item9 : null;
      if (!(item9 instanceof Float)) {
                        return;
                    }
      float amount = ((Number)(item8)).floatValue();
      health.processCount(((ClientboundSetEntityDataPacket) packet).id(), amount, this.getTimestampSecondary());
               }
               case ClientboundSoundPacket _ -> {
      if (Objects.equals(((ClientboundSoundPacket) packet).getSound().value(), SoundEvents.ARROW_HIT_PLAYER)) {
                        if (((ClientboundSoundPacket) packet).getSource() != SoundSource.NEUTRAL || ((ClientboundSoundPacket) packet).getVolume() != 1.0F) {
                            this.recordEntriesMap("hits/signature", "Ignored hit sound source=" + ((ClientboundSoundPacket) packet).getSource() + " volume=" + ((ClientboundSoundPacket) packet).getVolume());
                            return;
                        }
                        M7DragonType red = this.getRed();
                        M7DragonAttempt m7DragonAttempt3;
                        if (red != null) {
                            M7DragonType m7DragonType4 = red;
                            m7DragonAttempt3 = (M7DragonAttempt) health.getOrderedMap().get(m7DragonType4);
                        } else {
                            m7DragonAttempt3 = null;
                        }
                        M7DragonAttempt m7DragonAttempt4 = m7DragonAttempt3;
                        if ((m7DragonAttempt4 != null) && (m7DragonAttempt4.recordHit(this.getTimestampSecondary()))) {
                            M7DragonType color = m7DragonAttempt4.getColor();
                            int attemptNumber = m7DragonAttempt4.getAttemptNumber();
                            int count = m7DragonAttempt4.getHitTickOffsets().size();
                            long timestampSecondary = this.getTimestampSecondary();
                            int index = count;
                            int index2 = attemptNumber;
                            M7DragonType m7DragonType5 = color;
                            NebulaChatLogger.logText("M7/Hits", "Observed hit color=" + m7DragonType5 + " attempt=" + index2 + " total=" + index + " tick=" + timestampSecondary + " (sound attribution)");
                        } else {
                            this.recordEntriesMap("hits", "Hit sound without active assigned dragon tick=" + this.getTimestampSecondary());
                        }
                    }
               }
               case ClientboundSetEquipmentPacket _ -> {
      Iterable slots = ((ClientboundSetEquipmentPacket) packet).getSlots();
      boolean matched2 = false;
      boolean matched3;
      if (slots instanceof Collection && ((Collection) slots).isEmpty()) {
                        matched3 = true;
                    } else {
                        Iterator it3 = slots.iterator();
                        matched3 = true;
                        while (it3.hasNext()) {
                            Object item10 = it3.next();
                            Pair pair = (Pair) item10;
                            if (Objects.equals(((ItemStack) pair.getSecond()).getItem(), Items.PACKED_ICE)) {
                                matched3 = false;
                                break;
                            }
                        }
                    }
      if (matched3) {
                        return;
                    }
      ClientLevel level = MinecraftAccessor.getInstance().level;
      Entity entity = level != null ? level.getEntity(((ClientboundSetEquipmentPacket) packet).getEntity()) : null;
      ArmorStand armorStand = entity instanceof ArmorStand ? (ArmorStand) entity : null;
      if (!(entity instanceof ArmorStand)) {
                        return;
                    }
      ArmorStand armorStand2 = armorStand;
      Iterable values2 = health.getOrderedMap().values();
      boolean matched4 = false;
      Collection list = new ArrayList();
      boolean matched5 = false;
      for (Object item2 : values2) {
                        label231: {
                            M7DragonAttempt m7DragonAttempt5 = (M7DragonAttempt) item2;
                            if (m7DragonAttempt5.getState() == M7DragonLifecycleState.ALIVE) {
                                label228: {
                                    Integer entityId = m7DragonAttempt5.getEntityId();
                                    if (entityId != null) {
                                        label225: {
                                            int index3 = entityId.intValue();
                                            ClientLevel level2 = MinecraftAccessor.getInstance().level;
                                            if (level2 != null) {
                                                Entity entity2 = level2.getEntity(index3);
                                                if (entity2 != null) {
                                                    obj = entity2.distanceTo(armorStand2);
                                                    break label225;
                                                }
                                            }
                                            obj = null;
                                        }
                                        if (obj != null) {
                                            float amount2 = ((Number)(obj)).floatValue();
                                            matched3 = amount2 <= 8.0F;
                                            break label228;
                                        }
                                    }
                                    matched3 = false;
                                }
                                if (matched3) {
                                    matched3 = true;
                                    break label231;
                                }
                            }
                            matched3 = false;
                        }
                        if (matched3) {
                            list.add(item2);
                        }
                    }
      List list2 = (List) list;
      if (list2.size() != 1) {
                        int id3 = armorStand2.getId();
                        Iterable iterable2 = list2;
                        int index4 = id3;
                        String str = "M7/Spray";
                        matched4 = false;
                        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                        matched5 = false;
                        for (Object item3 : iterable2) {
                            M7DragonAttempt m7DragonAttempt6 = (M7DragonAttempt) item3;
                            list.add(m7DragonAttempt6.getColor());
                        }
                        List list3 = (List) list;
                        NebulaChatLogger.logText(str, "Ice marker=" + index4 + " ambiguous candidates=" + list3);
                        return;
                    }
      M7DragonAttempt m7DragonAttempt7 = (M7DragonAttempt) CollectionsKt.single(list2);
      if (m7DragonAttempt7.getIceSprayTick() == null) {
                        m7DragonAttempt7.setIceSprayTick(this.getTimestampSecondary());
                        M7DragonType color2 = m7DragonAttempt7.getColor();
                        int id4 = armorStand2.getId();
                        long timestampSecondary2 = this.getTimestampSecondary();
                        Long spawnTick = m7DragonAttempt7.getSpawnTick();
                        long val = timestampSecondary2 - (spawnTick != null ? spawnTick : this.getTimestampSecondary());
                        int index5 = id4;
                        NebulaChatLogger.logText("M7/Spray", color2 + " observed marker=" + index5 + " delay=" + val + "t");
                    }
               }
               case null, default -> {}
            }
        }
    }

    private void updateHealth(String str) {
        if (!health.isEnabled() && !health.isPrimaryEnabled()) {
            secondaryTimestamp = System.nanoTime();
            health.processTimestamp(this.getTimestampSecondary(), str);
            Iterable eventListeners = DungeonUtilsModule.INSTANCE.getEventListeners();
            Collection list = new ArrayList();
            for (Object item : eventListeners) {
                if (item instanceof FeatureBase) {
                    list.add(item);
                }
            }
            eventListeners = (List) list;
            list = new ArrayList();
            for (Object item2 : eventListeners) {
                FeatureBase featureBase = (FeatureBase) item2;
                if (featureBase.getClass().getSimpleName().startsWith("M7")) {
                    list.add(item2);
                }
            }
            eventListeners = (List) list;
            for (Object item3 : eventListeners) {
                FeatureBase featureBase2 = (FeatureBase) item3;
                String formatted = KotlinStdlib.joinToString(featureBase2.getSettingCategory().getSettings(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) setting -> DungeonListener.resolveText((Setting) setting)), 31);
                NebulaChatLogger.logText("M7/Settings", featureBase2.getSettingCategory().getCategoryName() + ": " + formatted);
            }
        }
    }

    public static final Unit resolveTextAlt(String str) {
        NebulaChatLogger.logText("M7", str);
        return Unit.INSTANCE;
    }
}
