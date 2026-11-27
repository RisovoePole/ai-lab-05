package org.example.ga;

/** Статистика приспособленности одного поколения. */
public record GaStats(int generation, double min, double average, double max) {
}
