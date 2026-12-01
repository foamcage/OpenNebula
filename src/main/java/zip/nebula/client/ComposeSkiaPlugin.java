package zip.nebula.client;

import java.util.Set;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import zip.nebula.client.nativebridge.KeepNative;
import zip.nebula.client.nativebridge.NativeBridge;

@KeepNative
public class ComposeSkiaPlugin implements IMixinConfigPlugin {
   public static final Set TARGETS = Set.of(
      "androidx.compose.ui.node.RootNodeOwner",
      "androidx.compose.ui.node.RootNodeOwner$OwnerImpl",
      "androidx.compose.ui.node.RootNodeOwner$OwnedLayerManagerImpl"
   );

   private static AbstractInsnNode construction(InsnList insnList, TypeInsnNode typeInsnNode) {
      AbstractInsnNode next = typeInsnNode.getNext();
      AbstractInsnNode abstractInsnNode = next;

      do {
         if (abstractInsnNode instanceof MethodInsnNode) {
            MethodInsnNode methodInsnNode = (MethodInsnNode)abstractInsnNode;
            if (methodInsnNode.getOpcode() == 183 && methodInsnNode.owner.equals(typeInsnNode.desc) && methodInsnNode.name.equals("<init>")) {
               InsnList insnList2 = popArguments(((MethodInsnNode)abstractInsnNode).desc);
               insnList2.add(new InsnNode(1));
               AbstractInsnNode last = insnList2.getLast();
               insnList.insert(abstractInsnNode, insnList2);
               insnList.remove(abstractInsnNode);
               insnList.remove(next);
               insnList.remove(typeInsnNode);
               return last;
            }
         }

         abstractInsnNode = abstractInsnNode.getNext();
      } while (abstractInsnNode != null);

      throw new IllegalStateException("No constructor call after new " + typeInsnNode.desc);
   }

   private static InsnList popArguments(String str) {
      InsnList insnList = new InsnList();
      Type[] argumentTypes = Type.getArgumentTypes(str);

      for (int i = argumentTypes.length - 1; i >= 0; i--) {
         insnList.add(new InsnNode(argumentTypes[i].getSize() == 2 ? 88 : 87));
      }

      return insnList;
   }

   private static void strip(InsnList insnList) {

      for (Object first = insnList.getFirst(); first != null; first = ((org.objectweb.asm.tree.AbstractInsnNode)(first)).getNext()) {
         if (first instanceof TypeInsnNode) {
            TypeInsnNode typeInsnNode = (TypeInsnNode)first;
            if (typeInsnNode.getOpcode() == 187
               && (typeInsnNode.desc.equals("androidx/compose/ui/graphics/SkiaGraphicsContext") || typeInsnNode.desc.equals("androidx/compose/ui/text/platform/FontLoader"))) {
               first = construction(insnList, typeInsnNode);
               continue;
            }
         }

         if (first instanceof MethodInsnNode) {
            MethodInsnNode methodInsnNode = (MethodInsnNode)first;
            if (methodInsnNode.owner.equals("androidx/compose/ui/graphics/SkiaGraphicsContext")) {
               first = skiaCall(insnList, methodInsnNode);
               continue;
            }
         }

         if (first instanceof MethodInsnNode) {
            MethodInsnNode methodInsnNode2 = (MethodInsnNode)first;
            if (methodInsnNode2.owner.endsWith("GraphicsLayerOwnerLayer_skikoKt") && methodInsnNode2.name.startsWith("setLightingInfo-")) {
               MethodInsnNode methodInsnNode3 = new MethodInsnNode(
                  184,
                  "zip/nebula/client/ui/ComposePlatformInit",
                  "setLightingInfo",
                  "(Ljava/lang/Object;JLandroidx/compose/ui/unit/Density;J)V",
                  false
               );
               insnList.set(methodInsnNode2, methodInsnNode3);
               first = methodInsnNode3;
            }
         }
      }
   }

   @Override
   public void preApply(String str, ClassNode classNode, String str2, IMixinInfo iMixinInfo) {
      if (TARGETS.contains(str)) {
         for (MethodNode methodNode : classNode.methods) {
            strip(methodNode.instructions);
         }
      }
   }

   private static AbstractInsnNode skiaCall(InsnList insnList, MethodInsnNode methodInsnNode) {
      InsnList insnList2 = popArguments(methodInsnNode.desc);
      insnList2.add(new InsnNode(87));
      String name = methodInsnNode.name;
      switch (name) {
         case "createGraphicsLayer":
            insnList2.add(
               new MethodInsnNode(
                  184,
                  "zip/nebula/client/ui/ComposePlatformInit",
                  "createGraphicsLayer",
                  "()Landroidx/compose/ui/graphics/layer/GraphicsLayer;",
                  false
               )
            );
         case "close":
            AbstractInsnNode last = insnList2.getLast();
            insnList.insert(methodInsnNode, insnList2);
            insnList.remove(methodInsnNode);
            return last;
         default:
            String desc = methodInsnNode.desc;
            String name2 = methodInsnNode.name;
            throw new IllegalStateException("Unexpected Skia graphics context call " + name2 + desc);
      }
   }
}
