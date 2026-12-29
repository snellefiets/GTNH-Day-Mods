package com.snellefiets.daycraftingstation.station;

import java.lang.reflect.Field;

import sun.misc.Unsafe;

/** Creates things from Minecraft whose constructor would need a whole game. All fields are empty afterwards. */
final class Without {

    private Without() {}

    static <T> T constructor(Class<T> type) {
        try {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return type.cast(((Unsafe) field.get(null)).allocateInstance(type));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }
}
