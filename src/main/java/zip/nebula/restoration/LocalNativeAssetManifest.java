package zip.nebula.restoration;

import java.util.Map;

public final class LocalNativeAssetManifest {
   public static final String HYPERLANE_SHA256 = "6ea4d2d1a8ec5a19e28d321d777be9268e57576f5cfb36a56f1457c70e68c55f";
   public static final String HYPERLANE_CACHE = "4807d804e7194ca4f4c7757777d3f24f683c39ecb54405395ef0bf2e2cb5e0f5";
   public static final String CINEWIRE_SHA256 = "f424d0b6c5cd471d2801ae49974e5681c56ef8ed8c3fb4c743a31b0dba1447bc";
   public static final String CINEWIRE_CACHE = "22f1213c60fdcc683e76bdef33b279ed530f18db4edafd51a1b95bff7dcab1f4";
   public static final Map CINEWIRE_MEMBERS = Map.ofEntries(
      Map.entry("avcodec-62.dll", "2344b05b43a99007a503228504e344843963b96741477ce9471fb6eb49b6884e"),
      Map.entry("avdevice-62.dll", "5b90dab1e2af8add0200ae0515900426b2a44cfa90610867d7d9dbac2be6d538"),
      Map.entry("avfilter-11.dll", "00b89b857c8db8a77ee7cc32a6d87534691f59c8d8df966d774a1c0d77c763dc"),
      Map.entry("avformat-62.dll", "76f00768818f12e3db07187d6f13c0f06d7e97621179ccb10995bfe4f926b3cf"),
      Map.entry("avutil-60.dll", "e7b836f26aac5d9f608d0b25273124938444af28cc5ae5df6fdb4a5c95c91665"),
      Map.entry("cinewire.dll", "1a828a4b5275c8957ee9e96af63771f500e3f3912e554c84f78f46ca70c67a95"),
      Map.entry("swresample-6.dll", "00041bc5d1944a7ddc84e11b98c8832d85dc19d3ec0e19fbdf97e195f4b36b6d"),
      Map.entry("swscale-9.dll", "1178ed0dd19bd4a99fae769270b74a75a750bd5b6430c59f740bf37a4452dcd3")
   );
}
