import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for IndexedRecord validation and defensive copying.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class IndexedRecordTest
{
    @Test
    public void rejectsInvalidDataAndCopiesTags()
    {
        RecordKey key = new RecordKey("BUG", 1);

        assertThrows(IllegalArgumentException.class,
            () -> new IndexedRecord(key, " ", "Name", 5.0, Set.of()));
        assertThrows(IllegalArgumentException.class,
            () -> new IndexedRecord(key, "Bug", " ", 5.0, Set.of()));
        assertThrows(IllegalArgumentException.class,
            () -> new IndexedRecord(key, "Bug", "Name", 10.5, Set.of()));
        assertThrows(IllegalArgumentException.class,
            () -> new IndexedRecord(key, "Bug", "Name", 5.0, Set.of(" ")));

        Set<String> original = new HashSet<>();
        original.add(" UI ");
        IndexedRecord record = new IndexedRecord(key, "Bug", "Name", 5.0, original);
        original.add("changed later");

        assertEquals(Set.of("ui"), record.tags());
        assertThrows(UnsupportedOperationException.class,
            () -> record.tags().add("x"));
    }
}
