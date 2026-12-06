package app;

import javafx.application.Application;
import support.TestDatabase;

/**
 * Starts the app on a throwaway PostgreSQL loaded with the sample data: nothing to install or
 * configure. Changes are lost when the window closes. Run with: mvn test-compile exec:java
 */
public class DemoMain {
    public static void main(String[] args) throws Exception {
        TestDatabase.start();
        TestDatabase.reset();
        Application.launch(Main.class, args);
        System.exit(0); // stops the embedded database once the window is closed
    }
}
