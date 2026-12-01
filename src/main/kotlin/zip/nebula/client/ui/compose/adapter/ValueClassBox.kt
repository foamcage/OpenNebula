package zip.nebula.client.ui.compose.adapter

import java.lang.invoke.MethodHandle
import java.lang.invoke.MethodHandles
import java.lang.invoke.MethodType
import java.util.concurrent.ConcurrentHashMap

internal object ValueClassBox {
    private val lookup = MethodHandles.publicLookup()
    private val boxIntHandles = ConcurrentHashMap<Class<*>, MethodHandle>()
    private val boxLongHandles = ConcurrentHashMap<Class<*>, MethodHandle>()
    private val unboxIntHandles = ConcurrentHashMap<Class<*>, MethodHandle>()
    private val unboxLongHandles = ConcurrentHashMap<Class<*>, MethodHandle>()

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> boxInt(clazz: Class<T>, value: Int): T {
        val mh = boxIntHandles.computeIfAbsent(clazz) { c ->
            lookup.findStatic(c, "box-impl", MethodType.methodType(c, Int::class.javaPrimitiveType))
        }
        return mh.invoke(value) as T
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> boxLong(clazz: Class<T>, value: Long): T {
        val mh = boxLongHandles.computeIfAbsent(clazz) { c ->
            lookup.findStatic(c, "box-impl", MethodType.methodType(c, Long::class.javaPrimitiveType))
        }
        return mh.invoke(value) as T
    }

    fun unboxInt(clazz: Class<*>, boxed: Any): Int {
        val mh = unboxIntHandles.computeIfAbsent(clazz) { c ->
            lookup.findVirtual(c, "unbox-impl", MethodType.methodType(Int::class.javaPrimitiveType))
        }
        return mh.invoke(boxed) as Int
    }

    fun unboxLong(clazz: Class<*>, boxed: Any): Long {
        val mh = unboxLongHandles.computeIfAbsent(clazz) { c ->
            lookup.findVirtual(c, "unbox-impl", MethodType.methodType(Long::class.javaPrimitiveType))
        }
        return mh.invoke(boxed) as Long
    }
}
