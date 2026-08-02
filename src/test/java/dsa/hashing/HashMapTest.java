package dsa.hashing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import dsa.complexity.GrowthFit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HashMapTest {

    static Stream<Arguments> maps() {
        return Stream.of(
                Arguments.of("chaining", (Supplier<IMap<String, Integer>>) SeparateChainingHashMap::new),
                Arguments.of("linear probing",
                        (Supplier<IMap<String, Integer>>) () ->
                                new OpenAddressingHashMap<>(OpenAddressingHashMap.Probe.LINEAR)),
                Arguments.of("quadratic probing",
                        (Supplier<IMap<String, Integer>>) () ->
                                new OpenAddressingHashMap<>(OpenAddressingHashMap.Probe.QUADRATIC)),
                Arguments.of("double hashing",
                        (Supplier<IMap<String, Integer>>) () ->
                                new OpenAddressingHashMap<>(OpenAddressingHashMap.Probe.DOUBLE_HASHING)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("maps")
    @DisplayName("stores and retrieves every key, across several resizes")
    void storesAndRetrieves(String name, Supplier<IMap<String, Integer>> factory) {
        Counter c = new Counter();
        IMap<String, Integer> map = factory.get();
        for (int i = 0; i < 1000; i++) {
            assertNull(map.put("key" + i, i, c), "a new key must report no previous value");
        }
        assertEquals(1000, map.size(c));
        for (int i = 0; i < 1000; i++) {
            assertEquals(i, map.get("key" + i, c), name + " lost key" + i);
            assertTrue(map.containsKey("key" + i, c));
        }
        assertNull(map.get("absent", c));
        assertFalse(map.containsKey("absent", c));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("maps")
    @DisplayName("a repeated key overwrites and returns what was there")
    void overwrites(String name, Supplier<IMap<String, Integer>> factory) {
        Counter c = new Counter();
        IMap<String, Integer> map = factory.get();
        assertNull(map.put("a", 1, c));
        assertEquals(1, map.put("a", 2, c));
        assertEquals(2, map.get("a", c));
        assertEquals(1, map.size(c), "overwriting must not grow the map");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("maps")
    @DisplayName("removal takes the key out and leaves its neighbours reachable")
    void removes(String name, Supplier<IMap<String, Integer>> factory) {
        Counter c = new Counter();
        IMap<String, Integer> map = factory.get();
        for (int i = 0; i < 200; i++) {
            map.put("key" + i, i, c);
        }
        for (int i = 0; i < 200; i += 2) {
            assertEquals(i, map.remove("key" + i, c));
        }
        assertEquals(100, map.size(c));
        for (int i = 0; i < 200; i++) {
            if (i % 2 == 0) {
                assertNull(map.get("key" + i, c), "key" + i + " should be gone");
            } else {
                assertEquals(i, map.get("key" + i, c), name + " made key" + i + " unreachable");
            }
        }
        assertNull(map.remove("absent", c));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("maps")
    @DisplayName("keys() lists exactly what was stored")
    void listsKeys(String name, Supplier<IMap<String, Integer>> factory) {
        Counter c = new Counter();
        IMap<String, Integer> map = factory.get();
        Set<String> expected = new HashSet<>();
        for (int i = 0; i < 300; i++) {
            map.put("key" + i, i, c);
            expected.add("key" + i);
        }
        assertEquals(expected, new HashSet<>(map.keys(c)));
        assertEquals(300, map.keys(c).size(), "no key may appear twice");
    }

    /**
     * The three schemes whose per-operation cost stays constant on the keys used below.
     *
     * <p>Linear probing is deliberately absent, and not because it is broken: with keys like
     * {@code "key0".."key8191"}, whose hashes are nearly consecutive, it clusters so badly
     * that its measured total is neither constant per operation nor even monotonic in
     * {@code n}. That is the failure the class comment predicts, so it gets its own test
     * rather than a suppression.
     */
    static Stream<Arguments> mapsThatStayConstantPerOperation() {
        return maps().filter(a -> !"linear probing".equals(a.get()[0]));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mapsThatStayConstantPerOperation")
    @DisplayName("n insertions and n lookups cost O(n) in total")
    void bulkWorkIsLinear(String name, Supplier<IMap<String, Integer>> factory) {
        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(512, 5), (c, n) -> {
            IMap<String, Integer> map = factory.get();
            for (int i = 0; i < n; i++) {
                map.put("key" + i, i, c);
            }
            for (int i = 0; i < n; i++) {
                map.get("key" + i, c);
            }
        })), name + " should be amortised constant per operation");
    }

    /** Every instance hashes to the same bucket. The input a hash table is entitled to fear. */
    private record Adversarial(int id) {
        @Override
        public int hashCode() {
            return 0;
        }
    }

    @Test
    @DisplayName("with every key colliding, chaining degrades to a linear scan — and still answers")
    void collidingKeysDegradeButStayCorrect() {
        Counter c = new Counter();
        SeparateChainingHashMap<Adversarial, Integer> map = new SeparateChainingHashMap<>();
        for (int i = 0; i < 500; i++) {
            map.put(new Adversarial(i), i, c);
        }
        for (int i = 0; i < 500; i++) {
            assertEquals(i, map.get(new Adversarial(i), c), "correctness must survive the worst case");
        }

        assertEquals(Growth.QUADRATIC, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(64, 5), (c2, n) -> {
            SeparateChainingHashMap<Adversarial, Integer> victim = new SeparateChainingHashMap<>();
            for (int i = 0; i < n; i++) {
                victim.put(new Adversarial(i), i, c2);
            }
        })), "n insertions into one chain must cost O(n^2)");
    }

    @Test
    @DisplayName("sequential integer keys spread despite hashing to themselves")
    void spreadsPoorLowBits() {
        Counter c = new Counter();
        SeparateChainingHashMap<Integer, Integer> map = new SeparateChainingHashMap<>();
        // Integer.hashCode is the value itself, so consecutive keys differ only in their low
        // bits — the case masking handles perfectly and a worse index function would not.
        for (int i = 0; i < 2000; i++) {
            map.put(i, i, c);
        }
        for (int i = 0; i < 2000; i++) {
            assertEquals(i, map.get(i, c));
        }
        assertTrue(map.loadFactor() <= SeparateChainingHashMap.DEFAULT_MAX_LOAD,
                "the table must rehash before the load factor limit");
    }

    @Test
    @DisplayName("deleting from the middle of a probe run does not orphan the entries after it")
    void tombstonesKeepLaterEntriesReachable() {
        Counter c = new Counter();
        OpenAddressingHashMap<Adversarial, Integer> map =
                new OpenAddressingHashMap<>(OpenAddressingHashMap.Probe.LINEAR, 64, 0.5);
        List<Adversarial> keys = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            Adversarial key = new Adversarial(i);
            keys.add(key);
            map.put(key, i, c);
        }
        // Every key shares a slot, so they occupy one contiguous run. Removing the middle of
        // it is exactly the case a naive "set the slot to null" delete gets wrong.
        assertEquals(3, map.remove(keys.get(3), c));
        for (int i = 0; i < 8; i++) {
            if (i == 3) {
                assertNull(map.get(keys.get(i), c));
            } else {
                assertEquals(i, map.get(keys.get(i), c), "entry " + i + " was orphaned by the delete");
            }
        }
    }

    @Test
    @DisplayName("a tombstone is reused rather than leaked")
    void tombstonesAreReused() {
        Counter c = new Counter();
        OpenAddressingHashMap<String, Integer> map =
                new OpenAddressingHashMap<>(OpenAddressingHashMap.Probe.LINEAR, 16, 0.5);
        for (int round = 0; round < 1000; round++) {
            map.put("only", round, c);
            map.remove("only", c);
        }
        assertEquals(0, map.size(c));
        assertTrue(map.capacity() <= 64,
                "churning one key must not grow the table forever; capacity was " + map.capacity());
    }

    @Test
    @DisplayName("open addressing stays under its load limit")
    void respectsLoadLimit() {
        Counter c = new Counter();
        OpenAddressingHashMap<String, Integer> map =
                new OpenAddressingHashMap<>(OpenAddressingHashMap.Probe.QUADRATIC, 16, 0.5);
        for (int i = 0; i < 500; i++) {
            map.put("key" + i, i, c);
            assertTrue(map.occupancy() <= 0.5 + 1e-9,
                    "occupancy " + map.occupancy() + " exceeded the limit after " + i + " puts");
        }
    }

    @Test
    @DisplayName("at high load, linear probing costs about twice what double hashing does")
    void linearProbingClusters() {
        long linear = probesForDenseTable(OpenAddressingHashMap.Probe.LINEAR);
        long quadratic = probesForDenseTable(OpenAddressingHashMap.Probe.QUADRATIC);
        long doubleHashing = probesForDenseTable(OpenAddressingHashMap.Probe.DOUBLE_HASHING);

        assertTrue(linear > doubleHashing * 1.5,
                "primary clustering should cost linear probing (" + linear
                        + ") far more than double hashing (" + doubleHashing + ")");
        assertTrue(quadratic > doubleHashing,
                "secondary clustering should still cost quadratic probing (" + quadratic
                        + ") more than double hashing (" + doubleHashing + ")");
        assertTrue(quadratic < linear,
                "breaking up primary clusters should help: quadratic " + quadratic + " vs linear " + linear);
    }

    @Test
    @DisplayName("with nearly consecutive hashes, linear probing degrades by an order")
    void linearProbingDegradesOnDenseKeys() {
        long linear = bulkCost(OpenAddressingHashMap.Probe.LINEAR, 8192);
        long doubleHashing = bulkCost(OpenAddressingHashMap.Probe.DOUBLE_HASHING, 8192);
        assertTrue(linear > doubleHashing * 3,
                "keys whose hashes are consecutive are linear probing's worst case; it cost "
                        + linear + " against " + doubleHashing);
    }

    /** Well-spread random keys at a load factor of 0.9 — the honest clustering comparison. */
    private static long probesForDenseTable(OpenAddressingHashMap.Probe probe) {
        java.util.Random random = new java.util.Random(5L);
        Counter build = new Counter();
        OpenAddressingHashMap<Integer, Integer> map = new OpenAddressingHashMap<>(probe, 4096, 0.9);
        int[] keys = new int[3600];
        for (int i = 0; i < keys.length; i++) {
            keys[i] = random.nextInt();
            map.put(keys[i], i, build);
        }
        Counter lookups = new Counter();
        for (int key : keys) {
            map.get(key, lookups);
        }
        return lookups.probes();
    }

    private static long bulkCost(OpenAddressingHashMap.Probe probe, int n) {
        Counter c = new Counter();
        OpenAddressingHashMap<String, Integer> map = new OpenAddressingHashMap<>(probe);
        for (int i = 0; i < n; i++) {
            map.put("key" + i, i, c);
        }
        for (int i = 0; i < n; i++) {
            map.get("key" + i, c);
        }
        return c.total();
    }
}
