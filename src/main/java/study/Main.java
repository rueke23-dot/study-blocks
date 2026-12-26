package study;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws java.io.IOException {
        if (args.length == 1 && args[0].equals("serve")) {
            PlanApi.start();
            return;
        }
        if (args.length != 3) {
            usage();
            System.exit(2);
        }

        int available;
        int duration;
        int pause;
        try {
            available = Integer.parseInt(args[0]);
            duration = Integer.parseInt(args[1]);
            pause = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            System.err.println("Ошибка: все три аргумента должны быть целыми числами.");
            usage();
            System.exit(2);
            return;
        }

        try {
            StudyPlan plan = StudyPlan.calculate(available, duration, pause);
            System.out.printf("blocks=%d remaining=%d%n", plan.blocks(), plan.remainingMinutes());
        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка: " + e.getMessage());
            usage();
            System.exit(2);
        }
    }

    private static void usage() {
        System.err.println("Использование: java -jar study-blocks.jar <доступно_мин> <блок_мин> <перерыв_мин>");
        System.err.println("Пример:        java -jar study-blocks.jar 55 25 5  ->  blocks=2 remaining=0");
    }
}
