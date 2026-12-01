package zip.nebula.client.util.kotlin;

import kotlin.jvm.functions.Function1;
import kotlinx.serialization.cbor.Cbor;
import kotlinx.serialization.cbor.CborKt;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonKt;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
/**
 * Clean Java helpers for configuring {@code kotlinx.serialization} JSON and CBOR codecs.
 */
public final class JsonUtils {
    private JsonUtils() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Json json(Function1 builderAction) {
        return KotlinStdlib.jsonBuild(null, builderAction, 1);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Json json(Json from, Function1 builderAction) {
        return JsonKt.Json(from, builderAction);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Cbor cbor(Function1 builderAction) {
        return KotlinStdlib.cborBuild(null, builderAction, 1);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Cbor cbor(Cbor from, Function1 builderAction) {
        return CborKt.Cbor(from, builderAction);
    }
}
