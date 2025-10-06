package twitter;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extract consists of methods that extract information from a list of tweets.
 *
 * DO NOT change the method signatures and specifications of these methods, but
 * you should implement their method bodies.
 */
public class Extract {

    /* Pattern: ensure the character before '@' is NOT a username char,
       capture a username composed only of letters/digits/underscore,
       and ensure it's not immediately followed by another username char.
       This is fixed-width lookbehind/lookahead, so Java accepts it. */
    private static final Pattern MENTION = Pattern.compile("(?<![A-Za-z0-9_])@([A-Za-z0-9_]+)(?![A-Za-z0-9_])");

    /**
     * Get the time period spanned by tweets.
     *
     * @param tweets list of tweets with distinct ids, not modified by this method.
     * @return a minimum-length time interval that contains the timestamp of
     *         every tweet in the list.
     * @throws IllegalArgumentException if tweets list is empty (implementation choice).
     *         Tests must NOT rely on the behavior for the empty list (spec underdetermined).
     */
    public static Timespan getTimespan(List<Tweet> tweets) {
        if (tweets.isEmpty()) {
            throw new IllegalArgumentException("List of tweets is empty");
        }

        Instant start = tweets.get(0).getTimestamp();
        Instant end = start;

        for (Tweet t : tweets) {
            Instant ts = t.getTimestamp();
            if (ts.isBefore(start)) start = ts;
            if (ts.isAfter(end)) end = ts;
        }

        return new Timespan(start, end);
    }

    /**
     * Get usernames mentioned in a list of tweets.
     *
     * @param tweets list of tweets with distinct ids, not modified by this method.
     * @return the set of usernames who are mentioned in the text of the tweets,
     *         normalized to lowercase.
     */
    public static Set<String> getMentionedUsers(List<Tweet> tweets) {
        Set<String> users = new HashSet<>();

        for (Tweet t : tweets) {
            String text = t.getText();
            Matcher m = MENTION.matcher(text);
            while (m.find()) {
                users.add(m.group(1).toLowerCase());
            }
        }

        return users;
    }
}
