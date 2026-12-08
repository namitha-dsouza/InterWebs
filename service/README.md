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
