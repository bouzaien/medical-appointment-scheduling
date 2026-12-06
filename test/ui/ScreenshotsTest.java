package ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import support.AppTest;

/**
 * Not a check: saves screenshots of each tab and of the edit dialogs to target/screenshots/.
 * Run with: mvn test -Dscreenshots -Dtest=ScreenshotsTest
 */
@EnabledIfSystemProperty(named = "screenshots", matches = ".*")
class ScreenshotsTest extends AppTest {

    @Test
    void captureTheScreens() throws Exception {
        openTab("Patients");
        selectRow("Dempsey Ellen");
        snapshot(stage, "01-patients");
        press("edit");
        snapshot(dialog(), "02-patient-dialog");
        dialogPress("cancel");

        openTab("Doctors");
        selectRow(rows().get(2));
        snapshot(stage, "03-doctors");

        openTab("Visites");
        search("dempsey");
        selectRow(rows().get(0));
        snapshot(stage, "04-visits");
        press("edit");
        snapshot(dialog(), "05-visit-dialog");
        dialogPress("cancel");

        openTab("Prescriptions");
        selectRow(rows().get(0));
        snapshot(stage, "06-prescriptions");
        press("edit");
        snapshot(dialog(), "07-prescription-dialog");
        dialogPress("cancel");
    }
}
