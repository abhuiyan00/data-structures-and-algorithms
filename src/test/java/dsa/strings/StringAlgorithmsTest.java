package dsa.strings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import dsa.complexity.GrowthFit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class StringAlgorithmsTest {

    static Stream<Arguments> searches() {
        return PatternSearch.all().stream().map(s -> Arguments.of(s.name(), s));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("searches")
    @DisplayName("finds every occurrence, overlaps included")
    void findsOverlappingOccurrences(String name, PatternSearch search) {
        Counter c = new Counter();
        assertEquals(List.of(0, 1, 2), search.findAll("aaaa", "aa", c),
                "an implementation that skips by the pattern length would report two");
        assertEquals(List.of(0, 3, 6), search.findAll("abcabcabc", "abc", c));
        assertEquals(List.of(), search.findAll("abcabcabc", "abd", c));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("searches")
    @DisplayName("agrees with the reference implementation on random text")
    void agreesWithReference(String name, PatternSearch search) {
        Random random = new Random(77L);
        for (int trial = 0; trial < 40; trial++) {
            String text = randomText(random, 400, 3);
            String pattern = randomText(random, 1 + random.nextInt(4), 3);
            assertEquals(reference(text, pattern), search.findAll(text, pattern, new Counter()),
                    name + " disagreed on \"" + pattern + "\" in trial " + trial);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("searches")
    @DisplayName("edge cases: empty pattern, pattern longer than the text, whole-text match")
    void handlesEdgeCases(String name, PatternSearch search) {
        Counter c = new Counter();
        assertEquals(List.of(), search.findAll("abc", "", c), "an empty pattern has no defined occurrence here");
        assertEquals(List.of(), search.findAll("ab", "abc", c));
        assertEquals(List.of(0), search.findAll("abc", "abc", c));
        assertEquals(2, search.indexOf("xxabc", "abc", c));
        assertEquals(-1, search.indexOf("xxabd", "abc", c));
    }

    @Test
    @DisplayName("the failure table records the pattern's own borders")
    void failureTableIsCorrect() {
        Counter c = new Counter();
        assertArrayEquals(new int[] {0, 0, 1, 2, 3, 0, 1}, KnuthMorrisPratt.failureTable("ababaca", c));
        assertArrayEquals(new int[] {0, 1, 2, 3}, KnuthMorrisPratt.failureTable("aaaa", c));
        assertArrayEquals(new int[] {0, 0, 0}, KnuthMorrisPratt.failureTable("abc", c));
    }

    @Test
    @DisplayName("the naive search's worst case is reachable, and it is quadratic")
    void naiveSearchHasAQuadraticWorstCase() {
        assertEquals(Growth.QUADRATIC, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(128, 5), (c, n) -> {
            String text = "a".repeat(n);
            String pattern = "a".repeat(n / 8) + "b";
            new NaiveSearch().findAll(text, pattern, c);
        })));
    }

    @Test
    @DisplayName("KMP stays linear on the text that makes the naive search quadratic")
    void kmpIsLinearOnTheAdversarialInput() {
        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(128, 5), (c, n) -> {
            String text = "a".repeat(n);
            String pattern = "a".repeat(n / 8) + "b";
            new KnuthMorrisPratt().findAll(text, pattern, c);
        })));
    }

    @Test
    @DisplayName("Boyer-Moore-Horspool reads less of the text than there is text")
    void horspoolIsSublinear() {
        Random random = new Random(5L);
        String text = randomText(random, 20000, 26);
        String pattern = "zqxjv";

        Counter horspool = new Counter();
        new BoyerMooreHorspool().findAll(text, pattern, horspool);
        Counter naive = new Counter();
        new NaiveSearch().findAll(text, pattern, naive);

        assertTrue(horspool.comparisons() < text.length(),
                "a five-character pattern should let it skip most of the text; it compared "
                        + horspool.comparisons() + " of " + text.length());
        assertTrue(horspool.comparisons() < naive.comparisons());
    }

    @Test
    @DisplayName("Rabin-Karp verifies its hash matches, so a collision costs time and not correctness")
    void rabinKarpVerifiesMatches() {
        Counter c = new Counter();
        Random random = new Random(13L);
        String text = randomText(random, 5000, 2);
        String pattern = randomText(random, 6, 2);
        assertEquals(reference(text, pattern), new RabinKarp().findAll(text, pattern, c),
                "hash equality is a filter, never the answer");
    }

    @Test
    @DisplayName("a trie finds words in time proportional to their length, not to the dictionary")
    void trieLookupDoesNotDependOnSize() {
        int[] sizes = GrowthFit.doubling(512, 5);
        assertEquals(Growth.CONSTANT, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            Trie trie = new Trie();
            Counter build = new Counter();
            for (int i = 0; i < n; i++) {
                trie.insert("word" + i, build);
            }
            trie.contains("word7", c);
        })), "the dictionary grew by a factor of sixteen and the lookup did not");
    }

    @Test
    @DisplayName("a trie stores, finds and rejects words")
    void trieStoresAndFinds() {
        Counter c = new Counter();
        Trie trie = new Trie();
        assertTrue(trie.insert("algorithm", c));
        assertFalse(trie.insert("algorithm", c), "a repeated word must report no change");
        trie.insert("algebra", c);
        trie.insert("alga", c);

        assertEquals(3, trie.size());
        assertTrue(trie.contains("algebra", c));
        assertFalse(trie.contains("alg", c), "a prefix of a word is not itself a word");
        assertTrue(trie.hasPrefix("alg", c));
        assertFalse(trie.hasPrefix("bat", c));
    }

    @Test
    @DisplayName("prefix queries are what a trie can do and a hash table cannot")
    void triePrefixQueries() {
        Counter c = new Counter();
        Trie trie = new Trie();
        for (String word : List.of("car", "card", "care", "careful", "cat", "dog")) {
            trie.insert(word, c);
        }
        assertEquals(4, trie.countWithPrefix("car", c));
        assertEquals(5, trie.countWithPrefix("ca", c));
        assertEquals(1, trie.countWithPrefix("d", c));
        assertEquals(0, trie.countWithPrefix("x", c));

        List<String> suggestions = new ArrayList<>(trie.withPrefix("car", c));
        java.util.Collections.sort(suggestions);
        assertEquals(List.of("car", "card", "care", "careful"), suggestions);
    }

    @Test
    @DisplayName("longest prefix match is the routing table's question")
    void trieLongestPrefixMatch() {
        Counter c = new Counter();
        Trie trie = new Trie();
        for (String word : List.of("10", "1010", "101011")) {
            trie.insert(word, c);
        }
        assertEquals("1010", trie.longestPrefixOf("101001", c), "the longest stored prefix, not the first");
        assertEquals("101011", trie.longestPrefixOf("1010110000", c));
        assertEquals("", trie.longestPrefixOf("0000", c));
    }

    private static void assertArrayEquals(int[] expected, int[] actual) {
        org.junit.jupiter.api.Assertions.assertArrayEquals(expected, actual);
    }

    /** {@code String.indexOf} in a loop — the definition every implementation is checked against. */
    private static List<Integer> reference(String text, String pattern) {
        List<Integer> hits = new ArrayList<>();
        if (pattern.isEmpty()) {
            return hits;
        }
        int at = text.indexOf(pattern);
        while (at >= 0) {
            hits.add(at);
            at = text.indexOf(pattern, at + 1);
        }
        return hits;
    }

    private static String randomText(Random random, int length, int alphabet) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append((char) ('a' + random.nextInt(alphabet)));
        }
        return sb.toString();
    }
}
