package lab3;

import java.util.NoSuchElementException;

// fixed-size array used in a circle: after the last index it continues from 0
public class CircularQueue<T> implements Queue<T> {
    private final T[] items;
    private int head = 0; // index of the first item
    private int size = 0;

    @SuppressWarnings("unchecked") // Java cannot create a T[] directly
    public CircularQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be greater than 0, got " + capacity);
        }
        this.items = (T[]) new Object[capacity];
    }

    @Override
    public void enqueue(T item) {
        if (isFull()) {
            throw new QueueFullException("circular queue is full (capacity " + items.length + ")");
        }
        int tail = (head + size) % items.length;
        items[tail] = item;
        size++;
    }

    @Override
    public T dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("circular queue is empty");
        }
        T item = items[head];
        items[head] = null;
        head = (head + 1) % items.length;
        size--;
        return item;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean isFull() {
        return size == items.length;
    }
}
