package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.scene.ComposeScene;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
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
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.Keybind;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.miningqol.core.StructureScannerFeature;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.editor.RouteDraft;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.AutoNucleusModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.runtime.ComposeOverlayWidget;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudOverlayRenderer;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPedestalScanner;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStatus;
import zip.nebula.client.feature.autonucleus.temple.TempleSkipController;
public final class LobbySetupFeature implements FeatureBase, SettingsOwner {

    public static final LobbySetupFeature INSTANCE = new LobbySetupFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final Color color = new Color(76, 175, 80);

    public static final Color secondaryColor = new Color(229, 165, 75);

    public static final Color altColor = new Color(170, 170, 170);

    public static final SettingCategory lobbySetupCategory = ConfigManager.getOrCreateCategoryWithDefaults(AutoNucleusModule.INSTANCE.getConfigManager(), "Lobby Setup", null, 2, null);

    public static final KeybindSetting panelKeySetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(342), "Setup Panel Key", "Hold it to use the setup panel with the mouse, or tap it to keep the panel open.", ((kotlin.jvm.functions.Function1) boolVal -> LobbySetupFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 48, null);

    public static final ToggleSetting alwaysShowSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), false, "Show Setup HUD", "Keeps the setup HUD up the whole time you're in the Crystal Hollows, through runs and their stops.", null, null, 24, null);

    public static final HudPanelEntry other = new HudPanelEntry("Nucleus Setup", ((kotlin.jvm.functions.Function0) LobbySetupFeature::isSupported), ((kotlin.jvm.functions.Function0) LobbySetupFeature::shouldSetupReady), LobbySetupFeature.PanelContentHolder.INSTANCE.getComposableContent());

    public static final List ITEMS = CollectionsKt.listOf(other);

    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);

    public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(false);

    public static final MutableIntState mutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static final MutableState altUiState = ComposeStateUtils.mutableStateOf(false);

    public static int count;

    public static Integer secondaryCount;

    public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(2500, DurationUnit.MILLISECONDS));

    public final NucleusRouteValidator getTheTrip() {
        NucleusRouteValidator uiState2 = this.getUiState();
        if (uiState2 == null) {
            NucleusRouteValidator nucleusRouteValidator = new NucleusRouteValidator(SkyBlockProfileTracker.INSTANCE.getTEXT());
            INSTANCE.updateUiState(nucleusRouteValidator);
            uiState2 = nucleusRouteValidator;
        }
        return uiState2;
    }

    public final void setCount(int idx) {
        NucleusRouteValidator uiState2 = this.getUiState();
        if (uiState2 != null) {
            NucleusRouteValidator nucleusRouteValidator = uiState2;
            NucleusLeg nucleusLeg = nucleusRouteValidator.resolveLegForCount(idx);
            if (Objects.equals(nucleusLeg.getTravel(), NucleusRouteSource.Auto.INSTANCE)) {
                this.setCountAlt(idx);
            } else if (secondaryCount != null && secondaryCount == idx && !CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
                secondaryCount = null;
                nucleusRouteValidator.applyCount(idx, NucleusLeg.copyWithDefaults(nucleusLeg, null, NucleusRouteSource.Auto.INSTANCE, 1, null));
            } else {
                secondaryCount = idx;
                TIMEOUT_DURATION.reset();
                NebulaChatLogger.processText("Auto Nucleus", "Click again to drop the recorded route of " + nucleusRouteValidator.resolveLabelForCount(idx) + ".");
            }
        }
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
        MutableState state = altUiState;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public final void setMutableInt(int idx) {
        MutableIntState intState = mutableIntState;
        intState.setIntValue(idx);
    }

    private void updateUiState(NucleusRouteValidator nucleusRouteValidator) {
        MutableState state = uiState;
        state.setValue(nucleusRouteValidator);
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        count++;
        if (count % 20 == 0) {
            boolean flag = Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), AutoNucleusFeature.INSTANCE) || TempleSkipController.INSTANCE.isAltActive();
            StructureScannerFeature.INSTANCE.setCurrentActive(this.isSetupReady() || flag);
            NucleusRouteValidator nucleusRouteValidator;
            if (this.isSetupReady()) {
                nucleusRouteValidator = this.getTheTrip();
            } else {
                NucleusRouteValidator uiState2 = this.getUiState();
                nucleusRouteValidator = flag ? uiState2 : null;
            }
            if (nucleusRouteValidator != null) {
                NucleusRouteValidator nucleusRouteValidator2 = nucleusRouteValidator;
                CrystalPedestalScanner.INSTANCE.processTheTrip(nucleusRouteValidator2);
            }
        }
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
        NucleusRouteValidator uiState2 = this.getUiState();
        if (uiState2 != null) {
            NucleusRouteValidator nucleusRouteValidator = uiState2;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                if (!player2.onGround()) {
                    NebulaChatLogger.processTextSecondary("Auto Nucleus", "Stand on the block the skip should etherwarp onto.");
                } else {
                    nucleusRouteValidator.setUiStatePrimary(MapsKt.plus(nucleusRouteValidator.getUiStatePrimary(), TuplesKt.to(firstKind, player2.blockPosition().below())));
                    NebulaChatLogger.processTextAlternate("Auto Nucleus", "Temple Skip: " + firstKind.getText() + " is the block you stand on now.");
                }
            }
        }
    }

    public final boolean canHandleAmount(double doubleVal, double doubleVal2) {
        int guiScale = MinecraftAccessor.getInstance().getWindow().getGuiScale();
        if (!MinecraftAccessor.getInstance().gui.hud.isHidden() && HudLayoutRegistry.INSTANCE.isHudPanel(other)) {
            Rect rect = HudLayoutRegistry.INSTANCE.resolveBoundsRect(other);
            boolean flag;
            if (rect != null) {
                float amount = (float) (doubleVal * (double) guiScale);
                float amount2 = (float) (doubleVal2 * (double) guiScale);
                long val = (long) Float.floatToRawIntBits(amount);
                long val2 = (long) Float.floatToRawIntBits(amount2);
                flag = ComposeUnits.rectContains(rect, ComposeUnits.offset(val << 32 | val2 & 4294967295L));
            } else {
                flag = false;
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    public final void updateLobbySetup() {
        if (this.isSetupReady() && MacroLifecycleManager.INSTANCE.getActiveMacro() == null && RouteEditorFeature.INSTANCE.getBuilderSession() == null && MinecraftAccessor.getInstance().gui.screen() == null && !MinecraftAccessor.getInstance().gui.hud.isHidden()) {
            HudLayoutRegistry.INSTANCE.applyHudPanel(other);
            NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, new LobbySetupFeature.NucleusSetupScreen());
        }
    }

    private void updateSecondaryUi(boolean flag) {
        MutableState state = secondaryUiState;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public final void updateLobbySetupSecondary() {
        if (this.isAltUi()) {
            MinecraftAccessor.getInstance().gui.setScreen(null);
        }
        this.updateSecondaryUi(false);
    }

    public final void setCountSecondary(int idx) {
        NucleusRouteValidator uiState2 = this.getUiState();
        if (uiState2 != null) {
            NucleusRouteValidator nucleusRouteValidator = uiState2;
            if (idx != 0) {
                NucleusLeg nucleusLeg = nucleusRouteValidator.resolveLegForCount(idx);
                NucleusTravelMode nucleusTravelMode = nucleusLeg.getStart() == NucleusTravelMode.NUCLEUS ? NucleusTravelMode.DIRECT : NucleusTravelMode.NUCLEUS;
                nucleusRouteValidator.applyCount(idx, NucleusLeg.copyWithDefaults(nucleusLeg, nucleusTravelMode, null, 2, null));
            }
        }
    }

    public final void updateLobbySetupAlt() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
            NebulaChatLogger.processTextSecondary("Auto Nucleus", "Open the setup in the Crystal Hollows.");
        } else {
            this.getTheTrip();
            this.updateSecondaryUi(true);
            HudLayoutRegistry.INSTANCE.applyHudPanel(other);
            NebulaChatLogger.processText("Auto Nucleus", "Fly to each structure, its row fills in when its NPC or crystal is seen. Hold " + this.getText() + " to edit the setup.");
        }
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
        return this.getPanelKey().getKey().getType() == type && this.getPanelKey().getKey().getValue() == idx;
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(LobbySetupFeature.class, "panelKey", "getPanelKey()Lzip/nebula/client/config/setting/Keybind;", 0), new PropertyReference1Impl(LobbySetupFeature.class, "alwaysShow", "getAlwaysShow()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    public final void setCountAlt(int idx) {
        String str = null;
        RouteDraft routeDraft = null;
        NucleusRouteValidator uiState2 = this.getUiState();
        if (uiState2 != null) {
            NucleusRouteValidator nucleusRouteValidator = uiState2;
            NucleusLeg nucleusLeg = nucleusRouteValidator.resolveLegForCount(idx);
            if (idx == nucleusRouteValidator.getStateList().size() && nucleusLeg.getStart() == NucleusTravelMode.NUCLEUS) {
                NebulaChatLogger.processTextSecondary("Auto Nucleus", "The trip back warps to the Nucleus. Switch it to direct to record a route.");
            } else {
                label52: {
                    CrystalZoneState orNull = (CrystalZoneState) CollectionsKt.getOrNull(nucleusRouteValidator.getStateList(), idx);
                    if (orNull != null) {
                        NucleusCrystalStage zone = orNull.getZone();
                        if (zone != null) {
                            str = zone.getLabel();
                            if (str != null) {
                                break label52;
                            }
                        }
                    }
                    str = "Return";
                }
                label45: {
                    String text = "Auto Nucleus/" + str;
                    NucleusRouteSource travel = nucleusLeg.getTravel();
                    NucleusRouteSource.Recorded recorded = travel instanceof NucleusRouteSource.Recorded ? (NucleusRouteSource.Recorded) travel : null;
                    if (travel instanceof NucleusRouteSource.Recorded) {
                        NucleusRouteSource.Recorded recorded2 = recorded;
                        routeDraft = RouteDraft.COMPANION.fromRoute(recorded2.getRoute());
                        if (routeDraft != null) {
                            break label45;
                        }
                    }
                    routeDraft = nucleusLeg.getStart() == NucleusTravelMode.NUCLEUS ? new RouteDraft(text, RouteBuilderCommand.PrimaryMode.Warp, "nucleus", SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) : new RouteDraft(text, RouteBuilderCommand.PrimaryMode.Simple);
                }
                RouteDraft routeDraft2 = routeDraft;
                if (this.isAltUi()) {
                    MinecraftAccessor.getInstance().gui.setScreen(null);
                }
                RouteEditorFeature.INSTANCE.processBuilderSession(routeDraft2, ((kotlin.jvm.functions.Function1) routeBase -> LobbySetupFeature.resolveTheTrip(nucleusRouteValidator, idx, nucleusLeg, (RouteBase) routeBase)));
            }
        }
    }

    private Keybind getPanelKey() {
        return (Keybind) panelKeySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final boolean isAltUi() {
        State state = altUiState;
        return (Boolean) state.getValue();
    }

    public final boolean isColor() {
        return switch(LobbySetupFeature.EntryAlt.secondaryStateIndices[this.getPanelKey().getKey().getType().ordinal()]) {
            case 1 ->
                GLFW.glfwGetKey(MinecraftAccessor.getInstance().getWindow().handle(), this.getPanelKey().getKey().getValue()) == 1;
            case 2 ->
                GLFW.glfwGetMouseButton(MinecraftAccessor.getInstance().getWindow().handle(), this.getPanelKey().getKey().getValue()) == 1;
            default ->
                false;
        };
    }

    public final int getMutableInt() {
        IntState intState = mutableIntState;
        return intState.getIntValue();
    }

    public static final Unit resolveTheTrip(NucleusRouteValidator nucleusRouteValidator, int idx, NucleusLeg nucleusLeg, RouteBase routeBase) {
        if (INSTANCE.getUiState() == nucleusRouteValidator && nucleusRouteValidator.resolveLegForCount(idx).getStart() == nucleusLeg.getStart()) {
            nucleusRouteValidator.applyCount(idx, NucleusLeg.copyWithDefaults(nucleusRouteValidator.resolveLegForCount(idx), null, new NucleusRouteSource.Recorded(routeBase), 1, null));
        }
        return Unit.INSTANCE;
    }

    public final boolean isSetupReady() {
        return this.isSecondaryUi() || this.getAlwaysShow() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS;
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (this.getUiState() != null || this.isSecondaryUi()) {
            if (RouteEditorFeature.INSTANCE.hasStateSecondary()) {
                RouteEditorFeature.INSTANCE.openTarget();
            }
            this.updateLobbySetupSecondary();
            this.updateUiState(null);
            this.setMutableInt(0);
            secondaryCount = null;
        }
    }

    public final void updateLobbySetupFallback() {
        Object uiState2 = this.getUiState();
        if (uiState2 != null) {
            NucleusRouteValidator nucleusRouteValidator = ((NucleusRouteValidator) uiState2);
            CrystalZoneState orNull = (CrystalZoneState) CollectionsKt.getOrNull(nucleusRouteValidator.getStateList(), this.getMutableInt());
            if (orNull == null) {
                NebulaChatLogger.processTextSecondary("Auto Nucleus", "Select a structure first.");
            } else {
                CrystalZoneState crystalZoneState = orNull;
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    BlockPos pos = player.blockPosition();
                    if (pos != null) {
                        BlockPos pos2 = pos;
                        Object nucleusWaypointRole;
                        if (LobbySetupFeature.EntryAlt.stateIndices[crystalZoneState.getZone().ordinal()] == 1) {
                            nucleusWaypointRole = NucleusWaypointRole.CENTER;
                        } else {
                            Iterable items = crystalZoneState.getZone().getItems();
                            label54: {
                                for (Object item : items) {
                                    NucleusWaypointRole nucleusWaypointRole2 = (NucleusWaypointRole) item;
                                    ZoneSpot zoneSpot = (ZoneSpot) crystalZoneState.getSpots().get(nucleusWaypointRole2);
                                    if (!(zoneSpot != null) || (!zoneSpot.isVerified())) {
                                        uiState2 = item;
                                        break label54;
                                    }
                                }
                                uiState2 = null;
                            }
                            nucleusWaypointRole = (uiState2);
                            if ((NucleusWaypointRole)(uiState2) == null) {
                                nucleusWaypointRole = CollectionsKt.first(crystalZoneState.getZone().getItems());
                            }
                        }
                        NucleusWaypointRole nucleusWaypointRole3 = ((NucleusWaypointRole) nucleusWaypointRole);
                        crystalZoneState.recordSpot(nucleusWaypointRole3, new ZoneSpot(pos2, WaypointDiscoverySource.MANUAL));
                        NebulaChatLogger.processTextAlternate("Auto Nucleus", crystalZoneState.getZone().getLabel() + ": " + nucleusWaypointRole3.getLabel() + " set here.");
                        return;
                    }
                }
            }
        }
    }

    public static final boolean shouldSetupReady() {
        return INSTANCE.isSetupReady();
    }


    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        NucleusRouteValidator uiState2 = this.getUiState();
        if (uiState2 != null) {
            NucleusRouteValidator nucleusRouteValidator = uiState2;
            if (this.isSetupReady()) {
                Iterable stateList = nucleusRouteValidator.getStateList();
                for (Object item : stateList) {
                    CrystalZoneState crystalZoneState = (CrystalZoneState) item;
                    Color color2 = Objects.equals(crystalZoneState.getReadinessStatus(), NucleusCrystalStatus.Ready.INSTANCE) ? color : secondaryColor;
                    for (Entry entry : ((Iterable<java.util.Map.Entry>)(crystalZoneState.getSpots().entrySet()))) {
                        NucleusWaypointRole key = (NucleusWaypointRole) entry.getKey();
                        ZoneSpot value = (ZoneSpot) entry.getValue();
                        Color color3 = value.isVerified() ? color2 : altColor;
                        AABB bounds = new AABB(value.getPos());
                        WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, bounds, ColorUtil.withAlpha(color3, 40), color3, 2.0, false, false);
                        String label = crystalZoneState.getZone().getLabel();
                        String label2 = key.getLabel();
                        String str = value.isVerified() ? "" : "?";
                        String text = label2;
                        String text2 = label + ": " + text + str;
                        WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, WorldUtils.centerOf(value.getPos()).add(0.0, 1.5, 0.0), NebulaChatLogger.resolveLabelComponent(text2), color3, false, 0.0, false, 0.0F, null, 240, null);
                    }
                }
            }
        }
    }

    public final void updateLobbySetupExtra() {
        NucleusRouteValidator uiState2 = this.getUiState();
        if (uiState2 != null) {
            NucleusRouteValidator nucleusRouteValidator = uiState2;
            if (nucleusRouteValidator.isReadyPrimary()) {
                this.updateLobbySetupSecondary();
                if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), AutoNucleusFeature.INSTANCE)) {
                    MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, AutoNucleusFeature.INSTANCE, null, 2, null);
                }
            } else {
                String labelAlt = nucleusRouteValidator.getLabelAlt();
                if (labelAlt == null) {
                    Iterable stateList = nucleusRouteValidator.getStateList();
                    Iterator it = stateList.iterator();
                    Object obj;
                    CrystalZoneState crystalZoneState;
                    do {
                        if (!it.hasNext()) {
                            throw new NoSuchElementException("Collection contains no element matching the predicate.");
                        }
                        obj = it.next();
                        crystalZoneState = (CrystalZoneState) obj;
                    } while (!Objects.equals(crystalZoneState.getReadinessStatus(), NucleusCrystalStatus.NotFound.INSTANCE));
                    CrystalZoneState crystalZoneState2 = (CrystalZoneState) obj;
                    labelAlt = crystalZoneState2.getZone().getLabel() + " wasn't found yet.";
                }
                String str = labelAlt;
                NebulaChatLogger.processTextSecondary("Auto Nucleus", str);
            }
        }
    }

    public static final class EntryAlt {

        public static final int[] stateIndices;

        public static final int[] secondaryStateIndices;

        static {
            int[] idxs = new int[NucleusCrystalStage.values().length];
            try {
                idxs[NucleusCrystalStage.MINES_OF_DIVAN.ordinal()] = 1;
            } catch (NoSuchFieldError ex) {
            }
            stateIndices = idxs;
            idxs = new int[Type.values().length];
            try {
                idxs[Type.KEYSYM.ordinal()] = 1;
            } catch (NoSuchFieldError ex2) {
            }
            try {
                idxs[Type.MOUSE.ordinal()] = 2;
            } catch (NoSuchFieldError ex3) {
            }
            secondaryStateIndices = idxs;
        }
    }

   public final static class PanelContentHolder {
      public static final LobbySetupFeature.PanelContentHolder INSTANCE = new LobbySetupFeature.PanelContentHolder();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1987441836, false, ((kotlin.jvm.functions.Function2) (composer, number) -> LobbySetupFeature.PanelContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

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

   public final static class NucleusSetupScreen extends Screen {
      public final long timestamp = System.currentTimeMillis();
      public boolean enabled = LobbySetupFeature.INSTANCE.isColor();
      public final ComposeOverlayWidget entry = new ComposeOverlayWidget(
         this.title, ((kotlin.jvm.functions.Function0) LobbySetupFeature.NucleusSetupScreen::resolveComposeScene), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> ((LobbySetupFeature)(LobbySetupFeature.INSTANCE)).canHandleAmount(((Double) _a0).doubleValue(), ((Double) _a1).doubleValue()))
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
         if (LobbySetupFeature.INSTANCE.canHandleType(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE, mouseButtonEvent.button())) {
            return this.shouldEnabled();
         } else {
            super.mouseClicked(mouseButtonEvent, flag);
            return true;
         }
      }

      @Override
      public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
         return LobbySetupFeature.INSTANCE.canHandleType(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE, mouseButtonEvent.button()) && this.enabled
            ? this.checkEnabled()
            : super.mouseReleased(mouseButtonEvent);
      }

      @Override
      public boolean keyPressed(KeyEvent keyEvent) {
         return LobbySetupFeature.INSTANCE.canHandleType(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, keyEvent.key())
            ? this.shouldEnabled()
            : super.keyPressed(keyEvent);
      }

      @Override
      public boolean keyReleased(KeyEvent keyEvent) {
         return !(LobbySetupFeature.INSTANCE.canHandleType(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, keyEvent.key()) && this.enabled) || (this.checkEnabled());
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
