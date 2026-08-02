package dsa.strings;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A prefix tree: lookup costs the length of the key and nothing else.
 *
 * <p>A hash table finds a word in expected constant time and a balanced tree in
 * {@code log n}; a trie finds it in {@code O(k)} for a key of {@code k} characters,
 * <em>independent of how many words are stored</em>. A dictionary of ten words and a
 * dictionary of ten million cost the same to query.
 *
 * <p>The property that neither of the others has at all is {@link #withPrefix}. A hash table
 * cannot enumerate the keys beginning with "alg" without scanning every key, because hashing
 * deliberately destroys the relationship between similar keys. In a trie that question is a
 * walk to one node followed by a traversal of its subtree — which is why autocomplete, IP
 * routing tables and spell checkers are all built on this structure rather than on a map.
 *
 * <p>Children are held in a {@code HashMap} per node rather than an array of alphabet size.
 * The array is faster and costs {@code 65536} references per node for Java's character
 * range, which for a sparse dictionary is almost entirely empty. The map trades a constant
 * factor on each step for memory proportional to the branching that actually occurs.
 */
public final class Trie {

    private static final class Node {
        final Map<Character, Node> children = new HashMap<>();
        boolean terminal;
        int passingThrough;
    }

    private final Node root = new Node();
    private int size;

    /** @return true if the word was not already present */
    public boolean insert(String word, Counter c) {
        Node node = root;
        for (int i = 0; i < word.length(); i++) {
            c.probe();
            node.passingThrough++;
            node = node.children.computeIfAbsent(word.charAt(i), ch -> {
                c.move();
                return new Node();
            });
        }
        node.passingThrough++;
        if (node.terminal) {
            return false;
        }
        node.terminal = true;
        size++;
        return true;
    }

    public boolean contains(String word, Counter c) {
        Node node = walk(word, c);
        return node != null && node.terminal;
    }

    /** True when any stored word starts with {@code prefix} — the cheap half of autocomplete. */
    public boolean hasPrefix(String prefix, Counter c) {
        return walk(prefix, c) != null;
    }

    /** How many stored words start with {@code prefix}, without enumerating them. */
    public int countWithPrefix(String prefix, Counter c) {
        Node node = walk(prefix, c);
        return node == null ? 0 : node.passingThrough;
    }

    /**
     * Every stored word starting with {@code prefix}.
     *
     * <p>The order is unspecified, because the children are hashed. A {@code TreeMap} per
     * node would make the traversal lexicographic at the cost of {@code log} per step — the
     * right trade for a spell checker that prints its suggestions, the wrong one for a
     * router that only needs a match.
     */
    public List<String> withPrefix(String prefix, Counter c) {
        List<String> out = new ArrayList<>();
        Node node = walk(prefix, c);
        if (node != null) {
            collect(node, new StringBuilder(prefix), out, c);
        }
        return out;
    }

    private void collect(Node node, StringBuilder current, List<String> out, Counter c) {
        if (node.terminal) {
            c.probe();
            out.add(current.toString());
        }
        for (Map.Entry<Character, Node> child : node.children.entrySet()) {
            current.append(child.getKey());
            collect(child.getValue(), current, out, c);
            current.deleteCharAt(current.length() - 1);
        }
    }

    /**
     * The longest stored word that is a prefix of {@code query}.
     *
     * <p>This is the operation an IP routing table performs on every packet — longest prefix
     * match — and it falls out of the structure with no extra machinery: walk while you can
     * and remember the last terminal node you passed.
     */
    public String longestPrefixOf(String query, Counter c) {
        Node node = root;
        int best = 0;
        for (int i = 0; i < query.length(); i++) {
            c.probe();
            node = node.children.get(query.charAt(i));
            if (node == null) {
                break;
            }
            if (node.terminal) {
                best = i + 1;
            }
        }
        return query.substring(0, best);
    }

    private Node walk(String key, Counter c) {
        Node node = root;
        for (int i = 0; i < key.length(); i++) {
            c.probe();
            node = node.children.get(key.charAt(i));
            if (node == null) {
                return null;
            }
        }
        return node;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
