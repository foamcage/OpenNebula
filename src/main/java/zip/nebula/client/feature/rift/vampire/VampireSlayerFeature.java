package zip.nebula.client.feature.rift.vampire;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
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
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.slayer.BloodfiendSlayerFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.entity.SkullTextureResolver;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class VampireSlayerFeature implements FeatureBase {

    public static final VampireSlayerFeature INSTANCE = new VampireSlayerFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory vampireSlayerCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Vampire Slayer", null, 2, null);

    public static final ToggleSetting autoHealSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Heal", null, null, null, 28, null);

    public static final SliderSetting autoHealPercentageSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 50, "Auto Heal Percentage", "Use a Healing Melon below this health percentage.", 1, 100, 0, null, ((kotlin.jvm.functions.Function0) VampireSlayerFeature::shouldVampireSlayer), null, 352, null);

    public static final ToggleSetting autoSteakSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Steak", null, null, null, 28, null);

    public static final ToggleSetting autoHolyIceSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Holy Ice", null, null, null, 28, null);

    public static final SliderSetting holyIceDelaySetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0.7, "Holy Ice Delay", "Use Holy Ice when Twinclaws has this many seconds remaining.", 0.1, 2.0, 1, null, ((kotlin.jvm.functions.Function0) VampireSlayerFeature::shouldVampireSlayerNow), null, 320, null);

    public static final CooldownTimer cooldownTimer;

    public static final CooldownTimer activeCooldownTimer;

    public static LivingEntity livingEntity;

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));

    public static boolean active;

    public static boolean currentActive;

    public static boolean primaryActive;

    public static Double factor;

    public static int counter;

    public static final Regex DURATION_SECONDS_REGEX = new Regex("TWINCLAWS\\s+(\\d+(?:\\.\\d+)?)s", RegexOption.IGNORE_CASE);

    public static final List ITEMS;

    public static final boolean shouldVampireSlayer() {
        return !INSTANCE.getAutoHeal();
    }

    public static final Unit handleActionCallback(boolean flag, Function0 action, int idx, Function0 action2) {
        if (!currentActive) {
            return Unit.INSTANCE;
        } else if (flag && !BloodfiendSlayerFeature.INSTANCE.isSlayerReadySecondary()) {
            INSTANCE.updateVampireSlayerSafe();
            return Unit.INSTANCE;
        } else {
            InputController.INSTANCE.rightClick();
            primaryActive = true;
            action.invoke();
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, ((kotlin.jvm.functions.Function0) () -> VampireSlayerFeature.dispatchActionCallback(action2)), 2, null);
            return Unit.INSTANCE;
        }
    }

    @Subscribe
    private void onSecondaryVariant(PlayerInteractionEvent.SecondaryVariant secondaryVariant) {
        this.updateVampireSlayerNow();
    }

    public final boolean canVampireSlayer(int idx) {
        if ((0 <= idx) && (idx < 9)) {
            boolean flag;
            label40: {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    Inventory inventory = player.getInventory();
                    if (inventory != null) {
                        ItemStack itemStack = inventory.getItem(idx);
                        if (itemStack != null) {
                            String str = SkyBlockItemUtils.resolveText(itemStack);
                            if (str != null) {
                                String text = str;
                                List list = ITEMS;
                                flag = list.contains(text);
                                break label40;
                            }
                        }
                    }
                }
                flag = false;
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    @Subscribe
    private void onEntityAttack(PlayerInteractionEvent.EntityAttack entityAttack) {
        this.updateVampireSlayerNow();
    }

    public final boolean isCurrentActive() {
        return currentActive;
    }

    public static final boolean shouldVampireSlayerNow() {
        return !INSTANCE.getAutoHolyIce();
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    private void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        if (!startAttack.isCancelled()) {
            HitResult hitResult = startAttack.getHitResult();
            Entity entity = hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null;
            if (currentActive) {
                startAttack.cancel();
            } else {
                boolean isSlayerReady = BloodfiendSlayerFeature.INSTANCE.isSlayerReady();
                if (isSlayerReady) {
                    if (!BloodfiendSlayerFeature.INSTANCE.isSlayerReadySecondary()) {
                        return;
                    }
                } else if (!this.getAutoSteak() || !VampireSlayerAutoImpelFeature.INSTANCE.hasAutoImpelNow() || MinecraftAccessor.getInstance().gui.screen() != null || MinecraftAccessor.getInstance().gui.overlay() != null) {
                    return;
                }
                if (entity instanceof LivingEntity) {
                    LivingEntity livingEntity2 = (entity instanceof LivingEntity ? (LivingEntity) entity : null);
                    if (MobHeadTextureUtil.matchesEntityAlt(livingEntity2) && !(livingEntity2.getHealth() <= 0.0F) && SkullTextureResolver.INSTANCE.canHandleEntityPrimary(livingEntity2)) {
                        Integer intVal = this.resolveLivingEntity(livingEntity2, isSlayerReady);
                        VampireWeaponType vampireWeaponType = this.resolveVampireWeaponTypeAlt(livingEntity2, intVal);
                        Integer intVal2 = this.resolveVampireWeaponType(vampireWeaponType, intVal);
                        if (intVal2 != null) {
                            int idx = intVal2;
                            if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == idx || !HotbarSlotStack.INSTANCE.isENABLED() && DungeonSwapQueue.INSTANCE.shouldPendingQueue(idx)) {
                                if (vampireWeaponType == VampireWeaponType.STAKE) {
                                    startAttack.cancel();
                                    if (!this.isLivingEntity(livingEntity2)) {
                                        return;
                                    }
                                }
                                this.handleVampireWeaponType(vampireWeaponType, livingEntity2, idx);
                            } else {
                                startAttack.cancel();
                            }
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    private void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
        if (tabListUpdateEvent.isState()) {
            if (!VampireSlayerAutoImpelFeature.INSTANCE.hasAutoImpelNow()) {
                factor = null;
            } else {
                for (Component component : ((Iterable<Component>)(tabListUpdateEvent.getItems()))) {
                    String str = NebulaRuntime.parseTextSecondary(component.getString());
                    Double value = VampireSlayerFeature.KarambitWeaponHelper.resolveTextNow(str);
                    if (value != null) {
                        String text;
                        label60: {
                            LocalPlayer player = MinecraftAccessor.getPlayer();
                            if (player != null) {
                                ItemStack mainHandItem = player.getMainHandItem();
                                if (mainHandItem != null) {
                                    text = SkyBlockItemUtils.resolveText(mainHandItem);
                                    break label60;
                                }
                            }
                            text = null;
                        }
                        String text2 = text;
                        if (counter < 20) {
                            NebulaChatLogger.logText("Vampire Damage", "Ignored tab \"" + str + "\" sampled without a settled Rift weapon (holding " + text2 + ")");
                            return;
                        }
                        Double value2 = factor;
                        factor = value;
                        Double value3 = factor;
                        NebulaChatLogger.logText("Vampire Damage", "Updated from tab \"" + str + "\" holding " + text2 + ": base=" + value2 + " -> " + value3);
                        return;
                    }
                    if (KotlinStdlib.containsChar(str, '\ue01e', false, 2) || str.contains("Rift Damage")) {
                        NebulaChatLogger.logText("Vampire Damage", "Could not parse tab damage line: \"" + str + "\"");
                    }
                }
                Iterable primaryItems = tabListUpdateEvent.getPrimaryItems();
                boolean flag;
                if (primaryItems instanceof Collection && ((Collection) primaryItems).isEmpty()) {
                    flag = false;
                } else {
                    label95: {
                        for (Object item : primaryItems) {
                            Component component2 = (Component) item;
                            if (VampireSlayerFeature.KarambitWeaponHelper.resolveTextNow(NebulaRuntime.parseTextSecondary(component2.getString())) != null) {
                                flag = true;
                                break label95;
                            }
                        }
                        flag = false;
                    }
                }
                if (flag) {
                    NebulaChatLogger.logText("Vampire Damage", "Damage stat removed from tab, clearing base=" + factor);
                    factor = null;
                }
            }
        }
    }

    private void handleVampireWeaponType(VampireWeaponType vampireWeaponType, LivingEntity livingEntity2, int idx) {
        Object obj = null;
        switch(vampireWeaponType) {
            case STAKE:
                LivingEntity livingEntity3;
                label31: {
                    active = false;
                    if ((double) livingEntity2.getHealth() <= MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity2) * 0.2) {
                        label28: {
                            LocalPlayer player = MinecraftAccessor.getPlayer();
                            if (player != null) {
                                Inventory inventory = player.getInventory();
                                if (inventory != null) {
                                    ItemStack itemStack = inventory.getItem(idx);
                                    if (itemStack != null) {
                                        obj = SkyBlockItemUtils.resolveText(itemStack);
                                        break label28;
                                    }
                                }
                            }
                            obj = null;
                        }
                        if (Objects.equals(obj, "SHARP_STEAK_STAKE")) {
                            livingEntity3 = livingEntity2;
                            break label31;
                        }
                    }
                    livingEntity3 = null;
                }
                livingEntity = livingEntity3;
                timeoutTimer.reset();
                break;
            case SHARP_STAKE:
                active = false;
        }
    }

    public final Integer getVampireSlayer() {
        SkyBlockMenuHelper skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
        String[] strs = new String[] { "SHARP_STEAK_STAKE" };
        Integer intVal = skyBlockMenuHelper.resolveCount(strs);
        if (intVal == null) {
            skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
            strs = new String[] { "STEAK_STAKE" };
            intVal = skyBlockMenuHelper.resolveCount(strs);
        }
        return intVal;
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (VampireSlayerAutoImpelFeature.INSTANCE.hasAutoImpelNow()) {
            counter = this.canVampireSlayer(MinecraftAccessor.getPlayer().getInventory().getSelectedSlot()) ? Math.min(counter + 1, 20) : 0;
            if (!VampireSlayerAutoImpelFeature.INSTANCE.isCachedActive()) {
                this.handleVampireSlayer(BloodfiendSlayerFeature.INSTANCE.isSlayerReady());
            }
        }
    }


    private boolean hasTimestamp(Long longVal) {
        String str;
        label42: {
            ArmorStand secondaryArmorStand = SlayerBossEntityTracker.INSTANCE.getSecondaryArmorStand();
            if (secondaryArmorStand != null) {
                Component customName = secondaryArmorStand.getCustomName();
                if (customName != null) {
                    str = customName.getString();
                    break label42;
                }
            }
            str = null;
        }
        String text = str;
        long val = longVal != null ? longVal : (long) (this.getHolyIceDelay().doubleValue() * (double) 1000);
        if (text != null) {
            Long val2 = this.parseText(text);
            if (val2 != null) {
                long val3 = val2.longValue();
                return val3 <= val;
            }
        }
        return false;
    }

    public static boolean canVampireSlayerFeature(VampireSlayerFeature vampireSlayerFeature, Long longVal, int idx, Object obj) {
        if ((idx & 1) != 0) {
            longVal = null;
        }
        return vampireSlayerFeature.hasTimestamp(longVal);
    }

    public static void handleVampireSlayerFeature(VampireSlayerFeature vampireSlayerFeature, int idx, Function0 action, boolean flag, int index, Object obj) {
        if ((index & 4) != 0) {
            flag = false;
        }
        vampireSlayerFeature.handleActionCallback(idx, action, flag);
    }

    private void handleStatusTracker(MacroBase macroBase) {
        if (VampireSlayerAutoImpelFeature.INSTANCE.hasAutoImpelNow() && !MinecraftAccessor.getInstance().options.keyAttack.isDown()) {
            if (macroBase != BloodfiendSlayerFeature.INSTANCE || BloodfiendSlayerFeature.INSTANCE.isSlayerReadySecondary()) {
                if (macroBase == null || MacroLifecycleManager.INSTANCE.getActiveMacro() == macroBase && !macroBase.isPaused()) {
                    if (macroBase != null || MacroLifecycleManager.INSTANCE.getActiveMacro() == null && InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyAttack)) {
                        MinecraftAccessor.getInstance().options.keyAttack.setDown(true);
                    }
                }
            }
        }
    }

    private Number getAutoHealPercentage() {
        return (Number) autoHealPercentageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }




    private Long parseText(String str) {
        MatchResult match = KotlinStringUtils.regexFind(DURATION_SECONDS_REGEX, NebulaRuntime.parseTextSecondary(str));
        if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
                String text = (String) groups.get(1);
                if (text != null) {
                    Double parsedDouble = StringsKt.toDoubleOrNull(text);
                    if (parsedDouble != null) {
                        return (long) (parsedDouble * (double) 1000);
                    }
                }
            }
        }
        return null;
    }

    public final Integer resolveLivingEntity(LivingEntity livingEntity2) {
        if (livingEntity2 != null && MobHeadTextureUtil.matchesEntityAlt(livingEntity2) && !(livingEntity2.getHealth() <= 0.0F) && SkullTextureResolver.INSTANCE.canHandleEntityPrimary(livingEntity2)) {
            Integer intVal = this.resolveLivingEntity(livingEntity2, true);
            return this.resolveVampireWeaponType(this.resolveVampireWeaponTypeAlt(livingEntity2, intVal), intVal);
        } else {
            return null;
        }
    }

    private boolean isLivingEntity(LivingEntity livingEntity2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            Input keyPresses = player2.input.keyPresses;
            player2.connection.send(new ServerboundPlayerInputPacket(new Input(keyPresses.forward(), keyPresses.backward(), keyPresses.left(), keyPresses.right(), keyPresses.jump(), true, keyPresses.sprint())));
            boolean flag;
            try {
                flag = PlayerInteractionUtil.attackEntity(livingEntity2);
            } finally {
                player2.connection.send(new ServerboundPlayerInputPacket(keyPresses));
            }
            return flag;
        }
    }

    public static final Unit handleStatusTracker(boolean flag, MacroBase macroBase) {
        if (primaryActive) {
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
        }
        primaryActive = false;
        HotbarSlotStack.INSTANCE.setENABLED(false);
        currentActive = false;
        if (flag) {
            INSTANCE.handleStatusTracker(macroBase);
        }
        return Unit.INSTANCE;
    }


    private Number getHolyIceDelay() {
        return (Number) holyIceDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return vampireSlayerCategory;
    }







    private void handleVampireSlayer(boolean flag) {
        if (!currentActive) {
            if (MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null && !HotbarSlotStack.INSTANCE.isENABLED() && !HotbarSwapManager.INSTANCE.isState()) {
                if (!flag) {
                    MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
                    if (!(activeMacro != null) || (activeMacro.shouldReturnBack())) {
                        if (this.getAutoHolyIce() && CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null) && canVampireSlayerFeature(this, null, 1, null)) {
                            String[] strs = new String[] { "HOLY_ICE" };
                            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                            if (intVal != null) {
                                int idx = intVal.intValue();
                                handleVampireSlayerFeature(INSTANCE, idx, ((kotlin.jvm.functions.Function0) () -> { ((CooldownTimer) (activeCooldownTimer)).reset(); return kotlin.Unit.INSTANCE; }), false, 4, null);
                                return;
                            }
                        }
                        if (this.getAutoHeal() && !Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Wizard Brawl") && CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null) && CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null)) {
                            if (!((double) MinecraftAccessor.getPlayer().getHealth() / MobHeadTextureUtil.resolveDistanceForEntityPrimary(MinecraftAccessor.getPlayer()) >= this.getAutoHealPercentage().doubleValue() / 100.0)) {
                                String[] strs2 = new String[] { "Healing Melon" };
                                Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs2);
                                if (intVal2 != null) {
                                    int index = intVal2;
                                    handleVampireSlayerFeature(this, index, ((kotlin.jvm.functions.Function0) () -> { ((CooldownTimer) (cooldownTimer)).reset(); return kotlin.Unit.INSTANCE; }), false, 4, null);
                                }
                            }
                        }
                    }
                } else if (BloodfiendSlayerFeature.INSTANCE.isSlayerReadySecondary()) {
                    if (CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null) && !ActionBarStatsParser.INSTANCE.isCount(20) && this.hasTimestamp(700L)) {
                        String[] strs3 = new String[] { "HOLY_ICE" };
                        Integer intVal3 = SkyBlockMenuHelper.INSTANCE.resolveCount(strs3);
                        if (intVal3 != null) {
                            int index2 = intVal3.intValue();
                            INSTANCE.updateVampireSlayer();
                            INSTANCE.handleActionCallback(index2, ((kotlin.jvm.functions.Function0) () -> { ((CooldownTimer) (activeCooldownTimer)).reset(); return kotlin.Unit.INSTANCE; }), true);
                            return;
                        }
                    }
                    if (!Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Wizard Brawl") && CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null) && !((double) MinecraftAccessor.getPlayer().getHealth() / MobHeadTextureUtil.resolveDistanceForEntityPrimary(MinecraftAccessor.getPlayer()) >= 0.7)) {
                        String[] strs4 = new String[] { "Healing Melon" };
                        Integer intVal4 = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs4);
                        if (intVal4 != null) {
                            int index3 = intVal4;
                            this.updateVampireSlayer();
                            this.handleActionCallback(index3, ((kotlin.jvm.functions.Function0) () -> { ((CooldownTimer) (cooldownTimer)).reset(); return kotlin.Unit.INSTANCE; }), true);
                        }
                    }
                }
            }
        }
    }





    public static final Unit dispatchActionCallback(Function0 action) {
        if (currentActive) {
            action.invoke();
        }
        return Unit.INSTANCE;
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(VampireSlayerFeature.class, "autoHeal", "getAutoHeal()Z", 0), new PropertyReference1Impl(VampireSlayerFeature.class, "autoHealPercentage", "getAutoHealPercentage()Ljava/lang/Number;", 0), new PropertyReference1Impl(VampireSlayerFeature.class, "autoSteak", "getAutoSteak()Z", 0), new PropertyReference1Impl(VampireSlayerFeature.class, "autoHolyIce", "getAutoHolyIce()Z", 0), new PropertyReference1Impl(VampireSlayerFeature.class, "holyIceDelay", "getHolyIceDelay()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
        cooldownTimer2.rewindByDuration(KotlinStdlib.durationZero());
        cooldownTimer = cooldownTimer2;
        CooldownTimer cooldownTimer3 = new CooldownTimer(DurationKt.toDuration(4, DurationUnit.SECONDS));
        cooldownTimer3.rewindByDuration(KotlinStdlib.durationZero());
        activeCooldownTimer = cooldownTimer3;
        String[] strs = new String[] { "WYLD_SWORD", "LEECH_SWORD", "TACTICIAN_MURDER_WEAPON", "SELF_RECURSIVE_PICKAXE", "SILVER_LACED_KARAMBIT", "SILVERTWIST_KARAMBIT" };
        ITEMS = CollectionsKt.listOf(strs);
    }

    private boolean getAutoHeal() {
        return (Boolean) autoHealSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        factor = null;
        livingEntity = null;
        active = false;
        this.updateVampireSlayerNow();
    }

    private boolean getAutoSteak() {
        return (Boolean) autoSteakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private boolean getAutoHolyIce() {
        return (Boolean) autoHolyIceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    @Subscribe
    private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        if (currentActive && primaryActive) {
            primaryActive = false;
            if (!startUseItem.isCancelled() && startUseItem.getHitResult().getType() == Type.ENTITY) {
                startUseItem.cancel();
                ((zip.nebula.client.mixins.accessor.MinecraftAccessor) MinecraftAccessor.getInstance()).nebulaClient$setRightClickDelay(4);
                PlayerInteractionUtil.useItem(InteractionHand.MAIN_HAND);
            }
        }
    }

    private void updateVampireSlayer() {
        if (FireVeilController.INSTANCE.isRunning()) {
            FireVeilController.CombatSettings entry = FireVeilController.INSTANCE.getEntry();
            boolean flag = (entry != null) && (!entry.isNoWalking());
            FireVeilController.INSTANCE.stopTask();
            if (flag) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }
        }
    }

    private Integer resolveLivingEntity(LivingEntity livingEntity2, boolean flag) {
        Integer intVal;
        if (flag) {
            intVal = SkullTextureResolver.INSTANCE.canHandleEntityFallback(livingEntity2) ? SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1 : SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1;
        } else {
            Integer selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
            int idx = selectedSlot.intValue();
            intVal = this.canVampireSlayer(idx) ? selectedSlot : null;
            if (intVal == null) {
                intVal = SkyBlockMenuHelper.INSTANCE.findCount(ITEMS);
            }
        }
        return intVal;
    }

    @Subscribe
    private void onPre(PacketProcessEvent.Pre pre) {
        if (livingEntity != null) {
            LivingEntity livingEntity2 = livingEntity;
            Packet packet = pre.getPacket();
            if (packet instanceof ClientboundSoundPacket) {
                ClientboundSoundPacket clientboundSoundPacket = (packet instanceof ClientboundSoundPacket ? (ClientboundSoundPacket) packet : null);
                if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                    livingEntity = null;
                } else if (Objects.equals(clientboundSoundPacket.getSound().getRegisteredName(), "minecraft:entity.zombie.attack_wooden_door") && !(new Vec3(clientboundSoundPacket.getX(), clientboundSoundPacket.getY(), clientboundSoundPacket.getZ()).distanceToSqr(livingEntity2.position()) > 2.25)) {
                    active = true;
                    livingEntity = null;
                    NebulaChatLogger.logText("Vampire Damage", "Sharp stake vanquished " + livingEntity2.getName().getString() + ", Bloodcrave ready");
                }
            }
        }
    }

    private void handleActionCallback(int idx, Function0 action, boolean flag) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            int selectedSlot = player2.getInventory().getSelectedSlot();
            boolean isDown = MinecraftAccessor.getInstance().options.keyAttack.isDown();
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            currentActive = true;
            HotbarSlotStack.INSTANCE.setENABLED(true);
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
            Function0 action2 = () -> VampireSlayerFeature.handleStatusTracker(isDown, activeMacro);
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, ((kotlin.jvm.functions.Function0) () -> VampireSlayerFeature.handleActionCallback(flag, action, selectedSlot, action2)), 2, null);
        }
    }

    private void updateVampireSlayerNow() {
        this.updateVampireSlayerSafe();
        cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
        activeCooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
        counter = 0;
    }

    private Integer resolveVampireWeaponType(VampireWeaponType vampireWeaponType, Integer intVal) {
        return switch(vampireWeaponType) {
            case WEAPON ->
                intVal;
            case STAKE ->
                this.getVampireSlayer();
            case SHARP_STAKE ->
                {
                    String[] strs = new String[] { "SHARP_STEAK_STAKE" };
                    yield SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                }
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    public final void updateVampireSlayerSafe() {
        if (currentActive) {
            if (primaryActive) {
                InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
            }
            primaryActive = false;
            HotbarSlotStack.INSTANCE.setENABLED(false);
            currentActive = false;
        }
    }

    @Subscribe
    private void onInternalVariant(PlayerInteractionEvent.InternalVariant internalVariant) {
        this.updateVampireSlayerNow();
    }

    private VampireWeaponType resolveVampireWeaponTypeAlt(LivingEntity livingEntity2, Integer intVal) {
        Double value = factor;
        double value2;
        if (value != null) {
            value2 = value;
            double value3;
            if (intVal != null) {
                int idx = intVal.intValue();
                double value4 = value2;
                double value5 = VampireSlayerFeature.KarambitWeaponHelper.resolveTextSafe(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx)));
                value2 = value4;
                value3 = value5;
            } else {
                value3 = 0.0;
            }
            value2 += value3;
        } else {
            value2 = 0.0;
        }
        double value6 = value2;
        return VampireSlayerFeature.KarambitWeaponHelper.resolveVampireWeaponTypeNow((double) livingEntity2.getHealth(), MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity2), value6, active);
    }





    


   public final static class KarambitWeaponHelper {
      public static final Regex FACTION_REGEX = new Regex("^\\s*Rift Damage:\\s*\\uE01E(\\d+)");

      private static final Double parseText(String str) {
         MatchResult match = KotlinStringUtils.regexFind(FACTION_REGEX, str);
         if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
               String orNull = (String)CollectionsKt.getOrNull(groups, 1);
               if (orNull != null) {
                  return StringsKt.toDoubleOrNull(orNull);
               }
            }
         }

         return null;
      }

      private static final double resolveText(String str) {
         return Objects.equals(str, "SILVER_LACED_KARAMBIT") ? 3.0 : (Objects.equals(str, "SILVERTWIST_KARAMBIT") ? 5.0 : 0.0);
      }

      private static final VampireWeaponType resolveVampireWeaponType(double doubleVal, double doubleVal2, double doubleVal3, boolean flag) {
         return !(doubleVal - doubleVal3 <= 0.0) && !(doubleVal <= doubleVal2 * 0.2) ? (flag ? VampireWeaponType.SHARP_STAKE : VampireWeaponType.WEAPON) : VampireWeaponType.STAKE;
      }

      public static final Double resolveTextNow(String str) {
         return parseText(str);
      }

      public static final double resolveTextSafe(String str) {
         return resolveText(str);
      }

      public static final VampireWeaponType resolveVampireWeaponTypeNow(double doubleVal, double doubleVal2, double doubleVal3, boolean flag) {
         return resolveVampireWeaponType(doubleVal, doubleVal2, doubleVal3, flag);
      }
   }

    public static enum VampireWeaponType {
       WEAPON,
       STAKE,
       SHARP_STAKE;

       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
