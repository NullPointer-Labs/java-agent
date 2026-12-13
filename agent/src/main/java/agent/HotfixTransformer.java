package agent;

import org.objectweb.asm.*;

import java.io.IOException;
import java.lang.instrument.ClassFileTransformer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.ProtectionDomain;

public class HotfixTransformer implements ClassFileTransformer {

    static final String SERVICE = "org/example/ordersapi/OrderService";
    private static final String METHOD = "recent";
    private static final String REPOSITORY = "org/example/ordersapi/OrderRepository";
    private static final String SLOW_CALL = "findRecent";
    private static final String FAST_CALL = "findRecentWithItems";

    private final Path dumpDir;

    public HotfixTransformer(String dumpDir) {
        this.dumpDir = Path.of(dumpDir, "hotfix");
    }

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
    ProtectionDomain protectionDomain, byte[] classfileBuffer) {
        if (!SERVICE.equals(className)) {
            return null;
        }
        ClassReader reader = new ClassReader(classfileBuffer);
        ClassWriter writer = new ClassWriter(reader, 0);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor,
                                             String signature, String[] exceptions) {
                MethodVisitor next = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (!METHOD.equals(name)) {
                    return next;
                }
                return new MethodVisitor(Opcodes.ASM9, next) {
                    @Override
                    public void visitMethodInsn(int opcode, String owner, String callName,
                                                String callDescriptor, boolean isInterface) {
                        if (REPOSITORY.equals(owner) && SLOW_CALL.equals(callName)) {
                            callName = FAST_CALL;
                            System.out.println("[agent] hotfix: " + METHOD + "() now calls " + FAST_CALL);
                        }
                        super.visitMethodInsn(opcode, owner, callName, callDescriptor, isInterface);
                    }
                };
            }
        }, 0);
        byte[] patched = writer.toByteArray();
        save("before", classfileBuffer);
        save("after", patched);
        return patched;
    }

    private void save(String stage, byte[] bytes) {
        try {
            Path file = dumpDir.resolve(stage).resolve(SERVICE + ".class");
            Files.createDirectories(file.getParent());
            Files.write(file, bytes);
        } catch (IOException e) {
            System.out.println("[agent] dump failed: " + e.getMessage());
        }
    }

}
