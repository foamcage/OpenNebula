package zip.nebula.client.feature.dungeonutils.route;

import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
public final class DungeonNodeValidator {
   public final RoutesFeature.RoutesContext entry;
   public final BlockPos blockPos;
   public final boolean enabled;
   public final ClientLevel clientLevel;
   public boolean secondaryEnabled;
   public final BlockPos secondaryBlockPos;
   public final DungeonNodeDraft dungeonNodeDraft;
   public final MutableState uiState;
   public final MutableState secondaryUiState;
   public final MutableState altUiState;
   public final MutableState fallbackUiState;
   public final MutableIntState mutableIntState;

   private int resolveMutableInt() {
      IntState mutableIntState2 = this.mutableIntState;
      return mutableIntState2.getIntValue();
   }

   public static final Rotation resolveEntry(DungeonNodeValidator dungeonNodeValidator, Rotation rotation) {
      RoomTransform transform = dungeonNodeValidator.entry.getTransform();
      if (transform != null) {
         Rotation rotation2 = transform.localToWorldRotation(rotation);
         if (rotation2 != null) {
            return rotation2;
         }
      }

      return rotation;
   }

   public final boolean isValidatorReady() {
      return this.canHandleCallback(((kotlin.jvm.functions.Function0) () -> DungeonNodeValidator.resolveDungeonNode(this)));
   }

   public final RoutesFeature.RoutesContext getEntry() {
      return this.entry;
   }

   public final boolean isValidatorReadySecondary() {
      DungeonNode secondaryUi = this.getSecondaryUi();
      if (secondaryUi == null) {
         return true;
      } else {
         DungeonNode dungeonNode = secondaryUi;
         return this.canHandleCallback(((kotlin.jvm.functions.Function0) () -> DungeonNodeValidator.resolveEntryAlt(this, dungeonNode)));
      }
   }

   public final boolean canHandleDungeonNode(DungeonNode dungeonNode) {
      return this.canHandleCallback(((kotlin.jvm.functions.Function0) () -> DungeonNodeValidator.resolveEntrySecondary(this, dungeonNode)));
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final void setFallbackUi(String str) {
      MutableState fallbackUiState2 = this.fallbackUiState;
      fallbackUiState2.setValue(str);
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public static final Unit resolveDungeonNode(DungeonNodeValidator dungeonNodeValidator) {
      DungeonNodeType uiState2 = dungeonNodeValidator.getUiState();
      if (uiState2 == null) {
         throw new IllegalStateException("Select a node type.".toString());
      } else {
         DungeonNodeType dungeonNodeType = uiState2;
         DungeonNode dungeonNode = DungeonNodeDraft.invokeWithDefaults(dungeonNodeValidator.dungeonNodeDraft, dungeonNodeType, null, 2, null);
         RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(dungeonNode.getPos());
         if ((routesContext != null ? routesContext.getNodesList() : null) != dungeonNodeValidator.entry.getNodesList() || !Objects.equals(routesContext.getTransform(), dungeonNodeValidator.entry.getTransform())
            )
          {
            String str = "Position must stay within " + dungeonNodeValidator.entry.getName() + ". Open a new editor for another room.";
            throw new IllegalArgumentException(str.toString());
         } else {
            dungeonNodeValidator.entry
               .getNodesList()
               .add(
                  DungeonNodeTransformer.resolveDungeonNode(dungeonNode, ((kotlin.jvm.functions.Function1) (_a0) -> ((RoutesFeature.RoutesContext)(dungeonNodeValidator.entry)).resolveTransform(((BlockPos) _a0))), ((kotlin.jvm.functions.Function1) (_a0) -> ((RoutesFeature.RoutesContext)(dungeonNodeValidator.entry)).resolveTransformAlt(((zip.nebula.client.util.rotation.core.Rotation) _a0))))
               );
            dungeonNodeValidator.updateNodeValidator();
            return Unit.INSTANCE;
         }
      }
   }

   public static final Unit resolveEntryAlt(DungeonNodeValidator dungeonNodeValidator, DungeonNode dungeonNode) {
      List nodesList = dungeonNodeValidator.entry.getNodesList();
      int idx = 0;
      Iterator it = nodesList.iterator();

      int index;
      index = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         DungeonNode dungeonNode2 = (DungeonNode)obj;
         if (dungeonNode2 == dungeonNode) {
            index = idx;
            break;
         }

         idx++;
      }

      int index2 = index;
      if (index2 < 0) {
         String str = "This node no longer exists.";
         throw new IllegalArgumentException(str.toString());
      } else {
         DungeonNodeDraft altUi = dungeonNodeValidator.getAltUi();
         if (altUi == null) {
            String text = "Required value was null.";
            throw new IllegalStateException(text.toString());
         } else {
            DungeonNode dungeonNode3 = DungeonNodeTransformer.resolveDungeonNode(
               altUi.resolveDungeonNode(DungeonNodeType.Companion.resolveVtjsybEnumForContext(dungeonNode), dungeonNodeValidator.blockPos),
               ((kotlin.jvm.functions.Function1) (_a0) -> ((RoutesFeature.RoutesContext)(dungeonNodeValidator.entry)).resolveTransform(((BlockPos) _a0))),
               ((kotlin.jvm.functions.Function1) (_a0) -> ((RoutesFeature.RoutesContext)(dungeonNodeValidator.entry)).resolveTransformAlt(((zip.nebula.client.util.rotation.core.Rotation) _a0)))
            );
            if (!Objects.equals(dungeonNode3, dungeonNode)) {
               dungeonNodeValidator.entry.getNodesList().set(index2, dungeonNode3);
               dungeonNodeValidator.updateSecondaryUi(dungeonNode3);
               dungeonNodeValidator.updateNodeValidator();
            }

            return Unit.INSTANCE;
         }
      }
   }

   public static final Unit resolveEntrySecondary(DungeonNodeValidator dungeonNodeValidator, DungeonNode dungeonNode) {
      List nodesList = dungeonNodeValidator.entry.getNodesList();
      int idx = 0;
      Iterator it = nodesList.iterator();

      int index;
      index = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         DungeonNode dungeonNode2 = (DungeonNode)obj;
         if (dungeonNode2 == dungeonNode) {
            index = idx;
            break;
         }

         idx++;
      }

      int index2 = index;
      if (index2 < 0) {
         String str = "This node no longer exists.";
         throw new IllegalArgumentException(str.toString());
      } else {
         dungeonNodeValidator.entry.getNodesList().remove(index2);
         dungeonNodeValidator.updateNodeValidator();
         return Unit.INSTANCE;
      }
   }

   public final DungeonNodeType getEnabled() {
      DungeonNodeType dungeonNodeType;
      if (this.enabled) {
         dungeonNodeType = this.getUiState();
      } else {
         DungeonNode secondaryUi = this.getSecondaryUi();
         if (secondaryUi != null) {
            DungeonNode dungeonNode = secondaryUi;
            DungeonNodeType.CompanionHandler Companion = DungeonNodeType.Companion;
            dungeonNodeType = Companion.resolveVtjsybEnumForContext(dungeonNode);
         } else {
            dungeonNodeType = null;
         }
      }

      return dungeonNodeType;
   }

   public final boolean isSecondaryEnabled() {
      if (!this.secondaryEnabled && this.clientLevel != null && MinecraftAccessor.getInstance().level == this.clientLevel) {
         RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(this.blockPos);
         if (routesContext == null) {
            return false;
         } else {
            RoutesFeature.RoutesContext routesContext2 = routesContext;
            return routesContext2.getNodesList() == this.entry.getNodesList() && Objects.equals(routesContext2.getTransform(), this.entry.getTransform());
         }
      } else {
         return false;
      }
   }

   private boolean canHandleCallback(Function0 action) {
      boolean flag;
      try {
         if (!this.isSecondaryEnabled()) {
            String str = "This editor has expired. Open a new editor in the world.";
            throw new IllegalArgumentException(str.toString());
         }

         action.invoke();
         this.setFallbackUi(null);
         flag = true;
      } catch (IllegalArgumentException ex) {
         this.setFallbackUi(ex.getMessage());
         flag = false;
      }

      return flag;
   }

   public final DungeonNodeDraft getAltUi() {
      androidx.compose.runtime.State altUiState2 = this.altUiState;
      return (DungeonNodeDraft)altUiState2.getValue();
   }

   public final DungeonNodeType getUiState() {
      androidx.compose.runtime.State uiState2 = this.uiState;
      return (DungeonNodeType)uiState2.getValue();
   }

   public final boolean isValidatorReadyAlt() {
      return this.canHandleCallback(((kotlin.jvm.functions.Function0) () -> DungeonNodeValidator.resolveEntry(this)));
   }

   public static final Unit resolveEntry(DungeonNodeValidator dungeonNodeValidator) {
      CollectionsKt.removeAll(dungeonNodeValidator.entry.getNodesList(), ((kotlin.jvm.functions.Function1) dungeonNode -> DungeonNodeValidator.shouldSecondaryBlock(dungeonNodeValidator, (DungeonNode) dungeonNode)));
      dungeonNodeValidator.updateNodeValidator();
      return Unit.INSTANCE;
   }

   public DungeonNodeValidator(RoutesFeature.RoutesContext entry2, BlockPos blockPos2, boolean enabled2) {
      this.entry = entry2;
      this.blockPos = blockPos2;
      this.enabled = enabled2;
      this.clientLevel = MinecraftAccessor.getInstance().level;
      this.secondaryBlockPos = this.entry.resolveTransform(this.blockPos);
      this.dungeonNodeDraft = new DungeonNodeDraft(this.blockPos, Rotation.COMPANION.getRotationSecondary());
      this.uiState = ComposeStateUtils.mutableStateOf(null);
      this.secondaryUiState = ComposeStateUtils.mutableStateOf(null);
      this.altUiState = ComposeStateUtils.mutableStateOf(null);
      this.fallbackUiState = ComposeStateUtils.mutableStateOf(null);
      this.mutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);
   }

   public final boolean isEnabledAlt() {
      if (!this.enabled && !this.isValidatorReadySecondary()) {
         return false;
      } else {
         this.setUiState(null);
         this.updateSecondaryUi(null);
         this.updateAltUi(null);
         this.setFallbackUi(null);
         return true;
      }
   }

   public final DungeonNode getSecondaryUi() {
      androidx.compose.runtime.State secondaryUiState2 = this.secondaryUiState;
      return (DungeonNode)secondaryUiState2.getValue();
   }

   public final void setUiState(DungeonNodeType dungeonNodeType) {
      MutableState uiState2 = this.uiState;
      uiState2.setValue(dungeonNodeType);
   }

   private void updateNodeValidator() {
      int idx = this.resolveMutableInt();
      this.updateMutableInt(idx + 1);
      if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
         RoutesFeature.INSTANCE.clearState();
      }

      DungeonRouteStorage.INSTANCE.updateActiveSecondary();
   }

   private void updateAltUi(DungeonNodeDraft dungeonNodeDraft2) {
      MutableState altUiState2 = this.altUiState;
      altUiState2.setValue(dungeonNodeDraft2);
   }

   public final DungeonNodeDraft getEnabledSecondary() {
      return this.enabled ? this.dungeonNodeDraft : this.getAltUi();
   }

   public static final boolean shouldSecondaryBlock(DungeonNodeValidator dungeonNodeValidator, DungeonNode dungeonNode) {
      return Objects.equals(dungeonNode.getPos(), dungeonNodeValidator.secondaryBlockPos);
   }

   public final void updateSecondaryEnabled() {
      this.secondaryEnabled = true;
   }

   public final List getEntryAlt() {
      this.resolveMutableInt();
      Iterable nodesList = this.entry.getNodesList();
      Collection list = new ArrayList();

      for (Object item : nodesList) {
         DungeonNode dungeonNode = (DungeonNode)item;
         if (Objects.equals(dungeonNode.getPos(), this.secondaryBlockPos)) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public static final BlockPos resolveEntryExtra(DungeonNodeValidator dungeonNodeValidator, BlockPos pos) {
      RoomTransform transform = dungeonNodeValidator.entry.getTransform();
      if (transform != null) {
         BlockPos pos2 = transform.localToWorldPos(pos);
         if (pos2 != null) {
            return pos2;
         }
      }

      return pos;
   }

   private void updateMutableInt(int idx) {
      MutableIntState mutableIntState2 = this.mutableIntState;
      mutableIntState2.setIntValue(idx);
   }

   public final void setEntry(DungeonNode dungeonNode) {
      if (this.isSecondaryEnabled()) {
         Iterable nodesList = this.entry.getNodesList();
         boolean flag;
         if (nodesList instanceof Collection && ((Collection)nodesList).isEmpty()) {
            flag = true;
         } else {
            label44: {
               for (Object item : nodesList) {
                  DungeonNode dungeonNode2 = (DungeonNode)item;
                  if (dungeonNode2 == dungeonNode) {
                     flag = false;
                     break label44;
                  }
               }

               flag = true;
            }
         }

         if (!flag) {
            this.updateSecondaryUi(dungeonNode);
            DungeonNode dungeonNode3 = DungeonNodeTransformer.resolveDungeonNode(dungeonNode, ((kotlin.jvm.functions.Function1) pos -> DungeonNodeValidator.resolveEntryExtra(this, (BlockPos) pos)), ((kotlin.jvm.functions.Function1) rotation -> DungeonNodeValidator.resolveEntry(this, (Rotation) rotation)));
            this.updateAltUi(new DungeonNodeDraft(this.blockPos, Rotation.COMPANION.getRotationSecondary(), dungeonNode3));
            this.setFallbackUi(null);
            return;
         }
      }
   }

   public final String getFallbackUi() {
      androidx.compose.runtime.State fallbackUiState2 = this.fallbackUiState;
      return (String)fallbackUiState2.getValue();
   }

   private void updateSecondaryUi(DungeonNode dungeonNode) {
      MutableState secondaryUiState2 = this.secondaryUiState;
      secondaryUiState2.setValue(dungeonNode);
   }




}
