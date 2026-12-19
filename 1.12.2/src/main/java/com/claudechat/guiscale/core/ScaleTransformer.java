package com.claudechat.guiscale.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/** Replaces the 320 x 240 minimum in ScaledResolution's constructor with calls to {@code Hook}. */
public class ScaleTransformer implements IClassTransformer {
    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !"net.minecraft.client.gui.ScaledResolution".equals(transformedName)) return bytes;
        try {
            ClassNode cn = new ClassNode();
            new ClassReader(bytes).accept(cn, 0);
            int n = 0;
            for (MethodNode m : cn.methods) {
                if (!"<init>".equals(m.name)) continue;
                for (AbstractInsnNode in : m.instructions.toArray()) {
                    if (in.getOpcode() == Opcodes.RETURN) {
                        // Hook.adjust(this) just before the constructor returns (fractional scales)
                        m.instructions.insertBefore(in, new VarInsnNode(Opcodes.ALOAD, 0));
                        m.instructions.insertBefore(in, new MethodInsnNode(Opcodes.INVOKESTATIC, "com/claudechat/guiscale/Hook", "adjust", "(Ljava/lang/Object;)V", false));
                        continue;
                    }
                    if (in.getOpcode() != Opcodes.SIPUSH) continue;
                    int v = ((IntInsnNode) in).operand;
                    String hook = v == 320 ? "minWidth" : v == 240 ? "minHeight" : null;
                    if (hook == null) continue;
                    m.instructions.set(in, new MethodInsnNode(Opcodes.INVOKESTATIC, "com/claudechat/guiscale/Hook", hook, "()I", false));
                    n++;
                }
            }
            System.out.println("[GUI Scale Plus] patched ScaledResolution (" + n + " constants)");
            if (n == 0) return bytes;
            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            cn.accept(cw);
            return cw.toByteArray();
        } catch (Throwable t) {
            System.out.println("[GUI Scale Plus] patch failed, using vanilla: " + t);
            return bytes;
        }
    }
}
