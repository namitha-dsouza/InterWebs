# InterWebs – Service App

The back end of InterWebs: users, posts, follows and notifications.

## Requirements

- Java JDK 17 or newer (`java -version` and `javac -version` should both work)
- Nothing else: no Maven, Gradle or extra libraries

## Build

From this `service` folder:

| Windows (PowerShell or Command Prompt) | Mac / Linux |
| --- | --- |
| `.\build.bat` | `sh build.sh` |

This does two things:

1. Compiles every `.java` file in `src` into `out/`
2. Packs the shared code into `dist/interwebs-shared.jar`

`out/` and `dist/` are build output, so they are not stored in Git. Run the build again after pulling new code.

## The shared jar

`dist/interwebs-shared.jar` is the code that the Service, Mobile and Web/Desktop apps all use, so no app has its own copy of these classes.

| Package | What it holds | Why the apps need it |
| --- | --- | --- |
| `interwebs.dto` | `UserDto`, `PostDto`, `FeedDto` | The data the service sends to the apps |
| `interwebs.validation` | `PostValidator` and its checks | The same 250-character rule everywhere, e.g. for a live character counter |

The jar does **not** contain the model, storage or notification classes. Those stay inside the service.

### Using the jar from the Mobile or Web/Desktop app

Build the service first, then compile and run the app with the jar on the classpath. From the `mobile` folder, for example:

```
javac -cp ..\service\dist\interwebs-shared.jar -d out <app source files>
java -cp "out;..\service\dist\interwebs-shared.jar" <main class>
```

On Mac/Linux, use `/` in paths and `:` instead of `;` in the `java -cp` line.

## Test runners

Until the real service is running, each backend task has a small runner that prints a quick check. After building:

```
java -cp out interwebs.ModelRunner
java -cp out interwebs.ValidationRunner
java -cp out interwebs.SeedDataRunner
java -cp out interwebs.RepositoryRunner
java -cp out interwebs.NotificationRunner
java -cp out interwebs.DtoRunner
java -cp out interwebs.PersistenceRunner
```

`PersistenceRunner` writes to its own `data-test` folder. Add `--reset` to delete that folder afterwards.

## Unit tests (JUnit 5)

The real tests for task B10. Run them from this `service` folder:

| Windows | Mac / Linux |
| --- | --- |
| `.\test.bat` | `sh test.sh` |

The first run downloads the JUnit console jar (about 2 MB) into `lib/` (needs internet once). If you are offline, download
`junit-platform-console-standalone-1.10.2.jar` from Maven Central
(`https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.2/`) and save it in `lib/`.
The script compiles `src` and `test` into `out-test/`, runs every test and prints a tree of results. It exits with an error code if any test fails.

Some "Skipped line ..." messages in the output are expected: they come from tests that feed damaged files to the file repositories on purpose.

To run the tests in IntelliJ or VS Code, add the same jar as a library and mark `test` as the test source folder.

| Test package | What it checks |
| --- | --- |
| `interwebs.model` | `User` (clean-up, equality), `Post` (IDs, ordering, no length rule), `Follow` (no self-follow, mute, equality) |
| `interwebs.validation` | Each check on its own, and the chain: 250 is allowed, 251 is not, emojis count as 1, banned words, empty/null text |
| `interwebs.repository` | The in-memory and file repositories (see below), `RepositoryFactory` |
| `interwebs.seed` | The hard-coded data follows the brief (under 10 users, everyone follows 2+, valid posts) |

**One contract, two implementations.** `PostRepositoryContractTest` and `FollowRepositoryContractTest` hold the tests that every repository must pass.
`InMemory...Test` and `File...Test` extend them, so the same tests run against both implementations. This is the Liskov Substitution Principle as a test: if the file version passes everything the in-memory version does, the service can swap them without noticing.
The file tests add checks of their own (survives a restart, damaged lines skipped, tabs and new lines in posts).

`test/interwebs/testsupport/TestSeedData.java` is a small fixed data set (4 users, 5 posts) used instead of `HardCodedSeedData`, whose post times change on every run.
Each test uses its own temporary folder, so `data/` is never touched.

## Storage

The service can keep its data in two ways. The choice is one argument to `RepositoryFactory`:

| `StorageMode` | New posts and follows | Notes |
| --- | --- | --- |
| `MEMORY` | Lost when the service stops | What the brief asks for |
| `FILE` | Saved in `data/posts.txt` and `data/follows.txt` | Bonus: they survive a restart |

Users are always hard-coded. Starting posts and follows come from `HardCodedSeedData`.

In `FILE` mode:
- `posts.txt` only holds posts made while the service was running. The starting posts always come from the seed data.
- `follows.txt` holds the full, current follow list (including mutes). Once it exists, it replaces the starting follows.
- Both are plain text, one line per post or follow, so you can open them in any editor.
- To start fresh with only the hard-coded data, stop the service and delete the `data` folder.
