package zip.nebula.client.feature.failsafes.detector;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
public final class ChatMentionFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final ChatMentionFailsafeFeature INSTANCE = new ChatMentionFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String CHAT_MENTION_LABEL = "Chat Mention";
   public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static final StringListSetting chatMentionOtherKeywordsSetting = FeatureBase.listSettingWithDefaults(
      INSTANCE,
      CollectionsKt.emptyList(),
      "Chat Mention Other Keywords",
      "Other keywords that trigger the failsafe when mentioned in chat",
      0,
      0,
      ((kotlin.jvm.functions.Function0) ChatMentionFailsafeFeature::shouldFailsafeReadySecondary),
      null,
      88,
      null
   );
   public static final ToggleSetting chatMentionPlayerCloseOnlySetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Chat Mention Player Close Only",
      "Only trigger the failsafe if a nearby player mentioned you",
      ((kotlin.jvm.functions.Function0) ChatMentionFailsafeFeature::shouldFailsafeReady),
      null,
      16,
      null
   );

   @Override
   public String getFailsafeName() {
      return CHAT_MENTION_LABEL;
   }




   @Override
   public void triggerFailsafe(Object obj) {
      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 0, obj);
   }



   @Override
   public void resetDetector() {
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return failsafeSetting;
   }












   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(ChatMentionFailsafeFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(ChatMentionFailsafeFeature.class, "chatMentionOtherKeywords", "getChatMentionOtherKeywords()Ljava/util/List;", 0),
         new PropertyReference1Impl(ChatMentionFailsafeFeature.class, "chatMentionPlayerCloseOnly", "getChatMentionPlayerCloseOnly()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean shouldFailsafeReady() {
      return !INSTANCE.getEnabled();
   }

   private List getChatMentionOtherKeywords() {
      return (List)chatMentionOtherKeywordsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean shouldFailsafeReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   private boolean getChatMentionPlayerCloseOnly() {
      return (Boolean)chatMentionPlayerCloseOnlySetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() != null && !MacroLifecycleManager.INSTANCE.getActiveMacro().isPausedOrTravelling() && this.getEnabled()) {
         Object player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = ((LocalPlayer) player);
            String str = StringsKt.trim(
                  NebulaRuntime.parseTextSecondary(
                     (KotlinStdlib.replaceString(receive.getMessage().getString(), " \u127e", "", false, 4)).replace(" \u2692", "")
                  )
               )
               .toString();
            Iterable iterable = MobHeadTextureUtil.resolveItemsForPlayer(player2);
            boolean flag = false;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               String text = (String)item;
               list.add(text.toLowerCase(Locale.ROOT));
            }

            List list2 = (List)list;
            if (str.contains(":")
               && !str.startsWith("[NPC]")
               && !str.startsWith("[FEAR]")
               && !str.startsWith("[Coflnet]")) {
               CharSequence text2 = str;
               String[] strs = new String[]{":"};
               String orNull = (String)CollectionsKt.getOrNull(KotlinStdlib.splitStrings(text2, strs, false, 0, 6), 1);
               if (orNull != null) {
                  String text3 = orNull.toLowerCase(Locale.ROOT);
                  if (text3 != null) {
                     String text4 = text3;
                     Iterable iterable2 = list2;
                     boolean matched;
                     if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                        matched = false;
                     } else {
                        Iterator it = iterable2.iterator();

                        matched = false;
                        while (it.hasNext()) {

                           Object obj = it.next();
                           String text5 = (String)obj;
                           if (text4.contains(text5)) {
                              matched = true;
                              break;
                           }
                        }
                     }

                     flag = matched;
                     Iterable chatMentionOtherKeywords = this.getChatMentionOtherKeywords();
                     boolean matched2;
                     if (chatMentionOtherKeywords instanceof Collection && ((Collection)chatMentionOtherKeywords).isEmpty()) {
                        matched2 = false;
                     } else {
                        Iterator it2 = chatMentionOtherKeywords.iterator();

                        matched2 = false;
                        while (it2.hasNext()) {

                           Object item2 = it2.next();
                           String text6 = (String)item2;
                           if (text4.contains(text6)) {
                              matched2 = true;
                              break;
                           }
                        }
                     }

                     boolean matched3 = matched2;
                     if (!flag && !matched3) {
                        return;
                     }

                     if (this.getChatMentionPlayerCloseOnly()) {
                        Vec3 vec = player2.position();
                        double value = 20.0;
                        AABB bounds = new AABB(
                           vec.x - value - (double)1,
                           vec.y - value - (double)1,
                           vec.z - value - (double)1,
                           vec.x + value + (double)1,
                           vec.y + value + (double)1,
                           vec.z + value + (double)1
                        );
                        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                        Sequence sequence2 = SequencesKt.filter(
                           SequencesKt.filter(sequence, ChatMentionFailsafeFeature.ActionCallback.INSTANCE), new ChatMentionFailsafeFeature.SecondaryActionCallback(vec, value)
                        );
                        Iterator it3 = sequence2.iterator();

                        player = null;
                        while (it3.hasNext()) {

                           Object item3 = it3.next();
                           RemotePlayer remotePlayer = (RemotePlayer)item3;
                           if (str.contains(remotePlayer.getName() + ": ")) {
                              player = item3;
                              break;
                           }
                        }

                        Object remotePlayer2 = (player);
                        if (remotePlayer2 != null) {
                           NebulaChatLogger.processText("Nearby player " + ((RemotePlayer) remotePlayer2).getName() + " mentioned you in the chat!");
                           Pair[] pairs = new Pair[]{
                              TuplesKt.to("mentionedBy", ((RemotePlayer) remotePlayer2).getName().getString()), TuplesKt.to("message", StringsKt.take(str, 256))
                           };
                           INSTANCE.triggerFailsafe(MapsKt.mapOf(pairs));
                        }
                     } else {
                        NebulaChatLogger.processText("Someone mentioned you in the chat!");
                        this.triggerFailsafe(MapsKt.mapOf(TuplesKt.to("message", StringsKt.take(str, 256))));
                     }

                     return;
                  }
               }
            }
         }
      }
   }


   public static final class ActionCallback implements Function1 {
      public static final ChatMentionFailsafeFeature.ActionCallback INSTANCE = new ChatMentionFailsafeFeature.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof RemotePlayer;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }

   public static final class SecondaryActionCallback implements Function1 {
      public final Vec3 position;
      public final double amount;

      public SecondaryActionCallback(Vec3 position2, double amount2) {
         this.position = position2;
         this.amount = amount2;
      }

      public final Boolean computeDistance(Entity entity) {
         return entity.position().distanceTo(this.position) < this.amount;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeDistance((Entity)obj);
      }
   }
}
