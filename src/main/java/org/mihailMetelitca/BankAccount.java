package org.mihailMetelitca;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class BankAccount {
    private static final AtomicInteger nextId = new AtomicInteger(1);
    private final long id;
    private long balance;
    private final ReentrantLock lock = new ReentrantLock();

    public BankAccount(long balance) {
        this.id = nextId.getAndDecrement();
        this.balance = balance;
    }

    public long getId() {
        return id;
    }

    public void deposit(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Cумма пополнения должна быть положительной");
        }
        lock.lock();
        try {
            balance += amount;
        } finally {
            lock.unlock();
        }
    }



    public void withdraw(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Cумма снятия должна быть положительной");
        }
        if (amount > balance) {
            throw new IllegalArgumentException("Cумма снятия не должна быть больше суммы счета");
        }
        lock.lock();
        try {
            balance -=amount;
        } finally {
            lock.unlock();
        }
    }


    public long getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

//    Возвращает блокировку счета
    ReentrantLock getLock() {
        return lock;
    }
}
