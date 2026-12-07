package presentation ;

import java.util.List ;

import controle.VisitesRecord_C ;
import javafx.collections.FXCollections ;
import javafx.collections.ObservableList ;
import javafx.scene.control.Tab ;
import javafx.stage.Stage ;
import org.kordamp.ikonli.feather.Feather ;

//-------------------------------------------------------------------------------------
// Visits screen: rows are "yyyy-mm-dd: First Last"
//-------------------------------------------------------------------------------------

public class VisitesRecord_P extends Tab {

   private ObservableList<String> names ;
   private RecordScreen screen ;
   private Stage stage ;

   public VisitesRecord_P (Stage stage) {
      this.stage = stage ;
      setText ("Visits") ;
      setClosable (false) ;
   }

   private static final RecordScreen.Spec SPEC = new RecordScreen.Spec ("Visits", "visit", "visits", Feather.CALENDAR,
         item -> RecordScreen.personRow (Ui.after (item, ": "), false, Ui.isoDate (Ui.before (item, ": "))),
         item -> "the visit of " + Ui.after (item, ": ") + " on " + Ui.isoDate (Ui.before (item, ": ")))
         .order (java.util.Comparator.<String>reverseOrder ()) ;   // newest first

   //-------------------------------------------------------------------------------------
   // (re)builds the screen with the given list; called again by the controller after each change
   //-------------------------------------------------------------------------------------
   public void initialize (VisitesRecord_C control, List<String> items) {
      names = FXCollections.observableArrayList (items) ;
      screen = new RecordScreen (SPEC, names, stage,
            () -> control.createVisite (),
            () -> control.editVisite (),
            () -> control.deleteVisite (),
            index -> control.selectVisite (index),
            () -> control.selectNoVisite ()) ;
      setContent (screen.root) ;
   }

   public Stage getStage () {
      return stage ;
   }

   public void selectNoVisite () {
      screen.list.getSelectionModel ().clearSelection () ;
      screen.showEmpty () ;
   }

   public void selectVisite (Visite_P current) {
      screen.showDetail (current) ;
   }

   public void selectVisite (String name) {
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
