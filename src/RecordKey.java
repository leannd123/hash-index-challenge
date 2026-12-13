import java.util.Locale;
import java.util.Objects;

/**
 * Stable identity for one software ticket, such as BUG 101.
 *
 * A key has two components: a text prefix (the ticket type) and a positive
 * number. The prefix is trimmed and converted to upper case when the key is
 * created, so "bug" and " BUG " produce equal keys. Both components are used
 * by equals, hashCode and compareTo, and neither can change after creation,
 * so a key never changes bucket while it is stored in a map or set.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public record RecordKey(String prefix, int number) implements Comparable<RecordKey>
{
    /**
     * Creates a normalized key.
     *
     * @param prefix the ticket type; must not be null or blank
     * @param number the ticket number; must be positive
     * @throws NullPointerException if prefix is null
     * @throws IllegalArgumentException if prefix is blank or number is not positive
     */
    public RecordKey
    {
        Objects.requireNonNull(prefix, "prefix must not be null");

        prefix = prefix.trim().toUpperCase(Locale.ROOT);

        if (prefix.isEmpty())
        {
            throw new IllegalArgumentException("prefix must not be blank");
        }

        if (number <= 0)
        {
            throw new IllegalArgumentException("number must be positive");
        }
    }

    /**
     * Orders keys by prefix, then by number. The ordering is consistent with
     * equals: two keys compare as zero only when they are equal.
     *
     * @param other the key to compare with
     * @return a negative, zero or positive value
     */
    @Override
    public int compareTo(RecordKey other)
    {
        int result = prefix.compareTo(other.prefix);

        if (result != 0)
        {
            return result;
        }

        return Integer.compare(number, other.number);
    }

    /**
     * Returns the key as text, for example "BUG 101".
     *
     * @return the prefix and number separated by a space
     */
    @Override
    public String toString()
    {
        return prefix + " " + number;
    }
}
