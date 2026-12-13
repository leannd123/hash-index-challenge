import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CollectionAnalyzer: frequencies, unique tags, tag comparison
 * and summary statistics.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class CollectionAnalyzerTest
{
    private RecordIndex index;
    private CollectionAnalyzer analyzer;

    @BeforeEach
    public void setUp()
    {
        index = new RecordIndex();
        add("BUG", 1, "Bug", 9.0, "java", "ui");
        add("BUG", 2, "Bug", 3.0, "java");
        add("DOC", 1, "Documentation", 6.0, "docs", "java");
        analyzer = new CollectionAnalyzer(index);
    }

    private void add(String prefix, int number, String category,
                     double score, String... tags)
    {
        index.add(new IndexedRecord(new RecordKey(prefix, number), category,
                                    "Ticket " + prefix + number, score,
                                    Set.of(tags)));
    }

    @Test
    public void countsCategoriesTagsAndUniqueTagsCorrectly()
    {
        assertEquals(Map.of("Bug", 2, "Documentation", 1), analyzer.categoryCounts());
        assertEquals(Map.of("java", 3, "ui", 1, "docs", 1), analyzer.tagCounts());
        assertEquals(Set.of("java", "ui", "docs"), analyzer.uniqueTags());
    }

    @Test
    public void tagComparisonGivesCorrectSetsAndRespectsOperandOrder()
    {
        CollectionAnalyzer.TagComparison result = analyzer.compareTags(
            new RecordKey("BUG", 1), new RecordKey("DOC", 1));

        assertEquals(Set.of("java", "ui", "docs"), result.union());
        assertEquals(Set.of("java"), result.intersection());
        assertEquals(Set.of("ui"), result.onlyFirst());
        assertEquals(Set.of("docs"), result.onlySecond());
        assertEquals(Set.of("ui", "docs"), result.symmetricDifference());

        CollectionAnalyzer.TagComparison reversed = analyzer.compareTags(
            new RecordKey("DOC", 1), new RecordKey("BUG", 1));

        assertEquals(Set.of("docs"), reversed.onlyFirst());
        assertEquals(Set.of("ui"), reversed.onlySecond());

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.compareTags(new RecordKey("BUG", 1), new RecordKey("BUG", 99)));
    }

    @Test
    public void summaryStatisticsAreCorrectAndUpdateAfterRemoval()
    {
        assertEquals("Bug", analyzer.mostFrequentCategory().get());
        assertEquals("java", analyzer.mostFrequentTag().get());
        assertEquals(6.0, analyzer.averageScore().getAsDouble(), 0.0001);
        assertEquals("BUG 1", analyzer.highestScore().get().key().toString());
        assertEquals("BUG 2", analyzer.lowestScore().get().key().toString());

        index.remove(new RecordKey("BUG", 1));

        assertEquals(4.5, analyzer.averageScore().getAsDouble(), 0.0001);
        assertEquals(Set.of("java", "docs"), analyzer.uniqueTags());

        assertTrue(new CollectionAnalyzer(new RecordIndex()).averageScore().isEmpty());
    }
}
