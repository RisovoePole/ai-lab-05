package org.example.ga;

import java.util.List;

/** Результат одного прогона генетического алгоритма. */
public final class GaResult {

    private final GaConfig config;
    private final List<GaStats> stats;
    private final List<EvolutionRow> evolution;
    private final String log;
    private final Individual initialBest;
    private final Individual bestEver;
    private final int bestEverGeneration;
    private final int firstOptimumGeneration;
    private final int optimumValue;

    public GaResult(
            GaConfig config,
            List<GaStats> stats,
            List<EvolutionRow> evolution,
            String log,
            Individual initialBest,
            Individual bestEver,
            int bestEverGeneration,
            int firstOptimumGeneration,
            int optimumValue) {
        this.config = config;
        this.stats = List.copyOf(stats);
        this.evolution = List.copyOf(evolution);
        this.log = log;
        this.initialBest = initialBest;
        this.bestEver = bestEver;
        this.bestEverGeneration = bestEverGeneration;
        this.firstOptimumGeneration = firstOptimumGeneration;
        this.optimumValue = optimumValue;
    }

    public GaConfig config() {
        return config;
    }

    public List<GaStats> stats() {
        return stats;
    }

    public List<EvolutionRow> evolution() {
        return evolution;
    }

    public String log() {
        return log;
    }

    public Individual initialBest() {
        return initialBest;
    }

    public Individual bestEver() {
        return bestEver;
    }

    public int bestEverGeneration() {
        return bestEverGeneration;
    }

    public int firstOptimumGeneration() {
        return firstOptimumGeneration;
    }

    public int optimumValue() {
        return optimumValue;
    }

    public boolean foundOptimum() {
        return bestEver.value() == optimumValue;
    }
}
