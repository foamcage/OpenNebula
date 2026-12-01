package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.nio.charset.Charset;
import java.util.Base64;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.Charsets;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ArmorStand;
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
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.duck.DragonRenderStateAccess;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.room.DungeonListener;
public final class M7VisualCleanupFeature implements FeatureBase {

    public static final M7VisualCleanupFeature INSTANCE = new M7VisualCleanupFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory m7VisualCleanupCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "M7 Visual Cleanup", null, 2, null);

    public static final ToggleSetting dyingSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Hide Dying Dragons", null, null, null, 28, null);

    public static final ToggleSetting kingSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Hide Wither King", null, null, null, 28, null);

    public static final ToggleSetting tentaclesSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Hide Tentacles", null, null, null, 28, null);

    public static final ToggleSetting particlesSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Reduce P5 Particles", "Keeps flame spawn warnings, enchantment and firework particles.", null, null, 24, null);

    public static final M7VisualCleanupFeature.EntryAlt entry = new M7VisualCleanupFeature.EntryAlt();





    private boolean getParticles() {
        return (Boolean) particlesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    @Subscribe
    private void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
        EntityRenderState renderState = entityRenderStateEvent.getRenderState();
        if (renderState instanceof DragonRenderStateAccess) {
            DragonRenderStateAccess dragonRenderStateAccess = (renderState instanceof DragonRenderStateAccess ? (DragonRenderStateAccess) renderState : null);
            if (DungeonListener.INSTANCE.isHealth()) {
                Entity entity = entityRenderStateEvent.getEntity();
                String str;
                if (this.getDying() && entity instanceof EnderDragon && ((EnderDragon) entity).dragonDeathTime > 0) {
                    str = "dying dragon";
                } else {
                    label88: {
                        if (this.getKing() && entity instanceof ArmorStand) {
                            double y = ((ArmorStand) entity).getY();
                            if (((9.0 <= y) && (y <= 25.0)) && ((ArmorStand) entity).getZ() <= 45.0) {
                                str = "Wither King region";
                                break label88;
                            }
                        }
                        str = this.getTentacles() && entity instanceof ArmorStand && this.shouldEntry(MobHeadTextureUtil.resolveLabelForEntity((LivingEntity) entity, null, 1, null)) ? "tentacle texture" : null;
                    }
                }
                String text = str;
                if (text != null) {
                    dragonRenderStateAccess.setNebulaDungeonHidden(true);
                    DungeonListener.INSTANCE.recordEntriesMap("hide/" + entity.getId(), text);
                }
            }
        }
    }


    @Override
    public SettingCategory getSettingCategory() {
        return m7VisualCleanupCategory;
    }





    private boolean getTentacles() {
        return (Boolean) tentaclesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }







    @Subscribe(priority = -100)
    private void onPre(PacketProcessEvent.Pre pre) {
        boolean flag = false;
        if (DungeonListener.INSTANCE.isHealth()) {
            Packet packet = pre.getPacket();
            if (packet instanceof ClientboundLevelParticlesPacket) {
                ParticleType particleType;
                label59: {
                    label65: {
                        ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket) packet : null);
                        particleType = clientboundLevelParticlesPacket.getParticle().getType();
                        if (this.getParticles()) {
                            SimpleParticleType[] simpleParticleTypes = new SimpleParticleType[] { ParticleTypes.FLAME, ParticleTypes.ENCHANT, ParticleTypes.FIREWORK };
                            if (!CollectionsKt.contains(SetsKt.setOf(simpleParticleTypes), particleType)) {
                                break label65;
                            }
                        }
                        if (this.getKing() && Objects.equals(particleType, ParticleTypes.WITCH)) {
                            double y = clientboundLevelParticlesPacket.getY();
                            if (((9.0 <= y) && (y <= 25.0)) && clientboundLevelParticlesPacket.getZ() <= 45.0) {
                                break label65;
                            }
                        }
                        flag = false;
                        break label59;
                    }
                    flag = true;
                }
                boolean matched = flag;
                if (matched) {
                    pre.setCancelled(true);
                    DungeonListener.INSTANCE.recordEntriesMap("particles/" + particleType, "Hidden in P5; detector runs before filter");
                }
            }
        }
    }

    private boolean getKing() {
        return (Boolean) kingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(M7VisualCleanupFeature.class, "dying", "getDying()Z", 0), new PropertyReference1Impl(M7VisualCleanupFeature.class, "king", "getKing()Z", 0), new PropertyReference1Impl(M7VisualCleanupFeature.class, "tentacles", "getTentacles()Z", 0), new PropertyReference1Impl(M7VisualCleanupFeature.class, "particles", "getParticles()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    private boolean getDying() {
        return (Boolean) dyingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean shouldEntry(String str) {
        if (str != null) {
            Map map = entry;
            Object obj = map.get(str);
            Object item;
            if (obj == null) {
                Object item2;
                try {
                    byte[] byteVals = Base64.getDecoder().decode(str);
                    Charset UTF_8 = Charsets.UTF_8;
                    item2 = KotlinResultUtils.of(KotlinStdlib.containsSeq(new String(byteVals, UTF_8), "37d83674926b89714e6b1a55470501c04b066dd87bf6c335cddc6e60a1a1a5f5", false, 2));
                } catch (Throwable throwable) {
                    item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                }
                Boolean boolVal = false;
                Boolean boolVal2 = (Boolean) (KotlinResultUtils.isFailure(item2) ? boolVal : item2);
                map.put(str, boolVal2);
                item = boolVal2;
            } else {
                item = obj;
            }
            if ((Boolean) item) {
                return true;
            }
        }
        return false;
    }


    public static final class EntryAlt extends LinkedHashMap {

        public boolean removeText(String str, Boolean boolVal) {
            return super.remove(str, boolVal);
        }

        public Set getEntries() {
            return super.keySet();
        }

        public Set getEntriesSecondary() {
            return super.entrySet();
        }

        public EntryAlt() {
            super(32, 0.75F, true);
        }

        @Override
        public final Object remove(Object obj) {
            return !(obj instanceof String) ? null : this.removeFlag((String) obj);
        }

        @Override
        public final boolean remove(Object obj, Object obj2) {
            if (!(obj instanceof String)) {
                return false;
            } else {
                return ((obj2 instanceof Boolean)) && (this.removeText((String) obj, (Boolean) obj2));
            }
        }

        @Override
        public final int size() {
            return this.getCount();
        }

        @Override
        public final Object get(Object obj) {
            return !(obj instanceof String) ? null : this.resolveFlag((String) obj);
        }

        @Override
        public final Collection values() {
            return this.getItems();
        }

        @Override
        public final Set entrySet() {
            return this.getEntriesSecondary();
        }

        @Override
        public final Set keySet() {
            return this.getEntries();
        }

        @Override
        public final boolean containsValue(Object obj) {
            return ((obj instanceof Boolean)) && (this.canHandleFlag((Boolean) obj));
        }

        @Override
        public final boolean containsKey(Object obj) {
            return ((obj instanceof String)) && (this.matchesText((String) obj));
        }

        @Override
        public final Object getOrDefault(Object obj, Object obj2) {
            return !(obj instanceof String) ? obj2 : this.resolveFlag((String) obj, (Boolean) obj2);
        }

        @Override
        public boolean removeEldestEntry(Entry entry2) {
            return this.size() > 64;
        }

        public Boolean resolveFlag(String str, Boolean boolVal) {
            return (Boolean) super.getOrDefault(str, boolVal);
        }

        public boolean canHandleFlag(Boolean boolVal) {
            return super.containsValue(boolVal);
        }

        public Boolean resolveFlag(String str) {
            return (Boolean) super.get(str);
        }

        public int getCount() {
            return super.size();
        }

        public Boolean removeFlag(String str) {
            return (Boolean) super.remove(str);
        }

        public Collection getItems() {
            return super.values();
        }

        public boolean matchesText(String str) {
            return super.containsKey(str);
        }
    }
}
