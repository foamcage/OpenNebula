package zip.nebula.client.util.text;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Ref.ObjectRef;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.feature.debug.DebugLogStore;
import zip.nebula.client.mixins.duck.ChatComponentAccess;
import zip.nebula.client.ui.font.AnimatedGradientEffect;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import net.minecraft.network.chat.FormattedText;
public final class NebulaChatLogger {

    public static final ChatComponentBuilder chatPrefix = resolveChatPrefix("NebulaClient");


    public static final void processText(String str, String str2) {
        ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        chatComponentBuilder.setText(str + ": ");
        chatComponentBuilder.setColor(ColorUtil.colorFromHash(str));
        ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
        chatComponentBuilder2.setText(resolveText(str2));
        chatComponentBuilder2.setColor(Color.WHITE);
        chatComponentBuilder.append(chatComponentBuilder2);
        processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
    }

    public static final void processText(String str) {
        ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        chatComponentBuilder.setText(resolveText(str));
        chatComponentBuilder.setColor(Color.YELLOW);
        processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
    }


    public static ChatComponentBuilder valueWithDefaults(String str, Color color, Color color2, long longVal, boolean flag, int idx, Object obj) {
        if ((idx & 4) != 0) {
            longVal = 3000L;
        }
        if ((idx & 8) != 0) {
            flag = false;
        }
        return resolveChatPrefix(str, color, color2, longVal, flag);
    }

    public static void valueWithDefaults(String str, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = false;
        }
        processTextAlt(str, flag);
    }

    public static final void logText(String str, String str2) {
        DebugLogStore.INSTANCE.resetDebug(str, str2);
    }

    public static final ChatComponentBuilder resolveChatPrefix(String str, Color color, Color color2, long longVal, boolean flag) {
        Color[] colors = new Color[] { color, color2 };
        return resolveChatPrefix(str, CollectionsKt.listOf(colors), longVal, flag);
    }

    public static final void processTextPrimary(String str) {
        ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        chatComponentBuilder.setText(resolveText(str));
        chatComponentBuilder.setColor(Color.RED);
        processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
    }

    public static final ChatComponentBuilder resolveChatPrefix(String str) {
        ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        chatComponentBuilder.append(valueWithDefaults(str, new Color(16733695), new Color(10552515), 0L, false, 12, null));
        chatComponentBuilder.appendColored(" \u00bb ", new Color(5592575));
        return chatComponentBuilder;
    }

    public static final String formatText(Component component) {
        StringBuilder sb = new StringBuilder();
        ObjectRef objectRef = new ObjectRef();
        component.visit(new FormattedText.StyledContentConsumer() {
         @Override
         public java.util.Optional accept(Style style, java.lang.String str) {
            try {
               return NebulaChatLogger.resolveOptional(objectRef, sb, style, str);
            } catch (Throwable _t) {
               throw KotlinResultUtils.sneakyThrow(_t);
            }
         }
      }, Style.EMPTY);
        if (objectRef.element != null && !((Style) objectRef.element).isEmpty()) {
            sb.append(ChatFormatting.RESET);
        }
        return sb.toString();
    }


    public static final void processTextSecondary(String str) {
        ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        chatComponentBuilder.setText(resolveText(str));
        chatComponentBuilder.setColor(Color.GRAY);
        processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
    }

    public static final void processTextPrimary(String str, String str2) {
        ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        chatComponentBuilder.setText(str + ": ");
        chatComponentBuilder.setColor(ColorUtil.colorFromHash(str));
        ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
        chatComponentBuilder2.setText(resolveText(str2));
        chatComponentBuilder2.setColor(Color.YELLOW);
        chatComponentBuilder.append(chatComponentBuilder2);
        processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
    }

    public static final ChatComponentBuilder resolveChatPrefix(String str, List list, long longVal, boolean flag) {
        ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        int[] idxs = str.codePoints().toArray();
        Iterable iterable = list;
        int idx = 0;
        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        int index = 0;
        for (Object item : iterable) {
            Color color = (Color) item;
            list2.add(color.getRGB() & 16777215);
        }
        Collection collection = (List) list2;
        Object obj;
        if (collection.isEmpty()) {
            idx = 0;
            obj = CollectionsKt.listOf(Integer.valueOf(Color.WHITE.getRGB() & 16777215));
        } else {
            obj = collection;
        }
        List list3 = (List) obj;
        int[] idxs2 = idxs;
        idx = 0;
        for (int i = idxs.length; idx < i; idx++) {
            index = idxs2[idx];
            AnimatedGradientEffect animatedGradientEffect = new AnimatedGradientEffect(list3, idx, idxs.length, longVal, flag);
            char[] chs = Character.toChars(index);
            ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(new String(chs), new Color(animatedGradientEffect.getFallbackColor()), animatedGradientEffect);
            chatComponentBuilder.append(chatComponentBuilder2);
        }
        return chatComponentBuilder;
    }

    public static final void processTextAlternate(String str) {
        processDisplayComponentPrimary(ChatComponentBuilder.buildDefault(chatPrefix, null, 1, null).append(resolveLabelComponent(str)));
    }

    public static final void processTextSecondary(String str, String str2) {
        ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        chatComponentBuilder.setText(str + ": ");
        chatComponentBuilder.setColor(ColorUtil.colorFromHash(str));
        ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
        chatComponentBuilder2.setText(resolveText(str2));
        chatComponentBuilder2.setColor(Color.RED);
        chatComponentBuilder.append(chatComponentBuilder2);
        processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
    }

    public static final String resolveText(String str) {
        return str.replace("&", "\u00a7");
    }

    public static final void processTextFallback(String str) {
        Gui gui = MinecraftAccessor.getInstance().gui;
        ChatComponent chatComponent = gui != null && gui.hud != null ? gui.hud.getChat() : null;
        ChatComponentAccess chatComponentAccess = chatComponent instanceof ChatComponentAccess ? (ChatComponentAccess) chatComponent : null;
        if (chatComponent instanceof ChatComponentAccess) {
            chatComponentAccess.nebula$deleteContains(str);
        }
    }

    public static final void processTextAlternate(String str, String str2) {
        ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        chatComponentBuilder.setText(str + ": ");
        chatComponentBuilder.setColor(ColorUtil.colorFromHash(str));
        ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
        chatComponentBuilder2.setText(resolveText(str2));
        chatComponentBuilder2.setColor(Color.GREEN);
        chatComponentBuilder.append(chatComponentBuilder2);
        processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
    }

    public static final Optional resolveOptional(ObjectRef objectRef, StringBuilder stringBuilder, Style style, String str) {
        if (str.length() == 0) {
            return Optional.empty();
        } else {
            if (!Objects.equals(style, objectRef.element)) {
                boolean flag = !style.isEmpty();
                boolean matched = objectRef.element != null && !((Style) objectRef.element).isEmpty();
                if (matched && (!flag || style.getColor() == null)) {
                    stringBuilder.append(ChatFormatting.RESET);
                }
                if (flag) {
                    Object color = style.getColor();
                    if (color != null) {
                        TextColor textColor = ((TextColor) color);
                        label92: {
                            for (Object item : NebulaChatLogger.Holder.ENTRIES) {
                                ChatFormatting chatFormatting = (ChatFormatting) item;
                                color = TextColor.fromLegacyFormat(chatFormatting);
                                if ((color != null) && (((TextColor) color).getValue() == textColor.getValue())) {
                                    color = item;
                                    break label92;
                                }
                            }
                            color = null;
                        }
                        Object chatFormatting2 = (color);
                        if (chatFormatting2 != null) {
                            stringBuilder.append(chatFormatting2);
                        } else {
                            stringBuilder.append("\u00a7#").append(KotlinReflectBridge.HexExtensionsKt_toHexString$default(textColor.getValue(), null, 1, null)).append("#");
                        }
                    } else {
                        color = null;
                    }
                    if (style.isBold()) {
                        stringBuilder.append(ChatFormatting.BOLD);
                    }
                    if (style.isItalic()) {
                        stringBuilder.append(ChatFormatting.ITALIC);
                    }
                    if (style.isUnderlined()) {
                        stringBuilder.append(ChatFormatting.UNDERLINE);
                    }
                    if (style.isStrikethrough()) {
                        stringBuilder.append(ChatFormatting.STRIKETHROUGH);
                    }
                    if (style.isObfuscated()) {
                        stringBuilder.append(ChatFormatting.OBFUSCATED);
                    }
                }
                objectRef.element = style;
            }
            stringBuilder.append(str);
            return Optional.empty();
        }
    }

    public static final void processTextExtended(String str) {
        processDisplayComponentPrimary(resolveLabelComponent(str));
    }

    public static final void processTextAlt(String str, boolean flag) {
        if (MinecraftAccessor.getPlayer() != null) {
            if (flag) {
                MinecraftAccessor.getInstance().gui.hud.getChat().addRecentChat(str);
            }
            if (str.startsWith("/")) {
                MinecraftAccessor.getPlayer().connection.sendCommand(str.substring(1));
            } else {
                MinecraftAccessor.getPlayer().connection.sendChat(str);
            }
        }
    }

    public static final void processTextInternal(String str) {
        ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        chatComponentBuilder.setText(resolveText(str));
        chatComponentBuilder.setColor(Color.GREEN);
        processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
    }

    public static final List resolveItems(Component component) {
        ArrayList list = new ArrayList();
        component.visit(new FormattedText.StyledContentConsumer() {
         @Override
         public java.util.Optional accept(Style style, java.lang.String str) {
            try {
               return NebulaChatLogger.resolveOptional(list, style, str);
            } catch (Throwable _t) {
               throw KotlinResultUtils.sneakyThrow(_t);
            }
         }
      }, Style.EMPTY);
        return list;
    }

    static {
    }

    public static final void processDisplayComponent(Component component) {
        processDisplayComponentPrimary(ChatComponentBuilder.buildDefault(chatPrefix, null, 1, null).append(component));
    }

    public static final void processDisplayComponentPrimary(Component component) {
        NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> NebulaChatLogger.resetDisplayComponent(component)));
    }

    public static final void logText(String str) {
        DebugLogStore.INSTANCE.applyText(str);
    }

    public static final void processTextDirect(String str) {
        NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> NebulaChatLogger.processTextFallback(str)));
    }

    public static final Optional resolveOptional(ArrayList list, Style style, String str) {
        ClickEvent clickEvent = style.getClickEvent();
        if (clickEvent != null) {
            ClickEvent clickEvent2 = clickEvent;
            list.add(TuplesKt.to(str, clickEvent2));
        }
        return Optional.empty();
    }

    public static final MutableComponent resolveLabelComponent(String str) {
        return Component.literal(resolveText(str));
    }

    public static final void resetDisplayComponent(Component component) {
        Gui gui = MinecraftAccessor.getInstance().gui;
        if (gui != null && gui.hud != null) {
            ChatComponent chat = gui.hud.getChat();
            if (chat != null) {
                chat.addClientSystemMessage(component);
            }
        }
    }

    public static final class Holder {

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(ChatFormatting.values());
    }
}
