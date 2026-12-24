package study;

/**
 * Неизменяемый результат расчёта учебного плана.
 *
 * @param blocks           количество полных учебных блоков
 * @param remainingMinutes оставшееся время в минутах
 */
public record StudyPlan(int blocks, int remainingMinutes) {

    /**
     * Максимальное n >= 0, при котором n*duration + max(0, n-1)*pause <= available.
     */
    public static StudyPlan calculate(int available, int duration, int pause) {
        if (available < 0) {
            throw new IllegalArgumentException("available must be >= 0");
        }
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be > 0");
        }
        if (pause < 0) {
            throw new IllegalArgumentException("pause must be >= 0");
        }

        long a = available;
        long d = duration;
        long p = pause;

        // Перерыв ставится только МЕЖДУ блоками: нужно n*(d+p) - p <= a, т.е. n <= (a+p)/(d+p)
        long n = (a + p) / (d + p);
        long used = n * d + Math.max(0, n - 1) * p;
        long remaining = a - used;

        return new StudyPlan(Math.toIntExact(n), Math.toIntExact(remaining));
    }
}
