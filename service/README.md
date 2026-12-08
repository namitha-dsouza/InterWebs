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
```
