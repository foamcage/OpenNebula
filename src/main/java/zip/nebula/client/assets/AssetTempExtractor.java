package zip.nebula.client.assets;

import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.CopyOption;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.io.CloseableKt;
import kotlin.io.path.PathsKt;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import org.apache.commons.lang3.SystemUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AssetTempExtractor {

    public static final AssetTempExtractor INSTANCE = new AssetTempExtractor();

    public static final Duration COOLDOWN_DURATION = Duration.ofMinutes(10L);

    public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) AssetTempExtractor::resolvePath));

    private Path getPath() {
        Lazy lazy = lazyValue;
        return (Path) lazy.getValue();
    }

    public final Object resolveText(String str, String str2, Continuation continuation) {
        AssetTempExtractor.SuspendContinuation suspendContinuation;
        label97: {
            if (continuation instanceof AssetTempExtractor.SuspendContinuation) {
                suspendContinuation = (AssetTempExtractor.SuspendContinuation) continuation;
                if ((suspendContinuation.count & -2147483648) != 0) {
                    suspendContinuation.count -= Integer.MIN_VALUE;
                    break label97;
                }
            }
            suspendContinuation = new AssetTempExtractor.SuspendContinuation(this, continuation);
        }
        Object result = suspendContinuation.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch(suspendContinuation.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                if (str2.length() <= 0 || KotlinStdlib.containsChar(str2, '/', false, 2) || KotlinStdlib.containsChar(str2, '\\', false, 2) || Objects.equals(str2, ".") || Objects.equals(str2, "..")) {
                    String text = "Failed requirement.";
                    throw new IllegalArgumentException(text.toString());
                }
                obj = AssetRepository.INSTANCE;
                suspendContinuation.payload = str;
                suspendContinuation.primaryPayload = str2;
                suspendContinuation.count = 1;
                obj = (AssetRepository) ((AssetRepository)(obj)).executeAsyncAlt(str, suspendContinuation);
                if (obj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                str2 = (String) suspendContinuation.primaryPayload;
                str = (String) suspendContinuation.payload;
                ResultKt.throwOnFailure(result);
                obj = (AssetRepository) result;
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        Pair pair = (Pair) obj;
        String text2 = (String) pair.component1();
        byte[] byteVals = (byte[]) pair.component2();
        Path path;
        try {
            path = this.resolvePath(this.resolveText(str), text2, str2, byteVals);
        } finally {
            KotlinStdlib.fillBytes(byteVals, (byte) 0, 0, 0, 6);
        }
        return path;
    }

    public static final boolean isInvalidAssetArchiveEntry(AssetArchiveReader assetArchiveReader, String str, Path path) {
        return assetArchiveReader.isTextAlt(str, path);
    }

    public static final boolean isTransformCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    private void processPath(Path path) {
        Object obj;
        try {
            obj = this;
            AutoCloseable autoCloseable = Files.walk(path);
            Throwable ex = null;
            List list;
            try {
                Stream stream = (Stream) autoCloseable;
                list = CollectionsKt.asReversedMutable(stream.toList());
            } catch (Throwable throwable) {
                ex = throwable;
                throw throwable;
            } finally {
                AutoCloseableKt.closeFinally(autoCloseable, ex);
            }
            obj = KotlinResultUtils.of(list);
        } catch (Throwable throwable2) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
        }
        Object var5_default = CollectionsKt.emptyList();
        for (Object var5_item : (List) (KotlinResultUtils.isFailure(obj) ? var5_default : obj)) {
            try {
                Object assetTempExtractor = this;
                assetTempExtractor = KotlinResultUtils.of(Files.deleteIfExists((Path) var5_item));
            } catch (Throwable throwable3) {
                Object item = KotlinResultUtils.of(ResultKt.createFailure(throwable3));
            }
        }
    }

    private String resolveText(String str) {
        return KotlinStringUtils.substringBeforeLast(KotlinReflectBridge.StringsKt_substringAfterLast$default_2(str, '/', null, 2, null), '.');
    }

    public static final Path resolvePath() {
      try {
        boolean flag = false;
        Path path = Path.of(System.getProperty("java.io.tmpdir"));
        Path path2;
        if (SystemUtils.IS_OS_WINDOWS) {
            path2 = Files.createDirectories(path.resolve("nebula"));
        } else {
            String property = System.getProperty("user.name");
            Path path3 = path.resolve("nebula-" + property);
            try {
                FileAttribute[] fileAttributes = new FileAttribute[] { PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rwx------")) };
                Files.createDirectory(path3, fileAttributes);
            } catch (FileAlreadyExistsException ex) {
            }
            label29: {
                LinkOption[] linkOptions = new LinkOption[] { LinkOption.NOFOLLOW_LINKS };
                if (Files.isDirectory(path3, linkOptions)) {
                    linkOptions = new LinkOption[] { LinkOption.NOFOLLOW_LINKS };
                    if (Objects.equals(Files.getOwner(path3, linkOptions).getName(), property)) {
                        flag = true;
                        break label29;
                    }
                }
                flag = false;
            }
            if (!flag) {
                String str = "Native asset directory is not owned by the current user";
                throw new IllegalStateException(str.toString());
            }
            path2 = path3;
        }
        return path2;
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    private Path resolvePath(String str, String str2, String str3, byte[] byteVals) {
        Path path = this.resolvePath(str, str2);
        Path path2 = path.resolve(str3);
        this.processExtract(path2, ((kotlin.jvm.functions.Function1) outputStream -> { try { return AssetTempExtractor.resolveByte(byteVals, (java.io.OutputStream) outputStream); } catch (Throwable _ex) { throw KotlinResultUtils.sneakyThrow(_ex); } }), ((kotlin.jvm.functions.Function0) () -> AssetTempExtractor.isPath(path2, byteVals)));
        this.processPath(path, SetsKt.setOf(path2));
        return path;
    }

    private Path resolvePath(String str, String str2) {
      try {
        return Files.createDirectories(this.getPath().resolve(str).resolve(str2));
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    private void processPath(Path path, Set set) {
        this.processPathPrimary(path, set);
        try {
            Object assetTempExtractor = this;
            assetTempExtractor = KotlinResultUtils.of(Files.setLastModifiedTime(path, FileTime.fromMillis(System.currentTimeMillis())));
        } catch (Throwable throwable) {
            Object obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        this.processPathPrimary(path);
    }

    public static final boolean isPath(Path path, byte[] byteVals) {
      try {
        LinkOption[] linkOptions = new LinkOption[] { LinkOption.NOFOLLOW_LINKS };
        return Files.isRegularFile(path, linkOptions) && Arrays.equals(Files.readAllBytes(path), byteVals);
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public final Object resolveText(String str, Continuation continuation) {
        AssetTempExtractor.PrimarySuspendContinuation primarySuspendContinuation;
        label27: {
            if (continuation instanceof AssetTempExtractor.PrimarySuspendContinuation) {
                primarySuspendContinuation = (AssetTempExtractor.PrimarySuspendContinuation) continuation;
                if ((primarySuspendContinuation.count & -2147483648) != 0) {
                    primarySuspendContinuation.count -= Integer.MIN_VALUE;
                    break label27;
                }
            }
            primarySuspendContinuation = new AssetTempExtractor.PrimarySuspendContinuation(this, continuation);
        }
        Object result = primarySuspendContinuation.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch(primarySuspendContinuation.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                obj = AssetRepository.INSTANCE;
                primarySuspendContinuation.payload = str;
                primarySuspendContinuation.count = 1;
                obj = (AssetRepository) ((AssetRepository)(obj)).executeAsyncAlt(str, primarySuspendContinuation);
                if (obj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                str = (String) primarySuspendContinuation.payload;
                ResultKt.throwOnFailure(result);
                obj = (AssetRepository) result;
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        Pair pair = (Pair) obj;
        String text = (String) pair.component1();
        byte[] byteVals = (byte[]) pair.component2();
        return this.resolvePath(this.resolveText(str), text, byteVals);
    }

    private void processExtract(Path path, Function1 callback, Function0 action) {
      try {
        if (!(Boolean) action.invoke()) {
            Path path2 = Files.createTempFile(path.getParent(), ".extract-", ".tmp");
            try {
                Closeable closeable = Files.newOutputStream(path2);
                Throwable ex = null;
                try {
                    Object obj = callback.invoke(closeable);
                } catch (Throwable throwable) {
                    ex = throwable;
                    throw throwable;
                } finally {
                    CloseableKt.closeFinally(closeable, ex);
                }
                try {
                    CopyOption[] copyOptions = new CopyOption[] { StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING };
                    Path path3 = Files.move(path2, path, copyOptions);
                } catch (IOException ioEx) {
                    if (!(Boolean) action.invoke()) {
                        throw ioEx;
                    }
                }
            } finally {
                Files.deleteIfExists(path2);
            }
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    private void processPathAlt(Path path, Path path2) {
      try {
        if (!Files.isSymbolicLink(path) || !Objects.equals(Files.readSymbolicLink(path), path2)) {
            Files.deleteIfExists(path);
            try {
                Files.createSymbolicLink(path, path2);
            } catch (FileAlreadyExistsException ex) {
                if (!Files.isSymbolicLink(path) || !Objects.equals(Files.readSymbolicLink(path), path2)) {
                    throw ex;
                }
            }
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final Unit resolveByte(byte[] byteVals, OutputStream outputStream) {
      try {
        outputStream.write(byteVals);
        return Unit.INSTANCE;
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    private void processPathPrimary(Path path, Set set) {
      try {
        AutoCloseable autoCloseable = Files.list(path);
        Throwable ex = null;
        List list;
        try {
            Stream stream = (Stream) autoCloseable;
            list = stream.toList();
        } catch (Throwable throwable) {
            ex = throwable;
            throw throwable;
        } finally {
            AutoCloseableKt.closeFinally(autoCloseable, ex);
        }
        for (Path path2 : ((Iterable<java.nio.file.Path>)(list))) {
            LinkOption[] linkOptions = new LinkOption[] { LinkOption.NOFOLLOW_LINKS };
            if (Files.isDirectory(path2, linkOptions)) {
                this.processPathPrimary(path2, set);
            } else if (!set.contains(path2) && !this.isExtract(path2)) {
                Files.deleteIfExists(path2);
            }
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    private void processPathPrimary(Path path2) {
        Object obj;
        try {
            obj = this;
            AutoCloseable autoCloseable = Files.list(path2.getParent());
            Throwable ex = null;
            List list;
            try {
                Stream stream = (Stream) autoCloseable;
                final kotlin.jvm.functions.Function1 captured1 = path -> { try { return AssetTempExtractor.isPathAlt(path2, (java.nio.file.Path) path); } catch (Throwable _ex) { throw KotlinResultUtils.sneakyThrow(_ex); } };
                list = stream.filter(((java.util.function.Predicate) arg -> AssetTempExtractor.isTransformCallback(captured1, arg))).toList();
            } catch (Throwable throwable) {
                ex = throwable;
                throw throwable;
            } finally {
                AutoCloseableKt.closeFinally(autoCloseable, ex);
            }
            obj = KotlinResultUtils.of(list);
        } catch (Throwable throwable2) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
        }
        Object var5_default = CollectionsKt.emptyList();
        for (Object var5_item : (List) (KotlinResultUtils.isFailure(obj) ? var5_default : obj)) {
            Object item;
            try {
                item = this;
                item = KotlinResultUtils.of(((AssetTempExtractor) item).isPath((Path) var5_item));
            } catch (Throwable throwable3) {
                item = KotlinResultUtils.of(ResultKt.createFailure(throwable3));
            }
            item = true;
            if (!(Boolean) (KotlinResultUtils.isFailure(item) ? item : item)) {
                this.processPath((Path) obj);
            }
        }
    }

    private boolean isExtract(Path path) {
        if (PathsKt.getName(path).startsWith(".extract-")) {
            Object obj;
            try {
                obj = this;
                obj = KotlinResultUtils.of(((AssetTempExtractor) obj).isPath(path));
            } catch (Throwable throwable) {
                obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            obj = true;
            if ((Boolean) (KotlinResultUtils.isFailure(obj) ? obj : obj)) {
                return true;
            }
        }
        return false;
    }

    public static final boolean isPathAlt(Path path, Path path2) {
        return !Objects.equals(path2, path);
    }

    public static final Unit resolveMissingNative(AssetArchiveReader assetArchiveReader, String str, OutputStream outputStream) {
        if (!assetArchiveReader.isText(str, outputStream)) {
            String text = "Missing native archive entry";
            throw new IllegalStateException(text.toString());
        } else {
            return Unit.INSTANCE;
        }
    }

    private Path resolvePath(String str, String str2, byte[] byteVals) {
        Path path = null;
        Closeable assetArchiveReader = new AssetArchiveReader(byteVals, true);
        Throwable ex = null;
        Path path2;
        try {
            AssetArchiveReader assetArchiveReader2 = (AssetArchiveReader) assetArchiveReader;
            Path path3 = INSTANCE.resolvePath(str, str2);
            Iterable trackedSet = assetArchiveReader2.getTrackedSet();
            LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(trackedSet, 10)), 16));
            Map map2 = map;
            for (Object item : trackedSet) {
                String text = (String) item;
                Path path4 = path3.resolve(text).normalize();
                map2.put(item, path4);
            }
            trackedSet = map2.values();
            boolean matched;
            if (trackedSet instanceof Collection && ((Collection) trackedSet).isEmpty()) {
                matched = true;
            } else {
                Iterator it = trackedSet.iterator();
                matched = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    Path path5 = (Path) obj;
                    if (!path5.startsWith(path3) || Objects.equals(path5, path3)) {
                        matched = false;
                        break;
                    }
                }
            }
            if (!matched) {
                String text2 = "Invalid native archive entry";
                throw new IllegalArgumentException(text2.toString());
            }
            HashSet set = CollectionsKt.toHashSet(map2.values());
            Map map3 = new LinkedHashMap();
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
                String key = (String) entry.getKey();
                Path value = (Path) entry.getValue();
                String text3 = assetArchiveReader2.formatText(key);
                if (text3 != null) {
                    String text4 = text3;
                    if (text4.length() <= 0 || KotlinStdlib.containsChar(text4, '\\', false, 2) || KotlinStdlib.containsChar(text4, ':', false, 2)) {
                        String text5 = "Invalid native symlink target";
                        throw new IllegalArgumentException(text5.toString());
                    }
                    Path path6 = Path.of(text4);
                    if (path6.isAbsolute() || !value.getParent().resolve(path6).normalize().startsWith(path3)) {
                        String text6 = "Native symlink escapes extraction directory";
                        throw new IllegalArgumentException(text6.toString());
                    }
                    map3.put(value, value.getParent().relativize(value.getParent().resolve(path6).normalize()));
                }
            }
            for (Path path7 : ((Iterable<java.nio.file.Path>)(map2.values()))) {
                for (Path parent = path7.getParent(); !Objects.equals(parent, path3); parent = parent.getParent()) {
                    if (map3.containsKey(parent)) {
                        String text7 = "Native archive entry has a symlink parent";
                        throw new IllegalArgumentException(text7.toString());
                    }
                }
            }
            for (Path path8 : ((Iterable<java.nio.file.Path>)(map3.keySet()))) {
                Set set2 = new LinkedHashSet();
                for (path = path8; map3.containsKey(path); path = path.getParent().resolve((Path) MapsKt.getValue(map3, path)).normalize()) {
                    if (!set2.add(path)) {
                        String text8 = "Cyclic native symlink";
                        throw new IllegalArgumentException(text8.toString());
                    }
                }
                if (!set.contains(path)) {
                    String text9 = "Missing native symlink target";
                    throw new IllegalArgumentException(text9.toString());
                }
            }
            for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
                String key2 = (String) entry2.getKey();
                Path value2 = (Path) entry2.getValue();
                Files.createDirectories(value2.getParent());
                if (!map3.containsKey(value2)) {
                    INSTANCE.processExtract(value2, ((kotlin.jvm.functions.Function1) outputStream -> { try { return AssetTempExtractor.resolveMissingNative(assetArchiveReader2, key2, (java.io.OutputStream) outputStream); } catch (Throwable _ex) { throw KotlinResultUtils.sneakyThrow(_ex); } }), ((kotlin.jvm.functions.Function0) () -> AssetTempExtractor.isInvalidAssetArchiveEntry(assetArchiveReader2, key2, value2)));
                }
            }
            for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(map3.entrySet()))) {
                Path key3 = (Path) entry3.getKey();
                Path value3 = (Path) entry3.getValue();
                INSTANCE.processPathAlt(key3, value3);
            }
            INSTANCE.processPath(path3, set);
            path2 = path3;
        } catch (Throwable throwable) {
            ex = throwable;
            throw KotlinResultUtils.sneakyThrow(throwable);
        } finally {
            CloseableKt.closeFinally(assetArchiveReader, ex);
        }
        return path2;
    }

    private boolean isPath(Path path) {
      try {
        LinkOption[] linkOptions = new LinkOption[] { LinkOption.NOFOLLOW_LINKS };
        long val = Files.getLastModifiedTime(path, linkOptions).toMillis();
        return System.currentTimeMillis() - val < COOLDOWN_DURATION.toMillis();
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final class SuspendContinuation extends ContinuationImpl {

        public Object payload;

        public Object primaryPayload;

        public Object result;

        public final AssetTempExtractor this$0;

        public int count;

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.resolveText(null, null, this);
        }

        public SuspendContinuation(AssetTempExtractor this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }
    }

    public static final class PrimarySuspendContinuation extends ContinuationImpl {

        public Object payload;

        public Object result;

        public final AssetTempExtractor this$0;

        public int count;

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.resolveText(null, this);
        }

        public PrimarySuspendContinuation(AssetTempExtractor this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }
    }
}
