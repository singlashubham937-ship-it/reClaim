import com.reclaim.model.Notification;
import com.reclaim.repository.NotificationRepository;
import com.reclaim.service.NotificationService;

import java.util.ArrayList;

public class ConcurrentNotificationTest {

    static class MockRepository extends NotificationRepository {
        @Override
        public ArrayList<Notification> getAllNotifications() {
            return new ArrayList<>();
        }

        @Override
        public synchronized boolean addNotification(Notification notification) {
            return true;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        NotificationService service =
                new NotificationService(new MockRepository());

        Thread producer1 = new Thread(() -> {
            for (int i = 0; i < 10; i++)
                service.sendNotification(1, "Producer 1 - " + i);
        });

        Thread producer2 = new Thread(() -> {
            for (int i = 0; i < 10; i++)
                service.sendNotification(2, "Producer 2 - " + i);
        });

        producer1.start();
        producer2.start();

        producer1.join();
        producer2.join();

        int attempts = 0;
        while (service.getNotificationsForUser(1).size()
                + service.getNotificationsForUser(2).size() < 20
                && attempts < 30) {
            Thread.sleep(100);
            attempts++;
        }

        int total = service.getNotificationsForUser(1).size()
                + service.getNotificationsForUser(2).size();

        service.close();

        if (total != 20)
            throw new AssertionError("Expected 20 notifications, got " + total);

        System.out.println("PASS: Concurrent producers processed 20 notifications");
    }
}
