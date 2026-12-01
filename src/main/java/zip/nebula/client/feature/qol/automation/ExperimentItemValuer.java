package zip.nebula.client.feature.qol.automation;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.feature.qol.misc.TileKey;
public final class ExperimentItemValuer {

    public static final ExperimentItemValuer INSTANCE = new ExperimentItemValuer();

    public static final Regex IVXLC_PATTERN = new Regex("^(.+) ([IVXLC]+)$");

    public static final Regex KM_ENCHANTING_PATTERN = new Regex("^([\\d.,]+)([kKmM]?) Enchanting Exp$");

    public static final Set entries;

    public static final Set secondaryEntries;

    public static final Map entriesMap = new LinkedHashMap();

    public final void updateItemValuer() {
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new ExperimentItemValuer.AsyncTask(null));
    }

    public final boolean canHandleTileKey(TileKey tileKey) {
        Iterable items = tileKey.getItems();
        boolean flag;
        if (items instanceof Collection && ((Collection) items).isEmpty()) {
            flag = false;
        } else {
            Iterator it = items.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                String str = (String) obj;
                if (StringsKt.contains(str, "powerup", true)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public final ExperimentTileReward resolveEntriesMap(TileKey tileKey, boolean flag, double doubleVal) {
        Map map = entriesMap;
        Triple triple = new Triple(tileKey, flag, doubleVal);
        Object obj = map.get(triple);
        Object item;
        if (obj == null) {
            ExperimentTileReward experimentTileReward = INSTANCE.resolveExperimentTile(tileKey, flag, doubleVal);
            map.put(triple, experimentTileReward);
            item = experimentTileReward;
        } else {
            item = obj;
        }
        return (ExperimentTileReward) item;
    }

    private ExperimentTileReward resolveExperimentTile(TileKey tileKey, boolean flag, double doubleVal) {
        boolean matched = false;
        Double value = this.resolveAmount(tileKey);
        double value2 = value != null ? value : 0.0;
        Double value3 = this.resolveKmEnchanting(tileKey.getName());
        Iterable items = tileKey.getItems();
        boolean matched2;
        if (items instanceof Collection && ((Collection) items).isEmpty()) {
            matched2 = false;
        } else {
            Iterator it = items.iterator();
            matched2 = false;
            while (it.hasNext()) {
                Object obj = it.next();
                String str = (String) obj;
                if (StringsKt.contains(str, "ULTRA-RARE", true)) {
                    matched2 = true;
                    break;
                }
            }
        }
        label76: {
            if (!matched2 && !tileKey.getName().endsWith(" Dye")) {
                Iterable iterable = secondaryEntries;
                SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveSecondaryEntries(tileKey.getName());
                if (!CollectionsKt.contains(iterable, apiItem != null ? apiItem.getId() : null)) {
                    matched = false;
                    break label76;
                }
            }
            matched = true;
        }
        boolean matched3 = matched;
        ExperimentTileCategory experimentTileCategory = matched3 ? ExperimentTileCategory.SPECIAL : (value2 > 0.0 && value2 >= doubleVal ? ExperimentTileCategory.VALUABLE : (entries.contains(tileKey.getName()) ? ExperimentTileCategory.LEVEL_BOTTLE : (value3 != null && flag ? ExperimentTileCategory.FOCUS : ExperimentTileCategory.FILLER)));
        ExperimentTileReward experimentTileReward = null;
        String enchant = tileKey.getEnchant();
        if (enchant == null) {
            enchant = tileKey.getName();
        }
        experimentTileReward = new ExperimentTileReward(enchant, experimentTileCategory, value2, value3 != null ? value3 : (double) tileKey.getCount());
        return experimentTileReward;
    }

    private Double resolveKmEnchanting(String str) {
        MatchResult match = KM_ENCHANTING_PATTERN.matchEntire(str);
        if (match == null) {
            return null;
        } else {
            MatchResult match2 = match;
            Double parsedDouble = StringsKt.toDoubleOrNull(((String) match2.getGroupValues().get(1)).replace(",", ""));
            if (parsedDouble != null) {
                double value = parsedDouble;
                String text = ((String) match2.getGroupValues().get(2)).toLowerCase(Locale.ROOT);
                return Objects.equals(text, "k") ? value * (double) 1000 : (Objects.equals(text, "m") ? value * (double) 1000000 : value);
            } else {
                return null;
            }
        }
    }

    private Double resolveAmount(TileKey tileKey) {
        String enchant = tileKey.getEnchant();
        if (enchant != null) {
            String str = enchant;
            MatchResult match = IVXLC_PATTERN.matchEntire(str);
            if (match == null) {
                return null;
            } else {
                MatchResult match2 = match;
                Integer intVal = SkyblockItemIdResolver.INSTANCE.parseRomanNumeral((String) match2.getGroupValues().get(2));
                if (intVal != null) {
                    int idx = intVal;
                    Double value = INSTANCE.resolveAmountAlt(SkyblockItemIdResolver.INSTANCE.buildEnchantmentId((String) match2.getGroupValues().get(1), idx));
                    if (value == null) {
                        value = INSTANCE.resolveAmountAlt(SkyblockItemIdResolver.INSTANCE.buildEnchantmentId("Ultimate " + match2.getGroupValues().get(1), idx));
                    }
                    return value;
                } else {
                    return null;
                }
            }
        } else {
            SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveSecondaryEntries(tileKey.getName());
            if (apiItem != null) {
                enchant = apiItem.getId();
                if (enchant != null) {
                    String text = enchant;
                    Double value2 = this.resolveAmountAlt(text);
                    return value2 != null ? value2 * (double) tileKey.getCount() : null;
                }
            }
            return null;
        }
    }

    private Double resolveAmountAlt(String str) {
        BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(str);
        return helper != null ? helper.getSellPrice() : null;
    }

    public static final Map getEntriesMap() {
        return entriesMap;
    }

    static {
        String[] strs = new String[] { "Titanic Experience Bottle", "Colossal Experience Bottle" };
        entries = SetsKt.setOf(strs);
        strs = new String[] { "SEVERED_PINCER", "ENDSTONE_IDOL", "ENSNARED_SNAIL", "GOLDEN_BOUNTY", "SEVERED_HAND", "GOLD_BOTTLE_CAP", "CHAIN_END_TIMES", "OCTOPUS_TENDRIL", "TROUBLED_BUBBLE", "PESTHUNTING_GUIDE", "FATEFUL_STINGER", "VIBRANT_CORAL" };
        secondaryEntries = SetsKt.setOf(strs);
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public AsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    SkyBlockItemApiClient.INSTANCE.updateActive();
                    BazaarPriceService bazaarPriceService = BazaarPriceService.INSTANCE;
                    Continuation continuation = this;
                    this.label = 1;
                    if (bazaarPriceService.executeAsync(continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) ExperimentItemValuer.AsyncTask::clearState));
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ExperimentItemValuer.AsyncTask(continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ExperimentItemValuer.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void clearState() {
            ExperimentItemValuer.getEntriesMap().clear();
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
