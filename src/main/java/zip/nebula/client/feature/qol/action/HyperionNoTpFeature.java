package zip.nebula.client.feature.qol.action;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.network.MixinServerboundUseItemPacket;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class HyperionNoTpFeature implements FeatureBase {
   public static final HyperionNoTpFeature INSTANCE = new HyperionNoTpFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory hyperionNoTpCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Hyperion No TP", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Hyperion No TP", "Aim Wither Impact straight down.", null, null, 24, null
   );
   public static final KeybindSetting toggleHyperionNoTpKeybindSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Hyperion No TP Keybind", null, ((kotlin.jvm.functions.Function1) boolVal -> HyperionNoTpFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final ToggleSetting groundOnlySetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Ground Only", "Only redirect Wither Impact while on the ground.", ((kotlin.jvm.functions.Function0) HyperionNoTpFeature::shouldTpReady), null, 16, null
   );
   public static final ToggleSetting hideBlockedTeleportMessageSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Hide Blocked Teleport Message", "Hide 'There are blocks in the way!' message.", ((kotlin.jvm.functions.Function0) HyperionNoTpFeature::shouldTpReadySecondary), null, 16, null
   );
   public static final Set entries;

   private boolean getHideBlockedTeleportMessage() {
      return (Boolean)hideBlockedTeleportMessageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private boolean matchesEntries(ItemStack stack) {
      if (!stack.isEmpty() && entries.contains(SkyBlockItemUtils.resolveText(stack))) {
         Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String str = (String)obj;
               if (NebulaRuntime.parseTextSecondary(str).contains("Wither Impact")) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }


   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         INSTANCE.setEnabled(!INSTANCE.getEnabled());
         if (INSTANCE.getEnabled()) {
            NebulaChatLogger.processTextAlternate("Hyperion No TP", "Enabled");
         } else {
            NebulaChatLogger.processTextSecondary("Hyperion No TP", "Disabled");
         }
      }

      return Unit.INSTANCE;
   }




   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.getEnabled() && this.getHideBlockedTeleportMessage()) {
         if (Objects.equals(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()), "There are blocks in the way!")) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               ItemStack mainHandItem = player.getMainHandItem();
               if (mainHandItem != null) {
                  ItemStack stack = mainHandItem;
                  if (this.matchesEntries(stack)) {
                     receive.cancel();
                  }

                  return;
               }
            }
         }
      }
   }

   public static final boolean shouldTpReady() {
      return !INSTANCE.getEnabled();
   }


   private void setEnabled(boolean flag) {
      enabledSetting.setValueDelegate(this, DELEGATED_PROPERTIES[0], Boolean.valueOf(flag));
   }

   public final boolean canHandlePlayer(Player player, InteractionHand interactionHand) {
      return this.getEnabled()
         && QolModule.INSTANCE.isAccessible()
         && !this.hasRequiredRole()
         && (!this.getGroundOnly() || player.onGround())
         && this.matchesEntries(player.getItemInHand(interactionHand));
   }

   @Override
   public SettingCategory getSettingCategory() {
      return hyperionNoTpCategory;
   }


   private boolean getGroundOnly() {
      return (Boolean)groundOnlySetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }








   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }



   public static final boolean shouldTpReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new MutablePropertyReference1Impl(HyperionNoTpFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(
            HyperionNoTpFeature.class, "keybind", "getKeybind()Lzip/nebula/client/config/setting/Keybind;", 0
         ),
         new PropertyReference1Impl(HyperionNoTpFeature.class, "groundOnly", "getGroundOnly()Z", 0),
         new PropertyReference1Impl(HyperionNoTpFeature.class, "hideBlockedTeleportMessage", "getHideBlockedTeleportMessage()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"HYPERION", "SCYLLA", "VALKYRIE", "ASTRAEA"};
      entries = SetsKt.setOf(strs);
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   private void onSend(PacketEvent.Send send) {
      if (this.getEnabled() && !send.isCancelled()) {
         Packet packet = send.getPacket();
         if (packet instanceof ServerboundUseItemPacket) {
            ServerboundUseItemPacket serverboundUseItemPacket = (packet instanceof ServerboundUseItemPacket ? (ServerboundUseItemPacket)packet : null);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               if (this.canHandlePlayer(player2, serverboundUseItemPacket.getHand())) {
                  ((MixinServerboundUseItemPacket)serverboundUseItemPacket).setXRot(90.0F);
               }
            }
         }
      }
   }

}
