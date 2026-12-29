## Tui.kotlin is a Text User Interface (TUI) library.
The project handles terminal rendering, cursor positioning, keyboard input, and ANSI escape sequences directly, with a focus on flexibility and terminal control. Here is the [Documentation](https://joohnserde.github.io/tui.kotlin/)

## Reminder preview

In an ANSI terminal with at least 80 columns and 12 rows, run the sample with JDK 21.

```sh
./gradlew --quiet --console=plain :samples:reminder:run
```

Type `Pay rent tomorrow at 7pm` and press Enter. The form shows the title and
the local date and time in your system time zone. Replace the line with
`Pay rent tomorrow at 7` to see the old preview disappear. Try a complete
line again, then press Enter on an empty line to accept it. Type `:q` to quit.

The [sample](samples/reminder/src/main/kotlin/reminder/Reminder.kt) uses
[DateParser Kotlin](https://github.com/Alox1d/dateparser-kotlin) offline.
It accepts one date and time after a title, up to 32 UTF-16 code units in all.
Confirmation prints the result and exits without scheduling anything.
