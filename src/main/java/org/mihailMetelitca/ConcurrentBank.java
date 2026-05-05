package org.mihailMetelitca;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class ConcurrentBank {
    private final List<BankAccount> accounts = new ArrayList<>();
    private final ReentrantLock accountsLock = new ReentrantLock();


    public BankAccount createAccount(long initBalance) {
        BankAccount account = new BankAccount(initBalance);
        accountsLock.lock();
        try {
            accounts.add(account);
        } finally {
            accountsLock.unlock();
        }
        return account;
    }


    /**
     * Выполнить перевод между двумя счетами. Операция атомарна.
     * Используется упорядоченный захват lock'ов для предотвращения deadlock.
     */
    public void transfer(BankAccount from, BankAccount to, long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Cумма перевода должна быть положительной ");
        }
        if (from == to) {
            throw new IllegalArgumentException("Перевод может быть выполнен между разными счетами");
        }
        // Упорядочиваем счета по ID, чтобы всегда захватывать lock'и в одном порядке
        BankAccount firstAcc = from.getId() < to.getId() ? from : to;
        BankAccount secondAcc = from.getId() < to.getId() ? to : from;

        ReentrantLock firstLock = firstAcc.getLock();
        ReentrantLock secondLock = secondAcc.getLock();

        firstLock.lock();
        try {
            secondLock.lock();
            try {
                from.withdraw(amount);
                to.deposit(amount);
            } finally {
                secondLock.unlock();
            }
        } finally {
            firstLock.unlock();
        }

    }

    /**
     * Получить общий баланс всех счетов в банке.
     */
    public long getTotalBalance() {
        long total = 0;
        accountsLock.lock();
        try {
            for (BankAccount account: accounts){
                total += account.getBalance();
            }
        } finally {
            accountsLock.unlock();
        }
        return total;
    }
}


