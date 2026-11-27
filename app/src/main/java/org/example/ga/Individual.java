package org.example.ga;

import java.util.Random;

/** Особи: хромосома из 4 битов, её десятичное значение, x и приспособленность. */
public final class Individual {

    private final int[] genes;
    private final int value;
    private final double x;
    private final double fitness;

    private Individual(int[] genes) {
        this.genes = genes.clone();
        this.value = toDecimal(genes);
        this.x = Fitness.decode(genes);
        this.fitness = Fitness.f(this.x);
    }

    public static Individual of(int... genes) {
        return new Individual(genes);
    }

    public static Individual random(Random random, int length) {
        int[] genes = new int[length];
        for (int i = 0; i < length; i++) {
            genes[i] = random.nextBoolean() ? 1 : 0;
        }
        return new Individual(genes);
    }

    private static int toDecimal(int[] genes) {
        int value = 0;
        for (int bit : genes) {
            value = (value << 1) | bit;
        }
        return value;
    }

    public int[] genes() {
        return genes.clone();
    }

    public int geneAt(int index) {
        return genes[index];
    }

    public int value() {
        return value;
    }

    public double x() {
        return x;
    }

    public double fitness() {
        return fitness;
    }

    public String bits() {
        StringBuilder sb = new StringBuilder(genes.length);
        for (int bit : genes) {
            sb.append(bit);
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return bits() + " (b=" + value + ", x=" + String.format("%.4f", x)
                + ", f=" + String.format("%.4f", fitness) + ")";
    }
}
