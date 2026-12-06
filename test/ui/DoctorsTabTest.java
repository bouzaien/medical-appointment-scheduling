package ui;

import javafx.scene.control.Button;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import support.AppTest;

import static org.assertj.core.api.Assertions.assertThat;
import static support.TestDatabase.count;
import static support.TestDatabase.scalar;

class DoctorsTabTest extends AppTest {

    @BeforeEach
    void doctorsTab() { openTab("Doctors"); }

    @Test
    void searchFiltersTheList() {
        String last = firstDoctorLastName();
        search(last.toLowerCase());
        assertThat(rows()).isNotEmpty().allMatch(r -> r.startsWith(last));
    }

    @Test
    void createADoctor() throws Exception {
        press("new");
        type("rppsField", "10003456789");
        type("lastNameField", "Bernard");
        type("firstNameField", "Lucie");
        type("specialityField", "Pédiatre");
        type("telField", "0145678912");
        type("addressField", "12 rue de la Paix, Paris");
        dialogPress("ok");

        assertThat(dialogOpen()).isFalse();
        assertThat(rows()).hasSize(13).contains("Bernard Lucie");
        assertThat(scalar("select specialite from medecin where nom = 'Bernard'")).isEqualTo("Pédiatre");
    }

    @Test
    void editADoctor() throws Exception {
        String last = firstDoctorLastName();
        String first = (String) scalar("select prenom from medecin where nom = ? order by medecin_id limit 1", last);
        selectRow(last + " " + first);
        press("edit");
        type("telField", "0600000000");
        dialogPress("ok");

        assertThat(scalar("select telephone from medecin where nom = ? and prenom = ?", last, first)).isEqualTo("0600000000");
        assertThat(count("select count(*) from medecin")).isEqualTo(12);
    }

    @Test
    void deleteADoctorWithoutPatientsOrVisits() throws Exception {
        press("new");
        type("rppsField", "10009999999");
        type("lastNameField", "Temp");
        type("firstNameField", "Doc");
        dialogPress("ok");
        selectRow("Temp Doc");
        assertThat(this.<Button>inTab("delete").isDisabled()).isFalse();
        press("delete");

        assertThat(rows()).hasSize(12).doesNotContain("Temp Doc");
        assertThat(count("select count(*) from medecin where nom = 'Temp'")).isZero();
    }

    @Test
    void deleteIsDisabledForAReferentDoctor() throws Exception {
        String last = (String) scalar("select m.nom from medecin m join patient p on p.medecin_referent = m.medecin_id order by m.medecin_id limit 1");
        String first = (String) scalar("select prenom from medecin where nom = ? order by medecin_id limit 1", last);
        selectRow(last + " " + first);
        assertThat(this.<Button>inTab("delete").isDisabled()).isTrue();
    }

    @Test
    void everyRowSelectsItsOwnDoctor() {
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
    void editAfterSearchingChangesTheDoctorThatWasFound() throws Exception {
        String last = (String) scalar("select nom from medecin order by medecin_id desc limit 1");
        String first = (String) scalar("select prenom from medecin order by medecin_id desc limit 1");
        search(first.toLowerCase());
        selectRow(last + " " + first);
        press("edit");
        type("telField", "0611111111");
        dialogPress("ok");
        assertThat(scalar("select telephone from medecin where nom = ? and prenom = ?", last, first)).isEqualTo("0611111111");
    }

    private static String firstDoctorLastName() {
        try { return (String) scalar("select nom from medecin order by medecin_id limit 1"); }
        catch (Exception e) { throw new RuntimeException(e); }
    }
}
