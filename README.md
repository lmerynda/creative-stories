# Creative Stories

A small offline Android reading app with a library of books, made for reading in bed: a dark page, warm serif text, and it reopens where you stopped.

## Books

Each book is a folder in `android/app/src/main/assets/books/`, and each chapter is a `.md` file inside it. Books are listed in folder-name order, and chapters in file-name order. That folder is not in git, so your library stays yours: copy a book folder in and rebuild. `samples/books/` holds a short sample book that shows the format:

```
cp -r samples/books/the-lamp-on-the-pier android/app/src/main/assets/books/
```

Every chapter file starts with a header:

```
% Series – Book title
# Chapter title
## Optional subtitle
```

Every chapter in a book uses the same `%` line. A `Series – ` prefix is shown as a small line above the book title. After the header come paragraphs separated by blank lines. Wrap text in single asterisks for *italic*, and put `***` on a line of its own for a scene break.

## Reading

- The app opens straight onto the page where you stopped.
- Tap the page to show Contents and the text-size controls.
- Back takes you to the contents.

## Build and install

Needs JDK 21 and the Android SDK (set `JAVA_HOME` and `ANDROID_HOME`, or put `sdk.dir` in `android/local.properties`).

```
cd android
./gradlew testDebugUnitTest assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

The release build is signed with the debug key, because the app is meant to be sideloaded.

## License

MIT, see [LICENSE](LICENSE).
