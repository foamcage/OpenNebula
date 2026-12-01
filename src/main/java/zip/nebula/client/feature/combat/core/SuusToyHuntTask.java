package zip.nebula.client.feature.combat.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.combat.crimson.CrimsonFetchNpc;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
import zip.nebula.client.feature.combat.crimson.CrimsonIsleMobType;
import zip.nebula.client.feature.combat.crimson.CrimsonNpcClickTask;
import zip.nebula.client.feature.combat.crimson.FactionNpcQuestTask;
import zip.nebula.client.feature.combat.crimson.FactionTravelHelper;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
public final class SuusToyHuntTask implements FactionNpcQuestTask {
   public final CombatStrategy combatNavigator;
   public final int counter;
   public final FactionTravelHelper factionTravelHelper;
   public final long lastTimestamp;
   public final CrimsonFetchNpc crimsonNpc;
   public final BlockPos targetPos;
   public final String label;
   public final boolean active;
   public long activeLastTimestamp;
   public SuusToyHuntTask.HuntState huntState;
   public boolean currentActive;
   public String activeLabel;
   public Boolean flag;
   public CrimsonIsleMobType crimsonIsleMobType;
   public int activeCounter;
   public List items;
   public int currentCounter;
   public int primaryCounter;
   public String currentLabel;
   public LivingEntity livingEntity;
   public final HashSet visitedSet;
   public final CrimsonNpcClickTask npcInteractionHelper;
   public final CooldownTimer cooldownTimer;
   public final CooldownTimer activeCooldownTimer;
   public final CooldownTimer currentCooldownTimer;
   public final CooldownTimer primaryCooldownTimer;
   public static final Regex MATCH_REGEX = new Regex("\u00a7k[^\u00a7]*");
   public static final List ITEMS;
   public static final Regex SUUS_DIALOGUE_REGEX = new Regex("^\\[NPC] Suus: (?:Such an expensive toy|My little Turd has such a lovely voice|You found his toy)");
   public static final Regex ACTIVE_SUUS_DIALOGUE_REGEX = new Regex(
      "^\\[NPC] Suus: (?:The monsters ate his toy|I don't think he will ever calm down|This kid is a handful)"
   );
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(7, DurationUnit.SECONDS);
   public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
   public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(40, DurationUnit.SECONDS);

   public SuusToyHuntTask(CombatStrategy combatNavigator2, int counter2, FactionTravelHelper factionTravelHelper2, long lastTimestamp2) {
      this.combatNavigator = combatNavigator2;
      this.counter = counter2;
      this.factionTravelHelper = factionTravelHelper2;
      this.lastTimestamp = lastTimestamp2;
      this.crimsonNpc = CrimsonFetchNpc.SUUS;
      this.targetPos = this.getQuestNpc().getBlockPosPrimary();
      this.label = this.getQuestNpc().getLabel();
      this.active = true;
      this.activeLastTimestamp = KotlinStdlib.durationZero();
      this.huntState = SuusToyHuntTask.HuntState.ASK;
      this.items = CollectionsKt.emptyList();
      this.visitedSet = new HashSet();
      this.npcInteractionHelper = new CrimsonNpcClickTask(this.getQuestNpc());
      this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
      this.activeCooldownTimer = new CooldownTimer(this.lastTimestamp);
      this.currentCooldownTimer = new CooldownTimer(ACTIVE_TIMEOUT_DURATION);
      this.primaryCooldownTimer = new CooldownTimer(CURRENT_TIMEOUT_DURATION);
   }

   @Override
   public CrimsonFetchNpc getQuestNpc() {
      return this.crimsonNpc;
   }

   @Override
   public String getStatusText() {
      if (this.activeLabel != null) {
         String activeLabel2 = this.activeLabel;
         if ("Hunting " + activeLabel2 + " for a Toy, " + this.activeCounter + " killed" != null) {
            return ("Hunting " + activeLabel2 + " for a Toy, " + this.activeCounter + " killed");
         }
      }

      return "Asking Suus about the Toy";
   }

   @Override
   public BlockPos getTargetPos() {
      return this.targetPos;
   }

   @Override
   public String getSubStatus() {
      return this.label;
   }

   @Override
   public boolean requiresWeaponSwap() {
      return this.active;
   }

   @Override
   public boolean isCombatActive() {
      return this.huntState == SuusToyHuntTask.HuntState.ROAM;
   }

   @Override
   public long getCooldownDuration() {
      return this.activeLastTimestamp;
   }

   private void handleFactionHunt(SuusToyHuntTask.HuntState huntState2) {
      if (this.huntState != huntState2) {
         NebulaChatLogger.logText("Faction Hunt", this.huntState + " -> " + huntState2);
      }

      this.huntState = huntState2;
   }

   private boolean shouldToyHunt() {
      String labelPrimary = this.getQuestNpc().getLabelPrimary();
      if (labelPrimary == null) {
         labelPrimary = "";
      }

      return SkyBlockMenuHelper.INSTANCE.findCountAlt(labelPrimary) > 0;
   }

   @Override
   public void startQuest() {
      String text = CrimsonFactionProgressStore.INSTANCE.getText();
      int idx = this.counter + 1;
      String str = KotlinStdlib.durationToString(this.lastTimestamp);
      int index = idx;
      String text2 = text;
      NebulaChatLogger.logText(
         "Faction Hunt", "Asking Suus about the Toy: the saved mob is " + text2 + ", weapon in hotbar slot " + index + ", timeout " + str
      );
      CrimsonNpcClickTask.invokeWithDefaults(this.npcInteractionHelper, false, 1, null);
   }

   @Override
   public TaskStepResult tickQuest() {
      String currentLabel2 = this.currentLabel;
      if (currentLabel2 != null) {
         return new TaskStepResult.Failed(currentLabel2);
      } else if (this.shouldToyHunt()) {
         return this.resolveFactionHunt();
      } else if (this.huntState == SuusToyHuntTask.HuntState.ASK) {
         return this.resolveStepResult();
      } else if (CooldownTimer.hasElapsedWithDefaults(this.activeCooldownTimer, false, 1, null)) {
         int activeCounter2 = this.activeCounter;
         String activeLabel2 = this.activeLabel;
         long val = KotlinReflectBridge.Duration_getInWholeMinutes_impl(this.lastTimestamp);
         String str = activeLabel2;
         int idx = activeCounter2;
         return new TaskStepResult.Failed("No Toy from " + idx + " " + str + "s in " + val + " minutes");
      } else if (this.huntState == SuusToyHuntTask.HuntState.ROAM) {
         return this.resolveStepResultSafe();
      } else {
         if (this.livingEntity != null) {
            LivingEntity livingEntity2 = this.livingEntity;
            if (CooldownTimer.hasElapsedWithDefaults(this.primaryCooldownTimer, false, 1, null)) {
               this.handleLivingEntity(livingEntity2, "it took over " + KotlinStdlib.durationToString(CURRENT_TIMEOUT_DURATION));
            }
         }

         return TaskStepResult.Running.INSTANCE;
      }
   }

   private TaskStepResult resolveFactionHunt() {
      NebulaChatLogger.logText("Faction Hunt", "Got a Toy after " + this.activeCounter + " kills");
      this.cleanup();
      return TaskStepResult.Done.INSTANCE;
   }

   private TaskStepResult resolveStepResult() {
      if (!this.currentActive) {
         TaskStepResult state = this.npcInteractionHelper.getState();
         if (!Objects.equals(state, TaskStepResult.Done.INSTANCE)) {
            return state;
         } else {
            this.currentActive = true;
            NebulaChatLogger.logText(
               "Faction Hunt", "Clicked Suus, waiting up to " + KotlinStdlib.durationToString(TIMEOUT_DURATION) + " for the mob's name"
            );
            this.cooldownTimer.reset();
            return TaskStepResult.Running.INSTANCE;
         }
      } else {
         String activeLabel2 = this.activeLabel;
         if (activeLabel2 == null && !Objects.equals(this.flag, false) && !CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
            return TaskStepResult.Running.INSTANCE;
         } else {
            String str = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
            Boolean matched = this.flag;
            String text = CrimsonFactionProgressStore.INSTANCE.getText();
            Boolean boolVal = matched;
            NebulaChatLogger.logText("Faction Hunt", str + " after the click: named " + activeLabel2 + ", lost " + boolVal + ", the saved mob is " + text);
            if (activeLabel2 != null) {
               return this.resolveStepResult(activeLabel2);
            } else {
               if (Objects.equals(this.flag, false)) {
                  CrimsonFactionProgressStore.INSTANCE.logText(null);
               }

               String text2 = CrimsonFactionProgressStore.INSTANCE.getText();
               if (text2 != null) {
                  String text3 = text2;
                  text2 = Objects.equals(this.flag, true) ? text3 : null;
                  if (text2 != null) {
                     String text4 = text2;
                     return this.resolveStepResult(text4);
                  }
               }

               return this.resolveStepResultNow();
            }
         }
      }
   }

   private TaskStepResult resolveStepResultNow() {
      Boolean matched = this.flag;
      String str;
      if (Objects.equals(matched, false)) {
         str = "Suus has the Toy back";
      } else if (Objects.equals(matched, true)) {
         str = "Suus didn't say which mob ate the Toy";
      } else {
         if (matched != null) {
            throw new NoWhenBranchMatchedException();
         }

         str = "Suus said nothing about the Toy";
      }

      String text = str;
      NebulaChatLogger.logText(
         "Faction Hunt", text + ", asking again in " + KotlinStdlib.durationToString(FactionNpcQuestTask.defaults.getDURATION())
      );
      this.activeLastTimestamp = FactionNpcQuestTask.defaults.getDURATION();
      return TaskStepResult.Done.INSTANCE;
   }

   private TaskStepResult resolveStepResult(String activeLabel2) {
      this.activeLabel = activeLabel2;
      CrimsonIsleMobType crimsonIsleMobType2 = CrimsonIsleMobType.Companion.resolveCrimsonIsleMobType(activeLabel2);
      if (crimsonIsleMobType2 == null) {
         return new TaskStepResult.Failed("Suus wants a " + activeLabel2 + ", and the macro doesn't know where they live");
      } else {
         CrimsonIsleMobType crimsonIsleMobType3 = crimsonIsleMobType2;
         if (crimsonIsleMobType3.getItems().isEmpty()) {
            return new TaskStepResult.Failed("Suus wants a " + activeLabel2 + " (" + crimsonIsleMobType3.getActiveLabel() + "), which the macro can't hunt");
         } else {
            this.crimsonIsleMobType = crimsonIsleMobType3;
            this.items = crimsonIsleMobType3.getItems();
            Iterable indices = CollectionsKt.getIndices(this.items);
            Iterator it = indices.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            } else {
               int idx = ((IntIterator)it).nextInt();
               int index;
               if (!it.hasNext()) {
                  index = idx;
               } else {
                  int index2 = 0;
                  double distance = MinecraftAccessor.getPlayer()
                     .position()
                     .distanceTo(WorldUtils.topCenterOf((BlockPos)this.items.get(idx)));

                  do {
                     index2 = ((IntIterator)it).nextInt();
                     double distance2 = MinecraftAccessor.getPlayer()
                        .position()
                        .distanceTo(WorldUtils.topCenterOf((BlockPos)this.items.get(index2)));
                     if (Double.compare(distance, distance2) > 0) {
                        idx = index2;
                        distance = distance2;
                     }
                  } while (it.hasNext());

                  index = idx;
               }

               int index3 = index;
               this.currentCounter = index3;
               String activeLabel3 = crimsonIsleMobType3.getActiveLabel();
               int count = this.items.size();
               String str = ((BlockPos)this.items.get(this.currentCounter)).toShortString();
               int index4 = count;
               String text = activeLabel3;
               NebulaChatLogger.logText("Faction Hunt", "Hunting " + activeLabel2 + " in " + text + ", " + index4 + " spots, the nearest is " + str);
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, this.counter, "faction-hunt", null, 4, null);
               this.activeCooldownTimer.reset();
               this.handleFactionHunt(SuusToyHuntTask.HuntState.ROAM);
               return TaskStepResult.Running.INSTANCE;
            }
         }
      }
   }

   private TaskStepResult resolveStepResultSafe() {
      if (this.primaryCounter >= this.items.size()) {
         return new TaskStepResult.Failed("Couldn't walk to the " + this.activeLabel + "s");
      } else {
         this.factionTravelHelper.updateFactionTravelNow();
         if (CooldownTimer.hasElapsedWithDefaults(this.currentCooldownTimer, false, 1, null)) {
            this.currentCooldownTimer.reset();
            if (this.crimsonIsleMobType != null) {
               CrimsonIsleMobType crimsonIsleMobType2 = this.crimsonIsleMobType;
               LivingEntity livingEntity2 = this.resolveLivingEntity(crimsonIsleMobType2);
               if (livingEntity2 != null) {
                  LivingEntity livingEntity3 = livingEntity2;
                  this.formatLivingEntity(livingEntity3);
               }
            }
         }

         if (this.huntState == SuusToyHuntTask.HuntState.ROAM && !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            this.updateToyHunt();
         }

         return TaskStepResult.Running.INSTANCE;
      }
   }

   private LivingEntity resolveLivingEntity(CrimsonIsleMobType crimsonIsleMobType2) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = player;
         Vec3 vec = player2.position();
         double value = 32.0;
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
            SequencesKt.mapNotNull(
               SequencesKt.filter(
                  SequencesKt.filter(SequencesKt.filter(sequence, SuusToyHuntTask.ArmorStandFilter.INSTANCE), new SuusToyHuntTask.LivingEntityFilter(vec, value)),
                  ((kotlin.jvm.functions.Function1) armorStand -> SuusToyHuntTask.hasCrimsonIsleMobType(crimsonIsleMobType2, (ArmorStand) armorStand))
               ),
               ((kotlin.jvm.functions.Function1) (_a0) -> SuusToyHuntTask.resolveLivingEntity((SuusToyHuntTask)(this), ((ArmorStand) _a0)))
            ),
            ((kotlin.jvm.functions.Function1) livingEntity -> SuusToyHuntTask.matchesSuusToyHuntTask(this, (LivingEntity) livingEntity))
         );
         Iterator it = sequence2.iterator();
         if (!it.hasNext()) {
            player = null;
         } else {
            Object obj = it.next();
            if (!it.hasNext()) {
               player = (LocalPlayer)obj;
            } else {
               LivingEntity livingEntity2 = (LivingEntity)obj;
               double value2 = livingEntity2.position().distanceTo(player2.position()) + this.combatNavigator.computeTargetYawDelta(livingEntity2);

               do {
                  Object item = it.next();
                  LivingEntity livingEntity3 = (LivingEntity)item;
                  double value3 = livingEntity3.position().distanceTo(player2.position()) + this.combatNavigator.computeTargetYawDelta(livingEntity3);
                  if (Double.compare(value2, value3) > 0) {
                     obj = item;
                     value2 = value3;
                  }
               } while (it.hasNext());

               player = (LocalPlayer)obj;
            }
         }

         return player;
      }
   }

   private LivingEntity resolveLivingEntityAlt(ArmorStand armorStand) {
      AABB bounds = new AABB(armorStand.getX() - 1.5, armorStand.getY() - 3.0, armorStand.getZ() - 1.5, armorStand.getX() + 1.5, armorStand.getY() + 0.5, armorStand.getZ() + 1.5);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, SuusToyHuntTask.ActiveLivingEntityFilter.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> SuusToyHuntTask.canLivingEntity((LivingEntity) livingEntity)));
      Iterator it = sequence2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            LivingEntity livingEntity2 = (LivingEntity)item;
            double value = Math.abs(armorStand.getY() - livingEntity2.getBoundingBox().maxY) + Math.hypot(livingEntity2.getX() - armorStand.getX(), livingEntity2.getZ() - armorStand.getZ());

            do {
               Object item2 = it.next();
               LivingEntity livingEntity3 = (LivingEntity)item2;
               double value2 = Math.abs(armorStand.getY() - livingEntity3.getBoundingBox().maxY) + Math.hypot(livingEntity3.getX() - armorStand.getX(), livingEntity3.getZ() - armorStand.getZ());
               if (Double.compare(value, value2) > 0) {
                  item = item2;
                  value = value2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (LivingEntity)obj;
   }

   private void updateToyHunt() {
      BlockPos pos = (BlockPos)this.items.get(this.currentCounter % this.items.size());
      String activeLabel2 = this.activeLabel;
      String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
      int idx = this.currentCounter % this.items.size() + 1;
      int count = this.items.size();
      String text = pos.toShortString();
      String text2 = KotlinStdlib.durationToString(this.activeCooldownTimer.getElapsedDuration());
      String text3 = text;
      int index = count;
      int index2 = idx;
      String text4 = noPlayer;
      String text5 = activeLabel2;
      NebulaChatLogger.logText(
         "Faction Hunt", "No " + text5 + "s around " + text4 + ", on to spot " + index2 + " of " + index + " at " + text3 + ", " + text2 + " into the hunt"
      );
      int index3 = this.currentCounter++;
      this.factionTravelHelper
         .handleBlockPos(
            pos,
            new PathfindingEngine.Settings(((Runnable) () -> SuusToyHuntTask.handleFactionHunt(pos, this)), ((kotlin.jvm.functions.Function1) str -> SuusToyHuntTask.handleSuusToyHuntTask(this, pos, (java.lang.String) str)), 2.0)
         );
   }

   private void formatLivingEntity(LivingEntity livingEntity2) {
      String activeLabel2 = this.activeLabel;
      Vec3 vec = livingEntity2.position();
      String str = "%.1f";
      Object[] objs = new Object[]{livingEntity2.position().distanceTo(MinecraftAccessor.getPlayer().position())};
      String formatted = String.format(str, objs);
      int count = this.visitedSet.size();
      String text = formatted;
      Vec3 vec2 = vec;
      String text2 = activeLabel2;
      NebulaChatLogger.logText("Faction Hunt", "Going for the " + text2 + " at " + vec2 + ", " + text + " away, " + count + " given up on");
      this.factionTravelHelper.updateFactionTravel();
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      this.livingEntity = livingEntity2;
      this.handleFactionHunt(SuusToyHuntTask.HuntState.FIGHT);
      this.primaryCooldownTimer.reset();
      FireVeilController.INSTANCE
         .executeFireVeilCycle(
            CombatTargetExtensions.asCombatTarget(livingEntity2),
            new FireVeilController.CombatSettings(this.combatNavigator, ((Runnable) () -> SuusToyHuntTask.handleSuusToyHuntTask(this)), ((Runnable) () -> SuusToyHuntTask.handleTheFight(this, livingEntity2)), ((Runnable) () -> SuusToyHuntTask.handleNoPath(this, livingEntity2)))
         );
   }

   private void updateFactionHunt() {
      int idx = this.activeCounter++;
      NebulaChatLogger.logText(
         "Faction Hunt", "Killed " + this.activeCounter + ", " + KotlinStdlib.durationToString(this.activeCooldownTimer.getElapsedDuration()) + " into the hunt"
      );
      this.livingEntity = null;
      this.handleFactionHunt(SuusToyHuntTask.HuntState.ROAM);
   }

   private void handleLivingEntity(LivingEntity livingEntity2, String str) {
      String activeLabel2 = this.activeLabel;
      Vec3 vec = livingEntity2.position();
      boolean isAlive = livingEntity2.isAlive();
      String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
      boolean matched = isAlive;
      Vec3 vec2 = vec;
      String text = activeLabel2;
      NebulaChatLogger.logText("Faction Hunt", "Giving up on the " + text + " at " + vec2 + ": " + str + ", alive " + matched + ", from " + noPlayer);
      this.visitedSet.add(livingEntity2);
      this.livingEntity = null;
      this.handleFactionHunt(SuusToyHuntTask.HuntState.ROAM);
      FireVeilController.INSTANCE.stopIfRunning();
   }

   @Override
   public void onChatReceived(String str, Component component) {
      if (this.huntState == SuusToyHuntTask.HuntState.ASK) {
         if (str.startsWith("[NPC] Suus:")) {
            boolean matched = SUUS_DIALOGUE_REGEX.containsMatchIn(str);
            boolean matched2 = ACTIVE_SUUS_DIALOGUE_REGEX.containsMatchIn(str);
            boolean currentActive2 = this.currentActive;
            boolean matched3 = matched2;
            boolean matched4 = matched;
            NebulaChatLogger.logText("Faction Hunt", "Suus' line says the Toy is back " + matched4 + ", gone " + matched3 + ", clicked " + currentActive2);
         }

         if (SUUS_DIALOGUE_REGEX.containsMatchIn(str)) {
            this.flag = false;
         }

         if (ACTIVE_SUUS_DIALOGUE_REGEX.containsMatchIn(str)) {
            this.flag = true;
         }

         Iterator it = ITEMS.iterator();

         MatchResult match;
         match = null;
         while (it.hasNext()) {
               Regex regex = (Regex)it.next();
               MatchResult match2 = KotlinStringUtils.regexFind(regex, str);
               if (match2 == null) {
                  continue;
               }

               match = match2;
               break;
            }

         if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
               String text = (String)groups.get(1);
               if (text != null) {
                  String text2 = text;
                  NebulaChatLogger.logText("Faction Hunt", "Suus named a " + text2);
                  this.flag = true;
                  this.activeLabel = text2;
                  CrimsonFactionProgressStore.INSTANCE.logText(text2);
                  return;
               }
            }
         }
      }
   }

   @Override
   public void cleanup() {
      this.npcInteractionHelper.resetState();
      this.factionTravelHelper.updateFactionTravel();
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      FireVeilController.INSTANCE.stopIfRunning();
      HotbarSlotStack.INSTANCE.applyText("faction-hunt");
   }


   public static final boolean hasCrimsonIsleMobType(CrimsonIsleMobType crimsonIsleMobType2, ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            String str = text;
            CharSequence text2 = str;
            Regex regex = MATCH_REGEX;
            String text3 = "";
            return crimsonIsleMobType2.canText(NebulaRuntime.parseTextSecondary(regex.replace(text2, text3)));
         }
      }

      return false;
   }

   public static final boolean matchesSuusToyHuntTask(SuusToyHuntTask suusToyHuntTask, LivingEntity livingEntity2) {
      return !suusToyHuntTask.visitedSet.contains(livingEntity2);
   }

   public static final boolean canLivingEntity(LivingEntity livingEntity2) {
      return !(livingEntity2 instanceof ArmorStand)
         && !Objects.equals(livingEntity2, MinecraftAccessor.getPlayer())
         && livingEntity2.isAlive()
         && (!(livingEntity2 instanceof Player) || (!MobHeadTextureUtil.matchesPlayerPrimary(livingEntity2 instanceof Player ? (Player)livingEntity2 : null)));
   }

   public static final void handleFactionHunt(BlockPos pos, SuusToyHuntTask suusToyHuntTask) {
      NebulaChatLogger.logText("Faction Hunt", "At the spot " + pos.toShortString());
      suusToyHuntTask.primaryCounter = 0;
   }

   public static final Unit handleSuusToyHuntTask(SuusToyHuntTask suusToyHuntTask, BlockPos pos, String str) {
      int idx = suusToyHuntTask.primaryCounter++;
      String text = pos.toShortString();
      String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
      int primaryCounter2 = suusToyHuntTask.primaryCounter;
      int count = suusToyHuntTask.items.size();
      int index = primaryCounter2;
      String text2 = noPlayer;
      String text3 = text;
      NebulaChatLogger.logText("Faction Hunt", "The walk to " + text3 + " failed from " + text2 + ": " + str + ", " + index + " of " + count + " in a row");
      return Unit.INSTANCE;
   }

   public static final void handleSuusToyHuntTask(SuusToyHuntTask suusToyHuntTask) {
      suusToyHuntTask.updateFactionHunt();
   }

   public static final void handleTheFight(SuusToyHuntTask suusToyHuntTask, LivingEntity livingEntity2) {
      suusToyHuntTask.handleLivingEntity(livingEntity2, "the fight failed");
   }

   public static final void handleNoPath(SuusToyHuntTask suusToyHuntTask, LivingEntity livingEntity2) {
      suusToyHuntTask.handleLivingEntity(livingEntity2, "no path to it");
   }

   public SuusToyHuntTask(CombatStrategy combatStrategy, int idx, FactionTravelHelper factionTravelHelper2, long longVal, DefaultConstructorMarker defaultMarker) {
      this(combatStrategy, idx, factionTravelHelper2, longVal);
   }

   public static final LivingEntity resolveLivingEntity(SuusToyHuntTask suusToyHuntTask, ArmorStand armorStand) {
      return suusToyHuntTask.resolveLivingEntityAlt(armorStand);
   }

   static {
      Regex[] regexs = new Regex[]{
         new Regex("^\\[NPC] Suus: This time it was an? (.+)!$"), new Regex("^\\[NPC] Suus: (?:One|Maybe one) of the (.+)s out there ")
      };
      ITEMS = CollectionsKt.listOf(regexs);
   }


   public static final class ArmorStandFilter implements Function1 {
      public static final SuusToyHuntTask.ArmorStandFilter INSTANCE = new SuusToyHuntTask.ArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }


   public static enum HuntState {
      ASK,
      ROAM,
      FIGHT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class LivingEntityFilter implements Function1 {
      public final Vec3 targetPosition;
      public final double threshold;

      public LivingEntityFilter(Vec3 targetPosition2, double threshold2) {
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

   public static final class ActiveLivingEntityFilter implements Function1 {
      public static final SuusToyHuntTask.ActiveLivingEntityFilter INSTANCE = new SuusToyHuntTask.ActiveLivingEntityFilter();

      public final Boolean canEntityFilter(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canEntityFilter(obj);
      }
   }
}
