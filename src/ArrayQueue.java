import java.util.NoSuchElementException;

// like CircularQueue, but when the array is full it grows to double the size
public class ArrayQueue<T> implements Queue<T> {
    private T[] items;
    private int head = 0;
    private int size = 0;

    @SuppressWarnings("unchecked")
    public ArrayQueue(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("initial capacity must be greater than 0, got " + initialCapacity);
        }
        this.items = (T[]) new Object[initialCapacity];
    }

    @Override
    public void enqueue(T item) {
        if (size == items.length) {
            grow();
        }
        items[(head + size) % items.length] = item;
        size++;
    }

    @Override
    public T dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("array queue is empty");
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

    public int capacity() {
        return items.length;
    }

    // copies the items in order to a twice bigger array, the first item goes to index 0
    @SuppressWarnings("unchecked")
    private void grow() {
        T[] bigger = (T[]) new Object[items.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = items[(head + i) % items.length];
        }
        items = bigger;
        head = 0;
    }
}
