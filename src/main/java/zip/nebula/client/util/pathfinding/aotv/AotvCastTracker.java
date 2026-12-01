package zip.nebula.client.util.pathfinding.aotv;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationTimingCalculator;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
public final class AotvCastTracker {

    public static final AotvCastTracker INSTANCE = new AotvCastTracker();

    public static boolean active;

    public static final ArrayDeque queue = new ArrayDeque();

    public static final ArrayList entries = new ArrayList();

    public static int counter;

    public static long lastTimestamp;

    public static volatile Vec3 targetPosition;

    public static volatile Rotation rotation;

    public static boolean currentActive;

    public static AotvCastTracker.PendingCast pendingCast;

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        Packet packet = pre.getPacket();
        if (packet instanceof ClientboundPlayerPositionPacket) {
            ClientboundPlayerPositionPacket clientboundPlayerPositionPacket = (packet instanceof ClientboundPlayerPositionPacket ? (ClientboundPlayerPositionPacket) packet : null);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                Vec3 vec = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(player2), clientboundPlayerPositionPacket.change(), clientboundPlayerPositionPacket.relatives()).position();
                targetPosition = vec;
                long nowMs = System.currentTimeMillis();
                this.findBestAotvCast(nowMs);
                if (queue.isEmpty()) {
                    if (active) {
                        NebulaClient.INSTANCE.getLOGGER().info("AOTV teleport to " + this.formatText(vec) + " with no cast unanswered");
                    }
                } else {
                    ArrayList list = new ArrayList();
                    Vec3 targetPosition2 = ((AotvCastTracker.PendingCast) queue.first()).getTargetPosition();
                    int idx = -1;
                    Iterator it = queue.iterator();
                    int index = 0;
                    while (it.hasNext()) {
                        int index2 = index++;
                        AotvCastTracker.PendingCast pendingCast2 = (AotvCastTracker.PendingCast) it.next();
                        Vec3 targetPosition3 = pendingCast2.getTargetPosition();
                        if (targetPosition3 == null) {
                            targetPosition3 = targetPosition2;
                        }
                        Vec3 vec2 = targetPosition3;
                        list.add(vec2);
                        if (vec2 != null && this.collectPosition(vec, vec2, pendingCast2)) {
                            idx = index2;
                            break;
                        }
                        targetPosition2 = vec2;
                    }
                    if (idx < 0) {
                        int index3 = counter++;
                        NebulaClient.INSTANCE.getLOGGER().info("AOTV teleport to " + this.formatText(vec) + " lies along no unanswered cast's view, paired with the oldest");
                        idx = 0;
                    }
                    int index4 = 0;
                    for (int i = idx; index4 < i; index4++) {
                        AotvCastTracker.PendingCast pendingCast3 = (AotvCastTracker.PendingCast) queue.removeFirst();
                        if (pendingCast3.getTargetPosition() == null) {
                            pendingCast3.setTargetPosition((Vec3) list.get(index4));
                            pendingCast3.updatePendingCast();
                        }
                        this.handlePendingCast(pendingCast3, null, AotvCastTracker.CastOutcome.SKIPPED, nowMs, false);
                    }
                    AotvCastTracker.PendingCast pendingCast4 = (AotvCastTracker.PendingCast) queue.removeFirst();
                    if (pendingCast4.getTargetPosition() == null) {
                        pendingCast4.setTargetPosition((Vec3) CollectionsKt.getOrNull(list, idx));
                        pendingCast4.updatePendingCast();
                    }
                    handleAotvCastTracker(this, pendingCast4, vec, AotvCastTracker.CastOutcome.LANDED, nowMs, false, 16, null);
                }
            }
        }
    }

    private boolean collectPosition(Vec3 vec, Vec3 vec2, AotvCastTracker.PendingCast pendingCast2) {
        Vec3 vec3 = vec2.add(0.0, 1.62, 0.0);
        Vec3 position = pendingCast2.getRotation().getPosition();
        int idx = 0;
        int index = pendingCast2.getCounter() * 10;
        for (; idx <= index; idx++) {
                Vec3 vec4 = vec3.add(position.scale((double) idx / 10.0));
                double value = Math.floor(vec4.y);
                if (Math.abs(vec.x - vec4.x) <= 1.05 && Math.abs(vec.z - vec4.z) <= 1.05 && vec.y >= value - 2.0 && vec.y <= value + 0.05) {
                    return true;
                }
        }
        return false;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        currentActive = false;
        this.updateAotvCast();
    }

    public final void resetAotvCast() {
        active = true;
        pendingCast = null;
        queue.clear();
        entries.clear();
        counter = 0;
    }

    @Subscribe
    public final void onPreAlt(PacketProcessEvent.Pre pre) {
        if (active) {
            Packet packet = pre.getPacket();
            if (packet instanceof ClientboundSystemChatPacket) {
                ClientboundSystemChatPacket clientboundSystemChatPacket = (packet instanceof ClientboundSystemChatPacket ? (ClientboundSystemChatPacket) packet : null);
                String text = clientboundSystemChatPacket.content().getString();
                if (System.currentTimeMillis() - lastTimestamp <= 1000L) {
                    Logger logger = NebulaClient.INSTANCE.getLOGGER();
                    long val = System.currentTimeMillis() - lastTimestamp;
                    String str = clientboundSystemChatPacket.overlay() ? "action bar" : "chat";
                    long val2 = val;
                    logger.info("AOTV message " + val2 + "ms after a cast (" + str + "): " + text);
                }
                if (clientboundSystemChatPacket.overlay() ? text.contains("There are blocks in the way!") : Objects.equals(StringsKt.trim(text).toString(), "There are blocks in the way!")) {
                    this.updateAotvCast();
                    pendingCast = (AotvCastTracker.PendingCast) queue.firstOrNull();
                }
            }
        }
    }

    private void updateAotvCast() {
        if (pendingCast != null) {
            AotvCastTracker.PendingCast pendingCast2 = pendingCast;
            pendingCast = null;
            if (queue.firstOrNull() == pendingCast2) {
                queue.removeFirst();
                handleAotvCastTracker(this, pendingCast2, null, AotvCastTracker.CastOutcome.REFUSED, System.currentTimeMillis(), false, 16, null);
            }
        }
    }

    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        if (active) {
            Packet packet = send.getPacket();
            Rotation rotation2;
            switch ((Object) (packet)) {
               case ServerboundUseItemPacket _ -> {
      if (((ServerboundUseItemPacket) packet).getHand() != InteractionHand.MAIN_HAND) {
                        return;
                    }
      if (currentActive) {
                        Logger logger = NebulaClient.INSTANCE.getLOGGER();
                        float yRot = ((ServerboundUseItemPacket) packet).getYRot();
                        float xRot = ((ServerboundUseItemPacket) packet).getXRot();
                        long val = lastTimestamp;
                        float amount = xRot;
                        float amount2 = yRot;
                        logger.info("AOTV use packet after a use on a block in the same tick, not recorded again, view yaw " + amount2 + " pitch " + amount + ", sent " + val);
                        return;
                    }
      rotation2 = new Rotation(((ServerboundUseItemPacket) packet).getYRot(), ((ServerboundUseItemPacket) packet).getXRot());
               }
               case ServerboundUseItemOnPacket _ -> {
      if (((ServerboundUseItemOnPacket) packet).getHand() != InteractionHand.MAIN_HAND) {
                        return;
                    }
      rotation2 = rotation;
      if (rotation == null) {
                        LocalPlayer player = MinecraftAccessor.getPlayer();
                        if (player != null) {
                            LocalPlayer player2 = player;
                            rotation2 = new Rotation(player2.getYRot(), player2.getXRot());
                        } else {
                            rotation2 = null;
                        }
                        if (rotation2 == null) {
                            return;
                        }
                    }
               }
               case null, default -> {
      return;
               }
            }
            Rotation rotation3 = rotation2;
            LocalPlayer player3 = MinecraftAccessor.getPlayer();
            if (player3 != null) {
                LocalPlayer player4 = player3;
                ItemStack mainHandItem = player4.getMainHandItem();
                String str = SkyBlockItemUtils.resolveText(mainHandItem);
                boolean flag = false;
                if ((Objects.equals(str, "ASPECT_OF_THE_VOID") || Objects.equals(str, "ASPECT_OF_THE_END")) && !player4.isShiftKeyDown()) {
                    if (send.getPacket() instanceof ServerboundUseItemOnPacket) {
                        currentActive = true;
                    }
                    long nowMs = System.currentTimeMillis();
                    this.findBestAotvCast(nowMs);
                    lastTimestamp = nowMs;
                    flag = !queue.isEmpty();
                    Vec3 vec = targetPosition;
                    if (targetPosition == null) {
                        vec = MobHeadTextureUtil.resolveVecForPlayer(player4);
                    }
                    Vec3 vec2 = vec;
                    String text = (flag ? "after an unanswered cast" : "sent position") + (send.getPacket() instanceof ServerboundUseItemOnPacket ? ", clicked a block" : "");
                    AotvCastTracker.PendingCast pendingCast2 = new AotvCastTracker.PendingCast(rotation3, SkyBlockItemUtils.findCount(mainHandItem), nowMs, flag ? null : vec2, text, vec2);
                    pendingCast2.updatePendingCast();
                    if (!flag && pendingCast2.isPendingCast()) {
                        handleAotvCastTracker(this, pendingCast2, null, AotvCastTracker.CastOutcome.STAYED, nowMs, false, 16, null);
                    } else {
                        queue.addLast(pendingCast2);
                    }
                }
            }
        }
    }

    private void handlePendingCast(AotvCastTracker.PendingCast pendingCast2, Vec3 vec, AotvCastTracker.CastOutcome castOutcome, long longVal, boolean flag) {
        Logger logger = null;
        AotvCastTracker.CastResolution castResolution = new AotvCastTracker.CastResolution(pendingCast2, vec, castOutcome, longVal);
        entries.add(castResolution);
        String str;
        if (Double.isInfinite(castResolution.getThreshold())) {
            str = "none";
        } else {
            String text = "%.3f";
            Object[] objs = new Object[] { castResolution.getThreshold() };
            str = String.format(text, objs);
        }
        String text2 = str;
        if (castOutcome != AotvCastTracker.CastOutcome.STAYED) {
            String text3;
            String text4;
            label109: {
                Vec3 currentTargetPosition = pendingCast2.getCurrentTargetPosition();
                str = currentTargetPosition != null ? this.formatText(currentTargetPosition) : null;
                text3 = castOutcome.getLabel();
                if (vec != null) {
                    String text5 = text3;
                    String text6 = str;
                    String text7 = " at " + INSTANCE.formatText(vec);
                    str = text6;
                    text3 = text5;
                    text4 = text7;
                    if (text7 != null) {
                        break label109;
                    }
                }
                text4 = "";
            }
            String text8 = text4;
            String text9 = text3;
            String text10 = str;
            NebulaChatLogger.processTextSecondary("AOTV: predicted " + text10 + ", " + text9 + text8 + " (error " + text2 + ")");
        }
        String text11;
        String text12;
        String text13;
        String text14;
        String text15;
        float amount;
        float amount2;
        int idx;
        String text16;
        String text17;
        label103: {
            logger = NebulaClient.INSTANCE.getLOGGER();
            Vec3 targetPosition2 = pendingCast2.getTargetPosition();
            text11 = targetPosition2 != null ? this.formatText(targetPosition2) : null;
            text12 = pendingCast2.getLabel();
            text15 = pendingCast2.isActive() ? ", uncertain start" : "";
            Vec3 activeTargetPosition = pendingCast2.getActiveTargetPosition();
            text13 = activeTargetPosition != null ? this.formatText(activeTargetPosition) : null;
            amount = pendingCast2.getRotation().getYaw();
            amount2 = pendingCast2.getRotation().getPitch();
            idx = pendingCast2.getCounter();
            Vec3 currentTargetPosition2 = pendingCast2.getCurrentTargetPosition();
            text14 = currentTargetPosition2 != null ? this.formatText(currentTargetPosition2) : null;
            text16 = castOutcome.getLabel();
            if (vec != null) {
                String text18 = text16;
                String text19 = text14;
                int index = idx;
                float amount3 = amount2;
                float amount4 = amount;
                String text20 = text13;
                String text21 = text15;
                String text22 = text12;
                String text23 = text11;
                Logger logger2 = logger;
                String text24 = " " + INSTANCE.formatText(vec);
                logger = logger2;
                text11 = text23;
                text12 = text22;
                text15 = text21;
                text13 = text20;
                amount = amount4;
                amount2 = amount3;
                idx = index;
                text14 = text19;
                text16 = text18;
                text17 = text24;
                if (text24 != null) {
                    break label103;
                }
            }
            text17 = "";
        }
        long val = longVal - pendingCast2.getLastTimestamp();
        long lastTimestamp2 = pendingCast2.getLastTimestamp();
        String text25 = text17;
        String text26 = text16;
        String text27 = text14;
        int index2 = idx;
        float amount5 = amount2;
        float amount6 = amount;
        String text28 = text13;
        String text29 = text15;
        String text30 = text12;
        String text31 = text11;
        logger.info("AOTV cast from " + text31 + " (" + text30 + text29 + ", held " + text28 + ") yaw " + amount6 + " pitch " + amount5 + " distance " + index2 + ": predicted " + text27 + ", " + text26 + text25 + ", sent " + lastTimestamp2 + ", answered " + longVal + " (+" + val + "ms)");
        Vec3 targetPosition3 = pendingCast2.getTargetPosition();
        if (targetPosition3 != null && vec != null && castResolution.getThreshold() >= 0.01) {
            this.handlePosition(targetPosition3, pendingCast2);
        }
        if (flag) {
            Vec3 vec2 = vec;
            if (vec == null) {
                vec2 = pendingCast2.getTargetPosition();
            }
            Vec3 vec3 = vec2;
            AotvCastTracker.PendingCast pendingCast3 = (AotvCastTracker.PendingCast) queue.firstOrNull();
            if (pendingCast3 != null && pendingCast3.getTargetPosition() == null) {
                Vec3 vec4 = vec3;
                if (vec3 == null) {
                    vec4 = pendingCast3.getActiveTargetPosition();
                }
                pendingCast3.setTargetPosition(vec4);
                pendingCast3.setActive(pendingCast2.isActive() || castOutcome == AotvCastTracker.CastOutcome.TIMED_OUT || vec3 == null);
                pendingCast3.updatePendingCast();
                if (pendingCast3.isPendingCast()) {
                    queue.removeFirst();
                    handleAotvCastTracker(this, pendingCast3, null, AotvCastTracker.CastOutcome.STAYED, longVal, false, 16, null);
                }
            }
        }
    }

    public final List getItems() {
        active = false;
        queue.clear();
        return this.getItemsNow();
    }

    public static final int resolveItems(List list) {
        Iterable iterable = list;
        int idx;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Object item : iterable) {
                AotvCastTracker.CastResolution castResolution = (AotvCastTracker.CastResolution) item;
                if (castResolution.getThreshold() < 0.01) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index;
        }
        return idx;
    }

    private void handlePosition(Vec3 vec, AotvCastTracker.PendingCast pendingCast2) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level != null) {
            ClientLevel level2 = level;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            Vec3 vec2 = vec.add(0.0, 1.62, 0.0);
            Vec3 vec3 = vec2.add(pendingCast2.getRotation().getPosition().scale((double) pendingCast2.getCounter()));
            for (Entity getEntity : level2.getEntities(null, new AABB(vec2, vec3).inflate(2.0))) {
                if (!Objects.equals(getEntity, player)) {
                    Logger logger = NebulaClient.INSTANCE.getLOGGER();
                    Identifier key = EntityType.getKey(getEntity.getType());
                    String text = getEntity.getName().getString();
                    String str = this.formatText(getEntity.position());
                    AABB boundingBox = getEntity.getBoundingBox();
                    String text2 = str;
                    String text3 = text;
                    Identifier identifier = key;
                    logger.info("AOTV   near the ray: " + identifier + " \"" + text3 + "\" at " + text2 + ", box " + boundingBox);
                }
            }
        }
    }

    @Subscribe
    public final void onSendAlt(PacketEvent.Send send) {
        Packet packet = send.getPacket();
        if (packet instanceof ServerboundMovePlayerPacket) {
            ServerboundMovePlayerPacket serverboundMovePlayerPacket = (packet instanceof ServerboundMovePlayerPacket ? (ServerboundMovePlayerPacket) packet : null);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                if (serverboundMovePlayerPacket.hasPosition()) {
                    targetPosition = new Vec3(serverboundMovePlayerPacket.getX(player2.getX()), serverboundMovePlayerPacket.getY(player2.getY()), serverboundMovePlayerPacket.getZ(player2.getZ()));
                }
                if (serverboundMovePlayerPacket.hasRotation()) {
                    rotation = new Rotation(serverboundMovePlayerPacket.getYRot(player2.getYRot()), serverboundMovePlayerPacket.getXRot(player2.getXRot()));
                }
            }
        }
    }

    private String formatText(Vec3 vec) {
        String str = "%.3f, %.3f, %.3f";
        Object[] objs = new Object[] { vec.x, vec.y, vec.z };
        return String.format(str, objs);
    }

    public static void handleAotvCastTracker(AotvCastTracker aotvCastTracker, AotvCastTracker.PendingCast pendingCast2, Vec3 vec, AotvCastTracker.CastOutcome castOutcome, long longVal, boolean flag, int idx, Object obj) {
        if ((idx & 16) != 0) {
            flag = true;
        }
        aotvCastTracker.handlePendingCast(pendingCast2, vec, castOutcome, longVal, flag);
    }

    private void findBestAotvCast(long longVal) {
        while (true) {
            AotvCastTracker.PendingCast pendingCast2 = (AotvCastTracker.PendingCast) queue.firstOrNull();
            if (pendingCast2 == null) {
                return;
            }
            AotvCastTracker.PendingCast pendingCast3 = pendingCast2;
            if (longVal - pendingCast3.getLastTimestamp() <= 2000L) {
                return;
            }
            handleAotvCastTracker(this, (AotvCastTracker.PendingCast) queue.removeFirst(), null, AotvCastTracker.CastOutcome.TIMED_OUT, longVal, false, 16, null);
        }
    }

    public final List getItemsNow() {
        List listBuilder = CollectionsKt.createListBuilder();
        List list2 = listBuilder;
        if (entries.isEmpty()) {
            listBuilder.add("No casts recorded");
        } else {
            Iterable iterable = entries;
            Collection list3 = new ArrayList();
            int idx = 0;
            for (Object item : iterable) {
                AotvCastTracker.CastResolution castResolution = (AotvCastTracker.CastResolution) item;
                if (castResolution.getTargetPosition() != null) {
                    list3.add(item);
                }
            }
            List list4 = (List) list3;
            Iterable iterable2 = list4;
            Collection list5 = new ArrayList();
            for (Object item2 : iterable2) {
                AotvCastTracker.CastResolution castResolution2 = (AotvCastTracker.CastResolution) item2;
                if (!castResolution2.getPendingCast().isActive()) {
                    list5.add(item2);
                }
            }
            List list6 = (List) list5;
            Function1 callback = list -> AotvCastTracker.resolveItems((java.util.List) list);
            int count = entries.size();
            int count2 = list4.size();
            Iterable iterable3 = entries;
            int index = count2;
            int index2 = count;
            int index3;
            if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                index3 = 0;
            } else {
                idx = 0;
                for (Object item3 : iterable3) {
                    AotvCastTracker.CastResolution castResolution3 = (AotvCastTracker.CastResolution) item3;
                    if (castResolution3.getCastOutcome() == AotvCastTracker.CastOutcome.STAYED) {
                        if (++idx < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index3 = idx;
            }
            int index4 = index3;
            Iterable iterable4 = entries;
            if (iterable4 instanceof Collection && ((Collection) iterable4).isEmpty()) {
                index3 = 0;
            } else {
                idx = 0;
                for (Object item4 : iterable4) {
                    AotvCastTracker.CastResolution castResolution4 = (AotvCastTracker.CastResolution) item4;
                    if (castResolution4.getCastOutcome() == AotvCastTracker.CastOutcome.SKIPPED) {
                        if (++idx < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index3 = idx;
            }
            int index5 = index3;
            Iterable iterable5 = entries;
            if (iterable5 instanceof Collection && ((Collection) iterable5).isEmpty()) {
                index3 = 0;
            } else {
                idx = 0;
                for (Object item5 : iterable5) {
                    AotvCastTracker.CastResolution castResolution5 = (AotvCastTracker.CastResolution) item5;
                    if (castResolution5.getCastOutcome() == AotvCastTracker.CastOutcome.REFUSED) {
                        if (++idx < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index3 = idx;
            }
            int index6 = index3;
            Iterable iterable6 = entries;
            if (iterable6 instanceof Collection && ((Collection) iterable6).isEmpty()) {
                index3 = 0;
            } else {
                idx = 0;
                for (Object item6 : iterable6) {
                    AotvCastTracker.CastResolution castResolution6 = (AotvCastTracker.CastResolution) item6;
                    if (castResolution6.getCastOutcome() == AotvCastTracker.CastOutcome.TIMED_OUT) {
                        if (++idx < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index3 = idx;
            }
            int index7 = index3;
            listBuilder.add(index2 + " casts: " + index + " teleported, " + index4 + " stayed put as predicted, " + index5 + " skipped, " + index6 + " refused, " + index7 + " timed out");
            Object obj = callback.invoke(list4);
            count2 = list4.size();
            Object item9 = callback.invoke(list6);
            int count3 = list6.size();
            Iterable iterable7 = list4;
            index5 = count3;
            Object item10 = item9;
            index = count2;
            Object item11 = obj;
            if (iterable7 instanceof Collection && ((Collection) iterable7).isEmpty()) {
                index3 = 0;
            } else {
                idx = 0;
                for (Object item7 : iterable7) {
                    AotvCastTracker.CastResolution castResolution7 = (AotvCastTracker.CastResolution) item7;
                    if (castResolution7.getThreshold() <= 1.5) {
                        if (++idx < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index3 = idx;
            }
            index6 = index3;
            listBuilder.add("Exact: " + item11 + "/" + index + " teleports, " + item10 + "/" + index5 + " from known starts, " + index6 + " within 1.5");
            if (counter > 0) {
                listBuilder.add(counter + " teleports lay along no cast's view and were paired in order");
            }
            Iterable iterable8 = list4;
            Iterable iterable9 = CollectionsKt.take(CollectionsKt.sortedWith(iterable8, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         AotvCastTracker.CastResolution cmpCastResolution = (AotvCastTracker.CastResolution)_cmpB1;
         Comparable cmpThreshold = cmpCastResolution.getThreshold();
         cmpCastResolution = (AotvCastTracker.CastResolution)_cmpA1;
         Comparable cmpComparable = cmpThreshold;
         return ComparisonsKt.compareValues(cmpComparable, cmpCastResolution.getThreshold());
      })), 3);
            Collection list7 = new ArrayList();
            for (Object item8 : iterable9) {
                AotvCastTracker.CastResolution castResolution8 = (AotvCastTracker.CastResolution) item8;
                if (castResolution8.getThreshold() >= 0.01) {
                    list7.add(item8);
                }
            }
            for (AotvCastTracker.CastResolution castResolution9 : ((Iterable<AotvCastTracker.CastResolution>)((List) list7))) {
                AotvCastTracker.PendingCast pendingCast2 = castResolution9.getPendingCast();
                Vec3 targetPosition2 = pendingCast2.getTargetPosition();
                String str = targetPosition2 != null ? INSTANCE.formatText(targetPosition2) : null;
                float yaw = pendingCast2.getRotation().getYaw();
                float pitch = pendingCast2.getRotation().getPitch();
                count3 = pendingCast2.getCounter();
                Vec3 currentTargetPosition = pendingCast2.getCurrentTargetPosition();
                String text = currentTargetPosition != null ? INSTANCE.formatText(currentTargetPosition) : null;
                Vec3 targetPosition3 = castResolution9.getTargetPosition();
                String text2 = targetPosition3 != null ? INSTANCE.formatText(targetPosition3) : null;
                String text3 = text;
                int index8 = count3;
                float amount = pitch;
                float amount2 = yaw;
                String text4 = str;
                list2.add("From " + text4 + " yaw " + amount2 + " pitch " + amount + " distance " + index8 + ": predicted " + text3 + ", landed " + text2);
            }
        }
        return CollectionsKt.build(listBuilder);
    }

    public static final class PendingCast {

        public final Rotation rotation;

        public final int counter;

        public final long lastTimestamp;

        public Vec3 targetPosition;

        public final String label;

        public final Vec3 activeTargetPosition;

        public Vec3 currentTargetPosition;

        public boolean active;

        public final String getLabel() {
            return this.label;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final void updatePendingCast() {
            if (this.targetPosition != null) {
                Vec3 targetPosition2 = this.targetPosition;
                this.currentTargetPosition = NativePathfinderBridge.INSTANCE.raycastTeleportPoint(targetPosition2, 1.62, this.rotation, this.counter);
            }
        }

        public final void setTargetPosition(Vec3 targetPosition2) {
            this.targetPosition = targetPosition2;
        }

        public final Vec3 getTargetPosition() {
            return this.targetPosition;
        }

        public final boolean isPendingCast() {
            if (this.targetPosition == null) {
                return false;
            } else {
                Vec3 targetPosition2 = this.targetPosition;
                if (this.currentTargetPosition == null) {
                    return false;
                } else {
                    Vec3 currentTargetPosition2 = this.currentTargetPosition;
                    return Math.floor(currentTargetPosition2.x) == Math.floor(targetPosition2.x) && Math.floor(currentTargetPosition2.y) == Math.floor(targetPosition2.y) && Math.floor(currentTargetPosition2.z) == Math.floor(targetPosition2.z);
                }
            }
        }

        public final Vec3 getCurrentTargetPosition() {
            return this.currentTargetPosition;
        }

        public final Rotation getRotation() {
            return this.rotation;
        }

        public PendingCast(Rotation rotation2, int counter2, long lastTimestamp2, Vec3 targetPosition2, String label2, Vec3 activeTargetPosition2) {
            this.rotation = rotation2;
            this.counter = counter2;
            this.lastTimestamp = lastTimestamp2;
            this.targetPosition = targetPosition2;
            this.label = label2;
            this.activeTargetPosition = activeTargetPosition2;
        }

        public final void setActive(boolean active2) {
            this.active = active2;
        }

        public final Vec3 getActiveTargetPosition() {
            return this.activeTargetPosition;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public final boolean isActive() {
            return this.active;
        }
    }

    public static final class CastResolution {

        public final AotvCastTracker.PendingCast pendingCast;

        public final Vec3 targetPosition;

        public final AotvCastTracker.CastOutcome castOutcome;

        public final long lastTimestamp;

        public final double threshold;

        public CastResolution(AotvCastTracker.PendingCast pendingCast2, Vec3 targetPosition2, AotvCastTracker.CastOutcome castOutcome2, long lastTimestamp2) {
            this.pendingCast = pendingCast2;
            this.targetPosition = targetPosition2;
            this.castOutcome = castOutcome2;
            this.lastTimestamp = lastTimestamp2;
            double value;
            if (this.targetPosition != null) {
                Vec3 currentTargetPosition = this.pendingCast.getCurrentTargetPosition();
                value = currentTargetPosition != null ? currentTargetPosition.distanceTo(this.targetPosition) : Double.POSITIVE_INFINITY;
            } else {
                value = this.pendingCast.getCurrentTargetPosition() != null && this.castOutcome != AotvCastTracker.CastOutcome.STAYED ? Double.POSITIVE_INFINITY : 0.0;
            }
            this.threshold = value;
        }

        public final AotvCastTracker.PendingCast getPendingCast() {
            return this.pendingCast;
        }

        public final Vec3 getTargetPosition() {
            return this.targetPosition;
        }

        public final AotvCastTracker.CastOutcome getCastOutcome() {
            return this.castOutcome;
        }

        public final double getThreshold() {
            return this.threshold;
        }
    }

    public static enum CastOutcome {

        LANDED("landed"), STAYED("stayed in its block, no teleport (as predicted)"), SKIPPED("no teleport, a later cast's teleport came first"), REFUSED("no teleport, blocks in the way"), TIMED_OUT("no teleport within 2s");

        public final String label;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


        private CastOutcome(String label2) {
            this.label = label2;
        }

        public final String getLabel() {
            return this.label;
        }
    }

}
