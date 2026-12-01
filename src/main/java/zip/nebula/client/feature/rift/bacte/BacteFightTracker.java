package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class BacteFightTracker {
   public static final BacteFightTracker INSTANCE = new BacteFightTracker();
   public static final Regex BOSS_NAMETAG_REGEX = new Regex("^(B|Ba|Bac|Bact|Bacte) ([\\d,]+)/([\\d,]+)");
   public static final Regex GROWING_PHASE_REGEX = new Regex("^(?:B|Ba|Bac|Bact) is growing into (Ba|Bac|Bact|Bacte)!$");
   public static final Regex VULNERABLE_REGEX = new Regex("^(B|Ba|Bac|Bact|Bacte) is vulnerable!! Strike it while it's smol!$");
   public static final Regex ROOTING_TENTACLES_REGEX = new Regex("^(?:B|Ba|Bac|Bact|Bacte) is rooting (\\d+) tentacles? into the ground!$");
   public static final Regex CASTING_ABILITY_REGEX = new Regex("^(?:B|Ba|Bac|Bact|Bacte) is (?:also )?casting (Spikes Pandemoglob|Malign Sliceline)!$");
   public static final Regex SLIME_DAMAGE_REGEX = new Regex("^Slime removed (\\d+)s\\S* from you using (.+)!$");
   public static final Regex OUT_OF_ARENA_REGEX = new Regex("^\u26a0 Get back in the arena or you will DIE(!+) \u26a0$");
   public static BacteFightTracker.FightState fightState = BacteFightTracker.FightState.GONE;
   public static Slime bossEntity;
   public static BacteFightTracker.BossPhase bossPhase;
   public static int bossHp;
   public static List minionSlimes = CollectionsKt.emptyList();
   public static List tentacles = CollectionsKt.emptyList();
   public static List blobbercysts = CollectionsKt.emptyList();
   public static List nearbyPlayers = CollectionsKt.emptyList();
   public static List slimecopterEntities = CollectionsKt.emptyList();
   public static BacteFightTracker.BossPhase vulnerablePhase;
   public static Long shrinkStartTick;
   public static Long growthEndTick;
   public static Long tentacleRootTick;
   public static Long killedTick;
   public static final LinkedHashMap DAMAGE_TAKEN_BY_SOURCE = new LinkedHashMap();
   public static boolean hasFightStarted;
   public static final HashMap TENTACLE_HIT_COUNTS = new HashMap();
   public static final HashMap ENTITY_LAST_HIT_TICK = new HashMap();
   public static final HashMap MINION_MOTION_TRACKER = new HashMap();
   public static int lastBossSize;
   public static long lastShrinkStepTick;
   public static int killZoneWarningLevel;
   public static Long lastKillZoneWarningTick;

   public final BacteFightTracker.FightState getFightState() {
      return fightState;
   }

   private void setFightState(BacteFightTracker.FightState fightState2) {
      if (fightState != fightState2) {
         NebulaChatLogger.logText("Bacte Fight", fightState + " -> " + fightState2);
      }

      fightState = fightState2;
   }

   public final Slime getBossEntity() {
      return bossEntity;
   }

   public final BacteFightTracker.BossPhase getBossPhase() {
      return bossPhase;
   }

   private void setBossPhase(BacteFightTracker.BossPhase bossPhase2) {
      if (bossPhase != bossPhase2) {
         String str;
         label27: {
            if (bossPhase != null) {
               str = bossPhase.getDisplayName();
               if (str != null) {
                  break label27;
               }
            }

            str = "-";
         }

         String text;
         label22: {
            if (bossPhase2 != null) {
               text = bossPhase2.getDisplayName();
               if (text != null) {
                  break label22;
               }
            }

            text = "-";
         }

         NebulaChatLogger.logText("Bacte Fight", "Phase " + str + " -> " + text);
      }

      bossPhase = bossPhase2;
   }

   public final int getBossHp() {
      return bossHp;
   }

   public final List getMinionSlimes() {
      return minionSlimes;
   }

   public final List getTentacles() {
      return tentacles;
   }

   private void setTentacles(List list) {
      if (tentacles.size() != list.size()) {
         NebulaChatLogger.logText("Bacte Fight", "Tentacles " + tentacles.size() + " -> " + list.size());
      }

      tentacles = list;
   }

   public final List getBlobbercysts() {
      return blobbercysts;
   }

   private void setBlobbercysts(List list) {
      if (blobbercysts.size() != list.size()) {
         NebulaChatLogger.logText("Bacte Fight", "Blobbercysts " + blobbercysts.size() + " -> " + list.size());
      }

      blobbercysts = list;
   }

   public final List getNearbyPlayers() {
      return nearbyPlayers;
   }

   public final List getSlimecopterEntities() {
      return slimecopterEntities;
   }

   private void setSlimecopterEntities(List list) {
      if (slimecopterEntities.isEmpty() != list.isEmpty()) {
         NebulaChatLogger.logText("Bacte Fight", list.isEmpty() ? "Slimecopter gone" : "Slimecopter seen");
      }

      slimecopterEntities = list;
   }

   public final Long getGrowthEndTick() {
      return growthEndTick;
   }

   public final Long getTentacleRootTick() {
      return tentacleRootTick;
   }

   public final Long getKilledTick() {
      return killedTick;
   }

   public final LinkedHashMap getDAMAGE_TAKEN_BY_SOURCE() {
      return DAMAGE_TAKEN_BY_SOURCE;
   }

   public final boolean isBossVulnerable() {
      return vulnerablePhase != null;
   }

   public final boolean isBossShrinking() {
      return shrinkStartTick != null;
   }

   public final Long getRespawnTicksRemaining(long longVal) {
      Long val;
      if (killedTick != null) {
         long val2 = killedTick.longValue();
         val = val2 + (long)3740 - longVal;
      } else {
         val = null;
      }

      return val;
   }

   public final int getActiveKillZoneWarningLevel(long longVal) {
      if (lastKillZoneWarningTick != null) {
         Long val = lastKillZoneWarningTick;
         long val2 = val.longValue();
         if ((longVal - val2 < 600L ? val : null) != null) {
            long val3 = (longVal - val2 < 600L ? val : null).longValue();
            return killZoneWarningLevel;
         }
      }

      return 0;
   }

   public final void tickScan(long longVal2) {
      if (MinecraftAccessor.getLevel() != null) {
         Slime slime;
         if (bossEntity != null) {
            Slime slime2 = bossEntity;
            slime = slime2.isAlive() && slime2.getBoundingBox().intersects(BacteArenaOverlayFeature.INSTANCE.getREGION_BOUNDS()) ? slime2 : null;
         } else {
            slime = null;
         }

         Slime slime3 = slime;
         MatchResult match;
         if (slime3 != null) {
            match = this.matchBossNametag(slime3);
         } else {
            match = null;
         }

         MatchResult match2 = match;
         Slime slime4 = null;
         MatchResult match3 = null;
         ArrayList list = new ArrayList();
         ArrayList list2 = new ArrayList();
         ArrayList list3 = new ArrayList();
         ArrayList list4 = new ArrayList();

         for (Entity entity : ((Iterable<Entity>)(KotlinResultUtils.iterable(MobHeadTextureUtil.resolveSequenceForBounds(BacteArenaOverlayFeature.INSTANCE.getREGION_BOUNDS()))))) {
            if (entity.isAlive()) {
               if (entity instanceof RemotePlayer) {
                  if (!MobHeadTextureUtil.matchesPlayerPrimary((Player)entity)) {
                     if (Objects.equals(StringsKt.trim(((RemotePlayer)entity).getGameProfile().name()).toString(), "Blobbercyst")) {
                        list3.add(entity);
                     }
                  } else if (BacteArenaOverlayFeature.canShowOverlayFeature(BacteArenaOverlayFeature.INSTANCE, entity.position(), 0.0, 2, null)) {
                     list4.add(entity);
                  }
               } else if (entity instanceof Slime) {
                  if (((Slime)entity).getSize() == 3 && ((Slime)entity).getMaxHealth() == 42.0F) {
                     list.add(
                        new BacteFightTracker.MinionSlime((Slime)entity, (int)((float)Math.ceil((double)((Slime)entity).getHealth())), this.isMinionLaunched((Slime)entity, longVal2))
                     );
                  } else {
                     MatchResult match4;
                     if (match2 == null) {
                        match4 = this.matchBossNametag((Slime)entity);
                     } else {
                        match4 = entity == slime3 ? match2 : null;
                     }

                     MatchResult match5 = match4;
                     if (match5 != null) {
                        slime4 = (Slime)entity;
                        match3 = match5;
                     } else if (((Slime)entity).getSize() > 3) {
                        list2.add(entity);
                     }
                  }
               }
            }
         }

         Set keys = MINION_MOTION_TRACKER.keySet();
         Iterable iterable = list;
         Set set = keys;
         Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime)item;
            list5.add(minionSlime.getEntity().getId());
         }

         set.retainAll(CollectionsKt.toSet((List)list5));
         final kotlin.jvm.functions.Function1 captured1 = longVal -> BacteFightTracker.isHitEntryExpired(longVal2, (java.lang.Long) longVal);
         ENTITY_LAST_HIT_TICK.values().removeIf(((java.util.function.Predicate) arg -> BacteFightTracker.invokeRemovalPredicate(captured1, arg)));
         if (!Objects.equals(slime4 != null ? slime4.getId() : null, bossEntity != null ? bossEntity.getId() : null)) {
            if (slime4 != null) {
               this.onBossEntityChanged(slime4);
            } else {
               NebulaChatLogger.logText("Bacte Fight", "Boss lost");
            }
         }

         bossEntity = slime4;
         if (match3 != null) {
            INSTANCE.setBossPhase(BacteFightTracker.BossPhase.Companion.fromName((String)match3.getGroupValues().get(1)));
            bossHp = INSTANCE.parseCommaInt((String)match3.getGroupValues().get(2));
         }

         if (slime4 != null) {
            INSTANCE.trackBossShrinking(slime4, longVal2);
         }

         minionSlimes = list;
         ArrayList list6 = new ArrayList();
         List list7 = CollectionsKt.emptyList();

         for (List list8 : ((Iterable<java.util.List>)(this.groupContiguousSlimeChains(list2)))) {
            Slime slime5 = (Slime)CollectionsKt.first(list8);
            if (list8.size() == 16) {
               Iterable iterable2 = list8;
               boolean flag;
               if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                  flag = true;
               } else {
                  label308: {
                     for (Object item2 : iterable2) {
                        Slime slime6 = (Slime)item2;
                        if (!(slime6.getY() < 67.0)) {
                           flag = false;
                           break label308;
                        }
                     }

                     flag = true;
                  }
               }

               if (flag) {
                  list7 = list8;
                  continue;
               }
            }

            if (slime5.getY() >= 67.0 && BacteArenaOverlayFeature.INSTANCE.computeShowOverlay(slime5.getX(), slime5.getZ()) >= 6.0) {
               Collection collection = list6;
               Integer intVal = (Integer)TENTACLE_HIT_COUNTS.get(slime5.getId());
               collection.add(new BacteFightTracker.Tentacle(list8, intVal != null ? intVal : 0));
            }
         }

         this.setTentacles(list6);
         this.setSlimecopterEntities(list7);
         Set keys2 = TENTACLE_HIT_COUNTS.keySet();
         Iterable iterable3 = list6;
         set = keys2;
         Collection list9 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));

         for (Object item3 : iterable3) {
            BacteFightTracker.Tentacle tentacle = (BacteFightTracker.Tentacle)item3;
            list9.add(tentacle.getBaseSegment().getId());
         }

         set.retainAll(CollectionsKt.toSet((List)list9));
         this.setBlobbercysts(list3);
         nearbyPlayers = list4;
         BacteFightTracker.BossPhase bossPhase2 = vulnerablePhase;
         BacteFightTracker.BossPhase bossPhase3 = bossPhase;
         if (bossPhase2 != null && bossPhase3 != null && (bossPhase3.ordinal() > bossPhase2.ordinal() || bossHp <= bossPhase2.getVulnerableHpFloor())) {
            NebulaChatLogger.logText("Bacte Fight", "Vulnerable window over at " + bossHp + " HP");
            vulnerablePhase = null;
         }

         Slime slime7 = bossEntity;
         if (slime7 != null
            && (
               !tentacles.isEmpty()
                  || !blobbercysts.isEmpty()
                  || this.isBossVulnerable()
                  || bossPhase != BacteFightTracker.BossPhase.B
                  || slime7.getSize() >= 13
            )) {
            if (!hasFightStarted) {
               NebulaChatLogger.logText("Bacte Fight", "Fight started (" + this.describeFightStartTrigger(slime7) + ")");
            }

            hasFightStarted = true;
         }

         this.setFightState(
            slime7 == null
               ? (killedTick != null ? BacteFightTracker.FightState.KILLED : BacteFightTracker.FightState.GONE)
               : (!hasFightStarted && slime7.getSize() < 13 ? BacteFightTracker.FightState.FEEDING : BacteFightTracker.FightState.FIGHTING)
         );
      }
   }

   public final void handleChatMessage(String str, long longVal) {
      MatchResult match = GROWING_PHASE_REGEX.matchEntire(str);
      if (match != null) {
         vulnerablePhase = null;
         shrinkStartTick = null;
         tentacleRootTick = null;
         growthEndTick = Objects.equals(match.getGroupValues().get(1), BacteFightTracker.BossPhase.BACTE.getDisplayName()) ? null : longVal + (long)64;
      } else {
         match = VULNERABLE_REGEX.matchEntire(str);
         if (match == null) {
            match = ROOTING_TENTACLES_REGEX.matchEntire(str);
            if (match != null) {
               tentacleRootTick = longVal;
               NebulaChatLogger.logText("Bacte Fight", "Rooting " + match.getGroupValues().get(1) + " tentacles");
            } else {
               match = CASTING_ABILITY_REGEX.matchEntire(str);
               if (match != null) {
                  NebulaChatLogger.logText("Bacte Fight", "Casting " + match.getGroupValues().get(1));
               } else {
                  match = SLIME_DAMAGE_REGEX.matchEntire(str);
                  if (match != null) {
                     String text = (String)match.getGroupValues().get(2);
                     Map map = DAMAGE_TAKEN_BY_SOURCE;
                     Integer intVal = (Integer)DAMAGE_TAKEN_BY_SOURCE.get(text);
                     Integer intVal2 = (intVal != null ? intVal : 0) + Integer.parseInt((String)match.getGroupValues().get(1));
                     map.put(text, intVal2);
                     NebulaChatLogger.logText("Bacte Fight", "Hit by " + text + ", -" + match.getGroupValues().get(1) + "s");
                  } else {
                     match = OUT_OF_ARENA_REGEX.matchEntire(str);
                     if (match != null) {
                        killZoneWarningLevel = ((String)match.getGroupValues().get(1)).length();
                        lastKillZoneWarningTick = longVal;
                        NebulaChatLogger.logText("Bacte Fight", "Kill-zone warning " + killZoneWarningLevel + "/12");
                     } else {
                        if (Objects.equals(str, "BACTE DOWN!")) {
                           killedTick = longVal;
                           vulnerablePhase = null;
                           shrinkStartTick = null;
                           growthEndTick = null;
                           NebulaChatLogger.logText("Bacte Fight", "Killed");
                        }
                     }
                  }
               }
            }
         } else {
            BacteFightTracker.BossPhase bossPhase2;
            String text2;
            label66: {
               bossPhase2 = BacteFightTracker.BossPhase.Companion.fromName((String)match.getGroupValues().get(1));
               vulnerablePhase = bossPhase2;
               if (shrinkStartTick != null) {
                  long val = shrinkStartTick.longValue();
                  text2 = " after " + (longVal - val) + "t of shrinking";
                  if (" after " + (longVal - val) + "t of shrinking" != null) {
                     break label66;
                  }
               }

               text2 = "";
            }

            String text3 = text2;
            shrinkStartTick = null;
            NebulaChatLogger.logText("Bacte Fight", "Vulnerable until " + (bossPhase2 != null ? bossPhase2.getVulnerableHpFloor() : null) + " HP" + text3);
         }
      }
   }

   public final void recordEntityHit(int idx, long longVal) {
      ENTITY_LAST_HIT_TICK.put(idx, longVal);
      Iterable iterable = tentacles;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = true;
      } else {
         label51: {
            for (Object item : iterable) {
               BacteFightTracker.Tentacle tentacle = (BacteFightTracker.Tentacle)item;
               if (tentacle.getBaseSegment().getId() == idx) {
                  flag = false;
                  break label51;
               }
            }

            flag = true;
         }
      }

      if (!flag) {
         Map map = TENTACLE_HIT_COUNTS;
         Integer intVal = idx;
         Integer intVal2 = (Integer)TENTACLE_HIT_COUNTS.get(idx);
         Integer intVal3 = (intVal2 != null ? intVal2 : 0) + 1;
         map.put(intVal, intVal3);
      }
   }

   public final Long getLastHitTick(int idx) {
      return (Long)ENTITY_LAST_HIT_TICK.get(idx);
   }

   public final void reset() {
      bossEntity = null;
      this.setBossPhase(null);
      bossHp = 0;
      minionSlimes = CollectionsKt.emptyList();
      this.setTentacles(CollectionsKt.emptyList());
      this.setBlobbercysts(CollectionsKt.emptyList());
      nearbyPlayers = CollectionsKt.emptyList();
      this.setSlimecopterEntities(CollectionsKt.emptyList());
      vulnerablePhase = null;
      shrinkStartTick = null;
      lastBossSize = 0;
      killZoneWarningLevel = 0;
      lastKillZoneWarningTick = null;
      growthEndTick = null;
      tentacleRootTick = null;
      killedTick = null;
      DAMAGE_TAKEN_BY_SOURCE.clear();
      hasFightStarted = false;
      TENTACLE_HIT_COUNTS.clear();
      ENTITY_LAST_HIT_TICK.clear();
      MINION_MOTION_TRACKER.clear();
      this.setFightState(BacteFightTracker.FightState.GONE);
   }

   private void onBossEntityChanged(Slime slime) {
      NebulaChatLogger.logText("Bacte Fight", "Boss #" + slime.getId() + ", size " + slime.getSize());
      lastBossSize = slime.getSize();
      shrinkStartTick = null;
      if (bossEntity != null || killedTick != null) {
         killedTick = null;
         vulnerablePhase = null;
         growthEndTick = null;
         tentacleRootTick = null;
         DAMAGE_TAKEN_BY_SOURCE.clear();
         hasFightStarted = false;
         TENTACLE_HIT_COUNTS.clear();
      }
   }

   private void trackBossShrinking(Slime slime, long longVal) {
      int size = slime.getSize();
      int idx = lastBossSize;
      lastBossSize = size;
      if (size < idx && idx > 2 && !this.isBossVulnerable()) {
         lastShrinkStepTick = longVal;
         if (shrinkStartTick == null) {
            shrinkStartTick = longVal;
            NebulaChatLogger.logText("Bacte Fight", "Shrinking from size " + idx + ", vulnerable in about " + (size - 2) * 6 + "t");
         }
      } else if (shrinkStartTick != null) {
         long val = shrinkStartTick;
         if (size > idx || longVal - lastShrinkStepTick > 20L) {
            long val2 = longVal - val;
            NebulaChatLogger.logText("Bacte Fight", "Stopped shrinking at size " + size + " after " + val2 + "t");
            shrinkStartTick = null;
         }
      }
   }

   private MatchResult matchBossNametag(Slime slime) {
      Entity entity = slime.level().getEntity(slime.getId() + 1);
      if (entity instanceof ArmorStand) {
         Component customName = (entity instanceof ArmorStand ? (ArmorStand)entity : null).getCustomName();
         if (customName != null) {
            String text = customName.getString();
            if (text != null) {
               String str = text;
               return KotlinStringUtils.regexFind(BOSS_NAMETAG_REGEX, StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString());
            }
         }
      }

      return null;
   }

   private List groupContiguousSlimeChains(List list) {
      ArrayList list2 = new ArrayList();
      Iterable iterable = list;

      for (Slime slime : ((Iterable<Slime>)(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Slime cmpSlime = (Slime)_cmpA1;
         Comparable cmpId = cmpSlime.getId();
         cmpSlime = (Slime)_cmpB1;
         Comparable cmpComparable = cmpId;
         return ComparisonsKt.compareValues(cmpComparable, cmpSlime.getId());
      }))))) {
         List list3 = (List)CollectionsKt.lastOrNull(list2);
         Slime slime2 = list3 != null ? (Slime)CollectionsKt.last(list3) : null;
         if (slime2 != null && slime.getId() == slime2.getId() + 1 && (double)slime.distanceTo(slime2) <= 5.0) {
            ((Collection)CollectionsKt.last(list2)).add(slime);
         } else {
            Collection collection = list2;
            Slime[] slimes = new Slime[]{slime};
            collection.add(CollectionsKt.mutableListOf(slimes));
         }
      }

      return list2;
   }

   private boolean isMinionLaunched(Slime slime, long longVal) {
      Vec3 vec = BacteEntityPositionUtil.resolvePosition(slime);
      BacteFightTracker.MotionSample motionSample = (BacteFightTracker.MotionSample)MINION_MOTION_TRACKER.get(slime.getId());
      if (motionSample == null) {
         MINION_MOTION_TRACKER.put(slime.getId(), new BacteFightTracker.MotionSample(vec, longVal, 0.0));
         return false;
      } else if (!Objects.equals(vec, motionSample.getPosition())) {
         long val = RangesKt.coerceAtLeast(longVal - motionSample.getTick(), 1L);
         boolean flag = Math.abs(vec.y - motionSample.getPosition().y) / (double)val < 0.02;
         double value = flag ? Math.hypot(vec.x - motionSample.getPosition().x, vec.z - motionSample.getPosition().z) / (double)val : 0.0;
         MINION_MOTION_TRACKER.put(slime.getId(), new BacteFightTracker.MotionSample(vec, longVal, value));
         return value > 0.5;
      } else {
         return motionSample.getHorizontalSpeed() > 0.5 && longVal - motionSample.getTick() <= 6L;
      }
   }

   private String describeFightStartTrigger(Slime slime) {
      return !tentacles.isEmpty()
         ? "a tentacle"
         : (
            !blobbercysts.isEmpty()
               ? "a Blobbercyst"
               : (
                  this.isBossVulnerable()
                     ? "vulnerable"
                     : (
                        bossPhase != BacteFightTracker.BossPhase.B
                           ? "phase " + (bossPhase != null ? bossPhase.getDisplayName() : null)
                           : "B at size " + slime.getSize()
                     )
               )
         );
   }

   private int parseCommaInt(String str) {
      Integer parsedInt = StringsKt.toIntOrNull(str.replace(",", ""));
      return parsedInt != null ? parsedInt : 0;
   }

   public static final boolean isHitEntryExpired(long longVal, Long longVal2) {
      return longVal - longVal2 > 200L;
   }

   public static final boolean invokeRemovalPredicate(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   static {
   }




   public static final class MinionSlime {
      public final Slime entity;
      public final int health;
      public final boolean isLaunched;
      public final boolean isDamaged;

      public MinionSlime(Slime entity2, int health2, boolean isLaunched2) {
         super();
         this.entity = entity2;
         this.health = health2;
         this.isLaunched = isLaunched2;
         this.isDamaged = (float)this.health < this.entity.getMaxHealth();
      }

      public final Slime getEntity() {
         return this.entity;
      }

      public final int getHealth() {
         return this.health;
      }

      public final boolean isLaunched() {
         return this.isLaunched;
      }

      public final boolean isDamaged() {
         return this.isDamaged;
      }
   }

   public static enum BossPhase {
      B("B", 4, 800),
      BA("Ba", 4, 600),
      BAC("Bac", 4, 400),
      BACT("Bact", 3, 200),
      BACTE("Bacte", null, 0);

      public static final BacteFightTracker.BossPhase.CompanionHandler Companion = new BacteFightTracker.BossPhase.CompanionHandler(null);
      public final String displayName;
      public final Integer tentacleCount;
      public final int vulnerableHpFloor;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private BossPhase(String displayName2, Integer tentacleCount2, int vulnerableHpFloor2) {
         this.displayName = displayName2;
         this.tentacleCount = tentacleCount2;
         this.vulnerableHpFloor = vulnerableHpFloor2;
      }

      public final String getDisplayName() {
         return this.displayName;
      }

      public final Integer getTentacleCount() {
         return this.tentacleCount;
      }

      public final int getVulnerableHpFloor() {
         return this.vulnerableHpFloor;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }


      public static final class CompanionHandler {
         public CompanionHandler() {
         }

         public final BacteFightTracker.BossPhase fromName(String str) {
            Iterable entries = BacteFightTracker.BossPhase.getEntries();
            Iterator it = entries.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {
                  Object item = it.next();
                  BacteFightTracker.BossPhase bossPhase2 = (BacteFightTracker.BossPhase)item;
                  if (!Objects.equals(bossPhase2.getDisplayName(), str)) {
                     continue;
                  }

                  obj = item;
                  break;
               }

            return (BacteFightTracker.BossPhase)obj;
         }

         public CompanionHandler(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public static final class MotionSample {
      public final Vec3 position;
      public final long tick;
      public final double horizontalSpeed;

      public MotionSample(Vec3 position2, long tick2, double horizontalSpeed2) {
         this.position = position2;
         this.tick = tick2;
         this.horizontalSpeed = horizontalSpeed2;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final long getTick() {
         return this.tick;
      }

      public final double getHorizontalSpeed() {
         return this.horizontalSpeed;
      }
   }

   public static final class Tentacle {
      public final List segments;
      public final int hitCount;

      public Tentacle(List segments2, int hitCount2) {
         this.segments = segments2;
         this.hitCount = hitCount2;
      }

      public final List getSegments() {
         return this.segments;
      }

      public final int getHitCount() {
         return this.hitCount;
      }

      public final Slime getBaseSegment() {
         return (Slime)CollectionsKt.first(this.segments);
      }
   }

   public static enum FightState {
      GONE,
      FEEDING,
      FIGHTING,
      KILLED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

}
