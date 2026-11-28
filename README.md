# 💡 LedController – Gruppe A
 
> A controller for LED lighting using API, developed as a group project (Gruppe A).

LedController is a software component for controlling LEDs (switching them on/off, changing state, colors or brightness – . The project was created as part of a group assignment and is based on the [ledcontroller-template](https://github.com/g4e817/ledcontroller-template).
 
## Goals of the project:
 
- Provide a clean, well-structured and testable LED controller
- Practice collaborative development with Git (branches, pull requests, code review)

## Setup

1. Open the repository in IntelliJ, right-click `ledController/pom.xml` and choose **Add as Maven Project**.
2. Use Java 21 or newer as project SDK (File > Project Structure > Project).
3. Create a file `.env` in the repository root with the group key (ask the team for the key):
   ```
   LED_GROUP_KEY=<group key>
   ```
   The file is git-ignored, never commit the key. Instead of the file, the environment variable `LED_GROUP_KEY` can be set.
4. Run `Main`. Unit tests: `mvn test`, end-to-end test against the real server: `mvn test -De2e=true`.

## Documentation
 
Further documentation can be found in the [`docs/`](docs/) folder.
