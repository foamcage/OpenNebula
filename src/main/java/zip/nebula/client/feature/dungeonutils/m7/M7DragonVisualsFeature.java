package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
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
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.M7DragonCoordinates;
import zip.nebula.client.feature.dungeonsolvers.puzzle.M7DragonDeathTracker;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.duck.DragonRenderStateAccess;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.feature.dungeonutils.room.DungeonListener;
public final class M7DragonVisualsFeature implements FeatureBase {

    public static final M7DragonVisualsFeature INSTANCE = new M7DragonVisualsFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory m7DragonVisualsCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "M7 Dragon Visuals", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Dragon Visuals", null, null, null, 28, null);

    public static final ToggleSetting boxesSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Statue Boxes", null, ((kotlin.jvm.functions.Function0) M7DragonVisualsFeature::shouldVisualsReadyExtended), null, 20, null);

    public static final SliderSetting lineWidthSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 2.0, "Box Width", null, 1, 5, 1, null, ((kotlin.jvm.functions.Function0) M7DragonVisualsFeature::shouldVisualsReadyExtra), null, 324, null);

    public static final ToggleSetting healthSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Dragon Health", null, ((kotlin.jvm.functions.Function0) M7DragonVisualsFeature::shouldVisualsReadyAuxiliary), null, 20, null);

    public static final ToggleSetting tracerSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Assigned Dragon Tracer", null, ((kotlin.jvm.functions.Function0) M7DragonVisualsFeature::shouldVisualsReadyFallback), null, 20, null);

    public static final ToggleSetting lbSpotsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Last Breath Waypoints", null, ((kotlin.jvm.functions.Function0) M7DragonVisualsFeature::shouldVisualsReady), null, 20, null);

    public static final ToggleSetting recolorSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Color Dragon Models", null, ((kotlin.jvm.functions.Function0) M7DragonVisualsFeature::shouldVisualsReadyDeferred), null, 20, null);

    public static final ToggleSetting suppressHurtSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Remove Hurt Tint", null, ((kotlin.jvm.functions.Function0) M7DragonVisualsFeature::shouldVisualsReadyAlt), null, 20, null);

    public static final ToggleSetting glowSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Colored Dragon Glow", null, ((kotlin.jvm.functions.Function0) M7DragonVisualsFeature::shouldVisualsReadySecondary), null, 20, null);

    private boolean getRecolor() {
        return (Boolean) recolorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public static final boolean shouldVisualsReady() {
        return !INSTANCE.getEnabled();
    }

    @Subscribe
    private void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
        EntityRenderState renderState = entityRenderStateEvent.getRenderState();
        Object enderDragonRenderState = renderState instanceof EnderDragonRenderState ? renderState : null;
        if (renderState instanceof EnderDragonRenderState) {
            EnderDragonRenderState enderDragonRenderState2 = ((EnderDragonRenderState) enderDragonRenderState);
            DragonRenderStateAccess dragonRenderStateAccess = enderDragonRenderState2 instanceof DragonRenderStateAccess ? (DragonRenderStateAccess) enderDragonRenderState2 : null;
            if (enderDragonRenderState2 instanceof DragonRenderStateAccess) {
                DragonRenderStateAccess dragonRenderStateAccess2 = dragonRenderStateAccess;
                dragonRenderStateAccess2.setNebulaDragonTint(-1);
                if (this.getEnabled() && DungeonListener.INSTANCE.isHealth()) {
                    Iterable values = DungeonListener.INSTANCE.getHealth().getOrderedMap().values();
                    Iterator it = values.iterator();
                    enderDragonRenderState = null;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        M7DragonAttempt m7DragonAttempt = (M7DragonAttempt) obj;
                        Integer entityId = m7DragonAttempt.getEntityId();
                        int id = entityRenderStateEvent.getEntity().getId();
                        if (entityId != null && entityId == id) {
                            enderDragonRenderState = obj;
                            break;
                        }
                    }
                    Object m7DragonAttempt2 = (enderDragonRenderState);
                    if ((M7DragonAttempt)(enderDragonRenderState) != null) {
                        M7DragonType color = ((M7DragonAttempt) m7DragonAttempt2).getColor();
                        if (color != null) {
                            M7DragonType m7DragonType = color;
                            if (this.getRecolor()) {
                                dragonRenderStateAccess2.setNebulaDragonTint(M7DragonCoordinates.createAccentColor(m7DragonType).getRGB());
                                if (this.getSuppressHurt()) {
                                    enderDragonRenderState2.hasRedOverlay = false;
                                }
                            }
                            if (this.getGlow()) {
                                EntityOutlineRenderer.processEntityRenderState(enderDragonRenderState2, new EntityOutlineStyle(M7DragonCoordinates.createAccentColor(m7DragonType).getRGB(), new EntityOutlineEffect.Glow(8.0F, 1.0F, 2.0F), true));
                            }
                            String str = "appearance/" + entityRenderStateEvent.getEntity().getId();
                            boolean recolor = this.getRecolor();
                            boolean suppressHurt = this.getSuppressHurt();
                            boolean glow = this.getGlow();
                            boolean flag = recolor;
                            DungeonListener.INSTANCE.recordEntriesMap(str, "color=" + m7DragonType + " recolor=" + flag + " glow=" + glow + " hurtSuppression=" + suppressHurt);
                            return;
                        }
                    }
                }
            }
        }
    }

    public static final boolean shouldVisualsReadySecondary() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldVisualsReadyAlt() {
        return !INSTANCE.getEnabled() || !INSTANCE.getRecolor();
    }

    private boolean getHealth() {
        return (Boolean) healthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public static final boolean shouldVisualsReadyFallback() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldVisualsReadyExtra() {
        return !INSTANCE.getEnabled() || !INSTANCE.getBoxes();
    }


    private boolean getGlow() {
        return (Boolean) glowSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }




    public static final boolean shouldVisualsReadyAuxiliary() {
        return !INSTANCE.getEnabled();
    }

    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        Object obj = null;
        if (this.getEnabled() && DungeonListener.INSTANCE.isHealth()) {
            M7DragonDeathTracker health = DungeonListener.INSTANCE.getHealth();
            Iterable entries = M7DragonType.getEntries();
            for (Object item : entries) {
                M7DragonType m7DragonType = (M7DragonType) item;
                if (!health.getItemSet().contains(m7DragonType)) {
                    if (INSTANCE.getBoxes()) {
                        WorldRender3D.INSTANCE.handleRenderDEventEntry(render3DEvent, M7DragonCoordinates.resolveBoundingBox(m7DragonType), M7DragonCoordinates.createAccentColor(m7DragonType), INSTANCE.getLineWidth().doubleValue(), false);
                    }
                    if (INSTANCE.getLbSpots()) {
                        WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, M7DragonCoordinates.resolvePositionPrimary(m7DragonType), M7DragonCoordinates.resolvePositionPrimary(m7DragonType).add(0.0, 4.0, 0.0), M7DragonCoordinates.createAccentColor(m7DragonType), 3.0, false);
                        WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, M7DragonCoordinates.resolvePositionPrimary(m7DragonType).add(0.0, 1.0, 0.0), NebulaChatLogger.resolveLabelComponent(m7DragonType.getLabelSecondary() + "Last Breath"), null, false, 0.0, false, 0.0F, null, 244, null);
                    }
                    M7DragonAttempt m7DragonAttempt = (M7DragonAttempt) health.getOrderedMap().get(m7DragonType);
                    if (m7DragonAttempt != null) {
                        M7DragonAttempt m7DragonAttempt2 = m7DragonAttempt;
                        Integer entityId = m7DragonAttempt2.getEntityId();
                        Entity entity;
                        if (entityId != null) {
                            int idx = entityId.intValue();
                            ClientLevel level = MinecraftAccessor.getInstance().level;
                            entity = level != null ? level.getEntity(idx) : null;
                        } else {
                            entity = null;
                        }
                        Entity entity2 = entity;
                        if (INSTANCE.getHealth() && entity2 != null && m7DragonAttempt2.getState() == M7DragonLifecycleState.ALIVE) {
                            Float lastHealth = m7DragonAttempt2.getLastHealth();
                            if (lastHealth == null) {
                                continue;
                            }
                            float amount = lastHealth;
                            float amount2 = m7DragonAttempt2.getMaxHealth() > 0.0F ? amount / m7DragonAttempt2.getMaxHealth() : 1.0F;
                            String str = (double) amount2 > 0.5 ? "\u00a7a" : ((double) amount2 > 0.2 ? "\u00a7e" : "\u00a7c");
                            Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(entity2, render3DEvent.getTickDelta()).add(0.0, 4.0, 0.0);
                            String labelSecondary = m7DragonType.getLabelSecondary();
                            String label = m7DragonType.getLabel();
                            String text = "%.1f";
                            Object[] objs = new Object[] { amount / (float) 1000000 };
                            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, vec, NebulaChatLogger.resolveLabelComponent(labelSecondary + label + " " + str + String.format(text, objs) + "M"), null, false, 1.4, false, 0.0F, null, 228, null);
                        }
                        if (INSTANCE.getTracer() && DungeonListener.INSTANCE.getRed() == m7DragonType) {
                            M7DragonLifecycleState[] m7DragonLifecycleStates = new M7DragonLifecycleState[] { M7DragonLifecycleState.SPAWNING, M7DragonLifecycleState.ALIVE };
                            if (SetsKt.setOf(m7DragonLifecycleStates).contains(m7DragonAttempt2.getState())) {
                                Vec3 vec2;
                                label117: {
                                    obj = WorldRender3D.INSTANCE;
                                    if (entity2 != null) {
                                        vec2 = MobHeadTextureUtil.resolveVecForEntity(entity2, render3DEvent.getTickDelta());
                                        if (vec2 != null) {
                                            break label117;
                                        }
                                    }
                                    vec2 = M7DragonCoordinates.createPosition(m7DragonType).add(0.0, m7DragonAttempt2.isHighSpawn() ? 8.0 : 0.0, 0.0);
                                }
                                WorldRender3D.handleWorldRender(((WorldRender3D)(obj)), render3DEvent, vec2, M7DragonCoordinates.createAccentColor(m7DragonType), 2.0, false, 8, null);
                            }
                        }
                    }
                }
            }
        }
    }


    private boolean getLbSpots() {
        return (Boolean) lbSpotsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return m7DragonVisualsCategory;
    }











    private boolean getBoxes() {
        return (Boolean) boxesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getTracer() {
        return (Boolean) tracerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(M7DragonVisualsFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(M7DragonVisualsFeature.class, "boxes", "getBoxes()Z", 0), new PropertyReference1Impl(M7DragonVisualsFeature.class, "lineWidth", "getLineWidth()Ljava/lang/Number;", 0), new PropertyReference1Impl(M7DragonVisualsFeature.class, "health", "getHealth()Z", 0), new PropertyReference1Impl(M7DragonVisualsFeature.class, "tracer", "getTracer()Z", 0), new PropertyReference1Impl(M7DragonVisualsFeature.class, "lbSpots", "getLbSpots()Z", 0), new PropertyReference1Impl(M7DragonVisualsFeature.class, "recolor", "getRecolor()Z", 0), new PropertyReference1Impl(M7DragonVisualsFeature.class, "suppressHurt", "getSuppressHurt()Z", 0), new PropertyReference1Impl(M7DragonVisualsFeature.class, "glow", "getGlow()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    public final boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getSuppressHurt() {
        return (Boolean) suppressHurtSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public static final boolean shouldVisualsReadyExtended() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldVisualsReadyDeferred() {
        return !INSTANCE.getEnabled();
    }

    private Number getLineWidth() {
        return (Number) lineWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

}
