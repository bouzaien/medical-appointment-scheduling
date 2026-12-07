package app ;

import controle.PatientsRecord_C;
import controle.PrescriptionsRecord_C ;
import controle.DoctorRecord_C;
import controle.VisitesRecord_C;
import javafx.application.Application;
import javafx.scene.Scene;
import atlantafx.base.theme.PrimerDark ;
import atlantafx.base.theme.PrimerLight ;
import javafx.scene.Parent ;
import javafx.scene.control.Label ;
import javafx.scene.control.Tab ;
import javafx.scene.control.TabPane ;
import javafx.scene.control.ToggleButton ;
import javafx.scene.control.ToggleGroup ;
import javafx.scene.layout.BorderPane ;
import javafx.scene.layout.Priority ;
import javafx.scene.layout.Region ;
import javafx.scene.layout.VBox ;
import org.kordamp.ikonli.feather.Feather ;
import org.kordamp.ikonli.javafx.FontIcon ;
import presentation.Ui ;
import javafx.stage.Stage;
import metier.PatientsRecord;
import presentation.PatientsRecord_P ;
import presentation.PrescriptionsRecord_P ;
import metier.DoctorsRecord;
import presentation.DoctorsRecord_P ;
import rdv.PrescriptionsRecord ;
import rdv.VisitesRecord;
import presentation.VisitesRecord_P ;

public class Main extends Application {

   public static void main (String [] args) {
      launch (args) ;
   }

   @Override
   public void start (Stage primaryStage) throws Exception {
      primaryStage.setScene (new Scene (buildRoot (primaryStage), 1240, 760)) ;
      primaryStage.setTitle ("Medical Practice") ;
      primaryStage.setMinWidth (1040) ;
      primaryStage.setMinHeight (640) ;
      primaryStage.show () ;
   }

   /** Light or dark theme for every window of the app. */
   public static void setDark (boolean dark) {
      Application.setUserAgentStylesheet (dark ? new PrimerDark ().getUserAgentStylesheet ()
            : new PrimerLight ().getUserAgentStylesheet ()) ;
   }

   /**
    * Builds the main window content: a sidebar to switch between the four records and,
    * next to it, one tab per record (the tab headers are hidden: the sidebar replaces them).
    * Also used by the UI tests, which find the TabPane by its id "tabs".
    */
   /** True when the system is set to dark mode. */
   static boolean systemDark () {
      try {
         return javafx.application.Platform.getPreferences ().getColorScheme () == javafx.application.ColorScheme.DARK ;
      } catch (RuntimeException | Error e) {
         return false ;
      }
   }

   public static Parent buildRoot (Stage primaryStage) {
      boolean startDark = systemDark () ;
      setDark (startDark) ;

      PatientsRecord_C patientsRecord_C = new PatientsRecord_C (new PatientsRecord (), new PatientsRecord_P (primaryStage)) ;
      DoctorRecord_C doctorsRecord_C = new DoctorRecord_C (new DoctorsRecord (), new DoctorsRecord_P (primaryStage)) ;
      VisitesRecord_C visitesRecord_C = new VisitesRecord_C (new VisitesRecord () , new VisitesRecord_P (primaryStage)) ;
      PrescriptionsRecord_C prescriptionsRecord_C = new PrescriptionsRecord_C (new PrescriptionsRecord () , new PrescriptionsRecord_P (primaryStage)) ;

      TabPane tabs = new TabPane () ;
      tabs.getTabs ().addAll (patientsRecord_C.getPresentation (), doctorsRecord_C.getPresentation (),
            visitesRecord_C.getPresentation (), prescriptionsRecord_C.getPresentation ()) ;
      tabs.setId ("tabs") ;
      tabs.getStyleClass ().add ("app-tabs") ;

      // ---- sidebar ----
      Label brand = new Label ("Medical Practice", new FontIcon (Feather.HEART)) ;
      brand.getStyleClass ().add ("brand") ;
      VBox sidebar = new VBox (4, brand) ;
      sidebar.getStyleClass ().add ("sidebar") ;

      ToggleGroup nav = new ToggleGroup () ;
      Feather [] icons = {Feather.USERS, Feather.ACTIVITY, Feather.CALENDAR, Feather.FILE_TEXT} ;
      for (int i = 0 ; i < tabs.getTabs ().size () ; i++) {
         Tab tab = tabs.getTabs ().get (i) ;
         ToggleButton item = new ToggleButton (tab.getText (), new FontIcon (icons [i])) ;
         item.setId ("nav" + tab.getText ()) ;
         item.getStyleClass ().add ("nav-item") ;
         item.setMaxWidth (Double.MAX_VALUE) ;
         item.setUserData (tab) ;
         item.setToggleGroup (nav) ;
         sidebar.getChildren ().add (item) ;
      }
      // sidebar and tabs stay in step, whichever one changes
      nav.selectedToggleProperty ().addListener ((obs, old, now) -> {
         if (now == null) {
            nav.selectToggle (old) ;   // one entry is always selected
         } else {
            tabs.getSelectionModel ().select ((Tab) now.getUserData ()) ;
         }
      }) ;
      // each screen reloads its list when opened, so a change made elsewhere (a patient renamed,
      // a visit added) shows up everywhere
      Runnable [] refresh = {patientsRecord_C::refresh, doctorsRecord_C::refresh, visitesRecord_C::refresh, prescriptionsRecord_C::refresh} ;
      tabs.getSelectionModel ().selectedItemProperty ().addListener ((obs, old, tab) -> {
         nav.getToggles ().stream ().filter (t -> t.getUserData () == tab).findFirst ().ifPresent (nav::selectToggle) ;
         int i = tabs.getTabs ().indexOf (tab) ;
         if (old != null && i >= 0) {
            refresh [i].run () ;
         }
      }) ;
      nav.selectToggle (nav.getToggles ().get (0)) ;

      Region spacer = new Region () ;
      VBox.setVgrow (spacer, Priority.ALWAYS) ;
      ToggleButton dark = new ToggleButton ("Dark mode", new FontIcon (Feather.MOON)) ;
      dark.setId ("darkMode") ;
      dark.getStyleClass ().add ("nav-item") ;
      dark.setMaxWidth (Double.MAX_VALUE) ;
      dark.selectedProperty ().addListener ((obs, old, on) -> {
         setDark (on) ;
         dark.setText (on ? "Light mode" : "Dark mode") ;
         dark.setGraphic (new FontIcon (on ? Feather.SUN : Feather.MOON)) ;
      }) ;
      dark.setSelected (startDark) ;   // starts from the system setting; the switch overrides it
      sidebar.getChildren ().addAll (spacer, dark) ;

      BorderPane root = new BorderPane (tabs) ;
      root.setLeft (sidebar) ;
      root.getStylesheets ().add (Ui.stylesheet ()) ;

      // keyboard shortcuts: Ctrl+1..4 switch screens, Ctrl+N new record, Ctrl+F search
      // (Enter and Delete on the list are handled by each screen)
      for (int i = 0 ; i < nav.getToggles ().size () ; i++) {
         ToggleButton item = (ToggleButton) nav.getToggles ().get (i) ;
         item.setTooltip (new javafx.scene.control.Tooltip (item.getText () + " (" + Ui.shortcut (String.valueOf (i + 1)) + ")")) ;
      }
      root.sceneProperty ().addListener ((obs, old, scene) -> {
         if (scene == null) {
            return ;
         }
         for (int i = 0 ; i < nav.getToggles ().size () ; i++) {
            javafx.scene.control.Toggle t = nav.getToggles ().get (i) ;
            scene.getAccelerators ().put (javafx.scene.input.KeyCombination.keyCombination ("Shortcut+" + (i + 1)), () -> nav.selectToggle (t)) ;
         }
         scene.getAccelerators ().put (javafx.scene.input.KeyCombination.keyCombination ("Shortcut+N"), () -> {
            javafx.scene.Node b = tabs.getSelectionModel ().getSelectedItem ().getContent ().lookup ("#new") ;
            if (b instanceof javafx.scene.control.Button && ! b.isDisabled ()) {
               ((javafx.scene.control.Button) b).fire () ;
            }
         }) ;
         scene.getAccelerators ().put (javafx.scene.input.KeyCombination.keyCombination ("Shortcut+F"), () -> {
            javafx.scene.Node s = tabs.getSelectionModel ().getSelectedItem ().getContent ().lookup ("#search") ;
            if (s != null) {
               s.requestFocus () ;
            }
         }) ;
      }) ;
      return root ;
   }
}
