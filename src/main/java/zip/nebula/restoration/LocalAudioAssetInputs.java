package zip.nebula.restoration;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

public final class LocalAudioAssetInputs {
   public static final Map HASHES = Map.of(
      "scream.wav",
      "683fa3b89db8fc00845c5715c42408d2174b41cf76c6c1c042e01ab04f99578e",
      "kuudra-lego.wav",
      "c163a97bfa0190bd301258fc63fe1b819e25d7470b9ca659491ce6d843d63264",
      "metal-pipe.wav",
      "4a63ef59d1bc680c4510c2c5f08866b10e30cb7bdc7b537605a299e62fbba923"
   );

   public static Object tryBytes(String str) throws Exception {
      if (str == null) {
         return null;
      } else {
         String str2 = (String)HASHES.get(str);
         if (str2 == null) {
            return null;
         } else {
            byte[] byteVals;
            try (InputStream resourceAsStream = LocalAudioAssetInputs.class.getResourceAsStream("/nebula-restoration/audio/" + str)) {
               if (resourceAsStream == null) {
                  throw new IOException("Required original audio resource is missing: " + str);
               }

               byteVals = resourceAsStream.readNBytes(4194305);
            }

            if (byteVals.length <= 4194304 && HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(byteVals)).equals(str2)) {
               System.err.println("NEBULA_LOCAL_AUDIO_INPUT: " + str + "; original-captured-bytes");
               return byteVals;
            } else {
               throw new IOException("Original audio resource identity differs: " + str);
            }
         }
      }
   }
}
