package org.example.ga;

/** Параметры генетического алгоритма. Длина хромосомы L зафиксирована равной 4. */
public record GaConfig(int n, int l, double pc, double pm, int g, long seed) {

    public static final int FIXED_L = 4;

    public GaConfig {
        if (l != FIXED_L) {
            throw new IllegalArgumentException("Длина хромосомы L фиксирована: L = " + FIXED_L);
        }
        if (n < 2 || n > 20) {
            throw new IllegalArgumentException("Размер популяции N должен быть от 2 до 20");
        }
        if (g < 30) {
            throw new IllegalArgumentException("Количество поколений G должно быть не менее 30");
        }
        if (pc < 0.0 || pc > 1.0 || pm < 0.0 || pm > 1.0) {
            throw new IllegalArgumentException("Вероятности p_c и p_m должны лежать в [0, 1]");
        }
    }

    public static GaConfig defaults() {
        return new GaConfig(4, FIXED_L, 0.8, 0.05, 30, 20_261_127L);
    }

    /**
     * Разбор аргументов командной строки:
     * --N 4 --L 4 --pc 0.8 --pm 0.05 --G 30 --seed 20261127
     */
    public static GaConfig parse(String[] args) {
        int n = defaults().n();
        int l = FIXED_L;
        double pc = defaults().pc();
        double pm = defaults().pm();
        int g = defaults().g();
        long seed = defaults().seed();

        for (int i = 0; i < args.length; i++) {
            String flag = args[i];
            if (i + 1 >= args.length) {
                throw new IllegalArgumentException("Не задано значение для параметра " + flag);
            }
            String value = args[++i];
            switch (flag) {
                case "--N" -> n = Integer.parseInt(value);
                case "--L" -> l = Integer.parseInt(value);
                case "--pc" -> pc = Double.parseDouble(value);
                case "--pm" -> pm = Double.parseDouble(value);
                case "--G" -> g = Integer.parseInt(value);
                case "--seed" -> seed = Long.parseLong(value);
                default -> throw new IllegalArgumentException("Неизвестный параметр: " + flag);
            }
        }
        return new GaConfig(n, l, pc, pm, g, seed);
    }

    @Override
    public String toString() {
        return "N=" + n + ", L=" + l + ", p_c=" + pc + ", p_m=" + pm + ", G=" + g + ", seed=" + seed;
    }
}
