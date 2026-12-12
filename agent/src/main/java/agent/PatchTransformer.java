package agent;

import org.objectweb.asm.*;

import java.io.IOException;
import java.lang.instrument.ClassFileTransformer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.ProtectionDomain;

public class PatchTransformer implements ClassFileTransformer {

    private final String target;
    private final String method;
    private final String oldLiteral;
    private final String newLiteral;
    private final Path dumpDir;

    public PatchTransformer(String target, String method, String oldLiteral, String newLiteral, String dumpDir) {
        this.target = target;
        this.method = method;
        this.oldLiteral = oldLiteral;
        this.newLiteral = newLiteral;
        this.dumpDir = Path.of(dumpDir, "patched");
    }

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                            ProtectionDomain protectionDomain, byte[] classfileBuffer) {
        if (!className.equals(target)) {
            return null;
        }
        ClassReader reader = new ClassReader(classfileBuffer);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor,
                                             String signature, String[] exceptions) {
                MethodVisitor next = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (!name.equals(method)) {
                    return next;
                }
                return new MethodVisitor(Opcodes.ASM9, next) {
                    @Override
                    public void visitLdcInsn(Object value) {
                        if (oldLiteral.equals(value)) {
                            super.visitLdcInsn(newLiteral);
                        } else {
                            super.visitLdcInsn(value);
                        }
                    }
                };
            }
        }, 0);
        byte[] patched = writer.toByteArray();
        save(className, patched);
        System.out.println("[agent] patched " + className + "." + method
                + "(): \"" + oldLiteral + "\" -> \"" + newLiteral + "\"");
        return patched;
    }

    private void save(String className, byte[] bytes) {
        try {
            Path file = dumpDir.resolve(className + ".class");
            Files.createDirectories(file.getParent());
            Files.write(file, bytes);
        } catch (IOException e) {
            System.out.println("[agent] dump failed: " + e.getMessage());
        }
    }
}
