package controle ;

import java.util.ArrayList ;
import java.util.Date ;
import java.util.List ;

import dao.MedicalRecordException ;
import dao.VisiteDAO ;
import metier.Doctor ;
import metier.Patient ;
import rdv.Prescription ;
import rdv.Visite ;
import presentation.Prescription_ActiveP ;

//-------------------------------------------------------------------------------------
// classe de contrôle d'un Prescription "actif" (éditable)
//-------------------------------------------------------------------------------------

public class Prescription_ActiveC {

   private Prescription_ActiveP presentation ;
   private Prescription abstraction ;
   private List<Patient> patients ;
   private List<Doctor> doctors ;
   private PrescriptionsRecord_C PrescriptionsRecordC ;

   public Prescription_ActiveC (PrescriptionsRecord_C PrescriptionsRecord) {
      presentation = new Prescription_ActiveP (this, PrescriptionsRecord.getPresentation ().getStage ()) ;
      PrescriptionsRecordC = PrescriptionsRecord ;
   }

   public void setAbstraction (Prescription prescription) throws MedicalRecordException {
      abstraction = prescription ;
      // a prescription belongs to a visit (doctor + patient + date); a new one has no visit yet
      Visite visite = prescription.getVisite () ;
      // every patient and doctor can be chosen (the lists used to come from existing prescriptions)
      patients = new dao.PatientDAO ().findAll () ;
      doctors = new dao.DoctorDAO ().findAll () ;
      List<String> patientsNames = new ArrayList<String> () ;
      for (Patient k : patients) {
         patientsNames.add (label (k)) ;
      }
      List<String> doctorsNames = new ArrayList<String> () ;
      for (Doctor k : doctors) {
         doctorsNames.add (label (k)) ;
      }
      String patient = (visite != null && visite.getPatient () != null) ? label (visite.getPatient ()) : null ;
      String doctor = (visite != null && visite.getDoctor () != null) ? label (visite.getDoctor ()) : null ;
      presentation.update (prescription.getMedicament (), prescription.getDate (), prescription.getDuree (),
            prescription.getPosologie (), prescription.getModalites (), patientsNames, doctorsNames, patient, doctor) ;
   }

   private static String label (Patient p) {
      return p.getFirstName () + " " + p.getLastName () ;
   }

   private static String label (Doctor d) {
      return d.getFirstName () + " " + d.getLastName () ;
   }

   public void activate () {
      presentation.show () ;
   }

   public Prescription getAbstraction () {
      return abstraction ;
   }

   public Prescription_ActiveP getPresentation () {
      return presentation ;
   }

   //-------------------------------------------------------------------------------------
   // traduction des listes de Prescriptions et de docteurs en listes de String à afficher
   //-------------------------------------------------------------------------------------
   /*
    * private List<String> getPrescriptionsPatients (List<Prescription>
    * authorizedPrescriptions) { List<String> names = new ArrayList<String> () ;
    * for (Prescription Prescription : authorizedPrescriptions) { names.addAll
    * (Prescription.getVisite ().getPatient ()) ; } return names ; }
    */

   //-------------------------------------------------------------------------------------



   //-------------------------------------------------------------------------------------
   // méthode d'appel en provenance de la présentation pour signifier qu'une édition a été réalisée
   //-------------------------------------------------------------------------------------

   public void editionComplete () throws MedicalRecordException {
      // il faut récupérer toutes les informations éditées dans la présentation et les transférer vers l'abstraction
      int p = presentation.getAttachment (), d = presentation.getdoctor () ;
      if (p < 0 || p >= patients.size () || d < 0 || d >= doctors.size () || presentation.getDateValue () == null) {
         throw new MedicalRecordException ("Choose a patient, a doctor and the visit date.") ;
      }
      Date date = presentation.getDate () ;
      Visite visite = VisiteDAO.find (date, patients.get (p), doctors.get (d)) ;
      if (visite == null) {
         throw new MedicalRecordException ("This patient has no visit with this doctor on that date. Create the visit first.") ;
      }
      // parse the numbers first, so nothing is changed if one of them is invalid
      float posologie = Float.parseFloat (presentation.getposologie ().trim ().replace (',', '.')) ;
      int duree = Integer.parseInt (presentation.getDuree ().trim ()) ;
      abstraction.setMedicament (presentation.getMedicament ()) ;
      abstraction.setModalites (presentation.getModalites ()) ;
      abstraction.setDate (date) ;
      abstraction.setPosologie (posologie) ;
      abstraction.setDuree (duree) ;
      abstraction.setVisite (visite) ;
      // on doit ensuite prévenir le gestionnaire de Prescriptions que l'édition est terminée avec succès
      PrescriptionsRecordC.updatePrescription (this) ;
   }

   @Override
   public String toString () {
      return (abstraction.getVisite().getDoctor().getFirstName () + " " + abstraction.getVisite ().getPatient ().getFirstName ()) ;
   }

}
