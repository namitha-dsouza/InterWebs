package interwebs.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interwebs.model.Post;
import interwebs.repository.file.FilePostRepository;
import interwebs.repository.memory.InMemoryPostRepository;
import interwebs.seed.SeedData;
import interwebs.testsupport.TestSeedData;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/**
 * FilePostRepository (task B9) must pass every test in PostRepositoryContractTest
 * (inherited), plus the tests below that are only about the file.
 * Every test gets its own empty temporary folder, so the real data folder is never touched.
 */
@DisplayName("FilePostRepository (task B9)")
class FilePostRepositoryTest extends PostRepositoryContractTest {

    @TempDir
    Path folder;

    private Path file() {
        return folder.resolve("posts.txt");
    }

    @Override
    protected PostRepository createPostRepository(SeedData seed, UserRepository users) {
        return new FilePostRepository(new InMemoryPostRepository(seed), users, file());
    }

    /** Simulates a restart: a brand-new repository reading the same file. */
    private PostRepository restart() {
        TestSeedData freshSeed = new TestSeedData();
        return new FilePostRepository(new InMemoryPostRepository(freshSeed), users, file());
    }

    @Test
    @DisplayName("no file is created until the first new post is saved")
    void noFileUntilFirstSave() {
        assertFalse(Files.exists(file()));
    }

    @Test
    @DisplayName("a saved post is written as one 'time TAB username TAB text' line")
    void writesOneLinePerPost() throws IOException {
        posts.save(new Post(seed.dave, "hello from file", TestSeedData.BASE_TIME.plusDays(1).withSecond(30)));

        List<String> lines = Files.readAllLines(file(), StandardCharsets.UTF_8);
        assertEquals(List.of("2020-01-02T12:00:30\tdave\thello from file"), lines);
    }

    @Test
    @DisplayName("seed posts are not written to the file (they would be loaded twice)")
    void seedPostsNotWritten() throws IOException {
        posts.save(new Post(seed.dave, "only me", TestSeedData.BASE_TIME.plusDays(1)));

        assertEquals(1, Files.readAllLines(file()).size());
    }

    @Test
    @DisplayName("saving the same post twice writes it once")
    void saveTwiceWritesOnce() throws IOException {
        Post post = new Post(seed.dave, "once", TestSeedData.BASE_TIME.plusDays(1));

        posts.save(post);
        posts.save(post);

        assertEquals(1, Files.readAllLines(file()).size());
    }

    @Test
    @DisplayName("posts survive a restart")
    void postsSurviveRestart() {
        LocalDateTime time = TestSeedData.BASE_TIME.plusDays(1);
        posts.save(new Post(seed.dave, "still here", time));

        PostRepository afterRestart = restart();

        assertEquals(6, afterRestart.findAll().size());
        Post loaded = afterRestart.findByAuthor(seed.dave).get(0);
        assertEquals("still here", loaded.getText());
        assertEquals(time, loaded.getTimestamp());
        assertEquals(seed.dave, loaded.getAuthor());
    }

    @Test
    @DisplayName("restarting twice does not duplicate posts")
    void restartDoesNotDuplicate() {
        posts.save(new Post(seed.dave, "once only", TestSeedData.BASE_TIME.plusDays(1)));

        restart();
        PostRepository secondRestart = restart();

        assertEquals(6, secondRestart.findAll().size());
    }

    @Test
    @DisplayName("tabs, new lines and backslashes in a post survive the file round trip")
    void specialCharactersRoundTrip() throws IOException {
        String tricky = "tab\there, new\nline, back\\slash, and a literal \\n";
        posts.save(new Post(seed.dave, tricky, TestSeedData.BASE_TIME.plusDays(1)));

        assertEquals(1, Files.readAllLines(file()).size(), "a post must stay on one line");
        assertEquals(tricky, restart().findByAuthor(seed.dave).get(0).getText());
    }

    @Test
    @DisplayName("fractions of a second are dropped when saving")
    void nanosAreTruncated() {
        LocalDateTime precise = TestSeedData.BASE_TIME.plusDays(1).withSecond(5).withNano(123_456_789);
        posts.save(new Post(seed.dave, "precise", precise));

        assertEquals(precise.withNano(0), restart().findByAuthor(seed.dave).get(0).getTimestamp());
    }

    @Test
    @DisplayName("damaged lines are skipped; good lines are still loaded")
    void damagedLinesSkipped() throws IOException {
        Files.write(file(), List.of(
                "garbage with no tabs",
                "2020-01-02T12:00:00\tnobody\tunknown author",
                "not-a-date\tdave\tbad time",
                "",
                "2020-01-02T12:00:00\tdave\tthe good line"), StandardCharsets.UTF_8);

        PostRepository loaded = restart();

        assertEquals(List.of("the good line"), texts(loaded.findByAuthor(seed.dave)));
        assertEquals(6, loaded.findAll().size());
    }

    @Test
    @DisplayName("the data folder is created if it does not exist")
    void createsFolder() {
        Path nested = folder.resolve("a").resolve("b").resolve("posts.txt");
        PostRepository repository = new FilePostRepository(new InMemoryPostRepository(seed), users, nested);

        repository.save(new Post(seed.dave, "deep", TestSeedData.BASE_TIME.plusDays(1)));

        assertTrue(Files.exists(nested));
    }

    @Test
    @DisplayName("needs a repository to wrap, a user repository and a file")
    void rejectsNulls() {
        assertThrows(IllegalArgumentException.class, () -> new FilePostRepository(null, users, file()));
        assertThrows(IllegalArgumentException.class,
                () -> new FilePostRepository(new InMemoryPostRepository(seed), null, file()));
        assertThrows(IllegalArgumentException.class,
                () -> new FilePostRepository(new InMemoryPostRepository(seed), users, null));
    }
}
