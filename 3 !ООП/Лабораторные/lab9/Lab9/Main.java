/**
 * Лабораторная работа №9. Вариант 1. Банковский счёт.
 *
 * Один и тот же сценарий запускается в трёх режимах:
 * без синхронизации, с synchronized и с ReentrantLock.
 */
public class Main {

    private static final int THREAD_COUNT = 10;
    private static final int OPERATIONS_PER_THREAD = 1000;
    private static final double INITIAL_BALANCE = 10000.0;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Многопоточность: банковский счёт ===");
        System.out.printf("Начальный баланс: %.2f, потоков: %d, операций в каждом: %d%n",
                INITIAL_BALANCE, THREAD_COUNT, OPERATIONS_PER_THREAD);

        for (BankAccount.Mode mode : BankAccount.Mode.values()) {
            runSimulation(mode);
        }
    }

    /** Запускает потоки-клиенты и выводит результат одного режима. */
    private static void runSimulation(BankAccount.Mode mode) throws InterruptedException {
        BankAccount account = new BankAccount(INITIAL_BALANCE, mode);
        Client[] clients = new Client[THREAD_COUNT];
        Thread[] threads = new Thread[THREAD_COUNT];

        for (int i = 0; i < THREAD_COUNT; i++) {
            clients[i] = new Client(account, OPERATIONS_PER_THREAD);
            threads[i] = new Thread(clients[i], "Клиент-" + (i + 1));
        }

        long startTime = System.currentTimeMillis();
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        long duration = System.currentTimeMillis() - startTime;

        int successful = 0;
        int rejected = 0;
        double expectedBalance = INITIAL_BALANCE;

        for (Client client : clients) {
            successful += client.getSuccessfulOperations();
            rejected += client.getRejectedOperations();
            expectedBalance += client.getNetChange();
        }

        double actualBalance = account.getBalance();
        double deviation = Math.abs(actualBalance - expectedBalance);

        System.out.println();
        System.out.println("=== " + mode + " ===");
        System.out.println("Успешных операций: " + successful);
        System.out.println("Отклонённых снятий: " + rejected);
        System.out.printf("Ожидаемый баланс:   %.2f%n", expectedBalance);
        System.out.printf("Фактический баланс: %.2f%n", actualBalance);
        System.out.printf("Отклонение: %.2f%n", deviation);
        System.out.println("Время выполнения: " + duration + " мс");
        System.out.println(deviation < 0.001
                ? "Проверка: баланс верный."
                : "Проверка: баланс неверный — потеряны изменения (race condition).");
        if (actualBalance < 0) {
            System.out.println("ВНИМАНИЕ: баланс ушёл в минус!");
        }
    }
}
