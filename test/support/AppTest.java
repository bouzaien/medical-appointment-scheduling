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
            javafx.scene.Parent root = Main.buildRoot(s);
            tabs = (TabPane) root.lookup("#tabs");
            s.setScene(new Scene(root, 1240, 720));
            s.setTitle("Medical Practice");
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

    /** Opens a record screen by clicking its entry in the sidebar. */
    protected Tab openTab(String title) {
        Tab tab = tabs.getTabs().stream().filter(t -> t.getText().startsWith(title)).findFirst()
                .orElseThrow(() -> new AssertionError("no tab " + title));
        clickOn("#nav" + tab.getText());
        WaitForAsyncUtils.waitForFxEvents();
        if (tabs.getSelectionModel().getSelectedItem() != tab) throw new AssertionError("sidebar did not open " + title);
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

    /** Clicks a button of the current screen; Delete is confirmed in the dialog that follows. */
    protected void press(String buttonId) {
        clickOn((Node) inTab(buttonId));
        WaitForAsyncUtils.waitForFxEvents();
        if (buttonId.equals("delete")) answerDeleteConfirmation(true);
    }

    /** Clicks Delete, then the confirmation's Delete or Cancel button. */
    protected void answerDeleteConfirmation(boolean confirm) {
        Node button = lookup(confirm ? "#confirmDelete" : "#cancelDelete").tryQuery()
                .orElseThrow(() -> new AssertionError("no delete confirmation shown"));
        clickOn(button);
        WaitForAsyncUtils.waitForFxEvents();
    }

    protected void pressDeleteThenCancel() {
        clickOn((Node) inTab("delete"));
        WaitForAsyncUtils.waitForFxEvents();
        answerDeleteConfirmation(false);
    }

    // ---- edit dialog --------------------------------------------------------------------

    /** The add/edit dialog currently open ("New patient", "Edit visit"...). */
    protected Window dialog() {
        return listTargetWindows().stream().filter(AppTest::isEditDialog)
                .reduce((a, b) -> b).orElseThrow(() -> new AssertionError("no edit dialog open"));
    }

    private static boolean isEditDialog(Window w) {
        return w instanceof Stage && w.isShowing() && w.getProperties().containsKey(presentation.Ui.EDIT_DIALOG);
    }

    /** The message shown in the open dialog when saving failed, or null. */
    protected String dialogError() {
        javafx.scene.control.Label error = inDialog("formError");
        return error.isVisible() ? error.getText() : null;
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
        return listTargetWindows().stream().anyMatch(AppTest::isEditDialog);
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
