package jojoaky.substance;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Surge can only take off if LocalPlayerMixin redirects the client's elytra check. That check is a NeoForge
 * patch, so guard the exact call the mixin targets; the client is the only place a missing target would show.
 */
class SurgeClientTakeoffTest {
    @Test
    void localPlayerAiStepChecksTheChestItemOnce() throws IOException {
        ClassNode localPlayer = readClass("net/minecraft/client/player/LocalPlayer");
        MethodNode aiStep = localPlayer.methods.stream()
                .filter(method -> method.name.equals("aiStep") && method.desc.equals("()V"))
                .findFirst().orElseThrow();

        int calls = 0;
        for (AbstractInsnNode instruction : aiStep.instructions) {
            if (instruction instanceof MethodInsnNode call
                    && call.getOpcode() == Opcodes.INVOKEVIRTUAL
                    && call.owner.equals("net/minecraft/world/item/ItemStack")
                    && call.name.equals("canElytraFly")
                    && call.desc.equals("(Lnet/minecraft/world/entity/LivingEntity;)Z")) {
                calls++;
            }
        }

        assertEquals(1, calls, "LocalPlayerMixin redirects exactly one ItemStack.canElytraFly call in aiStep");
    }

    private static ClassNode readClass(String name) throws IOException {
        try (InputStream stream = SurgeClientTakeoffTest.class.getClassLoader().getResourceAsStream(name + ".class")) {
            assertNotNull(stream, name + " is not on the test classpath");
            ClassNode node = new ClassNode();
            new ClassReader(stream).accept(node, ClassReader.SKIP_FRAMES);
            return node;
        }
    }
}
