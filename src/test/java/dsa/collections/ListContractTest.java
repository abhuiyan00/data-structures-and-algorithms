package dsa.collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import dsa.complexity.GrowthFit;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * One contract, three implementations, and then the measurement that tells them apart.
 *
 * <p>The behavioural tests run against every implementation, because a list that indexes
 * quickly and answers incorrectly is not a faster list. Only after they pass does the growth
 * test assert the difference that actually justifies having three.
 */
class ListContractTest {

    static Stream<Arguments> implementations() {
        return Stream.of(
                Arguments.of("array", (Supplier<IList<Integer>>) CountedArrayList::new),
                Arguments.of("one-way linked", (Supplier<IList<Integer>>) OneWayLinkedListWithHead::new),
                Arguments.of("two-way cycled", (Supplier<IList<Integer>>) TwoWayCycledListWithSentinel::new));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("implementations")
    @DisplayName("appends preserve order and size")
    void appendsInOrder(String name, Supplier<IList<Integer>> factory) {
        Counter c = new Counter();
        IList<Integer> list = factory.get();
        assertTrue(list.isEmpty(c));
        for (int i = 0; i < 50; i++) {
            list.add(i, c);
        }
        assertEquals(50, list.size(c));
        assertFalse(list.isEmpty(c));
        for (int i = 0; i < 50; i++) {
            assertEquals(i, list.get(i, c));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("implementations")
    @DisplayName("insertion at the head, the middle and the tail all land where asked")
    void insertsAtEveryPosition(String name, Supplier<IList<Integer>> factory) {
        Counter c = new Counter();
        IList<Integer> list = factory.get();
        list.add(1, c);
        list.add(3, c);
        list.insert(0, 0, c);
        list.insert(2, 2, c);
        list.insert(4, 4, c);
        assertEquals(List.of(0, 1, 2, 3, 4), drain(list));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("implementations")
    @DisplayName("removal returns the element and closes the gap")
    void removes(String name, Supplier<IList<Integer>> factory) {
        Counter c = new Counter();
        IList<Integer> list = factory.get();
        for (int i = 0; i < 5; i++) {
            list.add(i, c);
        }
        assertEquals(0, list.remove(0, c));
        assertEquals(4, list.remove(3, c));
        assertEquals(2, list.remove(1, c));
        assertEquals(List.of(1, 3), drain(list));
        assertEquals(2, list.size(c));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("implementations")
    @DisplayName("emptying by repeated head removal leaves a usable list")
    void emptiesFromTheHead(String name, Supplier<IList<Integer>> factory) {
        Counter c = new Counter();
        IList<Integer> list = factory.get();
        for (int i = 0; i < 20; i++) {
            list.add(i, c);
        }
        for (int i = 0; i < 20; i++) {
            assertEquals(i, list.remove(0, c));
        }
        assertTrue(list.isEmpty(c));
        list.add(99, c);
        assertEquals(99, list.get(0, c));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("implementations")
    @DisplayName("indexOf and contains agree, and report -1 for what is absent")
    void findsElements(String name, Supplier<IList<Integer>> factory) {
        Counter c = new Counter();
        IList<Integer> list = factory.get();
        for (int i = 10; i < 20; i++) {
            list.add(i, c);
        }
        assertEquals(0, list.indexOf(10, c));
        assertEquals(9, list.indexOf(19, c));
        assertEquals(-1, list.indexOf(99, c));
        assertTrue(list.contains(15, c));
        assertFalse(list.contains(99, c));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("implementations")
    @DisplayName("out-of-range indices throw rather than corrupt")
    void rejectsBadIndices(String name, Supplier<IList<Integer>> factory) {
        Counter c = new Counter();
        IList<Integer> list = factory.get();
        list.add(1, c);
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1, c));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1, c));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(1, c));
        assertThrows(IndexOutOfBoundsException.class, () -> list.insert(2, 5, c));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("implementations")
    @DisplayName("set replaces in place and returns what was there")
    void setsInPlace(String name, Supplier<IList<Integer>> factory) {
        Counter c = new Counter();
        IList<Integer> list = factory.get();
        list.add(1, c);
        list.add(2, c);
        assertEquals(2, list.set(1, 20, c));
        assertEquals(List.of(1, 20), drain(list));
    }

    @Test
    @DisplayName("array indexing is constant, linked indexing is linear — the claim, measured")
    void indexingCostsDiffer() {
        int[] sizes = GrowthFit.doubling(256, 5);

        assertEquals(Growth.CONSTANT, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            IList<Integer> list = filled(new CountedArrayList<>(), n);
            list.get(n - 1, c);
        })), "array list indexing must not depend on n");

        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            IList<Integer> list = filled(new OneWayLinkedListWithHead<>(), n);
            list.get(n - 1, c);
        })), "linked list indexing must walk");
    }

    @Test
    @DisplayName("appending n elements to the array list is linear in total — the doubling argument")
    void appendIsAmortisedConstant() {
        int[] sizes = GrowthFit.doubling(256, 5);
        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            CountedArrayList<Integer> list = new CountedArrayList<>();
            for (int i = 0; i < n; i++) {
                list.add(i, c);
            }
        })), "n appends cost O(n) moves in total, not O(n^2)");
    }

    @Test
    @DisplayName("capacity doubles rather than growing by a constant")
    void capacityDoubles() {
        Counter c = new Counter();
        CountedArrayList<Integer> list = new CountedArrayList<>(4);
        assertEquals(4, list.capacity());
        for (int i = 0; i < 5; i++) {
            list.add(i, c);
        }
        assertEquals(8, list.capacity());
        for (int i = 5; i < 9; i++) {
            list.add(i, c);
        }
        assertEquals(16, list.capacity());
    }

    @Test
    @DisplayName("the sentinel list walks from the nearer end")
    void sentinelWalksFromTheNearerEnd() {
        Counter atFront = new Counter();
        Counter atBack = new Counter();
        TwoWayCycledListWithSentinel<Integer> list = filled(new TwoWayCycledListWithSentinel<>(), 1000);
        list.get(999, atBack);
        list.get(0, atFront);
        assertTrue(atBack.total() < 5, "reaching the last element must not walk the whole list: " + atBack);
        assertTrue(atFront.total() < 5, "reaching the first element must not walk the whole list: " + atFront);
    }

    @Test
    @DisplayName("the sentinel list adds and removes at both ends in constant time")
    void sentinelEndsAreConstant() {
        int[] sizes = GrowthFit.doubling(256, 5);
        assertEquals(Growth.CONSTANT, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            TwoWayCycledListWithSentinel<Integer> list = filled(new TwoWayCycledListWithSentinel<>(), n);
            list.addFirst(-1, c);
            list.removeFirst(c);
            list.addLast(-2, c);
            list.removeLast(c);
        })));
    }

    private static <L extends IList<Integer>> L filled(L list, int n) {
        Counter ignored = new Counter();
        for (int i = 0; i < n; i++) {
            list.add(i, ignored);
        }
        return list;
    }

    private static List<Integer> drain(IList<Integer> list) {
        List<Integer> out = new ArrayList<>();
        for (Integer value : list) {
            out.add(value);
        }
        return out;
    }
}
