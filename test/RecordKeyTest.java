import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for RecordKey normalization, validation, equality and hashing.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class RecordKeyTest
{
    @Test
    public void normalizesPrefixAndKeepsEqualityAndHashCodeConsistent()
    {
        RecordKey stored = new RecordKey("BUG", 101);
        RecordKey typed = new RecordKey("  bug ", 101);

        assertEquals("BUG", typed.prefix());
        assertEquals(stored, typed);
        assertEquals(stored.hashCode(), typed.hashCode());
    }

    @Test
    public void rejectsInvalidKeys()
    {
        assertThrows(NullPointerException.class, () -> new RecordKey(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new RecordKey("   ", 1));
        assertThrows(IllegalArgumentException.class, () -> new RecordKey("BUG", 0));
        assertThrows(IllegalArgumentException.class, () -> new RecordKey("BUG", -5));
    }
}
