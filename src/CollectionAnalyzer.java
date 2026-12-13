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
