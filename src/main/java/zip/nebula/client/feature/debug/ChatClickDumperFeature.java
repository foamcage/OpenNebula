package zip.nebula.client.feature.debug;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.CopyToClipboard;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import zip.nebula.client.NebulaClient;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dev.DebugModule;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;

import net.minecraft.network.chat.HoverEvent;
public final class ChatClickDumperFeature implements FeatureBase {
   public static final ChatClickDumperFeature INSTANCE = new ChatClickDumperFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory chatClickDumperCategory = ConfigManager.getOrCreateCategoryWithDefaults(DebugModule.INSTANCE.getConfigManager(), "Chat Click Dumper", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Dump Chat Click Events",
      "Prints every clickable part of received chat messages with its click action, to chat and the log. Click a printed line to copy it.",
      null,
      null,
      24,
      null
   );


   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }




   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.getEnabled()) {
         List list = NebulaChatLogger.resolveItems(receive.getMessage());
         if (!list.isEmpty()) {
            NebulaClient.INSTANCE.getLOGGER().info("[Click Dump] " + receive.getMessage().getString());
            ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
            chatComponentBuilder.setText("Click Dump: ");
            chatComponentBuilder.setColor(Color.GRAY);
            chatComponentBuilder.appendColored(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()), Color.WHITE);
            NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));

            for (Pair pair : ((Iterable<kotlin.Pair>)(list))) {
               String str = (String)pair.component1();
               ClickEvent clickEvent = (ClickEvent)pair.component2();
               NebulaClient.INSTANCE.getLOGGER().info("[Click Dump]   \"" + str + "\" -> " + clickEvent);
               ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
               chatComponentBuilder2.setText("  \"" + NebulaRuntime.parseTextSecondary(str) + "\" -> " + clickEvent);
               chatComponentBuilder2.setColor(Color.LIGHT_GRAY);
               chatComponentBuilder2.setClickEvent(new CopyToClipboard(clickEvent.toString()));
               chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Click to copy")));
               NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder2, null, 1, null));
            }
         }
      }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return chatClickDumperCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(ChatClickDumperFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

}
