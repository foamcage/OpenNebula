package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.random.Random;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.feature.miningqol.core.MineshaftStateTracker;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.core.MiningPositionHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftFailsafeGuard;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftEntryOutcome;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftNavigationHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public final class MineshaftPortalEnterStep extends AbstractMineshaftStep {
   public final long timestamp;
   public MineshaftEntryOutcome mineshaftEntryOutcome;
   public int count;
   public int secondaryCount;
   public boolean enabled;
   public Long secondaryTimestamp;
   public Long altTimestamp;
   public final MineshaftNavigationHelper noLeaps;
   public final HashSet trackedSet;
   public MineshaftPortalEnterStep.FindKind entry;
   public ArmorStand armorStand;
   public Set entries;
   public Vec3 position;
   public RotationHandle secondaryEntry;
   public int altCount;
   public Long fallbackTimestamp;
   public long extraTimestamp;
   public int fallbackCount;
   public boolean secondaryEnabled;
   public String text;
   public long auxTimestamp;
   public long extendedTimestamp;
   public boolean altEnabled;
   public Long deferredTimestamp;
   public String secondaryText;
   public MineshaftLocationState mineshaftLocationState;
   public boolean fallbackEnabled;
   public boolean extraEnabled;
   public long pendingTimestamp;
   public long cachedTimestamp;

   public MineshaftPortalEnterStep(long timestamp2) {
      super(new MineshaftRunState());
      this.timestamp = timestamp2;
      this.mineshaftEntryOutcome = MineshaftEntryOutcome.NOT_ENTERED;
      this.noLeaps = new MineshaftNavigationHelper(null, 1, null);
      this.trackedSet = new HashSet();
      this.entry = MineshaftPortalEnterStep.FindKind.FIND;
      this.entries = SetsKt.emptySet();
      this.extraTimestamp = 20L;
      this.text = "";
      this.secondaryText = "";
      this.cachedTimestamp = 40L;
   }

   public final MineshaftEntryOutcome getMineshaftEntryOutcome() {
      return this.mineshaftEntryOutcome;
   }

   @Override
   public void resetTask() {
      this.fallbackEnabled = false;
   }

   @Override
   public MineshaftStepOutcome tickTask() {
      long val;
      MacroBase macroBase;
      MacroInterruptType macroInterruptType;
      label102: {
         val = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick();
         macroBase = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (macroBase != null) {
            macroInterruptType = macroBase.getPauseReason();
            if (macroInterruptType != null) {
               MacroInterruptType macroInterruptType2 = macroInterruptType;
               macroInterruptType = macroInterruptType2 == MacroInterruptType.TRAVEL || macroInterruptType2 == MacroInterruptType.RECONNECT ? macroInterruptType2 : null;
               break label102;
            }
         }

         macroInterruptType = null;
      }

      MacroInterruptType macroInterruptType3 = macroInterruptType;
      if (macroBase != null && macroInterruptType3 != null) {
         return this.resolveMineshaftEntry(MineshaftEntryOutcome.HOST_RETURNING, "the " + macroBase.getMacroName() + " is returning (" + macroInterruptType3.name() + ")");
      } else {
         boolean flag = (macroBase != null) && (macroBase.isPaused());
         if (flag) {
            if (!this.fallbackEnabled) {
               this.updateSecondaryEntry();
            }

            this.fallbackEnabled = true;
            return this.secondaryTimestamp != null ? this.resolveSecondaryTimestamp(val, true) : MineshaftStepOutcome.RUNNING;
         } else {
            this.fallbackEnabled = false;
            if (this.secondaryTimestamp != null) {
               return this.resolveSecondaryTimestamp(val, false);
            } else if ((this.armorStand != null) && (this.armorStand.isRemoved())) {
               return this.resolveMineshaftEntry(MineshaftEntryOutcome.NOT_ENTERED, "the portal is gone");
            } else if (val - this.timestamp >= 580L) {
               return this.resolveMineshaftEntry(MineshaftEntryOutcome.NOT_ENTERED, "the portal window closed");
            } else {
               if (!this.extraEnabled) {
                  this.updateExtraEnabled(val);
               }
               return switch (MineshaftPortalEnterStep.StateSnapshot.stateIndices[this.entry.ordinal()]) {
                  case 1 -> this.resolveRunning(val);
                  case 2 -> this.resolveArmorStand(val);
                  case 3 -> this.resolveSecondaryEnabled(val);
                  case 4 -> this.resolveEnterMineshaft(val);
                  default -> MineshaftStepOutcome.RUNNING;
               };
            }
         }
      }
   }

   @Override
   public void stopTask() {
      this.updateSecondaryEntry();
      this.updateAltEnabled(false);
      if (Objects.equals(this.resolveText(), "Glacite Mineshaft")) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      }
   }

   @Override
   public void onChatMessage(String str) {
      if (this.secondaryTimestamp != null && MineshaftStateTracker.INSTANCE.computeCorpseShareState(str) != null) {
         this.deferredTimestamp = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick();
         this.secondaryText = str;
      }
   }

   public final void updateGlaciteMineshaft(String str, String str2) {
      if (Objects.equals(StringsKt.trim(str).toString(), "Glacite Mineshaft")) {
         this.secondaryEnabled = true;
         this.text = str2;
      }
   }

   public final void setSecondaryTimestamp(long longVal) {
      if (this.secondaryTimestamp != null && this.altTimestamp == null) {
         this.altTimestamp = longVal;
      }
   }

   private MineshaftStepOutcome resolveRunning(long longVal) {
      ArmorStand armorStand2 = MineshaftCorpseDetector.INSTANCE.getArmorStand();
      if (armorStand2 == null) {
         return longVal - this.timestamp <= 40L ? MineshaftStepOutcome.RUNNING : this.resolveMineshaftEntry(MineshaftEntryOutcome.NOT_ENTERED, "no portal of yours in sight");
      } else {
         this.armorStand = armorStand2;
         Vec3 vec = armorStand2.position();
         double value = 1.5;
         AABB bounds = new AABB(
            vec.x - value - (double)1,
            vec.y - value - (double)1,
            vec.z - value - (double)1,
            vec.x + value + (double)1,
            vec.y + value + (double)1,
            vec.z + value + (double)1
         );
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         this.entries = SequencesKt.toSet(
            SequencesKt.filter(
               SequencesKt.filter(SequencesKt.filter(sequence, MineshaftPortalEnterStep.ActionCallback.INSTANCE), new MineshaftPortalEnterStep.SecondaryActionCallback(vec, value)),
               ((kotlin.jvm.functions.Function1) armorStand -> MineshaftPortalEnterStep.canHandleArmorStand((ArmorStand) armorStand))
            )
         );
         this.entry = MineshaftPortalEnterStep.FindKind.APPROACH;
         return MineshaftStepOutcome.RUNNING;
      }
   }

   private MineshaftStepOutcome resolveArmorStand(long longVal) {
      AABB boundingBox = this.armorStand.getBoundingBox();
      if (this.canHandleBounds(boundingBox)) {
         this.updateNoLeaps();
         return MineshaftStepOutcome.RUNNING;
      } else {
         Vec3 position2 = this.position;
         if (this.position == null) {
            position2 = MiningPositionHelper.findBestStandPosition(boundingBox, true, this.trackedSet);
            if (position2 != null) {
               Vec3 vec = position2;
               this.position = vec;
               position2 = vec;
            } else {
               position2 = null;
            }

            if (position2 == null) {
               return this.resolveMineshaftEntry(MineshaftEntryOutcome.NOT_ENTERED, "no cell within reach of the portal");
            }
         }

         Vec3 vec2 = position2;
         switch (MineshaftPortalEnterStep.StateSnapshot.secondaryStateIndices[this.noLeaps.resolvePhaseForVec(vec2, 0.4, boundingBox.getCenter(), longVal).ordinal()]) {
            case 2:
               return this.registerSecondaryCount(vec2, this.noLeaps.getLabel());
            case 3:
               if (MiningPositionHelper.distanceToBox(boundingBox, MinecraftAccessor.getPlayer().getEyePosition()) > 3.0) {
                  return this.registerSecondaryCount(vec2, "it ended out of reach");
               } else {
                  this.updateNoLeaps();
               }
            case 1:
               return MineshaftStepOutcome.RUNNING;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   private void updateNoLeaps() {
      this.noLeaps.updateStatePrimary();
      this.position = null;
      this.entry = MineshaftPortalEnterStep.FindKind.CLICK;
   }

   private MineshaftStepOutcome registerSecondaryCount(Vec3 vec, String str) {
      int idx = this.secondaryCount++;
      this.trackedSet.add(BlockPos.containing(vec));
      this.position = null;
      this.noLeaps.updateStatePrimary();
      return this.secondaryCount >= 3 ? this.resolveMineshaftEntry(MineshaftEntryOutcome.NOT_ENTERED, "no path to the portal: " + str) : MineshaftStepOutcome.RUNNING;
   }

   private MineshaftStepOutcome resolveSecondaryEnabled(long longVal) {
      if (this.secondaryEnabled) {
         return this.resolveEntry(longVal);
      } else if (!this.shouldEnabled(longVal)) {
         return MineshaftStepOutcome.RUNNING;
      } else {
         ArmorStand armorStand2 = this.armorStand;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (MiningPositionHelper.distanceToBox(armorStand2.getBoundingBox(), player.getEyePosition()) > 3.0) {
            this.updateSecondaryEntry();
            this.entry = MineshaftPortalEnterStep.FindKind.APPROACH;
            return MineshaftStepOutcome.RUNNING;
         } else {
            boolean flag;
            if (this.fallbackTimestamp != null) {
               long val = this.fallbackTimestamp.longValue();
               flag = longVal - val < this.extraTimestamp;
            } else {
               flag = false;
            }

            if (flag) {
               return MineshaftStepOutcome.RUNNING;
            } else if (this.altCount >= 3) {
               return this.resolveMineshaftEntry(MineshaftEntryOutcome.NOT_ENTERED, "the portal menu didn't open");
            } else {
               RotationHandle rotationHandle = RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new EntityAim(armorStand2, player.entityInteractionRange()),
                  new AimSettings(MineshaftVectorUtil.getRotationSpeedModifier(), true, false, null, null, null, 60, null),
                  false,
                  4,
                  null
               );
               this.secondaryEntry = rotationHandle;
               if (rotationHandle.isState()) {
                  this.scheduleWaitCondition(true, ((kotlin.jvm.functions.Function1) (_a0) -> MineshaftPortalEnterStep.canHandleMineshaftPortal((MineshaftPortalEnterStep)(this), ((HitResult) _a0))), ((kotlin.jvm.functions.Function0) () -> MineshaftPortalEnterStep.resolveAltCount(this, longVal)));
               }

               if (InteractionChecks.isNoScreenOpen()) {
                  this.fallbackCount++;
                  if (this.fallbackCount >= 40) {
                     this.cancelWaitCondition();
                     int idx = this.altCount++;
                     this.fallbackCount = 0;
                  }
               }

               return MineshaftStepOutcome.RUNNING;
            }
         }
      }
   }

   private MineshaftStepOutcome resolveEntry(long auxTimestamp2) {
      this.updateSecondaryEntry();
      this.entry = MineshaftPortalEnterStep.FindKind.MENU;
      this.auxTimestamp = auxTimestamp2;
      this.extendedTimestamp = Random.Default.nextLong(8L, 15L);
      return MineshaftStepOutcome.RUNNING;
   }

   private MineshaftStepOutcome resolveEnterMineshaft(long longVal) {
      if (!Objects.equals(this.text, "Enter Mineshaft")) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         MineshaftPortalEnterStep mineshaftPortalEnterStep = this;
         MineshaftEntryOutcome NOT_ENTERED = MineshaftEntryOutcome.NOT_ENTERED;
         CharSequence text2 = this.text;
         Object obj;
         if (text2.length() == 0) {
            MineshaftEntryOutcome mineshaftEntryOutcome2 = NOT_ENTERED;
            String str = "empty";
            mineshaftPortalEnterStep = this;
            NOT_ENTERED = mineshaftEntryOutcome2;
            obj = str;
         } else {
            obj = text2;
         }

         return mineshaftPortalEnterStep.resolveMineshaftEntry(NOT_ENTERED, "unexpected portal menu, slot 13 is " + obj);
      } else if (!Objects.equals(this.resolveText(), "Glacite Mineshaft")) {
         this.secondaryEnabled = false;
         int idx = this.altCount++;
         this.entry = MineshaftPortalEnterStep.FindKind.CLICK;
         return MineshaftStepOutcome.RUNNING;
      } else if (longVal - this.auxTimestamp < this.extendedTimestamp) {
         return MineshaftStepOutcome.RUNNING;
      } else {
         this.updateAltEnabled(true);
         SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 13, ClickAction.PRIMARY, null, 4, null);
         int index = this.count++;
         this.secondaryTimestamp = longVal;
         this.cachedTimestamp = this.jitterDelay(40L);
         this.entry = MineshaftPortalEnterStep.FindKind.TRANSFER;
         return MineshaftStepOutcome.RUNNING;
      }
   }

   private MineshaftStepOutcome resolveSecondaryTimestamp(long longVal, boolean flag) {
      long secondaryTimestamp2 = this.secondaryTimestamp;
      Long altTimestamp2 = this.altTimestamp;
      long val = longVal - (this.deferredTimestamp != null ? this.deferredTimestamp : secondaryTimestamp2);
      boolean matched = this.entry == MineshaftPortalEnterStep.FindKind.SETTLE || altTimestamp2 != null || val < 300L;
      if (!matched) {
         this.updateAltEnabled(false);
      } else if (!flag) {
         this.updateAltEnabled(true);
      }

      if (this.entry != MineshaftPortalEnterStep.FindKind.SETTLE) {
         if (this.mineshaftLocationState == null) {
            this.mineshaftLocationState = MineshaftPortalEnterStep.PortalStateEvaluator.INSTANCE.resolveMineshaftLocation(altTimestamp2, longVal, SkyBlockProfileTracker.INSTANCE.isAltActive(), MineshaftCorpseDetector.INSTANCE.isReady());
         }

         MineshaftPortalWaitState mineshaftPortalWaitState = MineshaftPortalEnterStep.PortalStateEvaluator.INSTANCE.resolveMineshaftPortal(secondaryTimestamp2, this.deferredTimestamp, this.mineshaftLocationState, longVal, this.cachedTimestamp);
         if (flag && mineshaftPortalWaitState != MineshaftPortalWaitState.ENTERED) {
            return MineshaftStepOutcome.RUNNING;
         } else {
            return switch (MineshaftPortalEnterStep.StateSnapshot.altStateIndices[mineshaftPortalWaitState.ordinal()]) {
               case 1 -> MineshaftStepOutcome.RUNNING;
               case 2 -> this.resolveGlaciteMineshaft(longVal);
               case 3 -> {
                  this.entry = MineshaftPortalEnterStep.FindKind.SETTLE;
                  yield MineshaftStepOutcome.RUNNING;
               }
               case 4 -> {
                  MineshaftPortalEnterStep mineshaftPortalEnterStep = this;
                  MineshaftEntryOutcome LEFT_TUNNELS = MineshaftEntryOutcome.LEFT_TUNNELS;
                  String secondaryText2 = SkyBlockProfileTracker.INSTANCE.getEntry().getSecondaryText();
                  CharSequence text2 = SkyBlockProfileTracker.INSTANCE.getTEXT();
                  Object obj;
                  if (text2.length() == 0) {
                     String str = secondaryText2;
                     MineshaftEntryOutcome mineshaftEntryOutcome2 = LEFT_TUNNELS;
                     String text3 = "unknown server";
                     mineshaftPortalEnterStep = this;
                     LEFT_TUNNELS = mineshaftEntryOutcome2;
                     secondaryText2 = str;
                     obj = text3;
                  } else {
                     obj = text2;
                  }

                  yield mineshaftPortalEnterStep.resolveMineshaftEntry(LEFT_TUNNELS, "sent elsewhere: " + secondaryText2 + " (" + obj + ")");
               }
               case 5 -> {
                  this.updatePortalEnter();
                  yield this.resolveMineshaftEntry(MineshaftEntryOutcome.STAYED, "the transfer failed, still in the Tunnels (last line: " + this.secondaryText + ")");
               }
               default -> throw new NoWhenBranchMatchedException();
            };
         }
      } else {
         return altTimestamp2 != null && MineshaftPortalEnterStep.PortalStateEvaluator.INSTANCE.canHandleTimestamp(altTimestamp2, longVal) ? this.resolveMineshaftEntry(MineshaftEntryOutcome.ENTERED, "") : MineshaftStepOutcome.RUNNING;
      }
   }

   private MineshaftStepOutcome resolveGlaciteMineshaft(long longVal) {
      if (this.count < 2 && Objects.equals(this.resolveText(), "Glacite Mineshaft")) {
         SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 13, ClickAction.PRIMARY, null, 4, null);
         int idx = this.count++;
         this.secondaryTimestamp = longVal;
         this.cachedTimestamp = this.jitterDelay(40L);
         return MineshaftStepOutcome.RUNNING;
      } else {
         this.updatePortalEnter();
         return this.resolveMineshaftEntry(MineshaftEntryOutcome.NOT_ENTERED, "Enter Mineshaft didn't start a transfer");
      }
   }

   private void updateExtraEnabled(long longVal) {
      this.extraEnabled = true;
      if (this.resolveCount() <= 0 && SkyBlockMenuHelper.invokeWithDefaultsAlt(SkyBlockMenuHelper.INSTANCE, "ASCENSION_ROPE", "Ascension Rope", 0, 4, null) >= 1) {
         this.enabled = true;
         this.pendingTimestamp = longVal;
         NebulaChatLogger.valueWithDefaults("/gfs ascension_rope 2", false, 2, null);
      }
   }

   private boolean shouldEnabled(long longVal) {
      return !this.enabled || this.resolveCount() > 0 || longVal - this.pendingTimestamp >= 100L || longVal - this.timestamp >= 480L;
   }

   private int resolveCount() {
      ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
      return shaftFactsAlt.getRopesHotbar() + shaftFactsAlt.getRopesInventory();
   }

   private boolean canHandleBounds(AABB bounds) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 eyePosition = player.getEyePosition();
      return player.onGround() && MiningPositionHelper.distanceToBox(bounds, eyePosition) <= 2.7 && MiningPositionHelper.isWithinInteractionReachDefault(bounds, eyePosition, 0.0, 4, null);
   }

   private boolean canHandleHitResult(HitResult hitResult) {
      if (hitResult instanceof EntityHitResult) {
         Entity entity = (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity();
         if (entity != null) {
            Entity entity2 = entity;
            return this.entries.contains(entity2);
         }
      }

      return false;
   }

   private String resolveText() {
      String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
      if (textAlt != null) {
         textAlt = NebulaRuntime.parseTextSecondary(textAlt);
         if (textAlt != null) {
            return StringsKt.trim(textAlt).toString();
         }
      }

      return null;
   }

   private void updatePortalEnter() {
      String str = this.resolveText();
      if (str != null) {
         String text2 = str;
         if (Objects.equals(text2, "Glacite Mineshaft") || text2.startsWith("Creating instance")) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         }
      }
   }

   private void updateSecondaryEntry() {
      this.cancelWaitCondition();
      if (this.secondaryEntry != null) {
         this.secondaryEntry.processTarget();
      }

      this.secondaryEntry = null;
      this.noLeaps.updateStatePrimary();
   }

   private void updateAltEnabled(boolean flag) {
      if (flag != this.altEnabled && (!flag || MacroLifecycleManager.INSTANCE.getActiveMacro() != null)) {
         this.altEnabled = flag;
         MineshaftFailsafeGuard.INSTANCE.setPortalTransitionActive(flag);
      }
   }

   private MineshaftStepOutcome resolveMineshaftEntry(MineshaftEntryOutcome mineshaftEntryOutcome2, String str) {
      this.stopTask();
      this.mineshaftEntryOutcome = mineshaftEntryOutcome2;
      this.setStatusReason(str);
      return mineshaftEntryOutcome2 == MineshaftEntryOutcome.ENTERED ? MineshaftStepOutcome.DONE : MineshaftStepOutcome.FAILED;
   }

   public static final boolean canHandleArmorStand(ArmorStand armorStand2) {
      return armorStand2.isInvisible();
   }

   public static final Unit resolveAltCount(MineshaftPortalEnterStep mineshaftPortalEnterStep, long longVal) {
      int idx = mineshaftPortalEnterStep.altCount++;
      mineshaftPortalEnterStep.fallbackTimestamp = longVal;
      mineshaftPortalEnterStep.extraTimestamp = mineshaftPortalEnterStep.jitterDelay(20L);
      mineshaftPortalEnterStep.fallbackCount = 0;
      return Unit.INSTANCE;
   }

   public static final boolean canHandleMineshaftPortal(MineshaftPortalEnterStep mineshaftPortalEnterStep, HitResult hitResult) {
      return mineshaftPortalEnterStep.canHandleHitResult(hitResult);
   }

   public static final class ActionCallback implements Function1 {
      public static final MineshaftPortalEnterStep.ActionCallback INSTANCE = new MineshaftPortalEnterStep.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }


   public static final class StateSnapshot {
      public static final int[] stateIndices;
      public static final int[] secondaryStateIndices;
      public static final int[] altStateIndices;

      static {
         int[] idxs = new int[MineshaftPortalEnterStep.FindKind.values().length];

         try {
            idxs[MineshaftPortalEnterStep.FindKind.FIND.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[MineshaftPortalEnterStep.FindKind.APPROACH.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         try {
            idxs[MineshaftPortalEnterStep.FindKind.CLICK.ordinal()] = 3;
         } catch (NoSuchFieldError ex3) {
         }

         try {
            idxs[MineshaftPortalEnterStep.FindKind.MENU.ordinal()] = 4;
         } catch (NoSuchFieldError ex4) {
         }

         stateIndices = idxs;
         idxs = new int[MineshaftNavigationHelper.Phase.values().length];

         try {
            idxs[MineshaftNavigationHelper.Phase.WALKING.ordinal()] = 1;
         } catch (NoSuchFieldError ex5) {
         }

         try {
            idxs[MineshaftNavigationHelper.Phase.FAILED.ordinal()] = 2;
         } catch (NoSuchFieldError ex6) {
         }

         try {
            idxs[MineshaftNavigationHelper.Phase.ARRIVED.ordinal()] = 3;
         } catch (NoSuchFieldError ex7) {
         }

         secondaryStateIndices = idxs;
         idxs = new int[MineshaftPortalWaitState.values().length];

         try {
            idxs[MineshaftPortalWaitState.WAIT.ordinal()] = 1;
         } catch (NoSuchFieldError ex8) {
         }

         try {
            idxs[MineshaftPortalWaitState.CLICK_AGAIN.ordinal()] = 2;
         } catch (NoSuchFieldError ex9) {
         }

         try {
            idxs[MineshaftPortalWaitState.ENTERED.ordinal()] = 3;
         } catch (NoSuchFieldError ex10) {
         }

         try {
            idxs[MineshaftPortalWaitState.LEFT.ordinal()] = 4;
         } catch (NoSuchFieldError ex11) {
         }

         try {
            idxs[MineshaftPortalWaitState.STAYED.ordinal()] = 5;
         } catch (NoSuchFieldError ex12) {
         }

         altStateIndices = idxs;
      }
   }

   public static enum FindKind {
      FIND,
      APPROACH,
      CLICK,
      MENU,
      TRANSFER,
      SETTLE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class SecondaryActionCallback implements Function1 {
      public final Vec3 position;
      public final double amount;

      public SecondaryActionCallback(Vec3 position2, double amount2) {
         this.position = position2;
         this.amount = amount2;
      }

      public final Boolean computeDistance(Entity entity) {
         return entity.position().distanceTo(this.position) < this.amount;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeDistance((Entity)obj);
      }
   }


   public final static class PortalStateEvaluator {
      public static final MineshaftPortalEnterStep.PortalStateEvaluator INSTANCE = new MineshaftPortalEnterStep.PortalStateEvaluator();

      public final MineshaftPortalWaitState resolveMineshaftPortal(long longVal, Long longVal2, MineshaftLocationState mineshaftLocationState2, long longVal3, long longVal4) {
         if (mineshaftLocationState2 == MineshaftLocationState.SHAFT) {
            return MineshaftPortalWaitState.ENTERED;
         } else if (mineshaftLocationState2 == MineshaftLocationState.ELSEWHERE) {
            return MineshaftPortalWaitState.LEFT;
         } else if (longVal2 == null) {
            return longVal3 - longVal >= longVal4 ? MineshaftPortalWaitState.CLICK_AGAIN : MineshaftPortalWaitState.WAIT;
         } else if (longVal3 - longVal >= 1800L) {
            return MineshaftPortalWaitState.STAYED;
         } else {
            return longVal3 - longVal2 >= 600L ? MineshaftPortalWaitState.STAYED : MineshaftPortalWaitState.WAIT;
         }
      }

      public final MineshaftLocationState resolveMineshaftLocation(Long longVal, long longVal2, boolean flag, boolean flag2) {
         if (longVal != null) {
            long val = longVal;
            if (flag) {
               return flag2 ? MineshaftLocationState.SHAFT : MineshaftLocationState.ELSEWHERE;
            } else {
               return longVal2 - val >= 100L ? MineshaftLocationState.ELSEWHERE : null;
            }
         } else {
            return null;
         }
      }

      public final boolean canHandleTimestamp(long longVal, long longVal2) {
         return longVal2 - longVal >= 40L;
      }
   }

    public static enum MineshaftLocationState {
       SHAFT,
       ELSEWHERE;

       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static enum MineshaftPortalWaitState {
       WAIT,
       CLICK_AGAIN,
       ENTERED,
       LEFT,
       STAYED;

       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
