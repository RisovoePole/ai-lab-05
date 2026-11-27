package org.example.ga;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

public class GeneticAlgorithmTest {

    @Test
    public void decodesFourBits() {
        assertEquals(0.0, Fitness.decode(new int[]{0, 0, 0, 0}), 1e-12);
        assertEquals(0.4, Fitness.decode(new int[]{0, 1, 1, 0}), 1e-12);
        assertEquals(1.0, Fitness.decode(new int[]{1, 1, 1, 1}), 1e-12);
    }

    @Test
    public void bruteForceFindsOptimum() {
        List<Individual> all = BruteForce.all(4);
        assertEquals(16, all.size());
        Individual best = BruteForce.best(4);
        assertEquals(13, best.value());
        assertEquals("1101", best.bits());
        assertEquals(1.249074, best.fitness(), 1e-6);
        for (Individual individual : all) {
            assertTrue(individual.fitness() <= best.fitness() + 1e-12);
        }
    }

    @Test
    public void elitismKeepsBestEverNonDecreasing() {
        GaConfig config = new GaConfig(4, 4, 0.8, 0.05, 30, 20_261_127L);
        GaResult result = new GeneticAlgorithm(config).run();
        assertEquals(30, result.stats().size());
        assertEquals(4 * 30, result.evolution().size());
        double previous = -1.0;
        for (GaStats stats : result.stats()) {
            assertTrue(stats.max() >= previous - 1e-12);
            previous = stats.max();
        }
        assertTrue(result.bestEver().fitness() >= previous - 1e-12);
    }

    @Test
    public void sameSeedGivesSameResult() {
        GaConfig config = new GaConfig(6, 4, 0.7, 0.04, 30, 42L);
        GaResult first = new GeneticAlgorithm(config).run();
        GaResult second = new GeneticAlgorithm(config).run();
        assertEquals(first.log(), second.log());
        assertEquals(first.bestEver().bits(), second.bestEver().bits());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsWrongChromosomeLength() {
        new GaConfig(4, 5, 0.8, 0.05, 30, 1L);
    }
}
