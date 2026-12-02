package zip.nebula.client.ui.image;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.graphics.painter.BitmapPainter;
import androidx.compose.ui.graphics.painter.Painter;
import java.io.InputStream;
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
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class AssetImageLoader {
    private static final int SKIN_FACE_SIZE = 8;
    private static final int SKIN_HAT_MIN_WIDTH = 48;
    private static final int SKIN_HAT_OFFSET_X = 40;

    public static final ConcurrentHashMap<String, ImageBitmap> entriesMap = new ConcurrentHashMap<>();
    public static final List<IconSource> items;
    public static final Map<Class<?>, String> entries;

    static {
        IconSource[] iconSources = new IconSource[] {
            new IconSource("vanilla_mobs"),
            new IconSource("player_skins", true)
        };
        items = CollectionsKt.listOf(iconSources);
        @SuppressWarnings("rawtypes")
        Pair[] pairs = new Pair[] {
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
        @SuppressWarnings({"unchecked", "rawtypes"})
        Map<Class<?>, String> mappedEntries = (Map) MapsKt.mapOf((Pair[]) pairs);
        entries = mappedEntries;
    }

    private AssetImageLoader() {
    }

    private static ImageBitmap resolveImageBitmap(byte[] pngBytes) {
        Object decodedResult;
        try {
            decodedResult = KotlinResultUtils.of(ImageDecoderRegistry.INSTANCE.resolveTriple(pngBytes));
        } catch (Throwable throwable) {
            decodedResult = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }

        @SuppressWarnings("rawtypes")
        Triple decoded = (Triple) (KotlinResultUtils.isFailure(decodedResult) ? null : decodedResult);
        if (decoded == null) {
            return null;
        }

        int width = ((Number) decoded.component1()).intValue();
        int[] srcPixels = (int[]) decoded.component3();
        int[] facePixels = new int[SKIN_FACE_SIZE * SKIN_FACE_SIZE];
        for (int row = 0; row < SKIN_FACE_SIZE; row++) {
            for (int col = 0; col < SKIN_FACE_SIZE; col++) {
                int dstIndex = row * SKIN_FACE_SIZE + col;
                facePixels[dstIndex] = srcPixels[(SKIN_FACE_SIZE + row) * width + SKIN_FACE_SIZE + col];
                if (width >= SKIN_HAT_MIN_WIDTH) {
                    int hatPixel = srcPixels[(SKIN_FACE_SIZE + row) * width + SKIN_HAT_OFFSET_X + col];
                    facePixels[dstIndex] = ImagePixelBlender.blendArgbOver(hatPixel, facePixels[dstIndex]);
                }
            }
        }

        NebulaComposeImage composeImage = new NebulaComposeImage(SKIN_FACE_SIZE, SKIN_FACE_SIZE);
        composeImage.setCountArray(facePixels);
        return composeImage;
    }

    private static byte[] loadData(String folder, String assetName) {
        try {
            String resourcePath = "assets/nebula/images/" + folder + "/" + assetName + ".png";
            InputStream stream = NebulaClient.INSTANCE.getClass().getClassLoader().getResourceAsStream(resourcePath);
            if (stream == null) {
                return null;
            }
            try (InputStream managedStream = stream) {
                return managedStream.readAllBytes();
            }
        } catch (Throwable ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    private static List<String> resolveCandidateNames(String rawName, Class<?> entityClass) {
        String primaryName = KotlinStdlib.replaceChar(rawName.toLowerCase(Locale.ROOT).replace(" / ", "_"), ' ', '_', false, 4);
        String fallbackName = null;
        if (entityClass != null) {
            String mapped = entries.get(entityClass);
            if (mapped != null && !Objects.equals(mapped, primaryName)) {
                fallbackName = mapped;
            }
        }
        return CollectionsKt.listOfNotNull(new String[] {primaryName, fallbackName});
    }

    @Composable
    public static Painter renderPanel(String name, Class<?> entityClass, int filterQuality, Composer composer, int changed, int defaultFlags) {
        if ((defaultFlags & 2) != 0) {
            entityClass = null;
        }
        if ((defaultFlags & 4) != 0) {
            filterQuality = ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion);
        }
        int forwardedChanged = (changed & 14) | ((changed << 3) & 896) | ((changed << 3) & 7168);
        return renderPanel(name, items, entityClass, filterQuality, composer, forwardedChanged, 0);
    }

    @Composable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Painter renderPanel(
        String name,
        List sources,
        Class<?> entityClass,
        int filterQuality,
        Composer composer,
        int changed,
        int defaultFlags
    ) {
        if ((defaultFlags & 4) != 0) {
            entityClass = null;
        }
        if ((defaultFlags & 8) != 0) {
            filterQuality = ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion);
        }

        List<String> candidateNames = resolveCandidateNames(name, entityClass);
        Object rememberedFormatter = composer.rememberedValue();
        Function1 formatter;
        if (rememberedFormatter == Composer.Companion.getEmpty()) {
            formatter = iconSource -> resolveText((IconSource) iconSource);
            composer.updateRememberedValue(formatter);
        } else {
            formatter = (Function1) rememberedFormatter;
        }

        String cacheKey = KotlinStdlib.joinToString(sources, null, null, null, 0, null, formatter, 31)
            + "/"
            + KotlinStdlib.joinToString(candidateNames, null, null, null, 0, null, null, 63);

        boolean keyChanged = composer.changed(cacheKey);
        Object rememberedState = composer.rememberedValue();
        MutableState<BitmapPainter> painterState;
        if (!keyChanged && rememberedState != Composer.Companion.getEmpty()) {
            painterState = (MutableState<BitmapPainter>) rememberedState;
        } else {
            ImageBitmap cachedBitmap = entriesMap.get(cacheKey);
            BitmapPainter initialPainter = cachedBitmap != null
                ? ComposeGraphicsReflectBridge.BitmapPainterKt_BitmapPainter_QZhYCtY$default(cachedBitmap, 0L, 0L, filterQuality, 6, null)
                : null;
            painterState = ComposeStateUtils.mutableStateOf(initialPainter);
            composer.updateRememberedValue(painterState);
        }

        boolean qualityChanged = ((changed & 7168 ^ 3072) > 2048 && composer.changed(filterQuality)) || (changed & 3072) == 2048;
        boolean sourcesChanged = ((changed & 112 ^ 48) > 32 && composer.changedInstance(sources)) || (changed & 48) == 32;
        boolean effectInvalidated = composer.changed(cacheKey)
            | composer.changed(painterState)
            | qualityChanged
            | composer.changed(candidateNames)
            | sourcesChanged;

        Object rememberedTask = composer.rememberedValue();
        Function2 effectBlock;
        if (!effectInvalidated && rememberedTask != Composer.Companion.getEmpty()) {
            effectBlock = (Function2) rememberedTask;
        } else {
            effectBlock = new AsyncTask(cacheKey, filterQuality, painterState, candidateNames, sources, null);
            composer.updateRememberedValue(effectBlock);
        }

        EffectsKt.LaunchedEffect(cacheKey, effectBlock, composer, 0);
        return resolveBitmapPainter(painterState);
    }

    private static BitmapPainter resolveBitmapPainter(MutableState<BitmapPainter> state) {
        return state.getValue();
    }

    private static void updateUiState(MutableState<BitmapPainter> state, BitmapPainter painter) {
        state.setValue(painter);
    }

    public static CharSequence resolveText(IconSource iconSource) {
        return iconSource.getFolder() + ":" + iconSource.isSkin();
    }

    public static ConcurrentHashMap<String, ImageBitmap> getEntriesMap() {
        return entriesMap;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void updateUiStateSecondary(MutableState state, BitmapPainter painter) {
        updateUiState(state, painter);
    }

    public static byte[] resolveCodeArray(String folder, String assetName) {
        return loadData(folder, assetName);
    }

    public static ImageBitmap resolveImageBitmapSecondary(byte[] pngBytes) {
        return resolveImageBitmap(pngBytes);
    }

    static ImageBitmap loadFirstMatchingBitmap(List<?> candidateNames, List<?> iconSources) {
        for (Object nameObj : candidateNames) {
            String candidate = (String) nameObj;
            ImageBitmap match = loadBitmapFromSources(candidate, iconSources);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    private static ImageBitmap loadBitmapFromSources(String assetName, List<?> iconSources) {
        for (Object sourceObj : iconSources) {
            IconSource source = (IconSource) sourceObj;
            byte[] bytes = resolveCodeArray(source.getFolder(), assetName);
            if (bytes == null) {
                continue;
            }
            ImageBitmap decoded = decodeSourceBytes(source, bytes);
            if (decoded != null) {
                return decoded;
            }
        }
        return null;
    }

    private static ImageBitmap decodeSourceBytes(IconSource source, byte[] bytes) {
        if (source.isSkin()) {
            return resolveImageBitmapSecondary(bytes);
        }
        Object result;
        try {
            result = KotlinResultUtils.of(NebulaComposeImage.COMPANION.resolveNebulaComposeImageAlt(bytes));
        } catch (Throwable throwable) {
            result = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        return (ImageBitmap) (KotlinResultUtils.isFailure(result) ? null : result);
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final String text;
        public final int count;
        public final MutableState<?> uiState;
        public final List<?> items;
        public final List<?> secondaryItems;

        @SuppressWarnings("unchecked")
        public AsyncTask(
            String text,
            int count,
            MutableState<?> uiState,
            List<?> items,
            List<?> secondaryItems,
            Continuation<?> continuation
        ) {
            super(2, (Continuation<Object>) continuation);
            this.text = text;
            this.count = count;
            this.uiState = uiState;
            this.items = items;
            this.secondaryItems = secondaryItems;
        }

        @Override
        public Object invokeSuspend(Object result) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object loaded;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(result);
                    ImageBitmap cached = AssetImageLoader.getEntriesMap().get(this.text);
                    if (cached != null) {
                        BitmapPainter painter = ComposeGraphicsReflectBridge.BitmapPainterKt_BitmapPainter_QZhYCtY$default(
                            cached, 0L, 0L, this.count, 6, null
                        );
                        AssetImageLoader.updateUiStateSecondary(this.uiState, painter);
                        return Unit.INSTANCE;
                    }
                    CoroutineContext context = Dispatchers.getDefault();
                    Function2 worker = new SecondaryAsyncTask(this.items, this.secondaryItems, null);
                    this.label = 1;
                    loaded = BuildersKt.withContext(context, worker, this);
                    if (loaded == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(result);
                    loaded = result;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            ImageBitmap bitmap = (ImageBitmap) loaded;
            if (bitmap != null) {
                AssetImageLoader.getEntriesMap().put(this.text, bitmap);
                BitmapPainter painter = ComposeGraphicsReflectBridge.BitmapPainterKt_BitmapPainter_QZhYCtY$default(
                    bitmap, 0L, 0L, this.count, 6, null
                );
                AssetImageLoader.updateUiStateSecondary(this.uiState, painter);
            }
            return Unit.INSTANCE;
        }

        @Override
        @SuppressWarnings("rawtypes")
        public Continuation create(Object value, Continuation continuation) {
            return new AsyncTask(this.text, this.count, this.uiState, this.items, this.secondaryItems, continuation);
        }

        @SuppressWarnings("rawtypes")
        public Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return this.invokeCoroutine((CoroutineScope) scope, (Continuation<?>) continuation);
        }

        public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public int label;
            public Object receiver;
            public final List<?> items;
            public final List<?> secondaryItems;

            @SuppressWarnings("unchecked")
            public SecondaryAsyncTask(List<?> items, List<?> secondaryItems, Continuation<?> continuation) {
                super(2, (Continuation<Object>) continuation);
                this.items = items;
                this.secondaryItems = secondaryItems;
            }

            @Override
            public Object invokeSuspend(Object result) {
                if (this.label != 0) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(result);
                return AssetImageLoader.loadFirstMatchingBitmap(this.items, this.secondaryItems);
            }

            @Override
            @SuppressWarnings("rawtypes")
            public Continuation create(Object value, Continuation continuation) {
                SecondaryAsyncTask task = new SecondaryAsyncTask(this.items, this.secondaryItems, continuation);
                task.receiver = value;
                return task;
            }

            @SuppressWarnings("rawtypes")
            public Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object scope, Object continuation) {
                return this.invokeCoroutine((CoroutineScope) scope, (Continuation<?>) continuation);
            }
        }
    }
}
