import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * One software ticket: a stable key, a category, a name, a priority score
 * and a set of tags.
 *
 * The record validates its data when it is created. Text is trimmed, tags are
 * trimmed and converted to lower case, and the tag set is copied into an
 * unmodifiable set so callers cannot change a stored record through the
 * set they passed in.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public record IndexedRecord(RecordKey key, String category, String name,
                            double score, Set<String> tags)
{
    /** Lowest allowed priority score. */
    public static final double MIN_SCORE = 0.0;

    /** Highest allowed priority score. */
    public static final double MAX_SCORE = 10.0;

    /**
     * Creates a validated ticket.
     *
     * @param key the stable key; must not be null
     * @param category the ticket category; must not be null or blank
     * @param name the ticket description; must not be null or blank
     * @param score the priority score from 0 to 10
     * @param tags the tags; may be empty, but must not contain null or blank tags
     * @throws NullPointerException if key, category, name, tags or a tag is null
     * @throws IllegalArgumentException if a text field is blank, the score is
     *         outside 0 to 10, or a tag is blank
     */
    public IndexedRecord
    {
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(category, "category must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(tags, "tags must not be null");

        category = category.trim();
        name = name.trim();

        if (category.isEmpty())
        {
            throw new IllegalArgumentException("category must not be blank");
        }

        if (name.isEmpty())
        {
            throw new IllegalArgumentException("name must not be blank");
        }

        if (Double.isNaN(score) || score < MIN_SCORE || score > MAX_SCORE)
        {
            throw new IllegalArgumentException(
                "score must be from " + MIN_SCORE + " to " + MAX_SCORE);
        }

        Set<String> normalizedTags = new HashSet<>();

        for (String tag : tags)
        {
            Objects.requireNonNull(tag, "tag must not be null");

            String normalized = tag.trim().toLowerCase(Locale.ROOT);

            if (normalized.isEmpty())
            {
                throw new IllegalArgumentException("tag must not be blank");
            }

            normalizedTags.add(normalized);
        }

        tags = Set.copyOf(normalizedTags);
    }
}
