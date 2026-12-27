package com.snellefiets.dayioplug.window;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.dayioplug.GameStandIn;

import io.netty.buffer.Unpooled;

/** Finds every field on its own. Whoever adds one and forgets to send or compare it gets a red test. */
class WindowStateTest {

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
    }

    /** Only one field is set at a time. That way two swapped yes/no values stand out as well. */
    @Test
    void everyFieldArrivesAndEveryChangeIsNoticed() throws IllegalAccessException {
        assertTrue(fields().size() > 15);
        for (Field changed : fields()) {
            WindowState before = received(WindowState.EMPTY);
            WindowState after = received(WindowState.EMPTY);
            changed.set(after, otherValue(changed));

            WindowState arrived = received(after);
            for (Field field : fields()) {
                assertTrue(
                    isEqual(field.get(after), field.get(arrived)),
                    "Only " + changed.getName() + " is set, but " + field.getName() + " arrives wrong");
            }
            assertTrue(after.isSame(arrived), "Same state, but it is resent because of " + changed.getName());
            assertFalse(before.isSame(after), "A change of " + changed.getName() + " is not noticed");
        }
    }

    @Test
    void amountAndSavedDataCount() {
        WindowState one = received(WindowState.EMPTY);
        WindowState two = received(WindowState.EMPTY);
        one.fluid = new FluidStack(FluidRegistry.WATER, 1000);
        two.fluid = new FluidStack(FluidRegistry.WATER, 999);
        assertFalse(one.isSame(two));
        two.fluid = new FluidStack(FluidRegistry.LAVA, 1000);
        assertFalse(one.isSame(two));
        two.fluid = one.fluid.copy();
        assertTrue(one.isSame(two));

        one.item = new ItemStack(Items.book);
        two.item = new ItemStack(Items.book);
        assertTrue(one.isSame(two));
        two.item.setTagCompound(new NBTTagCompound());
        two.item.getTagCompound()
            .setInteger("page", 1);
        assertFalse(one.isSame(two));
        assertTrue(two.isSame(received(two)));
    }

    private static List<Field> fields() {
        List<Field> fields = new ArrayList<>();
        for (Field field : WindowState.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) continue;
            field.setAccessible(true);
            fields.add(field);
        }
        return fields;
    }

    /** Something this field does not have in the empty state. Small, because some are sent as a single byte. */
    private static Object otherValue(Field field) {
        Class<?> type = field.getType();
        if (type == boolean.class) return true;
        if (type == int.class) return 7;
        if (type == int[][].class) return new int[][] { { 1, -2, 3 }, { 0, 1, -1 } };
        if (type == ItemStack.class) return new ItemStack(Items.iron_ingot);
        if (type == FluidStack.class) return new FluidStack(FluidRegistry.WATER, 1000);
        if (type.isEnum()) return type.getEnumConstants()[1];
        return fail("WindowState has a field of a new type, this test does not know it yet: " + field);
    }

    private static boolean isEqual(Object first, Object second) {
        if (first instanceof ItemStack a) return second instanceof ItemStack b && ItemStack.areItemStacksEqual(a, b);
        if (first instanceof FluidStack a) return second instanceof FluidStack b && a.isFluidStackIdentical(b);
        return Arrays.deepEquals(new Object[] { first }, new Object[] { second });
    }

    /** Sends it like the server and reads it like the client. */
    private static WindowState received(WindowState state) {
        PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
        state.write(buffer);
        WindowState received = WindowState.read(buffer);
        assertFalse(buffer.isReadable(), "Something was sent that nobody reads");
        return received;
    }
}
