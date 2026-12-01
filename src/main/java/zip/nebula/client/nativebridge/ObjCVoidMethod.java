package zip.nebula.client.nativebridge;

import com.sun.jna.Callback;

public interface ObjCVoidMethod extends Callback {
   void invoke(long longVal, long longVal2);
}
