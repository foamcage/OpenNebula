package zip.nebula.client.feature.fishing;

import androidx.compose.runtime.MutableState;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import java.util.concurrent.CopyOnWriteArrayList;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.golem.IronGolem;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team.Visibility;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.combat.CombatWeaponHelper;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.hunting.LotusAtollTracersFeature;
import zip.nebula.client.feature.hunting.MoongladeMarshTracersFeature;
import zip.nebula.client.feature.hunting.TorrhusCanyonTracersFeature;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.network.packet.IrcAndChatPackets.DirectSendMessagePacket;
import zip.nebula.client.network.ws.BackendConnectionManager;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.party.SkyBlockPartyTracker;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.scores.Team;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.fishing.mechanics.FishingSpotFinder;
import zip.nebula.client.feature.fishing.mechanics.SeaCreatureNameParser;
import zip.nebula.client.feature.fishing.tasks.BlackHoleTracker;
import zip.nebula.client.feature.fishing.tasks.FishingEntityHelper;
import zip.nebula.client.feature.fishing.tasks.FishingTrashDropTask;
public final class SeaCreatureCombatManager {
   public static final SeaCreatureCombatManager INSTANCE;
   public static final CopyOnWriteArrayList entries;
   public static final ConcurrentHashMap concurrentMap;
   public static long lastTimestamp;
   public static final MutableState mutableState;
   public static final List ITEMS;
   public static final CooldownTimer cooldownTimer;
   public static final List GRINCH;
   public static final Set TRACKED_SET;
   public static int counter;

   public final void setTrackedSet(Set set) {
      IntRef intRef = new IntRef();
      List list = new ArrayList();
      final kotlin.jvm.functions.Function1 captured1 = livingEntity -> SeaCreatureCombatManager.matchesTrackedSet(set, intRef, list, (LivingEntity) livingEntity);
      entries.removeIf(((java.util.function.Predicate) arg -> SeaCreatureCombatManager.dispatchHandlerCallback(captured1, arg)));
      Iterable iterable = list;

      for (Object item : iterable) {
         LivingEntity livingEntity2 = (LivingEntity)item;
         canSeaCreatureCombatManagerAlt(INSTANCE, livingEntity2, "next segment", null, 4, null);
      }

      if (intRef.element > 0) {
         FishingMacroFeature.INSTANCE.setFishingMacroNow(intRef.element);
      }

      this.updateCreatureCombat();
      this.handleCreatureCombat(entries.size());
   }

   public final CooldownTimer getCooldownTimer() {
      return cooldownTimer;
   }

   public static final boolean matchesLivingEntity(LivingEntity livingEntity, int idx, String str, LivingEntity livingEntity2) {
      return !Objects.equals(livingEntity2, livingEntity)
         && !entries.contains(livingEntity2)
         && Math.abs(livingEntity2.tickCount - idx) <= 20
         && Objects.equals(SeaCreatureNameParser.matchesText(livingEntity2), str)
         && canSeaCreatureCombatManager(INSTANCE, livingEntity2, str, false, 4, null);
   }

   public final boolean shouldCreatureCombat() {
      handleSeaCreatureCombatManager(this, false, true, 1, null);
      if (!this.shouldCreatureCombatNow()) {
         return false;
      } else {
         return (FishingMacroFeature.INSTANCE.getMacroState() == FishingMacroFeature.MacroState.ATTACKING) || (this.canCreatureCombat(FishingMacroFeature.INSTANCE.getBarnFishingAttackConditions(), FishingMacroFeature.INSTANCE.getBarnFishingScThreshold().intValue()));
      }
   }

   private void handleCreatureCombat(int idx) {
      MutableState state = mutableState;
      Integer intVal = idx;
      state.setValue(intVal);
   }

   public final void setLivingEntity(LivingEntity livingEntity) {
      if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM) && FishingMacroFeature.INSTANCE.getLootShareMode() == 2) {
         Iterable iterable = entries;

         for (Object item : iterable) {
            LivingEntity livingEntity2 = (LivingEntity)item;
            handleSeaCreatureCombatManager(
               INSTANCE,
               livingEntity2,
               null,
               0,
               KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(3, DurationUnit.SECONDS)),
               false,
               2,
               null
            );
         }

         FishingMacroFeature.INSTANCE.setActive(false);
         FishingMacroFeature.INSTANCE.setText("Temporarily ignored all targets due to Loot Share Mode");
         Object entry = SkyBlockPartyTracker.INSTANCE.getEntry();
         if (entry == null) {
            NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Cannot use Loot Share Mode without a party leader!");
         } else {
            String str = ((String) entry);
            ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
            if (connection != null) {
               Collection onlinePlayers = connection.getOnlinePlayers();
               if (onlinePlayers != null) {
                  Iterable iterable2 = onlinePlayers;
                  Iterator it = iterable2.iterator();

                  entry = null;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     PlayerInfo playerInfo = (PlayerInfo)obj;
                     if (Objects.equals(playerInfo.getProfile().name(), str)) {
                        entry = obj;
                        break;
                     }
                  }

                  Object playerInfo2 = (entry);
                  if ((PlayerInfo)(entry) != null) {
                     GameProfile profile = ((PlayerInfo) playerInfo2).getProfile();
                     if (profile != null) {
                        java.util.UUID uuid = profile.id();
                        if (uuid != null) {
                           java.util.UUID uuid2 = uuid;
                           FishingMacroFeature.INSTANCE.setText("Attacking with Loot Share Mode, leader " + str);
                           BackendConnectionManager.INSTANCE
                              .dispatchIncomingPacket(
                                 new DirectSendMessagePacket(MinecraftAccessor.getPlayer().getUUID(), uuid2, "ATTACKED_LOOT_SHARE", "FishingMacro")
                              );
                           return;
                        }
                     }
                  }
               }
            }

            NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Cannot use Loot Share Mode because the party leader is not online!");
         }
      } else {
         this.updateCreatureCombat();
         SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot = (SeaCreatureCombatManager.CombatTargetSnapshot)concurrentMap.get(livingEntity.getId());
         boolean flag = combatTargetSnapshot != null && (combatTargetSnapshot.getActiveCounter() > 0 || combatTargetSnapshot.getLastTriggeredAt() != null);
         if (flag) {
            handleSeaCreatureCombatManager(this, livingEntity, null, 0, null, false, 2, null);
            FishingMacroFeature.INSTANCE.setText("Removed failures for target " + livingEntity + " due to successful hit");
         }

         if (this.canLivingEntityDirect(livingEntity)) {
            FireVeilController.INSTANCE.stopTask();
            FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.USING_FLAY_WITH_AXE, null, 2, null);
         }
      }
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
         && (!FishingMacroFeature.INSTANCE.isPaused() || FishingMacroFeature.INSTANCE.isTravelling())) {
         Packet packet = pre.getPacket();
         if (packet instanceof ClientboundHurtAnimationPacket) {
            ClientboundHurtAnimationPacket clientboundHurtAnimationPacket = (packet instanceof ClientboundHurtAnimationPacket ? (ClientboundHurtAnimationPacket)packet : null);
            if (MacroLifecycleManager.INSTANCE.hasState() && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)) {
               if (clientboundHurtAnimationPacket.id() == MinecraftAccessor.getPlayer().getId()) {
                  this.executeCreatureCombatNative();
               }
            }
         }
      }
   }

   private void updateCreatureCombat() {
      Iterable iterable = entries;
      Collection set = new LinkedHashSet();

      for (Object item : iterable) {
         LivingEntity livingEntity = (LivingEntity)item;
         set.add(livingEntity.getId());
      }

      Set set2 = (Set)set;
      Instant instant = System.INSTANCE.now();
      final kotlin.jvm.functions.Function1 captured2 = intVal -> SeaCreatureCombatManager.matchesTrackedSet(set2, (java.lang.Integer) intVal);
      ((KeySetView)concurrentMap.keySet()).removeIf(((java.util.function.Predicate) arg -> SeaCreatureCombatManager.dispatchHandlerCallbackNow(captured2, arg)));
      Iterable values = concurrentMap.values();

      for (Object item2 : values) {
         SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot = (SeaCreatureCombatManager.CombatTargetSnapshot)item2;
         Instant lastTriggeredAt = combatTargetSnapshot.getLastTriggeredAt();
         if (lastTriggeredAt != null && instant.compareTo(lastTriggeredAt) >= 0) {
            combatTargetSnapshot.setActiveCounter(0);
            combatTargetSnapshot.setLastTriggeredAt(null);
         }
      }
   }

   public static final boolean matchesTrackedSet(Set set, IntRef intRef, List list, LivingEntity livingEntity) {
      if (!set.contains(livingEntity.getId())) {
         return false;
      } else {
         Vec3 vec;
         label38: {
            SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot = (SeaCreatureCombatManager.CombatTargetSnapshot)concurrentMap.get(livingEntity.getId());
            if (combatTargetSnapshot != null) {
               vec = combatTargetSnapshot.getTargetPosition();
               if (vec != null) {
                  break label38;
               }
            }

            vec = livingEntity.position();
         }

         Vec3 vec2 = vec;
         if (WorldUtils.horizontalDistance(vec2, MinecraftAccessor.getPlayer().position()) > 50.0) {
            return false;
         } else {
            LivingEntity livingEntity2 = INSTANCE.resolveLivingEntityNow(livingEntity);
            if (livingEntity2 != null) {
               list.add(livingEntity2);
            }

            if (!livingEntity.isPassenger() && livingEntity2 == null) {
               int idx = intRef.element++;
            }

            concurrentMap.remove(livingEntity.getId());
            return true;
         }
      }
   }

   public final String formatText(LivingEntity livingEntity) {
      SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot = (SeaCreatureCombatManager.CombatTargetSnapshot)concurrentMap.get(livingEntity.getId());
      if (combatTargetSnapshot != null) {
         String label = combatTargetSnapshot.getLabel();
         if (label != null) {
            return label;
         }
      }

      return SeaCreatureNameParser.matchesText(livingEntity);
   }

   public final boolean shouldCreatureCombatNow() {
      Iterable iterable = entries;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            LivingEntity livingEntity = (LivingEntity)obj;
            if (INSTANCE.canLivingEntitySafe(livingEntity)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public static int getCounter() {
      return counter;
   }

   public final boolean shouldCreatureCombatSafe() {
      handleSeaCreatureCombatManager(this, false, false, 3, null);
      return this.shouldCreatureCombatNow() && this.canCreatureCombat(FishingMacroFeature.INSTANCE.getStridersurferFishingAttackConditions(), FishingMacroFeature.INSTANCE.getStridersurferFishingScThreshold().intValue());
   }

   private boolean canCreatureCombat(int idx, int index) {
      Iterable iterable = entries;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         label75: {
            for (Object item : iterable) {
               LivingEntity livingEntity = (LivingEntity)item;
               if (INSTANCE.resolveLivingEntity(livingEntity) > 5400) {
                  flag = true;
                  break label75;
               }
            }

            flag = false;
         }
      }

      boolean matched = flag;
      boolean matched2 = entries.size() >= index;

      return switch (idx) {
         case 0 -> matched;
         case 1 -> matched2;
         case 2 -> matched || matched2;
         case 3 -> matched && matched2;
         default -> false;
      };
   }

   public static boolean canSeaCreatureCombatManager(SeaCreatureCombatManager seaCreatureCombatManager, LivingEntity livingEntity, String str, int idx, Object obj) {
      if ((idx & 2) != 0) {
         str = null;
      }

      return seaCreatureCombatManager.canLivingEntity(livingEntity, str);
   }

   public final boolean isLivingEntity(LivingEntity livingEntity) {
      return (this.formatText(livingEntity) == null && !SeaCreatureNameParser.canLivingEntity(livingEntity)) && (livingEntity.isInvisible() && (!(livingEntity instanceof Zombie) && !(livingEntity instanceof Slime) || !livingEntity.isBaby()));
   }

   public static boolean canSeaCreatureCombatManagerAlt(SeaCreatureCombatManager seaCreatureCombatManager, Vec3 vec, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      return seaCreatureCombatManager.canPosition(vec, flag);
   }

   public static void setCounter(int idx) {
      counter = idx;
   }

   public final boolean isCreatureCombat() {
      LivingEntity livingEntity = this.getLivingEntity();
      if (livingEntity == null) {
         return false;
      } else {
         LivingEntity livingEntity2 = livingEntity;
         String str = this.formatText(livingEntity2);
         return !(!Objects.equals(str, "Lord Jawbus") && !Objects.equals(str, "Jawbus Follower")) || (livingEntity2 instanceof IronGolem && MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity2) > 5.0E7);
      }
   }

   public static final SeaCreatureCombatManager.CombatTargetSnapshot resolveCombatTargetSnapshot(
      LivingEntity livingEntity, String str, boolean flag, Integer intVal, Instant instant, Integer intVal2, SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot
   ) {
      SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot2 = combatTargetSnapshot;
      if (combatTargetSnapshot == null) {
         Vec3 vec = livingEntity.position();
         String text = str;
         if (str == null) {
            text = SeaCreatureNameParser.matchesText(livingEntity);
         }

         combatTargetSnapshot2 = new SeaCreatureCombatManager.CombatTargetSnapshot(vec, livingEntity.tickCount, lastTimestamp, text);
      }

      SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot3 = combatTargetSnapshot2;
      if (combatTargetSnapshot != null && flag) {
         combatTargetSnapshot3.setTargetPosition(livingEntity.position());
         combatTargetSnapshot3.setCounter(livingEntity.tickCount);
         combatTargetSnapshot3.setLastTimestamp(lastTimestamp);
         String text2 = str;
         if (str == null) {
            text2 = combatTargetSnapshot3.getLabel();
            if (text2 == null) {
               text2 = SeaCreatureNameParser.matchesText(livingEntity);
            }
         }

         combatTargetSnapshot3.setLabel(text2);
      }

      if (intVal != null) {
         int idx = intVal.intValue();
         combatTargetSnapshot3.setActiveCounter(idx);
      }

      combatTargetSnapshot3.setLastTriggeredAt(instant);
      return combatTargetSnapshot3;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.resetCreatureCombat(true);
   }

   private boolean isLivingEntityNow(LivingEntity livingEntity) {
      boolean flag = false;
      Vec3 activeTargetPosition = FishingMacroFeature.INSTANCE.getActiveTargetPosition();
      if (activeTargetPosition == null) {
         return false;
      } else {
         Vec3 vec = activeTargetPosition;
         double horizDist = WorldUtils.horizontalDistance(livingEntity.position(), vec);
         Sequence sequence = MobHeadTextureUtil.getSequence();
         sequence = SequencesKt.filter(sequence, SeaCreatureCombatManager.ActiveRemotePlayerFilter.INSTANCE);
         Iterator it = sequence.iterator();

         flag = false;
         while (it.hasNext()) {
               Object obj = it.next();
               RemotePlayer remotePlayer = (RemotePlayer)obj;
               boolean matched;
               if (remotePlayer.fishing == null) {
                  matched = false;
               } else {
                  FishingHook fishing = remotePlayer.fishing;
                  matched = WorldUtils.horizontalDistance(livingEntity.position(), fishing.position()) < horizDist;
               }

               if (!matched) {
                  continue;
               }

               flag = true;
               break;
            }

         return flag;
      }
   }

   public final void setLivingEntityNow(LivingEntity livingEntity) {
      this.updateCreatureCombat();
      if (concurrentMap.get(livingEntity.getId()) == null) {
         handleSeaCreatureCombatManager(this, livingEntity, null, null, null, false, 30, null);
      }

      String str = this.formatText(livingEntity);
      if ((str != null) && (str.endsWith(" Jerry"))) {
         FishingMacroFeature.INSTANCE.setText("Dropping unreachable Jerry " + livingEntity);
         this.removeLivingEntity(livingEntity);
      } else {
         int idx = ((SeaCreatureCombatManager.CombatTargetSnapshot)MapsKt.getValue(concurrentMap, Integer.valueOf(livingEntity.getId()))).getActiveCounter() + 1;
         if (idx >= 3) {
            handleSeaCreatureCombatManager(
               this,
               livingEntity,
               null,
               0,
               KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(3, DurationUnit.SECONDS)),
               false,
               2,
               null
            );
            FishingMacroFeature.INSTANCE.setText("Ignoring target " + livingEntity + " temporarily due to too many failures (" + idx + ")");
         } else {
            handleSeaCreatureCombatManager(this, livingEntity, null, idx, null, false, 2, null);
            FishingMacroFeature.INSTANCE.setText("Added failure for target " + livingEntity + " (" + idx + ")");
         }
      }
   }

   public static boolean canSeaCreatureCombatManager(SeaCreatureCombatManager seaCreatureCombatManager, LivingEntity livingEntity, String str, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         str = null;
      }

      if ((idx & 4) != 0) {
         flag = false;
      }

      return seaCreatureCombatManager.canLivingEntity(livingEntity, str, flag);
   }

   public final int getCreatureCombat() {
      androidx.compose.runtime.State state = mutableState;
      return ((Number)state.getValue()).intValue();
   }

   public static final boolean matchesTrackedSet(Set set, Integer intVal) {
      return !set.contains(intVal);
   }

   public final boolean shouldCreatureCombatDirect() {
      Object obj = null;
      handleSeaCreatureCombatManager(this, false, true, 1, null);
      if (!this.shouldCreatureCombatNow()) {
         return false;
      } else {
         int idx = FishingMacroFeature.INSTANCE.getWormFishingScThreshold().intValue();
         if (FishingMacroFeature.INSTANCE.getLootShareMode() <= 0) {
            return this.canCreatureCombat(FishingMacroFeature.INSTANCE.getWormFishingAttackConditions(), idx);
         } else {
            if (entries.size() >= idx && !FishingMacroFeature.INSTANCE.isActive()) {
               FishingMacroFeature.INSTANCE.setText("Reached SC limit, forcing attack in Loot Share Mode");
               FishingMacroFeature.INSTANCE.setActive(true);

               for (String str : ((Iterable<java.lang.String>)(SkyBlockPartyTracker.INSTANCE.getEntriesListSecondary()))) {
                  if (!Objects.equals(str, MinecraftAccessor.getPlayer().getName().getString())) {
                     ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
                     if (connection != null) {
                        Collection onlinePlayers = connection.getOnlinePlayers();
                        if (onlinePlayers != null) {
                           Iterable iterable = onlinePlayers;
                           Iterator it = iterable.iterator();

                           obj = null;
                           while (it.hasNext()) {

                              Object item2 = it.next();
                              PlayerInfo playerInfo = (PlayerInfo)item2;
                              if (Objects.equals(playerInfo.getProfile().name(), str)) {
                                 obj = item2;
                                 break;
                              }
                           }

                           PlayerInfo playerInfo2 = (PlayerInfo)obj;
                           if ((PlayerInfo)obj != null) {
                              GameProfile profile = playerInfo2.getProfile();
                              if (profile != null) {
                                 java.util.UUID uuid = profile.id();
                                 if (uuid != null) {
                                    java.util.UUID uuid2 = uuid;
                                    BackendConnectionManager.INSTANCE
                                       .dispatchIncomingPacket(
                                          new DirectSendMessagePacket(MinecraftAccessor.getPlayer().getUUID(), uuid2, "FORCE_ATTACK", "FishingMacro")
                                       );
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (FishingMacroFeature.INSTANCE.getLootShareMode() != 1) {
               return (FishingMacroFeature.INSTANCE.getLootShareMode() == 2) && (FishingMacroFeature.INSTANCE.isActive());
            } else {
               Iterable entriesListSecondary = SkyBlockPartyTracker.INSTANCE.getEntriesListSecondary();
               Collection list = new ArrayList();

               for (Object item : entriesListSecondary) {
                  String text = (String)item;
                  if (!Objects.equals(text, MinecraftAccessor.getPlayer().getName().getString())) {
                     list.add(item);
                  }
               }

               Set set = CollectionsKt.toSet((List)list);
               return FishingMacroFeature.INSTANCE.isActive() && FishingMacroFeature.INSTANCE.getTrackedSet().containsAll(set);
            }
         }
      }
   }

   private static final boolean canInstant(Instant instant, Instant instant2) {
      return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, instant2), DurationKt.toDuration(3000, DurationUnit.MILLISECONDS))
         > 0;
   }

   public static void handleSeaCreatureCombatManager(SeaCreatureCombatManager seaCreatureCombatManager, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      seaCreatureCombatManager.resetCreatureCombat(flag);
   }

   public final void resetCreatureCombat(boolean flag) {
      if (flag) {
         entries.clear();
         concurrentMap.clear();
         FishingSpawnTracker.INSTANCE.resetFishingSpawn();
         ITEMS.clear();
      } else {
         this.updateCreatureCombatSafe();
      }

      this.handleCreatureCombat(entries.size());
   }

   private final void executeCreatureCombatNative() {
      FishingMacroFeature.MacroState state = FishingMacroFeature.INSTANCE.getMacroState();
      if (state == FishingMacroFeature.MacroState.ATTACKING
         || state == FishingMacroFeature.MacroState.DODGING_THUNDER
         || state == FishingMacroFeature.MacroState.RETURNING_TO_SOUTH_REACHES_SPOT
         || state == FishingMacroFeature.MacroState.USING_WITHER_IMPACT
         || state == FishingMacroFeature.MacroState.TAPPING_WITH_ROD
         || state == FishingMacroFeature.MacroState.FINDING_HOTSPOT
         || FishingMacroFeature.INSTANCE.getDontAttackAfterTakingDamage()) {
         return;
      }
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return;
      }
      if (!player.isInWater()
         && !player.isInLava()
         && KotlinStdlib.durationCompare(
               KotlinStdlib.instantMinus(System.INSTANCE.now(), FishingMacroFeature.INSTANCE.getLastTriggeredAt()),
               DurationKt.toDuration(1500, DurationUnit.MILLISECONDS)
            )
            < 0) {
         return;
      }
      if (FishingMacroFeature.INSTANCE.isFishingMacro() && FishingMacroFeature.INSTANCE.getMacroState() == FishingMacroFeature.MacroState.AWAITING) {
         Instant now = System.INSTANCE.now();
         CollectionsKt.removeAll(ITEMS, (Function1)(it -> SeaCreatureCombatManager.canInstant(now, (Instant)it)));
         ITEMS.add(now);
         FishingMacroFeature.INSTANCE.setText("Damage received in awaiting state, recent hits: " + ITEMS.size());
         if (ITEMS.size() <= 3) {
            return;
         }
      }
      handleSeaCreatureCombatManager(this, true, false, 2, null);
      if (!this.shouldCreatureCombatNow()) {
         return;
      }
      if (FishingMacroFeature.INSTANCE.shouldFishingMacroSafe()) {
         BlockPos spot = FishingMacroFeature.INSTANCE.getTargetPos();
         if (spot != null && WorldUtils.horizontalDistance(player.position(), WorldUtils.centerOf(spot)) <= 15.0) {
            FishingMacroFeature.INSTANCE.completeTravel();
         }
      }
      LivingEntity target = this.getLivingEntity();
      if (target != null
         && (target instanceof Witch || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.BARN))
         && target.tickCount < 100
         && target.isAlive()
         && target.getHealth() > 0.0F
         && !target.onGround()) {
         FishingMacroFeature.INSTANCE.setText("Ignoring damage by target " + target + " because it just spawned and is not on the ground");
         return;
      }
      FishingMacroFeature.INSTANCE.setText("Something attacked us");
      ITEMS.clear();
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }
      FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
   }

   public final void updateCreatureCombatNow() {
      handleSeaCreatureCombatManager(this, false, true, 1, null);
      FireVeilController.INSTANCE.stopTask();
      FishingMacroFeature.INSTANCE.setActive(false);
      if (!this.shouldCreatureCombatNow()) {
         if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.BARN)) {
            FishingMacroFeature.INSTANCE.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.COME_BACK, 250L);
         } else {
            FishingMacroFeature.INSTANCE.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 50L);
         }

         if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM) && FishingMacroFeature.INSTANCE.getLootShareMode() == 1) {
            FishingMacroFeature.INSTANCE.getTrackedSet().clear();
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      int idx = ((int)(lastTimestamp++));
      if (MacroLifecycleManager.INSTANCE.hasState() && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)) {
         this.updateCreatureCombatSafe();
         if ((!FishingMacroFeature.INSTANCE.isPaused() || FishingMacroFeature.INSTANCE.isTravelling())
            && FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.DODGING_THUNDER
            && FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.CHANGING_ARMOR
            && SeaCreatureSpotCache.INSTANCE.isSpotCache()) {
            FishingMacroFeature.INSTANCE.completeTravel();
            if (MinecraftAccessor.getPlayer().fishing != null) {
               FishingMacroFeature.INSTANCE.executeFishingMacroNativeSafe();
            }

            AutoBaitTask.INSTANCE.stopTask();
            FishingTrashDropTask.INSTANCE.stopTask();
            RotationController.INSTANCE.stopTask();
            FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.DODGING_THUNDER, null, 2, null);
            FireVeilController.INSTANCE.stopTask();
         }
      }
   }

   public final void recordLivingEntity(LivingEntity livingEntity) {
      entries.remove(livingEntity);
      entries.add(0, livingEntity);
      handleSeaCreatureCombatManager(this, livingEntity, null, null, null, false, 30, null);
   }

   public final void removeLivingEntity(LivingEntity livingEntity) {
      entries.remove(livingEntity);
      concurrentMap.remove(livingEntity.getId());
      this.handleCreatureCombat(entries.size());
   }

   public final boolean isLivingEntitySafe(LivingEntity livingEntity) {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.LOTUS_ATOLL && livingEntity instanceof TropicalFish;
   }

   public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static void handleSeaCreatureCombatManager(SeaCreatureCombatManager seaCreatureCombatManager, LivingEntity livingEntity, String str, Integer intVal, Instant instant, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         str = null;
      }

      if ((idx & 4) != 0) {
         intVal = null;
      }

      if ((idx & 8) != 0) {
         SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot = (SeaCreatureCombatManager.CombatTargetSnapshot)concurrentMap.get(livingEntity.getId());
         instant = combatTargetSnapshot != null ? combatTargetSnapshot.getLastTriggeredAt() : null;
      }

      if ((idx & 16) != 0) {
         flag = true;
      }

      seaCreatureCombatManager.handleLivingEntity(livingEntity, str, intVal, instant, flag);
   }

   private boolean isLivingEntityDirect(LivingEntity livingEntity) {
      return livingEntity instanceof MagmaCube && ((MagmaCube)livingEntity).getHealth() == 1.0F && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS;
   }

   public final List getItems() {
      return CollectionsKt.toList(entries);
   }

   public final LivingEntity getLivingEntity() {
      Object obj = null;
      Object item2 = null;
      Object item3 = null;
      LivingEntity livingEntity;
      if (!FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM)) {
         Iterable iterable = entries;
         Iterator it = iterable.iterator();

         obj = null;
         while (it.hasNext()) {

            Object item4 = it.next();
            LivingEntity livingEntity2 = (LivingEntity)item4;
            if (INSTANCE.canLivingEntitySafe(livingEntity2)) {
               obj = item4;
               break;
            }
         }

         livingEntity = (LivingEntity)obj;
      } else {
         Iterable iterable2 = entries;

         label49: {
            for (Object item : iterable2) {
               LivingEntity livingEntity3 = (LivingEntity)item;
               boolean matched;
               if (!INSTANCE.canLivingEntitySafe(livingEntity3)) {
                  matched = false;
               } else {
                  EntityHitResult entityHitResult = RaycastUtil.raycastEntityByRotationDefault(
                     RaycastUtil.INSTANCE,
                     MinecraftAccessor.getPlayer().getEyePosition(),
                     Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity3.getEyePosition(), null, 2, null),
                     10.0,
                     null,
                     8,
                     null
                  );
                  matched = MobHeadTextureUtil.matchesEntityAlt(livingEntity3, entityHitResult != null ? entityHitResult.getEntity() : null);
               }

               if (matched) {
                  item2 = item;
                  break label49;
               }
            }

            item2 = null;
         }

         livingEntity = (LivingEntity)item2;
         if ((LivingEntity)item2 == null) {
            iterable2 = entries;
            Iterator it2 = iterable2.iterator();

            item3 = null;
            while (it2.hasNext()) {

               Object item5 = it2.next();
               LivingEntity livingEntity4 = (LivingEntity)item5;
               if (INSTANCE.canLivingEntitySafe(livingEntity4)) {
                  item3 = item5;
                  break;
               }
            }

            livingEntity = (LivingEntity)item3;
         }
      }

      return livingEntity;
   }

   public final void handleCreatureCombat(boolean flag, boolean flag2) {
      this.updateCreatureCombatSafe();
      if (flag2) {
         List list = entries;
         if (list.size() > 1) {
            CollectionsKt.sortWith(list, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         LivingEntity cmpLivingEntity = (LivingEntity)_cmpA1;
         Comparable cmpComparable = cmpLivingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position());
         cmpLivingEntity = (LivingEntity)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpLivingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()));
      }));
         }
      } else {
         if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)) {
            Vec3 vec = MinecraftAccessor.getPlayer().position();
            double value = 10.0;
            AABB bounds = new AABB(
               vec.x - value - (double)1,
               vec.y - value - (double)1,
               vec.z - value - (double)1,
               vec.x + value + (double)1,
               vec.y + value + (double)1,
               vec.z + value + (double)1
            );
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(
               SequencesKt.filter(SequencesKt.filter(sequence, SeaCreatureCombatManager.StriderFilter.INSTANCE), new SeaCreatureCombatManager.RemotePlayerFilter(vec, value)), ((kotlin.jvm.functions.Function1) strider -> SeaCreatureCombatManager.matchesStrider((Strider) strider))
            );

            for (Object item : KotlinResultUtils.iterable(sequence2)) {
               Strider strider2 = (Strider)item;
               canSeaCreatureCombatManagerAlt(INSTANCE, strider2, "nearby strider", null, 4, null);
            }
         } else {
            Sequence sequence3 = MobHeadTextureUtil.getSequence();
            sequence3 = SequencesKt.filter(SequencesKt.filter(sequence3, SeaCreatureCombatManager.LivingEntityFilter.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> SeaCreatureCombatManager.computeLivingEntity(flag, (LivingEntity) livingEntity)));
            Iterator it = sequence3.iterator();
            Object obj;
            if (!it.hasNext()) {
               obj = null;
            } else {
               Object item2 = it.next();
               if (!it.hasNext()) {
                  obj = item2;
               } else {
                  LivingEntity livingEntity2 = (LivingEntity)item2;
                  double distance = livingEntity2.position().distanceTo(MinecraftAccessor.getPlayer().position());

                  do {
                     Object item3 = it.next();
                     LivingEntity livingEntity3 = (LivingEntity)item3;
                     double distance2 = livingEntity3.position().distanceTo(MinecraftAccessor.getPlayer().position());
                     if (Double.compare(distance, distance2) > 0) {
                        item2 = item3;
                        distance = distance2;
                     }
                  } while (it.hasNext());

                  obj = item2;
               }
            }

            LivingEntity livingEntity4 = (LivingEntity)obj;
            if (livingEntity4 != null) {
               if (canSeaCreatureCombatManagerAlt(INSTANCE, livingEntity4, "update triggered", null, 4, null)) {
                  INSTANCE.recordLivingEntity(livingEntity4);
               }
            }
         }

         List list2 = entries;
         if (list2.size() > 1) {
            CollectionsKt.sortWith(list2, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         LivingEntity cmpLivingEntity2 = (LivingEntity)_cmpA2;
         Comparable cmpComparable3 = cmpLivingEntity2.position().distanceTo(MinecraftAccessor.getPlayer().position());
         cmpLivingEntity2 = (LivingEntity)_cmpB2;
         Comparable cmpComparable22 = cmpComparable3;
         return ComparisonsKt.compareValues(cmpComparable22, cmpLivingEntity2.position().distanceTo(MinecraftAccessor.getPlayer().position()));
      }));
         }

         this.handleCreatureCombat(entries.size());
      }
   }

   public final boolean shouldCreatureCombatFast() {
      return !entries.isEmpty();
   }

   private boolean canLivingEntity(LivingEntity livingEntity) {
      if (livingEntity instanceof WitherBoss) {
         return true;
      } else {
         Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(MinecraftAccessor.getPlayer().getEyePosition(), livingEntity.getEyePosition());
         return Math.abs(Rotation.COMPANION.resolveRotationAlt(livingEntity).resolveRotationSecondary(rotation).getYaw()) < 45.0F;
      }
   }

   public final boolean canPosition(Vec3 vec, boolean flag) {
      double value = FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM) ? 0.5 : (flag ? 1.0 : 3.0);
      double value2 = FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM) ? 1.0 : (flag ? 2.0 : 5.0);
      int idx = FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM) ? 30 : 10;
      AABB bounds = WorldUtils.boxAround(vec, value2, value, value2);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, SeaCreatureCombatManager.ActiveLivingEntityFilter.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> SeaCreatureCombatManager.canLivingEntityAlt(idx, (LivingEntity) livingEntity)));
      boolean matched = false;

      for (LivingEntity livingEntity2 : ((Iterable<LivingEntity>)(KotlinResultUtils.iterable(sequence2)))) {
         canSeaCreatureCombatManagerAlt(this, livingEntity2, "nearby target", null, 4, null);
         if (this.canLivingEntitySafe(livingEntity2)) {
            matched = true;
         }
      }

      return matched;
   }

   public final boolean isLivingEntityFast(LivingEntity livingEntity) {
      return BlackHoleTracker.INSTANCE.shouldWeakenForBlackHole(livingEntity, this.formatText(livingEntity))
         || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA
            && (
               livingEntity instanceof Strider
                  || livingEntity instanceof RemotePlayer
                     && (((RemotePlayer)livingEntity).getName().getString()).startsWith("Ent")
            );
   }

   public final boolean canLivingEntityNow(LivingEntity livingEntity) {
      if (this.isLivingEntityFast(livingEntity)) {
         return false;
      } else if (this.canCreatureCombat(90.0F)) {
         NebulaChatLogger.logText(FishingMacroFeature.INSTANCE.getMacroName(), "Will Wither Impact into liquid, avoiding using it");
         return false;
      } else {
         if (livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) < 5.5
            && !(livingEntity instanceof Villager)
            && (int)MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) != livingEntity.invulnerableTime
            && ActionBarStatsParser.INSTANCE.getCountPrimary() > CombatWeaponHelper.INSTANCE.getCountSecondary()) {
            String str;
            label53: {
               Component customName = livingEntity.getCustomName();
               if (customName != null) {
                  str = customName.getString();
                  if (str != null) {
                     break label53;
                  }
               }

               str = livingEntity.getName().getString();
            }

            if (!NebulaRuntime.valueWithDefaultsAlt(str, GRINCH, false, 2, null)
               && (!canSeaCreatureCombatManager(this, livingEntity, null, 2, null) || MinecraftAccessor.getPlayer().getXRot() > 80.0F)
               && !FishingSpotFinder.INSTANCE.isSpotFinder()) {
               return true;
            }
         }

         return false;
      }
   }

   static {
      if (getCounter() != 0) {
         setCounter(122);
      }

      INSTANCE = new SeaCreatureCombatManager();
      entries = new CopyOnWriteArrayList();
      concurrentMap = new ConcurrentHashMap();
      mutableState = ComposeStateUtils.mutableStateOf(0);
      ITEMS = new ArrayList();
      cooldownTimer = new CooldownTimer(DurationKt.toDuration(7, DurationUnit.SECONDS));
      GRINCH = CollectionsKt.listOf("Grinch");
      String[] strs = new String[]{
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
      };
      TRACKED_SET = SetsKt.setOf(strs);
   }

   private void handleLivingEntity(LivingEntity livingEntity, String str, Integer intVal2, Instant instant, boolean flag) {
      final kotlin.jvm.functions.Function2 captured3 = (intVal, combatTargetSnapshot) -> SeaCreatureCombatManager.resolveCombatTargetSnapshot(livingEntity, str, flag, intVal2, instant, (java.lang.Integer) intVal, (SeaCreatureCombatManager.CombatTargetSnapshot) combatTargetSnapshot);
      concurrentMap.compute(livingEntity.getId(), ((java.util.function.BiFunction) (arg, obj) -> SeaCreatureCombatManager.dispatchCombatTargetSnapshot(captured3, arg, obj)));
   }

public final boolean isCreatureCombatNow() {
      handleSeaCreatureCombatManager(this, false, true, 1, null);
      if (this.getLivingEntity() == null) {
         return false;
      } else if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.BARN)) {
         FishingMacroFeature.INSTANCE.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.FALL_DOWN, 250L);
         return true;
      } else {
         if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM)) {
            FishingMacroFeature.INSTANCE.setActive(true);
            if (FishingMacroFeature.INSTANCE.getLootShareMode() == 1 && !this.shouldCreatureCombatDirect()) {
               return false;
            }
         }

         FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
         return true;
      }
   }

   public final boolean isLivingEntity(LivingEntity livingEntity, String str, String str2) {
      Object text = str2;
      if (str2 == null) {
         text = SeaCreatureNameParser.matchesText(livingEntity);
      }

      String text2 = ((String) text);
      Iterable iterable = entries;
      Iterator it = iterable.iterator();

      text = null;
      while (it.hasNext()) {
            Object obj = it.next();
            LivingEntity livingEntity2 = (LivingEntity)obj;
            if (!Objects.equals(livingEntity2, livingEntity)) {
               continue;
            }

            text = obj;
            break;
         }

      Object livingEntity3 = (text);
      if (livingEntity3 != null) {
         if (!MobHeadTextureUtil.matchesEntityAlt(((LivingEntity) livingEntity3)) && MobHeadTextureUtil.matchesEntityAlt(livingEntity)) {
            SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot = (SeaCreatureCombatManager.CombatTargetSnapshot)concurrentMap.remove(((LivingEntity) livingEntity3).getId());
            entries.remove(livingEntity3);
            entries.add(livingEntity);
            handleSeaCreatureCombatManager(INSTANCE, livingEntity, text2, combatTargetSnapshot != null ? combatTargetSnapshot.getActiveCounter() : null, combatTargetSnapshot != null ? combatTargetSnapshot.getLastTriggeredAt() : null, false, 16, null);
            INSTANCE.handleCreatureCombat(entries.size());
            FishingMacroFeature.INSTANCE.setText("Updated target reference (" + str + "): " + livingEntity);
            return true;
         } else {
            handleSeaCreatureCombatManager(INSTANCE, ((LivingEntity) livingEntity3), text2, null, null, false, 28, null);
            return false;
         }
      } else {
         entries.add(livingEntity);
         handleSeaCreatureCombatManager(this, livingEntity, text2, null, null, false, 28, null);
         this.handleCreatureCombat(entries.size());
         FishingMacroFeature.INSTANCE.setText("Added target (" + str + "): " + livingEntity);
         return true;
      }
   }

   public final boolean shouldCreatureCombatCached() {
      Iterable iterable = entries;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            LivingEntity livingEntity = (LivingEntity)obj;
            if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity)
               && MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) > 3.0E7
               && livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) < 20.0) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public static final boolean matchesStrider(Strider strider) {
      return !MobHeadTextureUtil.matchesEntityPrimaryAlt(strider)
         && !entries.contains(strider)
         && (strider.tickCount < 10 || FishingEntityHelper.isSuffocatingInBlocksDefault(FishingEntityHelper.INSTANCE, strider, 0.0, 2, null));
   }

   public static final boolean computeLivingEntity(boolean flag, LivingEntity livingEntity) {
      return livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) < 8.0
         && canSeaCreatureCombatManager(INSTANCE, livingEntity, null, false, 6, null)
         && !INSTANCE.isLivingEntityNow(livingEntity)
         && (flag && INSTANCE.canLivingEntity(livingEntity) || canSeaCreatureCombatManagerAlt(INSTANCE, MinecraftAccessor.getPlayer().position(), false, 2, null));
   }

   public final boolean canCreatureCombat(float floatVal) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (!FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.TROPHY) && player.onGround() && !player.isInLiquid()) {
         BlockPos blockPos = RaycastUtil.raycastBlockByRotationDefault(
               RaycastUtil.INSTANCE,
               player.getEyePosition(),
               new Rotation(Rotation.COMPANION.getRotationAlt().getYaw(), floatVal),
               3.0,
               false,
               true,
               false,
               false,
               null,
               232,
               null
            )
            .getBlockPos();
         return !WorldUtils.getLoadedBlockState(blockPos).getFluidState().isEmpty();
      } else {
         return false;
      }
   }

   public final boolean canLivingEntity(LivingEntity livingEntity, String str) {
      if (livingEntity instanceof Squid) {
         if (!(livingEntity instanceof GlowSquid)) {
            return true;
         }

         String text = str;
         if (str == null) {
            text = SeaCreatureNameParser.matchesText(livingEntity);
         }

         if (text == null) {
            return true;
         }
      }

      return false;
   }

   public static final SeaCreatureCombatManager.CombatTargetSnapshot dispatchCombatTargetSnapshot(Function2 block, Object obj, Object obj2) {
      return (SeaCreatureCombatManager.CombatTargetSnapshot)block.invoke(obj, obj2);
   }

   private boolean hasLivingEntity(LivingEntity livingEntity) {
      SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot = (SeaCreatureCombatManager.CombatTargetSnapshot)concurrentMap.get(livingEntity.getId());
      if (combatTargetSnapshot != null) {
         Instant lastTriggeredAt = combatTargetSnapshot.getLastTriggeredAt();
         if (lastTriggeredAt != null) {
            Instant instant = lastTriggeredAt;
            return System.INSTANCE.now().compareTo(instant) < 0;
         }
      }

      return false;
   }

   private int resolveLivingEntity(LivingEntity livingEntity) {
      if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity)) {
         return livingEntity.tickCount;
      } else {
         SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot = (SeaCreatureCombatManager.CombatTargetSnapshot)concurrentMap.get(livingEntity.getId());
         if (combatTargetSnapshot == null) {
            return livingEntity.tickCount;
         } else {
            SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot2 = combatTargetSnapshot;
            return combatTargetSnapshot2.getCounter() + (int)RangesKt.coerceAtMost(lastTimestamp - combatTargetSnapshot2.getLastTimestamp(), 2147483647L);
         }
      }
   }

   public static final boolean canIntRef(IntRef intRef, List list, LivingEntity livingEntity) {
      Object obj = null;
      boolean flag = MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity);
      if (!flag) {
         handleSeaCreatureCombatManager(INSTANCE, livingEntity, null, null, null, false, 30, null);
      }

      SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot;
      Vec3 vec;
      label159: {
         combatTargetSnapshot = (SeaCreatureCombatManager.CombatTargetSnapshot)concurrentMap.get(livingEntity.getId());
         if (combatTargetSnapshot != null) {
            vec = combatTargetSnapshot.getTargetPosition();
            if (vec != null) {
               break label159;
            }
         }

         vec = livingEntity.position();
      }

      Vec3 vec2 = vec;
      boolean matched = MobHeadTextureUtil.matchesEntityAlt(livingEntity) && ((double)livingEntity.getHealth() <= 0.0 || INSTANCE.isLivingEntity(livingEntity) || INSTANCE.isLivingEntityDirect(livingEntity));
      boolean matched2 = !flag && BlackHoleTracker.INSTANCE.isReadyToCaptureInActiveBlackHole(livingEntity, combatTargetSnapshot != null ? combatTargetSnapshot.getLabel() : null);
      boolean matched3 = matched
         || matched2
         || INSTANCE.resolveLivingEntity(livingEntity) > 6000
         || flag && WorldUtils.horizontalDistance(vec2, MinecraftAccessor.getPlayer().position()) <= 50.0;
      if (matched3 && ((double)livingEntity.getHealth() <= 0.0 || livingEntity.deathTime > 0)) {
         FishingSpawnTracker.INSTANCE.setLivingEntity(livingEntity);
      }

      if (matched2) {
         String str;
         label116: {
            obj = FishingMacroFeature.INSTANCE;
            if (combatTargetSnapshot != null) {
               str = combatTargetSnapshot.getLabel();
               if (str != null) {
                  break label116;
               }
            }

            str = StringsKt.trim(NebulaRuntime.parseTextSecondary(livingEntity.getName().getString())).toString();
         }

         double value = MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity);
         float health = livingEntity.getHealth();
         String text = str;
         ((FishingMacroFeature)(obj)).setText("Ignoring Black Hole target " + text + " at " + health + "/" + value + " HP near Black Hole");
      }

      LivingEntity livingEntity2 = !matched3 || !matched && !flag ? null : INSTANCE.resolveLivingEntityNow(livingEntity);
      if (livingEntity2 != null) {
         list.add(livingEntity2);
      }

      if (matched && !livingEntity.isPassenger() && livingEntity2 == null) {
         int idx = intRef.element++;
      }

      if (matched3) {
         concurrentMap.remove(livingEntity.getId());
      }

      return matched3;
   }

   private void updateCreatureCombatSafe() {
      IntRef intRef = new IntRef();
      List list = new ArrayList();
      final kotlin.jvm.functions.Function1 captured4 = livingEntity -> SeaCreatureCombatManager.canIntRef(intRef, list, (LivingEntity) livingEntity);
      entries.removeIf(((java.util.function.Predicate) arg -> SeaCreatureCombatManager.dispatchHandlerCallbackSafe(captured4, arg)));
      Iterable iterable = list;

      for (Object item : iterable) {
         LivingEntity livingEntity2 = (LivingEntity)item;
         canSeaCreatureCombatManagerAlt(INSTANCE, livingEntity2, "next segment", null, 4, null);
      }

      if (intRef.element > 0) {
         FishingMacroFeature.INSTANCE.setFishingMacroNow(intRef.element);
      }

      this.updateCreatureCombat();
      this.handleCreatureCombat(entries.size());
   }

   public static final boolean dispatchHandlerCallbackNow(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public final boolean canLivingEntity(LivingEntity livingEntity, String str, boolean flag) {
      double value = MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity);
      double value2 = MobHeadTextureUtil.resolveDistanceForEntity(livingEntity);
      double value3 = Math.max((double)livingEntity.getHealth(), value);
      if (livingEntity.getFirstPassenger() instanceof RemotePlayer) {
         String text3 = str;
         if (str == null) {
            text3 = SeaCreatureNameParser.matchesText(livingEntity);
         }

         if (Objects.equals(text3, "Jawbus Follower")) {
            return false;
         }
      }

      if (!Objects.equals(livingEntity, MinecraftAccessor.getPlayer())
         && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity)
         && livingEntity.tickCount <= 6000
         && !PrimalFearHandlerFeature.INSTANCE.matchesEntity(livingEntity)
         && (!(livingEntity instanceof Villager) || value3 != 20.0)
         && (!(livingEntity instanceof WitherBoss) || value3 != 300.0)
         && (!(livingEntity instanceof Witch) || ((Witch)livingEntity).getId() > 500)
         && (!(livingEntity instanceof Cow) || ((Cow)livingEntity).getId() > 500)
         && (!(livingEntity instanceof Pig) || ((Pig)livingEntity).getId() > 600)
         && (!(livingEntity instanceof SnowGolem) || ((SnowGolem)livingEntity).getId() > 500)
         && (!(livingEntity instanceof RemotePlayer) || !MobHeadTextureUtil.matchesPlayerPrimary((Player)livingEntity))
         && (
            flag
               || !(livingEntity instanceof RemotePlayer)
               || ((RemotePlayer)livingEntity).getYRot() != 0.0F
               || ((RemotePlayer)livingEntity).getXRot() != 0.0F
               || livingEntity.yHeadRot != 0.0F
               || livingEntity.yBodyRot != 0.0F
               || livingEntity.onGround()
         )
         && (!(livingEntity instanceof MagmaCube) || !(value3 <= 20.0) || !((MagmaCube)livingEntity).isBaby() || !((MagmaCube)livingEntity).isInvisible())
         && (
            !(livingEntity instanceof MagmaCube)
               || value3 != 4.0
               || !((MagmaCube)livingEntity).isInvisible()
               || ((MagmaCube)livingEntity).getBbWidth() != 1.04F
               || ((MagmaCube)livingEntity).getBbHeight() != 1.04F
         )
         && !(livingEntity instanceof Bat)
         && !(livingEntity instanceof SkeletonHorse)
         && !this.isLivingEntityDirect(livingEntity)) {
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForEntity(livingEntity);
         int idx = 0;
         Iterator it = sequence.iterator();

         boolean matched;
         while (true) {
            if (!it.hasNext()) {
               matched = false;
               break;
            }

            Object obj = it.next();
            ArmorStand armorStand = (ArmorStand)obj;
            Iterable iterable = TRACKED_SET;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched = false;
            } else {
               Iterator it2 = iterable.iterator();

               while (true) {
                  if (!it2.hasNext()) {
                     matched = false;
                     break;
                  }

                  label604: {
                     Object item = it2.next();
                     String text4 = (String)item;
                     Component customName = armorStand.getCustomName();
                     if (customName != null) {
                        String text = customName.getString();
                        if (text != null) {
                           matched = text.startsWith(text4);
                           break label604;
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

            if (matched
               || Objects.equals(
                  MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null),
                  "ewogICJ0aW1lc3RhbXAiIDogMTYyMDEyMDEyODM2OCwKICAicHJvZmlsZUlkIiA6ICJmNDY0NTcxNDNkMTU0ZmEwOTkxNjBlNGJmNzI3ZGNiOSIsCiAgInByb2ZpbGVOYW1lIiA6ICJSZWxhcGFnbzA1IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2MxZWI2ZGY0NzM2YWUyNGRkMTJhM2QwMGY5MWU2ZTNhYTdhZGU2YmJlZmIwOTc4YWZlZjJmMGY5MjQ2MTAxOGYiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ=="
               )) {
               matched = true;
               break;
            }
         }

         if (!matched
            && !Objects.equals(
               MobHeadTextureUtil.resolveLabelForEntity(livingEntity, EquipmentSlot.MAINHAND),
               "ewogICJ0aW1lc3RhbXAiIDogMTY0MzUwNDM3MjI1NiwKICAicHJvZmlsZUlkIiA6ICI2MzMyMDgwZTY3YTI0Y2MxYjE3ZGJhNzZmM2MwMGYxZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJUZWFtSHlkcmEiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2IzMzI4ZDNlOWQ3MTA0MjAzMjI1NTViMTcyMzkzMDdmMTIyNzBhZGY4MWJmNjNhZmM1MGZhYTA0YjVjMDZlMSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9"
            )
            && !Objects.equals(
               MobHeadTextureUtil.resolveLabelForEntity(livingEntity, EquipmentSlot.MAINHAND),
               "ewogICJ0aW1lc3RhbXAiIDogMTYyMDEyMDEyODM2OCwKICAicHJvZmlsZUlkIiA6ICJmNDY0NTcxNDNkMTU0ZmEwOTkxNjBlNGJmNzI3ZGNiOSIsCiAgInByb2ZpbGVOYW1lIiA6ICJSZWxhcGFnbzA1IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2MxZWI2ZGY0NzM2YWUyNGRkMTJhM2QwMGY5MWU2ZTNhYTdhZGU2YmJlZmIwOTc4YWZlZjJmMGY5MjQ2MTAxOGYiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ=="
            )
            && (!(livingEntity instanceof ArmorStand) || !BlackHoleTracker.INSTANCE.isBlackHoleOrLinkedStand((ArmorStand)livingEntity))
            && !(value >= Float.MAX_VALUE)
            && (int)value != livingEntity.invulnerableTime) {
            if (SeaCreatureNameParser.canLivingEntity(livingEntity)) {
               return true;
            }

            if (livingEntity instanceof ArmorStand) {
               Iterable ENUM_ENTRIES = SeaCreatureCombatManager.GearSlotEntriesCache.ENUM_ENTRIES;
               idx = 0;
               if (ENUM_ENTRIES instanceof Collection && ((Collection)ENUM_ENTRIES).isEmpty()) {
                  matched = true;
               } else {
                  it = ENUM_ENTRIES.iterator();

                  matched = true;
                  while (it.hasNext()) {

                     Object item2 = it.next();
                     EquipmentSlot equipmentSlot = (EquipmentSlot)item2;
                     if (!livingEntity.getItemBySlot(equipmentSlot).isEmpty()) {
                        matched = false;
                        break;
                     }
                  }
               }

               if (matched || !livingEntity.getItemBySlot(EquipmentSlot.HEAD).isEmpty() || !livingEntity.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
                  return false;
               }

               label564: {
                  Component customName2 = ((ArmorStand)livingEntity).getCustomName();
                  if (customName2 != null) {
                     String text2 = customName2.getString();
                     if (text2 != null) {
                        CharSequence text5 = text2;
                        String[] strs = new String[]{"\u2764", "\u2727", "\u2588"};
                        matched = NebulaRuntime.valueWithDefaults(text5, strs, false, 2, null);
                        break label564;
                     }
                  }

                  matched = false;
               }

               if (matched) {
                  return false;
               }
            }

            PlayerTeam team = livingEntity.getTeam();
            if (livingEntity instanceof Creeper && ((Creeper)livingEntity).isPowered()
               || team == null
               || team.getNameTagVisibility() == Visibility.NEVER
               || team.getNameTagVisibility() == Visibility.HIDE_FOR_OTHER_TEAMS
                  && !Objects.equals(MinecraftAccessor.getPlayer().getTeam(), team)) {
               if (livingEntity instanceof Villager && value <= 6.0) {
                  String text6 = str;
                  if (str == null) {
                     text6 = SeaCreatureNameParser.matchesText(livingEntity);
                  }

                  if ((text6 != null) && (text6.endsWith(" Jerry"))) {
                     return JerryHandlerFeature.INSTANCE.getEnabled();
                  }
               }

               if (BlackHoleTracker.INSTANCE.isReadyToCaptureInActiveBlackHole(livingEntity, str)) {
                  int id = livingEntity.getId();
                  String text7 = str;
                  if (str == null) {
                     text7 = StringsKt.trim(NebulaRuntime.parseTextSecondary(livingEntity.getName().getString())).toString();
                  }

                  float health = livingEntity.getHealth();
                  String text8 = text7;
                  int index = id;
                  FishingMacroFeature.INSTANCE.setText(
                     "Ignoring entity " + index + " " + text8 + " at " + health + "/" + value + " (HP with Mayor: " + value2 + ") HP near Black Hole!"
                  );
                  return false;
               }

               if (livingEntity instanceof MagmaCube && ((MagmaCube)livingEntity).isInvisible() && !((MagmaCube)livingEntity).isBaby() && MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) <= 3500.0) {
                  return true;
               }

               if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)) {
                  return Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "South Reaches")
                     && livingEntity instanceof Strider
                     && !FishingEntityHelper.isSuffocatingInBlocksDefault(FishingEntityHelper.INSTANCE, livingEntity, 0.0, 2, null);
               }

               if (livingEntity instanceof RemotePlayer
                  && Objects.equals(((RemotePlayer)livingEntity).getName().getString(), "firemage")
                  && (int)((RemotePlayer)livingEntity).getHealth() == (int)value) {
                  return false;
               }
               if (switch (SkyBlockProfileTracker.INSTANCE.getEntry()) {
                  case TORRHUS_CANYON -> TorrhusCanyonTracersFeature.INSTANCE.formatText(livingEntity) != null;
                  case GALATEA -> MoongladeMarshTracersFeature.INSTANCE.formatText(livingEntity) != null || livingEntity instanceof Sniffer && ((Sniffer)livingEntity).getHealth() <= 1000001.0F;
                  case LOTUS_ATOLL -> LotusAtollTracersFeature.INSTANCE.formatText(livingEntity) != null
                  || livingEntity instanceof Frog && value2 == 5.0 && ((Frog)livingEntity).getScale() == 4.0F;
                  default -> false;
               }) {
                  return false;
               }

               if (livingEntity instanceof Drowned && ((Drowned)livingEntity).getVehicle() instanceof Strider) {
                  return false;
               }

               if (FishingMacroFeature.INSTANCE.getIgnoreTargetsInLava()
                  && livingEntity.tickCount > 4
                  && !FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM)
                  && FishingEntityHelper.INSTANCE.isAboveLava(livingEntity)
                  && FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.USING_WITHER_IMPACT) {
                  return false;
               }

               if (!FishingMacroFeature.INSTANCE.getAttackSquids()
                  && WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), livingEntity.position()) > 1.5
                  && (
                     FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL)
                        || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)
                        || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.BARN)
                  )
                  && this.canLivingEntity(livingEntity, str)) {
                  return false;
               }

               if (value <= (double)livingEntity.invulnerableTime && livingEntity.getDeltaMovement().distanceTo(Vec3.ZERO) < 0.1 && !livingEntity.isPassenger() && livingEntity.hurtTime == 0) {
                  return false;
               }

               if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.BACKWATER_BAYOU) {
                  idx = livingEntity.blockPosition().getX();
                  if ((65 <= idx) && (idx < 68)) {
                     idx = livingEntity.blockPosition().getY();
                     if ((80 <= idx) && (idx < 84)) {
                        idx = livingEntity.blockPosition().getZ();
                        if ((2 <= idx) && (idx < 5)) {
                           return false;
                        }
                     }
                  }
               }

               return true;
            }

            return false;
         }
      }

      return false;
   }

   public final boolean canLivingEntitySafe(LivingEntity livingEntity) {
      if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity) && !this.isLivingEntity(livingEntity) && !this.hasLivingEntity(livingEntity)) {
         SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot = (SeaCreatureCombatManager.CombatTargetSnapshot)concurrentMap.get(livingEntity.getId());
         if (!BlackHoleTracker.INSTANCE.isReadyToCaptureInActiveBlackHole(livingEntity, combatTargetSnapshot != null ? combatTargetSnapshot.getLabel() : null)) {
            return true;
         }
      }

      return false;
   }

   public static final boolean dispatchHandlerCallbackSafe(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public final boolean canLivingEntityDirect(LivingEntity livingEntity) {
      String[] strs = new String[]{"FLAMING_FLAY", "SOUL_WHIP"};
      if (SkyBlockMenuHelper.INSTANCE.resolveCount(strs) == null) {
         return false;
      } else {
         double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), livingEntity.position());
         return livingEntity instanceof Strider && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity) && !this.isLivingEntity(livingEntity) && horizDist > 3.5;
      }
   }

   public static void handleSeaCreatureCombatManager(SeaCreatureCombatManager seaCreatureCombatManager, boolean flag, boolean flag2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      if ((idx & 2) != 0) {
         flag2 = false;
      }

      seaCreatureCombatManager.handleCreatureCombat(flag, flag2);
   }

   public static final boolean canLivingEntityAlt(int idx, LivingEntity livingEntity) {
      return !canSeaCreatureCombatManager(INSTANCE, livingEntity, null, 2, null)
         && livingEntity.tickCount >= idx
         && canSeaCreatureCombatManager(INSTANCE, livingEntity, null, false, 6, null)
         && !INSTANCE.isLivingEntityNow(livingEntity);
   }

   private LivingEntity resolveLivingEntityNow(LivingEntity livingEntity2) {
      Object combatTargetSnapshot = concurrentMap.get(livingEntity2.getId());
      if (combatTargetSnapshot == null) {
         return null;
      } else {
         SeaCreatureCombatManager.CombatTargetSnapshot combatTargetSnapshot2 = ((SeaCreatureCombatManager.CombatTargetSnapshot) combatTargetSnapshot);
         String label = combatTargetSnapshot2.getLabel();
         if (label == null) {
            return null;
         } else {
            String str = label;
            int idx = this.resolveLivingEntity(livingEntity2);
            Vec3 targetPosition = combatTargetSnapshot2.getTargetPosition();
            double value = 8.0;
            AABB bounds = new AABB(
               targetPosition.x - value - (double)1,
               targetPosition.y - value - (double)1,
               targetPosition.z - value - (double)1,
               targetPosition.x + value + (double)1,
               targetPosition.y + value + (double)1,
               targetPosition.z + value + (double)1
            );
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(
               SequencesKt.filter(SequencesKt.filter(sequence, SeaCreatureCombatManager.CurrentLivingEntityFilter.INSTANCE), new SeaCreatureCombatManager.ConditionPredicate(targetPosition, value)),
               ((kotlin.jvm.functions.Function1) livingEntity -> SeaCreatureCombatManager.matchesLivingEntity(livingEntity2, idx, str, (LivingEntity) livingEntity))
            );
            Iterator it = sequence2.iterator();
            if (!it.hasNext()) {
               combatTargetSnapshot = null;
            } else {
               Object obj = it.next();
               if (!it.hasNext()) {
                  combatTargetSnapshot = obj;
               } else {
                  LivingEntity livingEntity3 = (LivingEntity)obj;
                  double distance = livingEntity3.position().distanceTo(combatTargetSnapshot2.getTargetPosition());

                  do {
                     Object item = it.next();
                     LivingEntity livingEntity4 = (LivingEntity)item;
                     double distance2 = livingEntity4.position().distanceTo(combatTargetSnapshot2.getTargetPosition());
                     if (Double.compare(distance, distance2) > 0) {
                        obj = item;
                        distance = distance2;
                     }
                  } while (it.hasNext());

                  combatTargetSnapshot = obj;
               }
            }

            return (LivingEntity)(combatTargetSnapshot);
         }
      }
   }

   public final void handleLivingEntity(LivingEntity livingEntity, long longVal) {
      handleSeaCreatureCombatManager(this, livingEntity, null, 0, KotlinStdlib.instantPlus(System.INSTANCE.now(), longVal), false, 2, null);
      FishingMacroFeature.INSTANCE.setText("Ignoring target " + livingEntity + " for " + KotlinStdlib.durationToString(longVal));
   }

   public static boolean canSeaCreatureCombatManagerAlt(SeaCreatureCombatManager seaCreatureCombatManager, LivingEntity livingEntity, String str, String str2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         str2 = null;
      }

      return seaCreatureCombatManager.isLivingEntity(livingEntity, str, str2);
   }

   public static final class LivingEntityFilter implements Function1 {
      public static final SeaCreatureCombatManager.LivingEntityFilter INSTANCE = new SeaCreatureCombatManager.LivingEntityFilter();

      public final Boolean canEntityFilter(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canEntityFilter(obj);
      }
   }

   public static final class StriderFilter implements Function1 {
      public static final SeaCreatureCombatManager.StriderFilter INSTANCE = new SeaCreatureCombatManager.StriderFilter();

      public final Boolean canStriderFilter(Object obj) {
         return obj instanceof Strider;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStriderFilter(obj);
      }
   }

   public static final class GearSlotEntriesCache {
      public static final EnumEntries ENUM_ENTRIES = EnumEntriesKt.enumEntries(EquipmentSlot.values());
   }

   public static final class ActiveLivingEntityFilter implements Function1 {
      public static final SeaCreatureCombatManager.ActiveLivingEntityFilter INSTANCE = new SeaCreatureCombatManager.ActiveLivingEntityFilter();

      public final Boolean canEntityFilter(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canEntityFilter(obj);
      }
   }

   public static final class CurrentLivingEntityFilter implements Function1 {
      public static final SeaCreatureCombatManager.CurrentLivingEntityFilter INSTANCE = new SeaCreatureCombatManager.CurrentLivingEntityFilter();

      public final Boolean canEntityFilter(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canEntityFilter(obj);
      }
   }

   

   public static final class RemotePlayerFilter implements Function1 {
      public final Vec3 targetPosition;
      public final double threshold;

      public RemotePlayerFilter(Vec3 targetPosition2, double threshold2) {
         this.targetPosition = targetPosition2;
         this.threshold = threshold2;
      }

      public final Boolean computeEntity(Entity entity) {
         return entity.position().distanceTo(this.targetPosition) < this.threshold;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeEntity((Entity)obj);
      }
   }

   public static final class ActiveRemotePlayerFilter implements Function1 {
      public static final SeaCreatureCombatManager.ActiveRemotePlayerFilter INSTANCE = new SeaCreatureCombatManager.ActiveRemotePlayerFilter();

      public final Boolean canPlayerFilter(Object obj) {
         return obj instanceof RemotePlayer;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canPlayerFilter(obj);
      }
   }

   public static final class ConditionPredicate implements Function1 {
      public final Vec3 targetPosition;
      public final double threshold;

      public ConditionPredicate(Vec3 targetPosition2, double threshold2) {
         this.targetPosition = targetPosition2;
         this.threshold = threshold2;
      }

      public final Boolean computeEntity(Entity entity) {
         return entity.position().distanceTo(this.targetPosition) < this.threshold;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeEntity((Entity)obj);
      }
   }

   public static final class CombatTargetSnapshot {
      public Vec3 targetPosition;
      public int counter;
      public long lastTimestamp;
      public String label;
      public int activeCounter;
      public Instant lastTriggeredAt;

      public final void setLabel(String label2) {
         this.label = label2;
      }

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public final Vec3 getTargetPosition() {
         return this.targetPosition;
      }

      public final void setTargetPosition(Vec3 targetPosition2) {
         this.targetPosition = targetPosition2;
      }

      public final int getCounter() {
         return this.counter;
      }

      public final void setActiveCounter(int activeCounter2) {
         this.activeCounter = activeCounter2;
      }

      public final Instant getLastTriggeredAt() {
         return this.lastTriggeredAt;
      }

      public final String getLabel() {
         return this.label;
      }

      public CombatTargetSnapshot(Vec3 targetPosition2, int counter2, long lastTimestamp2, String label2, int activeCounter2, Instant lastTriggeredAt2) {
         this.targetPosition = targetPosition2;
         this.counter = counter2;
         this.lastTimestamp = lastTimestamp2;
         this.label = label2;
         this.activeCounter = activeCounter2;
         this.lastTriggeredAt = lastTriggeredAt2;
      }

      public CombatTargetSnapshot(Vec3 vec, int idx, long longVal, String str, int index, Instant instant, int offset, DefaultConstructorMarker defaultMarker) {
         if ((offset & 16) != 0) {
            index = 0;
         }

         if ((offset & 32) != 0) {
            instant = null;
         }

         this(vec, idx, longVal, str, index, instant);
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public final void setLastTriggeredAt(Instant lastTriggeredAt2) {
         this.lastTriggeredAt = lastTriggeredAt2;
      }

      public final void setCounter(int counter2) {
         this.counter = counter2;
      }

      public final void setLastTimestamp(long lastTimestamp2) {
         this.lastTimestamp = lastTimestamp2;
      }
   
      public CombatTargetSnapshot(Vec3 vec, int idx, long longVal, String str) {
         this(vec, idx, longVal, str, 0, (kotlin.time.Instant) null, 48, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}


}
