package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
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
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class RagnarockFeature implements FeatureBase {

    public static final RagnarockFeature INSTANCE = new RagnarockFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory ragnarockCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Ragnarock", null, 2, null);

    public static final ToggleSetting cancellationSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Ragnarock Cancellation Alert", null, null, null, 28, null);

    public static final ToggleSetting strengthSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Strength Report", null, null, null, 28, null);

    public static final SliderSetting textSizeSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Title Text Size", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) RagnarockFeature::shouldRagnarockReady), null, 324, null);

    public static long TIMESTAMP = -100L;

    public static long timestamp;

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateTimestamp();
    }

    private void updateText(String str) {
        ScreenTitleManager.showTitleDefault(ScreenTitleManager.INSTANCE, this, str, ScreenTitleManager.TitlePosition.ABOVE, 40, this.getTextSize().floatValue(), Color.ORANGE.getRGB(), false, null, 192, null);
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            player.playSound((SoundEvent) SoundEvents.NOTE_BLOCK_PLING.value(), 1.0F, 1.5F);
        }
        NebulaChatLogger.logText("Ragnarock", str + " clientTick=" + timestamp);
    }

    private boolean getStrength() {
        return (Boolean) strengthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }



    private boolean getCancellation() {
        return (Boolean) cancellationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }



    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (this.getCancellation() && new Regex("Ragnarock was cancelled due to (?:being hit|taking damage)!").matches(str)) {
            this.updateText("Ragnarock Cancelled");
        }
    }


    @Override
    public SettingCategory getSettingCategory() {
        return ragnarockCategory;
    }


    public static final boolean shouldRagnarockReady() {
        return !INSTANCE.getCancellation();
    }










    public final void updateTimestamp() {
        ScreenTitleManager.INSTANCE.removeTitle(this);
        TIMESTAMP = -100L;
        timestamp = 0L;
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(RagnarockFeature.class, "cancellation", "getCancellation()Z", 0), new PropertyReference1Impl(RagnarockFeature.class, "strength", "getStrength()Z", 0), new PropertyReference1Impl(RagnarockFeature.class, "textSize", "getTextSize()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    @Subscribe
    private void onPost(PacketProcessEvent.Post post) {
        Double value = null;
        Double value2 = null;
        if (this.getStrength()) {
            Packet packet = post.getPacket();
            if (packet instanceof ClientboundSoundPacket) {
                ClientboundSoundPacket clientboundSoundPacket = (packet instanceof ClientboundSoundPacket ? (ClientboundSoundPacket) packet : null);
                if (Objects.equals(((SoundEvent) clientboundSoundPacket.getSound().value()).location().getPath(), "entity.wolf.death") && !(Math.abs(clientboundSoundPacket.getPitch() - 1.4920635F) < 1.0E-4F)) {
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if (player != null) {
                        ItemStack mainHandItem = player.getMainHandItem();
                        if (mainHandItem != null) {
                            ItemStack stack = mainHandItem;
                            if (Objects.equals(SkyBlockItemUtils.resolveText(stack), "RAGNAROCK_AXE") && ServerTickTracker.INSTANCE.getTotalServerTicks() - TIMESTAMP >= 10L) {
                                Iterator it = SequencesKt.map(CollectionsKt.asSequence(SkyBlockItemUtils.resolveItems(stack)), ((kotlin.jvm.functions.Function1) str -> RagnarockFeature.resolveText((java.lang.String) str))).iterator();
                                value = null;
                                while (it.hasNext()) {
                                    label61: {
                                        String text = (String) it.next();
                                        MatchResult match = KotlinStringUtils.regexFind(new Regex("Strength: \\+([\\d,]+)"), text);
                                        if (match != null) {
                                            List groups = match.getGroupValues();
                                            if (groups != null) {
                                                String text2 = (String) groups.get(1);
                                                if (text2 != null) {
                                                    String text3 = text2.replace(",", "");
                                                    if (text3 != null) {
                                                        value2 = StringsKt.toDoubleOrNull(text3);
                                                        break label61;
                                                    }
                                                }
                                            }
                                        }
                                        value2 = null;
                                    }
                                    Double value3 = value2;
                                    if (value3 != null) {
                                        value = value3;
                                        break;
                                    }
                                }
                                Double value4 = value;
                                if (value4 == null) {
                                    NebulaChatLogger.logText("Ragnarock", "Wolf sound while holding axe, but no Strength lore matched");
                                    return;
                                }
                                TIMESTAMP = ServerTickTracker.INSTANCE.getTotalServerTicks();
                                NebulaChatLogger.processTextSecondary("Ragnarock: gained about " + MathKt.roundToInt(value4 * 1.5) + " strength.");
                                long totalServerTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
                                NebulaChatLogger.logText("Ragnarock", "Observed activation sound baseStrength=" + value4 + " tick=" + totalServerTicks);
                                return;
                            }
                            return;
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        int idx = ((int)(timestamp++));
    }

    private Number getTextSize() {
        return (Number) textSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public static final String resolveText(String str) {
        return NebulaRuntime.parseTextSecondary(str);
    }

}
