package zip.nebula.client.module.mining;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.glacialcave.FrozenTreasureEspFeature;
import zip.nebula.client.feature.glacialcave.FrozenTreasureLootTracker;
import zip.nebula.client.feature.glacialcave.FrozenTreasureMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;

public final class GlacialCaveModule extends FeatureModule {
    public static final GlacialCaveModule INSTANCE = new GlacialCaveModule();
    public static final String ICON_NAME = "snowflake";
    public static final long ACCENT_COLOR = ColorKt.Color(0xFF67E8F9L);
    public static final Role REQUIRED_ROLE = Role.User;

    public GlacialCaveModule() {
        super(
            "Mining",
            "Glacial Cave",
            "Glacial Cave Frozen Treasure macro, 3D ESP, loot tracker, and stats HUD."
        );
    }

    @Override
    public Role getRequiredRole() {
        return REQUIRED_ROLE;
    }

    @Override
    public String getIconName() {
        return ICON_NAME;
    }

    @Override
    public Color getAccentColor() {
        return ComposeGraphics.colorBox(ACCENT_COLOR);
    }

    @Override
    public List getMacros() {
        return CollectionsKt.listOf(FrozenTreasureMacroFeature.INSTANCE);
    }

    @Override
    public List getEventListeners() {
        return CollectionsKt.listOf(new Object[]{
            FrozenTreasureEspFeature.INSTANCE,
            FrozenTreasureLootTracker.INSTANCE
        });
    }
}
