public class ConsoleNotificationService implements NotificationService {
    @Override
    public void notifyMember(String memberId, String message) {
        System.out.printf("[Notification] Member: %s - %s%n", memberId, message);
    }
}












