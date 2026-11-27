import java.util.concurrent.ThreadLocalRandom;

/**
 * Клиент банка (задача для потока).
 * Выполняет заданное число случайных операций: пополнение или снятие от 1 до 100.
 */
public class Client implements Runnable {

    private final BankAccount account;
    private final int operationsCount;

    // Каждый поток меняет только свои счётчики, синхронизация не нужна.
    private int successfulOperations;
    private int rejectedOperations;
    private double netChange;

    public Client(BankAccount account, int operationsCount) {
        this.account = account;
        this.operationsCount = operationsCount;
    }

    @Override
    public void run() {
        for (int i = 0; i < operationsCount; i++) {
            double amount = ThreadLocalRandom.current().nextInt(1, 101);

            if (ThreadLocalRandom.current().nextBoolean()) {
                account.deposit(amount);
                netChange += amount;
                successfulOperations++;
            } else if (account.withdraw(amount)) {
                netChange -= amount;
                successfulOperations++;
            } else {
                rejectedOperations++;
            }
        }
    }

    public int getSuccessfulOperations() {
        return successfulOperations;
    }

    public int getRejectedOperations() {
        return rejectedOperations;
    }

    /** На сколько этот клиент изменил баланс (только успешные операции). */
    public double getNetChange() {
        return netChange;
    }
}
