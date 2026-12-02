package zip.nebula.client.feature.inventoryqol.pets;

import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.optionals.OptionalsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.pet.PetMenuParser;
import zip.nebula.client.skyblock.pet.SkyBlockPet;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class PetCacheModel {

    public static final PetCacheModel.Companion COMPANION = new PetCacheModel.Companion(null);
    public static final int COUNT = 8;

    public final SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
    public final MutableIntState countState = SnapshotIntStateKt.mutableIntStateOf(0);
    public final SnapshotStateList stateList = SnapshotStateKt.mutableStateListOf();
    public final MutableState uiState = ComposeStateUtils.mutableStateOf(false);
    public final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(false);
    public final MutableState uiStateSecondary = ComposeStateUtils.mutableStateOf(null);
    public final MutableState uiStateFallback = ComposeStateUtils.mutableStateOf(null);
    public boolean enabled;

    public final SkyBlockPet resolveContextForLabel(String uniqueId) {
        if (uniqueId == null) {
            return null;
        }
        for (Object pageObj : this.snapshotStateMap.values()) {
            SkyBlockPet found = findPetById((List) pageObj, uniqueId);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static SkyBlockPet findPetById(List pets, String uniqueId) {
        for (Object item : pets) {
            SkyBlockPet pet = (SkyBlockPet) item;
            if (Objects.equals(pet.getUniqueId(), uniqueId)) {
                return pet;
            }
        }
        return null;
    }

    public final int getCountState() {
        return this.countState.getIntValue();
    }

    public static final boolean matchesCount(int expected, int actual) {
        return actual == expected;
    }

    private void updateState() {
        if (!this.isUiState() && this.isReady() && this.getUiStateFallback() != null) {
            this.setUiState(true);
            this.enabled = true;
        }
    }

    private boolean canHandlePetCacheStatus(PetCacheStatus first, PetCacheStatus second) {
        if (first.isEnabled() != second.isEnabled() || !Objects.equals(first.getLabel(), second.getLabel())) {
            return false;
        }
        SkyBlockPet firstPet = first.getContext();
        SkyBlockPet secondPet = second.getContext();
        String firstId = firstPet != null ? firstPet.getUniqueId() : null;
        String secondId = secondPet != null ? secondPet.getUniqueId() : null;
        return Objects.equals(firstId, secondId);
    }

    public final boolean isUiStatePrimary() {
        return (Boolean) this.uiStatePrimary.getValue();
    }

    public final boolean isReady() {
        int totalPages = this.getCountState();
        if (totalPages <= 0) {
            return false;
        }
        for (int page = 1; page <= totalPages; page++) {
            if (!this.stateList.contains(page)) {
                return false;
            }
        }
        return true;
    }

    public final void setUiStatePrimary(boolean value) {
        this.uiStatePrimary.setValue(value);
    }

    public final List getUiStateFallback() {
        return (List) this.uiStateFallback.getValue();
    }

    public final void applyItems(List shares) {
        List existing = this.getUiStateFallback();
        if (existing == null || !hasMatchingShareStatuses(existing, shares)) {
            this.setUiStateFallback(shares);
            this.enabled = true;
        }
        this.updateState();
    }

    private boolean hasMatchingShareStatuses(List existing, List updated) {
        if (existing.size() > updated.size()) {
            return false;
        }
        for (int idx = 0; idx < existing.size(); idx++) {
            if (!this.canHandlePetCacheStatus((PetCacheStatus) existing.get(idx), (PetCacheStatus) updated.get(idx))) {
                return false;
            }
        }
        return true;
    }

    public final boolean isEnabled() {
        return this.enabled;
    }

    public final CompoundTag getCompoundTag() {
        RegistryOps<Tag> registryOps = MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        CompoundTag root = new CompoundTag();
        root.putInt("pages", this.getCountState());
        root.putIntArray("seen", CollectionsKt.toIntArray(this.stateList));
        root.putBoolean("complete", this.isUiState());
        String activeId = this.getUiStateSecondary();
        if (activeId != null) {
            root.putString("active", activeId);
        }
        root.put("pageList", this.serializePageList(registryOps));
        List shares = this.getUiStateFallback();
        if (shares != null) {
            root.put("shares", serializeShareList(registryOps, shares));
        }
        return root;
    }

    private ListTag serializePageList(RegistryOps<Tag> registryOps) {
        ListTag pageListTag = new ListTag();
        for (Object keyObj : CollectionsKt.sorted(this.snapshotStateMap.keySet())) {
            int page = ((Number) keyObj).intValue();
            CompoundTag pageTag = new CompoundTag();
            pageTag.putInt("page", page);
            ListTag petsTag = new ListTag();
            List pets = (List) this.snapshotStateMap.get(page);
            if (pets != null) {
                for (SkyBlockPet pet : (Iterable<SkyBlockPet>) pets) {
                    petsTag.add(resolveTagForRegistryOps(registryOps, pet.getItemStack()));
                }
            }
            pageTag.put("pets", petsTag);
            pageListTag.add(pageTag);
        }
        return pageListTag;
    }

    private static ListTag serializeShareList(RegistryOps<Tag> registryOps, List shares) {
        ListTag sharesTag = new ListTag();
        for (PetCacheStatus status : (Iterable<PetCacheStatus>) shares) {
            CompoundTag statusTag = new CompoundTag();
            statusTag.putBoolean("active", status.isEnabled());
            statusTag.putString("percent", status.getLabel());
            SkyBlockPet pet = status.getContext();
            if (pet != null) {
                statusTag.put("pet", resolveTagForRegistryOps(registryOps, pet.getItemStack()));
            }
            sharesTag.add(statusTag);
        }
        return sharesTag;
    }

    public final void setUiStateSecondary(String activePetId) {
        this.uiStateSecondary.setValue(activePetId);
    }

    public final String getUiStateSecondary() {
        return (String) this.uiStateSecondary.getValue();
    }

    public final SnapshotStateList getStateList() {
        return this.stateList;
    }

    public final SnapshotStateMap getSnapshotStateMap() {
        return this.snapshotStateMap;
    }

    public final void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public final void setUiState(boolean complete) {
        this.uiState.setValue(complete);
    }

    public final void applyLabel(String activePetId) {
        if (!Objects.equals(this.getUiStateSecondary(), activePetId)) {
            this.setUiStateSecondary(activePetId);
            this.setUiStatePrimary(false);
            this.enabled = true;
        }
    }

    public final List getItems() {
        List result = new ArrayList();
        for (Object keyObj : CollectionsKt.sorted(this.snapshotStateMap.keySet())) {
            int page = ((Number) keyObj).intValue();
            List pagePets = (List) this.snapshotStateMap.get(page);
            if (pagePets != null) {
                CollectionsKt.addAll(result, pagePets);
            }
        }
        return result;
    }

    public final boolean isUiState() {
        return (Boolean) this.uiState.getValue();
    }

    public final Integer resolveIndexForLabel(String uniqueId) {
        for (Object entryObj : this.snapshotStateMap.entrySet()) {
            Entry entry = (Entry) entryObj;
            if (findPetById((List) entry.getValue(), uniqueId) != null) {
                return (Integer) entry.getKey();
            }
        }
        return null;
    }

    public final void applyCount(int pageIndex, int totalPages, List pagePets) {
        List previousPets = (List) this.snapshotStateMap.get(pageIndex);
        if (this.getCountState() != totalPages) {
            this.enabled = true;
        }
        this.setCountState(totalPages);
        if (previousPets != null && !Objects.equals(extractPetIds(previousPets), extractPetIds(pagePets))) {
            CollectionsKt.retainAll(this.stateList, number -> PetCacheModel.matchesCount(pageIndex, KotlinReflectBridge.unboxInt(number)));
        }

        HashSet<String> currentPageIds = new HashSet<>(extractPetIds(pagePets));
        this.deduplicatePetsFromOtherPages(pageIndex, currentPageIds);

        if (previousPets == null || !hasSamePagePetStates(previousPets, pagePets)) {
            this.snapshotStateMap.put(pageIndex, pagePets);
            this.enabled = true;
        }
        if (!this.stateList.contains(pageIndex)) {
            this.stateList.add(pageIndex);
        }

        this.syncActivePetFromPage(pagePets, currentPageIds);
        this.prunePagesAboveTotal(totalPages);
        this.updateState();
    }

    private static List<String> extractPetIds(List pets) {
        List<String> ids = new ArrayList<>(pets.size());
        for (Object item : pets) {
            ids.add(((SkyBlockPet) item).getUniqueId());
        }
        return ids;
    }

    private void deduplicatePetsFromOtherPages(int currentPage, HashSet<String> currentPageIds) {
        for (Pair pair : (Iterable<Pair>) MapsKt.toList(this.snapshotStateMap)) {
            int otherPage = ((Number) pair.component1()).intValue();
            if (otherPage == currentPage) {
                continue;
            }
            List otherPets = (List) pair.component2();
            if (!containsAnyPetId(otherPets, currentPageIds)) {
                continue;
            }
            List filtered = new ArrayList();
            for (Object item : otherPets) {
                if (!currentPageIds.contains(((SkyBlockPet) item).getUniqueId())) {
                    filtered.add(item);
                }
            }
            this.snapshotStateMap.put(otherPage, filtered);
        }
    }

    private static boolean containsAnyPetId(List pets, HashSet<String> targetIds) {
        for (Object item : pets) {
            if (targetIds.contains(((SkyBlockPet) item).getUniqueId())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasSamePagePetStates(List previousPets, List currentPets) {
        if (previousPets.size() != currentPets.size()) {
            return false;
        }
        for (int idx = 0; idx < previousPets.size(); idx++) {
            SkyBlockPet prev = (SkyBlockPet) previousPets.get(idx);
            SkyBlockPet curr = (SkyBlockPet) currentPets.get(idx);
            if (!prev.hasSameStateAs(curr)) {
                return false;
            }
        }
        return true;
    }

    private void syncActivePetFromPage(List pagePets, HashSet<String> currentPageIds) {
        for (Object item : pagePets) {
            SkyBlockPet pet = (SkyBlockPet) item;
            if (pet.isActive()) {
                this.applyLabel(pet.getUniqueId());
                return;
            }
        }
        String activeId = this.getUiStateSecondary();
        if (activeId != null && currentPageIds.contains(activeId)) {
            this.applyLabel(null);
        }
    }

    private void prunePagesAboveTotal(int totalPages) {
        List<Integer> extraPages = new ArrayList<>();
        for (Object keyObj : this.snapshotStateMap.keySet()) {
            int page = ((Number) keyObj).intValue();
            if (page > totalPages) {
                extraPages.add(page);
            }
        }
        for (int page : extraPages) {
            this.snapshotStateMap.remove(page);
        }
        CollectionsKt.removeAll(this.stateList, number -> PetCacheModel.matchesCountPrimary(totalPages, KotlinReflectBridge.unboxInt(number)));
    }

    public static final boolean matchesCountPrimary(int maxPage, int page) {
        return page > maxPage;
    }

    private static Tag resolveTagForRegistryOps(RegistryOps<Tag> registryOps, ItemStack stack) {
        Tag encoded = OptionalsKt.getOrNull(ItemStack.CODEC.encodeStart(registryOps, stack).result());
        return encoded != null ? encoded : new CompoundTag();
    }

    public final void setCountState(int totalPages) {
        this.countState.setIntValue(totalPages);
    }

    public final void setUiStateFallback(List shares) {
        this.uiStateFallback.setValue(shares);
    }

    public static final class Companion {

        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final PetCacheModel computePetCacheModel(CompoundTag root) {
            RegistryOps<Tag> registryOps = MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
            PetCacheModel model = new PetCacheModel();
            model.setCountState(root.getIntOr("pages", 0));
            loadSeenPages(root, model);
            model.setUiStateSecondary(OptionalsKt.getOrNull(root.getString("active")));
            loadPageList(root, registryOps, model);
            if (root.contains("shares")) {
                List<PetCacheStatus> shares = parseShareList(root, registryOps);
                model.setUiStateFallback(shares.size() == 3 ? shares : null);
            }
            model.setUiState(root.getBooleanOr("complete", model.isReady() && model.getUiStateFallback() != null));
            return model;
        }

        private static void loadSeenPages(CompoundTag root, PetCacheModel model) {
            int[] seen = OptionalsKt.getOrNull(root.getIntArray("seen"));
            if (seen == null) {
                return;
            }
            for (Integer page : ArraysKt.distinct(seen)) {
                model.getStateList().add(page.intValue());
            }
        }

        private static void loadPageList(CompoundTag root, RegistryOps<Tag> registryOps, PetCacheModel model) {
            for (Tag tag : root.getListOrEmpty("pageList")) {
                if (!(tag instanceof CompoundTag pageTag)) {
                    continue;
                }
                int page = pageTag.getIntOr("page", 0);
                List<SkyBlockPet> pets = new ArrayList<>();
                for (Tag petEntry : pageTag.getListOrEmpty("pets")) {
                    CompoundTag petCompound = petEntry instanceof CompoundTag compound ? compound : null;
                    SkyBlockPet pet = resolveContextForRegistryOps(registryOps, petCompound);
                    if (pet != null) {
                        pets.add(pet);
                    }
                }
                model.getSnapshotStateMap().put(page, pets);
            }
        }

        private static List<PetCacheStatus> parseShareList(CompoundTag root, RegistryOps<Tag> registryOps) {
            List<PetCacheStatus> shares = new ArrayList<>();
            for (Tag tag : root.getListOrEmpty("shares")) {
                if (!(tag instanceof CompoundTag shareTag)) {
                    continue;
                }
                CompoundTag petTag = OptionalsKt.getOrNull(shareTag.getCompound("pet"));
                SkyBlockPet pet = resolveContextForRegistryOps(registryOps, petTag);
                shares.add(new PetCacheStatus(shareTag.getBooleanOr("active", false), shareTag.getStringOr("percent", ""), pet));
            }
            return shares;
        }

        private static SkyBlockPet resolveContextForRegistryOps(RegistryOps<Tag> registryOps, CompoundTag compoundTag) {
            if (compoundTag == null || compoundTag.isEmpty()) {
                return null;
            }
            ItemStack stack = OptionalsKt.getOrNull(ItemStack.CODEC.parse(registryOps, compoundTag).result());
            return stack != null ? PetMenuParser.INSTANCE.parsePetItem(stack) : null;
        }
    }
}
