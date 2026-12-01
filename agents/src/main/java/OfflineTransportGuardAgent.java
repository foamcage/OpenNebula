import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.util.Set;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public final class OfflineTransportGuardAgent {
    private static final Set<String> TARGETS = Set.of(
        "jdk/internal/net/http/HttpClientFacade",
        "jdk/internal/net/http/HttpClientImpl"
    );

    private static void appendLiteral(MethodVisitor mv, String literal) {
        mv.visitLdcInsn(literal);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/StringBuilder", "append", "(Ljava/lang/String;)Ljava/lang/StringBuilder;", false);
    }

    private static void appendValue(MethodVisitor mv, String typeDescriptor) {
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/StringBuilder", "append", "(" + typeDescriptor + ")Ljava/lang/StringBuilder;", false);
    }

    private static void requestUri(MethodVisitor mv, int requestSlot) {
        mv.visitVarInsn(Opcodes.ALOAD, requestSlot);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/net/http/HttpRequest", "uri", "()Ljava/net/URI;", false);
    }

    private static void emitSafeShape(MethodVisitor mv, int requestSlot) {
        mv.visitFieldInsn(Opcodes.GETSTATIC, "java/lang/System", "err", "Ljava/io/PrintStream;");
        mv.visitTypeInsn(Opcodes.NEW, "java/lang/StringBuilder");
        mv.visitInsn(Opcodes.DUP);
        mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/StringBuilder", "<init>", "()V", false);

        appendLiteral(mv, "NEBULA_PROBE_HTTP_SHAPE: method=");
        mv.visitVarInsn(Opcodes.ALOAD, requestSlot);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/net/http/HttpRequest", "method", "()Ljava/lang/String;", false);
        appendValue(mv, "Ljava/lang/String;");

        appendLiteral(mv, " scheme=");
        requestUri(mv, requestSlot);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/net/URI", "getScheme", "()Ljava/lang/String;", false);
        appendValue(mv, "Ljava/lang/String;");

        appendLiteral(mv, " path_split_fields=");
        requestUri(mv, requestSlot);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/net/URI", "getPath", "()Ljava/lang/String;", false);
        mv.visitLdcInsn("/");
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/String", "split", "(Ljava/lang/String;)[Ljava/lang/String;", false);
        mv.visitInsn(Opcodes.ARRAYLENGTH);
        appendValue(mv, "I");

        appendLiteral(mv, " query_present=");
        requestUri(mv, requestSlot);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/net/URI", "getRawQuery", "()Ljava/lang/String;", false);
        mv.visitMethodInsn(Opcodes.INVOKESTATIC, "java/util/Objects", "nonNull", "(Ljava/lang/Object;)Z", false);
        appendValue(mv, "Z");

        appendLiteral(mv, " authorization_header_present=");
        mv.visitVarInsn(Opcodes.ALOAD, requestSlot);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/net/http/HttpRequest", "headers", "()Ljava/net/http/HttpHeaders;", false);
        mv.visitLdcInsn("Authorization");
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/net/http/HttpHeaders", "firstValue", "(Ljava/lang/String;)Ljava/util/Optional;", false);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/util/Optional", "isPresent", "()Z", false);
        appendValue(mv, "Z");

        appendLiteral(mv, " body_present=");
        mv.visitVarInsn(Opcodes.ALOAD, requestSlot);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/net/http/HttpRequest", "bodyPublisher", "()Ljava/util/Optional;", false);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/util/Optional", "isPresent", "()Z", false);
        appendValue(mv, "Z");

        appendLiteral(mv, " response_handler=");
        mv.visitVarInsn(Opcodes.ALOAD, requestSlot + 1);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/Object", "getClass", "()Ljava/lang/Class;", false);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/Class", "getName", "()Ljava/lang/String;", false);
        appendValue(mv, "Ljava/lang/String;");

        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/StringBuilder", "toString", "()Ljava/lang/String;", false);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/io/PrintStream", "println", "(Ljava/lang/String;)V", false);
    }

    public static void premain(String agentArgs, Instrumentation inst) throws Exception {
        inst.addTransformer(new ClassFileTransformer() {
            @Override
            public byte[] transform(
                Module module,
                ClassLoader loader,
                final String className,
                Class<?> classBeingRedefined,
                ProtectionDomain protectionDomain,
                byte[] classfileBuffer
            ) {
                if (!TARGETS.contains(className)) {
                    return null;
                }
                ClassReader reader = new ClassReader(classfileBuffer);
                ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
                final int[] transformedCount = new int[]{0};
                reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
                    @Override
                    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                        MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                        if ((name.equals("send") || name.equals("sendAsync"))
                            && descriptor.startsWith("(Ljava/net/http/HttpRequest;")
                            && (access & (Opcodes.ACC_NATIVE | Opcodes.ACC_ABSTRACT)) == 0) {
                            mv.visitCode();
                            mv.visitFieldInsn(Opcodes.GETSTATIC, "java/lang/System", "err", "Ljava/io/PrintStream;");
                            mv.visitLdcInsn("NEBULA_PROBE_HTTP_BLOCKED: " + className + "." + name);
                            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/io/PrintStream", "println", "(Ljava/lang/String;)V", false);
                            emitSafeShape(mv, (access & Opcodes.ACC_STATIC) == 0 ? 1 : 0);
                            mv.visitTypeInsn(Opcodes.NEW, "java/io/IOException");
                            mv.visitInsn(Opcodes.DUP);
                            mv.visitLdcInsn("Restoration probe blocked the Java HTTP transport before transmission");
                            mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/io/IOException", "<init>", "(Ljava/lang/String;)V", false);
                            mv.visitInsn(Opcodes.ATHROW);
                            mv.visitMaxs(0, 0);
                            mv.visitEnd();
                            transformedCount[0]++;
                            return null;
                        }
                        return mv;
                    }
                }, 0);

                if (transformedCount[0] == 0) {
                    throw new IllegalStateException("No expected HTTP send methods in " + className);
                }
                System.err.println("NEBULA_PROBE_HTTP_GUARD_TRANSFORMED: " + className + " methods=" + transformedCount[0]);
                return writer.toByteArray();
            }
        }, true);

        for (Class<?> loaded : inst.getAllLoadedClasses()) {
            if (TARGETS.contains(loaded.getName().replace('.', '/'))) {
                if (!inst.isModifiableClass(loaded)) {
                    throw new IllegalStateException("HTTP class cannot be instrumented");
                }
                inst.retransformClasses(loaded);
            }
        }

        System.err.println("NEBULA_PROBE_HTTP_GUARD_INSTALLED");
    }
}
