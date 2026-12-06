package ui;

import org.junit.jupiter.api.Test;
import support.AppTest;

import static org.assertj.core.api.Assertions.assertThat;

/** The main window opens with its four tabs, each listing the sample data. */
class SmokeTest extends AppTest {

    @Test
    void fourTabsWithTheSampleData() {
        assertThat(tabs.getTabs()).extracting(t -> t.getText())
                .containsExactly("Patients", "Doctors", "Visites médicales", "Prescriptions médicales");

        openTab("Patients");
        assertThat(rows()).hasSize(12).contains("Dempsey Justin");
        openTab("Doctors");
        assertThat(rows()).hasSize(12);
        openTab("Visites");
        assertThat(rows()).hasSize(33);
        openTab("Prescriptions");
        assertThat(rows()).hasSize(3);
    }
}
