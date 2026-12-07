package lab3;

// first in, first out
public interface Queue<T> {
    void enqueue(T item);

    // throws NoSuchElementException if the queue is empty
    T dequeue();

    int size();

    boolean isEmpty();

    default boolean isFull() {
        return false; // most queues never fill up
    }
}
