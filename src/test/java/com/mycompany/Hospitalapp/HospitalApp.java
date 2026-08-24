/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.hospitalapp;

/**
 *
 * @author musamaluleke
 */
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class HospitalApp {

    // ==========================================
    // 1. ENUM DEFINITION
    // ==========================================
    public enum PatientCategory {
        INPATIENT,
        OUTPATIENT,
        EMERGENCY
    }

    // ==========================================
    // 2. BASE PATIENT CLASS
    // ==========================================
    public static class Patient {
         String patientId;
         String firstName;
         String lastName;
         int age;
         String gender;
         String medicalCondition;
         PatientCategory category;

        public Patient(String patientId, String firstName, String lastName, int age, String gender, String medicalCondition, PatientCategory category) {
            this.patientId = patientId;
            this.firstName = firstName;
            this.lastName = lastName;
            this.age = age;
            this.gender = gender;
            this.medicalCondition = medicalCondition;
            this.category = category;
        }

        public String getPatientId() { return patientId; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public String getMedicalCondition() { return medicalCondition; }
        public void setMedicalCondition(String medicalCondition) { this.medicalCondition = medicalCondition; }
        public PatientCategory getCategory() { return category; }
        public void setCategory(PatientCategory category) { this.category = category; }

        public String displayDetails() {
            return String.format("ID: %s | Name: %s %s | Age: %d | Gender: %s | Condition: %s | Category: %s",
                    patientId, firstName, lastName, age, gender, medicalCondition, category);
        }
    }

    // ==========================================
    // 3. INPATIENT CLASS (INHERITANCE)
    // ==========================================
    public static class Inpatient extends Patient {
        private String wardNumber;
        private String bedNumber;

        public Inpatient(String patientId, String firstName, String lastName, int age, String gender, String medicalCondition, String wardNumber, String bedNumber) {
            super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT);
            this.wardNumber = wardNumber;
            this.bedNumber = bedNumber;
        }

        public String getWardNumber() { return wardNumber; }
        public void setWardNumber(String wardNumber) { this.wardNumber = wardNumber; }
        public String getBedNumber() { return bedNumber; }
        public void setBedNumber(String bedNumber) { this.bedNumber = bedNumber; }

        @Override
        public String displayDetails() {
            return super.displayDetails() + String.format(" | Ward: %s | Bed: %s", wardNumber, bedNumber);
        }
    }

    // ==========================================
    // 4. WARD MANAGER CLASS
    // ==========================================
    public static class WardManager {
        private final List<Patient> patients = new ArrayList<>();
        private final String[][] bedLayout = new String[4][5];
        private final String wardNumber = "W101";

        public WardManager() {
            int bedCounter = 1;
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 5; c++) {
                    bedLayout[r][c] = String.format("B%02d", bedCounter++);
                }
            }
        }

        public boolean registerPatient(Patient patient) {
            if (findPatientById(patient.getPatientId()) != null) {
                throw new IllegalArgumentException("Patient ID already exists.");
            }
            return patients.add(patient);
        }

        public Patient findPatientById(String patientId) {
            for (Patient p : patients) {
                if (p.getPatientId().equalsIgnoreCase(patientId)) {
                    return p;
                }
            }
            return null;
        }

        public boolean updatePatient(String patientId, String firstName, String lastName, int age, String condition) {
            Patient p = findPatientById(patientId);
            if (p == null) return false;
            p.setFirstName(firstName);
            p.setLastName(lastName);
            p.setAge(age);
            p.setMedicalCondition(condition);
            return true;
        }

        public boolean deletePatient(String patientId) {
            Patient p = findPatientById(patientId);
            if (p == null) return false;
            if (p instanceof Inpatient) {
                releaseBed(((Inpatient) p).getBedNumber());
            }
            return patients.remove(p);
        }

        public void sortPatientsById() {
            patients.sort(Comparator.comparing(Patient::getPatientId));
        }

        public void sortPatientsByLastName() {
            patients.sort(Comparator.comparing(Patient::getLastName));
        }

        public boolean allocateBed(String patientId, String bedCode) {
            Patient p = findPatientById(patientId);
            if (p == null) {
                throw new IllegalArgumentException("Patient not found.");
            }
            if (p.getCategory() != PatientCategory.INPATIENT) {
                throw new IllegalArgumentException("Only Inpatients can be allocated a bed.");
            }
            if (getOccupiedBedCount() == 20) {
                throw new IllegalStateException("No available beds in the ward.");
            }

            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 5; c++) {
                    String currentBedCode = String.format("B%02d", (r * 5) + c + 1);
                    if (currentBedCode.equalsIgnoreCase(bedCode)) {
                        if (isBedOccupied(bedCode)) {
                            throw new IllegalStateException("Bed is already occupied.");
                        }
                        Inpatient inpatient = new Inpatient(p.getPatientId(), p.getFirstName(), p.getLastName(), 
                                p.getAge(), p.getGender(), p.getMedicalCondition(), wardNumber, bedCode);
                        patients.remove(p);
                        patients.add(inpatient);
                        return true;
                    }
                }
            }
            throw new IllegalArgumentException("Invalid Bed Code.");
        }

        public boolean releaseBed(String bedCode) {
            for (Patient p : patients) {
                if (p instanceof Inpatient) {
                    Inpatient inp = (Inpatient) p;
                    if (inp.getBedNumber().equalsIgnoreCase(bedCode)) {
                        inp.setBedNumber("Unassigned");
                        return true;
                    }
                }
            }
            return false;
        }

        public boolean isBedOccupied(String bedCode) {
            for (Patient p : patients) {
                if (p instanceof Inpatient && ((Inpatient) p).getBedNumber().equalsIgnoreCase(bedCode)) {
                    return true;
                }
            }
            return false;
        }

        public int getOccupiedBedCount() {
            int count = 0;
            for (Patient p : patients) {
                if (p instanceof Inpatient && !((Inpatient) p).getBedNumber().equals("Unassigned")) {
                    count++;
                }
            }
            return count;
        }

        public void displayWardLayout() {
            System.out.println("\n--- Ward Bed Layout (4x5) ---");
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 5; c++) {
                    String bedCode = bedLayout[r][c];
                    System.out.print((isBedOccupied(bedCode) ? "[" + bedCode + ":OCC]" : "[" + bedCode + ":AVL]") + "\t");
                }
                System.out.println();
            }
        }

        public List<String> getAvailableBeds() {
            List<String> available = new ArrayList<>();
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 5; c++) {
                    String bedCode = bedLayout[r][c];
                    if (!isBedOccupied(bedCode)) available.add(bedCode);
                }
            }
            return available;
        }

        public List<String> getOccupiedBeds() {
            List<String> occupied = new ArrayList<>();
            for (Patient p : patients) {
                if (p instanceof Inpatient) {
                    Inpatient inp = (Inpatient) p;
                    if (!inp.getBedNumber().equals("Unassigned")) {
                        occupied.add(inp.getBedNumber() + " (" + inp.getFirstName() + " " + inp.getLastName() + ")");
                    }
                }
            }
            return occupied;
        }

        public double getOccupancyPercentage() {
            return (getOccupiedBedCount() / 20.0) * 100.0;
        }

        public List<Patient> getPatients() { return patients; }
    }

    // ==========================================
    // 5. MAIN ENTRY POINT & CONSOLE INTERFACE
    // ==========================================
     static final WardManager manager = new WardManager();
     static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean exit = false;
        while (!exit) {
            System.out.println("\n=== MediCare Hospital System ===");
            System.out.println("1. Register Patient");
            System.out.println("2. Search Patient");
            System.out.println("3. Update Patient");
            System.out.println("4. Delete Patient");
            System.out.println("5. Allocate Bed to Inpatient");
            System.out.println("6. Release Bed");
            System.out.println("7. Display Ward Layout");
            System.out.println("8. Generate Ward Report");
            System.out.println("9. Sort & Display Patients");
            System.out.println("10. Exit");
            System.out.print("Select an option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1 -> registerPatientUI();
                    case 2 -> searchPatientUI();
                    case 3 -> updatePatientUI();
                    case 4 -> deletePatientUI();
                    case 5 -> allocateBedUI();
                    case 6 -> releaseBedUI();
                    case 7 -> manager.displayWardLayout();
                    case 8 -> generateReportUI();
                    case 9 -> sortPatientsUI();
                    case 10 -> exit = true;
                    default -> System.out.println("Invalid selection.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public static void registerPatientUI() {
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter First Name: ");
        String fname = scanner.nextLine();
        System.out.print("Enter Last Name: ");
        String lname = scanner.nextLine();
        System.out.print("Enter Age: ");
        int age = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter Gender: ");
        String gender = scanner.nextLine();
        System.out.print("Enter Condition: ");
        String cond = scanner.nextLine();
        System.out.print("Category (1: INPATIENT, 2: OUTPATIENT, 3: EMERGENCY): ");
        int catChoice = Integer.parseInt(scanner.nextLine());
        
        PatientCategory cat = switch (catChoice) {
            case 1 -> PatientCategory.INPATIENT;
            case 2 -> PatientCategory.OUTPATIENT;
            default -> PatientCategory.EMERGENCY;
        };

        Patient p = new Patient(id, fname, lname, age, gender, cond, cat);
        manager.registerPatient(p);
        System.out.println("Patient registered successfully!");
    }

    public static void searchPatientUI() {
        System.out.print("Enter Patient ID: ");
        Patient p = manager.findPatientById(scanner.nextLine());
        System.out.println(p != null ? p.displayDetails() : "Patient not found.");
    }

    public static void updatePatientUI() {
        System.out.print("Enter Patient ID to Update: ");
        String id = scanner.nextLine();
        System.out.print("Enter New First Name: ");
        String fn = scanner.nextLine();
        System.out.print("Enter New Last Name: ");
        String ln = scanner.nextLine();
        System.out.print("Enter New Age: ");
        int age = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter New Condition: ");
        String cond = scanner.nextLine();

        if (manager.updatePatient(id, fn, ln, age, cond)) {
            System.out.println("Patient details updated.");
        } else {
            System.out.println("Patient not found.");
        }
    }

    public static void deletePatientUI() {
        System.out.print("Enter Patient ID to Delete: ");
        if (manager.deletePatient(scanner.nextLine())) {
            System.out.println("Patient deleted.");
        } else {
            System.out.println("Patient not found.");
        }
    }

    public static void allocateBedUI() {
        System.out.print("Enter Inpatient ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Bed Code (e.g. B01): ");
        String bed = scanner.nextLine();
        manager.allocateBed(id, bed);
        System.out.println("Bed successfully allocated.");
    }

    public static void releaseBedUI() {
        System.out.print("Enter Bed Code to Release: ");
        if (manager.releaseBed(scanner.nextLine())) {
            System.out.println("Bed released.");
        } else {
            System.out.println("Bed not found or already empty.");
        }
    }

    public static void generateReportUI() {
        System.out.println("\n--- Ward Report ---");
        System.out.println("Total Registered Patients: " + manager.getPatients().size());
        System.out.println("Occupied Beds: " + manager.getOccupiedBedCount());
        System.out.println("Available Beds: " + manager.getAvailableBeds().size());
        System.out.printf("Occupancy Rate: %.2f%%\n", manager.getOccupancyPercentage());
        System.out.println("\nOccupied Bed Details: " + manager.getOccupiedBeds());
        System.out.println("Available Bed Codes: " + manager.getAvailableBeds());
    }

    public static void sortPatientsUI() {
        System.out.print("Sort by (1: ID, 2: Surname): ");
        int choice = Integer.parseInt(scanner.nextLine());
        if (choice == 1) manager.sortPatientsById();
        else manager.sortPatientsByLastName();

        System.out.println("\n--- Registered Patients ---");
        for (Patient p : manager.getPatients()) {
            System.out.println(p.displayDetails());
        }
    }
}