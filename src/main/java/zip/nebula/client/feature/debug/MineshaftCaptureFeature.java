package zip.nebula.client.feature.debug;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.zip.GZIPOutputStream;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket.AttributeSnapshot;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.entity.Display.ItemDisplay;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.LocationPacketEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.WorldEvents.SoundPlayEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dev.DebugModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.entity.Display;
public final class MineshaftCaptureFeature implements FeatureBase {

    public static final MineshaftCaptureFeature INSTANCE = new MineshaftCaptureFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] { new PropertyReference1Impl(MineshaftCaptureFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(MineshaftCaptureFeature.class, "mark", "getMark()Lzip/nebula/client/config/setting/Keybind;", 0) };

    public static final SettingCategory mineshaftCaptureCategory = ConfigManager.getOrCreateCategoryWithDefaults(DebugModule.INSTANCE.getConfigManager(), "Mineshaft Capture", null, 2, null);

    public static final Role role = Role.NoPermDev;

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Mineshaft Capture", "Writes every Glacite Mineshaft visit to its own file in mineshaft_captures, from the portal spawn to a minute after you leave: chat, titles, sidebar and tab with colors, corpses, mobs and every armor stand, menus, effects, your clicks and packets, sounds, block changes and a block snapshot of the whole shaft.", null, null, 24, null);

    public static final KeybindSetting markMomentSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputConstants.UNKNOWN, "Mark Moment", "Writes a numbered mark into the capture, so a moment can be found later.", ((kotlin.jvm.functions.Function1) boolVal -> MineshaftCaptureFeature.resolveMark(((java.lang.Boolean) boolVal).booleanValue())), null, null, 48, null);

    public static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public static final DateTimeFormatter yyyyMMdd = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    public static final Regex TEXTURE_PATTERN = new Regex("texture/([0-9a-f]+)");

    public static final Regex MATCH_PATTERN = new Regex("([A-Z]{4}_[A-Z0-9])\\s*$");

    public static BufferedWriter bufferedWriter;

    public static String label = "";

    public static long timestamp;

    public static long timestampPrimary = -1L;

    public static long timestampSecondary = -1L;

    public static boolean enabled;

    public static int tickCounter;

    public static List items = CollectionsKt.emptyList();

    public static final HashMap cacheMap = new HashMap();

    public static final HashMap cacheMapPrimary = new HashMap();

    public static final LinkedHashMap orderedMap = new LinkedHashMap();

    public static final LinkedHashMap orderedMapPrimary = new LinkedHashMap();

    public static final Function2 function = (str, str2) -> MineshaftCaptureFeature.resolveDebug((java.lang.String) str, (java.lang.String) str2);

    @Subscribe
    public final void onLocationPacketEvent(LocationPacketEvent locationPacketEvent) {
        if (bufferedWriter != null) {
            this.applyLabel("location", locationPacketEvent.getPacket().toString());
        }
    }

    private String resolveLabelForBlockPos(BlockPos pos) {
        return pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    public final boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private String resolveLabelForBlockState(BlockState blockState) {
        return (StringsKt.removePrefix(blockState.toString(), "Block{minecraft:")).replace("}", "");
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (bufferedWriter != null && !(WorldUtils.centerOf(changed.getPos()).distanceTo(player2.position()) > 48.0)) {
                this.applyLabel("block", this.resolveLabelForBlockPos(changed.getPos()) + " " + this.resolveLabelForBlockState(changed.getOldState()) + " -> " + this.resolveLabelForBlockState(changed.getNewState()));
            }
        }
    }

    public static final CharSequence resolveTextForPlayer(Player player, int idx) {
        return idx + "=" + INSTANCE.resolveEmpty(player.getInventory().getItem(idx));
    }

    private void applyPlayer(Player player) {
        String str = this.resolveLabelForVecPrimary(player.position());
        String text = "%.1f";
        Object[] objs = new Object[] { player.getYRot() };
        String formatted = String.format(text, objs);
        text = "%.1f";
        objs = new Object[] { player.getXRot() };
        String formatted2 = String.format(text, objs);
        boolean flag = player.onGround();
        boolean isSprinting = player.isSprinting();
        boolean isShiftKeyDown = player.isShiftKeyDown();
        text = "%.4f";
        objs = new Object[] { player.getAttributeValue(Attributes.MOVEMENT_SPEED) };
        String formatted3 = String.format(text, objs);
        String text2 = this.resolveEmpty(player.getMainHandItem());
        String text3 = this.resolveLabelForVecPrimary(player.getDeltaMovement());
        String text4 = formatted3;
        boolean matched = isShiftKeyDown;
        boolean matched2 = isSprinting;
        boolean matched3 = flag;
        String text5 = formatted2;
        String text6 = formatted;
        String text7 = str;
        this.applyLabel("self", "pos=" + text7 + " yaw=" + text6 + " pitch=" + text5 + " ground=" + matched3 + " sprint=" + matched2 + " sneak=" + matched + " speed=" + text4 + " v=" + text3 + " held=" + text2);
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (bufferedWriter != null) {
            ScreenSyncTracker.NamedEntry inventory = inventoryOpened.getInventory();
            Integer intVal = inventory.getPrimaryCount() - 36;
            int idx = intVal.intValue();
            int index = (idx > 0 ? intVal : null) != null ? idx > 0 ? intVal : null : inventory.getPrimaryCount();
            this.applyLabel("menu", "'" + inventory.getText() + "' slots=" + inventory.getPrimaryCount());
            Map map = MapsKt.toSortedMap(inventory.getLookupMap());
            LinkedHashMap map2 = new LinkedHashMap();
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                Integer key = (Integer) entry.getKey();
                if (key < index) {
                    map2.put(entry.getKey(), entry.getValue());
                }
            }
            map = map2;
            for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                Integer key2 = (Integer) entry2.getKey();
                ItemStack value = (ItemStack) entry2.getValue();
                if (!value.isEmpty()) {
                    String str = INSTANCE.resolveEmpty(value);
                    String text = NebulaChatLogger.formatText(value.getHoverName());
                    String formatted = KotlinStringUtils.joinToString(CollectionsKt.take(INSTANCE.resolveItemsForItemStack(value), 8), " / ");
                    String text2 = text;
                    String text3 = str;
                    INSTANCE.applyLabel("menu", key2 + " " + text3 + " '" + text2 + "' lore=" + formatted);
                }
            }
        }
    }

    @Subscribe
    public final void onTitle(OverlayTitleEvent.Title title) {
        if (bufferedWriter != null) {
            this.applyLabel("title", NebulaChatLogger.formatText(title.getText()));
        }
    }

    private List resolveItemsForItemStack(ItemStack stack) {
        List list;
        label31: {
            ItemLore itemLore = (ItemLore) stack.get(DataComponents.LORE);
            if (itemLore != null) {
                list = itemLore.lines();
                if (list != null) {
                    Iterable iterable = list;
                    Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                    for (Object item : iterable) {
                        Component component = (Component) item;
                        list2.add(NebulaChatLogger.formatText(component));
                    }
                    list = (List) list2;
                    break label31;
                }
            }
            list = null;
        }
        if (list == null) {
            list = CollectionsKt.emptyList();
        }
        return list;
    }

    public static final boolean matchesPlayer(Player player, Entity entity) {
        return entity != player && (double) entity.distanceTo(player) < 96.0;
    }

    private String resolveLabelForEntity(Entity entity2) {
        StringBuilder sb = new StringBuilder();
        int id = entity2.getId();
        String str = INSTANCE.resolveLabelForEntityPrimary(entity2);
        String text = INSTANCE.resolveLabelForVecPrimary(entity2.position());
        int tickCount = entity2.tickCount;
        String text2 = text;
        String text3 = str;
        int idx = id;
        sb.append("#" + idx + " " + text3 + " pos=" + text2 + " age=" + tickCount);
        switch ((Object) (entity2)) {
           case ArmorStand _ -> {
      sb.append(" marker=" + ((ArmorStand) entity2).isMarker() + " small=" + ((ArmorStand) entity2).isSmall());
      String text4 = MobHeadTextureUtil.resolveLabelForEntity((LivingEntity) entity2, null, 1, null);
      if (text4 != null) {
                    String text5 = text4;
                    text4 = INSTANCE.transformLabel(text5);
                    if (text4 != null) {
                        String text6 = text4;
                        sb.append(" skull=" + text6);
                    }
                }
           }
           case LivingEntity _ -> {
      if (!INSTANCE.isReady()) {
                    String text7 = "%.0f";
                    Object[] objs = new Object[] { ((LivingEntity) entity2).getHealth() };
                    sb.append(" hp=" + String.format(text7, objs));
                }
      String text8 = "%.2f";
      Object[] objs2 = new Object[] { ((LivingEntity) entity2).getBbWidth() };
      String formatted = String.format(text8, objs2);
      text8 = "%.2f";
      objs2 = new Object[] { ((LivingEntity) entity2).getBbHeight() };
      sb.append(" size=" + formatted + "x" + String.format(text8, objs2));
           }
           case null, default -> {}
        }
        Entity vehicle = entity2.getVehicle();
        if (vehicle != null) {
            Entity entity3 = vehicle;
            sb.append(" vehicle=#" + entity3.getId());
        }
        if (!entity2.getPassengers().isEmpty()) {
            sb.append(" passengers=" + KotlinStringUtils.joinToString(entity2.getPassengers(), ",", ((kotlin.jvm.functions.Function1) entity -> MineshaftCaptureFeature.resolveTextForEntity((Entity) entity))));
        }
        switch ((Object) (entity2)) {
           case Display.TextDisplay _ -> {
      sb.append(" text='" + NebulaChatLogger.formatText(((TextDisplay) entity2).getText()) + "'");
           }
           case Display.ItemDisplay _ -> {
      sb.append(" display=" + INSTANCE.resolveEmpty(((ItemDisplay) entity2).getItemStack()));
           }
           case Display.BlockDisplay _ -> {
      sb.append(" display=" + ((BlockDisplay) entity2).getBlockState());
           }
           case null, default -> {}
        }
        return sb.toString();
    }

    @Subscribe
    public final void onResumed(MacroLifecycleEvent.Resumed resumed) {
        if (bufferedWriter != null) {
            this.applyLabel("macro", "started " + resumed.getMacro().getMacroName());
        }
    }

    public static final CharSequence resolveTextForPlayerAlt(Player player, EquipmentSlot equipmentSlot) {
        return INSTANCE.resolveEmpty(player.getItemBySlot(equipmentSlot));
    }

    private String resolveLabelForCount(int idx) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level != null) {
            Entity entity = level.getEntity(idx);
            if (entity != null) {
                Entity entity2 = entity;
                String path = EntityType.getKey(entity2.getType()).getPath();
                String str = NebulaRuntime.parseTextSecondary(this.resolveLabelForEntitySecondary(entity2));
                String text = path;
                return "#" + idx + " " + text + " '" + str + "'";
            }
        }
        return "#" + idx;
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        if (bufferedWriter != null) {
            this.applyLabel("macro", "stopped " + stopped.getMacro().getMacroName() + " reason=" + stopped.getStopReason());
        }
    }


    private String resolveLabelForVec(Vec3 vec) {
        String str = "%.4f,%.4f,%.4f";
        Object[] objs = new Object[] { vec.x, vec.y, vec.z };
        return String.format(str, objs);
    }

    public static final CharSequence computeText(AttributeModifier attributeModifier) {
        return attributeModifier.id().getPath() + ":" + attributeModifier.amount() + ":" + attributeModifier.operation();
    }

    public static final CharSequence resolveTextForContext(TabListStateTracker.SidebarLine sidebarLine) {
        return NebulaChatLogger.formatText(sidebarLine.getName());
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        if (bufferedWriter != null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                Packet packet = pre.getPacket();
                if (packet instanceof ClientboundBundlePacket) {
                    Iterable iterable = ((ClientboundBundlePacket) packet).subPackets();
                    for (Object item : iterable) {
                        Packet packet2 = (Packet) item;
                        INSTANCE.applyPacket(packet2, player2);
                    }
                } else {
                    this.applyPacket(packet, player2);
                }
            }
        }
    }

    private synchronized void applyLabel(String str) {
        try {
            label = "shaft-" + LocalDateTime.now().format(yyyyMMdd);
            File file = FilesKt.resolve(this.resolveMineshaftCaptures(), label + ".log");
            Charset UTF_8 = Charsets.UTF_8;
            short mask = 8192;
            Writer outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file), UTF_8);
            BufferedWriter bufferedWriter2 = outputStreamWriter instanceof BufferedWriter ? (BufferedWriter) outputStreamWriter : new BufferedWriter(outputStreamWriter, mask);
            bufferedWriter = bufferedWriter2;
            timestampPrimary = timestamp + (long) 1200;
            enabled = false;
            tickCounter = 0;
            DebugLogStore.INSTANCE.setComposableContent(function);
            ShutdownHookManager.INSTANCE.registerShutdownHook(new MineshaftCaptureFeature.BufferedWriterTask(this, bufferedWriter2, null));
            SkyBlockProfileTracker.Stage entry = SkyBlockProfileTracker.INSTANCE.getEntry();
            String fallback_text = SkyBlockProfileTracker.INSTANCE.getFALLBACK_TEXT();
            String text = SkyBlockProfileTracker.INSTANCE.getTEXT();
            SkyBlockProfileTracker.Stage stage = entry;
            this.applyLabel("start", str + " location=" + stage + " server=" + text + " mode=" + fallback_text);
            NebulaChatLogger.processText("Mineshaft Capture", "Capturing to " + file.getAbsolutePath());
            Object obj = KotlinResultUtils.of(Unit.INSTANCE);
        } catch (Throwable throwable) {
            Object item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
    }


    public static final CharSequence computeTextAlt(MobEffectInstance mobEffectInstance) {
        return mobEffectInstance.getEffect().getRegisteredName() + ":" + mobEffectInstance.getAmplifier();
    }



    private String resolveLabelForEntityPrimary(Entity entity) {
        StringBuilder sb = new StringBuilder();
        StringBuilder stringBuilder = sb;
        sb.append(EntityType.getKey(entity.getType()).getPath());
        sb.append(" inv=" + entity.isInvisible() + " name='" + INSTANCE.resolveLabelForEntitySecondary(entity) + "'");
        if (entity instanceof LivingEntity) {
            Iterable entries = MineshaftCaptureFeature.EntriesHolder.entries;
            for (Object item : entries) {
                EquipmentSlot equipmentSlot = (EquipmentSlot) item;
                ItemStack itemBySlot = ((LivingEntity) entity).getItemBySlot(equipmentSlot);
                ItemStack stack = !itemBySlot.isEmpty() ? itemBySlot : null;
                if (stack != null) {
                    ItemStack stack2 = stack;
                    stringBuilder.append(" " + equipmentSlot.name().toLowerCase(Locale.ROOT) + "=" + INSTANCE.resolveEmpty(stack2));
                }
            }
        }
        if (entity instanceof LivingEntity && !(entity instanceof ArmorStand)) {
            String str = "%.0f";
            Object[] objs = new Object[] { ((LivingEntity) entity).getMaxHealth() };
            stringBuilder.append(" max=" + String.format(str, objs));
        }
        if (entity instanceof LivingEntity && !(entity instanceof ArmorStand) && INSTANCE.isReady()) {
            String text = "%.0f";
            Object[] objs2 = new Object[] { ((LivingEntity) entity).getHealth() };
            stringBuilder.append(" hp=" + String.format(text, objs2));
        }
        if (entity instanceof ItemEntity) {
            stringBuilder.append(" item=" + INSTANCE.resolveEmpty(((ItemEntity) entity).getItem()));
        }
        return sb.toString();
    }

    private String resolveEmpty(ItemStack stack) {
        if (stack.isEmpty()) {
            return "empty";
        } else {
            CharSequence str = SkyBlockItemUtils.resolveText(stack);
            Object obj;
            if (str.length() == 0) {
                obj = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            } else {
                obj = str;
            }
            String text;
            String text2;
            label50: {
                text = (String) obj;
                ResolvableProfile resolvableProfile = (ResolvableProfile) stack.get(DataComponents.PROFILE);
                if (resolvableProfile != null) {
                    GameProfile gameProfile = resolvableProfile.partialProfile();
                    if (gameProfile != null) {
                        PropertyMap propertyMap = gameProfile.properties();
                        if (propertyMap != null) {
                            Collection collection = propertyMap.get("textures");
                            if (collection != null) {
                                Property property = (Property) CollectionsKt.firstOrNull(collection);
                                if (property != null) {
                                    text2 = property.value();
                                    break label50;
                                }
                            }
                        }
                    }
                }
                text2 = null;
            }
            String text3 = this.transformLabel(text2);
            String text4 = text3 != null ? text + "/" + text3 : text;
            return stack.getCount() > 1 ? text4 + " x" + stack.getCount() : text4;
        }
    }

    private synchronized void applyLabel(String str, String str2) {
      try {
        if (bufferedWriter != null) {
            BufferedWriter bufferedWriter2 = bufferedWriter;
            bufferedWriter2.write(LocalTime.now().format(dateTimeFormatter) + "\t" + timestamp + "\t" + str + "\t" + str2.replace("\n", "\\n"));
            bufferedWriter2.newLine();
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    private void applyPacket(Packet packet, Player player) {
        switch ((Object) (packet)) {
           case ClientboundSetEntityMotionPacket _ -> {
      if (((ClientboundSetEntityMotionPacket) packet).id() == player.getId()) {
                    this.applyLabel("velocity", this.resolveLabelForVec(((ClientboundSetEntityMotionPacket) packet).movement()));
                }
           }
           case ClientboundPlayerPositionPacket _ -> {
      String str = this.resolveLabelForVecPrimary(player.position());
      String text = this.resolveLabelForVecPrimary(((ClientboundPlayerPositionPacket) packet).change().position());
      Set set = ((ClientboundPlayerPositionPacket) packet).relatives();
      String text2 = text;
      String text3 = str;
      this.applyLabel("teleport", "from=" + text3 + " to=" + text2 + " relatives=" + set);
           }
           case ClientboundCooldownPacket _ -> {
      this.applyLabel("cooldown", ((ClientboundCooldownPacket) packet).cooldownGroup() + " " + ((ClientboundCooldownPacket) packet).duration() + "t");
           }
           case ClientboundSetHeldSlotPacket _ -> {
      this.applyLabel("held", "server set slot " + ((ClientboundSetHeldSlotPacket) packet).slot());
           }
           case ClientboundHurtAnimationPacket _ -> {
      if (((ClientboundHurtAnimationPacket) packet).id() == player.getId()) {
                    String text4 = "%.1f";
                    Object[] objs = new Object[] { ((ClientboundHurtAnimationPacket) packet).yaw() };
                    String formatted = String.format(text4, objs);
                    text4 = "%.1f";
                    objs = new Object[] { player.getHealth() };
                    this.applyLabel("hurt", "yaw=" + formatted + " health=" + String.format(text4, objs));
                }
           }
           case ClientboundAddEntityPacket _ -> {
      if (Objects.equals(((ClientboundAddEntityPacket) packet).getType(), EntityTypes.ARROW) || Objects.equals(((ClientboundAddEntityPacket) packet).getType(), EntityTypes.WITHER_SKULL)) {
                    Vec3 vec = new Vec3(((ClientboundAddEntityPacket) packet).getX(), ((ClientboundAddEntityPacket) packet).getY(), ((ClientboundAddEntityPacket) packet).getZ());
                    if (vec.distanceTo(player.position()) <= 96.0) {
                        int id = ((ClientboundAddEntityPacket) packet).getId();
                        String path = EntityType.getKey(((ClientboundAddEntityPacket) packet).getType()).getPath();
                        String text5 = this.resolveLabelForCount(((ClientboundAddEntityPacket) packet).getData());
                        String text6 = this.resolveLabelForVecPrimary(vec);
                        String text7 = "%.1f";
                        Object[] objs2 = new Object[] { vec.distanceTo(player.position()) };
                        String formatted2 = String.format(text7, objs2);
                        String text8 = text6;
                        String text9 = text5;
                        String text10 = path;
                        int idx = id;
                        this.applyLabel("shot", "#" + idx + " " + text10 + " owner=" + text9 + " at " + text8 + " " + formatted2);
                    }
                }
           }
           case ClientboundBlockDestructionPacket _ -> {
      if (this.isReady() && WorldUtils.centerOf(((ClientboundBlockDestructionPacket) packet).getPos()).distanceTo(player.position()) <= 48.0) {
                    this.applyLabel("crack", this.resolveLabelForCount(((ClientboundBlockDestructionPacket) packet).getId()) + " " + this.resolveLabelForBlockPos(((ClientboundBlockDestructionPacket) packet).getPos()) + " progress=" + ((ClientboundBlockDestructionPacket) packet).getProgress());
                }
           }
           case ClientboundSetHealthPacket _ -> {
      String text11 = "%.1f";
      Object[] objs3 = new Object[] { ((ClientboundSetHealthPacket) packet).getHealth() };
      this.applyLabelPrimary("health", String.format(text11, objs3));
           }
           case ClientboundEntityEventPacket _ -> {
      ClientboundEntityEventPacket clientboundEntityEventPacket = (ClientboundEntityEventPacket) packet;
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
                    return;
                }
      Entity entity = clientboundEntityEventPacket.getEntity(level);
      LivingEntity livingEntity = entity instanceof LivingEntity ? (LivingEntity) entity : null;
      if (!(entity instanceof LivingEntity)) {
                    return;
                }
      LivingEntity livingEntity2 = livingEntity;
      if (livingEntity2 instanceof ArmorStand || (double) livingEntity2.distanceTo(player) > 96.0) {
                    return;
                }
      this.applyLabel("event", this.resolveLabelForCount(livingEntity2.getId()) + " id=" + ((ClientboundEntityEventPacket) packet).getEventId());
           }
           case ClientboundUpdateAttributesPacket _ -> {
      if (((ClientboundUpdateAttributesPacket) packet).getEntityId() == player.getId()) {
                    Iterable values = ((ClientboundUpdateAttributesPacket) packet).getValues();
                    Iterator it = values.iterator();
                    Object obj;
                    obj = null;
                    while (it.hasNext()) {
                        Object item = it.next();
                        AttributeSnapshot attributeSnapshot = (AttributeSnapshot) item;
                        if (Objects.equals(attributeSnapshot.attribute(), Attributes.MOVEMENT_SPEED)) {
                            obj = (MineshaftCaptureFeature) item;
                            break;
                        }
                    }
                    obj = (AttributeSnapshot) obj;
                    if ((AttributeSnapshot) obj != null) {
                        AttributeSnapshot attributeSnapshot2 = (AttributeSnapshot) obj;
                        obj = INSTANCE;
                        String formatted3 = KotlinStringUtils.joinToString(attributeSnapshot2.modifiers(), ",", ((kotlin.jvm.functions.Function1) attributeModifier -> MineshaftCaptureFeature.computeText((AttributeModifier) attributeModifier)));
                        double value = attributeSnapshot2.base();
                        ((MineshaftCaptureFeature)(obj)).applyLabelPrimary("speed", "base=" + value + " modifiers=" + formatted3);
                    }
                }
           }
           case ClientboundLevelParticlesPacket _ -> {
      Vec3 vec2 = new Vec3(((ClientboundLevelParticlesPacket) packet).getX(), ((ClientboundLevelParticlesPacket) packet).getY(), ((ClientboundLevelParticlesPacket) packet).getZ());
      if (vec2.distanceTo(player.position()) > 32.0) {
                    return;
                }
      Map map = orderedMapPrimary;
      String text12 = BuiltInRegistries.PARTICLE_TYPE.getKey(((ClientboundLevelParticlesPacket) packet).getParticle().getType()) + " n=" + ((ClientboundLevelParticlesPacket) packet).getCount();
      boolean flag = false;
      Object item2 = map.get(text12);
      Object item3;
      if (item2 == null) {
                    MineshaftCaptureFeature.OrderedSetHolder orderedSetHolder = new MineshaftCaptureFeature.OrderedSetHolder();
                    map.put(text12, orderedSetHolder);
                    item3 = orderedSetHolder;
                } else {
                    item3 = item2;
                }
      ((MineshaftCaptureFeature.OrderedSetHolder) item3).applyVec(vec2);
           }
           case null, default -> {}
        }
    }

    public static final Integer resolveIndexForFunction(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        if (!this.getEnabled()) {
            this.updateStateFallback();
        } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                if (this.isReady()) {
                    if (bufferedWriter == null) {
                        this.applyLabel("in shaft");
                    }
                    if (timestampSecondary < 0L) {
                        timestampSecondary = timestamp;
                    }
                    timestampPrimary = timestamp + (long) 1200;
                } else {
                    timestampSecondary = -1L;
                    if (this.isReadyPrimary() && bufferedWriter == null && timestamp % (long) 10 == 0L) {
                        ArmorStand armorStand = this.resolveArmorStandForPlayer(player2);
                        if (armorStand != null) {
                            ArmorStand armorStand2 = armorStand;
                            INSTANCE.applyLabel("portal stand " + INSTANCE.resolveLabelForEntity(armorStand2));
                        }
                    }
                }
                if (bufferedWriter != null) {
                    if (timestamp > timestampPrimary) {
                        this.updateStateFallback();
                    } else {
                        if (timestamp % (long) (this.isReady() ? 10 : 40) == 0L) {
                            this.applyPlayer(player2);
                        }
                        if (timestamp % (long) 5 == 0L) {
                            this.applyPlayerPrimary(player2);
                        }
                        if (timestamp % (long) 10 == 0L) {
                            this.updateStatePrimary();
                        }
                        if (timestamp % (long) 20 == 0L) {
                            this.handleHotbar(player2);
                        }
                        if (timestamp % (long) 40 == 0L) {
                            this.applyPlayerFallback(player2);
                        }
                        if (timestamp % (long) 100 == 0L) {
                            this.updateStateSecondary();
                        }
                        if (this.isReady() && !enabled && timestamp - timestampSecondary >= 60L) {
                            this.applyPlayerSecondary(player2);
                        }
                        this.updateState();
                    }
                }
            }
        }
    }

    private void applyPlayerPrimary(Player player) {
        HashSet set = new HashSet();
        Sequence sequence = SequencesKt.filter(MobHeadTextureUtil.getSequence(), ((kotlin.jvm.functions.Function1) entity -> MineshaftCaptureFeature.matchesPlayer(player, (Entity) entity)));
        for (Object item : KotlinResultUtils.iterable(sequence)) {
            Entity entity2 = (Entity) item;
            set.add(entity2.getId());
            String str = INSTANCE.resolveLabelForEntityPrimary(entity2);
            String text = (String) cacheMap.get(entity2.getId());
            if (text == null) {
                INSTANCE.applyLabel("appear", INSTANCE.resolveLabelForEntity(entity2));
            } else if (!Objects.equals(text, str)) {
                INSTANCE.applyLabel("update", INSTANCE.resolveLabelForEntity(entity2));
            }
            cacheMap.put(entity2.getId(), str);
        }
        Iterable keys = cacheMap.keySet();
        Collection list = new ArrayList();
        for (Object item2 : keys) {
            Integer intVal = (Integer) item2;
            if (!set.contains(intVal)) {
                list.add(item2);
            }
        }
        Iterable iterable = (List) list;
        for (Object item3 : iterable) {
            Integer intVal2 = (Integer) item3;
            INSTANCE.applyLabel("gone", "#" + intVal2 + " " + cacheMap.get(intVal2));
            cacheMap.remove(intVal2);
        }
    }

    @Subscribe(priority = 6000)
    public final void onReceive(ChatEvent.Receive receive) {
        if (this.getEnabled()) {
            if (bufferedWriter == null && this.isReadyPrimary() && NebulaRuntime.parseTextSecondary(receive.getMessage().getString()).startsWith("WOW! You found a Glacite Mineshaft portal!")) {
                this.applyLabel("chat");
            }
            if (bufferedWriter != null) {
                this.applyLabel("chat", NebulaChatLogger.formatText(receive.getMessage()));
            }
        }
    }

    private boolean isReady() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT;
    }

    @Subscribe
    public final void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
        if (bufferedWriter != null) {
            this.applyLabelPrimary("actionbar", NebulaChatLogger.formatText(actionBarTitle.getText()));
        }
    }

    private String resolveLabelForEntitySecondary(Entity entity) {
        String str;
        if (entity instanceof TextDisplay) {
            str = NebulaChatLogger.formatText(((TextDisplay) entity).getText());
        } else {
            Component customName = entity.getCustomName();
            if (customName != null) {
                str = NebulaChatLogger.formatText(customName);
                if (str != null) {
                    return str;
                }
            }
            str = "";
        }
        return str;
    }


    private String resolveLabelForVecPrimary(Vec3 vec) {
        String str = "%.2f,%.2f,%.2f";
        Object[] objs = new Object[] { vec.x, vec.y, vec.z };
        return String.format(str, objs);
    }

    private boolean isReadyPrimary() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES;
    }

    private synchronized void updateState() {
        try {
            Object mineshaftCaptureFeature = this;
            Unit unit;
            if (bufferedWriter != null) {
                bufferedWriter.flush();
                unit = Unit.INSTANCE;
            } else {
                unit = null;
            }
            mineshaftCaptureFeature = KotlinResultUtils.of(unit);
        } catch (Throwable throwable) {
            Object obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mineshaftCaptureCategory;
    }


    private void updateStatePrimary() {
        Iterable currentDisplayComponents = TabListManager.INSTANCE.getCurrentDisplayComponents();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(currentDisplayComponents, 10));
        for (Object item : currentDisplayComponents) {
            Component component = (Component) item;
            list.add(NebulaChatLogger.formatText(component));
        }
        currentDisplayComponents = (List) list;
        list = new ArrayList();
        for (Object item2 : currentDisplayComponents) {
            String str = (String) item2;
            if (!StringsKt.isBlank(NebulaRuntime.parseTextSecondary(str))) {
                list.add(item2);
            }
        }
        List list2 = (List) list;
        if (!Objects.equals(list2, items)) {
            Set set = CollectionsKt.toSet(items);
            Set set2 = CollectionsKt.toSet(list2);
            Iterable iterable = items;
            Collection list3 = new ArrayList();
            for (Object item3 : iterable) {
                String text = (String) item3;
                if (!set2.contains(text)) {
                    list3.add(item3);
                }
            }
            iterable = (List) list3;
            for (Object item4 : iterable) {
                String text2 = (String) item4;
                INSTANCE.applyLabel("tab-", text2);
            }
            iterable = list2;
            list3 = new ArrayList();
            for (Object item5 : iterable) {
                String text3 = (String) item5;
                if (!set.contains(text3)) {
                    list3.add(item5);
                }
            }
            iterable = (List) list3;
            for (Object item6 : iterable) {
                String text4 = (String) item6;
                INSTANCE.applyLabel("tab+", text4);
            }
            items = list2;
        }
    }




    @Override
    public Role getRequiredRole() {
        return role;
    }




    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        if (bufferedWriter != null) {
            String str = this.resolveLabelForHitResult(startUseItem.getHitResult());
            String text = startUseItem.isCancelled() ? " CANCELLED" : "";
            String text2 = str;
            this.applyLabel("click", "right " + text2 + text);
        }
    }



    @Subscribe(priority = 6000)
    public final void onStart(ClientTickEvent.Start start) {
        int idx = ((int)(timestamp++));
    }

    private ArmorStand resolveArmorStandForPlayer(Player player) {
        boolean flag = false;
        Sequence sequence = MobHeadTextureUtil.getSequence();
        sequence = SequencesKt.filter(sequence, MineshaftCaptureFeature.ConsumerCallbackPrimary.INSTANCE);
        Iterator it = sequence.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
            Object item;
            label34: {
                item = it.next();
                ArmorStand armorStand = (ArmorStand) item;
                if ((double) armorStand.distanceTo(player) < 32.0) {
                    String str = NebulaRuntime.parseTextSecondary(INSTANCE.resolveLabelForEntitySecondary(armorStand));
                    if (str.contains("Mineshaft Portal") && str.contains(player.getName().getString())) {
                        flag = true;
                        break label34;
                    }
                }
                flag = false;
            }
            if (flag) {
                obj = item;
                break;
            }
        }
        return (ArmorStand) obj;
    }

    private String transformLabel(String str) {
        if (str == null) {
            return null;
        } else {
            Object obj;
            try {
                obj = this;
                byte[] byteVals = Base64.getDecoder().decode(str);
                obj = KotlinResultUtils.of(new String(byteVals, Charsets.UTF_8));
            } catch (Throwable throwable) {
                obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            String text = (String) (KotlinResultUtils.isFailure(obj) ? null : obj);
            if (text == null) {
                return null;
            } else {
                String text2 = text;
                MatchResult match = KotlinStringUtils.regexFind(TEXTURE_PATTERN, text2);
                if (match != null) {
                    List groups = match.getGroupValues();
                    if (groups != null) {
                        text = (String) groups.get(1);
                        if (text != null) {
                            return StringsKt.take(text, 16);
                        }
                    }
                }
                return null;
            }
        }
    }

    private void applyLabelPrimary(String str, String str2) {
        if (bufferedWriter != null && !Objects.equals(cacheMapPrimary.get(str), str2)) {
            cacheMapPrimary.put(str, str2);
            this.applyLabel(str, str2);
        }
    }

    @Subscribe
    public final void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
        if (bufferedWriter != null) {
            this.applyLabel("subtitle", NebulaChatLogger.formatText(subTitle.getText()));
        }
    }

    private String resolveLabelForHitResult(HitResult hitResult) {
        Object obj = null;
        String str;
        if (hitResult instanceof EntityHitResult) {
            ItemStack stack;
            label30: {
                str = this.resolveLabelForCount(((EntityHitResult) hitResult).getEntity().getId());
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    stack = player.getMainHandItem();
                    if (stack != null) {
                        break label30;
                    }
                }
                stack = ItemStack.EMPTY;
            }
            str = "entity " + str + " held=" + this.resolveEmpty(stack);
        } else {
            ItemStack stack2;
            label25: {
                obj = hitResult.getType();
                LocalPlayer player2 = MinecraftAccessor.getPlayer();
                if (player2 != null) {
                    stack2 = player2.getMainHandItem();
                    if (stack2 != null) {
                        break label25;
                    }
                }
                stack2 = ItemStack.EMPTY;
            }
            str = obj + " held=" + this.resolveEmpty(stack2);
        }
        return str;
    }

    public static final Unit resolveMark(boolean flag) {
        if (flag && bufferedWriter != null) {
            int idx = tickCounter++;
            INSTANCE.applyLabel("mark", "#" + tickCounter);
            NebulaChatLogger.processText("Mineshaft Capture", "Mark #" + tickCounter);
        }
        return Unit.INSTANCE;
    }

    private File resolveMineshaftCaptures() {
        File file = FilesKt.resolveSibling(DebugLogStore.INSTANCE.getDebugLogs(), "mineshaft_captures");
        file.mkdirs();
        return file;
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        if (bufferedWriter != null) {
            String str = this.resolveLabelForHitResult(startAttack.getHitResult());
            String text = startAttack.isCancelled() ? " CANCELLED" : "";
            String text2 = str;
            this.applyLabel("click", "left " + text2 + text);
        }
    }

    @Subscribe
    public final void onChatSend(ChatEvent.ChatSend chatSend) {
        if (bufferedWriter != null) {
            this.applyLabel("command", chatSend.getMessage());
        }
    }

    private void handleHotbar(Player player) {
        String str;
        label18: {
            this.applyLabelPrimary("hotbar", KotlinStringUtils.joinToString(new IntRange(0, 8), " ", ((kotlin.jvm.functions.Function1) number -> MineshaftCaptureFeature.resolveTextForPlayer(player, KotlinReflectBridge.unboxInt(number)))));
            EquipmentSlot[] equipmentSlots = new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
            this.applyLabelPrimary("armor", KotlinStringUtils.joinToString(CollectionsKt.listOf(equipmentSlots), " ", ((kotlin.jvm.functions.Function1) equipmentSlot -> MineshaftCaptureFeature.resolveTextForPlayerAlt(player, (EquipmentSlot) equipmentSlot))));
            this.applyLabelPrimary("effects", KotlinStringUtils.joinToString(player.getActiveEffects(), " ", ((kotlin.jvm.functions.Function1) mobEffectInstance -> MineshaftCaptureFeature.computeTextAlt((MobEffectInstance) mobEffectInstance))));
            Component currentFooter = TabListManager.INSTANCE.getCurrentFooter();
            if (currentFooter != null) {
                str = NebulaChatLogger.formatText(currentFooter);
                if (str != null) {
                    str = str.replace("\n", " | ");
                    if (str != null) {
                        break label18;
                    }
                }
            }
            str = "-";
        }
        this.applyLabelPrimary("footer", str);
        this.applyLabelPrimary("date", SkyBlockProfileTracker.INSTANCE.getPENDING_TEXT());
        this.updateStateExtra();
    }

    @Subscribe
    public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
        if (bufferedWriter != null) {
            this.updateStateExtra();
        }
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onSend(PacketEvent.Send send) {
        int idx = 0;
        String str = null;
        if (bufferedWriter != null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                Packet packet = send.getPacket();
                String text;
                switch ((Object) (packet)) {
                   case ServerboundAttackPacket _ -> {
      text = "attack " + this.resolveLabelForCount(((ServerboundAttackPacket) packet).entityId()) + " held=" + this.resolveEmpty(player2.getMainHandItem());
                   }
                   case ServerboundInteractPacket _ -> {
      String text2 = this.resolveLabelForCount(((ServerboundInteractPacket) packet).entityId());
      InteractionHand interactionHand = ((ServerboundInteractPacket) packet).hand();
      String text3 = this.resolveEmpty(player2.getMainHandItem());
      String text4 = "%.1f";
      Object[] objs = new Object[] { player2.getYRot() };
      String formatted = String.format(text4, objs);
      text4 = "%.1f";
      objs = new Object[] { player2.getXRot() };
      String formatted2 = String.format(text4, objs);
      boolean flag = player2.onGround();
      String text5 = this.resolveLabelForVecPrimary(player2.position());
      boolean isShiftKeyDown = player2.isShiftKeyDown();
      boolean matched = flag;
      String text6 = formatted2;
      String text7 = formatted;
      String text8 = text3;
      InteractionHand interactionHand2 = interactionHand;
      String text9 = text2;
      text = "interact " + text9 + " hand=" + interactionHand2 + " held=" + text8 + " yaw=" + text7 + " pitch=" + text6 + " ground=" + matched + " sneak=" + isShiftKeyDown + " pos=" + text5;
                   }
                   case ServerboundUseItemPacket _ -> {
      InteractionHand hand = ((ServerboundUseItemPacket) packet).getHand();
      String text10 = this.resolveEmpty(player2.getItemInHand(((ServerboundUseItemPacket) packet).getHand()));
      String text11 = "%.1f";
      Object[] objs2 = new Object[] { player2.getYRot() };
      String formatted3 = String.format(text11, objs2);
      text11 = "%.1f";
      objs2 = new Object[] { player2.getXRot() };
      String formatted4 = String.format(text11, objs2);
      String text12 = this.resolveLabelForVecPrimary(player2.position());
      boolean matched2 = player2.onGround();
      String text13 = formatted4;
      String text14 = formatted3;
      String text15 = text10;
      InteractionHand interactionHand3 = hand;
      text = "use " + interactionHand3 + " held=" + text15 + " yaw=" + text14 + " pitch=" + text13 + " ground=" + matched2 + " pos=" + text12;
                   }
                   case ServerboundUseItemOnPacket _ -> {
      String text16 = this.resolveLabelForBlockPos(((ServerboundUseItemOnPacket) packet).getHitResult().getBlockPos());
      Direction direction = ((ServerboundUseItemOnPacket) packet).getHitResult().getDirection();
      String text17 = this.resolveEmpty(player2.getItemInHand(((ServerboundUseItemOnPacket) packet).getHand()));
      Direction direction2 = direction;
      String text18 = text16;
      text = "useOn " + text18 + " face=" + direction2 + " held=" + text17;
                   }
                   case ServerboundSetCarriedItemPacket _ -> {
      text = "slot " + ((ServerboundSetCarriedItemPacket) packet).getSlot() + " item=" + this.resolveEmpty(player2.getInventory().getItem(((ServerboundSetCarriedItemPacket) packet).getSlot()));
                   }
                   case ServerboundPlayerActionPacket _ -> {
      Action action = ((ServerboundPlayerActionPacket) packet).getAction();
      String text19 = this.resolveLabelForBlockPos(((ServerboundPlayerActionPacket) packet).getPos());
      Direction direction3 = ((ServerboundPlayerActionPacket) packet).getDirection();
      String text20 = text19;
      Action action2 = action;
      text = "action " + action2 + " pos=" + text20 + " face=" + direction3;
                   }
                   case ServerboundContainerClickPacket _ -> {
      ItemStack stack;
      short mask;
      byte sizeDp;
      ContainerInput containerInput;
      label49: {
                            idx = ((ServerboundContainerClickPacket) packet).containerId();
                            mask = ((ServerboundContainerClickPacket) packet).slotNum();
                            sizeDp = ((ServerboundContainerClickPacket) packet).buttonNum();
                            containerInput = ((ServerboundContainerClickPacket) packet).containerInput();
                            Slot orNull = (Slot) CollectionsKt.getOrNull(player2.containerMenu.slots, ((ServerboundContainerClickPacket) packet).slotNum());
                            if (orNull != null) {
                                stack = orNull.getItem();
                                if (stack != null) {
                                    break label49;
                                }
                            }
                            stack = ItemStack.EMPTY;
                        }
      String text21;
      String text22;
      label44: {
                            text22 = this.resolveEmpty(stack);
                            str = this.resolveEmpty(player2.containerMenu.getCarried());
                            Screen screen = MinecraftAccessor.getInstance().gui.screen();
                            if (screen != null) {
                                Component title = screen.getTitle();
                                if (title != null) {
                                    text21 = title.getString();
                                    if (text21 != null) {
                                        break label44;
                                    }
                                }
                            }
                            text21 = "";
                        }
      String text23 = text21;
      String text24 = str;
      String text25 = text22;
      ContainerInput containerInput2 = containerInput;
      byte sizeDp2 = sizeDp;
      short mask2 = mask;
      int index = idx;
      text = "click container " + index + " slot " + mask2 + " button " + sizeDp2 + " " + containerInput2 + " after=" + text25 + " carried=" + text24 + " title='" + text23 + "'";
                   }
                   case ServerboundContainerClosePacket _ -> {
      text = "close container " + ((ServerboundContainerClosePacket) packet).getContainerId();
                   }
                   case ServerboundChatCommandPacket _ -> {
      text = "command /" + ((ServerboundChatCommandPacket) packet).command();
                   }
                   case null, default -> {
      return;
                   }
                }
                String text26 = text;
                this.applyLabel("send", text26 + (send.isCancelled() ? " CANCELLED" : ""));
            }
        }
    }

    public static final Unit onFile(File file, int idx, int offset, int step, int cursor, int count, int limit, List list, short[] shortVals) {
        Object obj;
        try {
            OutputStream gzipOutputStream = new GZIPOutputStream(new FileOutputStream(file));
            short mask = 8192;
            Closeable dataOutputStream = new DataOutputStream(gzipOutputStream instanceof BufferedOutputStream ? (BufferedOutputStream) gzipOutputStream : new BufferedOutputStream(gzipOutputStream, mask));
            Throwable ex = null;
            try {
                DataOutputStream dataOutputStream2 = (DataOutputStream) dataOutputStream;
                dataOutputStream2.writeUTF("NBSHAFT1");
                Integer[] intVals = new Integer[] { idx, offset, step, cursor, count, limit };
                Iterable iterable = CollectionsKt.listOf(intVals);
                for (Object item : iterable) {
                    int index = ((Number) item).intValue();
                    dataOutputStream2.writeInt(index);
                }
                dataOutputStream2.writeInt(list.size());
                Iterable iterable2 = list;
                for (Object item2 : iterable2) {
                    String str = (String) item2;
                    dataOutputStream2.writeUTF(str);
                }
                short[] shortVals2 = shortVals;
                int index2 = 0;
                for (int i = shortVals.length; index2 < i; index2++) {
                    short mask2 = shortVals2[index2];
                    dataOutputStream2.writeShort(mask2);
                }
            } catch (Throwable throwable) {
                ex = throwable;
                throw throwable;
            } finally {
                CloseableKt.closeFinally(dataOutputStream, ex);
            }
            obj = KotlinResultUtils.of(Unit.INSTANCE);
        } catch (Throwable throwable2) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
        }
        Throwable ex2 = KotlinResultUtils.exceptionOrNull(obj);
        if (ex2 != null) {
            obj = ex2;
            INSTANCE.applyLabel("snapshot", "write failed " + obj);
        }
        return Unit.INSTANCE;
    }

    private void updateStateSecondary() {
        Map map = orderedMap;
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            String key = (String) entry.getKey();
            MineshaftCaptureFeature.OrderedSetHolder value = (MineshaftCaptureFeature.OrderedSetHolder) entry.getValue();
            INSTANCE.applyLabel("sound", key + " " + value);
        }
        map = orderedMapPrimary;
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            String key2 = (String) entry2.getKey();
            MineshaftCaptureFeature.OrderedSetHolder value2 = (MineshaftCaptureFeature.OrderedSetHolder) entry2.getValue();
            INSTANCE.applyLabel("particle", key2 + " " + value2);
        }
        orderedMap.clear();
        orderedMapPrimary.clear();
    }

    private void applyPlayerSecondary(Player player) {
        boolean flag = false;
        String str = null;
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level != null) {
            ClientLevel level2;
            BlockPos pos;
            label201: {
                level2 = level;
                pos = player.blockPosition();
                int x = pos.getX();
                if ((-220 <= x) && (x < -84)) {
                    x = pos.getZ();
                    if ((-220 <= x) && (x < -134)) {
                        flag = true;
                        break label201;
                    }
                }
                flag = false;
            }
            boolean matched = flag;
            int idx = matched ? -220 : pos.getX() - 70;
            int index = matched ? -85 : pos.getX() + 70;
            int index2 = matched ? -220 : pos.getZ() - 70;
            int index3 = matched ? -135 : pos.getZ() + 70;
            int index4 = matched ? -10 : pos.getY() - 30;
            int index5 = matched ? 50 : pos.getY() + 30;
            Iterable intRange = new IntRange(idx >> 4, index >> 4);
            Collection list = new ArrayList();
            Iterator it = intRange.iterator();
            while (it.hasNext()) {
                int index6 = ((IntIterator) it).nextInt();
                int index7 = index6;
                Iterable intRange2 = new IntRange(index2 >> 4, index3 >> 4);
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange2, 10));
                Iterator it2 = intRange2.iterator();
                while (it2.hasNext()) {
                    int index8 = ((IntIterator) it2).nextInt();
                    list2.add(TuplesKt.to(index7, index8));
                }
                Iterable iterable = (List) list2;
                CollectionsKt.addAll(list, iterable);
            }
            List list3 = (List) list;
            Iterable iterable2 = list3;
            int index9;
            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                index9 = 0;
            } else {
                int index10 = 0;
                for (Object item : iterable2) {
                    Pair pair = (Pair) item;
                    if (level2.hasChunk(((Number) pair.getFirst()).intValue(), ((Number) pair.getSecond()).intValue())) {
                        if (++index10 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index9 = index10;
            }
            int index11 = index9;
            if (index11 >= list3.size() || timestamp - timestampSecondary >= 400L) {
                enabled = true;
                LinkedHashMap map = new LinkedHashMap();
                HashMap map2 = new HashMap();
                short[] shortVals = new short[(index - idx + 1) * (index5 - index4 + 1) * (index3 - index2 + 1)];
                MutableBlockPos mutableBlockPos = new MutableBlockPos();
                int index12 = 0;
                for (int index13 = idx; index13 <= index; index13++) {
                        for (int index14 = index4; index14 <= index5; index14++) {
                                for (int index15 = index2; index15 <= index3; index15++) {
                                        BlockState blockState = level2.getBlockState(mutableBlockPos.set(index13, index14, index15));
                                        short[] shortVals2 = shortVals;
                                        int index16 = index12++;
                                        Map map3 = map;
                                        Object obj = map3.get(blockState);
                                        Object item4;
                                        if (obj == null) {
                                            int index17 = index16;
                                            Integer count = map.size();
                                            shortVals2 = shortVals;
                                            index16 = index17;
                                            map3.put(blockState, count);
                                            item4 = count;
                                        } else {
                                            item4 = obj;
                                        }
                                        shortVals2[index16] = (short) ((Number) item4).intValue();
                                        map2.merge(BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).getPath(), 1, ((java.util.function.BiFunction) (arg, obj3) -> MineshaftCaptureFeature.resolveIndexForFunction(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj3)));
                                }
                        }
                }
                Regex regex = MATCH_PATTERN;
                String text = (String) CollectionsKt.firstOrNull(TabListStateTracker.INSTANCE.getSecondaryItems());
                if (text == null) {
                    text = "";
                }
                label150: {
                    MatchResult match = KotlinStringUtils.regexFind(regex, text);
                    if (match != null) {
                        List groups = match.getGroupValues();
                        if (groups != null) {
                            str = (String) groups.get(1);
                            if (str != null) {
                                break label150;
                            }
                        }
                    }
                    str = "unknown";
                }
                String text2 = str;
                File file = FilesKt.resolve(this.resolveMineshaftCaptures(), label + "-" + text2 + ".blocks.gz");
                Iterable keys = map.keySet();
                Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(keys, 10));
                for (Object item2 : keys) {
                    BlockState blockState2 = (BlockState) item2;
                    list4.add(blockState2.toString());
                }
                List list5 = (List) list4;
                String name = file.getName();
                String text3 = this.resolveLabelForBlockPos(pos);
                int count2 = list3.size();
                int count3 = list5.size();
                int index18 = count2;
                String text4 = text3;
                String text5 = name;
                this.applyLabel("snapshot", "file=" + text5 + " code=" + text2 + " entry=" + text4 + " box=" + idx + "," + index4 + "," + index2 + ".." + index + "," + index5 + "," + index3 + " chunks=" + index11 + "/" + index18 + " palette=" + count3);
                keys = map2.entrySet();
                keys = CollectionsKt.sortedWith(keys, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Entry cmpEntry = (Entry)_cmpB1;
         Comparable cmpValue = (Integer)cmpEntry.getValue();
         cmpEntry = (Entry)_cmpA1;
         Comparable cmpComparable = cmpValue;
         return ComparisonsKt.compareValues(cmpComparable, (Integer)cmpEntry.getValue());
      }));
                for (Object item3 : keys) {
                    Entry entry = (Entry) item3;
                    INSTANCE.applyLabel("blocks", entry.getValue() + " " + entry.getKey());
                }
                KotlinReflectBridge.ThreadsKt_thread$default(false, true, null, "MineshaftCapture", 0, ((kotlin.jvm.functions.Function0) () -> MineshaftCaptureFeature.onFile(file, idx, index4, index2, index, index5, index3, list5, shortVals)), 21, null);
            }
        }
    }

    @Subscribe
    public final void onSoundPlayEvent(SoundPlayEvent soundPlayEvent) {
        Object player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = ((LocalPlayer) player);
            if (bufferedWriter != null) {
                Vec3 vec = new Vec3(soundPlayEvent.getSound().getX(), soundPlayEvent.getSound().getY(), soundPlayEvent.getSound().getZ());
                if (!(vec.distanceTo(player2.position()) > 32.0)) {
                    Map map = orderedMap;
                    Identifier identifier = soundPlayEvent.getSound().getIdentifier();
                    String str = "%.2f";
                    Object[] objs = new Object[] { soundPlayEvent.getVolume() };
                    String formatted = String.format(str, objs);
                    str = "%.3f";
                    objs = new Object[] { soundPlayEvent.getPitch() };
                    str = identifier + " v=" + formatted + " p=" + String.format(str, objs);
                    Object obj = map.get(str);
                    if (obj == null) {
                        Object orderedSetHolder = new MineshaftCaptureFeature.OrderedSetHolder();
                        map.put(str, ((MineshaftCaptureFeature.OrderedSetHolder) orderedSetHolder));
                        player = ((orderedSetHolder));
                    } else {
                        player = obj;
                    }
                    ((MineshaftCaptureFeature.OrderedSetHolder)(player)).applyVec(vec);
                }
            }
        }
    }

    public static final Unit resolveDebug(String str, String str2) {
        INSTANCE.applyLabel("debug", str + ": " + str2);
        return Unit.INSTANCE;
    }

    private synchronized void updateStateFallback() {
        if (bufferedWriter != null) {
            BufferedWriter bufferedWriter2 = bufferedWriter;
            this.updateStateSecondary();
            this.applyLabel("end", "marks=" + tickCounter);
            bufferedWriter = null;
            if (DebugLogStore.INSTANCE.getComposableContent() == function) {
                DebugLogStore.INSTANCE.setComposableContent(null);
            }
            try {
                Object mineshaftCaptureFeature = this;
                bufferedWriter2.close();
                mineshaftCaptureFeature = KotlinResultUtils.of(Unit.INSTANCE);
            } catch (Throwable throwable) {
                Object obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            cacheMap.clear();
            cacheMapPrimary.clear();
            items = CollectionsKt.emptyList();
            timestampPrimary = -1L;
            NebulaChatLogger.processText("Mineshaft Capture", "Capture saved.");
        }
    }

    private void updateStateExtra() {
        TabListStateTracker.Sidebar nestedState = TabListStateTracker.INSTANCE.getNestedState();
        if (nestedState != null) {
            TabListStateTracker.Sidebar sidebar = nestedState;
            this.applyLabelPrimary("sidebar", NebulaChatLogger.formatText(sidebar.getTitle()) + " || " + KotlinStringUtils.joinToString(sidebar.getLines(), " | ", ((kotlin.jvm.functions.Function1) sidebarLine -> MineshaftCaptureFeature.resolveTextForContext((TabListStateTracker.SidebarLine) sidebarLine))));
        }
    }

    public static final boolean matchesPlayerAlt(Player player, LivingEntity livingEntity) {
        return livingEntity != player && !(livingEntity instanceof ArmorStand) && (double) livingEntity.distanceTo(player) < 96.0;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (bufferedWriter != null) {
            this.applyLabel("world", worldChangeEvent.getWorld() == null ? "disconnected" : "changed");
            timestampPrimary = Math.max(timestampPrimary, timestamp + (long) 1200);
            cacheMap.clear();
            items = CollectionsKt.emptyList();
            this.updateStateSecondary();
            this.updateState();
        }
    }

    public static final CharSequence resolveTextForEntity(Entity entity) {
        return "#" + entity.getId();
    }

    private void applyPlayerFallback(Player player) {
        Sequence sequence = MobHeadTextureUtil.getSequence();
        String str = KotlinReflectBridge.SequencesKt_joinToString$default(SequencesKt.filter(SequencesKt.filter(sequence, MineshaftCaptureFeature.ConsumerCallback.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> MineshaftCaptureFeature.matchesPlayerAlt(player, (LivingEntity) livingEntity))), " | ", null, null, 0, null, ((kotlin.jvm.functions.Function1) livingEntity -> MineshaftCaptureFeature.resolveTextForEntityAlt((LivingEntity) livingEntity)), 30, null);
        if (str.length() > 0) {
            this.applyLabel("mobs", str);
        }
    }


    public static final CharSequence resolveTextForEntityAlt(LivingEntity livingEntity) {
        int id = livingEntity.getId();
        String str = INSTANCE.resolveLabelForVecPrimary(livingEntity.position());
        String text = "%.0f";
        Object[] objs = new Object[] { livingEntity.getHealth() };
        String formatted = String.format(text, objs);
        String text2 = str;
        int idx = id;
        return "#" + idx + " " + text2 + " hp=" + formatted;
    }


    public static final class BufferedWriterTask extends SuspendLambda implements Function1<Object, Object> {

        public int label;

        public final MineshaftCaptureFeature owner;

        public final BufferedWriter bufferedWriter;

        public BufferedWriterTask(MineshaftCaptureFeature owner2, BufferedWriter bufferedWriter2, Continuation continuation) {
            super(1, continuation);
            this.owner = owner2;
            this.bufferedWriter = bufferedWriter2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    MineshaftCaptureFeature owner2 = this.owner;
                    BufferedWriter bufferedWriter2 = this.bufferedWriter;
                    try {
                        bufferedWriter2.close();
                        Object item = KotlinResultUtils.of(Unit.INSTANCE);
                    } catch (Throwable throwable) {
                        Object item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Continuation continuation) {
            return new MineshaftCaptureFeature.BufferedWriterTask(this.owner, this.bufferedWriter, continuation);
        }

        public final Object executeAsync(Continuation continuation) {
            return ((MineshaftCaptureFeature.BufferedWriterTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj) {
            return this.executeAsync((Continuation) obj);
        }
    }

    public static final class EntriesHolder {

        public static final EnumEntries entries = EnumEntriesKt.enumEntries(EquipmentSlot.values());
    }

    public static final class ConsumerCallback implements Function1 {

        public static final MineshaftCaptureFeature.ConsumerCallback INSTANCE = new MineshaftCaptureFeature.ConsumerCallback();

        public final Boolean resolveFlagForPayload(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForPayload(obj);
        }
    }

    public static final class OrderedSetHolder {

        public int tickCounter;

        public final LinkedHashSet orderedSet = new LinkedHashSet();

        public final void applyVec(Vec3 vec) {
            int idx = this.tickCounter++;
            if (this.orderedSet.size() < 6) {
                Collection orderedSet2 = this.orderedSet;
                String str = "%.1f,%.1f,%.1f";
                Object[] objs = new Object[] { vec.x, vec.y, vec.z };
                str = String.format(str, objs);
                orderedSet2.add(str);
            }
        }

        @Override
        public String toString() {
            int tickCounter2 = this.tickCounter;
            String str = KotlinStringUtils.joinToString(this.orderedSet, " ");
            String text = this.tickCounter > this.orderedSet.size() ? " ..." : "";
            String text2 = str;
            int idx = tickCounter2;
            return "x" + idx + " at " + text2 + text;
        }
    }

    public static final class ConsumerCallbackPrimary implements Function1 {

        public static final MineshaftCaptureFeature.ConsumerCallbackPrimary INSTANCE = new MineshaftCaptureFeature.ConsumerCallbackPrimary();

        public final Boolean resolveFlagForPayload(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForPayload(obj);
        }
    }

}
