package presentation ;

import java.util.Map ;

import javafx.scene.layout.VBox ;

/** Card showing the selected doctor. */
public class Doctor_P extends VBox {

   public void update (String lastName, String firstName, String specialty, String rpps,
         String tel, String address) {
      String name = firstName + " " + lastName ;
      Map<String, String> rows = Ui.rows () ;
      rows.put ("Specialty", Ui.orNone (specialty)) ;
      rows.put ("RPPS number", Ui.orNone (rpps)) ;
      rows.put ("Phone", Ui.orNone (tel)) ;
      rows.put ("Address", Ui.orNone (address)) ;
      Ui.fillCard (this, Ui.avatar (lastName + " " + firstName, Ui.initials (name, false), 56), "Dr " + name,
            Ui.orNone (specialty).equals ("None") ? "Doctor" : specialty, rows) ;
   }
}
