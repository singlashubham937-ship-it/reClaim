import com.reclaim.model.Notification;
import com.reclaim.repository.NotificationRepository;
import com.reclaim.service.NotificationService;

import java.util.ArrayList;

public class NotificationServiceTest {

    static class MockRepository extends NotificationRepository {
        @Override
        public ArrayList<Notification> getAllNotifications() {
            return new ArrayList<>();
        }

        @Override
        public boolean addNotification(Notification notification) {
            return true;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        NotificationService service =
                new NotificationService(new MockRepository());

        service.sendNotification(1, "Test notification");

        int attempts = 0;

        while (service.getNotificationsForUser(1).isEmpty()
                && attempts < 20) {
            Thread.sleep(100);
            attempts++;
        }

        if (service.getNotificationsForUser(1).size() != 1) {
            service.close();
            throw new AssertionError("Notification processing failed");
        }

        System.out.println("PASS: Producer-consumer notification test");

        service.close();
    }
}
