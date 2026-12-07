package presentation ;

import java.util.Date ;
import java.util.Map ;

import javafx.scene.layout.VBox ;
import org.kordamp.ikonli.feather.Feather ;
import rdv.Visite ;

/** Card showing the selected prescription. */
public class Prescription_P extends VBox {

   public void update (String medicament, Visite visite, Date date, int duree, float posologie,
         String modalites) {
      Map<String, String> rows = Ui.rows () ;
      rows.put ("Patient", visite.getPatient ().getFirstName () + " " + visite.getPatient ().getLastName ()) ;
      rows.put ("Prescribed by", "Dr " + visite.getDoctor ().getFirstName () + " " + visite.getDoctor ().getLastName ()) ;
      rows.put ("Visit date", Ui.date (date)) ;
      rows.put ("Dosage", Ui.number (posologie)) ;
      rows.put ("Duration", duree + (duree == 1 ? " day" : " days")) ;
      rows.put ("Instructions", Ui.orNone (modalites)) ;
      Ui.fillCard (this, Ui.iconBadge (Feather.FILE_TEXT, 56), Ui.capitalize (medicament), "Prescription", rows) ;
   }
}
