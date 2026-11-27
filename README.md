# Отчёт по лабораторной работе №5

## «Реализация и исследование параметров генетического алгоритма»

**Выполнил:** Анисимов Виктор, группа IA2403  
**Дисциплина:** Искусственный интеллект  
**Вариант задания:** 2 — $f(x)=\sin^2(4\pi x)+0.3x$, $x\in[0,1]$  
**Дата выполнения:** 27.11.2026

---

## 1. Тема и цель работы

Тема моей работы — реализация и исследование параметров генетического алгоритма (ГА) как метода эволюционной оптимизации. Целью я поставил: познакомиться с принципами работы ГА; изучить, как вероятность кроссовера $p_c$, вероятность мутации $p_m$ и размер популяции $N$ влияют на скорость и качество поиска максимума целевой функции варианта 2; проверить найденный максимум полным перебором всех 16 четырёхбитных хромосом.

## 2. Выбранные язык, библиотеки и среда разработки

Я реализовал программу на **Java 21** в проекте **Gradle 8.14.4** (стандартный `application`-плагин, wrapper `./gradlew`). Внешние вычисления не требуются: для расчёта синуса, генерации случайных чисел и работы с файлами использована стандартная библиотека JDK. График в отчёте — готовый SVG-файл `results/comparison_max_fitness.svg`; приложение визуализацию не делает, внешние библиотеки не нужны. Тесты написаны на **JUnit 4** (`./gradlew test`). Среда разработки — терминал + Gradle wrapper (в репозитории также есть `flake.nix` с JDK 21 и `justfile`).

## 3. Описание реализации

### 3.1. Кодирование и целевая функция

Каждая особь — хромосома из $L=4$ битов. Десятичное значение $b\in[0,15]$, переменная $x=b/(2^4-1)=b/15$. Приспособленность равна $f(x)=\sin^2(4\pi x)+0.3x$. Функция неотрицательна на $[0,1]$, поэтому рулеточная селекция применима напрямую; тем не менее я использую сдвиг $w_i=f_i-f_{\min}+\varepsilon$ с $\varepsilon=10^{-9}$, чтобы веса были строго положительными и алгоритм работал и в вырожденном случае.

### 3.2. Операторы генетического алгоритма

| Этап | Что я реализовал | Почему именно так |
| --- | --- | --- |
| Инициализация | $N$ случайных четырёхбитных хромосом (поколение 0) | Нужно покрыть пространство поиска без предубеждения к конкретным решениям |
| Селекция | Рулетка с весами $f_i-f_{\min}+\varepsilon$; первый родитель выбирается из всех особей, второй — из оставшихся $N-1$ | Более приспособленные особи чаще передают гены, а запрет повторного выбора даёт два разных родителя |
| Кроссовер | Одноточечный, с вероятностью $p_c$; точка выбирается из $\{1,2,3\}$ | Обмен участками хромосом объединяет полезные биты двух родителей; при отказе потомки — копии родителей |
| Мутация | Побитовая, с вероятностью $p_m$ на каждый из 4 битов | Единственный источник новых битов: без мутации ГА не сможет получить хромосому, которой не было в начальной популяции |
| Элитизм | Лучший родитель заменяет худшего потомка, если он лучше | Гарантирует, что лучшее найденное решение не будет потеряно |
| Останов | $G=30$ поколений; статистика сохраняется для каждого поколения | Позволяет 비교ить скорость сходимости по кривой максимального fitness |

Нумерация битов в логах — слева направо: бит 1 старший (MSB), бит 4 младший (LSB). Поколение 0 — начальная популяция; поколение $g\ge1$ — результат селекции, кроссовера, мутации и элитизма, при этом логи поколения содержат все применённые к нему операции. Номера родителей в блоке относятся к предыдущему поколению, а номера особей в сообщениях о мутации — к потомкам текущего блока.

## 4. План экспериментов

Я провёл три эксперимента с фиксированными $N=4$, $L=4$, $G=30$ и одинаковым зерном генератора `SEED = 20261127`, меняя только $p_c$ и $p_m$:

| Опыт | $N$ | $L$ | $p_c$ | $p_m$ | $G$ | seed |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Опыт 1 (базовый) | 4 | 4 | 0.8 | 0.05 | 30 | 20261127 |
| Опыт 2 (низкие p_c и p_m) | 4 | 4 | 0.4 | 0.01 | 30 | 20261127 |
| Опыт 3 (высокие p_c и p_m) | 4 | 4 | 0.9 | 0.15 | 30 | 20261127 |

## 5. Результаты экспериментов

Ниже для каждого опыта приведены только короткая статистика, лучшая хромосома на нескольких поколениях и пара строк лога. Полные логи лежат в `results/` (только в корне проекта), чтобы не раздувать отчёт; график один — сводный, в §6.

### 5.1. Опыт 1 (базовый)

Параметры: $N=4$, $L=4$, $p_c=0.8$, $p_m=0.05$, $G=30$, seed = `20261127`.

Я запускал 30 циклов эволюции: оценка fitness → рулеточная селекция двух родителей → одноточечный кроссовер с вероятностью $p_c=0.8$ → побитовая мутация с вероятностью $p_m=0.05$ → элитизм. Кроссовер объединяет найденные биты, мутация создаёт новые, а элитизм не даёт потерять лучшее решение.

**Статистика на выборочных поколениях:**

| Поколение | min | Среднее | max |
| ---: | ---: | ---: | ---: |
| 1 | 0.585492 | 0.942268 | 1.249074 |
| 5 | 1.249074 | 1.249074 | 1.249074 |
| 10 | 1.249074 | 1.249074 | 1.249074 |
| 20 | 1.249074 | 1.249074 | 1.249074 |
| 30 | 1.084508 | 1.207932 | 1.249074 |

**Лучшая хромосома по этим же поколениям:**

| Поколение | Хромосома | $b$ | $x$ | $f(x)$ |
| ---: | :---: | ---: | ---: | ---: |
| 1 | `1101` | 13 | 0.8667 | 1.249074 |
| 5 | `1101` | 13 | 0.8667 | 1.249074 |
| 10 | `1101` | 13 | 0.8667 | 1.249074 |
| 20 | `1101` | 13 | 0.8667 | 1.249074 |
| 30 | `1101` | 13 | 0.8667 | 1.249074 |

**Фрагмент лога (поколение 1, строки, которые формирует программа):**

```text
Поколение: 1
1. Хромосома: 0101 | Десятичное значение: 5 | x: 0.3333 | fitness: 0.8500
2. Хромосома: 1001 | Десятичное значение: 9 | x: 0.6000 | fitness: 1.0845
3. Хромосома: 1100 | Десятичное значение: 12 | x: 0.8000 | fitness: 0.5855
4. Хромосома: 1101 | Десятичное значение: 13 | x: 0.8667 | fitness: 1.2491
  - Родитель 1: особь №2 | 0001 (b=1, x=0.0667, f=0.5723) | r = 0.8288 | доля рулетки = 48.7907%
  - Родитель 2: особь №1 | 1100 (b=12, x=0.8000, f=0.5855) | r = 0.9515 | доля среди оставшихся = 100.0000%
- Кроссовер выполнен: да (r = 0.6725 <= p_c)
- Точка кроссовера: 1 (между битами 1 и 2)
  - Родитель 1: особь №2 | 0001 (b=1, x=0.0667, f=0.5723) | r = 0.5711 | доля рулетки = 48.7907%
  - Родитель 2: особь №1 | 1100 (b=12, x=0.8000, f=0.5855) | r = 0.6734 | доля среди оставшихся = 100.0000%
- Кроссовер выполнен: да (r = 0.4558 <= p_c)
- Точка кроссовера: 1 (между битами 1 и 2)
- Мутация в особи №1, бит 4 изменён с 0 на 1 (r = 0.0085 < p_m)
- Мутация в особи №4, бит 2 изменён с 0 на 1 (r = 0.0116 < p_m)
- Максимальный fitness: 1.2491
- Минимальный fitness: 0.5855
- Средний fitness: 0.9423
```

Полный лог — `results/experiment_1_log.txt`.

**Итог опыта 1.** Лучшая хромосома — `1101` ($b=13$), $x^*=0.8667$, $f(x^*)=1.249074$. Это совпало с глобальным максимумом полного перебора (`1101`). Впервые глобальный максимум появился в поколении 1; благодаря элитизму он сохранился до конца. Лучшее значение за всю историю зафиксировано в поколении 1. На последнем поколении min = 1.084508, среднее = 1.207932, max = 1.249074.

---

### 5.2. Опыт 2 (низкие p_c и p_m)

Параметры: $N=4$, $L=4$, $p_c=0.4$, $p_m=0.01$, $G=30$, seed = `20261127`.

Я запускал 30 циклов эволюции: оценка fitness → рулеточная селекция двух родителей → одноточечный кроссовер с вероятностью $p_c=0.4$ → побитовая мутация с вероятностью $p_m=0.01$ → элитизм. Кроссовер объединяет найденные биты, мутация создаёт новые, а элитизм не даёт потерять лучшее решение.

**Статистика на выборочных поколениях:**

| Поколение | min | Среднее | max |
| ---: | ---: | ---: | ---: |
| 1 | 0.572264 | 0.748080 | 1.249074 |
| 5 | 1.249074 | 1.249074 | 1.249074 |
| 10 | 1.249074 | 1.249074 | 1.249074 |
| 20 | 1.249074 | 1.249074 | 1.249074 |
| 30 | 1.249074 | 1.249074 | 1.249074 |

**Лучшая хромосома по этим же поколениям:**

| Поколение | Хромосома | $b$ | $x$ | $f(x)$ |
| ---: | :---: | ---: | ---: | ---: |
| 1 | `1101` | 13 | 0.8667 | 1.249074 |
| 5 | `1101` | 13 | 0.8667 | 1.249074 |
| 10 | `1101` | 13 | 0.8667 | 1.249074 |
| 20 | `1101` | 13 | 0.8667 | 1.249074 |
| 30 | `1101` | 13 | 0.8667 | 1.249074 |

**Фрагмент лога (поколение 1, строки, которые формирует программа):**

```text
Поколение: 1
1. Хромосома: 0001 | Десятичное значение: 1 | x: 0.0667 | fitness: 0.5723
2. Хромосома: 1100 | Десятичное значение: 12 | x: 0.8000 | fitness: 0.5855
3. Хромосома: 1101 | Десятичное значение: 13 | x: 0.8667 | fitness: 1.2491
4. Хромосома: 1100 | Десятичное значение: 12 | x: 0.8000 | fitness: 0.5855
  - Родитель 1: особь №2 | 0001 (b=1, x=0.0667, f=0.5723) | r = 0.8288 | доля рулетки = 48.7907%
  - Родитель 2: особь №1 | 1100 (b=12, x=0.8000, f=0.5855) | r = 0.9515 | доля среди оставшихся = 100.0000%
- Кроссовер выполнен: нет (r = 0.6725 > p_c), потомки — копии родителей: 0001 и 1100
  - Родитель 1: особь №1 | 1100 (b=12, x=0.8000, f=0.5855) | r = 0.3645 | доля рулетки = 51.2093%
  - Родитель 2: особь №2 | 0001 (b=1, x=0.0667, f=0.5723) | r = 0.0929 | доля среди оставшихся = 100.0000%
- Кроссовер выполнен: да (r = 0.3591 <= p_c)
- Точка кроссовера: 3 (между битами 3 и 4)
- Максимальный fitness: 1.2491
- Минимальный fitness: 0.5723
- Средний fitness: 0.7481
```

Полный лог — `results/experiment_2_log.txt`.

**Итог опыта 2.** Лучшая хромосома — `1101` ($b=13$), $x^*=0.8667$, $f(x^*)=1.249074$. Это совпало с глобальным максимумом полного перебора (`1101`). Впервые глобальный максимум появился в поколении 1; благодаря элитизму он сохранился до конца. Лучшее значение за всю историю зафиксировано в поколении 1. На последнем поколении min = 1.249074, среднее = 1.249074, max = 1.249074.

---

### 5.3. Опыт 3 (высокие p_c и p_m)

Параметры: $N=4$, $L=4$, $p_c=0.9$, $p_m=0.15$, $G=30$, seed = `20261127`.

Я запускал 30 циклов эволюции: оценка fitness → рулеточная селекция двух родителей → одноточечный кроссовер с вероятностью $p_c=0.9$ → побитовая мутация с вероятностью $p_m=0.15$ → элитизм. Кроссовер объединяет найденные биты, мутация создаёт новые, а элитизм не даёт потерять лучшее решение.

**Статистика на выборочных поколениях:**

| Поколение | min | Среднее | max |
| ---: | ---: | ---: | ---: |
| 1 | 0.585492 | 0.985896 | 1.249074 |
| 5 | 0.850000 | 1.149305 | 1.249074 |
| 10 | 0.585492 | 0.983410 | 1.249074 |
| 20 | 0.850000 | 1.108164 | 1.249074 |
| 30 | 1.084508 | 1.166791 | 1.249074 |

**Лучшая хромосома по этим же поколениям:**

| Поколение | Хромосома | $b$ | $x$ | $f(x)$ |
| ---: | :---: | ---: | ---: | ---: |
| 1 | `1101` | 13 | 0.8667 | 1.249074 |
| 5 | `1101` | 13 | 0.8667 | 1.249074 |
| 10 | `1101` | 13 | 0.8667 | 1.249074 |
| 20 | `1101` | 13 | 0.8667 | 1.249074 |
| 30 | `1101` | 13 | 0.8667 | 1.249074 |

**Фрагмент лога (поколение 1, строки, которые формирует программа):**

```text
Поколение: 1
1. Хромосома: 1100 | Десятичное значение: 12 | x: 0.8000 | fitness: 0.5855
2. Хромосома: 1001 | Десятичное значение: 9 | x: 0.6000 | fitness: 1.0845
3. Хромосома: 0110 | Десятичное значение: 6 | x: 0.4000 | fitness: 1.0245
4. Хромосома: 1101 | Десятичное значение: 13 | x: 0.8667 | fitness: 1.2491
  - Родитель 1: особь №2 | 0001 (b=1, x=0.0667, f=0.5723) | r = 0.8288 | доля рулетки = 48.7907%
  - Родитель 2: особь №1 | 1100 (b=12, x=0.8000, f=0.5855) | r = 0.9515 | доля среди оставшихся = 100.0000%
- Кроссовер выполнен: да (r = 0.6725 <= p_c)
- Точка кроссовера: 1 (между битами 1 и 2)
  - Родитель 1: особь №2 | 0001 (b=1, x=0.0667, f=0.5723) | r = 0.5711 | доля рулетки = 48.7907%
  - Родитель 2: особь №1 | 1100 (b=12, x=0.8000, f=0.5855) | r = 0.6734 | доля среди оставшихся = 100.0000%
- Кроссовер выполнен: да (r = 0.4558 <= p_c)
- Точка кроссовера: 1 (между битами 1 и 2)
- Мутация в особи №1, бит 1 изменён с 0 на 1 (r = 0.1025 < p_m)
- Мутация в особи №1, бит 3 изменён с 0 на 1 (r = 0.0979 < p_m)
- Мутация в особи №1, бит 4 изменён с 0 на 1 (r = 0.0085 < p_m)
- Мутация в особи №3, бит 3 изменён с 0 на 1 (r = 0.1194 < p_m)
- Мутация в особи №4, бит 2 изменён с 0 на 1 (r = 0.0116 < p_m)
```

Полный лог — `results/experiment_3_log.txt`.

**Итог опыта 3.** Лучшая хромосома — `1101` ($b=13$), $x^*=0.8667$, $f(x^*)=1.249074$. Это совпало с глобальным максимумом полного перебора (`1101`). Впервые глобальный максимум появился в поколении 1; благодаря элитизму он сохранился до конца. Лучшее значение за всю историю зафиксировано в поколении 1. На последнем поколении min = 1.084508, среднее = 1.166791, max = 1.249074.

---

## 6. Сравнение экспериментов и выводы

### 6.1. Сравнение трёх прогонов с одинаковым зерном

| Опыт | $p_c$ | $p_m$ | Лучшая хромосома | $x^*$ | $f^*$ | Поколение первого максимума | max на 30-м поколении |
| --- | ---: | ---: | :---: | ---: | ---: | ---: | ---: |
| Опыт 1 (базовый) | 0.8 | 0.05 | `1101` | 0.8667 | 1.249074 | 1 | 1.249074 |
| Опыт 2 (низкие p_c и p_m) | 0.4 | 0.01 | `1101` | 0.8667 | 1.249074 | 1 | 1.249074 |
| Опыт 3 (высокие p_c и p_m) | 0.9 | 0.15 | `1101` | 0.8667 | 1.249074 | 1 | 1.249074 |

**Сводный график (единственный в отчёте):** три кривые максимального fitness по поколениям; жёлтая пунктирная линия — максимум полного перебора $f=1.249074$).

![Сравнение кривых максимального fitness](results/comparison_max_fitness.svg)

### 6.2. Статистика по 200 независимым запускам

Чтобы вывод не зависел от удачно выбранного зерна, я дополнительно провёл по 200 прогонов каждой конфигурации (зерна 1–200, те же операторы). «Успех» — попадание в глобальный максимум $b=13$ в течение 30 поколений; «среднее поколение» считается по успешным запускам. Кроме трёх основных конфигураций я добавил серии с разным $N$ и изолированным изменением $p_c$ и $p_m$, чтобы разделить вклад параметров.

| Конфигурация | $N$ | $p_c$ | $p_m$ | Успехов из 200 | Доля успеха | Среднее поколение попадания | Средний $f^*$ |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Опыт 1 (базовый) | 4 | 0.8 | 0.05 | 135 | 67.5% | 2.71 | 1.1767 |
| Опыт 2 (низкие p_c и p_m) | 4 | 0.4 | 0.01 | 114 | 57.0% | 4.16 | 1.1531 |
| Опыт 3 (высокие p_c и p_m) | 4 | 0.9 | 0.15 | 159 | 79.5% | 3.35 | 1.2045 |
| Доп. N=2 | 2 | 0.8 | 0.05 | 110 | 55.0% | 6.63 | 1.1512 |
| Доп. N=8 | 8 | 0.8 | 0.05 | 170 | 85.0% | 1.81 | 1.2166 |
| Доп. N=16 | 16 | 0.8 | 0.05 | 198 | 99.0% | 1.30 | 1.2469 |
| Доп. p_c=0.0 (p_m=0.05) | 4 | 0.0 | 0.05 | 130 | 65.0% | 3.50 | 1.1726 |
| Доп. p_c=0.4 (p_m=0.05) | 4 | 0.4 | 0.05 | 135 | 67.5% | 3.33 | 1.1776 |
| Доп. p_c=0.8 (p_m=0.05) | 4 | 0.8 | 0.05 | 135 | 67.5% | 2.71 | 1.1767 |
| Доп. p_c=1.0 (p_m=0.05) | 4 | 1.0 | 0.05 | 140 | 70.0% | 2.44 | 1.1827 |
| Доп. p_m=0.0 (p_c=0.8) | 4 | 0.8 | 0.0 | 87 | 43.5% | 0.48 | 1.1041 |
| Доп. p_m=0.01 (p_c=0.8) | 4 | 0.8 | 0.01 | 122 | 61.0% | 3.80 | 1.1570 |
| Доп. p_m=0.05 (p_c=0.8) | 4 | 0.8 | 0.05 | 135 | 67.5% | 2.71 | 1.1767 |
| Доп. p_m=0.15 (p_c=0.8) | 4 | 0.8 | 0.15 | 165 | 82.5% | 4.13 | 1.2109 |

**Мой вывод о влиянии параметров.** При фиксированном зерне все три опыта вышли на максимум уже в первом поколении, поэтому по одному прогону делать выводы нельзя. По 200 независимым запускам картина различается: базовая конфигурация ($p_c=0.8$, $p_m=0.05$) дала успех в 67.5% случаев (среднее поколение первого попадания — 2.71), конфигурация с низкими вероятностями — 57.0% (4.16), а с высокими — 79.5% (3.35).

Чтобы отделить вклад кроссовера, я зафиксировал $p_m=0.05$ и менял только $p_c$: $p_c=0.0$ → 65.0%, 3.50; $p_c=0.4$ → 67.5%, 3.33; $p_c=0.8$ → 67.5%, 2.71; $p_c=1.0$ → 70.0%, 2.44. Доля успеха меняется слабо, но большее $p_c$ ускоряет первое попадание: кроссовер быстро соединяет полезные биты разных родителей, однако сам не создаёт новых битов.

Затем я зафиксировал $p_c=0.8$ и менял $p_m$: $p_m=0.0$ → 43.5% (0.48), $p_m=0.01$ → 61.0% (3.80), $p_m=0.05$ → 67.5% (2.71), $p_m=0.15$ → 82.5% (4.13). Здесь эффект гораздо сильнее: при $p_m=0$ максимум находится только тогда, когда он случайно попал в начальную популяцию (в среднем на поколении 0.48), а при $p_m=0.15$ успех растёт до 82.5% и средний $f^*$ поднимается до 1.2109. При этом высокий $p_m$ даёт около 2.4 мутаций на поколение при $N=4$, поэтому первое попадание в среднем позже (4.13 против 2.71 при $p_m=0.05$): случайные перевороты разрушают часть удачных комбинаций. Именно мутация, а не кроссовер, является решающим параметром в четырёхбитном пространстве.

Размер популяции тоже важен: $N=2$ — 55.0% успеха, $N=4$ — 67.5%, $N=8$ — 85.0%, $N=16$ — 99.0%. Больше особей — больше разнообразия и выше вероятность, что нужная хромосома есть уже в поколении 0, но дороже вычисление fitness. Элитизм делает кривую максимума неубывающей, поэтому сравнение по скорости сходимости корректно.

Практический вывод: для коротких хромосом ($L=4$) я бы выбрал $p_c\approx1.0$ и $p_m\approx0.05$–$0.15$, а при необходимости устойчивого результата увеличивал $N$. У варианта 2 есть несколько близких по высоте пиков, поэтому при низкой мутации алгоритм иногда остаётся на хромосоме `1001` ($x=0{,}6$, $f\approx1{,}0845$) вместо `1101` ($x\approx0{,}8667$, $f\approx1{,}2491$).
## 7. Проверка ответа полным перебором

Так как $L=4$, пространство поиска содержит всего $2^4=16$ хромосом. Я перебрал все значения $b=0\ldots15$ и вычислил $x=b/15$, $f(x)=\sin^2(4\pi x)+0.3x$:

| $b$ | Хромосома | $x=b/15$ | $f(x)$ |
| ---: | :---: | ---: | ---: |
| 0 | `0000` | 0.0000 | 0.000000 |
| 1 | `0001` | 0.0667 | 0.572264 |
| 2 | `0010` | 0.1333 | 1.029074 |
| 3 | `0011` | 0.2000 | 0.405492 |
| 4 | `0100` | 0.2667 | 0.123227 |
| 5 | `0101` | 0.3333 | 0.850000 |
| 6 | `0110` | 0.4000 | 1.024508 |
| 7 | `0111` | 0.4667 | 0.305435 |
| 8 | `1000` | 0.5333 | 0.325435 |
| 9 | `1001` | 0.6000 | 1.084508 |
| 10 | `1010` | 0.6667 | 0.950000 |
| 11 | `1011` | 0.7333 | 0.263227 |
| 12 | `1100` | 0.8000 | 0.585492 |
| **13** | `1101` | 0.8667 | **1.249074** |
| 14 | `1110` | 0.9333 | 0.832264 |
| 15 | `1111` | 1.0000 | 0.300000 |

**Точный максимум по сетке:** хромосома `1101`, $b=13$, $x^*=0.8667$, $f(x^*)=1.249074$.

- Опыт 1 (базовый): `1101`, $f=1.249074$ — совпадает с перебором;
- Опыт 2 (низкие p_c и p_m): `1101`, $f=1.249074$ — совпадает с перебором;
- Опыт 3 (высокие p_c и p_m): `1101`, $f=1.249074$ — совпадает с перебором;

Так как максимум функции на непрерывном отрезке достигается в точках $x=1/8+k/4$, ближайшая к лучшему значению $x=13/15\approx0{,}8667$ достаточно близка к $x=7/8=0{,}875$: потеря в значениях функции объясняется дискретностью четырёхбитного кодирования.

## 8. Исходный код программы

Ниже приведён полный исходный код всех классов приложения (`app/src/main/java`). Приложение пишет только логи; отчёт и график подготовлены отдельно.

### `app/src/main/java/org/example/App.java`

```java
/*
 * This source file was generated by the Gradle 'init' task
 */
package org.example;

public class App {
    public String getGreeting() {
        return "Hello World!";
    }

    public static void main(String[] args) throws Exception {
        LabRunner.main(args);
    }
}
```

### `app/src/main/java/org/example/LabRunner.java`

```java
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
```

### `app/src/main/java/org/example/ga/BruteForce.java`

```java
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
```

### `app/src/main/java/org/example/ga/EvolutionRow.java`

```java
package org.example.ga;

/** Одна строка таблицы эволюции: поколение, номер особи и её параметры. */
public record EvolutionRow(int generation, int index, Individual individual) {
}
```

### `app/src/main/java/org/example/ga/Fitness.java`

```java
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
```

### `app/src/main/java/org/example/ga/GaConfig.java`

```java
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
```

### `app/src/main/java/org/example/ga/GaResult.java`

```java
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
```

### `app/src/main/java/org/example/ga/GaStats.java`

```java
package org.example.ga;

/** Статистика приспособленности одного поколения. */
public record GaStats(int generation, double min, double average, double max) {
}
```

### `app/src/main/java/org/example/ga/GeneticAlgorithm.java`

```java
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
```

### `app/src/main/java/org/example/ga/Individual.java`

```java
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
```

## 9. Как воспроизвести результаты

```bash
./gradlew build
./gradlew run
./gradlew run --args="--N 8 --pc 0.7 --pm 0.02 --G 50 --seed 42"
```

Параметры, задаваемые вручную: `--N` (2–20), `--pc` (0–1), `--pm` (0–1), `--G` (не менее 30), `--seed`. Параметр `L` зафиксирован и не настраивается; флаг `--L 4` принимается только для явной проверки.

Приложение создаёт только каталог `results/` в корне проекта и записывает туда логи:

- `results/experiment_{1,2,3}_log.txt` — полные логи трёх опытов;
- `results/custom_..._log.txt` — лог одиночного запуска с заданными вручную параметрами.

Сводка по опытам и по 200 дополнительным прогонам выводится в консоль. График `results/comparison_max_fitness.svg` — статический файл отчёта, приложением не перезаписывается.
