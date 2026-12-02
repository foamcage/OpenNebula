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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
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
import zip.nebula.client.NebulaClient;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class AssetTempExtractor {
    public static final AssetTempExtractor INSTANCE = new AssetTempExtractor();
    public static final Duration COOLDOWN_DURATION = Duration.ofMinutes(10L);
    public static final Lazy lazyValue = LazyKt.lazy((Function0) AssetTempExtractor::resolvePath);

    private Path getPath() {
        return (Path) lazyValue.getValue();
    }

    public final Object resolveText(String str, String str2, Continuation continuation) {
        AssetTempExtractor.SuspendContinuation suspendContinuation;
        if (continuation instanceof AssetTempExtractor.SuspendContinuation existing
            && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            suspendContinuation = existing;
        } else {
            suspendContinuation = new AssetTempExtractor.SuspendContinuation(this, continuation);
        }

        Object result = suspendContinuation.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch (suspendContinuation.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                validateSingleFileName(str2);
                suspendContinuation.payload = str;
                suspendContinuation.primaryPayload = str2;
                suspendContinuation.count = 1;
                obj = AssetRepository.INSTANCE.executeAsyncAlt(str, suspendContinuation);
                if (obj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                str2 = (String) suspendContinuation.primaryPayload;
                str = (String) suspendContinuation.payload;
                ResultKt.throwOnFailure(result);
                obj = result;
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }

        Pair pair = (Pair) obj;
        String cacheId = (String) pair.component1();
        byte[] byteVals = (byte[]) pair.component2();
        try {
            return this.extractSingleFile(this.resolveAssetBaseName(str), cacheId, str2, byteVals);
        } finally {
            KotlinStdlib.fillBytes(byteVals, (byte) 0, 0, 0, 6);
        }
    }

    private static void validateSingleFileName(String fileName) {
        boolean invalid = fileName.isEmpty()
            || KotlinStdlib.containsChar(fileName, '/', false, 2)
            || KotlinStdlib.containsChar(fileName, '\\', false, 2)
            || Objects.equals(fileName, ".")
            || Objects.equals(fileName, "..");
        if (invalid) {
            throw new IllegalArgumentException("Failed requirement.");
        }
    }

    public static final boolean isInvalidAssetArchiveEntry(AssetArchiveReader assetArchiveReader, String str, Path path) {
        return assetArchiveReader.isTextAlt(str, path);
    }

    public static final boolean isTransformCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    private void deleteDirectoryTree(Path rootPath) {
        List<Path> reversedPaths;
        try {
            Stream<Path> walkStream = Files.walk(rootPath);
            Throwable walkErr = null;
            try {
                reversedPaths = CollectionsKt.asReversedMutable(walkStream.toList());
            } catch (Throwable t) {
                walkErr = t;
                throw t;
            } finally {
                AutoCloseableKt.closeFinally(walkStream, walkErr);
            }
        } catch (IOException | RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to walk temp directory for cleanup: {}", rootPath, ex);
            return;
        }

        for (Path entry : reversedPaths) {
            try {
                Files.deleteIfExists(entry);
            } catch (IOException | RuntimeException ex) {
                NebulaClient.INSTANCE.getLOGGER().debug("Failed to delete temp path: {}", entry, ex);
            }
        }
    }

    private String resolveAssetBaseName(String str) {
        String fileName = KotlinReflectBridge.StringsKt_substringAfterLast$default_2(str, '/', null, 2, null);
        return KotlinStringUtils.substringBeforeLast(fileName, '.');
    }

    public static final Path resolvePath() {
        try {
            Path tmpRoot = Path.of(System.getProperty("java.io.tmpdir"));
            if (SystemUtils.IS_OS_WINDOWS) {
                return Files.createDirectories(tmpRoot.resolve("nebula"));
            }
            String userName = System.getProperty("user.name");
            Path userDir = tmpRoot.resolve("nebula-" + userName);
            if (!Files.exists(userDir, LinkOption.NOFOLLOW_LINKS)) {
                try {
                    FileAttribute<?> ownerPerms = PosixFilePermissions.asFileAttribute(
                        PosixFilePermissions.fromString("rwx------")
                    );
                    Files.createDirectory(userDir, ownerPerms);
                } catch (FileAlreadyExistsException ex) {
                    NebulaClient.INSTANCE.getLOGGER().debug("Temp directory already created concurrently: {}", userDir, ex);
                }
            }
            boolean ownedDirectory = Files.isDirectory(userDir, LinkOption.NOFOLLOW_LINKS)
                && Objects.equals(Files.getOwner(userDir, LinkOption.NOFOLLOW_LINKS).getName(), userName);
            if (!ownedDirectory) {
                throw new IllegalStateException("Native asset directory is not owned by the current user");
            }
            return userDir;
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    private Path extractSingleFile(String assetName, String cacheId, String targetFileName, byte[] byteVals) {
        Path versionDir = this.ensureVersionDirectory(assetName, cacheId);
        Path outputFile = versionDir.resolve(targetFileName);
        this.writeAtomicallyIfMissingOrChanged(
            outputFile,
            (Function1) out -> {
                try {
                    return AssetTempExtractor.resolveByte(byteVals, (OutputStream) out);
                } catch (Throwable ex) {
                    throw KotlinResultUtils.sneakyThrow(ex);
                }
            },
            (Function0) () -> AssetTempExtractor.isPath(outputFile, byteVals)
        );
        this.pruneDirectoryAndSiblings(versionDir, SetsKt.setOf(outputFile));
        return versionDir;
    }

    private Path ensureVersionDirectory(String assetName, String cacheId) {
        try {
            return Files.createDirectories(this.getPath().resolve(assetName).resolve(cacheId));
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    private void pruneDirectoryAndSiblings(Path versionDir, Set<Path> retainedFiles) {
        this.pruneUnretainedEntries(versionDir, retainedFiles);
        try {
            Files.setLastModifiedTime(versionDir, FileTime.fromMillis(System.currentTimeMillis()));
        } catch (IOException | RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to touch version directory timestamp: {}", versionDir, ex);
        }
        this.pruneStaleSiblingVersions(versionDir);
    }

    public static final boolean isPath(Path path, byte[] byteVals) {
        try {
            return Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)
                && Arrays.equals(Files.readAllBytes(path), byteVals);
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    public final Object resolveText(String str, Continuation continuation) {
        AssetTempExtractor.PrimarySuspendContinuation cont;
        if (continuation instanceof AssetTempExtractor.PrimarySuspendContinuation existing
            && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            cont = existing;
        } else {
            cont = new AssetTempExtractor.PrimarySuspendContinuation(this, continuation);
        }

        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object obj;
        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                cont.payload = str;
                cont.count = 1;
                obj = AssetRepository.INSTANCE.executeAsyncAlt(str, cont);
                if (obj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                str = (String) cont.payload;
                ResultKt.throwOnFailure(result);
                obj = result;
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }

        Pair pair = (Pair) obj;
        String cacheId = (String) pair.component1();
        byte[] byteVals = (byte[]) pair.component2();
        return this.extractNativeArchive(this.resolveAssetBaseName(str), cacheId, byteVals);
    }

    private void writeAtomicallyIfMissingOrChanged(Path targetPath, Function1 writer, Function0 validator) {
        try {
            if ((Boolean) validator.invoke()) {
                return;
            }
            Path tempFile = Files.createTempFile(targetPath.getParent(), ".extract-", ".tmp");
            try {
                writeTempStream(tempFile, writer);
                moveTempToTarget(tempFile, targetPath, validator);
            } finally {
                Files.deleteIfExists(tempFile);
            }
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    private static void writeTempStream(Path tempFile, Function1 writer) throws IOException {
        Closeable out = Files.newOutputStream(tempFile);
        Throwable writeErr = null;
        try {
            writer.invoke(out);
        } catch (Throwable t) {
            writeErr = t;
            throw t;
        } finally {
            CloseableKt.closeFinally(out, writeErr);
        }
    }

    private static void moveTempToTarget(Path tempFile, Path targetPath, Function0 validator) throws IOException {
        try {
            CopyOption[] options = new CopyOption[]{StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING};
            Files.move(tempFile, targetPath, options);
        } catch (IOException ioEx) {
            if (!(Boolean) validator.invoke()) {
                throw ioEx;
            }
        }
    }

    private void ensureSymlinkTarget(Path linkPath, Path targetRelPath) {
        try {
            if (Files.isSymbolicLink(linkPath) && Objects.equals(Files.readSymbolicLink(linkPath), targetRelPath)) {
                return;
            }
            Files.deleteIfExists(linkPath);
            try {
                Files.createSymbolicLink(linkPath, targetRelPath);
            } catch (FileAlreadyExistsException ex) {
                if (!Files.isSymbolicLink(linkPath) || !Objects.equals(Files.readSymbolicLink(linkPath), targetRelPath)) {
                    throw ex;
                }
            }
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    public static final Unit resolveByte(byte[] byteVals, OutputStream outputStream) {
        try {
            outputStream.write(byteVals);
            return Unit.INSTANCE;
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    private void pruneUnretainedEntries(Path dir, Set<Path> retainedFiles) {
        try {
            List<Path> children;
            Stream<Path> listStream = Files.list(dir);
            Throwable listErr = null;
            try {
                children = listStream.toList();
            } catch (Throwable t) {
                listErr = t;
                throw t;
            } finally {
                AutoCloseableKt.closeFinally(listStream, listErr);
            }

            for (Path child : children) {
                if (Files.isDirectory(child, LinkOption.NOFOLLOW_LINKS)) {
                    this.pruneUnretainedEntries(child, retainedFiles);
                } else if (!retainedFiles.contains(child) && !this.isActiveTempExtractFile(child)) {
                    Files.deleteIfExists(child);
                }
            }
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    private void pruneStaleSiblingVersions(Path activeVersionDir) {
        List<Path> siblings;
        try {
            Stream<Path> stream = Files.list(activeVersionDir.getParent());
            Throwable listErr = null;
            try {
                Function1 filterFn = candidate -> AssetTempExtractor.isPathAlt(activeVersionDir, (Path) candidate);
                siblings = stream.filter((Predicate<Path>) arg -> AssetTempExtractor.isTransformCallback(filterFn, arg)).toList();
            } catch (Throwable t) {
                listErr = t;
                throw t;
            } finally {
                AutoCloseableKt.closeFinally(stream, listErr);
            }
        } catch (IOException | RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to list sibling version directories for {}", activeVersionDir, ex);
            return;
        }

        for (Path sibling : siblings) {
            if (!this.isRecentlyModifiedOrDefaultTrue(sibling)) {
                this.deleteDirectoryTree(sibling);
            }
        }
    }

    private boolean isActiveTempExtractFile(Path path) {
        if (!PathsKt.getName(path).startsWith(".extract-")) {
            return false;
        }
        return this.isRecentlyModifiedOrDefaultTrue(path);
    }

    private boolean isRecentlyModifiedOrDefaultTrue(Path path) {
        try {
            return this.isRecentlyModified(path);
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Could not read last-modified timestamp for {}", path, ex);
            return true;
        }
    }

    public static final boolean isPathAlt(Path path, Path path2) {
        return !Objects.equals(path2, path);
    }

    public static final Unit resolveMissingNative(AssetArchiveReader assetArchiveReader, String str, OutputStream outputStream) {
        if (!assetArchiveReader.isText(str, outputStream)) {
            throw new IllegalStateException("Missing native archive entry");
        }
        return Unit.INSTANCE;
    }

    private Path extractNativeArchive(String assetName, String cacheId, byte[] archiveBytes) {
        Closeable readerCloseable = new AssetArchiveReader(archiveBytes, true);
        Throwable closeErr = null;
        try {
            AssetArchiveReader reader = (AssetArchiveReader) readerCloseable;
            Path targetDir = INSTANCE.ensureVersionDirectory(assetName, cacheId);
            Map<String, Path> entries = buildValidatedEntryMap(reader, targetDir);
            HashSet<Path> allTargets = CollectionsKt.toHashSet(entries.values());
            Map<Path, Path> symlinks = collectValidatedSymlinks(reader, targetDir, entries);
            verifyNoSymlinkParentsOrCycles(targetDir, entries, symlinks, allTargets);
            writeArchiveEntriesAndSymlinks(reader, entries, symlinks);
            INSTANCE.pruneDirectoryAndSiblings(targetDir, allTargets);
            return targetDir;
        } catch (Throwable t) {
            closeErr = t;
            throw KotlinResultUtils.sneakyThrow(t);
        } finally {
            CloseableKt.closeFinally(readerCloseable, closeErr);
        }
    }

    private static Map<String, Path> buildValidatedEntryMap(AssetArchiveReader reader, Path targetDir) {
        Iterable trackedSet = reader.getTrackedSet();
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(trackedSet, 10)), 16);
        Map<String, Path> entryMap = new LinkedHashMap<>(capacity);
        for (Object item : trackedSet) {
            String entryName = (String) item;
            Path resolved = targetDir.resolve(entryName).normalize();
            if (!resolved.startsWith(targetDir) || Objects.equals(resolved, targetDir)) {
                throw new IllegalArgumentException("Invalid native archive entry");
            }
            entryMap.put(entryName, resolved);
        }
        return entryMap;
    }

    private static Map<Path, Path> collectValidatedSymlinks(
        AssetArchiveReader reader,
        Path targetDir,
        Map<String, Path> entries
    ) {
        Map<Path, Path> symlinks = new LinkedHashMap<>();
        for (Entry<String, Path> entry : entries.entrySet()) {
            String rawLink = reader.formatText(entry.getKey());
            if (rawLink == null) {
                continue;
            }
            if (rawLink.isEmpty()
                || KotlinStdlib.containsChar(rawLink, '\\', false, 2)
                || KotlinStdlib.containsChar(rawLink, ':', false, 2)) {
                throw new IllegalArgumentException("Invalid native symlink target");
            }
            Path linkTarget = Path.of(rawLink);
            Path linkFile = entry.getValue();
            Path normalizedTarget = linkFile.getParent().resolve(linkTarget).normalize();
            if (linkTarget.isAbsolute() || !normalizedTarget.startsWith(targetDir)) {
                throw new IllegalArgumentException("Native symlink escapes extraction directory");
            }
            symlinks.put(linkFile, linkFile.getParent().relativize(normalizedTarget));
        }
        return symlinks;
    }

    private static void verifyNoSymlinkParentsOrCycles(
        Path targetDir,
        Map<String, Path> entries,
        Map<Path, Path> symlinks,
        Set<Path> allTargets
    ) {
        for (Path entryPath : entries.values()) {
            for (Path parent = entryPath.getParent(); !Objects.equals(parent, targetDir); parent = parent.getParent()) {
                if (symlinks.containsKey(parent)) {
                    throw new IllegalArgumentException("Native archive entry has a symlink parent");
                }
            }
        }
        for (Path startLink : symlinks.keySet()) {
            Set<Path> visited = new LinkedHashSet<>();
            Path cursor = startLink;
            while (symlinks.containsKey(cursor)) {
                if (!visited.add(cursor)) {
                    throw new IllegalArgumentException("Cyclic native symlink");
                }
                cursor = cursor.getParent().resolve((Path) MapsKt.getValue(symlinks, cursor)).normalize();
            }
            if (!allTargets.contains(cursor)) {
                throw new IllegalArgumentException("Missing native symlink target");
            }
        }
    }

    private static void writeArchiveEntriesAndSymlinks(
        AssetArchiveReader reader,
        Map<String, Path> entries,
        Map<Path, Path> symlinks
    ) throws IOException {
        for (Entry<String, Path> entry : entries.entrySet()) {
            String key = entry.getKey();
            Path targetPath = entry.getValue();
            Files.createDirectories(targetPath.getParent());
            if (!symlinks.containsKey(targetPath)) {
                INSTANCE.writeAtomicallyIfMissingOrChanged(
                    targetPath,
                    (Function1) out -> {
                        try {
                            return AssetTempExtractor.resolveMissingNative(reader, key, (OutputStream) out);
                        } catch (Throwable ex) {
                            throw KotlinResultUtils.sneakyThrow(ex);
                        }
                    },
                    (Function0) () -> AssetTempExtractor.isInvalidAssetArchiveEntry(reader, key, targetPath)
                );
            }
        }
        for (Entry<Path, Path> symlink : symlinks.entrySet()) {
            INSTANCE.ensureSymlinkTarget(symlink.getKey(), symlink.getValue());
        }
    }

    private boolean isRecentlyModified(Path path) {
        try {
            long modifiedMillis = Files.getLastModifiedTime(path, LinkOption.NOFOLLOW_LINKS).toMillis();
            return System.currentTimeMillis() - modifiedMillis < COOLDOWN_DURATION.toMillis();
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    public static final class SuspendContinuation extends ContinuationImpl {
        public Object payload;
        public Object primaryPayload;
        public Object result;
        public final AssetTempExtractor this$0;
        public int count;

        public SuspendContinuation(AssetTempExtractor this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.resolveText(null, null, this);
        }
    }

    public static final class PrimarySuspendContinuation extends ContinuationImpl {
        public Object payload;
        public Object result;
        public final AssetTempExtractor this$0;
        public int count;

        public PrimarySuspendContinuation(AssetTempExtractor this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.resolveText(null, this);
        }
    }
}
