@file:JvmName("KotlinStdlib")
@file:OptIn(kotlin.time.ExperimentalTime::class, kotlinx.serialization.ExperimentalSerializationApi::class)

package zip.nebula.client.ui.compose.facade

import java.io.File
import java.nio.charset.Charset
import java.util.concurrent.CancellationException
import kotlin.coroutines.CoroutineContext
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.Instant
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.CompletableJob
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.serialization.cbor.Cbor
import kotlinx.serialization.cbor.CborBuilder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonBuilder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

// --- Duration ---
@JvmName("durationZero")
fun durationZero(): Duration = Duration.ZERO

@JvmName("durationCompare")
fun durationCompare(a: Duration, b: Duration): Int = a.compareTo(b)

@JvmName("durationToString")
fun durationToString(d: Duration): String = d.toString()

@JvmName("durationBox")
fun durationBox(d: Duration): Duration? = d

@JvmName("durationUnbox")
fun durationUnbox(d: Duration?): Duration = d!!

@JvmName("durationInWholeMillis")
fun durationInWholeMillis(d: Duration): Long = d.inWholeMilliseconds

@JvmName("durationInWholeSeconds")
fun durationInWholeSeconds(d: Duration): Long = d.inWholeSeconds

@JvmName("durationPlus")
fun durationPlus(a: Duration, b: Duration): Duration = a + b

@JvmName("durationMinus")
fun durationMinus(a: Duration, b: Duration): Duration = a - b

@JvmName("durationEquals")
fun durationEquals(a: Duration, b: Duration): Boolean = a == b

@JvmName("durationToDouble")
fun durationToDouble(d: Duration, unit: DurationUnit): Double = d.toDouble(unit)

// --- Instant / TimeSource / TimeMark ---
@JvmName("instantMinus")
fun instantMinus(a: Instant, b: Instant): Duration = a - b

@JvmName("instantPlus")
fun instantPlus(a: Instant, d: Duration): Instant = a + d

@JvmName("monotonicMarkNow")
fun monotonicMarkNow(): TimeSource.Monotonic.ValueTimeMark = TimeSource.Monotonic.markNow()

@JvmName("valueTimeMarkBox")
fun valueTimeMarkBox(mark: TimeSource.Monotonic.ValueTimeMark): TimeSource.Monotonic.ValueTimeMark? = mark

@JvmName("valueTimeMarkUnbox")
fun valueTimeMarkUnbox(mark: TimeSource.Monotonic.ValueTimeMark?): TimeSource.Monotonic.ValueTimeMark = mark!!

@JvmName("valueTimeMarkElapsedNow")
fun valueTimeMarkElapsedNow(mark: TimeSource.Monotonic.ValueTimeMark): Duration = mark.elapsedNow()

@JvmName("timeMarkElapsedNow")
fun timeMarkElapsedNow(mark: TimeMark): Duration = mark.elapsedNow()

// --- Coroutines ---
@JvmName("delayDuration")
suspend fun delayDuration(d: Duration) = delay(d)

@JvmName("cancelJob")
fun cancelJob(job: Job, cause: CancellationException?, mask: Int) {
    job.cancel(if ((mask and 1) != 0) null else cause)
}

@JvmName("cancelScope")
fun cancelScope(scope: CoroutineScope, cause: CancellationException?, mask: Int) {
    scope.cancel(if ((mask and 1) != 0) null else cause)
}

@JvmName("cancelContext")
fun cancelContext(context: CoroutineContext, cause: CancellationException?, mask: Int) {
    context.cancel(if ((mask and 1) != 0) null else cause)
}

@JvmName("supervisorJob")
fun supervisorJob(parent: Job?, mask: Int): CompletableJob =
    SupervisorJob(if ((mask and 1) != 0) null else parent)

// --- Strings / Collections / Arrays / Files / Result / Serialization ---
@JvmName("joinToString")
fun <T> joinToStringDefault(
    iterable: Iterable<T>,
    separator: CharSequence?,
    prefix: CharSequence?,
    postfix: CharSequence?,
    limit: Int,
    truncated: CharSequence?,
    transform: ((T) -> CharSequence)?,
    mask: Int
): String = iterable.joinToString(
    separator = if ((mask and 1) != 0 || separator == null) ", " else separator,
    prefix = if ((mask and 2) != 0 || prefix == null) "" else prefix,
    postfix = if ((mask and 4) != 0 || postfix == null) "" else postfix,
    limit = if ((mask and 8) != 0) -1 else limit,
    truncated = if ((mask and 16) != 0 || truncated == null) "..." else truncated,
    transform = if ((mask and 32) != 0) null else transform
)

@JvmName("splitStrings")
fun splitStrings(
    text: CharSequence,
    delimiters: Array<String>,
    ignoreCase: Boolean,
    limit: Int,
    mask: Int
): List<String> = text.split(
    *delimiters,
    ignoreCase = if ((mask and 2) != 0) false else ignoreCase,
    limit = if ((mask and 4) != 0) 0 else limit
)

@JvmName("containsChar")
fun containsChar(text: CharSequence, ch: Char, ignoreCase: Boolean, mask: Int): Boolean =
    text.contains(ch, ignoreCase = if ((mask and 2) != 0) false else ignoreCase)

@JvmName("containsSeq")
fun containsSeq(text: CharSequence, other: CharSequence, ignoreCase: Boolean, mask: Int): Boolean =
    text.contains(other, ignoreCase = if ((mask and 2) != 0) false else ignoreCase)

@JvmName("startsWith")
fun startsWith(text: String, prefix: String, ignoreCase: Boolean, mask: Int): Boolean =
    text.startsWith(prefix, ignoreCase = if ((mask and 2) != 0) false else ignoreCase)

@JvmName("endsWith")
fun endsWith(text: String, suffix: String, ignoreCase: Boolean, mask: Int): Boolean =
    text.endsWith(suffix, ignoreCase = if ((mask and 2) != 0) false else ignoreCase)

@JvmName("replaceString")
fun replaceString(text: String, oldValue: String, newValue: String, ignoreCase: Boolean, mask: Int): String =
    text.replace(oldValue, newValue, ignoreCase = if ((mask and 4) != 0) false else ignoreCase)

@JvmName("replaceChar")
fun replaceChar(text: String, oldChar: Char, newChar: Char, ignoreCase: Boolean, mask: Int): String =
    text.replace(oldChar, newChar, ignoreCase = if ((mask and 4) != 0) false else ignoreCase)

@JvmName("substringAfter")
fun substringAfter(text: String, delimiter: String, missingDelimiterValue: String?, mask: Int): String =
    text.substringAfter(delimiter, if ((mask and 2) != 0 || missingDelimiterValue == null) text else missingDelimiterValue)

@JvmName("fillBytes")
fun fillBytes(array: ByteArray, element: Byte, fromIndex: Int, toIndex: Int, mask: Int) {
    array.fill(
        element = element,
        fromIndex = if ((mask and 2) != 0) 0 else fromIndex,
        toIndex = if ((mask and 4) != 0) array.size else toIndex
    )
}

@JvmName("readText")
fun readTextDefault(file: File, charset: Charset?, mask: Int): String =
    file.readText(if ((mask and 1) != 0 || charset == null) Charsets.UTF_8 else charset)

@JvmName("writeText")
fun writeTextDefault(file: File, text: String, charset: Charset?, mask: Int) {
    file.writeText(text, if ((mask and 2) != 0 || charset == null) Charsets.UTF_8 else charset)
}

@JvmName("jsonObjectGet")
fun jsonObjectGet(obj: JsonObject, key: Any?): JsonElement? = obj[key as? String]

@JvmName("resultBox")
fun resultBox(value: Result<Any?>): Result<Any?>? = value

@JvmName("resultIsSuccess")
fun resultIsSuccess(value: Result<Any?>): Boolean = value.isSuccess

@JvmName("resultIsFailure")
fun resultIsFailure(value: Result<Any?>): Boolean = value.isFailure

@JvmName("jsonBuild")
fun jsonBuild(from: Json?, builderAction: JsonBuilder.() -> Unit, mask: Int): Json =
    Json(if ((mask and 1) != 0 || from == null) Json.Default else from, builderAction)

@JvmName("cborBuild")
fun cborBuild(from: Cbor?, builderAction: CborBuilder.() -> Unit, mask: Int): Cbor =
    Cbor(if ((mask and 1) != 0 || from == null) Cbor.Default else from, builderAction)
