package zip.nebula.client.feature.inventoryqol.custom;

import androidx.compose.runtime.FloatState;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Shape;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;
import zip.nebula.client.config.ClientGeneralSettings;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
import zip.nebula.client.mixins.gui.MixinAbstractRecipeBookScreen;
import zip.nebula.client.mixins.input.MixinKeyMapping;
import zip.nebula.client.mixins.gui.MixinSlot;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.skyblock.item.ItemRarity;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.pet.PetMenuParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.runtime.ContainerComposeOverlay;
import zip.nebula.client.ui.compose.runtime.ContainerOverlayRegistry;
import zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.inventoryqol.wardrobe.HotbarLayout;
import zip.nebula.client.feature.inventoryqol.wardrobe.HotbarSkinOverlayView;
import zip.nebula.client.feature.inventoryqol.wardrobe.InventorySkinOverlayView;
import zip.nebula.client.feature.inventoryqol.wardrobe.SkinCell;
import zip.nebula.client.feature.inventoryqol.wardrobe.SkinLabel;
import zip.nebula.client.feature.inventoryqol.wardrobe.SkinLayout;
import zip.nebula.client.feature.inventoryqol.wardrobe.WornEquipmentTracker;
public final class CustomInventoryFeature implements FeatureBase {

    public static final CustomInventoryFeature INSTANCE = new CustomInventoryFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory customInventoryCategory = ConfigManager.getOrCreateCategoryWithDefaults(InventoryQolModule.INSTANCE.getConfigManager(), "Custom Inventory", null, 2, null);

    public static final ToggleSetting inventorySetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Custom Player Inventory", "Nebula's style for your inventory (E).", null, null, 24, null);

    public static final ToggleSetting equipmentPreviewSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Equipment Preview", "Shows your necklace, cloak, belt and gloves beside the player model in SkyBlock.", ((kotlin.jvm.functions.Function0) CustomInventoryFeature::isInactiveFallback), null, 16, null);

    public static final ToggleSetting chestsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Custom Chests", "Nebula's style for chest menus, which are nearly all of Hypixel's menus.", null, null, 24, null);

    public static final ToggleSetting menusSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Custom Menu Inventory", "Nebula's style for the inventory under Nebula's own menus, such as the Wardrobe.", null, null, 24, null);

    public static final ToggleSetting clickAnimationSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Click Animation", "A small ring pulses around a slot when you click it to move an item.", null, null, 24, null);

    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(false);

    public static final MutableFloatState progressState = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.22F);

    public static final MutableIntState countState = SnapshotIntStateKt.mutableIntStateOf(4);

    public static final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(false);

    public static final MutableFloatState progressStatePrimary = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.55F);

    public static final ToggleSetting blurBackgroundSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Blur Background", "Nebula's menus and inventory show a blur of what's behind them through a slightly see-through background.", null, ((kotlin.jvm.functions.Function1) boolVal -> CustomInventoryFeature.onEnabledPrimary(((java.lang.Boolean) boolVal).booleanValue())), 8, null);

    public static final SliderSetting backgroundOpacitySetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 55, "Background Opacity", "How opaque the background is over the blur.", 10, 100, 0, null, ((kotlin.jvm.functions.Function0) CustomInventoryFeature::isInactivePrimary), ((kotlin.jvm.functions.Function1) number -> CustomInventoryFeature.onNumberPrimary((java.lang.Number) number)), 96, null);

    public static final ToggleSetting hotbarSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Custom Hotbar", "Nebula's style for the hotbar.", null, null, 24, null);

    public static final SliderSetting hotbarOpacitySetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 85, "Hotbar Opacity", "How opaque the hotbar's plate is over the world.", 0, 100, 0, null, ((kotlin.jvm.functions.Function0) CustomInventoryFeature::isInactiveAux), null, 352, null);

    public static final ToggleSetting hotbarBlurSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Hotbar Blur", "Blurs the world behind the hotbar's plate.", ((kotlin.jvm.functions.Function0) CustomInventoryFeature::isInactive), null, 16, null);

    public static final ToggleSetting hotbarNumbersSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Hotbar Slot Numbers", "Shows each slot's key in a corner of its cell.", ((kotlin.jvm.functions.Function0) CustomInventoryFeature::isInactiveNext), null, 16, null);

    public static final ToggleSetting rarityTintSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Rarity Tint", "Tints the slots of SkyBlock items with their rarity color.", null, ((kotlin.jvm.functions.Function1) boolVal -> CustomInventoryFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())), 8, null);

    public static final SliderSetting rarityTintOpacitySetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 22, "Rarity Tint Opacity", "How strong the rarity color is.", 5, 60, 0, null, ((kotlin.jvm.functions.Function0) CustomInventoryFeature::isInactiveExtra), ((kotlin.jvm.functions.Function1) number -> CustomInventoryFeature.onNumber((java.lang.Number) number)), 96, null);

    public static final SliderSetting rarityTintRoundnessSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 4, "Rarity Tint Roundness", "How round the tint's corners are, 0 is square.", 0, 9, 0, null, ((kotlin.jvm.functions.Function0) CustomInventoryFeature::isInactiveSecondary), ((kotlin.jvm.functions.Function1) number -> CustomInventoryFeature.onNumberSecondary((java.lang.Number) number)), 96, null);

    public static final Identifier RESOURCE_ID = Identifier.withDefaultNamespace("hud/hotbar");

    public static final Set itemSet;

    public static final List items;

    public static final IdentityHashMap identityHashMap = new IdentityHashMap();

    public static final IdentityHashMap identityHashMapPrimary = new IdentityHashMap();

    @JvmStatic
    public static final void processInventoryScreen(InventoryScreen inventoryScreen) {
        INSTANCE.applyInventoryScreen(inventoryScreen);
        if (computeInventoryOption(inventoryScreen) != null) {
            RecipeBookComponent recipeBookComponent = ((MixinAbstractRecipeBookScreen) inventoryScreen).nebulaClient$getRecipeBookComponent();
            AbstractContainerScreenAccessor abstractContainerScreenAccessor = (AbstractContainerScreenAccessor) inventoryScreen;
            int idx = abstractContainerScreenAccessor.nebulaClient$getLeftPos() + 104;
            for (GuiEventListener child : inventoryScreen.children()) {
                if (child instanceof ImageButton && ((ImageButton) child).getWidth() == 20 && ((ImageButton) child).getHeight() == 18 && ((ImageButton) child).getX() == idx && ((ImageButton) child).getY() == inventoryScreen.height / 2 - 22) {
                    ((ImageButton) child).visible = false;
                    ((ImageButton) child).active = false;
                }
            }
            if (recipeBookComponent.isVisible()) {
                recipeBookComponent.toggleVisibility();
                abstractContainerScreenAccessor.nebulaClient$setLeftPos(recipeBookComponent.updateScreenPosition(inventoryScreen.width, abstractContainerScreenAccessor.nebulaClient$getImageWidth()));
            }
        }
    }

    @JvmStatic
    public static final CustomInventoryFeature.InventoryOption computeInventoryOption(AbstractContainerScreen abstractContainerScreen) {
        return INSTANCE.hasRequiredRole() ? null : (abstractContainerScreen instanceof InventoryScreen ? (INSTANCE.getInventory() ? CustomInventoryFeature.InventoryOption.INVENTORY : null) : (abstractContainerScreen instanceof ContainerScreen ? (ContainerOverlayRegistry.findActiveOverlay(abstractContainerScreen) != null ? (INSTANCE.getMenus() ? CustomInventoryFeature.InventoryOption.MENU : null) : (INSTANCE.getChests() ? CustomInventoryFeature.InventoryOption.CHEST : null)) : null));
    }

    @JvmStatic
    public static final boolean matchesAbstractContainerScreen(AbstractContainerScreen abstractContainerScreen, GuiGraphicsExtractor graphics, int idx, int offset) {
        int index = 0;
        CustomInventoryFeature.InventoryOption inventoryOption = computeInventoryOption(abstractContainerScreen);
        if (inventoryOption == null) {
            return false;
        } else {
            CustomInventoryFeature.InventoryOption inventoryOption2 = inventoryOption;
            if (abstractContainerScreen instanceof InventoryScreen) {
                INSTANCE.applyInventoryScreen((InventoryScreen) abstractContainerScreen);
            }
            AbstractContainerScreenAccessor abstractContainerScreenAccessor = (AbstractContainerScreenAccessor) abstractContainerScreen;
            int index2 = abstractContainerScreenAccessor.nebulaClient$getLeftPos();
            int index3 = abstractContainerScreenAccessor.nebulaClient$getTopPos();
            int index4 = abstractContainerScreenAccessor.nebulaClient$getImageWidth();
            int index5 = abstractContainerScreenAccessor.nebulaClient$getImageHeight();
            int index6 = inventoryOption2 == CustomInventoryFeature.InventoryOption.MENU ? ContainerComposeOverlay.COMPANION.getInventoryDividerY(abstractContainerScreen) : index3;
            ArrayList list = new ArrayList(abstractContainerScreen.getMenu().slots.size());
            Iterator it = abstractContainerScreen.getMenu().slots.iterator();
            int index7 = 0;
            while (it.hasNext()) {
                int index8 = index7++;
                Slot slot = (Slot) it.next();
                if (slot.isActive()) {
                    boolean flag = slot.container instanceof Inventory;
                    if (inventoryOption2 != CustomInventoryFeature.InventoryOption.MENU || flag) {
                        CustomInventoryFeature.EnabledHolder enabledHolder = INSTANCE.computeEnabledHolder(slot.getItem());
                        if (inventoryOption2 != CustomInventoryFeature.InventoryOption.CHEST || flag || !enabledHolder.isEnabled()) {
                            list.add(new SkinCell(index8, slot.x - 1, slot.y - 1 + index3 - index6, INSTANCE.isUiState() ? enabledHolder.getCount() : 0));
                        }
                    }
                }
            }
            boolean matched = INSTANCE.canHandleAbstractContainerScreen(abstractContainerScreen);
            if (matched) {
                for (int i = 0; i < 4; i++) {
                    label118: {
                        ItemStack stack = WornEquipmentTracker.INSTANCE.resolveItemStackForCount(i);
                        if (stack != null) {
                            ItemStack stack2 = stack;
                            ItemStack stack3 = INSTANCE.isUiState() && !stack2.isEmpty() ? stack2 : null;
                            if (stack3 != null) {
                                ItemStack stack4 = stack3;
                                index = INSTANCE.computeEnabledHolder(stack4).getCount();
                                break label118;
                            }
                        }
                        index = 0;
                    }
                    int index9 = index;
                    list.add(new SkinCell(1000 + i, 76, INSTANCE.transformCount(i) - 1, index9));
                }
            }
            List list2 = switch(inventoryOption2) {
                case INVENTORY ->
                    CollectionsKt.listOf(new SkinLabel(abstractContainerScreenAccessor.nebulaClient$getTitleLabelX(), abstractContainerScreenAccessor.nebulaClient$getTitleLabelY() + 1, INSTANCE.resolveItemsForComponent(abstractContainerScreen.getTitle())));
                case CHEST ->
                    {
                        SkinLabel[] skinLabels = new SkinLabel[] { new SkinLabel(abstractContainerScreenAccessor.nebulaClient$getTitleLabelX(), abstractContainerScreenAccessor.nebulaClient$getTitleLabelY(), INSTANCE.resolveItemsForComponent(abstractContainerScreen.getTitle())), new SkinLabel(abstractContainerScreenAccessor.nebulaClient$getInventoryLabelX(), abstractContainerScreenAccessor.nebulaClient$getInventoryLabelY(), INSTANCE.resolveItemsForComponent(abstractContainerScreenAccessor.nebulaClient$getPlayerInventoryTitle())) };
                        yield CollectionsKt.listOf(skinLabels);
                    }
                case MENU ->
                    CollectionsKt.listOf(new SkinLabel(abstractContainerScreenAccessor.nebulaClient$getInventoryLabelX(), abstractContainerScreenAccessor.nebulaClient$getInventoryLabelY() + index3 - index6, INSTANCE.resolveItemsForComponent(abstractContainerScreenAccessor.nebulaClient$getPlayerInventoryTitle())));
                default ->
                    throw new NoWhenBranchMatchedException();
            };
            SkinLayout skinLayout = new SkinLayout(index4, index3 + index5 - index6, list, list2, inventoryOption2 == CustomInventoryFeature.InventoryOption.INVENTORY);
            AbstractContainerMenu menu = abstractContainerScreen.getMenu();
            int index10 = matched ? INSTANCE.computeCount(abstractContainerScreen, (double) idx, (double) offset) : -1;
            Slot slot2 = abstractContainerScreenAccessor.nebulaClient$getHoveredSlot();
            int index11;
            if (slot2 != null) {
                Slot slot3 = slot2;
                index11 = menu.slots.indexOf(slot3);
            } else {
                index11 = index10 >= 0 ? 1000 + index10 : -1;
            }
            int index12 = index11;
            Set set;
            if (abstractContainerScreenAccessor.nebulaClient$isQuickCrafting()) {
                Iterable iterable = abstractContainerScreenAccessor.nebulaClient$getQuickCraftSlots();
                Collection set2 = new HashSet();
                for (Object item : iterable) {
                    Slot slot4 = (Slot) item;
                    set2.add(slot4.index);
                }
                set = (Set) set2;
            } else {
                set = SetsKt.emptySet();
            }
            Set set3 = set;
            InventorySkinOverlayView.INSTANCE.applyGuiGraphicsExtractor(graphics, inventoryOption2, index2, index6, skinLayout, index12, set3);
            return true;
        }
    }

    @JvmStatic
    public static final void processAbstractContainerScreen(AbstractContainerScreen abstractContainerScreen, GuiGraphicsExtractor graphics, int idx, int offset) {
        if (INSTANCE.canHandleAbstractContainerScreen(abstractContainerScreen) && abstractContainerScreen.getMenu().getCarried().isEmpty()) {
            int index = INSTANCE.computeCount(abstractContainerScreen, (double) idx, (double) offset);
            if (index >= 0) {
                ItemStack stack = WornEquipmentTracker.INSTANCE.resolveItemStackForCount(index);
                if (stack != null && !stack.isEmpty()) {
                    graphics.setTooltipForNextFrame(MinecraftAccessor.getInstance().font, stack, idx, offset);
                } else {
                    MutableComponent[] mutableComponents = new MutableComponent[] { Component.literal((String) items.get(index)), Component.literal(stack == null ? "Not seen yet, open /equipment once to show it." : "Nothing equipped.").withStyle(ChatFormatting.GRAY), Component.literal("Click to open /equipment").withStyle(ChatFormatting.DARK_GRAY) };
                    List list = CollectionsKt.listOf(mutableComponents);
                    graphics.setComponentTooltipForNextFrame(MinecraftAccessor.getInstance().font, list, idx, offset);
                }
            }
        }
    }

    @JvmStatic
    public static final boolean matchesAbstractContainerScreen(AbstractContainerScreen abstractContainerScreen, Slot slot) {
        return !(slot.container instanceof Inventory) && computeInventoryOption(abstractContainerScreen) == CustomInventoryFeature.InventoryOption.CHEST && INSTANCE.computeEnabledHolder(slot.getItem()).isEnabled();
    }

    @JvmStatic
    public static final void processAbstractContainerScreen(AbstractContainerScreen abstractContainerScreen, GuiGraphicsExtractor graphics) {
        if (INSTANCE.canHandleAbstractContainerScreen(abstractContainerScreen)) {
            int idx = ((AbstractContainerScreenAccessor) abstractContainerScreen).nebulaClient$getImageWidth();
            for (int i = 0; i < 4; i++) {
                ItemStack stack = WornEquipmentTracker.INSTANCE.resolveItemStackForCount(i);
                if (stack != null) {
                    ItemStack stack2 = stack;
                    stack = !stack2.isEmpty() ? stack2 : null;
                    if (stack != null) {
                        ItemStack stack3 = stack;
                        int index = INSTANCE.transformCount(i);
                        graphics.item(stack3, 77, index, 77 + index * idx);
                        graphics.itemDecorations(MinecraftAccessor.getInstance().font, stack3, 77, index);
                    }
                }
            }
        }
    }

    @JvmStatic
    public static final void processAbstractContainerScreenAlt(AbstractContainerScreen abstractContainerScreen, Slot slot, int idx, ContainerInput containerInput) {
        if (INSTANCE.getClickAnimation() && slot != null) {
            CustomInventoryFeature.InventoryOption inventoryOption = computeInventoryOption(abstractContainerScreen);
            if (inventoryOption != null) {
                CustomInventoryFeature.InventoryOption inventoryOption2 = inventoryOption;
                if ((inventoryOption2 != CustomInventoryFeature.InventoryOption.MENU || slot.container instanceof Inventory) && !matchesAbstractContainerScreen(abstractContainerScreen, slot)) {
                    if (INSTANCE.canHandleContainerInput(containerInput, idx, slot.hasItem(), !abstractContainerScreen.getMenu().getCarried().isEmpty())) {
                        InventorySkinOverlayView.INSTANCE.applyTimestampHolder(inventoryOption2, slot.index);
                    }
                }
            }
        }
    }

    private boolean getClickAnimation() {
        return (Boolean) clickAnimationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private int computeCount(AbstractContainerScreen abstractContainerScreen, double doubleVal, double doubleVal2) {
        AbstractContainerScreenAccessor abstractContainerScreenAccessor = (AbstractContainerScreenAccessor) abstractContainerScreen;
        double value = doubleVal - (double) abstractContainerScreenAccessor.nebulaClient$getLeftPos() - (double) 77;
        double value2 = doubleVal2 - (double) abstractContainerScreenAccessor.nebulaClient$getTopPos() - (double) 8;
        if (!(value < -1.0) && !(value >= 17.0) && !(value2 < -1.0)) {
            int idx = (int) ((value2 + (double) 1) / (double) 18);
            return idx < 4 ? idx : -1;
        } else {
            return -1;
        }
    }

    public static final boolean isInactive() {
        return !INSTANCE.getHotbar();
    }

    private void setProgressState(float floatVal) {
        MutableFloatState floatState = progressState;
        floatState.setFloatValue(floatVal);
    }

    private String resolveLabelForKeyMapping(KeyMapping keyMapping) {
        Key key = ((MixinKeyMapping) keyMapping).getKey();
        return key.getType() == Type.MOUSE ? "M" + (key.getValue() + 1) : keyMapping.getTranslatedKeyMessage().getString();
    }

    private boolean getHotbar() {
        return (Boolean) hotbarSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private boolean getRarityTint() {
        return (Boolean) rarityTintSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public static final Unit onNumber(Number number) {
        INSTANCE.setProgressState(number.floatValue() / 100.0F);
        return Unit.INSTANCE;
    }

    private float getProgressStatePrimary() {
        FloatState floatState = progressStatePrimary;
        return floatState.getFloatValue();
    }

    public static boolean matchesAbstractContainerScreen(AbstractContainerScreen abstractContainerScreen, GuiGraphicsExtractor graphics, int idx, int index, int offset, Object obj) {
        if ((offset & 4) != 0) {
            idx = Integer.MIN_VALUE;
        }
        if ((offset & 8) != 0) {
            index = Integer.MIN_VALUE;
        }
        return matchesAbstractContainerScreen(abstractContainerScreen, graphics, idx, index);
    }

    private void setCountState(int idx) {
        MutableIntState intState = countState;
        intState.setIntValue(idx);
    }

    private boolean getEquipmentPreview() {
        return (Boolean) equipmentPreviewSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private Number getHotbarOpacity() {
        return (Number) hotbarOpacitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public final float getRatio() {
        return this.getProgressStatePrimary();
    }

    public final boolean canHandleContainerInput(ContainerInput containerInput, int idx, boolean flag, boolean flag2) {
        return switch(containerInput) {
            case PICKUP, QUICK_CRAFT ->
                flag || flag2;
            case QUICK_MOVE ->
                flag;
            case PICKUP_ALL ->
                flag2;
            case SWAP ->
                {
                    if (!flag) {
                        boolean matched;
                        label40: {
                            LocalPlayer player = MinecraftAccessor.getInstance().player;
                            if (player != null) {
                                Inventory inventory = player.getInventory();
                                if (inventory != null) {
                                    ItemStack itemStack = inventory.getItem(idx);
                                    if (itemStack != null) {
                                        matched = !itemStack.isEmpty();
                                        break label40;
                                    }
                                }
                            }
                            matched = false;
                        }
                        if (!matched) {
                            yield false;
                        }
                    }
                    yield true;
                }
            default ->
                false;
        };
    }

    private boolean getMenus() {
        return (Boolean) menusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private boolean getBlurBackground() {
        return (Boolean) blurBackgroundSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public final boolean isReady() {
        return this.getClickAnimation() && !this.hasRequiredRole();
    }

    public static final Unit onNumberPrimary(Number number) {
        INSTANCE.setProgressStatePrimary(number.floatValue() / 100.0F);
        return Unit.INSTANCE;
    }

    public static final Unit onNumberSecondary(Number number) {
        INSTANCE.setCountState(number.intValue());
        return Unit.INSTANCE;
    }

    private int transformCount(int idx) {
        return 8 + idx * 18;
    }

    public static final boolean isInactivePrimary() {
        return !INSTANCE.getBlurBackground();
    }

    public static final Unit onEnabled(boolean flag) {
        INSTANCE.setUiState(flag);
        return Unit.INSTANCE;
    }

    private int resolveCountForItemStack(ItemStack stack) {
        if (PetMenuParser.INSTANCE.parsePetHeader(stack) != null) {
            Integer intVal = PetMenuParser.INSTANCE.extractItemPetColor(stack);
            if (intVal != null) {
                int idx = intVal.intValue();
                return 0xFF000000 | idx;
            }
        }
        String str = SkyBlockItemUtils.resolveText(stack);
        if (!stack.isEmpty() && str.length() != 0) {
            ItemRarity itemRarity = SkyBlockItemUtils.resolveCommon(stack);
            ItemRarity itemRarity2 = itemRarity != ItemRarity.UNKNOWN ? itemRarity : null;
            if ((itemRarity != ItemRarity.UNKNOWN ? itemRarity : null) == null) {
                itemRarity2 = this.resolveItemRarityForLabel(str);
            }
            return (int) (switch(itemRarity2) {
                case COMMON ->
                    4294967295L;
                case UNCOMMON ->
                    4283826005L;
                case RARE ->
                    4283782655L;
                case EPIC ->
                    4289331370L;
                case LEGENDARY ->
                    4294945280L;
                case MYTHIC ->
                    4294923775L;
                case DIVINE ->
                    4283826175L;
                case SPECIAL, VERY_SPECIAL ->
                    4294923605L;
                case SUPREME, ULTIMATE ->
                    4289331200L;
                case UNKNOWN ->
                    0L;
                default ->
                    throw new NoWhenBranchMatchedException();
            });
        } else {
            return 0;
        }
    }


    public static final boolean isInactiveSecondary() {
        return !INSTANCE.getRarityTint();
    }

    public static final boolean isInactiveFallback() {
        return !INSTANCE.getInventory();
    }

    private boolean getHotbarNumbers() {
        return (Boolean) hotbarNumbersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public final long resolveTimestampForCount(int idx) {
        return ComposeGraphics.colorWithAlpha(ColorKt.Color(idx), this.getProgressState());
    }




    public final int resolveCountForItemStackPrimary(ItemStack stack) {
        return this.isUiState() && !this.hasRequiredRole() && !stack.isEmpty() ? this.computeEnabledHolder(stack).getCount() : 0;
    }

    public static final boolean isInactiveExtra() {
        return !INSTANCE.getRarityTint();
    }

    public static final Unit onEnabledPrimary(boolean flag) {
        INSTANCE.setUiStatePrimary(flag);
        return Unit.INSTANCE;
    }

    @JvmStatic
    public static final boolean matchesGuiGraphicsExtractor(GuiGraphicsExtractor graphics, Identifier identifier) {
        if (!INSTANCE.getHotbar() || INSTANCE.hasRequiredRole()) {
            return false;
        } else if (itemSet.contains(identifier)) {
            return true;
        } else if (!Objects.equals(identifier, RESOURCE_ID)) {
            return false;
        } else {
            Entity cameraEntity = MinecraftAccessor.getInstance().getCameraEntity();
            Player player = cameraEntity instanceof Player ? (Player) cameraEntity : null;
            if (!(cameraEntity instanceof Player)) {
                LocalPlayer player2 = MinecraftAccessor.getInstance().player;
                if (player2 == null) {
                    return false;
                }
                player = player2;
            }
            Player player3 = player;
            Inventory inventory = player3.getInventory();
            ItemStack offhandItem = player3.getOffhandItem();
            int selectionSize = Inventory.getSelectionSize();
            ArrayList list = new ArrayList(selectionSize);
            for (int i = 0; i < selectionSize; i++) {
                list.add(INSTANCE.resolveCountForItemStackPrimary(inventory.getItem(i)));
            }
            List list2 = list;
            HotbarLayout.Direction direction = offhandItem.isEmpty() ? null : (player3.getMainArm().getOpposite() == HumanoidArm.LEFT ? HotbarLayout.Direction.LEFT : HotbarLayout.Direction.RIGHT);
            int idx = INSTANCE.resolveCountForItemStackPrimary(offhandItem);
            List list3;
            if (INSTANCE.getHotbarNumbers()) {
                Object[] keyHotbarSlots = MinecraftAccessor.getInstance().options.keyHotbarSlots;
                int index = idx;
                HotbarLayout.Direction direction2 = direction;
                List list4 = list2;
                Object[] objs = keyHotbarSlots;
                Collection list5 = new ArrayList(keyHotbarSlots.length);
                int index2 = 0;
                for (int j = keyHotbarSlots.length; index2 < j; index2++) {
                    Object obj = objs[index2];
                    KeyMapping keyMapping = (KeyMapping) obj;
                    list5.add(INSTANCE.resolveLabelForKeyMapping(keyMapping));
                }
                List list6 = (List) list5;
                list2 = list4;
                direction = direction2;
                idx = index;
                list3 = list6;
            } else {
                list3 = CollectionsKt.emptyList();
            }
            float amount = INSTANCE.getHotbarOpacity().floatValue() / 100.0F;
            boolean flag = INSTANCE.getHotbarBlur() && ClientGeneralSettings.INSTANCE.getEnableBlur();
            float amount2 = amount;
            List list7 = list3;
            int index3 = idx;
            HotbarLayout.Direction direction3 = direction;
            List list8 = list2;
            HotbarLayout hotbarLayout = new HotbarLayout(list8, direction3, index3, list7, amount2, flag);
            HotbarSkinOverlayView.INSTANCE.applyGuiGraphicsExtractor(graphics, hotbarLayout, inventory.getSelectedSlot());
            return true;
        }
    }

    @JvmStatic
    public static final int getCount() {
        return INSTANCE.getHotbar() && !INSTANCE.hasRequiredRole() ? 1 : 0;
    }

    private void setProgressStatePrimary(float floatVal) {
        MutableFloatState floatState = progressStatePrimary;
        floatState.setFloatValue(floatVal);
    }

    public final float getRatioPrimary() {
        int countState2 = this.getCountState();
        return ComposeUnits.dp((float) countState2);
    }

    public final boolean isReadyPrimary() {
        return this.isUiStatePrimary() && ClientGeneralSettings.INSTANCE.getEnableBlur() && !this.hasRequiredRole();
    }

    private float getProgressState() {
        FloatState floatState = progressState;
        return floatState.getFloatValue();
    }

    public static final boolean isInactiveAux() {
        return !INSTANCE.getHotbar();
    }

    private List resolveItemsForComponent(Component component) {
        List list = (List) identityHashMapPrimary.get(component);
        if (list != null) {
            return list;
        } else {
            if (identityHashMapPrimary.size() > 64) {
                identityHashMapPrimary.clear();
            }
            list = MinecraftTextRenderer.parseComponent(component);
            identityHashMapPrimary.put(component, list);
            return list;
        }
    }

    @JvmStatic
    public static final boolean matchesAbstractContainerScreenAlt(AbstractContainerScreen abstractContainerScreen, GuiGraphicsExtractor graphics) {
        return matchesAbstractContainerScreen(abstractContainerScreen, graphics, 0, 0, 12, null);
    }

    private ItemRarity resolveItemRarityForLabel(String str) {
        SkyBlockItemApiClient.INSTANCE.updateActiveSecondary();
        SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveEntries(str);
        if (apiItem != null) {
            Map extraData = apiItem.getExtraData();
            if (extraData != null) {
                JsonElement jsonElem = (JsonElement) extraData.get("tier");
                if (jsonElem != null) {
                    JsonPrimitive jsonPrimitive = JsonElementKt.getJsonPrimitive(jsonElem);
                    if (jsonPrimitive != null) {
                        String contentOrNull = JsonElementKt.getContentOrNull(jsonPrimitive);
                        if (contentOrNull != null) {
                            String text = contentOrNull;
                            return ItemRarity.Companion.resolveItemRarityForLabel(KotlinStdlib.replaceChar(text, '_', ' ', false, 4));
                        }
                    }
                }
            }
        }
        return ItemRarity.UNKNOWN;
    }

    private void setUiState(boolean flag) {
        MutableState state = uiState;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private boolean isUiStatePrimary() {
        State state = uiStatePrimary;
        return (Boolean) state.getValue();
    }

    private void applyInventoryScreen(InventoryScreen inventoryScreen) {
        Slot orNull = (Slot) CollectionsKt.getOrNull(((InventoryMenu) inventoryScreen.getMenu()).slots, 45);
        if (orNull != null) {
            Slot slot = orNull;
            if (slot.container instanceof Inventory && slot.getContainerSlot() == 40) {
                int idx = this.canHandleAbstractContainerScreen(inventoryScreen) ? 98 : 77;
                if (slot.x != idx) {
                    ((MixinSlot) slot).nebulaClient$setX(idx);
                }
            }
        }
    }

    private void setUiStatePrimary(boolean flag) {
        MutableState state = uiStatePrimary;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final boolean isInactiveNext() {
        return !INSTANCE.getHotbar();
    }

    private int getCountState() {
        IntState intState = countState;
        return intState.getIntValue();
    }


    private boolean canHandleAbstractContainerScreen(AbstractContainerScreen abstractContainerScreen) {
        return this.getEquipmentPreview() && abstractContainerScreen instanceof InventoryScreen && computeInventoryOption(abstractContainerScreen) == CustomInventoryFeature.InventoryOption.INVENTORY && SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return customInventoryCategory;
    }











    private boolean getChests() {
        return (Boolean) chestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private CustomInventoryFeature.EnabledHolder computeEnabledHolder(ItemStack stack) {
        CustomInventoryFeature.EnabledHolder enabledHolder = (CustomInventoryFeature.EnabledHolder) identityHashMap.get(stack);
        if (enabledHolder != null) {
            return enabledHolder;
        } else {
            if (identityHashMap.size() > 2048) {
                identityHashMap.clear();
            }
            enabledHolder = new CustomInventoryFeature.EnabledHolder(this.canHandleItemStack(stack), this.resolveCountForItemStack(stack));
            identityHashMap.put(stack, enabledHolder);
            return enabledHolder;
        }
    }

    private boolean isUiState() {
        State state = uiState;
        return (Boolean) state.getValue();
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(CustomInventoryFeature.class, "inventory", "getInventory()Z", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "equipmentPreview", "getEquipmentPreview()Z", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "chests", "getChests()Z", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "menus", "getMenus()Z", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "clickAnimation", "getClickAnimation()Z", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "blurBackground", "getBlurBackground()Z", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "backgroundOpacity", "getBackgroundOpacity()Ljava/lang/Number;", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "hotbar", "getHotbar()Z", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "hotbarOpacity", "getHotbarOpacity()Ljava/lang/Number;", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "hotbarBlur", "getHotbarBlur()Z", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "hotbarNumbers", "getHotbarNumbers()Z", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "rarityTint", "getRarityTint()Z", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "rarityTintOpacity", "getRarityTintOpacity()Ljava/lang/Number;", 0), new PropertyReference1Impl(CustomInventoryFeature.class, "rarityTintRoundness", "getRarityTintRoundness()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        Identifier[] identifiers = new Identifier[] { Identifier.withDefaultNamespace("hud/hotbar_selection"), Identifier.withDefaultNamespace("hud/hotbar_offhand_left"), Identifier.withDefaultNamespace("hud/hotbar_offhand_right") };
        itemSet = SetsKt.setOf(identifiers);
        String[] strs = new String[] { "Necklace", "Cloak", "Belt", "Gloves/Bracelet" };
        items = CollectionsKt.listOf(strs);
    }

    private boolean getInventory() {
        return (Boolean) inventorySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final Shape getShape() {
        return ComposeGraphics.roundedCornerShape(this.getRatioPrimary());
    }

    private boolean canHandleItemStack(ItemStack stack) {
        if (!stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().endsWith("glass_pane")) {
            TooltipDisplay tooltipDisplay = (TooltipDisplay) stack.get(DataComponents.TOOLTIP_DISPLAY);
            return ((tooltipDisplay != null) && (tooltipDisplay.hideTooltip())) || StringsKt.isBlank(stack.getHoverName().getString());
        } else {
            return false;
        }
    }

    private boolean getHotbarBlur() {
        return (Boolean) hotbarBlurSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    @JvmStatic
    public static final boolean matchesAbstractContainerScreenExtra(AbstractContainerScreen abstractContainerScreen, MouseButtonEvent mouseButtonEvent) {
        if (mouseButtonEvent.button() <= 1 && INSTANCE.canHandleAbstractContainerScreen(abstractContainerScreen) && abstractContainerScreen.getMenu().getCarried().isEmpty()) {
            if (INSTANCE.computeCount(abstractContainerScreen, mouseButtonEvent.x(), mouseButtonEvent.y()) < 0) {
                return false;
            } else {
                NebulaChatLogger.valueWithDefaults("/equipment", false, 2, null);
                return true;
            }
        } else {
            return false;
        }
    }


    public static enum InventoryOption {

        INVENTORY, CHEST, MENU;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


        public static EnumEntries getEntries() {
            return ENTRIES;
        }
    }


    public static final class EnabledHolder {

        public final boolean enabled;

        public final int count;

        public final int getCount() {
            return this.count;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public EnabledHolder(boolean enabled2, int count2) {
            this.enabled = enabled2;
            this.count = count2;
        }
    }
}
