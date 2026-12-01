package zip.nebula.client.feature.failsafes.detector;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.party.SkyBlockPartyTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
public final class PlayerGriefingFailsafeFeature implements FailsafeDetector, FeatureBase {

    public static final PlayerGriefingFailsafeFeature INSTANCE = new PlayerGriefingFailsafeFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final String PLAYER_GRIEFING_LABEL = "Player Griefing";

    public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);

    public static final SliderSetting playerRadiusSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 3.0, "Player Radius", "When to consider a player as 'nearby'", 1.0, 5.0, 1, null, null, null, 448, null);

    public static int count;

    public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(20, DurationUnit.SECONDS));

    private List resolveItems() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Vec3 vec = player.position();
            if (vec != null) {
                Vec3 vec2 = vec;
                double value = this.getPlayerRadius().doubleValue();
                boolean flag = false;
                AABB bounds = new AABB(vec2.x - value - (double) 1, vec2.y - value - (double) 1, vec2.z - value - (double) 1, vec2.x + value + (double) 1, vec2.y + value + (double) 1, vec2.z + value + (double) 1);
                boolean matched = false;
                Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                boolean matched2 = false;
                List list = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, PlayerGriefingFailsafeFeature.FallbackActionCallback.INSTANCE), new PlayerGriefingFailsafeFeature.SecondaryActionCallback(vec2, value)), ((kotlin.jvm.functions.Function1) remotePlayer -> PlayerGriefingFailsafeFeature.canHandleRemotePlayer((RemotePlayer) remotePlayer))));
                double value2 = 4.0;
                AABB bounds2 = new AABB(vec2.x - value2 - (double) 1, vec2.y - value2 - (double) 1, vec2.z - value2 - (double) 1, vec2.x + value2 + (double) 1, vec2.y + value2 + (double) 1, vec2.z + value2 + (double) 1);
                Sequence sequence2 = MobHeadTextureUtil.resolveSequenceForBounds(bounds2);
                Sequence sequence3 = SequencesKt.filter(SequencesKt.filter(sequence2, PlayerGriefingFailsafeFeature.ExtraActionCallback.INSTANCE), new PlayerGriefingFailsafeFeature.AuxiliaryActionCallback(vec2, value2));
                double value3 = 4.0;
                matched = false;
                AABB bounds3 = new AABB(vec2.x - value3 - (double) 1, vec2.y - value3 - (double) 1, vec2.z - value3 - (double) 1, vec2.x + value3 + (double) 1, vec2.y + value3 + (double) 1, vec2.z + value3 + (double) 1);
                matched2 = false;
                Sequence sequence4 = MobHeadTextureUtil.resolveSequenceForBounds(bounds3);
                List list2 = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(sequence4, PlayerGriefingFailsafeFeature.AltActionCallback.INSTANCE), new PlayerGriefingFailsafeFeature.ActionCallback(vec2, value3)));
                HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                Entity entity = hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null;
                flag = BlockMiningController.INSTANCE.isRunning() || MinecraftAccessor.getInstance().options.keyAttack.isDown();
                Iterable iterable = list;
                boolean matched3;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    matched3 = false;
                } else {
                    Iterator it = iterable.iterator();
                    matched3 = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        RemotePlayer remotePlayer2 = (RemotePlayer) obj;
                        if (MinecraftAccessor.getPlayer().getBoundingBox().inflate(0.5, 0.5, 0.5).intersects(remotePlayer2.getBoundingBox())) {
                            matched3 = true;
                            break;
                        }
                    }
                }
                boolean matched4 = matched3;
                matched = entity instanceof Player && MobHeadTextureUtil.matchesPlayerPrimary((Player) entity);
                Iterable iterable2 = list2;
                boolean matched5;
                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                    matched5 = false;
                } else {
                    Iterator it2 = iterable2.iterator();
                    matched5 = false;
                    while (it2.hasNext()) {
                        Object item2 = it2.next();
                        ArmorStand armorStand = (ArmorStand) item2;
                        if (INSTANCE.canHandleArmorStand(armorStand, list2)) {
                            matched5 = true;
                            break;
                        }
                    }
                }
                boolean matched6 = matched5;
                matched2 = matched4 || flag && (matched || entity instanceof AbstractHorse && SequencesKt.contains(sequence3, entity) || CollectionsKt.any(list) && SequencesKt.any(sequence3) || entity instanceof ArmorStand && matched6);
                if (!matched2) {
                    return CollectionsKt.emptyList();
                }
                Iterable iterable3 = list;
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));
                for (Object item : iterable3) {
                    RemotePlayer remotePlayer3 = (RemotePlayer) item;
                    list3.add(remotePlayer3.getDisplayName().getString());
                }
                List list4 = CollectionsKt.toMutableList((List) list3);
                if (matched && !CollectionsKt.contains(list, entity)) {
                    list4.add(((Player) entity).getDisplayName().getString());
                }
                return list4;
            }
        }
        return CollectionsKt.emptyList();
    }

    @Override
    public String getFailsafeName() {
        return PLAYER_GRIEFING_LABEL;
    }

    public static final Unit resolveGriefingFailsafe() {
        INSTANCE.resetDetector();
        return Unit.INSTANCE;
    }

    public static final boolean shouldFailsafeReady() {
        return INSTANCE.resolveItems().isEmpty();
    }


    private Number getPlayerRadius() {
        return (Number) playerRadiusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final boolean canHandleRemotePlayer(RemotePlayer remotePlayer) {
        UUID uuid = remotePlayer.getUUID();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return !Objects.equals(uuid, player != null ? player.getUUID() : null) && MobHeadTextureUtil.matchesPlayerPrimary(remotePlayer) && !SkyBlockPartyTracker.INSTANCE.matchesText(NebulaRuntime.parseTextSecondary(remotePlayer.getName().getString()));
    }



    public static final Unit resolveEntry(MacroBase macroBase) {
        DesktopNotificationService.INSTANCE.processText(INSTANCE.getFailsafeName(), "Failed to warp to private island. Disabling macro.");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    @Override
    public void triggerFailsafe(Object obj) {
        FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 100, obj);
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            MacroBase macroBase = activeMacro;
            SkyblockMacroBase skyblockMacroBase = macroBase instanceof SkyblockMacroBase ? (SkyblockMacroBase) macroBase : null;
            if (skyblockMacroBase != null && skyblockMacroBase.canReturnBack()) {
                SkyblockMacroBase.swapLobbyWithDefaults(skyblockMacroBase, null, ((kotlin.jvm.functions.Function0) () -> PlayerGriefingFailsafeFeature.resolveEntry(macroBase)), ((kotlin.jvm.functions.Function0) PlayerGriefingFailsafeFeature::resolveGriefingFailsafe), 1, null);
            } else {
                NebulaChatLogger.processTextPrimary(this.getFailsafeName(), "No return route configured, pausing until griefer leaves.");
                macroBase.pause(MacroInterruptType.GRIEFER);
                TickSchedulerUtils.waitUntil(TickScheduler.COMPANION.getPreTickScheduler(), ((kotlin.jvm.functions.Function0) PlayerGriefingFailsafeFeature::shouldFailsafeReady), DurationKt.toDuration(10, DurationUnit.SECONDS), ((kotlin.jvm.functions.Function0) () -> PlayerGriefingFailsafeFeature.resolveEntrySecondary(macroBase)), ((kotlin.jvm.functions.Function0) () -> PlayerGriefingFailsafeFeature.resolveGrieferLeft(macroBase)));
            }
        }
    }



    @Override
    public void resetDetector() {
        count = 0;
    }

    @Override
    public boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }


    @Override
    public SettingCategory getSettingCategory() {
        return failsafeSetting;
    }


    private boolean canHandleArmorStand(ArmorStand armorStand, List list) {
        boolean flag = false;
        boolean matched = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            List list2 = MobHeadTextureUtil.resolveItemsForPlayer(player);
            if (list2 != null) {
                List list3 = list2;
                ItemStack itemBySlot = armorStand.getItemBySlot(EquipmentSlot.HEAD);
                if (!itemBySlot.isEmpty() && Objects.equals(itemBySlot.getItem(), Items.BANNER.white()) && Objects.equals(SkyBlockItemUtils.resolveText(itemBySlot), "TOTEM_OF_CORRUPTION")) {
                    Iterable iterable = list;
                    boolean matched2;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched2 = false;
                    } else {
                        Iterator it = iterable.iterator();
                        matched2 = false;
                        while (it.hasNext()) {
                            label76: {
                                Object obj = it.next();
                                ArmorStand armorStand2 = (ArmorStand) obj;
                                if (!Objects.equals(armorStand2, armorStand) && armorStand2.position().distanceTo(armorStand.position()) <= 0.3) {
                                    label72: {
                                        String str = NebulaRuntime.parseTextSecondary(armorStand2.getName().getString());
                                        if (str.contains("Owner:")) {
                                            Iterable iterable2 = list3;
                                            boolean matched3;
                                            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                                                matched3 = true;
                                            } else {
                                                Iterator it2 = iterable2.iterator();
                                                matched3 = true;
                                                while (it2.hasNext()) {
                                                    Object item = it2.next();
                                                    String text = (String) item;
                                                    if (str.contains("Owner: " + text)) {
                                                        matched3 = false;
                                                        break;
                                                    }
                                                }
                                            }
                                            if (matched3) {
                                                flag = true;
                                                break label72;
                                            }
                                        }
                                        flag = false;
                                    }
                                    if (flag) {
                                        matched = true;
                                        break label76;
                                    }
                                }
                                matched = false;
                            }
                            if (matched) {
                                matched2 = true;
                                break;
                            }
                        }
                    }
                    return matched2;
                }
                return false;
            }
        }
        return false;
    }











    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            MacroBase macroBase = activeMacro;
            if (!macroBase.isPausedOrTravelling() && macroBase.isInCriticalAction() && !FailsafeWarpDetector.INSTANCE.isCooldownTimer()) {
                Iterable items = FailsafeWarpDetector.INSTANCE.getItems();
                int idx = 0;
                boolean flag;
                if (items instanceof Collection && ((Collection) items).isEmpty()) {
                    flag = false;
                } else {
                    label95: {
                        for (Object item : items) {
                            FailsafeWarpDetector.IgnoredTeleport ignoredTeleport = (FailsafeWarpDetector.IgnoredTeleport) item;
                            if (MinecraftAccessor.getPlayer().position().distanceTo(new Vec3(ignoredTeleport.getX(), ignoredTeleport.getY(), ignoredTeleport.getZ())) < 10.0) {
                                flag = true;
                                break label95;
                            }
                        }
                        flag = false;
                    }
                }
                if (!flag) {
                    if (!CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
                        return;
                    }
                    if (MinecraftAccessor.getInstance().gui.screen() != null) {
                        if (count > 0) {
                            int index = count;
                            count = index + -1;
                        }
                        return;
                    }
                    List list = this.resolveItems();
                    if (!list.isEmpty()) {
                        count += 2;
                        if (count >= 80) {
                            count = 0;
                            this.triggerFailsafe(MapsKt.mapOf(TuplesKt.to("players", list)));
                        }
                    } else if (count > 0) {
                        idx = count;
                        count = idx + -1;
                    }
                    return;
                }
            }
        }
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(PlayerGriefingFailsafeFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(PlayerGriefingFailsafeFeature.class, "playerRadius", "getPlayerRadius()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    public static final Unit resolveEntrySecondary(MacroBase macroBase) {
        String str = "Griefer is still nearby. Warping out to private island and disabling the macro.";
        NebulaChatLogger.processTextSecondary(INSTANCE.getFailsafeName(), str);
        DesktopNotificationService.INSTANCE.processText(INSTANCE.getFailsafeName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.ERROR);
        NebulaChatLogger.valueWithDefaults("/is", false, 2, null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveGrieferLeft(MacroBase macroBase) {
        NebulaChatLogger.processText(INSTANCE.getFailsafeName(), "Griefer left, resuming the macro.");
        macroBase.unpause(MacroInterruptType.GRIEFER);
        INSTANCE.resetDetector();
        return Unit.INSTANCE;
    }


    public static final class ActionCallback implements Function1 {

        public final Vec3 position;

        public final double amount;

        public ActionCallback(Vec3 position2, double amount2) {
            this.position = position2;
            this.amount = amount2;
        }

        public final Boolean computeDistance(Entity entity) {
            return entity.position().distanceTo(this.position) < this.amount;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeDistance((Entity) obj);
        }
    }

    public static final class SecondaryActionCallback implements Function1 {

        public final Vec3 position;

        public final double amount;

        public SecondaryActionCallback(Vec3 position2, double amount2) {
            this.position = position2;
            this.amount = amount2;
        }

        public final Boolean computeDistance(Entity entity) {
            return entity.position().distanceTo(this.position) < this.amount;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeDistance((Entity) obj);
        }
    }

    public static final class AltActionCallback implements Function1 {

        public static final PlayerGriefingFailsafeFeature.AltActionCallback INSTANCE = new PlayerGriefingFailsafeFeature.AltActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class FallbackActionCallback implements Function1 {

        public static final PlayerGriefingFailsafeFeature.FallbackActionCallback INSTANCE = new PlayerGriefingFailsafeFeature.FallbackActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof RemotePlayer;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class ExtraActionCallback implements Function1 {

        public static final PlayerGriefingFailsafeFeature.ExtraActionCallback INSTANCE = new PlayerGriefingFailsafeFeature.ExtraActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof AbstractHorse;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class AuxiliaryActionCallback implements Function1 {

        public final Vec3 position;

        public final double amount;

        public AuxiliaryActionCallback(Vec3 position2, double amount2) {
            this.position = position2;
            this.amount = amount2;
        }

        public final Boolean computeDistance(Entity entity) {
            return entity.position().distanceTo(this.position) < this.amount;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeDistance((Entity) obj);
        }
    }
}
