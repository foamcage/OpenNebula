package zip.nebula.client.feature.rift;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.graphics.ColorKt;
import java.util.Arrays;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.api.MacroTravelTask;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.InventoryEvents.AutoItemUseEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.bacte.AutonullCombatHandler;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.feature.rift.snake.LivingCaveFloorNavigator;
import zip.nebula.client.feature.rift.snake.LivingCaveZoneCache;
import zip.nebula.client.feature.rift.snake.LivingMetalSnakeTracker;
import zip.nebula.client.feature.rift.snake.LivingMetalZone;
import zip.nebula.client.feature.rift.snake.LivingSnakeStrategy;
import zip.nebula.client.feature.rift.snake.LivingSnakeTools;
import zip.nebula.client.feature.rift.snake.SnakeDuoLinkClient;
import zip.nebula.client.feature.rift.snake.SnakeMessage;
import zip.nebula.client.feature.rift.snake.SnakeMinerStrategy;
import zip.nebula.client.feature.rift.snake.SnakePartnerWarpManager;
import zip.nebula.client.feature.rift.snake.SnakeSleeperStrategy;
import zip.nebula.client.feature.rift.snake.SnakeSoloStrategy;
public final class LivingMetalSnakeMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final LivingMetalSnakeMacroFeature INSTANCE = new LivingMetalSnakeMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final KeybindSetting toggleLivingMetalSnakeMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Living Metal Snake Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> LivingMetalSnakeMacroFeature.handleSnakeMacro(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final DropdownSetting modeSettingDelegate;

    public static final DropdownSetting roleSettingDelegate;

    public static final TextSetting partnerSettingSetting = FeatureBase.textSettingWithDefaults(INSTANCE, "", "Partner", "Minecraft name of your partner. They need Nebula and this macro in the other role.", 16, ((kotlin.jvm.functions.Function0) LivingMetalSnakeMacroFeature::shouldSnakeMacroDirect), null, 32, null);

    public static final ToggleSetting partyWarpSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Party Warp", "Pull your partner into your lobby with /p warp when you lead the party.", ((kotlin.jvm.functions.Function0) LivingMetalSnakeMacroFeature::shouldSnakeMacroNow), null, 16, null);

    public static final SliderSetting partnerTimeoutSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 2, "Partner Timeout", "How long to wait for a missing partner when you can't go on alone.", 1, 30, 0, DurationUnit.MINUTES, ((kotlin.jvm.functions.Function0) LivingMetalSnakeMacroFeature::shouldSnakeMacroActive), null, 288, null);

    public static final ToggleSetting stillnessSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Living Stillness", "Also work the snakes in the Living Stillness under the cave, down through the hole in the cave's floor and back up by the launch pad under it. Frostbite there drains Rift Time unless your armor has Living Metal applied. In Duo, both of you need it on.", null, null, 24, null);

    public static final MacroStatsTracker.NamedEntry snakesStat = INSTANCE.getSessionStats().getText("Snakes");

    public static final MacroStatsTracker.NamedEntry heartsStat = INSTANCE.getSessionStats().getText("Hearts");

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final List LIVING_METAL_SNAKE_STATS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Living Metal Snake Stats", null, ((kotlin.jvm.functions.Function0) LivingMetalSnakeMacroFeature::shouldSnakeMacro), null, LivingMetalSnakeMacroFeature.SnakeHudSingletons.INSTANCE.getComposableContent(), 10, null));

    public static final AreaRequirement livingCave = new AreaRequirement("Living Cave", ((kotlin.jvm.functions.Function0) () -> ((LivingMetalSnakeMacroFeature) (INSTANCE)).shouldSnakeMacroFast()));

    public static final List ITEMS;

    public static LivingMetalSnakeMacroFeature.MacroState macroState = LivingMetalSnakeMacroFeature.MacroState.Start;

    public static SnakeMacroMode soloForNow = SnakeMacroMode.SOLO;

    public static LivingSnakeStrategy livingSnakeStrategy;

    public static boolean active;

    public static TimeMark lastMarkedAt;

    public static TimeMark activeLastMarkedAt;

    public static TimeMark currentLastMarkedAt;

    public static int selectedIndex = -1;

    public static final Regex IDENTIFIER_REGEX = new Regex("[A-Za-z0-9_]{1,16}");

    public static final List ACTIVE_ITEMS;

    public static final Color HIGHLIGHT_COLOR = new Color(4090879);

    public static final Color ACTIVE_HIGHLIGHT_COLOR = new Color(3073766);

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);

    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(60, DurationUnit.SECONDS);

    public final boolean getStillness() {
        return (Boolean) stillnessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public static final boolean canText(String str, ItemStack stack) {
        return Objects.equals(SkyBlockItemUtils.resolveText(stack), str);
    }

    private boolean canSnakeMessage(SnakeMessage snakeMessage) {
        return SnakeDuoLinkClient.INSTANCE.hasLinkClient() && snakeMessage.isReady() && snakeMessage.isInCave() && Objects.equals(snakeMessage.getRole(), this.getSnakeDuoRole().getSnakeDuoRole().getLabel()) && snakeMessage.getServer().length() > 0 && Objects.equals(snakeMessage.getServer(), SkyBlockProfileTracker.INSTANCE.getTEXT());
    }

    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        if (livingSnakeStrategy != null) {
            LivingMetalSnakeTracker activeSnake = livingSnakeStrategy.getActiveSnake();
            if (activeSnake != null) {
                LivingMetalSnakeTracker livingMetalSnakeTracker = activeSnake;
                Iterable items = livingMetalSnakeTracker.getItems();
                for (Object item : items) {
                    BlockPos pos = (BlockPos) item;
                    Color color = Objects.equals(pos, livingMetalSnakeTracker.getBlockPos()) ? HIGHLIGHT_COLOR : ACTIVE_HIGHLIGHT_COLOR;
                    WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, new AABB(pos), ColorUtil.withAlpha(color, 30), ColorUtil.withAlpha(color, 170), 2.0, false, false);
                }
                return;
            }
        }
    }

    public static final boolean shouldSnakeMacro() {
        return INSTANCE.getShowHud();
    }

    public final MacroStatsTracker.NamedEntry getHeartsStat() {
        return heartsStat;
    }

    @Subscribe
    private void onTitle(OverlayTitleEvent.Title title) {
        this.handleText("Title", title.getText());
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        Iterable iterable = ACTIVE_ITEMS;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                String text = (String) obj;
                if (StringsKt.contains(str, text, true)) {
                    flag = true;
                    break;
                }
            }
        }
        if (flag) {
            NebulaChatLogger.logText(this.getMacroName(), "Chat: " + str);
        }
        if (Objects.equals(str, "SNAKES! Start with the tail of the snake!")) {
            if (livingSnakeStrategy != null) {
                livingSnakeStrategy.onBlockBroken();
            }
        }
    }

    private void updateSnakeMacro() {
        this.updateSnakeMacroCached();
        if (!this.isSnakeMacro() || !this.isSnakeMacroNow()) {
            if (AutonullCombatHandler.INSTANCE.isAutonullCombat()) {
                if (livingSnakeStrategy != null) {
                    this.updateSnakeMacroFast();
                }
            } else {
                SnakeMacroMode snakeMacroMode = this.resolveSnakeMacroMode();
                if (snakeMacroMode != soloForNow && this.hasSnakeMacro()) {
                    this.handleSnakeMacroMode(snakeMacroMode);
                }
                if (soloForNow == SnakeMacroMode.WAIT) {
                    this.updateSnakeMacroNow();
                } else {
                    LivingSnakeStrategy livingSnakeStrategy2 = livingSnakeStrategy;
                    if (livingSnakeStrategy == null) {
                        livingSnakeStrategy2 = this.resolveLivingSnakeStrategy(soloForNow, null);
                        if (livingSnakeStrategy2 != null) {
                            LivingSnakeStrategy livingSnakeStrategy3 = livingSnakeStrategy2;
                            livingSnakeStrategy = livingSnakeStrategy3;
                            livingSnakeStrategy2 = livingSnakeStrategy3;
                        } else {
                            livingSnakeStrategy2 = null;
                        }
                        if (livingSnakeStrategy2 == null) {
                            return;
                        }
                    }
                    LivingSnakeStrategy livingSnakeStrategy4 = livingSnakeStrategy2;
                    livingSnakeStrategy4.tick();
                }
            }
        }
    }

    public final String getSolo() {
        return !this.isSnakeMacro() ? "Solo" : (soloForNow == SnakeMacroMode.SOLO ? "Solo for now (" + this.getSnakeDuoRole().getActiveLabel() + ")" : "Duo, " + this.getSnakeDuoRole().getActiveLabel());
    }

    public final SnakeDuoRole getSnakeDuoRole() {
        return this.getRoleSetting() == 0 ? SnakeDuoRole.MINER : SnakeDuoRole.SLEEPER;
    }

    private String getPartnerSetting() {
        return (String) partnerSettingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public static final boolean shouldSnakeMacroNow() {
        return !INSTANCE.isSnakeMacro();
    }

    @Override
    public List getEventSubscribers() {
        return ITEMS;
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void resetTransientState() {
        this.clearRuntimeState();
        AutonullCombatHandler.INSTANCE.resetAutonullCombat();
        this.handleMacroState(LivingMetalSnakeMacroFeature.MacroState.Start);
        soloForNow = this.isSnakeMacro() ? SnakeMacroMode.WAIT : SnakeMacroMode.SOLO;
        lastMarkedAt = null;
        activeLastMarkedAt = null;
        currentLastMarkedAt = null;
        selectedIndex = -1;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getLivingCaveTravelHandler();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return livingCave;
    }

    @Override
    public boolean isBusy() {
        if (!this.isSnakeMacro()) {
            return true;
        } else {
            String str = StringsKt.trim(this.getPartnerSetting()).toString();
            CharSequence text = str;
            if (!IDENTIFIER_REGEX.matches(text)) {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), "Set your partner's Minecraft name in the " + this.getMacroName() + " settings.");
                return false;
            } else if (StringsKt.equals(str, MinecraftAccessor.getInstance().getUser().getName(), true)) {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), "Your partner has to be another player.");
                return false;
            } else {
                return true;
            }
        }
    }

    public static final CharSequence formatCharSequence(LivingMetalSnakeMacroFeature.PartnerConfigBinding partnerConfigBinding) {
        return partnerConfigBinding.getLabel();
    }

    public static final boolean shouldSnakeMacroSafe() {
        return !INSTANCE.isSnakeMacro();
    }


    public static final Unit handlePartnerConfigBinding(LivingMetalSnakeMacroFeature.PartnerConfigBinding partnerConfigBinding, IntRef intRef, boolean flag) {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE) && macroState == LivingMetalSnakeMacroFeature.MacroState.Preparing) {
            if (!flag) {
                if (partnerConfigBinding.isActive()) {
                    NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Couldn't move the " + partnerConfigBinding.getLabel() + " to the hotbar.");
                    MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
                    return Unit.INSTANCE;
                }
                active = false;
            }
            intRef.element += -1;
            if (intRef.element == 0) {
                INSTANCE.handleMacroState(LivingMetalSnakeMacroFeature.MacroState.Working);
            }
            return Unit.INSTANCE;
        } else {
            return Unit.INSTANCE;
        }
    }

    public final String getText() {
        return SnakeDuoLinkClient.INSTANCE.getLabel() + ": " + SnakeDuoLinkClient.INSTANCE.getText();
    }

    public static final boolean shouldSnakeMacroDirect() {
        return !INSTANCE.isSnakeMacro();
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb43e0} ({@code Java_zip_nebula_client_lIIIllIIIlIllIIlIIllIIIllIIIIllIlIlllIlIlIIlIIIIIIIlIlllIIIIIIIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIIllIIIlIllIIlIIllIIIllIIIIllIlIlllIlIlIIlIIIIIIIlIlllIIIIIIIl}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();



    @Override
    public void clearRuntimeState() {
        AutonullCombatHandler.INSTANCE.updateAutonullCombat();
        this.updateSnakeMacroFast();
    }

    public final boolean shouldSnakeMacroFast() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            return false;
        } else {
            RiftZone riftZone = RiftModule.INSTANCE.getRiftZone();
            return !(riftZone != RiftZone.LivingCave && (!this.getStillness() || riftZone != RiftZone.LivingStillness)) || (LivingCaveZoneCache.INSTANCE.isPlayerStandingInZone(LivingMetalZone.CAVE) || this.getStillness() && LivingCaveZoneCache.INSTANCE.isPlayerStandingInZone(LivingMetalZone.STILLNESS));
        }
    }

    private void handleText(String str, Component component) {
        String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(component.getString())).toString();
        if (text.length() > 0) {
            NebulaChatLogger.logText(this.getMacroName(), str + ": " + text);
        }
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleLivingMetalSnakeMacroSetting;
    }

    private void handleMacroState(LivingMetalSnakeMacroFeature.MacroState macroState2) {
        if (macroState != macroState2) {
            NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
        }
        macroState = macroState2;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb43e0} ({@code Java_zip_nebula_client_lIIIllIIIlIllIIlIIllIIIllIIIIllIlIlllIlIlIIlIIIIIIIlIlllIIIIIIIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIIllIIIlIllIIlIIllIIIllIIIIllIlIlllIlIlIIlIIIIIIIlIlllIIIIIIIl}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    private int getModeSetting() {
        return ((Number) modeSettingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    public final boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private void updateSnakeMacroNow() {
        if (lastMarkedAt == null) {
            activeLastMarkedAt = null;
        } else {
            TimeMark timeMark = activeLastMarkedAt;
            if (activeLastMarkedAt == null) {
                ValueTimeMark valueTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                long val = KotlinStdlib.valueTimeMarkUnbox(valueTimeMark);
                activeLastMarkedAt = KotlinStdlib.valueTimeMarkBox(val);
                timeMark = valueTimeMark;
            }
            TimeMark timeMark2 = timeMark;
            int idx = this.getPartnerTimeout().intValue();
            if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark2), DurationKt.toDuration(idx, DurationUnit.MINUTES)) >= 0) {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), SnakeDuoLinkClient.INSTANCE.getLabel() + " didn't come back within " + idx + " min, and you can't go on alone.");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
            }
        }
    }

    public final boolean shouldSnakeMacroCached() {
        return Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), this) && !this.isPaused() && !this.isTravelling() && macroState == LivingMetalSnakeMacroFeature.MacroState.Working && this.shouldSnakeMacroFast();
    }


    public final void updateSnakeMacroSafe() {
        snakesStat.applyDistance(1.0);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb43e0} ({@code Java_zip_nebula_client_lIIIllIIIlIllIIlIIllIIIllIIIIllIlIlllIlIlIIlIIIIIIIlIlllIIIIIIIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIIllIIIlIllIIlIIllIIIllIIIIllIlIlllIlIlIIlIIIIIIIlIlllIIIIIIIl}
     * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
    @Override
    public native void onSchedulerBreakStart();

    private boolean hasSnakeMacro() {
        return (!(livingSnakeStrategy != null) || (!livingSnakeStrategy.hasActiveSnake())) || soloForNow == SnakeMacroMode.DUO;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }


    public static final boolean canPartnerConfigBinding(LivingMetalSnakeMacroFeature.PartnerConfigBinding partnerConfigBinding) {
        return !partnerConfigBinding.isActive();
    }




    public static final boolean shouldSnakeMacroActive() {
        return !INSTANCE.isSnakeMacro();
    }







    @Override
    public List getFeatureSettings() {
        return LIVING_METAL_SNAKE_STATS;
    }

    private LivingSnakeStrategy resolveLivingSnakeStrategy(SnakeMacroMode snakeMacroMode, LivingMetalSnakeTracker livingMetalSnakeTracker) {
        return switch(snakeMacroMode) {
            case DUO ->
                this.getSnakeDuoRole() == SnakeDuoRole.MINER ? (LivingSnakeStrategy) (new SnakeMinerStrategy()) : (LivingSnakeStrategy) (new SnakeSleeperStrategy());
            case SOLO ->
                (LivingSnakeStrategy) (new SnakeSoloStrategy(livingMetalSnakeTracker));
            case WAIT ->
                null;
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    public final boolean isSnakeMacro() {
        return this.getModeSetting() == 1;
    }

    @Subscribe
    private void onAutoItemUseEvent(AutoItemUseEvent autoItemUseEvent) {
        if (this.shouldSnakeMacroCached() && (((livingSnakeStrategy != null) && (livingSnakeStrategy.isEngaged())) || AutonullCombatHandler.INSTANCE.hasAutonullCombat()) && autoItemUseEvent.getSource() == AutoItemUseEvent.Source.AUTO_TUBA) {
            autoItemUseEvent.cancel();
            NebulaChatLogger.logText(this.getMacroName(), "Put off " + autoItemUseEvent.getSource().getDisplayName());
        }
    }

    private boolean isSnakeMacroNow() {
        SnakeMessage uiState = SnakeDuoLinkClient.INSTANCE.getUiState();
        if (uiState == null) {
            return false;
        } else {
            SnakeMessage snakeMessage = uiState;
            if (SnakeDuoLinkClient.INSTANCE.hasLinkClient() && Objects.equals(snakeMessage.getRole(), this.getSnakeDuoRole().getLabel())) {
                String macroName2 = this.getMacroName();
                String label = SnakeDuoLinkClient.INSTANCE.getLabel();
                String activeLabel = this.getSnakeDuoRole().getSnakeDuoRole().getActiveLabel();
                String activeLabel2 = this.getSnakeDuoRole().getActiveLabel();
                String str = label;
                NebulaChatLogger.processTextSecondary(macroName2, "You and " + str + " are both the " + activeLabel2 + ". One of you has to be the " + activeLabel + ".");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
                return true;
            } else {
                return false;
            }
        }
    }

    public LivingMetalSnakeMacroFeature() {
        super("Living Metal Snake Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "modeSetting", "getModeSetting()I", 0), new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "roleSetting", "getRoleSetting()I", 0), new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "partnerSetting", "getPartnerSetting()Ljava/lang/String;", 0), new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "partyWarp", "getPartyWarp()Z", 0), new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "partnerTimeout", "getPartnerTimeout()Ljava/lang/Number;", 0), new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "stillness", "getStillness()Z", 0), new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "showHud", "getShowHud()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FeatureBase featureBase = INSTANCE;
        String[] strs = new String[] { "Solo", "Duo" };
        modeSettingDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Mode", "Solo calms and breaks every snake alone. Duo splits the work with another Nebula user: one breaks, one calms, and both get a heart per snake.", strs, null, null, 48, null);
        featureBase = INSTANCE;
        String[] strs2 = new String[] { "Miner", "Sleeper" };
        roleSettingDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Role", "Miner breaks calmed snakes with a Rift pickaxe. Sleeper calms them with the Frozen Water Pungi.", strs2, ((kotlin.jvm.functions.Function0) LivingMetalSnakeMacroFeature::shouldSnakeMacroSafe), null, 32, null);
        Collection eventSubscribers2 = INSTANCE.getEventSubscribers();
        Object[] objs = new Object[] { SnakeDuoLinkClient.INSTANCE, SnakePartnerWarpManager.INSTANCE };
        ITEMS = CollectionsKt.plus(eventSubscribers2, CollectionsKt.listOf(objs));
        String[] strs3 = new String[] { "snake", "heart", "living metal", "pungi", "calm", "tail", "wrong" };
        ACTIVE_ITEMS = CollectionsKt.listOf(strs3);
    }

    public static final CharSequence formatCharSequenceNow(LivingMetalSnakeMacroFeature.PartnerConfigBinding partnerConfigBinding) {
        return partnerConfigBinding.getLabel();
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfb43e0}
     * JNI Export: {@code Java_zip_nebula_client_lIIIllIIIlIllIIlIIllIIIllIIIIllIlIlllIlIlIIlIIIIIIIlIlllIIIIIIIl__00024obliqa}
     * Original Class: {@code zip/nebula/client/lIIIllIIIlIllIIlIIllIIIllIIIIllIlIlllIlIlIIlIIIIIIIlIlllIIIIIIIl}
     */
    private static native void $obliqa();

    private SnakeMacroMode resolveSnakeMacroMode() {
        if (!this.isSnakeMacro()) {
            return SnakeMacroMode.SOLO;
        } else {
            SnakeMessage uiState = SnakeDuoLinkClient.INSTANCE.getUiState();
            if (uiState != null && this.canSnakeMessage(uiState)) {
                lastMarkedAt = null;
                if (Objects.equals(uiState.getMode(), SnakeMacroMode.SOLO.getLabel()) && uiState.isBusy()) {
                    if (soloForNow == SnakeMacroMode.SOLO && ((livingSnakeStrategy != null) && (livingSnakeStrategy.hasActiveSnake()))) {
                        return SnakeMacroMode.SOLO;
                    } else {
                        TimeMark timeMark = currentLastMarkedAt;
                        if (currentLastMarkedAt == null) {
                            ValueTimeMark valueTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                            long val = KotlinStdlib.valueTimeMarkUnbox(valueTimeMark);
                            currentLastMarkedAt = KotlinStdlib.valueTimeMarkBox(val);
                            timeMark = valueTimeMark;
                        }
                        TimeMark timeMark2 = timeMark;
                        return KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark2), ACTIVE_TIMEOUT_DURATION) >= 0 && active ? SnakeMacroMode.SOLO : SnakeMacroMode.WAIT;
                    }
                } else {
                    currentLastMarkedAt = null;
                    return SnakeMacroMode.DUO;
                }
            } else {
                currentLastMarkedAt = null;
                TimeMark timeMark3 = lastMarkedAt;
                if (lastMarkedAt == null) {
                    ValueTimeMark valueTimeMark2 = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                    long val2 = KotlinStdlib.valueTimeMarkUnbox(valueTimeMark2);
                    lastMarkedAt = KotlinStdlib.valueTimeMarkBox(val2);
                    timeMark3 = valueTimeMark2;
                }
                TimeMark timeMark4 = timeMark3;
                if (!SnakeDuoLinkClient.INSTANCE.isPrimaryActive() && KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark4), TIMEOUT_DURATION) < 0) {
                    return soloForNow;
                } else {
                    return active ? SnakeMacroMode.SOLO : SnakeMacroMode.WAIT;
                }
            }
        }
    }

    public final boolean getPartyWarp() {
        return (Boolean) partyWarpSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    @Subscribe
    private void onPost(PacketProcessEvent.Post post) {
        AutonullCombatHandler.INSTANCE.setPacket(post.getPacket());
    }

    public final SnakeMessage getUiState() {
        List list = null;
        List list2 = null;
        List list3 = null;
        LivingSnakeStrategy livingSnakeStrategy2 = livingSnakeStrategy;
        boolean flag = soloForNow == SnakeMacroMode.DUO;
        SnakeSleeperStrategy snakeSleeperStrategy = livingSnakeStrategy2 instanceof SnakeSleeperStrategy ? (SnakeSleeperStrategy) livingSnakeStrategy2 : null;
        if (livingSnakeStrategy2 instanceof SnakeSleeperStrategy) {
            SnakeSleeperStrategy snakeSleeperStrategy2 = snakeSleeperStrategy;
            snakeSleeperStrategy = flag ? snakeSleeperStrategy2 : null;
        } else {
            snakeSleeperStrategy = null;
        }
        SnakeSleeperStrategy snakeSleeperStrategy3 = snakeSleeperStrategy;
        SnakeMinerStrategy snakeMinerStrategy = livingSnakeStrategy2 instanceof SnakeMinerStrategy ? (SnakeMinerStrategy) livingSnakeStrategy2 : null;
        SnakeMinerStrategy snakeMinerStrategy2;
        if (livingSnakeStrategy2 instanceof SnakeMinerStrategy) {
            SnakeMinerStrategy snakeMinerStrategy3 = snakeMinerStrategy;
            snakeMinerStrategy2 = flag ? snakeMinerStrategy3 : null;
        } else {
            snakeMinerStrategy2 = null;
        }
        SnakeMinerStrategy snakeMinerStrategy4;
        boolean matched;
        String str;
        boolean matched2;
        boolean matched3;
        boolean matched4;
        String text;
        String text2;
        boolean matched5;
        boolean matched6;
        label125: {
            snakeMinerStrategy4 = snakeMinerStrategy2;
            text = this.getSnakeDuoRole().getLabel();
            text2 = SkyBlockProfileTracker.INSTANCE.getTEXT();
            matched5 = SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT;
            matched6 = this.shouldSnakeMacroFast();
            matched = this.shouldSnakeMacroCached();
            str = soloForNow.getLabel();
            matched2 = ((livingSnakeStrategy2 != null) && (livingSnakeStrategy2.hasActiveSnake()));
            matched3 = ((snakeSleeperStrategy3 != null) && (snakeSleeperStrategy3.isActive()));
            matched4 = ((snakeMinerStrategy4 != null) && (snakeMinerStrategy4.isCurrentActive()));
            if (snakeSleeperStrategy3 != null) {
                LivingMetalSnakeTracker activeSnake = snakeSleeperStrategy3.getActiveSnake();
                if (activeSnake != null) {
                    List items = activeSnake.getItems();
                    if (items != null) {
                        List list4 = items;
                        SnakeMessage.Companion COMPANION2 = SnakeMessage.COMPANION;
                        list = COMPANION2.resolveItems(list4);
                        break label125;
                    }
                }
            }
            list = null;
        }
        if (list == null) {
            list = CollectionsKt.emptyList();
        }
        List list5;
        label118: {
            list5 = list;
            if (snakeMinerStrategy4 != null) {
                BlockPos blockPosNow = snakeMinerStrategy4.getBlockPosNow();
                if (blockPosNow != null) {
                    BlockPos pos = blockPosNow;
                    Integer[] intVals = new Integer[] { pos.getX(), pos.getY(), pos.getZ() };
                    list2 = CollectionsKt.listOf(intVals);
                    break label118;
                }
            }
            list2 = null;
        }
        if (list2 == null) {
            list2 = CollectionsKt.emptyList();
        }
        List list6;
        label112: {
            list6 = list2;
            if (snakeMinerStrategy4 != null) {
                BlockPos blockPos = snakeMinerStrategy4.getBlockPos();
                if (blockPos != null) {
                    BlockPos pos2 = blockPos;
                    Integer[] intVals2 = new Integer[] { pos2.getX(), pos2.getY(), pos2.getZ() };
                    list3 = CollectionsKt.listOf(intVals2);
                    break label112;
                }
            }
            list3 = null;
        }
        if (list3 == null) {
            list3 = CollectionsKt.emptyList();
        }
        List list7 = list3;
        return new SnakeMessage("state", text, text2, matched5, matched6, matched, str, matched2, matched3, list5, matched4, list6, list7);
    }

    public final void setNo(String str) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), "No " + str + " in the hotbar.");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    private void updateSnakeMacroDirect() {
        String text = LivingSnakeTools.INSTANCE.getText();
        List list = new ArrayList();
        if (text != null && !LivingSnakeTools.INSTANCE.canText(text)) {
            list.add(new LivingMetalSnakeMacroFeature.PartnerConfigBinding("Rift pickaxe", !this.isSnakeMacro() || this.getSnakeDuoRole() == SnakeDuoRole.MINER, ((kotlin.jvm.functions.Function1) stack -> LivingMetalSnakeMacroFeature.canText(text, (ItemStack) stack))));
        }
        if (LivingSnakeTools.INSTANCE.shouldSnakeTools() && LivingSnakeTools.INSTANCE.getSnakeTools() == null) {
            list.add(new LivingMetalSnakeMacroFeature.PartnerConfigBinding("Frozen Water Pungi", !this.isSnakeMacro() || this.getSnakeDuoRole() == SnakeDuoRole.SLEEPER, ((kotlin.jvm.functions.Function1) (_a0) -> ((LivingSnakeTools) (LivingSnakeTools.INSTANCE)).canItemStack(((ItemStack) _a0)))));
        }
        if (!active) {
            CollectionsKt.removeAll(list, ((kotlin.jvm.functions.Function1) partnerConfigBinding -> LivingMetalSnakeMacroFeature.canPartnerConfigBinding((LivingMetalSnakeMacroFeature.PartnerConfigBinding) partnerConfigBinding)));
        }
        Iterable intRange = new IntRange(0, 7);
        Collection list2 = new ArrayList();
        for (Object item : intRange) {
            int idx = ((Number) item).intValue();
            if (MinecraftAccessor.getPlayer().getInventory().getItem(idx).isEmpty()) {
                list2.add(item);
            }
        }
        List list3 = (List) list2;
        Iterable iterable = list;
        int index;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            index = 0;
        } else {
            int index2 = 0;
            for (Object item2 : iterable) {
                LivingMetalSnakeMacroFeature.PartnerConfigBinding partnerConfigBinding2 = (LivingMetalSnakeMacroFeature.PartnerConfigBinding) item2;
                if (partnerConfigBinding2.isActive()) {
                    if (++index2 < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            index = index2;
        }
        int index3 = index;
        if (list3.size() < index3) {
            String macroName2 = this.getMacroName();
            Iterable iterable2 = list;
            String str = macroName2;
            Collection list4 = new ArrayList();
            for (Object item3 : iterable2) {
                LivingMetalSnakeMacroFeature.PartnerConfigBinding partnerConfigBinding3 = (LivingMetalSnakeMacroFeature.PartnerConfigBinding) item3;
                if (partnerConfigBinding3.isActive()) {
                    list4.add(item3);
                }
            }
            NebulaChatLogger.processTextSecondary(str, "Free a hotbar slot for the " + KotlinStringUtils.joinToString((List) list4, " and ", ((kotlin.jvm.functions.Function1) partnerConfigBinding -> LivingMetalSnakeMacroFeature.formatCharSequence((LivingMetalSnakeMacroFeature.PartnerConfigBinding) partnerConfigBinding))) + ".");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        } else {
            Iterable iterable3 = list;
            List list5 = CollectionsKt.take(CollectionsKt.sortedWith(iterable3, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         LivingMetalSnakeMacroFeature.PartnerConfigBinding cmpPartnerConfigBinding = (LivingMetalSnakeMacroFeature.PartnerConfigBinding)_cmpB1;
         Comparable cmpIsActive = cmpPartnerConfigBinding.isActive();
         cmpPartnerConfigBinding = (LivingMetalSnakeMacroFeature.PartnerConfigBinding)_cmpA1;
         Comparable cmpComparable = cmpIsActive;
         return ComparisonsKt.compareValues(cmpComparable, cmpPartnerConfigBinding.isActive());
      })), list3.size());
            List list6 = CollectionsKt.minus(list, CollectionsKt.toSet(list5));
            if (!list6.isEmpty()) {
                active = false;
                NebulaChatLogger.processTextPrimary(this.getMacroName(), "No free hotbar slot for the " + KotlinStringUtils.joinToString(list6, " and ", ((kotlin.jvm.functions.Function1) partnerConfigBinding -> LivingMetalSnakeMacroFeature.formatCharSequenceNow((LivingMetalSnakeMacroFeature.PartnerConfigBinding) partnerConfigBinding))) + ", so you won't go on alone when your partner is gone.");
            }
            if (list5.isEmpty()) {
                this.handleMacroState(LivingMetalSnakeMacroFeature.MacroState.Working);
            } else {
                this.handleMacroState(LivingMetalSnakeMacroFeature.MacroState.Preparing);
                IntRef intRef = new IntRef();
                intRef.element = list5.size();
                Iterable iterable4 = list5;
                int index4 = 0;
                for (Object item4 : iterable4) {
                    int index5 = index4++;
                    if (index5 < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    LivingMetalSnakeMacroFeature.PartnerConfigBinding partnerConfigBinding4 = (LivingMetalSnakeMacroFeature.PartnerConfigBinding) item4;
                    InventoryTaskManager.invokeWithDefaults(InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ActionEntry(partnerConfigBinding4.getHandlerCallback()), ((Number) list3.get(index5)).intValue(), 0, false, ((kotlin.jvm.functions.Function1) boolVal -> LivingMetalSnakeMacroFeature.handlePartnerConfigBinding(partnerConfigBinding4, intRef, ((java.lang.Boolean) boolVal).booleanValue())), 12, null);
                }
            }
        }
    }

    private int getRoleSetting() {
        return ((Number) roleSettingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
    }

    private void handleSnakeMacroMode(SnakeMacroMode snakeMacroMode) {
        LivingMetalSnakeTracker livingMetalSnakeTracker;
        label67: {
            if (livingSnakeStrategy != null) {
                livingMetalSnakeTracker = livingSnakeStrategy.getActiveSnake();
                if (livingMetalSnakeTracker != null) {
                    LivingMetalSnakeTracker livingMetalSnakeTracker2 = livingMetalSnakeTracker;
                    livingMetalSnakeTracker = soloForNow == SnakeMacroMode.DUO && snakeMacroMode == SnakeMacroMode.SOLO ? livingMetalSnakeTracker2 : null;
                    break label67;
                }
            }
            livingMetalSnakeTracker = null;
        }
        LivingMetalSnakeTracker livingMetalSnakeTracker3 = livingMetalSnakeTracker;
        String label = SnakeDuoLinkClient.INSTANCE.getLabel();
        String macroName2 = this.getMacroName();
        String label2 = soloForNow.getLabel();
        String label3 = snakeMacroMode.getLabel();
        String str;
        if (livingMetalSnakeTracker3 != null) {
            String text = label3;
            String text2 = label2;
            String text3 = macroName2;
            String text4 = ", taking over the snake at " + livingMetalSnakeTracker3.getBlockPos().toShortString();
            macroName2 = text3;
            label2 = text2;
            label3 = text;
            str = text4;
        } else {
            str = null;
        }
        if (str == null) {
            str = "";
        }
        String text5 = str;
        String text6 = label3;
        String text7 = label2;
        NebulaChatLogger.logText(macroName2, "Mode " + text7 + " -> " + text6 + text5);
        if (snakeMacroMode == SnakeMacroMode.DUO) {
            NebulaChatLogger.processTextAlternate(this.getMacroName(), "Working with " + label + " as the " + this.getSnakeDuoRole().getActiveLabel() + ".");
        } else if (snakeMacroMode == SnakeMacroMode.SOLO && this.isSnakeMacro()) {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), label + " can't work with you right now, going on alone.");
        } else if (snakeMacroMode == SnakeMacroMode.WAIT && lastMarkedAt != null) {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Waiting for " + label + ".");
        }
        if (livingSnakeStrategy != null) {
            livingSnakeStrategy.reset();
        }
        soloForNow = snakeMacroMode;
        activeLastMarkedAt = null;
        livingSnakeStrategy = this.resolveLivingSnakeStrategy(snakeMacroMode, livingMetalSnakeTracker3);
    }

    public final MacroStatsTracker.NamedEntry getSnakesStat() {
        return snakesStat;
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (!this.shouldSnakeMacroFast()) {
            this.returnOrStop(this.getStillness() ? "Not in the Living Cave or the Living Stillness." : "Not in the Living Cave.");
        } else {
            switch(macroState) {
                case Start:
                    this.updateSnakeMacroDirect();
                case Preparing:
                    break;
                case Working:
                    this.updateSnakeMacro();
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    private void updateSnakeMacroFast() {
        if (livingSnakeStrategy != null) {
            livingSnakeStrategy.reset();
        }
        livingSnakeStrategy = null;
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseAllInputs();
    }

    public static final Unit handleSnakeMacro(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public final Player getPlayer() {
        UUID uuidSerializer = SnakeDuoLinkClient.INSTANCE.getUuidSerializer();
        Player player;
        if (uuidSerializer != null) {
            UUID uuid = uuidSerializer;
            ClientLevel level = MinecraftAccessor.getLevel();
            player = level != null ? level.getPlayerByUUID(uuid) : null;
        } else {
            player = null;
        }
        return player;
    }

    public LivingMetalSnakeMacroFeature.LivingCaveTravelHandler getLivingCaveTravelHandler() {
        return new LivingMetalSnakeMacroFeature.LivingCaveTravelHandler();
    }

    private void updateSnakeMacroCached() {
        int snakeToolsSafe = LivingSnakeTools.INSTANCE.getSnakeToolsSafe();
        int idx = selectedIndex;
        if ((0 <= idx) && (idx < snakeToolsSafe)) {
            heartsStat.applyDistance((double) (snakeToolsSafe - selectedIndex));
            NebulaChatLogger.logText(this.getMacroName(), "+" + (snakeToolsSafe - selectedIndex) + " Living Metal Heart (" + snakeToolsSafe + " carried)");
            if (livingSnakeStrategy != null) {
                livingSnakeStrategy.onMetalHeartCollected();
            }
        }
        selectedIndex = snakeToolsSafe;
    }


    private Number getPartnerTimeout() {
        return (Number) partnerTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public final String getTextNow() {
        String str;
        if (macroState != LivingMetalSnakeMacroFeature.MacroState.Working) {
            str = "Getting the items ready";
        } else if (soloForNow == SnakeMacroMode.WAIT) {
            str = lastMarkedAt != null ? "Waiting for " + SnakeDuoLinkClient.INSTANCE.getLabel() : "Waiting for " + SnakeDuoLinkClient.INSTANCE.getLabel() + "'s snake";
        } else {
            if (livingSnakeStrategy != null) {
                str = livingSnakeStrategy.getStatusText();
                if (str != null) {
                    return str;
                }
            }
            str = "Starting";
        }
        return str;
    }

    @Subscribe
    private void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
        this.handleText("Subtitle", subTitle.getText());
    }

    public static enum MacroState {

        Start, Preparing, Working;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }



    public static final class PartnerConfigBinding {

        public final String label;

        public final boolean active;

        public final Function1 handlerCallback;

        public PartnerConfigBinding(String label2, boolean active2, Function1 handlerCallback2) {
            this.label = label2;
            this.active = active2;
            this.handlerCallback = handlerCallback2;
        }

        public final String getLabel() {
            return this.label;
        }

        public final boolean isActive() {
            return this.active;
        }

        public final Function1 getHandlerCallback() {
            return this.handlerCallback;
        }
    }



   public final static class SnakeHudSingletons {
      public static final LivingMetalSnakeMacroFeature.SnakeHudSingletons INSTANCE = new LivingMetalSnakeMacroFeature.SnakeHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(52298535, false, ((kotlin.jvm.functions.Function2) (composer, number) -> LivingMetalSnakeMacroFeature.SnakeHudSingletons.renderSnakeHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderSnakeHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            LivingSnakeHudOverlay.renderLivingSnake(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

   public final static class LivingCaveTravelHandler implements MacroTravelTask {
      public final RiftReturnAction riftTravelHelper = new RiftReturnAction(
         RiftWarpDestination.THE_BABA_YAGA, "Living Cave", true, ((kotlin.jvm.functions.Function0) () -> ((LivingMetalSnakeMacroFeature)(LivingMetalSnakeMacroFeature.INSTANCE)).shouldSnakeMacroFast())
      );
      public final LivingCaveFloorNavigator livingCaveHelper = new LivingCaveFloorNavigator(LivingMetalSnakeMacroFeature.INSTANCE.getMacroName());
      public boolean active;

      @Override
      public void start(Function0 action, Function1 callback) {
         if (LivingMetalSnakeMacroFeature.INSTANCE.shouldSnakeMacroFast()) {
            action.invoke();
         } else {
            boolean flag = RiftModule.INSTANCE.getRiftZone() == RiftZone.LivingStillness;
            boolean isPlayerStandingInZone = LivingCaveZoneCache.INSTANCE.isPlayerStandingInZone(LivingMetalZone.STILLNESS);
            if (!flag && !isPlayerStandingInZone) {
               this.riftTravelHelper.start(action, callback);
            } else {
               NebulaChatLogger.logText(
                  LivingMetalSnakeMacroFeature.INSTANCE.getMacroName(),
                  "In the Living Stillness (scoreboard area \""
                     + RiftModule.INSTANCE.getRiftZone().getLabel()
                     + "\", on its floor "
                     + isPlayerStandingInZone
                     + "), climbing out by the launch pad"
               );
               this.active = true;
               TickSchedulerUtils.repeatWhile(
                  TickScheduler.COMPANION.getPreTickScheduler(), ((kotlin.jvm.functions.Function0) () -> LivingMetalSnakeMacroFeature.LivingCaveTravelHandler.canLivingCaveTravelHandler(this)), ((kotlin.jvm.functions.Function0) () -> LivingMetalSnakeMacroFeature.LivingCaveTravelHandler.handleLivingCaveTravelHandler(this, action, callback))
               );
            }
         }
      }

      @Override
      public void cancel() {
         this.active = false;
         this.livingCaveHelper.processTarget();
         this.riftTravelHelper.cancel();
      }

      public static final boolean canLivingCaveTravelHandler(LivingMetalSnakeMacroFeature.LivingCaveTravelHandler livingCaveTravelHandler) {
         return livingCaveTravelHandler.active;
      }

      public static final Unit handleLivingCaveTravelHandler(LivingMetalSnakeMacroFeature.LivingCaveTravelHandler livingCaveTravelHandler, Function0 action, Function1 callback) {
         switch (livingCaveTravelHandler.livingCaveHelper.resolveCAVEEnum(LivingMetalZone.CAVE)) {
            case GOING:
               break;
            case THERE:
               livingCaveTravelHandler.active = false;
               action.invoke();
               break;
            case FAILED:
               livingCaveTravelHandler.active = false;
               callback.invoke("Couldn't get up from the Living Stillness");
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }

         return Unit.INSTANCE;
      }

      

   }

    public static final class LivingSnakeHudOverlay {
       public static final long LAST_TIMESTAMP = ColorKt.Color(4282280959L);

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderLivingSnake(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(-967786447);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             MacroHudComponents.renderSection(
                LivingMetalSnakeMacroFeature.INSTANCE.getMacroName(),
                "mining/heads/pure_lapis.png",
                null,
                LivingMetalSnakeMacroFeature.INSTANCE.getTextNow(),
                LAST_TIMESTAMP,
                null,
                null,
                0.0F,
                false,
                false,
                ComposableLambdaKt.rememberComposableLambda(-1640751408, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> LivingSnakeHudOverlay.renderLivingSnake(LivingMetalSnakeMacroFeature.INSTANCE, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                composer2,
                24624,
                6,
                996
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> LivingSnakeHudOverlay.renderLivingSnake(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderLivingSnake(LivingMetalSnakeMacroFeature livingMetalSnakeMacroFeature, ColumnScope columnScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             String str = "%,.0f";
             Object[] objs = new Object[]{livingMetalSnakeMacroFeature.getHeartsStat().getDistancePrimary()};
             MacroHudComponents.renderSection("Hearts / HR", String.format(str, objs), 0L, composer, 6, 4);
             MacroHudComponents.renderSectionPrimary("Mode", livingMetalSnakeMacroFeature.getSolo(), 0L, composer, 6, 4);
             if (livingMetalSnakeMacroFeature.isSnakeMacro()) {
                composer.startReplaceGroup(-509100580);
                MacroHudComponents.renderSectionPrimary("Partner", livingMetalSnakeMacroFeature.getText(), 0L, composer, 6, 4);
                composer.endReplaceGroup();
             } else {
                composer.startReplaceGroup(1397793490);
                composer.endReplaceGroup();
             }

             HudStat[] hudStats = new HudStat[]{
                MacroHudComponents.createText("Snakes", livingMetalSnakeMacroFeature.getSnakesStat()), MacroHudComponents.createText("Hearts", livingMetalSnakeMacroFeature.getHeartsStat())
             };
             List list = CollectionsKt.listOf(hudStats);
             HudStat[] hudStats2 = new HudStat[]{MacroHudComponents.createSessionTime(livingMetalSnakeMacroFeature.getSessionStats()), MacroHudComponents.resolveTarget()};
             MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOfNotNull(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       public static final Unit renderLivingSnake(int idx, Composer composer, int changed) {
          renderLivingSnake(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }
    }

    public static enum SnakeDuoRole {
       MINER("miner", "Miner"),
       SLEEPER("sleeper", "Sleeper");

       public final String label;
       public final String activeLabel;
       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

       private SnakeDuoRole(String label2, String activeLabel2) {
          this.label = label2;
          this.activeLabel = activeLabel2;
       }

       public final String getLabel() {
          return this.label;
       }

       public final String getActiveLabel() {
          return this.activeLabel;
       }

       public final SnakeDuoRole getSnakeDuoRole() {
          return this == MINER ? SLEEPER : MINER;
       }

    }

    public static enum SnakeMacroMode {
       DUO("duo"),
       SOLO("solo"),
       WAIT("wait");

       public final String label;
       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

       public final String getLabel() {
          return this.label;
       }


       private SnakeMacroMode(String label2) {
          this.label = label2;
       }
    }
}
