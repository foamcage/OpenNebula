package zip.nebula.client.feature.slayer;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
public final class InfernoPillarTracker {
   public static final InfernoPillarTracker INSTANCE = new InfernoPillarTracker();
   public static final Regex HITS_PATTERN = new Regex("^(\\d+)s (\\d+) hits$");
   public static final HashMap entriesMap = new HashMap();
   public static final ArrayList entriesList = new ArrayList();
   public static InfernoBossController.NoneKind entry = InfernoBossController.NoneKind.NONE;
   public static long timestamp;
   public static long TIMESTAMP = -1L;
   public static boolean active;
   public static Vec3 position;
   public static long ALT_TIMESTAMP = -1L;
   public static final Collection items = entriesMap.values();

   public final Collection getItems() {
      return items;
   }

   public final Vec3 getEntriesList() {
      return entriesList.isEmpty() ? null : this.resolveEntriesList();
   }

   private boolean canHandleArmorStand(ArmorStand armorStand) {
      String str = MobHeadTextureUtil.resolveLabelForEntity(armorStand, EquipmentSlot.MAINHAND);
      boolean flag;
      if (str != null) {
         String text = str;

         Object obj;
         try {
            byte[] byteVals = Base64.getDecoder().decode(text);
            Charset UTF_8 = Charsets.UTF_8;
            obj = KotlinResultUtils.of(KotlinStdlib.containsSeq(new String(byteVals, UTF_8), "texture/9c2e9d8395cacd99", false, 2));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Boolean boolVal = false;
         flag = (Boolean)(KotlinResultUtils.isFailure(obj) ? boolVal : obj);
      } else {
         flag = false;
      }

      return flag;
   }

   private void updateActive() {
      if (active && !entriesList.isEmpty()) {
         Iterable iterable = entriesList;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               ArmorStand armorStand3 = (ArmorStand)obj;
               if (!armorStand3.isRemoved()) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            position = this.resolveEntriesList();
            ALT_TIMESTAMP = InfernoBossController.INSTANCE.getTimestamp();
         }
      }

      final kotlin.jvm.functions.Function1 captured1 = armorStand2 -> InfernoPillarTracker.canHandleArmorStandSecondary((ArmorStand) armorStand2);
      entriesList.removeIf(((java.util.function.Predicate) arg -> InfernoPillarTracker.canHandleHandler(captured1, arg)));
      LivingEntity livingEntity = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
      if (livingEntity != null && InfernoBossController.INSTANCE.getEntryAlt() == InfernoBossController.NoneKind.BOSS) {
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(livingEntity.getBoundingBox().inflate(5.0));
         sequence = SequencesKt.filter(SequencesKt.filter(sequence, InfernoPillarTracker.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> InfernoPillarTracker.checkEntriesList((ArmorStand) armorStand)));

         for (Object item : KotlinResultUtils.iterable(sequence)) {
            ArmorStand armorStand4 = (ArmorStand)item;
            entriesList.add(armorStand4);
         }
      }

      if (!entriesList.isEmpty() && TIMESTAMP < 0L) {
         TIMESTAMP = InfernoBossController.INSTANCE.getTimestamp();
         InfernoBossController.NoneKind entryAlt = InfernoBossController.INSTANCE.getEntryAlt();
         long val = InfernoBossController.INSTANCE.getTimestamp() - timestamp;
         double value = NebulaRuntime.computeDistance(SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt(), 1);
         long val2 = val;
         InfernoBossController.NoneKind noneKind = entryAlt;
         NebulaChatLogger.logText("Inferno Pillar", "Wind-up: heads at our boss (" + noneKind + " for " + val2 + "t, boss at " + value + "%)");
      }

      if (!entriesList.isEmpty() && !active && livingEntity != null && WorldUtils.horizontalDistance(this.resolveEntriesList(), livingEntity.position()) > 5.0) {
         active = true;
         long val3 = InfernoBossController.INSTANCE.getTimestamp() - TIMESTAMP;
         int count = entriesList.size();
         Vec3 vec = this.resolveEntriesList();
         int idx = count;
         long val4 = val3;
         String str = "Inferno Pillar";
         double value2 = NebulaRuntime.computeDistance(vec.x, 1);
         double value3 = NebulaRuntime.computeDistance(vec.y, 1);
         double value4 = NebulaRuntime.computeDistance(vec.z, 1);
         double value5 = value3;
         String text = value2 + ", " + value5 + ", " + value4;
         long val5 = InfernoBossController.INSTANCE.getTimestamp() - timestamp;
         InfernoBossController.NoneKind entryAlt2 = InfernoBossController.INSTANCE.getEntryAlt();
         NebulaChatLogger.logText(
            str, "Heads left our boss " + val4 + "t into the wind-up (" + idx + " heads at " + text + ", " + entryAlt2 + " for " + val5 + "t)"
         );
      }

      if (entriesList.isEmpty() && TIMESTAMP >= 0L) {
         Iterator it2 = entriesMap.values().iterator();
         Object comparable;
         if (!it2.hasNext()) {
            comparable = null;
         } else {
            InfernoPillarTracker.EntitySnapshot entitySnapshot = (InfernoPillarTracker.EntitySnapshot)it2.next();
            Comparable timestamp2 = entitySnapshot.getTimestamp();

            while (it2.hasNext()) {
               InfernoPillarTracker.EntitySnapshot entitySnapshot2 = (InfernoPillarTracker.EntitySnapshot)it2.next();
               Comparable timestamp3 = entitySnapshot2.getTimestamp();
               if (timestamp2.compareTo(timestamp3) < 0) {
                  timestamp2 = timestamp3;
               }
            }

            comparable = timestamp2;
         }

         label91: {
            Long val6 = (Long)comparable;
            if ((Long)comparable != null) {
               long val7 = val6.longValue();
               comparable = ", the last pillar landed " + (InfernoBossController.INSTANCE.getTimestamp() - val7) + "t ago";
               if (comparable != null) {
                  break label91;
               }
            }

            comparable = "";
         }

         Object text2 = ((comparable));
         long val8 = InfernoBossController.INSTANCE.getTimestamp() - TIMESTAMP;
         NebulaChatLogger.logText("Inferno Pillar", "Heads removed " + val8 + "t into the wind-up" + text2);
         TIMESTAMP = -1L;
         active = false;
      }
   }

   public final boolean canHandleEntry(InfernoPillarTracker.EntitySnapshot entitySnapshot, HitResult hitResult) {
      return switch ((Object) (hitResult)) {
         case EntityHitResult _ -> ((EntityHitResult)hitResult).getEntity() instanceof ArmorStand
         && entitySnapshot.getBounds().inflate(0.2).contains(((EntityHitResult)hitResult).getEntity().position());
         case BlockHitResult _ -> ((BlockHitResult)hitResult).getType() == HitResult.Type.BLOCK
         && entitySnapshot.getBounds().contains(Vec3.atCenterOf(((BlockHitResult)hitResult).getBlockPos()));
         case null, default -> false;
      };
   }

   private Vec3 resolveEntriesList() {
      Iterable iterable = entriesList;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         ArmorStand armorStand = (ArmorStand)item;
         list.add(armorStand.getX());
      }

      double value = CollectionsKt.averageOfDouble((List)list);
      iterable = entriesList;
      double value2 = value;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         ArmorStand armorStand2 = (ArmorStand)item2;
         list.add(armorStand2.getY());
      }

      List list2 = (List)list;
      double value3 = CollectionsKt.averageOfDouble(list2);
      iterable = entriesList;
      double value4 = value3;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item3 : iterable) {
         ArmorStand armorStand3 = (ArmorStand)item3;
         list.add(armorStand3.getZ());
      }

      List list3 = (List)list;
      double value5 = CollectionsKt.averageOfDouble(list3);
      return new Vec3(value2, value4, value5);
   }

   public static final boolean canHandleArmorStandSecondary(ArmorStand armorStand) {
      return armorStand.isRemoved();
   }

   private final InfernoPillarTracker.EntitySnapshot parsePillarArmorStand(ArmorStand armorStand) {
      BlockPos pos = new BlockPos(
         (int) Math.floor(armorStand.getX()),
         MathKt.roundToInt(armorStand.getY() - 2.13),
         (int) Math.floor(armorStand.getZ())
      );
      AABB bounds = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 4, pos.getZ() + 1);
      long now = InfernoBossController.INSTANCE.getTimestamp();
      Vec3 headsPos;
      if (!entriesList.isEmpty()) {
         headsPos = this.resolveEntriesList();
      } else if (position != null && now - ALT_TIMESTAMP <= 2L) {
         headsPos = position;
      } else {
         headsPos = null;
      }
      boolean isOurs = InfernoBossController.INSTANCE.getEntryAlt() == InfernoBossController.NoneKind.BOSS
         && armorStand.tickCount <= 2
         && headsPos != null
         && headsPos.distanceTo(bounds.getCenter()) <= 4.5;
      String headDetail;
      if (headsPos == null) {
         headDetail = "no heads of our boss";
      } else if (!entriesList.isEmpty()) {
         headDetail = entriesList.size() + " heads, " + (now - TIMESTAMP) + "t into the wind-up, " + NebulaRuntime.computeDistance(headsPos.distanceTo(bounds.getCenter()), 1) + " from it";
      } else {
         headDetail = "our heads came down " + (now - ALT_TIMESTAMP) + "t ago, " + NebulaRuntime.computeDistance(headsPos.distanceTo(bounds.getCenter()), 1) + " from it";
      }
      LivingEntity boss = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
      String bossDist = boss != null
         ? String.valueOf(NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(boss.position(), bounds.getCenter()), 1))
         : "unknown";
      double playerDist = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), bounds.getCenter()), 1);
      double bossPct = NebulaRuntime.computeDistance(SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt(), 1);
      NebulaChatLogger.logText(
         "Inferno Pillar",
         "#" + armorStand.getId()
            + " landed at " + pos.toShortString()
            + ", age " + armorStand.tickCount
            + ": " + (isOurs ? "ours" : "not ours")
            + " (" + headDetail + "), "
            + bossDist + " from our boss, "
            + playerDist + " from you, "
            + InfernoBossController.INSTANCE.getEntryAlt() + " for " + (now - timestamp) + "t, boss at " + bossPct + "%"
      );
      return new InfernoPillarTracker.EntitySnapshot(armorStand, bounds, now - (long) armorStand.tickCount, isOurs);
   }

   public final InfernoPillarTracker.EntitySnapshot getEntriesMap() {
      Iterable values = entriesMap.values();
      Iterator it = values.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            InfernoPillarTracker.EntitySnapshot entitySnapshot = (InfernoPillarTracker.EntitySnapshot)item;
            if (!entitySnapshot.isEnabled()) {
               continue;
            }

            obj = item;
            break;
         }

      return (InfernoPillarTracker.EntitySnapshot)obj;
   }

   private void updateInfernoPillar() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      HashSet set = new HashSet();
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(player.getBoundingBox().inflate(48.0));
      sequence = SequencesKt.filter(sequence, InfernoPillarTracker.SecondaryActionCallback.INSTANCE);

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         ArmorStand armorStand = (ArmorStand)item;
         Component customName = armorStand.getCustomName();
         if (customName != null) {
            String text = customName.getString();
            if (text != null) {
               String str = NebulaRuntime.parseTextSecondary(text);
               if (str != null) {
                  String text2 = StringsKt.trim(str).toString();
                  if (text2 != null) {
                     String text3 = text2;
                     Regex regex = HITS_PATTERN;
                     CharSequence text4 = text3;
                     MatchResult match = regex.matchEntire(text4);
                     if (match != null) {
                        MatchResult match2 = match;
                        set.add(armorStand.getId());
                        Map map = entriesMap;
                        Integer id = armorStand.getId();
                        Object obj = map.get(id);
                        Object item4;
                        if (obj == null) {
                           InfernoPillarTracker.EntitySnapshot entitySnapshot = INSTANCE.parsePillarArmorStand(armorStand);
                           map.put(id, entitySnapshot);
                           item4 = entitySnapshot;
                        } else {
                           item4 = obj;
                        }

                        InfernoPillarTracker.EntitySnapshot entitySnapshot2 = (InfernoPillarTracker.EntitySnapshot)item4;
                        int idx = Integer.parseInt((String)match2.getGroupValues().get(1));
                        int index = Integer.parseInt((String)match2.getGroupValues().get(2));
                        if (idx != entitySnapshot2.getCount() || index != entitySnapshot2.getSecondaryCount()) {
                           double value = NebulaRuntime.computeDistance(Math.sqrt(entitySnapshot2.getBounds().distanceToSqr(player.getEyePosition())), 1);
                           int id2 = armorStand.getId();
                           long val = InfernoBossController.INSTANCE.getTimestamp() - entitySnapshot2.getTimestamp();
                           int index2 = id2;
                           NebulaChatLogger.logText(
                              "Inferno Pillar", "#" + index2 + ": " + idx + "s " + index + " hits, " + val + "t after landing, " + value + " from your eyes"
                           );
                           entitySnapshot2.setCount(idx);
                           entitySnapshot2.setSecondaryCount(index);
                        }
                     }
                  }
               }
            }
         }
      }

      Iterable values = entriesMap.values();
      Collection list = new ArrayList();

      for (Object item2 : values) {
         InfernoPillarTracker.EntitySnapshot entitySnapshot3 = (InfernoPillarTracker.EntitySnapshot)item2;
         if (!set.contains(entitySnapshot3.getArmorStand().getId())) {
            list.add(item2);
         }
      }

      Iterable iterable = (List)list;

      for (Object item3 : iterable) {
         InfernoPillarTracker.EntitySnapshot entitySnapshot4 = (InfernoPillarTracker.EntitySnapshot)item3;
         entriesMap.remove(entitySnapshot4.getArmorStand().getId());
         int id3 = entitySnapshot4.getArmorStand().getId();
         int count = entitySnapshot4.getCount();
         long val2 = InfernoBossController.INSTANCE.getTimestamp() - entitySnapshot4.getTimestamp();
         int secondaryCount = entitySnapshot4.getSecondaryCount();
         int index3 = count;
         int index4 = id3;
         NebulaChatLogger.logText("Inferno Pillar", "#" + index4 + " gone at " + index3 + "s " + secondaryCount + " hits, " + val2 + "t after landing");
      }
   }

   public static final boolean canHandleHandler(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

private void clearState() {
      entriesMap.clear();
      entriesList.clear();
      entry = InfernoBossController.NoneKind.NONE;
      TIMESTAMP = -1L;
      active = false;
      position = null;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (str.contains("exploding fire pillar")) {
         NebulaChatLogger.logText("Inferno Pillar", "Exploded: " + str);
      }
   }

   public final Vec3 resolvePosition(InfernoPillarTracker.EntitySnapshot entitySnapshot) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Iterable items2 = entitySnapshot.getItems();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));

      for (Object item : items2) {
         Vec3 vec = (Vec3)item;
         list.add(vec.add(0.0, 0.49375, 0.0));
      }

      items2 = (List)list;
      list = new ArrayList();

      for (Object item2 : items2) {
         Vec3 vec2 = (Vec3)item2;
         if (vec2.distanceTo(eyePosition) <= 2.9) {
            list.add(item2);
         }
      }

      items2 = (List)list;
      List list2 = CollectionsKt.sortedWith(items2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Vec3 cmpVec = (Vec3)_cmpA1;
         Comparable cmpComparable = cmpVec.distanceToSqr((eyePosition));
         cmpVec = (Vec3)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpVec.distanceToSqr((eyePosition)));
      }));
      Iterable iterable = list2;
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item3 = it.next();
            Vec3 vec3 = (Vec3)item3;
            AABB bounds = new AABB(vec3.x - 0.125, vec3.y - 0.49375, vec3.z - 0.125, vec3.x + 0.125, vec3.y + 0.49375, vec3.z + 0.125);
            if (AimPointSampler.findBestVisiblePointDefault(bounds, eyePosition, 2.9, vec3.subtract(eyePosition).normalize(), null, null, 48, null) == null) {
               continue;
            }

            obj = item3;
            break;
         }

      if (obj == null) {
         obj = CollectionsKt.firstOrNull(list2);
      }

      return ((Vec3)(obj));
   }

   public final Vec3 resolvePositionSecondary(InfernoPillarTracker.EntitySnapshot entitySnapshot) {
      Iterable items2 = entitySnapshot.getItems();
      Iterator it = items2.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Object obj = it.next();
         Object item;
         if (!it.hasNext()) {
            item = obj;
         } else {
            Vec3 vec = (Vec3)obj;
            double distSq = vec.distanceToSqr(MinecraftAccessor.getPlayer().position());

            do {
               Object item2 = it.next();
               Vec3 vec2 = (Vec3)item2;
               double distSq2 = vec2.distanceToSqr(MinecraftAccessor.getPlayer().position());
               if (Double.compare(distSq, distSq2) > 0) {
                  obj = item2;
                  distSq = distSq2;
               }
            } while (it.hasNext());

            item = obj;
         }

         return (Vec3)item;
      }
   }

   public static final boolean checkEntriesList(ArmorStand armorStand) {
      return armorStand.tickCount <= 2 && INSTANCE.canHandleArmorStand(armorStand) && !entriesList.contains(armorStand);
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (MinecraftAccessor.getPlayer() != null && SlayerQuestTracker.INSTANCE.getRevenantHorror() == SlayerBossType.InfernoDemonlord) {
         if (InfernoBossController.INSTANCE.getEntryAlt() != entry) {
            entry = InfernoBossController.INSTANCE.getEntryAlt();
            timestamp = InfernoBossController.INSTANCE.getTimestamp();
         }

         this.updateActive();
         this.updateInfernoPillar();
      } else {
         this.clearState();
      }
   }


   public static final class EntitySnapshot {
      public final ArmorStand armorStand;
      public final AABB bounds;
      public final long timestamp;
      public final boolean enabled;
      public int count;
      public int secondaryCount;
      public final List items;

      public final ArmorStand getArmorStand() {
         return this.armorStand;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final AABB getBounds() {
         return this.bounds;
      }

      public final List getItems() {
         return this.items;
      }

      public EntitySnapshot(ArmorStand armorStand2, AABB bounds2, long timestamp2, boolean enabled2) {
         this.armorStand = armorStand2;
         this.bounds = bounds2;
         this.timestamp = timestamp2;
         this.enabled = enabled2;
         this.count = -1;
         this.secondaryCount = -1;
         Pair[] pairs = new Pair[]{
            TuplesKt.to(this.bounds.minX, this.bounds.minZ),
            TuplesKt.to(this.bounds.minX, this.bounds.maxZ),
            TuplesKt.to(this.bounds.maxX, this.bounds.minZ),
            TuplesKt.to(this.bounds.maxX, this.bounds.maxZ)
         };
         Iterable iterable = CollectionsKt.listOf(pairs);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            Pair pair = (Pair)item;
            double value = ((Number)pair.component1()).doubleValue();
            double value2 = ((Number)pair.component2()).doubleValue();
            list.add(new Vec3(value, this.bounds.minY, value2));
         }

         this.items = (List)list;
      }

      public final int getCount() {
         return this.count;
      }

      public final void setCount(int count2) {
         this.count = count2;
      }

      public final void setSecondaryCount(int secondaryCount2) {
         this.secondaryCount = secondaryCount2;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }
   }

   public static final class ActionCallback implements Function1 {
      public static final InfernoPillarTracker.ActionCallback INSTANCE = new InfernoPillarTracker.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }

   public static final class SecondaryActionCallback implements Function1 {
      public static final InfernoPillarTracker.SecondaryActionCallback INSTANCE = new InfernoPillarTracker.SecondaryActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }
}
