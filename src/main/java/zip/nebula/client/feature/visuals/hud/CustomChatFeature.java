package zip.nebula.client.feature.visuals.hud;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.lazy.LazyListItemInfo;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.FloatState;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.LongState;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.scene.ComposeScene;
import androidx.compose.ui.util.MathHelpersKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.Window;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ChatComponent.DisplayMode;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.ARGB;
import org.lwjgl.glfw.GLFW;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.hud.MixinChatComponent;
import zip.nebula.client.mixins.gui.MixinGuiGraphicsExtractor;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.bridge.ComposeSceneCache;
import zip.nebula.client.ui.font.FontRenderStyle;
import zip.nebula.client.ui.hud.overlay.CustomChatOverlayUi;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class CustomChatFeature implements FeatureBase {
   public static final CustomChatFeature INSTANCE = new CustomChatFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory customChatCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Custom Chat", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Custom Chat", "Nebula's chat: a frosted panel, smooth scrolling and Nebula's font.", null, null, 24, null
   );
   public static final DropdownSetting fontDelegate;
   public static final ToggleSetting blurSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Background Blur", "Blurs what's behind the chat.", ((kotlin.jvm.functions.Function0) CustomChatFeature::isInactive), null, 16, null
   );
   public static final SliderSetting backgroundOpacitySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 60, "Background Opacity", "How opaque the chat's background is.", 0, 100, 0, null, ((kotlin.jvm.functions.Function0) CustomChatFeature::isInactivePrimary), null, 352, null
   );
   public static final DropdownSetting filterIndexDelegate;
   public static final MutableState uiState;
   public static final MutableState uiStatePrimary;
   public static final MutableState uiStateSecondary;
   public static final MutableIntState countState;
   public static final MutableState uiStateFallback;
   public static final MutableState uiStateExtra;
   public static final MutableFloatState progressState;
   public static final MutableFloatState progressStatePrimary;
   public static final MutableFloatState progressStateSecondary;
   public static final MutableFloatState progressStateFallback;
   public static final MutableFloatState progressStateExtra;
   public static final MutableFloatState progressStateAux;
   public static final MutableFloatState progressStateNext;
   public static final MutableFloatState progressStateAlt;
   public static final MutableState uiStateAux;
   public static final MutableLongState mutableLongState;
   public static final MutableState uiStateNext;
   public static final MutableState uiStateAlt;
   public static final MutableState uiStateActive;
   public static final MutableFloatState progressStateActive;
   public static float ratio;
   public static final LazyListState lazyListState;
   public static LayoutCoordinates layoutCoords;
   public static LayoutCoordinates layoutCoordsPrimary;
   public static final MutableState uiStateCached;
   public static float ratioPrimary;
   public static boolean ENABLED;
   public static List items;
   public static Line line;
   public static int count;
   public static FontRenderStyle nebulaEnum;
   public static int countPrimary;
   public static float ratioSecondary;
   public static float RATIO;
   public static long timestamp;
   public static float ratioFallback;
   public static float ratioExtra;
   public static float ratioAux;
   public static Float factor;
   public static final Lazy lazyValue;
   public static ChatMessageEntry chatMessageEntry;
   public static long timestampPrimary;
   public static final Function2 function;

   private void setCountState(int idx) {
      MutableIntState intState = countState;
      intState.setIntValue(idx);
   }

   private int getFont() {
      return ((Number)fontDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   @JvmStatic
   public static final Style resolveStyleForDistance(double doubleVal, double doubleVal2) {
      Style style = INSTANCE.resolveStyleForDistancePrimary(doubleVal, doubleVal2);
      if (style != null) {
         Style style2 = style;
         style = style2.getClickEvent() != null || style2.getInsertion() != null ? style2 : null;
      } else {
         style = null;
      }

      return style;
   }

   private void applyTimestamp(long longVal) {
      MutableLongState mutableLongState2 = mutableLongState;
      mutableLongState2.setLongValue(longVal);
   }

   public final float getProgressStateExtra() {
      FloatState floatState = progressStateExtra;
      return floatState.getFloatValue();
   }


   private int getFilterIndex() {
      return ((Number)filterIndexDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
   }

   private void setUiStateNext(boolean flag) {
      MutableState state = uiStateNext;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final boolean isUiStateAlt() {
      State state = uiStateAlt;
      return (Boolean)state.getValue();
   }

   public final float getProgressStatePrimary() {
      FloatState floatState = progressStatePrimary;
      return floatState.getFloatValue();
   }

   private void setProgressStateActive(float floatVal) {
      MutableFloatState floatState = progressStateActive;
      floatState.setFloatValue(floatVal);
   }


   @JvmStatic
   public static final boolean matchesChatComponent(ChatComponent chatComponent, GuiGraphicsExtractor graphics, int idx, DisplayMode displayMode) {
      if (!isReady()) {
         ENABLED = false;
         ratioFallback = 0.0F;
         return false;
      } else {
         float ratioAlt = INSTANCE.getRatioAlt();
         boolean isUiStateFallback = INSTANCE.isUiStateFallback();
         INSTANCE.setUiStateFallback(displayMode.foreground);
         if (!INSTANCE.isUiStateFallback()) {
            factor = null;
         }

         if (isUiStateFallback && !INSTANCE.isUiStateFallback()) {
            INSTANCE.setUiStateActive(false);
            ChatFilterTab.INSTANCE.closeComposeScene();
         }

         ratioFallback = INSTANCE.isUiStateFallback()
            ? Math.min(1.0F, ratioFallback + ratioAlt * (float)1000 / 150.0F)
            : Math.max(0.0F, ratioFallback - ratioAlt * (float)1000 / 120.0F);
         float amount = EasingKt.getFastOutSlowInEasing().transform(ratioFallback);
         boolean flag = INSTANCE.isUiStateFallback() || ratioFallback > 0.0F;
         INSTANCE.applyChatComponent(chatComponent, (ChatChannelTab)ChatChannelTab.getEntries().get(INSTANCE.getFilterIndex()));
         if (INSTANCE.getProgressStateActive() < 1.0F) {
            INSTANCE.setProgressStateActive(Math.min(1.0F, INSTANCE.getProgressStateActive() + ratioAlt * (float)1000 / (float)160));
         }

         float amount2 = (float)idx + MinecraftAccessor.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
         List uiStatePrimary2 = INSTANCE.getUiStatePrimary();
         int index = 0;
         Iterator it = uiStatePrimary2.iterator();

         int index2;
         index2 = -1;
         while (it.hasNext()) {

            Object obj = it.next();
            ChatMessageEntry chatMessageEntry2 = (ChatMessageEntry)obj;
            if (chatMessageEntry2.transformRatio(amount2) <= 0.0F) {
               index2 = index;
               break;
            }

            index++;
         }

         int index3 = index2;
         int index4 = index3 < 0 ? uiStatePrimary2.size() : index3;
         List list = INSTANCE.resolveItemsForDisplayMode(displayMode);
         Options options = MinecraftAccessor.getInstance().options;
         float amount3 = (float)((Number)options.chatScale().get()).doubleValue();
         float amount4 = INSTANCE.transformRatio(amount3, graphics.guiWidth());
         float amount5 = (float)(graphics.guiHeight() - 2);
         float amount6 = (float)2 * amount3;
         boolean matched = (float)2 + amount4 * amount3 + (float)2 <= (float)(graphics.guiWidth() / 2 - 119);
         float amount7 = matched ? amount5 - (float)12 - (float)2 * amount6 : (float)(graphics.guiHeight() - 40);
         float amount8 = MathHelpersKt.lerp(amount7, amount5, amount);
         ratioExtra = amount8 - amount6 * amount;
         ratioAux = amount;
         if (!flag && index4 == 0 && list.isEmpty()) {
            ENABLED = false;
            return true;
         } else {
            ChatLook chatLook = INSTANCE.resolveChatLookForRatio(amount3);
            ratioPrimary = (float)MinecraftAccessor.getInstance().getWindow().getGuiScale() * amount3;
            float amount9 = amount4 * ratioPrimary;
            if (chatLook.getFont() != nebulaEnum || chatLook.getLineHeight() != countPrimary || amount9 != ratioSecondary) {
               nebulaEnum = chatLook.getFont();
               countPrimary = chatLook.getLineHeight();
               ratioSecondary = amount9;

               for (ChatMessageEntry chatMessageEntry3 : ((Iterable<ChatMessageEntry>)(items))) {
                  chatMessageEntry3.setCountPrimary(0);
               }
            }

            float amount10 = (float)ChatComponent.getHeight(((Number)options.chatHeightUnfocused().get()).doubleValue()) / amount3 + (float)4;
            float amount11 = !list.isEmpty() ? 1.0F : INSTANCE.resolveRatioForCount(index4, amount2);
            INSTANCE.setUiState(chatLook);
            INSTANCE.setUiStateExtra(flag);
            INSTANCE.setProgressState(amount);
            INSTANCE.setCountState(flag ? uiStatePrimary2.size() : index4);
            INSTANCE.setUiStateAux(list);
            INSTANCE.setProgressStateSecondary(amount2);
            INSTANCE.applyTimestamp(System.currentTimeMillis());
            INSTANCE.setProgressStateFallback(MathHelpersKt.lerp(amount11, 1.0F, amount));
            INSTANCE.setProgressStateExtra(amount4);
            INSTANCE.setProgressStateAux(flag ? (float)ChatComponent.getHeight(((Number)options.chatHeightFocused().get()).doubleValue()) / amount3 + (float)4 : amount10);
            INSTANCE.setProgressStateNext(flag ? 2.0F : (float)2 * amount11);
            INSTANCE.setProgressStatePrimary(INSTANCE.resolveRatioForCount(index4, amount2, amount11, amount10 * ratioPrimary));
            INSTANCE.setProgressStateAlt((float)12 / amount3);
            INSTANCE.applyRatio(ratioAlt);
            if (lazyListState.getFirstVisibleItemIndex() == 0 && lazyListState.getFirstVisibleItemScrollOffset() == 0) {
               INSTANCE.setUiStateNext(false);
            }

            Window window = MinecraftAccessor.getInstance().getWindow();
            double scaledXPos = MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(window);
            double scaledYPos = MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(window);
            if (factor != null) {
               if (GLFW.glfwGetMouseButton(window.handle(), 0) == 1) {
                  INSTANCE.applyDistance(scaledYPos);
               } else {
                  INSTANCE.updateStatePrimary();
               }
            }

            INSTANCE.setUiStateAlt(INSTANCE.isUiStateFallback() && (factor != null || INSTANCE.canHandleDistance(scaledXPos, scaledYPos)));
            Snapshot.Companion.sendApplyNotifications();
            ComposeGuiBridge.processGuiGraphics(
               graphics,
               INSTANCE,
               2.0F,
               0.0F,
               amount4 * amount3,
               amount8,
               ComposeTextUnitReflectBridge.DensityKt_Density$default(ratioPrimary, 0.0F, 2, null),
               true,
               function
            );
            ENABLED = true;
            if (INSTANCE.isUiStateFallback()) {
               INSTANCE.applyGuiGraphicsExtractor(graphics, scaledXPos, scaledYPos);
            }

            return true;
         }
      }
   }

   @JvmStatic
   public static final boolean matchesCount(int idx) {
      if (!isReady()) {
         return false;
      } else {
         RATIO = RATIO + (float)(idx * INSTANCE.getUiState().getLineHeight()) * ratioPrimary;
         return true;
      }
   }

   @JvmStatic
   public static final void updateState() {
      RATIO = 0.0F;
      INSTANCE.setUiStateNext(false);
      ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(lazyListState, 0, 0, 2, null);
   }

   @JvmStatic
   public static final boolean matchesEditBox(EditBox editBox) {
      if (!isReady()) {
         return false;
      } else {
         float amount = (float)((Number)MinecraftAccessor.getInstance().options.chatScale().get()).doubleValue();
         float amount2 = (float)2 + (float)5 * amount;
         float amount3 = (float)2 + (INSTANCE.transformRatio(amount, MinecraftAccessor.getInstance().getWindow().getGuiScaledWidth()) - (float)5) * amount;
         Rect uiStateCached2 = INSTANCE.getUiStateCached();
         float amount4 = uiStateCached2.isEmpty()
            ? amount3
            : Math.min(amount3, (float)2 + uiStateCached2.getLeft() / (float)MinecraftAccessor.getInstance().getWindow().getGuiScale() - (float)2);
         editBox.setX(MathKt.roundToInt(amount2));
         editBox.setWidth(MathKt.roundToInt(amount4 - amount2));
         editBox.setY(MathKt.roundToInt(ratioExtra) - 10);
         editBox.setTextColor(ARGB.color(Math.max(ratioAux, 0.015686275F), -2039584));
         return true;
      }
   }

   @JvmStatic
   public static final boolean isReady() {
      return INSTANCE.getEnabled() && !INSTANCE.hasRequiredRole();
   }



   public final boolean isUiStateActive() {
      State state = uiStateActive;
      return (Boolean)state.getValue();
   }

   private void setProgressStateSecondary(float floatVal) {
      MutableFloatState floatState = progressStateSecondary;
      floatState.setFloatValue(floatVal);
   }

   public final ChatBoundsMetrics computeChatBoundsMetrics(float floatVal) {
      if (!this.isUiStateExtra()) {
         return null;
      } else {
         int idx = 0;
         float amount = 0.0F;

         for (ChatMessageEntry chatMessageEntry2 : ((Iterable<ChatMessageEntry>)(this.getUiStatePrimary()))) {
            if (chatMessageEntry2.getCountPrimary() != 0) {
               idx++;
               amount += (float)chatMessageEntry2.getCountPrimary();
            }
         }

         float amount2 = idx > 0 ? amount / (float)idx : (float)this.getUiState().getLineHeight() * ratioPrimary;
         int firstVisibleItemIndex = lazyListState.getFirstVisibleItemIndex();
         float amount3 = (float)4 * ratioPrimary;
         float firstVisibleItemScrollOffset = (float)lazyListState.getFirstVisibleItemScrollOffset();
         Iterator it = this.getUiStatePrimary().iterator();
         int index = 0;

         while (it.hasNext()) {
            int index2 = index++;
            ChatMessageEntry chatMessageEntry3 = (ChatMessageEntry)it.next();
            float amount4 = chatMessageEntry3.getCountPrimary() > 0 ? (float)chatMessageEntry3.getCountPrimary() : amount2;
            amount3 += amount4;
            if (index2 < firstVisibleItemIndex) {
               firstVisibleItemScrollOffset += amount4;
            }
         }

         long val = ComposeUiReflectBridge.LazyListLayoutInfo_getViewportSize_YbymL2g(lazyListState.getLayoutInfo());
         float amount5 = (float)((int)(val & 4294967295L));
         float amount6 = amount3 - amount5;
         if (!(amount5 <= 0.0F) && !(amount6 < 1.0F)) {
            float amount7 = (float)3 * ratioPrimary;
            float amount8 = floatVal - (float)2 * amount7;
            float amount9 = RangesKt.coerceIn(amount8 * amount5 / amount3, Math.min((float)8 * ratioPrimary, amount8), amount8);
            float amount10 = RangesKt.coerceIn(firstVisibleItemScrollOffset, 0.0F, amount6);
            return new ChatBoundsMetrics(amount7 + (amount8 - amount9) * ((float)1 - amount10 / amount6), amount9, amount8 - amount9, amount10, amount6);
         } else {
            return null;
         }
      }
   }

   public final float getProgressStateAlt() {
      FloatState floatState = progressStateAlt;
      return floatState.getFloatValue();
   }

   private ChatLook resolveChatLookForRatio(float floatVal) {
      Options options = MinecraftAccessor.getInstance().options;
      double value = ((Number)options.chatLineSpacing().get()).doubleValue();
      int idx = (int)((double)MinecraftAccessor.getInstance().font.lineHeight * (value + (double)1));
      boolean flag = this.getFont() == 1;
      return new ChatLook(
         flag ? FontRenderStyle.Minecraft : FontRenderStyle.Nebula,
         this.getBlur(),
         this.getBackgroundOpacity().floatValue() / 100.0F,
         (float)(((Number)options.chatOpacity().get()).doubleValue() * 0.9 + 0.1),
         flag ? idx : idx + 1,
         idx - MathKt.roundToInt((double)8 * (value + (double)1) - (double)4 * value),
         floatVal
      );
   }

   public final float getRatio() {
      return ratio;
   }


   private void applyChatComponent(ChatComponent chatComponent, ChatChannelTab chatChannelTab) {
      List list = ((MixinChatComponent)chatComponent).nebulaClient$getTrimmedMessages();
      Line line2 = (Line)CollectionsKt.firstOrNull(list);
      boolean flag = line2 != line || list.size() != count;
      boolean matched = chatChannelTab != this.getUiStateSecondary();
      if (flag || matched) {
         boolean matched2 = false;
         if (flag) {
            Iterable iterable = list;
            boolean matched3;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched3 = true;
            } else {
               label168: {
                  for (Object item : iterable) {
                     Line line3 = (Line)item;
                     if (line3 == line) {
                        matched3 = false;
                        break label168;
                     }
                  }

                  matched3 = true;
               }
            }

            boolean matched4 = matched3;
            line = line2;
            count = list.size();
            IdentityHashMap identityHashMap = new IdentityHashMap();

            for (ChatMessageEntry chatMessageEntry2 : ((Iterable<ChatMessageEntry>)(items))) {
               identityHashMap.put(chatMessageEntry2.getChatMessage(), chatMessageEntry2);
            }

            ArrayList list2 = new ArrayList();

            for (Line line4 : ((Iterable<GuiMessage.Line>)(list))) {
               if (line4.endOfEntry()) {
                  ChatMessageEntry chatMessageEntry3 = (ChatMessageEntry)identityHashMap.get(line4.parent());
                  ChatMessageEntry chatMessageEntry4 = chatMessageEntry3 == null
                     ? new ChatMessageEntry(line4.parent())
                     : (matched4 ? new ChatMessageEntry(line4.parent(), chatMessageEntry3) : chatMessageEntry3);
                  if (chatMessageEntry3 == null && !matched2) {
                     matched2 = chatChannelTab.canHandleChatMessageEntry(chatMessageEntry4);
                  }

                  list2.add(chatMessageEntry4);
               }
            }

            items = list2;
         }

         List list3;
         if (chatChannelTab == ChatChannelTab.All) {
            list3 = items;
         } else {
            Iterable iterable2 = items;
            Collection list4 = new ArrayList();

            for (Object item2 : iterable2) {
               ChatMessageEntry chatMessageEntry5 = (ChatMessageEntry)item2;
               if (chatChannelTab.canHandleChatMessageEntry(chatMessageEntry5)) {
                  list4.add(item2);
               }
            }

            list3 = (List)list4;
         }

         List list5 = list3;
         boolean matched5 = lazyListState.getFirstVisibleItemIndex() == 0 && lazyListState.getFirstVisibleItemScrollOffset() == 0;
         ChatMessageEntry.COMPANION.applyItems(list5);
         this.setUiStatePrimary(list5);
         this.setUiStateSecondary(chatChannelTab);
         if (matched) {
            LayoutCoordinates layoutCoordinates = layoutCoords;
            float amount;
            if (layoutCoordinates != null && layoutCoordinates.isAttached()) {
               long val = ComposeUiReflectBridge.LayoutCoordinates_getSize_YbymL2g(layoutCoordinates);
               amount = (float)((int)(val & 4294967295L));
            } else {
               amount = 0.0F;
            }

            ratio = amount;
            this.setProgressStateActive(0.0F);
            this.setUiStateNext(false);
            ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(lazyListState, 0, 0, 2, null);
         } else if (matched5) {
            ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(lazyListState, 0, 0, 2, null);
         } else if (matched2) {
            this.setUiStateNext(true);
         }
      }
   }

   public final int getCountState() {
      IntState intState = countState;
      return intState.getIntValue();
   }

   public final void setLayoutCoords(LayoutCoordinates layoutCoordinates) {
      layoutCoords = layoutCoordinates;
   }

   private void applyGuiGraphicsExtractor(GuiGraphicsExtractor graphics, double doubleVal, double doubleVal2) {
      Style style = this.resolveStyleForDistancePrimary(doubleVal, doubleVal2);
      if (style != null) {
         Style style2 = style;
         MixinGuiGraphicsExtractor mixinGuiGraphicsExtractor = (MixinGuiGraphicsExtractor)graphics;
         if (style2.getHoverEvent() != null) {
            mixinGuiGraphicsExtractor.nebulaClient$setHoveredTextStyle(style2);
         }

         if (style2.getClickEvent() != null) {
            mixinGuiGraphicsExtractor.nebulaClient$setClickableTextStyle(style2);
         }
      }
   }

   public final void applyDistance(double doubleVal) {
      if (factor != null) {
         float amount = factor;
         Rect rect = CustomChatOverlayUi.resolveBoundsRect(layoutCoords);
         ChatBoundsMetrics chatBoundsMetrics = this.computeChatBoundsMetrics(rect.getBottom() - rect.getTop());
         if (chatBoundsMetrics != null) {
            ChatBoundsMetrics chatBoundsMetrics2 = chatBoundsMetrics;
            if (!(chatBoundsMetrics2.getRatioSecondary() <= 0.0F)) {
               float amount2 = ((float)1 - (this.resolveRatioForDistance(doubleVal, rect) - amount - (float)3 * ratioPrimary) / chatBoundsMetrics2.getRatioSecondary()) * chatBoundsMetrics2.getRatioExtra();
               RATIO = 0.0F;
               lazyListState.dispatchRawDelta(RangesKt.coerceIn(amount2, 0.0F, chatBoundsMetrics2.getRatioExtra()) - chatBoundsMetrics2.getRatioFallback());
            }
         }
      }
   }

   private void setFilterIndex(int idx) {
      filterIndexDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[4], Integer.valueOf(idx));
   }

   public final ChatChannelTab getUiStateSecondary() {
      State state = uiStateSecondary;
      return (ChatChannelTab)state.getValue();
   }

   public final float getProgressStateSecondary() {
      FloatState floatState = progressStateSecondary;
      return floatState.getFloatValue();
   }

   private void setProgressStateNext(float floatVal) {
      MutableFloatState floatState = progressStateNext;
      floatState.setFloatValue(floatVal);
   }

   public final float getProgressStateActive() {
      FloatState floatState = progressStateActive;
      return floatState.getFloatValue();
   }

   private long resolveTimestampForDistance(double doubleVal, double doubleVal2) {
      int guiScale = MinecraftAccessor.getInstance().getWindow().getGuiScale();
      float amount = (float)((doubleVal - (double)2) * (double)guiScale);
      float amount2 = (float)(doubleVal2 * (double)guiScale);
      long val = (long)Float.floatToRawIntBits(amount);
      long val2 = (long)Float.floatToRawIntBits(amount2);
      return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
   }

   private float transformRatio(float floatVal, int idx) {
      float amount = (float)ChatComponent.getWidth(((Number)MinecraftAccessor.getInstance().options.chatWidth().get()).doubleValue()) / floatVal
         + (float)5
         + (float)9;
      float amount2 = (float)(idx - 4) / floatVal;
      return Math.min(amount, amount2);
   }

   public final ChatLook getUiState() {
      State state = uiState;
      return (ChatLook)state.getValue();
   }

   private void setProgressStatePrimary(float floatVal) {
      MutableFloatState floatState = progressStatePrimary;
      floatState.setFloatValue(floatVal);
   }

   public final float getProgressState() {
      FloatState floatState = progressState;
      return floatState.getFloatValue();
   }

   private Number getBackgroundOpacity() {
      return (Number)backgroundOpacitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final float getProgressStateNext() {
      FloatState floatState = progressStateNext;
      return floatState.getFloatValue();
   }

   public final long getMutableLongState() {
      LongState longState = mutableLongState;
      return longState.getLongValue();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return customChatCategory;
   }

   private void setUiStateActive(boolean flag) {
      MutableState state = uiStateActive;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final LazyListState getLazyListState() {
      return lazyListState;
   }

   public final void setUiStateCached(Rect rect) {
      MutableState state = uiStateCached;
      state.setValue(rect);
   }

   private ChatMessageEntry getChatMessageEntry() {
      Lazy lazy = lazyValue;
      return (ChatMessageEntry)lazy.getValue();
   }

   private float getRatioAlt() {
      long nowNanos = System.nanoTime();
      double value = RangesKt.coerceIn((double)(nowNanos - timestamp) / 1.0E9, 0.0, 0.1);
      timestamp = nowNanos;
      return (float)value;
   }

   private void setUiStateSecondary(ChatChannelTab chatChannelTab) {
      MutableState state = uiStateSecondary;
      state.setValue(chatChannelTab);
   }

   private void setProgressState(float floatVal) {
      MutableFloatState floatState = progressState;
      floatState.setFloatValue(floatVal);
   }

   public final Rect getUiStateCached() {
      State state = uiStateCached;
      return (Rect)state.getValue();
   }

   public final void updateStatePrimary() {
      factor = null;
   }

   private void setUiStateAlt(boolean flag) {
      MutableState state = uiStateAlt;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }


   private void setProgressStateAlt(float floatVal) {
      MutableFloatState floatState = progressStateAlt;
      floatState.setFloatValue(floatVal);
   }

   private ChatMessageEntry computeChatMessageEntry(Component component) {
      return new ChatMessageEntry(new GuiMessage(0, component, null, GuiMessageSource.SYSTEM_CLIENT, null));
   }

   private float resolveRatioForDistance(double doubleVal, Rect rect) {
      long val = this.resolveTimestampForDistance(0.0, doubleVal);
      int idx = (int)(val & 4294967295L);
      return Float.intBitsToFloat(idx) - rect.getTop();
   }

   private void setProgressStateFallback(float floatVal) {
      MutableFloatState floatState = progressStateFallback;
      floatState.setFloatValue(floatVal);
   }

   public final boolean isUiStateNext() {
      State state = uiStateNext;
      return (Boolean)state.getValue();
   }

   public final List getUiStatePrimary() {
      State state = uiStatePrimary;
      return (List)state.getValue();
   }

   public final boolean isUiStateExtra() {
      State state = uiStateExtra;
      return (Boolean)state.getValue();
   }

   private void setUiStateExtra(boolean flag) {
      MutableState state = uiStateExtra;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private List resolveItemsForDisplayMode(DisplayMode displayMode) {
      long val = MinecraftAccessor.getInstance().gui.chatListener().queueSize();
      if (val != timestampPrimary) {
         timestampPrimary = val;
         Style style = MixinChatComponent.nebulaClient$getQueueExpandTextStyle();
         ChatMessageEntry chatMessageEntry2;
         if (val > 0L) {
            Object[] objs = new Object[]{val};
            chatMessageEntry2 = this.computeChatMessageEntry(Component.translatable("chat.queue", objs).setStyle(style));
         } else {
            chatMessageEntry2 = null;
         }

         chatMessageEntry = chatMessageEntry2;
      }

      ChatMessageEntry chatMessageEntry3 = chatMessageEntry;
      List list;
      if (displayMode.showRestrictedPrompt && chatMessageEntry3 != null) {
         ChatMessageEntry[] chatMessageEntrys = new ChatMessageEntry[]{this.getChatMessageEntry(), chatMessageEntry3};
         list = CollectionsKt.listOf(chatMessageEntrys);
      } else {
         list = displayMode.showRestrictedPrompt
            ? CollectionsKt.listOf(this.getChatMessageEntry())
            : (chatMessageEntry3 != null ? CollectionsKt.listOf(chatMessageEntry3) : CollectionsKt.emptyList());
      }

      return list;
   }

   public final void setLayoutCoordsPrimary(LayoutCoordinates layoutCoordinates) {
      layoutCoordsPrimary = layoutCoordinates;
   }

   private float resolveRatioForCount(int idx, float floatVal) {
      float amount = 0.0F;

      for (int i = 0; i < idx; i++) {
         amount = Math.max(amount, ((ChatMessageEntry)this.getUiStatePrimary().get(i)).transformRatio(floatVal, false));
         if (amount >= 1.0F) {
            return 1.0F;
         }
      }

      return amount;
   }

   private float resolveRatioForCount(int idx, float floatVal, float floatVal2, float floatVal3) {
      if (idx == 0) {
         return 0.0F;
      } else {
         float amount = (float)4 * floatVal2 * ratioPrimary;

         for (int i = 0; i < idx; i++) {
            ChatMessageEntry chatMessageEntry2 = (ChatMessageEntry)this.getUiStatePrimary().get(i);
            amount += (float)chatMessageEntry2.getCountPrimary() * chatMessageEntry2.transformRatio(floatVal, false);
            if (amount >= floatVal3) {
               return floatVal3;
            }
         }

         return amount;
      }
   }

   public final boolean canHandleDistance(double doubleVal, double doubleVal2) {
      if (!ENABLED) {
         return false;
      } else {
         Rect rect;
         boolean flag;
         label33: {
            rect = CustomChatOverlayUi.resolveBoundsRect(layoutCoords);
            long val = this.resolveTimestampForDistance(doubleVal, doubleVal2);
            int idx = (int)(val >> 32);
            if (Float.intBitsToFloat(idx) >= rect.getRight() - (float)8 * ratioPrimary) {
               idx = (int)(val >> 32);
               if (Float.intBitsToFloat(idx) < rect.getRight()) {
                  idx = (int)(val & 4294967295L);
                  if (Float.intBitsToFloat(idx) >= rect.getTop()) {
                     idx = (int)(val & 4294967295L);
                     if (Float.intBitsToFloat(idx) < rect.getBottom()) {
                        flag = true;
                        break label33;
                     }
                  }
               }
            }

            flag = false;
         }

         boolean matched = flag;
         if (matched) {
            if (this.computeChatBoundsMetrics(rect.getBottom() - rect.getTop()) != null) {
               return true;
            }
         }

         return false;
      }
   }

   private void setUiStateFallback(boolean flag) {
      MutableState state = uiStateFallback;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   private void setUiState(ChatLook chatLook) {
      MutableState state = uiState;
      state.setValue(chatLook);
   }

   private void applyRatio(float floatVal) {
      if (RATIO != 0.0F) {
         float amount = Math.abs(RATIO) < 1.0F ? RATIO : RATIO * (float)((double)1 - Math.exp(-18.0 * (double)floatVal));
         float amount2 = lazyListState.dispatchRawDelta(amount);
         RATIO = Math.abs(amount2 - amount) > 0.01F ? 0.0F : RATIO - amount;
      }
   }

   private boolean getBlur() {
      return (Boolean)blurSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public final float getProgressStateAux() {
      FloatState floatState = progressStateAux;
      return floatState.getFloatValue();
   }

   private void setProgressStateAux(float floatVal) {
      MutableFloatState floatState = progressStateAux;
      floatState.setFloatValue(floatVal);
   }

   private void setUiStateAux(List list) {
      MutableState state = uiStateAux;
      state.setValue(list);
   }



   public final boolean canHandleDistancePrimary(double doubleVal, double doubleVal2) {
      return ENABLED && this.isUiStateFallback() && (this.isUiStateActive() || this.canHandleDistanceSecondary(doubleVal, doubleVal2));
   }


   public final void applyChatChannelTab(ChatChannelTab chatChannelTab) {
      this.setUiStateActive(false);
      if (this.getFilterIndex() != chatChannelTab.ordinal()) {
         this.setFilterIndex(chatChannelTab.ordinal());
         VisualsModule.INSTANCE.getConfigManager().loadConfig();
      }
   }

   public final void updateStateSecondary() {
      this.setUiStateActive(false);
   }

   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }



   public final ComposeScene getComposeScene() {
      return ComposeSceneCache.INSTANCE.getOrCreateScene(INSTANCE, true, function);
   }



   public final void applyDistancePrimary(double doubleVal) {
      Rect rect = CustomChatOverlayUi.resolveBoundsRect(layoutCoords);
      ChatBoundsMetrics chatBoundsMetrics = this.computeChatBoundsMetrics(rect.getBottom() - rect.getTop());
      if (chatBoundsMetrics != null) {
         ChatBoundsMetrics chatBoundsMetrics2 = chatBoundsMetrics;
         float amount = this.resolveRatioForDistance(doubleVal, rect);
         factor = amount >= chatBoundsMetrics2.getRatio() && amount < chatBoundsMetrics2.getRatio() + chatBoundsMetrics2.getRatioPrimary()
            ? amount - chatBoundsMetrics2.getRatio()
            : chatBoundsMetrics2.getRatioPrimary() / (float)2;
         this.applyDistance(doubleVal);
      }
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getEnabled();
   }

   public final Rect getRect() {
      float amount = (float)2 * this.getUiState().getScale();
      return new Rect((float)2 + amount, 0.0F, (float)2 + this.getProgressStateExtra() * this.getUiState().getScale() - amount, ratioExtra - (float)12 - amount);
   }

   public final void updateStateFallback() {
      this.setUiStateActive(!this.isUiStateActive());
   }


   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getEnabled();
   }


   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CustomChatFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(CustomChatFeature.class, "font", "getFont()I", 0),
         new PropertyReference1Impl(CustomChatFeature.class, "blur", "getBlur()Z", 0),
         new PropertyReference1Impl(CustomChatFeature.class, "backgroundOpacity", "getBackgroundOpacity()Ljava/lang/Number;", 0),
         new MutablePropertyReference1Impl(CustomChatFeature.class, "filterIndex", "getFilterIndex()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Nebula", "Minecraft"};
      fontDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 1, "Font", "Nebula's font, or Minecraft's as vanilla draws it.", strs, ((kotlin.jvm.functions.Function0) CustomChatFeature::isInactiveFallback), null, 32, null
      );
      featureBase = INSTANCE;
      Iterable entries = ChatChannelTab.getEntries();
      String str = "Which messages the chat shows: all of them, or one of Hypixel's channels. The button above the open chat picks it too.";
      String str2 = "Filter";
      byte byteVal = 0;
      FeatureBase featureBase2 = featureBase;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item : entries) {
         ChatChannelTab chatChannelTab = (ChatChannelTab)item;
         list.add(chatChannelTab.getLabel());
      }

      List list2 = (List)list;
      Collection collection = list2;
      filterIndexDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase2, byteVal, str2, str, (String[])collection.toArray(new String[0]), ((kotlin.jvm.functions.Function0) CustomChatFeature::isInactiveSecondary), null, 32, null
      );
      uiState = ComposeStateUtils.mutableStateOf(new ChatLook(FontRenderStyle.Nebula, true, 0.55F, 1.0F, 9, 1, 1.0F));
      uiStatePrimary = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
      uiStateSecondary = ComposeStateUtils.mutableStateOf(ChatChannelTab.All);
      countState = SnapshotIntStateKt.mutableIntStateOf(0);
      uiStateFallback = ComposeStateUtils.mutableStateOf(false);
      uiStateExtra = ComposeStateUtils.mutableStateOf(false);
      progressState = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
      progressStatePrimary = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
      progressStateSecondary = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
      progressStateFallback = PrimitiveSnapshotStateKt.mutableFloatStateOf(1.0F);
      progressStateExtra = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
      progressStateAux = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
      progressStateNext = PrimitiveSnapshotStateKt.mutableFloatStateOf(2.0F);
      progressStateAlt = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
      uiStateAux = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
      mutableLongState = SnapshotLongStateKt.mutableLongStateOf(0L);
      uiStateNext = ComposeStateUtils.mutableStateOf(false);
      uiStateAlt = ComposeStateUtils.mutableStateOf(false);
      uiStateActive = ComposeStateUtils.mutableStateOf(false);
      progressStateActive = PrimitiveSnapshotStateKt.mutableFloatStateOf(1.0F);
      lazyListState = KotlinReflectBridge.newSynthetic(LazyListState.class, "(IIILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, 0, 3, null);
      uiStateCached = ComposeStateUtils.mutableStateOf(Rect.Companion.getZero());
      ratioPrimary = 1.0F;
      items = CollectionsKt.emptyList();
      count = -1;
      lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) CustomChatFeature::getChatMessageEntryPrimary));
      function = CustomChatFeature.CustomChatComposables.INSTANCE.getFunctionPrimary();
   }

   public final List getUiStateAux() {
      State state = uiStateAux;
      return (List)state.getValue();
   }

   private void setUiStatePrimary(List list) {
      MutableState state = uiStatePrimary;
      state.setValue(list);
   }

   public final boolean canHandleDistanceSecondary(double doubleVal, double doubleVal2) {
      if (ENABLED && this.isUiStateFallback()) {
         long val = this.resolveTimestampForDistance(doubleVal, doubleVal2);
         return ComposeUnits.rectContains(this.getUiStateCached(), val)
            || this.isUiStateActive() && ComposeUnits.rectContains(CustomChatOverlayUi.resolveBoundsRect(layoutCoordsPrimary), val);
      } else {
         return false;
      }
   }

   private void setProgressStateExtra(float floatVal) {
      MutableFloatState floatState = progressStateExtra;
      floatState.setFloatValue(floatVal);
   }

   public static final ChatMessageEntry getChatMessageEntryPrimary() {
      return INSTANCE.computeChatMessageEntry(MixinChatComponent.nebulaClient$getRestrictedChatMessage());
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEnabled();
   }

   public final boolean isUiStateFallback() {
      State state = uiStateFallback;
      return (Boolean)state.getValue();
   }

   public final float getProgressStateFallback() {
      FloatState floatState = progressStateFallback;
      return floatState.getFloatValue();
   }

   private Style resolveStyleForDistancePrimary(double doubleVal, double doubleVal2) {
      if (ENABLED && this.isUiStateFallback() && factor == null && !this.isUiStateActive()) {
         if (!this.canHandleDistance(doubleVal, doubleVal2) && !this.canHandleDistanceSecondary(doubleVal, doubleVal2) && !ChatSuggestionsBridge.INSTANCE.canHandleDistance(doubleVal, doubleVal2)) {
            long val = this.resolveTimestampForDistance(doubleVal, doubleVal2);
            boolean flag = this.getUiState().getFont() == FontRenderStyle.Minecraft;

            for (ChatMessageEntry chatMessageEntry2 : ((Iterable<ChatMessageEntry>)(this.getUiStateAux()))) {
               Style style = chatMessageEntry2.resolveStyleForTimestamp(val, flag, this.getUiState().getLineHeight(), ratioPrimary);
               if (style != null) {
                  return style;
               }
            }

            if (!ComposeUnits.rectContains(CustomChatOverlayUi.resolveBoundsRect(layoutCoords), val)) {
               return null;
            } else {
               for (LazyListItemInfo lazyListItemInfo : lazyListState.getLayoutInfo().getVisibleItemsInfo()) {
                  ChatMessageEntry orNull = (ChatMessageEntry)CollectionsKt.getOrNull(this.getUiStatePrimary(), lazyListItemInfo.getIndex());
                  if (orNull != null) {
                     Style style2 = orNull.resolveStyleForTimestamp(val, flag, this.getUiState().getLineHeight(), ratioPrimary);
                     if (style2 != null) {
                        return style2;
                     }
                  }
               }

               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }


   public final static class CustomChatComposables {
      public static final CustomChatFeature.CustomChatComposables INSTANCE = new CustomChatFeature.CustomChatComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(-1066073313, false, ((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatFeature.CustomChatComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 functionPrimary = ComposableLambdaKt.composableLambdaInstance(947365411, false, ((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatFeature.CustomChatComposables.composeContentPrimary((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            CustomChatOverlayUi.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public static final Unit composeContentPrimary(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NebulaTheme.provideTheme(null, null, null, function, composer, 3072, 7);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getFunctionPrimary() {
         return functionPrimary;
      }
   }
}
