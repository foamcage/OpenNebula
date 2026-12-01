package zip.nebula.client.ui.image;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.graphics.painter.BitmapPainter;
import androidx.compose.ui.graphics.painter.Painter;
import java.io.InputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import net.minecraft.world.entity.animal.camel.CamelHusk;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.equine.Donkey;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.Mule;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.equine.TraderLlama;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.animal.fish.Salmon;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.nautilus.Nautilus;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilus;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.skeleton.Parched;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AssetImageLoader {
   public static final ConcurrentHashMap entriesMap = new ConcurrentHashMap();
   public static final List items;
   public static final Map entries;

   private static final ImageBitmap resolveImageBitmap(byte[] byteVals) {
      Object obj;
      try {
         obj = KotlinResultUtils.of(ImageDecoderRegistry.INSTANCE.resolveTriple(byteVals));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Triple triple = (Triple)(KotlinResultUtils.isFailure(obj) ? null : obj);
      if (triple == null) {
         return null;
      } else {
         Triple triple2 = triple;
         int idx = ((Number)triple2.component1()).intValue();
         obj = (int[])triple2.component3();
         int[] idxs = new int[64];

         for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
               idxs[i * 8 + j] = (int)((Object[])obj)[(8 + i) * idx + 8 + j];
               if (idx >= 48) {
                  idxs[i * 8 + j] = ImagePixelBlender.blendArgbOver((int)((Object[])obj)[(8 + i) * idx + 40 + j], idxs[i * 8 + j]);
               }
            }
         }

         NebulaComposeImage nebulaComposeImage = new NebulaComposeImage(8, 8);
         nebulaComposeImage.setCountArray(idxs);
         return nebulaComposeImage;
      }
   }

   private static final byte[] loadData(String str, String str2) {
      try {
      String text2 = "assets/nebula/images/" + str + "/" + str2 + ".png";
      InputStream resourceAsStream = NebulaClient.INSTANCE.getClass().getClassLoader().getResourceAsStream(text2);
      return resourceAsStream != null ? resourceAsStream.readAllBytes() : null;
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   @Composable
   public static final Painter renderPanel(String str, Class classVal, int idx, Composer composer, int changed, int defaultFlags) {
      if ((defaultFlags & 2) != 0) {
         classVal = null;
      }

      if ((defaultFlags & 4) != 0) {
         idx = ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion);
      }

      return renderPanel(str, items, classVal, idx, composer, 14 & changed | 896 & changed << 3 | 7168 & changed << 3, 0);
   }

   @Composable
   public static final Painter renderPanel(String str, List list, Class classVal, int idx, Composer composer, int changed, int defaultFlags) {
      if ((defaultFlags & 4) != 0) {
         classVal = null;
      }

      if ((defaultFlags & 8) != 0) {
         idx = ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion);
      }

      String[] strs;
      Object strs2;
      byte sizeDp;
      String text2;
      label79: {
         String text3 = KotlinStdlib.replaceChar(str.toLowerCase(Locale.ROOT).replace(" / ", "_"), ' ', '_', false, 4);
         strs = new String[]{text3, null};
         strs2 = strs;
         sizeDp = 1;
         if (classVal != null) {
            byte sizeDp2 = 1;
            String text4 = (String)entries.get(classVal);
            strs2 = strs;
            sizeDp = sizeDp2;
            if (text4 != null) {
               boolean matched = !Objects.equals(text4, text3);
               strs2 = strs;
               sizeDp = sizeDp2;
               text2 = matched ? text4 : null;
               break label79;
            }
         }

         text2 = null;
      }

      ((String[]) strs2)[sizeDp] = text2;
      List list2 = CollectionsKt.listOfNotNull(strs);
      Iterable iterable = list;
      Object obj = null;
      text2 = null;
      Object item = null;
      byte sizeDp3 = 0;
      Object item2 = null;
      boolean matched2 = false;
      Object cachedValue = composer.rememberedValue();
      Object item3;
      if (cachedValue == Composer.Companion.getEmpty()) {
         Object item4 = null;
         byte sizeDp4 = 0;
         Object item5 = null;
         Object item6 = null;
         Object item7 = null;
         Iterable iterable2 = iterable;
         Function1 callback = iconSource -> AssetImageLoader.resolveText((IconSource) iconSource);
         iterable = iterable2;
         obj = item7;
         text2 = (String)item6;
         item = item5;
         sizeDp3 = sizeDp4;
         item2 = item4;
         composer.updateRememberedValue(callback);
         item3 = callback;
      } else {
         item3 = cachedValue;
      }

      String text5 = KotlinStdlib.joinToString(iterable, (CharSequence)obj, text2, (CharSequence)item, sizeDp3, (CharSequence)item2, (Function1)item3, 31)
         + "/"
         + KotlinStdlib.joinToString(list2, null, null, null, 0, null, null, 63);
      matched2 = composer.changed(text5);
      Object cachedValue2 = composer.rememberedValue();
      if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
         strs2 = cachedValue2;
      } else {
         ImageBitmap imageBitmap = (ImageBitmap)entriesMap.get(text5);
         BitmapPainter bitmapPainter;
         if (imageBitmap != null) {
            ImageBitmap imageBitmap2 = imageBitmap;
            bitmapPainter = ComposeGraphicsReflectBridge.BitmapPainterKt_BitmapPainter_QZhYCtY$default(imageBitmap2, 0L, 0L, idx, 6, null);
         } else {
            bitmapPainter = null;
         }

         Object state = ComposeStateUtils.mutableStateOf(bitmapPainter);
         composer.updateRememberedValue(state);
         strs2 = ((state));
      }

      Object state2 = (strs2);
      String text6 = text5;
      matched2 = composer.changed(text5)
         | composer.changed(state2)
         | ((changed & 7168 ^ 3072) > 2048 && composer.changed(idx) || (changed & 3072) == 2048)
         | composer.changed(list2)
         | ((changed & 112 ^ 48) > 32 && composer.changedInstance(list) || (changed & 48) == 32);
      Object cachedValue3 = composer.rememberedValue();
      Object item8;
      if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
         item8 = cachedValue3;
      } else {
         Function2 asyncTask = new AssetImageLoader.AsyncTask(text5, idx, ((MutableState) state2), list2, list, null);
         text6 = text5;
         Function2 block = asyncTask;
         composer.updateRememberedValue(block);
         item8 = block;
      }

      EffectsKt.LaunchedEffect(text6, (Function2)item8, composer, 0);
      return resolveBitmapPainter(((MutableState) state2));
   }

   private static final BitmapPainter resolveBitmapPainter(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (BitmapPainter)state2.getValue();
   }

   private static final void updateUiState(MutableState state, BitmapPainter bitmapPainter) {
      state.setValue(bitmapPainter);
   }

   public static final CharSequence resolveText(IconSource iconSource) {
      return iconSource.getFolder() + ":" + iconSource.isSkin();
   }

   public static final ConcurrentHashMap getEntriesMap() {
      return entriesMap;
   }

   public static final void updateUiStateSecondary(MutableState state, BitmapPainter bitmapPainter) {
      updateUiState(state, bitmapPainter);
   }

   public static final byte[] resolveCodeArray(String str, String str2) {
      return loadData(str, str2);
   }

   public static final ImageBitmap resolveImageBitmapSecondary(byte[] byteVals) {
      return resolveImageBitmap(byteVals);
   }

   static {
      IconSource[] iconSources = new IconSource[]{new IconSource("vanilla_mobs"), new IconSource("player_skins", true)};
      items = CollectionsKt.listOf(iconSources);
      Pair[] pairs = new Pair[]{
         TuplesKt.to(Zombie.class, "zombie"),
         TuplesKt.to(Skeleton.class, "skeleton"),
         TuplesKt.to(WitherSkeleton.class, "wither_skeleton"),
         TuplesKt.to(ZombifiedPiglin.class, "zombified_piglin"),
         TuplesKt.to(Creeper.class, "creeper"),
         TuplesKt.to(EnderMan.class, "enderman"),
         TuplesKt.to(Blaze.class, "blaze"),
         TuplesKt.to(Witch.class, "witch"),
         TuplesKt.to(IronGolem.class, "iron_golem"),
         TuplesKt.to(CopperGolem.class, "copper_golem"),
         TuplesKt.to(Pig.class, "pig"),
         TuplesKt.to(Cow.class, "cow"),
         TuplesKt.to(Sheep.class, "sheep"),
         TuplesKt.to(Chicken.class, "chicken"),
         TuplesKt.to(Wolf.class, "wolf"),
         TuplesKt.to(Ocelot.class, "ocelot"),
         TuplesKt.to(Squid.class, "squid"),
         TuplesKt.to(Spider.class, "spider"),
         TuplesKt.to(Ghast.class, "ghast"),
         TuplesKt.to(MagmaCube.class, "magma_cube"),
         TuplesKt.to(Silverfish.class, "silverfish"),
         TuplesKt.to(Endermite.class, "endermite"),
         TuplesKt.to(Guardian.class, "guardian"),
         TuplesKt.to(WitherBoss.class, "wither"),
         TuplesKt.to(Horse.class, "horse"),
         TuplesKt.to(SkeletonHorse.class, "skeleton_horse"),
         TuplesKt.to(ZombieHorse.class, "zombie_horse"),
         TuplesKt.to(Donkey.class, "donkey"),
         TuplesKt.to(Mule.class, "mule"),
         TuplesKt.to(TraderLlama.class, "trader_llama"),
         TuplesKt.to(Cod.class, "cod"),
         TuplesKt.to(Pufferfish.class, "pufferfish"),
         TuplesKt.to(Salmon.class, "salmon"),
         TuplesKt.to(TropicalFish.class, "tropical_fish"),
         TuplesKt.to(Goat.class, "goat"),
         TuplesKt.to(CamelHusk.class, "camel_husk"),
         TuplesKt.to(HappyGhast.class, "happy_ghast"),
         TuplesKt.to(Nautilus.class, "nautilus"),
         TuplesKt.to(ZombieNautilus.class, "zombie_nautilus"),
         TuplesKt.to(Parched.class, "parched"),
         TuplesKt.to(Stray.class, "stray"),
         TuplesKt.to(MushroomCow.class, "mooshroom"),
         TuplesKt.to(Giant.class, "zombie"),
         TuplesKt.to(Mannequin.class, "player"),
         TuplesKt.to(Pillager.class, "pillager"),
         TuplesKt.to(Player.class, "player")
      };
      entries = MapsKt.mapOf(pairs);
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final String text;
      public final int count;
      public final MutableState uiState;
      public final List items;
      public final List secondaryItems;

      public AsyncTask(String text2, int count2, MutableState uiState2, List items2, List secondaryItems2, Continuation continuation) {
         super(2, continuation);
         this.text = text2;
         this.count = count2;
         this.uiState = uiState2;
         this.items = items2;
         this.secondaryItems = secondaryItems2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object item;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               item = (ImageBitmap)AssetImageLoader.getEntriesMap().get(this.text);
               if (item != null) {
                  ImageBitmap imageBitmap = (ImageBitmap)item;
                  int count2 = this.count;
                  MutableState uiState2 = this.uiState;
                  AssetImageLoader.updateUiStateSecondary(uiState2, ComposeGraphicsReflectBridge.BitmapPainterKt_BitmapPainter_QZhYCtY$default(imageBitmap, 0L, 0L, count2, 6, null));
                  return Unit.INSTANCE;
               }

               item = Dispatchers.getDefault();
               Function2 secondaryAsyncTask = new AssetImageLoader.AsyncTask.SecondaryAsyncTask(this.items, this.secondaryItems, null);
               Continuation continuation = this;
               this.label = 1;
               item = BuildersKt.withContext((CoroutineContext)item, secondaryAsyncTask, continuation);
               if (item == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               item = obj;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         item = (ImageBitmap)item;
         if ((ImageBitmap)item == null) {
            return Unit.INSTANCE;
         } else {
            ImageBitmap imageBitmap2 = (ImageBitmap)item;
            AssetImageLoader.getEntriesMap().put(this.text, imageBitmap2);
            AssetImageLoader.updateUiStateSecondary(this.uiState, ComposeGraphicsReflectBridge.BitmapPainterKt_BitmapPainter_QZhYCtY$default(imageBitmap2, 0L, 0L, this.count, 6, null));
            return Unit.INSTANCE;
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new AssetImageLoader.AsyncTask(this.text, this.count, this.uiState, this.items, this.secondaryItems, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((AssetImageLoader.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public Object receiver;
         public final List items;
         public final List secondaryItems;

         public SecondaryAsyncTask(List items2, List secondaryItems2, Continuation continuation) {
            super(2, continuation);
            this.items = items2;
            this.secondaryItems = secondaryItems2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            CoroutineScope receiver2 = (CoroutineScope)this.receiver;
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  Iterable items2 = this.items;
                  List secondaryItems2 = this.secondaryItems;
                  Iterator it = items2.iterator();

                  ImageBitmap imageBitmap;
                  while (true) {
                     if (!it.hasNext()) {
                        imageBitmap = null;
                        break;
                     }

                     String str = (String)it.next();
                     Iterator it2 = secondaryItems2.iterator();

                     while (true) {
                        if (it2.hasNext()) {
                           IconSource iconSource = (IconSource)it2.next();
                           byte[] byteVals = AssetImageLoader.resolveCodeArray(iconSource.getFolder(), str);
                           if (byteVals != null) {
                              byte[] byteVals2 = byteVals;
                              if (iconSource.isSkin()) {
                                 imageBitmap = AssetImageLoader.resolveImageBitmapSecondary(byteVals2);
                              } else {
                                 Object item;
                                 try {
                                    item = KotlinResultUtils.of(NebulaComposeImage.COMPANION.resolveNebulaComposeImageAlt(byteVals2));
                                 } catch (Throwable throwable) {
                                    item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                                 }

                                 imageBitmap = (ImageBitmap)(KotlinResultUtils.isFailure(item) ? null : item);
                              }
                           } else {
                              imageBitmap = null;
                           }

                           ImageBitmap imageBitmap2 = imageBitmap;
                           if (imageBitmap2 == null) {
                              continue;
                           }

                           imageBitmap = imageBitmap2;
                           break;
                        }

                        imageBitmap = null;
                        break;
                     }

                     ImageBitmap imageBitmap3 = imageBitmap;
                     if (imageBitmap3 != null) {
                        imageBitmap = imageBitmap3;
                        break;
                     }
                  }

                  return imageBitmap;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            AssetImageLoader.AsyncTask.SecondaryAsyncTask secondaryAsyncTask = new AssetImageLoader.AsyncTask.SecondaryAsyncTask(this.items, this.secondaryItems, continuation);
            secondaryAsyncTask.receiver = obj;
            return secondaryAsyncTask;
         }

         public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AssetImageLoader.AsyncTask.SecondaryAsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }
}
