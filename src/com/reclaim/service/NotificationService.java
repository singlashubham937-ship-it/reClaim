package com.reclaim.service;

import com.reclaim.model.Notification;
import com.reclaim.repository.NotificationRepository;
import com.reclaim.util.IdGenerator;

import java.util.ArrayDeque;
import java.util.ArrayList;

public class NotificationService {
    private static final int QUEUE_CAPACITY = 100;

    private final NotificationRepository repository;
    private final ArrayDeque<Notification> pendingNotifications = new ArrayDeque<>(QUEUE_CAPACITY);
    private final ArrayList<Notification> notifications;
    private final Thread consumerThread;
    private boolean closed;

    public NotificationService() {
        this(new NotificationRepository());
    }

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
        this.notifications = repository.getAllNotifications();
        this.consumerThread = new Thread(this::consumeNotifications, "notification-consumer");
        this.consumerThread.setDaemon(true);
        this.consumerThread.start();
    }

    public synchronized void sendNotification(int recipientId, String message) {
        while (!closed && pendingNotifications.size() >= QUEUE_CAPACITY) {
            try {
                wait(); // Guarded block: producer waits while the bounded queue is full.
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        if (closed) return;

        int notifId = IdGenerator.nextNotificationId();
        Notification notification = new Notification(notifId, recipientId, message);
        pendingNotifications.add(notification);
        notifyAll(); // Wake the notification consumer.
    }

    private void consumeNotifications() {
        while (true) {
            Notification notification;

            synchronized (this) {
                while (pendingNotifications.isEmpty() && !closed) {
                    try {
                        wait(); // Guarded block: consumer waits while the queue is empty.
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                if (pendingNotifications.isEmpty() && closed) return;
                notification = pendingNotifications.removeFirst();
                notifyAll(); // Wake a producer that was blocked by a full queue.
            }

            boolean persisted = repository.addNotification(notification);

            synchronized (this) {
                if (persisted) {
                    notifications.add(0, notification);
                }
                notifyAll();
            }
        }
    }

    public synchronized ArrayList<Notification> getNotificationsForUser(int userId) {
        ArrayList<Notification> userNotifs = new ArrayList<>();
        for (Notification notification : notifications) {
            if (notification.getRecipientId() == userId) userNotifs.add(notification);
        }
        return userNotifs;
    }

    public void displayNotifications(int userId) {
        ArrayList<Notification> userNotifs = getNotificationsForUser(userId);
        if (userNotifs.isEmpty()) {
            System.out.println("No notifications.");
            return;
        }
        System.out.println("\n=== NOTIFICATIONS ===");
        for (Notification notification : userNotifs) notification.displayNotification();
    }

    public synchronized boolean markNotificationAsRead(int notifId) {
        if (!repository.markNotificationAsRead(notifId)) return false;

        for (Notification notification : notifications) {
            if (notification.getNotificationId() == notifId) {
                notification.markAsRead();
                notifyAll();
                return true;
            }
        }
        return false;
    }

    public synchronized int getUnreadCount(int userId) {
        int count = 0;
        for (Notification notification : notifications) {
            if (notification.getRecipientId() == userId && !notification.isRead()) count++;
        }
        return count;
    }

    public synchronized void close() {
        closed = true;
        notifyAll();

        try {
            consumerThread.join(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
