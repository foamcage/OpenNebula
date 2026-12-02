package zip.nebula.client.feature.failsafes;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.random.Random;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.entity.player.Inventory;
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
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class ItemChangeFailsafeFeature implements FailsafeDetector, FeatureBase {
    public static final ItemChangeFailsafeFeature INSTANCE = new ItemChangeFailsafeFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{new PropertyReference1Impl(ItemChangeFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
    public static final String ITEM_CHANGE_LABEL = "Item Change";
    public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
        FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
    public static volatile int count;
    public static Job activeJob;
    public static boolean active;
    public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));

    @Override
    public String getFailsafeName() {
        return ITEM_CHANGE_LABEL;
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        if (receive.getPacket() instanceof ClientboundLoginPacket) {
            TIMEOUT_DURATION.reset();
            this.resetDetector();
        }
    }



    // $VF: Could not create synchronized statement, marking monitor enters and exits
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

        try {
            if (send.getPacket() instanceof ServerboundContainerClosePacket) {
                TIMEOUT_DURATION.reset();
            }

            if (send.getPacket() instanceof ServerboundSetCarriedItemPacket) {
                count = ((ServerboundSetCarriedItemPacket)send.getPacket()).getSlot();
                return;
            }
        } finally {
            // $VF: monitorexit
        }
    }


    @Override
    public void triggerFailsafe(Object obj) {
        FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 100, obj);
    }



    @Override
    public void resetDetector() {
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        activeJob = null;
        active = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Inventory inventory = player != null ? player.getInventory() : null;
        count = inventory != null ? inventory.getSelectedSlot() : 0;
        HotbarSlotStack.INSTANCE.setENABLED(false);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        TIMEOUT_DURATION.reset();
        this.resetDetector();
    }

    @Override
    public boolean getEnabled() {
        return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private final void onServerHeldSlotPacket(ClientboundSetHeldSlotPacket clientboundSetHeldSlotPacket) {
        int serverSlot = clientboundSetHeldSlotPacket.slot();
        int originalSlot = count;
        if (serverSlot != originalSlot && !HeatManagementTask.INSTANCE.isRunning()) {
            NebulaChatLogger.processTextPrimary(this.getFailsafeName(), "Server changed held slot: " + originalSlot + " -> " + serverSlot);
            this.updateActiveJob();
            HotbarSlotStack.INSTANCE.setENABLED(true);
            active = true;
            activeJob = CoroutineUtils.launch(
                NebulaRuntime.getCLIENT_SCOPE(),
                new ItemChangeFailsafeFeature.TypeTask(originalSlot, serverSlot, null)
            );
        }
    }

    public static final void setActiveJob(Job job) {
        activeJob = job;
    }


    @Override
    public SettingCategory getSettingCategory() {
        return failsafeSetting;
    }












    public static final void setActive(boolean flag) {
        active = flag;
    }

    private void updateActiveJob() {
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }

        activeJob = null;
        if (active) {
            active = false;
            HotbarSlotStack.INSTANCE.setENABLED(false);
        }
    }

    private void onClientboundContainerSetSlotPacket(ClientboundContainerSetSlotPacket packet) {
        if (packet.getContainerId() != 0 || HeatManagementTask.INSTANCE.isRunning()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        int selectedSlot = player.getInventory().getSelectedSlot();
        if (selectedSlot == 8 || packet.getSlot() - 36 != selectedSlot) {
            return;
        }
        String currentId = SkyBlockItemUtils.resolveText(player.getMainHandItem());
        String incomingId = SkyBlockItemUtils.resolveText(packet.getItem());
        if (currentId.isEmpty() || incomingId.isEmpty() || Objects.equals(currentId, incomingId)) {
            return;
        }
        if (isLowDurabilityPickonimbus(currentId, player.getMainHandItem())) {
            return;
        }
        NebulaChatLogger.processTextPrimary(this.getFailsafeName(), "Server replaced held item: " + currentId + " -> " + incomingId);
        this.updateActiveJob();
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            HotbarSlotStack.INSTANCE.setENABLED(true);
            active = true;
            activeMacro.pause(MacroInterruptType.ITEM_CHECK);
            activeJob = CoroutineUtils.launch(
                NebulaRuntime.getCLIENT_SCOPE(),
                new ItemChangeFailsafeFeature.SecondaryTypeTask(currentId, incomingId, selectedSlot, null)
            );
        }
    }

    private static boolean isLowDurabilityPickonimbus(String itemId, net.minecraft.world.item.ItemStack heldStack) {
        if (!itemId.startsWith("PICKONIMBUS") && !itemId.startsWith("BINGONIMBUS")) {
            return false;
        }
        CompoundTag tag = SkyBlockItemUtils.resolveCompoundTag(heldStack);
        int durability = tag != null ? tag.getIntOr("pickonimbus_durability", 0) : 0;
        return durability < 10;
    }

    @Subscribe
    public final void onReceiveAlt(PacketEvent.Receive receive) {
        synchronized (MacroLifecycleManager.INSTANCE) {
            if (receive.getPacket() instanceof ClientboundContainerClosePacket) {
                TIMEOUT_DURATION.reset();
            }
            if (receive.getPacket() instanceof ClientboundSystemChatPacket chatPacket
                && chatPacket.content().getString().startsWith("Oh no! Your Pickonimbus")) {
                TIMEOUT_DURATION.reset();
            }
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro == null
                || activeMacro.isPausedOrTravelling()
                || !INSTANCE.getEnabled()
                || !CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
                return;
            }
            if (receive.getPacket() instanceof ClientboundSetHeldSlotPacket heldSlot) {
                INSTANCE.onServerHeldSlotPacket(heldSlot);
            } else if (receive.getPacket() instanceof ClientboundContainerSetSlotPacket setSlot) {
                INSTANCE.onClientboundContainerSetSlotPacket(setSlot);
            }
        }
    }


    public static final class TypeTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final int count;
        public final int secondaryCount;

        public TypeTask(int count2, int secondaryCount2, Continuation continuation) {
            super(2, continuation);
            this.count = count2;
            this.secondaryCount = secondaryCount2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    long delay = DurationKt.toDuration(RangesKt.random(new LongRange(700L, 1300L), Random.Default), DurationUnit.MILLISECONDS);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(delay, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            synchronized (MacroLifecycleManager.INSTANCE) {
                try {
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if (player != null && player.getInventory().getSelectedSlot() != this.count) {
                        Pair[] pairs = new Pair[]{
                            TuplesKt.to("type", "slot_change"),
                            TuplesKt.to("originalSlot", Integer.valueOf(this.count)),
                            TuplesKt.to("serverSlot", Integer.valueOf(this.secondaryCount)),
                            TuplesKt.to("currentSlot", Integer.valueOf(player.getInventory().getSelectedSlot()))
                        };
                        ItemChangeFailsafeFeature.INSTANCE.triggerFailsafe(MapsKt.mapOf(pairs));
                    }
                } finally {
                    ItemChangeFailsafeFeature.setActive(false);
                    HotbarSlotStack.INSTANCE.setENABLED(false);
                    ItemChangeFailsafeFeature.setActiveJob(null);
                }
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ItemChangeFailsafeFeature.TypeTask(this.count, this.secondaryCount, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ItemChangeFailsafeFeature.TypeTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
        }
    }

    public static final class SecondaryTypeTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object state;
        public int count;
        public int label;
        public final String text;
        public final String secondaryText;
        public final int secondaryCount;

        public SecondaryTypeTask(String text2, String secondaryText2, int secondaryCount2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
            this.secondaryText = secondaryText2;
            this.secondaryCount = secondaryCount2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            BooleanRef restoredRef;
            int attempt;
            try {
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        restoredRef = new BooleanRef();
                        attempt = 0;
                        break;
                    case 1:
                        attempt = this.count;
                        restoredRef = (BooleanRef) this.state;
                        ResultKt.throwOnFailure(obj);
                        if (checkOriginalItemRestored(this.text, restoredRef)) {
                            return this.finishItemReplaceCheck(restoredRef.element);
                        }
                        attempt++;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }

                while (attempt < 10) {
                    long stepDelay = DurationKt.toDuration(50, DurationUnit.MILLISECONDS);
                    this.state = restoredRef;
                    this.count = attempt;
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(stepDelay, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    if (checkOriginalItemRestored(this.text, restoredRef)) {
                        break;
                    }
                    attempt++;
                }
                return this.finishItemReplaceCheck(restoredRef.element);
            } catch (Throwable throwable) {
                cleanupItemCheckState();
                throw KotlinResultUtils.sneakyThrow(throwable);
            }
        }

        private static boolean checkOriginalItemRestored(String expectedId, BooleanRef restoredRef) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return true;
            }
            if (Objects.equals(SkyBlockItemUtils.resolveText(player.getMainHandItem()), expectedId)) {
                restoredRef.element = true;
                return true;
            }
            return false;
        }

        private Object finishItemReplaceCheck(boolean restored) {
            synchronized (MacroLifecycleManager.INSTANCE) {
                if (!restored) {
                    Pair[] pairs = new Pair[]{
                        TuplesKt.to("type", "item_replace"),
                        TuplesKt.to("originalItem", this.text),
                        TuplesKt.to("newItem", this.secondaryText),
                        TuplesKt.to("slot", Integer.valueOf(this.secondaryCount))
                    };
                    ItemChangeFailsafeFeature.INSTANCE.triggerFailsafe(MapsKt.mapOf(pairs));
                }
            }
            cleanupItemCheckState();
            return Unit.INSTANCE;
        }

        private static void cleanupItemCheckState() {
            ItemChangeFailsafeFeature.setActive(false);
            HotbarSlotStack.INSTANCE.setENABLED(false);
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro != null) {
                activeMacro.unpause(MacroInterruptType.ITEM_CHECK);
            }
            ItemChangeFailsafeFeature.setActiveJob(null);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ItemChangeFailsafeFeature.SecondaryTypeTask(this.text, this.secondaryText, this.secondaryCount, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ItemChangeFailsafeFeature.SecondaryTypeTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
        }
    }
}
