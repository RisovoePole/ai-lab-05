package org.example.ga;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Полный перебор всех 16 четырёхбитных хромосом для проверки ответа ГА. */
public final class BruteForce {

    private BruteForce() {
    }

    public static List<Individual> all(int length) {
        List<Individual> result = new ArrayList<>();
        for (int value = 0; value < (1 << length); value++) {
            int[] genes = new int[length];
            for (int bit = 0; bit < length; bit++) {
                genes[length - 1 - bit] = (value >>> bit) & 1;
            }
            result.add(Individual.of(genes));
        }
        return result;
    }

    public static Individual best(int length) {
        return all(length).stream()
                .max(Comparator.comparingDouble(Individual::fitness))
                .orElseThrow();
    }
}
