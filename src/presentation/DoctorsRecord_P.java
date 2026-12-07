package presentation ;

import java.util.List ;

import controle.DoctorRecord_C ;
import javafx.collections.FXCollections ;
import javafx.collections.ObservableList ;
import javafx.scene.control.Tab ;
import javafx.stage.Stage ;
import org.kordamp.ikonli.feather.Feather ;

//-------------------------------------------------------------------------------------
// Doctors screen: searchable list and the selected doctor's card
//-------------------------------------------------------------------------------------

public class DoctorsRecord_P extends Tab {

   private ObservableList<String> names ;
   private RecordScreen screen ;
   private Stage stage ;

   public DoctorsRecord_P (Stage stage) {
      this.stage = stage ;
      setText ("Doctors") ;
      setClosable (false) ;
   }

   private static final RecordScreen.Spec SPEC = new RecordScreen.Spec ("Doctors", "doctor", "doctors", Feather.ACTIVITY,
         name -> RecordScreen.personRow (name, true, null),
         name -> "Dr " + Ui.flip (name)) ;

   //-------------------------------------------------------------------------------------
   // (re)builds the screen with the given list; called again by the controller after each change
   //-------------------------------------------------------------------------------------
   public void initialize (DoctorRecord_C control, List<String> items) {
      names = FXCollections.observableArrayList (items) ;
      screen = new RecordScreen (SPEC, names, stage,
            () -> control.createDoctor (),
            () -> control.editDoctor (),
            () -> control.deleteDoctor (),
            index -> control.selectDoctor (index),
            () -> control.selectNoDoctor ()) ;
      setContent (screen.root) ;
   }

   public Stage getStage () {
      return stage ;
   }

   public void selectNoDoctor () {
      screen.list.getSelectionModel ().clearSelection () ;
      screen.showEmpty () ;
   }

   public void selectDoctor (Doctor_P current) {
      screen.showDetail (current) ;
   }

   public void selectDoctor (String name) {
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
