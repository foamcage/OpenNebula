package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.scene.ComposeScene;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.awt.Color;
import java.util.List;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPedestalScanner;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStatus;
import zip.nebula.client.feature.autonucleus.temple.TempleSkipController;
import zip.nebula.client.feature.miningqol.core.StructureScannerFeature;
import zip.nebula.client.feature.routes.editor.RouteDraft;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.module.mining.AutoNucleusModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeOverlayWidget;
import zip.nebula.client.ui.hud.core.HudOverlayRenderer;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class LobbySetupFeature implements FeatureBase, SettingsOwner {

    public static final LobbySetupFeature INSTANCE = new LobbySetupFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(LobbySetupFeature.class, "panelKey", "getPanelKey()Lzip/nebula/client/config/setting/Keybind;", 0),
        new PropertyReference1Impl(LobbySetupFeature.class, "alwaysShow", "getAlwaysShow()Z", 0)
    };

    public static final Color color = new Color(76, 175, 80);

    public static final Color secondaryColor = new Color(229, 165, 75);

    public static final Color altColor = new Color(170, 170, 170);

    public static final SettingCategory lobbySetupCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        AutoNucleusModule.INSTANCE.getConfigManager(),
        "Lobby Setup",
        null,
        2,
        null
    );

    public static final KeybindSetting panelKeySetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(342),
        "Setup Panel Key",
        "Hold it to use the setup panel with the mouse, or tap it to keep the panel open.",
        (Function1) boolVal -> LobbySetupFeature.resolveEnabled(((Boolean) boolVal).booleanValue()),
        null,
        null,
        48,
        null
    );

    public static final ToggleSetting alwaysShowSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Show Setup HUD",
        "Keeps the setup HUD up the whole time you're in the Crystal Hollows, through runs and their stops.",
        null,
        null,
        24,
        null
    );

    public static final HudPanelEntry other = new HudPanelEntry(
        "Nucleus Setup",
        (Function0) LobbySetupFeature::isSupported,
        (Function0) LobbySetupFeature::shouldSetupReady,
        LobbySetupFeature.PanelContentHolder.INSTANCE.getComposableContent()
    );

    public static final List ITEMS = CollectionsKt.listOf(other);

    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);

    public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(false);

    public static final MutableIntState mutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static final MutableState altUiState = ComposeStateUtils.mutableStateOf(false);

    public static int count;

    public static Integer secondaryCount;

    public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(2500, DurationUnit.MILLISECONDS));

    public final NucleusRouteValidator getTheTrip() {
        NucleusRouteValidator current = this.getUiState();
        if (current == null) {
            current = new NucleusRouteValidator(SkyBlockProfileTracker.INSTANCE.getTEXT());
            INSTANCE.updateUiState(current);
        }
        return current;
    }

    public final void setCount(int idx) {
        NucleusRouteValidator validator = this.getUiState();
        if (validator == null) {
            return;
        }
        NucleusLeg leg = validator.resolveLegForCount(idx);
        if (Objects.equals(leg.getTravel(), NucleusRouteSource.Auto.INSTANCE)) {
            this.setCountAlt(idx);
            return;
        }
        if (secondaryCount != null && secondaryCount == idx && !CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
            secondaryCount = null;
            validator.applyCount(idx, NucleusLeg.copyWithDefaults(leg, null, NucleusRouteSource.Auto.INSTANCE, 1, null));
            return;
        }
        secondaryCount = idx;
        TIMEOUT_DURATION.reset();
        NebulaChatLogger.processText("Auto Nucleus", "Click again to drop the recorded route of " + validator.resolveLabelForCount(idx) + ".");
    }

    public static final Unit resolveEnabled(boolean flag) {
        if (flag) {
            INSTANCE.updateLobbySetup();
        }
        return Unit.INSTANCE;
    }

    public final NucleusRouteValidator getUiState() {
        State state = uiState;
        return (NucleusRouteValidator) state.getValue();
    }

    public final String getText() {
        return this.getPanelKey().getText();
    }

    public final void setAltUi(boolean flag) {
        uiStateSetBoolean(altUiState, flag);
    }

    public final void setMutableInt(int idx) {
        mutableIntState.setIntValue(idx);
    }

    private void updateUiState(NucleusRouteValidator validator) {
        uiState.setValue(validator);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        count++;
        if (count % 20 != 0) {
            return;
        }
        boolean macroOrSkipActive = Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), AutoNucleusFeature.INSTANCE)
            || TempleSkipController.INSTANCE.isAltActive();
        StructureScannerFeature.INSTANCE.setCurrentActive(this.isSetupReady() || macroOrSkipActive);
        NucleusRouteValidator tripToScan = this.resolveTripToScan(macroOrSkipActive);
        if (tripToScan != null) {
            CrystalPedestalScanner.INSTANCE.processTheTrip(tripToScan);
        }
    }

    private NucleusRouteValidator resolveTripToScan(boolean macroOrSkipActive) {
        if (this.isSetupReady()) {
            return this.getTheTrip();
        }
        return macroOrSkipActive ? this.getUiState() : null;
    }

    public static final boolean isSupported() {
        return true;
    }

    public final boolean isSecondaryUi() {
        State state = secondaryUiState;
        return (Boolean) state.getValue();
    }

    private boolean getAlwaysShow() {
        return (Boolean) alwaysShowSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final void setEntry(TempleSkipController.FirstKind firstKind) {
        NucleusRouteValidator validator = this.getUiState();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (validator == null || player == null) {
            return;
        }
        if (!player.onGround()) {
            NebulaChatLogger.processTextSecondary("Auto Nucleus", "Stand on the block the skip should etherwarp onto.");
            return;
        }
        validator.setUiStatePrimary(MapsKt.plus(validator.getUiStatePrimary(), TuplesKt.to(firstKind, player.blockPosition().below())));
        NebulaChatLogger.processTextAlternate("Auto Nucleus", "Temple Skip: " + firstKind.getText() + " is the block you stand on now.");
    }

    public final boolean canHandleAmount(double mouseX, double mouseY) {
        if (MinecraftAccessor.getInstance().gui.hud.isHidden() || !HudLayoutRegistry.INSTANCE.isHudPanel(other)) {
            return false;
        }
        Rect bounds = HudLayoutRegistry.INSTANCE.resolveBoundsRect(other);
        if (bounds == null) {
            return false;
        }
        int guiScale = MinecraftAccessor.getInstance().getWindow().getGuiScale();
        float scaledX = (float) (mouseX * (double) guiScale);
        float scaledY = (float) (mouseY * (double) guiScale);
        long rawX = (long) Float.floatToRawIntBits(scaledX);
        long rawY = (long) Float.floatToRawIntBits(scaledY);
        return ComposeUnits.rectContains(bounds, ComposeUnits.offset((rawX << 32) | (rawY & 0xFFFFFFFFL)));
    }

    public final void updateLobbySetup() {
        if (!this.isSetupReady()
            || MacroLifecycleManager.INSTANCE.getActiveMacro() != null
            || RouteEditorFeature.INSTANCE.getBuilderSession() != null
            || MinecraftAccessor.getInstance().gui.screen() != null
            || MinecraftAccessor.getInstance().gui.hud.isHidden()) {
            return;
        }
        HudLayoutRegistry.INSTANCE.applyHudPanel(other);
        NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, new LobbySetupFeature.NucleusSetupScreen());
    }

    private void updateSecondaryUi(boolean flag) {
        uiStateSetBoolean(secondaryUiState, flag);
    }

    private static void uiStateSetBoolean(MutableState state, boolean value) {
        state.setValue(Boolean.valueOf(value));
    }

    public final void updateLobbySetupSecondary() {
        if (this.isAltUi()) {
            MinecraftAccessor.getInstance().gui.setScreen(null);
        }
        this.updateSecondaryUi(false);
    }

    public final void setCountSecondary(int idx) {
        NucleusRouteValidator validator = this.getUiState();
        if (validator == null || idx == 0) {
            return;
        }
        NucleusLeg leg = validator.resolveLegForCount(idx);
        NucleusTravelMode nextStart = leg.getStart() == NucleusTravelMode.NUCLEUS
            ? NucleusTravelMode.DIRECT
            : NucleusTravelMode.NUCLEUS;
        validator.applyCount(idx, NucleusLeg.copyWithDefaults(leg, nextStart, null, 2, null));
    }

    public final void updateLobbySetupAlt() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
            NebulaChatLogger.processTextSecondary("Auto Nucleus", "Open the setup in the Crystal Hollows.");
            return;
        }
        this.getTheTrip();
        this.updateSecondaryUi(true);
        HudLayoutRegistry.INSTANCE.applyHudPanel(other);
        NebulaChatLogger.processText(
            "Auto Nucleus",
            "Fly to each structure, its row fills in when its NPC or crystal is seen. Hold " + this.getText() + " to edit the setup."
        );
    }

    @Override
    public SettingCategory getSettingCategory() {
        return lobbySetupCategory;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    public final boolean canHandleType(Type type, int idx) {
        Key key = this.getPanelKey().getKey();
        return key.getType() == type && key.getValue() == idx;
    }

    public final void setCountAlt(int idx) {
        NucleusRouteValidator validator = this.getUiState();
        if (validator == null) {
            return;
        }
        NucleusLeg leg = validator.resolveLegForCount(idx);
        if (idx == validator.getStateList().size() && leg.getStart() == NucleusTravelMode.NUCLEUS) {
            NebulaChatLogger.processTextSecondary(
                "Auto Nucleus",
                "The trip back warps to the Nucleus. Switch it to direct to record a route."
            );
            return;
        }
        String routeName = "Auto Nucleus/" + resolveZoneRouteLabel(validator, idx);
        RouteDraft draft = createRouteDraft(leg, routeName);
        if (this.isAltUi()) {
            MinecraftAccessor.getInstance().gui.setScreen(null);
        }
        RouteEditorFeature.INSTANCE.processBuilderSession(
            draft,
            (Function1) routeBase -> LobbySetupFeature.resolveTheTrip(validator, idx, leg, (RouteBase) routeBase)
        );
    }

    private static String resolveZoneRouteLabel(NucleusRouteValidator validator, int idx) {
        CrystalZoneState state = (CrystalZoneState) CollectionsKt.getOrNull(validator.getStateList(), idx);
        if (state != null && state.getZone() != null && state.getZone().getLabel() != null) {
            return state.getZone().getLabel();
        }
        return "Return";
    }

    private static RouteDraft createRouteDraft(NucleusLeg leg, String routeName) {
        if (leg.getTravel() instanceof NucleusRouteSource.Recorded recorded) {
            RouteDraft existingDraft = RouteDraft.COMPANION.fromRoute(recorded.getRoute());
            if (existingDraft != null) {
                return existingDraft;
            }
        }
        if (leg.getStart() == NucleusTravelMode.NUCLEUS) {
            return new RouteDraft(
                routeName,
                RouteBuilderCommand.PrimaryMode.Warp,
                "nucleus",
                SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS
            );
        }
        return new RouteDraft(routeName, RouteBuilderCommand.PrimaryMode.Simple);
    }

    private Keybind getPanelKey() {
        return (Keybind) panelKeySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final boolean isAltUi() {
        State state = altUiState;
        return (Boolean) state.getValue();
    }

    public final boolean isColor() {
        long windowHandle = MinecraftAccessor.getInstance().getWindow().handle();
        Key key = this.getPanelKey().getKey();
        return switch (key.getType()) {
            case KEYSYM -> GLFW.glfwGetKey(windowHandle, key.getValue()) == 1;
            case MOUSE -> GLFW.glfwGetMouseButton(windowHandle, key.getValue()) == 1;
            default -> false;
        };
    }

    public final int getMutableInt() {
        IntState intState = mutableIntState;
        return intState.getIntValue();
    }

    public static final Unit resolveTheTrip(NucleusRouteValidator validator, int idx, NucleusLeg leg, RouteBase routeBase) {
        if (INSTANCE.getUiState() == validator && validator.resolveLegForCount(idx).getStart() == leg.getStart()) {
            validator.applyCount(
                idx,
                NucleusLeg.copyWithDefaults(validator.resolveLegForCount(idx), null, new NucleusRouteSource.Recorded(routeBase), 1, null)
            );
        }
        return Unit.INSTANCE;
    }

    public final boolean isSetupReady() {
        return this.isSecondaryUi()
            || (this.getAlwaysShow() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (this.getUiState() == null && !this.isSecondaryUi()) {
            return;
        }
        if (RouteEditorFeature.INSTANCE.hasStateSecondary()) {
            RouteEditorFeature.INSTANCE.openTarget();
        }
        this.updateLobbySetupSecondary();
        this.updateUiState(null);
        this.setMutableInt(0);
        secondaryCount = null;
    }

    public final void updateLobbySetupFallback() {
        NucleusRouteValidator validator = this.getUiState();
        if (validator == null) {
            return;
        }
        CrystalZoneState zoneState = (CrystalZoneState) CollectionsKt.getOrNull(validator.getStateList(), this.getMutableInt());
        if (zoneState == null) {
            NebulaChatLogger.processTextSecondary("Auto Nucleus", "Select a structure first.");
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        BlockPos pos = player.blockPosition();
        if (pos == null) {
            return;
        }
        NucleusWaypointRole targetRole = resolveTargetWaypointRole(zoneState);
        zoneState.recordSpot(targetRole, new ZoneSpot(pos, WaypointDiscoverySource.MANUAL));
        NebulaChatLogger.processTextAlternate(
            "Auto Nucleus",
            zoneState.getZone().getLabel() + ": " + targetRole.getLabel() + " set here."
        );
    }

    private static NucleusWaypointRole resolveTargetWaypointRole(CrystalZoneState zoneState) {
        return switch (zoneState.getZone()) {
            case MINES_OF_DIVAN -> NucleusWaypointRole.CENTER;
            default -> findFirstUnverifiedOrDefaultRole(zoneState);
        };
    }

    private static NucleusWaypointRole findFirstUnverifiedOrDefaultRole(CrystalZoneState zoneState) {
        for (Object item : zoneState.getZone().getItems()) {
            NucleusWaypointRole role = (NucleusWaypointRole) item;
            ZoneSpot spot = (ZoneSpot) zoneState.getSpots().get(role);
            if (spot == null || !spot.isVerified()) {
                return role;
            }
        }
        return (NucleusWaypointRole) CollectionsKt.first(zoneState.getZone().getItems());
    }

    public static final boolean shouldSetupReady() {
        return INSTANCE.isSetupReady();
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        NucleusRouteValidator validator = this.getUiState();
        if (validator == null || !this.isSetupReady()) {
            return;
        }
        for (Object item : validator.getStateList()) {
            renderZoneSpots(render3DEvent, (CrystalZoneState) item);
        }
    }

    private static void renderZoneSpots(Render3DEvent render3DEvent, CrystalZoneState zoneState) {
        Color readyColor = Objects.equals(zoneState.getReadinessStatus(), NucleusCrystalStatus.Ready.INSTANCE)
            ? color
            : secondaryColor;
        for (Entry entry : (Iterable<Entry>) zoneState.getSpots().entrySet()) {
            NucleusWaypointRole role = (NucleusWaypointRole) entry.getKey();
            ZoneSpot spot = (ZoneSpot) entry.getValue();
            Color spotColor = spot.isVerified() ? readyColor : altColor;
            AABB bounds = new AABB(spot.getPos());
            WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, bounds, ColorUtil.withAlpha(spotColor, 40), spotColor, 2.0, false, false);
            String suffix = spot.isVerified() ? "" : "?";
            String labelText = zoneState.getZone().getLabel() + ": " + role.getLabel() + suffix;
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                render3DEvent,
                WorldUtils.centerOf(spot.getPos()).add(0.0, 1.5, 0.0),
                NebulaChatLogger.resolveLabelComponent(labelText),
                spotColor,
                false,
                0.0,
                false,
                0.0F,
                null,
                240,
                null
            );
        }
    }

    public final void updateLobbySetupExtra() {
        NucleusRouteValidator validator = this.getUiState();
        if (validator == null) {
            return;
        }
        if (validator.isReadyPrimary()) {
            this.updateLobbySetupSecondary();
            if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), AutoNucleusFeature.INSTANCE)) {
                MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, AutoNucleusFeature.INSTANCE, null, 2, null);
            }
            return;
        }
        String reason = validator.getLabelAlt();
        if (reason == null) {
            reason = findFirstMissingZoneMessage(validator);
        }
        NebulaChatLogger.processTextSecondary("Auto Nucleus", reason);
    }

    private static String findFirstMissingZoneMessage(NucleusRouteValidator validator) {
        for (Object item : validator.getStateList()) {
            CrystalZoneState zoneState = (CrystalZoneState) item;
            if (Objects.equals(zoneState.getReadinessStatus(), NucleusCrystalStatus.NotFound.INSTANCE)) {
                return zoneState.getZone().getLabel() + " wasn't found yet.";
            }
        }
        throw new NoSuchElementException("Collection contains no element matching the predicate.");
    }

    public static final class PanelContentHolder {
        public static final LobbySetupFeature.PanelContentHolder INSTANCE = new LobbySetupFeature.PanelContentHolder();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            1987441836,
            false,
            (Function2) (composer, number) -> LobbySetupFeature.PanelContentHolder.renderContent((Composer) composer, ((Number) number).intValue())
        );

        public final Function2 getComposableContent() {
            return composableContent;
        }

        public static final Unit renderContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                NucleusSetupPanel.renderContent(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }

    public static final class NucleusSetupScreen extends Screen {
        public final long timestamp = System.currentTimeMillis();
        public boolean enabled = LobbySetupFeature.INSTANCE.isColor();
        public final ComposeOverlayWidget entry = new ComposeOverlayWidget(
            this.title,
            (Function0) LobbySetupFeature.NucleusSetupScreen::resolveComposeScene,
            (Function2) (x, y) -> LobbySetupFeature.INSTANCE.canHandleAmount(
                KotlinReflectBridge.unboxDouble(x),
                KotlinReflectBridge.unboxDouble(y)
            )
        );

        public NucleusSetupScreen() {
            super(Component.literal("Nucleus Setup"));
        }

        @Override
        public void init() {
            this.addRenderableWidget(this.entry);
        }

        @Override
        public void added() {
            super.added();
            LobbySetupFeature.INSTANCE.setAltUi(true);
        }

        @Override
        public void removed() {
            this.entry.closeComposeScene();
            LobbySetupFeature.INSTANCE.setAltUi(false);
            super.removed();
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor graphics, int idx, int index, float floatVal) {
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
            if (LobbySetupFeature.INSTANCE.canHandleType(Type.MOUSE, mouseButtonEvent.button())) {
                return this.shouldEnabled();
            }
            super.mouseClicked(mouseButtonEvent, flag);
            return true;
        }

        @Override
        public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
            if (LobbySetupFeature.INSTANCE.canHandleType(Type.MOUSE, mouseButtonEvent.button()) && this.enabled) {
                return this.checkEnabled();
            }
            return super.mouseReleased(mouseButtonEvent);
        }

        @Override
        public boolean keyPressed(KeyEvent keyEvent) {
            if (LobbySetupFeature.INSTANCE.canHandleType(Type.KEYSYM, keyEvent.key())) {
                return this.shouldEnabled();
            }
            return super.keyPressed(keyEvent);
        }

        @Override
        public boolean keyReleased(KeyEvent keyEvent) {
            if (LobbySetupFeature.INSTANCE.canHandleType(Type.KEYSYM, keyEvent.key()) && this.enabled) {
                return this.checkEnabled();
            }
            return true;
        }

        private boolean shouldEnabled() {
            if (!this.enabled) {
                this.onClose();
            }
            return true;
        }

        private boolean checkEnabled() {
            this.enabled = false;
            if (System.currentTimeMillis() - this.timestamp > 250L) {
                this.onClose();
            }
            return true;
        }

        public static final ComposeScene resolveComposeScene() {
            return HudOverlayRenderer.INSTANCE.getOrCreateScene();
        }
    }
}
