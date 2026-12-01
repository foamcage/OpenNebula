import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.instrument.Instrumentation;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

public final class ExportSessionSetupAgent {
    private static FileChannel sessionChannel;
    private static FileLock sessionLock;

    private static String hash(Path path) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        try (InputStream in = Files.newInputStream(path)) {
            byte[] buffer = new byte[65536];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }

        return HexFormat.of().formatHex(digest.digest());
    }

    private static Path contained(Path root, String relativePath) throws IOException {
        Path resolved = root.resolve(relativePath).normalize();
        if (!Path.of(relativePath).isAbsolute() && resolved.startsWith(root)) {
            Path current = root;
            for (Path part : root.relativize(resolved)) {
                current = current.resolve(part);
                if (Files.isSymbolicLink(current)) {
                    throw new IOException("Export path is a symbolic link");
                }
            }
            return resolved;
        } else {
            throw new IOException("Export path leaves runtime directory");
        }
    }

    public static void premain(String agentArgs, Instrumentation inst) throws Exception {
        Path runtimeDir = Path.of(
            ExportSessionSetupAgent.class.getProtectionDomain().getCodeSource().getLocation().toURI()
        ).toRealPath().getParent();
        Path instanceDir = runtimeDir.getParent().toRealPath();
        if (!Path.of("").toRealPath().equals(instanceDir)) {
            throw new IOException("Launch from the instance Minecraft directory");
        }

        List<String> runtimeLibs = new ArrayList<>();
        String nativeProbeSha256 = null;
        String literalTableProbeSha256 = null;
        String additionalCodeTablesSha256 = null;

        for (String line : Files.readAllLines(runtimeDir.resolve("runtime-files.tsv"))) {
            String[] columns = line.split("\t");
            if (columns.length != 3) {
                throw new IOException("Export input manifest shape differs");
            }

            Path filePath = contained(runtimeDir, columns[0]);
            if (!Files.isRegularFile(filePath)
                || Files.size(filePath) != Long.parseLong(columns[1])
                || !hash(filePath).equals(columns[2])) {
                throw new IOException("Export runtime input identity differs: " + columns[0]);
            }

            if (columns[0].startsWith("lib/") && columns[0].endsWith(".jar")) {
                runtimeLibs.add(columns[0]);
            }
            if (columns[0].equals("native/native-startup-probe.dll")) {
                nativeProbeSha256 = columns[2];
            }
            if (columns[0].equals("native/native-literal-table.dll")) {
                literalTableProbeSha256 = columns[2];
            }
            if (columns[0].equals("data/additional-code-tables.private.bin")) {
                additionalCodeTablesSha256 = columns[2];
            }
        }

        if (nativeProbeSha256 == null || literalTableProbeSha256 == null || additionalCodeTablesSha256 == null) {
            throw new IOException("Export diagnostic input manifest is incomplete");
        }

        sessionChannel = FileChannel.open(
            runtimeDir.resolve("session.lock"),
            StandardOpenOption.CREATE,
            StandardOpenOption.WRITE
        );
        sessionLock = sessionChannel.tryLock();
        if (sessionLock == null) {
            throw new IOException("This exported instance is already running");
        }

        for (String dir : List.of("temp/nebula", "session-logs")) {
            Files.createDirectories(contained(runtimeDir, dir));
        }

        Path archiveDir = contained(runtimeDir, "session-logs/" + System.currentTimeMillis() + "-" + UUID.randomUUID());

        for (String logFile : List.of(
            "native-startup-probe.jsonl",
            "native-attachment-apis.private.jsonl",
            "startup-class-reference.jsonl",
            "startup-native-fault.jsonl",
            "local-hyperlane-contexts.private.jsonl"
        )) {
            Path logPath = instanceDir.resolve(logFile);
            if (Files.exists(logPath, LinkOption.NOFOLLOW_LINKS)) {
                if (Files.isSymbolicLink(logPath) || !Files.isRegularFile(logPath)) {
                    throw new IOException("Previous diagnostic log is not a regular file");
                }
                Files.createDirectories(archiveDir);
                Files.move(logPath, archiveDir.resolve(logFile));
            }
        }

        for (String line : Files.readAllLines(runtimeDir.resolve("runtime-paths.tsv"))) {
            String[] columns = line.split("\t");
            if (columns.length != 2
                || (!columns[0].startsWith("nebula.offline.") && !columns[0].startsWith("nebula.diagnostic."))) {
                throw new IOException("Export property shape differs");
            }
            System.setProperty(columns[0], contained(runtimeDir, columns[1]).toRealPath().toString());
        }

        System.setProperty("java.io.tmpdir", contained(runtimeDir, "temp").toRealPath().toString());
        System.setProperty("nebula.offline.localHyperlaneContexts", "true");
        System.setProperty("nebula.diagnostic.nativeProbeSha256", nativeProbeSha256);
        System.setProperty("nebula.diagnostic.literalTableProbeSha256", literalTableProbeSha256);
        System.setProperty("nebula.diagnostic.additionalCodeTablesSha256", additionalCodeTablesSha256);

        if (!runtimeLibs.isEmpty()) {
            StringBuilder classpath = new StringBuilder(System.getProperty("java.class.path", ""));
            for (String lib : runtimeLibs) {
                classpath.append(File.pathSeparator).append(contained(runtimeDir, lib).toRealPath().toString());
            }
            System.setProperty("java.class.path", classpath.toString());
        }

        System.err.println("NEBULA_EXPORT_SETUP: runtime-inputs-verified; paths-configured; previous-diagnostic-logs-retained");
    }
}
