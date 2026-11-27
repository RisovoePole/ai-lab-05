package org.example.ga;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Генетический алгоритм для варианта 2: f(x) = sin^2(4*pi*x) + 0.3*x.
 *
 * Поколение 0 — случайная начальная популяция. Поколение g (1..G) — популяция,
 * полученная селекцией, кроссовером, мутацией и элитизмом из поколения g-1.
 */
public final class GeneticAlgorithm {

    private static final double EPS = 1e-9;

    private final GaConfig config;
    private final Random random;
    private final boolean detailed;
    private final int optimumValue;

    public GeneticAlgorithm(GaConfig config) {
        this(config, true);
    }

    public GeneticAlgorithm(GaConfig config, boolean detailed) {
        this.config = config;
        this.random = new Random(config.seed());
        this.detailed = detailed;
        this.optimumValue = BruteForce.best(config.l()).value();
    }

    public GaResult run() {
        List<Individual> population = new ArrayList<>();
        for (int i = 0; i < config.n(); i++) {
            population.add(Individual.random(random, config.l()));
        }

        Individual initialBest = bestOf(population);
        Individual bestEver = initialBest;
        int bestEverGeneration = 0;
        int firstOptimumGeneration = initialBest.value() == optimumValue ? 0 : -1;

        StringBuilder log = new StringBuilder();
        List<GaStats> stats = new ArrayList<>();
        List<EvolutionRow> evolution = new ArrayList<>();

        if (detailed) {
            log.append("ЛОГ ГЕНЕТИЧЕСКОГО АЛГОРИТМА (вариант 2)\n")
                    .append("Целевая функция: f(x) = sin^2(4*pi*x) + 0.3*x\n")
                    .append("Параметры: ").append(config).append('\n')
                    .append("Поколение 0 — начальная случайная популяция; поколение g >= 1 — потомки, ")
                    .append("полученные операторами, перечисленными в этом же блоке лога.\n")
                    .append("Номера родителей относятся к предыдущему поколению; номера особей в ")
                    .append("сообщениях о мутации — к потомкам текущего блока.\n")
                    .append("Нумерация битов: слева направо, бит 1 — старший (MSB).\n\n")
                    .append("Инициализация (поколение 0):\n");
            appendPopulation(log, population);
            appendStats(log, statistics(0, population));
            log.append('\n');
        }

        for (int generation = 1; generation <= config.g(); generation++) {
            Reproduction reproduction = reproduce(population);
            population = reproduction.children();

            GaStats generationStats = statistics(generation, population);
            stats.add(generationStats);

            appendEvolution(evolution, generation, population);

            Individual generationBest = bestOf(population);
            if (generationBest.fitness() > bestEver.fitness()) {
                bestEver = generationBest;
                bestEverGeneration = generation;
            }
            if (firstOptimumGeneration < 0
                    && population.stream().anyMatch(i -> i.value() == optimumValue)) {
                firstOptimumGeneration = generation;
            }

            if (detailed) {
                log.append("Поколение: ").append(generation).append('\n')
                        .append("Популяция (результат размножения):\n");
                appendPopulation(log, population);
                log.append(reproduction.operations());
                appendStats(log, generationStats);
                log.append('\n');
            }
        }

        return new GaResult(config, stats, evolution, log.toString(), initialBest, bestEver,
                bestEverGeneration, firstOptimumGeneration, optimumValue);
    }

    private Reproduction reproduce(List<Individual> population) {
        StringBuilder operations = new StringBuilder();
        operations.append("Селекция (рулетка со сдвигом f - f_min + ε):\n");

        List<Individual> children = new ArrayList<>();
        int pairs = config.n() / 2;
        boolean odd = config.n() % 2 != 0;

        for (int pair = 0; pair < pairs; pair++) {
            Selection first = select(population, -1);
            Selection second = select(population, first.index());

            operations.append("- Пара ").append(pair + 1).append(":\n")
                    .append("  - Родитель 1: особь №").append(first.index() + 1)
                    .append(" | ").append(first.individual())
                    .append(" | r = ").append(fmt(first.draw()))
                    .append(" | доля рулетки = ").append(fmt(first.share())).append("%\n")
                    .append("  - Родитель 2: особь №").append(second.index() + 1)
                    .append(" | ").append(second.individual())
                    .append(" | r = ").append(fmt(second.draw()))
                    .append(" | доля среди оставшихся = ").append(fmt(second.share())).append("%\n");

            double crossoverDraw = random.nextDouble();
            int[] a = first.individual().genes();
            int[] b = second.individual().genes();
            int[] childA;
            int[] childB;

            operations.append("Кроссовер (p_c = ").append(fmt(config.pc())).append("):\n");
            if (crossoverDraw <= config.pc()) {
                int point = 1 + random.nextInt(config.l() - 1);
                childA = new int[config.l()];
                childB = new int[config.l()];
                for (int i = 0; i < config.l(); i++) {
                    if (i < point) {
                        childA[i] = a[i];
                        childB[i] = b[i];
                    } else {
                        childA[i] = b[i];
                        childB[i] = a[i];
                    }
                }
                operations.append("- Кроссовер выполнен: да (r = ").append(fmt(crossoverDraw))
                        .append(" <= p_c)\n")
                        .append("- Точка кроссовера: ").append(point)
                        .append(" (между битами ").append(point).append(" и ").append(point + 1).append(")\n")
                        .append("- Родители: ").append(first.individual().bits())
                        .append(" и ").append(second.individual().bits()).append('\n')
                        .append("- Потомки до мутации: ").append(bits(childA))
                        .append(" и ").append(bits(childB)).append('\n');
            } else {
                childA = a;
                childB = b;
                operations.append("- Кроссовер выполнен: нет (r = ").append(fmt(crossoverDraw))
                        .append(" > p_c), потомки — копии родителей: ")
                        .append(bits(childA)).append(" и ").append(bits(childB)).append('\n');
            }
            children.add(Individual.of(childA));
            children.add(Individual.of(childB));
        }

        if (odd) {
            Individual last = population.get(config.n() - 1);
            children.add(Individual.of(last.genes()));
            operations.append("- Нечётный размер популяции: особь №").append(config.n())
                    .append(" (").append(last.bits()).append(") скопирована без кроссовера.\n");
        }

        operations.append("Мутация (побитовая, p_m = ").append(fmt(config.pm())).append("):\n");
        int mutationCount = 0;
        for (int j = 0; j < children.size(); j++) {
            int[] genes = children.get(j).genes();
            for (int bit = 0; bit < genes.length; bit++) {
                double draw = random.nextDouble();
                if (draw < config.pm()) {
                    int old = genes[bit];
                    genes[bit] = 1 - old;
                    mutationCount++;
                    operations.append("- Мутация в особи №").append(j + 1)
                            .append(", бит ").append(bit + 1)
                            .append(" изменён с ").append(old).append(" на ").append(genes[bit])
                            .append(" (r = ").append(fmt(draw)).append(" < p_m)\n");
                }
            }
            children.set(j, Individual.of(genes));
        }
        if (mutationCount == 0) {
            operations.append("- Мутации не было.\n");
        }
        operations.append("- Всего мутаций: ").append(mutationCount).append('\n');

        Individual bestParent = bestOf(population);
        int worstChild = 0;
        for (int j = 1; j < children.size(); j++) {
            if (children.get(j).fitness() < children.get(worstChild).fitness()) {
                worstChild = j;
            }
        }
        operations.append("Элитизм (сохранение лучшей особи):\n");
        if (bestParent.fitness() > children.get(worstChild).fitness()) {
            Individual previous = children.get(worstChild);
            children.set(worstChild, Individual.of(bestParent.genes()));
            operations.append("- Лучший родитель (").append(bestParent.bits())
                    .append(", f = ").append(fmt(bestParent.fitness()))
                    .append(") перенесён в новое поколение вместо худшего потомка №")
                    .append(worstChild + 1).append(" (").append(previous.bits())
                    .append(", f = ").append(fmt(previous.fitness())).append(").\n");
        } else {
            operations.append("- Не потребовался: все потомки не хуже лучшего родителя.\n");
        }

        return new Reproduction(children, operations.toString());
    }

    private Selection select(List<Individual> population, int excluded) {
        List<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < population.size(); i++) {
            if (i != excluded) {
                candidates.add(i);
            }
        }
        double min = population.stream()
                .mapToDouble(Individual::fitness)
                .min()
                .orElseThrow();

        double[] weights = new double[candidates.size()];
        double total = 0.0;
        for (int i = 0; i < candidates.size(); i++) {
            weights[i] = population.get(candidates.get(i)).fitness() - min + EPS;
            total += weights[i];
        }

        double draw = random.nextDouble();
        int chosen;
        double share;
        if (total <= 0.0) {
            chosen = (int) (draw * candidates.size());
            if (chosen >= candidates.size()) {
                chosen = candidates.size() - 1;
            }
            share = 100.0 / candidates.size();
        } else {
            double threshold = draw * total;
            double cumulative = 0.0;
            chosen = candidates.size() - 1;
            for (int i = 0; i < candidates.size(); i++) {
                cumulative += weights[i];
                if (cumulative >= threshold) {
                    chosen = i;
                    break;
                }
            }
            share = 100.0 * weights[chosen] / total;
        }
        int index = candidates.get(chosen);
        return new Selection(index, population.get(index), draw, share);
    }

    private GaStats statistics(int generation, List<Individual> population) {
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        double sum = 0.0;
        for (Individual individual : population) {
            min = Math.min(min, individual.fitness());
            max = Math.max(max, individual.fitness());
            sum += individual.fitness();
        }
        return new GaStats(generation, min, sum / population.size(), max);
    }

    private static Individual bestOf(List<Individual> population) {
        return population.stream()
                .max(Comparator.comparingDouble(Individual::fitness))
                .orElseThrow();
    }

    private void appendEvolution(List<EvolutionRow> rows, int generation, List<Individual> population) {
        if (!detailed) {
            return;
        }
        for (int i = 0; i < population.size(); i++) {
            rows.add(new EvolutionRow(generation, i + 1, population.get(i)));
        }
    }

    private static void appendPopulation(StringBuilder log, List<Individual> population) {
        for (int i = 0; i < population.size(); i++) {
            Individual individual = population.get(i);
            log.append(i + 1).append(". Хромосома: ").append(individual.bits())
                    .append(" | Десятичное значение: ").append(individual.value())
                    .append(" | x: ").append(String.format("%.4f", individual.x()))
                    .append(" | fitness: ").append(String.format("%.4f", individual.fitness()))
                    .append('\n');
        }
    }

    private static void appendStats(StringBuilder log, GaStats stats) {
        log.append("Статистика поколения:\n")
                .append("- Максимальный fitness: ").append(String.format("%.4f", stats.max())).append('\n')
                .append("- Минимальный fitness: ").append(String.format("%.4f", stats.min())).append('\n')
                .append("- Средний fitness: ").append(String.format("%.4f", stats.average())).append('\n');
    }

    private static String bits(int[] genes) {
        StringBuilder sb = new StringBuilder(genes.length);
        for (int bit : genes) {
            sb.append(bit);
        }
        return sb.toString();
    }

    private static String fmt(double value) {
        return String.format("%.4f", value);
    }

    private record Selection(int index, Individual individual, double draw, double share) {
    }

    private record Reproduction(List<Individual> children, String operations) {
    }
}
