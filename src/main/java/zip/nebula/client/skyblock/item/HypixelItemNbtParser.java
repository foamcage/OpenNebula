package zip.nebula.client.skyblock.item;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.util.Base64;
import kotlin.Unit;
import kotlin.io.CloseableKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class HypixelItemNbtParser {

    public static final String resolveCount(CompoundTag compoundTag, int idx, String str) {
        String text = null;
        CompoundTag compoundTag2 = new CompoundTag();
        compoundTag2.putByte("Count", (byte) idx);
        CompoundTag compoundTag3 = new CompoundTag();
        String text2 = "tag";
        compoundTag3.put("ExtraAttributes", compoundTag);
        CompoundTag compoundTag4 = new CompoundTag();
        String text3 = "display";
        compoundTag4.putString("Name", str);
        compoundTag3.put(text3, compoundTag4);
        compoundTag2.put(text2, compoundTag3);
        CompoundTag compoundTag5 = new CompoundTag();
        ListTag listTag = new ListTag();
        String text4 = "i";
        listTag.add(compoundTag2);
        compoundTag5.put(text4, listTag);
        compoundTag2 = compoundTag5;
        Closeable byteArrayOutputStream = new ByteArrayOutputStream();
        Throwable ex = null;
        try {
            ByteArrayOutputStream byteArrayOutputStream2 = (ByteArrayOutputStream) byteArrayOutputStream;
            NbtIo.writeCompressed(compoundTag2, byteArrayOutputStream2);
            text = Base64.getEncoder().encodeToString(byteArrayOutputStream2.toByteArray());
        } catch (Throwable throwable) {
            ex = throwable;
            throw KotlinResultUtils.sneakyThrow(throwable);
        } finally {
            CloseableKt.closeFinally(byteArrayOutputStream, ex);
        }
        return text;
    }
}
