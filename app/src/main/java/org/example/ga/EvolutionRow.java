package org.example.ga;

/** Одна строка таблицы эволюции: поколение, номер особи и её параметры. */
public record EvolutionRow(int generation, int index, Individual individual) {
}
