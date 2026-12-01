package zip.nebula.client.feature.failsafes.detector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.item.Items;
public final class PickobulusDetector {

    public static final PickobulusDetector INSTANCE = new PickobulusDetector();

    public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(0, DurationUnit.SECONDS));

    public static final Set entries;

    public final boolean isTimeoutDuration() {
        boolean flag = false;
        if (!CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
            return true;
        } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return false;
            } else {
                LocalPlayer player2 = player;
                Vec3 vec = player2.position();
                double value = 10.0;
                AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
                Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, PickobulusDetector.SecondaryActionCallback.INSTANCE), new PickobulusDetector.ActionCallback(vec, value));
                Iterator it = sequence2.iterator();
                flag = false;
                while (it.hasNext()) {
                        Object obj = it.next();
                        ArmorStand armorStand = (ArmorStand) obj;
                        if (!INSTANCE.canHandleEntity(armorStand)) {
                            continue;
                        }
                        flag = true;
                        break;
                    }
                return flag;
            }
        }
    }

    private boolean canHandleEntity(Entity entity) {
        if (!(entity instanceof ArmorStand)) {
            return false;
        } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return false;
            } else {
                LocalPlayer player2 = player;
                if (entity.distanceTo(player2) > 20.0F) {
                    return false;
                } else {
                    ItemStack mainHandItem = ((ArmorStand) entity).getMainHandItem();
                    return !(mainHandItem.isEmpty()) && ((mainHandItem.is(ItemTags.PICKAXES) || Objects.equals(mainHandItem.getItem(), Items.PRISMARINE_SHARD)) && MobHeadTextureUtil.resolveDistanceForEntityPrimary((LivingEntity) entity) == 20.0 && ((ArmorStand) entity).isInvisible());
                }
            }
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (str.startsWith("You used your Pickobulus Pickaxe Ability!")) {
            TIMEOUT_DURATION.setBaseDuration(DurationKt.toDuration(4, DurationUnit.SECONDS));
            TIMEOUT_DURATION.reset();
        } else if (str.startsWith("Your Pickobulus destroyed")) {
            EnvironmentChangeFailsafeFeature.INSTANCE.resetDetector();
            TIMEOUT_DURATION.setBaseDuration(DurationKt.toDuration(1, DurationUnit.SECONDS));
            TIMEOUT_DURATION.reset();
        }
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        if (pre.getPacket() instanceof ClientboundRemoveEntitiesPacket) {
            if (entries.contains(SkyBlockProfileTracker.INSTANCE.getEntry())) {
                Iterable entityIds = ((ClientboundRemoveEntitiesPacket) pre.getPacket()).getEntityIds();
                Collection list = new ArrayList();
                for (Object item : entityIds) {
                    Integer intVal = (Integer) item;
                    ClientLevel level = MinecraftAccessor.getLevel();
                    Entity entity = level != null ? level.getEntity(intVal) : null;
                    if (entity != null) {
                        Entity entity2 = entity;
                        list.add(entity2);
                    }
                }
                for (Entity entity3 : ((Iterable<Entity>)((List) list))) {
                    if (this.canHandleEntity(entity3)) {
                        NebulaChatLogger.processTextAlternate("&7Detected Pickobulus thrown nearby.");
                        EnvironmentChangeFailsafeFeature.INSTANCE.resetDetector();
                        TIMEOUT_DURATION.setBaseDuration(DurationKt.toDuration(1, DurationUnit.SECONDS));
                        TIMEOUT_DURATION.reset();
                    }
                }
            }
        }
    }

    static {
        SkyBlockProfileTracker.Stage[] stages = new SkyBlockProfileTracker.Stage[] { SkyBlockProfileTracker.Stage.DWARVEN_MINES, SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS };
        entries = SetsKt.setOf(stages);
    }

    public static final class ActionCallback implements Function1 {

        public final Vec3 position;

        public final double amount;

        public ActionCallback(Vec3 position2, double amount2) {
            this.position = position2;
            this.amount = amount2;
        }

        public final Boolean computeDistance(Entity entity) {
            return entity.position().distanceTo(this.position) < this.amount;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeDistance((Entity) obj);
        }
    }

    public static final class SecondaryActionCallback implements Function1 {

        public static final PickobulusDetector.SecondaryActionCallback INSTANCE = new PickobulusDetector.SecondaryActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }
}
