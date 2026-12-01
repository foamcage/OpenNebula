package zip.nebula.client.feature.combat;

import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.ranges.IntRange;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.item.Items;
public final class CombatWeaponHelper {

    public static final CombatWeaponHelper INSTANCE = new CombatWeaponHelper();

    public final boolean isWeaponReady() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            ItemStack mainHandItem = player.getMainHandItem();
            if (mainHandItem != null) {
                ItemStack stack = mainHandItem;
                return !stack.isEmpty() && Objects.equals(stack.getItem(), Items.FISHING_ROD) && SkyBlockItemUtils.resolveText(stack).contains("ROD");
            }
        }
        return false;
    }

    public final boolean matchesText(String str) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            ItemStack mainHandItem = player.getMainHandItem();
            if (mainHandItem != null) {
                return Objects.equals(SkyBlockItemUtils.resolveText(mainHandItem), str);
            }
        }
        return Objects.equals(null, str);
    }

    public final boolean canHandleEntry(FishingMacroFeature.FishingGearSlot fishingGearSlot, boolean flag) {
        boolean matched = false;
        if (!flag || Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE) && (!FishingMacroFeature.INSTANCE.isPaused() || FishingMacroFeature.INSTANCE.isTravelling())) {
            Object player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return false;
            } else {
                LocalPlayer player2 = ((LocalPlayer) player);
                switch(CombatWeaponHelper.Entry.stateIndices[fishingGearSlot.ordinal()]) {
                    case 1:
                        if (FishingMacroFeature.INSTANCE.getWeaponType() == 1) {
                            Integer count = this.getCount();
                            if (count != null) {
                                if (flag) {
                                    HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, count, false, null, 6, null);
                                }
                                return true;
                            }
                            NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find a weapon with Wither Impact in the hotbar!");
                        } else {
                            int idx = FishingMacroFeature.INSTANCE.getWeaponSlot().intValue() - 1;
                            ItemStack itemStack = player2.getInventory().getItem(idx);
                            if (!itemStack.isEmpty()) {
                                if (flag && player2.getInventory().getSelectedSlot() != idx) {
                                    HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
                                }
                                return true;
                            }
                            NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find a weapon in slot " + FishingMacroFeature.INSTANCE.getWeaponSlot().intValue() + "!");
                        }
                        break;
                    case 2:
                        SkyBlockMenuHelper skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
                        String[] strs = new String[] { "ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END" };
                        Integer intVal = skyBlockMenuHelper.resolveCount(strs);
                        if (intVal != null) {
                            if (flag) {
                                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, null, 6, null);
                            }
                            return true;
                        }
                        NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find AOTV/AOTE in the hotbar!");
                        break;
                    case 3:
                        ItemStack mainHandItem = player2.getMainHandItem();
                        if (!mainHandItem.isEmpty() && Objects.equals(mainHandItem.getItem(), Items.FISHING_ROD) && this.isWitherImpactWeapon(mainHandItem)) {
                            return true;
                        }
                        for (int i = 0; i < 9; i++) {
                            ItemStack itemStack2 = player2.getInventory().getItem(i);
                            if (!itemStack2.isEmpty() && Objects.equals(itemStack2.getItem(), Items.FISHING_ROD) && this.isWitherImpactWeapon(itemStack2)) {
                                if (!FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER) && FishingMacroFeature.INSTANCE.getWeaponSlot().intValue() - 1 == i && FishingMacroFeature.INSTANCE.getWeaponType() != 1) {
                                    NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Fishing rod is set as weapon!");
                                    return false;
                                }
                                if (flag) {
                                    HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, i, false, null, 6, null);
                                }
                                return true;
                            }
                        }
                        NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find any fishing rod in the hotbar!");
                        break;
                    case 4:
                        Iterable intRange = new IntRange(0, 7);
                        boolean matched2 = false;
                        Iterator it = intRange.iterator();
                        player = null;
                        while (it.hasNext()) {
                            Object obj;
                            label254: {
                                obj = it.next();
                                int index = ((Number) obj).intValue();
                                String str = (String) CollectionsKt.lastOrNull(SkyBlockItemUtils.resolveItems(player2.getInventory().getItem(index)));
                                if (str != null) {
                                    String text = NebulaRuntime.parseTextSecondary(str);
                                    if (text != null) {
                                        matched = text.contains(" AXE");
                                        break label254;
                                    }
                                }
                                matched = false;
                            }
                            if (matched) {
                                player = obj;
                                break;
                            }
                        }
                        Object intVal2 = (player);
                        if (intVal2 != null) {
                            if (flag) {
                                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, ((Integer) intVal2), false, null, 6, null);
                            }
                            return true;
                        }
                        NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find any axe in the hotbar!");
                        break;
                    case 5:
                        SkyBlockMenuHelper skyBlockMenuHelper2 = SkyBlockMenuHelper.INSTANCE;
                        String[] strs2 = new String[] { "FLAMING_FLAY", "SOUL_WHIP" };
                        Integer intVal3 = skyBlockMenuHelper2.resolveCount(strs2);
                        if (intVal3 != null) {
                            if (flag) {
                                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal3, false, null, 6, null);
                            }
                            return true;
                        }
                        NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find Flaming Flay/Soul Whip in the hotbar!");
                        break;
                    case 6:
                        SkyBlockMenuHelper skyBlockMenuHelper3 = SkyBlockMenuHelper.INSTANCE;
                        String[] strs3 = new String[] { "FISHING_NET" };
                        Integer intVal4 = skyBlockMenuHelper3.resolveCount(strs3);
                        if (intVal4 != null) {
                            if (flag) {
                                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal4, false, null, 6, null);
                            }
                            return true;
                        }
                        NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find Fishing Net in the hotbar!");
                        break;
                    case 7:
                        SkyBlockMenuHelper skyBlockMenuHelper4 = SkyBlockMenuHelper.INSTANCE;
                        String[] strs4 = new String[] { "TOTEM_OF_CORRUPTION" };
                        Integer intVal5 = skyBlockMenuHelper4.resolveCount(strs4);
                        if (intVal5 != null) {
                            int index2 = intVal5;
                            if (flag) {
                                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index2, false, null, 6, null);
                            }
                            return true;
                        }
                        return false;
                    case 8:
                        SkyBlockMenuHelper skyBlockMenuHelper5 = SkyBlockMenuHelper.INSTANCE;
                        String[] strs5 = new String[] { "_FLARE" };
                        Integer intVal6 = skyBlockMenuHelper5.resolveCount(strs5);
                        if (intVal6 != null) {
                            int index3 = intVal6;
                            if (flag && player2.getInventory().getSelectedSlot() != index3) {
                                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index3, false, null, 6, null);
                            }
                            return true;
                        }
                        return false;
                    case 9:
                        SkyBlockMenuHelper skyBlockMenuHelper6 = SkyBlockMenuHelper.INSTANCE;
                        String[] strs6 = new String[] { "UMBERELLA" };
                        Integer intVal7 = skyBlockMenuHelper6.resolveCount(strs6);
                        if (intVal7 != null) {
                            int index4 = intVal7;
                            if (flag) {
                                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index4, false, null, 6, null);
                            }
                            return true;
                        }
                        return false;
                    case 10:
                        SkyBlockMenuHelper skyBlockMenuHelper7 = SkyBlockMenuHelper.INSTANCE;
                        String[] strs7 = new String[] { "Power Orb" };
                        Integer intVal8 = skyBlockMenuHelper7.resolveCountExtra(strs7);
                        if (intVal8 != null) {
                            int index5 = intVal8;
                            if (flag) {
                                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index5, false, null, 6, null);
                            }
                            return true;
                        }
                        return false;
                    case 11:
                        SkyBlockMenuHelper skyBlockMenuHelper8 = SkyBlockMenuHelper.INSTANCE;
                        String[] strs8 = new String[] { "HOTSPOT_RADAR" };
                        Integer intVal9 = skyBlockMenuHelper8.resolveCount(strs8);
                        if (intVal9 != null) {
                            int index6 = intVal9;
                            if (flag) {
                                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index6, false, null, 6, null);
                            }
                            return true;
                        }
                        return false;
                    case 12:
                        for (int j = 0; j < 9; j++) {
                            if (SkyBlockItemUtils.resolveText(player2.getInventory().getItem(j)).endsWith("_BLACK_HOLE")) {
                                if (flag && player2.getInventory().getSelectedSlot() != j) {
                                    HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, j, false, null, 6, null);
                                }
                                return true;
                            }
                        }
                        NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find Black Hole in the hotbar!");
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
                return false;
            }
        } else {
            return false;
        }
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfcc330}
     * JNI Export: {@code Java_zip_nebula_client_llIlIIlllIlIIlIIlIIIlIIlllllIIIlIIIlIllIllllIIllllIllIIIIlIllllI__00024obliqa}
     * Original Class: {@code zip/nebula/client/llIlIIlllIlIIlIIlIIIlIIlllllIIIlIIIlIllIllllIIllllIllIIIIlIllllI}
     */
    private static native void $obliqa();

    public final boolean isWeaponReadySecondary() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            Iterable intRange = new IntRange(0, 3);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
            Iterator it = intRange.iterator();
            while (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                list.add(player2.getInventory().getItem(36 + idx));
            }
            List list2 = (List) list;
            intRange = list2;
            boolean matched;
            if (intRange instanceof Collection && ((Collection) intRange).isEmpty()) {
                matched = false;
            } else {
                Iterator it2 = intRange.iterator();
                matched = false;
                while (it2.hasNext()) {
                    Object obj = it2.next();
                    ItemStack stack = (ItemStack) obj;
                    if (Objects.equals(SkyBlockItemUtils.resolveText(stack), "FROZEN_BLAZE_HELMET")) {
                        matched = true;
                        break;
                    }
                }
            }
            if (matched) {
                intRange = list2;
                boolean matched2;
                if (intRange instanceof Collection && ((Collection) intRange).isEmpty()) {
                    matched2 = false;
                } else {
                    Iterator it3 = intRange.iterator();
                    matched2 = false;
                    while (it3.hasNext()) {
                        Object item = it3.next();
                        ItemStack stack2 = (ItemStack) item;
                        if (Objects.equals(SkyBlockItemUtils.resolveText(stack2), "FROZEN_BLAZE_CHESTPLATE")) {
                            matched2 = true;
                            break;
                        }
                    }
                }
                if (matched2) {
                    intRange = list2;
                    boolean matched3;
                    if (intRange instanceof Collection && ((Collection) intRange).isEmpty()) {
                        matched3 = false;
                    } else {
                        Iterator it4 = intRange.iterator();
                        matched3 = false;
                        while (it4.hasNext()) {
                            Object item2 = it4.next();
                            ItemStack stack3 = (ItemStack) item2;
                            if (Objects.equals(SkyBlockItemUtils.resolveText(stack3), "FROZEN_BLAZE_LEGGINGS")) {
                                matched3 = true;
                                break;
                            }
                        }
                    }
                    if (matched3) {
                        intRange = list2;
                        boolean matched4;
                        if (intRange instanceof Collection && ((Collection) intRange).isEmpty()) {
                            matched4 = false;
                        } else {
                            Iterator it5 = intRange.iterator();
                            matched4 = false;
                            while (it5.hasNext()) {
                                Object item3 = it5.next();
                                ItemStack stack4 = (ItemStack) item3;
                                if (Objects.equals(SkyBlockItemUtils.resolveText(stack4), "FROZEN_BLAZE_BOOTS")) {
                                    matched4 = true;
                                    break;
                                }
                            }
                        }
                        if (matched4) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfcc330} ({@code Java_zip_nebula_client_llIlIIlllIlIIlIIlIIIlIIlllllIIIlIIIlIllIllllIIllllIllIIIIlIllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/llIlIIlllIlIIlIIlIIIlIIlllllIIIlIIIlIllIllllIIllllIllIIIIlIllllI}
     * @jniSymbol {@code llIIIlIllllIllIlIIlIIlIIllIllIIIlIIIIlIIIlllIlIIIIlIlIllIlIIIlIl}
    */
    public final native boolean isWitherImpactWeapon(ItemStack stack);

    public final Integer getCount() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = player;
            for (int i = 0; i < 9; i++) {
                ItemStack itemStack = player2.getInventory().getItem(i);
                if (!itemStack.isEmpty()) {
                    String str = SkyBlockItemUtils.resolveText(itemStack);
                    String[] strs = new String[] { "YETI_SWORD", "STARRED_YETI_SWORD", "FIRE_VEIL_WAND" };
                    if (SetsKt.setOf(strs).contains(str)) {
                        return i;
                    }
                    String text = NebulaRuntime.parseTextSecondary(KotlinStringUtils.joinToString(SkyBlockItemUtils.resolveItems(itemStack), " "));
                    if (text.contains("Wither Impact")) {
                        return i;
                    }
                }
            }
            return null;
        }
    }

    public final int getCountSecondary() {
        Integer count = this.getCount();
        if (count != null) {
            label25: {
                int idx = count.intValue();
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    Inventory inventory = player.getInventory();
                    if (inventory != null) {
                        ItemStack itemStack = inventory.getItem(idx);
                        if (itemStack != null) {
                            count = SkyBlockItemUtils.applyWithDefaults(itemStack, false, 1, null);
                            break label25;
                        }
                    }
                }
                count = null;
            }
            if (count != null) {
                return count;
            }
        }
        return 300;
    }

    public static final class Entry {

        public static final int[] stateIndices;

        public static final int[] secondaryStateIndices;

        static {
            int[] idxs = new int[FishingMacroFeature.FishingGearSlot.values().length];
            try {
                idxs[FishingMacroFeature.FishingGearSlot.WEAPON.ordinal()] = 1;
            } catch (NoSuchFieldError ex) {
            }
            try {
                idxs[FishingMacroFeature.FishingGearSlot.AOTVE.ordinal()] = 2;
            } catch (NoSuchFieldError ex2) {
            }
            try {
                idxs[FishingMacroFeature.FishingGearSlot.ROD.ordinal()] = 3;
            } catch (NoSuchFieldError ex3) {
            }
            try {
                idxs[FishingMacroFeature.FishingGearSlot.AXE.ordinal()] = 4;
            } catch (NoSuchFieldError ex4) {
            }
            try {
                idxs[FishingMacroFeature.FishingGearSlot.FLAY.ordinal()] = 5;
            } catch (NoSuchFieldError ex5) {
            }
            try {
                idxs[FishingMacroFeature.FishingGearSlot.FISHING_NET.ordinal()] = 6;
            } catch (NoSuchFieldError ex6) {
            }
            try {
                idxs[FishingMacroFeature.FishingGearSlot.TOTEM.ordinal()] = 7;
            } catch (NoSuchFieldError ex7) {
            }
            try {
                idxs[FishingMacroFeature.FishingGearSlot.FLARE.ordinal()] = 8;
            } catch (NoSuchFieldError ex8) {
            }
            try {
                idxs[FishingMacroFeature.FishingGearSlot.UMBERELLA.ordinal()] = 9;
            } catch (NoSuchFieldError ex9) {
            }
            try {
                idxs[FishingMacroFeature.FishingGearSlot.POWER_ORB.ordinal()] = 10;
            } catch (NoSuchFieldError ex10) {
            }
            try {
                idxs[FishingMacroFeature.FishingGearSlot.RADAR.ordinal()] = 11;
            } catch (NoSuchFieldError ex11) {
            }
            try {
                idxs[FishingMacroFeature.FishingGearSlot.BLACK_HOLE.ordinal()] = 12;
            } catch (NoSuchFieldError ex12) {
            }
            stateIndices = idxs;
            idxs = new int[SkyBlockProfileTracker.Stage.values().length];
            try {
                idxs[SkyBlockProfileTracker.Stage.CRIMSON_ISLE.ordinal()] = 1;
            } catch (NoSuchFieldError ex13) {
            }
            try {
                idxs[SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS.ordinal()] = 2;
            } catch (NoSuchFieldError ex14) {
            }
            try {
                idxs[SkyBlockProfileTracker.Stage.GALATEA.ordinal()] = 3;
            } catch (NoSuchFieldError ex15) {
            }
            secondaryStateIndices = idxs;
        }
    }
}
