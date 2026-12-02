package zip.nebula.client.feature.debug.capture;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.zip.GZIPOutputStream;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.entity.Display.ItemDisplay;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;


public final class CaptureFormatUtils {

    public static final Regex TEXTURE_HASH_REGEX = new Regex("texture/([0-9a-f]+)");
    private static final int TEXTURE_HASH_PREFIX_LEN = 16;
    private static final int SNAPSHOT_BUFFER_SIZE = 8192;
    private static final int MAX_SAMPLED_POSITIONS = 6;
    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private CaptureFormatUtils() {
    }

    public static String formatBlockPos(BlockPos pos) {
        return pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    public static String formatBlockState(BlockState state) {
        return StringsKt.removePrefix(state.toString(), "Block{minecraft:").replace("}", "");
    }

    public static String formatVec2(Vec3 vec) {
        return String.format("%.2f,%.2f,%.2f", vec.x, vec.y, vec.z);
    }

    public static String formatVec4(Vec3 vec) {
        return String.format("%.4f,%.4f,%.4f", vec.x, vec.y, vec.z);
    }

    public static String formatItemStack(ItemStack stack, boolean includeSkullHash) {
        if (stack.isEmpty()) {
            return "empty";
        }
        CharSequence skyblockId = SkyBlockItemUtils.resolveText(stack);
        String baseName = skyblockId.length() == 0
                ? BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath()
                : skyblockId.toString();
        if (includeSkullHash) {
            String skullHash = extractSkullTextureHash(stack);
            if (skullHash != null) {
                baseName = baseName + "/" + skullHash;
            }
        }
        return stack.getCount() > 1 ? baseName + " x" + stack.getCount() : baseName;
    }

    public static String extractSkullTextureHash(ItemStack stack) {
        ResolvableProfile profile = (ResolvableProfile) stack.get(DataComponents.PROFILE);
        if (profile == null || profile.partialProfile() == null) {
            return null;
        }
        GameProfile gameProfile = profile.partialProfile();
        PropertyMap properties = gameProfile.properties();
        if (properties == null) {
            return null;
        }
        Collection<Property> textures = properties.get("textures");
        Property first = textures != null ? (Property) CollectionsKt.firstOrNull(textures) : null;
        return first != null ? decodeTextureHash(first.value()) : null;
    }

    public static String decodeTextureHash(String encodedValue) {
        if (encodedValue == null) {
            return null;
        }
        String decoded;
        try {
            decoded = new String(Base64.getDecoder().decode(encodedValue), Charsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Invalid base64 texture payload in capture", ex);
            return null;
        }
        MatchResult match = KotlinStringUtils.regexFind(TEXTURE_HASH_REGEX, decoded);
        if (match == null || match.getGroupValues() == null) {
            return null;
        }
        String hash = (String) match.getGroupValues().get(1);
        return hash != null ? StringsKt.take(hash, TEXTURE_HASH_PREFIX_LEN) : null;
    }

    public static List<String> extractFormattedLore(ItemStack stack) {
        ItemLore itemLore = (ItemLore) stack.get(DataComponents.LORE);
        if (itemLore == null || itemLore.lines() == null) {
            return CollectionsKt.emptyList();
        }
        List<Component> rawLines = itemLore.lines();
        List<String> formatted = new ArrayList<>(rawLines.size());
        for (Component line : rawLines) {
            formatted.add(NebulaChatLogger.formatText(line));
        }
        return formatted;
    }

    public static String extractEntityDisplayName(Entity entity) {
        if (entity instanceof TextDisplay textDisplay) {
            return NebulaChatLogger.formatText(textDisplay.getText());
        }
        Component customName = entity.getCustomName();
        if (customName == null) {
            return "";
        }
        String formatted = NebulaChatLogger.formatText(customName);
        return formatted != null ? formatted : "";
    }

    public static String formatEntityById(int entityId) {
        ClientLevel level = MinecraftAccessor.getLevel();
        Entity entity = level != null ? level.getEntity(entityId) : null;
        if (entity == null) {
            return "#" + entityId;
        }
        String typePath = EntityType.getKey(entity.getType()).getPath();
        String cleanName = NebulaRuntime.parseTextSecondary(extractEntityDisplayName(entity));
        return "#" + entityId + " " + typePath + " '" + cleanName + "'";
    }

    public static void appendVehicleAndDisplayDetails(
            StringBuilder sb,
            Entity entity,
            boolean includeSkullOnItemDisplay) {
        Entity vehicle = entity.getVehicle();
        if (vehicle != null) {
            sb.append(" vehicle=#").append(vehicle.getId());
        }
        if (!entity.getPassengers().isEmpty()) {
            String passengers = KotlinStringUtils.joinToString(
                    entity.getPassengers(), ",", (Function1) p -> "#" + ((Entity) p).getId());
            sb.append(" passengers=").append(passengers);
        }
        if (entity instanceof Display.TextDisplay textDisplay) {
            sb.append(" text='").append(NebulaChatLogger.formatText(textDisplay.getText())).append('\'');
        } else if (entity instanceof Display.ItemDisplay itemDisplay) {
            sb.append(" display=").append(formatItemStack(itemDisplay.getItemStack(), includeSkullOnItemDisplay));
        } else if (entity instanceof Display.BlockDisplay blockDisplay) {
            sb.append(" display=").append(blockDisplay.getBlockState());
        }
    }

    public static void appendEquipmentSlots(StringBuilder sb, LivingEntity living, boolean includeSkullHash) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = living.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                sb.append(' ')
                        .append(slot.name().toLowerCase(Locale.ROOT))
                        .append('=')
                        .append(formatItemStack(stack, includeSkullHash));
            }
        }
    }

    public static String formatHitResult(HitResult hitResult, boolean includeSkullHash) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ItemStack held = player != null && player.getMainHandItem() != null
                ? player.getMainHandItem()
                : ItemStack.EMPTY;
        String heldDesc = formatItemStack(held, includeSkullHash);
        if (hitResult instanceof EntityHitResult entityHit) {
            return "entity " + formatEntityById(entityHit.getEntity().getId()) + " held=" + heldDesc;
        }
        return hitResult.getType() + " held=" + heldDesc;
    }

    public static String formatHotbarSummary(Player player, boolean includeSkullHash) {
        StringBuilder sb = new StringBuilder();
        for (int slot = 0; slot <= 8; slot++) {
            if (slot > 0) {
                sb.append(' ');
            }
            sb.append(slot).append('=').append(formatItemStack(player.getInventory().getItem(slot), includeSkullHash));
        }
        return sb.toString();
    }

    public static String formatArmorSummary(Player player, boolean includeSkullHash) {
        List<String> parts = new ArrayList<>(ARMOR_SLOTS.length);
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            parts.add(formatItemStack(player.getItemBySlot(slot), includeSkullHash));
        }
        return KotlinStringUtils.joinToString(parts, " ");
    }

    public static String formatActiveEffects(Player player) {
        return KotlinStringUtils.joinToString(
                player.getActiveEffects(),
                " ",
                (Function1) eff -> {
                    MobEffectInstance inst = (MobEffectInstance) eff;
                    return inst.getEffect().getRegisteredName() + ":" + inst.getAmplifier();
                });
    }

    public static String formatAttributeModifiers(Collection<AttributeModifier> modifiers) {
        return KotlinStringUtils.joinToString(
                modifiers,
                ",",
                (Function1) mod -> {
                    AttributeModifier m = (AttributeModifier) mod;
                    return m.id().getPath() + ":" + m.amount() + ":" + m.operation();
                });
    }

    public static String formatSidebarSummary() {
        TabListStateTracker.Sidebar sidebar = TabListStateTracker.INSTANCE.getNestedState();
        if (sidebar == null) {
            return null;
        }
        String lines = KotlinStringUtils.joinToString(
                sidebar.getLines(),
                " | ",
                (Function1) line -> NebulaChatLogger.formatText(((TabListStateTracker.SidebarLine) line).getName()));
        return NebulaChatLogger.formatText(sidebar.getTitle()) + " || " + lines;
    }

    public static int[] countLoadedChunksInBox(ClientLevel level, int minX, int maxX, int minZ, int maxZ) {
        int totalChunks = 0;
        int loadedChunks = 0;
        for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
                totalChunks++;
                if (level.hasChunk(cx, cz)) {
                    loadedChunks++;
                }
            }
        }
        return new int[]{loadedChunks, totalChunks};
    }

    public static Throwable writeBlockSnapshotGzip(
            File file,
            String magicHeader,
            int[] boundsHeader,
            List<String> palette,
            short[] blockIndices) {
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new GZIPOutputStream(new FileOutputStream(file)), SNAPSHOT_BUFFER_SIZE))) {
            out.writeUTF(magicHeader);
            for (int bound : boundsHeader) {
                out.writeInt(bound);
            }
            out.writeInt(palette.size());
            for (String stateStr : palette) {
                out.writeUTF(stateStr);
            }
            for (short index : blockIndices) {
                out.writeShort(index);
            }
            return null;
        } catch (IOException ex) {
            return ex;
        }
    }

    public static final class OrderedSetHolder {

        public int tickCounter;
        public final LinkedHashSet<String> orderedSet = new LinkedHashSet<>();

        public void applyVec(Vec3 vec) {
            this.tickCounter++;
            if (this.orderedSet.size() < MAX_SAMPLED_POSITIONS) {
                this.orderedSet.add(String.format("%.1f,%.1f,%.1f", vec.x, vec.y, vec.z));
            }
        }

        @Override
        public String toString() {
            String joined = KotlinStringUtils.joinToString(this.orderedSet, " ");
            String suffix = this.tickCounter > this.orderedSet.size() ? " ..." : "";
            return "x" + this.tickCounter + " at " + joined + suffix;
        }
    }

    public static final class CloseWriterHookTask extends SuspendLambda implements Function1<Object, Object> {

        public int label;
        public final BufferedWriter writer;

        public CloseWriterHookTask(BufferedWriter writer, Continuation continuation) {
            super(1, continuation);
            this.writer = writer;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            try {
                this.writer.close();
            } catch (IOException ex) {
                NebulaClient.INSTANCE.getLOGGER().debug("Failed closing capture writer in shutdown hook", ex);
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Continuation continuation) {
            return new CloseWriterHookTask(this.writer, continuation);
        }

        public Object executeAsync(Continuation continuation) {
            return ((CloseWriterHookTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj) {
            return this.executeAsync((Continuation) obj);
        }
    }
}
