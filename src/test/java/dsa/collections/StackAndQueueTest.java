package dsa.collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import dsa.complexity.GrowthFit;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StackAndQueueTest {

    @Test
    @DisplayName("a stack returns elements in reverse order of arrival")
    void stackIsLastInFirstOut() {
        Counter c = new Counter();
        CountedStack<String> stack = new CountedStack<>();
        stack.push("a", c);
        stack.push("b", c);
        stack.push("c", c);
        assertEquals("c", stack.peek(c));
        assertEquals("c", stack.pop(c));
        assertEquals("b", stack.pop(c));
        assertEquals("a", stack.pop(c));
        assertTrue(stack.isEmpty(c));
    }

    @Test
    @DisplayName("popping an empty stack throws instead of returning null")
    void stackRefusesToPopEmpty() {
        Counter c = new Counter();
        CountedStack<String> stack = new CountedStack<>();
        assertThrows(NoSuchElementException.class, () -> stack.pop(c));
        assertThrows(NoSuchElementException.class, () -> stack.peek(c));
    }

    @Test
    @DisplayName("a queue returns elements in order of arrival")
    void queueIsFirstInFirstOut() {
        Counter c = new Counter();
        CountedQueue<String> queue = new CountedQueue<>();
        queue.enqueue("a", c);
        queue.enqueue("b", c);
        queue.enqueue("c", c);
        assertEquals("a", queue.peek(c));
        assertEquals("a", queue.dequeue(c));
        assertEquals("b", queue.dequeue(c));
        assertEquals("c", queue.dequeue(c));
        assertTrue(queue.isEmpty(c));
    }

    @Test
    @DisplayName("the ring wraps: interleaved traffic never shifts the buffer")
    void queueWrapsWithoutShifting() {
        Counter c = new Counter();
        CountedQueue<Integer> queue = new CountedQueue<>(4);
        for (int round = 0; round < 100; round++) {
            queue.enqueue(round, c);
            assertEquals(round, queue.dequeue(c));
        }
        assertEquals(4, queue.capacity(), "a queue that never holds more than one element must not grow");
    }

    @Test
    @DisplayName("n enqueues followed by n dequeues cost O(n), not O(n^2)")
    void queueOperationsAreAmortisedConstant() {
        int[] sizes = GrowthFit.doubling(256, 5);
        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            CountedQueue<Integer> queue = new CountedQueue<>();
            for (int i = 0; i < n; i++) {
                queue.enqueue(i, c);
            }
            for (int i = 0; i < n; i++) {
                queue.dequeue(c);
            }
        })), "a queue built on remove(0) of an array list would come out quadratic here");
    }

    @Test
    @DisplayName("the queue keeps its order across a growth")
    void queueSurvivesGrowth() {
        Counter c = new Counter();
        CountedQueue<Integer> queue = new CountedQueue<>(2);
        for (int i = 0; i < 33; i++) {
            queue.enqueue(i, c);
        }
        for (int i = 0; i < 33; i++) {
            assertEquals(i, queue.dequeue(c));
        }
    }

    @Test
    @DisplayName("a queue that has wrapped still unwraps correctly when it grows")
    void queueGrowsWhileWrapped() {
        Counter c = new Counter();
        CountedQueue<Integer> queue = new CountedQueue<>(4);
        queue.enqueue(0, c);
        queue.enqueue(1, c);
        queue.dequeue(c);
        queue.dequeue(c);
        for (int i = 0; i < 6; i++) {
            queue.enqueue(i, c);
        }
        for (int i = 0; i < 6; i++) {
            assertEquals(i, queue.dequeue(c));
        }
    }

    @Test
    @DisplayName("pushing costs one move except when the array doubles")
    void pushCostIsConstantExceptOnGrowth() {
        CountedStack<Integer> stack = new CountedStack<>();
        long growthCosts = 0;
        for (int i = 0; i < 64; i++) {
            if (stack.pushCost(i) > 1) {
                growthCosts++;
            }
        }
        assertTrue(growthCosts <= 4,
                "64 pushes from capacity 8 should grow three times, saw " + growthCosts);
    }
}
