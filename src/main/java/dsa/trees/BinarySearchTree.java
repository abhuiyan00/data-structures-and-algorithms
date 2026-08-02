package dsa.trees;

import dsa.complexity.Counter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * An unbalanced binary search tree — the structure whose failure mode justifies the next one.
 *
 * <p>Every operation costs the height of the tree. On random insertions the height is
 * {@code O(log n)} and the tree is excellent. On sorted insertions — the single most likely
 * real input, since data arrives ordered far more often than shuffled — every node becomes a
 * right child, the height is {@code n}, and the tree is a linked list with extra pointers.
 *
 * <p>The counted test inserts the same keys in random and in ascending order and fits both.
 * Logarithmic against linear from identical data is the entire argument for
 * {@link AvlTree}, and it is an argument that has to be measured rather than asserted,
 * because the code that produces the good case and the bad case is the same code.
 *
 * <h2>Deletion</h2>
 * <p>Removing a node with two children cannot delete a node at all — there is no way to fill
 * the hole from one subtree. Instead the in-order successor's key is copied up and the
 * successor, which by construction has no left child, is deleted in its place. The
 * asymmetry of always choosing the successor is a known contributor to the tree drifting
 * left-heavy over many delete cycles; it is kept here because the alternative — alternating
 * predecessor and successor — hides the effect without fixing the underlying imbalance.
 */
public final class BinarySearchTree<T> {

    static final class Node<T> {
        T key;
        Node<T> left;
        Node<T> right;

        Node(T key) {
            this.key = key;
        }
    }

    private final Comparator<? super T> cmp;
    private Node<T> root;
    private int size;

    public BinarySearchTree(Comparator<? super T> cmp) {
        this.cmp = cmp;
    }

    public static <T extends Comparable<T>> BinarySearchTree<T> natural() {
        return new BinarySearchTree<>(Comparator.naturalOrder());
    }

    /** @return true if the key was new */
    public boolean insert(T key, Counter c) {
        if (root == null) {
            c.move();
            root = new Node<>(key);
            size++;
            return true;
        }
        Node<T> current = root;
        while (true) {
            c.comparison();
            int sign = cmp.compare(key, current.key);
            if (sign == 0) {
                return false;
            }
            if (sign < 0) {
                if (current.left == null) {
                    c.move();
                    current.left = new Node<>(key);
                    size++;
                    return true;
                }
                c.probe();
                current = current.left;
            } else {
                if (current.right == null) {
                    c.move();
                    current.right = new Node<>(key);
                    size++;
                    return true;
                }
                c.probe();
                current = current.right;
            }
        }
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

    /** @return true if the key was present */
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
            return node;
        }
        if (sign > 0) {
            c.probe();
            node.right = remove(node.right, key, c);
            return node;
        }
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
        return node;
    }

    public T min(Counter c) {
        requireNonEmpty();
        Node<T> n = root;
        while (n.left != null) {
            c.probe();
            n = n.left;
        }
        return n.key;
    }

    public T max(Counter c) {
        requireNonEmpty();
        Node<T> n = root;
        while (n.right != null) {
            c.probe();
            n = n.right;
        }
        return n.key;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Longest root-to-leaf path in edges; {@code -1} for the empty tree.
     *
     * <p>This is the number the whole class is about, so it is public rather than a test
     * helper: the difference between {@code log n} and {@code n} here <em>is</em> the
     * difference in every operation's cost.
     */
    public int height() {
        return height(root);
    }

    private int height(Node<T> n) {
        return n == null ? -1 : 1 + Math.max(height(n.left), height(n.right));
    }

    /** Ascending order — the property that makes a BST a sorted container for free. */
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

    /** Root first — the order that reproduces the tree when replayed into an empty one. */
    public List<T> preOrder(Counter c) {
        List<T> out = new ArrayList<>(size);
        preOrder(root, out, c);
        return out;
    }

    private void preOrder(Node<T> n, List<T> out, Counter c) {
        if (n == null) {
            return;
        }
        c.probe();
        out.add(n.key);
        preOrder(n.left, out, c);
        preOrder(n.right, out, c);
    }

    /** Children before parents — the order a recursive free or fold needs. */
    public List<T> postOrder(Counter c) {
        List<T> out = new ArrayList<>(size);
        postOrder(root, out, c);
        return out;
    }

    private void postOrder(Node<T> n, List<T> out, Counter c) {
        if (n == null) {
            return;
        }
        postOrder(n.left, out, c);
        postOrder(n.right, out, c);
        c.probe();
        out.add(n.key);
    }

    /**
     * Breadth first, using a queue.
     *
     * <p>The other three traversals are recursive and use the call stack; this one cannot
     * be, and that is the lesson. Depth-first order is what a stack produces and
     * breadth-first order is what a queue produces — the traversal is chosen by the
     * container, not by the tree.
     */
    public List<T> levelOrder(Counter c) {
        List<T> out = new ArrayList<>(size);
        if (root == null) {
            return out;
        }
        Deque<Node<T>> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            Node<T> n = queue.remove();
            c.probe();
            out.add(n.key);
            if (n.left != null) {
                queue.add(n.left);
            }
            if (n.right != null) {
                queue.add(n.right);
            }
        }
        return out;
    }

    private void requireNonEmpty() {
        if (root == null) {
            throw new NoSuchElementException("tree is empty");
        }
    }
}
