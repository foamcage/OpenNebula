package zip.nebula.client.feature.fishing.tasks;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
public final class BayouEntityMonitor {
   public static final BayouEntityMonitor INSTANCE = new BayouEntityMonitor();
   public static final AABB REGION_BOUNDS = new AABB(-694.0, 120.0, 81.0, -691.0, 122.0, 82.0);
   public static final List ITEMS;

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (FishingMacroFeature.INSTANCE.getGalateaEntityHider() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA && MinecraftAccessor.getLevel() != null) {
         AABB bounds = REGION_BOUNDS;
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Sequence sequence2 = SequencesKt.filter(sequence, BayouEntityMonitor.EntityFilter.INSTANCE);

         for (Object item : KotlinResultUtils.iterable(sequence2)) {
            Entity entity = (Entity)item;
            if (INSTANCE.canEntityType(entity.getType(), entity.getX(), entity.getY(), entity.getZ())) {
               entity.discard();
            }
         }
      }
   }

   @Subscribe
   public final void onReceive(PacketEvent.Receive receive) {
      if (FishingMacroFeature.INSTANCE.getGalateaEntityHider() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA) {
         Packet packet = receive.getPacket();
         if (packet instanceof ClientboundAddEntityPacket) {
            ClientboundAddEntityPacket clientboundAddEntityPacket = (packet instanceof ClientboundAddEntityPacket ? (ClientboundAddEntityPacket)packet : null);
            if (this.canEntityType(clientboundAddEntityPacket.getType(), clientboundAddEntityPacket.getX(), clientboundAddEntityPacket.getY(), clientboundAddEntityPacket.getZ())) {
               receive.cancel();
            }
         }
      }
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(EntityTypes.ARMOR_STAND, new Vec3(-693.5, 120.64, 81.5)),
         TuplesKt.to(EntityTypes.ARMOR_STAND, new Vec3(-691.5, 121.0, 81.5)),
         TuplesKt.to(EntityTypes.ARMOR_STAND, new Vec3(-691.5, 120.75, 81.5)),
         TuplesKt.to(EntityTypes.ARMOR_STAND, new Vec3(-693.5, 121.26, 81.5)),
         TuplesKt.to(EntityTypes.ARMOR_STAND, new Vec3(-693.5, 120.89, 81.5)),
         TuplesKt.to(EntityTypes.PLAYER, new Vec3(-691.5, 121.0, 81.5))
      };
      ITEMS = CollectionsKt.listOf(pairs);
   }

   private boolean canEntityType(EntityType entityType, double doubleVal, double doubleVal2, double doubleVal3) {
      Iterable iterable = ITEMS;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            Pair pair = (Pair)obj;
            EntityType entityType2 = (EntityType)pair.component1();
            Vec3 vec = (Vec3)pair.component2();
            if (Objects.equals(entityType, entityType2) && Math.abs(doubleVal - vec.x) <= 0.01 && Math.abs(doubleVal2 - vec.y) <= 0.01 && Math.abs(doubleVal3 - vec.z) <= 0.01) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public static final class EntityFilter implements Function1 {
      public static final BayouEntityMonitor.EntityFilter INSTANCE = new BayouEntityMonitor.EntityFilter();

      public final Boolean canEntityFilter(Object obj) {
         return obj instanceof Entity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canEntityFilter(obj);
      }
   }
}
