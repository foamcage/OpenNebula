package zip.nebula.client.feature.debug;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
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
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dev.DebugModule;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class InventoryDumperFeature implements FeatureBase {
   public static final InventoryDumperFeature INSTANCE = new InventoryDumperFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory inventoryDumperCategory = ConfigManager.getOrCreateCategoryWithDefaults(DebugModule.INSTANCE.getConfigManager(), "Inventory Dumper", null, 2, null);
   public static final ToggleSetting dumpInventoryButtonSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Dump Inventory Button", null, null, null, 28, null);
   public static final ToggleSetting dumpContainerButtonSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Dump Container Button", null, null, null, 28, null);
   public static final DropdownSetting dumpOutputModeDelegate;


   private boolean canHandleCount(int idx, double doubleVal, double doubleVal2) {
      return doubleVal >= (double)idx && doubleVal2 >= 6.0 && doubleVal < (double)(idx + 102) && doubleVal2 < 24.0;
   }

   private void applyLabel(String str, List list, String str2, String str3) {
      String text2 = this.transformLabel(str, list);
      if (this.getDumpOutputMode() == 0) {
         MinecraftAccessor.getInstance().keyboardHandler.setClipboard(text2);
         NebulaChatLogger.processTextAlternate("Inventory Dumper", "Copied " + list.size() + " " + str3 + " slots to clipboard.");
      } else {

         Object obj;
         try {
            obj = this;
            File file = FilesKt.resolve(DebugModule.INSTANCE.getConfigManager().getBaseDir(), "dumped_" + str2);
            file.mkdirs();
            file = FilesKt.resolve(
               file,
               LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"))
                  + "_"
                  + ((InventoryDumperFeature)obj).parseText(str)
                  + ".txt"
            );
            KotlinStdlib.writeText(file, text2, null, 2);
            obj = KotlinResultUtils.of(file);
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         if (KotlinStdlib.resultIsSuccess(obj)) {
            obj = (File)obj;
            NebulaChatLogger.processTextAlternate("Inventory Dumper", "Saved " + str3 + " dump to " + ((File)obj).getName() + ".");
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex != null) {
            obj = ex;
            NebulaChatLogger.processTextSecondary("Inventory Dumper", "Failed to save " + str3 + " dump: " + ((Throwable)obj).getMessage());
         }
      }
   }





   private List resolveItemsForScreen(Screen screen) {
      List listBuilder = CollectionsKt.createListBuilder();
      if (INSTANCE.getDumpInventoryButton()) {
         listBuilder.add(new InventoryDumperFeature.Button("Dump Inventory", false));
      }

      if (INSTANCE.getDumpContainerButton() && screen instanceof ContainerScreen) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if ((player != null ? player.containerMenu : null) instanceof ChestMenu) {
            listBuilder.add(new InventoryDumperFeature.Button("Dump Container", true));
         }
      }

      return CollectionsKt.build(listBuilder);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return inventoryDumperCategory;
   }


   @Subscribe
   private void onScreenMouseClickedEvent(ScreenMouseClickedEvent screenMouseClickedEvent) {
      if (this.canHandleScreen(screenMouseClickedEvent.getScreen()) && screenMouseClickedEvent.getClick().button() == 0) {
         List list = this.resolveItemsForScreen(screenMouseClickedEvent.getScreen());
         Iterable indices = CollectionsKt.getIndices(list);
         Iterator it = indices.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               int idx = ((Number)item).intValue();
               if (!INSTANCE.canHandleCount(INSTANCE.transformCount(idx), screenMouseClickedEvent.getClick().x(), screenMouseClickedEvent.getClick().y())) {
                  continue;
               }

               obj = (Integer)item;
               break;
            }

         if (obj != null) {
            int index = ((Number)(obj)).intValue();
            screenMouseClickedEvent.cancel();
            if (((InventoryDumperFeature.Button)list.get(index)).isContainer()) {
               this.applyLabel(screenMouseClickedEvent.getScreen().getTitle().getString());
            } else {
               this.applyLabelPrimary(screenMouseClickedEvent.getScreen().getTitle().getString());
            }
         }
      }
   }










   private int getDumpOutputMode() {
      return ((Number)dumpOutputModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   private void applyLabel(String str) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      AbstractContainerMenu abstractContainerMenu = player != null ? player.containerMenu : null;
      ChestMenu chestMenu = abstractContainerMenu instanceof ChestMenu ? (ChestMenu)abstractContainerMenu : null;
      if (!(abstractContainerMenu instanceof ChestMenu)) {
         NebulaChatLogger.processTextSecondary("Inventory Dumper", "No generic container is open.");
      } else {
         ChestMenu chestMenu2 = chestMenu;
         this.applyLabel(str, CollectionsKt.toList(chestMenu2.getContainer()), "containers", "container");
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(InventoryDumperFeature.class, "dumpInventoryButton", "getDumpInventoryButton()Z", 0),
         new PropertyReference1Impl(InventoryDumperFeature.class, "dumpContainerButton", "getDumpContainerButton()Z", 0),
         new PropertyReference1Impl(InventoryDumperFeature.class, "dumpOutputMode", "getDumpOutputMode()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Clipboard", "File"};
      dumpOutputModeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Dump Inventory Output", null, strs, ((kotlin.jvm.functions.Function0) InventoryDumperFeature::isInactive), null, 36, null);
   }

   public final String transformLabel(String str, List list) {
      RegistryOps registryOps = MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
      StringBuilder sb = new StringBuilder();
      StringBuilder stringBuilder = sb;
      sb.append("Title: " + NebulaRuntime.parseTextSecondary(str)).append('\n');
      sb.append("Slots: " + list.size()).append('\n');
      sb.append('\n');
      Iterable iterable = list;
      int idx = 0;

      for (Object item : iterable) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         ItemStack stack = (ItemStack)item;
         stringBuilder.append("Slot " + index + ":").append('\n');
         if (stack.isEmpty()) {
            stringBuilder.append("  Empty").append('\n');
         } else {
            stringBuilder.append("  Name: " + NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).append('\n');
            stringBuilder.append("  Count: " + stack.getCount()).append('\n');
            Object obj = (Tag)ItemStack.CODEC.encodeStart(registryOps, stack).result().orElse(null);
            if (obj == null) {
               obj = "<failed to encode>";
            }

            stringBuilder.append("  NBT: " + obj).append('\n');
         }

         stringBuilder.append('\n');
      }

      return sb.toString();
   }

   private void applyLabelPrimary(String str) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Inventory inventory = player.getInventory();
         if (inventory != null) {
            Inventory inventory2 = inventory;
            Iterable intRange = new IntRange(0, 40);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
            Iterator it = intRange.iterator();

            while (it.hasNext()) {
               int idx = ((IntIterator)it).nextInt();
               list.add(inventory2.getItem(idx));
            }

            List list2 = (List)list;
            this.applyLabel(str, list2, "inventories", "inventory");
            return;
         }
      }

      NebulaChatLogger.processTextSecondary("Inventory Dumper", "No player inventory is available.");
   }

   private int transformCount(int idx) {
      return 6 + idx * 106;
   }

   public static final boolean isInactive() {
      return !INSTANCE.getDumpInventoryButton() && !INSTANCE.getDumpContainerButton();
   }

   @Subscribe
   private void onRenderScreenEvent(RenderScreenEvent renderScreenEvent) {
      if (this.canHandleScreen(renderScreenEvent.getScreen())) {
         Iterable iterable = this.resolveItemsForScreen(renderScreenEvent.getScreen());
         int idx = 0;

         for (Object item : iterable) {
            int index = idx++;
            if (index < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            InventoryDumperFeature.Button button = (InventoryDumperFeature.Button)item;
            int index2 = INSTANCE.transformCount(index);
            boolean flag = INSTANCE.canHandleCount(index2, (double)renderScreenEvent.getMouseX(), (double)renderScreenEvent.getMouseY());
            renderScreenEvent.getDrawContext().fill(index2, 6, index2 + 102, 24, flag ? -869302035 : -1441720281);
            renderScreenEvent.getDrawContext()
               .text(
                  MinecraftAccessor.getInstance().font,
                  button.getText(),
                  index2 + (102 - MinecraftAccessor.getInstance().font.width(button.getText())) / 2,
                  11,
                  -1
               );
         }
      }
   }

   private boolean getDumpInventoryButton() {
      return (Boolean)dumpInventoryButtonSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private String parseText(String str) {
      Object text2 = NebulaRuntime.parseTextSecondary(str);
      Regex regex = new Regex("[^A-Za-z0-9._ -]");
      String text3 = "_";
      text2 = regex.replace(((CharSequence) text2), text3);
      regex = new Regex("_+");
      text3 = "_";
      Object text4 = StringsKt.take(regex.replace(((CharSequence) text2), text3), 64);
      char[] chs = new char[]{' ', '.', '_'};
      text2 = StringsKt.trim(((String) text4), chs);
      if (StringsKt.isBlank(((CharSequence) text2))) {
         text4 = "container";
      } else {
         text4 = ((text2));
      }

      return ((String) text4);
   }


   private boolean canHandleScreen(Screen screen) {
      return screen instanceof AbstractContainerScreen && !this.resolveItemsForScreen(screen).isEmpty();
   }

   private boolean getDumpContainerButton() {
      return (Boolean)dumpContainerButtonSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final class Button {
      public final String text;
      public final boolean container;

      public Button(String text2, boolean container2) {
         this.text = text2;
         this.container = container2;
      }

      public final String getText() {
         return this.text;
      }

      public final boolean isContainer() {
         return this.container;
      }

      @Override
      public String toString() {
         return "Button(text=" + this.text + ", container=" + this.container + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.text.hashCode();
         return idx * 31 + Boolean.hashCode(this.container);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof InventoryDumperFeature.Button)) {
            return false;
         } else {
            InventoryDumperFeature.Button button = (InventoryDumperFeature.Button)other;
            return (Objects.equals(this.text, button.text)) && (this.container == button.container);
         }
      }
   }
}
