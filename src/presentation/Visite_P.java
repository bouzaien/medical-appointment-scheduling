package presentation ;

import java.util.Date ;
import java.util.Map ;

import javafx.scene.layout.VBox ;
import org.kordamp.ikonli.feather.Feather ;

/** Card showing the selected visit. Names arrive as "Last First". */
public class Visite_P extends VBox {

   public void update (String doctor, String patient, float price, Date date) {
      String patientName = patient == null || patient.isBlank () ? "Unknown patient" : Ui.flip (patient) ;
      Map<String, String> rows = Ui.rows () ;
      rows.put ("Patient", patientName) ;
      rows.put ("Doctor", doctor == null || doctor.isBlank () ? "None" : "Dr " + Ui.flip (doctor)) ;
      rows.put ("Date", Ui.date (date)) ;
      rows.put ("Price", String.format (java.util.Locale.ENGLISH, "%.2f €", price)) ;
      Ui.fillCard (this, Ui.iconBadge (Feather.CALENDAR, 56), "Visit of " + patientName, Ui.date (date), rows) ;
   }
}
