package dev.rentaltracker.transport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PaginationTest {
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final List<String> opened = new ArrayList<>();

    private static List<String> items(int count) {
        return IntStream.rangeClosed(1, count).mapToObj(i -> "item" + i).toList();
    }

    private String browse(List<String> items, String input) {
        return browse(items, input, item -> { opened.add(item); return false; });
    }

    private String browse(List<String> items, String input, Predicate<String> detail) {
        return browse(new BufferedReader(new StringReader(input)), () -> items, detail);
    }

    private String browse(BufferedReader in, java.util.function.Supplier<List<String>> items,
                          Predicate<String> detail) {
        new Pagination(in, new PrintStream(output, true, StandardCharsets.UTF_8))
                .browse("Items", items, s -> s, detail);
        return output.toString(StandardCharsets.UTF_8);
    }

    // --- page() and pageCount() boundaries: 0, 1, 5, 6, 10, 11 entries ---

    @ParameterizedTest
    @CsvSource({"0,0", "1,1", "5,1", "6,2", "10,2", "11,3"})
    void pageCountRoundsUp(int size, int expectedPages) {
        assertEquals(expectedPages, Pagination.pageCount(size));
    }

    @ParameterizedTest
    @CsvSource({"0,0,0", "1,0,1", "5,0,5", "6,0,5", "6,1,1", "10,1,5", "11,2,1"})
    void pageHoldsAtMostFiveEntries(int size, int pageIndex, int expectedSize) {
        assertEquals(expectedSize, Pagination.page(items(size), pageIndex).size());
    }

    @Test
    void secondPageStartsAtSixthEntry() {
        assertEquals(List.of("item6", "item7"), Pagination.page(items(7), 1));
    }

    @ParameterizedTest
    @CsvSource({"0,-1", "0,1", "5,1", "6,2", "6,-1"})
    void missingPageIsRejected(int size, int pageIndex) {
        assertThrows(IllegalArgumentException.class, () -> Pagination.page(items(size), pageIndex));
    }

    // --- interactive list ---

    @Test
    void emptyListShowsMessageAndReturns() {
        String text = browse(List.of(), "");
        assertTrue(text.contains("Nothing to show here yet."));
        assertFalse(text.contains("Choose:"));
    }

    @Test
    void singlePageHasNoNextOrPrevious() {
        String text = browse(items(5), "b\n");
        assertTrue(text.contains("5) item5"));
        assertTrue(text.contains("Page 1 of 1"));
        assertFalse(text.contains("Next page"));
        assertFalse(text.contains("Previous page"));
    }

    @Test
    void firstPageHasNextButNoPrevious() {
        String text = browse(items(6), "b\n");
        assertTrue(text.contains("n) Next page"));
        assertFalse(text.contains("Previous page"));
        assertFalse(text.contains("item6"));
    }

    @Test
    void lastPageHasPreviousButNoNext() {
        String text = browse(items(6), "n\nb\n");
        String lastPage = text.substring(text.lastIndexOf("=== Items ==="));
        assertTrue(lastPage.contains("6) item6"));
        assertTrue(lastPage.contains("Page 2 of 2"));
        assertTrue(lastPage.contains("p) Previous page"));
        assertFalse(lastPage.contains("Next page"));
    }

    @Test
    void previousGoesBackOnePage() {
        String text = browse(items(11), "n\nn\np\nb\n");
        String lastPage = text.substring(text.lastIndexOf("=== Items ==="));
        assertTrue(lastPage.contains("Page 2 of 3"));
    }

    @Test
    void nextOnLastPageAndPreviousOnFirstPageAreRejected() {
        String text = browse(items(3), "n\np\nb\n");
        assertEquals(2, text.split("Invalid choice", -1).length - 1);
    }

    @Test
    void numberOpensCorrectEntryOnLaterPage() {
        browse(items(11), "n\n7\nb\n");
        assertEquals(List.of("item7"), opened);
    }

    @Test
    void numberFromAnotherPageIsRejected() {
        String text = browse(items(11), "n\n1\n11\nb\n");
        assertTrue(opened.isEmpty());
        assertTrue(text.contains("Invalid choice. Enter a number from 6 to 10, p, n or b."));
    }

    @Test
    void textBlankAndZeroAreRejected() {
        String text = browse(items(2), "abc\n\n0\nb\n");
        assertEquals(3, text.split("Invalid choice", -1).length - 1);
        assertTrue(opened.isEmpty());
    }

    @Test
    void backFromDetailReturnsToSamePage() {
        String text = browse(items(11), "n\n8\nb\n");
        String afterDetail = text.substring(text.lastIndexOf("=== Items ==="));
        assertTrue(afterDetail.contains("Page 2 of 3"));
    }

    @Test
    void detailCanGoStraightToMainMenu() {
        String text = browse(items(3), "2\n", item -> { opened.add(item); return true; });
        assertEquals(List.of("item2"), opened);
        assertEquals(1, text.split("=== Items ===", -1).length - 1);
    }

    @Test
    void listIsReloadedAndPageClampedWhenEntriesDisappear() {
        List<String> live = new ArrayList<>(items(6));
        String text = browse(new BufferedReader(new StringReader("n\n6\nb\n")), () -> live,
                item -> live.remove(item) && false);
        String afterDetail = text.substring(text.lastIndexOf("=== Items ==="));
        assertTrue(afterDetail.contains("Page 1 of 1"));
        assertFalse(afterDetail.contains("item6"));
    }

    @Test
    void choicesIgnoreCaseAndSpaces() {
        String text = browse(items(6), " N \n B \n");
        assertTrue(text.contains("Page 2 of 2"));
    }

    @Test
    void endOfInputReturns() {
        browse(items(3), "");
        assertTrue(opened.isEmpty());
    }

    @Test
    void readErrorReturns() {
        Reader broken = new Reader() {
            @Override public int read(char[] buf, int off, int len) throws IOException {
                throw new IOException("closed");
            }
            @Override public void close() {}
        };
        browse(new BufferedReader(broken), () -> items(3), item -> false);
        assertTrue(opened.isEmpty());
    }
}
