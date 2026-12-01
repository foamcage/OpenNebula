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
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.axolotl.Axolotl.Variant;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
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
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
public final class TorrhusCanyonTracersFeature implements FeatureBase {

    public static final TorrhusCanyonTracersFeature INSTANCE = new TorrhusCanyonTracersFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory helpersCategory = ConfigManager.getOrCreateCategoryWithDefaults(HuntingModule.INSTANCE.getConfigManager(), "Helpers", null, 2, null);

    public static final String[] TEXT_ARRAY;

    public static final OrderableMultiSelectSetting selectedEntitiesDelegate;

    public static final ToggleSetting showTracersSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Torrhus Canyon Tracers", null, null, null, 28, null);

    public static Map entriesByKey = MapsKt.emptyMap();

    public static List items = CollectionsKt.emptyList();

    public static final Map ENTRIES_BY_KEY;

    public static final List ITEMS;

    public static final List ACTIVE_ITEMS;

    public static final List CURRENT_ITEMS;

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        Pair pair = null;
        if (!this.shouldCanyonTracers()) {
            this.updateCanyonTracers();
        } else {
            List list = SequencesKt.toList(MobHeadTextureUtil.getSequence());
            int[] selectedEntities = this.getSelectedEntities();
            Collection set = new HashSet();
            int idx = 0;
            for (int i = selectedEntities.length; idx < i; idx++) {
                int index = selectedEntities[idx];
                set.add(TEXT_ARRAY[index]);
            }
            HashSet set2 = (HashSet) set;
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            int index2 = 0;
            int index3 = 0;
            for (Object item : iterable) {
                Pair pair2;
                label156: {
                    Entity entity = (Entity) item;
                    String str = INSTANCE.formatText(entity);
                    if (str != null) {
                        String text = str;
                        String text2 = set2.contains(text) ? text : null;
                        if (text2 != null) {
                            String text3 = text2;
                            pair2 = TuplesKt.to(entity, INSTANCE.resolveColor(text3));
                            break label156;
                        }
                    }
                    pair2 = null;
                }
                if (pair2 != null) {
                    Pair pair3 = pair2;
                    list2.add(pair3);
                }
            }
            entriesByKey = MapsKt.toMap((List) list2);
            Iterable iterable2 = set2;
            boolean matched;
            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                matched = true;
            } else {
                Iterator it = iterable2.iterator();
                matched = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    String text4 = (String) obj;
                    if (text4.endsWith(" Tiki")) {
                        matched = false;
                        break;
                    }
                }
            }
            List list3;
            if (matched) {
                list3 = CollectionsKt.emptyList();
            } else if (MinecraftAccessor.getPlayer().tickCount % 20 == 0) {
                List listBuilder = CollectionsKt.createListBuilder();
                List list4 = listBuilder;
                ChunkPos chunkPos = MinecraftAccessor.getPlayer().chunkPosition();
                index2 = ((Number) MinecraftAccessor.getInstance().options.renderDistance().get()).intValue();
                int index4 = chunkPos.x() - index2;
                index3 = chunkPos.x() + index2;
                for (; index4 <= index3; index4++) {
                        int index5 = chunkPos.z() - index2;
                        int index6 = chunkPos.z() + index2;
                        for (; index5 <= index6; index5++) {
                                if (MinecraftAccessor.getLevel().getChunkSource().hasChunk(index4, index5)) {
                                    Iterable values = MinecraftAccessor.getLevel().getChunk(index4, index5).getBlockEntities().values();
                                    Collection list5 = new ArrayList();
                                    for (Object item2 : values) {
                                        if (item2 instanceof SkullBlockEntity) {
                                            list5.add(item2);
                                        }
                                    }
                                    values = (List) list5;
                                    Collection collection = list4;
                                    for (Object item3 : values) {
                                        label118: {
                                            SkullBlockEntity skullBlockEntity = (SkullBlockEntity) item3;
                                            ResolvableProfile ownerProfile = skullBlockEntity.getOwnerProfile();
                                            if (ownerProfile != null) {
                                                GameProfile gameProfile = ownerProfile.partialProfile();
                                                if (gameProfile != null) {
                                                    PropertyMap propertyMap = gameProfile.properties();
                                                    if (propertyMap != null) {
                                                        Collection collection2 = propertyMap.get("textures");
                                                        if (collection2 != null) {
                                                            Property property = (Property) CollectionsKt.firstOrNull(collection2);
                                                            if (property != null) {
                                                                String text5 = property.value();
                                                                if (text5 != null) {
                                                                    String text6 = INSTANCE.matchesShriekyTiki(text5);
                                                                    if (text6 != null) {
                                                                        String text7 = set2.contains(text6) ? text6 : null;
                                                                        if (text7 != null) {
                                                                            pair = TuplesKt.to(skullBlockEntity.getBlockPos(), INSTANCE.resolveColor(text7));
                                                                            break label118;
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            pair = null;
                                        }
                                        if (pair != null) {
                                            Pair pair4 = pair;
                                            collection.add(pair4);
                                        }
                                    }
                                }
                        }
                }
                list3 = CollectionsKt.build(listBuilder);
            } else {
                list3 = items;
            }
            items = list3;
        }
    }

    private boolean getShowTracers() {
        return (Boolean) showTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private String matchesShriekyTiki(String str) {
        return ITEMS.contains(str) ? "Shrieky Tiki" : (ACTIVE_ITEMS.contains(str) ? "Cheeky Tiki" : (CURRENT_ITEMS.contains(str) ? "Sneaky Tiki" : null));
    }





    private Color resolveColor(String str) {
        switch(str.hashCode()) {
            case -1881050170:
                if (str.equals("Dustybit")) {
                    return new Color(255, 127, 127);
                }
                break;
            case -1658381664:
                if (str.equals("Cheeky Tiki")) {
                    return new Color(81, 31, 29);
                }
                break;
            case -1519799300:
                if (str.equals("Beeheemoth")) {
                    return new Color(237, 195, 67);
                }
                break;
            case -1422709781:
                if (str.equals("Hideonsun")) {
                    return new Color(204, 161, 29);
                }
                break;
            case -695773501:
                if (str.equals("Drybark")) {
                    return new Color(85, 85, 85);
                }
                break;
            case -428571300:
                if (str.equals("Blue Jay")) {
                    return Color.BLACK;
                }
                break;
            case -307888055:
                if (str.equals("Grizzly Bear")) {
                    return new Color(99, 63, 44);
                }
                break;
            case -186835023:
                if (str.equals("Queen Ant")) {
                    return new Color(126, 61, 123);
                }
                break;
            case 65991:
                if (str.equals("Ant")) {
                    return new Color(47, 85, 119);
                }
                break;
            case 2498893:
                if (str.equals("Puck")) {
                    return new Color(162, 188, 213);
                }
                break;
            case 67067591:
                if (str.equals("Ember")) {
                    return new Color(234, 120, 27);
                }
                break;
            case 80065953:
                if (str.equals("Solar")) {
                    return new Color(244, 207, 59);
                }
                break;
            case 80811931:
                if (str.equals("Timil")) {
                    return new Color(246, 252, 251);
                }
                break;
            case 94779886:
                if (str.equals("Sneaky Tiki")) {
                    return new Color(214, 179, 93);
                }
                break;
            case 316704974:
                if (str.equals("Mountain Goat")) {
                    return Color.WHITE;
                }
                break;
            case 508308663:
                if (str.equals("Water Snake")) {
                    return new Color(65, 130, 170);
                }
                break;
            case 519608633:
                if (str.equals("Groundhog")) {
                    return Color.YELLOW;
                }
                break;
            case 738199662:
                if (str.equals("Honeybuzz")) {
                    return new Color(254, 214, 104);
                }
                break;
            case 815200953:
                if (str.equals("Firefox")) {
                    return new Color(226, 124, 33);
                }
                break;
            case 871211973:
                if (str.equals("Parched")) {
                    return new Color(191, 167, 114);
                }
                break;
            case 1127160396:
                if (str.equals("Pangolin")) {
                    return new Color(170, 85, 85);
                }
                break;
            case 1374359995:
                if (str.equals("Sepialot")) {
                    return new Color(80, 62, 48);
                }
                break;
            case 1671883334:
                if (str.equals("Hivethief")) {
                    return new Color(240, 240, 240);
                }
                break;
            case 2000950848:
                if (str.equals("Bunbun")) {
                    return new Color(160, 116, 77);
                }
                break;
            case 2002118727:
                if (str.equals("Pollendart")) {
                    return new Color(237, 195, 67);
                }
                break;
            case 2092807564:
                if (str.equals("Shrieky Tiki")) {
                    return new Color(126, 68, 50);
                }
                break;
            case 2101857538:
                if (str.equals("Goldolot")) {
                    return new Color(255, 209, 27);
                }
        }
        return Color.CYAN;
    }

    private int[] getSelectedEntities() {
        return (int[]) selectedEntitiesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean shouldCanyonTracers() {
        return this.getSelectedEntities().length != 0 && !MacroLifecycleManager.INSTANCE.hasState() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.TORRHUS_CANYON;
    }

    @Subscribe
    private void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
        if (this.shouldCanyonTracers()) {
            Color color = (Color) entriesByKey.get(entityRenderStateEvent.getEntity());
            if (color != null) {
                Color color2 = color;
                EntityOutlineRenderer.processEntityRenderState(entityRenderStateEvent.getRenderState(), new EntityOutlineStyle(color2.getRGB(), new EntityOutlineEffect.Stroke(2.0F), true, false));
            }
        }
    }


    @Override
    public SettingCategory getSettingCategory() {
        return helpersCategory;
    }











    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(TorrhusCanyonTracersFeature.class, "selectedEntities", "getSelectedEntities()[I", 0), new PropertyReference1Impl(TorrhusCanyonTracersFeature.class, "showTracers", "getShowTracers()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        String[] strs = new String[] { "Ant", "Beeheemoth", "Blue Jay", "Bunbun", "Cheeky Tiki", "Drybark", "Dustybit", "Ember", "Firefox", "Goldolot", "Grizzly Bear", "Groundhog", "Hideonsun", "Hivethief", "Honeybuzz", "Mountain Goat", "Pangolin", "Parched", "Pollendart", "Puck", "Queen Ant", "Sepialot", "Shrieky Tiki", "Sneaky Tiki", "Solar", "Timil", "Water Snake" };
        TEXT_ARRAY = strs;
        selectedEntitiesDelegate = FeatureBase.multiSelectorSettingWithDefaults(INSTANCE, new int[0], "Torrhus Canyon ESP", "Select critters to highlight", TEXT_ARRAY, CollectionsKt.listOf(new IconSource("torrhus_canyon")), null, null, 96, null);
        Pair[] pairs = new Pair[] { TuplesKt.to("Beeheemoth", 1000000.0), TuplesKt.to("Blue Jay", 1000.0), TuplesKt.to("Bunbun", 3.0), TuplesKt.to("Drybark", 50000.0), TuplesKt.to("Dustybit", 500.0), TuplesKt.to("Ember", 250.0), TuplesKt.to("Firefox", 2500.0), TuplesKt.to("Goldolot", 1000.0), TuplesKt.to("Grizzly Bear", null), TuplesKt.to("Groundhog", 5000.0), TuplesKt.to("Hideonsun", 5000.0), TuplesKt.to("Hivethief", 50000.0), TuplesKt.to("Honeybuzz", 500.0), TuplesKt.to("Mountain Goat", 20000.0), TuplesKt.to("Pangolin", 2500.0), TuplesKt.to("Pollendart", 2500.0), TuplesKt.to("Puck", null), TuplesKt.to("Sepialot", 500.0), TuplesKt.to("Solar", 100.0), TuplesKt.to("Timil", 50.0), TuplesKt.to("Water Snake", 1000.0) };
        ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
        String[] strs2 = new String[] { "ewogICJ0aW1lc3RhbXAiIDogMTc4NDMzNjgyOTI3MSwKICAicHJvZmlsZUlkIiA6ICJlMzZlMWFlNzY1NGE0NTdhYjMxMTBjMDY1OWMxNjlkMiIsCiAgInByb2ZpbGVOYW1lIiA6ICJjbG9tcCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS80MTk3NzM5OThhMGI4NWZmZWJkZTVmZjkyNWVhNGM5YjllMDA3NDM2YjBlYjlhNDNhZmQyZDNiMzY3ZDI0MWY2IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=", "ewogICJ0aW1lc3RhbXAiIDogMTc4NDMzNjgzMDI4OSwKICAicHJvZmlsZUlkIiA6ICI2OTU3YjQyOTZiOTI0NGJkOGQzNWJiZGU4M2JiZDI3OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJjb2xpblBBUEEiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjYyYmVmOGNhNThkODM3NjZjN2UyNmY5ZmI0ZmUwNmMxMWI5MzU0MmE5YzEwZjM2ZjQ2MGEzYjQyNzc0ODIyMyIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", "ewogICJ0aW1lc3RhbXAiIDogMTc4NDMzNjgyOTE2MywKICAicHJvZmlsZUlkIiA6ICIwNDg0N2ZjNWM5YjY0NTQ1YjI1ZWJkYmJiNzdjNjg2NSIsCiAgInByb2ZpbGVOYW1lIiA6ICJOYXFsdWEiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2EyNjdjMjY5OWUzODA2MmVhNGJhZWRiZmE0YmI4MGE2MzEwNDhmN2M4ZDJlZTRjNDYwZjQwMDM2YjA4NGIyYiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9" };
        ITEMS = CollectionsKt.listOf(strs2);
        String[] strs3 = new String[] { "ewogICJ0aW1lc3RhbXAiIDogMTc4NDMzNjY3OTUwNCwKICAicHJvZmlsZUlkIiA6ICI2YmU4ODdiZmRmZTk0OWQ0OGViZTcyYzA3OWM3ZGEyMyIsCiAgInByb2ZpbGVOYW1lIiA6ICJGcmFuY3l2b2wiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjQ3ZGE5MWQ5ZDRkZDU3YmFkMjY3OGJhZjY0OGU0ZDlkZDRiOWY0NTRhNjA2OTYyY2VhYWMxMWVkMDBkZWE5ZiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", "ewogICJ0aW1lc3RhbXAiIDogMTc4NDMzNjY4MDYwMSwKICAicHJvZmlsZUlkIiA6ICJhZDEwM2FhODMzNWM0ZDA4YjNlZWI2ZDI2NjNkMzA0MSIsCiAgInByb2ZpbGVOYW1lIiA6ICJJY2hpaW5uIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2RmZTY5MjVmODVjZjAyZDJmOGI1MDEyOTFkMjZhYTVmNGY2YTEzNmRlMGU5NzRjMmU5ZTNjMjA2MzNhZTkyMDIiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==", "ewogICJ0aW1lc3RhbXAiIDogMTc4NDMzNjY4MTU3NCwKICAicHJvZmlsZUlkIiA6ICIxMzEzZGFmMDc2OGQ0YmQ5Yjc1ODJkMGI1NWUwZGQxNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJMZW50aWNjaGllIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2JiMTllNWI3MjE2N2RiNTE3ZmY4YjllMmRkMDczNTk5NjY0MWJkYjZiNjI2N2E3NThhZDI4NjQwMjIwMjNjYjciLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==" };
        ACTIVE_ITEMS = CollectionsKt.listOf(strs3);
        String[] strs4 = new String[] { "ewogICJ0aW1lc3RhbXAiIDogMTc4NDMzNjg3MTMyMywKICAicHJvZmlsZUlkIiA6ICJmNThkZWJkNTlmNTA0MjIyOGY2MDIyMjExZDRjMTQwYyIsCiAgInByb2ZpbGVOYW1lIiA6ICJ1bnZlbnRpdmV0YWxlbnQiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjhiZGJkODdiNjRlMDQ5NTYyYzk4NmJiNGM1YjEzMzZkOTJlNjg0MzEyNjBhOWUwZThmMzMzOGQzMDJiOTc2MSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", "ewogICJ0aW1lc3RhbXAiIDogMTc4NDMzNjg3MTM4OSwKICAicHJvZmlsZUlkIiA6ICIyNjA2ODZmMTdmYjc0NjA4OTk0NWRiNDA5YTM4MTRlNyIsCiAgInByb2ZpbGVOYW1lIiA6ICJMdW5pQmVuIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2I4OWYxY2IwMmQ0YWNkNzE5NDBkOWU2YzI5ZmU3NWNlM2IxNWQyOTFkOWUzODMwMzBiNTllMDY4YjVmNWExMzUiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==", "ewogICJ0aW1lc3RhbXAiIDogMTc4NDMzNjg3MDU4NiwKICAicHJvZmlsZUlkIiA6ICIzN2VhNTQ5MTE3MTU0NDgzYmY0N2VmNGM3MzMwMWIzYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJSeXV6bG4iLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2VhYzg4MjAxMDRjYzQyMWUwMzkyMTQyZGM3Yzc5ZWI4NGJkMmJlOGY4MTU1YzI5ZDcyZjVmYzU4ZDRlZTk1MyIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9" };
        CURRENT_ITEMS = CollectionsKt.listOf(strs4);
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateCanyonTracers();
    }

    public final String formatText(Entity entity) {
        if (!entity.isAlive()) {
            return null;
        } else {
            return switch ((Object) (entity)) {
         case Bee _ -> {
                        double value = MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity) entity);
                        yield Intrinsics.areEqual(value, (Double) MapsKt.getValue(ENTRIES_BY_KEY, "Honeybuzz")) ? "Honeybuzz" : (Intrinsics.areEqual(value, (Double) MapsKt.getValue(ENTRIES_BY_KEY, "Pollendart")) ? "Pollendart" : (Intrinsics.areEqual(value, (Double) MapsKt.getValue(ENTRIES_BY_KEY, "Beeheemoth")) ? "Beeheemoth" : null));
                    }
         case Parrot _ -> "Blue Jay";
         case Rabbit _ -> "Bunbun";
         case Creaking _ -> "Drybark";
         case Frog _ -> "Dustybit";
         case TropicalFish _ -> ((TropicalFish) entity).getPatternColor() == DyeColor.YELLOW ? "Solar" : (((TropicalFish) entity).getPatternColor() == DyeColor.ORANGE ? "Ember" : (((TropicalFish) entity).getPatternColor() != DyeColor.PINK && ((TropicalFish) entity).getBaseColor() != DyeColor.PINK ? null : "Timil"));
         case Fox _ -> "Firefox";
         case Axolotl _ -> {
                        switch(((Axolotl) entity).getVariant()) {
                            case GOLD:
                                yield "Goldolot";
                            case WILD:
                                yield "Sepialot";
                            default:
                                yield null;
                        }
                    }
         case Hoglin _ -> "Groundhog";
         case Zoglin _ -> "Groundhog";
         case Shulker _ -> "Hideonsun";
         case Ghast _ -> "Hivethief";
         case Goat _ -> "Mountain Goat";
         case Armadillo _ -> "Pangolin";
         case Vex _ -> "Puck";
         case Zombie _ -> {
                        String str;
                        boolean flag;
                        label111: {
                            str = "Water Snake";
                            ClientLevel level = MinecraftAccessor.getLevel();
                            Entity entity2 = level != null ? level.getEntity(((Zombie) entity).getId() + 1) : null;
                            ArmorStand armorStand = entity2 instanceof ArmorStand ? (ArmorStand) entity2 : null;
                            if (entity2 instanceof ArmorStand) {
                                String text = MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null);
                                if (text != null) {
                                    String text2 = text;
                                    flag = Objects.equals(text2, "ewogICJ0aW1lc3RhbXAiIDogMTc4MzY4OTcwNjk0NywKICAicHJvZmlsZUlkIiA6ICI2NmRmYzFmNTRlNTU0ZTZmODJjNTA5ZjM1NTJiYTkwZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJadWFyaWciLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWIwNmQxNTE1NWM2MGQwZjBmMjY3YmUwNWM4NDM2YzVhMWU3NjRhOGM4YWNhMjM2YmIzNzIyM2Y0OWQ5YTFkMCIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9") || Objects.equals(text2, "ewogICJ0aW1lc3RhbXAiIDogMTc4MzY4OTcwNzA2OSwKICAicHJvZmlsZUlkIiA6ICIyMWUzNjdkNzI1Y2Y0ZTNiYjI2OTJjNGEzMDBhNGRlYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJHZXlzZXJNQyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS8yM2EwZDU1YWQzMDBlNGY4ODcwZTc1NGZiMDZkYjU4YzdmMTVmYzI5MjAyNmVkYzc5ZWE3ZTRlZjNjYzgwOGNiIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=");
                                    break label111;
                                }
                            }
                            flag = false;
                        }
                        yield flag ? str : null;
                    }
         case ArmorStand _ -> {
                        if (((ArmorStand) entity).getScale() == 0.4F) {
                            yield "Ant";
                        } else {
                            String text3 = MobHeadTextureUtil.resolveLabelForEntity((LivingEntity) entity, null, 1, null);
                            if (text3 != null) {
                                String text4 = text3;
                                yield INSTANCE.matchesShriekyTiki(text4);
                            } else {
                                yield null;
                            }
                        }
                    }
         case RemotePlayer _ -> {
                        String text5 = "Grizzly Bear";
                        yield Objects.equals(((RemotePlayer) entity).getName().getString(), "Grizzly Bear") ? text5 : null;
                    }
         case null, default -> null;
      };
        }
    }

    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        if (this.shouldCanyonTracers()) {
            Map map = entriesByKey;
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                Entity key = (Entity) entry.getKey();
                Color value = (Color) entry.getValue();
                AABB bounds;
                if (!key.getBoundingBox().hasNaN() && !(key.getBoundingBox().getSize() < 0.25)) {
                    bounds = MobHeadTextureUtil.resolveBoundsForEntity(key, render3DEvent.getTickDelta());
                } else {
                    Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(key, render3DEvent.getTickDelta());
                    bounds = new AABB(vec.x - 0.25, vec.y + 0.5, vec.z - 0.25, vec.x + 0.25, vec.y + 1.0, vec.z + 0.25);
                }
                AABB bounds2 = bounds;
                if (INSTANCE.getShowTracers()) {
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds2.getCenter(), value, 2.0, false, 8, null);
                }
            }
            Iterable iterable = items;
            for (Object item : iterable) {
                Pair pair = (Pair) item;
                BlockPos pos = (BlockPos) pair.component1();
                Color color = (Color) pair.component2();
                AABB bounds3 = new AABB(pos);
                Color color2 = ColorUtil.withAlpha(color, 50);
                Color color3 = ColorUtil.withAlpha(color, 120);
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds3, color2, color3, 0.0, false, false, 8, null);
                if (INSTANCE.getShowTracers()) {
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds3.getCenter(), color, 2.0, false, 8, null);
                }
            }
        }
    }


    private void updateCanyonTracers() {
        if (!entriesByKey.isEmpty() || !items.isEmpty()) {
            entriesByKey = MapsKt.emptyMap();
            items = CollectionsKt.emptyList();
        }
    }

}
