package ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import support.AppTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static support.TestDatabase.count;
import static support.TestDatabase.scalar;

class PrescriptionsTabTest extends AppTest {

    @BeforeEach
    void prescriptionsTab() { openTab("Prescriptions"); }

    @Test
    void listsThePrescriptions() {
        assertThat(rows()).hasSize(3).anyMatch(r -> r.endsWith(": ventoline"));
    }

    @Test
    void searchFiltersTheList() {
        search("doliprane");
        assertThat(rows()).hasSize(1).allMatch(r -> r.endsWith("doliprane 500"));
    }

    @Test
    void createAPrescriptionForAnExistingVisit() throws Exception {
        // prescriptions belong to a visit: same doctor, patient and date
        Object[] v = visitWithoutPrescription();
        press("new");
        type("medicamentField", "amoxicilline");
        type("posologieField", "3");
        type("dureeField", "7");
        type("modalitesField", "matin et soir");
        pickDate("datePicker", (LocalDate) v[0]);
        choose("patientChoice", (String) v[1]);
        choose("doctorChoice", (String) v[2]);
        dialogPress("ok");

        assertThat(dialogOpen()).isFalse();
        assertThat(rows()).hasSize(4).anyMatch(r -> r.endsWith(": amoxicilline"));
        assertThat(count("select count(*) from prescription where medicament = 'amoxicilline' and duree = 7")).isEqualTo(1);
    }

    @Test
    void invalidNumbersShowAnErrorInsteadOfClosing() throws Exception {
        Object[] v = visitWithoutPrescription();
        press("new");
        type("medicamentField", "amoxicilline");
        type("posologieField", "trois");
        type("dureeField", "7");
        pickDate("datePicker", (LocalDate) v[0]);
        choose("patientChoice", (String) v[1]);
        choose("doctorChoice", (String) v[2]);
        dialogPress("ok");

        assertThat(dialogOpen()).as("dialog stays open").isTrue();
        assertThat(dialogError()).isEqualTo("Please enter valid numbers.");
        assertThat(count("select count(*) from prescription")).isEqualTo(3);
    }

    @Test
    void editADosage() throws Exception {
        String row = rows().stream().filter(r -> r.endsWith(": becotide")).findFirst().orElseThrow();
        selectRow(row);
        press("edit");
        type("dureeField", "90");
        dialogPress("ok");

        assertThat(scalar("select duree from prescription where medicament = 'becotide'")).isEqualTo(90);
        assertThat(count("select count(*) from prescription")).isEqualTo(3);
    }

    @Test
    void deleteAPrescription() throws Exception {
        String row = rows().stream().filter(r -> r.endsWith(": ventoline")).findFirst().orElseThrow();
        selectRow(row);
        press("delete");

        assertThat(count("select count(*) from prescription where medicament = 'ventoline'")).isZero();
        assertThat(rows()).hasSize(2).doesNotContain(row);
    }

    /** date, patient label ("First Last") and doctor label ("First Last") of a visit with no prescription. */
    private static Object[] visitWithoutPrescription() throws Exception {
        String q = " from visite v join patient p on p.patient_id = v.patient join medecin m on m.medecin_id = v.medecin"
                + " where not exists (select 1 from prescription r where r.medecin = v.medecin and r.patient = v.patient"
                + " and r.date_visite = v.date_visite) order by v.date_visite, v.medecin, v.patient limit 1";
        return new Object[] {
                ((java.sql.Date) scalar("select v.date_visite" + q)).toLocalDate(),
                scalar("select p.prenom || ' ' || p.nom" + q),
                scalar("select m.prenom || ' ' || m.nom" + q)};
    }
}
