package zip.nebula.client.feature.dungeonutils.route;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.util.rotation.core.Rotation;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerDungeonNode;
import zip.nebula.client.feature.dungeonutils.secret.EtherwarpDungeonNode;
public final class DungeonNodeTransformer {
   public static final DungeonNode resolveDungeonNode(DungeonNode dungeonNode, Function1 callback, Function1 callback2) {
      return switch ((Object) (dungeonNode)) {
         case zip.nebula.client.feature.dungeonutils.secret.EtherwarpDungeonNode _ -> {
            EtherwarpDungeonNode etherwarpDungeonNode = (EtherwarpDungeonNode)dungeonNode;
            BlockPos pos = (BlockPos)callback.invoke(((EtherwarpDungeonNode)dungeonNode).getPos());
            BlockPos pos2 = (BlockPos)callback.invoke(((EtherwarpDungeonNode)dungeonNode).getTargetPos());
            Rotation rotation = ((EtherwarpDungeonNode)dungeonNode).getRotation();
            Rotation rotation2 = rotation != null ? (Rotation)callback2.invoke(rotation) : null;
            yield EtherwarpDungeonNode.copyWithDefaults(etherwarpDungeonNode, pos2, rotation2, false, pos, 0, false, 0, false, false, false, false, 2036, null);
         }
         case zip.nebula.client.feature.dungeonutils.route.RotateDungeonNode _ -> {
            RotateDungeonNode rotateDungeonNode = (RotateDungeonNode)dungeonNode;
            BlockPos pos3 = (BlockPos)callback.invoke(((RotateDungeonNode)dungeonNode).getPos());
            BlockPos targetPos = ((RotateDungeonNode)dungeonNode).getTargetPos();
            BlockPos pos4 = targetPos != null ? (BlockPos)callback.invoke(targetPos) : null;
            Rotation rotation3 = ((RotateDungeonNode)dungeonNode).getRotation();
            yield RotateDungeonNode.copyWithDefaults(
               rotateDungeonNode, rotation3 != null ? (Rotation)callback2.invoke(rotation3) : null, pos4, pos3, 0, false, 0, false, false, false, false, 1016, null
            );
         }
         case zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerDungeonNode _ -> {
            DungeonBreakerDungeonNode dungeonBreakerDungeonNode = (DungeonBreakerDungeonNode)dungeonNode;
            BlockPos pos5 = (BlockPos)callback.invoke(((DungeonBreakerDungeonNode)dungeonNode).getPos());
            Iterable blocks = ((DungeonBreakerDungeonNode)dungeonNode).getBlocks();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(blocks, 10));

            for (Object item : blocks) {
               list.add(callback.invoke(item));
            }

            yield DungeonBreakerDungeonNode.copyWithDefaults(dungeonBreakerDungeonNode, (List)list, false, pos5, 0, false, 0, false, false, false, false, 1018, null);
         }
         case zip.nebula.client.feature.dungeonutils.route.LeftClickItemDungeonNode _ -> (DungeonNode)LeftClickItemDungeonNode.copyWithDefaults(
         (LeftClickItemDungeonNode)dungeonNode,
         null,
         (BlockPos)callback.invoke(((LeftClickItemDungeonNode)dungeonNode).getPos()),
         0,
         false,
         0,
         false,
         false,
         false,
         false,
         509,
         null
      );
         case zip.nebula.client.feature.dungeonutils.route.RightClickItemDungeonNode _ -> (DungeonNode)RightClickItemDungeonNode.copyWithDefaults(
         (RightClickItemDungeonNode)dungeonNode,
         null,
         false,
         (BlockPos)callback.invoke(((RightClickItemDungeonNode)dungeonNode).getPos()),
         0,
         false,
         0,
         false,
         false,
         false,
         false,
         1019,
         null
      );
         case zip.nebula.client.feature.dungeonutils.route.WalkDungeonNode _ -> (DungeonNode)WalkDungeonNode.copyWithDefaults(
         (WalkDungeonNode)dungeonNode,
         null,
         0.0,
         (BlockPos)callback.invoke(((WalkDungeonNode)dungeonNode).getPos()),
         0,
         false,
         0,
         false,
         false,
         false,
         false,
         1019,
         null
      );
         case zip.nebula.client.feature.dungeonutils.route.ChatDungeonNode _ -> (DungeonNode)ChatDungeonNode.copyWithDefaults(
         (ChatDungeonNode)dungeonNode,
         null,
         (BlockPos)callback.invoke(((ChatDungeonNode)dungeonNode).getPos()),
         0,
         false,
         0,
         false,
         false,
         false,
         false,
         509,
         null
      );
         case zip.nebula.client.feature.dungeonutils.route.SwapItemDungeonNode _ -> (DungeonNode)SwapItemDungeonNode.copyWithDefaults(
         (SwapItemDungeonNode)dungeonNode,
         null,
         (BlockPos)callback.invoke(((SwapItemDungeonNode)dungeonNode).getPos()),
         0,
         false,
         0,
         false,
         false,
         false,
         false,
         509,
         null
      );
         case zip.nebula.client.feature.dungeonutils.route.MovementRecorderDungeonNode _ -> {
            MovementRecorderDungeonNode movementRecorderDungeonNode = (MovementRecorderDungeonNode)dungeonNode;
            BlockPos pos6 = (BlockPos)callback.invoke(((MovementRecorderDungeonNode)dungeonNode).getPos());
            Rotation startRotation = ((MovementRecorderDungeonNode)dungeonNode).getStartRotation();
            Rotation rotation4 = startRotation != null ? (Rotation)callback2.invoke(startRotation) : null;
            yield MovementRecorderDungeonNode.copyWithDefaults(movementRecorderDungeonNode, false, rotation4, null, pos6, 0, false, 0, false, false, false, false, 2037, null);
         }
         case null, default -> throw new NoWhenBranchMatchedException();
      };
   }
}
