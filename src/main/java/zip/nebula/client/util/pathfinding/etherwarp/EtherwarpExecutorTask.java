package zip.nebula.client.util.pathfinding.etherwarp;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpController;
import zip.nebula.client.mixins.accessor.MinecraftAccessor;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.RotationTargetKind;
import zip.nebula.client.util.rotation.core.RotationTimingCalculator;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
public final class EtherwarpExecutorTask extends SubTaskBase {
   public static final EtherwarpExecutorTask INSTANCE = new EtherwarpExecutorTask();
   public static BlockPos targetPos = BlockPos.ZERO;
   public static RotationSettings rotationSettings = new RotationSettings(0.0, false, false, null, null, null, null, 127, null);
   public static boolean active;
   public static boolean currentActive;
   public static boolean primaryActive;
   public static boolean enabled = true;
   public static Rotation rotation;
   public static boolean secondaryActive;
   public static Runnable callback;
   public static Runnable activeCallback;
   public static Function1 handlerCallback;
   public static Runnable currentCallback;
   public static Runnable primaryCallback;
   public static Runnable secondaryCallback;
   public static EtherwarpExecutorTask.EtherwarpAttempt etherwarpAttempt;
   public static Function1 activeHandlerCallback;
   public static Function1 currentHandlerCallback;
   public static Function1 primaryHandlerCallback;
   public static boolean cachedActive;
   public static int selectedIndex = -1;
   public static Rotation activeRotation;
   public static float threshold;
   public static float activeThreshold = 0.04F;
   public static RotationHandle rotationHandle;
   public static boolean nextActive;
   public static BlockPos activeTargetPos = BlockPos.ZERO;
   public static boolean pendingActive;
   public static long lastTimestamp;
   public static int counter;
   public static boolean targetActive;
   public static boolean latestActive;
   public static int activeCounter;
   public static boolean previousActive;
   public static EtherwarpTarget etherwarpTarget;
   public static int currentCounter;
   public static int primaryCounter;
   public static Rotation currentRotation;
   public static int secondaryCounter;
   public static List items = CollectionsKt.emptyList();
   public static Rotation[] rotationArray = new Rotation[0];
   public static boolean[] flagArray = new boolean[0];
   public static int cachedCounter;
   public static boolean initialActive;
   public static int nextCounter;
   public static int activeSelectedIndex = -1;
   public static boolean defaultActive;

   private Rotation resolveRotation(Vec3 vec) {
      float amount = 0.0F;
      float[] floatVals = new float[]{0.04F, 0.0F};
      float[] floatVals2 = floatVals;
      int idx = 0;
      int length = floatVals.length;

      Rotation rotation2;
      for (; ; idx++) {
         if (idx >= length) {
            return null;
         }

         float amount2;
         MouseGcdGrid.GridSampleResult gridSampleResult;
         label54: {
            amount2 = floatVals2[idx];
            activeThreshold = amount2;
            gridSampleResult = Rotation.COMPANION.resolveStateTokens(targetPos, vec, amount2);
            if (gridSampleResult != null) {
               Double marginDegrees = gridSampleResult.getMarginDegrees();
               double value = marginDegrees.doubleValue();
               Double value2 = value >= (double)3 * MouseGcdGrid.COMPANION.getDegreesPerStep() ? marginDegrees : null;
               if (value2 != null) {
                  amount = (float)value2.doubleValue();
                  break label54;
               }
            }

            amount = 0.0F;
         }

         threshold = amount;
         if (gridSampleResult != null) {
            rotation2 = gridSampleResult.getRotation();
            if (rotation2 != null) {
               break;
            }
         }

         rotation2 = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, targetPos, vec, false, 0.0, amount2, 12, null);
         if (rotation2 != null) {
            break;
         }

         label66: {
            if (rotation != null) {
               rotation2 = rotation.getRotationAlt();
               if (rotation2 != null) {
                  Rotation rotation3 = rotation2;
                  rotation2 = RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation3, targetPos, vec, amount2) ? rotation3 : null;
                  break label66;
               }
            }

            rotation2 = null;
         }

         if (rotation2 != null) {
            break;
         }

         rotation2 = Rotation.COMPANION.resolveRotation(targetPos, vec, amount2);
         if (rotation2 != null) {
            break;
         }

         }

      return rotation2;
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      if (this.isRunning() && pendingActive && post.getPacket() instanceof ClientboundPlayerPositionPacket) {
         previousActive = true;
      }
   }

   public static final void updateEtherwarpExecutor() {
      Runnable callback2 = rotationSettings.getCallback();
      if (callback2 != null) {
         callback2.run();
      }

      nextActive = true;
   }

   @Override
   public void stopTask() {
      if (HotbarSlotStack.INSTANCE.isText("etherwarpexec-aotv")) {
         HotbarSlotStack.INSTANCE.processCount(selectedIndex, "etherwarpexec-aotv");
      }

      if (this.isRunning()) {
         this.setRunning(false);
         if (rotationHandle != null) {
            rotationHandle.processTarget();
         }

         rotationHandle = null;
         activeRotation = null;
         threshold = 0.0F;
         activeThreshold = 0.04F;
         nextActive = false;
         pendingActive = false;
         counter = 0;
         targetActive = false;
         latestActive = false;
         activeCounter = 0;
         previousActive = false;
         etherwarpTarget = null;
         currentCounter = 0;
         primaryCounter = 0;
         currentRotation = null;
         secondaryCounter = 0;
         items = CollectionsKt.emptyList();
         initialActive = false;
         nextCounter = 0;
         activeSelectedIndex = -1;
         defaultActive = false;
         cachedActive = false;
         rotation = null;
         selectedIndex = -1;
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 79, null);
         callback = null;
         activeCallback = null;
         handlerCallback = null;
         currentCallback = null;
         primaryCallback = null;
         secondaryCallback = null;
         etherwarpAttempt = null;
         activeHandlerCallback = null;
         super.stopTask();
      }
   }

   @Subscribe
   public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      if (this.isRunning() && targetActive) {
         targetActive = false;
         if (!startUseItem.isCancelled() && startUseItem.getHitResult().getType() == HitResult.Type.ENTITY) {
            startUseItem.cancel();
            ((MinecraftAccessor)zip.nebula.client.util.player.MinecraftAccessor.getInstance()).nebulaClient$setRightClickDelay(4);
            PlayerInteractionUtil.useItem(InteractionHand.MAIN_HAND);
         }
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleBlockPos((BlockPos)obj, (EtherwarpExecutorTask.EtherwarpSettings)obj2);
   }

   private boolean hasRotation(Rotation rotation2) {
      LocalPlayer player = zip.nebula.client.util.player.MinecraftAccessor.getPlayer();
      boolean flag;
      if (player != null) {
         LocalPlayer player2 = player;
         flag = RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation2, targetPos, EtherwarpAimHelper.INSTANCE.collectPositionNow(player2), activeThreshold);
      } else {
         flag = false;
      }

      return flag;
   }

   public final boolean isPendingActive() {
      return pendingActive;
   }

   public void handleBlockPos(BlockPos pos, EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings) {
      this.stopIfRunning();
      targetPos = pos;
      rotationSettings = etherwarpSettings.getRotationSettings();
      active = etherwarpSettings.isAlwaysHoldSneak();
      currentActive = etherwarpSettings.isSwapBack();
      primaryActive = etherwarpSettings.isWaitForJump();
      enabled = etherwarpSettings.isRequireGrounded();
      rotation = etherwarpSettings.getHintRotation();
      secondaryActive = etherwarpSettings.isClickOnTarget();
      callback = etherwarpSettings.getCallback();
      activeCallback = etherwarpSettings.getFailCallback();
      handlerCallback = etherwarpSettings.getLandedElsewhere();
      currentCallback = etherwarpSettings.getLostSight();
      primaryCallback = etherwarpSettings.getRefused();
      secondaryCallback = etherwarpSettings.getNoMana();
      etherwarpAttempt = etherwarpSettings.getNext();
      activeHandlerCallback = etherwarpSettings.getPredictionFailed();
      this.setRunning(true);
   }

   private void handleLocalPlayer(LocalPlayer player) {
      if (!defaultActive && !targetActive && !player.getAbilities().flying) {
         if (etherwarpAttempt != null) {
            Rotation rotation2;
            label50: {
               EtherwarpExecutorTask.EtherwarpAttempt etherwarpAttempt2 = etherwarpAttempt;
               defaultActive = true;
               MouseGcdGrid.GridSampleResult gridSampleResult = Rotation.Companion.applyWithDefaultsSecondary(
                  Rotation.COMPANION, etherwarpAttempt2.getTargetPos(), etherwarpAttempt2.getTargetPosition(), 0.0F, 4, null
               );
               if (gridSampleResult != null) {
                  rotation2 = gridSampleResult.getRotation();
                  if (rotation2 != null) {
                     break label50;
                  }
               }

               label37: {
                  rotation2 = etherwarpAttempt2.getRotation();
                  if (rotation2 != null) {
                     rotation2 = rotation2.getRotationAlt();
                     if (rotation2 != null) {
                        Rotation rotation3 = rotation2;
                        rotation2 = RaycastUtil.canEtherwarpToBlockDefault(RaycastUtil.INSTANCE, rotation3, etherwarpAttempt2.getTargetPos(), etherwarpAttempt2.getTargetPosition(), 0.0F, 8, null)
                           ? rotation3
                           : null;
                        break label37;
                     }
                  }

                  rotation2 = null;
               }

               if (rotation2 == null) {
                  return;
               }
            }

            Rotation rotation4 = rotation2;
            rotationHandle = RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               new ExactAim(rotation4),
               new AimSettings(rotationSettings.getDurationModifier(), RotationTargetKind.BLOCK),
               false,
               4,
               null
            );
         }
      }
   }

   private boolean canLocalPlayer(LocalPlayer player) {
      Integer intVal = SkyBlockItemUtils.applyWithDefaults(player.getInventory().getSelectedItem(), false, 1, null);
      if (intVal != null) {
         int idx = intVal;
         if (!ActionBarStatsParser.INSTANCE.isCount(idx)) {
            return true;
         } else {
            if (secondaryCallback == null) {
               nextCounter = 0;
            }

            if (secondaryCallback != null) {
               Runnable task = secondaryCallback;
               INSTANCE.handleCallback(task);
            }

            return false;
         }
      } else {
         return true;
      }
   }

   private void updateEtherwarpExecutorNow() {
      if (defaultActive) {
         defaultActive = false;
         nextActive = false;
         activeRotation = null;
      }
   }

   private void handleLocalPlayerNow(LocalPlayer player) {
      if (!player.getAbilities().flying) {
         this.updateEtherwarpExecutorActive();
      } else {
         activeSelectedIndex = 0;
         EtherwarpAimHelper.INSTANCE.updateEtherwarpAim();
      }
   }

   private boolean hasRotationNow(Rotation rotation2) {
      if (!(threshold <= 0.0F)) {
         boolean flag;
         if (activeRotation != null) {
            Rotation rotation3 = activeRotation;
            flag = !(rotation2.computeDistance(rotation3) <= threshold);
         } else {
            flag = false;
         }

         if (flag) {
            return false;
         }
      }

      return true;
   }

   private void handleCallback(Runnable task) {
      this.stopTask();
      task.run();
   }

   private void handleLocalPlayer(LocalPlayer player, boolean flag) {
      Function1 callback2 = activeHandlerCallback;
      if (callback2 != null && this.hasLocalPlayer(player)) {
         long val = Math.max(1000L, (long)(RotationTimingCalculator.INSTANCE.getDistance() * (double)3));
         ZeroPingEtherwarpController.INSTANCE
            .updateEntry(ZeroPingEtherwarpController.INSTANCE.resolvePosition(targetPos), Rotation.COMPANION.getRotationSecondary(), val, this.resolveHandlerCallback(callback2));
         cachedActive = true;
      } else {
         InputController.INSTANCE.rightClick();
         targetActive = true;
         cachedActive = false;
      }

      activeTargetPos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(player);
      pendingActive = true;
      previousActive = false;
      initialActive = flag;
      nextCounter = 0;
      lastTimestamp = System.currentTimeMillis();
      int idx = counter++;
   }

   private boolean canLocalPlayerNow(LocalPlayer player) {
      return this.hasLocalPlayer(player) && (ZeroPingEtherwarpController.INSTANCE.isSecondaryPending() || !ZeroPingEtherwarpController.INSTANCE.isSecondaryEntry());
   }

   public static final boolean canEtherwarpExecutorTask(EtherwarpExecutorTask etherwarpExecutorTask, Rotation rotation2) {
      return etherwarpExecutorTask.hasRotation(rotation2);
   }

   private int resolveEtherwarpExecutor() {
      return RotationTimingCalculator.INSTANCE.computeCount();
   }

   public static final void updateEtherwarpExecutorSafe() {
      if (INSTANCE.isRunning() && !pendingActive) {
         INSTANCE.updateEtherwarpExecutorDirect();
      }
   }

   public static final Unit dispatchHandlerCallback(Function1 callback2, ZeroPingEtherwarpController.Outcome outcome) {
      if (INSTANCE.isRunning() && cachedActive) {
         INSTANCE.stopTask();
      }

      callback2.invoke(outcome);
      return Unit.INSTANCE;
   }

   public void handleBlockPosNow(BlockPos pos, EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings) {
      if (this.isRunning() && Objects.equals(pos, targetPos)) {
         rotationSettings = etherwarpSettings.getRotationSettings();
         active = etherwarpSettings.isAlwaysHoldSneak();
         currentActive = etherwarpSettings.isSwapBack();
         primaryActive = etherwarpSettings.isWaitForJump();
         enabled = etherwarpSettings.isRequireGrounded();
         rotation = etherwarpSettings.getHintRotation();
         secondaryActive = etherwarpSettings.isClickOnTarget();
         callback = etherwarpSettings.getCallback();
         activeCallback = etherwarpSettings.getFailCallback();
         handlerCallback = etherwarpSettings.getLandedElsewhere();
         currentCallback = etherwarpSettings.getLostSight();
         primaryCallback = etherwarpSettings.getRefused();
         secondaryCallback = etherwarpSettings.getNoMana();
         etherwarpAttempt = etherwarpSettings.getNext();
         activeHandlerCallback = etherwarpSettings.getPredictionFailed();
      } else {
         this.handleBlockPos(pos, etherwarpSettings);
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      Rotation rotation2 = null;
      if (this.isRunning()) {
         if (selectedIndex == -1) {
            String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
            if (intVal == null) {
               NebulaChatLogger.processTextPrimary("Failed to find AOTV/AOTE in hotbar!");
               this.updateEtherwarpExecutorFast();
               return;
            }

            selectedIndex = intVal;
            ItemStack itemStack = zip.nebula.client.util.player.MinecraftAccessor.getPlayer().getInventory().getItem(selectedIndex);
            CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(itemStack);
            if (!(compoundTag != null) || (compoundTag.getIntOr("ethermerge", 0) != 1)) {
               NebulaChatLogger.processTextPrimary("AOTV/AOTE does not have Etherwarp Conduit!");
               this.updateEtherwarpExecutorFast();
               return;
            }
         }

         if (!HotbarSlotStack.INSTANCE.isCount(selectedIndex, "etherwarpexec-aotv")) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, selectedIndex, "etherwarpexec-aotv", null, 4, null);
         }

         LocalPlayer player = zip.nebula.client.util.player.MinecraftAccessor.getPlayer();
         boolean flag = player.getInventory().getSelectedSlot() == selectedIndex;
         if (activeSelectedIndex >= 0) {
            if (player.getAbilities().flying) {
               activeSelectedIndex++;
               if (activeSelectedIndex <= 10) {
                  EtherwarpAimHelper.INSTANCE.updateEtherwarpAim();
                  return;
               }
            }

            this.updateEtherwarpExecutorActive();
         } else {
            if (!pendingActive
               && zip.nebula.client.util.player.MinecraftAccessor.getInstance().gui.screen() == null
               && zip.nebula.client.util.player.MinecraftAccessor.getInstance().gui.overlay() == null
               && !ServerTickTracker.INSTANCE.isLaggingOverMs(250L)) {
               nextCounter++;
               if (nextCounter > 200) {
                  BlockPos pos = targetPos;
                  Rotation rotationSecondary = Rotation.COMPANION.getRotationSecondary();
                  Rotation rotation3 = activeRotation;
                  boolean matched = nextActive;
                  boolean isRunning = RotationController.INSTANCE.isRunning();
                  Boolean boolVal = rotationHandle != null ? rotationHandle.isStateSecondary() : null;
                  boolean isMovementLocked = MovementController.INSTANCE.isMovementLocked();
                  Pose pose = player.getPose();
                  boolean matched2 = RaycastUtil.canEtherwarpToBlockDefault(
                     RaycastUtil.INSTANCE, Rotation.COMPANION.getRotationSecondary(), targetPos, null, 0.0F, 12, null
                  );
                  Pose pose2 = pose;
                  boolean matched3 = isMovementLocked;
                  Boolean boolVal2 = boolVal;
                  boolean matched4 = isRunning;
                  boolean matched5 = matched;
                  Rotation rotation4 = rotation3;
                  Rotation rotation5 = rotationSecondary;
                  BlockPos pos2 = pos;
                  PathfinderSessionLogger.INSTANCE.applyText(
                     "Etherwarp to "
                        + pos2
                        + " stalled before clicking: view="
                        + rotation5
                        + ", target="
                        + rotation4
                        + ", rotated="
                        + matched5
                        + ", rotating="
                        + matched4
                        + ", aimActive="
                        + boolVal2
                        + ", serverSneak="
                        + matched3
                        + ", pose="
                        + pose2
                        + ", itemReady="
                        + flag
                        + ", warps="
                        + matched2
                  );
                  this.updateEtherwarpExecutorDirect();
                  return;
               }
            }

            boolean matched6;
            boolean matched7;
            label482: {
               matched6 = player.onClimbable();
               label451:
               if (!player.onGround()) {
                  if (matched6) {
                     AABB boundingBox = player.getBoundingBox();
                     if (zip.nebula.client.util.player.MinecraftAccessor.getLevel()
                        .findSupportingBlock(player, new AABB(boundingBox.minX, boundingBox.minY - 1.0E-6, boundingBox.minZ, boundingBox.maxX, boundingBox.minY, boundingBox.maxZ))
                        .isPresent()) {
                        break label451;
                     }
                  }

                  matched7 = false;
                  break label482;
               }

               matched7 = true;
            }

            boolean matched8 = matched7;
            if (!matched8 && matched6 && !player.getAbilities().flying) {
               MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, false, null, 95, null);
            } else {
               boolean matched9 = EtherwarpAimHelper.INSTANCE.canLocalPlayerSafe(player) && MovementController.INSTANCE.isMovementLocked();
               boolean matched10 = flag
                  && matched9
                  && !this.canLocalPlayerNow(player)
                  && !EtherwarpAimHelper.INSTANCE.canLocalPlayer(player, this.resolveRotationAlt(player), targetPos);
               if (primaryActive && !pendingActive) {
                  if (matched9) {
                     Vec3 vec = MobHeadTextureUtil.resolveVecForPlayerAlt(zip.nebula.client.util.player.MinecraftAccessor.getPlayer());
                     Rotation rotation6 = Rotation.Companion.applyWithDefaults(
                        Rotation.COMPANION, targetPos, vec, false, 0.0, 0.0F, 28, null
                     );
                     activeThreshold = rotation6 != null ? 0.04F : 0.0F;
                     Rotation rotation7 = rotation6;
                     if (rotation6 == null) {
                        rotation7 = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, targetPos, vec, false, 0.0, 0.0F, 12, null);
                        if (rotation7 == null) {
                           rotation7 = Rotation.COMPANION.resolveRotationSecondary(WorldUtils.centerOf(targetPos), vec);
                        }
                     }

                     Rotation rotation8 = rotation7;
                     if (!latestActive) {
                        MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, true, null, null, 111, null);
                        latestActive = true;
                     } else {
                        MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 111, null);
                     }

                     rotationHandle = RotationController.invokeWithDefaults(
                        RotationController.INSTANCE,
                        new ExactAim(rotation8),
                        new AimSettings(rotationSettings.getDurationModifier() * 0.5, RotationTargetKind.BLOCK),
                        false,
                        4,
                        null
                     );
                     if (RaycastUtil.canEtherwarpToBlockDefault(RaycastUtil.INSTANCE, this.resolveRotationAlt(player), targetPos, null, activeThreshold, 4, null)
                        && flag) {
                        if (EtherwarpAimHelper.INSTANCE.canLocalPlayer(player, this.resolveRotationAlt(player), targetPos)) {
                           return;
                        }

                        this.handleLocalPlayer(player, false);
                     } else if (matched8 && latestActive) {
                        int idx = activeCounter++;
                        if (activeCounter >= 3) {
                           NebulaChatLogger.processTextPrimary("Failed to etherwarp after 3 jump attempts!");
                           this.updateEtherwarpExecutorFast();
                           return;
                        }

                        latestActive = false;
                     }
                  }
               } else if (pendingActive
                  || counter <= 0
                  || !Objects.equals(targetPos, MobHeadTextureUtil.resolveBlockPosForEntityPrimary(player))
                     && !EtherwarpAimHelper.INSTANCE.canBlockPos(targetPos, player.position())) {
                  if (!pendingActive && !enabled && EtherwarpAimHelper.INSTANCE.canLocalPlayer(player)) {
                     this.handleLocalPlayerNow(player, matched10);
                  } else if (!enabled || pendingActive || matched8) {
                     if (!pendingActive && !nextActive) {
                        if (activeRotation == null) {
                           Vec3 vec2;
                           label385: {
                              vec2 = EtherwarpAimHelper.INSTANCE.collectPositionNow(player);
                              threshold = 0.0F;
                              if (etherwarpTarget != null) {
                                 EtherwarpTarget etherwarpTarget2 = etherwarpTarget;
                                 Rotation rotation9 = etherwarpTarget2.resolveRotation(vec2);
                                 if (rotation9 != null) {
                                    Rotation rotation10 = rotation9;
                                    activeThreshold = etherwarpTarget2.getThreshold();
                                    rotation2 = rotation10;
                                 } else {
                                    rotation2 = null;
                                 }

                                 if (rotation2 != null) {
                                    break label385;
                                 }
                              }

                              rotation2 = this.resolveRotation(vec2);
                           }

                           activeRotation = rotation2;
                           if (activeRotation == null) {
                              PathfinderSessionLogger pathfinderSessionLogger = PathfinderSessionLogger.INSTANCE;
                              BlockPos pos3 = targetPos;
                              Vec3 vec3 = vec2;
                              Pose pose3 = player.getPose();
                              boolean matched11 = matched9;
                              Rotation rotation11 = rotation;
                              Boolean boolVal3;
                              if (rotation != null) {
                                 Rotation rotation12 = rotation;
                                 Rotation rotation13 = rotation;
                                 Pose pose4 = pose3;
                                 BlockPos pos4 = pos3;
                                 PathfinderSessionLogger pathfinderSessionLogger2 = pathfinderSessionLogger;
                                 Boolean boolVal4 = RaycastUtil.canEtherwarpToBlockDefault(RaycastUtil.INSTANCE, rotation12, targetPos, vec2, 0.0F, 8, null);
                                 pathfinderSessionLogger = pathfinderSessionLogger2;
                                 pos3 = pos4;
                                 vec3 = vec2;
                                 pose3 = pose4;
                                 matched11 = matched9;
                                 rotation11 = rotation13;
                                 boolVal3 = boolVal4;
                              } else {
                                 boolVal3 = null;
                              }

                              Boolean boolVal5;
                              label377: {
                                 if (rotation != null) {
                                    Rotation rotationAlt = rotation.getRotationAlt();
                                    if (rotationAlt != null) {
                                       Rotation rotation14 = rotationAlt;
                                       Boolean boolVal6 = boolVal3;
                                       Rotation rotation15 = rotation11;
                                       boolean matched12 = matched11;
                                       Pose pose5 = pose3;
                                       Vec3 vec4 = vec3;
                                       BlockPos pos5 = pos3;
                                       PathfinderSessionLogger pathfinderSessionLogger3 = pathfinderSessionLogger;
                                       Boolean boolVal7 = RaycastUtil.canEtherwarpToBlockDefault(RaycastUtil.INSTANCE, rotation14, targetPos, vec2, 0.0F, 8, null);
                                       pathfinderSessionLogger = pathfinderSessionLogger3;
                                       pos3 = pos5;
                                       vec3 = vec4;
                                       pose3 = pose5;
                                       matched11 = matched12;
                                       rotation11 = rotation15;
                                       boolVal3 = boolVal6;
                                       boolVal5 = boolVal7;
                                       break label377;
                                    }
                                 }

                                 boolVal5 = null;
                              }

                              Boolean boolVal8 = boolVal5;
                              Boolean boolVal9 = boolVal3;
                              Rotation rotation16 = rotation11;
                              boolean matched13 = matched11;
                              Pose pose6 = pose3;
                              Vec3 vec5 = vec3;
                              BlockPos pos6 = pos3;
                              pathfinderSessionLogger.applyText(
                                 "Etherwarp to "
                                    + pos6
                                    + ": no view from "
                                    + vec5
                                    + " (pose "
                                    + pose6
                                    + ", sneaking on the server "
                                    + matched13
                                    + "), hint "
                                    + rotation16
                                    + " warps "
                                    + boolVal9
                                    + ", on the grid "
                                    + boolVal8
                              );
                              this.updateEtherwarpExecutorDirect();
                              return;
                           }
                        }

                        Rotation rotation17 = activeRotation;
                        rotationHandle = RotationController.invokeWithDefaults(
                           RotationController.INSTANCE,
                           threshold > 0.0F
                              ? new ViewAim(rotation17, threshold, threshold * 2.0F, ((kotlin.jvm.functions.Function1) (_a0) -> EtherwarpExecutorTask.canEtherwarpExecutorTask((EtherwarpExecutorTask)(this), ((zip.nebula.client.util.rotation.core.Rotation) _a0))))
                              : new ExactAim(rotation17),
                           new AimSettings(rotationSettings.getDurationModifier(), false, RotationTargetKind.BLOCK, ((Runnable) EtherwarpExecutorTask::updateEtherwarpExecutorSafe), ((Runnable) EtherwarpExecutorTask::updateEtherwarpExecutor)),
                           false,
                           4,
                           null
                        );
                        Rotation rotation18 = this.resolveRotationAlt(player);
                        if (secondaryActive && matched10 && this.hasRotationNow(rotation18) && this.hasRotation(rotation18) && this.canLocalPlayer(player)) {
                           this.handleLocalPlayer(player, false);
                        }
                     } else if (!pendingActive) {
                        if (matched9) {
                           if (!this.hasRotation(Rotation.COMPANION.getRotationSecondary())) {
                              BlockPos pos7 = targetPos;
                              Rotation rotationSecondary2 = Rotation.COMPANION.getRotationSecondary();
                              Vec3 vec6 = EtherwarpAimHelper.INSTANCE.collectPositionNow(player);
                              Rotation rotation19 = rotationSecondary2;
                              BlockPos pos8 = pos7;
                              PathfinderSessionLogger.INSTANCE.applyText("Etherwarp to " + pos8 + ": settled view " + rotation19 + " no longer warps from " + vec6);
                              this.updateEtherwarpExecutorDirect();
                           } else if (this.hasRotation(this.resolveRotationAlt(player))) {
                              if (flag
                                 && !this.canLocalPlayerNow(player)
                                 && this.canLocalPlayer(player)
                                 && !EtherwarpAimHelper.INSTANCE.canLocalPlayer(player, this.resolveRotationAlt(player), targetPos)) {
                                 this.handleLocalPlayer(player, false);
                              }
                           }
                        }
                     } else if (ActionBarStatsParser.INSTANCE.getSecondaryTimestamp() >= lastTimestamp) {
                        this.updateEtherwarpExecutorNext();
                     } else {
                        if (!ServerTickTracker.INSTANCE.isLaggingOverMs(250L)) {
                           int index = nextCounter++;
                        }

                        BlockPos pos9 = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(player);
                        Function1 callback2 = handlerCallback;
                        boolean matched14 = nextCounter > this.resolveEtherwarpExecutor() + 2;
                        if (!Objects.equals(targetPos, pos9)
                           && (!previousActive && !cachedActive || !EtherwarpAimHelper.INSTANCE.canBlockPos(targetPos, player.position()))) {
                           if (callback2 != null && previousActive && !Objects.equals(pos9, activeTargetPos)) {
                              this.stopTask();
                              callback2.invoke(pos9);
                           } else {
                              if ((previousActive || !initialActive) && WorldUtils.blockDistance(pos9, activeTargetPos) > 5.0) {
                                 NebulaChatLogger.processTextPrimary("Teleported to unexpected position!");
                                 this.updateEtherwarpExecutorFast();
                                 return;
                              }

                              if (matched14) {
                                 if (counter >= 2) {
                                    this.updateEtherwarpExecutorCached();
                                    return;
                                 }

                                 pendingActive = false;
                                 nextCounter = 0;
                                 if (primaryActive) {
                                    latestActive = false;
                                 }

                                 this.updateEtherwarpExecutorNow();
                              } else {
                                 this.handleLocalPlayer(player);
                              }
                           }
                        } else {
                           this.handleLocalPlayerNow(player);
                        }
                     }
                  }
               } else {
                  this.handleLocalPlayerNow(player);
               }
            }
         }
      }
   }

   private void updateEtherwarpExecutorDirect() {
      if (currentCallback == null) {
         NebulaChatLogger.processTextPrimary("Failed to find rotation to etherwarp block " + targetPos + "!");
         this.updateEtherwarpExecutorFast();
      } else {
         Runnable task = currentCallback;
         this.stopTask();
         task.run();
      }
   }

   private Rotation resolveRotationAlt(LocalPlayer player) {
      Rotation rotationSecondary = Rotation.COMPANION.getRotationSecondary();
      if (this.hasLocalPlayer(player)) {
         return rotationSecondary;
      } else {
         HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(
            RaycastUtil.INSTANCE, player.getEyePosition(), rotationSecondary, 0.0, 0.0, null, false, false, null, 252, null
         );
         return hitResult.getType() == HitResult.Type.BLOCK ? Rotation.COMPANION.getRotationAlt() : rotationSecondary;
      }
   }

   private Rotation resolveRotation(LocalPlayer player, EtherwarpTarget etherwarpTarget2) {
      if (currentRotation != null) {
         Rotation rotation2 = currentRotation;
         if (primaryCounter <= secondaryCounter + 2) {
            return rotation2;
         }
      }

      currentRotation = null;
      Vec3 vec = EtherwarpAimHelper.INSTANCE.collectPositionNow(player);
      int idx = primaryCounter - cachedCounter;
      if (items.isEmpty() || idx > 15 || ((Vec3)items.get(idx)).distanceTo(vec) > 0.1) {
         items = EtherwarpAimHelper.INSTANCE.collectItems(player, 30);
         rotationArray = new Rotation[items.size()];
         flagArray = new boolean[items.size()];
         cachedCounter = primaryCounter;
         idx = 0;
      }

      Rotation rotation3 = null;

      for (int i = 1; i < 31; i++) {
         int index = idx + i;
         if (index >= items.size()) {
            break;
         }

         if (!flagArray[index]) {
            rotationArray[index] = etherwarpTarget2.resolveRotation((Vec3)items.get(index));
            flagArray[index] = true;
         }

         if (rotationArray[index] != null) {
            Rotation rotation4 = (rotationArray[index]);
            rotation3 = rotation4;
            int index2 = (int)Math.ceil(RotationController.invokeWithDefaultsExtra(RotationController.INSTANCE, rotation4, rotationSettings.getDurationModifier(), 0.0, 4, null) * 20.0);
            if (index2 + 2 <= i) {
               currentRotation = rotation4;
               secondaryCounter = primaryCounter + i;
               BlockPos pos = targetPos;
               PathfinderSessionLogger.INSTANCE.applyText("Etherwarp to " + pos + " from the fall: view for " + i + " ticks ahead, the turn about " + index2);
               return rotation4;
            }
         }
      }

      return rotation3;
   }

   private void updateEtherwarpExecutorFast() {
      Runnable task = activeCallback;
      this.stopTask();
      if (task != null) {
         task.run();
      }
   }

   private void updateEtherwarpExecutorCached() {
      if (primaryCallback == null) {
         NebulaChatLogger.processTextPrimary("Failed to TP to target etherwarp block after 2 tries!");
         this.updateEtherwarpExecutorFast();
      } else {
         Runnable task = primaryCallback;
         this.stopTask();
         task.run();
      }
   }

   private void updateEtherwarpExecutorActive() {
      int idx = selectedIndex;
      Runnable task = callback;
      boolean flag = active;
      boolean matched = !currentActive;
      EtherwarpExecutorTask.EtherwarpAttempt etherwarpAttempt2 = etherwarpAttempt;
      RotationHandle rotationHandle2 = rotationHandle;
      RotationHandle rotationHandle3 = defaultActive ? rotationHandle2 : null;
      if (rotationHandle3 != null) {
         rotationHandle = null;
      }

      this.stopTask();
      if (flag) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
      }

      if (matched) {
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "etherwarpexec-aotv", null, 4, null);
         selectedIndex = idx;
      }

      if (task != null) {
         task.run();
      }

      if (rotationHandle3 != null) {
         if (this.isRunning() && Objects.equals(targetPos, etherwarpAttempt2 != null ? etherwarpAttempt2.getTargetPos() : null) && rotationHandle == null) {
            rotationHandle = rotationHandle3;
         } else {
            rotationHandle3.processTarget();
         }
      }
   }

   private boolean hasLocalPlayer(LocalPlayer player) {
      return activeHandlerCallback != null && !primaryActive && !player.getAbilities().flying && !ZeroPingEtherwarpController.INSTANCE.checkTimestamp();
   }

   private void updateEtherwarpExecutorNext() {
      if (secondaryCallback != null) {
         Runnable task = secondaryCallback;
         INSTANCE.handleCallback(task);
      } else {
         pendingActive = false;
         int idx = counter;
         counter = idx + -1;
         this.updateEtherwarpExecutorNow();
      }
   }

   private Function1 resolveHandlerCallback(Function1 callback2) {
      Function1 callback3 = currentHandlerCallback;
      if (callback3 != null) {
         Function1 callback4 = primaryHandlerCallback == callback2 ? callback3 : null;
         if (callback4 != null) {
            return callback4;
         }
      }

      callback3 = ((kotlin.jvm.functions.Function1) outcome -> EtherwarpExecutorTask.dispatchHandlerCallback(callback2, (ZeroPingEtherwarpController.Outcome) outcome));
      primaryHandlerCallback = callback2;
      currentHandlerCallback = callback3;
      return callback3;
   }

   private void handleLocalPlayerNow(LocalPlayer player, boolean flag) {
      activeRotation = null;
      threshold = 0.0F;
      nextActive = false;
      EtherwarpTarget etherwarpTarget2 = etherwarpTarget;
      if (etherwarpTarget == null) {
         EtherwarpTarget etherwarpTarget3 = new EtherwarpTarget(targetPos);
         etherwarpTarget = etherwarpTarget3;
         etherwarpTarget2 = etherwarpTarget3;
      }

      EtherwarpTarget etherwarpTarget4 = etherwarpTarget2;
      if (flag && EtherwarpAimHelper.INSTANCE.canLocalPlayer(player, this.resolveRotationAlt(player), targetPos, etherwarpTarget4.getThreshold()) && this.canLocalPlayer(player)) {
         this.handleLocalPlayer(player, true);
      } else if (this.isRunning()) {
         int idx = primaryCounter++;
         Rotation rotation2 = player.getAbilities().flying ? etherwarpTarget4.resolveRotation(EtherwarpAimHelper.INSTANCE.collectPositionSafe(player)) : this.resolveRotation(player, etherwarpTarget4);
         if (rotation2 == null) {
            if (!ServerTickTracker.INSTANCE.isLaggingOverMs(250L)) {
               int index = currentCounter++;
            }

            if (currentCounter > 60 || player.getAbilities().flying && EtherwarpAimHelper.INSTANCE.canLocalPlayerDirect(player)) {
               this.updateEtherwarpExecutorDirect();
            }
         } else {
            currentCounter = 0;
            rotationHandle = RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               new ExactAim(rotation2),
               new AimSettings(rotationSettings.getDurationModifier(), RotationTargetKind.BLOCK),
               false,
               4,
               null
            );
         }
      }
   }


   public static final class EtherwarpAttempt {
      public final BlockPos targetPos;
      public final Vec3 targetPosition;
      public final Rotation rotation;

      public EtherwarpAttempt(BlockPos targetPos2, Vec3 targetPosition2, Rotation rotation2) {
         this.targetPos = targetPos2;
         this.targetPosition = targetPosition2;
         this.rotation = rotation2;
      }

      public final BlockPos getTargetPos() {
         return this.targetPos;
      }

      public final Vec3 getTargetPosition() {
         return this.targetPosition;
      }

      public final Rotation getRotation() {
         return this.rotation;
      }
   }

   public static final class EtherwarpSettings {
      public final RotationSettings rotationSettings;
      public final boolean alwaysHoldSneak;
      public final boolean swapBack;
      public final boolean waitForJump;
      public final boolean requireGrounded;
      public final Rotation hintRotation;
      public final boolean clickOnTarget;
      public final Runnable callback;
      public final Runnable failCallback;
      public final Function1 landedElsewhere;
      public final Runnable lostSight;
      public final Runnable refused;
      public final Runnable noMana;
      public final EtherwarpExecutorTask.EtherwarpAttempt next;
      public final Function1 predictionFailed;
      public static final int COUNTER;
      public static boolean active;

      public final boolean isAlwaysHoldSneak() {
         return this.alwaysHoldSneak;
      }

      public final Function1 getPredictionFailed() {
         return this.predictionFailed;
      }

      public static EtherwarpExecutorTask.EtherwarpSettings copyWithDefaults(
         EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings,
         RotationSettings rotationSettings2,
         boolean flag,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         Rotation rotation2,
         boolean flag5,
         Runnable task,
         Runnable task2,
         Function1 callback2,
         Runnable task3,
         Runnable task4,
         Runnable task5,
         EtherwarpExecutorTask.EtherwarpAttempt etherwarpAttempt2,
         Function1 callback3,
         int idx,
         Object obj
      ) {
         if ((idx & 1) != 0) {
            rotationSettings2 = etherwarpSettings.rotationSettings;
         }

         if ((idx & 2) != 0) {
            flag = etherwarpSettings.alwaysHoldSneak;
         }

         if ((idx & 4) != 0) {
            flag2 = etherwarpSettings.swapBack;
         }

         if ((idx & 8) != 0) {
            flag3 = etherwarpSettings.waitForJump;
         }

         if ((idx & 16) != 0) {
            flag4 = etherwarpSettings.requireGrounded;
         }

         if ((idx & 32) != 0) {
            rotation2 = etherwarpSettings.hintRotation;
         }

         if ((idx & 64) != 0) {
            flag5 = etherwarpSettings.clickOnTarget;
         }

         if ((idx & 128) != 0) {
            task = etherwarpSettings.callback;
         }

         if ((idx & 256) != 0) {
            task2 = etherwarpSettings.failCallback;
         }

         if ((idx & 512) != 0) {
            callback2 = etherwarpSettings.landedElsewhere;
         }

         if ((idx & 1024) != 0) {
            task3 = etherwarpSettings.lostSight;
         }

         if ((idx & 2048) != 0) {
            task4 = etherwarpSettings.refused;
         }

         if ((idx & 4096) != 0) {
            task5 = etherwarpSettings.noMana;
         }

         if ((idx & 8192) != 0) {
            etherwarpAttempt2 = etherwarpSettings.next;
         }

         if ((idx & 16384) != 0) {
            callback3 = etherwarpSettings.predictionFailed;
         }

         return etherwarpSettings.resolveEtherwarpSettings(rotationSettings2, flag, flag2, flag3, flag4, rotation2, flag5, task, task2, callback2, task3, task4, task5, etherwarpAttempt2, callback3);
      }

      public final EtherwarpExecutorTask.EtherwarpAttempt getNext() {
         return this.next;
      }

      public final Runnable getNoMana() {
         return this.noMana;
      }

      public final RotationSettings getRotationSettings() {
         return this.rotationSettings;
      }

      public static void setActive(boolean flag) {
         active = flag;
      }

      public final Runnable getCallback() {
         return this.callback;
      }

      public static boolean isActive() {
         return active;
      }

      public final EtherwarpExecutorTask.EtherwarpSettings resolveEtherwarpSettings(
         RotationSettings rotationSettings2,
         boolean flag,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         Rotation rotation2,
         boolean flag5,
         Runnable task,
         Runnable task2,
         Function1 callback2,
         Runnable task3,
         Runnable task4,
         Runnable task5,
         EtherwarpExecutorTask.EtherwarpAttempt etherwarpAttempt2,
         Function1 callback3
      ) {
         return new EtherwarpExecutorTask.EtherwarpSettings(rotationSettings2, flag, flag2, flag3, flag4, rotation2, flag5, task, task2, callback2, task3, task4, task5, etherwarpAttempt2, callback3);
      }

      public final Runnable getFailCallback() {
         return this.failCallback;
      }

      public final boolean isSwapBack() {
         return this.swapBack;
      }

      public final Rotation getHintRotation() {
         return this.hintRotation;
      }

      public final boolean isRequireGrounded() {
         return this.requireGrounded;
      }

      public EtherwarpSettings() {
         this(null, false, false, false, false, null, false, null, null, null, null, null, null, null, null, 32767, null);
      }

      public EtherwarpSettings(
         RotationSettings rotationSettings2,
         boolean alwaysHoldSneak2,
         boolean swapBack2,
         boolean waitForJump2,
         boolean requireGrounded2,
         Rotation hintRotation2,
         boolean clickOnTarget2,
         Runnable callback2,
         Runnable failCallback2,
         Function1 landedElsewhere2,
         Runnable lostSight2,
         Runnable refused2,
         Runnable noMana2,
         EtherwarpExecutorTask.EtherwarpAttempt next2,
         Function1 predictionFailed2
      ) {
         this.rotationSettings = rotationSettings2;
         this.alwaysHoldSneak = alwaysHoldSneak2;
         this.swapBack = swapBack2;
         this.waitForJump = waitForJump2;
         this.requireGrounded = requireGrounded2;
         this.hintRotation = hintRotation2;
         this.clickOnTarget = clickOnTarget2;
         this.callback = callback2;
         this.failCallback = failCallback2;
         this.landedElsewhere = landedElsewhere2;
         this.lostSight = lostSight2;
         this.refused = refused2;
         this.noMana = noMana2;
         this.next = next2;
         this.predictionFailed = predictionFailed2;
      }

      public EtherwarpSettings(
         RotationSettings rotationSettings2,
         boolean flag,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         Rotation rotation2,
         boolean flag5,
         Runnable task,
         Runnable task2,
         Function1 callback2,
         Runnable task3,
         Runnable task4,
         Runnable task5,
         EtherwarpExecutorTask.EtherwarpAttempt etherwarpAttempt2,
         Function1 callback3,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            rotationSettings2 = new RotationSettings(0.0, false, false, null, null, null, null, 127, null);
         }

         if ((idx & 2) != 0) {
            flag = false;
         }

         if ((idx & 4) != 0) {
            flag2 = true;
         }

         if ((idx & 8) != 0) {
            flag3 = false;
         }

         if ((idx & 16) != 0) {
            flag4 = true;
         }

         if ((idx & 32) != 0) {
            rotation2 = null;
         }

         if ((idx & 64) != 0) {
            flag5 = false;
         }

         if ((idx & 128) != 0) {
            task = null;
         }

         if ((idx & 256) != 0) {
            task2 = null;
         }

         if ((idx & 512) != 0) {
            callback2 = null;
         }

         if ((idx & 1024) != 0) {
            task3 = null;
         }

         if ((idx & 2048) != 0) {
            task4 = null;
         }

         if ((idx & 4096) != 0) {
            task5 = null;
         }

         if ((idx & 8192) != 0) {
            etherwarpAttempt2 = null;
         }

         if ((idx & 16384) != 0) {
            callback3 = null;
         }

         this(rotationSettings2, flag, flag2, flag3, flag4, rotation2, flag5, task, task2, callback2, task3, task4, task5, etherwarpAttempt2, callback3);
      }

      static {
         if (isActive()) {
            setActive(true);
         }

         COUNTER = 8;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EtherwarpExecutorTask.EtherwarpSettings)) {
            return false;
         } else {
            EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings = (EtherwarpExecutorTask.EtherwarpSettings)other;
            if (!Objects.equals(this.rotationSettings, etherwarpSettings.rotationSettings)) {
               return false;
            } else if (this.alwaysHoldSneak != etherwarpSettings.alwaysHoldSneak) {
               return false;
            } else if (this.swapBack != etherwarpSettings.swapBack) {
               return false;
            } else if (this.waitForJump != etherwarpSettings.waitForJump) {
               return false;
            } else if (this.requireGrounded != etherwarpSettings.requireGrounded) {
               return false;
            } else if (!Objects.equals(this.hintRotation, etherwarpSettings.hintRotation)) {
               return false;
            } else if (this.clickOnTarget != etherwarpSettings.clickOnTarget) {
               return false;
            } else if (!Objects.equals(this.callback, etherwarpSettings.callback)) {
               return false;
            } else if (!Objects.equals(this.failCallback, etherwarpSettings.failCallback)) {
               return false;
            } else if (!Objects.equals(this.landedElsewhere, etherwarpSettings.landedElsewhere)) {
               return false;
            } else if (!Objects.equals(this.lostSight, etherwarpSettings.lostSight)) {
               return false;
            } else if (!Objects.equals(this.refused, etherwarpSettings.refused)) {
               return false;
            } else if (!Objects.equals(this.noMana, etherwarpSettings.noMana)) {
               return false;
            } else {
               return (Objects.equals(this.next, etherwarpSettings.next)) && (Objects.equals(this.predictionFailed, etherwarpSettings.predictionFailed));
            }
         }
      }

      @Override
      public String toString() {
         Function1 predictionFailed2 = this.predictionFailed;
         EtherwarpExecutorTask.EtherwarpAttempt next2 = this.next;
         Runnable noMana2 = this.noMana;
         Runnable refused2 = this.refused;
         Runnable lostSight2 = this.lostSight;
         Function1 landedElsewhere2 = this.landedElsewhere;
         Runnable failCallback2 = this.failCallback;
         Runnable callback2 = this.callback;
         boolean clickOnTarget2 = this.clickOnTarget;
         Rotation hintRotation2 = this.hintRotation;
         boolean requireGrounded2 = this.requireGrounded;
         boolean waitForJump2 = this.waitForJump;
         boolean swapBack2 = this.swapBack;
         boolean alwaysHoldSneak2 = this.alwaysHoldSneak;
         RotationSettings rotationSettings2 = this.rotationSettings;
         return "EtherwarpSettings(rotationSettings="
            + rotationSettings2
            + ", alwaysHoldSneak="
            + alwaysHoldSneak2
            + ", swapBack="
            + swapBack2
            + ", waitForJump="
            + waitForJump2
            + ", requireGrounded="
            + requireGrounded2
            + ", hintRotation="
            + hintRotation2
            + ", clickOnTarget="
            + clickOnTarget2
            + ", callback="
            + callback2
            + ", failCallback="
            + failCallback2
            + ", landedElsewhere="
            + landedElsewhere2
            + ", lostSight="
            + lostSight2
            + ", refused="
            + refused2
            + ", noMana="
            + noMana2
            + ", next="
            + next2
            + ", predictionFailed="
            + predictionFailed2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.rotationSettings.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.alwaysHoldSneak);
         idx = idx * 31 + Boolean.hashCode(this.swapBack);
         idx = idx * 31 + Boolean.hashCode(this.waitForJump);
         idx = idx * 31 + Boolean.hashCode(this.requireGrounded);
         idx = idx * 31 + (this.hintRotation == null ? 0 : this.hintRotation.hashCode());
         idx = idx * 31 + Boolean.hashCode(this.clickOnTarget);
         idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
         idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
         idx = idx * 31 + (this.landedElsewhere == null ? 0 : this.landedElsewhere.hashCode());
         idx = idx * 31 + (this.lostSight == null ? 0 : this.lostSight.hashCode());
         idx = idx * 31 + (this.refused == null ? 0 : this.refused.hashCode());
         idx = idx * 31 + (this.noMana == null ? 0 : this.noMana.hashCode());
         idx = idx * 31 + (this.next == null ? 0 : this.next.hashCode());
         return idx * 31 + (this.predictionFailed == null ? 0 : this.predictionFailed.hashCode());
      }


      public final boolean isWaitForJump() {
         return this.waitForJump;
      }

      public final boolean isClickOnTarget() {
         return this.clickOnTarget;
      }

      public final Runnable getRefused() {
         return this.refused;
      }

      public final Function1 getLandedElsewhere() {
         return this.landedElsewhere;
      }

      public final Runnable getLostSight() {
         return this.lostSight;
      }
   
      public EtherwarpSettings(RotationSettings rotationSettings2, boolean flag) {
         this(rotationSettings2, false, flag, false, false, (Rotation) null, false, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function1) null, (Runnable) null, (Runnable) null, (Runnable) null, (EtherwarpExecutorTask.EtherwarpAttempt) null, (kotlin.jvm.functions.Function1) null, 32762, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public EtherwarpSettings(RotationSettings rotationSettings2) {
         this(rotationSettings2, false, false, false, false, (Rotation) null, false, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function1) null, (Runnable) null, (Runnable) null, (Runnable) null, (EtherwarpExecutorTask.EtherwarpAttempt) null, (kotlin.jvm.functions.Function1) null, 32766, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public EtherwarpSettings(RotationSettings rotationSettings2, boolean flag, boolean flag2) {
         this(rotationSettings2, flag, flag2, false, false, (Rotation) null, false, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function1) null, (Runnable) null, (Runnable) null, (Runnable) null, (EtherwarpExecutorTask.EtherwarpAttempt) null, (kotlin.jvm.functions.Function1) null, 32760, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public EtherwarpSettings(Runnable task, Runnable task2) {
         this((RotationSettings) null, false, false, false, false, (Rotation) null, false, task, task2, (kotlin.jvm.functions.Function1) null, (Runnable) null, (Runnable) null, (Runnable) null, (EtherwarpExecutorTask.EtherwarpAttempt) null, (kotlin.jvm.functions.Function1) null, 32383, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public EtherwarpSettings(Runnable task, Runnable task2, kotlin.jvm.functions.Function1 callback2, Runnable task3, Runnable task4, Runnable task5) {
         this((RotationSettings) null, false, false, false, false, (Rotation) null, false, task, task2, callback2, task3, task4, task5, (EtherwarpExecutorTask.EtherwarpAttempt) null, (kotlin.jvm.functions.Function1) null, 24703, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public EtherwarpSettings(RotationSettings rotationSettings2, boolean flag, Runnable task, Runnable task2) {
         this(rotationSettings2, false, flag, false, false, (Rotation) null, false, task, task2, (kotlin.jvm.functions.Function1) null, (Runnable) null, (Runnable) null, (Runnable) null, (EtherwarpExecutorTask.EtherwarpAttempt) null, (kotlin.jvm.functions.Function1) null, 32378, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public EtherwarpSettings(RotationSettings rotationSettings2, boolean flag, Rotation rotation2, Runnable task, Runnable task2) {
         this(rotationSettings2, false, flag, false, false, rotation2, false, task, task2, (kotlin.jvm.functions.Function1) null, (Runnable) null, (Runnable) null, (Runnable) null, (EtherwarpExecutorTask.EtherwarpAttempt) null, (kotlin.jvm.functions.Function1) null, 32346, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public EtherwarpSettings(RotationSettings rotationSettings2, boolean flag, boolean flag2, boolean flag3, Rotation rotation2, boolean flag4, Runnable task, Runnable task2, kotlin.jvm.functions.Function1 callback2, Runnable task3, Runnable task4, Runnable task5, EtherwarpExecutorTask.EtherwarpAttempt etherwarpAttempt2, kotlin.jvm.functions.Function1 callback3) {
         this(rotationSettings2, flag, flag2, false, flag3, rotation2, flag4, task, task2, callback2, task3, task4, task5, etherwarpAttempt2, callback3, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
