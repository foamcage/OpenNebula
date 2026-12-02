package zip.nebula.client.feature.misc;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.skills.AlchemyModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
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
    private static final long LOOKUP_CACHE_TTL_MS = 150L;
    private static final int ACTION_TIMEOUT_MS = 250;
    private static final float LOOK_DOWN_PITCH_THRESHOLD = 80.0F;
    private static final float LOOK_DOWN_TARGET_PITCH = 85.0F;
    private static final float LOOK_DOWN_AIM_TOLERANCE = 3.0F;
    private static final double LOOK_DOWN_AIM_SPEED = 0.7;

    public static final BottleFillerFeature INSTANCE = new BottleFillerFeature();
    public static final boolean ACTIVE = false;
    public static final boolean CURRENT_ACTIVE = false;
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final KeybindSetting toggleBottleFillerSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Bottle Filler",
        "Assign a key to toggle the Bottle Filler macro",
        (Function1) boolVal -> BottleFillerFeature.handleBottleFiller((Boolean) boolVal),
        null,
        null,
        48,
        null
    );
    public static final Cache<Integer, Unit> lookupCache = Caffeine.newBuilder()
        .expireAfterWrite(LOOKUP_CACHE_TTL_MS, TimeUnit.MILLISECONDS)
        .build();
    public static BottleFillerFeature.FillerState fillerState = BottleFillerFeature.FillerState.None;
    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(ACTION_TIMEOUT_MS, DurationUnit.MILLISECONDS)
    );

    public BottleFillerFeature() {
        super("Bottle Filler", AlchemyModule.INSTANCE, null, 0L, 12, null);
    }

    @Override
    public boolean shouldAllowMovementKeys() {
        return ACTIVE;
    }

    public static final Unit handleBottleFiller(boolean pressed) {
        if (pressed) {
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
    public final void onStart(ClientTickEvent.Start start) {
        if (this.isPaused()
            || MinecraftAccessor.getLevel() == null
            || MinecraftAccessor.getPlayer() == null
            || !CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)
            || HotbarSwapManager.INSTANCE.isState()) {
            return;
        }

        switch (fillerState) {
            case None -> this.tickNoneState();
            case FillInventory -> this.tickFillInventoryState();
            case OpenInventory -> this.tickOpenInventoryState();
            case DropFromInventory -> this.tickDropFromInventoryState();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void tickNoneState() {
        if (RotationController.INSTANCE.isRunning()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player.getXRot() < LOOK_DOWN_PITCH_THRESHOLD) {
            ViewAim downAim = new ViewAim(
                new Rotation(Rotation.COMPANION.getRotationSecondary().getYaw(), LOOK_DOWN_TARGET_PITCH),
                LOOK_DOWN_AIM_TOLERANCE
            );
            AimSettings settings = new AimSettings(
                LOOK_DOWN_AIM_SPEED,
                false,
                false,
                null,
                null,
                BottleFillerFeature::updateBottleFiller,
                26,
                null
            );
            RotationController.invokeWithDefaults(RotationController.INSTANCE, downAim, settings, false, 4, null);
            return;
        }
        fillerState = BottleFillerFeature.FillerState.FillInventory;
    }

    private void tickFillInventoryState() {
        if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyShift);
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
            fillerState = BottleFillerFeature.FillerState.OpenInventory;
            timeoutTimer.reset();
            return;
        }

        LocalPlayer player = MinecraftAccessor.getPlayer();
        int selectedSlot = player.getInventory().getSelectedSlot();
        ItemStack heldItem = player.getInventory().getItem(selectedSlot);
        if (heldItem.isEmpty() || !heldItem.getHoverName().getString().contains("Glass Bottle")) {
            Integer bottleSlot = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(new String[] {"Glass Bottle"});
            if (bottleSlot == null) {
                NebulaChatLogger.processTextSecondary(
                    this.getMacroName(),
                    "You have no Glass Bottles in your hotbar! Disabling."
                );
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
                return;
            }
            if (selectedSlot != bottleSlot) {
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, bottleSlot, false, null, 6, null);
                return;
            }
        }

        if (!player.isShiftKeyDown()) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyShift);
            timeoutTimer.reset();
            return;
        }
        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
    }

    private void tickOpenInventoryState() {
        Screen currentScreen = MinecraftAccessor.getInstance().gui.screen();
        if (currentScreen != null && !(currentScreen instanceof InventoryScreen)) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            timeoutTimer.reset();
            return;
        }
        if (currentScreen == null) {
            InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyInventory);
            timeoutTimer.reset();
            return;
        }
        fillerState = BottleFillerFeature.FillerState.DropFromInventory;
    }

    private void tickDropFromInventoryState() {
        for (Slot slot : MinecraftAccessor.getPlayer().containerMenu.slots) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()
                && lookupCache.getIfPresent(slot.index) == null
                && stack.getHoverName().getString().contains("Water Bottle")) {
                SkyBlockMenuHelper.INSTANCE.updateCountAlt(slot.index, ClickAction.PRIMARY, ContainerInput.THROW);
                lookupCache.put(slot.index, Unit.INSTANCE);
                timeoutTimer.reset();
                return;
            }
        }
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        fillerState = BottleFillerFeature.FillerState.None;
        timeoutTimer.reset();
    }

    @Override
    public void onDisable() {
        this.clearRuntimeState();
    }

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

    @Override
    public boolean onEnable() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.PRIVATE_ISLAND) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You must be on your Private Island!");
            return false;
        }
        if (SkyBlockMenuHelper.INSTANCE.resolveCountExtra(new String[] {"Glass Bottle"}) == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need Glass Bottle in your hotbar!");
            return false;
        }
        if (!MinecraftAccessor.getPlayer().isInWater()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need to stand in the water!");
            return false;
        }
        return true;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    public enum FillerState {
        None,
        FillInventory,
        OpenInventory,
        DropFromInventory;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
