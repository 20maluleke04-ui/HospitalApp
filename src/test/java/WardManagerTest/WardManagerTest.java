

/**
 *
 * @author musamaluleke
 */
package WardManagerTest;

import com.mycompany.hospitalapp.HospitalApp.Inpatient;
import com.mycompany.hospitalapp.HospitalApp.Patient;
import com.mycompany.hospitalapp.HospitalApp.PatientCategory;
import com.mycompany.hospitalapp.HospitalApp.WardManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WardManagerTest {

    private WardManager manager;

    @BeforeEach
    void setUp() {
        manager = new WardManager();
    }

    @Test
    @DisplayName("Should successfully register a new patient")
    void testRegisterPatientSuccess() {
        Patient p = new Patient("P001", "John", "Doe", 30, "Male", "Flu", PatientCategory.INPATIENT);
        
        boolean result = manager.registerPatient(p);

        assertTrue(result);
        assertEquals(1, manager.getPatients().size());
        assertEquals("John", manager.findPatientById("P001").getFirstName());
    }

    @Test
    @DisplayName("Should throw exception when registering duplicate patient ID")
    void testRegisterDuplicatePatientThrowsException() {
        Patient p1 = new Patient("P001", "John", "Doe", 30, "Male", "Flu", PatientCategory.INPATIENT);
        Patient p2 = new Patient("P001", "Jane", "Smith", 25, "Female", "Cold", PatientCategory.OUTPATIENT);

        manager.registerPatient(p1);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> manager.registerPatient(p2)
        );

        assertEquals("Patient ID already exists.", exception.getMessage());
    }

    @Test
    @DisplayName("Should update patient details successfully")
    void testUpdatePatient() {
        Patient p = new Patient("P001", "John", "Doe", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        manager.registerPatient(p);

        boolean updated = manager.updatePatient("P001", "Johnny", "Doe", 31, "Recovered");

        assertTrue(updated);
        Patient updatedPatient = manager.findPatientById("P001");
        assertEquals("Johnny", updatedPatient.getFirstName());
        assertEquals(31, updatedPatient.getAge());
        assertEquals("Recovered", updatedPatient.getMedicalCondition());
    }

    @Test
    @DisplayName("Should allocate a bed to an Inpatient")
    void testAllocateBedSuccess() {
        Patient p = new Patient("P001", "John", "Doe", 30, "Male", "Surgery", PatientCategory.INPATIENT);
        manager.registerPatient(p);

        boolean allocated = manager.allocateBed("P001", "B01");

        assertTrue(allocated);
        assertTrue(manager.isBedOccupied("B01"));
        assertEquals(1, manager.getOccupiedBedCount());

        Patient updated = manager.findPatientById("P001");
        assertTrue(updated instanceof Inpatient);
        assertEquals("B01", ((Inpatient) updated).getBedNumber());
    }

    @Test
    @DisplayName("Should throw exception when allocating bed to non-Inpatient")
    void testAllocateBedToOutpatientThrowsException() {
        Patient p = new Patient("P002", "Jane", "Smith", 25, "Female", "Checkup", PatientCategory.OUTPATIENT);
        manager.registerPatient(p);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> manager.allocateBed("P002", "B01")
        );

        assertEquals("Only Inpatients can be allocated a bed.", exception.getMessage());
    }

    @Test
    @DisplayName("Should release an occupied bed")
    void testReleaseBed() {
        Patient p = new Patient("P001", "John", "Doe", 30, "Male", "Surgery", PatientCategory.INPATIENT);
        manager.registerPatient(p);
        manager.allocateBed("P001", "B01");

        boolean released = manager.releaseBed("B01");

        assertTrue(released);
        assertFalse(manager.isBedOccupied("B01"));
        assertEquals(0, manager.getOccupiedBedCount());
    }

    @Test
    @DisplayName("Should delete patient and release bed if inpatient")
    void testDeletePatient() {
        Patient p = new Patient("P001", "John", "Doe", 30, "Male", "Surgery", PatientCategory.INPATIENT);
        manager.registerPatient(p);
        manager.allocateBed("P001", "B01");

        boolean deleted = manager.deletePatient("P001");

        assertTrue(deleted);
        assertNull(manager.findPatientById("P001"));
        assertFalse(manager.isBedOccupied("B01"));
    }

    @Test
    @DisplayName("Should sort patients by ID and Last Name correctly")
    void testSorting() {
        Patient p1 = new Patient("P003", "Adam", "Zack", 40, "Male", "Condition", PatientCategory.EMERGENCY);
        Patient p2 = new Patient("P001", "Bob", "Alpha", 22, "Male", "Condition", PatientCategory.OUTPATIENT);

        manager.registerPatient(p1);
        manager.registerPatient(p2);

        manager.sortPatientsById();
        assertEquals("P001", manager.getPatients().get(0).getPatientId());

        manager.sortPatientsByLastName();
        assertEquals("Alpha", manager.getPatients().get(0).getLastName());
    }

    @Test
    @DisplayName("Should calculate occupancy percentage correctly")
    void testOccupancyPercentage() {
        Patient p1 = new Patient("P001", "John", "Doe", 30, "Male", "Surgery", PatientCategory.INPATIENT);
        Patient p2 = new Patient("P002", "Jane", "Doe", 28, "Female", "Surgery", PatientCategory.INPATIENT);
        
        manager.registerPatient(p1);
        manager.registerPatient(p2);

        manager.allocateBed("P001", "B01");
        manager.allocateBed("P002", "B02");

        assertEquals(10.0, manager.getOccupancyPercentage(), 0.001);
    }
}
