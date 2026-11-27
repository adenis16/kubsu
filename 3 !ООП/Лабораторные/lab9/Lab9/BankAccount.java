import java.util.concurrent.locks.ReentrantLock;

/**
 * Банковский счёт. Режим синхронизации задаётся при создании:
 * без синхронизации, через synchronized или через ReentrantLock.
 */
public class BankAccount {

    public enum Mode {
        NONE("Без синхронизации"),
        SYNCHRONIZED("С synchronized"),
        LOCK("С ReentrantLock");

        private final String title;

        Mode(String title) {
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    private final Mode mode;
    private final ReentrantLock lock = new ReentrantLock();
    private double balance;

    public BankAccount(double initialBalance, Mode mode) {
        this.balance = initialBalance;
        this.mode = mode;
    }

    public void deposit(double amount) {
        checkAmount(amount);
        if (mode == Mode.SYNCHRONIZED) {
            synchronized (this) {
                balance += amount;
            }
        } else if (mode == Mode.LOCK) {
            lock.lock();
            try {
                balance += amount;
            } finally {
                lock.unlock();
            }
        } else {
            // Не атомарно: чтение balance, сложение, запись balance.
            balance += amount;
        }
    }

    public boolean withdraw(double amount) {
        checkAmount(amount);
        if (mode == Mode.SYNCHRONIZED) {
            synchronized (this) {
                return tryWithdraw(amount);
            }
        }
        if (mode == Mode.LOCK) {
            lock.lock();
            try {
                return tryWithdraw(amount);
            } finally {
                lock.unlock();
            }
        }
        return tryWithdraw(amount);
    }

    /** Проверка баланса и списание без синхронизации. */
    private boolean tryWithdraw(double amount) {
        if (balance < amount) {
            return false;
        }
        balance -= amount;
        return true;
    }

    /** Вызывается после join(), поэтому синхронизация не нужна. */
    public double getBalance() {
        return balance;
    }

    private static void checkAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
    }
}
