package presentation ;

import java.util.List ;

import controle.PatientsRecord_C ;
import javafx.collections.FXCollections ;
import javafx.collections.ObservableList ;
import javafx.scene.control.Tab ;
import javafx.stage.Stage ;
import org.kordamp.ikonli.feather.Feather ;

//-------------------------------------------------------------------------------------
// Patients screen: searchable list and the selected patient's card
//-------------------------------------------------------------------------------------

public class PatientsRecord_P extends Tab {

   private ObservableList<String> names ;
   private RecordScreen screen ;
   private Stage stage ;

   public PatientsRecord_P (Stage stage) {
      this.stage = stage ;
      setText ("Patients") ;
      setClosable (false) ;
   }

   private static final RecordScreen.Spec SPEC = new RecordScreen.Spec ("Patients", "patient", "patients", Feather.USERS,
         name -> RecordScreen.personRow (name, true, null),
         name -> Ui.flip (name)) ;

   //-------------------------------------------------------------------------------------
   // (re)builds the screen with the given list; called again by the controller after each change
   //-------------------------------------------------------------------------------------
   public void initialize (PatientsRecord_C control, List<String> items) {
      names = FXCollections.observableArrayList (items) ;
      screen = new RecordScreen (SPEC, names, stage,
            () -> control.createPatient (),
            () -> control.editPatient (),
            () -> control.deletePatient (),
            index -> control.selectPatient (index),
            () -> control.selectNoPatient ()) ;
      setContent (screen.root) ;
   }

   public Stage getStage () {
      return stage ;
   }

   public void selectNoPatient () {
      screen.list.getSelectionModel ().clearSelection () ;
      screen.showEmpty () ;
   }

   public void selectPatient (Patient_P current) {
      screen.showDetail (current) ;
   }

   public void selectPatient (String name) {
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
