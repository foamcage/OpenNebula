package zip.nebula.client.ui.theme;

import androidx.compose.runtime.MutableState;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.ResultKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.io.FilesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.Json;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class CustomThemeRepository {

    public static final CustomThemeRepository INSTANCE = new CustomThemeRepository();

    public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) CustomThemeRepository::resolveThemes));

    public static boolean enabled;

    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());

    public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(null);

    public final CustomTheme getState() {
        androidx.compose.runtime.State state = primaryUiState;
        return (CustomTheme) state.getValue();
    }

    public final String[] getText() {
        this.processTargetPrimary();
        Iterable items = this.getItems();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));
        for (Object item : items) {
            CustomTheme customTheme = (CustomTheme) item;
            list.add(customTheme.getName());
        }
        List list2 = (List) list;
        List list3 = !list2.isEmpty() ? list2 : null;
        if (list3 != null) {
            Collection collection = list3;
            String[] strs = (String[]) collection.toArray(new String[0]);
            if (strs != null) {
                return strs;
            }
        }
        return new String[] { "None" };
    }

    public final void processTarget() {
        Object obj = null;
        this.getTargetFile().mkdirs();
        File[] files = this.getTargetFile().listFiles(((java.io.FileFilter) CustomThemeRepository::isJson));
        File[] files2 = files;
        if (files == null) {
            files2 = new File[0];
        }
        files = files2;
        Iterable iterable = ArraysKt.sortedWith(files, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         File cmpFile = (File)_cmpA1;
         Comparable cmpComparable = cmpFile.getName().toLowerCase(Locale.ROOT);
         cmpFile = (File)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpFile.getName().toLowerCase(Locale.ROOT));
      }));
        Collection list = new ArrayList();
        for (Object item : iterable) {
            File file = (File) item;
            Object item3;
            try {
                Json json = NebulaRuntime.getJSON();
                String str = KotlinStdlib.readText(file, null, 1);
                json.getSerializersModule();
                item3 = KotlinResultUtils.of((CustomTheme) json.decodeFromString(CustomTheme.COMPANION.createSerializer(), str));
            } catch (Throwable throwable) {
                item3 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            Throwable ex = KotlinResultUtils.exceptionOrNull(item3);
            if (ex != null) {
                item3 = ex;
                NebulaClient.INSTANCE.getLOGGER().error("Failed to load custom theme " + file.getName(), (Throwable) item3);
            }
            CustomTheme customTheme = (CustomTheme) (KotlinResultUtils.isFailure(item3) ? null : item3);
            if (customTheme != null) {
                CustomTheme customTheme2 = customTheme;
                list.add(customTheme2);
            }
        }
        Iterable iterable2 = (List) list;
        HashSet set = new HashSet();
        ArrayList list2 = new ArrayList();
        for (Object item2 : iterable2) {
            CustomTheme customTheme3 = (CustomTheme) item2;
            String text = customTheme3.getName().toLowerCase(Locale.ROOT);
            if (set.add(text)) {
                list2.add(item2);
            }
        }
        this.updateItems(list2);
        enabled = true;
        CustomTheme state = this.getState();
        String text2 = state != null ? state.getName() : null;
        CustomThemeRepository customThemeRepository = this;
        CustomTheme customTheme4;
        if (text2 != null) {
            String text3 = text2;
            Iterable items = INSTANCE.getItems();
            Iterator it = items.iterator();
            obj = null;
            while (it.hasNext()) {
                Object item4 = it.next();
                CustomTheme customTheme5 = (CustomTheme) item4;
                if (StringsKt.equals(customTheme5.getName(), text3, true)) {
                    obj = item4;
                    break;
                }
            }
            customTheme4 = (CustomTheme) obj;
            customThemeRepository = this;
        } else {
            customTheme4 = null;
        }
        customThemeRepository.updateState(customTheme4);
    }

    private void updateItems(List list) {
        MutableState state = uiState;
        state.setValue(list);
    }

    private void processTargetPrimary() {
        if (!enabled) {
            this.processTarget();
        }
    }

    public final List getItems() {
        androidx.compose.runtime.State state = uiState;
        return (List) state.getValue();
    }

    public final Object resolveTarget(CustomTheme customTheme) {
        Object customThemeRepository;
        try {
            customThemeRepository = this;
            String str = StringsKt.take(StringsKt.trim(customTheme.getName()).toString(), 48);
            if (str.length() <= 0) {
                String text = "Theme name cannot be empty";
                throw new IllegalArgumentException(text.toString());
            }
            ((CustomThemeRepository) customThemeRepository).getTargetFile().mkdirs();
            CustomTheme customTheme2 = CustomTheme.copyWithDefaults(customTheme, str, null, null, 0, 14, null);
            Object text2 = str;
            Regex regex = new Regex("[^A-Za-z0-9._ -]");
            String text3 = "_";
            Object text4 = regex.replace(((CharSequence) text2), text3);
            char[] chs = new char[] { '.', ' ' };
            text2 = StringsKt.trim(((String) text4), chs);
            if (((CharSequence) text2).length() == 0) {
                text4 = "theme";
            } else {
                text4 = ((text2));
            }
            String text5 = ((String) text4);
            File file = FilesKt.resolve(((CustomThemeRepository) customThemeRepository).getTargetFile(), text5 + ".json");
            Json json = NebulaRuntime.getJSON();
            json.getSerializersModule();
            KotlinStdlib.writeText(file, json.encodeToString(CustomTheme.COMPANION.createSerializer(), customTheme2), null, 2);
            ((CustomThemeRepository) customThemeRepository).processTarget();
            Iterable items = ((CustomThemeRepository) customThemeRepository).getItems();
            Iterator it = items.iterator();
            text4 = null;
            while (it.hasNext()) {
                Object obj = it.next();
                CustomTheme customTheme3 = (CustomTheme) obj;
                if (StringsKt.equals(customTheme3.getName(), str, true)) {
                    text4 = obj;
                    break;
                }
            }
            ((CustomThemeRepository) customThemeRepository).updateState((CustomTheme)(text4));
            customThemeRepository = KotlinResultUtils.of(customTheme2);
        } catch (Throwable throwable) {
            customThemeRepository = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        return customThemeRepository;
    }

    public static final boolean isJson(File file) {
        return file.isFile() && StringsKt.equals(FilesKt.getExtension(file), "json", true);
    }

    private void updateState(CustomTheme customTheme) {
        MutableState state = primaryUiState;
        state.setValue(customTheme);
    }

    public final void applyCount(int idx) {
        this.processTargetPrimary();
        this.updateState((CustomTheme) CollectionsKt.getOrNull(this.getItems(), idx));
    }

    public static final File resolveThemes() {
        return FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "themes");
    }

    private File getTargetFile() {
        Lazy lazy = lazyValue;
        return (File) lazy.getValue();
    }

}
