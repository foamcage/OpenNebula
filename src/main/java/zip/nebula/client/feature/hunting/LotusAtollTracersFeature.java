package zip.nebula.client.feature.hunting;

import java.awt.Color;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.animal.turtle.Turtle;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.render.WorldRender3D;

public final class LotusAtollTracersFeature implements FeatureBase {

    public static final LotusAtollTracersFeature INSTANCE = new LotusAtollTracersFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(
            LotusAtollTracersFeature.class,
            "selectedEntities",
            "getSelectedEntities()[I",
            0
        ),
        new PropertyReference1Impl(
            LotusAtollTracersFeature.class,
            "showTracers",
            "getShowTracers()Z",
            0
        )
    };
    public static final SettingCategory helpersCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        HuntingModule.INSTANCE.getConfigManager(),
        "Helpers",
        null,
        2,
        null
    );
    public static final String[] TEXT_ARRAY;
    public static final OrderableMultiSelectSetting selectedEntitiesDelegate;
    public static final ToggleSetting showTracersSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Lotus Atoll Tracers",
        null,
        null,
        null,
        28,
        null
    );
    public static Map<Entity, Color> entriesByKey = MapsKt.emptyMap();
    public static final Map<String, Double> ENTRIES_BY_KEY;

    static {
        TEXT_ARRAY = new String[] { "Lotusfish", "Flipflopper", "Seashine", "Lotum", "Tewtil" };
        selectedEntitiesDelegate = FeatureBase.multiSelectorSettingWithDefaults(
            INSTANCE,
            new int[0],
            "Lotus Atoll ESP",
            "Select critters to highlight",
            TEXT_ARRAY,
            CollectionsKt.listOf(new IconSource("lotus_atoll")),
            null,
            null,
            96,
            null
        );
        ENTRIES_BY_KEY = MapsKt.mapOf(
            new Pair[] {
                TuplesKt.to("Lotusfish", 250.0),
                TuplesKt.to("Flipflopper", 500.0),
                TuplesKt.to("Seashine", 1000.0),
                TuplesKt.to("Lotum", 4.0),
                TuplesKt.to("Tewtil", 250.0)
            }
        );
    }

    private Color resolveColor(String name) {
        return switch (name) {
            case "Tewtil" -> new Color(71, 191, 74);
            case "Lotusfish" -> new Color(187, 191, 191);
            case "Flipflopper" -> new Color(174, 194, 214);
            case "Lotum" -> new Color(255, 127, 127);
            case "Seashine" -> new Color(49, 159, 159);
            default -> Color.CYAN;
        };
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.shouldAtollTracers()) {
            this.updateAtollTracers();
            return;
        }
        HashSet<String> enabledNames = this.buildSelectedNameSet();
        entriesByKey = MapsKt.toMap(
            SequencesKt.mapNotNull(
                MobHeadTextureUtil.getSequence(),
                (Function1) entity -> resolvePairValue(enabledNames, (Entity) entity)
            )
        );
    }

    private HashSet<String> buildSelectedNameSet() {
        int[] selectedIndices = this.getSelectedEntities();
        HashSet<String> selectedNames = new HashSet<>();
        for (int index : selectedIndices) {
            selectedNames.add(TEXT_ARRAY[index]);
        }
        return selectedNames;
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (!this.shouldAtollTracers() || !this.getShowTracers()) {
            return;
        }
        Set<Entry<Entity, Color>> entries = entriesByKey.entrySet();
        for (Entry<Entity, Color> entry : entries) {
            Entity entity = entry.getKey();
            Color color = entry.getValue();
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                render3DEvent,
                MobHeadTextureUtil.resolveBoundsForEntity(entity, render3DEvent.getTickDelta()).getCenter(),
                color,
                2.0,
                false,
                8,
                null
            );
        }
    }

    public static final Pair<Entity, Color> resolvePairValue(HashSet<String> selectedNames, Entity entity) {
        String critterName = INSTANCE.formatText(entity);
        if (critterName == null || !selectedNames.contains(critterName)) {
            return null;
        }
        return TuplesKt.to(entity, INSTANCE.resolveColor(critterName));
    }

    @Subscribe
    public final void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
        if (!this.shouldAtollTracers()) {
            return;
        }
        Color color = entriesByKey.get(entityRenderStateEvent.getEntity());
        if (color == null) {
            return;
        }
        EntityOutlineStyle outlineStyle = new EntityOutlineStyle(
            color.getRGB(),
            new EntityOutlineEffect.Stroke(2.0F, 0.0F, 2, null),
            true
        );
        EntityOutlineRenderer.processEntityRenderState(entityRenderStateEvent.getRenderState(), outlineStyle);
    }

    private boolean shouldAtollTracers() {
        return this.getSelectedEntities().length != 0
            && !MacroLifecycleManager.INSTANCE.hasState()
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.LOTUS_ATOLL;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return helpersCategory;
    }

    private void updateAtollTracers() {
        if (!entriesByKey.isEmpty()) {
            entriesByKey = MapsKt.emptyMap();
        }
    }

    private int[] getSelectedEntities() {
        return (int[]) selectedEntitiesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getShowTracers() {
        return (Boolean) showTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateAtollTracers();
    }

    public final String formatText(Entity entity) {
        if (!entity.isAlive()) {
            return null;
        }
        return switch (entity) {
            case TropicalFish _ -> "Lotusfish";
            case Dolphin _ -> "Flipflopper";
            case GlowSquid glowSquid -> matchesExpectedHealth(glowSquid, "Seashine") ? "Seashine" : null;
            case Frog frog -> matchesExpectedHealth(frog, "Lotum") ? "Lotum" : null;
            case Turtle _ -> "Tewtil";
            case null, default -> null;
        };
    }

    private static boolean matchesExpectedHealth(LivingEntity entity, String key) {
        double expected = KotlinReflectBridge.unboxDouble(MapsKt.getValue(ENTRIES_BY_KEY, key));
        return MobHeadTextureUtil.resolveDistanceForEntity(entity) == expected;
    }
}
