package zip.nebula.client.feature.glacialcave;

import java.awt.Color;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import kotlin.jvm.functions.Function0;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.glacialcave.FrozenTreasureScanner.FrozenTreasureTarget;
import zip.nebula.client.module.mining.GlacialCaveModule;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;

public final class FrozenTreasureEspFeature implements FeatureBase {
    public static final FrozenTreasureEspFeature INSTANCE = new FrozenTreasureEspFeature();

    public static final SettingCategory ESP_CATEGORY = ConfigManager.getOrCreateCategoryWithDefaults(
        GlacialCaveModule.INSTANCE.getConfigManager(),
        "Frozen Treasure ESP",
        null,
        2,
        null
    );

    public static final ToggleSetting ENABLED_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Enable ESP",
        "Highlight Frozen Treasure ice blocks in the Glacial Cave.",
        null,
        null,
        24,
        null
    );

    public static final ToggleSetting SHOW_TRACERS_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Tracers",
        "Draw 3D tracer lines to detected Frozen Treasures.",
        ((Function0) FrozenTreasureEspFeature::isEspDisabled),
        null,
        16,
        null
    );

    public static final ToggleSetting SHOW_LABELS_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Labels & Distance",
        "Render floating item hint and distance labels above each treasure.",
        ((Function0) FrozenTreasureEspFeature::isEspDisabled),
        null,
        16,
        null
    );

    public static final ToggleSetting HIGHLIGHT_ACTIVE_TARGET_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Highlight Active Target",
        "Render the macro's active Frozen Treasure target in bright gold.",
        ((Function0) FrozenTreasureEspFeature::isEspDisabled),
        null,
        16,
        null
    );

    public static final ToggleSetting ONLY_IN_GLACIAL_CAVE_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Only in Glacial Cave",
        "Only scan and render ESP while in Jerry's Workshop / Glacial Cave.",
        ((Function0) FrozenTreasureEspFeature::isEspDisabled),
        null,
        16,
        null
    );

    public static final ToggleSetting FILTER_BY_MACRO_SELECTION_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Only Show Selected Treasures",
        "Hide Frozen Treasures that are unchecked in the macro's Treasures To Mine filter.",
        ((Function0) FrozenTreasureEspFeature::isEspDisabled),
        null,
        16,
        null
    );

    public static final SliderSetting ESP_RADIUS_SETTING = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        48,
        "ESP Radius",
        "Maximum distance (in blocks) to display Frozen Treasure ESP.",
        12,
        80,
        0,
        null,
        ((Function0) FrozenTreasureEspFeature::isEspDisabled),
        null,
        320,
        null
    );

    private static final Color COLOR_ACTIVE_TARGET = new Color(255, 215, 64);
    private static final Color COLOR_BLOCKING_ICE = new Color(251, 146, 60);
    private static final Color COLOR_EXPOSED_TREASURE = new Color(103, 232, 249);
    private static final Color COLOR_BURIED_TREASURE = new Color(56, 189, 248);

    private volatile List<FrozenTreasureTarget> renderTargets = Collections.emptyList();
    private int tickCounter = 0;

    private FrozenTreasureEspFeature() {
    }

    public static boolean isEspDisabled() {
        return !INSTANCE.isEnabled();
    }

    public boolean isEnabled() {
        return Boolean.TRUE.equals(ENABLED_SETTING.getValue());
    }

    public boolean isShowTracers() {
        return Boolean.TRUE.equals(SHOW_TRACERS_SETTING.getValue());
    }

    public boolean isShowLabels() {
        return Boolean.TRUE.equals(SHOW_LABELS_SETTING.getValue());
    }

    public boolean isHighlightActiveTarget() {
        return Boolean.TRUE.equals(HIGHLIGHT_ACTIVE_TARGET_SETTING.getValue());
    }

    public boolean isOnlyInGlacialCave() {
        return Boolean.TRUE.equals(ONLY_IN_GLACIAL_CAVE_SETTING.getValue());
    }

    public double getEspRadius() {
        return ((Number) ESP_RADIUS_SETTING.getValue()).doubleValue();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return ESP_CATEGORY;
    }

    @Subscribe
    public final void onWorldChange(WorldChangeEvent event) {
        this.renderTargets = Collections.emptyList();
        this.tickCounter = 0;
    }

    @Subscribe
    public final void onClientTick(ClientTickEvent.Start event) {
        if (!this.isEnabled() || MinecraftAccessor.getPlayer() == null || MinecraftAccessor.getLevel() == null) {
            this.renderTargets = Collections.emptyList();
            return;
        }
        if (this.isOnlyInGlacialCave() && !FrozenTreasureScanner.isInGlacialCave()) {
            this.renderTargets = Collections.emptyList();
            return;
        }

        this.tickCounter++;
        if (this.tickCounter % 5 != 0) {
            return;
        }

        long macroScanAge = System.currentTimeMillis() - FrozenTreasureMacroFeature.INSTANCE.getLastScanMs();
        boolean sameRadius = Math.abs(this.getEspRadius() - FrozenTreasureMacroFeature.INSTANCE.getSearchRadius()) < 1.0;
        if (macroScanAge <= 300L && sameRadius) {
            this.renderTargets = FrozenTreasureMacroFeature.INSTANCE.getCachedTargets();
        } else {
            this.renderTargets = FrozenTreasureScanner.scan(this.getEspRadius());
        }
    }

    @Subscribe
    public final void onRender3D(Render3DEvent event) {
        if (!this.isEnabled()) {
            return;
        }
        if (this.isOnlyInGlacialCave() && !FrozenTreasureScanner.isInGlacialCave()) {
            return;
        }

        List<FrozenTreasureTarget> targets = this.renderTargets;
        if (targets == null || targets.isEmpty()) {
            return;
        }

        FrozenTreasureTarget activeTarget = FrozenTreasureMacroFeature.INSTANCE.getActiveTarget();
        BlockPos activeBlockPos = activeTarget != null ? activeTarget.blockPos() : null;
        BlockPos activeMinePos = FrozenTreasureMacroFeature.INSTANCE.getActiveBlockToMine();
        boolean highlightActive = this.isHighlightActiveTarget();
        boolean showTracers = this.isShowTracers();
        boolean showLabels = this.isShowLabels();
        boolean filterSelected = Boolean.TRUE.equals(FILTER_BY_MACRO_SELECTION_SETTING.getValue());

        for (FrozenTreasureTarget target : targets) {
            if (filterSelected && !FrozenTreasureMacroFeature.INSTANCE.isTreasureAllowed(target)) {
                continue;
            }
            boolean isActive = highlightActive && activeBlockPos != null && activeBlockPos.equals(target.blockPos());
            renderSingleTarget(event, target, isActive, showTracers, showLabels);
        }

        if (highlightActive && activeMinePos != null && !activeMinePos.equals(activeBlockPos)) {
            renderBlockingIceBox(event, activeMinePos);
        }
    }

    private static Color resolveTargetColor(boolean isActive, boolean exposed) {
        if (isActive) {
            return COLOR_ACTIVE_TARGET;
        }
        return exposed ? COLOR_EXPOSED_TREASURE : COLOR_BURIED_TREASURE;
    }

    private static void renderSingleTarget(
        Render3DEvent event,
        FrozenTreasureTarget target,
        boolean isActive,
        boolean showTracers,
        boolean showLabels
    ) {
        Color baseColor = resolveTargetColor(isActive, target.exposed());
        BlockPos blockPos = target.blockPos();
        WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            event,
            new AABB(blockPos),
            ColorUtil.withAlpha(baseColor, isActive ? 95 : 65),
            ColorUtil.withAlpha(baseColor, isActive ? 235 : 185),
            isActive ? 2.5 : 1.5,
            false,
            false,
            0,
            null
        );

        if (showTracers) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                Vec3.atCenterOf(blockPos),
                ColorUtil.withAlpha(baseColor, isActive ? 220 : 150),
                isActive ? 2.0 : 1.2,
                false,
                0,
                null
            );
        }

        if (showLabels) {
            renderTargetLabel(event, target, blockPos, baseColor, isActive);
        }
    }

    private static void renderTargetLabel(
        Render3DEvent event,
        FrozenTreasureTarget target,
        BlockPos blockPos,
        Color baseColor,
        boolean isActive
    ) {
        String prefix = isActive ? "[Target] " : "";
        String buriedTag = target.exposed() ? "" : " [Buried]";
        String text = String.format(
            Locale.ROOT,
            "%s%s%s (%.1fm)",
            prefix,
            target.itemHint(),
            buriedTag,
            target.getDistance()
        );
        WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            event,
            Vec3.atCenterOf(blockPos).add(0.0, 0.85, 0.0),
            Component.literal(text),
            baseColor,
            false,
            0.48,
            true,
            0.0F,
            ColorUtil.withAlpha(Color.BLACK, 115),
            0,
            null
        );
    }

    private static void renderBlockingIceBox(Render3DEvent event, BlockPos activeMinePos) {
        WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            event,
            new AABB(activeMinePos),
            ColorUtil.withAlpha(COLOR_BLOCKING_ICE, 75),
            ColorUtil.withAlpha(COLOR_BLOCKING_ICE, 210),
            2.0,
            false,
            false,
            0,
            null
        );
    }
}
