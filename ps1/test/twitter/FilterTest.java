/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class FilterTest {

    /*
     * Testing Strategy
     * 
     * For writtenBy():
     *  - no tweets
     *  - multiple tweets, one author match
     *  - multiple tweets, multiple author matches
     *  - case-insensitive username
     *
     * For inTimespan():
     *  - no tweets
     *  - all tweets inside timespan
     *  - some tweets inside, some outside
     *  - exact boundary times (start == tweet, end == tweet)
     *
     * For containing():
     *  - no tweets
     *  - one tweet contains a word
     *  - multiple tweets contain the word
     *  - case-insensitive matching
     *  - no matches
     */

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "Alyssa", "Talking about Rivest again!", d3);

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // ---------- writtenBy() TESTS ----------

    @Test
    public void testWrittenByNoTweets() {
        List<Tweet> writtenBy = Filter.writtenBy(Collections.emptyList(), "alyssa");
        assertTrue("expected empty list", writtenBy.isEmpty());
    }

    @Test
    public void testWrittenBySingleMatch() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "alyssa");
        assertEquals("expected one tweet", 1, writtenBy.size());
        assertTrue("expected tweet1", writtenBy.contains(tweet1));
    }

    @Test
    public void testWrittenByMultipleMatchesCaseInsensitive() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "ALYSSA");
        assertEquals("expected two tweets", 2, writtenBy.size());
        assertTrue("expected tweet1 and tweet3", writtenBy.containsAll(Arrays.asList(tweet1, tweet3)));
    }

    // ---------- inTimespan() TESTS ----------

    @Test
    public void testInTimespanAllInside() {
        Instant start = Instant.parse("2016-02-17T09:00:00Z");
        Instant end = Instant.parse("2016-02-17T13:00:00Z");
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));

        assertEquals("expected all tweets", 3, inTimespan.size());
        assertTrue("contains all", inTimespan.containsAll(Arrays.asList(tweet1, tweet2, tweet3)));
    }

    @Test
    public void testInTimespanPartial() {
        Instant start = Instant.parse("2016-02-17T10:30:00Z");
        Instant end = Instant.parse("2016-02-17T11:30:00Z");
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));

        assertEquals("expected one tweet", 1, inTimespan.size());
        assertTrue("contains tweet2", inTimespan.contains(tweet2));
    }

    @Test
    public void testInTimespanBoundaryInclusive() {
        Instant start = d1; // tweet1
        Instant end = d2;   // tweet2
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));

        assertTrue("contains tweet1 and tweet2", inTimespan.containsAll(Arrays.asList(tweet1, tweet2)));
        assertFalse("does not contain tweet3", inTimespan.contains(tweet3));
    }

    // ---------- containing() TESTS ----------

    @Test
    public void testContainingSingleWordMatch() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("rivest"));
        assertEquals("expected both tweets", 2, containing.size());
        assertTrue("contains both", containing.containsAll(Arrays.asList(tweet1, tweet2)));
    }

    @Test
    public void testContainingNoMatch() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("banana"));
        assertTrue("expected empty list", containing.isEmpty());
    }

    @Test
    public void testContainingCaseInsensitive() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1), Arrays.asList("TALK"));
        assertEquals("expected one tweet", 1, containing.size());
        assertTrue("contains tweet1", containing.contains(tweet1));
    }

    @Test
    public void testContainingMultipleWords() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2, tweet3), Arrays.asList("rivest", "minutes"));
        assertTrue("contains all tweets", containing.containsAll(Arrays.asList(tweet1, tweet2, tweet3)));
    }
}
