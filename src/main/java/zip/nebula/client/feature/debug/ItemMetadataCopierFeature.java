package zip.nebula.client.feature.debug;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.inventory.Slot;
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
import zip.nebula.client.event.RenderEvents.RenderScreenEvent;
import zip.nebula.client.event.InputEvents.ScreenMouseClickedEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dev.DebugModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class ItemMetadataCopierFeature implements FeatureBase {
   public static final ItemMetadataCopierFeature INSTANCE = new ItemMetadataCopierFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory itemMetadataCopierCategory = ConfigManager.getOrCreateCategoryWithDefaults(DebugModule.INSTANCE.getConfigManager(), "Item Metadata Copier", null, 2, null);
   public static final ToggleSetting copyItemButtonSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Copy Item Button",
      "Adds a small + button to the top right of every item in an open inventory that copies the item's full metadata (id, skyblock id, rarity, nbt) to your clipboard.",
      null,
      null,
      24,
      null
   );

   private void applySlot(Slot slot) {
      this.applyItemStack(slot.getItem());
   }

   private String resolveLabelForItemStack(ItemStack stack) {
      RegistryOps registryOps = MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
      StringBuilder sb = new StringBuilder();
      StringBuilder stringBuilder = sb;
      sb.append("Name: " + NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).append('\n');
      sb.append("Minecraft ID: " + BuiltInRegistries.ITEM.getKey(stack.getItem())).append('\n');
      CharSequence str = SkyBlockItemUtils.resolveText(stack);
      Object obj;
      if (StringsKt.isBlank(str)) {
         obj = "<none>";
      } else {
         obj = str;
      }

      String text = "SkyBlock ID: " + obj;
      sb.append(text).append('\n');
      String text2 = SkyBlockItemUtils.resolveTextSecondary(stack);
      obj = !StringsKt.isBlank(text2) ? text2 : null;
      if (obj != null) {
         String text3 = (String)obj;
         sb.append("UUID: " + text3).append('\n');
      }

      sb.append("Rarity: " + SkyBlockItemUtils.resolveCommon(stack)).append('\n');
      sb.append("Count: " + stack.getCount()).append('\n');
      sb.append('\n');
      sb.append("Lore:").append('\n');
      Iterable iterable = SkyBlockItemUtils.resolveItems(stack);

      for (Object item : iterable) {
         String text4 = (String)item;
         stringBuilder.append("  " + NebulaRuntime.parseTextSecondary(text4)).append('\n');
      }

      stringBuilder.append('\n');
      obj = SkyBlockItemUtils.resolveCompoundTag(stack);
      if (obj == null) {
         obj = "<none>";
      }

      stringBuilder.append("ExtraAttributes: " + obj).append('\n');
      stringBuilder.append('\n');
      obj = (Tag)DataComponentPatch.CODEC.encodeStart(registryOps, stack.getComponentsPatch()).result().orElse(null);
      if (obj == null) {
         obj = "<failed to encode>";
      }

      stringBuilder.append("Components NBT: " + obj).append('\n');
      stringBuilder.append('\n');
      obj = (Tag)ItemStack.CODEC.encodeStart(registryOps, stack).result().orElse(null);
      if (obj == null) {
         obj = "<failed to encode>";
      }

      stringBuilder.append("Full NBT: " + obj).append('\n');
      return sb.toString();
   }


   @Subscribe
   private void onRenderScreenEvent(RenderScreenEvent renderScreenEvent) {
      Screen screen = renderScreenEvent.getScreen();
      if (this.getCopyItemButton() && screen instanceof AbstractContainerScreen) {
         for (Slot slot : ((AbstractContainerScreen)screen).getMenu().slots) {
            if (slot.hasItem()) {
               int idx = renderScreenEvent.getLeftPos() + slot.x;
               int index = renderScreenEvent.getTopPos() + slot.y;
               if (this.canHandleCountPrimary(idx, index, (double)renderScreenEvent.getMouseX(), (double)renderScreenEvent.getMouseY())) {
                  int index2 = idx + 16 - 7;
                  int index3 = index - 1;
                  boolean flag = this.canHandleCount(index2, index3, (double)renderScreenEvent.getMouseX(), (double)renderScreenEvent.getMouseY());
                  renderScreenEvent.getDrawContext().fill(index2, index3, index2 + 7, index3 + 7, flag ? -13664019 : -871294937);
                  renderScreenEvent.getDrawContext()
                     .text(
                        MinecraftAccessor.getInstance().font, "+", index2 + (7 - MinecraftAccessor.getInstance().font.width("+") + 1) / 2, index3, -1
                     );
               }
            }
         }
      }
   }


   public final void applyItemStack(ItemStack stack) {
      if (!stack.isEmpty()) {
         MinecraftAccessor.getInstance().keyboardHandler.setClipboard(this.resolveLabelForItemStack(stack));
         NebulaChatLogger.processTextAlternate("Item Metadata Copier", "Copied " + NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()) + " to clipboard.");
      }
   }



   private boolean canHandleCount(int idx, int index, double doubleVal, double doubleVal2) {
      return doubleVal >= (double)idx && doubleVal2 >= (double)index && doubleVal < (double)(idx + 7) && doubleVal2 < (double)(index + 7);
   }


   private boolean getCopyItemButton() {
      return (Boolean)copyItemButtonSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return itemMetadataCopierCategory;
   }









   private boolean canHandleCountPrimary(int idx, int index, double doubleVal, double doubleVal2) {
      return doubleVal >= (double)idx && doubleVal2 >= (double)(index - 1) && doubleVal < (double)(idx + 16) && doubleVal2 < (double)(index + 16);
   }



   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(ItemMetadataCopierFeature.class, "copyItemButton", "getCopyItemButton()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   @Subscribe
   private void onScreenMouseClickedEvent(ScreenMouseClickedEvent screenMouseClickedEvent) {
      Screen screen = screenMouseClickedEvent.getScreen();
      if (this.getCopyItemButton() && screen instanceof AbstractContainerScreen && screenMouseClickedEvent.getClick().button() == 0) {
         for (Slot slot : ((AbstractContainerScreen)screen).getMenu().slots) {
            if (slot.hasItem()) {
               int idx = ((AbstractContainerScreenAccessor)screen).nebulaClient$getLeftPos() + slot.x + 16 - 7;
               int index = ((AbstractContainerScreenAccessor)screen).nebulaClient$getTopPos() + slot.y - 1;
               if (this.canHandleCount(idx, index, screenMouseClickedEvent.getClick().x(), screenMouseClickedEvent.getClick().y())) {
                  screenMouseClickedEvent.cancel();
                  this.applySlot(slot);
                  return;
               }
            }
         }
      }
   }

}
