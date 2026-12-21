package org.skipass.service.impl;

import org.skipass.exception.InvalidEmailException;
import org.skipass.service.NotificationService;

public class EmailNotification implements NotificationService {

    private final long delayMillis;

    /** Без задержки (консоль, интерфейс, тесты). */
    public EmailNotification() {
        this(0);
    }

    /** С имитацией долгой сетевой отправки (для демонстрации фоновых потоков). */
    public EmailNotification(long delayMillis) {
        if (delayMillis < 0) {
            throw new IllegalArgumentException("Задержка не может быть отрицательной");
        }
        this.delayMillis = delayMillis;
    }

    @Override
    public void sendNotification(String message, String recipient) {
        if (recipient == null || !recipient.contains("@") || !recipient.contains(".")) {
            throw new InvalidEmailException("Некорректный адрес для письма: '" + recipient + "'");
        }
        String thread = Thread.currentThread().getName();
        if (delayMillis > 0) {
            System.out.println("[" + thread + "] Начинаем отправку чека...");
            try {
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            System.out.println("[" + thread + "] Чек успешно отправлен!");
        }
        System.out.println("[EMAIL][" + thread + "] На адрес " + recipient + " отправлено письмо: " + message);
    }
}
