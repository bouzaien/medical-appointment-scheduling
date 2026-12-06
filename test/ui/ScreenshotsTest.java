package ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import support.AppTest;

/**
 * Not a check: saves screenshots of each screen and of the edit dialogs to target/screenshots/,
 * in light mode and in dark mode. Run with: mvn test -Dscreenshots -Dtest=ScreenshotsTest
 */
@EnabledIfSystemProperty(named = "screenshots", matches = ".*")
class ScreenshotsTest extends AppTest {

    @Test
    void captureTheScreens() throws Exception {
        capture("");
        clickOn("#darkMode");
        capture("dark-");
    }

    private void capture(String prefix) throws Exception {
        openTab("Patients");
        selectRow("Dempsey Ellen");
        snapshot(stage, prefix + "01-patients");
        press("edit");
        snapshot(dialog(), prefix + "02-patient-dialog");
        dialogPress("cancel");

        openTab("Doctors");
        selectRow(rows().get(2));
        snapshot(stage, prefix + "03-doctors");

        openTab("Visits");
        search("dempsey");
        selectRow(rows().get(0));
        snapshot(stage, prefix + "04-visits");
        press("new");
        snapshot(dialog(), prefix + "05-visit-dialog");
        dialogPress("cancel");
        search("");

        openTab("Prescriptions");
        selectRow(rows().get(0));
        snapshot(stage, prefix + "06-prescriptions");
        press("edit");
        snapshot(dialog(), prefix + "07-prescription-dialog");
        dialogPress("cancel");

        openTab("Patients");
        selectRow("Dempsey Ellen");
        clickOn((javafx.scene.Node) inTab("delete"));
        org.testfx.util.WaitForAsyncUtils.waitForFxEvents();
        snapshot(lookup("#confirmDelete").query().getScene().getWindow(), prefix + "08-delete-confirmation");
        answerDeleteConfirmation(false);
    }
}
