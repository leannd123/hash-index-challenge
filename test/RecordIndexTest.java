import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for RecordIndex: add, lookup, duplicates, update, removal, ordering
 * and collision-sensitive keys.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class RecordIndexTest
{
    private RecordIndex index;

    @BeforeEach
    public void setUp()
    {
        index = new RecordIndex();
    }

    private static IndexedRecord ticket(String prefix, int number, String name)
    {
        return new IndexedRecord(new RecordKey(prefix, number), "Bug", name,
                                 5.0, Set.of("java"));
    }

    @Test
    public void addedRecordIsFoundByEqualKey()
    {
        assertTrue(index.isEmpty());
        assertTrue(index.add(ticket("BUG", 101, "Login fails")));

        Optional<IndexedRecord> found = index.find(new RecordKey("bug", 101));

        assertTrue(found.isPresent());
        assertEquals("Login fails", found.get().name());
        assertEquals(1, index.size());
    }

    @Test
    public void duplicateKeyIsRejectedAndOriginalKept()
    {
        index.add(ticket("BUG", 101, "Original"));

        assertFalse(index.add(ticket("bug", 101, "Duplicate")));

        assertEquals(1, index.size());
        assertEquals("Original", index.find(new RecordKey("BUG", 101)).get().name());
    }

    @Test
    public void missingKeyIsHandledWithoutException()
    {
        RecordKey missing = new RecordKey("BUG", 999);

        assertTrue(index.find(missing).isEmpty());
        assertFalse(index.contains(missing));
        assertFalse(index.remove(missing));
        assertFalse(index.update(ticket("BUG", 999, "Nothing to replace")));
        assertEquals(0, index.size());
    }

    @Test
    public void updateReplacesDataKeepsSizeAndPosition()
    {
        index.add(ticket("FEAT", 2, "First"));
        index.add(ticket("BUG", 1, "Second"));

        assertTrue(index.update(ticket("FEAT", 2, "First updated")));

        assertEquals(2, index.size());
        assertEquals("First updated", index.find(new RecordKey("FEAT", 2)).get().name());
        assertEquals("First updated", index.recordsInInsertionOrder().get(0).name());
    }

    @Test
    public void removeDeletesRecordFromEveryView()
    {
        index.add(ticket("BUG", 1, "A"));
        index.add(ticket("BUG", 2, "B"));

        assertTrue(index.remove(new RecordKey("BUG", 1)));

        assertEquals(1, index.size());
        assertTrue(index.find(new RecordKey("BUG", 1)).isEmpty());
        assertEquals(1, index.recordsInInsertionOrder().size());
        assertEquals(1, index.recordsInKeyOrder().size());
        assertFalse(index.remove(new RecordKey("BUG", 1)));
    }

    @Test
    public void insertionOrderAndSortedKeyOrderAreDifferentGuarantees()
    {
        index.add(ticket("FEAT", 2, "third by key"));
        index.add(ticket("BUG", 10, "second by key"));
        index.add(ticket("BUG", 2, "first by key"));

        List<String> insertion = index.recordsInInsertionOrder().stream()
            .map(r -> r.key().toString()).toList();
        List<String> sorted = index.recordsInKeyOrder().stream()
            .map(r -> r.key().toString()).toList();

        assertEquals(List.of("FEAT 2", "BUG 10", "BUG 2"), insertion);
        assertEquals(List.of("BUG 2", "BUG 10", "FEAT 2"), sorted);
    }

    @Test
    public void unequalKeysWithSameHashCodeRemainSeparatelyRetrievable()
    {
        // "AO" and "B0" (B-zero) are different prefixes with the same String hash code.
        RecordKey first = new RecordKey("AO", 7);
        RecordKey second = new RecordKey("B0", 7);

        assertNotEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        index.add(ticket("AO", 7, "first value"));
        index.add(ticket("B0", 7, "second value"));

        assertEquals(2, index.size());
        assertEquals("first value", index.find(first).get().name());
        assertEquals("second value", index.find(second).get().name());
    }
}
