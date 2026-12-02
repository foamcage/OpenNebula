package zip.nebula.client.feature.slayer;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomLaserTracker;
public final class VoidgloomBossTracker {
   public static final VoidgloomBossTracker INSTANCE = new VoidgloomBossTracker();
   public static final Regex HITS_PATTERN = new Regex("(\\d+) Hits?");
   public static EnderMan enderMan;
   public static Integer index;
   public static VoidgloomBossTracker.UnknownOption currentUnknownOption = VoidgloomBossTracker.UnknownOption.UNKNOWN;
   public static long timestamp;
   public static VoidgloomBossTracker.TimestampHolderPrimary timestampHolderPrimary;
   public static boolean enabled;
   public static Vec3 vec;
   public static List items = CollectionsKt.emptyList();
   public static final List itemsPrimary = new ArrayList();
   public static final List itemsSecondary = itemsPrimary;
   public static Vec3 vecPrimary = Vec3.ZERO;
   public static int tickCounter;
   public static int tickCounterPrimary;
   public static Long elapsedMs;
   public static Long elapsedMsPrimary;
   public static Long elapsedMsSecondary;
   public static boolean enabledPrimary;
   public static Long elapsedMsFallback;
   public static boolean enabledSecondary;
   public static Long elapsedMsExtra;
   public static final ArrayDeque queue = new ArrayDeque();
   public static int tickCounterSecondary;
   public static final ArrayDeque queuePrimary = new ArrayDeque();
   public static Vec3 vecSecondary;
   public static long timestampPrimary;

   public final EnderMan getEnderMan() {
      return enderMan;
   }

   public final Integer getIndex() {
      return index;
   }

   public final VoidgloomBossTracker.UnknownOption getCurrentUnknownOption() {
      return currentUnknownOption;
   }

   public final long getTimestamp() {
      return timestamp;
   }

   public final VoidgloomBossTracker.TimestampHolderPrimary getTimestampHolderPrimary() {
      return timestampHolderPrimary;
   }

   public final boolean isEnabled() {
      return enabled;
   }

   public final Vec3 getVec() {
      return vec;
   }

   public final List getItems() {
      return items;
   }

   public final List getItemsSecondary() {
      return itemsSecondary;
   }

   public final boolean isReady() {
      if (!enabledSecondary) {
         Long val = elapsedMsExtra;
         if (val == null || ServerTickClock.INSTANCE.getTimestampAlt() - val > 40L) {
            return false;
         }
      }

      return true;
   }

   public final boolean isReadyPrimary() {
      if (enderMan == null && SlayerBossEntityTracker.INSTANCE.getPosition() != null) {
         SlayerQuestStage uiState = SlayerQuestTracker.INSTANCE.getUiState();
         if (uiState == SlayerQuestStage.BossSpawning || uiState == SlayerQuestStage.BossSpawned) {
            return true;
         }
      }

      return false;
   }

   public final Vec3 getVecPrimary() {
      return vecPrimary;
   }

   public final int getTickCounter() {
      return tickCounter;
   }

   public final int getTickCounterPrimary() {
      return tickCounterPrimary;
   }

   public final boolean isReadySecondary() {
      return tickCounterSecondary < 2;
   }

   public final Double getScore() {
      if (index != null) {
         int idx = index;
         VoidgloomBossTracker.TimestampHolderSecondary timestampHolderSecondary = (VoidgloomBossTracker.TimestampHolderSecondary)queuePrimary.firstOrNull();
         if (timestampHolderSecondary == null) {
            return null;
         } else {
            VoidgloomBossTracker.TimestampHolderSecondary timestampHolderSecondary2 = timestampHolderSecondary;
            int index2 = timestampHolderSecondary2.getCount() - idx;
            return index2 <= 0 ? null : (double)idx * (double)(ServerTickClock.INSTANCE.getTimestampAlt() - timestampHolderSecondary2.getTimestamp()) / (double)index2;
         }
      } else {
         return null;
      }
   }

   public final void updateState() {
      Object obj = null;
      if (MinecraftAccessor.getLevel() != null) {
         long timestampAlt = ServerTickClock.INSTANCE.getTimestampAlt();
         this.applyTimestampPrimary(timestampAlt);
         this.applyTimestampSecondary(timestampAlt);
         LivingEntity livingEntity = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
         EnderMan enderMan2 = livingEntity instanceof EnderMan ? (EnderMan)livingEntity : null;
         if (livingEntity instanceof EnderMan) {
            EnderMan enderMan3 = enderMan2;
            enderMan2 = !MobHeadTextureUtil.matchesEntityPrimaryAlt(enderMan3) ? enderMan3 : null;
         } else {
            enderMan2 = null;
         }

         enderMan = enderMan2;
         items = CollectionsKt.emptyList();
         EnderMan enderMan4 = enderMan;
         if (enderMan4 == null) {
            index = null;
            this.applyUnknownOption(this.isReadyPrimary() ? VoidgloomBossTracker.UnknownOption.SHIELD : VoidgloomBossTracker.UnknownOption.UNKNOWN);
         } else {
            this.applyEnderMan(enderMan4, timestampAlt);
            VoidgloomBossTracker.TimestampHolder timestampHolder = (VoidgloomBossTracker.TimestampHolder)queue.lastOrNull();
            if (timestampHolder == null || timestampAlt - timestampHolder.getTimestamp() > 3L) {
               vecPrimary = vecPrimary.scale(0.5);
            }

            label104: {
               ArmorStand secondaryArmorStand = SlayerBossEntityTracker.INSTANCE.getSecondaryArmorStand();
               if (secondaryArmorStand != null) {
                  Component customName = secondaryArmorStand.getCustomName();
                  if (customName != null) {
                     String text = customName.getString();
                     if (text != null) {
                        String str = text;
                        MatchResult match = KotlinStringUtils.regexFind(HITS_PATTERN, str);
                        if (match != null) {
                           List groups = match.getGroupValues();
                           if (groups != null) {
                              String text2 = (String)groups.get(1);
                              if (text2 != null) {
                                 obj = Integer.parseInt(text2);
                                 break label104;
                              }
                           }
                        }
                     }
                  }
               }

               obj = null;
            }

            index = ((java.lang.Integer)(obj));
            this.applyTimestamp(timestampAlt);
            if (enderMan4.getVehicle() != null) {
               Long val = elapsedMs;
               if (val == null || timestampAlt - val > 20L) {
                  timestampHolderPrimary = new VoidgloomBossTracker.TimestampHolderPrimary(timestampAlt, ServerTickClock.INSTANCE.getTimestamp(), SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt());
               }

               elapsedMs = timestampAlt;
               AABB bounds = enderMan4.getBoundingBox().inflate(1.0);
               Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
               items = SequencesKt.toList(
                  SequencesKt.filter(SequencesKt.filter(sequence, VoidgloomBossTracker.ConsumerCallback.INSTANCE), ((kotlin.jvm.functions.Function1) guardian -> VoidgloomBossTracker.matchesGuardian((Guardian) guardian)))
               );
               if (!items.isEmpty()) {
                  elapsedMsPrimary = timestampAlt;
               }
            }

            this.applyUnknownOption(
               this.canHandleTimestamp(timestampAlt)
                  ? VoidgloomBossTracker.UnknownOption.BEAMS
                  : (
                     index != null
                        ? VoidgloomBossTracker.UnknownOption.SHIELD
                        : (this.canHandleTimestampPrimary(timestampAlt) ? VoidgloomBossTracker.UnknownOption.WINDOW : VoidgloomBossTracker.UnknownOption.DAMAGE)
                  )
            );
         }
      }
   }

   public final Vec3 getVecAlt() {
      EnderMan enderMan2 = enderMan;
      Vec3 vec2;
      if (vecSecondary != null) {
         Vec3 vec3 = vecSecondary;
         vec2 = enderMan2.getVehicle() == null && ServerTickClock.INSTANCE.getTimestampAlt() - timestampPrimary <= 5L ? vec3 : null;
      } else {
         vec2 = null;
      }

      Vec3 vec4 = vec2;
      vec2 = vec4;
      if (vec4 == null) {
         vec2 = enderMan2.position();
      }

      return vec2;
   }

   public final double resolveDistanceForVec(Vec3 vec2) {
      if (enderMan == null) {
         return Double.MAX_VALUE;
      } else {
         EnderMan enderMan2 = enderMan;
         Vec3 vec3 = new Vec3(vec2.x - enderMan2.getX(), 0.0, vec2.z - enderMan2.getZ());
         return !this.isReadySecondary() && vec3.lengthSqr() != 0.0 ? Math.max(0.0, vecPrimary.dot(vec3.normalize())) : Double.MAX_VALUE;
      }
   }

   private void applyTimestamp(long longVal) {
      Integer intVal;
      label38: {
         intVal = index;
         if (intVal != null) {
            VoidgloomBossTracker.TimestampHolderSecondary timestampHolderSecondary = (VoidgloomBossTracker.TimestampHolderSecondary)queuePrimary.lastOrNull();
            if (timestampHolderSecondary == null || intVal <= timestampHolderSecondary.getCount()) {
               break label38;
            }
         }

         queuePrimary.clear();
      }

      if (intVal != null) {
         queuePrimary.addLast(new VoidgloomBossTracker.TimestampHolderSecondary(longVal, intVal));

         while (longVal - ((VoidgloomBossTracker.TimestampHolderSecondary)queuePrimary.first()).getTimestamp() > 10L) {
            queuePrimary.removeFirst();
         }
      }
   }

   public final void applyLabel(String str) {
      if (str.startsWith("You have spawned your")) {
         if (!enabledPrimary) {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summons spawned");
         }

         enabledPrimary = true;
         elapsedMsFallback = null;
      } else if (str.startsWith("The Seraph recalled your")
         || str.startsWith("You have despawned your")) {
         enabledPrimary = false;
         NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summons gone: " + str);
      }
   }

   public final void executeNativeBlockPos(
      BlockPos pos, BlockState blockState
   ) {
      if (!Objects.equals(blockState.getBlock(), Blocks.BEACON)) {
         return;
      }
      long tick = ServerTickClock.INSTANCE.getTimestampAlt();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return;
      }
      EnderMan boss = enderMan;
      if (boss == null) {
         return;
      }
      Vec3 glyphCenter = WorldUtils.centerOf(pos);
      double distToBoss = glyphCenter.distanceTo(boss.position());
      double distToPlayer = glyphCenter.distanceTo(player.position());
      boolean thrown = this.isReady();
      if (!thrown || distToBoss > 15.0) {
         if (distToPlayer <= 24.0) {
            NebulaChatLogger.logText(
               VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
               "Foreign glyph ignored (" + NebulaRuntime.computeDistance(distToBoss, 1) + " from the boss, thrown=" + thrown + ")"
            );
         }
         return;
      }
      for (Object item : itemsPrimary) {
         if (Objects.equals(((VoidgloomBossTracker.BlockPosHolder)item).getBlockPos(), pos)) {
            return;
         }
      }
      itemsPrimary.add(new VoidgloomBossTracker.BlockPosHolder(pos.immutable(), tick, ServerTickTracker.INSTANCE.getTotalServerTicks()));
      NebulaChatLogger.logText(
         VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
         "Glyph landed " + NebulaRuntime.computeDistance(distToBoss, 1) + " from the boss, " + NebulaRuntime.computeDistance(distToPlayer, 1) + " from me"
      );
   }

   public final void updateStatePrimary() {
      if (!itemsPrimary.isEmpty()) {
         NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Fight reset with " + itemsPrimary.size() + " glyph(s) down");
      }

      enderMan = null;
      index = null;
      queuePrimary.clear();
      currentUnknownOption = VoidgloomBossTracker.UnknownOption.UNKNOWN;
      timestamp = 0L;
      timestampHolderPrimary = null;
      enabled = false;
      vec = null;
      items = CollectionsKt.emptyList();
      itemsPrimary.clear();
      elapsedMs = null;
      elapsedMsPrimary = null;
      elapsedMsSecondary = null;
      enabledPrimary = false;
      elapsedMsFallback = null;
      enabledSecondary = false;
      elapsedMsExtra = null;
      vecSecondary = null;
      this.resetState();
   }

   public final void applyEntity(Entity entity) {
      if (entity == SlayerBossEntityTracker.INSTANCE.getLivingEntity()) {
         Vec3 vec2;
         label105: {
            InterpolationHandler interpolation = ((LivingEntity)entity).getInterpolation();
            InterpolationHandler interpolationHandler = interpolation.hasActiveInterpolation() ? interpolation : null;
            if (interpolationHandler != null) {
               vec2 = interpolationHandler.position();
               if (vec2 != null) {
                  break label105;
               }
            }

            vec2 = entity.position();
         }

         Vec3 vec3 = vec2;
         long timestampAlt = ServerTickClock.INSTANCE.getTimestampAlt();
         vecSecondary = vec3;
         timestampPrimary = timestampAlt;
         VoidgloomBossTracker.TimestampHolder timestampHolder = (VoidgloomBossTracker.TimestampHolder)queue.lastOrNull();
         if ((timestampHolder != null) && (timestampHolder.getTimestamp() == timestampAlt)) {
            queue.removeLast();
         }

         VoidgloomBossTracker.TimestampHolder timestampHolder2 = (VoidgloomBossTracker.TimestampHolder)queue.lastOrNull();
         if (timestampHolder2 != null) {
            double value = (double)RangesKt.coerceAtLeast(timestampAlt - timestampHolder2.getTimestamp(), 1L);
            Vec3 vec4 = timestampHolder2.getVec().add(vecPrimary.scale(value));
            double horizDist = vec3.subtract(vec4).horizontalDistance();
            double value2 = vec3.subtract(timestampHolder2.getVec()).horizontalDistance() / value;
            if (horizDist > 1.25 + 0.65 * value || value2 > 0.8) {
               double horizDist2 = vec3.subtract(timestampHolder2.getVec()).horizontalDistance();
               this.resetState();
               queue.addLast(new VoidgloomBossTracker.TimestampHolder(timestampAlt, vec3));
               if (horizDist2 < 3.0) {
                  int idx = tickCounterPrimary++;
                  NebulaChatLogger.logText(
                     VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Boss knocked " + NebulaRuntime.computeDistance(horizDist2, 1) + " blocks"
                  );
                  return;
               } else {
                  NebulaChatLogger.logText(
                     VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Boss teleported " + NebulaRuntime.computeDistance(horizDist2, 1) + " blocks"
                  );
                  int index2 = tickCounter++;
                  return;
               }
            }
         }

         queue.addLast(new VoidgloomBossTracker.TimestampHolder(timestampAlt, vec3));

         while (queue.size() > 4) {
            queue.removeFirst();
         }

         int index3 = tickCounterSecondary++;
         if (queue.size() >= 2) {
            Iterable iterable = queue;
            Iterator it = iterable.iterator();
            List list;
            if (!it.hasNext()) {
               list = CollectionsKt.emptyList();
            } else {
               List list2 = new ArrayList();
               Object obj = it.next();

               while (it.hasNext()) {
                  Object item3 = it.next();
                  VoidgloomBossTracker.TimestampHolder timestampHolder3 = (VoidgloomBossTracker.TimestampHolder)item3;
                  VoidgloomBossTracker.TimestampHolder timestampHolder4 = (VoidgloomBossTracker.TimestampHolder)obj;
                  list2.add(
                     timestampHolder3.getVec()
                        .subtract(timestampHolder4.getVec())
                        .scale(1.0 / (double)RangesKt.coerceAtLeast(timestampHolder3.getTimestamp() - timestampHolder4.getTimestamp(), 1L))
                  );
                  obj = item3;
               }

               list = list2;
            }

            List list3 = list;
            Iterable iterable2 = list3;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

            for (Object item : iterable2) {
               Vec3 vec5 = (Vec3)item;
               list4.add(vec5.x);
            }

            double value3 = this.resolveDistanceForItems((List)list4);
            Iterable iterable3 = list3;
            double value4 = 0.0;
            double value5 = value3;
            list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));

            for (Object item2 : iterable3) {
               Vec3 vec6 = (Vec3)item2;
               list4.add(vec6.z);
            }

            List list5 = (List)list4;
            double value6 = this.resolveDistanceForItems(list5);
            Vec3 vec7 = new Vec3(value5, value4, value6);
            vecPrimary = vecPrimary.add(vec7.subtract(vecPrimary).scale(0.3));
         }
      }
   }

   private void resetState() {
      queue.clear();
      vecPrimary = Vec3.ZERO;
      tickCounterSecondary = 0;
   }

   private double resolveDistanceForItems(List list) {
      return ((Number)CollectionsKt.sorted(list).get(list.size() / 2)).doubleValue();
   }

   private void applyTimestampPrimary(long longVal) {
      CollectionsKt.removeAll(itemsPrimary, ((kotlin.jvm.functions.Function1) blockPosHolder -> VoidgloomBossTracker.matchesTimestamp(longVal, (VoidgloomBossTracker.BlockPosHolder) blockPosHolder)));
   }

   private void applyEnderMan(EnderMan enderMan2, long longVal) {
      BlockState carriedBlock = enderMan2.getCarriedBlock();
      boolean flag = Objects.equals(carriedBlock != null ? carriedBlock.getBlock() : null, Blocks.BEACON);
      if (flag != enabledSecondary) {
         enabledSecondary = flag;
         if (!flag) {
            elapsedMsExtra = longVal;
         }

         NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), flag ? "Boss picked up a glyph" : "Boss threw its glyph");
      }
   }

   private boolean canHandleTimestamp(long longVal) {
      if (elapsedMsPrimary != null) {
         long val = elapsedMsPrimary;
         if (val == longVal) {
            return true;
         } else if (elapsedMsSecondary != null && val == elapsedMsSecondary) {
            return false;
         } else if (VoidgloomLaserTracker.INSTANCE.isState()) {
            elapsedMsSecondary = val;
            return false;
         } else {
            return longVal - val <= 10L;
         }
      } else {
         return false;
      }
   }

   private boolean canHandleTimestampPrimary(long longVal) {
      if (elapsedMs != null) {
         long val = elapsedMs;
         if (timestampHolderPrimary == null) {
            return false;
         } else {
            long timestamp2 = timestampHolderPrimary.getTimestamp();
            if (longVal - val <= 20L) {
               Long val2 = elapsedMsPrimary;
               if (val2 == null || val2 < timestamp2) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private void applyUnknownOption(VoidgloomBossTracker.UnknownOption unknownOption) {
      if (unknownOption != currentUnknownOption) {
         String macroName = VoidgloomSlayerMacroFeature.INSTANCE.getMacroName();
         VoidgloomBossTracker.UnknownOption unknownOption2 = currentUnknownOption;
         Object obj = index;
         if (index == null) {
            obj = "-";
         }

         double value = NebulaRuntime.computeDistance(SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt(), 1);
         Object item = obj;
         VoidgloomBossTracker.UnknownOption unknownOption3 = unknownOption2;
         NebulaChatLogger.logText(macroName, "Phase " + unknownOption3 + " -> " + unknownOption + " (hits=" + item + ", hp=" + value + "%)");
         currentUnknownOption = unknownOption;
         timestamp = ServerTickClock.INSTANCE.getTimestamp();
      }
   }

   private void applyTimestampSecondary(long longVal) {
      Iterable iterable = MobHeadTextureUtil.resolveItemsForPlayer(MinecraftAccessor.getPlayer());
      boolean flag = false;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         String str = (String)item;
         list.add(str + "'s ");
      }

      List list2 = (List)list;
      Vec3 vec2 = MinecraftAccessor.getPlayer().position();
      double value = 32.0;
      Object bounds = new AABB(
         vec2.x - value - (double)1,
         vec2.y - value - (double)1,
         vec2.z - value - (double)1,
         vec2.x + value + (double)1,
         vec2.y + value + (double)1,
         vec2.z + value + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(((AABB) bounds));
      List list3 = SequencesKt.toList(
         SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filter(sequence, VoidgloomBossTracker.ConsumerCallbackPrimary.INSTANCE), new VoidgloomBossTracker.ConsumerCallbackSecondary(vec2, value)),
            ((kotlin.jvm.functions.Function1) armorStand -> VoidgloomBossTracker.matchesItems(list2, (ArmorStand) armorStand))
         )
      );
      flag = !list3.isEmpty();
      Vec3 vec3;
      if (flag) {
         Iterable iterable2 = list3;
         Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item2 : iterable2) {
            ArmorStand armorStand2 = (ArmorStand)item2;
            list4.add(armorStand2.position());
         }

         Iterable iterable3 = (List)list4;
         Iterator it = iterable3.iterator();
         if (!it.hasNext()) {
            throw new UnsupportedOperationException("Empty collection can't be reduced.");
         }

         bounds = it.next();

         while (it.hasNext()) {
            Vec3 vec4 = (Vec3)it.next();
            Object vec5 = (bounds);
            bounds = ((((Vec3) vec5).add(vec4)));
         }

         vec3 = ((Vec3)(bounds)).scale(1.0 / (double)list3.size());
      } else {
         vec3 = null;
      }

      vec = vec3;
      if (flag) {
         elapsedMsFallback = longVal;
      }

      Long val = elapsedMsFallback;
      if (enabledPrimary && !flag && val != null && longVal - val > 10L) {
         enabledPrimary = false;
         elapsedMsFallback = null;
         NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summons died");
      }

      enabled = flag || enabledPrimary;
   }

   public static final boolean matchesGuardian(Guardian guardian) {
      return guardian.getActiveAttackTarget() != null;
   }

   public static final boolean matchesTimestamp(long longVal, VoidgloomBossTracker.BlockPosHolder blockPosHolder) {
      if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(blockPosHolder.getBlockPos()).getBlock(), Blocks.BEACON)) {
         return false;
      } else {
         long val = longVal - blockPosHolder.getTimestamp();
         long val2 = ServerTickTracker.INSTANCE.getTotalServerTicks() - blockPosHolder.getTimestampPrimary();
         String macroName = VoidgloomSlayerMacroFeature.INSTANCE.getMacroName();
         String str = val2 < 96L ? "broken" : "exploded";
         NebulaChatLogger.logText(macroName, "Glyph " + str + " after " + val + "t (server " + val2 + "t)");
         return true;
      }
   }

   public static final boolean matchesItems(List list, ArmorStand armorStand) {
      if (!SlayerBossEntityTracker.INSTANCE.canHandleEntitySecondary(armorStand)) {
         boolean flag;
         label47: {
            Component customName = armorStand.getCustomName();
            if (customName != null) {
               String text = customName.getString();
               if (text != null) {
                  String str = text;
                  Iterable iterable = list;
                  if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                     flag = false;
                  } else {
                     Iterator it = iterable.iterator();

                     flag = false;
                     while (it.hasNext()) {

                        Object obj = it.next();
                        String text2 = (String)obj;
                        if (str.startsWith(text2)) {
                           flag = true;
                           break;
                        }
                     }
                  }

                  break label47;
               }
            }

            flag = false;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

public static enum UnknownOption {
      UNKNOWN,
      SHIELD,
      DAMAGE,
      WINDOW,
      BEAMS;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class ConsumerCallback implements Function1 {
      public static final VoidgloomBossTracker.ConsumerCallback INSTANCE = new VoidgloomBossTracker.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof Guardian;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class TimestampHolder {
      public final long timestamp;
      public final Vec3 vec;

      public TimestampHolder(long timestamp2, Vec3 vec2) {
         this.timestamp = timestamp2;
         this.vec = vec2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final Vec3 getVec() {
         return this.vec;
      }
   }

   public static final class TimestampHolderPrimary {
      public final long timestamp;
      public final long timestampPrimary;
      public final double distance;
      public final boolean enabled;

      public TimestampHolderPrimary(long timestamp2, long timestampPrimary2, double distance2) {
         super();
         this.timestamp = timestamp2;
         this.timestampPrimary = timestampPrimary2;
         this.distance = distance2;
         this.enabled = this.distance < 33.333333333333336;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final long getTimestampPrimary() {
         return this.timestampPrimary;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }
   }

   public static final class BlockPosHolder {
      public final BlockPos blockPos;
      public final long timestamp;
      public final long timestampPrimary;

      public BlockPosHolder(BlockPos blockPos2, long timestamp2, long timestampPrimary2) {
         this.blockPos = blockPos2;
         this.timestamp = timestamp2;
         this.timestampPrimary = timestampPrimary2;
      }

      public final BlockPos getBlockPos() {
         return this.blockPos;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final long getTimestampPrimary() {
         return this.timestampPrimary;
      }
   }

   public static final class ConsumerCallbackPrimary implements Function1 {
      public static final VoidgloomBossTracker.ConsumerCallbackPrimary INSTANCE = new VoidgloomBossTracker.ConsumerCallbackPrimary();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class ConsumerCallbackSecondary implements Function1 {
      public final Vec3 vec;
      public final double distance;

      public ConsumerCallbackSecondary(Vec3 vec2, double distance2) {
         this.vec = vec2;
         this.distance = distance2;
      }

      public final Boolean resolveFlagForEntity(Entity entity) {
         return entity.position().distanceTo(this.vec) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForEntity((Entity)obj);
      }
   }

   public static final class TimestampHolderSecondary {
      public final long timestamp;
      public final int count;

      public TimestampHolderSecondary(long timestamp2, int count2) {
         this.timestamp = timestamp2;
         this.count = count2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final int getCount() {
         return this.count;
      }
   }
}
