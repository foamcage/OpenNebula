package zip.nebula.client.feature.miningqol.fossil;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;

public enum FossilTransform {
   ROTATE_0(((kotlin.jvm.functions.Function1) fossilShape -> FossilTransform.resolveFossilShape((FossilShape) fossilShape))),
   ROTATE_90(((kotlin.jvm.functions.Function1) fossilShape -> FossilTransform.resolveFossilShapeNow((FossilShape) fossilShape))),
   ROTATE_180(((kotlin.jvm.functions.Function1) fossilShape -> FossilTransform.resolveFossilShapeSafe((FossilShape) fossilShape))),
   ROTATE_270(((kotlin.jvm.functions.Function1) fossilShape -> FossilTransform.resolveFossilShapeDirect((FossilShape) fossilShape))),
   FLIP_ROTATE_0(((kotlin.jvm.functions.Function1) fossilShape -> FossilTransform.resolveFossilShapeFast((FossilShape) fossilShape))),
   FLIP_ROTATE_90(((kotlin.jvm.functions.Function1) fossilShape -> FossilTransform.resolveFossilShapeCached((FossilShape) fossilShape))),
   FLIP_ROTATE_180(((kotlin.jvm.functions.Function1) fossilShape -> FossilTransform.resolveFossilShapeActive((FossilShape) fossilShape))),
   FLIP_ROTATE_270(((kotlin.jvm.functions.Function1) fossilShape -> FossilTransform.resolveFossilShapeNext((FossilShape) fossilShape)));

   public static final FossilTransform.CompanionHandler Companion = new FossilTransform.CompanionHandler(null);
   public final Function1 handlerCallback;
   public static final List ITEMS;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private FossilTransform(Function1 handlerCallback2) {
      this.handlerCallback = handlerCallback2;
   }

   public final Function1 getHandlerCallback() {
      return this.handlerCallback;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   public static final FossilShape resolveFossilShape(FossilShape fossilShape) {
      return fossilShape.resolveFossilShape(0);
   }

   public static final FossilShape resolveFossilShapeNow(FossilShape fossilShape) {
      return fossilShape.resolveFossilShape(90);
   }

   public static final FossilShape resolveFossilShapeSafe(FossilShape fossilShape) {
      return fossilShape.resolveFossilShape(180);
   }

   public static final FossilShape resolveFossilShapeDirect(FossilShape fossilShape) {
      return fossilShape.resolveFossilShape(270);
   }

   public static final FossilShape resolveFossilShapeFast(FossilShape fossilShape) {
      return fossilShape.resolveFossilShape(0).getFossilShapeSafe();
   }

   public static final FossilShape resolveFossilShapeCached(FossilShape fossilShape) {
      return fossilShape.resolveFossilShape(90).getFossilShapeSafe();
   }

   public static final FossilShape resolveFossilShapeActive(FossilShape fossilShape) {
      return fossilShape.resolveFossilShape(180).getFossilShapeSafe();
   }

   public static final FossilShape resolveFossilShapeNext(FossilShape fossilShape) {
      return fossilShape.resolveFossilShape(270).getFossilShapeSafe();
   }

   public static final List getITEMS() {
      return ITEMS;
   }

   static {
      FossilTransform[] fossilTransforms = new FossilTransform[]{ROTATE_0, ROTATE_90, ROTATE_180, ROTATE_270};
      ITEMS = CollectionsKt.listOf(fossilTransforms);
   }

   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final List getItems() {
         return FossilTransform.getITEMS();
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
