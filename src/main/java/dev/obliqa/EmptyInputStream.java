package dev.obliqa;

import java.io.InputStream;

public class EmptyInputStream extends InputStream {
   @Override
   public int read() {
      return -1;
   }
}
