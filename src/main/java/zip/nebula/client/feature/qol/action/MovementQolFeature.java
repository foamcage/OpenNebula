package zip.nebula.client.feature.qol.action;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket.AttributeSnapshot;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.world.MixinEntity;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.npc.SkyBlockWikiNpcLookup;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class MovementQolFeature implements FeatureBase {
   public static final MovementQolFeature INSTANCE = new MovementQolFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory movementCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Movement", null, 2, null);
   public static final ToggleSetting noSprintEchoSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "No Sprint Echo", "Ignores the server's late copies of your own sprint state, which makes it flicker.", null, null, 24, null
   );
   public static final ToggleSetting noSneakEchoSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "No Sneak Echo", "Ignores the server's late copies of your own sneak state, which makes it flicker.", null, null, 24, null
   );
   public static final EntityDataAccessor entityDataAccessor = MixinEntity.nebulaClient$getSharedFlagsDataAccessor();
   public static final EntityDataAccessor secondaryEntityDataAccessor = MixinEntity.nebulaClient$getPoseDataAccessor();
   public static long timestamp;
   public static Boolean flag;

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (flag != null) {
         boolean matched = flag;
         if (!this.shouldQolReady()) {
            flag = null;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               if (player2.isSprinting() != matched) {
                  player2.setSprinting(matched);
               }
            }
         }
      }
   }

   private boolean getNoSprintEcho() {
      return (Boolean)noSprintEchoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onPost(PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      if (packet instanceof ClientboundUpdateAttributesPacket) {
         ClientboundUpdateAttributesPacket clientboundUpdateAttributesPacket = (packet instanceof ClientboundUpdateAttributesPacket ? (ClientboundUpdateAttributesPacket)packet : null);
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (this.getNoSprintEcho() && clientboundUpdateAttributesPacket.getEntityId() == player2.getId()) {
               Iterable values = clientboundUpdateAttributesPacket.getValues();
               boolean matched;
               if (values instanceof Collection && ((Collection)values).isEmpty()) {
                  matched = true;
               } else {
                  Iterator it = values.iterator();

                  matched = true;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     AttributeSnapshot attributeSnapshot = (AttributeSnapshot)obj;
                     if (Objects.equals(attributeSnapshot.attribute(), Attributes.MOVEMENT_SPEED)) {
                        matched = false;
                        break;
                     }
                  }
               }

               if (!matched) {
                  boolean isSprinting = player2.isSprinting();
                  player2.setSprinting(isSprinting);
               }
            }
         }
      }
   }

   private boolean canHandlePose(Pose pose) {
      return pose == Pose.STANDING || pose == Pose.CROUCHING;
   }


   @Subscribe
   private void onSend(PacketEvent.Send send) {
      Packet packet = send.getPacket();
      if (packet instanceof ServerboundPlayerCommandPacket) {
         ServerboundPlayerCommandPacket serverboundPlayerCommandPacket = (packet instanceof ServerboundPlayerCommandPacket ? (ServerboundPlayerCommandPacket)packet : null);
         if (serverboundPlayerCommandPacket.getAction() == Action.START_SPRINTING || serverboundPlayerCommandPacket.getAction() == Action.STOP_SPRINTING) {
            timestamp = System.currentTimeMillis();
         }
      }
   }

   public final List resolveItems(SynchedEntityData synchedEntityData, List list) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return list;
      } else {
         LocalPlayer player2 = player;
         boolean isPendingQueue = ZeroPingEtherwarpController.INSTANCE.isPendingQueue();
         if ((this.getNoSprintEcho() || this.getNoSneakEcho() || isPendingQueue) && synchedEntityData == player2.getEntityData()) {
            Iterable iterable = list;
            Collection list2 = new ArrayList();

            for (Object item : iterable) {
               DataValue dataValue = (DataValue)item;
               int idx = dataValue.id();
               DataValue dataValue2;
               if (idx == entityDataAccessor.id()) {
                  byte sizeDp = (Byte)dataValue.value();
                  if (isPendingQueue || INSTANCE.getNoSprintEcho() && INSTANCE.shouldQolReady()) {
                     flag = isPendingQueue ? null : (sizeDp & 8) != 0;
                     int index = player2.isSprinting() ? sizeDp | 8 : sizeDp & -9;
                     DataValue dataValue3 = DataValue.create(entityDataAccessor, (byte)index);
                     dataValue2 = dataValue3;
                  } else {
                     flag = null;
                     dataValue2 = dataValue;
                  }
               } else if (idx == secondaryEntityDataAccessor.id()) {
                  dataValue2 = !INSTANCE.getNoSneakEcho() && !isPendingQueue || !INSTANCE.canHandlePose((Pose)dataValue.value()) || !INSTANCE.canHandlePose(player2.getPose())
                     ? dataValue
                     : null;
               } else {
                  dataValue2 = dataValue;
               }

               if (dataValue2 != null) {
                  DataValue dataValue4 = dataValue2;
                  list2.add(dataValue4);
               }
            }

            return (List)list2;
         } else {
            return list;
         }
      }
   }

   private boolean shouldQolReady() {
      Double distancePrimary = ServerPingTracker.INSTANCE.getDistancePrimary();
      double value = distancePrimary.doubleValue();
      double value2 = (value > 0.0 ? distancePrimary : null) != null ? value > 0.0 ? distancePrimary : null : 200.0;
      return (double)(System.currentTimeMillis() - timestamp) < value2 * 1.5 + 200.0;
   }




   private boolean getNoSneakEcho() {
      return (Boolean)noSneakEchoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return movementCategory;
   }











   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      timestamp = 0L;
      flag = null;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MovementQolFeature.class, "noSprintEcho", "getNoSprintEcho()Z", 0),
         new PropertyReference1Impl(MovementQolFeature.class, "noSneakEcho", "getNoSneakEcho()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

}
