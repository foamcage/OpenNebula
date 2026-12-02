package zip.nebula.client.feature.rift;

import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.YieldKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.level.block.StainedGlassBlock;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.ClientCoroutineScope;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class TinyDancerFeature extends MacroBase implements FeatureBase {
    public static final TinyDancerFeature INSTANCE = new TinyDancerFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(TinyDancerFeature.class, "firstPunchDelay", "getFirstPunchDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TinyDancerFeature.class, "secondPunchDelay", "getSecondPunchDelay()Ljava/lang/Number;", 0)
    };
    public static final boolean ACTIVE = false;
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final KeybindSetting toggleTinyDancerSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Tiny Dancer",
        null,
        (Function1) boolVal -> TinyDancerFeature.handleTinyDancer(((Boolean) boolVal).booleanValue()),
        null,
        null,
        52,
        null
    );
    public static final SliderSetting firstPunchDelaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        0,
        "First Punch Delay",
        "This is in ticks, 1 tick = 50ms",
        0,
        10,
        0,
        null,
        null,
        null,
        480,
        null
    );
    public static final SliderSetting secondPunchDelaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        1,
        "Second Punch Delay",
        "This is in ticks, 1 tick = 50ms",
        0,
        10,
        0,
        null,
        null,
        null,
        480,
        null
    );
    public static final boolean CURRENT_ACTIVE = false;
    public static BlockPos targetPos;
    public static boolean active;
    public static boolean currentActive;
    public static boolean primaryActive;
    public static boolean secondaryActive;
    public static int counter;
    public static int activeCounter;
    public static boolean cachedActive;
    public static Job job;

    public TinyDancerFeature() {
        super("Tiny Dancer", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    @Override
    public boolean shouldAllowMovementKeys() {
        return CURRENT_ACTIVE;
    }

    @Override
    public boolean shouldReturnBack() {
        return ACTIVE;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleTinyDancerSetting;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public boolean onEnable() {
        if (!this.shouldTinyDancer()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Enable this macro in the Tiny Dancer room!");
            return false;
        }
        MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
        this.resetTransientState();
        return true;
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
    }

    @Override
    public void onFullPause() {
        this.resetTransientState();
    }

    @Override
    public void resetTransientState() {
        if (job != null) {
            KotlinStdlib.cancelJob(job, null, 1);
        }
        job = null;
        targetPos = null;
        active = false;
        currentActive = false;
        primaryActive = false;
        secondaryActive = false;
        counter = 0;
        activeCounter = 0;
        cachedActive = false;
    }

    public static final Unit handleTinyDancer(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Number resolveAmountNow(TinyDancerFeature tinyDancerFeature) {
        return tinyDancerFeature.getFirstPunchDelay();
    }

    public static final Number resolveAmount(TinyDancerFeature tinyDancerFeature) {
        return tinyDancerFeature.getSecondPunchDelay();
    }

    private Number getFirstPunchDelay() {
        return (Number) firstPunchDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private Number getSecondPunchDelay() {
        return (Number) secondPunchDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean canBlockPos(BlockPos pos) {
        int x = pos.getX();
        int z = pos.getZ();
        return x >= -265 && x < -261 && z >= -108 && z < -104 && pos.getY() == 32;
    }

    private boolean shouldTinyDancer() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        int blockX = player.getBlockX();
        int blockZ = player.getBlockZ();
        return blockX >= -275
            && blockX < -254
            && blockZ >= -110
            && blockZ < -103
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT;
    }

    private void handleBlockPos(BlockPos pos) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double dx = (double) pos.getX() + 0.5 - player.getX();
        double dz = (double) pos.getZ() + 0.5 - player.getZ();
        float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        MovementController.moveAlongYawDefault(
            MovementController.INSTANCE,
            targetYaw,
            player.getYRot(),
            false,
            false,
            false,
            28,
            null
        );
    }

    @Subscribe
    public final void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
        this.handleComponent(subTitle.getText());
    }

    @Subscribe
    public final void onTitle(OverlayTitleEvent.Title title) {
        this.handleComponent(title.getText());
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (targetPos != null && !active) {
            this.tickMoveToPlatform(targetPos);
            return;
        }
        if (active) {
            this.tickDanceActions();
        }
    }

    private void tickMoveToPlatform(BlockPos destination) {
        this.handleBlockPos(destination);
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double dx = (double) destination.getX() + 0.5 - player.getX();
        double dz = (double) destination.getZ() + 0.5 - player.getZ();
        boolean nearCenter = Math.abs(dx) < 0.2 && Math.abs(dz) < 0.2;
        boolean settled = Math.abs(player.getDeltaMovement().x) < 0.1 && Math.abs(player.getDeltaMovement().z) < 0.1;
        if (nearCenter && settled) {
            cachedActive = false;
            active = true;
            MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
        }
    }

    private void tickDanceActions() {
        if (currentActive) {
            counter = 20;
            currentActive = false;
            NebulaChatLogger.logText(this.getMacroName(), "Executing Sneak...");
        }
        if (primaryActive) {
            activeCounter = 5;
            primaryActive = false;
            NebulaChatLogger.logText(this.getMacroName(), "Executing Jump...");
        }
        boolean shouldSneak = false;
        boolean shouldJump = false;
        if (counter > 0) {
            shouldSneak = true;
            counter--;
        }
        if (activeCounter > 0) {
            shouldJump = true;
            activeCounter--;
        }
        MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
        if (shouldSneak || shouldJump) {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE,
                null,
                null,
                null,
                null,
                shouldJump,
                shouldSneak,
                null,
                79,
                null
            );
        }
        if (secondaryActive && !cachedActive) {
            secondaryActive = false;
            cachedActive = true;
            job = CoroutineUtils.launch(ClientCoroutineScope.getCLIENT_SCOPE(), new AsyncFetchCoroutine(null));
        }
    }

    private void handleComponent(Component component) {
        String text = component.getString();
        if (text.contains("Sneak")) {
            currentActive = true;
        }
        if (text.contains("Jump")) {
            primaryActive = true;
        }
        if (text.contains("Punch") || text.contains("Fight")) {
            secondaryActive = true;
        }
        if (StringsKt.contains(text, "completed", true)) {
            NebulaChatLogger.processTextAlternate(this.getMacroName(), "Dance completed!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
        }
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        if (!(pre.getPacket() instanceof ClientboundBlockUpdatePacket updatePacket)) {
            return;
        }
        BlockPos pos = updatePacket.getPos();
        if (this.canBlockPos(pos) && updatePacket.getBlockState().getBlock() instanceof StainedGlassBlock) {
            targetPos = pos;
            active = false;
            currentActive = false;
            primaryActive = false;
            secondaryActive = false;
            counter = 0;
            activeCounter = 0;
        }
    }

    public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
        public int counter;
        public int activeCounter;
        public int currentCounter;
        public int label;

        public AsyncFetchCoroutine(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object item = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int idx;
            int index;
            boolean runFirstDelay;
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    idx = TinyDancerFeature.resolveAmountNow(TinyDancerFeature.INSTANCE).intValue();
                    index = 0;
                    runFirstDelay = true;
                }
                case 1 -> {
                    index = this.activeCounter;
                    idx = this.counter;
                    ResultKt.throwOnFailure(obj);
                    index++;
                    runFirstDelay = true;
                }
                case 2 -> {
                    index = this.activeCounter;
                    idx = this.counter;
                    ResultKt.throwOnFailure(obj);
                    index++;
                    runFirstDelay = false;
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            if (runFirstDelay) {
                while (index < idx) {
                    this.counter = idx;
                    this.activeCounter = index;
                    this.currentCounter = index;
                    this.label = 1;
                    if (YieldKt.yield(this) == item) {
                        return item;
                    }
                    index++;
                }
                InputController.INSTANCE.leftClick();
                idx = TinyDancerFeature.resolveAmount(TinyDancerFeature.INSTANCE).intValue();
                index = 0;
            }

            while (index < idx) {
                this.counter = idx;
                this.activeCounter = index;
                this.currentCounter = index;
                this.label = 2;
                if (YieldKt.yield(this) == item) {
                    return item;
                }
                index++;
            }

            InputController.INSTANCE.leftClick();
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncFetchCoroutine(continuation);
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((AsyncFetchCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
