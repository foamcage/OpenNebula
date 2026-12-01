package zip.nebula.client.feature.carnival;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ZombieShootoutGame implements CarnivalMinigame {
   public static final ZombieShootoutGame INSTANCE = new ZombieShootoutGame();
   public static final String GAME_NAME = "Zombie Shootout";
   public static final String NPC_NAME = "Carnival Cowboy";
   public static final Vec3 NPC_POSITION = new Vec3(-103.5, 70.0, 38.5);
   public static final String DIALOGUE_ACCEPT = "[Sure thing, partner!]";
   public static final String DART_TUBE_ITEM_ID = "CARNIVAL_DART_TUBE";
   public static final Set LAMP_POSITIONS;
   public static BlockPos litLampPos;
   public static Zombie targetZombie;
   public static final HashMap zombieTrackers = new HashMap();
   public static final CooldownTimer shotCooldown = new CooldownTimer(DurationKt.toDuration(525, DurationUnit.MILLISECONDS));
   public static RotationHandle activeRotation;
   public static boolean targetBlocked;
   public static Zombie lastAimedZombie;
   public static final HashMap inFlightShotDeadlines = new HashMap();
   public static TimeMark lampShotDeadline;

   @Override
   public void onGameStart() {
      Vec3 vec = this.selectBestTargetPoint();
      if (vec == null) {
         this.clearRotationState();
      } else {
         Vec3 vec2 = vec;
         Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec2, null, 2, null);
         activeRotation = RotationController.INSTANCE
            .computeRotationHandle(
               new ExactAim(rotation),
               new AimSettings(CarnivalMacroFeature.INSTANCE.getRotationSpeed().doubleValue()),
               targetZombie != lastAimedZombie
            );
         lastAimedZombie = targetZombie;
         if (CooldownTimer.hasElapsedWithDefaults(shotCooldown, false, 1, null)
            && !targetBlocked
            && (double)Rotation.COMPANION.getRotationSecondary().computeDistance(rotation) < 1.5) {
            InputController.INSTANCE.rightClick();
            shotCooldown.reset();
            Zombie zombie = targetZombie;
            long val = KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(
               KotlinStdlib.monotonicMarkNow(), this.estimateShotArrivalDuration(vec2)
            );
            if (zombie != null) {
               inFlightShotDeadlines.put(zombie, KotlinStdlib.valueTimeMarkBox(val));
            } else {
               lampShotDeadline = KotlinStdlib.valueTimeMarkBox(val);
            }
         }
      }
   }

   private Vec3 predictAimPoint(Zombie zombie, ZombieShootoutGame.ZombieMotionTracker zombieMotionTracker) {
      double value = zombie.getY() + (double)zombie.getBbHeight() * 0.75;
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Vec3 vec = null;
      vec = zombieMotionTracker.predictPosition(ServerPingTracker.INSTANCE.getDistancePrimary(), value);
      byte sizeDp = 2;

      for (int i = 0; i < sizeDp; i++) {
         double value2 = RangesKt.coerceAtLeast(eyePosition.distanceTo(vec) / 4.5 - 1.0, 0.0) * 50.0;
         vec = zombieMotionTracker.predictPosition(ServerPingTracker.INSTANCE.getDistancePrimary() + value2, value);
      }

      return vec;
   }

   @Override
   public void onContainerClick(EntityTrackEvent entityTrackEvent) {
      Entity entity = entityTrackEvent.getEntity();
      Object zombie = entity instanceof Zombie ? entity : null;
      if (entity instanceof Zombie) {
         Zombie zombie2 = ((Zombie) zombie);
         Map map = zombieTrackers;
         Integer id = zombie2.getId();
         Object obj = map.get(id);
         if (obj == null) {
            Object zombieMotionTracker = new ZombieShootoutGame.ZombieMotionTracker();
            map.put(id, ((ZombieShootoutGame.ZombieMotionTracker) zombieMotionTracker));
            zombie = ((zombieMotionTracker));
         } else {
            zombie = obj;
         }

         ((ZombieShootoutGame.ZombieMotionTracker)(zombie)).recordPosition(zombie2.position(), true);
      }
   }

   @Override
   public void onBlockUpdate(BlockUpdateEvent.Changed changed) {
      if (changed.getNewState().getBlock() instanceof RedstoneLampBlock) {
         if (LAMP_POSITIONS.contains(changed.getPos())) {
            if ((Boolean)changed.getNewState().getValue(RedstoneLampBlock.LIT)) {
               litLampPos = changed.getPos();
               lampShotDeadline = null;
            } else if (Objects.equals(changed.getPos(), litLampPos)) {
               litLampPos = null;
               lampShotDeadline = null;
            }
         }
      }
   }

   @Override
   public String getGameName() {
      return GAME_NAME;
   }

   @Override
   public Vec3 getStartPosition() {
      return NPC_POSITION;
   }

   public static final boolean isEntityMissing(Integer intVal) {
      return MinecraftAccessor.getLevel().getEntity(intVal) == null;
   }

   private void clearRotationState() {
      if (activeRotation != null) {
         activeRotation.processTarget();
      }

      activeRotation = null;
      lastAimedZombie = null;
   }

   private boolean isReadyToShoot(ZombieShootoutGame.ZombieCandidate zombieCandidate) {
      return !zombieCandidate.isBlocked() && !this.hasPendingShot((TimeMark)inFlightShotDeadlines.get(zombieCandidate.getZombie()));
   }

   @Override
   public String getNpcName() {
      return NPC_NAME;
   }

   private Vec3 selectBestTargetPoint() {
      final kotlin.jvm.functions.Function1 captured1 = zombie -> ZombieShootoutGame.isZombieDead((Zombie) zombie);
      inFlightShotDeadlines.keySet().removeIf(((java.util.function.Predicate) arg -> ZombieShootoutGame.invokeTrackerRemovalPredicate(captured1, arg)));
      final kotlin.jvm.functions.Function1 captured2 = intVal -> ZombieShootoutGame.isEntityMissing((java.lang.Integer) intVal);
      zombieTrackers.keySet().removeIf(((java.util.function.Predicate) arg -> ZombieShootoutGame.invokeZombieRemovalPredicate(captured2, arg)));
      List list = new ArrayList();
      List list2 = new ArrayList();
      List list3 = new ArrayList();
      List list4 = new ArrayList();
      Vec3 vec = MinecraftAccessor.getPlayer().getEyePosition().subtract(0.0, 0.1, 0.0);
      Vec3 vec2 = MinecraftAccessor.getPlayer().position();
      double value = 40.0;
      AABB bounds = new AABB(
         vec2.x - value - (double)1,
         vec2.y - value - (double)1,
         vec2.z - value - (double)1,
         vec2.x + value + (double)1,
         vec2.y + value + (double)1,
         vec2.z + value + (double)1
      );
      Object sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);

      for (Zombie zombie2 : ((Iterable<Zombie>)(KotlinResultUtils.iterable(SequencesKt.filter(SequencesKt.filter(((Sequence) sequence), ZombieShootoutGame.ZombieTypeFilter.INSTANCE), new ZombieShootoutGame.WithinRangePredicate(vec2, value)))))) {
         if (zombie2.isAlive() && !zombie2.isInvisible()) {
            ItemStack itemBySlot = zombie2.getItemBySlot(EquipmentSlot.CHEST);
            if (!itemBySlot.isEmpty()) {
               Map map = zombieTrackers;
               Integer id = zombie2.getId();
               sequence = map.get(id);
               Object obj;
               if (sequence == null) {
                  ZombieShootoutGame.ZombieMotionTracker zombieMotionTracker = new ZombieShootoutGame.ZombieMotionTracker();
                  ZombieShootoutGame.ZombieMotionTracker.recordPositionDefault(zombieMotionTracker, zombie2.position(), false, 2, null);
                  map.put(id, zombieMotionTracker);
                  obj = zombieMotionTracker;
               } else {
                  obj = sequence;
               }

               ZombieShootoutGame.ZombieMotionTracker zombieMotionTracker2 = (ZombieShootoutGame.ZombieMotionTracker)obj;
               Vec3 vec3 = this.predictAimPoint(zombie2, zombieMotionTracker2);
               boolean matched = MinecraftAccessor.getLevel()
                     .clip(new ClipContext(vec, vec3, Block.COLLIDER, Fluid.NONE, MinecraftAccessor.getPlayer()))
                     .getType()
                  != HitResult.Type.MISS;
               ZombieShootoutGame.ZombieCandidate zombieCandidate = new ZombieShootoutGame.ZombieCandidate(zombie2, vec3, matched || !zombieMotionTracker2.isReady());
               Item itemStack = itemBySlot.getItem();
               if (Objects.equals(itemStack, Items.DIAMOND_CHESTPLATE)) {
                  list.add(zombieCandidate);
               } else if (Objects.equals(itemStack, Items.GOLDEN_CHESTPLATE)) {
                  list2.add(zombieCandidate);
               } else if (Objects.equals(itemStack, Items.IRON_CHESTPLATE)) {
                  list3.add(zombieCandidate);
               } else if (Objects.equals(itemStack, Items.LEATHER_CHESTPLATE)) {
                  list4.add(zombieCandidate);
               }
            }
         }
      }

      Object vec4;
      if (litLampPos != null) {
         BlockPos pos = litLampPos;
         vec4 = new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + 0.9, (double)pos.getZ() + 0.5);
      } else {
         vec4 = null;
      }

      Vec3 vec5 = ((Vec3) vec4);
      List list5 = CollectionsKt.plus(CollectionsKt.plus(list2, list3), list4);
      Iterable iterable = list;
      Iterator it = iterable.iterator();

      vec4 = null;
      while (it.hasNext()) {
            sequence = it.next();
            Object zombieCandidate2 = (sequence);
            if (!INSTANCE.isReadyToShoot(((ZombieShootoutGame.ZombieCandidate) zombieCandidate2))) {
               continue;
            }

            vec4 = ((sequence));
            break;
         }

      Object zombieCandidate3 = (vec4);
      boolean hasPendingShot = INSTANCE.hasPendingShot(lampShotDeadline);
      Vec3 vec6 = !hasPendingShot ? vec5 : null;
      Iterable iterable2 = list5;
      Vec3 vec7 = vec6;
      Iterator it2 = iterable2.iterator();

      vec4 = null;
      while (it2.hasNext()) {
            sequence = it2.next();
            Object zombieCandidate4 = (sequence);
            if (!INSTANCE.isReadyToShoot(((ZombieShootoutGame.ZombieCandidate) zombieCandidate4))) {
               continue;
            }

            vec4 = ((sequence));
            break;
         }

      Object item3 = vec4;
      vec4 = this.pickPriorityTarget(((ZombieShootoutGame.ZombieCandidate) zombieCandidate3), vec7, (ZombieShootoutGame.ZombieCandidate)item3);
      if (vec4 == null) {
         Iterable iterable3 = list;

         label112: {
            for (Object item : iterable3) {
               ZombieShootoutGame.ZombieCandidate zombieCandidate5 = (ZombieShootoutGame.ZombieCandidate)item;
               if (!zombieCandidate5.isBlocked()) {
                  vec4 = item;
                  break label112;
               }
            }

            vec4 = null;
         }

         Object zombieCandidate6 = (vec4);
         Iterable iterable4 = list5;
         zombieCandidate3 = ((ZombieShootoutGame.ZombieCandidate) zombieCandidate6);

         label102: {
            for (Object item2 : iterable4) {
               ZombieShootoutGame.ZombieCandidate zombieCandidate7 = (ZombieShootoutGame.ZombieCandidate)item2;
               if (!zombieCandidate7.isBlocked()) {
                  vec4 = item2;
                  break label102;
               }
            }

            vec4 = null;
         }

         item3 = vec4;
         vec4 = this.pickPriorityTarget(((ZombieShootoutGame.ZombieCandidate) zombieCandidate3), vec5, (ZombieShootoutGame.ZombieCandidate)item3);
         if (vec4 == null) {
            vec4 = this.pickPriorityTarget((ZombieShootoutGame.ZombieCandidate)CollectionsKt.firstOrNull(list), null, (ZombieShootoutGame.ZombieCandidate)CollectionsKt.firstOrNull(list5));
         }
      }

      Vec3 vec8 = ((Vec3) vec4);
      if (vec8 == null) {
         targetZombie = null;
      }

      return vec8;
   }

   private Vec3 pickPriorityTarget(ZombieShootoutGame.ZombieCandidate zombieCandidate, Vec3 vec, ZombieShootoutGame.ZombieCandidate zombieCandidate2) {
      if (zombieCandidate != null) {
         return this.lockOnCandidate(zombieCandidate);
      } else if (vec != null) {
         targetZombie = null;
         targetBlocked = false;
         return vec;
      } else {
         Vec3 vec2;
         if (zombieCandidate2 != null) {
            vec2 = this.lockOnCandidate(zombieCandidate2);
         } else {
            vec2 = null;
         }

         return vec2;
      }
   }

   @Override
   public String getStartChatTrigger() {
      return DART_TUBE_ITEM_ID;
   }

   public static final boolean invokeZombieRemovalPredicate(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   @Override
   public void onGameStop() {
      this.clearRotationState();
      litLampPos = null;
      targetZombie = null;
      targetBlocked = false;
      zombieTrackers.clear();
      inFlightShotDeadlines.clear();
      lampShotDeadline = null;
   }

   @Override
   public void onPacketReceive(PacketProcessEvent.Pre pre) {
      Object level = MinecraftAccessor.getLevel();
      if (level != null) {
         ClientLevel level2 = ((ClientLevel) level);
         Packet packet = pre.getPacket();
         switch ((Object) (packet)) {
            case ClientboundMoveEntityPacket _ -> {
      if (!((ClientboundMoveEntityPacket)packet).hasPosition()) {
                  return;
               }
      Entity entity = ((ClientboundMoveEntityPacket)packet).getEntity(level2);
      Zombie zombie = entity instanceof Zombie ? (Zombie)entity : null;
      if (!(entity instanceof Zombie)) {
                  return;
               }
      Zombie zombie2 = zombie;
      Vec3 vec = zombie2.getPositionCodec()
                  .decode(
                     (long)((ClientboundMoveEntityPacket)packet).getXa(),
                     (long)((ClientboundMoveEntityPacket)packet).getYa(),
                     (long)((ClientboundMoveEntityPacket)packet).getZa()
                  );
      Map map = zombieTrackers;
      Integer id = zombie2.getId();
      boolean flag = false;
      Object obj = map.get(id);
      if (obj == null) {
                  Object zombieMotionTracker = new ZombieShootoutGame.ZombieMotionTracker();
                  map.put(id, ((ZombieShootoutGame.ZombieMotionTracker) zombieMotionTracker));
                  level = ((zombieMotionTracker));
               } else {
                  level = obj;
               }
      ZombieShootoutGame.ZombieMotionTracker.recordPositionDefault((ZombieShootoutGame.ZombieMotionTracker)(level), vec, false, 2, null);
            }
            case ClientboundEntityPositionSyncPacket _ -> {
      if (!(level2.getEntity(((ClientboundEntityPositionSyncPacket)packet).id()) instanceof Zombie)) {
                  return;
               }
      Map map2 = zombieTrackers;
      Integer intVal = ((ClientboundEntityPositionSyncPacket)packet).id();
      boolean matched = false;
      Object item = map2.get(intVal);
      if (item == null) {
                  Object zombieMotionTracker2 = new ZombieShootoutGame.ZombieMotionTracker();
                  map2.put(intVal, ((ZombieShootoutGame.ZombieMotionTracker) zombieMotionTracker2));
                  level = ((zombieMotionTracker2));
               } else {
                  level = item;
               }
      ZombieShootoutGame.ZombieMotionTracker.recordPositionDefault(
                  (ZombieShootoutGame.ZombieMotionTracker)(level), ((ClientboundEntityPositionSyncPacket)packet).values().position(), false, 2, null
               );
            }
            case null, default -> {}
         }
      }
   }

   static {
      BlockPos[] posArr = new BlockPos[]{
         new BlockPos(-118, 76, 39),
         new BlockPos(-119, 77, 42),
         new BlockPos(-119, 75, 45),
         new BlockPos(-118, 76, 49),
         new BlockPos(-117, 76, 52),
         new BlockPos(-115, 77, 55),
         new BlockPos(-112, 76, 58),
         new BlockPos(-109, 75, 60),
         new BlockPos(-106, 77, 61),
         new BlockPos(-102, 75, 62),
         new BlockPos(-99, 77, 62),
         new BlockPos(-96, 76, 61)
      };
      LAMP_POSITIONS = SetsKt.setOf(posArr);
   }

   private boolean hasPendingShot(TimeMark timeMark) {
      return CarnivalMacroFeature.INSTANCE.getPreFire() && timeMark != null && timeMark.hasNotPassedNow();
   }

   private double computeGravityDropOffset(Vec3 vec) {
      double value = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) / 4.5;
      return 0.1 + 0.025 * value * RangesKt.coerceAtLeast(value - 1.0, 0.0);
   }

   private Vec3 lockOnCandidate(ZombieShootoutGame.ZombieCandidate zombieCandidate) {
      targetZombie = zombieCandidate.getZombie();
      targetBlocked = zombieCandidate.isBlocked();
      return zombieCandidate.getAimPoint().add(0.0, this.computeGravityDropOffset(zombieCandidate.getAimPoint()), 0.0);
   }

   private long estimateShotArrivalDuration(Vec3 vec) {
      double value = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) / 4.5 * 50.0;
      return DurationKt.toDuration(
         ServerPingTracker.INSTANCE.getDistancePrimary() + value + 150.0 + ServerPingTracker.INSTANCE.getDistance() * (double)2, DurationUnit.MILLISECONDS
      );
   }

   public static final boolean invokeTrackerRemovalPredicate(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   @Override
   public String getEndChatTrigger() {
      return DIALOGUE_ACCEPT;
   }


   @Override
   public void onRenderWorld(Render3DEvent render3DEvent) {
      if (targetZombie != null) {
         Zombie zombie = targetZombie;
         if (zombie.isAlive()) {
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               MobHeadTextureUtil.resolveBoundsForEntity(zombie, render3DEvent.getTickDelta()),
               ColorUtil.withAlpha(Color.RED, 80),
               ColorUtil.withAlpha(Color.RED, 150),
               0.0,
               false,
               false,
               8,
               null
            );
         }
      }
   }


   public static final boolean isZombieDead(Zombie zombie) {
      return !zombie.isAlive();
   }

   public static final class ZombieCandidate {
      public final Zombie zombie;
      public final Vec3 aimPoint;
      public final boolean blocked;

      public ZombieCandidate(Zombie zombie2, Vec3 aimPoint2, boolean blocked2) {
         this.zombie = zombie2;
         this.aimPoint = aimPoint2;
         this.blocked = blocked2;
      }

      public final Zombie getZombie() {
         return this.zombie;
      }

      public final Vec3 getAimPoint() {
         return this.aimPoint;
      }

      public final boolean isBlocked() {
         return this.blocked;
      }
   }

   public static final class ZombieTypeFilter implements Function1 {
      public static final ZombieShootoutGame.ZombieTypeFilter INSTANCE = new ZombieShootoutGame.ZombieTypeFilter();

      public final Boolean isZombie(Object obj) {
         return obj instanceof Zombie;
      }

      @Override
      public Object invoke(Object obj) {
         return this.isZombie(obj);
      }
   }

   public static final class WithinRangePredicate implements Function1 {
      public final Vec3 origin;
      public final double maxRange;

      public WithinRangePredicate(Vec3 origin2, double maxRange2) {
         this.origin = origin2;
         this.maxRange = maxRange2;
      }

      public final Boolean testEntity(Entity entity) {
         return entity.position().distanceTo(this.origin) < this.maxRange;
      }

      @Override
      public Object invoke(Object obj) {
         return this.testEntity((Entity)obj);
      }
   }

   public static final class ZombieMotionTracker {
      public final ArrayDeque samples = new ArrayDeque();

      public final boolean isReady() {
         return this.samples.size() >= 2
            || KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(((ZombieShootoutGame.ZombieMotionTracker.MotionSample)this.samples.first()).getTimestampMark()), DurationKt.toDuration(300, DurationUnit.MILLISECONDS))
               > 0;
      }

      public final void recordPosition(Vec3 vec, boolean flag) {
         ZombieShootoutGame.ZombieMotionTracker.MotionSample motionSample = (ZombieShootoutGame.ZombieMotionTracker.MotionSample)this.samples.lastOrNull();
         if (motionSample == null || motionSample.getX() != vec.x || motionSample.getZ() != vec.z) {
            this.samples
               .addLast(
                  new ZombieShootoutGame.ZombieMotionTracker.MotionSample(KotlinStdlib.monotonicMarkNow(), vec.x, vec.z, flag, null)
               );
            if (this.samples.size() > 12) {
               this.samples.removeFirst();
            }
         }
      }

      public static void recordPositionDefault(ZombieShootoutGame.ZombieMotionTracker zombieMotionTracker, Vec3 vec, boolean flag, int idx, Object obj) {
         if ((idx & 2) != 0) {
            flag = false;
         }

         zombieMotionTracker.recordPosition(vec, flag);
      }

      public final Vec3 predictPosition(double doubleVal, double doubleVal2) {
         ZombieShootoutGame.ZombieMotionTracker.MotionSample motionSample = (ZombieShootoutGame.ZombieMotionTracker.MotionSample)this.samples.last();
         Vec3 vec = new Vec3(motionSample.getX(), doubleVal2, motionSample.getZ());
         long val = KotlinStdlib.durationInWholeMillis(KotlinStdlib.valueTimeMarkElapsedNow(motionSample.getTimestampMark()));
         if (val > 300L) {
            return vec;
         } else {
            Iterable samples2 = this.samples;
            int idx = 0;
            Collection list = new ArrayList();

            for (Object item : samples2) {
               ZombieShootoutGame.ZombieMotionTracker.MotionSample motionSample2 = (ZombieShootoutGame.ZombieMotionTracker.MotionSample)item;
               if (KotlinStdlib.durationInWholeMillis(KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_minus_6eNON_k(motionSample.getTimestampMark(), motionSample2.getTimestampMark()))
                  <= 900L) {
                  list.add(item);
               }
            }

            List list2 = (List)list;
            if (list2.size() < 2) {
               return vec;
            } else {
               int index = ((ZombieShootoutGame.ZombieMotionTracker.MotionSample)CollectionsKt.first(list2)).isFromSpawn() ? 50 : 0;
               idx = (list2.size() - 1) * 150 - index;
               long val2 = KotlinStdlib.durationInWholeMillis(KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_minus_6eNON_k(
                        motionSample.getTimestampMark(), ((ZombieShootoutGame.ZombieMotionTracker.MotionSample)CollectionsKt.first(list2)).getTimestampMark()
                     ))
                  - (long)index;
               long val3 = (double)Math.abs(val2 - (long)idx) <= (double)idx * 0.4 ? (long)idx : val2;
               if (val3 <= 0L) {
                  return vec;
               } else {
                  Iterable iterable = list2;
                  Iterator it = iterable.iterator();
                  List list3;
                  if (!it.hasNext()) {
                     list3 = CollectionsKt.emptyList();
                  } else {
                     List list4 = new ArrayList();
                     Object obj = it.next();

                     while (it.hasNext()) {
                        Object item2 = it.next();
                        ZombieShootoutGame.ZombieMotionTracker.MotionSample motionSample3 = (ZombieShootoutGame.ZombieMotionTracker.MotionSample)item2;
                        ZombieShootoutGame.ZombieMotionTracker.MotionSample motionSample4 = (ZombieShootoutGame.ZombieMotionTracker.MotionSample)obj;
                        list4.add(Math.hypot(motionSample3.getX() - motionSample4.getX(), motionSample3.getZ() - motionSample4.getZ()));
                        obj = item2;
                     }

                     list3 = list4;
                  }

                  double value = CollectionsKt.sumOfDouble(list3) / (double)val3;
                  List list5 = CollectionsKt.takeLast(this.samples, 3);
                  Iterable iterable2 = list5;
                  Iterator it2 = iterable2.iterator();
                  if (!it2.hasNext()) {
                     list3 = CollectionsKt.emptyList();
                  } else {
                     List list6 = new ArrayList();
                     Object item3 = it2.next();

                     while (it2.hasNext()) {
                        Object item4 = it2.next();
                        ZombieShootoutGame.ZombieMotionTracker.MotionSample motionSample5 = (ZombieShootoutGame.ZombieMotionTracker.MotionSample)item4;
                        ZombieShootoutGame.ZombieMotionTracker.MotionSample motionSample6 = (ZombieShootoutGame.ZombieMotionTracker.MotionSample)item3;
                        list6.add(Math.hypot(motionSample5.getX() - motionSample6.getX(), motionSample5.getZ() - motionSample6.getZ()));
                        item3 = item4;
                     }

                     list3 = list6;
                  }

                  double value2 = CollectionsKt.sumOfDouble(list3);
                  if (value2 <= 0.0) {
                     return vec;
                  } else {
                     double value3 = value * ((double)val + doubleVal) / value2;
                     return new Vec3(
                        motionSample.getX() + (motionSample.getX() - ((ZombieShootoutGame.ZombieMotionTracker.MotionSample)CollectionsKt.first(list5)).getX()) * value3,
                        doubleVal2,
                        motionSample.getZ() + (motionSample.getZ() - ((ZombieShootoutGame.ZombieMotionTracker.MotionSample)CollectionsKt.first(list5)).getZ()) * value3
                     );
                  }
               }
            }
         }
      }

      public static final class MotionSample {
         public final long timestampMark;
         public final double x;
         public final double z;
         public final boolean fromSpawn;

         public MotionSample(long timestampMark2, double x2, double z2, boolean fromSpawn2) {
            this.timestampMark = timestampMark2;
            this.x = x2;
            this.z = z2;
            this.fromSpawn = fromSpawn2;
         }

         public final long getTimestampMark() {
            return this.timestampMark;
         }

         public final double getX() {
            return this.x;
         }

         public final double getZ() {
            return this.z;
         }

         public final boolean isFromSpawn() {
            return this.fromSpawn;
         }

         public MotionSample(long longVal, double doubleVal, double doubleVal2, boolean flag, DefaultConstructorMarker defaultMarker) {
            this(longVal, doubleVal, doubleVal2, flag);
         }
      }
   }
}
