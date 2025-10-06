package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for Extract.
 *
 * Testing strategy (brief):
 * - getTimespan:
 *     - one tweet
 *     - two tweets in order
 *     - multiple tweets unordered
 *   (Do NOT test behavior on an empty list because the spec is underdetermined.)
 *
 * - getMentionedUsers:
 *     Partitions: no mentions, single mention, multiple mentions,
 *                 case-insensitivity, email-like strings (must not match),
 *                 mentions adjacent to punctuation (should match),
 *                 usernames with underscores, duplicate mentions across tweets.
 *
 * The tests only call public Extract methods and construct Tweets.
 */
public class ExtractTest {

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "charlie", "@Alyssa @bob_here OK?", d3);

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // ensure assertions enabled with -ea
    }

    /* ---------------- getTimespan tests ---------------- */

    @Test
    public void testGetTimespanOneTweet() {
        Timespan ts = Extract.getTimespan(Collections.singletonList(tweet1));
        assertEquals(d1, ts.getStart());
        assertEquals(d1, ts.getEnd());
    }

    @Test
    public void testGetTimespanTwoTweetsInOrder() {
        Timespan ts = Extract.getTimespan(Arrays.asList(tweet1, tweet2));
        assertEquals(d1, ts.getStart());
        assertEquals(d2, ts.getEnd());
    }

    @Test
    public void testGetTimespanMultipleUnordered() {
        Timespan ts = Extract.getTimespan(Arrays.asList(tweet2, tweet3, tweet1));
        assertEquals(d1, ts.getStart());
        assertEquals(d3, ts.getEnd());
    }

    /* ---------------- getMentionedUsers tests ---------------- */

    @Test
    public void testGetMentionedUsersNoMention() {
        Set<String> users = Extract.getMentionedUsers(Arrays.asList(tweet1));
        assertTrue(users.isEmpty());
    }

    @Test
    public void testGetMentionedUsersSingleMention() {
        Tweet t = new Tweet(4, "u", "hi @bob!", d1);
        Set<String> users = Extract.getMentionedUsers(Arrays.asList(t));
        assertTrue(users.contains("bob"));
        assertEquals(1, users.size());
    }

    @Test
    public void testGetMentionedUsersMultipleMentions() {
        Tweet t = new Tweet(5, "u", "@alice and @charlie are here", d1);
        Set<String> users = Extract.getMentionedUsers(Arrays.asList(t));
        assertTrue(users.contains("alice"));
        assertTrue(users.contains("charlie"));
        assertEquals(2, users.size());
    }

    @Test
    public void testGetMentionedUsersCaseInsensitive() {
        Tweet t = new Tweet(6, "u", "hi @Bob and @ALICE", d1);
        Set<String> users = Extract.getMentionedUsers(Arrays.asList(t));
        assertTrue(users.contains("bob"));
        assertTrue(users.contains("alice"));
        assertEquals(2, users.size());
    }

    @Test
    public void testGetMentionedUsersIgnoreEmails() {
        Tweet t = new Tweet(7, "u", "email me at bitdiddle@mit.edu", d1);
        Set<String> users = Extract.getMentionedUsers(Arrays.asList(t));
        assertTrue(users.isEmpty());
    }

    @Test
    public void testGetMentionedUsersPrecededByPunctuation() {
        Tweet t = new Tweet(8, "u", "hey(@Bob)!", d1);
        Set<String> users = Extract.getMentionedUsers(Arrays.asList(t));
        assertTrue(users.contains("bob"));
        assertEquals(1, users.size());
    }

    @Test
    public void testGetMentionedUsersUnderscoreNamesAndDuplicatesAcrossTweets() {
        Tweet t1 = new Tweet(9, "u", "meet @user_name.", d1);
        Tweet t2 = new Tweet(10, "u2", "also @User_Name again", d2);
        Set<String> users = Extract.getMentionedUsers(Arrays.asList(t1, t2));
        assertTrue(users.contains("user_name"));
        assertEquals(1, users.size()); // duplicate should appear only once
    }
}
