package presentation ;

import java.util.function.Function ;
import java.util.function.IntConsumer ;

import atlantafx.base.controls.CustomTextField ;
import atlantafx.base.theme.Styles ;
import javafx.beans.binding.Bindings ;
import javafx.collections.ObservableList ;
import javafx.collections.transformation.FilteredList ;
import javafx.collections.transformation.SortedList ;
import javafx.geometry.Pos ;
import javafx.scene.Node ;
import javafx.scene.control.Button ;
import javafx.scene.control.Label ;
import javafx.scene.control.ListCell ;
import javafx.scene.control.ListView ;
import javafx.scene.control.ScrollPane ;
import javafx.scene.layout.BorderPane ;
import javafx.scene.layout.HBox ;
import javafx.scene.layout.Priority ;
import javafx.scene.layout.Region ;
import javafx.scene.layout.StackPane ;
import javafx.scene.layout.VBox ;
import javafx.stage.Window ;

import org.kordamp.ikonli.Ikon ;
import org.kordamp.ikonli.feather.Feather ;

/**
 * The layout every record screen shares: a header (title, count, search, Edit / Delete / New),
 * the searchable list on the left and the selected record's card on the right.
 * The list keeps plain strings as items; each screen only decides how a row looks.
 */
public class RecordScreen {

   /** What a screen needs to describe itself. */
   public static class Spec {
      String title ;          // "Patients"
      String singular ;       // "patient"
      String plural ;         // "patients"
      Ikon icon ;
      Function<String, Node> row ;           // how a list item looks
      Function<String, String> describe ;    // "Ellen Dempsey", for the delete confirmation
      java.util.Comparator<String> order ;   // null keeps the record's own order

      /** Lists the items in this order instead (e.g. newest first). */
      public Spec order (java.util.Comparator<String> order) {
         this.order = order ;
         return this ;
      }

      public Spec (String title, String singular, String plural, Ikon icon,
            Function<String, Node> row, Function<String, String> describe) {
         this.title = title ;
         this.singular = singular ;
         this.plural = plural ;
         this.icon = icon ;
         this.row = row ;
         this.describe = describe ;
      }
   }

   public final BorderPane root = new BorderPane () ;
   public final ListView<String> list ;
   public final Button newButton ;
   public final Button editButton ;
   public final Button deleteButton ;
   private final StackPane detail = new StackPane () ;
   private final Node empty ;

   public RecordScreen (Spec spec, ObservableList<String> items, Window owner,
         Runnable onNew, Runnable onEdit, Runnable onDelete, IntConsumer onSelect, Runnable onDeselect) {

      // ---- list with search (filtered, then sorted) ----
      FilteredList<String> filtered = new FilteredList<String> (items, s -> true) ;
      SortedList<String> sorted = new SortedList<String> (filtered, spec.order) ;
      list = new ListView<String> (sorted) ;
      list.setId ("list") ;
      list.getStyleClass ().add ("record-list") ;
      list.setCellFactory (v -> new ListCell<String> () {
         @Override
         protected void updateItem (String item, boolean isEmpty) {
            super.updateItem (item, isEmpty) ;
            setText (null) ;
            setGraphic (isEmpty || item == null ? null : spec.row.apply (item)) ;
         }
      }) ;
      list.getSelectionModel ().selectedItemProperty ().addListener ((obs, old, now) -> {
         if (! list.getSelectionModel ().isEmpty ()) {
            // the list shows a filtered + sorted view: map the selected row back to its index
            // in the full list, which is how the controller looks it up
            int viewIndex = list.getSelectionModel ().getSelectedIndex () ;
            onSelect.accept (filtered.getSourceIndex (sorted.getSourceIndex (viewIndex))) ;
         } else {
            onDeselect.run () ;
         }
      }) ;

      CustomTextField search = new CustomTextField () ;
      search.setId ("search") ;
      search.setPromptText ("Search " + spec.plural) ;
      search.setLeft (Ui.icon (Feather.SEARCH)) ;
      search.setPrefWidth (260) ;
      search.textProperty ().addListener ((obs, old, text) -> {
         String needle = text == null ? "" : text.toLowerCase () ;
         filtered.setPredicate (s -> needle.isEmpty () || String.valueOf (s).toLowerCase ().contains (needle)) ;
      }) ;

      // ---- header ----
      Label title = new Label (spec.title) ;
      title.getStyleClass ().add (Styles.TITLE_2) ;
      Label count = new Label () ;
      count.getStyleClass ().add (Styles.TEXT_MUTED) ;
      count.textProperty ().bind (Bindings.createStringBinding (() -> {
         int n = filtered.size () ;
         return n + " " + (n == 1 ? spec.singular : spec.plural) ;
      }, filtered)) ;

      newButton = new Button ("New " + spec.singular, Ui.icon (Feather.PLUS)) ;
      newButton.setId ("new") ;
      newButton.getStyleClass ().add (Styles.ACCENT) ;
      newButton.setOnAction (e -> onNew.run ()) ;

      editButton = new Button ("Edit", Ui.icon (Feather.EDIT_2)) ;
      editButton.setId ("edit") ;
      editButton.setOnAction (e -> onEdit.run ()) ;

      deleteButton = new Button ("Delete", Ui.icon (Feather.TRASH_2)) ;
      deleteButton.setId ("delete") ;
      deleteButton.getStyleClass ().addAll (Styles.DANGER, Styles.FLAT) ;
      deleteButton.setOnAction (e -> {
         String selected = list.getSelectionModel ().getSelectedItem () ;
         if (selected != null && Ui.confirmDelete (owner, spec.describe.apply (selected))) {
            onDelete.run () ;
         }
      }) ;

      // keyboard shortcuts (handled in Main), named in the tooltips
      newButton.setTooltip (new javafx.scene.control.Tooltip ("New " + spec.singular + " (" + Ui.shortcut ("N") + ")")) ;
      editButton.setTooltip (new javafx.scene.control.Tooltip ("Edit (Enter)")) ;
      deleteButton.setTooltip (new javafx.scene.control.Tooltip ("Delete (Delete key)")) ;
      search.setTooltip (new javafx.scene.control.Tooltip ("Search (" + Ui.shortcut ("F") + ")")) ;
      list.setOnKeyPressed (e -> {
         if (list.getSelectionModel ().isEmpty ()) {
            return ;
         }
         if (e.getCode () == javafx.scene.input.KeyCode.ENTER && ! editButton.isDisabled ()) {
            editButton.fire () ;
            e.consume () ;
         } else if ((e.getCode () == javafx.scene.input.KeyCode.DELETE || e.getCode () == javafx.scene.input.KeyCode.BACK_SPACE)
               && ! deleteButton.isDisabled ()) {
            deleteButton.fire () ;
            e.consume () ;
         }
      }) ;
      list.setOnMouseClicked (e -> {
         if (e.getClickCount () == 2 && ! list.getSelectionModel ().isEmpty () && ! editButton.isDisabled ()) {
            editButton.fire () ;
         }
      }) ;

      Region spacer = new Region () ;
      HBox.setHgrow (spacer, Priority.ALWAYS) ;
      HBox header = new HBox (12, new VBox (2, title, count), spacer, search, editButton, deleteButton, newButton) ;
      header.setAlignment (Pos.CENTER_LEFT) ;
      header.getStyleClass ().add ("screen-header") ;

      // ---- detail side ----
      Label emptyText = new Label ("Select a " + spec.singular + " to see the details") ;
      emptyText.getStyleClass ().add (Styles.TEXT_MUTED) ;
      Node bigIcon = Ui.iconBadge (spec.icon, 56) ;
      VBox emptyBox = new VBox (12, bigIcon, emptyText) ;
      emptyBox.setAlignment (Pos.CENTER) ;
      emptyBox.getStyleClass ().add ("empty-state") ;
      empty = emptyBox ;
      detail.getChildren ().setAll (empty) ;
      detail.setAlignment (Pos.TOP_LEFT) ;
      ScrollPane detailScroll = new ScrollPane (detail) ;
      detailScroll.setFitToWidth (true) ;
      detailScroll.setFitToHeight (true) ;
      detailScroll.getStyleClass ().add ("detail-scroll") ;

      list.setPrefWidth (340) ;
      list.setMinWidth (280) ;
      HBox body = new HBox (24, list, detailScroll) ;
      HBox.setHgrow (detailScroll, Priority.ALWAYS) ;
      body.getStyleClass ().add ("screen-body") ;

      root.setTop (header) ;
      root.setCenter (body) ;
      root.getStyleClass ().add ("record-screen") ;
   }

   public void showDetail (Node card) {
      detail.getChildren ().setAll (card) ;
   }

   public void showEmpty () {
      detail.getChildren ().setAll (empty) ;
   }

   // ---- list rows ------------------------------------------------------------------------

   /** A row for a person: avatar with initials, then the name, always shown "First Last". */
   public static Node personRow (String name, boolean lastFirst, String secondary) {
      if (lastFirst) {
         name = Ui.flip (name) ;
      }
      Label primary = new Label (name) ;
      primary.getStyleClass ().add ("row-primary") ;
      VBox text = new VBox (1, primary) ;
      if (secondary != null && ! secondary.isEmpty ()) {
         Label sub = new Label (secondary) ;
         sub.getStyleClass ().addAll (Styles.TEXT_MUTED, Styles.TEXT_SMALL) ;
         text.getChildren ().add (sub) ;
      }
      text.setAlignment (Pos.CENTER_LEFT) ;
      HBox row = new HBox (12, Ui.avatar (name, Ui.initials (name, false), 32), text) ;
      row.setAlignment (Pos.CENTER_LEFT) ;
      return row ;
   }

   /** A row for a record that is not a person: icon badge, title and a muted line. */
   public static Node iconRow (Ikon icon, String primaryText, String secondary) {
      Label primary = new Label (primaryText) ;
      primary.getStyleClass ().add ("row-primary") ;
      Label sub = new Label (secondary) ;
      sub.getStyleClass ().addAll (Styles.TEXT_MUTED, Styles.TEXT_SMALL) ;
      VBox text = new VBox (1, primary, sub) ;
      HBox row = new HBox (12, Ui.iconBadge (icon, 32), text) ;
      row.setAlignment (Pos.CENTER_LEFT) ;
      return row ;
   }
}
