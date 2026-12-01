package zip.nebula.client.feature.qol.action;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundContainerSlotStateChangedPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.visuals.hud.LagDetectorFeature;
import zip.nebula.client.mixins.world.MixinLocalPlayer;
import zip.nebula.client.mixins.world.MixinMultiPlayerGameMode;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.ServerPositionTracker;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationTimingCalculator;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockPredictionHelper;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromBlockPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromEntityPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ZeroPingEtherwarpController {
   public static final ZeroPingEtherwarpController INSTANCE = new ZeroPingEtherwarpController();
   public static final ArrayDeque pendingQueue = new ArrayDeque();
   public static final ArrayDeque secondaryPendingQueue = new ArrayDeque();
   public static ZeroPingEtherwarpController.StateSnapshot entry;
   public static int count;
   public static Vec3 position;
   public static boolean active;
   public static ZeroPingEtherwarpController.PositionState secondaryEntry;
   public static boolean secondaryActive;
   public static ZeroPingEtherwarpController.PositionState altEntry;
   public static Packet packet;
   public static ZeroPingEtherwarpController.Entry fallbackEntry;
   public static int secondaryCount;
   public static long timestamp;
   public static List items;
   public static Vec3 secondaryPosition;

   public final void setPosition(LocalPlayer player) {
      if (position != null) {
         Vec3 vec = position;
         if (this.canHandleInput(player.input.keyPresses) && secondaryEntry == null) {
            position = null;
         } else {
            player.setPos(vec);
            player.setDeltaMovement(Vec3.ZERO);
            player.setOnGround(active);
            player.fallDistance = 0.0;
            MixinLocalPlayer mixinLocalPlayer = (MixinLocalPlayer)player;
            mixinLocalPlayer.setLastOnGround(active);
            mixinLocalPlayer.setPositionReminder(0);
         }
      }
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   public final void onStart(ClientTickEvent.Start start) {
      secondaryCount = 0;
      if (this.isPendingQueue()) {
         if (fallbackEntry != null) {
            this.updatePendingQueue(ZeroPingEtherwarpController.Outcome.CANCELLED);
         } else {
            if (secondaryEntry != null) {
               ZeroPingEtherwarpController.PositionState positionState = secondaryEntry;
               secondaryEntry = null;
               secondaryActive = false;
               INSTANCE.updateLocalPlayer(MinecraftAccessor.getPlayer(), positionState);
            }

            ZeroPingEtherwarpController.PositionState positionState2 = (ZeroPingEtherwarpController.PositionState)pendingQueue.firstOrNull();
            if (positionState2 != null && positionState2.isEnabled()) {
               long val = System.currentTimeMillis() - positionState2.getSecondaryTimestamp();
               if (val > positionState2.getTimestamp() + KotlinStdlib.durationInWholeMillis(LagDetectorFeature.INSTANCE.getTimestamp())) {
                  this.updatePendingQueue(ZeroPingEtherwarpController.Outcome.TIMEOUT);
                  return;
               }
            }

            this.updatePingEtherwarpSecondary();
         }
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (this.isPendingQueue()) {
         this.updateSecondaryPending(false);
      }

      timestamp = 0L;
      items = null;
      secondaryPosition = null;
   }

   private void updatePendingQueue() {
      if (this.shouldSecondaryPending()) {
         if (!pendingQueue.isEmpty()) {
            Iterable iterable = pendingQueue;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = true;
            } else {
               Iterator it = iterable.iterator();

               flag = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  ZeroPingEtherwarpController.PositionState positionState = (ZeroPingEtherwarpController.PositionState)obj;
                  if (!positionState.isEnabled()) {
                     flag = false;
                     break;
                  }
               }
            }

            if (flag) {
               this.updatePingEtherwarp();
               return;
            }
         }

         if (!pendingQueue.isEmpty()) {
            this.updatePendingQueue(ZeroPingEtherwarpController.Outcome.CHANGED);
         }
      }
   }

   public static void invokeWithDefaults(ZeroPingEtherwarpController zeroPingEtherwarpController, Vec3 vec, Rotation rotation, long longVal, Function1 callback, int idx, Object obj) {
      if ((idx & 8) != 0) {
         callback = null;
      }

      zeroPingEtherwarpController.updateEntry(vec, rotation, longVal, callback);
   }

   public final Vec3 getPendingQueue() {
      ZeroPingEtherwarpController.PositionState positionState = (ZeroPingEtherwarpController.PositionState)pendingQueue.lastOrNull();
      return positionState != null ? positionState.getPosition() : null;
   }

   private void updatePingEtherwarp() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         int count2 = secondaryPendingQueue.size();
         Iterable iterable = secondaryPendingQueue;
         Collection list = new ArrayList();

         for (Object item : iterable) {
            ZeroPingEtherwarpController.SecondaryStateSnapshot secondaryStateSnapshot = (ZeroPingEtherwarpController.SecondaryStateSnapshot)item;
            if (INSTANCE.canHandlePacket(secondaryStateSnapshot.getPacket())) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         secondaryPendingQueue.clear();
         secondaryPendingQueue.addAll(list2);
         if (entry != null) {
            entry.setMixinLocal(player2);
         }

         this.updateLocalPlayer(player2, (ZeroPingEtherwarpController.PositionState)pendingQueue.last());
         NebulaChatLogger.logText("Zero Ping Etherwarp", "The player's physics changed with " + count2 + " packets held: back on the landing");
         this.updatePingEtherwarpSecondary();
      }
   }

   private boolean canHandleInput(Input input) {
      return input.forward() || input.backward() || input.left() || input.right() || input.jump();
   }

   private void updateSecondaryPending(boolean flag) {
      Iterable iterable = secondaryPendingQueue;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         ZeroPingEtherwarpController.SecondaryStateSnapshot secondaryStateSnapshot = (ZeroPingEtherwarpController.SecondaryStateSnapshot)item;
         if (INSTANCE.canHandlePacket(secondaryStateSnapshot.getPacket())) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      ZeroPingEtherwarpController.StateSnapshot stateSnapshot = entry;
      secondaryPendingQueue.clear();
      pendingQueue.clear();
      entry = null;
      count = 0;
      position = null;
      secondaryEntry = null;
      secondaryActive = false;
      fallbackEntry = null;
      ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
      if (connection != null) {
         for (ZeroPingEtherwarpController.SecondaryStateSnapshot secondaryStateSnapshot2 : ((Iterable<ZeroPingEtherwarpController.SecondaryStateSnapshot>)(list2))) {
            connection.send(secondaryStateSnapshot2.getPacket());
         }
      }

      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (stateSnapshot != null) {
            stateSnapshot.setMixinLocal(player2);
         }

         if (flag) {
            Vec3 serverPosition = ServerPositionTracker.INSTANCE.getServerPosition(player2);
            player2.setPos(serverPosition);
            player2.setDeltaMovement(Vec3.ZERO);
            player2.setOldPosAndRot(serverPosition, player2.yRotO, player2.xRotO);
            player2.fallDistance = 0.0;
            MixinLocalPlayer mixinLocalPlayer = (MixinLocalPlayer)player2;
            mixinLocalPlayer.setXLast(serverPosition.x);
            mixinLocalPlayer.setYLast(serverPosition.y);
            mixinLocalPlayer.setZLast(serverPosition.z);
            mixinLocalPlayer.setPositionReminder(0);
         }
      }
   }

   private void updateSecondaryActive() {
      secondaryActive = false;
      if (secondaryEntry != null) {
         ZeroPingEtherwarpController.PositionState positionState = secondaryEntry;
         secondaryEntry = null;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            this.updateLocalPlayer(player2, positionState);
         }
      }
   }

   private List resolveItems(LocalPlayer player) {
      AttributeInstance attribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
      Holder[] holders = new Holder[]{
         Attributes.GRAVITY, Attributes.JUMP_STRENGTH, Attributes.SNEAKING_SPEED, Attributes.STEP_HEIGHT, Attributes.SCALE, Attributes.FLYING_SPEED
      };
      List list = CollectionsKt.listOf(holders);
      Holder[] holders2 = new Holder[]{MobEffects.LEVITATION, MobEffects.SLOW_FALLING, MobEffects.JUMP_BOOST};
      List list2 = CollectionsKt.listOf(holders2);
      Object[] objs = new Object[7];
      objs[0] = attribute != null ? attribute.getBaseValue() : 0.0;
      Set set = attribute != null ? attribute.getModifiers() : null;
      if (set == null) {
         set = SetsKt.emptySet();
      }

      Iterable iterable = set;
      byte sizeDp = 1;
      Collection list3 = new ArrayList();

      for (Object item : iterable) {
         AttributeModifier attributeModifier = (AttributeModifier)item;
         if (!Objects.equals(attributeModifier.id().getPath(), "sprinting")) {
            list3.add(item);
         }
      }

      List list4 = (List)list3;
      iterable = list4;
      list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         AttributeModifier attributeModifier2 = (AttributeModifier)item2;
         list3.add(attributeModifier2.id() + ":" + attributeModifier2.amount() + ":" + attributeModifier2.operation());
      }

      list4 = (List)list3;
      objs[sizeDp] = CollectionsKt.sorted(list4);
      iterable = list;
      sizeDp = 2;
      list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item3 : iterable) {
         Holder holder = (Holder)item3;
         AttributeInstance attribute2 = player.getAttribute(holder);
         list3.add(attribute2 != null ? attribute2.getValue() : 0.0);
      }

      list4 = (List)list3;
      objs[sizeDp] = list4;
      iterable = list2;
      sizeDp = 3;
      list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item4 : iterable) {
         Holder holder2 = (Holder)item4;
         MobEffectInstance effect = player.getEffect(holder2);
         list3.add(effect != null ? effect.getAmplifier() : -1);
      }

      list4 = (List)list3;
      objs[sizeDp] = list4;
      objs[4] = player.getAbilities().flying;
      objs[5] = player.getAbilities().mayfly;
      objs[6] = player.getAbilities().getFlyingSpeed();
      return CollectionsKt.listOf(objs);
   }

   public final boolean isSecondaryPending() {
      return !secondaryPendingQueue.isEmpty();
   }

   public final void updateEntry(Vec3 vec, Rotation rotation, long longVal, Function1 callback) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (!this.isPendingQueue()) {
         entry = new ZeroPingEtherwarpController.StateSnapshot(player);
      }

      ZeroPingEtherwarpController.PositionState positionState = null;
      Vec3 vec2 = position;
      if (position == null) {
         vec2 = player.position();
      }

      positionState = new ZeroPingEtherwarpController.PositionState(vec, vec2, longVal, callback);
      ZeroPingEtherwarpController.PositionState positionState2 = positionState;
      pendingQueue.addLast(positionState2);
      secondaryEntry = positionState2;
      secondaryActive = position == null;
      altEntry = positionState2;

      try {
         ((MixinMultiPlayerGameMode)MinecraftAccessor.getInstance().gameMode).invokeEnsureHasSentCarriedItem();
         BlockPredictionHelper.sendPredictedAction(MinecraftAccessor.getLevel(), ((PredictiveAction) arg -> ZeroPingEtherwarpController.resolvePacket(rotation, arg)));
      } finally {
         altEntry = null;
      }
   }

   private void updateFallbackEntry() {
      if (fallbackEntry != null) {
         ZeroPingEtherwarpController.Entry entry2 = fallbackEntry;
         fallbackEntry = null;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            float yRot = player2.getYRot();
            float xRot = player2.getXRot();
            entry2.getSecondaryEntry().setPosition(player2);
            pendingQueue.remove(entry2.getEntry());
            int idx = count;
            count = idx + -1;
            boolean flag = yRot != entry2.getSecondaryEntry().getFactor() || xRot != entry2.getSecondaryEntry().getSecondaryFactor();
            if (flag) {
               Iterable iterable = secondaryPendingQueue;
               boolean matched;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  matched = true;
               } else {
                  label103: {
                     for (Object item : iterable) {
                        ZeroPingEtherwarpController.SecondaryStateSnapshot secondaryStateSnapshot = (ZeroPingEtherwarpController.SecondaryStateSnapshot)item;
                        Packet packet2 = secondaryStateSnapshot.getPacket();
                        if ((packet2 instanceof ServerboundMovePlayerPacket) && ((packet2 instanceof ServerboundMovePlayerPacket ? (ServerboundMovePlayerPacket)packet2 : null).hasRotation())) {
                           matched = false;
                           break label103;
                        }
                     }

                     matched = true;
                  }
               }

               if (matched) {
                  MixinLocalPlayer mixinLocalPlayer = (MixinLocalPlayer)player2;
                  mixinLocalPlayer.setYRotLast(yRot);
                  mixinLocalPlayer.setXRotLast(xRot);
               }
            }

            if (pendingQueue.isEmpty()) {
               position = null;
               if (!this.shouldSecondaryPending()) {
                  ((MixinLocalPlayer)player2).setPositionReminder(20);
               }
            }

            this.updatePingEtherwarpSecondary();
         }
      }
   }

   public final int getPendingQueueSecondary() {
      return pendingQueue.size();
   }

   public static final Packet resolvePacket(Rotation rotation, int idx) {
      return new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, idx, rotation.getYaw(), rotation.getPitch());
   }

   public final boolean isPendingQueue() {
      return !pendingQueue.isEmpty() || !secondaryPendingQueue.isEmpty();
   }

   private void onClientboundPlayerPositionPacket(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket) {
      if (this.isPendingQueue()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            ZeroPingEtherwarpController.PositionState positionState = (ZeroPingEtherwarpController.PositionState)pendingQueue.firstOrNull();
            if (positionState != null && positionState.isEnabled()) {
               PositionMoveRotation positionMoveRotation = new PositionMoveRotation(positionState.getSecondaryPosition(), Vec3.ZERO, player2.getYRot(), player2.getXRot());
               Vec3 vec = PositionMoveRotation.calculateAbsolute(positionMoveRotation, clientboundPlayerPositionPacket.change(), clientboundPlayerPositionPacket.relatives()).position();
               if (vec.distanceTo(positionState.getPosition()) > 1.0E-4) {
                  NebulaChatLogger.logText("Zero Ping Etherwarp", "Predicted " + positionState.getPosition() + ", the server landed " + vec);
                  this.updatePendingQueue(ZeroPingEtherwarpController.Outcome.ELSEWHERE);
               } else {
                  long val = System.currentTimeMillis() - positionState.getSecondaryTimestamp();
                  int count2 = secondaryPendingQueue.size();
                  long val2 = val;
                  NebulaChatLogger.logText("Zero Ping Etherwarp", "Answered after " + val2 + " ms, " + count2 + " packets held");
                  fallbackEntry = new ZeroPingEtherwarpController.Entry(positionState, new ZeroPingEtherwarpController.SecondaryPositionState(player2));
                  ZeroPingEtherwarpController.StateSnapshot stateSnapshot = entry;
                  if (!secondaryPendingQueue.isEmpty() && stateSnapshot != null) {
                     player2.setYRot(stateSnapshot.getFactor());
                     player2.setXRot(stateSnapshot.getSecondaryFactor());
                  }
               }
            } else {
               this.updatePendingQueue(ZeroPingEtherwarpController.Outcome.MOVED);
            }
         }
      }
   }

   public final boolean isSecondaryEntry() {
      return !this.checkTimestamp() && secondaryEntry == null && pendingQueue.size() < 5;
   }

   private boolean canHandlePacket(Packet packet2) {
      return packet2 instanceof ServerboundSetCarriedItemPacket
         || packet2 instanceof ServerboundContainerClickPacket
         || packet2 instanceof ServerboundContainerButtonClickPacket
         || packet2 instanceof ServerboundContainerClosePacket
         || packet2 instanceof ServerboundContainerSlotStateChangedPacket;
   }

   public final boolean checkTimestamp() {
      return System.currentTimeMillis() < timestamp;
   }

   private Boolean resolveFlag(Packet packet2) {
      return switch ((Object) (packet2)) {
         case ServerboundClientTickEndPacket _ -> false;
         case ServerboundSetCarriedItemPacket _ -> false;
         case ServerboundSwingPacket _ -> false;
         case ServerboundPlayerInputPacket _ -> position == null || this.canHandleInput(((ServerboundPlayerInputPacket)packet2).input());
         case ServerboundMovePlayerPacket _ -> ((ServerboundMovePlayerPacket)packet2).hasPosition();
         case ServerboundUseItemPacket _ -> altEntry == null && !this.shouldEtherwarpReady();
         case ServerboundUseItemOnPacket _ -> true;
         case ServerboundAttackPacket _ -> true;
         case ServerboundInteractPacket _ -> true;
         case ServerboundPlayerActionPacket _ -> true;
         case ServerboundPlayerCommandPacket _ -> true;
         case ServerboundPlayerAbilitiesPacket _ -> true;
         case ServerboundMoveVehiclePacket _ -> true;
         case ServerboundPaddleBoatPacket _ -> true;
         case ServerboundContainerClickPacket _ -> true;
         case ServerboundContainerButtonClickPacket _ -> true;
         case ServerboundContainerClosePacket _ -> true;
         case ServerboundContainerSlotStateChangedPacket _ -> true;
         case ServerboundPickItemFromBlockPacket _ -> true;
         case ServerboundPickItemFromEntityPacket _ -> true;
         case ServerboundSelectBundleItemPacket _ -> true;
         case ServerboundSelectTradePacket _ -> true;
         case ServerboundRenameItemPacket _ -> true;
         case ServerboundSignUpdatePacket _ -> true;
         case ServerboundEditBookPacket _ -> true;
         case null, default -> null;
      };
   }

   private boolean shouldSecondaryPending() {
      Iterable iterable = secondaryPendingQueue;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         for (Object item : iterable) {
            ZeroPingEtherwarpController.SecondaryStateSnapshot secondaryStateSnapshot = (ZeroPingEtherwarpController.SecondaryStateSnapshot)item;
            Packet packet2 = secondaryStateSnapshot.getPacket();
            if ((packet2 instanceof ServerboundMovePlayerPacket) && ((packet2 instanceof ServerboundMovePlayerPacket ? (ServerboundMovePlayerPacket)packet2 : null).hasPosition())) {
               return true;
            }
         }

         flag = false;
      }

      return flag;
   }

   private void updateLocalPlayer(LocalPlayer player, ZeroPingEtherwarpController.PositionState positionState) {
      Vec3 position2 = positionState.getPosition();
      player.setPos(position2);
      player.setDeltaMovement(Vec3.ZERO);
      player.setOldPosAndRot(position2, player.yRotO, player.xRotO);
      player.fallDistance = 0.0;
      MixinLocalPlayer mixinLocalPlayer = (MixinLocalPlayer)player;
      mixinLocalPlayer.setXLast(position2.x);
      mixinLocalPlayer.setYLast(position2.y);
      mixinLocalPlayer.setZLast(position2.z);
      mixinLocalPlayer.setPositionReminder(0);
      position = position2;
      active = player.onGround();
   }

   private void updatePendingQueue(ZeroPingEtherwarpController.Outcome outcome) {
      if (this.isPendingQueue()) {
         String text = outcome.getText();
         int count2 = pendingQueue.size();
         int count3 = secondaryPendingQueue.size();
         int idx = count2;
         String str = text;
         NebulaChatLogger.logText("Zero Ping Etherwarp", "Failed: " + str + ", " + idx + " warps and " + count3 + " packets dropped");
         NebulaChatLogger.processTextSecondary("Zero Ping Etherwarp", outcome.getText());
         Iterable iterable = pendingQueue;
         Collection list = new ArrayList();

         for (Object item : iterable) {
            ZeroPingEtherwarpController.PositionState positionState = (ZeroPingEtherwarpController.PositionState)item;
            Function1 handler = positionState.getHandler();
            if (handler != null) {
               Function1 callback = handler;
               list.add(callback);
            }
         }

         List list2 = CollectionsKt.distinct((List)list);
         this.updateSecondaryPending(true);
         timestamp = System.currentTimeMillis() + Math.max(500L, (long)(RotationTimingCalculator.INSTANCE.getDistance() * (double)2));
         iterable = list2;

         for (Object item2 : iterable) {
            Function1 callback2 = (Function1)item2;
            callback2.invoke(outcome);
         }
      }
   }

   private void updateCount(ZeroPingEtherwarpController.PositionState positionState) {
      positionState.setEnabled(true);
      positionState.setSecondaryTimestamp(System.currentTimeMillis());
      int idx = count++;
   }

   public final boolean isSecondaryEntrySecondary() {
      return secondaryEntry != null;
   }

   private void updatePingEtherwarpSecondary() {
      ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
      if (connection != null) {
         ClientPacketListener clientPacketListener = connection;

         try {
            while (!secondaryPendingQueue.isEmpty() && secondaryCount < 10) {
               ZeroPingEtherwarpController.SecondaryStateSnapshot secondaryStateSnapshot = (ZeroPingEtherwarpController.SecondaryStateSnapshot)secondaryPendingQueue.first();
               if (secondaryStateSnapshot.isEnabled() && count > 0) {
                  break;
               }

               secondaryPendingQueue.removeFirst();
               packet = secondaryStateSnapshot.getPacket();
               clientPacketListener.send(secondaryStateSnapshot.getPacket());
               if (entry != null) {
                  entry.onPacketSecondary(secondaryStateSnapshot.getPacket());
               }

               ZeroPingEtherwarpController.PositionState entry2 = secondaryStateSnapshot.getEntry();
               if (entry2 != null) {
                  ZeroPingEtherwarpController.PositionState positionState = entry2;
                  this.updateCount(positionState);
               }

               if (secondaryStateSnapshot.getPacket() instanceof ServerboundClientTickEndPacket) {
                  int idx = secondaryCount++;
               }
            }
         } finally {
            packet = null;
         }
      }
   }

   public final Vec3 resolvePosition(BlockPos pos) {
      return new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + 1.05, (double)pos.getZ() + 0.5);
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      {
         Object _swTarget = post.getPacket();
         if (_swTarget instanceof ClientboundPlayerPositionPacket) {
      this.updateFallbackEntry();
      } else if (_swTarget instanceof ClientboundExplodePacket) {
      if (secondaryPosition == null) {
               return;
            }
      Vec3 vec = secondaryPosition;
      secondaryPosition = null;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
               player.setDeltaMovement(vec);
            }
      } else if (_swTarget instanceof ClientboundUpdateAttributesPacket || _swTarget instanceof ClientboundUpdateMobEffectPacket || _swTarget instanceof ClientboundRemoveMobEffectPacket || _swTarget instanceof ClientboundPlayerAbilitiesPacket) {
      LocalPlayer player2 = MinecraftAccessor.getPlayer();
      if (player2 == null) {
               return;
            }
      LocalPlayer player3 = player2;
      if (this.isPendingQueue() && post.getPacket() instanceof ClientboundUpdateAttributesPacket) {
               boolean isSprinting = player3.isSprinting();
               player3.setSprinting(isSprinting);
            }
      if (items == null) {
               return;
            }
      List list = items;
      items = null;
      if (!Objects.equals(list, this.resolveItems(player3))) {
               this.updatePendingQueue();
            }
      }
      }
   }

   private boolean shouldEtherwarpReady() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Inventory inventory = player.getInventory();
         if (inventory != null) {
            ItemStack selectedItem = inventory.getSelectedItem();
            if (selectedItem != null) {
               ItemStack stack = selectedItem;
               if (!stack.isEmpty()) {
                  String str = SkyBlockItemUtils.resolveText(stack);
                  String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
                  if (NebulaRuntime.isPayloadAlt(str, strs)) {
                     return true;
                  }
               }

               return false;
            }
         }
      }

      return false;
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      if (!pre.isCancelled()) {
         Packet packet2 = pre.getPacket();
         if (packet2 instanceof ClientboundPlayerPositionPacket) {
      this.onClientboundPlayerPositionPacket((ClientboundPlayerPositionPacket)packet2);
         } else if (packet2 instanceof ClientboundSetEntityMotionPacket) {
      if (count > 0) {
                  LocalPlayer player = MinecraftAccessor.getPlayer();
                  if ((player != null) && (((ClientboundSetEntityMotionPacket)packet2).id() == player.getId())) {
                     pre.cancel();
                  }
               }
         } else if (packet2 instanceof ClientboundExplodePacket) {
      if (count > 0 && ((ClientboundExplodePacket)packet2).playerKnockback().isPresent()) {
                  LocalPlayer player2 = MinecraftAccessor.getPlayer();
                  secondaryPosition = player2 != null ? player2.getDeltaMovement() : null;
               }
         } else if (packet2 instanceof ClientboundSystemChatPacket) {
      if (count > 0) {
                  String text = ((ClientboundSystemChatPacket)packet2).content().getString();
                  if (text.contains("NOT ENOUGH MANA")) {
                     this.updatePendingQueue(ZeroPingEtherwarpController.Outcome.NO_MANA);
                  } else if (text.contains("There are blocks in the way!")) {
                     this.updatePendingQueue(ZeroPingEtherwarpController.Outcome.REFUSED);
                  }
               }
         } else if (packet2 instanceof ClientboundUpdateAttributesPacket || packet2 instanceof ClientboundUpdateMobEffectPacket || packet2 instanceof ClientboundRemoveMobEffectPacket || packet2 instanceof ClientboundPlayerAbilitiesPacket) {
      if (this.shouldSecondaryPending()) {
                  LocalPlayer player3 = MinecraftAccessor.getPlayer();
                  List list;
                  if (player3 != null) {
                     LocalPlayer player4 = player3;
                     list = this.resolveItems(player4);
                  } else {
                     list = null;
                  }

                  items = list;
               }
         }
      }
   }

   public final boolean shouldPacket(Connection connection, Packet packet2) {
      if (MinecraftAccessor.getInstance().isSameThread() && this.isPendingQueue() && packet2 != packet) {
         ClientPacketListener connection2 = MinecraftAccessor.getInstance().getConnection();
         if (connection != (connection2 != null ? connection2.getConnection() : null)) {
            return false;
         } else if (fallbackEntry == null || !(packet2 instanceof ServerboundAcceptTeleportationPacket) && !(packet2 instanceof PosRot)) {
            Boolean boolVal = this.resolveFlag(packet2);
            if (boolVal != null) {
               boolean flag = boolVal;
               ZeroPingEtherwarpController.PositionState positionState = altEntry;
               ZeroPingEtherwarpController.PositionState positionState2 = packet2 instanceof ServerboundUseItemPacket ? positionState : null;
               boolean matched = !secondaryPendingQueue.isEmpty() || flag && !secondaryActive && count > 0;
               if (matched) {
                  secondaryPendingQueue.addLast(new ZeroPingEtherwarpController.SecondaryStateSnapshot(packet2, flag && !secondaryActive, positionState2));
               } else {
                  if (entry != null) {
                     entry.onPacketSecondary(packet2);
                  }

                  if (positionState2 != null) {
                     this.updateCount(positionState2);
                  }
               }

               if (packet2 instanceof ServerboundClientTickEndPacket) {
                  this.updateSecondaryActive();
               }

               if (matched) {
                  this.updatePingEtherwarpSecondary();
               }

               return matched;
            } else {
               return false;
            }
         } else {
            if (entry != null) {
               entry.onPacket(packet2);
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public static final class PositionState {
      public final Vec3 position;
      public final Vec3 secondaryPosition;
      public final long timestamp;
      public final Function1 handler;
      public boolean enabled;
      public long secondaryTimestamp;

      public final Vec3 getPosition() {
         return this.position;
      }

      public final Vec3 getSecondaryPosition() {
         return this.secondaryPosition;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public PositionState(Vec3 position2, Vec3 secondaryPosition2, long timestamp2, Function1 handler2) {
         this.position = position2;
         this.secondaryPosition = secondaryPosition2;
         this.timestamp = timestamp2;
         this.handler = handler2;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final void setSecondaryTimestamp(long secondaryTimestamp2) {
         this.secondaryTimestamp = secondaryTimestamp2;
      }

      public final long getSecondaryTimestamp() {
         return this.secondaryTimestamp;
      }

      public final Function1 getHandler() {
         return this.handler;
      }
   }

   public static final class StateSnapshot {
      public final MixinLocalPlayer mixinLocalPlayer;
      public Input input;
      public boolean enabled;
      public float factor;
      public float secondaryFactor;
      public boolean secondaryEnabled;
      public boolean altEnabled;

      public StateSnapshot(LocalPlayer player) {
         this.mixinLocalPlayer = (MixinLocalPlayer)player;
         this.input = this.mixinLocalPlayer.getLastSentInput();
         this.enabled = this.mixinLocalPlayer.getWasSprinting();
         this.factor = this.mixinLocalPlayer.getYRotLast();
         this.secondaryFactor = this.mixinLocalPlayer.getXRotLast();
         this.secondaryEnabled = this.mixinLocalPlayer.getLastOnGround();
         this.altEnabled = this.mixinLocalPlayer.getLastHorizontalCollision();
      }

      public final float getFactor() {
         return this.factor;
      }

      public final float getSecondaryFactor() {
         return this.secondaryFactor;
      }

      public final void onPacket(Packet packet2) {
         if (packet2 instanceof ServerboundMovePlayerPacket && ((ServerboundMovePlayerPacket)packet2).hasRotation()) {
            this.factor = ((ServerboundMovePlayerPacket)packet2).getYRot(this.factor);
            this.secondaryFactor = ((ServerboundMovePlayerPacket)packet2).getXRot(this.secondaryFactor);
         }
      }

      public final void onPacketSecondary(Packet packet2) {
         switch ((Object) (packet2)) {
            case ServerboundPlayerInputPacket _ -> {
      this.input = ((ServerboundPlayerInputPacket)packet2).input();
            }
            case ServerboundPlayerCommandPacket _ -> {
      switch (((ServerboundPlayerCommandPacket)packet2).getAction()) {
                  case START_SPRINTING:
                     this.enabled = true;
                     return;
                  case STOP_SPRINTING:
                     this.enabled = false;
                     return;
                  default:
                     return;
               }
            }
            case ServerboundMovePlayerPacket _ -> {
      this.secondaryEnabled = ((ServerboundMovePlayerPacket)packet2).isOnGround();
      this.altEnabled = ((ServerboundMovePlayerPacket)packet2).horizontalCollision();
      if (((ServerboundMovePlayerPacket)packet2).hasRotation()) {
                  this.factor = ((ServerboundMovePlayerPacket)packet2).getYRot(this.factor);
                  this.secondaryFactor = ((ServerboundMovePlayerPacket)packet2).getXRot(this.secondaryFactor);
               }
            }
            case null, default -> {}
         }
      }

      public final void setMixinLocal(LocalPlayer player) {
         this.mixinLocalPlayer.setLastSentInput(this.input);
         this.mixinLocalPlayer.setWasSprinting(this.enabled);
         this.mixinLocalPlayer.setYRotLast(this.factor);
         this.mixinLocalPlayer.setXRotLast(this.secondaryFactor);
         this.mixinLocalPlayer.setLastOnGround(this.secondaryEnabled);
         this.mixinLocalPlayer.setLastHorizontalCollision(this.altEnabled);
         MovementController.INSTANCE.setMovementLocked(this.input.shift());
         player.setOnGround(this.secondaryEnabled);
      }

      
   }

   public static enum Outcome {
      TIMEOUT("The server didn't answer in time"),
      ELSEWHERE("Landed somewhere else"),
      REFUSED("The server refused the warp"),
      NO_MANA("Not enough mana for the warp"),
      MOVED("The server moved you"),
      CANCELLED("The teleport was cancelled"),
      CHANGED("Your speed changed while ahead of the server");

      public final String text;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public final String getText() {
         return this.text;
      }


      private Outcome(String text2) {
         this.text = text2;
      }
   }

   public static final class SecondaryStateSnapshot {
      public final Packet packet;
      public final boolean enabled;
      public final ZeroPingEtherwarpController.PositionState entry;

      public SecondaryStateSnapshot(Packet packet2, boolean enabled2, ZeroPingEtherwarpController.PositionState entry2) {
         this.packet = packet2;
         this.enabled = enabled2;
         this.entry = entry2;
      }

      public final Packet getPacket() {
         return this.packet;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final ZeroPingEtherwarpController.PositionState getEntry() {
         return this.entry;
      }
   }

   public static final class SecondaryPositionState {
      public final Vec3 position;
      public final Vec3 secondaryPosition;
      public final Vec3 altPosition;
      public final float factor;
      public final float secondaryFactor;
      public final float altFactor;
      public final float fallbackFactor;
      public final boolean enabled;
      public final boolean secondaryEnabled;
      public final boolean altEnabled;
      public final boolean fallbackEnabled;
      public final double amount;

      public SecondaryPositionState(LocalPlayer player) {
         this.position = player.position();
         this.secondaryPosition = player.oldPosition();
         this.altPosition = player.getDeltaMovement();
         this.factor = player.getYRot();
         this.secondaryFactor = player.getXRot();
         this.altFactor = player.yRotO;
         this.fallbackFactor = player.xRotO;
         this.enabled = player.onGround();
         this.secondaryEnabled = player.horizontalCollision;
         this.altEnabled = player.verticalCollision;
         this.fallbackEnabled = player.verticalCollisionBelow;
         this.amount = player.fallDistance;
      }

      public final float getFactor() {
         return this.factor;
      }

      public final float getSecondaryFactor() {
         return this.secondaryFactor;
      }

      public final void setPosition(LocalPlayer player) {
         player.setPos(this.position);
         player.setDeltaMovement(this.altPosition);
         player.setYRot(this.factor);
         player.setXRot(this.secondaryFactor);
         player.setOldPosAndRot(this.secondaryPosition, this.altFactor, this.fallbackFactor);
         player.setOnGround(this.enabled);
         player.horizontalCollision = this.secondaryEnabled;
         player.verticalCollision = this.altEnabled;
         player.verticalCollisionBelow = this.fallbackEnabled;
         player.fallDistance = this.amount;
      }
   }

   public static final class Entry {
      public final ZeroPingEtherwarpController.PositionState entry;
      public final ZeroPingEtherwarpController.SecondaryPositionState secondaryEntry;

      public Entry(ZeroPingEtherwarpController.PositionState entry2, ZeroPingEtherwarpController.SecondaryPositionState secondaryEntry2) {
         this.entry = entry2;
         this.secondaryEntry = secondaryEntry2;
      }

      public final ZeroPingEtherwarpController.PositionState getEntry() {
         return this.entry;
      }

      public final ZeroPingEtherwarpController.SecondaryPositionState getSecondaryEntry() {
         return this.secondaryEntry;
      }
   }
}
