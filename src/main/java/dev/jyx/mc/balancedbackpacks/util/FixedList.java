package dev.jyx.mc.balancedbackpacks.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;

public class FixedList<T> implements Iterable<T> {
    private final T defaultValue;
    private final ArrayList<T> data;

    public FixedList(int size, T defaultValue) {
        this.defaultValue = defaultValue;
        this.data = new ArrayList<>();
        for (int i = 0; i < size; i++)
            data.add(defaultValue);
    }

    /**
     * @throws IndexOutOfBoundsException if index exceeds allocated size. Use {@link #hasIndex} to check first
     */
    public T get(int index) {
        return data.get(index);
    }

    /**
     * @throws IndexOutOfBoundsException if index exceeds allocated size. Use {@link #hasIndex} to check first
     */
    public T remove(int index) {
        return data.set(index, defaultValue);
    }

    /**
     * @return true if there was an empty index for the item, false if the item was not added
     */
    public boolean add(T item) {
        for (int index = 0; index < size(); index++)
            if (get(index) == defaultValue) {
                data.set(index, item);
                return true;
            }
        return false;
    }

    /**
     * @throws IndexOutOfBoundsException if index exceeds allocated size. Use {@link #hasIndex} to check first
     */
    public T set(int index, T item) {
        return data.set(index, item);
    }

    public boolean hasIndex(int index) {
        return index < size() && index >= 0;
    }

    public int size() {
        return data.size();
    }

    @Override
    public Iterator<T> iterator() {
        return data.iterator();
    }

    public void clear() {
        Collections.fill(data, defaultValue);
    }
}
