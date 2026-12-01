package zip.nebula.client.feature.misc;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.List;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.reflect.KClass;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.AlchemyModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BottleFillerFeature extends MacroBase implements FeatureBase {
   public static final BottleFillerFeature INSTANCE = new BottleFillerFeature();
   public static final boolean ACTIVE = false;
   public static final boolean CURRENT_ACTIVE = false;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleBottleFillerSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputController.INSTANCE.getKeyFromCode(-1),
      "Toggle Bottle Filler",
      "Assign a key to toggle the Bottle Filler macro",
      ((kotlin.jvm.functions.Function1) boolVal -> BottleFillerFeature.handleBottleFiller(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      48,
      null
   );
   public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(150L, TimeUnit.MILLISECONDS).build();
   public static BottleFillerFeature.FillerState fillerState = BottleFillerFeature.FillerState.None;
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));

   @Override
   public boolean shouldAllowMovementKeys() {
      return ACTIVE;
   }

   public static final Unit handleBottleFiller(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   @Override
   public void onFullPause() {
      this.clearRuntimeState();
   }

   @Override
   public void resetTransientState() {
      fillerState = BottleFillerFeature.FillerState.None;
      lookupCache.invalidateAll();
      this.clearRuntimeState();
   }

   public static final void updateBottleFiller() {
      if (fillerState == BottleFillerFeature.FillerState.None) {
         fillerState = BottleFillerFeature.FillerState.FillInventory;
      }
   }


   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!this.isPaused()
         && MinecraftAccessor.getLevel() != null
         && MinecraftAccessor.getPlayer() != null
         && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)
         && !HotbarSwapManager.INSTANCE.isState()) {
         switch (fillerState) {
            case None:
               if (RotationController.INSTANCE.isRunning()) {
                  return;
               }

               if (MinecraftAccessor.getPlayer().getXRot() < 80.0F) {
                  RotationController.invokeWithDefaults(
                     RotationController.INSTANCE,
                     new ViewAim(new Rotation(Rotation.COMPANION.getRotationSecondary().getYaw(), 85.0F), 3.0F),
                     new AimSettings(0.7, false, false, null, null, ((Runnable) BottleFillerFeature::updateBottleFiller), 26, null),
                     false,
                     4,
                     null
                  );
                  return;
               }

               fillerState = BottleFillerFeature.FillerState.FillInventory;
               break;
            case FillInventory:
               if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
                  InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyShift);
                  InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
                  fillerState = BottleFillerFeature.FillerState.OpenInventory;
                  timeoutTimer.reset();
                  return;
               }

               ItemStack itemStack = MinecraftAccessor.getPlayer()
                  .getInventory()
                  .getItem(MinecraftAccessor.getPlayer().getInventory().getSelectedSlot());
               if (itemStack.isEmpty() || !itemStack.getHoverName().getString().contains("Glass Bottle")) {
                  String[] strs = new String[]{"Glass Bottle"};
                  Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
                  if (intVal == null) {
                     NebulaChatLogger.processTextSecondary(this.getMacroName(), "You have no Glass Bottles in your hotbar! Disabling.");
                     MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
                     return;
                  }

                  int idx = intVal;
                  if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
                     HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
                     return;
                  }
               }

               if (!MinecraftAccessor.getPlayer().isShiftKeyDown()) {
                  InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyShift);
                  timeoutTimer.reset();
                  return;
               }

               InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
               break;
            case OpenInventory:
               if (MinecraftAccessor.getInstance().gui.screen() != null && !(MinecraftAccessor.getInstance().gui.screen() instanceof InventoryScreen)
                  )
                {
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                  timeoutTimer.reset();
                  return;
               }

               if (MinecraftAccessor.getInstance().gui.screen() == null) {
                  InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyInventory);
                  timeoutTimer.reset();
                  return;
               }

               fillerState = BottleFillerFeature.FillerState.DropFromInventory;
               break;
            case DropFromInventory:
               for (Slot slot : MinecraftAccessor.getPlayer().containerMenu.slots) {
                  ItemStack itemStack2 = slot.getItem();
                  if (!itemStack2.isEmpty()
                     && lookupCache.getIfPresent(slot.index) == null
                     && itemStack2.getHoverName().getString().contains("Water Bottle")) {
                     SkyBlockMenuHelper.INSTANCE.updateCountAlt(slot.index, ClickAction.PRIMARY, ContainerInput.THROW);
                     lookupCache.put(slot.index, Unit.INSTANCE);
                     timeoutTimer.reset();
                     return;
                  }
               }

               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
               fillerState = BottleFillerFeature.FillerState.None;
               timeoutTimer.reset();
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf91330} ({@code Java_zip_nebula_client_IIllIIIIllIllIlllIIlIlllIIllIlllIIIlllIllllIlIlIIIlIIllIIlIIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIllIIIIllIllIlllIIlIlllIIllIlllIIIlllIllllIlIlIIIlIIllIIlIIIlIl}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   @Override
   public void clearRuntimeState() {
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyShift);
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
      RotationController.INSTANCE.stopTask();
   }

   @Override
   public boolean shouldReturnBack() {
      return CURRENT_ACTIVE;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleBottleFillerSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf91330} ({@code Java_zip_nebula_client_IIllIIIIllIllIlllIIlIlllIIllIlllIIIlllIllllIlIlIIIlIIllIIlIIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIllIIIIllIllIlllIIlIlllIIllIlllIIIlllIllllIlIlIIIlIIllIIlIIIlIl}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();


   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   public BottleFillerFeature() {
      super("Bottle Filler", AlchemyModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf91330}
    * JNI Export: {@code Java_zip_nebula_client_IIllIIIIllIllIlllIIlIlllIIllIlllIIIlllIllllIlIlIIIlIIllIIlIIIlIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIllIIIIllIllIlllIIlIlllIIllIlllIIIlllIllllIlIlIIIlIIllIIlIIIlIl}
    */
   private static native void $obliqa();


   

   public static enum FillerState {
      None,
      FillInventory,
      OpenInventory,
      DropFromInventory;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
