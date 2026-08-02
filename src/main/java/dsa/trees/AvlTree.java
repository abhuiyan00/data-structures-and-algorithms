package dsa.trees;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * A height-balanced binary search tree: the same operations as {@link BinarySearchTree},
 * with the degenerate case removed.
 *
 * <p>The invariant is one sentence — at every node the heights of the two subtrees differ by
 * at most one — and it forces the height to stay within {@code 1.44 log n}. The proof is
 * worth remembering because it is a Fibonacci argument: the sparsest tree of height {@code h}
 * satisfying the invariant has {@code N(h) = N(h-1) + N(h-2) + 1} nodes, so the node count
 * grows exponentially in the height, so the height grows logarithmically in the node count.
 *
 * <p>Restoring the invariant after an insertion or a deletion takes at most two rotations,
 * each of which is a constant number of pointer writes. There are four cases and they reduce
 * to two: an outside imbalance (left-left, right-right) needs one rotation, an inside
 * imbalance (left-right, right-left) needs the inner child rotated out first and then
 * becomes an outside one.
 *
 * <p>The measurable claim, and the one the test asserts, is that inserting {@code n} keys in
 * ascending order — the input that turns an unbalanced BST into a list — leaves the height
 * logarithmic here. Same keys, same order, different growth class.
 */
public final class AvlTree<T> {

    static final class Node<T> {
        T key;
        Node<T> left;
        Node<T> right;
        int height;

        Node(T key) {
            this.key = key;
        }
    }

    private final Comparator<? super T> cmp;
    private Node<T> root;
    private int size;
    private int rotations;

    public AvlTree(Comparator<? super T> cmp) {
        this.cmp = cmp;
    }

    public static <T extends Comparable<T>> AvlTree<T> natural() {
        return new AvlTree<>(Comparator.naturalOrder());
    }

    public boolean insert(T key, Counter c) {
        int before = size;
        root = insert(root, key, c);
        return size > before;
    }

    private Node<T> insert(Node<T> node, T key, Counter c) {
        if (node == null) {
            c.move();
            size++;
            return new Node<>(key);
        }
        c.comparison();
        int sign = cmp.compare(key, node.key);
        if (sign < 0) {
            c.probe();
            node.left = insert(node.left, key, c);
        } else if (sign > 0) {
            c.probe();
            node.right = insert(node.right, key, c);
        } else {
            return node;
        }
        return rebalance(node, c);
    }

    public boolean remove(T key, Counter c) {
        int before = size;
        root = remove(root, key, c);
        return size < before;
    }

    private Node<T> remove(Node<T> node, T key, Counter c) {
        if (node == null) {
            return null;
        }
        c.comparison();
        int sign = cmp.compare(key, node.key);
        if (sign < 0) {
            c.probe();
            node.left = remove(node.left, key, c);
        } else if (sign > 0) {
            c.probe();
            node.right = remove(node.right, key, c);
        } else {
            size--;
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            Node<T> successor = node.right;
            while (successor.left != null) {
                c.probe();
                successor = successor.left;
            }
            c.move();
            node.key = successor.key;
            size++;
            node.right = remove(node.right, successor.key, c);
        }
        return rebalance(node, c);
    }

    public boolean contains(T key, Counter c) {
        Node<T> current = root;
        while (current != null) {
            c.comparison();
            int sign = cmp.compare(key, current.key);
            if (sign == 0) {
                return true;
            }
            c.probe();
            current = sign < 0 ? current.left : current.right;
        }
        return false;
    }

    /** Height of left minus height of right. Legal values are -1, 0 and 1. */
    private static int balance(Node<?> n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private static int height(Node<?> n) {
        return n == null ? -1 : n.height;
    }

    private static void refresh(Node<?> n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private Node<T> rebalance(Node<T> node, Counter c) {
        refresh(node);
        int b = balance(node);
        if (b > 1) {
            if (balance(node.left) < 0) {
                node.left = rotateLeft(node.left, c);
            }
            return rotateRight(node, c);
        }
        if (b < -1) {
            if (balance(node.right) > 0) {
                node.right = rotateRight(node.right, c);
            }
            return rotateLeft(node, c);
        }
        return node;
    }

    private Node<T> rotateRight(Node<T> y, Counter c) {
        Node<T> x = y.left;
        c.move();
        y.left = x.right;
        x.right = y;
        refresh(y);
        refresh(x);
        rotations++;
        return x;
    }

    private Node<T> rotateLeft(Node<T> x, Counter c) {
        Node<T> y = x.right;
        c.move();
        x.right = y.left;
        y.left = x;
        refresh(x);
        refresh(y);
        rotations++;
        return y;
    }

    public int size() {
        return size;
    }

    public int height() {
        return height(root);
    }

    /** Rotations performed since construction — the price paid for the height bound. */
    public int rotations() {
        return rotations;
    }

    public List<T> inOrder(Counter c) {
        List<T> out = new ArrayList<>(size);
        inOrder(root, out, c);
        return out;
    }

    private void inOrder(Node<T> n, List<T> out, Counter c) {
        if (n == null) {
            return;
        }
        inOrder(n.left, out, c);
        c.probe();
        out.add(n.key);
        inOrder(n.right, out, c);
    }

    /** Checks the invariant at every node. The test calls it after each mutation. */
    public boolean isBalanced() {
        return isBalanced(root);
    }

    private boolean isBalanced(Node<T> n) {
        if (n == null) {
            return true;
        }
        if (Math.abs(balance(n)) > 1) {
            return false;
        }
        if (n.height != 1 + Math.max(height(n.left), height(n.right))) {
            return false;
        }
        return isBalanced(n.left) && isBalanced(n.right);
    }
}
