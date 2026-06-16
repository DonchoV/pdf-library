# PDF Library — JavaFX Desktop App

Dark-themed personal PDF library built with JavaFX + Apache PDFBox.
Browse, open, and read PDFs with Light / Dark / Sepia themes.

---

## Requirements

- Java 17+  →  https://adoptium.net
- Maven 3.8+ →  https://maven.apache.org

---

## Add your PDFs

Edit `src/main/java/library/PDFLibraryApp.java`, find the BOOKS list and fill it in:

```java
private static final List<BookEntry> BOOKS = List.of(
    new BookEntry("Clean Code",    "C:/Books/clean-code.pdf",  "#8B2635"),
    new BookEntry("The Pragmatic", "C:/Books/pragmatic.pdf",   "#1B4F72")
);
```

Windows paths:  `C:/Users/You/Documents/book.pdf`
Linux / Mac:    `/home/you/Documents/book.pdf`

Spine colours (pick any hex):
  #8B2635  #1B4F72  #196F3D  #7D3C98  #B7472A  #0E6655

---

## Run

### Option A — one command (recommended)
```bash
mvn javafx:run
```

### Option B — build a portable fat JAR, then run it anywhere
```bash
mvn package
java -jar target/pdf-library-1.0-shaded.jar
```
The shaded JAR bundles JavaFX for Windows, Linux, and macOS so you can
copy it to any machine with Java 17+ and it just works.

---

## Why two entry-point classes?

`Launcher.java` is a plain class (no JavaFX import) that calls into
`PDFLibraryApp`.  This sidesteps the JVM's startup check that throws:

  "JavaFX runtime components are missing"

when the main class directly extends `Application` and JavaFX isn't on
the explicit module-path — which is always the case for a fat JAR.

---

## Themes

| Button   | Effect                                                   |
|----------|----------------------------------------------------------|
| ☀ Light  | Standard rendering, white background                     |
| 🌙 Dark  | Pixel-level invert (white→black, black→white)            |
| 📜 Sepia | Sepia colour-matrix — warm parchment tint                |

Applied via Java2D transforms on the rendered `BufferedImage`, so the
effect touches the actual PDF content, not just window chrome.

Render DPI is 144. Change it in `PDFLibraryApp.java`:
```java
rendRef[0].renderImageWithDPI(page[0], 144)  // ← adjust here
```
