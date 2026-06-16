package library;

/**
 * Plain entry-point that does NOT extend javafx.application.Application.
 *
 * Why this exists:
 *   When you run  java -jar somefile.jar  the JVM checks whether the
 *   Main-Class extends Application.  If it does, and JavaFX isn't on
 *   the module-path, it throws:
 *
 *     "Error: JavaFX runtime components are missing,
 *      and are required to run this application"
 *
 *   By making THIS class the JAR entry-point (it's just a plain class),
 *   the check never fires.  JavaFX loads normally once Application.launch
 *   is called from PDFLibraryApp.main().
 */
public class Launcher {
    public static void main(String[] args) {
        PDFLibraryApp.main(args);
    }
}
