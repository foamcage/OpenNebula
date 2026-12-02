package zip.nebula.client.util.pathfinding.engine.cache;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.LongRef;
import kotlin.sequences.SequencesKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.assets.AssetArchiveReader;
import zip.nebula.client.assets.AssetRepository;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;

/** Shipped world-cache archive installation, atomic file replacement, and legacy cache cleanup. */
public final class MapCacheArchiveManager {
    private static final File LEGACY_CACHE_DIR = new File("Nebula/Pathfinding/cache");

    private MapCacheArchiveManager() {
    }

    public static boolean isValidHlwFileName(String name) {
        return name.endsWith(".hlw")
                && !KotlinStdlib.containsChar(name, '/', false, 2)
                && !KotlinStdlib.containsChar(name, '\\', false, 2);
    }

    public static boolean isRevisionUpToDate(File cacheDir, List<String> revisionLines, String expectedRevision) {
        if (!Objects.equals(CollectionsKt.firstOrNull(revisionLines), expectedRevision)) {
            return false;
        }
        Iterable<String> mapNames = CollectionsKt.drop(revisionLines, 1);
        if (mapNames instanceof Collection<String> collection && collection.isEmpty()) {
            return true;
        }
        for (String mapName : mapNames) {
            if (!isValidHlwFileName(mapName) || !FilesKt.resolve(cacheDir, mapName).isFile()) {
                return false;
            }
        }
        return true;
    }

    public static List<String> readAllLinesOrEmpty(Path path) {
        Object result;
        try {
            result = KotlinResultUtils.of(Files.readAllLines(path));
        } catch (Throwable throwable) {
            result = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        List<String> fallback = CollectionsKt.emptyList();
        return (List<String>) (KotlinResultUtils.isFailure(result) ? fallback : result);
    }

    public static Unit installShippedArchive(
            File cacheDir,
            Path revisionMarkerPath,
            List<String> existingRevisionLines,
            Path legacyShippedMapsPath,
            String archiveRevision,
            AssetArchiveReader archiveReader
    ) {
        try {
            List<String> shippedEntries = collectValidHlwEntries(archiveReader);
            int installedCount = extractNewerShippedMaps(cacheDir, archiveReader, shippedEntries);
            List<String> presentMaps = collectPresentMapFiles(cacheDir, shippedEntries);

            List<String> markerLines = CollectionsKt.plus(CollectionsKt.listOf(archiveRevision), presentMaps);
            writeLinesAtomically(revisionMarkerPath, markerLines);
            evictStaleArchiveIfChanged(existingRevisionLines, legacyShippedMapsPath, archiveRevision);
            Files.deleteIfExists(legacyShippedMapsPath);

            NebulaClient.INSTANCE.getLOGGER().info(
                    "Installed " + installedCount + " of " + shippedEntries.size()
                            + " shipped pathfinder maps (the rest are no newer than the player's own)."
            );
            return Unit.INSTANCE;
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    private static List<String> collectValidHlwEntries(AssetArchiveReader archiveReader) {
        List<String> entries = new ArrayList<>();
        for (Object item : archiveReader.getTrackedSet()) {
            String name = (String) item;
            if (isValidHlwFileName(name)) {
                entries.add(name);
            }
        }
        return entries;
    }

    private static int extractNewerShippedMaps(
            File cacheDir,
            AssetArchiveReader archiveReader,
            List<String> shippedEntries
    ) throws IOException {
        int installedCount = 0;
        for (String entryName : shippedEntries) {
            if (installSingleShippedMap(cacheDir, archiveReader, entryName)) {
                if (++installedCount < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        return installedCount;
    }

    private static List<String> collectPresentMapFiles(File cacheDir, List<String> shippedEntries) {
        List<String> present = new ArrayList<>();
        for (String entryName : shippedEntries) {
            if (FilesKt.resolve(cacheDir, entryName).isFile()) {
                present.add(entryName);
            }
        }
        return present;
    }

    private static void evictStaleArchiveIfChanged(
            List<String> existingRevisionLines,
            Path legacyShippedMapsPath,
            String archiveRevision
    ) {
        String priorHeader = (String) CollectionsKt.firstOrNull(existingRevisionLines);
        if (priorHeader == null) {
            priorHeader = (String) CollectionsKt.firstOrNull(readAllLinesOrEmpty(legacyShippedMapsPath));
        }
        String priorSourceKey = priorHeader != null
                ? KotlinReflectBridge.StringsKt_substringBefore$default_2(priorHeader, ':', null, 2, null)
                : null;
        String currentSourceKey = KotlinReflectBridge.StringsKt_substringBefore$default_2(
                archiveRevision, ':', null, 2, null
        );
        if (priorSourceKey != null && !Objects.equals(priorSourceKey, currentSourceKey)) {
            AssetRepository.INSTANCE.matchesMatchPattern(priorSourceKey);
        }
    }

    public static boolean installSingleShippedMap(
            File cacheDir,
            AssetArchiveReader archiveReader,
            String entryName
    ) throws IOException {
        Path normalizedCacheRoot = cacheDir.toPath().normalize();
        Path targetPath = cacheDir.toPath().resolve(entryName).normalize();
        if (!Objects.equals(targetPath.getParent(), normalizedCacheRoot)) {
            throw new IllegalArgumentException("Invalid shipped map name");
        }
        Files.createDirectories(targetPath.getParent());
        Path tempFile = Files.createTempFile(targetPath.getParent(), "map-", ".tmp");
        try {
            extractArchiveEntryToTemp(archiveReader, entryName, tempFile);
            Integer shippedVersion = NativePathfinderBridge.INSTANCE.queryMapFileVersion(tempFile.toString());
            if (shippedVersion == null) {
                NebulaClient.INSTANCE.getLOGGER().warn(
                        "The shipped pathfinder map " + entryName + " is no map this pathfinder reads."
                );
                return false;
            }
            Integer existingVersion = NativePathfinderBridge.INSTANCE.queryMapFileVersion(targetPath.toString());
            if (existingVersion == null || existingVersion < shippedVersion) {
                moveWithAtomicFallback(tempFile, targetPath);
                return true;
            }
            return false;
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void extractArchiveEntryToTemp(
            AssetArchiveReader archiveReader,
            String entryName,
            Path tempFile
    ) throws IOException {
        Closeable closeable = Files.newOutputStream(tempFile);
        Throwable primaryEx = null;
        try {
            OutputStream out = (OutputStream) closeable;
            if (!archiveReader.isText(entryName, out)) {
                throw new IllegalStateException("Missing shipped map " + entryName);
            }
        } catch (Throwable throwable) {
            primaryEx = throwable;
            throw throwable;
        } finally {
            CloseableKt.closeFinally(closeable, primaryEx);
        }
    }

    public static void writeLinesAtomically(Path targetPath, List<String> lines) {
        try {
            Files.createDirectories(targetPath.getParent());
            Path tempFile = Files.createTempFile(targetPath.getParent(), "marker-", ".tmp");
            try {
                Files.write(tempFile, lines);
                moveWithAtomicFallback(tempFile, targetPath);
            } finally {
                Files.deleteIfExists(tempFile);
            }
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    public static void moveWithAtomicFallback(Path source, Path destination) {
        try {
            try {
                CopyOption[] atomicOpts = new CopyOption[]{
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                };
                Files.move(source, destination, atomicOpts);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    public static void deleteCachedHlwFiles(File cacheDir) {
        File[] files = cacheDir.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            boolean isRemovable = file.isFile()
                    && (Objects.equals(FilesKt.getExtension(file), "hlw")
                    || Objects.equals(file.getName(), ".shipped-revision"));
            if (isRemovable) {
                file.delete();
            }
        }
    }

    public static void cleanLegacyCacheFiles(File currentCacheDir) {
        IntRef deletedCount = new IntRef();
        LongRef deletedBytes = new LongRef();
        cleanLegacyGlobalSourceMarker(currentCacheDir, deletedCount, deletedBytes);

        for (File directory : deduplicateDirectories(currentCacheDir, LEGACY_CACHE_DIR)) {
            cleanLegacyDirectoryEntries(directory, deletedCount, deletedBytes);
        }

        if (deletedCount.element > 0) {
            long kib = deletedBytes.element / 1024L;
            NebulaClient.INSTANCE.getLOGGER().info(
                    "Deleted " + deletedCount.element + " files the old pathfinder left (" + kib + " KiB)."
            );
        }
    }

    private static void cleanLegacyGlobalSourceMarker(File cacheDir, IntRef deletedCount, LongRef deletedBytes) {
        File globalSource = new File(cacheDir, ".global-source");
        if (!globalSource.isFile()) {
            return;
        }
        Object parsed;
        try {
            String firstLine = (String) CollectionsKt.firstOrNull(
                    KotlinReflectBridge.FilesKt_readLines$default(globalSource, null, 1, null)
            );
            String prefix = firstLine != null
                    ? KotlinReflectBridge.StringsKt_substringBefore$default_2(firstLine, ':', null, 2, null)
                    : null;
            parsed = KotlinResultUtils.of(prefix);
        } catch (Throwable throwable) {
            parsed = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        String sourceKey = (String) (KotlinResultUtils.isFailure(parsed) ? null : parsed);
        if (sourceKey != null && AssetRepository.INSTANCE.matchesMatchPattern(sourceKey)) {
            deletedCount.element++;
        }
        deleteAndCountFile(deletedCount, deletedBytes, globalSource);
    }

    private static List<File> deduplicateDirectories(File first, File second) {
        HashSet<String> seenCanonical = new HashSet<>();
        List<File> unique = new ArrayList<>(2);
        for (File candidate : new File[]{first, second}) {
            String canonical = resolveCanonicalOrAbsolutePath(candidate);
            if (seenCanonical.add(canonical)) {
                unique.add(candidate);
            }
        }
        return unique;
    }

    private static String resolveCanonicalOrAbsolutePath(File file) {
        Object result;
        try {
            result = KotlinResultUtils.of(file.getCanonicalPath());
        } catch (Throwable throwable) {
            result = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        return (String) (KotlinResultUtils.isFailure(result) ? file.getAbsolutePath() : result);
    }

    private static void cleanLegacyDirectoryEntries(File directory, IntRef deletedCount, LongRef deletedBytes) {
        File[] children = directory.listFiles();
        if (children == null) {
            return;
        }
        for (File entry : children) {
            if (entry.isFile() && Objects.equals(FilesKt.getExtension(entry), "dat")) {
                deleteAndCountFile(deletedCount, deletedBytes, entry);
            } else if (entry.isDirectory()) {
                prunePureLegacySubtree(entry, deletedCount, deletedBytes);
            }
        }
    }

    private static void prunePureLegacySubtree(File rootDir, IntRef deletedCount, LongRef deletedBytes) {
        List<File> descendants = SequencesKt.toList(
                SequencesKt.filter(FilesKt.walkBottomUp(rootDir), file -> !Objects.equals(file, rootDir))
        );
        for (File item : descendants) {
            if (!item.isDirectory() && !Objects.equals(FilesKt.getExtension(item), "dat")) {
                return;
            }
        }
        for (File item : descendants) {
            if (item.isFile()) {
                deleteAndCountFile(deletedCount, deletedBytes, item);
            } else {
                item.delete();
            }
        }
        rootDir.delete();
    }

    private static void deleteAndCountFile(IntRef deletedCount, LongRef deletedBytes, File file) {
        long size = file.length();
        if (file.delete()) {
            deletedCount.element++;
            deletedBytes.element += size;
        }
    }
}
