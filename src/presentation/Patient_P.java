package presentation ;

import java.util.Map ;

import javafx.scene.layout.VBox ;

/** Card showing the selected patient. */
public class Patient_P extends VBox {

   public void update (String socialSecurityNumber, String gender, String dateOfBirth, String lastName, String firstName,
         String attachement, String referent) {
      String name = firstName + " " + lastName ;
      Map<String, String> rows = Ui.rows () ;
      rows.put ("Social security number", socialSecurityNumber) ;
      rows.put ("Gender", gender) ;
      rows.put ("Date of birth", Ui.dmyDate (dateOfBirth)) ;
      rows.put ("Family attachment", Ui.orNone (attachement == null ? null : Ui.flip (attachement))) ;
      rows.put ("Referent doctor", Ui.orNone (referent == null || referent.isBlank () ? null : "Dr " + Ui.flip (referent))) ;
      Ui.fillCard (this, Ui.avatar (lastName + " " + firstName, Ui.initials (name, false), 56), name, "Patient", rows) ;
   }
}
