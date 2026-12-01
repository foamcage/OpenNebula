package zip.nebula.client.util.inventory;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.mixins.world.MixinEntity;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.overlay.NotificationSeverity;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
public final class DropsPickerTask extends SubTaskBase {
   public static final DropsPickerTask INSTANCE = new DropsPickerTask();
   public static final List items = CollectionsKt.listOf(RotationController.INSTANCE);
   public static DropsPickerTask.DropsPickerTarget nestedState;
   public static DropsPickerTask.DropsPickerSettings primaryNestedState;
   public static ItemEntity itemEntity;
   public static VecPathTarget clientClass;
   public static String targetItemName;
   public static Integer index;
   public static List primaryItems = new ArrayList();
   public static Vec3 position;
   public static final com.github.benmanes.caffeine.cache.Cache entryCache = Caffeine.newBuilder().expireAfterWrite(2L, TimeUnit.SECONDS).build();
   public static final Set itemSet = new LinkedHashSet();

   private boolean isItemEntity(ItemEntity itemEntity2, Vec3 vec) {
      return ((MixinEntity)MinecraftAccessor.getPlayer())
         .nebulaClient$getDimensions()
         .makeBoundingBox(vec)
         .inflate(1.0, 0.5, 1.0)
         .intersects(itemEntity2.getBoundingBox());
   }

   private void processItemEntity(ItemEntity itemEntity2, boolean flag) {
      if (position == null) {
         this.processTarget();
      } else {
         Vec3 vec = position;
         if (clientClass == null || vec.distanceTo(clientClass.getTargetPosition()) > 0.75) {
            clientClass = SpatialTargetFactory.fromVec3(vec);
         }

         SpatialTarget spatialTarget = clientClass;
         Vec3 vec2 = itemEntity2.position().add(0.0, 1.0, 0.0);
         PathRotationSettings rotationSettings = new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.6, 0.0, false, 111, null);
         WalkSettings walkSettings = new WalkSettings(rotationSettings, false, null, false, false, false, null, null, false, 0.0, null, 2044, null);
         Runnable task = () -> DropsPickerTask.processEnabled(flag);
         PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            null,
            new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> DropsPickerTask.resolveText((java.lang.String) str)), 0.9, vec2, false, walkSettings),
            null,
            10,
            null
         );
      }
   }

   public void processTarget(DropsPickerTask.DropsPickerTarget dropsPickerTarget, DropsPickerTask.DropsPickerSettings dropsPickerSettings) {
      this.stopTask();
      primaryNestedState = dropsPickerSettings;
      nestedState = dropsPickerTarget;
      entryCache.invalidateAll();
      itemSet.clear();
      this.setRunning(true);
      if (nestedState.getItems().isEmpty()) {
         this.resetText("No items to pick up.");
      } else {
         NebulaChatLogger.logText("Drops Picker", "Going to pickup x" + dropsPickerTarget.getItems().size() + " items");
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         if (primaryNestedState != null) {
            DropsPickerTask.DropsPickerSettings dropsPickerSettings = primaryNestedState;
            if (!dropsPickerSettings.isWaitForPickup()) {
               this.resetState();
            }

            ItemEntity itemEntity2 = this.resolveItemEntityPrimary();
            if (itemEntity2 == null) {
               this.resetText("Picked up all items.");
            } else {
               ItemEntity itemEntity3 = itemEntity2;
               if (valueWithDefaults(this, itemEntity3, null, 2, null)) {
                  if (dropsPickerSettings.isWaitForPickup()) {
                     this.processItemEntity(itemEntity3);
                  } else {
                     this.registerItemEntity(itemEntity3, true);
                  }
               } else {
                  this.processItemEntity(itemEntity3, dropsPickerSettings.isWaitForPickup());
               }
            }
         }
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         nestedState = null;
         primaryNestedState = null;
         itemEntity = null;
         targetItemName = null;
         index = null;
         primaryItems.clear();
         position = null;
         clientClass = null;
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.processTarget((DropsPickerTask.DropsPickerTarget)obj, (DropsPickerTask.DropsPickerSettings)obj2);
   }

   @Override
   public List getActiveListeners() {
      return items;
   }

   public static boolean valueWithDefaults(DropsPickerTask dropsPickerTask, ItemEntity itemEntity2, Vec3 vec, int idx, Object obj) {
      if ((idx & 2) != 0) {
         vec = MinecraftAccessor.getPlayer().position();
      }

      return dropsPickerTask.isItemEntity(itemEntity2, vec);
   }

   private ItemEntity resolveItemEntity() {
      Iterable items2 = nestedState.getItems();
      Collection list = new ArrayList();

      for (Object item : items2) {
         ItemEntity itemEntity2 = (ItemEntity)item;
         if (entryCache.getIfPresent(itemEntity2) == null
            && !itemSet.contains(itemEntity2)
            && MinecraftAccessor.getLevel().getEntity(itemEntity2.getId()) != null) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      if (list2.isEmpty()) {
         return null;
      } else {
         items2 = list2;
         Iterator it = items2.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Object obj = it.next();
            Object item2;
            if (!it.hasNext()) {
               item2 = obj;
            } else {
               ItemEntity itemEntity3 = (ItemEntity)obj;
               double horizDist = WorldUtils.horizontalDistance(itemEntity3.position(), MinecraftAccessor.getPlayer().position());
               horizDist += Math.abs(itemEntity3.position().y - MinecraftAccessor.getPlayer().position().y) * 2.0;
               double value = horizDist;

               do {
                  Object item3 = it.next();
                  ItemEntity itemEntity4 = (ItemEntity)item3;
                  double horizDist2 = WorldUtils.horizontalDistance(itemEntity4.position(), MinecraftAccessor.getPlayer().position());
                  horizDist2 += Math.abs(itemEntity4.position().y - MinecraftAccessor.getPlayer().position().y) * 2.0;
                  if (Double.compare(value, horizDist2) > 0) {
                     obj = item3;
                     value = horizDist2;
                  }
               } while (it.hasNext());

               item2 = obj;
            }

            return (ItemEntity)item2;
         }
      }
   }

   public void processTargetPrimary(DropsPickerTask.DropsPickerTarget dropsPickerTarget, DropsPickerTask.DropsPickerSettings dropsPickerSettings) {
      if (this.isRunning()) {
         primaryNestedState = dropsPickerSettings;
      } else {
         this.processTarget(dropsPickerTarget, dropsPickerSettings);
      }
   }

   private List resolveItems(ItemEntity itemEntity2) {
      Vec3 vec2 = MobHeadTextureUtil.resolveVecForEntity(itemEntity2);
      List list = new ArrayList();

      for (int i = 0; i < 8; i++) {
         double value = (Math.PI * 2) * (double)i / (double)8;
         Vec3 vec3 = new Vec3(vec2.x + Math.cos(value) * 1.0, vec2.y, vec2.z + Math.sin(value) * 1.0);
         list.add(MobHeadTextureUtil.transformVec(vec3));
      }

      CollectionsKt.removeAll(list, ((kotlin.jvm.functions.Function1) vec -> DropsPickerTask.isItemEntityPrimary(itemEntity2, (Vec3) vec)));
      if (list.size() > 1) {
         CollectionsKt.sortWith(list, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Vec3 cmpVec = (Vec3)_cmpA1;
         Comparable cmpComparable = cmpVec.distanceTo(MinecraftAccessor.getPlayer().position());
         cmpVec = (Vec3)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpVec.distanceTo(MinecraftAccessor.getPlayer().position()));
      }));
      }

      if (PathGeometryHelper.INSTANCE.isDirectlyOverSurface(vec2)
         && this.isItemEntity(itemEntity2, vec2)
         && MinecraftAccessor.getLevel()
            .noBlockCollision(
               MinecraftAccessor.getPlayer(), ((MixinEntity)MinecraftAccessor.getPlayer()).nebulaClient$getDimensions().makeBoundingBox(vec2)
            )) {
         list.add(0, vec2);
      }

      return list;
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      if (this.isRunning()) {
         Packet packet = pre.getPacket();
         Object clientboundTakeItemEntityPacket = packet instanceof ClientboundTakeItemEntityPacket ? packet : null;
         if (packet instanceof ClientboundTakeItemEntityPacket) {
            ClientboundTakeItemEntityPacket clientboundTakeItemEntityPacket2 = ((ClientboundTakeItemEntityPacket) clientboundTakeItemEntityPacket);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if ((player != null) && (clientboundTakeItemEntityPacket2.getPlayerId() == player.getId())) {
               if (nestedState != null) {
                  List items2 = nestedState.getItems();
                  if (items2 != null) {
                     Iterable iterable = items2;

                     label63: {
                        for (Object item : iterable) {
                           ItemEntity itemEntity2 = (ItemEntity)item;
                           if (itemEntity2.getId() == clientboundTakeItemEntityPacket2.getItemId()) {
                              clientboundTakeItemEntityPacket = item;
                              break label63;
                           }
                        }

                        clientboundTakeItemEntityPacket = null;
                     }

                     Object itemEntity3 = (clientboundTakeItemEntityPacket);
                     if ((ItemEntity)(clientboundTakeItemEntityPacket) != null) {
                        ItemEntity itemEntity4 = ((ItemEntity) itemEntity3);
                        ItemEntity itemEntity5 = itemEntity;
                        this.registerItemEntity(itemEntity4, ((itemEntity5 != null) && (itemEntity4.getId() == itemEntity5.getId())));
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private void resetState() {
      if (nestedState != null) {
         List items2 = nestedState.getItems();
         if (items2 != null) {
            for (ItemEntity itemEntity2 : ((Iterable<ItemEntity>)(items2))) {
               if (entryCache.getIfPresent(itemEntity2) == null
                  && !itemSet.contains(itemEntity2)
                  && MinecraftAccessor.getLevel().getEntity(itemEntity2.getId()) != null
                  && valueWithDefaults(this, itemEntity2, null, 2, null)) {
                  ItemEntity itemEntity3 = itemEntity;
                  this.registerItemEntity(itemEntity2, ((itemEntity3 != null) && (itemEntity2.getId() == itemEntity3.getId())));
               }
            }

            return;
         }
      }
   }

   private void resetText(String str) {
      if (primaryNestedState != null) {
         Runnable callback = primaryNestedState.getCallback();
         if (callback != null) {
            callback.run();
         }
      }

      this.stopTask();
      NebulaChatLogger.processTextAlternate("Drops Picker", str);
   }

   private void processItemEntity(ItemEntity itemEntity2) {
      if (MinecraftAccessor.getLevel().getEntity(itemEntity2.getId()) == null) {
         this.registerItemEntity(itemEntity2, true);
      } else {
         NebulaChatLogger.logText("Drops Picker", "Waiting to pick up " + itemEntity2.hasPickUpDelay());
         if (itemEntity2.onGround() && itemEntity2.getAge() >= 40) {
            if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
               String str = "Inventory is full! Can't pick up " + targetItemName + " x" + index + ". Consider enabling Auto Sell in the Misc module.";
               NebulaChatLogger.processTextPrimary("Drops Picker", str);
               ToastNotificationManager.showToastWithDefaults(
                  ToastNotificationManager.INSTANCE, "Drops Picker", "Inventory is full! Can't pick up items.", NotificationSeverity.WARNING, 0L, null, 24, null
               );
               DesktopNotificationService.INSTANCE.processText("Drops Picker", str);
            } else {
               NebulaChatLogger.processTextPrimary(
                  "Drops Picker", "Can't pick up " + targetItemName + " x" + index + ", it probably belongs to someone else, skipping."
               );
            }

            itemSet.add(itemEntity2);
            entryCache.put(itemEntity2, Unit.INSTANCE);
            itemEntity = null;
            position = null;
            clientClass = null;
         } else {
            InputController.INSTANCE.releaseMovementKeys();
         }
      }
   }

   public static final Unit resolveText(String str) {
      INSTANCE.processTarget();
      return Unit.INSTANCE;
   }

   public static final boolean isItemEntityPrimary(ItemEntity itemEntity2, Vec3 vec) {
      return !PathGeometryHelper.INSTANCE.isDirectlyOverSurface(vec)
         || !INSTANCE.isItemEntity(itemEntity2, vec)
         || !MinecraftAccessor.getLevel()
            .noBlockCollision(
               MinecraftAccessor.getPlayer(), ((MixinEntity)MinecraftAccessor.getPlayer()).nebulaClient$getDimensions().makeBoundingBox(vec)
            );
   }

   private ItemEntity resolveItemEntityPrimary() {
      ItemEntity itemEntity2 = itemEntity;
      if (itemEntity2 != null
         && entryCache.getIfPresent(itemEntity2) == null
         && !itemSet.contains(itemEntity2)
         && MinecraftAccessor.getLevel().getEntity(itemEntity2.getId()) != null) {
         return itemEntity2;
      } else {
         position = null;
         clientClass = null;
         ItemEntity itemEntity3 = this.resolveItemEntity();
         if (itemEntity3 == null) {
            return null;
         } else {
            itemEntity = itemEntity3;
            primaryItems = this.resolveItems(itemEntity);
            position = (Vec3)CollectionsKt.removeFirstOrNull(primaryItems);
            targetItemName = itemEntity.getItem().getHoverName().getString();
            index = itemEntity.getItem().getCount();
            NebulaChatLogger.logText("Drops Picker", "Going to pickup " + targetItemName + " x" + index);
            return itemEntity;
         }
      }
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.isRunning() && nestedState != null) {
         for (ItemEntity itemEntity2 : ((Iterable<ItemEntity>)(nestedState.getItems()))) {
            if (MinecraftAccessor.getLevel().getEntity(itemEntity2.getId()) != null) {
               Color color = Objects.equals(itemEntity, itemEntity2) ? Color.RED : (entryCache.getIfPresent(itemEntity2) != null ? Color.GREEN : Color.MAGENTA);
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  MobHeadTextureUtil.resolveBoundsForEntity(itemEntity2, render3DEvent.getTickDelta()).inflate(0.1),
                  ColorUtil.withAlpha(color, 120),
                  ColorUtil.withAlpha(color, 200),
                  0.0,
                  false,
                  false,
                  56,
                  null
               );
            }
         }
      }
   }

   private void registerItemEntity(ItemEntity itemEntity2, boolean flag) {
      boolean matched = entryCache.getIfPresent(itemEntity2) != null;
      entryCache.put(itemEntity2, Unit.INSTANCE);
      if (flag && !matched) {
         String str = targetItemName;
         if (targetItemName == null) {
            str = itemEntity2.getItem().getHoverName().getString();
         }

         NebulaChatLogger.processText("Drops Picker", "Picked up " + str + " x" + (index != null ? index : itemEntity2.getItem().getCount()));
      }

      if ((itemEntity != null) && (itemEntity.getId() == itemEntity2.getId())) {
         itemEntity = null;
         position = null;
         clientClass = null;
      }
   }

   public static final void processEnabled(boolean flag) {
      if (itemEntity != null) {
         ItemEntity itemEntity2 = itemEntity;
         if (flag) {
            if (!valueWithDefaults(INSTANCE, itemEntity2, null, 2, null)) {
               INSTANCE.processTarget();
            }
         } else if (valueWithDefaults(INSTANCE, itemEntity2, null, 2, null)) {
            INSTANCE.registerItemEntity(itemEntity2, true);
         } else {
            INSTANCE.processTarget();
         }
      }
   }

   private void processTarget() {
      position = (Vec3)CollectionsKt.removeFirstOrNull(primaryItems);
      clientClass = null;
      if (position == null) {
         if (itemEntity != null) {
            ItemEntity itemEntity2 = itemEntity;
            NebulaChatLogger.logText("Drops Picker", "No reachable position for " + targetItemName + " x" + index + ", skipping");
            entryCache.put(itemEntity2, Unit.INSTANCE);
            itemEntity = null;
         }
      }
   }

   public static final class DropsPickerSettings {
      public final boolean waitForPickup;
      public final Runnable callback;

      public final boolean isWaitForPickup() {
         return this.waitForPickup;
      }

      public DropsPickerSettings() {
         this(false, null, 3, null);
      }

      public DropsPickerSettings(boolean flag, Runnable task, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            flag = false;
         }

         if ((idx & 2) != 0) {
            task = null;
         }

         this(flag, task);
      }

      public DropsPickerSettings(boolean waitForPickup2, Runnable callback2) {
         super();
         this.waitForPickup = waitForPickup2;
         this.callback = callback2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DropsPickerTask.DropsPickerSettings)) {
            return false;
         } else {
            DropsPickerTask.DropsPickerSettings dropsPickerSettings = (DropsPickerTask.DropsPickerSettings)other;
            return !(this.waitForPickup != dropsPickerSettings.waitForPickup) && (Objects.equals(this.callback, dropsPickerSettings.callback));
         }
      }

      @Override
      public String toString() {
         return "DropsPickerSettings(waitForPickup=" + this.waitForPickup + ", callback=" + this.callback + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.waitForPickup);
         return idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
      }

      public final Runnable getCallback() {
         return this.callback;
      }
   
      public DropsPickerSettings(boolean flag) {
         this(flag, (Runnable) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class DropsPickerTarget {
      public final List items;

      public DropsPickerTarget(List items2) {
         this.items = items2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DropsPickerTask.DropsPickerTarget)) {
            return false;
         } else {
            DropsPickerTask.DropsPickerTarget dropsPickerTarget = (DropsPickerTask.DropsPickerTarget)other;
            return Objects.equals(this.items, dropsPickerTarget.items);
         }
      }

      @Override
      public String toString() {
         return "DropsPickerTarget(items=" + this.items + ")";
      }

      @Override
      public int hashCode() {
         return this.items.hashCode();
      }

      public final List getItems() {
         return this.items;
      }
   }

}
