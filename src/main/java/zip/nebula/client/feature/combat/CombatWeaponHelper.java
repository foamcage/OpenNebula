package zip.nebula.client.feature.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class CombatWeaponHelper {
    public static final CombatWeaponHelper INSTANCE = new CombatWeaponHelper();
    private static final Set<String> IMPACT_MAGIC_IDS = SetsKt.setOf("YETI_SWORD", "STARRED_YETI_SWORD", "FIRE_VEIL_WAND");

    public final boolean isWeaponReady() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        ItemStack stack = player.getMainHandItem();
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return Objects.equals(stack.getItem(), Items.FISHING_ROD) && SkyBlockItemUtils.resolveText(stack).contains("ROD");
    }

    public final boolean matchesText(String itemId) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ItemStack mainHand = player != null ? player.getMainHandItem() : null;
        String heldId = mainHand != null ? SkyBlockItemUtils.resolveText(mainHand) : null;
        return Objects.equals(heldId, itemId);
    }

    public final boolean canHandleEntry(FishingMacroFeature.FishingGearSlot gearSlot, boolean swapSlot) {
        boolean fishingActive = Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
            && (!FishingMacroFeature.INSTANCE.isPaused() || FishingMacroFeature.INSTANCE.isTravelling());
        if (swapSlot && !fishingActive) {
            return false;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        return switch (gearSlot) {
            case WEAPON -> this.handleWeaponSlot(player, swapSlot);
            case AOTVE -> equipByItemIds(swapSlot, false, player, "Unable to find AOTV/AOTE in the hotbar!", "ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END");
            case ROD -> this.handleFishingRodSlot(player, swapSlot);
            case AXE -> this.handleAxeSlot(player, swapSlot);
            case FLAY -> equipByItemIds(swapSlot, false, player, "Unable to find Flaming Flay/Soul Whip in the hotbar!", "FLAMING_FLAY", "SOUL_WHIP");
            case FISHING_NET -> equipByItemIds(swapSlot, false, player, "Unable to find Fishing Net in the hotbar!", "FISHING_NET");
            case TOTEM -> equipByItemIds(swapSlot, false, player, null, "TOTEM_OF_CORRUPTION");
            case FLARE -> equipByItemIds(swapSlot, true, player, null, "_FLARE");
            case UMBERELLA -> equipByItemIds(swapSlot, false, player, null, "UMBERELLA");
            case POWER_ORB -> equipByDisplayNames(swapSlot, "Power Orb");
            case RADAR -> equipByItemIds(swapSlot, false, player, null, "HOTSPOT_RADAR");
            case BLACK_HOLE -> handleBlackHoleSlot(player, swapSlot);
        };
    }

    private boolean handleWeaponSlot(LocalPlayer player, boolean swapSlot) {
        if (FishingMacroFeature.INSTANCE.getWeaponType() == 1) {
            Integer impactSlot = this.getCount();
            if (impactSlot != null) {
                if (swapSlot) {
                    HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, impactSlot, false, null, 6, null);
                }
                return true;
            }
            NebulaChatLogger.processTextSecondary(
                FishingMacroFeature.INSTANCE.getMacroName(),
                "Unable to find a weapon with Wither Impact in the hotbar!"
            );
            return false;
        }
        int configuredSlot = FishingMacroFeature.INSTANCE.getWeaponSlot().intValue() - 1;
        if (!player.getInventory().getItem(configuredSlot).isEmpty()) {
            if (swapSlot && player.getInventory().getSelectedSlot() != configuredSlot) {
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, configuredSlot, false, null, 6, null);
            }
            return true;
        }
        NebulaChatLogger.processTextSecondary(
            FishingMacroFeature.INSTANCE.getMacroName(),
            "Unable to find a weapon in slot " + FishingMacroFeature.INSTANCE.getWeaponSlot().intValue() + "!"
        );
        return false;
    }

    private boolean handleFishingRodSlot(LocalPlayer player, boolean swapSlot) {
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.isEmpty() && Objects.equals(mainHand.getItem(), Items.FISHING_ROD) && this.isWitherImpactWeapon(mainHand)) {
            return true;
        }
        int weaponSlotIdx = FishingMacroFeature.INSTANCE.getWeaponSlot().intValue() - 1;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack candidate = player.getInventory().getItem(slot);
            if (candidate.isEmpty() || !Objects.equals(candidate.getItem(), Items.FISHING_ROD) || !this.isWitherImpactWeapon(candidate)) {
                continue;
            }
            if (!FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)
                && weaponSlotIdx == slot
                && FishingMacroFeature.INSTANCE.getWeaponType() != 1) {
                NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Fishing rod is set as weapon!");
                return false;
            }
            if (swapSlot) {
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, slot, false, null, 6, null);
            }
            return true;
        }
        NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find any fishing rod in the hotbar!");
        return false;
    }

    private boolean handleAxeSlot(LocalPlayer player, boolean swapSlot) {
        for (int slot = 0; slot <= 7; slot++) {
            String lastLore = (String) CollectionsKt.lastOrNull(SkyBlockItemUtils.resolveItems(player.getInventory().getItem(slot)));
            String parsed = lastLore != null ? NebulaRuntime.parseTextSecondary(lastLore) : null;
            if (parsed != null && parsed.contains(" AXE")) {
                if (swapSlot) {
                    HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, slot, false, null, 6, null);
                }
                return true;
            }
        }
        NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find any axe in the hotbar!");
        return false;
    }

    private static boolean equipByItemIds(
        boolean swapSlot,
        boolean checkSelected,
        LocalPlayer player,
        String missingWarning,
        String... ids
    ) {
        Integer foundSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(ids);
        if (foundSlot != null) {
            if (swapSlot && (!checkSelected || player.getInventory().getSelectedSlot() != foundSlot)) {
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, foundSlot, false, null, 6, null);
            }
            return true;
        }
        if (missingWarning != null) {
            NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), missingWarning);
        }
        return false;
    }

    private static boolean equipByDisplayNames(boolean swapSlot, String... names) {
        Integer foundSlot = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(names);
        if (foundSlot == null) {
            return false;
        }
        if (swapSlot) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, foundSlot, false, null, 6, null);
        }
        return true;
    }

    private static boolean handleBlackHoleSlot(LocalPlayer player, boolean swapSlot) {
        for (int slot = 0; slot < 9; slot++) {
            if (SkyBlockItemUtils.resolveText(player.getInventory().getItem(slot)).endsWith("_BLACK_HOLE")) {
                if (swapSlot && player.getInventory().getSelectedSlot() != slot) {
                    HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, slot, false, null, 6, null);
                }
                return true;
            }
        }
        NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find Black Hole in the hotbar!");
        return false;
    }

    public final boolean isWeaponReadySecondary() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        List<ItemStack> armorPieces = new ArrayList<>(4);
        for (int i = 0; i <= 3; i++) {
            armorPieces.add(player.getInventory().getItem(36 + i));
        }
        return hasArmorPiece(armorPieces, "FROZEN_BLAZE_HELMET")
            && hasArmorPiece(armorPieces, "FROZEN_BLAZE_CHESTPLATE")
            && hasArmorPiece(armorPieces, "FROZEN_BLAZE_LEGGINGS")
            && hasArmorPiece(armorPieces, "FROZEN_BLAZE_BOOTS");
    }

    private static boolean hasArmorPiece(List<ItemStack> armorPieces, String expectedId) {
        for (ItemStack stack : armorPieces) {
            if (Objects.equals(SkyBlockItemUtils.resolveText(stack), expectedId)) {
                return true;
            }
        }
        return false;
    }

    public final boolean isWitherImpactWeapon(ItemStack stack) {
        String lore = NebulaRuntime.parseTextSecondary(KotlinStringUtils.joinToString(SkyBlockItemUtils.resolveItems(stack), " "));
        if (!lore.contains("FISHING ROD")) {
            return false;
        }
        return switch (SkyBlockProfileTracker.INSTANCE.getEntry()) {
            case CRIMSON_ISLE -> lore.contains("Lava Rod");
            case CRYSTAL_HOLLOWS -> true;
            case GALATEA -> FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)
                ? lore.contains("Lava Rod")
                : !lore.contains("Lava Rod");
            default -> !lore.contains("Lava Rod");
        };
    }

    public final Integer getCount() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (IMPACT_MAGIC_IDS.contains(SkyBlockItemUtils.resolveText(stack))) {
                return slot;
            }
            String lore = NebulaRuntime.parseTextSecondary(KotlinStringUtils.joinToString(SkyBlockItemUtils.resolveItems(stack), " "));
            if (lore.contains("Wither Impact")) {
                return slot;
            }
        }
        return null;
    }

    public final int getCountSecondary() {
        Integer slot = this.getCount();
        if (slot == null) {
            return 300;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Inventory inventory = player != null ? player.getInventory() : null;
        ItemStack stack = inventory != null ? inventory.getItem(slot) : null;
        Integer manaCost = stack != null ? SkyBlockItemUtils.applyWithDefaults(stack, false, 1, null) : null;
        return manaCost != null ? manaCost : 300;
    }
}
