package zip.nebula.client.feature.visuals;

import com.github.benmanes.caffeine.cache.Caffeine;
import dev.obliqa.ObliqaBootstrapGuard;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import io.ktor.client.HttpClient;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.UtilsKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import io.ktor.util.reflect.TypeInfo;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.IntRange;
import kotlin.reflect.KType;
import kotlin.reflect.KTypeProjection;
import kotlin.text.MatchGroup;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.DelayKt;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.Entity;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.mixins.duck.ChatComponentAccess;
import zip.nebula.client.mixins.render.MixinDisplay_TextDisplay;
import zip.nebula.client.network.dto.feature.CosmeticDTO;
import zip.nebula.client.network.dto.feature.CosmeticDataDTO;
import zip.nebula.client.network.dto.feature.Nick;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.DynamicTextStyleHelper;
import zip.nebula.client.util.text.LegacyColorTextParser;
import zip.nebula.client.util.text.RichFormattedCharSequence;
import net.minecraft.world.entity.Display;
public final class NickProtectFormatter {
   public static final NickProtectFormatter INSTANCE = new NickProtectFormatter();
   public static final HashMap cacheMap = new HashMap();
   public static volatile Set itemSet = SetsKt.emptySet();
   public static final TextColor textColor = TextColor.fromRgb(11141290);
   public static final HashMap cacheMapPrimary = new HashMap();
   public static final com.github.benmanes.caffeine.cache.Cache cache = Caffeine.newBuilder()
      .expireAfterAccess(1L, TimeUnit.MINUTES)
      .maximumSize(2000L)
      .build();
   public static volatile com.github.benmanes.caffeine.cache.Cache cachePrimary = INSTANCE.getCache();
   public static volatile com.github.benmanes.caffeine.cache.Cache cacheSecondary = INSTANCE.getCache();
   public static volatile boolean enabled;
   public static final AtomicBoolean activeFlag = new AtomicBoolean();
   public static volatile IntOpenHashSet intOpenHashSet = new IntOpenHashSet();
   public static final ThreadLocal threadLocal = ThreadLocal.withInitial(((java.util.function.Supplier) NickProtectFormatter::getIntOpenHashSetHolder));
   public static final Regex MATCH_PATTERN = new Regex(
      "(?<level>(?:\u00a7.)*\\[(?:\u00a7.)*\\d+(?:\u00a7.)*])? ?(?<emblem>(?:\u00a7.)*[^\\w\\s\u00a7\\[\\]])? ?(?<prefix>(?:\u00a7.)*\\[\\w\\w\\w(?:(?:\u00a7.)*\\+{1,2})?(?:\u00a7.)*])? ?(?<dungeonclass>\\[\\w])? ?(?:\u00a7.)*(?<username>[0-9a-fA-F]{8}-(?:[0-9a-fA-F]{4}-){3}[0-9a-fA-F]{12}|[0-9a-fA-F]{32}|\\w{3,16})(?:\u00a7.)*(?:'s)?(?:\u00a7.)*"
   );

   public final void applyCosmeticDTO(CosmeticDTO cosmeticDTO) {
      final kotlin.jvm.functions.Function1 captured1 = entry -> NickProtectFormatter.isNickProtect(cosmeticDTO, (java.util.Map.Entry) entry);
      cacheMap.entrySet().removeIf(((java.util.function.Predicate) arg -> NickProtectFormatter.matchesFunctionSecondary(captured1, arg)));
      cacheMapPrimary.remove(cosmeticDTO.getName());
      processNickProtectFormatter(this, false, 1, null);
   }

   private NickProtectFormatter.DataHolder resolveDataHolderForContext(RichFormattedCharSequence richFormattedCharSequence) {
      RichFormattedCharSequence.PreparedText preparedText = new RichFormattedCharSequence.PreparedText();
      boolean flag = false;
      int idx = 0;

      while (idx < richFormattedCharSequence.getCount()) {
         NickProtectFormatter.LabelHolder labelHolder = richFormattedCharSequence.resolveCountPrimary(idx);
         int index = idx + 1;

         while (index < richFormattedCharSequence.getCount() && richFormattedCharSequence.resolveCountPrimary(index) == labelHolder) {
            index++;
         }

         if (labelHolder != null && index - idx == labelHolder.getCountSecondary()) {
            RichFormattedCharSequence context = labelHolder.getContext();
            NickProtectFormatter.NickHolder nickHolder = computeNickHolder(this, labelHolder.getLabel(), null, 2, null);
            if (nickHolder == null) {
               RichFormattedCharSequence.PreparedText.invokeWithDefaults(preparedText, context, 0, 0, 6, null);
            } else {
               if (nickHolder.isEnabledPrimary()) {
                  flag = true;
               }

               this.applyNickHolder(preparedText, context, 0, labelHolder.getCount(), labelHolder.getCountPrimary(), context.getCount(), nickHolder);
            }
         } else {
            preparedText.processRichFormattedCharSequence(richFormattedCharSequence, idx, index);
         }

         idx = index;
      }

      return new NickProtectFormatter.DataHolder(preparedText.getState(), flag);
   }

   public final FormattedText transformFormattedText(FormattedText formattedText) {
      IntOpenHashSet intOpenHashSet2 = intOpenHashSet;
      if (intOpenHashSet2.isEmpty() && !enabled) {
         return formattedText;
      } else {
         IntOpenHashSet intOpenHashSet3 = intOpenHashSet2;
         NickProtectFormatter.IntOpenHashSetHolder intOpenHashSetHolder = (NickProtectFormatter.IntOpenHashSetHolder)threadLocal.get();
         NickProtectFormatter.IntOpenHashSetHolder intOpenHashSetHolder2 = intOpenHashSetHolder.isEnabledAux() ? new NickProtectFormatter.IntOpenHashSetHolder() : intOpenHashSetHolder;
         intOpenHashSetHolder2.setEnabledAux(true);

         boolean flag;
         try {
            intOpenHashSetHolder2.applyIntOpenHashSet(intOpenHashSet3);
            StringDecomposer.iterateFormatted(formattedText, Style.EMPTY, intOpenHashSetHolder2);
            flag = intOpenHashSetHolder2.isEnabled();
         } finally {
            intOpenHashSetHolder2.setEnabledAux(false);
         }

         if (!flag) {
            return formattedText;
         } else {
            RichFormattedCharSequence richFormattedCharSequence = this.transformContext(this.computeContext(formattedText));
            if (richFormattedCharSequence != null) {
               FormattedText cachedFormattedText = richFormattedCharSequence.getCachedFormattedText();
               if (cachedFormattedText != null) {
                  return cachedFormattedText;
               }
            }

            return formattedText;
         }
      }
   }

   public final String transformLabel(String str) {
      IntOpenHashSet intOpenHashSet2 = intOpenHashSet;
      if (intOpenHashSet2.isEmpty()) {
         return str;
      } else {
         IntOpenHashSet intOpenHashSet3 = intOpenHashSet2;
         int idx = 0;
         NickProtectFormatter.IntOpenHashSetHolder intOpenHashSetHolder = (NickProtectFormatter.IntOpenHashSetHolder)threadLocal.get();
         NickProtectFormatter.IntOpenHashSetHolder intOpenHashSetHolder2 = intOpenHashSetHolder.isEnabledAux() ? new NickProtectFormatter.IntOpenHashSetHolder() : intOpenHashSetHolder;
         intOpenHashSetHolder2.setEnabledAux(true);

         boolean flag;
         try {
            intOpenHashSetHolder2.applyIntOpenHashSet(intOpenHashSet3);
            intOpenHashSetHolder2.canHandleLabel(str);
            flag = intOpenHashSetHolder2.isEnabled();
         } finally {
            intOpenHashSetHolder2.setEnabledAux(false);
         }

         if (!flag) {
            return str;
         } else {
            String ifPresent = (String)cache.getIfPresent(str);
            if (ifPresent != null) {
               return ifPresent;
            } else {
               StringBuilder sb = new StringBuilder();
               idx = 0;
               boolean matched = false;
               boolean matched2 = false;

               for (MatchResult match : ((Iterable<kotlin.text.MatchResult>)(KotlinResultUtils.iterable(KotlinReflectBridge.Regex_findAll$default(MATCH_PATTERN, str, 0, 2, null))))) {
                  MatchGroup matchGroup = RegexExtensionsJDK8Kt.get(match.getGroups(), "username");
                  if (matchGroup != null) {
                     MatchGroup matchGroup2 = matchGroup;
                     NickProtectFormatter.NickHolder nickHolder = computeNickHolder(this, matchGroup2.getValue(), null, 2, null);
                     if (nickHolder != null) {
                        NickProtectFormatter.NickHolder nickHolder2 = nickHolder;
                        Nick nick = nickHolder2.getNick();
                        if (nickHolder2.isEnabledPrimary()) {
                           matched = true;
                        }

                        matched2 = true;
                        String text = nick != null ? nick.getPrefix() : null;
                        MatchGroup matchGroup3 = RegexExtensionsJDK8Kt.get(match.getGroups(), "prefix");
                        if (text != null && matchGroup3 != null) {
                           sb.append(str, idx, matchGroup3.getRange().getFirst());
                           sb.append(text);
                           sb.append(str, matchGroup3.getRange().getLast() + 1, matchGroup2.getRange().getFirst());
                        } else {
                           sb.append(str, idx, matchGroup2.getRange().getFirst());
                        }

                        if (nickHolder2.isEnabled()) {
                           sb.append("\u00a75[N] \u00a7r");
                        }

                        String text2;
                        label129: {
                           if (nick != null) {
                              text2 = nick.getNick();
                              if (text2 != null) {
                                 break label129;
                              }
                           }

                           text2 = matchGroup2.getValue();
                        }

                        sb.append(text2);
                        idx = matchGroup2.getRange().getLast() + 1;
                     }
                  }
               }

               if (!matched2) {
                  cache.put(str, str);
                  return str;
               } else {
                  sb.append(str, idx, str.length());
                  String text3 = sb.toString();
                  if (!matched) {
                     cache.put(str, text3);
                  }

                  return text3;
               }
            }
         }
      }
   }

   public final FormattedText transformFormattedTextPrimary(FormattedText formattedText) {
      IntOpenHashSet intOpenHashSet2 = intOpenHashSet;
      if (intOpenHashSet2.isEmpty()) {
         return formattedText;
      } else {
         IntOpenHashSet intOpenHashSet3 = intOpenHashSet2;
         NickProtectFormatter.IntOpenHashSetHolder intOpenHashSetHolder = (NickProtectFormatter.IntOpenHashSetHolder)threadLocal.get();
         NickProtectFormatter.IntOpenHashSetHolder intOpenHashSetHolder2 = intOpenHashSetHolder.isEnabledAux() ? new NickProtectFormatter.IntOpenHashSetHolder() : intOpenHashSetHolder;
         intOpenHashSetHolder2.setEnabledAux(true);

         boolean flag;
         try {
            intOpenHashSetHolder2.applyIntOpenHashSet(intOpenHashSet3);
            StringDecomposer.iterateFormatted(formattedText, Style.EMPTY, intOpenHashSetHolder2);
            flag = intOpenHashSetHolder2.isEnabled();
         } finally {
            intOpenHashSetHolder2.setEnabledAux(false);
         }

         if (!flag) {
            return formattedText;
         } else {
            RichFormattedCharSequence richFormattedCharSequence2 = this.computeContext(formattedText);
            if (richFormattedCharSequence2.isPrimaryEnabled()) {
               return formattedText;
            } else {
               final kotlin.jvm.functions.Function1 captured2 = richFormattedCharSequence -> NickProtectFormatter.resolveDataHolderForContextPrimary((RichFormattedCharSequence) richFormattedCharSequence);
               RichFormattedCharSequence context = ((NickProtectFormatter.DataHolder)cacheSecondary.get(richFormattedCharSequence2, ((java.util.function.Function) arg -> NickProtectFormatter.resolveDataHolderForFunction(captured2, arg))))
                  .getContext();
               if (context == null) {
                  return formattedText;
               } else {
                  RichFormattedCharSequence richFormattedCharSequence3 = context;
                  enabled = true;
                  return richFormattedCharSequence3.getCachedFormattedText();
               }
            }
         }
      }
   }

   public final FormattedCharSequence transformFormattedCharSequence(FormattedCharSequence formattedCharSequence) {
      IntOpenHashSet intOpenHashSet2 = intOpenHashSet;
      if (intOpenHashSet2.isEmpty() && !enabled) {
         return formattedCharSequence;
      } else {
         IntOpenHashSet intOpenHashSet3 = intOpenHashSet2;
         NickProtectFormatter.IntOpenHashSetHolder intOpenHashSetHolder = (NickProtectFormatter.IntOpenHashSetHolder)threadLocal.get();
         NickProtectFormatter.IntOpenHashSetHolder intOpenHashSetHolder2 = intOpenHashSetHolder.isEnabledAux() ? new NickProtectFormatter.IntOpenHashSetHolder() : intOpenHashSetHolder;
         intOpenHashSetHolder2.setEnabledAux(true);

         boolean flag;
         try {
            intOpenHashSetHolder2.applyIntOpenHashSet(intOpenHashSet3);
            formattedCharSequence.accept(intOpenHashSetHolder2);
            flag = intOpenHashSetHolder2.isEnabled();
         } finally {
            intOpenHashSetHolder2.setEnabledAux(false);
         }

         if (!flag) {
            return formattedCharSequence;
         } else {
            RichFormattedCharSequence.PreparedText preparedText = new RichFormattedCharSequence.PreparedText();
            formattedCharSequence.accept(preparedText);
            RichFormattedCharSequence state = preparedText.getState();
            RichFormattedCharSequence richFormattedCharSequence = this.transformContext(state);
            return richFormattedCharSequence != null ? richFormattedCharSequence : formattedCharSequence;
         }
      }
   }

   public final void applyLabel(String str) {
      NickProtectFormatter.NickCosmetic nickCosmetic = (NickProtectFormatter.NickCosmetic)cacheMap.get(str);
      if (nickCosmetic != null) {
         NickProtectFormatter.NickCosmetic nickCosmetic2 = nickCosmetic;
         if (Objects.equals(nickCosmetic2.getId(), "nick-protect")) {
            cacheMap.remove(str);
            processNickProtectFormatter(this, false, 1, null);
         }
      }
   }

   public final void applyEnabled(boolean flag) {
      IntOpenHashSet intOpenHashSet2 = new IntOpenHashSet();

      for (String str : ((Iterable<java.lang.String>)(cacheMap.keySet()))) {
         intOpenHashSet2.add(str.hashCode());
      }

      if (NebulaClient.INSTANCE.isDevUser() && flag) {
         for (String text : ((Iterable<java.lang.String>)(itemSet))) {
            intOpenHashSet2.add(text.hashCode());
         }
      }

      intOpenHashSet = intOpenHashSet2;
      cache.invalidateAll();
      cachePrimary = this.getCache();
      cacheSecondary = this.getCache();
      this.updateState();
   }

   public static void processNickProtectFormatter(NickProtectFormatter nickProtectFormatter, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = ClientGeneralSettings.INSTANCE.getShowNebulaBadges();
      }

      nickProtectFormatter.applyEnabled(flag);
   }

   public static final boolean matchesFunction(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean isNickProtect(CosmeticDTO cosmeticDTO, Entry entry) {
      boolean flag = !Objects.equals(((NickProtectFormatter.NickCosmetic)entry.getValue()).getId(), "nick-protect")
         && Objects.equals(((NickProtectFormatter.NickCosmetic)entry.getValue()).getUuid(), cosmeticDTO.getUuid());
      if (flag) {
         cacheMapPrimary.remove(((NickProtectFormatter.NickCosmetic)entry.getValue()).getName());
      }

      return flag;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc32f0} ({@code Java_zip_nebula_client_lIllIlIllIlIIIlIlIIlIIllIIlIllIllIIIlIllllIlIIllIIIllIIlIlIlIIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIllIlIllIlIIIlIlIIlIIllIIlIllIllIIIlIllllIlIIllIIIllIIlIlIlIIll}
    * @jniSymbol {@code llllIIIlIlIlIllllIIIIlIIlIlIIIIlllIIlIIllIllIIlllllIlIlIlIllllIl}
    */
   public final native void runNativeAction();

   private NickProtectFormatter.NickHolder resolveNickHolderForLabel(String str, Function1 callback) {
      NickProtectFormatter.NickCosmetic nickCosmetic = (NickProtectFormatter.NickCosmetic)cacheMap.get(str);
      boolean flag = NebulaClient.INSTANCE.isDevUser() && ClientGeneralSettings.INSTANCE.getShowNebulaBadges() && itemSet.contains(str);
      Nick nick = nickCosmetic != null ? (Nick)callback.invoke(nickCosmetic) : null;
      return nick == null && !flag ? null : new NickProtectFormatter.NickHolder(nick, flag, ((nickCosmetic != null) && (nickCosmetic.isReady())));
   }

   public final void applyItems(List list) {
      final kotlin.jvm.functions.Function1 captured3 = entry -> NickProtectFormatter.isNickProtect((java.util.Map.Entry) entry);
      cacheMap.entrySet().removeIf(((java.util.function.Predicate) arg -> NickProtectFormatter.matchesFunction(captured3, arg)));
      cacheMapPrimary.clear();
      Iterable iterable = list;

      for (Object item : iterable) {
         CosmeticDTO cosmeticDTO = (CosmeticDTO)item;
         this.canHandleCosmeticDTO(cosmeticDTO);
      }

      processNickProtectFormatter(this, false, 1, null);
   }

   public static final boolean matchesFunctionPrimary(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   private RichFormattedCharSequence transformContext(RichFormattedCharSequence richFormattedCharSequence) {
      com.github.benmanes.caffeine.cache.Cache cache2 = cachePrimary;
      NickProtectFormatter.DataHolder ifPresent = (NickProtectFormatter.DataHolder)cache2.getIfPresent(richFormattedCharSequence);
      if (ifPresent != null) {
         return ifPresent.getContext();
      } else {
         NickProtectFormatter.DataHolder dataHolder = richFormattedCharSequence.isPrimaryEnabled() ? this.resolveDataHolderForContext(richFormattedCharSequence) : this.resolveDataHolderForContext(richFormattedCharSequence, false);
         if (!dataHolder.isEnabled()) {
            cache2.put(richFormattedCharSequence, dataHolder);
         }

         return dataHolder.getContext();
      }
   }

   public static final boolean isNickProtectPrimary(CosmeticDTO cosmeticDTO, Entry entry) {
      boolean flag = !Objects.equals(((NickProtectFormatter.NickCosmetic)entry.getValue()).getId(), "nick-protect")
         && Objects.equals(((NickProtectFormatter.NickCosmetic)entry.getValue()).getUuid(), cosmeticDTO.getUuid());
      if (flag) {
         cacheMapPrimary.remove(((NickProtectFormatter.NickCosmetic)entry.getValue()).getName());
      }

      return flag;
   }

   private boolean canHandleCosmeticDTO(CosmeticDTO cosmeticDTO) {
      CosmeticDataDTO data = cosmeticDTO.getData();
      if (!(data instanceof CosmeticDataDTO.NickData)) {
         return false;
      } else {
         CosmeticDataDTO.NickData nickData = (data instanceof CosmeticDataDTO.NickData ? (CosmeticDataDTO.NickData)data : null);
         NickProtectFormatter.NickCosmetic nickCosmetic = (NickProtectFormatter.NickCosmetic)cacheMap.get(cosmeticDTO.getName());
         if (Objects.equals(nickCosmetic != null ? nickCosmetic.getId() : null, "nick-protect")) {
            return false;
         } else {
            final kotlin.jvm.functions.Function1 captured4 = entry -> NickProtectFormatter.isNickProtectPrimary(cosmeticDTO, (java.util.Map.Entry) entry);
            cacheMap.entrySet().removeIf(((java.util.function.Predicate) arg -> NickProtectFormatter.matchesFunctionPrimary(captured4, arg)));
            cacheMapPrimary.remove(cosmeticDTO.getName());
            Map map = cacheMap;
            String name = cosmeticDTO.getName();
            String id = cosmeticDTO.getId();
            java.util.UUID uuid = cosmeticDTO.getUuid();
            String name2 = cosmeticDTO.getName();
            Iterable nicks = nickData.getNicks();
            String str = name2;
            java.util.UUID uuid2 = uuid;
            String text = id;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(nicks, 10));

            for (Object item : nicks) {
               Nick nick = (Nick)item;
               name2 = nick.getNick().replace("&", "\u00a7");
               String prefix = nick.getPrefix();
               list.add(
                  new Nick(
                     name2,
                     prefix != null ? prefix.replace("&", "\u00a7") : null,
                     nick.getDelay()
                  )
               );
            }

            List list2 = (List)list;
            NickProtectFormatter.NickCosmetic nickCosmetic2 = new NickProtectFormatter.NickCosmetic(text, uuid2, str, list2);
            map.put(name, nickCosmetic2);
            return true;
         }
      }
   }

   private Nick resolveNickForNickCosmetic(NickProtectFormatter.NickCosmetic nickCosmetic) {
      if (nickCosmetic.getNicks().isEmpty()) {
         return null;
      } else if (nickCosmetic.isReady() && nickCosmetic.getNicks().size() != 1) {
         Map map = cacheMapPrimary;
         String name = nickCosmetic.getName();
         Object obj = map.get(name);
         Object item;
         if (obj == null) {
            NickProtectFormatter.AnimationState animationState = new NickProtectFormatter.AnimationState(0, System.currentTimeMillis());
            map.put(name, animationState);
            item = animationState;
         } else {
            item = obj;
         }

         NickProtectFormatter.AnimationState animationState2 = (NickProtectFormatter.AnimationState)item;
         Nick nick = (Nick)nickCosmetic.getNicks().get(animationState2.getCurrentIndex());
         long nowMs = System.currentTimeMillis();
         if (nowMs - animationState2.getLastSwitchTime() >= (long)nick.getDelay()) {
            animationState2.setCurrentIndex((animationState2.getCurrentIndex() + 1) % nickCosmetic.getNicks().size());
            animationState2.setLastSwitchTime(nowMs);
         }

         return (Nick)nickCosmetic.getNicks().get(animationState2.getCurrentIndex());
      } else {
         return (Nick)nickCosmetic.getNicks().get(0);
      }
   }

   public final void applyLabel(String str, String str2) {
      NickProtectFormatter.NickCosmetic nickCosmetic = (NickProtectFormatter.NickCosmetic)cacheMap.get(str);
      if (Objects.equals(nickCosmetic != null ? nickCosmetic.getId() : null, "nick-protect")) {
         Nick nick = (Nick)CollectionsKt.singleOrNull(nickCosmetic.getNicks());
         if (Objects.equals(nick != null ? nick.getNick() : null, str2)) {
            return;
         }
      }

      cacheMap.put(str, new NickProtectFormatter.NickCosmetic("nick-protect", new java.util.UUID(0L, 0L), str, CollectionsKt.listOf(new Nick(str2, null, 0))));
      processNickProtectFormatter(this, false, 1, null);
   }

   public static NickProtectFormatter.NickHolder computeNickHolder(NickProtectFormatter nickProtectFormatter, String str, Function1 callback, int idx, Object obj) {
      if ((idx & 2) != 0) {
         callback = ((kotlin.jvm.functions.Function1) (_a0) -> NickProtectFormatter.computeNick((NickProtectFormatter)(nickProtectFormatter), ((zip.nebula.client.feature.visuals.NickProtectFormatter.NickCosmetic) _a0)));
      }

      return nickProtectFormatter.resolveNickHolderForLabel(str, callback);
   }

   public static final boolean isNickProtect(Entry entry) {
      return !Objects.equals(((NickProtectFormatter.NickCosmetic)entry.getValue()).getId(), "nick-protect");
   }

   private void updateState() {
      if (activeFlag.compareAndSet(false, true)) {
         NebulaRuntime.processCompletionCallbackSecondary(((Runnable) NickProtectFormatter::updateStatePrimary));
      }
   }

   private RichFormattedCharSequence transformContext(RichFormattedCharSequence richFormattedCharSequence, int idx, int index) {
      RichFormattedCharSequence.PreparedText preparedText = new RichFormattedCharSequence.PreparedText();
      preparedText.processRichFormattedCharSequence(richFormattedCharSequence, idx, index);
      return preparedText.getState();
   }

   private com.github.benmanes.caffeine.cache.Cache getCache() {
      return Caffeine.newBuilder().expireAfterAccess(1L, TimeUnit.MINUTES).maximumSize(2000L).build();
   }

   public static final boolean matchesFunctionSecondary(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   private NickProtectFormatter.DataHolder resolveDataHolderForContext(RichFormattedCharSequence richFormattedCharSequence, boolean flag) {
      int idx = 0;
      RichFormattedCharSequence.PreparedText preparedText = null;
      int index = 0;
      boolean matched = false;

      for (MatchResult match : ((Iterable<kotlin.text.MatchResult>)(KotlinResultUtils.iterable(KotlinReflectBridge.Regex_findAll$default(MATCH_PATTERN, richFormattedCharSequence.formatText(), 0, 2, null))))) {
         MatchGroup matchGroup = RegexExtensionsJDK8Kt.get(match.getGroups(), "username");
         if (matchGroup != null) {
            MatchGroup matchGroup2;
            String str;
            int index2;
            int index3;
            label66: {
               MatchGroup matchGroup3 = matchGroup;
               matchGroup2 = RegexExtensionsJDK8Kt.get(match.getGroups(), "prefix");
               str = matchGroup3.getValue();
               index2 = matchGroup3.getRange().getFirst();
               index3 = matchGroup3.getRange().getLast() + 1;
               if (matchGroup2 != null) {
                  IntRange range = matchGroup2.getRange();
                  if (range != null) {
                     idx = range.getFirst();
                     break label66;
                  }
               }

               idx = index2;
            }

            int index4 = idx;
            int index5 = matchGroup2 != null ? matchGroup2.getRange().getLast() + 1 : -1;
            final int captured5 = index2;
            NickProtectFormatter.NickHolder nickHolder = flag
               ? this.resolveNickHolderForLabel(str, ((kotlin.jvm.functions.Function1) nickCosmetic -> NickProtectFormatter.resolveNickForContext(richFormattedCharSequence, index4, index5, captured5, (NickProtectFormatter.NickCosmetic) nickCosmetic)))
               : computeNickHolder(this, str, null, 2, null);
            if (nickHolder != null) {
               if (nickHolder.isEnabledPrimary()) {
                  matched = true;
               }

               RichFormattedCharSequence.PreparedText preparedText2 = preparedText;
               if (preparedText == null) {
                  RichFormattedCharSequence.PreparedText preparedText3 = new RichFormattedCharSequence.PreparedText();
                  preparedText = preparedText3;
                  preparedText2 = preparedText3;
               }

               RichFormattedCharSequence.PreparedText preparedText4 = preparedText2;
               preparedText4.processRichFormattedCharSequence(richFormattedCharSequence, index, index4);
               if (flag) {
                  NickProtectFormatter.LabelHolder labelHolder = new NickProtectFormatter.LabelHolder(str, this.transformContext(richFormattedCharSequence, index4, index3), index5 >= 0 ? index5 - index4 : -1, index2 - index4);
                  RichFormattedCharSequence.PreparedText preparedText5 = new RichFormattedCharSequence.PreparedText();
                  this.applyNickHolder(preparedText5, labelHolder.getContext(), 0, labelHolder.getCount(), labelHolder.getCountPrimary(), labelHolder.getContext().getCount(), nickHolder);
                  this.applyNickHolder(preparedText4, preparedText5.getState(), labelHolder);
               } else {
                  this.applyNickHolder(preparedText4, richFormattedCharSequence, index4, index5, index2, index3, nickHolder);
               }

               index = index3;
            }
         }
      }

      if (preparedText == null) {
         return new NickProtectFormatter.DataHolder(null, matched);
      } else {
         RichFormattedCharSequence.PreparedText.invokeWithDefaults(preparedText, richFormattedCharSequence, index, 0, 4, null);
         return new NickProtectFormatter.DataHolder(preparedText.getState(), matched);
      }
   }

   private void applyNickHolder(RichFormattedCharSequence.PreparedText preparedText, RichFormattedCharSequence richFormattedCharSequence, NickProtectFormatter.LabelHolder labelHolder) {
      Style style = null;
      Style EMPTY = Style.EMPTY;
      int idx = 0;

      for (int i = richFormattedCharSequence.getCount(); idx < i; idx++) {
         Style style2 = richFormattedCharSequence.resolveTextStyle(idx);
         if (style2 != style) {
            style = style2;
            EMPTY = DynamicTextStyleHelper.withNickMark(style2, labelHolder);
         }

         preparedText.processTextStyle(EMPTY, richFormattedCharSequence.resolveCount(idx));
      }

      labelHolder.setCountSecondary(richFormattedCharSequence.getCount());
   }

   public static final NickProtectFormatter.DataHolder resolveDataHolderForContextPrimary(RichFormattedCharSequence richFormattedCharSequence) {
      return INSTANCE.resolveDataHolderForContext(richFormattedCharSequence, true);
   }

   public static final NickProtectFormatter.DataHolder resolveDataHolderForFunction(Function1 callback, Object obj) {
      return (NickProtectFormatter.DataHolder)callback.invoke(obj);
   }

   public static final Nick resolveNickForContext(RichFormattedCharSequence richFormattedCharSequence, int idx, int index, int offset, NickProtectFormatter.NickCosmetic nickCosmetic) {
      return INSTANCE.resolveNickForNickCosmetic(nickCosmetic, richFormattedCharSequence, idx, index, offset);
   }

   public static final NickProtectFormatter.IntOpenHashSetHolder getIntOpenHashSetHolder() {
      return new NickProtectFormatter.IntOpenHashSetHolder();
   }

   public static final Set getItemSet() {
      return itemSet;
   }

   public static final void setItemSet(Set set) {
      itemSet = set;
   }

   private RichFormattedCharSequence computeContext(FormattedText formattedText) {
      RichFormattedCharSequence.PreparedText preparedText = new RichFormattedCharSequence.PreparedText();
      StringDecomposer.iterateFormatted(formattedText, Style.EMPTY, preparedText);
      return preparedText.getState();
   }

   private void applyNickHolder(RichFormattedCharSequence.PreparedText preparedText, RichFormattedCharSequence richFormattedCharSequence, int idx, int index, int offset, int step, NickProtectFormatter.NickHolder nickHolder) {
      Nick nick = nickHolder.getNick();
      String str = nick != null ? nick.getPrefix() : null;
      if (str != null && index >= 0) {
         RichFormattedCharSequence.PreparedText.invokeWithDefaults(preparedText, LegacyColorTextParser.INSTANCE.resolveText(str, richFormattedCharSequence.resolveTextStyle(idx)), 0, 0, 6, null);
         preparedText.processRichFormattedCharSequence(richFormattedCharSequence, index, offset);
      } else {
         preparedText.processRichFormattedCharSequence(richFormattedCharSequence, idx, offset);
      }

      Style style = richFormattedCharSequence.resolveTextStyle(offset);
      if (nickHolder.isEnabled()) {
         this.applyNickHolder(preparedText, style);
      }

      if (nick != null) {
         RichFormattedCharSequence.PreparedText.invokeWithDefaults(preparedText, LegacyColorTextParser.INSTANCE.resolveText(nick.getNick(), style), 0, 0, 6, null);
      } else {
         preparedText.processRichFormattedCharSequence(richFormattedCharSequence, offset, step);
      }
   }

   private void applyNickHolder(RichFormattedCharSequence.PreparedText preparedText, Style style) {
      Style style2 = style.withColor(textColor);
      preparedText.processText("[N] ", style2);
   }

   public static final Nick computeNick(NickProtectFormatter nickProtectFormatter, NickProtectFormatter.NickCosmetic nickCosmetic) {
      return nickProtectFormatter.resolveNickForNickCosmetic(nickCosmetic);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfc32f0}
    * JNI Export: {@code Java_zip_nebula_client_lIllIlIllIlIIIlIlIIlIIllIIlIllIllIIIlIllllIlIIllIIIllIIlIlIlIIll__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIllIlIllIlIIIlIlIIlIIllIIlIllIllIIIlIllllIlIIllIIIllIIlIlIlIIll}
    */
   private static native void $obliqa();

   public static final void updateStatePrimary() {
      activeFlag.set(false);
      Gui gui = MinecraftAccessor.getInstance().gui;
      ChatComponent chatComponent = gui != null && gui.hud != null ? gui.hud.getChat() : null;
      ChatComponentAccess chatComponentAccess = chatComponent instanceof ChatComponentAccess ? (ChatComponentAccess)chatComponent : null;
      if (chatComponent instanceof ChatComponentAccess) {
         chatComponentAccess.nebula$refreshTrimmedMessages();
      }

      ClientLevel level = MinecraftAccessor.getInstance().level;
      if (level != null) {
         Iterable iterable = level.entitiesForRendering();
         if (iterable != null) {
            Iterable iterable2 = iterable;

            for (Object item : iterable2) {
               Entity entity = (Entity)item;
               if (entity instanceof TextDisplay) {
                  ((MixinDisplay_TextDisplay)entity).nebulaClient$setClientDisplayCache(null);
               }
            }
         }
      }
   }

   private Nick resolveNickForNickCosmetic(NickProtectFormatter.NickCosmetic nickCosmetic, RichFormattedCharSequence richFormattedCharSequence, int idx, int index, int offset) {
      if (!nickCosmetic.isReady()) {
         return (Nick)CollectionsKt.firstOrNull(nickCosmetic.getNicks());
      } else {
         StringSplitter splitter = MinecraftAccessor.getInstance().font.getSplitter();
         float amount = index >= 0 ? splitter.stringWidth(this.transformContext(richFormattedCharSequence, idx, index)) : 0.0F;
         Iterable nicks = nickCosmetic.getNicks();
         Iterator it = nicks.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item = it.next();
            if (!it.hasNext()) {
               obj = item;
            } else {
               Nick nick = (Nick)item;
               String prefix = nick.getPrefix();
               float amount2 = prefix != null && index >= 0 ? splitter.stringWidth(LegacyColorTextParser.INSTANCE.resolveText(prefix, richFormattedCharSequence.resolveTextStyle(idx))) : amount;
               float amount3 = amount2 + splitter.stringWidth(LegacyColorTextParser.INSTANCE.resolveText(nick.getNick(), richFormattedCharSequence.resolveTextStyle(offset)));

               do {
                  Object item2 = it.next();
                  nick = (Nick)item2;
                  prefix = nick.getPrefix();
                  amount2 = prefix != null && index >= 0 ? splitter.stringWidth(LegacyColorTextParser.INSTANCE.resolveText(prefix, richFormattedCharSequence.resolveTextStyle(idx))) : amount;
                  float amount4 = amount2 + splitter.stringWidth(LegacyColorTextParser.INSTANCE.resolveText(nick.getNick(), richFormattedCharSequence.resolveTextStyle(offset)));
                  if (Float.compare(amount3, amount4) < 0) {
                     item = item2;
                     amount3 = amount4;
                  }
               } while (it.hasNext());

               obj = item;
            }
         }

         return (Nick)obj;
      }
   }

   public final void applyCosmeticDTOPrimary(CosmeticDTO cosmeticDTO) {
      if (this.canHandleCosmeticDTO(cosmeticDTO)) {
         processNickProtectFormatter(this, false, 1, null);
      }
   }

   public static final class NickHolder {
      public final Nick nick;
      public final boolean enabled;
      public final boolean enabledPrimary;

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final boolean isEnabledPrimary() {
         return this.enabledPrimary;
      }

      public final Nick getNick() {
         return this.nick;
      }

      public NickHolder(Nick nick2, boolean enabled2, boolean enabledPrimary2) {
         this.nick = nick2;
         this.enabled = enabled2;
         this.enabledPrimary = enabledPrimary2;
      }
   }

   public static final class DataHolder {
      public final RichFormattedCharSequence context;
      public final boolean enabled;

      public final RichFormattedCharSequence getContext() {
         return this.context;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public DataHolder(RichFormattedCharSequence context2, boolean enabled2) {
         this.context = context2;
         this.enabled = enabled2;
      }
   }


   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object coroutineSlot;
      public Object coroutineSlotPrimary;
      public Object coroutineSlotSecondary;
      public Object coroutineSlotFallback;
      public Object coroutineSlotExtra;
      public Object coroutineSlotAux;
      public Object coroutineSlotNext;
      public Object coroutineSlotAlt;
      public Object coroutineSlotActive;
      public int coroutineLabel;
      public Object receiver;

      public AsyncTask(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Object invokeSuspend(Object param1) {
         CoroutineScope scope = (CoroutineScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         int resumeState = this.coroutineLabel;

         if (resumeState == 0 || resumeState == 3) {
            ResultKt.throwOnFailure(param1);
            resumeState = 0;
         } else if (resumeState != 1 && resumeState != 2) {
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         while (resumeState != 0 || CoroutineScopeKt.isActive(scope)) {
            try {
               HttpResponse response = null;
               if (resumeState == 0) {
                  HttpClient client = NebulaRuntime.getHTTP_CLIENT();
                  HttpRequestBuilder req = new HttpRequestBuilder();
                  HttpRequestKt.url(req, "https://api.nebulaclient.net/connections/usernames");
                  UtilsKt.bearerAuth(req, NebulaClient.INSTANCE.getSessionStatus());
                  req.setMethod(HttpMethod.Get);
                  this.receiver = scope;
                  this.coroutineLabel = 1;
                  Object res = new HttpStatement(req, client).execute(this);
                  if (res == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  response = (HttpResponse)res;
               } else if (resumeState == 1) {
                  resumeState = 0;
                  ResultKt.throwOnFailure(param1);
                  response = (HttpResponse)param1;
               }

               Object bodyObj;
               if (resumeState == 2) {
                  resumeState = 0;
                  ResultKt.throwOnFailure(param1);
                  bodyObj = param1;
               } else {
                  KType setType;
                  try {
                     setType = Reflection.typeOf(Set.class, KTypeProjection.invariant(Reflection.typeOf(String.class)));
                  } catch (Throwable ignored) {
                     setType = null;
                  }
                  TypeInfo typeInfo = new TypeInfo(Reflection.getOrCreateKotlinClass(Set.class), false, setType);
                  this.receiver = scope;
                  this.coroutineLabel = 2;
                  bodyObj = response.getCall().bodyNullable(typeInfo, this);
                  if (bodyObj == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }

               if (bodyObj == null) {
                  throw new NullPointerException("null cannot be cast to non-null type kotlin.collections.Set<kotlin.String>");
               }
               Set fetched = (Set)bodyObj;
               if (!Objects.equals(fetched, NickProtectFormatter.getItemSet())) {
                  NickProtectFormatter.setItemSet(fetched);
                  NickProtectFormatter.processNickProtectFormatter(NickProtectFormatter.INSTANCE, false, 1, null);
               }
            } catch (Throwable ignored) {
               resumeState = 0;
            }

            this.receiver = scope;
            this.coroutineSlot = null;
            this.coroutineSlotPrimary = null;
            this.coroutineSlotSecondary = null;
            this.coroutineSlotFallback = null;
            this.coroutineSlotExtra = null;
            this.coroutineSlotAux = null;
            this.coroutineSlotNext = null;
            this.coroutineSlotAlt = null;
            this.coroutineSlotActive = null;
            this.coroutineLabel = 3;
            if (DelayKt.delay(300_000L, this) == coroutineSuspended) {
               return coroutineSuspended;
            }
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         NickProtectFormatter.AsyncTask asyncTask = new NickProtectFormatter.AsyncTask(continuation);
         asyncTask.receiver = obj;
         return asyncTask;
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((NickProtectFormatter.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class LabelHolder {
      public final String label;
      public final RichFormattedCharSequence context;
      public final int count;
      public final int countPrimary;
      public int countSecondary;
      public static final int COUNT = 8;

      public final int getCount() {
         return this.count;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      public final String getLabel() {
         return this.label;
      }

      public final void setCountSecondary(int countSecondary2) {
         this.countSecondary = countSecondary2;
      }

      public LabelHolder(String label2, RichFormattedCharSequence context2, int count2, int countPrimary2) {
         this.label = label2;
         this.context = context2;
         this.count = count2;
         this.countPrimary = countPrimary2;
      }

      public final RichFormattedCharSequence getContext() {
         return this.context;
      }

      public final int getCountSecondary() {
         return this.countSecondary;
      }
   }

   public static final class AnimationState {
      public int currentIndex;
      public long lastSwitchTime;

      public AnimationState(int currentIndex2, long lastSwitchTime2) {
         this.currentIndex = currentIndex2;
         this.lastSwitchTime = lastSwitchTime2;
      }

      public AnimationState(int idx, long longVal, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 1) != 0) {
            idx = 0;
         }

         if ((index & 2) != 0) {
            longVal = 0L;
         }

         this(idx, longVal);
      }

      public final int getCurrentIndex() {
         return this.currentIndex;
      }

      public final void setCurrentIndex(int currentIndex2) {
         this.currentIndex = currentIndex2;
      }

      public final long getLastSwitchTime() {
         return this.lastSwitchTime;
      }

      public final void setLastSwitchTime(long lastSwitchTime2) {
         this.lastSwitchTime = lastSwitchTime2;
      }

      @Override
      public String toString() {
         long lastSwitchTime2 = this.lastSwitchTime;
         int currentIndex2 = this.currentIndex;
         return "AnimationState(currentIndex=" + currentIndex2 + ", lastSwitchTime=" + lastSwitchTime2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.currentIndex);
         return idx * 31 + Long.hashCode(this.lastSwitchTime);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof NickProtectFormatter.AnimationState)) {
            return false;
         } else {
            NickProtectFormatter.AnimationState animationState = (NickProtectFormatter.AnimationState)other;
            return !(this.currentIndex != animationState.currentIndex) && (this.lastSwitchTime == animationState.lastSwitchTime);
         }
      }

      public AnimationState() {
         this(0, 0L, 3, null);
      }
   }

   public static final class IntOpenHashSetHolder implements FormattedCharSink {
      public IntOpenHashSet intOpenHashSet = new IntOpenHashSet();
      public boolean enabled;
      public boolean enabledPrimary;
      public int count;
      public int tickCounter;
      public int countPrimary = -1;
      public int countSecondary;
      public int countFallback = -1;
      public boolean enabledSecondary;
      public boolean enabledFallback;
      public boolean enabledExtra;
      public int countExtra;
      public int tickCounterPrimary;
      public boolean enabledAux;

      public final boolean isEnabledAux() {
         return this.enabledAux;
      }

      public final boolean isEnabled() {
         this.updateStatePrimary();
         this.updateState();
         return this.enabled;
      }

      public final boolean canHandleLabel(String str) {
         int idx = 0;

         for (int i = str.length(); idx < i; idx++) {
            if (!this.canHandleCountPrimary(str.charAt(idx))) {
               return false;
            }
         }

         return true;
      }

      public final void setEnabledAux(boolean enabledAux2) {
         this.enabledAux = enabledAux2;
      }

      public final void applyIntOpenHashSet(IntOpenHashSet intOpenHashSet2) {
         this.intOpenHashSet = intOpenHashSet2;
         this.enabled = false;
         this.enabledPrimary = false;
         this.count = 0;
         this.tickCounter = 0;
         this.countPrimary = -1;
         this.countSecondary = 0;
         this.countFallback = -1;
         this.enabledSecondary = false;
         this.enabledFallback = false;
         this.enabledExtra = false;
         this.countExtra = 0;
         this.tickCounterPrimary = 0;
      }

      private boolean canHandleCount(int idx) {
         return ((97 <= idx) && (idx < 123)) || ((65 <= idx) && (idx < 91)) || ((48 <= idx) && (idx < 58)) || idx == 95;
      }

      private void updateState() {
         if (this.tickCounterPrimary > 36 || this.tickCounterPrimary == 36 && this.intOpenHashSet.contains(this.countExtra)) {
            this.enabled = true;
         }

         this.countExtra = 0;
         this.tickCounterPrimary = 0;
      }

      public final boolean canHandleCountPrimary(int idx) {
         boolean enabledFallback2 = this.enabledFallback;
         this.enabledFallback = false;
         if (this.enabledPrimary) {
            this.enabledPrimary = false;
            this.updateStatePrimary();
            this.updateState();
            this.countFallback = this.canHandleCount(idx) ? idx : -1;
            this.enabledSecondary = true;
         } else if (idx == 167) {
            this.updateStatePrimary();
            this.updateState();
            this.enabledPrimary = true;
         } else if (this.canHandleCount(idx)) {
            if (this.tickCounter == 0) {
               this.countPrimary = idx;
               this.enabledExtra = enabledFallback2;
            } else {
               this.countSecondary = 31 * this.countSecondary + idx;
            }

            this.count = 31 * this.count + idx;
            int index = this.tickCounter++;
            this.countExtra = 31 * this.countExtra + idx;
            index = this.tickCounterPrimary++;
         } else if (idx == 45) {
            this.updateStatePrimary();
            this.countExtra = 31 * this.countExtra + idx;
            int index2 = this.tickCounterPrimary++;
         } else {
            this.updateStatePrimary();
            this.updateState();
            this.enabledFallback = idx == 39;
         }

         return !this.enabled;
      }

      private void updateStatePrimary() {
         if (this.tickCounter >= 3 && (this.tickCounter > 16 || this.intOpenHashSet.contains(this.count))) {
            this.enabled = true;
         }

         if (this.tickCounter == 2 && this.enabledSecondary && this.countFallback >= 0 && this.intOpenHashSet.contains(this.countFallback * 961 + this.count)) {
            this.enabled = true;
         }

         int idx = this.tickCounter - 1;
         if (this.enabledExtra && this.countPrimary == 115 && idx >= 3 && (idx > 16 || this.intOpenHashSet.contains(this.countSecondary))) {
            this.enabled = true;
         }

         this.count = 0;
         this.tickCounter = 0;
         this.countPrimary = -1;
         this.countSecondary = 0;
         this.enabledSecondary = false;
         this.enabledExtra = false;
      }

      @Override
      public boolean accept(int idx, Style style, int index) {
         if (DynamicTextStyleHelper.getNickMark(style) != null) {
            this.enabled = true;
            return false;
         } else {
            return this.canHandleCountPrimary(index);
         }
      }
   }

   public static final class NickCosmetic {
      public final String id;
      public final java.util.UUID uuid;
      public final String name;
      public final List nicks;

      public final String getId() {
         return this.id;
      }

      public final String getName() {
         return this.name;
      }

      public final List getNicks() {
         return this.nicks;
      }

      public final boolean isReady() {
         return this.nicks.size() > 1;
      }

      public final java.util.UUID getUuid() {
         return this.uuid;
      }

      public NickCosmetic(String id2, java.util.UUID uuid2, String name2, List nicks2) {
         this.id = id2;
         this.uuid = uuid2;
         this.name = name2;
         this.nicks = nicks2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof NickProtectFormatter.NickCosmetic)) {
            return false;
         } else {
            NickProtectFormatter.NickCosmetic nickCosmetic = (NickProtectFormatter.NickCosmetic)other;
            if (!Objects.equals(this.id, nickCosmetic.id)) {
               return false;
            } else if (!Objects.equals(this.uuid, nickCosmetic.uuid)) {
               return false;
            } else {
               return (Objects.equals(this.name, nickCosmetic.name)) && (Objects.equals(this.nicks, nickCosmetic.nicks));
            }
         }
      }

      @Override
      public String toString() {
         List nicks2 = this.nicks;
         String name2 = this.name;
         java.util.UUID uuid2 = this.uuid;
         String id2 = this.id;
         return "NickCosmetic(id=" + id2 + ", uuid=" + uuid2 + ", name=" + name2 + ", nicks=" + nicks2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.id.hashCode();
         idx = idx * 31 + this.uuid.hashCode();
         idx = idx * 31 + this.name.hashCode();
         return idx * 31 + this.nicks.hashCode();
      }
   }
}
