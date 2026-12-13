package dev.jyx.mc.balancedbackpacks.util;

import java.util.ArrayList;

@org.jspecify.annotations.NullMarked
/**
 * This class exists because after 30 years we still can't properly say "this thing is not null".
 */
public class NullSafeList<T> extends ArrayList<T> {
    @Override
    public T get(int index) {
        return super.get(index);
    }

    @Override
    public T remove(int index) {
        return super.remove(index);
    }
}
