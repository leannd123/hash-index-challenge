import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * Stores tickets and finds them by key.
 *
 * A HashMap is the primary index: it gives expected constant-time lookup by
 * key. Two key-only sets are kept in step with it so reports have a
 * guaranteed order: a LinkedHashSet remembers the order tickets were added,
 * and a TreeSet keeps the keys sorted. Every add and remove updates all
 * three structures, so they always hold the same keys.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class RecordIndex
{
    private final Map<RecordKey, IndexedRecord> recordsByKey = new HashMap<>();
    private final Set<RecordKey> insertionOrder = new LinkedHashSet<>();
    private final Set<RecordKey> sortedKeys = new TreeSet<>();

    /**
     * Adds a ticket if its key is not already used. An existing ticket is
     * never overwritten by this method; use update to replace one.
     *
     * @param record the ticket to add; must not be null
     * @return true if the ticket was added, false if the key already exists
     * @throws NullPointerException if record is null
     */
    public boolean add(IndexedRecord record)
    {
        Objects.requireNonNull(record, "record must not be null");

        RecordKey key = record.key();

        if (recordsByKey.containsKey(key))
        {
            return false;
        }

        recordsByKey.put(key, record);
        insertionOrder.add(key);
        sortedKeys.add(key);

        return true;
    }

    /**
     * Finds a ticket by key.
     *
     * @param key the key to look up; must not be null
     * @return the ticket, or an empty Optional if the key is missing
     * @throws NullPointerException if key is null
     */
    public Optional<IndexedRecord> find(RecordKey key)
    {
        Objects.requireNonNull(key, "key must not be null");

        return Optional.ofNullable(recordsByKey.get(key));
    }

    /**
     * Tests whether a key is present.
     *
     * @param key the key to test; must not be null
     * @return true if a ticket with this key exists
     * @throws NullPointerException if key is null
     */
    public boolean contains(RecordKey key)
    {
        Objects.requireNonNull(key, "key must not be null");

        return recordsByKey.containsKey(key);
    }

    /**
     * Replaces the data of an existing ticket. The key cannot change because
     * the replacement is stored under its own key, and the ticket keeps its
     * original position in the insertion-order report.
     *
     * @param replacement the new ticket data; must not be null
     * @return true if a ticket with this key existed and was replaced,
     *         false if the key is missing (nothing is added)
     * @throws NullPointerException if replacement is null
     */
    public boolean update(IndexedRecord replacement)
    {
        Objects.requireNonNull(replacement, "replacement must not be null");

        if (!recordsByKey.containsKey(replacement.key()))
        {
            return false;
        }

        recordsByKey.put(replacement.key(), replacement);

        return true;
    }

    /**
     * Removes a ticket by key.
     *
     * @param key the key to remove; must not be null
     * @return true if a ticket was removed, false if the key was missing
     * @throws NullPointerException if key is null
     */
    public boolean remove(RecordKey key)
    {
        Objects.requireNonNull(key, "key must not be null");

        if (recordsByKey.remove(key) == null)
        {
            return false;
        }

        insertionOrder.remove(key);
        sortedKeys.remove(key);

        return true;
    }

    /**
     * Returns the number of tickets.
     *
     * @return the ticket count
     */
    public int size()
    {
        return recordsByKey.size();
    }

    /**
     * Tests whether the index holds no tickets.
     *
     * @return true if empty
     */
    public boolean isEmpty()
    {
        return recordsByKey.isEmpty();
    }

    /**
     * Returns the tickets in the order they were first added.
     *
     * @return an unmodifiable list
     */
    public List<IndexedRecord> recordsInInsertionOrder()
    {
        return collect(insertionOrder);
    }

    /**
     * Returns the tickets sorted by key (prefix, then number).
     *
     * @return an unmodifiable list
     */
    public List<IndexedRecord> recordsInKeyOrder()
    {
        return collect(sortedKeys);
    }

    private List<IndexedRecord> collect(Set<RecordKey> keys)
    {
        List<IndexedRecord> result = new ArrayList<>();

        for (RecordKey key : keys)
        {
            result.add(recordsByKey.get(key));
        }

        return List.copyOf(result);
    }
}
