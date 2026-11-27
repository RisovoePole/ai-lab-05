package org.example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.example.ga.BruteForce;
import org.example.ga.GaConfig;
import org.example.ga.GaResult;
import org.example.ga.GeneticAlgorithm;
import org.example.ga.Individual;

/**
 * Точка входа. Приложение только запускает генетический алгоритм и пишет логи в
 * единственный каталог results/ в корне проекта. Отчёт и график в него не пишутся.
 */
public final class LabRunner {

    private static final Path RESULTS = Path.of("results");
    private static final long SEED = 20_261_127L;
    private static final int RUNS = 200;

    private LabRunner() {
    }

    public record Experiment(String name, GaConfig config, GaResult result) {
    }

    public record AggregateRow(
            String label, int n, double pc, double pm, int runs, int successes,
            double successRate, double meanFirstHit, double meanFinalFitness) {
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 0) {
            runCustom(args);
        } else {
            runFullLab();
        }
    }

    private static void runCustom(String[] args) throws IOException {
        GaConfig config = GaConfig.parse(args);
        GaResult result = new GeneticAlgorithm(config).run();
        Files.createDirectories(RESULTS);
        String prefix = "custom_N" + config.n() + "_pc" + config.pc() + "_pm" + config.pm()
                + "_G" + config.g() + "_seed" + config.seed();
        Path log = RESULTS.resolve(prefix + "_log.txt");
        write(log, result.log());

        printSummary("Одиночный запуск", result);
        System.out.println("Лог: " + log.toAbsolutePath());
    }

    private static void runFullLab() throws IOException {
        Files.createDirectories(RESULTS);

        List<Experiment> experiments = List.of(
                new Experiment("Опыт 1 (базовый)",
                        new GaConfig(4, 4, 0.8, 0.05, 30, SEED), null),
                new Experiment("Опыт 2 (низкие p_c и p_m)",
                        new GaConfig(4, 4, 0.4, 0.01, 30, SEED), null),
                new Experiment("Опыт 3 (высокие p_c и p_m)",
                        new GaConfig(4, 4, 0.9, 0.15, 30, SEED), null));

        List<Experiment> completed = new ArrayList<>();
        for (int i = 0; i < experiments.size(); i++) {
            Experiment experiment = experiments.get(i);
            GaResult result = new GeneticAlgorithm(experiment.config()).run();
            completed.add(new Experiment(experiment.name(), experiment.config(), result));

            Path log = RESULTS.resolve("experiment_" + (i + 1) + "_log.txt");
            write(log, result.log());
            printSummary(experiment.name(), result);
            System.out.println("Лог: " + log.toAbsolutePath());
        }

        List<AggregateRow> aggregate = new ArrayList<>();
        for (Experiment experiment : completed) {
            aggregate.add(study(experiment.name(), experiment.config().n(),
                    experiment.config().pc(), experiment.config().pm()));
        }
        aggregate.add(study("Доп. N=2", 2, 0.8, 0.05));
        aggregate.add(study("Доп. N=8", 8, 0.8, 0.05));
        aggregate.add(study("Доп. N=16", 16, 0.8, 0.05));
        for (double pc : new double[]{0.0, 0.4, 0.8, 1.0}) {
            aggregate.add(study("Доп. p_c=" + pc + " (p_m=0.05)", 4, pc, 0.05));
        }
        for (double pm : new double[]{0.0, 0.01, 0.05, 0.15}) {
            aggregate.add(study("Доп. p_m=" + pm + " (p_c=0.8)", 4, 0.8, pm));
        }

        System.out.println("\nСводка по 200 независимым запускам (консоль, без записи в файл):");
        System.out.println("Конфигурация;Успехов;Доля;Среднее поколение;Средний f*");
        for (AggregateRow row : aggregate) {
            System.out.printf("%s;%d;%.1f%%;%s;%.4f%n",
                    row.label(), row.successes(), 100 * row.successRate(),
                    row.meanFirstHit() < 0 ? "—" : String.format("%.2f", row.meanFirstHit()),
                    row.meanFinalFitness());
        }
        System.out.println("\nКаталог логов: " + RESULTS.toAbsolutePath());
    }

    private static AggregateRow study(String label, int n, double pc, double pm) {
        int successes = 0;
        double firstHitSum = 0.0;
        double finalFitnessSum = 0.0;
        for (int seed = 1; seed <= RUNS; seed++) {
            GaResult result = new GeneticAlgorithm(
                    new GaConfig(n, 4, pc, pm, 30, seed), false).run();
            if (result.foundOptimum()) {
                successes++;
            }
            if (result.firstOptimumGeneration() >= 0) {
                firstHitSum += result.firstOptimumGeneration();
            }
            finalFitnessSum += result.bestEver().fitness();
        }
        double meanFirstHit = successes == 0 ? -1.0 : firstHitSum / successes;
        return new AggregateRow(label, n, pc, pm, RUNS, successes,
                (double) successes / RUNS, meanFirstHit, finalFitnessSum / RUNS);
    }

    private static void printSummary(String name, GaResult result) {
        Individual best = result.bestEver();
        System.out.println("\n" + name + ": " + result.config());
        System.out.printf("Лучшая хромосома: %s | x* = %.4f | f(x*) = %.6f | перебор: %s%n",
                best.bits(), best.x(), best.fitness(),
                result.foundOptimum() ? "совпадает" : "не совпадает");
    }

    private static void write(Path path, String content) throws IOException {
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }
}
