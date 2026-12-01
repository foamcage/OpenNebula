package zip.nebula.client.util.rotation.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum RotationTargetKind {
   BLOCK,
   ENTITY,
   ROTATION;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
