package zip.nebula.client.feature.combat;

import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.IntRange;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.math.TrajectoryPolynomialFitter;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class DianaEchoPredictor {
   public static final DianaEchoPredictor INSTANCE = new DianaEchoPredictor();
   public static final DianaEchoPredictor.BurrowChainEstimator burrowChainEstimator = new DianaEchoPredictor.BurrowChainEstimator(3);
   public static Instant lastTriggeredAt = System.INSTANCE.now();
   public static Instant activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   public static final List ITEMS = new ArrayList();

   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      Packet packet = receive.getPacket();
      if (packet instanceof ClientboundLevelParticlesPacket) {
         ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket)packet : null);
         if (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.DRIPPING_LAVA.getType()) && clientboundLevelParticlesPacket.getMaxSpeed() == -0.5F && clientboundLevelParticlesPacket.getCount() == 2) {
            Instant instant = System.INSTANCE.now();
            Vec3 vec = new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ());
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> DianaEchoPredictor.handlePosition(vec, instant)));
         }
      }
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!ITEMS.isEmpty()
         && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), activeLastTriggeredAt), DurationKt.toDuration(1000, DurationUnit.MILLISECONDS))
            > 0) {
         ITEMS.clear();
         burrowChainEstimator.updateChainEstimator();
      }
   }

   @Subscribe
   private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Inventory inventory = player.getInventory();
         if (inventory != null) {
            ItemStack selectedItem = inventory.getSelectedItem();
            if (selectedItem != null) {
               ItemStack stack = selectedItem;
               if (!DianaMacroFeature.INSTANCE.getACTIVE_ITEMS().contains(SkyBlockItemUtils.resolveText(stack))) {
                  return;
               }

               if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), activeLastTriggeredAt), DurationKt.toDuration(200, DurationUnit.MILLISECONDS))
                     >= 0
                  && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), DianaMacroFeature.INSTANCE.getDianaMacroNow())
                     >= 0) {
                  this.resetEchoPredictor();
                  return;
               }

               return;
            }
         }
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      ITEMS.clear();
      burrowChainEstimator.updateChainEstimator();
   }

   public final void resetEchoPredictor() {
      ITEMS.clear();
      burrowChainEstimator.updateChainEstimator();
      lastTriggeredAt = System.INSTANCE.now();
   }

   private BlockPos resolveBlockPos(BlockPos pos) {
      Integer[] intVals = new Integer[]{0, 1, null, null, null};
      intVals[2] = -1;
      intVals[3] = 2;
      intVals[4] = -2;
      Iterator it = CollectionsKt.listOf(intVals).iterator();

      while (it.hasNext()) {
         int idx = ((Number)it.next()).intValue();
         Integer[] intVals2 = new Integer[]{0, 1, -1, 2, -2};
         Iterator it2 = CollectionsKt.listOf(intVals2).iterator();

         while (it2.hasNext()) {
            int index = ((Number)it2.next()).intValue();
            Iterable intRange = new IntRange(65, 140);
            Iterator it3 = CollectionsKt.sortedWith(intRange, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         int cmpIdx = ((Number)_cmpA1).intValue();
         Comparable cmpComparable = Math.abs(cmpIdx - (pos).getY());
         cmpIdx = ((Number)_cmpB1).intValue();
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, Math.abs(cmpIdx - (pos).getY()));
      })).iterator();

            while (it3.hasNext()) {
               int index2 = ((Number)it3.next()).intValue();
               BlockPos pos2 = new BlockPos(pos.getX() + idx, index2, pos.getZ() + index);
               if (Objects.equals(WorldUtils.getBlockStateOrCached(pos2).getBlock(), Blocks.GRASS_BLOCK)
                  && Objects.equals(WorldUtils.getBlockStateOrCached(pos2.above()).getBlock(), Blocks.AIR)
                  && Objects.equals(WorldUtils.getBlockStateOrCached(pos2.above(2)).getBlock(), Blocks.AIR)) {
                  return pos2;
               }
            }
         }
      }

      return null;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfd57a0}
    * JNI Export: {@code Java_zip_nebula_client_lllIlIIlIIlIlllIIllIlIllIlIlIIlIIlIlIIlIIllIlIIlllIlIIIlIIIlIIll__00024obliqa}
    * Original Class: {@code zip/nebula/client/lllIlIIlIIlIlllIIllIlIllIlIlIIlIIlIlIIlIIllIlIIlllIlIIIlIIIlIIll}
    */
   private static native void $obliqa();

   public static final void handlePosition(Vec3 vec, Instant instant) {
      INSTANCE.executeEchoPredictorNative(vec, instant);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd57a0} ({@code Java_zip_nebula_client_lllIlIIlIIlIlllIIllIlIllIlIlIIlIIlIlIIlIIllIlIIlllIlIIIlIIIlIIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIlIIlIIlIlllIIllIlIllIlIlIIlIIlIlIIlIIllIlIIlllIlIIIlIIIlIIll}
    * @jniSymbol {@code IlllllllIlllIIIIllllIlIlllIIIllIIIlIlIllIIllllIIlIlIIIIlIIIlIlIl}
    */
   private final native void executeEchoPredictorNative(Vec3 vec, Instant instant);

   public final Instant getActiveLastTriggeredAt() {
      return activeLastTriggeredAt;
   }

   public final List getITEMS() {
      return ITEMS;
   }


   public final static class BurrowChainEstimator {
      public final TrajectoryPolynomialFitter particleFilter;
      public static final int COUNTER = TrajectoryPolynomialFitter.COUNT;
      public static String label;

      public static void setLabel(String str) {
         label = str;
      }

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xf9ab70} ({@code Java_zip_nebula_client_IlIIlIIllllllIIllIlIlIlIlllIlIIllllllIIlIlIlIIlIIIlIIllIllllllII__00024obliqa})
       * Original Class: {@code zip/nebula/client/IlIIlIIllllllIIllIlIlIlIlllIlIIllllllIIlIlIlIIlIIIlIIllIllllllII}
       * @jniSymbol {@code lIllIlIIlIIIIIIlIllIllllIIIIlIIllIllIIllIlIlIIlIlIIlIllIlIIllIIl}
       */
      public final native Vec3 computePositionNative();

      public final Vec3 getPosition() {
         return this.particleFilter.getPosition();
      }

      public final void setPosition(Vec3 vec) {
         this.particleFilter.applyPosition(vec);
      }

      public final void updateChainEstimator() {
         this.particleFilter.resetState();
      }

      public static String getLabel() {
         return label;
      }

      public BurrowChainEstimator(int idx) {
         this.particleFilter = new TrajectoryPolynomialFitter(idx);
      }

      static {
         ObliqaBootstrapGuard.ensureBootstrapped();
         $obliqa();
         setLabel(null);
      }

      /**
       * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * RVA: {@code 0xf9ab70}
       * JNI Export: {@code Java_zip_nebula_client_IlIIlIIllllllIIllIlIlIlIlllIlIIllllllIIlIlIlIIlIIIlIIllIllllllII__00024obliqa}
       * Original Class: {@code zip/nebula/client/IlIIlIIllllllIIllIlIlIlIlllIlIIllllllIIlIlIlIIlIIIlIIllIllllllII}
       */
      private static native void $obliqa();
   }
}
