package ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import support.AppTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static support.TestDatabase.count;
import static support.TestDatabase.scalar;

class VisitsTabTest extends AppTest {

    // a visit with no prescription attached, as "yyyy-mm-dd: First Last" (the list's format)
    private static final String FREE_VISIT = "select v.date_visite || ': ' || p.prenom || ' ' || p.nom from visite v"
            + " join patient p on p.patient_id = v.patient where not exists (select 1 from prescription r"
            + " where r.medecin = v.medecin and r.patient = v.patient and r.date_visite = v.date_visite)"
            + " order by v.date_visite desc, v.medecin, v.patient limit 1";

    @BeforeEach
    void visitsTab() { openTab("Visits"); }

    @Test
    void searchFiltersTheList() {
        search("knight");
        assertThat(rows()).isNotEmpty().allMatch(r -> r.contains("Knight"));
        assertThat(rows().size()).isLessThan(33);
    }

    @Test
    void createAVisit() throws Exception {
        press("new");
        choose("patientChoice", "Ramirez Sara");
        choose("doctorChoice", doctorLabel());
        pickDate("datePicker", LocalDate.of(2026, 3, 14));
        type("priceField", "30");
        dialogPress("ok");

        assertThat(dialogOpen()).isFalse();
        assertThat(rows()).hasSize(34).contains("2026-03-14: Sara Ramirez");
        assertThat(count("select count(*) from visite where date_visite = date '2026-03-14'")).isEqualTo(1);
    }

    @Test
    void editTheVisitPrice() throws Exception {
        String row = (String) scalar(FREE_VISIT);
        selectRow(row);
        press("edit");
        type("priceField", "42.5");
        dialogPress("ok");

        assertThat(dialogOpen()).isFalse();
        assertThat(count("select count(*) from visite")).isEqualTo(33);
        String date = row.substring(0, 10);
        assertThat(((Number) scalar("select max(prix) from visite where date_visite = date '" + date + "' and prix = 42.5")))
                .as("price saved").isNotNull();
    }

    @Test
    void deleteAVisit() throws Exception {
        String row = (String) scalar(FREE_VISIT);
        selectRow(row);
        press("delete");

        assertThat(count("select count(*) from visite")).isEqualTo(32);
        assertThat(rows()).hasSize(32).doesNotContain(row);
    }

    @Test
    void renamingAPatientShowsInTheVisits() throws Exception {
        openTab("Patients");
        search("isaiah");
        selectRow("Knight Isaiah");
        press("edit");
        type("firstNameField", "Isaac");
        dialogPress("ok");

        openTab("Visits");
        assertThat(rows()).anyMatch(r -> r.endsWith("Isaac Knight")).noneMatch(r -> r.endsWith("Isaiah Knight"));
    }

    private static String doctorLabel() throws Exception {
        return (String) scalar("select nom || ' ' || prenom from medecin order by medecin_id limit 1");
    }
}
