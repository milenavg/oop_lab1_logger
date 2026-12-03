public class QueueFullException extends RuntimeException {
    public QueueFullException(String reason) {
        super(reason);
    }
}
