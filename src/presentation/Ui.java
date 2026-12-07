package presentation ;

import java.text.SimpleDateFormat ;
import java.time.LocalDate ;
import java.time.format.DateTimeFormatter ;
import java.util.ArrayList ;
import java.util.Date ;
import java.util.LinkedHashMap ;
import java.util.List ;
import java.util.Locale ;
import java.util.Map ;

import atlantafx.base.theme.Styles ;
import javafx.geometry.Pos ;
import javafx.scene.Node ;
import javafx.scene.Scene ;
import javafx.scene.control.Alert ;
import javafx.scene.control.Button ;
import javafx.scene.control.ButtonBar ;
import javafx.scene.control.ButtonType ;
import javafx.scene.control.DatePicker ;
import javafx.scene.control.Label ;
import javafx.scene.layout.ColumnConstraints ;
import javafx.scene.layout.GridPane ;
import javafx.scene.layout.HBox ;
import javafx.scene.layout.Priority ;
import javafx.scene.layout.Region ;
import javafx.scene.layout.StackPane ;
import javafx.scene.layout.VBox ;
import javafx.scene.paint.Color ;
import javafx.scene.shape.Circle ;
import javafx.stage.Stage ;
import javafx.stage.Window ;
import javafx.util.StringConverter ;

import org.kordamp.ikonli.Ikon ;
import org.kordamp.ikonli.javafx.FontIcon ;

/** Small helpers shared by the screens: avatars, dates, edit dialogs and confirmations. */
public final class Ui {

   private Ui () {
   }

   public static String stylesheet () {
      return Ui.class.getResource ("/app/app.css").toExternalForm () ;
   }

   public static FontIcon icon (Ikon ikon) {
      return new FontIcon (ikon) ;
   }

   // ---- avatars --------------------------------------------------------------------------

   private static final String [] PALETTE = {"#2563EB", "#0D9488", "#7C3AED", "#DB2777", "#EA580C", "#16A34A", "#0891B2", "#9333EA"} ;

   /** A coloured circle with initials; the colour is stable for a given name. */
   public static Node avatar (String name, String initials, double size) {
      Circle circle = new Circle (size / 2, Color.web (PALETTE [Math.floorMod (name.hashCode (), PALETTE.length)])) ;
      Label text = new Label (initials) ;
      text.getStyleClass ().add ("avatar-text") ;
      text.setStyle ("-fx-font-size: " + Math.round (size * 0.38) + "px;") ;
      StackPane avatar = new StackPane (circle, text) ;
      avatar.setMinSize (size, size) ;
      avatar.setMaxSize (size, size) ;
      return avatar ;
   }

   /** An icon in a soft rounded square, for records that are not people. */
   public static Node iconBadge (Ikon ikon, double size) {
      StackPane badge = new StackPane (icon (ikon)) ;
      badge.getStyleClass ().add ("icon-badge") ;
      badge.setMinSize (size, size) ;
      badge.setMaxSize (size, size) ;
      return badge ;
   }

   /** Initials of a name written "First Last" (or "Last First" when lastFirst is set). */
   public static String initials (String name, boolean lastFirst) {
      String [] words = name == null ? new String [0] : name.trim ().split ("\\s+") ;
      if (words.length == 0 || words [0].isEmpty ()) {
         return "?" ;
      }
      if (words.length == 1) {
         return words [0].substring (0, 1).toUpperCase () ;
      }
      String first = lastFirst ? words [1] : words [0] ;
      String last = lastFirst ? words [0] : words [1] ;
      return (first.substring (0, 1) + last.substring (0, 1)).toUpperCase () ;
   }

   // ---- text -----------------------------------------------------------------------------

   private static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern ("d MMM yyyy", Locale.ENGLISH) ;

   public static String date (LocalDate date) {
      return date == null ? "" : date.format (LONG) ;
   }

   public static String date (Date date) {
      if (date == null) {
         return "" ;
      }
      return new SimpleDateFormat ("d MMM yyyy", Locale.ENGLISH).format (date) ;
   }

   /** "2018-01-02" as "2 Jan 2018"; anything else is returned unchanged. */
   public static String isoDate (String iso) {
      try {
         return date (LocalDate.parse (iso.trim ())) ;
      } catch (RuntimeException e) {
         return iso ;
      }
   }

   /** "01/02/2008" (day/month/year) as "1 Feb 2008". */
   public static String dmyDate (String dmy) {
      if (dmy == null || dmy.isBlank ()) {
         return "" ;
      }
      try {
         String [] p = dmy.split ("/") ;
         return date (LocalDate.of (Integer.parseInt (p [2]), Integer.parseInt (p [1]), Integer.parseInt (p [0]))) ;
      } catch (RuntimeException e) {
         return dmy ;
      }
   }

   /** 8.0 as "8", 2.5 as "2.5". */
   public static String number (float value) {
      return value == Math.rint (value) ? Long.toString ((long) value) : Float.toString (value) ;
   }

   public static String capitalize (String s) {
      return s == null || s.isEmpty () ? "" : s.substring (0, 1).toUpperCase () + s.substring (1) ;
   }

   /** Text after the first {@code sep} (the whole text if absent). */
   public static String after (String s, String sep) {
      int i = s.indexOf (sep) ;
      return i < 0 ? s : s.substring (i + sep.length ()) ;
   }

   /** Text before the first {@code sep} (the whole text if absent). */
   public static String before (String s, String sep) {
      int i = s.indexOf (sep) ;
      return i < 0 ? s : s.substring (0, i) ;
   }

   /** "Dempsey Ellen" (last first) as "Ellen Dempsey". */
   public static String flip (String lastFirst) {
      String [] w = lastFirst.trim ().split ("\\s+", 2) ;
      return w.length < 2 ? lastFirst : w [1] + " " + w [0] ;
   }

   public static String orNone (String s) {
      return s == null || s.isBlank () || s.equals ("null") ? "None" : s ;
   }

   // ---- detail cards ---------------------------------------------------------------------

   /** A card: avatar, title and subtitle on top, then label / value rows. */
   public static void fillCard (VBox card, Node avatar, String title, String subtitle, Map<String, String> rows) {
      card.getChildren ().clear () ;
      card.getStyleClass ().setAll ("detail-card") ;
      Label titleLabel = new Label (title) ;
      titleLabel.getStyleClass ().addAll (Styles.TITLE_3, "card-title") ;
      titleLabel.setId ("cardTitle") ;
      Label subtitleLabel = new Label (subtitle) ;
      subtitleLabel.getStyleClass ().add (Styles.TEXT_MUTED) ;
      HBox header = new HBox (16, avatar, new VBox (2, titleLabel, subtitleLabel)) ;
      header.setAlignment (Pos.CENTER_LEFT) ;

      GridPane grid = new GridPane () ;
      grid.getStyleClass ().add ("card-rows") ;
      grid.setHgap (24) ;
      grid.setVgap (12) ;
      ColumnConstraints labels = new ColumnConstraints () ;
      labels.setMinWidth (150) ;
      ColumnConstraints values = new ColumnConstraints () ;
      values.setHgrow (Priority.ALWAYS) ;
      grid.getColumnConstraints ().addAll (labels, values) ;
      int row = 0 ;
      for (Map.Entry<String, String> e : rows.entrySet ()) {
         Label key = new Label (e.getKey ()) ;
         key.getStyleClass ().add (Styles.TEXT_MUTED) ;
         Label value = new Label (e.getValue ()) ;
         value.setWrapText (true) ;
         grid.addRow (row++, key, value) ;
      }
      card.getChildren ().addAll (header, grid) ;
      card.setMaxHeight (Region.USE_PREF_SIZE) ;
   }

   public static Map<String, String> rows () {
      return new LinkedHashMap<String, String> () ;
   }

   // ---- edit dialogs ---------------------------------------------------------------------

   /** "Ctrl+N" (or "⌘N" on a Mac), as the platform writes shortcuts. */
   public static String shortcut (String key) {
      return javafx.scene.input.KeyCombination.keyCombination ("Shortcut+" + key).getDisplayText () ;
   }

   /** A drop-down of people: the record keeps "Last First", the list shows "First Last". */
   public static void personChoice (javafx.scene.control.ChoiceBox<String> choice) {
      choice.setConverter (new StringConverter<String> () {
         @Override
         public String toString (String lastFirst) {
            return lastFirst == null ? "" : flip (lastFirst) ;
         }

         @Override
         public String fromString (String s) {
            return s ;
         }
      }) ;
   }

   private static final String HEADING = "ui.heading" ;
   private static final String ERROR = "ui.error" ;
   public static final String EDIT_DIALOG = "ui.editDialog" ;

   /**
    * Lays out an add/edit dialog: a heading, the fields of {@code fields} (a grid of label / field rows)
    * placed two per line with the label above, an error line, and Cancel / Save buttons.
    * {@code order} lists the labels in the order the fields should appear.
    */
   public static void formDialog (Stage dialog, GridPane fields, Button save, Button cancel, String... order) {
      // collect label -> field from the original rows
      Map<String, Node> byLabel = new LinkedHashMap<String, Node> () ;
      Map<Integer, Label> labelOfRow = new LinkedHashMap<Integer, Label> () ;
      List<Node> children = new ArrayList<Node> (fields.getChildren ()) ;
      for (Node n : children) {
         Integer col = GridPane.getColumnIndex (n) ;
         if ((col == null || col == 0) && n instanceof Label) {
            labelOfRow.put (rowOf (n), (Label) n) ;
         }
      }
      for (Node n : children) {
         Integer col = GridPane.getColumnIndex (n) ;
         if (col != null && col == 1) {
            Label l = labelOfRow.get (rowOf (n)) ;
            byLabel.put (l == null ? "" : l.getText (), n) ;
         }
      }
      fields.getChildren ().clear () ;

      List<String> labels = new ArrayList<String> (List.of (order)) ;
      for (String l : byLabel.keySet ()) {
         if (! labels.contains (l)) {
            labels.add (l) ;
         }
      }
      GridPane form = new GridPane () ;
      form.setHgap (16) ;
      form.setVgap (14) ;
      for (int i = 0 ; i < 2 ; i++) {
         ColumnConstraints c = new ColumnConstraints () ;
         c.setPercentWidth (50) ;
         form.getColumnConstraints ().add (c) ;
      }
      int i = 0 ;
      for (String l : labels) {
         Node field = byLabel.get (l) ;
         if (field == null) {
            continue ;
         }
         if (field instanceof Region) {
            ((Region) field).setMaxWidth (Double.MAX_VALUE) ;
         }
         Label label = new Label (l) ;
         label.getStyleClass ().add ("field-label") ;
         label.setLabelFor (field) ;
         VBox cell = new VBox (6, label, field) ;
         if (field instanceof DatePicker) {
            DatePicker picker = (DatePicker) field ;
            dayMonthYear (picker) ;
            // the date as the cards show it ("2 Jan 2018"), so typed and shown dates match
            Label readable = new Label () ;
            readable.getStyleClass ().addAll (Styles.TEXT_MUTED, Styles.TEXT_SMALL) ;
            readable.textProperty ().bind (javafx.beans.binding.Bindings.createStringBinding (
                  () -> picker.getValue () == null ? "" : date (picker.getValue ()), picker.valueProperty ())) ;
            cell.getChildren ().add (readable) ;
         }
         // a field emptied by the user is pointed out as soon as focus leaves it, not only after Save
         if (field instanceof javafx.scene.control.TextInputControl || field instanceof DatePicker) {
            Label hint = new Label () ;
            hint.getStyleClass ().addAll (Styles.DANGER, Styles.TEXT_SMALL) ;
            hint.setManaged (false) ;
            hint.setVisible (false) ;
            cell.getChildren ().add (hint) ;
            // only once the user has typed in it: tabbing through, or clicking Cancel, flags nothing
            boolean [] touched = {false} ;
            field.focusedProperty ().addListener ((obs, was, now) -> {
               if (was && ! now && touched [0]) {
                  boolean blank = field instanceof DatePicker
                        ? ((DatePicker) field).getValue () == null && ((DatePicker) field).getEditor ().getText ().isBlank ()
                        : ((javafx.scene.control.TextInputControl) field).getText () == null
                              || ((javafx.scene.control.TextInputControl) field).getText ().isBlank () ;
                  markField (field, hint, blank ? l + " is empty" : null) ;
               }
            }) ;
            javafx.beans.value.ObservableValue<?> value = field instanceof DatePicker
                  ? ((DatePicker) field).valueProperty () : ((javafx.scene.control.TextInputControl) field).textProperty () ;
            value.addListener ((obs, old, now) -> {
               if (field.isFocused ()) {
                  touched [0] = true ;
               }
               if (hint.isVisible ()) {
                  markField (field, hint, null) ;   // clears as soon as the user types
               }
            }) ;
         }
         form.add (cell, i % 2, i / 2) ;
         i++ ;
      }

      Label heading = new Label () ;
      heading.getStyleClass ().add (Styles.TITLE_3) ;
      Label error = new Label () ;
      error.setId ("formError") ;
      error.getStyleClass ().addAll (Styles.DANGER, "form-error") ;
      error.setWrapText (true) ;
      error.setManaged (false) ;
      error.setVisible (false) ;

      save.setText ("Save") ;
      save.setDefaultButton (true) ;
      save.getStyleClass ().add (Styles.ACCENT) ;
      cancel.setText ("Cancel") ;
      cancel.setCancelButton (true) ;
      Region spacer = new Region () ;
      HBox.setHgrow (spacer, Priority.ALWAYS) ;
      HBox buttons = new HBox (8, spacer, cancel, save) ;

      VBox root = new VBox (20, heading, form, error, buttons) ;
      root.getStyleClass ().add ("form-dialog") ;
      root.setPrefWidth (560) ;
      Scene scene = new Scene (root) ;
      scene.getStylesheets ().add (stylesheet ()) ;
      dialog.setScene (scene) ;
      dialog.setResizable (false) ;
      dialog.getProperties ().put (HEADING, heading) ;
      dialog.getProperties ().put (ERROR, error) ;
      dialog.getProperties ().put (EDIT_DIALOG, Boolean.TRUE) ;
   }

   private static void markField (Node field, Label hint, String message) {
      field.pseudoClassStateChanged (javafx.css.PseudoClass.getPseudoClass ("danger"), message != null) ;
      hint.setText (message) ;
      hint.setVisible (message != null) ;
      hint.setManaged (message != null) ;
      if (field.getScene () != null && field.getScene ().getWindow () instanceof Stage) {
         ((Stage) field.getScene ().getWindow ()).sizeToScene () ;
      }
   }

   /** Dates typed and shown as day/month/year (31/12/2024), not in the US order. */
   static void dayMonthYear (DatePicker picker) {
      DateTimeFormatter f = DateTimeFormatter.ofPattern ("dd/MM/yyyy") ;
      picker.setPromptText ("dd/mm/yyyy") ;
      picker.setConverter (new StringConverter<LocalDate> () {
         @Override
         public String toString (LocalDate d) {
            return d == null ? "" : d.format (f) ;
         }

         @Override
         public LocalDate fromString (String s) {
            if (s == null || s.isBlank ()) {
               return null ;
            }
            try {
               return LocalDate.parse (s.trim (), f) ;
            } catch (RuntimeException e) {
               return picker.getValue () ;   // keep the previous date if the text is not a date
            }
         }
      }) ;
   }

   private static int rowOf (Node n) {
      Integer r = GridPane.getRowIndex (n) ;
      return r == null ? 0 : r ;
   }

   /** Sets the dialog heading and window title ("New patient", "Edit patient") and clears any error. */
   public static void heading (Stage dialog, String text) {
      dialog.setTitle (text) ;
      Object heading = dialog.getProperties ().get (HEADING) ;
      if (heading instanceof Label) {
         ((Label) heading).setText (text) ;
      }
      showError (dialog, null) ;
   }

   /** Shows why saving failed inside the dialog, or hides the message when {@code e} is null. */
   public static void showError (Stage dialog, Exception e) {
      Object o = dialog.getProperties ().get (ERROR) ;
      if (! (o instanceof Label)) {
         return ;
      }
      Label error = (Label) o ;
      String message = e == null ? null : message (e) ;
      error.setText (message) ;
      error.setVisible (message != null) ;
      error.setManaged (message != null) ;
      dialog.sizeToScene () ;
   }

   static String message (Exception e) {
      if (e instanceof NumberFormatException) {
         return "Please enter valid numbers." ;
      }
      String m = e.getMessage () ;
      if (m == null || m.isBlank ()) {
         return "Could not save. Please check the form." ;
      }
      m = m.split ("\n") [0].trim () ;
      if (m.startsWith ("ERROR:")) {
         return "Could not save: " + m.substring (6).trim () ;
      }
      return m ;
   }

   // ---- confirmation ---------------------------------------------------------------------

   /** Asks before deleting; returns true when the user confirms. */
   public static boolean confirmDelete (Window owner, String what) {
      ButtonType delete = new ButtonType ("Delete", ButtonBar.ButtonData.OK_DONE) ;
      Alert alert = new Alert (Alert.AlertType.CONFIRMATION, "This cannot be undone.", ButtonType.CANCEL, delete) ;
      alert.initOwner (owner) ;
      alert.setTitle ("Delete") ;
      alert.setHeaderText ("Delete " + what + "?") ;
      alert.setGraphic (null) ;
      alert.getDialogPane ().getStylesheets ().add (stylesheet ()) ;
      alert.getDialogPane ().getStyleClass ().add ("confirm-dialog") ;
      Button deleteButton = (Button) alert.getDialogPane ().lookupButton (delete) ;
      deleteButton.setId ("confirmDelete") ;
      deleteButton.getStyleClass ().add (Styles.DANGER) ;
      deleteButton.setDefaultButton (false) ;
      Button cancelButton = (Button) alert.getDialogPane ().lookupButton (ButtonType.CANCEL) ;
      cancelButton.setId ("cancelDelete") ;
      cancelButton.setDefaultButton (false) ;
      cancelButton.setCancelButton (true) ;
      return alert.showAndWait ().filter (b -> b == delete).isPresent () ;
   }
}
