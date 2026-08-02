package dsa.sorting;

import java.util.List;

/**
 * The registry the parameterised tests iterate over.
 *
 * <p>Adding a sorter here subjects it to every general test in the suite at once — sorts
 * correctly, is stable or is documented not to be, produces the declared growth. That is
 * the intended way to add one: write the class, add it to this list, and let the shared
 * tests decide whether the claim in its javadoc survives contact with a measurement.
 */
public final class Sorters {

    private Sorters() {
    }

    /** Every comparison sort in the library. */
    public static List<Sorter> all() {
        return List.of(
                new InsertionSort(),
                new SelectionSort(),
                new BubbleSort(),
                new ShellSort(),
                new MergeSort(),
                new HeapSort(),
                new QuickSort(QuickSort.Pivot.LAST),
                new QuickSort(QuickSort.Pivot.MEDIAN_OF_THREE));
    }

    /**
     * The sorts that preserve the relative order of equal keys.
     *
     * <p>Selection sort is absent because its long-range swap can jump an element over an
     * equal one; quicksort is absent for the same reason at the partition boundary; shell
     * sort is absent because its {@code h}-gapped passes move elements past equals they
     * never compare against. Heap sort is absent because the sift-down swap is arbitrary
     * among equals. None of these is a defect — each is the price of the property that
     * makes the sort worth having — but a caller who needs stability needs to know.
     */
    public static List<Sorter> stable() {
        return List.of(new InsertionSort(), new BubbleSort(), new MergeSort());
    }

    /** The sorts whose worst case is still linearithmic. */
    public static List<Sorter> worstCaseLinearithmic() {
        return List.of(new MergeSort(), new HeapSort());
    }
}
