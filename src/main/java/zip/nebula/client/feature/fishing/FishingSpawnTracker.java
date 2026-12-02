package zip.nebula.client.feature.fishing;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket.AttributeSnapshot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.PacketEvents.PostPacketProcessEvent;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.fishing.mechanics.SeaCreatureNameParser;
import zip.nebula.client.feature.fishing.tasks.BlackHoleTracker;
import zip.nebula.client.feature.fishing.tasks.FishingFlarePlacerTask;
public final class FishingSpawnTracker {
   public static final FishingSpawnTracker INSTANCE = new FishingSpawnTracker();
   public static final Map ENTRIES_BY_KEY = new LinkedHashMap();
   public static final Map ACTIVE_ENTRIES_BY_KEY = new LinkedHashMap();
   public static final List ITEMS = new ArrayList();
   public static final Set TRACKED_SET = new LinkedHashSet();
   public static int selectedIndex = -1;
   public static boolean active;

   @Subscribe
   public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
      if (Objects.equals(stopped.getMacro(), FishingMacroFeature.INSTANCE)) {
         this.resetFishingSpawn();
      }
   }

   public final void setFishingSpawn(int idx) {
      if (selectedIndex != idx) {
         final kotlin.jvm.functions.Function1 captured1 = entry -> FishingSpawnTracker.canEntry((java.util.Map.Entry) entry);
         ENTRIES_BY_KEY.entrySet().removeIf(((java.util.function.Predicate) arg -> FishingSpawnTracker.dispatchHandlerCallback(captured1, arg)));
         selectedIndex = idx;
         active = false;
      }
   }

   public static final boolean matchesEntry(Entry entry) {
      return TRACKED_SET.contains(entry.getKey())
         || !MobHeadTextureUtil.matchesEntityAlt(((FishingSpawnTracker.PendingSpawn)entry.getValue()).getEntity())
         || !((FishingSpawnTracker.PendingSpawn)entry.getValue()).isFromLocalReel() && ((FishingSpawnTracker.PendingSpawn)entry.getValue()).getEntity().tickCount > 10;
   }

   public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean dispatchHandlerCallbackNow(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   private void updateFishingSpawn() {

      for (FishingSpawnTracker.PendingSpawn pendingSpawn : ((Iterable<FishingSpawnTracker.PendingSpawn>)(CollectionsKt.toList(ENTRIES_BY_KEY.values())))) {
         boolean flag = SeaCreatureNameParser.canLivingEntity(pendingSpawn.getEntity()) ? pendingSpawn.getAttributePackets() > 0 : pendingSpawn.getAttributePackets() >= 2;
         if (!pendingSpawn.isFromLocalReel() && MobHeadTextureUtil.matchesEntityAlt(pendingSpawn.getEntity()) && this.resolvePendingSpawn(pendingSpawn) == null && flag) {
            String str = SeaCreatureNameParser.matchesText(pendingSpawn.getEntity());
            if (str == null) {
               str = HypixelMobTracker.INSTANCE.getMobName(pendingSpawn.getEntity());
               if (str == null) {
                  continue;
               }
            }

            String text = str;
            int idx = ArraysKt.indexOf(FishingMacroFeature.INSTANCE.getTEXT_ARRAY(), text);
            if (Objects.equals(text, "Vanquisher")
               && pendingSpawn.getEntity() instanceof WitherBoss
               && !CooldownTimer.hasElapsedWithDefaults(SeaCreatureCombatManager.INSTANCE.getCooldownTimer(), false, 1, null)
               && SeaCreatureCombatManager.canSeaCreatureCombatManager(SeaCreatureCombatManager.INSTANCE, pendingSpawn.getEntity(), text, false, 4, null)
               && SeaCreatureCombatManager.INSTANCE.isLivingEntity(pendingSpawn.getEntity(), "Vanquisher spawned", text)) {
               SeaCreatureCombatManager.INSTANCE.getCooldownTimer().rewindByDuration(KotlinStdlib.durationZero());
               FishingMacroFeature.INSTANCE.matchesText("Vanquisher", FishingMacroFeature.INSTANCE.getWardrobeSlotVanquisher().intValue());
               if (!FishingFlarePlacerTask.INSTANCE.isRunning()) {
                  this.updateFishingSpawnSafe();
               }
            } else if (pendingSpawn.getEntity() instanceof Villager
               && MobHeadTextureUtil.resolveDistanceForEntityPrimary(pendingSpawn.getEntity()) <= 6.0
               && text.endsWith(" Jerry")
               && SeaCreatureCombatManager.canSeaCreatureCombatManager(SeaCreatureCombatManager.INSTANCE, pendingSpawn.getEntity(), text, false, 4, null)
               && SeaCreatureCombatManager.INSTANCE.isLivingEntity(pendingSpawn.getEntity(), "Jerry spawned", text)) {
               this.updateFishingSpawnSafe();
            } else if (idx != -1
               && ArraysKt.contains(FishingMacroFeature.INSTANCE.getForceAttackSeaCreatures(), idx)
               && SeaCreatureCombatManager.canSeaCreatureCombatManager(SeaCreatureCombatManager.INSTANCE, pendingSpawn.getEntity(), text, false, 4, null)) {
               SeaCreatureCombatManager.INSTANCE.isLivingEntity(pendingSpawn.getEntity(), "force attack sea creature", text);
               if (FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.ATTACKING) {
                  FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
               }
            } else if (Objects.equals(text, "Jawbus Follower")
               && SeaCreatureCombatManager.canSeaCreatureCombatManager(SeaCreatureCombatManager.INSTANCE, pendingSpawn.getEntity(), text, false, 4, null)
               && SeaCreatureCombatManager.INSTANCE.isCreatureCombat()) {
               SeaCreatureCombatManager.INSTANCE.isLivingEntity(pendingSpawn.getEntity(), "Jawbus Follower spawned", text);
               SeaCreatureCombatManager.INSTANCE.recordLivingEntity(pendingSpawn.getEntity());
            }

            ENTRIES_BY_KEY.remove(pendingSpawn.getEntity().getId());
         }
      }
   }

   private void updateFishingSpawnNow() {
      Iterable iterable = ITEMS;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         FishingSpawnTracker.PendingCocoon pendingCocoon = (FishingSpawnTracker.PendingCocoon)item;
         if (pendingCocoon.getPosition() == null) {
            list.add(item);
         }
      }

      for (FishingSpawnTracker.PendingCocoon pendingCocoon2 : ((Iterable<FishingSpawnTracker.PendingCocoon>)((List)list))) {
         List list2;
         label56: {
            for (Vec3 vec : ((Iterable<Vec3>)(pendingCocoon2.getTargetPositions()))) {
               Sequence sequence = SequencesKt.map(CollectionsKt.asSequence(ENTRIES_BY_KEY.values()), ((kotlin.jvm.functions.Function1) pendingSpawn -> FishingSpawnTracker.resolveLivingEntity((FishingSpawnTracker.PendingSpawn) pendingSpawn)));
               sequence = SequencesKt.filter(SequencesKt.filter(sequence, FishingSpawnTracker.ArmorStandFilter.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> FishingSpawnTracker.canPosition(vec, (ArmorStand) armorStand)));
               List list3 = SequencesKt.toList(SequencesKt.take(SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         ArmorStand cmpArmorStand = (ArmorStand)_cmpA1;
         Comparable cmpComparable = cmpArmorStand.position().distanceTo((vec));
         cmpArmorStand = (ArmorStand)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpArmorStand.position().distanceTo((vec)));
      })), 3));
               List list4 = list3.size() == 3 ? list3 : null;
               if (list4 != null) {
                  list2 = list4;
                  break label56;
               }
            }

            list2 = null;
         }

         if (list2 != null) {
            List list5 = list2;
            Iterable iterable2 = list5;
            double value = 0.0;

            for (Object item2 : iterable2) {
               ArmorStand armorStand2 = (ArmorStand)item2;
               double x = armorStand2.getX();
               value += x;
            }

            double value2 = value / (double)3;
            iterable2 = list5;
            double value3 = value2;
            double value4 = 0.0;

            for (Object item3 : iterable2) {
               ArmorStand armorStand3 = (ArmorStand)item3;
               double y = armorStand3.getY();
               value4 += y;
            }

            double value5 = value4 / (double)3;
            iterable2 = list5;
            double value6 = value5;
            double value7 = 0.0;

            for (Object item4 : iterable2) {
               ArmorStand armorStand4 = (ArmorStand)item4;
               double z = armorStand4.getZ();
               value7 += z;
            }

            double value8 = value7 / (double)3;
            pendingCocoon2.setPosition(new Vec3(value3, value6, value8));
            iterable2 = list5;

            for (Object item5 : iterable2) {
               ArmorStand armorStand5 = (ArmorStand)item5;
               ENTRIES_BY_KEY.remove(armorStand5.getId());
            }

            FishingMacroFeature.INSTANCE.setText("Matched cocoon for " + pendingCocoon2.getMobName() + " at " + pendingCocoon2.getPosition());
         }
      }
   }

   private void updateFishingSpawnSafe() {
      switch (FishingMacroFeature.INSTANCE.getMacroState()) {
         case POSITION_CENTER:
         case STARTING:
         case AWAITING:
         case WAITING_FOR_ENTITY:
            FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
      }
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      switch ((Object) (packet)) {
         case ClientboundEntityEventPacket _ -> {
      if (!MacroLifecycleManager.INSTANCE.hasState()
               || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
               || FishingMacroFeature.INSTANCE.isPaused()) {
               return;
            }
      if (((ClientboundEntityEventPacket)packet).getEventId() == 3) {
               Entity entity = ((ClientboundEntityEventPacket)packet).getEntity(MinecraftAccessor.getLevel());
               LivingEntity livingEntity = entity instanceof LivingEntity ? (LivingEntity)entity : null;
               if (entity instanceof LivingEntity) {
                  LivingEntity livingEntity2 = livingEntity;
                  INSTANCE.setLivingEntity(livingEntity2);
               }
            }
         }
         case ClientboundSetEntityDataPacket _ -> {
      if (!MacroLifecycleManager.INSTANCE.hasState()
               || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
               || FishingMacroFeature.INSTANCE.isPaused()) {
               return;
            }
      ClientLevel level = MinecraftAccessor.getLevel();
      Entity entity2 = level != null ? level.getEntity(((ClientboundSetEntityDataPacket)packet).id()) : null;
      LivingEntity livingEntity3 = entity2 instanceof LivingEntity ? (LivingEntity)entity2 : null;
      if (entity2 instanceof LivingEntity) {
               LivingEntity livingEntity4 = livingEntity3;
               INSTANCE.setLivingEntity(livingEntity4);
            }
         }
         case ClientboundUpdateAttributesPacket _ -> {
      FishingSpawnTracker.PendingSpawn pendingSpawn = (FishingSpawnTracker.PendingSpawn)ENTRIES_BY_KEY.get(((ClientboundUpdateAttributesPacket)packet).getEntityId());
      if (pendingSpawn == null) {
               return;
            }
      FishingSpawnTracker.PendingSpawn pendingSpawn2 = pendingSpawn;
      if (MobHeadTextureUtil.matchesEntityAlt(pendingSpawn2.getEntity())) {
               Iterable values = ((ClientboundUpdateAttributesPacket)packet).getValues();
               boolean flag;
               if (values instanceof Collection && ((Collection)values).isEmpty()) {
                  flag = false;
               } else {
                  Iterator it = values.iterator();

                  flag = false;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     AttributeSnapshot attributeSnapshot = (AttributeSnapshot)obj;
                     if (Objects.equals(attributeSnapshot.attribute(), Attributes.MAX_HEALTH)) {
                        flag = true;
                        break;
                     }
                  }
               }

               if (flag) {
                  int attributePackets = pendingSpawn2.getAttributePackets();
                  pendingSpawn2.setAttributePackets(attributePackets + 1);
               }
            }
         }
         case ClientboundRemoveEntitiesPacket _ -> {
      if (!MacroLifecycleManager.INSTANCE.hasState() || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)) {
               return;
            }
      if (((ClientboundRemoveEntitiesPacket)packet).getEntityIds().contains(selectedIndex)) {
               active = true;
            }
      TRACKED_SET.addAll(((ClientboundRemoveEntitiesPacket)packet).getEntityIds());
         }
         case null, default -> {}
      }
   }

   @Subscribe
   public final void onPostPacketProcessEvent(PostPacketProcessEvent postPacketProcessEvent) {
      if (MacroLifecycleManager.INSTANCE.hasState()
         && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
         && !FishingMacroFeature.INSTANCE.isPaused()
         && !FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.TROPHY)) {
         final kotlin.jvm.functions.Function1 captured2 = splitParent -> FishingSpawnTracker.canSplitParent((FishingSpawnTracker.SplitParent) splitParent);
         ACTIVE_ENTRIES_BY_KEY.values().removeIf(((java.util.function.Predicate) arg -> FishingSpawnTracker.dispatchHandlerCallbackNow(captured2, arg)));
         final kotlin.jvm.functions.Function1 captured3 = pendingCocoon -> FishingSpawnTracker.canPendingCocoon((FishingSpawnTracker.PendingCocoon) pendingCocoon);
         ITEMS.removeIf(((java.util.function.Predicate) arg -> FishingSpawnTracker.dispatchHandlerCallbackDirect(captured3, arg)));
         this.updateFishingSpawnNow();
         this.updateFishingSpawnFast();
         this.updateFishingSpawnDirect();
         this.updateFishingSpawnCached();
         this.updateFishingSpawn();
         if (!TRACKED_SET.isEmpty()) {
            SeaCreatureCombatManager.INSTANCE.setTrackedSet(TRACKED_SET);
         }

         final kotlin.jvm.functions.Function1 captured4 = entry -> FishingSpawnTracker.matchesEntry((java.util.Map.Entry) entry);
         ENTRIES_BY_KEY.entrySet().removeIf(((java.util.function.Predicate) arg -> FishingSpawnTracker.dispatchHandlerCallbackSafe(captured4, arg)));
         TRACKED_SET.clear();
      } else {
         if (MacroLifecycleManager.INSTANCE.hasState()
            && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
            && !TRACKED_SET.isEmpty()) {
            SeaCreatureCombatManager.INSTANCE.setTrackedSet(TRACKED_SET);
         }

         this.resetFishingSpawn();
      }
   }

   public static final boolean canSplitParent(FishingSpawnTracker.SplitParent splitParent) {
      return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), splitParent.getDiedAt()), DurationKt.toDuration(1, DurationUnit.SECONDS))
         > 0;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (MacroLifecycleManager.INSTANCE.hasState()
         && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
         && !FishingMacroFeature.INSTANCE.isPaused()) {
         MatchResult match = new Regex("CAUGHT! You cocooned an? (.+)!")
            .matchEntire(StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString());
         if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
               String str = (String)groups.get(1);
               if (str != null) {
                  String text = str;
                  Iterable items = SeaCreatureCombatManager.INSTANCE.getItems();
                  Collection list = new ArrayList();

                  for (Object item : items) {
                     LivingEntity livingEntity = (LivingEntity)item;
                     if (Objects.equals(SeaCreatureCombatManager.INSTANCE.formatText(livingEntity), text)) {
                        list.add(item);
                     }
                  }

                  items = (List)list;
                  list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));

                  for (Object item2 : items) {
                     LivingEntity livingEntity2 = (LivingEntity)item2;
                     list.add(livingEntity2.position());
                  }

                  List list2 = (List)list;
                  if (!list2.isEmpty()) {
                     ITEMS.add(new FishingSpawnTracker.PendingCocoon(text, list2, System.INSTANCE.now()));
                  }

                  return;
               }
            }
         }
      }
   }

   private void updateFishingSpawnDirect() {
      Iterable values = ENTRIES_BY_KEY.values();
      Collection list = new ArrayList();

      for (Object item : values) {
         FishingSpawnTracker.PendingSpawn pendingSpawn = (FishingSpawnTracker.PendingSpawn)item;
         Pair pair;
         if (pendingSpawn.getEntity() instanceof AbstractCubeMob && !pendingSpawn.isFromLocalReel()) {
            Integer intVal = INSTANCE.resolvePendingSpawn(pendingSpawn);
            boolean isLivingEntity = SeaCreatureCombatManager.INSTANCE.isLivingEntity(pendingSpawn.getEntity());
            String str = SeaCreatureNameParser.matchesText(pendingSpawn.getEntity());
            boolean flag = SeaCreatureCombatManager.canSeaCreatureCombatManager(SeaCreatureCombatManager.INSTANCE, pendingSpawn.getEntity(), str, false, 4, null);
            int id = ((AbstractCubeMob)pendingSpawn.getEntity()).getId();
            boolean matched = intVal != null;
            boolean matched2 = MobHeadTextureUtil.matchesEntityAlt(pendingSpawn.getEntity());
            int attributePackets = pendingSpawn.getAttributePackets();
            boolean matched3 = matched;
            int idx = id;
            FishingMacroFeature.INSTANCE.setText(
               "split " + idx + " split=" + matched3 + " parent=" + intVal + " attrs=" + attributePackets + " exists=" + matched2 + " invisible=" + isLivingEntity + " valid=" + flag
            );
            pair = intVal != null && pendingSpawn.getAttributePackets() >= 2 && MobHeadTextureUtil.matchesEntityAlt(pendingSpawn.getEntity()) && !isLivingEntity
               ? (flag ? TuplesKt.to(pendingSpawn, str) : null)
               : null;
         } else {
            pair = null;
         }

         if (pair != null) {
            Pair pair2 = pair;
            list.add(pair2);
         }
      }

      for (Pair pair3 : ((Iterable<kotlin.Pair>)((List)list))) {
         FishingSpawnTracker.PendingSpawn pendingSpawn2 = (FishingSpawnTracker.PendingSpawn)pair3.component1();
         String text = (String)pair3.component2();
         ENTRIES_BY_KEY.remove(pendingSpawn2.getEntity().getId());
         if (SeaCreatureCombatManager.INSTANCE.isLivingEntity(pendingSpawn2.getEntity(), "direct split spawn", text)) {
            switch (FishingMacroFeature.INSTANCE.getMacroState()) {
               case POSITION_CENTER:
               case STARTING:
               case AWAITING:
                  FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
            }
         }
      }
   }

   public final void setLivingEntity(LivingEntity livingEntity) {
      if (livingEntity instanceof AbstractCubeMob
         && (!(((AbstractCubeMob)livingEntity).getHealth() > 0.0F) || livingEntity.deathTime != 0)
         && MacroLifecycleManager.INSTANCE.hasState()
         && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
         && !FishingMacroFeature.INSTANCE.isPaused()) {
         Iterable items = SeaCreatureCombatManager.INSTANCE.getItems();
         boolean flag;
         if (items instanceof Collection && ((Collection)items).isEmpty()) {
            flag = true;
         } else {
            label64: {
               for (Object item : items) {
                  LivingEntity livingEntity2 = (LivingEntity)item;
                  if (livingEntity2 == livingEntity) {
                     flag = false;
                     break label64;
                  }
               }

               flag = true;
            }
         }

         if (!flag) {
            ACTIVE_ENTRIES_BY_KEY.putIfAbsent(
               ((AbstractCubeMob)livingEntity).getId(),
               new FishingSpawnTracker.SplitParent(livingEntity.getClass(), ((AbstractCubeMob)livingEntity).getSize(), livingEntity.position(), System.INSTANCE.now())
            );
            return;
         }
      }
   }

   public static final boolean canPendingCocoon(FishingSpawnTracker.PendingCocoon pendingCocoon) {
      return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), pendingCocoon.getCreatedAt()), DurationKt.toDuration(15, DurationUnit.SECONDS))
         > 0;
   }

   public static final LivingEntity resolveLivingEntity(FishingSpawnTracker.PendingSpawn pendingSpawn) {
      return pendingSpawn.getEntity();
   }

   private Integer resolvePendingSpawn(FishingSpawnTracker.PendingSpawn pendingSpawn) {
      LivingEntity entity = pendingSpawn.getEntity();
      AbstractCubeMob abstractCubeMob = entity instanceof AbstractCubeMob ? (AbstractCubeMob)entity : null;
      if (!(entity instanceof AbstractCubeMob)) {
         return null;
      } else {
         AbstractCubeMob abstractCubeMob2 = abstractCubeMob;
         if (!pendingSpawn.isFromLocalReel() && pendingSpawn.getAttributePackets() >= 2) {
            Iterable entries = ACTIVE_ENTRIES_BY_KEY.entrySet();
            Iterator it = entries.iterator();

            abstractCubeMob = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  Entry entry = (Entry)obj;
                  if (!((FishingSpawnTracker.SplitParent)entry.getValue()).computeClass(abstractCubeMob2.getClass(), abstractCubeMob2.getSize(), pendingSpawn.getPosition(), pendingSpawn.getCreatedAt())) {
                     continue;
                  }

                  abstractCubeMob = (AbstractCubeMob)obj;
                  break;
               }

            return (Entry)abstractCubeMob != null ? (Integer)((Entry)abstractCubeMob).getKey() : null;
         } else {
            return null;
         }
      }
   }

private void updateFishingSpawnFast() {
      Iterable iterable = ITEMS;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         FishingSpawnTracker.PendingCocoon pendingCocoon = (FishingSpawnTracker.PendingCocoon)item;
         if (pendingCocoon.getPosition() != null) {
            list.add(item);
         }
      }

      for (FishingSpawnTracker.PendingCocoon pendingCocoon2 : ((Iterable<FishingSpawnTracker.PendingCocoon>)(CollectionsKt.toList((List)list)))) {
         Vec3 position = pendingCocoon2.getPosition();
         List list2 = CollectionsKt.toList(ENTRIES_BY_KEY.values());
         Iterable iterable2 = list2;
         Iterator it = iterable2.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item2 = it.next();
            FishingSpawnTracker.PendingSpawn pendingSpawn = (FishingSpawnTracker.PendingSpawn)item2;
            if (WorldUtils.horizontalDistance(pendingSpawn.getEntity().position(), position) <= 2.0
               && Math.abs(pendingSpawn.getEntity().getY() - position.y) <= 3.0
               && Objects.equals(SeaCreatureNameParser.matchesText(pendingSpawn.getEntity()), pendingCocoon2.getMobName())
               && INSTANCE.checkFishingSpawnNative(pendingSpawn, list2, pendingCocoon2.getMobName())) {
               obj = item2;
               break;
            }
         }

         obj = obj;
         if ((FishingSpawnTracker.PendingSpawn)obj != null) {
            FishingSpawnTracker.PendingSpawn pendingSpawn2 = (FishingSpawnTracker.PendingSpawn)obj;
            ENTRIES_BY_KEY.remove(pendingSpawn2.getEntity().getId());
            ITEMS.remove(pendingCocoon2);
            if (SeaCreatureCombatManager.INSTANCE.isLivingEntity(pendingSpawn2.getEntity(), "cocoon respawn", pendingCocoon2.getMobName())
               && (
                  FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL)
                     || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)
               )
               && FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.ATTACKING
               && FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.CHANGING_ARMOR) {
               FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
            }
         }
      }
   }

   public static final boolean dispatchHandlerCallbackSafe(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean canPosition(Vec3 vec, ArmorStand armorStand) {
      return MobHeadTextureUtil.matchesEntityAlt(armorStand)
         && Objects.equals(
            MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null),
            "eyJ0aW1lc3RhbXAiOjE1ODMxMjMyODkwNTMsInByb2ZpbGVJZCI6IjkxZjA0ZmU5MGYzNjQzYjU4ZjIwZTMzNzVmODZkMzllIiwicHJvZmlsZU5hbWUiOiJTdG9ybVN0b3JteSIsInNpZ25hdHVyZVJlcXVpcmVkIjp0cnVlLCJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNlYjBlZDhmYzIyNzJiM2QzZDgyMDY3NmQ1MmEzOGU3YjJlOGRhOGM2ODdhMjMzZTBkYWJhYTE2YzBlOTZkZiJ9fX0="
         )
         && Math.abs(armorStand.getX() - vec.x) <= 2.0
         && Math.abs(armorStand.getY() - vec.y) <= 5.0
         && Math.abs(armorStand.getZ() - vec.z) <= 2.0;
   }

   public final void resetFishingSpawn() {
      ENTRIES_BY_KEY.clear();
      ACTIVE_ENTRIES_BY_KEY.clear();
      ITEMS.clear();
      TRACKED_SET.clear();
      selectedIndex = -1;
      active = false;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (active
         || selectedIndex != -1
            && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), FishingMacroFeature.INSTANCE.getCurrentLastTriggeredAt()), DurationKt.toDuration(3, DurationUnit.SECONDS))
               > 0) {
         selectedIndex = -1;
         active = false;
      }
   }

   private final boolean checkFishingSpawnNative(FishingSpawnTracker.PendingSpawn pendingSpawn, List list, String str) {
      LivingEntity entity = pendingSpawn.getEntity();
      if (!MobHeadTextureUtil.matchesEntity(entity)) {
         return false;
      }
      double minHp = FishingMacroFeature.INSTANCE.getDontAttackMobsWithLowerHP().doubleValue();
      List readyStands;
      if (SeaCreatureNameParser.canLivingEntity(entity)) {
         List nearbyNonStands = new ArrayList();
         for (Object item : list) {
            FishingSpawnTracker.PendingSpawn p = (FishingSpawnTracker.PendingSpawn) item;
            if (!(p.getEntity() instanceof ArmorStand)
               && !(MobHeadTextureUtil.resolveDistanceForEntityPrimary(p.getEntity()) >= 3.4028234663852886E38)
               && WorldUtils.horizontalDistance(p.getPosition(), pendingSpawn.getPosition()) <= 0.1) {
               nearbyNonStands.add(p);
            }
         }
         readyStands = new ArrayList();
         for (Object item : nearbyNonStands) {
            FishingSpawnTracker.PendingSpawn p = (FishingSpawnTracker.PendingSpawn) item;
            if (p.getAttributePackets() >= 2) {
               readyStands.add(p);
            }
         }
         if (pendingSpawn.getAttributePackets() == 0) {
            return false;
         }
         double selfHp = MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity);
         if (minHp > selfHp) {
            if (readyStands.isEmpty()) {
               return false;
            }
            for (Object item : nearbyNonStands) {
               if (((FishingSpawnTracker.PendingSpawn) item).getAttributePackets() < 2) {
                  return false;
               }
            }
         }
      } else {
         if (entity instanceof ArmorStand
            || pendingSpawn.getAttributePackets() < 2
            || MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity) > 3.4028234663852886E38) {
            return false;
         }
         readyStands = CollectionsKt.emptyList();
      }
      double effectiveHp;
      if (readyStands.isEmpty()) {
         effectiveHp = MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity);
      } else {
         Iterator it = readyStands.iterator();
         effectiveHp = MobHeadTextureUtil.resolveDistanceForEntityPrimary(((FishingSpawnTracker.PendingSpawn) it.next()).getEntity());
         while (it.hasNext()) {
            effectiveHp = Math.max(effectiveHp, MobHeadTextureUtil.resolveDistanceForEntityPrimary(((FishingSpawnTracker.PendingSpawn) it.next()).getEntity()));
         }
      }
      boolean hasNametagStand = false;
      for (Object item : list) {
         FishingSpawnTracker.PendingSpawn p = (FishingSpawnTracker.PendingSpawn) item;
         if (p.getEntity() instanceof ArmorStand
            && ((ArmorStand) p.getEntity()).getId() - 1 == entity.getId()
            && WorldUtils.horizontalDistance(p.getPosition(), pendingSpawn.getPosition()) <= 0.01
            && Math.abs(pendingSpawn.getPosition().y - p.getPosition().y - 1.0) <= 0.01) {
            hasNametagStand = true;
            break;
         }
      }
      if (MinecraftAccessor.getPlayer().getY() - entity.getY() > 7.0) {
         return false;
      }
      if (effectiveHp < minHp) {
         return false;
      }
      if (str == null && BlackHoleTracker.INSTANCE.hasActiveBlackHoleNear(entity.position(), 5.0)) {
         return false;
      }
      if (SeaCreatureCombatManager.INSTANCE.isLivingEntity(entity)
         && (!(entity instanceof MagmaCube)
            || !((MagmaCube) entity).isInvisible()
            || ((MagmaCube) entity).isBaby()
            || MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity) > 3500.0)) {
         return false;
      }
      return SeaCreatureCombatManager.INSTANCE.canLivingEntity(entity, str, hasNametagStand);
   }

   @Subscribe
   public final void onEntityTrackEvent(EntityTrackEvent entityTrackEvent) {
      boolean flag = false;
      Object obj = null;
      Object item = null;
      Object item2 = null;
      FishingSpawnTracker.PendingSpawn pendingSpawn = null;
      Entity entity = entityTrackEvent.getEntity();
      if (entity instanceof LivingEntity) {
         LivingEntity livingEntity = (entity instanceof LivingEntity ? (LivingEntity)entity : null);
         if (MacroLifecycleManager.INSTANCE.hasState()
            && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
            && !FishingMacroFeature.INSTANCE.isPaused()
            && !FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.TROPHY)) {
            if (!(livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) > 25.0)) {
               Vec3 activeTargetPosition = FishingMacroFeature.INSTANCE.getActiveTargetPosition();
               Sequence sequence = MobHeadTextureUtil.getSequence();
               sequence = SequencesKt.filter(sequence, FishingSpawnTracker.RemotePlayerFilter.INSTANCE);
               Iterator it = sequence.iterator();

               flag = false;
               while (it.hasNext()) {
                     Object item3 = it.next();
                     RemotePlayer remotePlayer = (RemotePlayer)item3;
                     boolean matched;
                     if (remotePlayer.fishing != null) {
                        FishingHook fishing = remotePlayer.fishing;
                        matched = WorldUtils.horizontalDistance(fishing.position(), livingEntity.position()) <= 0.25;
                     } else {
                        matched = false;
                     }

                     if (!matched) {
                        continue;
                     }

                     flag = true;
                     break;
                  }

               Vec3 vec;
               boolean matched2;
               label73: {
                  obj = flag;
                  item = ENTRIES_BY_KEY;
                  item2 = livingEntity.getId();
                  vec = livingEntity.position();
                  if (selectedIndex != -1 && activeTargetPosition != null && WorldUtils.horizontalDistance(livingEntity.position(), activeTargetPosition) <= 0.25) {
                     double value = livingEntity.getY() - activeTargetPosition.y;
                     if (((-2.0 <= value) && (value <= 4.0)) && (!((Boolean)(obj)).booleanValue())) {
                        matched2 = true;
                        break label73;
                     }
                  }

                  matched2 = false;
               }

               pendingSpawn = new FishingSpawnTracker.PendingSpawn(livingEntity, vec, matched2);
               FishingSpawnTracker.PendingSpawn pendingSpawn2 = pendingSpawn;
               ((Map) item).put(item2, pendingSpawn2);
               boolean isFromLocalReel = ((FishingSpawnTracker.PendingSpawn)MapsKt.getValue(ENTRIES_BY_KEY, Integer.valueOf(livingEntity.getId()))).isFromLocalReel();
               int idx = selectedIndex;
               boolean matched3 = isFromLocalReel;
               FishingMacroFeature.INSTANCE.setText("Fishing spawn " + livingEntity + ", localReel=" + matched3 + ", nearOtherHook=" + obj + ", bobberId=" + idx + ", bobber=" + activeTargetPosition);
            }
         }
      }
   }

   public final boolean shouldFishingSpawn() {
      return selectedIndex != -1;
   }

   private void updateFishingSpawnCached() {
      Iterable values = ENTRIES_BY_KEY.values();
      int idx = 0;
      Collection list = new ArrayList();
      int index = 0;

      for (Object item : values) {
         FishingSpawnTracker.PendingSpawn pendingSpawn = (FishingSpawnTracker.PendingSpawn)item;
         if (pendingSpawn.isFromLocalReel()) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Iterable iterable = list2;
      Collection list3 = new ArrayList();

      for (Object item2 : iterable) {
         FishingSpawnTracker.PendingSpawn pendingSpawn2 = (FishingSpawnTracker.PendingSpawn)item2;
         String str = SeaCreatureNameParser.matchesText(pendingSpawn2.getEntity());
         Pair pair = INSTANCE.checkFishingSpawnNative(pendingSpawn2, list2, str) ? TuplesKt.to(pendingSpawn2, str) : null;
         if (pair != null) {
            Pair pair2 = pair;
            list3.add(pair2);
         }
      }

      List list4 = (List)list3;
      Iterable iterable2 = list4;

      for (Object item3 : iterable2) {
         Pair pair3 = (Pair)item3;
         FishingSpawnTracker.PendingSpawn pendingSpawn3 = (FishingSpawnTracker.PendingSpawn)pair3.component1();
         ENTRIES_BY_KEY.remove(pendingSpawn3.getEntity().getId());
      }

      if (!list4.isEmpty()) {
         if (FishingMacroFeature.INSTANCE.getDontAttackAfterReelingIn()) {
            Iterable iterable3 = list4;

            for (Object item4 : iterable3) {
               Pair pair4 = (Pair)item4;
               FishingSpawnTracker.PendingSpawn pendingSpawn4 = (FishingSpawnTracker.PendingSpawn)pair4.component1();
               String text = (String)pair4.component2();
               SeaCreatureCombatManager.INSTANCE.isLivingEntity(pendingSpawn4.getEntity(), "tracked after fishing up", text);
            }
         } else {
            Iterable iterable4 = list4;
            int index2;
            if (iterable4 instanceof Collection && ((Collection)iterable4).isEmpty()) {
               index2 = 0;
            } else {
               index = 0;

               for (Object item5 : iterable4) {
                  Pair pair5 = (Pair)item5;
                  FishingSpawnTracker.PendingSpawn pendingSpawn5 = (FishingSpawnTracker.PendingSpawn)pair5.component1();
                  String text2 = (String)pair5.component2();
                  boolean isLivingEntity = SeaCreatureCombatManager.INSTANCE.isLivingEntity(pendingSpawn5.getEntity(), "direct fishing spawn", text2);
                  if (isLivingEntity) {
                     SeaCreatureCombatManager.INSTANCE.recordLivingEntity(pendingSpawn5.getEntity());
                  }

                  if (isLivingEntity) {
                     if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               index2 = index;
            }

            idx = index2;
            if (idx != 0) {
               if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL)
                  || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
                  if (FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.ATTACKING && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                     PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  }

                  FishingMacroFeature.INSTANCE.setLastTriggeredAt(System.INSTANCE.now());
                  if (FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.CHANGING_ARMOR) {
                     FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.WAITING_FOR_ENTITY, null, 2, null);
                  }
               } else if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM)) {
                  Iterable iterable5 = list4;
                  boolean matched;
                  if (iterable5 instanceof Collection && ((Collection)iterable5).isEmpty()) {
                     matched = false;
                  } else {
                     Iterator it = iterable5.iterator();

                     matched = false;
                     while (it.hasNext()) {

                        Object obj = it.next();
                        Pair pair6 = (Pair)obj;
                        FishingSpawnTracker.PendingSpawn pendingSpawn6 = (FishingSpawnTracker.PendingSpawn)pair6.component1();
                        if (pendingSpawn6.getEntity() instanceof Silverfish) {
                           matched = true;
                           break;
                        }
                     }
                  }

                  if (matched) {
                     FishingMacroFeature.INSTANCE.setCurrentLastTriggeredAt(Instant.Companion.getDISTANT_PAST());
                     if (SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatDirect() && FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.ATTACKING) {
                        FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
                     }
                  }
               }
            }
         }
      }
   }

   public static final boolean dispatchHandlerCallbackDirect(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean canEntry(Entry entry) {
      return ((FishingSpawnTracker.PendingSpawn)entry.getValue()).isFromLocalReel();
   }

   public static final class PendingSpawn {
      public final LivingEntity entity;
      public final Vec3 position;
      public final boolean fromLocalReel;
      public final Instant createdAt;
      public int attributePackets;

      public final int getAttributePackets() {
         return this.attributePackets;
      }

      public final Instant getCreatedAt() {
         return this.createdAt;
      }

      public final LivingEntity getEntity() {
         return this.entity;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final void setAttributePackets(int attributePackets2) {
         this.attributePackets = attributePackets2;
      }

      public PendingSpawn(LivingEntity livingEntity, Vec3 vec, boolean flag, Instant instant, int idx, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 8) != 0) {
            instant = System.INSTANCE.now();
         }

         if ((index & 16) != 0) {
            idx = 0;
         }

         this(livingEntity, vec, flag, instant, idx);
      }

      public PendingSpawn(LivingEntity entity2, Vec3 position2, boolean fromLocalReel2, Instant createdAt2, int attributePackets2) {
         super();
         this.entity = entity2;
         this.position = position2;
         this.fromLocalReel = fromLocalReel2;
         this.createdAt = createdAt2;
         this.attributePackets = attributePackets2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FishingSpawnTracker.PendingSpawn)) {
            return false;
         } else {
            FishingSpawnTracker.PendingSpawn pendingSpawn = (FishingSpawnTracker.PendingSpawn)other;
            if (!Objects.equals(this.entity, pendingSpawn.entity)) {
               return false;
            } else if (!Objects.equals(this.position, pendingSpawn.position)) {
               return false;
            } else if (this.fromLocalReel != pendingSpawn.fromLocalReel) {
               return false;
            } else {
               return (Objects.equals(this.createdAt, pendingSpawn.createdAt)) && (this.attributePackets == pendingSpawn.attributePackets);
            }
         }
      }

      @Override
      public String toString() {
         int attributePackets2 = this.attributePackets;
         Instant createdAt2 = this.createdAt;
         boolean fromLocalReel2 = this.fromLocalReel;
         Vec3 position2 = this.position;
         LivingEntity entity2 = this.entity;
         return "PendingSpawn(entity=" + entity2 + ", position=" + position2 + ", fromLocalReel=" + fromLocalReel2 + ", createdAt=" + createdAt2 + ", attributePackets=" + attributePackets2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.entity.hashCode();
         idx = idx * 31 + this.position.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.fromLocalReel);
         idx = idx * 31 + this.createdAt.hashCode();
         return idx * 31 + Integer.hashCode(this.attributePackets);
      }

      public final boolean isFromLocalReel() {
         return this.fromLocalReel;
      }
   
      public PendingSpawn(LivingEntity livingEntity, Vec3 vec, boolean flag) {
         this(livingEntity, vec, flag, (kotlin.time.Instant) null, 0, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}


   public static final class RemotePlayerFilter implements Function1 {
      public static final FishingSpawnTracker.RemotePlayerFilter INSTANCE = new FishingSpawnTracker.RemotePlayerFilter();

      public final Boolean canPlayerFilter(Object obj) {
         return obj instanceof RemotePlayer;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canPlayerFilter(obj);
      }
   }

   public static final class PendingCocoon {
      public final String mobName;
      public final List targetPositions;
      public final Instant createdAt;
      public Vec3 position;

      public final Instant getCreatedAt() {
         return this.createdAt;
      }

      public final List getTargetPositions() {
         return this.targetPositions;
      }

      public final String getMobName() {
         return this.mobName;
      }

      public PendingCocoon(String mobName2, List targetPositions2, Instant createdAt2, Vec3 position2) {
         this.mobName = mobName2;
         this.targetPositions = targetPositions2;
         this.createdAt = createdAt2;
         this.position = position2;
      }

      public PendingCocoon(String str, List list, Instant instant, Vec3 vec, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 8) != 0) {
            vec = null;
         }

         this(str, list, instant, vec);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FishingSpawnTracker.PendingCocoon)) {
            return false;
         } else {
            FishingSpawnTracker.PendingCocoon pendingCocoon = (FishingSpawnTracker.PendingCocoon)other;
            if (!Objects.equals(this.mobName, pendingCocoon.mobName)) {
               return false;
            } else if (!Objects.equals(this.targetPositions, pendingCocoon.targetPositions)) {
               return false;
            } else {
               return (Objects.equals(this.createdAt, pendingCocoon.createdAt)) && (Objects.equals(this.position, pendingCocoon.position));
            }
         }
      }

      @Override
      public String toString() {
         Vec3 position2 = this.position;
         Instant createdAt2 = this.createdAt;
         List targetPositions2 = this.targetPositions;
         String mobName2 = this.mobName;
         return "PendingCocoon(mobName=" + mobName2 + ", targetPositions=" + targetPositions2 + ", createdAt=" + createdAt2 + ", position=" + position2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.mobName.hashCode();
         idx = idx * 31 + this.targetPositions.hashCode();
         idx = idx * 31 + this.createdAt.hashCode();
         return idx * 31 + (this.position == null ? 0 : this.position.hashCode());
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final void setPosition(Vec3 position2) {
         this.position = position2;
      }
   
      public PendingCocoon(String str, java.util.List list, kotlin.time.Instant instant) {
         this(str, list, instant, (Vec3) null, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   

   public static final class SplitParent {
      public final Class type;
      public final int size;
      public final Vec3 position;
      public final Instant diedAt;

      public final boolean computeClass(Class classVal, int idx, Vec3 vec, Instant instant) {
         return Objects.equals(this.type, classVal)
            && idx < this.size
            && this.position.distanceTo(vec) < 4.0
            && instant.compareTo(this.diedAt) >= 0
            && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, this.diedAt), DurationKt.toDuration(1, DurationUnit.SECONDS))
               <= 0;
      }

      public final Instant getDiedAt() {
         return this.diedAt;
      }

      public SplitParent(Class type2, int size2, Vec3 position2, Instant diedAt2) {
         this.type = type2;
         this.size = size2;
         this.position = position2;
         this.diedAt = diedAt2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FishingSpawnTracker.SplitParent)) {
            return false;
         } else {
            FishingSpawnTracker.SplitParent splitParent = (FishingSpawnTracker.SplitParent)other;
            if (!Objects.equals(this.type, splitParent.type)) {
               return false;
            } else if (this.size != splitParent.size) {
               return false;
            } else {
               return (Objects.equals(this.position, splitParent.position)) && (Objects.equals(this.diedAt, splitParent.diedAt));
            }
         }
      }

      @Override
      public String toString() {
         Instant diedAt2 = this.diedAt;
         Vec3 position2 = this.position;
         int size2 = this.size;
         Class type2 = this.type;
         return "SplitParent(type=" + type2 + ", size=" + size2 + ", position=" + position2 + ", diedAt=" + diedAt2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.type.hashCode();
         idx = idx * 31 + Integer.hashCode(this.size);
         idx = idx * 31 + this.position.hashCode();
         return idx * 31 + this.diedAt.hashCode();
      }
   }

   public static final class ArmorStandFilter implements Function1 {
      public static final FishingSpawnTracker.ArmorStandFilter INSTANCE = new FishingSpawnTracker.ArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }
}
