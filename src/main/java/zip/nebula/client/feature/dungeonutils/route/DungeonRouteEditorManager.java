package zip.nebula.client.feature.dungeonutils.route;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import zip.nebula.client.feature.dungeonutils.qol.DungeonTunnelValidator;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerDungeonNode;
import zip.nebula.client.feature.dungeonutils.secret.EtherwarpDungeonNode;
public final class DungeonRouteEditorManager {
   public static final DungeonRouteEditorManager INSTANCE = new DungeonRouteEditorManager();
   public static boolean active;
   public static boolean secondaryActive;
   public static boolean altActive;
   public static final LinkedList pendingQueue = new LinkedList();
   public static boolean fallbackActive;
   public static boolean extraActive;
   public static int count;
   public static boolean auxActive;
   public static int secondaryCount;
   public static boolean extendedActive;
   public static boolean deferredActive;
   public static final Map entriesMap = new LinkedHashMap();
   public static DungeonNodeValidator dungeonNodeValidator;

   private void updateSecondaryActive(int idx, BlockPos pos) {
      if (!secondaryActive && !altActive && !DungeonRouteRecorder.INSTANCE.isEntry() && MinecraftAccessor.getInstance().gui.screen() == null) {
         RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
         if (routesContext != null) {
            RoutesFeature.RoutesContext routesContext2 = routesContext;
            NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, new DungeonRouteEditorScreen(new DungeonNodeValidator(routesContext2, pos, idx == 2)));
         }
      }
   }

   public final void setExtendedActive(boolean flag) {
      extendedActive = flag;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      Iterable values = entriesMap.values();

      for (Object item : values) {
         DungeonNodeValidator dungeonNodeValidator2 = (DungeonNodeValidator)item;
         dungeonNodeValidator2.updateSecondaryEnabled();
      }

      entriesMap.clear();
      if (dungeonNodeValidator != null) {
         dungeonNodeValidator.updateSecondaryEnabled();
      }

      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      if (screen instanceof DungeonRouteEditorScreen) {
         DungeonNodeValidator dungeonNodeValidator3 = (screen instanceof DungeonRouteEditorScreen ? (DungeonRouteEditorScreen)screen : null).getDungeonNodeValidator();
         if (dungeonNodeValidator3 != null) {
            dungeonNodeValidator3.updateSecondaryEnabled();
         }
      }

      this.updateSecondaryActiveSecondary();
   }

   public final void setActive(boolean flag) {
      active = flag;
   }

   public final void setSecondaryActive(boolean flag) {
      secondaryActive = flag;
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   public final void onContinueAttack(ClickInteractionEvent.ContinueAttack continueAttack) {
      this.updateEntry(continueAttack);
   }

   public final boolean isAltActive() {
      return altActive;
   }

   public final boolean isSecondaryActive() {
      return secondaryActive && count == 0 && !auxActive && !fallbackActive && !extendedActive;
   }

   private boolean shouldAltActive(ClickInteractionEvent clickInteractionEvent) {
      if (DungeonRouteRecorder.INSTANCE.isEntry()) {
         return false;
      } else {
         return !(altActive
               && !(MinecraftAccessor.getInstance().gui.screen() instanceof DungeonRouteEditorScreen)
               && clickInteractionEvent instanceof ClickInteractionEvent.StartAttack
               && clickInteractionEvent.getHitResult().getType() == HitResult.Type.BLOCK) && (active || secondaryActive || altActive || MinecraftAccessor.getInstance().gui.screen() instanceof DungeonRouteEditorScreen);
      }
   }

   public final void setCount(int idx) {
      count = idx;
   }

   private void updateAltActive(ClickInteractionEvent.StartUseItem startUseItem) {
      if (altActive
         && startUseItem.getHitResult() instanceof BlockHitResult
         && ((BlockHitResult)startUseItem.getHitResult()).getType() == HitResult.Type.BLOCK) {
         pendingQueue.remove(((BlockHitResult)startUseItem.getHitResult()).getBlockPos());
      }
   }

   private void updateEntry(ClickInteractionEvent clickInteractionEvent) {
      if (this.shouldAltActive(clickInteractionEvent)) {
         clickInteractionEvent.cancel();
      }
   }

   public final void setDeferredActive(boolean flag) {
      deferredActive = flag;
   }

   public final boolean isSecondaryActiveAlt() {
      return secondaryActive;
   }

   public final boolean isExtendedActive() {
      return extendedActive;
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
      this.updateEntry(startAttack);
      if (altActive) {
         this.updateAltActiveAlt(startAttack);
      } else {
         if (active && startAttack.getHitResult().getType() == HitResult.Type.BLOCK) {
            HitResult hitResult = startAttack.getHitResult();
            if (hitResult instanceof BlockHitResult) {
               BlockHitResult blockHitResult = (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null);
               BlockPos blockPos = blockHitResult.getBlockPos();
               Vec3i unitVec3i = blockHitResult.getDirection().getUnitVec3i();
               INSTANCE.updateSecondaryActive(0, blockPos.offset(unitVec3i));
            }
         }
      }
   }

   public final boolean isAuxActive() {
      return auxActive;
   }

   public final void setSecondaryCount(int idx) {
      secondaryCount = idx;
   }

   public final int getCount() {
      return count;
   }

   private void updateAltActiveAlt(ClickInteractionEvent.StartAttack startAttack) {
      if (altActive
         && startAttack.getHitResult() instanceof BlockHitResult
         && ((BlockHitResult)startAttack.getHitResult()).getType() == HitResult.Type.BLOCK) {
         if (!pendingQueue.contains(((BlockHitResult)startAttack.getHitResult()).getBlockPos())) {
            pendingQueue.add(((BlockHitResult)startAttack.getHitResult()).getBlockPos());
         }
      }
   }

   public final int getSecondaryCount() {
      return secondaryCount;
   }

   public final void setSecondaryActiveAlt(String str) {
      if (!secondaryActive && !altActive && !DungeonRouteRecorder.INSTANCE.isEntry()) {
         DungeonNodeValidator dungeonNodeValidator2 = (DungeonNodeValidator)entriesMap.remove(str);
         if (dungeonNodeValidator2 != null && dungeonNodeValidator2.isSecondaryEnabled()) {
            NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, new DungeonRouteEditorScreen(dungeonNodeValidator2));
         } else {
            NebulaChatLogger.processTextSecondary("Dungeon Routes", "This hidden editor has expired.");
         }
      } else {
         NebulaChatLogger.processTextSecondary("Dungeon Routes", "Finish recording or run /ndr cancel before opening a hidden editor.");
      }
   }

   private void updateSecondaryActive() {
      if (secondaryActive && MovementController.INSTANCE.isMovementLocked()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            ItemStack selectedItem = player2.getInventory().getSelectedItem();
            if (!selectedItem.isEmpty()) {
               String str = SkyBlockItemUtils.resolveText(selectedItem);
               String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
               if (NebulaRuntime.isPayloadAlt(str, strs)) {
                  BlockPos pos = player2.blockPosition();
                  Double etherwarpRange = RaycastUtil.INSTANCE.getEtherwarpRange();
                  if (etherwarpRange != null) {
                     double value = etherwarpRange;
                     Vec3 vec = RoutesFeature.INSTANCE.getZpew()
                        ? MobHeadTextureUtil.resolveVecForPlayerAlt(player2).add(0.0, 0.05, 0.0)
                        : MobHeadTextureUtil.resolveVecForPlayerAlt(player2);
                     BlockPos etherwarpTargetDefault = RaycastUtil.getEtherwarpTargetDefault(RaycastUtil.INSTANCE, null, value, vec, 0.0F, 9, null);
                     if (etherwarpTargetDefault == null) {
                        return;
                     }

                     BlockPos pos2 = etherwarpTargetDefault;
                     DungeonNodeValidator dungeonNodeValidator2 = dungeonNodeValidator;
                     if (dungeonNodeValidator2 != null) {
                        if (!dungeonNodeValidator2.isSecondaryEnabled()) {
                           INSTANCE.updateSecondaryActiveSecondary();
                           return;
                        }

                        DungeonNodeDraft enabledSecondary = dungeonNodeValidator2.getEnabledSecondary();
                        if (enabledSecondary == null) {
                           return;
                        }

                        DungeonNodeDraft dungeonNodeDraft = enabledSecondary;
                        dungeonNodeDraft.getSecondaryText().setValue(DungeonNodeDraft.COMPANION.resolveVarGet(pos2));
                        dungeonNodeDraft.getExtendedToggle().setValue(Boolean.valueOf(true));
                        dungeonNodeDraft.getAltNumber()
                           .setValue(Float.valueOf(Rotation.COMPANION.resolveFactorAlt(Rotation.COMPANION.getRotationSecondary().getYaw())));
                        dungeonNodeDraft.getFallbackNumber().setValue(Float.valueOf(Rotation.COMPANION.getRotationSecondary().getPitch()));
                        INSTANCE.updateSecondaryActiveSecondary();
                        NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, new DungeonRouteEditorScreen(dungeonNodeValidator2));
                        return;
                     }

                     RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
                     if (routesContext == null) {
                        return;
                     }

                     RoutesFeature.RoutesContext routesContext2 = routesContext;
                     if (Objects.equals(pos, pos2)) {
                        NebulaChatLogger.processTextPrimary("The etherwarp target can't be your current position, the node would keep triggering itself");
                        secondaryActive = false;
                        return;
                     }

                     EtherwarpDungeonNode etherwarpDungeonNode = new EtherwarpDungeonNode(routesContext2.resolveTransform(pos2), routesContext2.resolveTransformAlt(Rotation.COMPANION.getRotationSecondary()), fallbackActive, routesContext2.resolveTransform(pos), count, auxActive, secondaryCount, extendedActive, deferredActive);
                     routesContext2.getNodesList().add(etherwarpDungeonNode);
                     if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                        RoutesFeature.INSTANCE.clearState();
                     }

                     secondaryActive = false;
                     NebulaChatLogger.processTextAlternate("Dungeon Routes", "Recorded new Etherwarp node");
                     return;
                  }

                  return;
               }
            }
         }
      }
   }

   public final void setExtraActive(boolean flag) {
      extraActive = flag;
   }

   public final boolean isDeferredActive() {
      return deferredActive;
   }

   public final void updateDungeonNode() {
      DungeonNodeValidator dungeonNodeValidator2 = dungeonNodeValidator;
      if (dungeonNodeValidator2 != null) {
         if (dungeonNodeValidator2.isSecondaryEnabled()) {
            DungeonNodeDraft enabledSecondary = dungeonNodeValidator2.getEnabledSecondary();
            if (enabledSecondary != null) {
               StringListSetting entry = enabledSecondary.getEntry();
               if (entry != null) {
                  Iterable iterable = pendingQueue;
                  DungeonNodeDraft.Companion COMPANION = DungeonNodeDraft.COMPANION;
                  StringListSetting stringListSetting = entry;
                  Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

                  for (Object item : iterable) {
                     BlockPos pos = (BlockPos)item;
                     list.add(COMPANION.resolveVarGet(pos));
                  }

                  stringListSetting.setValue((List)list);
               }
            }

            NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, new DungeonRouteEditorScreen(dungeonNodeValidator2));
         }

         INSTANCE.updateSecondaryActiveSecondary();
      } else if (altActive && MinecraftAccessor.getPlayer() != null) {
         BlockPos pos2 = MinecraftAccessor.getPlayer().blockPosition();
         RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos2);
         if (routesContext != null) {
            RoutesFeature.RoutesContext routesContext2 = routesContext;
            Iterable iterable2 = pendingQueue;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

            for (Object item2 : iterable2) {
               BlockPos pos3 = (BlockPos)item2;
               list2.add(routesContext2.resolveTransform(pos3));
            }

            List list3 = (List)list2;
            boolean flag = extraActive;
            BlockPos pos4 = routesContext2.resolveTransform(pos2);
            Object obj = null;
            short mask = 768;
            boolean matched = false;
            boolean matched2 = false;
            boolean matched3 = deferredActive;
            boolean matched4 = extendedActive;
            int idx = secondaryCount;
            boolean matched5 = auxActive;
            int index = count;
            BlockPos pos5 = pos4;
            boolean matched6 = flag;
            List list4 = list3;
            DungeonBreakerDungeonNode dungeonBreakerDungeonNode = new DungeonBreakerDungeonNode(
               list4, matched6, pos5, index, matched5, idx, matched4, matched3, matched2, matched, mask, (DefaultConstructorMarker)obj
            );
            if (dungeonBreakerDungeonNode.getBlocks().isEmpty()) {
               NebulaChatLogger.processTextSecondary("Dungeon Routes", "Select at least one block, or run /ndr cancel");
            } else {
               if (extraActive) {
                  try {
                     new DungeonTunnelValidator(dungeonBreakerDungeonNode);
                  } catch (IllegalArgumentException ex) {
                     NebulaChatLogger.processTextSecondary("Dungeon Routes", ex.getMessage() + " Adjust the selection or where you stand, then run /ndr db again.");
                     return;
                  }
               }

               routesContext2.getNodesList().add(dungeonBreakerDungeonNode);
               if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                  RoutesFeature.INSTANCE.clearState();
               }

               altActive = false;
               pendingQueue.clear();
               NebulaChatLogger.processTextAlternate("Dungeon Routes", "Recorded new Dungeon Breaker node");
            }
         }
      }
   }

   public final void setAltActive(boolean flag) {
      altActive = flag;
   }

   public final boolean isActive() {
      return active;
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      this.updateEntry(startUseItem);
      if (secondaryActive) {
         this.updateSecondaryActive();
      } else if (altActive) {
         this.updateAltActive(startUseItem);
      } else {
         if (active && startUseItem.getHitResult().getType() == HitResult.Type.BLOCK) {
            HitResult hitResult = startUseItem.getHitResult();
            if (hitResult instanceof BlockHitResult) {
               BlockHitResult blockHitResult = (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null);
               BlockPos blockPos = blockHitResult.getBlockPos();
               Vec3i unitVec3i = blockHitResult.getDirection().getUnitVec3i();
               INSTANCE.updateSecondaryActive(2, blockPos.offset(unitVec3i));
            }
         }
      }
   }

   public final void setFallbackActive(boolean flag) {
      fallbackActive = flag;
   }

   public final void setAuxActive(boolean flag) {
      auxActive = flag;
   }

   public final void updateDungeonNodeSecondary() {
      DungeonNodeValidator dungeonNodeValidator2 = dungeonNodeValidator;
      this.updateSecondaryActiveSecondary();
      if ((dungeonNodeValidator2 != null) && (dungeonNodeValidator2.isSecondaryEnabled())) {
         NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, new DungeonRouteEditorScreen(dungeonNodeValidator2));
      }
   }

   public final void setDungeonNode(DungeonNodeValidator dungeonNodeValidator2) {
      if (dungeonNodeValidator2.isEnabled() && dungeonNodeValidator2.isSecondaryEnabled()) {
         String str = java.util.UUID.randomUUID().toString();
         entriesMap.put(str, dungeonNodeValidator2);
         ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
         chatComponentBuilder.setText("Click here to open the hidden route editor (" + dungeonNodeValidator2.getEntry().getName() + ").");
         chatComponentBuilder.setColor(Color.CYAN);
         chatComponentBuilder.setClickEvent(new RunCommand("/ndr editor " + str));
         NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
      }
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (altActive) {
         Iterable iterable = pendingQueue;

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), ColorUtil.withAlpha(Color.YELLOW, 85), Color.YELLOW, 0.0, false, false, 24, null
            );
         }
      }
   }

   public final boolean canHandleDungeonNode(DungeonNodeValidator dungeonNodeValidator2) {
      if (!dungeonNodeValidator2.isSecondaryEnabled()) {
         dungeonNodeValidator2.setFallbackUi("This editor has expired. Open a new editor.");
         return false;
      } else {
         DungeonNodeDraft enabledSecondary = dungeonNodeValidator2.getEnabledSecondary();
         if (enabledSecondary == null) {
            return false;
         } else {
            DungeonNodeDraft dungeonNodeDraft = enabledSecondary;
            DungeonNodeType enabled = dungeonNodeValidator2.getEnabled();
            if (enabled == null) {
               return false;
            } else {
               DungeonNodeType dungeonNodeType = enabled;
               if (dungeonNodeType != DungeonNodeType.ETHERWARP && dungeonNodeType != DungeonNodeType.DUNGEON_BREAKER && dungeonNodeType != DungeonNodeType.MOVEMENT_RECORDER) {
                  return false;
               } else {
                  List list;
                  try {
                     List list2;
                     if (dungeonNodeType != DungeonNodeType.DUNGEON_BREAKER) {
                        list2 = CollectionsKt.emptyList();
                     } else {
                        Iterable value = (Iterable)dungeonNodeDraft.getEntry().getValue();
                        Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(value, 10));

                        for (Object item : value) {
                           String str = (String)item;
                           list3.add(DungeonNodeDraft.Companion.invokeWithDefaults(DungeonNodeDraft.COMPANION, str, null, 2, null));
                        }

                        list2 = (List)list3;
                     }

                     list = list2;
                  } catch (IllegalArgumentException ex) {
                     dungeonNodeValidator2.setFallbackUi(ex.getMessage());
                     return false;
                  }

                  this.updateSecondaryActiveSecondary();
                  dungeonNodeValidator = dungeonNodeValidator2;
                  if (dungeonNodeType == DungeonNodeType.MOVEMENT_RECORDER) {
                     DungeonRouteRecorder.INSTANCE.setDungeonNode(dungeonNodeValidator2);
                     return true;
                  } else {
                     fallbackActive = (Boolean)dungeonNodeDraft.getAuxToggle().getValue();
                     count = ((Number)dungeonNodeDraft.getNumber().getValue()).intValue();
                     auxActive = (Boolean)dungeonNodeDraft.getToggle().getValue();
                     secondaryCount = ((Number)dungeonNodeDraft.getSecondaryNumber().getValue()).intValue();
                     extendedActive = (Boolean)dungeonNodeDraft.getSecondaryToggle().getValue();
                     deferredActive = (Boolean)dungeonNodeDraft.getAltToggle().getValue();
                     secondaryActive = dungeonNodeType == DungeonNodeType.ETHERWARP;
                     altActive = dungeonNodeType == DungeonNodeType.DUNGEON_BREAKER;
                     pendingQueue.addAll(CollectionsKt.distinct(list));
                     NebulaChatLogger.processText(
                        "Dungeon Routes",
                        secondaryActive
                           ? "Sneak and etherwarp to a target to return to the editor. Run /ndr cancel to return without recording."
                           : "Left click to add blocks, right click to remove them. Run /ndr db to return to the editor, or /ndr cancel to discard the recording."
                     );
                     return true;
                  }
               }
            }
         }
      }
   }

   public final void updateSecondaryActiveSecondary() {
      DungeonRouteRecorder.INSTANCE.updateDungeonNode();
      secondaryActive = false;
      altActive = false;
      pendingQueue.clear();
      dungeonNodeValidator = null;
   }
}
