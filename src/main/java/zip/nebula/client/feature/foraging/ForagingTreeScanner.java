package zip.nebula.client.feature.foraging;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Scheduler;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.core.BlockPos;
public final class ForagingTreeScanner {
   public static final ForagingTreeScanner INSTANCE = new ForagingTreeScanner();
   public static final List items = new ArrayList();
   public static final com.github.benmanes.caffeine.cache.Cache entryCache = Caffeine.newBuilder()
      .maximumSize(1L)
      .expireAfterWrite(2L, TimeUnit.MINUTES)
      .scheduler(Scheduler.systemScheduler())
      .build();
   public static ForagingBlock foragingBlock;
   public static final Map lookupMap;

   public final List getItems() {
      return items;
   }

   public final List resolveItems(ForagingBlock foragingBlock2) {
      Iterable iterable = items;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         ForagingTreeScanner.MappedTree mappedTree = (ForagingTreeScanner.MappedTree)item;
         if (Objects.equals(mappedTree.getBlockName(), foragingBlock2.getText()) && !ForagingTreeBlacklist.INSTANCE.canHandleForagingBlock(foragingBlock2, mappedTree.getBlocks())) {
            list.add(item);
         }
      }

      return (List)list;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfdce70} ({@code Java_zip_nebula_client_lllllllIIllIIlIIlllIIIIlIllIIllllIlllIIllllIlllIlIllIllllllIIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllllllIIllIIlIIlllIIIIlIllIIllllIlllIIllllIlllIlIllIllllllIIlll}
    * @jniSymbol {@code IlIllIIllIIlIlIlIlIlIIIIlIllIlllIlllllllIIllIlIIlllIIllllIIlIIIl}
    */
   public final native void scanTreesForBlockType(ForagingBlock foragingBlock2);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfdce70} ({@code Java_zip_nebula_client_lllllllIIllIIlIIlllIIIIlIllIIllllIlllIIllllIlllIlIllIllllllIIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllllllIIllIIlIIlllIIIIlIllIIllllIlllIIllllIlllIlIllIllllllIIlll}
    * @jniSymbol {@code IIlIlllllIIlIIllllIllIlIIIlllIIlIIllllIIIIIIIlIlIIlIlIlllIlIlllI}
    */
   public final native void scanTreesWithFilter(ForagingBlock foragingBlock2, Function1 callback);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfdce70} ({@code Java_zip_nebula_client_lllllllIIllIIlIIlllIIIIlIllIIllllIlllIIllllIlllIlIllIllllllIIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllllllIIllIIlIIlllIIIIlIllIIllllIlllIIllllIlllIlIllIllllllIIlll}
    * @jniSymbol {@code lllIlIIIIllIllIIlIlIlIlIlIIIIlIIIIIIIIIlIlIIlIlllIIIIIIlllIllllI}
    */
   private final native String computeTreeCacheKey(ForagingBlock foragingBlock2, byte byteVal, byte[] byteVals);

   private BlockPos createBlockPos(List list) {
      return new BlockPos(((Number)list.get(0)).intValue(), ((Number)list.get(1)).intValue(), ((Number)list.get(2)).intValue());
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfdce70} ({@code Java_zip_nebula_client_lllllllIIllIIlIIlllIIIIlIllIIllllIlllIIllllIlllIlIllIllllllIIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllllllIIllIIlIIlllIIIIlIllIIllllIlllIIllllIlllIlIllIllllllIIlll}
    * @jniSymbol {@code lllIIIllllIlIlIIlIllllllIIlllllIIIlIIlIlIIlIIlIlIlIllIlIIlIlIIll}
    */
   public final native void invalidateTreeScanCache();

   private static final Unit resolveForagingBlock(ForagingBlock foragingBlock2, Function1 callback, byte byteVal, byte[] byteVals) {
      if (Objects.equals(foragingBlock, foragingBlock2)) {
         String str = INSTANCE.computeTreeCacheKey(foragingBlock2, byteVal, byteVals);
         if (str != null) {
            callback.invoke(str);
         }
      }

      return Unit.INSTANCE;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      Pair[] pairs = new Pair[]{
         TuplesKt.to(ForagingTreeRegistry.GalateaTrees.INSTANCE.getFIG(), 4779954852333918891L),
         TuplesKt.to(ForagingTreeRegistry.GalateaTrees.INSTANCE.getMANGROVE(), -4567563509048164085L),
         TuplesKt.to(ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX(), -3648123483863469900L)
      };
      lookupMap = MapsKt.mapOf(pairs);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfdce70}
    * JNI Export: {@code Java_zip_nebula_client_lllllllIIllIIlIIlllIIIIlIllIIllllIlllIIllllIlllIlIllIllllllIIlll__00024obliqa}
    * Original Class: {@code zip/nebula/client/lllllllIIllIIlIIlllIIIIlIllIIllllIlllIIllllIlllIlIllIllllllIIlll}
    */
   private static native void $obliqa();

   public static final class MappedTree {
      public final String blockName;
      public final List blocks;
      public final List groundPositions;

      public MappedTree(String blockName2, List blocks2, List groundPositions2) {
         this.blockName = blockName2;
         this.blocks = blocks2;
         this.groundPositions = groundPositions2;
      }

      public final String getBlockName() {
         return this.blockName;
      }

      public final List getBlocks() {
         return this.blocks;
      }

      public final List getGroundPositions() {
         return this.groundPositions;
      }

      @Override
      public String toString() {
         List groundPositions2 = this.groundPositions;
         List blocks2 = this.blocks;
         String blockName2 = this.blockName;
         return "MappedTree(blockName=" + blockName2 + ", blocks=" + blocks2 + ", groundPositions=" + groundPositions2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.blockName.hashCode();
         idx = idx * 31 + this.blocks.hashCode();
         return idx * 31 + this.groundPositions.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ForagingTreeScanner.MappedTree)) {
            return false;
         } else {
            ForagingTreeScanner.MappedTree mappedTree = (ForagingTreeScanner.MappedTree)other;
            if (!Objects.equals(this.blockName, mappedTree.blockName)) {
               return false;
            } else {
               return (Objects.equals(this.blocks, mappedTree.blocks)) && (Objects.equals(this.groundPositions, mappedTree.groundPositions));
            }
         }
      }
   }
}
