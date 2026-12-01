package zip.nebula.client.feature.qol.automation;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.Custom;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.qol.GalateaUnlockerFeature;
public final class AutoConversationFeature implements FeatureBase {

    public static final AutoConversationFeature INSTANCE = new AutoConversationFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory autoConversationCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Auto Conversation", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Auto Conversation", null, null, null, 28, null);

    public static final List items;

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Subscribe
    private void onPost(PacketProcessEvent.Post post) {
        ClickEvent clickEvent = null;
        Object obj = null;
        Object item3 = null;
        if ((this.getEnabled() || Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), GalateaUnlockerFeature.INSTANCE)) && MinecraftAccessor.getPlayer() != null) {
            Packet packet = post.getPacket();
            Object clientboundSystemChatPacket = packet instanceof ClientboundSystemChatPacket ? packet : null;
            if (packet instanceof ClientboundSystemChatPacket) {
                ClientboundSystemChatPacket clientboundSystemChatPacket2 = ((ClientboundSystemChatPacket) clientboundSystemChatPacket);
                if (!clientboundSystemChatPacket2.overlay()) {
                    Iterable siblings = clientboundSystemChatPacket2.content().getSiblings();
                    Collection list = new ArrayList();
                    for (Object item : siblings) {
                        Component component = (Component) item;
                        ClickEvent clickEvent2 = component.getStyle().getClickEvent();
                        Pair pair;
                        if (clickEvent2 != null) {
                            ClickEvent clickEvent3 = clickEvent2;
                            pair = TuplesKt.to(component, clickEvent3);
                        } else {
                            pair = null;
                        }
                        if (pair != null) {
                            Pair pair2 = pair;
                            list.add(pair2);
                        }
                    }
                    List list2 = (List) list;
                    Iterable iterable = list2;
                    Iterator it = iterable.iterator();
                    clientboundSystemChatPacket = null;
                    while (it.hasNext()) {
                        Object item4 = it.next();
                        Pair pair3 = (Pair) item4;
                        Iterable iterable2 = items;
                        boolean matched;
                        if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                            matched = false;
                        } else {
                            Iterator it2 = iterable2.iterator();
                            matched = false;
                            while (it2.hasNext()) {
                                Object item5 = it2.next();
                                String str = (String) item5;
                                if ((NebulaRuntime.parseTextSecondary(((Component) pair3.getFirst()).getString())).contains(str)) {
                                    matched = true;
                                    break;
                                }
                            }
                        }
                        if (matched) {
                            clientboundSystemChatPacket = item4;
                            break;
                        }
                    }
                    label216: {
                        Object pair4 = (clientboundSystemChatPacket);
                        if (pair4 != null) {
                            ClickEvent second = (ClickEvent) ((Pair) pair4).getSecond();
                            if (second != null) {
                                clickEvent = second;
                                break label216;
                            }
                        }
                        if (!NebulaRuntime.parseTextSecondary(clientboundSystemChatPacket2.content().getString()).startsWith("Select an option:")) {
                            return;
                        }
                        if (list2.size() == 1) {
                            clickEvent = (ClickEvent) ((Pair) list2.get(0)).getSecond();
                        } else {
                            if (list2.size() != 2) {
                                return;
                            }
                            Iterable iterable3 = list2;
                            boolean matched2;
                            if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                                matched2 = false;
                            } else {
                                label225: {
                                    for (Object item2 : iterable3) {
                                        Pair pair5 = (Pair) item2;
                                        TextColor color = ((Component) pair5.getFirst()).getStyle().getColor();
                                        Integer intVal = color != null ? color.getValue() : null;
                                        TextColor textColor = TextColor.fromLegacyFormat(ChatFormatting.GREEN);
                                        if (Objects.equals(intVal, textColor != null ? textColor.getValue() : null)) {
                                            matched2 = true;
                                            break label225;
                                        }
                                    }
                                    matched2 = false;
                                }
                            }
                            if (!matched2) {
                                return;
                            }
                            Iterable iterable4 = list2;
                            boolean matched3;
                            if (iterable4 instanceof Collection && ((Collection) iterable4).isEmpty()) {
                                matched3 = false;
                            } else {
                                Iterator it3 = iterable4.iterator();
                                matched3 = false;
                                while (it3.hasNext()) {
                                        Object item6 = it3.next();
                                        Pair pair6 = (Pair) item6;
                                        TextColor color2 = ((Component) pair6.getFirst()).getStyle().getColor();
                                        Integer intVal2 = color2 != null ? color2.getValue() : null;
                                        TextColor textColor2 = TextColor.fromLegacyFormat(ChatFormatting.RED);
                                        if (!Objects.equals(intVal2, textColor2 != null ? textColor2.getValue() : null)) {
                                            continue;
                                        }
                                        matched3 = true;
                                        break;
                                    }
                            }
                            if (!matched3) {
                                return;
                            }
                            Iterable iterable5 = list2;
                            Iterator it4 = iterable5.iterator();
                            TextColor textColor3;
                            do {
                                if (!it4.hasNext()) {
                                    throw new NoSuchElementException("Collection contains no element matching the predicate.");
                                }
                                obj = it4.next();
                                Pair pair7 = (Pair) obj;
                                TextColor color3 = ((Component) pair7.getFirst()).getStyle().getColor();
                                item3 = color3 != null ? color3.getValue() : null;
                                textColor3 = TextColor.fromLegacyFormat(ChatFormatting.GREEN);
                            } while (!Objects.equals(item3, textColor3 != null ? textColor3.getValue() : null));
                            clickEvent = (ClickEvent) ((Pair) obj).getSecond();
                        }
                    }
                    ClickEvent clickEvent4 = clickEvent;
                    TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> AutoConversationFeature.resolveClickEvent(clickEvent4)));
                }
            }
        }
    }





    public static final Unit resolveClickEvent(ClickEvent clickEvent) {
        if ((INSTANCE.getEnabled() || Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), GalateaUnlockerFeature.INSTANCE)) && MinecraftAccessor.getPlayer() != null) {
            switch ((Object) (clickEvent)) {
               case ClickEvent.RunCommand _ -> {
      NebulaChatLogger.processTextAlt(((RunCommand) clickEvent).command(), true);
               }
               case ClickEvent.Custom _ -> {
      MinecraftAccessor.getPlayer().connection.send(new ServerboundCustomClickActionPacket(((Custom) clickEvent).id(), ((Custom) clickEvent).payload()));
               }
               case null, default -> {}
            }
            return Unit.INSTANCE;
        } else {
            return Unit.INSTANCE;
        }
    }


    @Override
    public SettingCategory getSettingCategory() {
        return autoConversationCategory;
    }











    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(AutoConversationFeature.class, "enabled", "getEnabled()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        String[] strs = new String[] { "It can lead you to lose a lot of items and money.", "Leave the party and report the player.", "Look for signs of your friend getting hacked, and don't click on that website any further." };
        items = CollectionsKt.listOf(strs);
    }

}
