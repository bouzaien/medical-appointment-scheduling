package presentation ;

import java.time.LocalDate ;
import java.util.List ;

import controle.Doctor_ActiveC ;
import controle.Patient_ActiveC ;
import javafx.beans.value.ChangeListener ;
import javafx.beans.value.ObservableValue ;
import javafx.collections.FXCollections ;
import javafx.collections.ObservableList ;
import javafx.event.ActionEvent ;
import javafx.event.EventHandler ;
import javafx.scene.Scene ;
import javafx.scene.control.Button ;
import javafx.scene.control.ChoiceBox ;
import javafx.scene.control.DatePicker ;
import javafx.scene.control.Label ;
import javafx.scene.control.RadioButton ;
import javafx.scene.control.TextField ;
import javafx.scene.control.ToggleGroup ;
import javafx.scene.layout.FlowPane ;
import javafx.scene.layout.GridPane ;
import javafx.scene.layout.HBox ;
import javafx.stage.Modality ;
import javafx.stage.Stage ;

//-------------------------------------------------------------------------------------
// classe de présentation active (éditable) d'un patient :
// elle hérite maintenant d'un Stage pour réduire le nombre de classes de présentation
//-------------------------------------------------------------------------------------

public class Doctor_ActiveP extends Stage {

   private TextField lastNameField ;
   private TextField firstNameField ;
   private TextField specialityField  ;
   private TextField rppsField ;
   private TextField telField  ;
   private TextField addressField ;


   private Doctor_ActiveC control ;
   
   //-------------------------------------------------------------------------------------
   // constructeur : mémorise le patient et met en page l'affichage
   //-------------------------------------------------------------------------------------
   public Doctor_ActiveP (Doctor_ActiveC doctor_ActiveC, Stage application) {
      // la fenêtre est déclarée modale de façon à bloquer les interactions avec la fenêtre "mère"
      initModality(Modality.WINDOW_MODAL);
      // la fenêtre mère est la présentation principale de l'application
      initOwner (application) ;

      control = doctor_ActiveC ;
      
      // mise en place des composants de présentation : on lres remplira plus tard via un appel à la méthode update
      
     
      Label lastNameTitle = new Label ("Last name") ;
      Label firstNameTitle = new Label ("First name") ;
      Label specialityTitle = new Label ("Specialty") ;
      Label rppsTitle = new Label ("RPPS number") ;
      Label telTitle = new Label ("Phone") ;
      Label addressTitle = new Label ("Address") ;
      telField = new TextField () ; telField.setId ("telField") ;
      lastNameField = new TextField () ; lastNameField.setId ("lastNameField") ;
      firstNameField = new TextField () ; firstNameField.setId ("firstNameField") ;
      specialityField = new TextField () ; specialityField.setId ("specialityField") ;
      rppsField = new TextField () ; rppsField.setId ("rppsField") ;
      addressField = new TextField () ; addressField.setId ("addressField") ;

      GridPane doctorPane = new GridPane () ;
      doctorPane.addRow (3, rppsTitle,rppsField);
      doctorPane.addRow (2, specialityTitle, specialityField);
      doctorPane.addRow (0, lastNameTitle, lastNameField);
      doctorPane.addRow (1, firstNameTitle, firstNameField);
      doctorPane.addRow (4, addressTitle, addressField);
      doctorPane.addRow (5, telTitle, telField);
      Button cancelButton = new Button () ; cancelButton.setId ("cancel") ;
      cancelButton.setOnAction (event -> handleCancel ()) ;
      Button okButton = new Button () ; okButton.setId ("ok") ;
      okButton.setOnAction (event -> handleOK ()) ;
      // modern form layout: fields two per line, labels above, Cancel / Save at the bottom right
      Ui.formDialog (this, doctorPane, okButton, cancelButton, "First name", "Last name", "Specialty", "RPPS number", "Phone", "Address") ;

   }

   //-------------------------------------------------------------------------------------
   // rempli le contenu de l'affichage avec les bonnes valeurs
   //-------------------------------------------------------------------------------------
   public void update (String lastName, String firstName, String speciality, String rpps,
         String tel, String address) {
      Ui.heading (this, (lastName == null || lastName.isBlank ()) ? "New doctor" : "Edit doctor") ;

     
      lastNameField.setText (lastName) ;
      firstNameField.setText (firstName) ;
      specialityField.setText (speciality) ;
      telField.setText (tel) ;
      rppsField.setText (rpps) ;
      addressField.setText (address) ;
      
   }

   //-------------------------------------------------------------------------------------
   // méthode de mise à jour du patient associé : on fait les transformations nécessaires
   // pour récupérer des éléments graphiques ce qui permet de mettre à jour un patient
   // et on les transmet au controle via une méthode dédiée 
   //-------------------------------------------------------------------------------------
   
   public String getLastName () {
      return (lastNameField.getText ()) ;
   }
   
   public String getFirstName () {
      return (firstNameField.getText ()) ;
   }

   public  String getSpeciality() {
      return specialityField.getText () ;
   }

  

   public String getRpps () {
      return rppsField.getText () ;
   }

  
   public String getPhoneNumber() {
      return telField.getText () ;
   }

   

   public String getAddress () {
      return addressField.getText () ;
   }

  

   //-------------------------------------------------------------------------------------
   // méthode relai vers le controle associé
   //-------------------------------------------------------------------------------------
   

   public Doctor_ActiveC getControl () {
      return control ;
   }
   
   //-------------------------------------------------------------------------------------
   // méthode appelée en cas d'abandon du dialogue : on se contente de fermer la fenêtre
   //-------------------------------------------------------------------------------------
   protected void handleCancel () {
      close () ;
   }

   //-------------------------------------------------------------------------------------
   // méthode appelée en cas de succès du dialogue : on modifie le patient avec les données saisies dans le formulaire
   //-------------------------------------------------------------------------------------
   protected void handleOK () {
      // on prévient le controle que les modifications sont à prendre en compte, puis on ferme ;
      // en cas d'erreur (saisie invalide, base de données) le dialogue reste ouvert et affiche pourquoi
      try {
         control.editionComplete () ;
         close () ;
      } catch (Exception e) {
         Ui.showError (this, e) ;
      }
   }

}