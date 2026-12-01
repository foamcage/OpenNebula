package zip.nebula.client.feature.slayer.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.MatchResult.Destructured;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class HellionShieldManager {

    public static final HellionShieldManager INSTANCE = new HellionShieldManager();

    public static final ClosedFloatingPointRange VALUE_RANGE = RangesKt.rangeTo(2.0, 4.2);

    public static final Regex MATCH_PATTERN = new Regex("^(?:(ASHEN|SPIRIT|AURIC|CRYSTAL) \u2668(\\d+) |(IMMUNE) )?(\\d+):(\\d\\d)$");

    public static final EnumMap enumMap = new EnumMap(HellionShieldManager.Mode.class);

    public static final HashMap entryMap = new HashMap();

    public static boolean enabled;

    public static int count = 2;

    public static HellionShieldManager.Mode nestedState;

    public final HellionShieldManager.Contract resolveTarget(HellionShieldManager.PrimaryMode primaryMode, boolean flag, HellionShieldManager.PrimaryMode primaryMode2) {
        HellionShieldManager.PrimaryMode primaryMode3 = null;
        Integer intVal = this.resolveIndex(primaryMode.getNestedState());
        if (intVal == null) {
            return null;
        } else {
            int idx = intVal;
            HellionShieldManager.PrimaryMode state = this.getState(primaryMode.getNestedState());
            if (state == null) {
                if (nestedState != primaryMode.getNestedState()) {
                    NebulaChatLogger.logText("Hellion Shield", "Can't read the attunement of the " + primaryMode.getNestedState() + " dagger");
                }
                nestedState = primaryMode.getNestedState();
                return null;
            } else {
                nestedState = null;
                if (enabled) {
                    return HellionShieldManager.Contract.Wait.INSTANCE;
                } else if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
                    HellionShieldManager.Mode mode = this.resolveItemStack(MinecraftAccessor.getPlayer().getMainHandItem());
                    HellionShieldManager.Mode mode2;
                    if (mode != null) {
                        HellionShieldManager.Mode mode3 = mode;
                        mode2 = mode3 != primaryMode.getNestedState() ? mode3 : null;
                    } else {
                        mode2 = null;
                    }
                    HellionShieldManager.Mode mode4 = mode2;
                    label103: if (mode4 != null) {
                        HellionShieldManager.Mode mode5 = mode4;
                        if (primaryMode2 != null) {
                            primaryMode3 = primaryMode2.getNestedState() == mode4 ? primaryMode2 : null;
                            if (primaryMode3 != null) {
                                break label103;
                            }
                        }
                        if (flag) {
                            primaryMode3 = primaryMode.getStatePrimary();
                        } else {
                            Iterable entries = HellionShieldManager.PrimaryMode.getEntries();
                            Iterator it = entries.iterator();
                            Object obj;
                            HellionShieldManager.PrimaryMode primaryMode4;
                            do {
                                if (!it.hasNext()) {
                                    throw new NoSuchElementException("Collection contains no element matching the predicate.");
                                }
                                obj = it.next();
                                primaryMode4 = (HellionShieldManager.PrimaryMode) obj;
                            } while (primaryMode4.getNestedState() != mode5 || !primaryMode4.isEnabled());
                            primaryMode3 = (HellionShieldManager.PrimaryMode) obj;
                        }
                    } else {
                        primaryMode3 = null;
                    }
                    HellionShieldManager.PrimaryMode primaryMode5 = primaryMode3;
                    return new HellionShieldManager.Contract.Swap(idx, primaryMode5 != null && this.getState(primaryMode5.getNestedState()) != primaryMode5);
                } else {
                    return state == primaryMode ? HellionShieldManager.Contract.Ready.INSTANCE : HellionShieldManager.Contract.Toggle.INSTANCE;
                }
            }
        }
    }

    public final HellionShieldManager.PrimaryMode getState(HellionShieldManager.Mode mode) {
        HellionShieldManager.StateData stateData = (HellionShieldManager.StateData) enumMap.get(mode);
        if (stateData != null) {
            HellionShieldManager.StateData stateData2 = stateData;
            long val = System.currentTimeMillis() - stateData2.getTimestamp();
            if (val <= 2500L || stateData2.isEnabled() && val <= 10000L) {
                return stateData2.getNestedState();
            }
        }
        Integer intVal = this.resolveIndex(mode);
        HellionShieldManager.PrimaryMode primaryMode;
        if (intVal != null) {
            int idx = intVal.intValue();
            primaryMode = INSTANCE.resolveItemStackPrimary(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
        } else {
            primaryMode = null;
        }
        return primaryMode;
    }

    public final HellionShieldManager.Tag resolveEntity(Entity entity) {
        Entity entity2 = entity.level().getEntity(entity.getId() + 2);
        ArmorStand armorStand = entity2 instanceof ArmorStand ? (ArmorStand) entity2 : null;
        if (armorStand != null) {
            return INSTANCE.resolveArmorStand(armorStand);
        } else {
            Iterable iterable = this.resolveItems(entity, VALUE_RANGE);
            Collection list = new ArrayList();
            for (Object item : iterable) {
                ArmorStand armorStand2 = (ArmorStand) item;
                if (!INSTANCE.isArmorStand(armorStand2, entity)) {
                    list.add(item);
                }
            }
            Iterator it = ((List) list).iterator();
            HellionShieldManager.Tag tag;
            tag = null;
            while (it.hasNext()) {
                    ArmorStand armorStand3 = (ArmorStand) it.next();
                    HellionShieldManager.Tag tag2 = this.resolveArmorStand(armorStand3);
                    if (tag2 == null) {
                        continue;
                    }
                    tag = tag2;
                    break;
                }
            return tag;
        }
    }

    public static final boolean matchesEntity(Entity entity, ClosedFloatingPointRange closedFloatingPointRange, ArmorStand armorStand) {
        return INSTANCE.computeDistance(armorStand, entity) <= 0.5 && closedFloatingPointRange.contains(armorStand.getY() - entity.getY());
    }

    private HellionShieldManager.Mode resolveItemStack(ItemStack stack) {
        Iterable entries = HellionShieldManager.Mode.getEntries();
        Iterator it = entries.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                HellionShieldManager.Mode mode = (HellionShieldManager.Mode) item;
                if (!mode.getItems().contains(SkyBlockItemUtils.resolveText(stack))) {
                    continue;
                }
                obj = item;
                break;
            }
        return (HellionShieldManager.Mode) obj;
    }

    public final HellionShieldManager.Tag resolveEntityPrimary(Entity entity) {
        long nowMs = System.currentTimeMillis();
        HellionShieldManager.Tag tag = this.resolveEntity(entity);
        if (tag != null) {
            final kotlin.jvm.functions.Function1 captured1 = pair -> HellionShieldManager.isTimestamp(nowMs, (kotlin.Pair) pair);
            entryMap.values().removeIf(((java.util.function.Predicate) arg -> HellionShieldManager.isTransformCallback(captured1, arg)));
            entryMap.put(entity.getId(), TuplesKt.to(tag, nowMs));
            return tag;
        } else {
            Pair pair2 = (Pair) entryMap.get(entity.getId());
            if (pair2 != null) {
                Pair pair3 = pair2;
                pair2 = nowMs - ((Number) pair3.getSecond()).longValue() <= 300L ? pair3 : null;
                if (pair2 != null) {
                    return (HellionShieldManager.Tag) pair2.getFirst();
                }
            }
            return null;
        }
    }

    @Subscribe
    public final void onPost(HandleKeybindsEvent.Post post) {
        enabled = false;
        int idx = count++;
    }

    private HellionShieldManager.Tag resolveArmorStand(ArmorStand armorStand) {
        Component customName = armorStand.getCustomName();
        if (customName != null) {
            String text = customName.getString();
            if (text != null) {
                String str = NebulaRuntime.parseTextSecondary(text);
                if (str != null) {
                    String text2 = StringsKt.trim(str).toString();
                    if (text2 != null) {
                        String text3 = text2;
                        MatchResult match = MATCH_PATTERN.matchEntire(text3);
                        if (match == null) {
                            return null;
                        }
                        MatchResult match2 = match;
                        Destructured destructured = match2.getDestructured();
                        String text4 = (String) destructured.getMatch().getGroupValues().get(1);
                        String text5 = (String) destructured.getMatch().getGroupValues().get(2);
                        String text6 = (String) destructured.getMatch().getGroupValues().get(3);
                        String text7 = (String) destructured.getMatch().getGroupValues().get(4);
                        String text8 = (String) destructured.getMatch().getGroupValues().get(5);
                        String text9 = text4.length() > 0 ? text4 : null;
                        HellionShieldManager.PrimaryMode primaryMode;
                        if (text9 != null) {
                            String text10 = text9;
                            primaryMode = HellionShieldManager.PrimaryMode.valueOf(text10);
                        } else {
                            primaryMode = null;
                        }
                        Integer parsedInt = StringsKt.toIntOrNull(text5);
                        boolean matched = text6.length() > 0;
                        int idx = Integer.parseInt(text7) * 60 + Integer.parseInt(text8);
                        boolean matched2 = matched;
                        Integer intVal = parsedInt;
                        HellionShieldManager.PrimaryMode primaryMode2 = primaryMode;
                        return new HellionShieldManager.Tag(primaryMode2, intVal, matched2, idx);
                    }
                }
            }
        }
        return null;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        enumMap.clear();
        entryMap.clear();
        enabled = false;
    }

    public final Integer resolveIndex(HellionShieldManager.Mode mode) {
        Object obj = null;
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        Iterator it = mode.getItems().iterator();
        Integer intVal;
        intVal = null;
        while (it.hasNext()) {
            String str = (String) it.next();
            Iterable intRange = new IntRange(0, 8);
            Iterator it2 = intRange.iterator();
            obj = null;
            while (it2.hasNext()) {
                    Object item = it2.next();
                    int idx = ((Number) item).intValue();
                    if (!Objects.equals(SkyBlockItemUtils.resolveText(inventory.getItem(idx)), str)) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            Integer intVal2 = (Integer) obj;
            if (intVal2 != null) {
                intVal = intVal2;
                break;
            }
        }
        return intVal;
    }

    public final boolean isState() {
        if (!enabled && count >= 2) {
            HellionShieldManager.Mode mode = this.resolveItemStack(MinecraftAccessor.getPlayer().getMainHandItem());
            if (mode == null) {
                return false;
            } else {
                HellionShieldManager.Mode mode2 = mode;
                HellionShieldManager.StateData stateData = (HellionShieldManager.StateData) enumMap.get(mode2);
                if ((stateData != null) && (stateData.isState())) {
                    return false;
                } else {
                    HellionShieldManager.PrimaryMode state = this.getState(mode2);
                    if (state == null) {
                        return false;
                    } else {
                        HellionShieldManager.PrimaryMode primaryMode = state;
                        if (Objects.equals(PlayerInteractionUtil.useItemDefault(null, 1, null), InteractionResult.FAIL)) {
                            return false;
                        } else {
                            enumMap.put(mode2, new HellionShieldManager.StateData(primaryMode.getState(), System.currentTimeMillis()));
                            enabled = true;
                            count = 0;
                            NebulaChatLogger.logText("Hellion Shield", "Toggling the " + mode2 + " dagger from " + primaryMode);
                            return true;
                        }
                    }
                }
            }
        } else {
            return false;
        }
    }

    private HellionShieldManager.PrimaryMode resolveItemStackPrimary(ItemStack stack) {
        Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                String str = (String) item;
                if (!str.contains("Attuned: ")) {
                    continue;
                }
                obj = item;
                break;
            }
        obj = (String) obj;
        if ((String) obj != null) {
            obj = NebulaRuntime.parseTextSecondary((String) obj);
            if (obj != null) {
                obj = StringsKt.trim((CharSequence) obj).toString();
                if (obj != null) {
                    obj = StringsKt.removePrefix((String) obj, "Attuned: ");
                    if (obj != null) {
                        String text = (String) obj;
                        Iterable entries = HellionShieldManager.PrimaryMode.getEntries();
                        Iterator it2 = entries.iterator();
                        obj = null;
                        while (it2.hasNext()) {
                                Object item2 = it2.next();
                                HellionShieldManager.PrimaryMode primaryMode = (HellionShieldManager.PrimaryMode) item2;
                                if (!StringsKt.equals(primaryMode.name(), text, true)) {
                                    continue;
                                }
                                obj = item2;
                                break;
                            }
                        return (HellionShieldManager.PrimaryMode) obj;
                    }
                }
            }
        }
        return null;
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        if (!startUseItem.isCancelled() && !this.hasState()) {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if (!((hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null) instanceof ArmorStand)) {
                HellionShieldManager.Mode mode = this.resolveItemStack(MinecraftAccessor.getPlayer().getMainHandItem());
                if (mode == null) {
                    return;
                }
                HellionShieldManager.Mode mode2 = mode;
                HellionShieldManager.PrimaryMode state = this.getState(mode2);
                if (state != null) {
                    HellionShieldManager.PrimaryMode state2 = state.getState();
                    if (state2 != null) {
                        HellionShieldManager.PrimaryMode primaryMode = state2;
                        enumMap.put(mode2, new HellionShieldManager.StateData(primaryMode, System.currentTimeMillis()));
                        return;
                    }
                }
                return;
            }
        }
    }

    public static final boolean isTimestamp(long longVal, Pair pair) {
        return longVal - ((Number) pair.getSecond()).longValue() > 300L;
    }

    private double computeDistance(Entity entity, Entity entity2) {
        return Math.hypot(entity.getX() - entity2.getX(), entity.getZ() - entity2.getZ());
    }

    private void processItemStack(ItemStack stack) {
        HellionShieldManager.Mode mode = this.resolveItemStack(stack);
        if (mode != null) {
            HellionShieldManager.Mode mode2 = mode;
            HellionShieldManager.StateData stateData = (HellionShieldManager.StateData) enumMap.get(mode2);
            if (stateData != null) {
                HellionShieldManager.PrimaryMode nestedState2 = stateData.getNestedState();
                if (nestedState2 != null) {
                    HellionShieldManager.PrimaryMode primaryMode = nestedState2;
                    if (this.resolveItemStackPrimary(stack) == primaryMode) {
                        enumMap.remove(mode2);
                    }
                    return;
                }
            }
        }
    }

    public static final boolean isTransformCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    private boolean hasState() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        return (hitResult != null ? hitResult.getType() : null) == HitResult.Type.BLOCK;
    }

    @Subscribe
    public final void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(subTitle.getText().getString())).toString();
        Iterable entries = HellionShieldManager.PrimaryMode.getEntries();
        Iterator it = entries.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                HellionShieldManager.PrimaryMode primaryMode = (HellionShieldManager.PrimaryMode) item;
                if (!Objects.equals(primaryMode.name(), str)) {
                    continue;
                }
                obj = (HellionShieldManager.StateData) item;
                break;
            }
        obj = (HellionShieldManager.PrimaryMode) obj;
        if ((HellionShieldManager.PrimaryMode) obj != null) {
            HellionShieldManager.PrimaryMode primaryMode2 = (HellionShieldManager.PrimaryMode) obj;
            obj = (HellionShieldManager.StateData) enumMap.get(primaryMode2.getNestedState());
            if (obj != null) {
                HellionShieldManager.StateData stateData = (HellionShieldManager.StateData) obj;
                obj = stateData.getNestedState() == primaryMode2 ? stateData : null;
                if (obj != null) {
                    ((HellionShieldManager.StateData)(obj)).setEnabled(true);
                }
            }
        }
    }

    @Subscribe
    public final void onPostAlt(PacketProcessEvent.Post post) {
        Packet packet = post.getPacket();
        switch ((Object) (packet)) {
           case ClientboundContainerSetSlotPacket _ -> {
      if (((ClientboundContainerSetSlotPacket) packet).getContainerId() == 0) {
                    int slot = ((ClientboundContainerSetSlotPacket) packet).getSlot();
                    if ((36 <= slot) && (slot < 45)) {
                        this.processItemStack(((ClientboundContainerSetSlotPacket) packet).getItem());
                    }
                }
           }
           case ClientboundContainerSetContentPacket _ -> {
      if (((ClientboundContainerSetContentPacket) packet).containerId() == 0) {
                    Iterable iterable = ((ClientboundContainerSetContentPacket) packet).items().subList(36, 45);
                    for (Object item : iterable) {
                        ItemStack stack = (ItemStack) item;
                        this.processItemStack(stack);
                    }
                }
           }
           case null, default -> {}
        }
    }

    public static HellionShieldManager.Contract invokeWithDefaults(HellionShieldManager hellionShieldManager, HellionShieldManager.PrimaryMode primaryMode, boolean flag, HellionShieldManager.PrimaryMode primaryMode2, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = true;
        }
        if ((idx & 4) != 0) {
            primaryMode2 = null;
        }
        return hellionShieldManager.resolveTarget(primaryMode, flag, primaryMode2);
    }

    public static final double resolveDistance(HellionShieldManager hellionShieldManager, Entity entity, Entity entity2) {
        return hellionShieldManager.computeDistance(entity, entity2);
    }

    private boolean isArmorStand(ArmorStand armorStand, Entity entity) {
        Entity entity2 = armorStand.level().getEntity(armorStand.getId() - 2);
        if (!(entity2 instanceof LivingEntity)) {
            return false;
        } else {
            LivingEntity livingEntity = (entity2 instanceof LivingEntity ? (LivingEntity) entity2 : null);
            return livingEntity != entity && !(livingEntity instanceof ArmorStand) && this.computeDistance(livingEntity, armorStand) <= 2.0;
        }
    }

    public final HellionShieldManager.Contract resolveEntitySecondary(Entity entity) {
        HellionShieldManager.Tag tag = this.resolveEntityPrimary(entity);
        if (tag != null) {
            HellionShieldManager.PrimaryMode attunement = tag.getAttunement();
            if (attunement != null) {
                HellionShieldManager.PrimaryMode primaryMode = attunement;
                return invokeWithDefaults(INSTANCE, primaryMode, entity instanceof Blaze, null, 4, null);
            }
        }
        return null;
    }

    public final List resolveItems(Entity entity, ClosedFloatingPointRange closedFloatingPointRange) {
        AABB bounds = entity.getBoundingBox().inflate(0.5, ((Number) closedFloatingPointRange.getEndInclusive()).doubleValue(), 0.5);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, HellionShieldManager.Holder.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> HellionShieldManager.matchesEntity(entity, closedFloatingPointRange, (ArmorStand) armorStand)));
        return SequencesKt.toList(SequencesKt.sortedWith(sequence2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            ArmorStand cmpArmorStand = (ArmorStand) _cmpA1;
            Comparable cmpComparable = HellionShieldManager.resolveDistance(HellionShieldManager.INSTANCE, cmpArmorStand, (entity));
            cmpArmorStand = (ArmorStand) _cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, HellionShieldManager.resolveDistance(HellionShieldManager.INSTANCE, cmpArmorStand, (entity)));
        })));
    }

    public static enum Mode {

        FIRE(CollectionsKt.listOf(new String[] { "HEARTFIRE_DAGGER", "BURSTFIRE_DAGGER", "FIREDUST_DAGGER" })), DARK(CollectionsKt.listOf(new String[] { "HEARTMAW_DAGGER", "BURSTMAW_DAGGER", "MAWDUST_DAGGER" }));

        public final List items;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries getEntries() {
            return ENTRIES;
        }

        public final List getItems() {
            return this.items;
        }

        private Mode(List items2) {
            this.items = items2;
        }


    }

    public static final class Tag {

        public final HellionShieldManager.PrimaryMode attunement;

        public final Integer hits;

        public final boolean immune;

        public final int secondsLeft;

        public final HellionShieldManager.PrimaryMode getAttunement() {
            return this.attunement;
        }

        public final boolean isImmune() {
            return this.immune;
        }

        public final int getSecondsLeft() {
            return this.secondsLeft;
        }

        public Tag(HellionShieldManager.PrimaryMode attunement2, Integer hits2, boolean immune2, int secondsLeft2) {
            this.attunement = attunement2;
            this.hits = hits2;
            this.immune = immune2;
            this.secondsLeft = secondsLeft2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof HellionShieldManager.Tag)) {
                return false;
            } else {
                HellionShieldManager.Tag tag = (HellionShieldManager.Tag) other;
                if (this.attunement != tag.attunement) {
                    return false;
                } else if (!Objects.equals(this.hits, tag.hits)) {
                    return false;
                } else {
                    return !(this.immune != tag.immune) && (this.secondsLeft == tag.secondsLeft);
                }
            }
        }

        @Override
        public String toString() {
            int secondsLeft2 = this.secondsLeft;
            boolean immune2 = this.immune;
            Integer hits2 = this.hits;
            HellionShieldManager.PrimaryMode attunement2 = this.attunement;
            return "Tag(attunement=" + attunement2 + ", hits=" + hits2 + ", immune=" + immune2 + ", secondsLeft=" + secondsLeft2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.attunement == null ? 0 : this.attunement.hashCode();
            idx = idx * 31 + (this.hits == null ? 0 : this.hits.hashCode());
            idx = idx * 31 + Boolean.hashCode(this.immune);
            return idx * 31 + Integer.hashCode(this.secondsLeft);
        }

        public final Integer getHits() {
            return this.hits;
        }
    }

    public interface Contract {

        public static final class Swap implements HellionShieldManager.Contract {

            public final int slot;

            public final boolean leaveToggle;

            public Swap(int slot2, boolean leaveToggle2) {
                this.slot = slot2;
                this.leaveToggle = leaveToggle2;
            }

            public final int getSlot() {
                return this.slot;
            }

            public final boolean isLeaveToggle() {
                return this.leaveToggle;
            }

            @Override
            public String toString() {
                return "Swap(slot=" + this.slot + ", leaveToggle=" + this.leaveToggle + ")";
            }

            @Override
            public int hashCode() {
                int idx = Integer.hashCode(this.slot);
                return idx * 31 + Boolean.hashCode(this.leaveToggle);
            }

            @Override
            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                } else if (!(other instanceof HellionShieldManager.Contract.Swap)) {
                    return false;
                } else {
                    HellionShieldManager.Contract.Swap swap = (HellionShieldManager.Contract.Swap) other;
                    return !(this.slot != swap.slot) && (this.leaveToggle == swap.leaveToggle);
                }
            }
        }

        public static final class Ready implements HellionShieldManager.Contract {

            public static final HellionShieldManager.Contract.Ready INSTANCE = new HellionShieldManager.Contract.Ready();

            @Override
            public String toString() {
                return "Ready";
            }

            @Override
            public int hashCode() {
                return 63829730;
            }

            @Override
            public boolean equals(Object other) {
                return (this == other) || (other instanceof HellionShieldManager.Contract.Ready);
            }
        }

        public static final class Wait implements HellionShieldManager.Contract {

            public static final HellionShieldManager.Contract.Wait INSTANCE = new HellionShieldManager.Contract.Wait();

            @Override
            public String toString() {
                return "Wait";
            }

            @Override
            public int hashCode() {
                return -690532266;
            }

            @Override
            public boolean equals(Object other) {
                return (this == other) || (other instanceof HellionShieldManager.Contract.Wait);
            }
        }

        public static final class Toggle implements HellionShieldManager.Contract {

            public static final HellionShieldManager.Contract.Toggle INSTANCE = new HellionShieldManager.Contract.Toggle();

            @Override
            public String toString() {
                return "Toggle";
            }

            @Override
            public int hashCode() {
                return 2045396469;
            }

            @Override
            public boolean equals(Object other) {
                return (this == other) || (other instanceof HellionShieldManager.Contract.Toggle);
            }
        }
    }

    public static enum PrimaryMode {

        ASHEN(HellionShieldManager.Mode.FIRE, true), AURIC(HellionShieldManager.Mode.FIRE, false), SPIRIT(HellionShieldManager.Mode.DARK, true), CRYSTAL(HellionShieldManager.Mode.DARK, false);

        public final HellionShieldManager.Mode nestedState;

        public final boolean enabled;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public final HellionShieldManager.PrimaryMode getState() {
            Iterable entries = getEntries();
            for (Object item : entries) {
                HellionShieldManager.PrimaryMode primaryMode = (HellionShieldManager.PrimaryMode) item;
                if (primaryMode.nestedState == this.nestedState && primaryMode != this) {
                    return (HellionShieldManager.PrimaryMode) item;
                }
            }
            throw new NoSuchElementException("Collection contains no element matching the predicate.");
        }

        public final HellionShieldManager.Mode getNestedState() {
            return this.nestedState;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }

        public final HellionShieldManager.PrimaryMode getStatePrimary() {
            return switch(this) {
                case ASHEN ->
                    SPIRIT;
                case SPIRIT ->
                    AURIC;
                case AURIC ->
                    CRYSTAL;
                case CRYSTAL ->
                    ASHEN;
                default ->
                    throw new NoWhenBranchMatchedException();
            };
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        private PrimaryMode(HellionShieldManager.Mode nestedState2, boolean enabled2) {
            this.nestedState = nestedState2;
            this.enabled = enabled2;
        }


        
    }


    public static final class StateData {

        public final HellionShieldManager.PrimaryMode nestedState;

        public final long timestamp;

        public boolean enabled;

        public StateData(HellionShieldManager.PrimaryMode nestedState2, long timestamp2) {
            this.nestedState = nestedState2;
            this.timestamp = timestamp2;
        }

        public final HellionShieldManager.PrimaryMode getNestedState() {
            return this.nestedState;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final void setEnabled(boolean enabled2) {
            this.enabled = enabled2;
        }

        public final boolean isState() {
            return !this.enabled && System.currentTimeMillis() - this.timestamp <= 2500L;
        }
    }

    public static final class Holder implements Function1 {

        public static final HellionShieldManager.Holder INSTANCE = new HellionShieldManager.Holder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }
}
