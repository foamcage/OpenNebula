package dev.obliqa;

import java.io.IOException;
import java.io.InputStream;

public class Rc4DecryptInputStream extends InputStream {
   public InputStream delegateStream;
   public int[] rc4StateBox;
   public int rc4IndexI = 0 * 13;
   public int rc4IndexJ = 1012 + -1012;
   public long remainingBytes;

   public Rc4DecryptInputStream(InputStream delegateStream2, long remainingBytes2, byte[] byteVals) {
      this.delegateStream = delegateStream2;
      this.remainingBytes = remainingBytes2;
      this.rc4StateBox = new int[43610387 ^ 43610131];
      int idx = (581082008 ^ -581081631) + 391;

      while (idx < (-1096637914 ^ -1096638349) + -341) {
         this.rc4StateBox[idx] = idx++;
      }

      int index = 3216 + -3216;

      for (int i = (1946609658 ^ 1946609564) + -102; i < 900 + -644; i++) {
         index = index + this.rc4StateBox[i] + (byteVals[i % byteVals.length] & (1063030380 ^ 1063030372) + 247) & (-985256324 ^ -985256204) + 119;
         int offset = this.rc4StateBox[i];
         this.rc4StateBox[i] = this.rc4StateBox[index];
         this.rc4StateBox[index] = offset;
      }
   }

   @Override
   public void close() throws IOException {
      this.delegateStream.close();
   }

   @Override
   public int read() throws IOException {
      if (this.remainingBytes <= -74463L + 74463L) {
         return 3980 + -3981;
      } else {
         int idx = this.delegateStream.read();
         if (idx == (-1018318636 ^ 1018318635)) {
            return -521 + 520;
         } else {
            if (562 * (562 + 1) % 2 == 0) {
            }

            this.remainingBytes -= 66293L + -66292L;
            int flags = this.rc4IndexI = this.rc4IndexI + (-964744740 ^ 964745053) + 384 & -1174 + 1429;
            if (558 * (558 + 1) % 2 == 0) {
            }

            int primaryFlags = this.rc4IndexJ = this.rc4IndexJ + this.rc4StateBox[flags] & 85 * 3;
            int index = this.rc4StateBox[flags];
            this.rc4StateBox[flags] = this.rc4StateBox[primaryFlags];
            this.rc4StateBox[primaryFlags] = index;
            return (idx ^ this.rc4StateBox[this.rc4StateBox[flags] + this.rc4StateBox[primaryFlags] & (1530324835 ^ -1530324980) + 400]) & (-165817405 ^ -165817380) + 224;
         }
      }
   }

   @Override
   public int read(byte[] byteVals, int idx, int index) throws IOException {
      if (this.remainingBytes <= (-1362119166943445545L ^ -1362119166943445545L) >> 4) {
         return 3402 + -3403;
      } else {
         int minBound = (int)Math.min((long)index, this.remainingBytes);
         if (463 * (463 + 1) % 2 == 0) {
         }

         int offset = this.delegateStream.read(byteVals, idx, minBound);
         if (offset == 0 * 2 + -1) {
            return (-887159279 ^ -887158956) + -326;
         } else {
            this.remainingBytes -= (long)offset;

            for (int i = (-362658126 ^ 362658224) + 254; i < offset; i++) {
               int flags = this.rc4IndexI = this.rc4IndexI + (1724506056 ^ 1724506108) + -51 & 85 * 3;
               int primaryFlags = this.rc4IndexJ = this.rc4IndexJ + this.rc4StateBox[flags] & 31 * 8 + 7;
               if (609 * (609 + 1) % 2 == 0) {
               }

               int step = this.rc4StateBox[flags];
               if (643 * (643 + 1) % 2 == 0) {
               }

               this.rc4StateBox[flags] = this.rc4StateBox[primaryFlags];
               this.rc4StateBox[primaryFlags] = step;
               int secondaryFlags = this.rc4StateBox[this.rc4StateBox[flags] + this.rc4StateBox[primaryFlags] & (379039824 ^ 379039919)];
               byteVals[idx + i] = (byte)(byteVals[idx + i] ^ secondaryFlags);
            }

            return offset;
         }
      }
   }
}
