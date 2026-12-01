package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.search.PathPlanner;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NucleusBlockMiner {
   public final String text;
   public final String secondaryText;
   public final boolean enabled;
   public final MacroTravelSettings travelMode;
   public final Boolean flag;
   public final boolean secondaryEnabled;
   public final boolean altEnabled;
   public BlockPos blockPos;
   public boolean fallbackEnabled;
   public final HashSet trackedSet;
   public int count;
   public boolean extraEnabled;
   public final NucleusTravelFallback nucleusTravelFallback;
   public final double amount;
   public int secondaryCount;
   public RotationHandle entry;
   public boolean auxEnabled;
   public final CooldownTimer cooldownTimer;
   public final CooldownTimer secondaryCooldownTimer;
   public final int altCount;
   public final CooldownTimer altCooldownTimer;
   public boolean extendedEnabled;
   public boolean deferredEnabled;
   public boolean pendingEnabled;
   public Double secondaryAmount;
   public Vec3 position;
   public boolean cachedEnabled;
   public int fallbackCount;
   public int extraCount;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(120, DurationUnit.MILLISECONDS);
   public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(50, DurationUnit.MILLISECONDS);

   public NucleusBlockMiner(String text2, String secondaryText2, boolean enabled2, MacroTravelSettings travelMode2, Boolean flag2, boolean secondaryEnabled2, boolean altEnabled2, MacroTravelSettings macroTravelSettings, Function1 callback) {
      super();
      this.text = text2;
      this.secondaryText = secondaryText2;
      this.enabled = enabled2;
      this.travelMode = travelMode2;
      this.flag = flag2;
      this.secondaryEnabled = secondaryEnabled2;
      this.altEnabled = altEnabled2;
      this.trackedSet = new HashSet();
      this.nucleusTravelFallback = new NucleusTravelFallback(this.travelMode, this.flag, macroTravelSettings, ((kotlin.jvm.functions.Function1) str -> NucleusBlockMiner.resolveWalk(this, callback, (java.lang.String) str)));
      this.amount = this.enabled ? 0.8 : 0.4;
      this.cooldownTimer = !this.enabled && !this.secondaryEnabled
         ? new CooldownTimer(
            DurationKt.toDuration(120, DurationUnit.MILLISECONDS),
            KotlinStdlib.durationZero(),
            DurationKt.toDuration(180, DurationUnit.MILLISECONDS),
            null
         )
         : new CooldownTimer(
            DurationKt.toDuration(40, DurationUnit.MILLISECONDS),
            KotlinStdlib.durationZero(),
            DurationKt.toDuration(70, DurationUnit.MILLISECONDS),
            null
         );
      this.secondaryCooldownTimer = this.secondaryEnabled
         ? NucleusInteractionHelper.createCooldownTimerBridge(TIMEOUT_DURATION, ALT_TIMEOUT_DURATION)
         : NucleusInteractionHelper.createCooldownTimerBridge(DurationKt.toDuration(350, DurationUnit.MILLISECONDS), DurationKt.toDuration(350, DurationUnit.MILLISECONDS));
      this.altCount = this.secondaryEnabled ? 6 : 3;
      this.altCooldownTimer = new CooldownTimer(DurationKt.toDuration(800, DurationUnit.MILLISECONDS));
      this.deferredEnabled = this.enabled || this.secondaryEnabled;
   }

   public final NucleusTravelFallback getNucleusTravelFallback() {
      return this.nucleusTravelFallback;
   }

   public final String resolveText(AABB bounds, Set set, Function1 callback) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = player;
         boolean extendedEnabled2 = this.extendedEnabled;
         this.extendedEnabled = false;
         this.updateEntries(set);
         Vec3 center = bounds.getCenter();
         Vec3 eyePosition = player2.getEyePosition();
         Vec3 position2 = this.position;
         if (position2 != null) {
            this.entry = RotationController.invokeWithDefaults(
               RotationController.INSTANCE, new PositionAim(position2, this.deferredEnabled ? 0.3 : 0.5), null, false, 6, null
            );
            if (!player2.onGround()) {
               this.cachedEnabled = true;
            }

            if (!player2.onGround() || !this.cachedEnabled) {
               this.fallbackCount++;
               if (this.fallbackCount <= 20) {
                  return null;
               }
            }

            this.position = null;
            this.secondaryAmount = null;
            this.updatePendingEnabled();
            return null;
         } else {
            position2 = eyePosition.add(player2.getDeltaMovement().x * 3.0, 0.0, player2.getDeltaMovement().z * 3.0);
            Vec3 vec2 = position2.add(0.0, 1.1, 0.0);
            if (!this.enabled
               && this.travelMode == null
               && !Objects.equals(this.flag, true)
               && this.extraCount < 2
               && player2.onGround()
               && bounds.distanceToSqr(vec2) <= 9.0) {
               Function1 callback2 = vec -> NucleusBlockMiner.resolveDeferredEnabled(this, callback, bounds, center, (Vec3) vec);
               Function1 callback3 = vec -> NucleusBlockMiner.canHandleHandler(callback2, (Vec3) vec);
               if ((Boolean)callback3.invoke(vec2) && !(Boolean)callback3.invoke(position2)) {
                  Vec3 vec3 = this.deferredEnabled ? NucleusInteractionHelper.clampPointInsideBlockBridge((BlockPos)callback.invoke(vec2), vec2) : center;
                  String text2 = this.text;
                  String secondaryText2 = this.secondaryText;
                  String str = PowderMacroLogger.INSTANCE.resolveText(player2.position());
                  String text5 = this.deferredEnabled ? "its closest block" : "its middle";
                  String text6 = this.nucleusTravelFallback.getBlockPos() != null ? ", walking" : "";
                  String text7 = text5;
                  String text8 = str;
                  String text9 = secondaryText2;
                  NebulaChatLogger.logText(text2, "Jumping at " + text9 + " from " + text8 + ", looking at " + text7 + text6);
                  int idx = this.extraCount++;
                  this.position = vec3;
                  this.cachedEnabled = false;
                  this.fallbackCount = 0;
                  this.nucleusTravelFallback.updateBlockPos();
                  this.entry = RotationController.invokeWithDefaults(
                     RotationController.INSTANCE, new PositionAim(vec3, this.deferredEnabled ? 0.3 : 0.5), null, false, 6, null
                  );
                  this.secondaryAmount = player2.getY();
                  this.pendingEnabled = true;
                  MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, true, null, null, 111, null);
                  return null;
               }
            }

            Vec3 vec4 = bounds.contains(eyePosition) ? eyePosition : (Vec3)bounds.clip(eyePosition, center).orElse(null);
            Vec3 vec5;
            if (!this.deferredEnabled && vec4 != null && eyePosition.distanceTo(vec4) <= 3.8) {
               vec5 = center;
            } else if (bounds.distanceToSqr(eyePosition) > 14.44) {
               vec5 = null;
            } else {
               Vec3 vec6 = NucleusInteractionHelper.clampPointInsideBlockBridge((BlockPos)callback.invoke(eyePosition), eyePosition);
               vec5 = eyePosition.distanceTo(vec6) <= 3.8 ? vec6 : null;
            }

            Vec3 vec7 = vec5;
            if (vec7 != null && !this.extraEnabled) {
               if (this.nucleusTravelFallback.getBlockPos() != null) {
                  if (this.auxEnabled || PathfindingEngine.INSTANCE.shouldPathfindingEngineSafe()) {
                     return null;
                  }

                  String text3 = this.text;
                  String secondaryText3 = this.secondaryText;
                  String text10 = PowderMacroLogger.INSTANCE.resolveText(player2.position());
                  String text11 = this.blockPos != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(this.blockPos) : null;
                  String text12 = text10;
                  String text13 = secondaryText3;
                  NebulaChatLogger.logText(text3, "In reach of " + text13 + " at " + text12 + ", stopping short of " + text11);
                  this.nucleusTravelFallback.updateBlockPos();
               }

               if (!this.deferredEnabled && vec7 == center) {
                  BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
                     RaycastUtil.INSTANCE,
                     eyePosition,
                     Rotation.COMPANION.resolveRotationSecondary(center, eyePosition),
                     4.8,
                     false,
                     false,
                     false,
                     false,
                     null,
                     248,
                     null
                  );
                  if (blockHitResult.getType() != HitResult.Type.BLOCK
                     || !set.contains(blockHitResult.getBlockPos())
                     || eyePosition.distanceTo(blockHitResult.getLocation()) > 3.8) {
                     NebulaChatLogger.logText(
                        this.text,
                        "The middle of "
                           + this.secondaryText
                           + " can't be clicked from "
                           + PowderMacroLogger.INSTANCE.resolveText(player2.position())
                           + ", aiming at the closest block"
                     );
                     this.deferredEnabled = true;
                     return null;
                  }
               }

               this.entry = RotationController.invokeWithDefaults(
                  RotationController.INSTANCE, new PositionAim(vec7, this.deferredEnabled ? 0.3 : 0.5), null, false, 6, null
               );
               this.extendedEnabled = true;
               if (!extendedEnabled2 || (!(this.entry != null) || (!this.entry.isState())) || this.auxEnabled) {
                  this.altCooldownTimer.reset();
               } else if (CooldownTimer.hasElapsedWithDefaults(this.altCooldownTimer, false, 1, null)) {
                  this.altCooldownTimer.reset();
                  if (!this.deferredEnabled) {
                     NebulaChatLogger.logText(
                        this.text,
                        "The middle of " + this.secondaryText + " is blocked (crosshair " + NucleusSlotQueue.INSTANCE.getText() + "), aiming at the closest block"
                     );
                     this.deferredEnabled = true;
                     return null;
                  }

                  NebulaChatLogger.logText(
                     this.text,
                     this.secondaryText
                        + " is out of sight from "
                        + PowderMacroLogger.INSTANCE.resolveVarGetY(player2.blockPosition())
                        + " (crosshair "
                        + NucleusSlotQueue.INSTANCE.getText()
                        + "), trying another spot"
                  );
                  Collection trackedSet2 = this.trackedSet;
                  BlockPos[] posArr = new BlockPos[]{this.blockPos, player2.blockPosition()};
                  CollectionsKt.addAll(trackedSet2, CollectionsKt.listOfNotNull(posArr));
                  this.blockPos = null;
                  this.count++;
                  if (this.count >= 3) {
                     return this.secondaryText + " is out of sight from every spot tried.";
                  }

                  this.extraEnabled = true;
               }

               return null;
            } else if (this.blockPos == null && !PathPlanner.INSTANCE.isPlayerSupported(player2)) {
               return null;
            } else {
               this.extraEnabled = false;
               BlockPos blockPos2 = this.blockPos;
               if (this.blockPos == null) {
                  Pair pair = NucleusInteractionHelper.findBestInteractionSpotBridge(
                     bounds, 3.8 - this.amount, callback, this.trackedSet, this.enabled, !Objects.equals(this.flag, true)
                  );
                  if (pair != null) {
                     Pair pair2 = pair;
                     BlockPos pos = (BlockPos)pair2.component1();
                     boolean matched = (Boolean)pair2.component2();
                     this.blockPos = pos;
                     this.fallbackEnabled = matched;
                     String text4 = this.text;
                     String text14 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                     String text15 = matched ? ", a plain walk away" : "";
                     String text16 = text14;
                     NebulaChatLogger.logText(text4, "Clicking from " + text16 + text15);
                     blockPos2 = pos;
                  } else {
                     blockPos2 = null;
                  }

                  if (blockPos2 == null) {
                     return "There's no spot to click " + this.secondaryText + " from.";
                  }
               }

               BlockPos pos2 = blockPos2;
               if (this.entry != null) {
                  this.entry.processTarget();
               }

               this.entry = null;
               if (!Objects.equals(this.nucleusTravelFallback.getBlockPos(), pos2)) {
                  Vec3 vec8 = new Vec3((double)pos2.getX() + 0.5, (double)pos2.getY() + (double)player2.getEyeHeight(), (double)pos2.getZ() + 0.5);
                  this.nucleusTravelFallback
                     .updateBlockPos(
                        pos2,
                        this.amount,
                        this.deferredEnabled ? NucleusInteractionHelper.clampPointInsideBlockBridge((BlockPos)callback.invoke(vec8), vec8) : center,
                        this.fallbackEnabled
                     );
               }

               return null;
            }
         }
      }
   }

   public static String invokeWithDefaults(NucleusBlockMiner nucleusBlockMiner, AABB bounds, Set set, Function1 callback, int idx, Object obj) {
      if ((idx & 4) != 0) {
         callback = ((kotlin.jvm.functions.Function1) vec -> NucleusBlockMiner.resolveBlockPos(set, (Vec3) vec));
      }

      return nucleusBlockMiner.resolveText(bounds, set, callback);
   }

   private void updatePendingEnabled() {
      if (this.pendingEnabled) {
         this.pendingEnabled = false;
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 111, null);
      }
   }

   private void updateEntries(Set set) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (!player2.onGround()) {
            this.updatePendingEnabled();
         }

         HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
         BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
         double value;
         if (blockHitResult != null) {
            value = player2.getEyePosition().distanceTo(blockHitResult.getLocation());
         } else {
            value = Double.MAX_VALUE;
         }

         double value2 = value;
         if (blockHitResult != null && blockHitResult.getType() == HitResult.Type.BLOCK && set.contains(blockHitResult.getBlockPos()) && !(value2 > 3.8)) {
            if (!this.auxEnabled) {
               this.auxEnabled = true;
               this.cooldownTimer.reset();
            }

            if (HotbarSlotStack.INSTANCE.isState() && !NucleusItemHelper.INSTANCE.matchesItemStackSecondary(player2.getMainHandItem())) {
               if (this.position != null) {
                  if (this.secondaryAmount != null) {
                     double secondaryAmount2 = this.secondaryAmount;
                     if (!player2.onGround() && (!(player2.getY() - secondaryAmount2 < 1.0) || !(player2.getDeltaMovement().y > 0.0))) {
                        this.secondaryAmount = null;
                        this.secondaryCooldownTimer.reset();
                        int idx = this.secondaryCount++;
                        String text2 = this.text;
                        int secondaryCount2 = this.secondaryCount;
                        String str = PowderMacroLogger.INSTANCE.resolveVarGetY(blockHitResult.getBlockPos());
                        String text4 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value2, 0, 1, null);
                        String text5 = str;
                        int index = secondaryCount2;
                        NebulaChatLogger.logText(text2, "Click " + index + " on " + text5 + " from " + text4 + " blocks, jumping at it");
                        InputController.INSTANCE.rightClick();
                     }
                  }
               } else if (CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
                  if (this.nucleusTravelFallback.getEnabled() == null || this.nucleusTravelFallback.getBlockPos() == null || this.altEnabled) {
                     if (this.secondaryCount >= this.altCount) {
                        if (player2.onGround()) {
                           if (!this.pendingEnabled && CooldownTimer.hasElapsedWithDefaults(this.secondaryCooldownTimer, false, 1, null) && this.nucleusTravelFallback.getBlockPos() == null) {
                              this.secondaryAmount = player2.getY();
                              this.pendingEnabled = true;
                              MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, true, null, null, 111, null);
                              return;
                           }

                           return;
                        }

                        if (this.secondaryAmount == null) {
                           return;
                        }

                        double secondaryAmount3 = this.secondaryAmount;
                        if (player2.getY() - secondaryAmount3 < 1.0) {
                           return;
                        }

                        this.secondaryAmount = null;
                     } else if (!CooldownTimer.hasElapsedWithDefaults(this.secondaryCooldownTimer, false, 1, null)) {
                        return;
                     }

                     this.secondaryCooldownTimer.reset();
                     int index2 = this.secondaryCount++;
                     String text3 = this.text;
                     int secondaryCount3 = this.secondaryCount;
                     String text6 = PowderMacroLogger.INSTANCE.resolveVarGetY(blockHitResult.getBlockPos());
                     String text7 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value2, 0, 1, null);
                     String text8 = this.nucleusTravelFallback.getBlockPos() != null ? ", walking" : "";
                     String text9 = text7;
                     String text10 = text6;
                     int index3 = secondaryCount3;
                     NebulaChatLogger.logText(text3, "Click " + index3 + " on " + text10 + " from " + text9 + " blocks" + text8);
                     InputController.INSTANCE.rightClick();
                  }
               }
            }
         } else {
            this.auxEnabled = false;
         }
      }
   }

   public final String getBlockPos() {
      String str = this.blockPos != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(this.blockPos) : null;
      BlockPos blockPos2 = this.nucleusTravelFallback.getBlockPos();
      String text2 = blockPos2 != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(blockPos2) : null;
      int secondaryCount2 = this.secondaryCount;
      String text3 = text2;
      String text4 = str;
      return "spot " + text4 + ", walking to " + text3 + ", clicks " + secondaryCount2;
   }

   public final void updateEntry() {
      if (this.entry != null) {
         this.entry.processTarget();
      }

      this.entry = null;
      this.position = null;
      this.updatePendingEnabled();
      this.nucleusTravelFallback.updateBlockPos();
   }

   public static final Unit resolveWalk(NucleusBlockMiner nucleusBlockMiner, Function1 callback, String str) {
      if (nucleusBlockMiner.nucleusTravelFallback.isSecondaryTravel()) {
         NebulaChatLogger.logText(
            nucleusBlockMiner.text,
            "No walk to " + (nucleusBlockMiner.blockPos != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(nucleusBlockMiner.blockPos) : null) + " (" + str + "), going with teleports"
         );
         return Unit.INSTANCE;
      } else {
         if (nucleusBlockMiner.blockPos != null) {
            BlockPos blockPos2 = nucleusBlockMiner.blockPos;
            HashSet trackedSet2 = nucleusBlockMiner.trackedSet;
            trackedSet2.add(blockPos2);
         }

         nucleusBlockMiner.blockPos = null;
         nucleusBlockMiner.count++;
         if (nucleusBlockMiner.count >= 3) {
            callback.invoke(str);
         } else {
            NebulaChatLogger.logText(nucleusBlockMiner.text, "No way there (" + str + "), trying another spot");
         }

         return Unit.INSTANCE;
      }
   }

   public static final Vec3 resolveDeferredEnabled(NucleusBlockMiner nucleusBlockMiner, Function1 callback, AABB bounds, Vec3 vec, Vec3 vec2) {
      return nucleusBlockMiner.deferredEnabled
         ? NucleusInteractionHelper.clampPointInsideBlockBridge((BlockPos)callback.invoke(vec2), vec2)
         : (bounds.contains(vec2) ? vec2 : (Vec3)bounds.clip(vec2, vec).orElse(null));
   }

   public static final boolean canHandleHandler(Function1 callback, Vec3 vec) {
      Vec3 vec2 = (Vec3)callback.invoke(vec);
      boolean matched;
      if (vec2 != null) {
         Vec3 vec3 = vec2;
         matched = vec.distanceTo(vec3) <= 3.0;
      } else {
         matched = false;
      }

      return matched;
   }

   public static final BlockPos resolveBlockPos(Set set, Vec3 vec) {
      Iterable iterable = set;
      Iterator it = iterable.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Object obj = it.next();
         Object item;
         if (!it.hasNext()) {
            item = obj;
         } else {
            BlockPos pos = (BlockPos)obj;
            double distSq = Vec3.atCenterOf(pos).distanceToSqr(vec);

            do {
               Object item2 = it.next();
               BlockPos pos2 = (BlockPos)item2;
               double distSq2 = Vec3.atCenterOf(pos2).distanceToSqr(vec);
               if (Double.compare(distSq, distSq2) > 0) {
                  obj = item2;
                  distSq = distSq2;
               }
            } while (it.hasNext());

            item = obj;
         }

         return (BlockPos)item;
      }
   }

}
