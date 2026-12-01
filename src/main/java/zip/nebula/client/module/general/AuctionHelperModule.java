package zip.nebula.client.module.general;

import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.graphics.ColorKt;
import dev.obliqa.ObliqaBootstrapGuard;
import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.permission.Permission;
import io.ktor.client.plugins.websocket.BuildersKt;
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.UtilsKt;
import io.ktor.websocket.CloseReason;
import io.ktor.websocket.Frame;
import io.ktor.websocket.Frame.Text;
import io.ktor.websocket.FrameCommonKt;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.DelayKt;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.JobKt;
import kotlinx.coroutines.channels.ChannelIterator;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.network.chat.MutableComponent;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.auction.AuctionFlip;
import zip.nebula.client.feature.economy.auction.AuctionMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.network.dto.feature.AuctionWebSocketMessage;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AuctionHelperModule extends FeatureModule {
   public static final AuctionHelperModule INSTANCE = new AuctionHelperModule();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String ICON_NAME = "gavel";
   public static final long ACCENT_COLOR = ColorKt.Color(4293441610L);
   public static final Role REQUIRED_ROLE = Role.Alpha;
   public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getConfigManager(), "General", null, 2, null);
   public static final ToggleSetting activeSetting = SettingCategory.invokeWithDefaults(
      generalCategory, false, "Active", null, null, ((kotlin.jvm.functions.Function1) boolVal -> AuctionHelperModule.onActiveSettingChanged(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static volatile boolean connected;
   public static volatile DefaultClientWebSocketSession activeSocketSession;
   public static Job socketJob;
   public static final List FEATURES = CollectionsKt.listOf(AuctionMacroFeature.INSTANCE);
   public static final List COMMANDS = CollectionsKt.listOf(AuctionHelperModule.AuctionReportCommand.INSTANCE);

   public long getACCENT_COLOR() {
      return ACCENT_COLOR;
   }

   public final void sendNovaMessage(String str) {
      DefaultClientWebSocketSession defaultClientWebSocketSession = activeSocketSession;
      if (connected && defaultClientWebSocketSession != null) {
         Json json = NebulaRuntime.getJSON();
         AuctionWebSocketMessage auctionWebSocketMessage = null;
         AuctionHelperModule.AuctionReport auctionReport = null;
         String currentLabel = NebulaClient.INSTANCE.getUserProfile().getCurrentLabel();
         if (currentLabel == null) {
            currentLabel = "";
         }

         auctionReport = new AuctionHelperModule.AuctionReport(str, currentLabel);
         auctionWebSocketMessage = new AuctionWebSocketMessage("report", auctionReport);
         AuctionWebSocketMessage auctionWebSocketMessage2 = auctionWebSocketMessage;
         json.getSerializersModule();
         String text = json.encodeToString(AuctionWebSocketMessage.COMPANION.serializer(AuctionHelperModule.AuctionReport.COMPANION.serializer()), auctionWebSocketMessage2);
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new AuctionHelperModule.ReportFlipCoroutine(defaultClientWebSocketSession, text, str, null));
      } else {
         NebulaChatLogger.processTextPrimary("Nova is not connected.");
      }
   }

   public static final void dispatchIncomingMessage(AuctionHelperModule auctionHelperModule, String str) {
      auctionHelperModule.handleNovaFrame(str);
   }

   public static final void setActiveSocketSession(DefaultClientWebSocketSession defaultClientWebSocketSession) {
      activeSocketSession = defaultClientWebSocketSession;
   }

   @Override
   public Role getRequiredRole() {
      return REQUIRED_ROLE;
   }

   private void handleNovaFrame(String str) {

      Object obj;
      try {
         obj = this;
         Json json = NebulaRuntime.getJSON();
         json.getSerializersModule();
         obj = KotlinResultUtils.of((AuctionWebSocketMessage)json.decodeFromString(AuctionWebSocketMessage.COMPANION.serializer(JsonElement.Companion.serializer()), str));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      AuctionWebSocketMessage auctionWebSocketMessage = (AuctionWebSocketMessage)(KotlinResultUtils.isFailure(obj) ? null : obj);
      if (auctionWebSocketMessage != null) {
         AuctionWebSocketMessage auctionWebSocketMessage2 = auctionWebSocketMessage;
         if (Objects.equals(auctionWebSocketMessage2.getType(), "authenticated")) {
            if (!connected) {
               connected = true;
               this.sendNovaChatNotice("\u00a73Connected!");
            }
         } else if (Objects.equals(auctionWebSocketMessage2.getType(), "flip")) {
            if (!connected) {
               return;
            }

            obj = this;

            Object item;
            try {
               item = (AuctionHelperModule)obj;
               Json json2 = NebulaRuntime.getJSON();
               JsonElement data = (JsonElement)auctionWebSocketMessage2.getData();
               json2.getSerializersModule();
               item = KotlinResultUtils.of((AuctionFlip)json2.decodeFromJsonElement(AuctionFlip.COMPANION.serializer(), data));
            } catch (Throwable throwable2) {
               item = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
            }

            AuctionFlip auctionFlip = (AuctionFlip)(KotlinResultUtils.isFailure(item) ? null : item);
            if (auctionFlip == null) {
               return;
            }

            AuctionFlip auctionFlip2 = auctionFlip;
            AuctionMacroFeature.INSTANCE.handleIncomingFlip(auctionFlip2);
            long val = auctionFlip2.getTarget() - auctionFlip2.getStartingBid();
            MutableComponent mutableComponent = ChatComponentBuilder.buildDefault(NebulaChatLogger.resolveChatPrefix(auctionFlip2.getFinder()), null, 1, null);
            ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
            MutableComponent mutableComponent2 = mutableComponent;
            ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
            chatComponentBuilder2.setText(auctionFlip2.getItemName());
            chatComponentBuilder2.setColor(Color.MAGENTA);
            chatComponentBuilder2.setBold(true);
            chatComponentBuilder2.setClickEvent(new RunCommand("/viewauction " + auctionFlip2.getId()));
            chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Click to open this auction")));
            chatComponentBuilder.append(chatComponentBuilder2);
            chatComponentBuilder.appendText(" ");
            chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
            chatComponentBuilder2.setText("for");
            chatComponentBuilder2.setColor(new Color(148, 186, 186));
            chatComponentBuilder2.setClickEvent(new RunCommand("/viewauction " + auctionFlip2.getId()));
            chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Click to open this auction")));
            chatComponentBuilder.append(chatComponentBuilder2);
            chatComponentBuilder.appendText(" ");
            chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
            chatComponentBuilder2.setText(NebulaRuntime.formatTextExtra(auctionFlip2.getStartingBid()));
            chatComponentBuilder2.setColor(new Color(255, 144, 8));
            chatComponentBuilder2.setBold(true);
            chatComponentBuilder2.setClickEvent(new RunCommand("/viewauction " + auctionFlip2.getId()));
            chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Click to open this auction")));
            chatComponentBuilder.append(chatComponentBuilder2);
            chatComponentBuilder.appendText(" ");
            chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
            chatComponentBuilder2.setText("coins");
            chatComponentBuilder2.setColor(new Color(148, 186, 186));
            chatComponentBuilder2.setClickEvent(new RunCommand("/viewauction " + auctionFlip2.getId()));
            chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Click to open this auction")));
            chatComponentBuilder.append(chatComponentBuilder2);
            chatComponentBuilder.appendText(" ");
            chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
            chatComponentBuilder2.setText("(" + NebulaRuntime.formatTextExtra(val) + " estimated profit)");
            chatComponentBuilder2.setColor(new Color(0, 213, 124));
            chatComponentBuilder2.setClickEvent(new RunCommand("/viewauction " + auctionFlip2.getId()));
            chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Click to open this auction")));
            chatComponentBuilder.append(chatComponentBuilder2);
            chatComponentBuilder.appendText(" ");
            chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
            chatComponentBuilder2.setText("[REPORT]");
            chatComponentBuilder2.setColor(Color.RED);
            chatComponentBuilder2.setBold(true);
            chatComponentBuilder2.setClickEvent(new RunCommand("/nebula auction report " + auctionFlip2.getId()));
            chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Report this flip")));
            chatComponentBuilder.append(chatComponentBuilder2);
            NebulaChatLogger.processDisplayComponentPrimary(mutableComponent2.append(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null)));
         } else if (Objects.equals(auctionWebSocketMessage2.getType(), "text")) {
            obj = this;

            Object item2;
            try {
               item2 = (AuctionHelperModule)obj;
               Json json3 = NebulaRuntime.getJSON();
               JsonElement data2 = (JsonElement)auctionWebSocketMessage2.getData();
               json3.getSerializersModule();
               item2 = KotlinResultUtils.of((String)json3.decodeFromJsonElement(StringSerializer.INSTANCE, data2));
            } catch (Throwable throwable3) {
               item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable3));
            }

            String text = (String)(KotlinResultUtils.isFailure(item2) ? null : item2);
            if (text == null) {
               return;
            }

            String text2 = text;
            this.sendNovaChatNotice(
               StringsKt.removePrefix(
                  text2,
                  "\u001b[0;38;2;255;85;255mN\u001b[0;38;2;224;58;235mo\u001b[0;38;2;192;31;215mv\u001b[0;38;2;161;4;195ma\u001b[0;38;2;85;85;255m \u00bb \u001b[0m"
               )
            );
         }
      }
   }

   @Override
   public void registerFeatures() {
      super.registerFeatures();
      if (this.isAccessible() && this.getActive()) {
         this.connectNovaSocket();
      }
   }

   public final void sendNovaChatNotice(String str) {
      NebulaChatLogger.processDisplayComponentPrimary(ChatComponentBuilder.buildDefault(NebulaChatLogger.resolveChatPrefix("Nova"), null, 1, null).append(str));
   }

   @Override
   public String getIconName() {
      return ICON_NAME;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf96600} ({@code Java_zip_nebula_client_IlIIIIIIIIIIllIIIIlIlllIIIIlIlIlllIIlIIlIIIlIIlIIIIllllIllIlIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIIIIIIIIIIllIIIIlIlllIIIIlIlIlllIIlIIlIIIlIIlIIIIllllIllIlIlll}
    * @jniSymbol {@code IlIIIIlIlIIIIIIIIIlIIIllIIlIllIllIIllllIIIlllIlIlIlIIlIlIIlllIll}
    */
   private final native void connectNovaSocket();

   @Override
   public List getEventListeners() {
      return FEATURES;
   }

   @Override
   public androidx.compose.ui.graphics.Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getACCENT_COLOR());
   }

   @Override
   public void unregisterFeatures() {
      this.disconnectNovaSocket();
      super.unregisterFeatures();
   }

   @Override
   public List getFeatures() {
      return COMMANDS;
   }

   public AuctionHelperModule() {
      super("General", "Auction Helper", "Live auction flips from Nebula's flip finder, with optional auto-buy.");
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(AuctionHelperModule.class, "active", "getActive()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf96600}
    * JNI Export: {@code Java_zip_nebula_client_IlIIIIIIIIIIllIIIIlIlllIIIIlIlIlllIIlIIlIIIlIIlIIIIllllIllIlIlll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IlIIIIIIIIIIllIIIIlIlllIIIIlIlIlllIIlIIlIIIlIIlIIIIllllIllIlIlll}
    */
   private static native void $obliqa();

   private boolean getActive() {
      return (Boolean)activeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private void disconnectNovaSocket() {
      if (socketJob != null) {
         KotlinStdlib.cancelJob(socketJob, null, 1);
      }

      socketJob = null;
      activeSocketSession = null;
      connected = false;
   }

   public static final void setConnected(boolean flag) {
      connected = flag;
   }

   public final void reportAuctionFlip(String str) {
      DefaultClientWebSocketSession defaultClientWebSocketSession = activeSocketSession;
      if (connected && defaultClientWebSocketSession != null) {
         CharSequence text = str;
         String[] strs = new String[]{" "};
         List list = StringsKt.split(text, strs, false, 2);
         String text2 = (String)list.get(0);
         String orNull = (String)CollectionsKt.getOrNull(list, 1);
         Json json = NebulaRuntime.getJSON();
         AuctionWebSocketMessage auctionWebSocketMessage = new AuctionWebSocketMessage(text2, orNull);
         json.getSerializersModule();
         String text3 = json.encodeToString(AuctionWebSocketMessage.COMPANION.serializer(BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE)), auctionWebSocketMessage);
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new AuctionHelperModule.SendPayloadCoroutine(defaultClientWebSocketSession, text3, null));
      } else {
         NebulaChatLogger.processTextPrimary("Nova is not connected.");
      }
   }

   public static final Unit onActiveSettingChanged(boolean flag) {
      if (flag) {
         INSTANCE.connectNovaSocket();
      } else {
         INSTANCE.disconnectNovaSocket();
      }

      return Unit.INSTANCE;
   }

   public static final class NovaSocketLoopCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object spilledToken;
      public Object spilledFlag;
      public int reconnectAttempt;

      public NovaSocketLoopCoroutine(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Object invokeSuspend(Object param1) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         String token = null;
         BooleanRef authFailed = null;
         boolean resumingFromSocket = false;

         switch (this.reconnectAttempt) {
            case 0:
               ResultKt.throwOnFailure(param1);
               break;
            case 1:
               authFailed = (BooleanRef)this.spilledFlag;
               token = (String)this.spilledToken;
               resumingFromSocket = true;
               break;
            case 2:
               ResultKt.throwOnFailure(param1);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         while (resumingFromSocket || JobKt.isActive(this.getContext())) {
            if (!resumingFromSocket) {
               token = NebulaClient.INSTANCE.getSessionStatus();
               if (token == null || StringsKt.isBlank(token)) {
                  AuctionHelperModule.INSTANCE.sendNovaChatNotice("§cNebula session is invalid. Restart Nova to sign in.");
                  break;
               }
               authFailed = new BooleanRef();
            }

            try {
               if (resumingFromSocket) {
                  resumingFromSocket = false;
                  ResultKt.throwOnFailure(param1);
               } else {
                  final String bearerToken = token;
                  this.spilledToken = null;
                  this.spilledFlag = authFailed;
                  this.reconnectAttempt = 1;
                  if (BuildersKt.webSocket(
                        NebulaRuntime.getHTTP_CLIENT(),
                        "ws://23.158.232.8:8090",
                        builder -> AuctionHelperModule.NovaSocketLoopCoroutine.attachBearerAuth(bearerToken, (HttpRequestBuilder)builder),
                        new AuctionHelperModule.NovaSocketLoopCoroutine.NovaMessageHandlerCoroutine(authFailed, null),
                        this
                     )
                     == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }
            } catch (CancellationException ex) {
               AuctionHelperModule.setActiveSocketSession(null);
               AuctionHelperModule.setConnected(false);
               throw ex;
            } catch (Throwable ex) {
               if (!authFailed.element) {
                  AuctionHelperModule.INSTANCE.sendNovaChatNotice("§cNova connection failed :( retrying in 30 seconds");
               }
            } finally {
               AuctionHelperModule.setActiveSocketSession(null);
               AuctionHelperModule.setConnected(false);
            }

            if (authFailed.element) {
               break;
            }

            this.spilledToken = null;
            this.spilledFlag = null;
            this.reconnectAttempt = 2;
            if (DelayKt.delay(30_000L, this) == coroutineSuspended) {
               return coroutineSuspended;
            }
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new AuctionHelperModule.NovaSocketLoopCoroutine(continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((AuctionHelperModule.NovaSocketLoopCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final Unit attachBearerAuth(String str, HttpRequestBuilder httpRequestBuilder) {
         UtilsKt.bearerAuth(httpRequestBuilder, str);
         return Unit.INSTANCE;
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public static final class NovaMessageHandlerCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
         public Object spilledSession;
         public int label;
         public Object receiver;
         public final BooleanRef shouldReconnectRef;

         public NovaMessageHandlerCoroutine(BooleanRef shouldReconnectRef2, Continuation continuation) {
            super(2, continuation);
            this.shouldReconnectRef = shouldReconnectRef2;
         }

         // $VF: Handled exception range with multiple entry points by splitting it
         // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
         // $VF: Irreducible bytecode was duplicated to produce valid code
         // $VF: Could not inline inconsistent finally blocks
         // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
         @Override
         public final Object invokeSuspend(Object obj) {
            Throwable ex;
            Object deferred;
            label483: {
               label463: {
                  DefaultClientWebSocketSession defaultClientWebSocketSession;
                  Object item;
                  label462: {
                     label461: {
                        defaultClientWebSocketSession = (DefaultClientWebSocketSession)this.receiver;
                        item = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                        ChannelIterator channelIterator;
                        switch (this.label) {
                           case 0:
                              ResultKt.throwOnFailure(obj);
                              AuctionHelperModule.setActiveSocketSession(defaultClientWebSocketSession);

                              try {
                                 channelIterator = defaultClientWebSocketSession.getIncoming().iterator();
                                 break;
                              } catch (Throwable throwable) {
                                 deferred = ((throwable));
                                 break label461;
                              }
                           case 1:
                              channelIterator = (ChannelIterator)this.spilledSession;

                              try {
                                 ResultKt.throwOnFailure(obj);
                                 deferred = ((obj));
                              } catch (Throwable throwable2) {
                                 deferred = ((throwable2));
                                 break label461;
                              }

                              try {
                                 if (!(java.lang.Boolean)(deferred)) {
                                    break label462;
                                 }

                                 Frame frame = (Frame)channelIterator.next();
                                 if (frame instanceof Text) {
                                    AuctionHelperModule.dispatchIncomingMessage(AuctionHelperModule.INSTANCE, FrameCommonKt.readText((Text)frame));
                                 }
                                 break;
                              } catch (Throwable throwable3) {
                                 deferred = ((throwable3));
                                 break label461;
                              }
                           case 2:
                              ResultKt.throwOnFailure(obj);
                              deferred = ((obj));
                              break label463;
                           case 3:
                              ex = (Throwable)this.spilledSession;
                              ResultKt.throwOnFailure(obj);
                              deferred = obj;
                              break label483;
                           default:
                              throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }

                        while (true) {
                           try {
                              Continuation continuation = this;
                              this.receiver = defaultClientWebSocketSession;
                              this.spilledSession = channelIterator;
                              this.label = 1;
                              deferred = ((channelIterator.hasNext(continuation)));
                           } catch (Throwable throwable4) {
                              deferred = ((throwable4));
                              break;
                           }

                           if (deferred == item) {
                              return item;
                           }

                           try {
                              if (!(java.lang.Boolean)(deferred)) {
                                 break label462;
                              }

                              Frame frame2 = (Frame)channelIterator.next();
                              if (frame2 instanceof Text) {
                                 AuctionHelperModule.dispatchIncomingMessage(AuctionHelperModule.INSTANCE, FrameCommonKt.readText((Text)frame2));
                              }
                           } catch (Throwable throwable5) {
                              deferred = ((throwable5));
                              break;
                           }
                        }
                     }

                     ex = (Throwable)deferred;
                     AuctionHelperModule.setConnected(false);
                     deferred = defaultClientWebSocketSession.getCloseReason();
                     Continuation continuation2 = this;
                     this.receiver = SpillingKt.nullOutSpilledVariable(defaultClientWebSocketSession);
                     this.spilledSession = ex;
                     this.label = 3;
                     deferred = ((Deferred) deferred).await(continuation2);
                     if (deferred == item) {
                        return item;
                     }
                     break label483;
                  }

                  AuctionHelperModule.setConnected(false);
                  deferred = defaultClientWebSocketSession.getCloseReason();
                  Continuation continuation3 = this;
                  this.receiver = SpillingKt.nullOutSpilledVariable(defaultClientWebSocketSession);
                  this.spilledSession = null;
                  this.label = 2;
                  deferred = ((((Deferred) deferred).await(continuation3)));
                  if (deferred == item) {
                     return item;
                  }
               }

               Integer intVal = (io.ktor.websocket.CloseReason)(deferred) != null ? Integer.valueOf(((io.ktor.websocket.CloseReason)(deferred)).getCode()) : null;
               short mask = 4401;
               if (intVal != null && intVal == mask) {
                  this.shouldReconnectRef.element = true;
                  AuctionHelperModule.INSTANCE.sendNovaChatNotice("\u00a7cNebula session is invalid. Restart Nova to sign in.");
               } else {
                  mask = 4403;
                  if (intVal == null || intVal != mask) {
                     mask = 1013;
                     if (intVal != null && intVal == mask) {
                        AuctionHelperModule.INSTANCE.sendNovaChatNotice("\u00a7cNebula verification is temporarily unavailable. Retrying in 30 seconds.");
                     }
                  } else if (AuctionHelperModule.INSTANCE.getRequiredRole() == Role.Alpha) {
                     this.shouldReconnectRef.element = true;
                     AuctionHelperModule.INSTANCE.sendNovaChatNotice("\u00a7cNova requires an active Nebula account with Dev access or above.");
                  }
               }

               return Unit.INSTANCE;
            }

            Integer intVal2 = (io.ktor.websocket.CloseReason)(deferred) != null ? Integer.valueOf(((io.ktor.websocket.CloseReason)(deferred)).getCode()) : null;
            short mask2 = 4401;
            if (intVal2 != null && intVal2 == mask2) {
               this.shouldReconnectRef.element = true;
               AuctionHelperModule.INSTANCE.sendNovaChatNotice("\u00a7cNebula session is invalid. Restart Nova to sign in.");
            } else {
               mask2 = 4403;
               if (intVal2 == null || intVal2 != mask2) {
                  mask2 = 1013;
                  if (intVal2 != null && intVal2 == mask2) {
                     AuctionHelperModule.INSTANCE.sendNovaChatNotice("\u00a7cNebula verification is temporarily unavailable. Retrying in 30 seconds.");
                  }
               } else if (AuctionHelperModule.INSTANCE.getRequiredRole() == Role.Alpha) {
                  this.shouldReconnectRef.element = true;
                  AuctionHelperModule.INSTANCE.sendNovaChatNotice("\u00a7cNova requires an active Nebula account with Dev access or above.");
               }
            }

            throw KotlinResultUtils.sneakyThrow(ex);
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            AuctionHelperModule.NovaSocketLoopCoroutine.NovaMessageHandlerCoroutine novaMessageHandlerCoroutine = new AuctionHelperModule.NovaSocketLoopCoroutine.NovaMessageHandlerCoroutine(this.shouldReconnectRef, continuation);
            novaMessageHandlerCoroutine.receiver = obj;
            return novaMessageHandlerCoroutine;
         }

         public final Object invokeCoroutine(DefaultClientWebSocketSession defaultClientWebSocketSession, Continuation continuation) {
            return ((AuctionHelperModule.NovaSocketLoopCoroutine.NovaMessageHandlerCoroutine)this.create(defaultClientWebSocketSession, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((DefaultClientWebSocketSession)obj, (Continuation)obj2);
         }
      }
   }

   public static final class ReportFlipCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object spilledState;
      public int label;
      public Object receiver;
      public final DefaultClientWebSocketSession session;
      public final String auctionId;
      public final String payloadJson;

      public ReportFlipCoroutine(DefaultClientWebSocketSession session2, String auctionId2, String payloadJson2, Continuation continuation) {
         super(2, continuation);
         this.session = session2;
         this.auctionId = auctionId2;
         this.payloadJson = payloadJson2;
      }

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      @Override
      public final Object invokeSuspend(Object obj) {
         Object item;
         label42: {
            Throwable ex;
            label41: {
               CoroutineScope receiver2 = (CoroutineScope)this.receiver;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     CoroutineScope scope = receiver2;
                     DefaultClientWebSocketSession session2 = this.session;
                     String auctionId2 = this.auctionId;

                     try {
                        Frame text = new Text(auctionId2);
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.spilledState = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        ex = (Throwable)session2.send(text, this);
                     } catch (Throwable throwable) {
                        ex = throwable;
                        break label41;
                     }

                     if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     boolean flag = false;
                     item = (CoroutineScope)this.spilledState;

                     try {
                        ResultKt.throwOnFailure(obj);
                        break;
                     } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label41;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  item = KotlinResultUtils.of(Unit.INSTANCE);
                  break label42;
               } catch (Throwable throwable3) {
                  ex = throwable3;
               }
            }

            Throwable ex2 = ex;
            item = KotlinResultUtils.of(ResultKt.createFailure(ex2));
         }

         String payloadJson2 = this.payloadJson;
         Throwable ex3 = KotlinResultUtils.exceptionOrNull(item);
         if (ex3 != null) {
            Throwable ex4 = ex3;
            NebulaClient.INSTANCE.getLOGGER().warn("Could not report auction " + payloadJson2 + " to Nova", ex4);
            NebulaChatLogger.processTextPrimary("Could not report the flip to Nova.");
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         AuctionHelperModule.ReportFlipCoroutine reportFlipCoroutine = new AuctionHelperModule.ReportFlipCoroutine(this.session, this.auctionId, this.payloadJson, continuation);
         reportFlipCoroutine.receiver = obj;
         return reportFlipCoroutine;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((AuctionHelperModule.ReportFlipCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class SendPayloadCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object spilledState;
      public int label;
      public Object receiver;
      public final DefaultClientWebSocketSession session;
      public final String payloadJson;

      public SendPayloadCoroutine(DefaultClientWebSocketSession session2, String payloadJson2, Continuation continuation) {
         super(2, continuation);
         this.session = session2;
         this.payloadJson = payloadJson2;
      }

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      @Override
      public final Object invokeSuspend(Object obj) {
         Object item;
         label42: {
            Throwable ex;
            label41: {
               CoroutineScope receiver2 = (CoroutineScope)this.receiver;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     CoroutineScope scope = receiver2;
                     DefaultClientWebSocketSession session2 = this.session;
                     String payloadJson2 = this.payloadJson;

                     try {
                        Frame text = new Text(payloadJson2);
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.spilledState = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        ex = (Throwable)session2.send(text, this);
                     } catch (Throwable throwable) {
                        ex = throwable;
                        break label41;
                     }

                     if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     boolean flag = false;
                     item = (CoroutineScope)this.spilledState;

                     try {
                        ResultKt.throwOnFailure(obj);
                        break;
                     } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label41;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  item = KotlinResultUtils.of(Unit.INSTANCE);
                  break label42;
               } catch (Throwable throwable3) {
                  ex = throwable3;
               }
            }

            Throwable ex2 = ex;
            item = KotlinResultUtils.of(ResultKt.createFailure(ex2));
         }

         Throwable ex3 = KotlinResultUtils.exceptionOrNull(item);
         if (ex3 != null) {
            Throwable ex4 = ex3;
            NebulaClient.INSTANCE.getLOGGER().warn("Could not sent to Nova", ex4);
            NebulaChatLogger.processTextPrimary("Could not send to Nova.");
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         AuctionHelperModule.SendPayloadCoroutine sendPayloadCoroutine = new AuctionHelperModule.SendPayloadCoroutine(this.session, this.payloadJson, continuation);
         sendPayloadCoroutine.receiver = obj;
         return sendPayloadCoroutine;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((AuctionHelperModule.SendPayloadCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   @Command(
      name = "nebula auction"
   )
   public final static class AuctionReportCommand {
      public static final AuctionHelperModule.AuctionReportCommand INSTANCE = new AuctionHelperModule.AuctionReportCommand();

      @dev.rollczi.litecommands.annotations.execute.Execute
      @Permission({"nebula.alpha"})
      public final void reportAuctionMessage(@Join("message") String str) {
         AuctionHelperModule.INSTANCE.reportAuctionFlip(str);
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "report"
      )
      @Permission({"nebula.alpha"})
      public final void executeReport(@Arg String str) {
         AuctionHelperModule.INSTANCE.sendNovaMessage(str);
      }
   }

   @Serializable
   public final static class AuctionReport {
      public static final AuctionHelperModule.AuctionReport.Companion COMPANION = new AuctionHelperModule.AuctionReport.Companion(null);
      public final String auctionId;
      public final String user;

      public AuctionReport(String auctionId2, String user2) {
         this.auctionId = auctionId2;
         this.user = user2;
      }

      @Override
      public String toString() {
         return "AuctionReport(auctionId=" + this.auctionId + ", user=" + this.user + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.auctionId.hashCode();
         return idx * 31 + this.user.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AuctionHelperModule.AuctionReport)) {
            return false;
         } else {
            AuctionHelperModule.AuctionReport auctionReport = (AuctionHelperModule.AuctionReport)other;
            return (Objects.equals(this.auctionId, auctionReport.auctionId)) && (Objects.equals(this.user, auctionReport.user));
         }
      }

      @JvmStatic
      public static final void writeSelf(AuctionHelperModule.AuctionReport auctionReport, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         compositeEncoder.encodeStringElement(serialDescriptor, 0, auctionReport.auctionId);
         compositeEncoder.encodeStringElement(serialDescriptor, 1, auctionReport.user);
      }

      public AuctionReport(int idx, String auctionId2, String user2, SerializationConstructorMarker serializationMarker) {
         if (3 != (3 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 3, AuctionHelperModule.AuctionReport.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.auctionId = auctionId2;
         this.user = user2;
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer serializer() {
            return AuctionHelperModule.AuctionReport.Serializer.INSTANCE;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final AuctionHelperModule.AuctionReport.Serializer INSTANCE = new AuctionHelperModule.AuctionReport.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, AuctionHelperModule.AuctionReport auctionReport) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            AuctionHelperModule.AuctionReport.writeSelf(auctionReport, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final AuctionHelperModule.AuctionReport deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            String str = null;
            String text = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
               idx |= 1;
               text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
               idx |= 2;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                        idx |= 1;
                        break;
                     case 1:
                        text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                        idx |= 2;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new AuctionHelperModule.AuctionReport(idx, str, text, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (AuctionHelperModule.AuctionReport)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.module.general.AuctionHelperModule$AuctionReport", INSTANCE, 2
            );
            pluginGeneratedSerialDescriptor.addElement("auctionId", false);
            pluginGeneratedSerialDescriptor.addElement("user", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }
   }
}
