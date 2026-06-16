/**
 * Main
 *
 * Entry point of the ForgeFit application. Keeping this tiny is intentional:
 * Main just starts the app, while all the real work lives in ForgeFitApp and
 * the data-structure classes.
 *
 * Compile:  javac *.java
 * Run:      java Main
 */
public class Main {
    public static void main(String[] args) {
        new ForgeFitApp().run();
    }
}
