package model;

public class DoublyCircularLinkedList<T> {
    private DoublyNode<T> head;
    private int size;

    public DoublyCircularLinkedList() {
        this.head = null;
        this.size = 0;
    }

    public DoublyNode<T> addLast(T data) {
        DoublyNode<T> node = new DoublyNode<>(data);
        if (head == null) {
            head = node;
        } else {
            DoublyNode<T> tail = head.getPrev();
            tail.setNext(node);
            node.setPrev(tail);
            node.setNext(head);
            head.setPrev(node);
        }
        size++;
        return node;
    }

    public void remove(DoublyNode<T> node) {
        if (head == null || node == null) {
            return;
        }
        if (size == 1) {
            head = null;
        } else {
            node.getPrev().setNext(node.getNext());
            node.getNext().setPrev(node.getPrev());
            if (node == head) {
                head = node.getNext();
            }
        }
        size--;
    }

    public void clear() {
        head = null;
        size = 0;
    }

    public DoublyNode<T> getHead() { return head; }
    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
}
