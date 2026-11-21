package model;

public class SinglyLinkedList<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public SinglyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    public void addLast(T data) {
        Node<T> node = new Node<>(data);
        if (head == null) {
            head = node;
            tail = node;
        } else {
            tail.setNext(node);
            tail = node;
        }
        size++;
    }

    public T removeAt(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        Node<T> removed;
        if (index == 0) {
            removed = head;
            head = head.getNext();
            if (head == null) {
                tail = null;
            }
        } else {
            Node<T> prev = nodeAt(index - 1);
            removed = prev.getNext();
            prev.setNext(removed.getNext());
            if (removed == tail) {
                tail = prev;
            }
        }
        size--;
        return removed.getData();
    }

    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        return nodeAt(index).getData();
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    public void swapWith(SinglyLinkedList<T> other) {
        Node<T> tempHead = this.head;
        Node<T> tempTail = this.tail;
        int tempSize = this.size;
        this.head = other.head;
        this.tail = other.tail;
        this.size = other.size;
        other.head = tempHead;
        other.tail = tempTail;
        other.size = tempSize;
    }

    private Node<T> nodeAt(int index) {
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        return current;
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
    public Node<T> getHead() { return head; }

    public void sort(Comparator<T> cmp) {
        head = mergeSort(head, cmp);
        tail = findTail(head);
    }

    private Node<T> mergeSort(Node<T> node, Comparator<T> cmp) {
        if (node == null || node.getNext() == null) {
            return node;
        }
        Node<T> middle = getMiddle(node);
        Node<T> secondHalf = middle.getNext();
        middle.setNext(null);
        Node<T> left = mergeSort(node, cmp);
        Node<T> right = mergeSort(secondHalf, cmp);
        return merge(left, right, cmp);
    }

    private Node<T> merge(Node<T> a, Node<T> b, Comparator<T> cmp) {
        if (a == null) return b;
        if (b == null) return a;
        if (cmp.compare(a.getData(), b.getData()) <= 0) {
            a.setNext(merge(a.getNext(), b, cmp));
            return a;
        } else {
            b.setNext(merge(a, b.getNext(), cmp));
            return b;
        }
    }

    private Node<T> getMiddle(Node<T> node) {
        Node<T> slow = node;
        Node<T> fast = node.getNext();
        while (fast != null && fast.getNext() != null) {
            slow = slow.getNext();
            fast = fast.getNext().getNext();
        }
        return slow;
    }

    private Node<T> findTail(Node<T> node) {
        if (node == null) return null;
        while (node.getNext() != null) {
            node = node.getNext();
        }
        return node;
    }
}
