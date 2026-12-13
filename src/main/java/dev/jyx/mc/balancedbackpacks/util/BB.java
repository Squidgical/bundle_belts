package dev.jyx.mc.balancedbackpacks.util;

import org.jspecify.annotations.Nullable;

@org.jspecify.annotations.NullMarked
public class BB {
    public static <T> T nullCoalesce(@Nullable T a, T b) {
        if (a == null)
            return b;
        return a;
    }
}
