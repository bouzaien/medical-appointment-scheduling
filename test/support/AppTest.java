package support;

import app.Main;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;

import javax.imageio.ImageIO;
import java.io.File;
import java.util.List;
import java.util.concurrent.TimeoutException;

/**
 * Base class for the UI tests: resets the database, then opens the real main window
 * (Main.buildRoot) headless and drives it like a user would, through TestFX.
 */
public abstract class AppTest extends FxRobot {
    protected Stage stage;
    protected TabPane tabs;

    @BeforeAll
    static void startEverything() throws Exception {
        TestDatabase.start();
        FxToolkit.registerPrimaryStage();
    }

    @BeforeEach
    void openApp() throws Exception {
        TestDatabase.reset();
        stage = FxToolkit.registerStage(Stage::new);
        FxToolkit.setupStage(s -> {
            tabs = Main.buildRoot(s);
            s.setScene(new Scene(tabs, 1200, 640));
            s.setTitle("Projet - BD IHM");
            s.show();
        });
        WaitForAsyncUtils.waitForFxEvents();
    }

    @AfterEach
    void closeApp() throws TimeoutException {
        // close any dialog or alert a failed test left open, so it can't leak into the next test
        interact(() -> List.copyOf(Window.getWindows()).forEach(w -> { if (w instanceof Stage st) st.close(); else w.hide(); }));
        FxToolkit.cleanupStages();
    }

    // ---- main window --------------------------------------------------------------------

    protected Tab openTab(String title) {
        Tab tab = tabs.getTabs().stream().filter(t -> t.getText().startsWith(title)).findFirst()
                .orElseThrow(() -> new AssertionError("no tab " + title));
        interact(() -> tabs.getSelectionModel().select(tab));
        return tab;
    }

    /** Looks up a widget by id inside the selected tab (each tab reuses the same ids). */
    protected <T extends Node> T inTab(String id) {
        Node content = tabs.getSelectionModel().getSelectedItem().getContent();
        return from(content).lookup("#" + id).query();
    }

    @SuppressWarnings("unchecked")
    protected List<String> rows() {
        ListView<String> list = inTab("list");
        return List.copyOf(list.getItems());
    }

    protected void selectRow(String text) {
        ListView<String> list = inTab("list");
        int i = list.getItems().indexOf(text);
        if (i < 0) throw new AssertionError("no row '" + text + "' in " + list.getItems());
        interact(() -> { list.scrollTo(i); list.getSelectionModel().select(i); });
    }

    protected void search(String text) {
        TextField box = inTab("search");
        clickOn(box).eraseText(box.getText().length()).write(text);
    }

    protected void press(String buttonId) {
        clickOn((Node) inTab(buttonId));
        WaitForAsyncUtils.waitForFxEvents();
    }

    // ---- edit dialog --------------------------------------------------------------------

    /** The modal add/edit window currently open. */
    protected Window dialog() {
        return listTargetWindows().stream().filter(w -> w instanceof Stage && w != stage && w.isShowing()
                        && ((Stage) w).getTitle() != null && ((Stage) w).getTitle().startsWith("Add/Edit"))
                .reduce((a, b) -> b).orElseThrow(() -> new AssertionError("no edit dialog open"));
    }

    protected <T extends Node> T inDialog(String id) {
        return from(dialog().getScene().getRoot()).lookup("#" + id).query();
    }

    protected void type(String fieldId, String text) {
        TextField f = inDialog(fieldId);
        interact(() -> f.setText(""));
        clickOn(f).write(text);
    }

    /** Picks an entry of a drop-down (ChoiceBox) in the dialog by its label. */
    @SuppressWarnings("unchecked")
    protected void choose(String choiceId, String label) {
        javafx.scene.control.ChoiceBox<String> c = inDialog(choiceId);
        if (!c.getItems().contains(label)) throw new AssertionError("no '" + label + "' in " + c.getItems());
        interact(() -> c.getSelectionModel().select(label));
    }

    protected void pickDate(String pickerId, java.time.LocalDate date) {
        javafx.scene.control.DatePicker d = inDialog(pickerId);
        interact(() -> d.setValue(date));
    }

    protected void dialogPress(String id) {
        clickOn((Node) inDialog(id));
        WaitForAsyncUtils.waitForFxEvents();
    }

    protected boolean dialogOpen() {
        return listTargetWindows().stream().anyMatch(w -> w instanceof Stage && w.isShowing()
                && ((Stage) w).getTitle() != null && ((Stage) w).getTitle().startsWith("Add/Edit"));
    }

    // ---- screenshots --------------------------------------------------------------------

    protected void snapshot(Window w, String name) throws Exception {
        WritableImage[] img = new WritableImage[1];
        interact(() -> img[0] = w.getScene().getRoot().snapshot(null, null));
        File dir = new File("target/screenshots");
        dir.mkdirs();
        ImageIO.write(javafx.embed.swing.SwingFXUtils.fromFXImage(img[0], null), "png", new File(dir, name + ".png"));
    }
}
