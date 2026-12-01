package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Properties;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.JvmField;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class BacteTuningConfig {

    public static final BacteTuningConfig INSTANCE = new BacteTuningConfig();

    public static final BacteTuningConfig.BacteTuning nestedState = new BacteTuningConfig.BacteTuning("copterMargin", 0.3, 0.1, 0.35);

    public static final BacteTuningConfig.BacteTuning primaryNestedState = new BacteTuningConfig.BacteTuning("hopClearance", 0.15, 0.05, 0.2);

    public static final BacteTuningConfig.BacteTuning secondaryNestedState = new BacteTuningConfig.BacteTuning("spikeMargin", 4.0, 2.0, 8.0);

    public static final BacteTuningConfig.BacteTuning alternateNestedState = new BacteTuningConfig.BacteTuning("sliceMargin", 10.0, 6.0, 16.0);

    public static final BacteTuningConfig.BacteTuning fallbackNestedState = new BacteTuningConfig.BacteTuning("edgeMargin", 2.0, 1.5, 3.0);

    public static final BacteTuningConfig.BacteTuning extendedNestedState = new BacteTuningConfig.BacteTuning("pushRadius", 6.0, 4.5, 10.0);

    public static final BacteTuningConfig.BacteTuning internalNestedState = new BacteTuningConfig.BacteTuning("reachSlack", 0.4, 0.2, 0.8);

    public static final BacteTuningConfig.BacteTuning directNestedState = new BacteTuningConfig.BacteTuning("blasterSpeed", 1.15, 0.8, 1.6);

    public static final List items;

    public static boolean enabled;

    public final BacteTuningConfig.BacteTuning getNestedState() {
        return nestedState;
    }

    public final BacteTuningConfig.BacteTuning getPrimaryNestedState() {
        return primaryNestedState;
    }

    public final BacteTuningConfig.BacteTuning getSecondaryNestedState() {
        return secondaryNestedState;
    }

    public final BacteTuningConfig.BacteTuning getAlternateNestedState() {
        return alternateNestedState;
    }

    public final BacteTuningConfig.BacteTuning getFallbackNestedState() {
        return fallbackNestedState;
    }

    public final BacteTuningConfig.BacteTuning getExtendedNestedState() {
        return extendedNestedState;
    }

    public final BacteTuningConfig.BacteTuning getInternalNestedState() {
        return internalNestedState;
    }

    public final BacteTuningConfig.BacteTuning getDirectNestedState() {
        return directNestedState;
    }

    public final void processTarget() {
        if (!enabled) {
            enabled = true;
            File file = FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "bacte-tuning.properties");
            if (file.isFile()) {
                Properties properties = new Properties();
                Object obj;
                try {
                    obj = this;
                    Charset UTF_8 = Charsets.UTF_8;
                    Closeable inputStreamReader = new InputStreamReader(new FileInputStream(file), UTF_8);
                    Throwable ex = null;
                    try {
                        InputStreamReader inputStreamReader2 = (InputStreamReader) inputStreamReader;
                        properties.load(inputStreamReader2);
                    } catch (Throwable throwable) {
                        ex = throwable;
                        throw throwable;
                    } finally {
                        CloseableKt.closeFinally(inputStreamReader, ex);
                    }
                    obj = KotlinResultUtils.of(Unit.INSTANCE);
                } catch (Throwable throwable2) {
                    obj = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
                }
                Throwable ex2 = KotlinResultUtils.exceptionOrNull(obj);
                if (ex2 != null) {
                    obj = ex2;
                    NebulaChatLogger.logText("Bacte Tuning", "Couldn't read bacte-tuning.properties: " + ((Throwable) obj).getMessage());
                }
                Iterable iterable = items;
                for (Object item : iterable) {
                    BacteTuningConfig.BacteTuning bacteTuning = (BacteTuningConfig.BacteTuning) item;
                    bacteTuning.applyText(properties.getProperty(bacteTuning.getText()));
                }
                NebulaChatLogger.logText("Bacte Tuning", "Loaded: " + this.formatText());
            }
        }
    }

    public final void processTargetPrimary() {
        enabled = true;
        Iterable iterable = items;
        for (Object item : iterable) {
            BacteTuningConfig.BacteTuning bacteTuning = (BacteTuningConfig.BacteTuning) item;
            bacteTuning.processTarget();
        }
        this.processTargetAlternate();
        NebulaChatLogger.logText("Bacte Tuning", "Reset to defaults");
    }

    public final String formatText() {
        return KotlinStringUtils.joinToString(items, ", ", ((kotlin.jvm.functions.Function1) bacteTuning -> BacteTuningConfig.resolveCharSequence((BacteTuningConfig.BacteTuning) bacteTuning)));
    }

    public final void applyHitBy(boolean flag) {
        if (flag) {
            primaryNestedState.processDistance(0.03, "hit by the Slimecopter in a hop");
        }
        nestedState.processDistance(0.05, "hit by the Slimecopter");
    }

    public final void applySlimecopterPassed(boolean flag) {
        nestedState.processDistance(-0.01, "the Slimecopter passed clean");
        if (flag) {
            primaryNestedState.processDistance(-0.005, "a hop cleared the Slimecopter");
        }
    }

    public final void processHitBy() {
        secondaryNestedState.processDistance(1.0, "hit by a spike");
    }

    public final void processTargetSecondary() {
        secondaryNestedState.processDistance(-0.05, "a spike rose next to the player clean");
    }

    public final void processHitByPrimary() {
        alternateNestedState.processDistance(2.0, "hit by a slice");
    }

    public final void processSliceEnded() {
        alternateNestedState.processDistance(-0.5, "a slice ended with the player safe");
    }

    public final void applyEnabled(boolean flag) {
        if (flag) {
            extendedNestedState.processDistance(-1.0, "thrown into the kill zone by the push");
        } else {
            fallbackNestedState.processDistance(0.25, "a kill-zone warning");
        }
    }

    public final void processPushLeft() {
        extendedNestedState.processDistance(0.2, "the push left the player inside");
    }

    public final void processFightWithout() {
        fallbackNestedState.processDistance(-0.05, "a fight without kill-zone warnings");
    }

    public final void processGlobowlStrike() {
        internalNestedState.processDistance(0.05, "a Globowl strike didn't land");
    }

    public final void processGlobowlStrikePrimary() {
        internalNestedState.processDistance(-0.02, "a Globowl strike landed");
    }

    public final void applyBlasterShot(double doubleVal) {
        directNestedState.processDistance(doubleVal, 0.2, "a Blaster shot flew " + NebulaRuntime.computeDistance(doubleVal, 2) + " blocks a tick");
    }

    private void processTargetAlternate() {
        Object obj = null;
        if (enabled) {
            Properties properties = new Properties();
            Iterable iterable = items;
            for (Object item : iterable) {
                BacteTuningConfig.BacteTuning bacteTuning = (BacteTuningConfig.BacteTuning) item;
                properties.setProperty(bacteTuning.getText(), String.valueOf(bacteTuning.getAlternateDistance()));
            }
            try {
                File file = FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "bacte-tuning.properties");
                File parentFile = file.getParentFile();
                if (parentFile != null) {
                    parentFile.mkdirs();
                }
                File file2 = FilesKt.resolveSibling(file, "bacte-tuning.properties.tmp");
                Charset UTF_8 = Charsets.UTF_8;
                Closeable outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file2), UTF_8);
                Throwable ex = null;
                try {
                    OutputStreamWriter outputStreamWriter2 = (OutputStreamWriter) outputStreamWriter;
                    properties.store(outputStreamWriter2, "Bacte Macro learned values");
                } catch (Throwable throwable) {
                    ex = throwable;
                    throw throwable;
                } finally {
                    CloseableKt.closeFinally(outputStreamWriter, ex);
                }
                this.processPath(file2.toPath(), file.toPath());
                obj = KotlinResultUtils.of(Unit.INSTANCE);
            } catch (Throwable throwable2) {
                obj = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
            }
            Throwable ex2 = KotlinResultUtils.exceptionOrNull(obj);
            if (ex2 != null) {
                Throwable ex3 = ex2;
                NebulaChatLogger.logText("Bacte Tuning", "Couldn't save bacte-tuning.properties: " + ex3.getMessage());
            }
        }
    }

    private void processPath(Path path, Path path2) {
      try {
        try {
            CopyOption[] copyOptions = new CopyOption[] { StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING };
            Files.move(path, path2, copyOptions);
        } catch (AtomicMoveNotSupportedException ex) {
            CopyOption[] copyOptions2 = new CopyOption[] { StandardCopyOption.REPLACE_EXISTING };
            Files.move(path, path2, copyOptions2);
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final CharSequence resolveCharSequence(BacteTuningConfig.BacteTuning bacteTuning) {
        return bacteTuning.getText() + " " + NebulaRuntime.computeDistance(bacteTuning.getAlternateDistance(), 2);
    }

    public static final void processBacteTuningConfig(BacteTuningConfig bacteTuningConfig) {
        bacteTuningConfig.processTargetAlternate();
    }

    static {
        BacteTuningConfig.BacteTuning[] bacteTunings = new BacteTuningConfig.BacteTuning[] { nestedState, primaryNestedState, secondaryNestedState, alternateNestedState, fallbackNestedState, extendedNestedState, internalNestedState, directNestedState };
        items = CollectionsKt.listOf(bacteTunings);
    }

    public static final class BacteTuning {

        public final String text;

        public final double distance;

        public final double primaryDistance;

        public final double secondaryDistance;

        public double alternateDistance;


        public BacteTuning(String text2, double distance2, double primaryDistance2, double secondaryDistance2) {
            this.text = text2;
            this.distance = distance2;
            this.primaryDistance = primaryDistance2;
            this.secondaryDistance = secondaryDistance2;
            this.alternateDistance = this.distance;
        }

        public final String getText() {
            return this.text;
        }

        public final double getAlternateDistance() {
            return this.alternateDistance;
        }

        public final void processDistance(double doubleVal, String str) {
            double value = RangesKt.coerceIn(this.alternateDistance + doubleVal, this.primaryDistance, this.secondaryDistance);
            if (value != this.alternateDistance) {
                String text2 = this.text;
                double value2 = NebulaRuntime.computeDistance(this.alternateDistance, 3);
                double value3 = NebulaRuntime.computeDistance(value, 3);
                double value4 = value2;
                NebulaChatLogger.logText("Bacte Tuning", text2 + " " + value4 + " -> " + value3 + " (" + str + ")");
                this.alternateDistance = value;
                BacteTuningConfig.processBacteTuningConfig(BacteTuningConfig.INSTANCE);
            }
        }

        public final void processDistance(double doubleVal, double doubleVal2, String str) {
            this.processDistance((doubleVal - this.alternateDistance) * doubleVal2, str);
        }

        public final void applyText(String str) {
            double value;
            label14: {
                if (str != null) {
                    Double parsedDouble = StringsKt.toDoubleOrNull(str);
                    if (parsedDouble != null) {
                        value = RangesKt.coerceIn((double)(parsedDouble), (double)(this.primaryDistance), (double)(this.secondaryDistance));
                        break label14;
                    }
                }
                value = this.distance;
            }
            this.alternateDistance = value;
        }

        public final void processTarget() {
            this.alternateDistance = this.distance;
        }
    }
}
