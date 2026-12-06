package ui;

import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import support.AppTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static support.TestDatabase.count;
import static support.TestDatabase.scalar;

class PatientsTabTest extends AppTest {

    @BeforeEach
    void patientsTab() { openTab("Patients"); }

    @Test
    void searchFiltersTheList() {
        search("dempsey");
        assertThat(rows()).isNotEmpty().allMatch(r -> r.startsWith("Dempsey"));
        search("");
        assertThat(rows()).hasSize(12);
    }

    @Test
    void editAndDeleteNeedASelection() {
        assertThat(this.<Button>inTab("edit").isDisabled()).isTrue();
        assertThat(this.<Button>inTab("delete").isDisabled()).isTrue();
        selectRow("Knight Kate"); // nobody is attached to Kate
        assertThat(this.<Button>inTab("edit").isDisabled()).isFalse();
        assertThat(this.<Button>inTab("delete").isDisabled()).isFalse();
    }

    @Test
    void deleteIsDisabledWhenOtherPatientsAreAttached() {
        selectRow("Knight T.R."); // Katherine, Sandra, Kate and Isaiah are attached to T.R.
        assertThat(this.<Button>inTab("edit").isDisabled()).isFalse();
        assertThat(this.<Button>inTab("delete").isDisabled()).isTrue();
    }

    @Test
    void createAPatient() throws Exception {
        press("new");
        type("socialSecurityNumberField", "2900575012345");
        clickOn((RadioButton) inDialog("femaleRB"));
        interact(() -> this.<DatePicker>inDialog("datePicker").setValue(LocalDate.of(1990, 5, 12)));
        type("lastNameField", "Martin");
        type("firstNameField", "Claire");
        dialogPress("ok");

        assertThat(dialogOpen()).isFalse();
        assertThat(rows()).hasSize(13).contains("Martin Claire");
        assertThat(count("select count(*) from patient where nom = 'Martin' and prenom = 'Claire'")).isEqualTo(1);
        assertThat(scalar("select numsecu from patient where nom = 'Martin'")).isEqualTo("2900575012345");
    }

    @Test
    void editAPatient() throws Exception {
        selectRow("Knight T.R.");
        press("edit");
        type("firstNameField", "Thomas");
        dialogPress("ok");

        assertThat(rows()).contains("Knight Thomas").doesNotContain("Knight T.R.");
        assertThat(scalar("select prenom from patient where numsecu = '1560935006999'")).isEqualTo("Thomas");
        assertThat(count("select count(*) from patient")).isEqualTo(12);
    }

    @Test
    void cancelChangesNothing() throws Exception {
        selectRow("Knight T.R.");
        press("edit");
        type("firstNameField", "Nobody");
        dialogPress("cancel");

        assertThat(dialogOpen()).isFalse();
        assertThat(rows()).contains("Knight T.R.");
        assertThat(scalar("select prenom from patient where numsecu = '1560935006999'")).isEqualTo("T.R.");
    }

    @Test
    void editAfterSearchingChangesThePatientThatWasFound() throws Exception {
        // regression: the list is filtered and sorted, but the selected row's index used to be
        // looked up in the unfiltered list, so Edit/Delete could act on another patient
        search("isaiah");
        assertThat(rows()).containsExactly("Knight Isaiah");
        selectRow("Knight Isaiah");
        press("edit");
        assertThat(this.<javafx.scene.control.TextField>inDialog("firstNameField").getText()).isEqualTo("Isaiah");
        type("firstNameField", "Isaac");
        dialogPress("ok");

        assertThat(scalar("select prenom from patient where numsecu = '1100135112456'")).isEqualTo("Isaac");
        assertThat(count("select count(*) from patient where prenom in ('Isaiah', 'Isaac')")).isEqualTo(1);
    }

    @Test
    void everyRowSelectsItsOwnPatient() {
        // regression: patients sharing a last name came back from the database in no fixed order
        for (String row : rows()) {
            selectRow(row);
            press("edit");
            String shown = this.<javafx.scene.control.TextField>inDialog("lastNameField").getText() + " "
                    + this.<javafx.scene.control.TextField>inDialog("firstNameField").getText();
            dialogPress("cancel");
            assertThat(shown).as("row '%s' opens", row).isEqualTo(row);
        }
    }

    @Test
    void deleteAPatient() throws Exception {
        press("new");
        type("lastNameField", "Temp");
        type("firstNameField", "Patient");
        dialogPress("ok");
        selectRow("Temp Patient");
        assertThat(this.<Button>inTab("delete").isDisabled()).isFalse();
        press("delete");

        assertThat(count("select count(*) from patient where nom = 'Temp'")).isZero();
        assertThat(rows()).hasSize(12).doesNotContain("Temp Patient");
    }

    @Test
    void deleteCanBeCancelled() throws Exception {
        press("new");
        type("lastNameField", "Temp");
        type("firstNameField", "Patient");
        dialogPress("ok");
        selectRow("Temp Patient");
        pressDeleteThenCancel();

        assertThat(count("select count(*) from patient where nom = 'Temp'")).isEqualTo(1);
        assertThat(rows()).contains("Temp Patient");
    }

    @Test
    void dialogsSayWhetherTheyCreateOrEdit() {
        press("new");
        assertThat(((javafx.stage.Stage) dialog()).getTitle()).isEqualTo("New patient");
        dialogPress("cancel");
        selectRow("Dempsey Ellen");
        press("edit");
        assertThat(((javafx.stage.Stage) dialog()).getTitle()).isEqualTo("Edit patient");
        dialogPress("cancel");
    }

    @Test
    void selectedPatientIsShownInTheCard() {
        selectRow("Dempsey Ellen");
        javafx.scene.control.Label title = inTab("cardTitle");
        assertThat(title.getText()).isEqualTo("Ellen Dempsey");
    }

    @Test
    void darkModeCanBeSwitchedOnAndOff() {
        clickOn("#darkMode");
        assertThat(javafx.application.Application.getUserAgentStylesheet()).containsIgnoringCase("dark");
        clickOn("#darkMode");
        assertThat(javafx.application.Application.getUserAgentStylesheet()).containsIgnoringCase("light");
    }
}
