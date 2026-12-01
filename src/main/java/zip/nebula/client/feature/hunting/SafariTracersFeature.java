package zip.nebula.client.feature.hunting;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Display.ItemDisplay;
import net.minecraft.world.entity.Display.ItemDisplay.ItemRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.animal.fish.TropicalFish.Pattern;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.parrot.Parrot.Variant;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.assets.IconSource;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.decoration.ArmorStand;
public final class SafariTracersFeature implements FeatureBase {

    public static final SafariTracersFeature INSTANCE = new SafariTracersFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory helpersCategory = ConfigManager.getOrCreateCategoryWithDefaults(HuntingModule.INSTANCE.getConfigManager(), "Helpers", null, 2, null);

    public static final String[] TEXT_ARRAY;

    public static final String[] ACTIVE_TEXT_ARRAY;

    public static final String[] CURRENT_TEXT_ARRAY;

    public static final String[] PRIMARY_TEXT_ARRAY;

    public static final String[] SECONDARY_TEXT_ARRAY;

    public static final OrderableMultiSelectSetting selectedCavernDelegate;

    public static final OrderableMultiSelectSetting selectedForestDelegate;

    public static final OrderableMultiSelectSetting selectedHauntedDelegate;

    public static final OrderableMultiSelectSetting selectedIcyDelegate;

    public static final OrderableMultiSelectSetting selectedOtherDelegate;

    public static final ToggleSetting showTracersSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Safari Tracers", null, null, null, 28, null);

    public static Map entriesByKey = MapsKt.emptyMap();

    public static Set trackedSet = SetsKt.emptySet();

    public static final Set TRACKED_SET;

    private boolean getShowTracers() {
        return (Boolean) showTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    @Subscribe
    private void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
        if (this.shouldSelectedCavern()) {
            Color color = (Color) entriesByKey.get(entityRenderStateEvent.getEntity());
            if (color != null) {
                Color color2 = color;
                EntityOutlineRenderer.processEntityRenderState(entityRenderStateEvent.getRenderState(), new EntityOutlineStyle(color2.getRGB(), new EntityOutlineEffect.Stroke(2.0F), true, false));
            }
        }
    }



    private int[] getSelectedCavern() {
        return (int[]) selectedCavernDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }



    private int[] getSelectedIcy() {
        return (int[]) selectedIcyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private boolean shouldSelectedCavern() {
        return (this.getSelectedCavern().length != 0 || this.getSelectedForest().length != 0 || this.getSelectedHaunted().length != 0 || this.getSelectedIcy().length != 0 || this.getSelectedOther().length != 0) && !MacroLifecycleManager.INSTANCE.hasState() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.SAFARI;
    }

    private int[] getSelectedOther() {
        return (int[]) selectedOtherDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }


    @Override
    public SettingCategory getSettingCategory() {
        return helpersCategory;
    }











    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(SafariTracersFeature.class, "selectedCavern", "getSelectedCavern()[I", 0), new PropertyReference1Impl(SafariTracersFeature.class, "selectedForest", "getSelectedForest()[I", 0), new PropertyReference1Impl(SafariTracersFeature.class, "selectedHaunted", "getSelectedHaunted()[I", 0), new PropertyReference1Impl(SafariTracersFeature.class, "selectedIcy", "getSelectedIcy()[I", 0), new PropertyReference1Impl(SafariTracersFeature.class, "selectedOther", "getSelectedOther()[I", 0), new PropertyReference1Impl(SafariTracersFeature.class, "showTracers", "getShowTracers()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        String[] strs = new String[] { "Cavernfish", "Flitter", "Shyworm", "Driftling", "Chuckwalla", "Rockmite", "Scrappy", "Snoozle", "Gemzie" };
        TEXT_ARRAY = strs;
        String[] strs2 = new String[] { "Foxtrot", "Bluebird", "Honeybug", "Treefrog", "Woodchucker", "Fluffling", "Hideonfloor", "Parakeet", "Macaw" };
        ACTIVE_TEXT_ARRAY = strs2;
        String[] strs3 = new String[] { "Areita", "Bloodbat", "Duplico", "Gazer", "Litterbug", "Solsnatcher", "Hideonwall", "Hideyho", "Doomspiral" };
        CURRENT_TEXT_ARRAY = strs3;
        String[] strs4 = new String[] { "Strongarm", "Tepid", "Polaris", "Shuddersquid", "Billygoat", "Mantis Shrimp", "Nozzlenose", "Troodon", "Wumpa" };
        PRIMARY_TEXT_ARRAY = strs4;
        String[] strs5 = new String[] { "Campfires", "Flavor Packed Fish", "Trade NPC" };
        SECONDARY_TEXT_ARRAY = strs5;
        selectedCavernDelegate = FeatureBase.multiSelectorSettingWithDefaults(INSTANCE, new int[0], "Cavern ESP", "Select Cavern critters to highlight", TEXT_ARRAY, CollectionsKt.listOf(new IconSource("safari")), null, null, 96, null);
        selectedForestDelegate = FeatureBase.multiSelectorSettingWithDefaults(INSTANCE, new int[0], "Forest ESP", "Select Forest critters to highlight", ACTIVE_TEXT_ARRAY, CollectionsKt.listOf(new IconSource("safari")), null, null, 96, null);
        selectedHauntedDelegate = FeatureBase.multiSelectorSettingWithDefaults(INSTANCE, new int[0], "Haunted ESP", "Select Haunted critters to highlight", CURRENT_TEXT_ARRAY, CollectionsKt.listOf(new IconSource("safari")), null, null, 96, null);
        selectedIcyDelegate = FeatureBase.multiSelectorSettingWithDefaults(INSTANCE, new int[0], "Icy ESP", "Select Icy critters to highlight", PRIMARY_TEXT_ARRAY, CollectionsKt.listOf(new IconSource("safari")), null, null, 96, null);
        selectedOtherDelegate = FeatureBase.multiSelectorSettingWithDefaults(INSTANCE, new int[0], "Safari Extras ESP", "Select other Safari things to highlight", SECONDARY_TEXT_ARRAY, CollectionsKt.listOf(new IconSource("safari")), null, null, 96, null);
        String[] strs6 = new String[] { "ewogICJ0aW1lc3RhbXAiIDogMTc4MjgzMjk3MTExNiwKICAicHJvZmlsZUlkIiA6ICIxODEzOTc2N2Q2YjU0N2E5OWY3M2M0ZjRmZjEzOTZhNCIsCiAgInByb2ZpbGVOYW1lIiA6ICJVc2FXaW1hIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzhlNjBlNTkwOWE1ZjEyYjI1ZjIzMDIwNTJlOWU1ZWZkNmQxNjk0ZjU2YmJkMzYyN2Y3NmQyMzIyYjA1MWFmZWMiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==", "ewogICJ0aW1lc3RhbXAiIDogMTc4MzY4NzM2Mzg2OCwKICAicHJvZmlsZUlkIiA6ICIwMTIxYzFjZDUxOTM0M2NmYWM4YzgyZThiNjVjYTFjZiIsCiAgInByb2ZpbGVOYW1lIiA6ICJfVmV4X1RWIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2U5MzU5MDFlZTkzMWZmZWE4OTVhNWYxZTNmOWYxNzljNGZiMDMyZjE1ZTJiZTFiNDIxMmQ5M2I4Njg2NTkwNjEiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==", "ewogICJ0aW1lc3RhbXAiIDogMTc4MzY4NzM2NDgxNSwKICAicHJvZmlsZUlkIiA6ICJkNGUwNTFjZGRhNDU0NTUxYjk1ZWRiZjdkNTM1ZTA3ZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJFbGVtZW50YWxfTWF4IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzM1N2VhOTQ4MWYyZjU1MTlhODVjZTg4MzRlNjIzN2ViOTZjZjJmYjMyZjRlOGE2MGFhNTlhMWYzMDc3MzcwYjUiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==", "ewogICJ0aW1lc3RhbXAiIDogMTc4MzY4NzM2NDgzMiwKICAicHJvZmlsZUlkIiA6ICIxNTUyNmU1OGZhOWE0NjBmODhhNmZhNjk1M2RlNjgzNyIsCiAgInByb2ZpbGVOYW1lIiA6ICJQaWVkcml0YTE3IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzY1YjVmMjU5MGYxMGRjMzM2M2QyY2QxMmRkYmEzNzg1MjZmYTI4ZTFiZjhhZGNmM2QzNDBmMDg0ODZmOGZhZGYiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==" };
        TRACKED_SET = SetsKt.setOf(strs6);
    }

    private int[] getSelectedHaunted() {
        return (int[]) selectedHauntedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        if (this.shouldSelectedCavern()) {
            Map map = entriesByKey;
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                Entity key = (Entity) entry.getKey();
                Color value = (Color) entry.getValue();
                AABB bounds;
                if (!key.getBoundingBox().hasNaN() && !(key.getBoundingBox().getSize() < 0.25)) {
                    bounds = MobHeadTextureUtil.resolveBoundsForEntity(key, render3DEvent.getTickDelta());
                } else {
                    Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(key, render3DEvent.getTickDelta());
                    bounds = new AABB(vec, vec).inflate(0.25);
                }
                AABB bounds2 = bounds;
                if (key instanceof Interaction) {
                    Color color = ColorUtil.withAlpha(value, 50);
                    Color color2 = ColorUtil.withAlpha(value, 120);
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds2, color, color2, 0.0, false, false, 8, null);
                }
                if (INSTANCE.getShowTracers()) {
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds2.getCenter(), value, 2.0, false, 8, null);
                }
            }
            Iterable iterable = trackedSet;
            for (Object item : iterable) {
                BlockPos pos = (BlockPos) item;
                AABB bounds3 = new AABB(pos);
                Color color3 = new Color(255, 128, 0, 50);
                Color color4 = new Color(255, 128, 0, 120);
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds3, color3, color4, 0.0, false, false, 8, null);
                if (INSTANCE.getShowTracers()) {
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds3.getCenter(), new Color(255, 128, 0), 2.0, false, 8, null);
                }
            }
        }
    }

    private int[] getSelectedForest() {
        return (int[]) selectedForestDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        boolean flag = false;
        boolean matched = false;
        String str = null;
        if (!this.shouldSelectedCavern()) {
            this.updateSelectedCavern();
        } else {
            List list = SequencesKt.toList(MobHeadTextureUtil.getSequence());
            HashSet set = new HashSet();
            int[] selectedCavern = this.getSelectedCavern();
            Collection collection = set;
            int idx = 0;
            for (int i = selectedCavern.length; idx < i; idx++) {
                int index = selectedCavern[idx];
                collection.add(TEXT_ARRAY[index]);
            }
            selectedCavern = this.getSelectedForest();
            collection = set;
            idx = 0;
            for (int j = selectedCavern.length; idx < j; idx++) {
                int index2 = selectedCavern[idx];
                collection.add(ACTIVE_TEXT_ARRAY[index2]);
            }
            selectedCavern = this.getSelectedHaunted();
            collection = set;
            idx = 0;
            for (int k = selectedCavern.length; idx < k; idx++) {
                int index3 = selectedCavern[idx];
                collection.add(CURRENT_TEXT_ARRAY[index3]);
            }
            selectedCavern = this.getSelectedIcy();
            collection = set;
            idx = 0;
            for (int m = selectedCavern.length; idx < m; idx++) {
                int index4 = selectedCavern[idx];
                collection.add(PRIMARY_TEXT_ARRAY[index4]);
            }
            selectedCavern = this.getSelectedOther();
            collection = set;
            idx = 0;
            for (int n = selectedCavern.length; idx < n; idx++) {
                int index5 = selectedCavern[idx];
                collection.add(SECONDARY_TEXT_ARRAY[index5]);
            }
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            int index6 = 0;
            int index7 = 0;
            for (Object item : iterable) {
                Entity entity = (Entity) item;
                Pair pair;
                if (!entity.isAlive()) {
                    pair = null;
                } else {
                    Color color = switch ((Object) (entity)) {
         case Shulker _ -> ((Shulker) entity).getColor() == DyeColor.GREEN && set.contains("Hideonfloor") ? Color.GREEN : (((Shulker) entity).getColor() == DyeColor.PURPLE && set.contains("Hideonwall") ? Color.MAGENTA : null);
         case RemotePlayer _ -> {
                                if (set.contains("Trade NPC")) {
                                    label762: {
                                        PropertyMap propertyMap = ((RemotePlayer) entity).getGameProfile().properties();
                                        if (propertyMap != null) {
                                            Collection collection2 = propertyMap.get("textures");
                                            if (collection2 != null) {
                                                Property property = (Property) CollectionsKt.firstOrNull(collection2);
                                                if (property != null) {
                                                    String text = property.value();
                                                    if (text != null) {
                                                        String text2 = text;
                                                        flag = TRACKED_SET.contains(text2);
                                                        break label762;
                                                    }
                                                }
                                            }
                                        }
                                        flag = false;
                                    }
                                    if (flag) {
                                        yield Color.YELLOW;
                                    }
                                }
                                yield set.contains("Hideyho") && !((RemotePlayer) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 && (((RemotePlayer) entity).getName().getString()).startsWith("Hideyho") ? Color.CYAN : null;
                            }
         case Silverfish _ -> set.contains("Rockmite") && !((Silverfish) entity).isInvisible() ? Color.GRAY : null;
         case Phantom _ -> {
                                Color BLUE = Color.BLUE;
                                yield set.contains("Solsnatcher") && !((Phantom) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 ? BLUE : null;
                            }
         case Armadillo _ -> {
                                Color color2 = new Color(139, 69, 19);
                                yield set.contains("Scrappy") && !((Armadillo) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 ? color2 : null;
                            }
         case Bat _ -> set.contains("Bloodbat") && !((Bat) entity).isInvisible() ? new Color(139, 0, 0) : (set.contains("Flitter") && ((Bat) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 ? Color.GRAY : null);
         case Fox _ -> {
                                Color color3 = new Color(255, 128, 0);
                                yield set.contains("Foxtrot") && !((Fox) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 ? color3 : null;
                            }
         case Interaction _ -> {
                                if (((Interaction) entity).getBoundingBox().intersects(AABB.encapsulatingFullBlocks(new BlockPos(-28, 56, -47), new BlockPos(21, 90, -87)))) {
                                    Color color4 = new Color(192, 255, 192);
                                    yield set.contains("Duplico") ? color4 : null;
                                } else {
                                    Color color5;
                                    label597: {
                                        color5 = new Color(87, 54, 41);
                                        if (set.contains("Rockmite")) {
                                            Iterable iterable2 = list;
                                            boolean matched2;
                                            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                                                matched2 = false;
                                            } else {
                                                Iterator it = iterable2.iterator();
                                                matched2 = false;
                                                while (it.hasNext()) {
                                                    Object obj = it.next();
                                                    Entity entity2 = (Entity) obj;
                                                    if (entity2 instanceof ItemDisplay && entity.distanceToSqr(entity2) < 0.25) {
                                                        matched2 = true;
                                                        break;
                                                    }
                                                }
                                            }
                                            if (matched2) {
                                                matched = true;
                                                break label597;
                                            }
                                        }
                                        matched = false;
                                    }
                                    yield matched ? color5 : null;
                                }
                            }
         case Display.ItemDisplay _ -> {
                                label732: {
                                    ItemRenderState itemRenderState = ((ItemDisplay) entity).itemRenderState();
                                    if (itemRenderState != null) {
                                        ItemStack stack = itemRenderState.itemStack();
                                        if (stack != null) {
                                            ItemStack stack2 = Objects.equals(stack.getItem(), Items.PLAYER_HEAD) ? stack : null;
                                            if (stack2 != null) {
                                                DataComponentMap components = stack2.getComponents();
                                                if (components != null) {
                                                    ResolvableProfile resolvableProfile = (ResolvableProfile) components.get(DataComponents.PROFILE);
                                                    if (resolvableProfile != null) {
                                                        GameProfile gameProfile = resolvableProfile.partialProfile();
                                                        if (gameProfile != null) {
                                                            PropertyMap propertyMap2 = gameProfile.properties();
                                                            if (propertyMap2 != null) {
                                                                Collection collection3 = propertyMap2.get("textures");
                                                                if (collection3 != null) {
                                                                    Property property2 = (Property) CollectionsKt.firstOrNull(collection3);
                                                                    if (property2 != null) {
                                                                        str = property2.value();
                                                                        break label732;
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    str = null;
                                }
                                String text3 = str;
                                if (text3 != null) {
                                    switch(text3.hashCode()) {
                                        case -1645708687:
                                            if (text3.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA2MjE5NCwKICAicHJvZmlsZUlkIiA6ICI0YTQ1ZmY3NDM2Njk0YTNiYTc3OTdhYTgyN2IwNDM1NiIsCiAgInByb2ZpbGVOYW1lIiA6ICJzcGlmZnRvcGlhNSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS85OTI0YzEwNWFhNDMxZGFiZDQ3OTUyZGMxZGRkZDZmNzUxZjg4MzQyM2Y0ZGIxNDg3ZDliYWNjMmNmZTk5YzdhIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=")) {
                                                Color RED = Color.RED;
                                                yield set.contains("Mantis Shrimp") ? RED : null;
                                            }
                                            break;
                                        case -558827547:
                                            if (text3.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA2MDY1OCwKICAicHJvZmlsZUlkIiA6ICIzZDU1OGQ3Y2NmZjk0ODdkYWE1MzhkMjM4NGE3OWFkZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJDcnlwdGljTG9zZXIxMyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9mYzYzY2QwZDQ4MDk3MWE3YmVhZTVmZDUwM2U1ZDUxNjU4Y2Q5MDYzMzA4NDNjYmFkOTIwMThmNWI5OGI0ZmU1IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=")) {
                                                Color color6 = new Color(73, 67, 55);
                                                yield set.contains("Chuckwalla") ? color6 : null;
                                            }
                                            break;
                                        case -187598128:
                                            if (text3.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA2OTI3MywKICAicHJvZmlsZUlkIiA6ICI5OGQxYTQyNmRlMmU0NjBkYjdjNWExMmY5MGNhODg0OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJLdWJpbm9TSyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS81M2RlNDEzNWEzYjE5YTIxODcwMjljODZhMDAyMGU1OGM5MDdjN2JkZDRlMzdiNzY0M2YxMjBlMTZhMGFhOWFiIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=")) {
                                                Color color7 = new Color(0, 128, 237);
                                                yield set.contains("Troodon") && !((ItemDisplay) entity).isCurrentlyGlowing() ? color7 : null;
                                            }
                                    }
                                }
                                yield null;
                            }
         case ArmorStand _ -> {
                                String text4 = MobHeadTextureUtil.resolveLabelForEntity((LivingEntity) entity, null, 1, null);
                                if (text4 != null) {
                                    switch(text4.hashCode()) {
                                        case -543578570:
                                            if (text4.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzODM5OTE0MiwKICAicHJvZmlsZUlkIiA6ICI3YjE3NjBiYmVkNTk0Mjc1YmU3ZjhjMGFlYmQzMmRiNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJTdmVuTmlqaHVpczQiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTY4NGUwMGU3Mzk0Y2IwYzg0YzA4MmU0ZGJjN2M3ZTkxZWE2N2Y2YmM3MThhMWFhY2U3Zjk5NTk2YjY1ZDQyMiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9")) {
                                                Color GREEN = Color.GREEN;
                                                yield set.contains("Shyworm") ? GREEN : null;
                                            }
                                            break;
                                        case 1059188950:
                                            if (text4.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA1NDA0NiwKICAicHJvZmlsZUlkIiA6ICIzMzU3MWJiY2UyMDE0MTRiYmNkMDYyMjEyZTI4MjBlMyIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGFkb21JbmF0b3I0NzgiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDA3YjNjM2QyYzNmZTI1OWQ2OTIwN2ExNGNhNWNkOTk3MTNjNzA5NmJhMTIyYmI0MDMyNmYzNDg5ZTVkMGQ2YyIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9")) {
                                                Color color8 = new Color(132, 95, 47);
                                                yield set.contains("Gazer") ? color8 : null;
                                            }
                                            break;
                                        case 1225689711:
                                            if (text4.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA1MjgyNiwKICAicHJvZmlsZUlkIiA6ICJlY2ExZDJjMWU4ODg0ZjA3OGQxZTBlZGU2ODE4MGRhZCIsCiAgInByb2ZpbGVOYW1lIiA6ICI0MDRDb3NtaWNhbCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9mNGM0ZjhlNWZjZTFlYzJkMjk5Y2I4YTM5NTc5MmVjZGRjNDk3YTFkOGFmODZmYWFhNWUyMDM3MzAxNmM3MjI1IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=")) {
                                                Color color9 = new Color(132, 95, 47);
                                                yield set.contains("Driftling") ? color9 : null;
                                            }
                                    }
                                }
                                yield null;
                            }
         case Vex _ -> {
                                Color LIGHT_GRAY = Color.LIGHT_GRAY;
                                yield set.contains("Gemzie") && !((Vex) entity).isInvisible() ? LIGHT_GRAY : null;
                            }
         case Sniffer _ -> {
                                Color color10 = new Color(128, 96, 64);
                                yield set.contains("Snoozle") && !((Sniffer) entity).isInvisible() ? color10 : null;
                            }
         case Parrot _ -> ((Parrot) entity).getVariant() == Variant.BLUE && set.contains("Bluebird") ? Color.BLUE : (((Parrot) entity).getVariant() == Variant.RED_BLUE && set.contains("Macaw") ? Color.RED : (((Parrot) entity).getVariant() == Variant.GREEN && set.contains("Parakeet") ? Color.GREEN : null));
         case Panda _ -> {
                                Color WHITE = Color.WHITE;
                                yield set.contains("Fluffling") && !((Panda) entity).isInvisible() ? WHITE : null;
                            }
         case Bee _ -> {
                                Color YELLOW = Color.YELLOW;
                                yield set.contains("Honeybug") && !((Bee) entity).isInvisible() ? YELLOW : null;
                            }
         case Frog _ -> {
                                Color color11 = new Color(50, 205, 50);
                                yield set.contains("Treefrog") && !((Frog) entity).isInvisible() ? color11 : null;
                            }
         case Creaking _ -> {
                                Color color12 = new Color(160, 82, 45);
                                yield set.contains("Woodchucker") && !((Creaking) entity).isInvisible() ? color12 : null;
                            }
         case Spider _ -> {
                                Color color13 = new Color(128, 0, 128);
                                yield set.contains("Areita") && !((Spider) entity).isInvisible() ? color13 : null;
                            }
         case Warden _ -> {
                                Color color14 = new Color(0, 128, 128);
                                yield set.contains("Doomspiral") && !((Warden) entity).isInvisible() ? color14 : null;
                            }
         case Endermite _ -> {
                                Color color15 = new Color(112, 128, 144);
                                yield set.contains("Litterbug") && !((Endermite) entity).isInvisible() ? color15 : null;
                            }
         case Goat _ -> {
                                Color color16 = new Color(245, 245, 220);
                                yield set.contains("Billygoat") && !((Goat) entity).isInvisible() ? color16 : null;
                            }
         case Dolphin _ -> {
                                Color color17 = new Color(64, 224, 208);
                                yield set.contains("Nozzlenose") && !((Dolphin) entity).isInvisible() ? color17 : null;
                            }
         case PolarBear _ -> {
                                Color WHITE2 = Color.WHITE;
                                yield set.contains("Polaris") && !((PolarBear) entity).isInvisible() ? WHITE2 : null;
                            }
         case GlowSquid _ -> {
                                Color CYAN = Color.CYAN;
                                yield set.contains("Shuddersquid") && !((GlowSquid) entity).isInvisible() ? CYAN : null;
                            }
         case TropicalFish _ -> {
                                if (((TropicalFish) entity).getScale() == 0.75F && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0) {
                                    Color PINK = Color.PINK;
                                    yield set.contains("Flavor Packed Fish") ? PINK : null;
                                } else if (((TropicalFish) entity).getPattern() == Pattern.CLAYFISH) {
                                    Color color18 = new Color(255, 180, 100);
                                    yield set.contains("Cavernfish") ? color18 : null;
                                } else {
                                    yield set.contains("Tepid") && !((TropicalFish) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 ? new Color(217, 217, 217) : null;
                                }
                            }
         case SnowGolem _ -> {
                                Color color19 = new Color(176, 196, 222);
                                yield set.contains("Strongarm") && !((SnowGolem) entity).isInvisible() ? color19 : null;
                            }
         case Ravager _ -> {
                                Color color20 = new Color(128, 0, 0);
                                yield set.contains("Wumpa") && !((Ravager) entity).isInvisible() ? color20 : null;
                            }
         case null, default -> null;
      };
                    Color color21 = (switch ((Object) (entity)) {
         case Shulker _ -> ((Shulker) entity).getColor() == DyeColor.GREEN && set.contains("Hideonfloor") ? Color.GREEN : (((Shulker) entity).getColor() == DyeColor.PURPLE && set.contains("Hideonwall") ? Color.MAGENTA : null);
         case RemotePlayer _ -> {
                                if (set.contains("Trade NPC")) {
                                    label762: {
                                        PropertyMap propertyMap3 = ((RemotePlayer) entity).getGameProfile().properties();
                                        if (propertyMap3 != null) {
                                            Collection collection4 = propertyMap3.get("textures");
                                            if (collection4 != null) {
                                                Property property3 = (Property) CollectionsKt.firstOrNull(collection4);
                                                if (property3 != null) {
                                                    String text5 = property3.value();
                                                    if (text5 != null) {
                                                        String text6 = text5;
                                                        flag = TRACKED_SET.contains(text6);
                                                        break label762;
                                                    }
                                                }
                                            }
                                        }
                                        flag = false;
                                    }
                                    if (flag) {
                                        yield Color.YELLOW;
                                    }
                                }
                                yield set.contains("Hideyho") && !((RemotePlayer) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 && (((RemotePlayer) entity).getName().getString()).startsWith("Hideyho") ? Color.CYAN : null;
                            }
         case Silverfish _ -> set.contains("Rockmite") && !((Silverfish) entity).isInvisible() ? Color.GRAY : null;
         case Phantom _ -> {
                                Color BLUE2 = Color.BLUE;
                                yield set.contains("Solsnatcher") && !((Phantom) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 ? BLUE2 : null;
                            }
         case Armadillo _ -> {
                                Color color22 = new Color(139, 69, 19);
                                yield set.contains("Scrappy") && !((Armadillo) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 ? color22 : null;
                            }
         case Bat _ -> set.contains("Bloodbat") && !((Bat) entity).isInvisible() ? new Color(139, 0, 0) : (set.contains("Flitter") && ((Bat) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 ? Color.GRAY : null);
         case Fox _ -> {
                                Color color23 = new Color(255, 128, 0);
                                yield set.contains("Foxtrot") && !((Fox) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 ? color23 : null;
                            }
         case Interaction _ -> {
                                if (((Interaction) entity).getBoundingBox().intersects(AABB.encapsulatingFullBlocks(new BlockPos(-28, 56, -47), new BlockPos(21, 90, -87)))) {
                                    Color color24 = new Color(192, 255, 192);
                                    yield set.contains("Duplico") ? color24 : null;
                                } else {
                                    Color color25;
                                    label597: {
                                        color25 = new Color(87, 54, 41);
                                        if (set.contains("Rockmite")) {
                                            Iterable iterable3 = list;
                                            boolean matched3;
                                            if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                                                matched3 = false;
                                            } else {
                                                Iterator it2 = iterable3.iterator();
                                                matched3 = false;
                                                while (it2.hasNext()) {
                                                    Object item3 = it2.next();
                                                    Entity entity3 = (Entity) item3;
                                                    if (entity3 instanceof ItemDisplay && entity.distanceToSqr(entity3) < 0.25) {
                                                        matched3 = true;
                                                        break;
                                                    }
                                                }
                                            }
                                            if (matched3) {
                                                matched = true;
                                                break label597;
                                            }
                                        }
                                        matched = false;
                                    }
                                    yield matched ? color25 : null;
                                }
                            }
         case Display.ItemDisplay _ -> {
                                label732: {
                                    ItemRenderState itemRenderState2 = ((ItemDisplay) entity).itemRenderState();
                                    if (itemRenderState2 != null) {
                                        ItemStack stack3 = itemRenderState2.itemStack();
                                        if (stack3 != null) {
                                            ItemStack stack4 = Objects.equals(stack3.getItem(), Items.PLAYER_HEAD) ? stack3 : null;
                                            if (stack4 != null) {
                                                DataComponentMap components2 = stack4.getComponents();
                                                if (components2 != null) {
                                                    ResolvableProfile resolvableProfile2 = (ResolvableProfile) components2.get(DataComponents.PROFILE);
                                                    if (resolvableProfile2 != null) {
                                                        GameProfile gameProfile2 = resolvableProfile2.partialProfile();
                                                        if (gameProfile2 != null) {
                                                            PropertyMap propertyMap4 = gameProfile2.properties();
                                                            if (propertyMap4 != null) {
                                                                Collection collection5 = propertyMap4.get("textures");
                                                                if (collection5 != null) {
                                                                    Property property4 = (Property) CollectionsKt.firstOrNull(collection5);
                                                                    if (property4 != null) {
                                                                        str = property4.value();
                                                                        break label732;
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    str = null;
                                }
                                String text7 = str;
                                if (text7 != null) {
                                    switch(text7.hashCode()) {
                                        case -1645708687:
                                            if (text7.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA2MjE5NCwKICAicHJvZmlsZUlkIiA6ICI0YTQ1ZmY3NDM2Njk0YTNiYTc3OTdhYTgyN2IwNDM1NiIsCiAgInByb2ZpbGVOYW1lIiA6ICJzcGlmZnRvcGlhNSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS85OTI0YzEwNWFhNDMxZGFiZDQ3OTUyZGMxZGRkZDZmNzUxZjg4MzQyM2Y0ZGIxNDg3ZDliYWNjMmNmZTk5YzdhIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=")) {
                                                Color RED2 = Color.RED;
                                                yield set.contains("Mantis Shrimp") ? RED2 : null;
                                            }
                                            break;
                                        case -558827547:
                                            if (text7.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA2MDY1OCwKICAicHJvZmlsZUlkIiA6ICIzZDU1OGQ3Y2NmZjk0ODdkYWE1MzhkMjM4NGE3OWFkZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJDcnlwdGljTG9zZXIxMyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9mYzYzY2QwZDQ4MDk3MWE3YmVhZTVmZDUwM2U1ZDUxNjU4Y2Q5MDYzMzA4NDNjYmFkOTIwMThmNWI5OGI0ZmU1IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=")) {
                                                Color color26 = new Color(73, 67, 55);
                                                yield set.contains("Chuckwalla") ? color26 : null;
                                            }
                                            break;
                                        case -187598128:
                                            if (text7.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA2OTI3MywKICAicHJvZmlsZUlkIiA6ICI5OGQxYTQyNmRlMmU0NjBkYjdjNWExMmY5MGNhODg0OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJLdWJpbm9TSyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS81M2RlNDEzNWEzYjE5YTIxODcwMjljODZhMDAyMGU1OGM5MDdjN2JkZDRlMzdiNzY0M2YxMjBlMTZhMGFhOWFiIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=")) {
                                                Color color27 = new Color(0, 128, 237);
                                                yield set.contains("Troodon") && !((ItemDisplay) entity).isCurrentlyGlowing() ? color27 : null;
                                            }
                                    }
                                }
                                yield null;
                            }
         case ArmorStand _ -> {
                                String text8 = MobHeadTextureUtil.resolveLabelForEntity((LivingEntity) entity, null, 1, null);
                                if (text8 != null) {
                                    switch(text8.hashCode()) {
                                        case -543578570:
                                            if (text8.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzODM5OTE0MiwKICAicHJvZmlsZUlkIiA6ICI3YjE3NjBiYmVkNTk0Mjc1YmU3ZjhjMGFlYmQzMmRiNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJTdmVuTmlqaHVpczQiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTY4NGUwMGU3Mzk0Y2IwYzg0YzA4MmU0ZGJjN2M3ZTkxZWE2N2Y2YmM3MThhMWFhY2U3Zjk5NTk2YjY1ZDQyMiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9")) {
                                                Color GREEN2 = Color.GREEN;
                                                yield set.contains("Shyworm") ? GREEN2 : null;
                                            }
                                            break;
                                        case 1059188950:
                                            if (text8.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA1NDA0NiwKICAicHJvZmlsZUlkIiA6ICIzMzU3MWJiY2UyMDE0MTRiYmNkMDYyMjEyZTI4MjBlMyIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGFkb21JbmF0b3I0NzgiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDA3YjNjM2QyYzNmZTI1OWQ2OTIwN2ExNGNhNWNkOTk3MTNjNzA5NmJhMTIyYmI0MDMyNmYzNDg5ZTVkMGQ2YyIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9")) {
                                                Color color28 = new Color(132, 95, 47);
                                                yield set.contains("Gazer") ? color28 : null;
                                            }
                                            break;
                                        case 1225689711:
                                            if (text8.equals("ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA1MjgyNiwKICAicHJvZmlsZUlkIiA6ICJlY2ExZDJjMWU4ODg0ZjA3OGQxZTBlZGU2ODE4MGRhZCIsCiAgInByb2ZpbGVOYW1lIiA6ICI0MDRDb3NtaWNhbCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9mNGM0ZjhlNWZjZTFlYzJkMjk5Y2I4YTM5NTc5MmVjZGRjNDk3YTFkOGFmODZmYWFhNWUyMDM3MzAxNmM3MjI1IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=")) {
                                                Color color29 = new Color(132, 95, 47);
                                                yield set.contains("Driftling") ? color29 : null;
                                            }
                                    }
                                }
                                yield null;
                            }
         case Vex _ -> {
                                Color LIGHT_GRAY2 = Color.LIGHT_GRAY;
                                yield set.contains("Gemzie") && !((Vex) entity).isInvisible() ? LIGHT_GRAY2 : null;
                            }
         case Sniffer _ -> {
                                Color color30 = new Color(128, 96, 64);
                                yield set.contains("Snoozle") && !((Sniffer) entity).isInvisible() ? color30 : null;
                            }
         case Parrot _ -> ((Parrot) entity).getVariant() == Variant.BLUE && set.contains("Bluebird") ? Color.BLUE : (((Parrot) entity).getVariant() == Variant.RED_BLUE && set.contains("Macaw") ? Color.RED : (((Parrot) entity).getVariant() == Variant.GREEN && set.contains("Parakeet") ? Color.GREEN : null));
         case Panda _ -> {
                                Color WHITE3 = Color.WHITE;
                                yield set.contains("Fluffling") && !((Panda) entity).isInvisible() ? WHITE3 : null;
                            }
         case Bee _ -> {
                                Color YELLOW2 = Color.YELLOW;
                                yield set.contains("Honeybug") && !((Bee) entity).isInvisible() ? YELLOW2 : null;
                            }
         case Frog _ -> {
                                Color color31 = new Color(50, 205, 50);
                                yield set.contains("Treefrog") && !((Frog) entity).isInvisible() ? color31 : null;
                            }
         case Creaking _ -> {
                                Color color32 = new Color(160, 82, 45);
                                yield set.contains("Woodchucker") && !((Creaking) entity).isInvisible() ? color32 : null;
                            }
         case Spider _ -> {
                                Color color33 = new Color(128, 0, 128);
                                yield set.contains("Areita") && !((Spider) entity).isInvisible() ? color33 : null;
                            }
         case Warden _ -> {
                                Color color34 = new Color(0, 128, 128);
                                yield set.contains("Doomspiral") && !((Warden) entity).isInvisible() ? color34 : null;
                            }
         case Endermite _ -> {
                                Color color35 = new Color(112, 128, 144);
                                yield set.contains("Litterbug") && !((Endermite) entity).isInvisible() ? color35 : null;
                            }
         case Goat _ -> {
                                Color color36 = new Color(245, 245, 220);
                                yield set.contains("Billygoat") && !((Goat) entity).isInvisible() ? color36 : null;
                            }
         case Dolphin _ -> {
                                Color color37 = new Color(64, 224, 208);
                                yield set.contains("Nozzlenose") && !((Dolphin) entity).isInvisible() ? color37 : null;
                            }
         case PolarBear _ -> {
                                Color WHITE4 = Color.WHITE;
                                yield set.contains("Polaris") && !((PolarBear) entity).isInvisible() ? WHITE4 : null;
                            }
         case GlowSquid _ -> {
                                Color CYAN2 = Color.CYAN;
                                yield set.contains("Shuddersquid") && !((GlowSquid) entity).isInvisible() ? CYAN2 : null;
                            }
         case TropicalFish _ -> {
                                if (((TropicalFish) entity).getScale() == 0.75F && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0) {
                                    Color PINK2 = Color.PINK;
                                    yield set.contains("Flavor Packed Fish") ? PINK2 : null;
                                } else if (((TropicalFish) entity).getPattern() == Pattern.CLAYFISH) {
                                    Color color38 = new Color(255, 180, 100);
                                    yield set.contains("Cavernfish") ? color38 : null;
                                } else {
                                    yield set.contains("Tepid") && !((TropicalFish) entity).isInvisible() && MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity) == 1.0 ? new Color(217, 217, 217) : null;
                                }
                            }
         case SnowGolem _ -> {
                                Color color39 = new Color(176, 196, 222);
                                yield set.contains("Strongarm") && !((SnowGolem) entity).isInvisible() ? color39 : null;
                            }
         case Ravager _ -> {
                                Color color40 = new Color(128, 0, 0);
                                yield set.contains("Wumpa") && !((Ravager) entity).isInvisible() ? color40 : null;
                            }
         case null, default -> null;
      });
                    if (color21 != null) {
                        pair = TuplesKt.to(entity, color21);
                    } else {
                        pair = null;
                    }
                }
                if (pair != null) {
                    Pair pair2 = pair;
                    list2.add(pair2);
                }
            }
            entriesByKey = MapsKt.toMap((List) list2);
            Set set2;
            if (!set.contains("Campfires") || MiningStatsFetcher.INSTANCE.getCountPrimary() <= 0) {
                set2 = SetsKt.emptySet();
            } else if (MinecraftAccessor.getPlayer().tickCount % 20 == 0) {
                Set set3 = SetsKt.createSetBuilder();
                Set set4 = set3;
                ChunkPos chunkPos = MinecraftAccessor.getPlayer().chunkPosition();
                index6 = ((Number) MinecraftAccessor.getInstance().options.renderDistance().get()).intValue();
                int index8 = chunkPos.x() - index6;
                index7 = chunkPos.x() + index6;
                for (; index8 <= index7; index8++) {
                        int index9 = chunkPos.z() - index6;
                        int index10 = chunkPos.z() + index6;
                        for (; index9 <= index10; index9++) {
                                if (MinecraftAccessor.getLevel().getChunkSource().hasChunk(index8, index9)) {
                                    Iterable keys = MinecraftAccessor.getLevel().getChunk(index8, index9).getBlockEntities().keySet();
                                    Collection collection6 = set4;
                                    for (Object item2 : keys) {
                                        BlockPos pos = (BlockPos) item2;
                                        if (MinecraftAccessor.getLevel().getBlockState(pos).getBlock() instanceof CampfireBlock) {
                                            collection6.add(item2);
                                        }
                                    }
                                }
                        }
                }
                set2 = SetsKt.build(set3);
            } else {
                set2 = trackedSet;
            }
            trackedSet = set2;
        }
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateSelectedCavern();
    }


    private void updateSelectedCavern() {
        if (!entriesByKey.isEmpty() || !trackedSet.isEmpty()) {
            entriesByKey = MapsKt.emptyMap();
            trackedSet = SetsKt.emptySet();
        }
    }
}
