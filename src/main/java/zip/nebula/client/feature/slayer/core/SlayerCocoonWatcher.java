package zip.nebula.client.feature.slayer.core;

import java.util.Iterator;
import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.slayer.AbstractSlayerMacro;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
public final class SlayerCocoonWatcher {
   public static final SlayerCocoonWatcher INSTANCE = new SlayerCocoonWatcher();
   public static boolean active;
   public static int count;
   public static Vec3 position;
   public static Vec3 secondaryPosition;

   public final boolean isActive() {
      return active;
   }

   public static final boolean shouldCount(Vec3 vec, ArmorStand armorStand) {
      int idx = count - 1 - 5;
      int index = count;
      int tickCount = armorStand.tickCount;
      return ((idx <= tickCount) && (tickCount <= index))
         && Objects.equals(
            MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null),
            "eyJ0aW1lc3RhbXAiOjE1ODMxMjMyODkwNTMsInByb2ZpbGVJZCI6IjkxZjA0ZmU5MGYzNjQzYjU4ZjIwZTMzNzVmODZkMzllIiwicHJvZmlsZU5hbWUiOiJTdG9ybVN0b3JteSIsInNpZ25hdHVyZVJlcXVpcmVkIjp0cnVlLCJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNlYjBlZDhmYzIyNzJiM2QzZDgyMDY3NmQ1MmEzOGU3YjJlOGRhOGM2ODdhMjMzZTBkYWJhYTE2YzBlOTZkZiJ9fX0="
         )
         && armorStand.position().distanceTo(vec) <= 12.0;
   }

   public final void updateActive() {
      active = false;
      secondaryPosition = null;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (!str.contains(":")) {
         if (str.contains("YOU COCOONED YOUR SLAYER BOSS")
            && MacroLifecycleManager.INSTANCE.getActiveMacro() instanceof AbstractSlayerMacro) {
            NebulaChatLogger.logText("Boss cocooned, waiting for the hatch");
            active = true;
            count = 0;
            LivingEntity livingEntity = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
            position = livingEntity != null ? livingEntity.position() : null;
            secondaryPosition = null;
            new PlayerInteractionEvent.AlternateVariant().postEvent();
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (active) {
         int idx = count++;
         if (SlayerQuestTracker.INSTANCE.getUiState() == SlayerQuestStage.BossSlain && secondaryPosition == null) {
            Object vec = position;
            if (position == null) {
               vec = MinecraftAccessor.getPlayer().position();
            }

            Vec3 vec2 = ((Vec3) vec);
            Sequence sequence = MobHeadTextureUtil.getSequence();
            sequence = SequencesKt.filter(SequencesKt.filter(sequence, SlayerCocoonWatcher.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> SlayerCocoonWatcher.shouldCount(vec2, (ArmorStand) armorStand)));
            Iterator it = sequence.iterator();
            if (!it.hasNext()) {
               vec = null;
            } else {
               Object obj = it.next();
               if (!it.hasNext()) {
                  vec = obj;
               } else {
                  ArmorStand armorStand2 = (ArmorStand)obj;
                  double distance = armorStand2.position().distanceTo(vec2);

                  do {
                     Object item = it.next();
                     ArmorStand armorStand3 = (ArmorStand)item;
                     double distance2 = armorStand3.position().distanceTo(vec2);
                     if (Double.compare(distance, distance2) > 0) {
                        obj = item;
                        distance = distance2;
                     }
                  } while (it.hasNext());

                  vec = obj;
               }
            }

            Object armorStand4 = (vec);
            if ((ArmorStand)(vec) != null) {
               ArmorStand armorStand5 = ((ArmorStand) armorStand4);
               secondaryPosition = armorStand5.position();
               SlayerBossEntityTracker.INSTANCE.setPosition(armorStand5.position());
               double value = NebulaRuntime.computeDistance(armorStand5.position().distanceTo(vec2), 1);
               Vec3 vec3 = armorStand5.position();
               NebulaChatLogger.logText("Cocoon at " + vec3 + ", " + value + " from " + vec2);
            }
         }
      }
   }

   @Subscribe
   public final void onExtendedVariant(PlayerInteractionEvent.ExtendedVariant extendedVariant) {
      if (active) {
         String str;
         label17: {
            Vec3 vec = secondaryPosition;
            if (vec != null) {
               str = "at " + vec;
               if ("at " + vec != null) {
                  break label17;
               }
            }

            str = "now";
         }

         NebulaChatLogger.logText("Quest started by the cocoon hatch, expecting our boss label " + str);
         this.updateActive();
      }
   }

   public static final class ActionCallback implements Function1 {
      public static final SlayerCocoonWatcher.ActionCallback INSTANCE = new SlayerCocoonWatcher.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }
}
