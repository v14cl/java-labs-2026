package edu.java2026.lab10;

import java.lang.reflect.Field;

final class StringReflection {
    private StringReflection() {}

    static void replaceValue(String target, String replacement) throws ReflectiveOperationException {
        Field value = openField("value");
        Field coder = openField("coder");
        Field hash = openField("hash");
        Field hashIsZero = openField("hashIsZero");

        value.set(target, ((byte[]) value.get(replacement)).clone());
        coder.setByte(target, coder.getByte(replacement));
        hash.setInt(target, 0);
        hashIsZero.setBoolean(target, false);
    }

    private static Field openField(String name) throws NoSuchFieldException {
        Field field = String.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}
