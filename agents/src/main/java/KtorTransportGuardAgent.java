import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.MessageDigest;
import java.security.ProtectionDomain;
import java.util.HexFormat;
import java.util.Map;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public final class KtorTransportGuardAgent {
    private static final String ENGINE = "io/ktor/client/engine/okhttp/OkHttpEngine";
    private static final String CALL = "okhttp3/internal/connection/RealCall";
    private static final String HELPER = "nebulaTransportGuard";
    private static final String HELPER_DESCRIPTOR = "(Ljava/lang/String;)V";
    private static final Map<String, String> HASHES = Map.of(
        ENGINE,
        "8d209eead9d1ab6b81986a45f08dfae1b7cd9bca1d6f16a18d4ef031ff091da8",
        CALL,
        "8e072744d9c2ae4193d987dcd0eb9975deb951823df9a9a160565e1f995c250a"
    );
    private static final Map<String, Map<String, String>> METHODS = Map.of(
        ENGINE,
        Map.of("execute", "(Lio/ktor/client/request/HttpRequestData;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;"),
        CALL,
        Map.of("execute", "()Lokhttp3/Response;", "enqueue", "(Lokhttp3/Callback;)V")
    );

    private static byte[] reject(String className) {
        System.err.println("NEBULA_KTOR_GUARD_REJECTED_CLASS: " + className);
        return new byte[]{0, 0, 0, 0};
    }

    private static void prependHostCheck(MethodVisitor mv, String owner, String target) {
        mv.visitCode();
        if (target.equals(ENGINE)) {
            mv.visitVarInsn(Opcodes.ALOAD, 1);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "io/ktor/client/request/HttpRequestData", "getUrl", "()Lio/ktor/http/Url;", false);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "io/ktor/http/Url", "getHost", "()Ljava/lang/String;", false);
        } else {
            mv.visitVarInsn(Opcodes.ALOAD, 0);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, CALL, "request", "()Lokhttp3/Request;", false);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "okhttp3/Request", "url", "()Lokhttp3/HttpUrl;", false);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "okhttp3/HttpUrl", "host", "()Ljava/lang/String;", false);
        }

        mv.visitMethodInsn(Opcodes.INVOKESTATIC, owner, HELPER, HELPER_DESCRIPTOR, false);
    }

    private static void emitHelper(ClassVisitor cv) {
        MethodVisitor mv = cv.visitMethod(
            Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC,
            HELPER,
            HELPER_DESCRIPTOR,
            null,
            null
        );
        mv.visitCode();
        mv.visitFieldInsn(Opcodes.GETSTATIC, "java/lang/System", "err", "Ljava/io/PrintStream;");
        mv.visitTypeInsn(Opcodes.NEW, "java/lang/StringBuilder");
        mv.visitInsn(Opcodes.DUP);
        mv.visitLdcInsn("NEBULA_KTOR_REQUEST_HOST: ");
        mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/StringBuilder", "<init>", "(Ljava/lang/String;)V", false);
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/StringBuilder", "append", "(Ljava/lang/String;)Ljava/lang/StringBuilder;", false);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/StringBuilder", "toString", "()Ljava/lang/String;", false);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/io/PrintStream", "println", "(Ljava/lang/String;)V", false);

        Label allowLabel = new Label();
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitJumpInsn(Opcodes.IFNULL, allowLabel);
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/String", "toLowerCase", "()Ljava/lang/String;", false);
        mv.visitLdcInsn("nebula");
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/String", "contains", "(Ljava/lang/CharSequence;)Z", false);
        mv.visitJumpInsn(Opcodes.IFEQ, allowLabel);

        mv.visitFieldInsn(Opcodes.GETSTATIC, "java/lang/System", "err", "Ljava/io/PrintStream;");
        mv.visitTypeInsn(Opcodes.NEW, "java/lang/StringBuilder");
        mv.visitInsn(Opcodes.DUP);
        mv.visitLdcInsn("NEBULA_KTOR_TRANSPORT_BLOCKED: ");
        mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/StringBuilder", "<init>", "(Ljava/lang/String;)V", false);
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/StringBuilder", "append", "(Ljava/lang/String;)Ljava/lang/StringBuilder;", false);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/StringBuilder", "toString", "()Ljava/lang/String;", false);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/io/PrintStream", "println", "(Ljava/lang/String;)V", false);
        mv.visitTypeInsn(Opcodes.NEW, "java/io/IOException");
        mv.visitInsn(Opcodes.DUP);
        mv.visitLdcInsn("NEBULA_KTOR_DIAGNOSTIC_TRANSPORT_BLOCKED");
        mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/io/IOException", "<init>", "(Ljava/lang/String;)V", false);
        mv.visitInsn(Opcodes.ATHROW);

        mv.visitLabel(allowLabel);
        mv.visitFrame(Opcodes.F_SAME, 0, null, 0, null);
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(0, 0);
        mv.visitEnd();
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
                if (!HASHES.containsKey(className)) {
                    return null;
                }
                try {
                    String sha256 = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(classfileBuffer));
                    if (!sha256.equals(HASHES.get(className))) {
                        return reject(className);
                    }

                    ClassReader reader = new ClassReader(classfileBuffer);
                    ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
                    final int[] transformedCount = new int[]{0};
                    reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
                        @Override
                        public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                            final MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                            if (!descriptor.equals(METHODS.get(className).get(name))) {
                                return mv;
                            }
                            if ((access & (Opcodes.ACC_STATIC | Opcodes.ACC_NATIVE | Opcodes.ACC_ABSTRACT)) != 0) {
                                throw new IllegalStateException("Unexpected transport entry flags");
                            }
                            transformedCount[0]++;
                            return new MethodVisitor(Opcodes.ASM9, mv) {
                                @Override
                                public void visitCode() {
                                    prependHostCheck(mv, className, className);
                                }
                            };
                        }

                        @Override
                        public void visitEnd() {
                            emitHelper(this);
                            super.visitEnd();
                        }
                    }, 0);

                    if (transformedCount[0] != METHODS.get(className).size()) {
                        return reject(className);
                    }
                    System.err.println("NEBULA_KTOR_GUARD_TRANSFORMED: " + className + " methods=" + transformedCount[0]);
                    return writer.toByteArray();
                } catch (Exception e) {
                    return reject(className);
                }
            }
        }, true);

        for (Class<?> loaded : inst.getAllLoadedClasses()) {
            if (HASHES.containsKey(loaded.getName().replace('.', '/'))) {
                if (!inst.isModifiableClass(loaded)) {
                    throw new IllegalStateException("Transport class cannot be guarded");
                }
                inst.retransformClasses(loaded);
            }
        }

        System.err.println("NEBULA_KTOR_GUARD_INSTALLED: nebula-host-scoped; every-request-host-logged");
    }
}
