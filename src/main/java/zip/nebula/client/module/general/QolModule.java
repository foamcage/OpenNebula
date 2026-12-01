package zip.nebula.client.module.general;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.join.Join;
import java.awt.Color;
import java.net.URI;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.ClickEvent.OpenUrl;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.feature.economy.auction.AuctionListingFeature;
import zip.nebula.client.feature.economy.auction.AuctionListingManager;
import zip.nebula.client.feature.qol.automation.AutoAuctionHouseOpenerFeature;
import zip.nebula.client.feature.qol.misc.AutoChatSwapFeature;
import zip.nebula.client.feature.qol.action.AutoClickerFeature;
import zip.nebula.client.feature.qol.automation.AutoConversationFeature;
import zip.nebula.client.feature.qol.misc.AutoGfsFeature;
import zip.nebula.client.feature.qol.automation.AutoHarpFeature;
import zip.nebula.client.feature.qol.automation.AutoJaxFeature;
import zip.nebula.client.feature.qol.misc.AutoJoinFeature;
import zip.nebula.client.feature.qol.action.ClickBlockerFeature;
import zip.nebula.client.feature.qol.action.DaggerSwapperFeature;
import zip.nebula.client.feature.qol.fairysoul.FairySoulAuraFeature;
import zip.nebula.client.feature.qol.FairySoulMacroFeature;
import zip.nebula.client.feature.qol.automation.GiftHelperFeature;
import zip.nebula.client.feature.qol.action.HyperionNoTpFeature;
import zip.nebula.client.feature.qol.automation.MinionsFeature;
import zip.nebula.client.feature.qol.action.MovementFeature;
import zip.nebula.client.feature.qol.action.MovementQolFeature;
import zip.nebula.client.feature.qol.misc.NickDetectorFeature;
import zip.nebula.client.feature.qol.misc.NoCookieWarningFeature;
import zip.nebula.client.feature.qol.misc.NoCursorResetFeature;
import zip.nebula.client.feature.qol.action.NoPearlInteractFeature;
import zip.nebula.client.feature.qol.automation.NpcFinderFeature;
import zip.nebula.client.feature.qol.misc.ResourcePackSpooferFeature;
import zip.nebula.client.feature.qol.action.SlotClickerFeature;
import zip.nebula.client.feature.qol.misc.SoundSilencerFeature;
import zip.nebula.client.feature.qol.automation.StashPickerFeature;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpFeature;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.skyblock.npc.SkyBlockWikiNpcLookup;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.chat.ClickEvent;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class QolModule extends FeatureModule {
   public static final QolModule INSTANCE = new QolModule();
   public static final String WAND_SPARKLES_LABEL = "wand-sparkles";
   public static List items;
   public static List secondaryItems;
   public static List altItems;
   @Override
   public String getIconName() {
      return WAND_SPARKLES_LABEL;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return items;
   }

   @Override
   public List getMacros() {
      ensureListsInitialized();
      return secondaryItems;
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return altItems;
   }

   public QolModule() {
      super("General", "QoL", "General SkyBlock quality-of-life tweaks and small automations.");
   }


   @Command(
      name = "nebula qol"
   )
   public final static class QolCommand {
      public static final QolModule.QolCommand INSTANCE;

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "pickupstash"
      )
      public final void executePickupstash() {
         StashPickerFeature.INSTANCE.updateActive();
      }



      static {

         INSTANCE = new QolModule.QolCommand();
      }
   }

   @Command(
      name = "nebula findnpc"
   )
   public final static class FindNpcCommand {
      public static final QolModule.FindNpcCommand INSTANCE = new QolModule.FindNpcCommand();

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "stop"
      )
      public final void executeStop() {
         NpcFinderFeature.INSTANCE.updateActiveJob();
      }

      @dev.rollczi.litecommands.annotations.execute.Execute
      public final void setText(@Join("name") String str) {
         NpcFinderFeature.INSTANCE.setNpcFinder(str);
      }
   }

   public final static class ShareConfigLinkHelper {
      public static final QolModule.ShareConfigLinkHelper INSTANCE = new QolModule.ShareConfigLinkHelper();
      public static final CooldownTimer cooldownTimer;

      private void updateType(ChatEvent chatEvent, String str) {
         CharSequence text = str;
         String[] strs = new String[]{"------------------------------Type:", "nbcfg:", "nbroutes:"};
         if (NebulaRuntime.valueWithDefaults(text, strs, false, 2, null)) {
            NebulaChatLogger.processText("Don't paste configs/routes in chat!");
            chatEvent.cancel();
         }

         if (str.startsWith("/wdr")
            || str.startsWith("/report")
            || str.startsWith("/wreport")
            || str.startsWith("/watchdogreport")
            || str.startsWith("/chatreport")) {
            chatEvent.cancel();
         }
      }

      @Subscribe
      public final void onChatSend(ChatEvent.ChatSend chatSend) {
         try {
         String message = chatSend.getMessage();
         this.updateType(chatSend, message);
         if (!chatSend.isCancelled() && StringsKt.contains(message, "macro", true)) {
            CharSequence str = message;
            String[] strs = new String[]{"dont", "don't", " not ", " no "};
            if (!NebulaRuntime.isCharSequence(str, strs, true)
               && !message.startsWith("/")
               && cooldownTimer.hasElapsed(true)) {
               ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
               chatComponentBuilder.setText("Calling out other users for macroing violates Section 7.21 of our Terms of Service and may result in a ban. ");
               chatComponentBuilder.setColor(Color.YELLOW);
               ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
               chatComponentBuilder2.setText("[Terms of Service]");
               chatComponentBuilder2.setColor(Color.CYAN);
               chatComponentBuilder2.setClickEvent(new OpenUrl(new URI("https://nebulaclient.net/legal/terms-of-service")));
               chatComponentBuilder.append(chatComponentBuilder2);
               NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
            }
         }
      
         } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
      }

      @Subscribe
      public final void onSend(ChatEvent.Send send) {
         String message = send.getMessage();
         String str = send.isCommand() ? "/" + message : message;
         this.updateType(send, str);
      }

      static {
         CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.MINUTES));
         cooldownTimer2.rewindByDuration(KotlinStdlib.durationZero());
         cooldownTimer = cooldownTimer2;
      }
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         Object[] objs = new Object[]{
            AutoAuctionHouseOpenerFeature.INSTANCE,
            AuctionListingManager.INSTANCE,
            AutoChatSwapFeature.INSTANCE,
            AutoClickerFeature.INSTANCE,
            ClickBlockerFeature.INSTANCE,
            SlotClickerFeature.INSTANCE,
            AutoConversationFeature.INSTANCE,
            AutoHarpFeature.INSTANCE,
            AutoJaxFeature.INSTANCE,
            AutoJoinFeature.INSTANCE,
            ResourcePackSpooferFeature.INSTANCE,
            MinionsFeature.INSTANCE,
            MovementFeature.INSTANCE,
            MovementQolFeature.INSTANCE,
            NoCursorResetFeature.INSTANCE,
            NoPearlInteractFeature.INSTANCE,
            HyperionNoTpFeature.INSTANCE,
            AutoGfsFeature.INSTANCE,
            FairySoulAuraFeature.INSTANCE,
            GiftHelperFeature.INSTANCE,
            NoCookieWarningFeature.INSTANCE,
            DaggerSwapperFeature.INSTANCE,
            SoundSilencerFeature.INSTANCE,
            StashPickerFeature.INSTANCE,
            QolModule.ShareConfigLinkHelper.INSTANCE,
            NickDetectorFeature.INSTANCE,
            NpcFinderFeature.INSTANCE,
            ZeroPingEtherwarpFeature.INSTANCE
         };
         items = CollectionsKt.listOf(objs);
         MacroBase[] macroBases = new MacroBase[]{AuctionListingFeature.INSTANCE, FairySoulMacroFeature.INSTANCE};
         secondaryItems = CollectionsKt.listOf(macroBases);
         objs = new Object[]{QolModule.QolCommand.INSTANCE, QolModule.FindNpcCommand.INSTANCE};
         altItems = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
