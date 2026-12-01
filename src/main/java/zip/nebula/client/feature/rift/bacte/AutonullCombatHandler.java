package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.weapons.CombatTargetClassifier;
import zip.nebula.client.model.HypixelEntityData;
import zip.nebula.client.util.pathfinding.walk.WalkTaskRunner;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
import zip.nebula.client.feature.rift.snake.LivingCaveZoneCache;
import zip.nebula.client.feature.rift.snake.LivingMetalZone;
public final class AutonullCombatHandler {
   public static final AutonullCombatHandler INSTANCE = new AutonullCombatHandler();
   public static final HypixelEntityData hypixelEntityData = HypixelEntityData.copyWithDefaults(
      (HypixelEntityData)MapsKt.getValue(HypixelEntityData.COMPANION.getPresetsById(), "autonull"),
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      false,
      false,
      null,
      null,
      false,
      null,
      null,
      null,
      false,
      null,
      false,
      false,
      null,
      2097149,
      null
   );
   public static final String LABEL = LivingMetalSnakeMacroFeature.INSTANCE.getMacroName();
   public static final Map ENTRIES_BY_KEY = new LinkedHashMap();
   public static final Map ACTIVE_ENTRIES_BY_KEY = new LinkedHashMap();
   public static final Map CURRENT_ENTRIES_BY_KEY = new LinkedHashMap();
   public static Player player;
   public static AutonullCombatHandler.EngagementMode fighting = AutonullCombatHandler.EngagementMode.Fight;
   public static int counter;
   public static int activeCounter;
   public static RotationHandle rotationHandle;
   public static final WalkTaskRunner walkGoalTracker = new WalkTaskRunner(LABEL);
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
   public static final long SESSION_DURATION = DurationKt.toDuration(2, DurationUnit.MINUTES);

   public final boolean hasAutonullCombat() {
      return player != null;
   }

   public final AutonullCombatHandler.NearbyPlayerThreat resolveNearbyPlayerThreat(List list) {
      if (list.isEmpty()) {
         return null;
      } else {
         Iterable iterable = list;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            list2.add(WorldUtils.centerOf(pos));
         }

         List list3 = (List)list2;
         Iterable iterable2 = this.collectItemsNow();
         Collection set = new HashSet();

         for (Object item2 : iterable2) {
            Player player2 = (Player)item2;
            set.add(player2.getId());
         }

         HashSet set2 = (HashSet)set;
         Sequence sequence = SequencesKt.filter(
            SequencesKt.map(CollectionsKt.asSequence(this.collectItems()), ((kotlin.jvm.functions.Function1) player -> AutonullCombatHandler.resolveNearbyPlayerThreat(list3, (Player) player))), ((kotlin.jvm.functions.Function1) nearbyPlayerThreat -> AutonullCombatHandler.matchesVisitedSet(set2, (AutonullCombatHandler.NearbyPlayerThreat) nearbyPlayerThreat))
         );
         Iterator it = sequence.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item3 = it.next();
            if (!it.hasNext()) {
               obj = item3;
            } else {
               AutonullCombatHandler.NearbyPlayerThreat nearbyPlayerThreat2 = (AutonullCombatHandler.NearbyPlayerThreat)item3;
               double threshold = nearbyPlayerThreat2.getThreshold();

               do {
                  Object item4 = it.next();
                  AutonullCombatHandler.NearbyPlayerThreat nearbyPlayerThreat3 = (AutonullCombatHandler.NearbyPlayerThreat)item4;
                  double threshold2 = nearbyPlayerThreat3.getThreshold();
                  if (Double.compare(threshold, threshold2) > 0) {
                     item3 = item4;
                     threshold = threshold2;
                  }
               } while (it.hasNext());

               obj = item3;
            }
         }

         return (AutonullCombatHandler.NearbyPlayerThreat)obj;
      }
   }

   public final void setPacket(Packet packet) {
      LocalPlayer player2 = MinecraftAccessor.getPlayer();
      if (player2 != null) {
         LocalPlayer player3 = player2;
         switch ((Object) (packet)) {
            case ClientboundAnimatePacket _ -> {
      if (((ClientboundAnimatePacket)packet).getAction() == 0) {
                  ENTRIES_BY_KEY.put(
                     ((ClientboundAnimatePacket)packet).getId(),
                     KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow())
                  );
               }
            }
            case ClientboundHurtAnimationPacket _ -> {
      if (((ClientboundHurtAnimationPacket)packet).id() == player3.getId()) {
                  this.handleCount(null);
               }
            }
            case ClientboundDamageEventPacket _ -> {
      if (((ClientboundDamageEventPacket)packet).entityId() == player3.getId()) {
                  Integer intVal = ((ClientboundDamageEventPacket)packet).sourceCauseId();
                  int idx = intVal.intValue();
                  boolean flag = idx >= 0;
                  this.handleCount(flag ? intVal : null);
               }
            }
            case null, default -> {}
         }
      }
   }

   private void handleCount(Integer intVal) {
      Object player2 = MinecraftAccessor.getPlayer();
      if (player2 != null) {
         LocalPlayer player3 = ((LocalPlayer) player2);
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level != null) {
            ClientLevel level2 = level;
            final kotlin.jvm.functions.Function1 captured1 = entry -> AutonullCombatHandler.canEntry((java.util.Map.Entry) entry);
            ENTRIES_BY_KEY.entrySet().removeIf(((java.util.function.Predicate) arg -> AutonullCombatHandler.dispatchHandlerCallback(captured1, arg)));
            Entity entity;
            if (intVal != null) {
               int idx = intVal.intValue();
               entity = level2.getEntity(idx);
            } else {
               entity = null;
            }

            label127: {
               Entity entity2 = entity;
               Player player4 = entity2 instanceof Player ? (Player)entity2 : null;
               if (entity2 instanceof Player) {
                  Object player5 = player4;
                  player2 = this.canPlayer(((Player) player5)) ? ((player5)) : null;
                  if (player2 != null) {
                     break label127;
                  }
               }

               Iterable keys = ENTRIES_BY_KEY.keySet();
               Collection list = new ArrayList();

               for (Object item : keys) {
                  int index = ((Number)item).intValue();
                  Entity entity3 = level2.getEntity(index);
                  Player player6 = entity3 instanceof Player ? (Player)entity3 : null;
                  if (entity3 instanceof Player) {
                     Player player7 = player6;
                     list.add(player7);
                  }
               }

               keys = (List)list;
               list = new ArrayList();

               for (Object item2 : keys) {
                  Player player8 = (Player)item2;
                  if (INSTANCE.canPlayer(player8) && (double)player8.distanceTo(player3) <= 5.0) {
                     list.add(item2);
                  }
               }

               keys = (List)list;
               Iterator it = keys.iterator();
               if (!it.hasNext()) {
                  player2 = null;
               } else {
                  Object obj = it.next();
                  if (!it.hasNext()) {
                     player2 = obj;
                  } else {
                     Player player9 = (Player)obj;
                     float distance = player9.distanceTo(player3);

                     do {
                        Object item3 = it.next();
                        Player player10 = (Player)item3;
                        float distance2 = player10.distanceTo(player3);
                        if (Float.compare(distance, distance2) > 0) {
                           obj = item3;
                           distance = distance2;
                        }
                     } while (it.hasNext());

                     player2 = obj;
                  }
               }

               player2 = ((LocalPlayer) player2);
               if (player2 == null) {
                  return;
               }
            }

            Player player11 = ((LocalPlayer) player2);
            if (!ACTIVE_ENTRIES_BY_KEY.containsKey(player11.getId())) {
               NebulaChatLogger.logText(LABEL, "An Autonull at " + player11.blockPosition().toShortString() + " hit the player");
            }

            ACTIVE_ENTRIES_BY_KEY.put(
               player11.getId(),
               KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow())
            );
         }
      }
   }

   private boolean canPlayer(Player player2) {
      return CombatTargetClassifier.isTargetEntity(player2, hypixelEntityData);
   }

   private List collectItems() {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         List list = level.players();
         if (list != null) {
            Iterable iterable = list;
            Collection list2 = new ArrayList();

            for (Object item : iterable) {
               Player player2 = (Player)item;
               if (this.canPlayer(player2)) {
                  list2.add(item);
               }
            }

            return (List)list2;
         }
      }

      return CollectionsKt.emptyList();
   }

   private List collectItemsNow() {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return CollectionsKt.emptyList();
      } else {
         ClientLevel level2 = level;
         final kotlin.jvm.functions.Function1 captured2 = entry -> AutonullCombatHandler.canClientLevel(level2, (java.util.Map.Entry) entry);
         ACTIVE_ENTRIES_BY_KEY.entrySet().removeIf(((java.util.function.Predicate) arg -> AutonullCombatHandler.dispatchHandlerCallbackNow(captured2, arg)));
         Iterable keys = ACTIVE_ENTRIES_BY_KEY.keySet();
         Collection list = new ArrayList();

         for (Object item : keys) {
            int idx = ((Number)item).intValue();
            Entity entity = level2.getEntity(idx);
            Player player2 = entity instanceof Player ? (Player)entity : null;
            if (entity instanceof Player) {
               Player player3 = player2;
               list.add(player3);
            }
         }

         return (List)list;
      }
   }

   public final boolean isAutonullCombat() {
      LocalPlayer player2 = MinecraftAccessor.getPlayer();
      if (player2 == null) {
         return false;
      } else {
         LocalPlayer player3 = player2;
         if (player != null) {
            Player player4 = player;
            if (player4.isAlive() && !player4.isRemoved()) {
               switch (fighting) {
                  case Fight:
                     this.handlePlayer(player4);
                     break;
                  case Flee:
                     this.computePlayer(player4);
                     break;
                  default:
                     throw new NoWhenBranchMatchedException();
               }

               return this.hasAutonullCombat();
            } else {
               String str = LABEL;
               Integer intVal = (Integer)CURRENT_ENTRIES_BY_KEY.get(player4.getId());
               NebulaChatLogger.logText(str, "The Autonull died after " + (intVal != null ? intVal : 0) + " hits");
               ACTIVE_ENTRIES_BY_KEY.remove(player4.getId());
               CURRENT_ENTRIES_BY_KEY.remove(player4.getId());
               return this.shouldAutonullCombat();
            }
         } else {
            Iterable iterable = this.collectItemsNow();
            Collection list = new ArrayList();

            for (Object item : iterable) {
               Player player5 = (Player)item;
               if ((double)player5.distanceTo(player3) <= 4.0) {
                  list.add(item);
               }
            }

            iterable = (List)list;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
               player2 = null;
            } else {
               Object obj = it.next();
               if (!it.hasNext()) {
                  player2 = (LocalPlayer)obj;
               } else {
                  Player player6 = (Player)obj;
                  float distance = player6.distanceTo(player3);

                  do {
                     Object item2 = it.next();
                     Player player7 = (Player)item2;
                     float distance2 = player7.distanceTo(player3);
                     if (Float.compare(distance, distance2) > 0) {
                        obj = item2;
                        distance = distance2;
                     }
                  } while (it.hasNext());

                  player2 = (LocalPlayer)obj;
               }
            }

            Player player8 = player2;
            if (player2 == null) {
               return false;
            } else {
               Player player9 = player8;
               player = player9;
               Integer intVal2 = (Integer)CURRENT_ENTRIES_BY_KEY.get(player9.getId());
               fighting = (intVal2 != null ? intVal2 : 0) >= 8 ? AutonullCombatHandler.EngagementMode.Flee : AutonullCombatHandler.EngagementMode.Fight;
               counter = 0;
               NebulaChatLogger.logText(
                  LABEL,
                  (fighting == AutonullCombatHandler.EngagementMode.Fight ? "Fighting" : "Running from") + " the Autonull at " + player9.blockPosition().toShortString()
               );
               return true;
            }
         }
      }
   }

   private void handlePlayer(Player player2) {
      LocalPlayer player3 = MinecraftAccessor.getPlayer();
      Integer intVal = (Integer)CURRENT_ENTRIES_BY_KEY.get(player2.getId());
      int idx = intVal != null ? intVal : 0;
      if (idx >= 8) {
         NebulaChatLogger.logText(LABEL, "The Autonull is still up after " + idx + " hits, running from it");
         if (rotationHandle != null) {
            rotationHandle.processTarget();
         }

         fighting = AutonullCombatHandler.EngagementMode.Flee;
      } else {
         rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new EntityAim(player2, 3.0),
            new AimSettings(0.35),
            false,
            4,
            null
         );
         if ((double)player3.distanceTo(player2) > 3.0) {
            counter++;
            if (counter >= 60) {
               NebulaChatLogger.logText(LABEL, "The Autonull didn't come within reach, back to the snakes");
               this.shouldAutonullCombat();
            }
         } else {
            counter = 0;
            if (activeCounter > 0) {
               int index = activeCounter;
               activeCounter = index + -1;
            } else {
               HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
               if (Objects.equals(
                  hitResult instanceof EntityHitResult
                     ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
                     : null,
                  player2
               )) {
                  InputController.INSTANCE.leftClick();
                  CURRENT_ENTRIES_BY_KEY.put(player2.getId(), idx + 1);
                  activeCounter = 4;
               }
            }
         }
      }
   }

   private void computePlayer(Player player2) {
      if ((double)MinecraftAccessor.getPlayer().distanceTo(player2) >= 12.0) {
         NebulaChatLogger.logText(LABEL, "12 blocks from the Autonull, back to the snakes");
         this.shouldAutonullCombat();
      } else {
         Vec3 vec = player2.position();
         boolean flag = WalkTaskRunner.matchesWalkTaskRunner(walkGoalTracker, player2.blockPosition(), null, false, ((kotlin.jvm.functions.Function1) callback -> AutonullCombatHandler.resolveBlockPosNow(vec, (kotlin.jvm.functions.Function1) callback)), 6, null);
         if (!flag) {
            NebulaChatLogger.logText(LABEL, "No spot to run from the Autonull to, back to the snakes");
            this.shouldAutonullCombat();
         }
      }
   }

   private BlockPos resolveBlockPos(Vec3 vec, Function1 callback) {
      BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
      Vec3 vec2 = WorldUtils.centerOf(pos).subtract(vec);
      LivingMetalZone currentZoneByY = LivingCaveZoneCache.INSTANCE.getCurrentZoneByY();
      BlockPos pos2 = null;
      double MAX_VALUE = Double.MAX_VALUE;

      for (BlockPos pos3 : BlockPos.betweenClosed(pos.offset(-16, -6, -16), pos.offset(16, 6, 16))) {
         if (LivingCaveZoneCache.INSTANCE.isFloorBlockInZone(pos3, currentZoneByY) && !(Boolean)callback.invoke(pos3)) {
            Vec3 vec3 = WorldUtils.centerOf(pos3);
            if (!(vec3.distanceTo(vec) < 12.0) && !(vec3.subtract(WorldUtils.centerOf(pos)).dot(vec2) < 0.0)) {
               double distSq = pos3.distSqr(pos);
               if (distSq < MAX_VALUE) {
                  MAX_VALUE = distSq;
                  pos2 = pos3.immutable();
               }
            }
         }
      }

      return pos2;
   }

   private boolean shouldAutonullCombat() {
      this.updateAutonullCombat();
      return false;
   }

   public final void updateAutonullCombat() {
      if (rotationHandle != null) {
         rotationHandle.processTarget();
      }

      rotationHandle = null;
      walkGoalTracker.resetState();
      player = null;
      counter = 0;
      activeCounter = 0;
   }

   public final void resetAutonullCombat() {
      this.updateAutonullCombat();
      ENTRIES_BY_KEY.clear();
      ACTIVE_ENTRIES_BY_KEY.clear();
      CURRENT_ENTRIES_BY_KEY.clear();
   }

   public static final AutonullCombatHandler.NearbyPlayerThreat resolveNearbyPlayerThreat(List list, Player player2) {
      Iterable iterable = list;
      Iterator it = iterable.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Vec3 vec = (Vec3)it.next();
         double distance = vec.distanceTo(player2.position());

         while (it.hasNext()) {
            Vec3 vec2 = (Vec3)it.next();
            double distance2 = vec2.distanceTo(player2.position());
            distance = Math.min(distance, distance2);
         }

         return new AutonullCombatHandler.NearbyPlayerThreat(player2, distance);
      }
   }

   public static final boolean matchesVisitedSet(HashSet set, AutonullCombatHandler.NearbyPlayerThreat nearbyPlayerThreat) {
      return nearbyPlayerThreat.getThreshold() <= (set.contains(nearbyPlayerThreat.getPlayer().getId()) ? 8.0 : 6.0);
   }

   public static final boolean canEntry(Entry entry) {
      return KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow((TimeMark)entry.getValue()), TIMEOUT_DURATION) > 0;
   }

   public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean canClientLevel(ClientLevel level, Entry entry) {
      int idx = ((Number)entry.getKey()).intValue();
      TimeMark value = (TimeMark)entry.getValue();
      Entity entity = level.getEntity(idx);
      return entity == null
         || !entity.isAlive()
         || KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(value), SESSION_DURATION) > 0;
   }

   public static final boolean dispatchHandlerCallbackNow(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final BlockPos resolveBlockPosNow(Vec3 vec, Function1 callback) {
      return INSTANCE.resolveBlockPos(vec, callback);
   }

   

   public static final class NearbyPlayerThreat {
      public final Player player;
      public final double threshold;

      public NearbyPlayerThreat(Player player2, double threshold2) {
         this.player = player2;
         this.threshold = threshold2;
      }

      public final Player getPlayer() {
         return this.player;
      }

      public final double getThreshold() {
         return this.threshold;
      }

      public final String formatText() {
         String str = this.player.blockPosition().toShortString();
         String text = "%.1f";
         Object[] objs = new Object[]{this.threshold};
         return "an Autonull at " + str + " is " + String.format(text, objs) + " blocks from it";
      }
   }

   public static enum EngagementMode {
      Fight,
      Flee;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
