package presentation ;

import java.util.List ;

import controle.PrescriptionsRecord_C ;
import javafx.collections.FXCollections ;
import javafx.collections.ObservableList ;
import javafx.scene.control.Tab ;
import javafx.stage.Stage ;
import org.kordamp.ikonli.feather.Feather ;
import dao.MedicalRecordException ;

//-------------------------------------------------------------------------------------
// Prescriptions screen: rows are "yyyy-mm-dd - First Last: medication"
//-------------------------------------------------------------------------------------

public class PrescriptionsRecord_P extends Tab {

   private ObservableList<String> names ;
   private RecordScreen screen ;
   private Stage stage ;

   public PrescriptionsRecord_P (Stage stage) {
      this.stage = stage ;
      setText ("Prescriptions") ;
      setClosable (false) ;
   }

   private static final RecordScreen.Spec SPEC = new RecordScreen.Spec ("Prescriptions", "prescription", "prescriptions", Feather.FILE_TEXT,
         item -> RecordScreen.iconRow (Feather.FILE_TEXT, Ui.capitalize (Ui.after (item, ": ")),
               Ui.after (Ui.before (item, ": "), " - ") + " \u00b7 " + Ui.isoDate (Ui.before (item, " - "))),
         item -> "the prescription of " + Ui.after (item, ": ") + " for " + Ui.after (Ui.before (item, ": "), " - "))
         .order (java.util.Comparator.<String>reverseOrder ()) ;   // newest first

   //-------------------------------------------------------------------------------------
   // (re)builds the screen with the given list; called again by the controller after each change
   //-------------------------------------------------------------------------------------
   public void initialize (PrescriptionsRecord_C control, List<String> items) {
      names = FXCollections.observableArrayList (items) ;
      screen = new RecordScreen (SPEC, names, stage,
            () -> { try { control.createPrescription () ; } catch (MedicalRecordException e) { e.printStackTrace () ; } },
            () -> { try { control.editPrescription () ; } catch (MedicalRecordException e) { e.printStackTrace () ; } },
            () -> control.deletePrescription (),
            index -> control.selectPrescription (index),
            () -> control.selectNoPrescription ()) ;
      setContent (screen.root) ;
   }

   public Stage getStage () {
      return stage ;
   }

   public void selectNoPrescription () {
      screen.list.getSelectionModel ().clearSelection () ;
      screen.showEmpty () ;
   }

   public void selectPrescription (Prescription_P current) {
      screen.showDetail (current) ;
   }

   public void selectPrescription (String name) {
      screen.list.getSelectionModel ().select (name) ;
   }

   public void enableActionOnSelection () {
      screen.editButton.setDisable (false) ;
      screen.deleteButton.setDisable (false) ;
   }

   public void disableActionOnSelection () {
      screen.editButton.setDisable (true) ;
      screen.deleteButton.setDisable (true) ;
   }

   public void disableDeleteOnSelection () {
      screen.deleteButton.setDisable (true) ;
   }

   public List<String> getNames () {
      return names ;
   }
}
