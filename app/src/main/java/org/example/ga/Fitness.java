package org.example.ga;

/** Целевая функция варианта 2 и decoder четырёхбитной хромосомы. */
public final class Fitness {

    private Fitness() {
    }

    /** x = b / (2^L - 1), для L = 4 знаменатель равен 15. */
    public static double decode(int[] bits) {
        int value = 0;
        for (int bit : bits) {
            value = (value << 1) | bit;
        }
        return value / (double) ((1 << bits.length) - 1);
    }

    /** f(x) = sin^2(4*pi*x) + 0.3*x */
    public static double f(double x) {
        double s = Math.sin(4.0 * Math.PI * x);
        return s * s + 0.3 * x;
    }

    public static double f(Individual individual) {
        return f(individual.x());
    }
}
