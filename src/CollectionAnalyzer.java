import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Frequency counts, unique values, tag comparison and summary statistics for
 * the tickets in a RecordIndex.
 *
 * Every method reads the index each time it is called, so results always
 * match the current contents after adds, updates and removals.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class CollectionAnalyzer
{
    /**
     * The result of comparing the tags of two tickets. Every set is
     * unmodifiable and sorted, so output is deterministic.
     *
     * @param union tags on either ticket
     * @param intersection tags on both tickets
     * @param onlyFirst tags on the first ticket but not the second
     * @param onlySecond tags on the second ticket but not the first
     * @param symmetricDifference tags on exactly one of the two tickets
     */
    public record TagComparison(Set<String> union, Set<String> intersection,
                                Set<String> onlyFirst, Set<String> onlySecond,
                                Set<String> symmetricDifference)
    {
    }

    private final RecordIndex index;

    /**
     * Creates an analyzer for an index.
     *
     * @param index the index to analyze; must not be null
     * @throws NullPointerException if index is null
     */
    public CollectionAnalyzer(RecordIndex index)
    {
        this.index = Objects.requireNonNull(index, "index must not be null");
    }

    /**
     * Counts tickets per category. Counting uses a HashMap; the result is
     * copied into a TreeMap so categories print in alphabetical order.
     *
     * @return an unmodifiable map from category to count, sorted by category
     */
    public Map<String, Integer> categoryCounts()
    {
        Map<String, Integer> counts = new HashMap<>();

        for (IndexedRecord record : index.recordsInInsertionOrder())
        {
            counts.merge(record.category(), 1, Integer::sum);
        }

        return Collections.unmodifiableMap(new TreeMap<>(counts));
    }

    /**
     * Counts how many tickets carry each tag.
     *
     * @return an unmodifiable map from tag to count, sorted by tag
     */
    public Map<String, Integer> tagCounts()
    {
        Map<String, Integer> counts = new HashMap<>();

        for (IndexedRecord record : index.recordsInInsertionOrder())
        {
            for (String tag : record.tags())
            {
                counts.merge(tag, 1, Integer::sum);
            }
        }

        return Collections.unmodifiableMap(new TreeMap<>(counts));
    }

    /**
     * Collects every distinct tag. Membership uses a HashSet; the result is
     * copied into a TreeSet so it prints in alphabetical order.
     *
     * @return an unmodifiable, sorted set of all tags
     */
    public Set<String> uniqueTags()
    {
        Set<String> unique = new HashSet<>();

        for (IndexedRecord record : index.recordsInInsertionOrder())
        {
            unique.addAll(record.tags());
        }

        return Collections.unmodifiableSet(new TreeSet<>(unique));
    }

    /**
     * Compares the tag sets of two tickets. The inputs are copied, so the
     * stored tickets are never modified.
     *
     * @param first the key of the first ticket
     * @param second the key of the second ticket
     * @return union, intersection, both one-sided differences and the
     *         symmetric difference
     * @throws IllegalArgumentException if either key is not in the index
     */
    public TagComparison compareTags(RecordKey first, RecordKey second)
    {
        Set<String> firstTags = tagsOf(first);
        Set<String> secondTags = tagsOf(second);

        Set<String> union = new HashSet<>(firstTags);
        union.addAll(secondTags);

        Set<String> intersection = new HashSet<>(firstTags);
        intersection.retainAll(secondTags);

        Set<String> onlyFirst = new HashSet<>(firstTags);
        onlyFirst.removeAll(secondTags);

        Set<String> onlySecond = new HashSet<>(secondTags);
        onlySecond.removeAll(firstTags);

        Set<String> symmetricDifference = new HashSet<>(onlyFirst);
        symmetricDifference.addAll(onlySecond);

        return new TagComparison(sorted(union), sorted(intersection),
                                 sorted(onlyFirst), sorted(onlySecond),
                                 sorted(symmetricDifference));
    }

    /**
     * Finds the category used by the most tickets. Ties go to the
     * alphabetically first category.
     *
     * @return the category, or empty if the index is empty
     */
    public Optional<String> mostFrequentCategory()
    {
        return mostFrequent(categoryCounts());
    }

    /**
     * Finds the tag used by the most tickets. Ties go to the
     * alphabetically first tag.
     *
     * @return the tag, or empty if no ticket has a tag
     */
    public Optional<String> mostFrequentTag()
    {
        return mostFrequent(tagCounts());
    }

    /**
     * Computes the average score.
     *
     * @return the average, or empty if the index is empty
     */
    public OptionalDouble averageScore()
    {
        double total = 0.0;

        for (IndexedRecord record : index.recordsInInsertionOrder())
        {
            total += record.score();
        }

        if (index.isEmpty())
        {
            return OptionalDouble.empty();
        }

        return OptionalDouble.of(total / index.size());
    }

    /**
     * Finds the ticket with the highest score. Ties go to the ticket added first.
     *
     * @return the ticket, or empty if the index is empty
     */
    public Optional<IndexedRecord> highestScore()
    {
        IndexedRecord best = null;

        for (IndexedRecord record : index.recordsInInsertionOrder())
        {
            if (best == null || record.score() > best.score())
            {
                best = record;
            }
        }

        return Optional.ofNullable(best);
    }

    /**
     * Finds the ticket with the lowest score. Ties go to the ticket added first.
     *
     * @return the ticket, or empty if the index is empty
     */
    public Optional<IndexedRecord> lowestScore()
    {
        IndexedRecord worst = null;

        for (IndexedRecord record : index.recordsInInsertionOrder())
        {
            if (worst == null || record.score() < worst.score())
            {
                worst = record;
            }
        }

        return Optional.ofNullable(worst);
    }

    /**
     * Explains why each collection in this program was chosen.
     *
     * @return a multi-line explanation
     */
    public static String collectionChoiceExplanation()
    {
        return String.join("\n",
            "1. Primary index (HashMap): a key's hash code selects a bucket and equals confirms",
            "   the exact key, so HashMap lookup, insertion and removal are expected O(1). The",
            "   complete RecordIndex add and remove are expected O(log n), because they also",
            "   update the TreeSet. RecordIndex lookup by key stays expected O(1).",
            "2. Tags (HashSet): a tag is either present or absent. A set rejects duplicates",
            "   automatically and tests membership in expected constant time.",
            "3. Insertion order (LinkedHashSet): HashMap and HashSet give no order guarantee.",
            "   A linked set also remembers the order keys were added.",
            "4. Sorted keys (TreeSet): a tree keeps keys in compareTo order, so sorted output",
            "   needs no separate sort step. Each add or remove costs O(log n).",
            "5. Unique keys, repeating values: a map holds one record per key, but many records",
            "   may share a category, a score or the same tags.",
            "6. Mutable key fields are unsafe: changing prefix or number after insertion would",
            "   change the hash code, and the entry could no longer be found. RecordKey is immutable.",
            "7. Lookup cost: expected O(1) with a good hash and controlled load; worst case O(n)",
            "   if many keys collide. TreeSet lookup is O(log n) regardless of hashing.",
            "8. If range queries became central (all tickets from BUG 100 to BUG 200), the primary",
            "   index would change to a TreeMap. Finding the start of a range with subMap or",
            "   floorKey is O(log n), but retrieving every matching record also takes time to",
            "   traverse them, so a range query costs O(log n + k) for k matching entries.");
    }

    private Set<String> tagsOf(RecordKey key)
    {
        Optional<IndexedRecord> record = index.find(key);

        if (record.isEmpty())
        {
            throw new IllegalArgumentException("no record for key " + key);
        }

        return record.get().tags();
    }

    private static Set<String> sorted(Set<String> values)
    {
        return Collections.unmodifiableSet(new TreeSet<>(values));
    }

    private static Optional<String> mostFrequent(Map<String, Integer> counts)
    {
        String best = null;
        int bestCount = 0;

        for (Map.Entry<String, Integer> entry : counts.entrySet())
        {
            if (entry.getValue() > bestCount)
            {
                best = entry.getKey();
                bestCount = entry.getValue();
            }
        }

        return Optional.ofNullable(best);
    }
}
