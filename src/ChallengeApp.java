import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.TreeSet;

/**
 * Console demonstration of the hash-based ticket index. The program needs no
 * input and prints the same output every run.
 *
 * Domain: software issue tickets keyed by type prefix and number (BUG 101).
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class ChallengeApp
{
    /**
     * Runs the demonstration.
     *
     * @param args not used
     */
    public static void main(String[] args)
    {
        RecordIndex index = new RecordIndex();
        loadSampleTickets(index);
        CollectionAnalyzer analyzer = new CollectionAnalyzer(index);

        System.out.println("HASH-BASED INDEX AND COLLECTION ANALYZER");
        System.out.println("Domain: software issue tickets");
        System.out.println();

        printSummary(index, analyzer);
        demonstrateLookup(index);
        demonstrateDuplicate(index);

        printHeading("Insertion-order listing (LinkedHashSet)");
        printRecords(index.recordsInInsertionOrder());

        printHeading("Sorted-key listing (TreeSet)");
        printRecords(index.recordsInKeyOrder());

        printHeading("Category counts");
        printCounts(analyzer.categoryCounts());

        printHeading("Tag counts");
        printCounts(analyzer.tagCounts());

        printHeading("Unique tags");
        System.out.println(analyzer.uniqueTags());
        System.out.println();

        demonstrateTagComparison(analyzer);
        printExtremes(analyzer);
        demonstrateUpdateAndRemove(index, analyzer);
        demonstrateInvalidData();

        printHeading("Collection-choice explanation");
        System.out.println(CollectionAnalyzer.collectionChoiceExplanation());
    }

    private static void loadSampleTickets(RecordIndex index)
    {
        // Added in an order that differs from sorted-key order on purpose.
        add(index, "FEAT", 210, "Feature", "Add dark mode", 4.5, "ui", "design");
        add(index, "BUG", 101, "Bug", "Login fails on empty password", 9.0, "auth", "login", "java");
        add(index, "TASK", 305, "Task", "Upgrade build tools", 3.0, "build", "java");
        add(index, "BUG", 12, "Bug", "Crash when saving empty file", 8.5, "storage", "java");
        add(index, "DOC", 40, "Documentation", "Write install guide", 2.0, "docs", "onboarding");
        add(index, "FEAT", 215, "Feature", "Export report to PDF", 5.5, "reports", "export");
        add(index, "BUG", 150, "Bug", "Typo on settings page", 1.5, "ui", "text");
        add(index, "TASK", 301, "Task", "Clean up unused imports", 1.0, "java", "cleanup");
        add(index, "FEAT", 220, "Feature", "Search tickets by tag", 6.0, "search", "tags");
        add(index, "DOC", 41, "Documentation", "Document the API", 3.5, "docs", "api", "java");
        add(index, "BUG", 103, "Bug", "Slow search on large lists", 7.0, "search", "performance");
        add(index, "TASK", 310, "Task", "Add automated tests", 6.5, "testing", "java");
        add(index, "BUG", 104, "Bug", "Report totals are wrong", 8.0, "reports", "math");
        add(index, "FEAT", 225, "Feature", "Email notifications", 5.0, "email", "notifications");
        add(index, "DOC", 42, "Documentation", "Update README", 2.5, "docs", "onboarding");
        add(index, "BUG", 111, "Bug", "Login button misaligned", 3.5, "ui", "login");
        add(index, "TASK", 315, "Task", "Review dependency licenses", 2.0, "legal", "build");
        add(index, "FEAT", 230, "Feature", "Import tickets from CSV", 5.5, "import", "export");
        add(index, "BUG", 120, "Bug", "Crash on invalid date", 9.5, "dates", "java");
        add(index, "DOC", 43, "Documentation", "Add troubleshooting tips", 3.0, "docs", "support");
        add(index, "TASK", 320, "Task", "Profile start-up time", 4.0, "performance", "java");
        add(index, "FEAT", 235, "Feature", "Keyboard shortcuts", 4.0, "ui", "accessibility");
    }

    private static void add(RecordIndex index, String prefix, int number,
                            String category, String name, double score,
                            String... tags)
    {
        Set<String> tagSet = new HashSet<>(Arrays.asList(tags));
        index.add(new IndexedRecord(new RecordKey(prefix, number), category,
                                    name, score, tagSet));
    }

    private static void printSummary(RecordIndex index, CollectionAnalyzer analyzer)
    {
        printHeading("Summary");

        OptionalDouble average = analyzer.averageScore();

        System.out.println("Records indexed: " + index.size());
        System.out.println("Distinct categories: " + analyzer.categoryCounts().size());
        System.out.println("Distinct tags: " + analyzer.uniqueTags().size());
        System.out.println("Most frequent category: "
            + analyzer.mostFrequentCategory().orElse("none"));
        System.out.println("Most frequent tag: "
            + analyzer.mostFrequentTag().orElse("none"));
        System.out.println("Average score: "
            + (average.isPresent() ? String.format("%.2f", average.getAsDouble()) : "n/a"));
        System.out.println();
    }

    private static void demonstrateLookup(RecordIndex index)
    {
        printHeading("Primary index lookup");

        // The lookup key is typed in lower case; normalization makes it equal.
        RecordKey found = new RecordKey("bug", 101);
        Optional<IndexedRecord> result = index.find(found);
        System.out.println("Lookup " + found + " -> "
            + result.map(ChallengeApp::describe).orElse("not found"));

        RecordKey missing = new RecordKey("BUG", 999);
        System.out.println("Lookup " + missing + " -> "
            + index.find(missing).map(ChallengeApp::describe)
                   .orElse("not found (missing key handled)"));
        System.out.println();
    }

    private static void demonstrateDuplicate(RecordIndex index)
    {
        printHeading("Duplicate-key demonstration");

        int before = index.size();
        IndexedRecord duplicate = new IndexedRecord(new RecordKey("BUG", 101),
            "Bug", "Different ticket, same key", 1.0, Set.of("test"));
        boolean added = index.add(duplicate);

        System.out.println("Add BUG 101 again -> " + (added ? "added" : "rejected"));
        System.out.println("Size before: " + before + ", after: " + index.size());
        System.out.println("Original kept: "
            + index.find(new RecordKey("BUG", 101)).map(IndexedRecord::name).orElse("?"));
        System.out.println();
    }

    private static void demonstrateTagComparison(CollectionAnalyzer analyzer)
    {
        printHeading("Tag comparison: BUG 101 and TASK 310");

        CollectionAnalyzer.TagComparison result = analyzer.compareTags(
            new RecordKey("BUG", 101), new RecordKey("TASK", 310));

        System.out.println("Union:                " + result.union());
        System.out.println("Intersection:         " + result.intersection());
        System.out.println("Only first (101):     " + result.onlyFirst());
        System.out.println("Only second (310):    " + result.onlySecond());
        System.out.println("Symmetric difference: " + result.symmetricDifference());
        System.out.println();
    }

    private static void printExtremes(CollectionAnalyzer analyzer)
    {
        printHeading("Highest and lowest scores");

        System.out.println("Highest: "
            + analyzer.highestScore().map(ChallengeApp::describe).orElse("none"));
        System.out.println("Lowest:  "
            + analyzer.lowestScore().map(ChallengeApp::describe).orElse("none"));
        System.out.println();
    }

    private static void demonstrateUpdateAndRemove(RecordIndex index,
                                                   CollectionAnalyzer analyzer)
    {
        printHeading("Update and removal");

        RecordKey key = new RecordKey("BUG", 104);
        IndexedRecord replacement = new IndexedRecord(key, "Bug",
            "Report totals are wrong (fixed and verified)", 2.0,
            Set.of("reports", "math"));

        System.out.println("Update " + key + " -> " + index.update(replacement)
            + ", size still " + index.size());
        System.out.println("Now: " + index.find(key).map(ChallengeApp::describe).orElse("?"));

        RecordKey missing = new RecordKey("BUG", 999);
        System.out.println("Update " + missing + " -> " + index.update(
            new IndexedRecord(missing, "Bug", "Does not exist", 1.0, Set.of())));

        RecordKey toRemove = new RecordKey("TASK", 315);
        System.out.println("Remove " + toRemove + " -> " + index.remove(toRemove)
            + ", size now " + index.size());
        System.out.println("Lookup " + toRemove + " -> "
            + index.find(toRemove).map(ChallengeApp::describe).orElse("not found"));
        System.out.println("Remove " + toRemove + " again -> " + index.remove(toRemove));
        System.out.println("Distinct tags after removal: " + analyzer.uniqueTags().size());
        System.out.println();
    }

    private static void demonstrateInvalidData()
    {
        printHeading("Invalid data is rejected");

        try
        {
            new RecordKey("   ", 5);
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("Blank prefix rejected: " + e.getMessage());
        }

        try
        {
            new RecordKey("BUG", 0);
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("Number 0 rejected: " + e.getMessage());
        }

        try
        {
            new IndexedRecord(new RecordKey("BUG", 5), "Bug", "Bad score", 11.0, Set.of());
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("Score 11 rejected: " + e.getMessage());
        }

        System.out.println();
    }

    private static void printHeading(String text)
    {
        System.out.println(text + ":");
    }

    private static void printRecords(java.util.List<IndexedRecord> records)
    {
        for (IndexedRecord record : records)
        {
            System.out.println("  " + describe(record));
        }

        System.out.println();
    }

    private static void printCounts(Map<String, Integer> counts)
    {
        for (Map.Entry<String, Integer> entry : counts.entrySet())
        {
            System.out.println("  " + entry.getKey() + " = " + entry.getValue());
        }

        System.out.println();
    }

    private static String describe(IndexedRecord record)
    {
        return record.key() + " | " + record.category() + " | " + record.name()
            + " | score " + String.format("%.1f", record.score())
            + " | tags " + new TreeSet<>(record.tags());
    }
}
