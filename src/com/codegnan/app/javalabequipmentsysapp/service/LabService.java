package com.codegnan.app.javalabequipmentsysapp.service;

import com.codegnan.app.javalabequipmentsysapp.entity.Equipment;
import com.codegnan.app.javalabequipmentsysapp.entity.EquipmentLoan;
import com.codegnan.app.javalabequipmentsysapp.service.Student;
import com.codegnan.app.javalabequipmentsysapp.enums.LoanStatus;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;

public class LabService {

    // Composition: LabService HAS lists of records
    private ArrayList<Student> students;
    private ArrayList<Equipment> equipment;
    private ArrayList<EquipmentLoan> loans;

    // HashSet keeps each asset tag only once
    private HashSet<String> assetTags = new HashSet<>();

    private FileManager fileManager;

    // Next ID numbers to give to new records
    private int nextStudentId = 1;
    private int nextEquipmentId = 1;
    private int nextLoanId = 1;

    // ------------------------------------------------------------
    // Constructor: load saved data when the program starts
    // ------------------------------------------------------------
    public LabService(FileManager fileManager) throws IOException {
        this.fileManager = fileManager;

        students = new ArrayList<>(fileManager.loadStudents());
        equipment = new ArrayList<>(fileManager.loadEquipment());
        loans = new ArrayList<>(fileManager.loadLoans());

        checkLoadedData();

        // Rebuild the tag set from saved equipment
        for (Equipment e : equipment) {
            assetTags.add(e.getAssetTag().trim().toUpperCase(Locale.ROOT));
        }

        // Next ID = largest saved ID + 1 (empty list stays at 1)
        for (Student s : students) {
            if (s.getId() >= nextStudentId) nextStudentId = s.getId() + 1;
        }
        for (Equipment e : equipment) {
            if (e.getId() >= nextEquipmentId) nextEquipmentId = e.getId() + 1;
        }
        for (EquipmentLoan l : loans) {
            if (l.getId() >= nextLoanId) nextLoanId = l.getId() + 1;
        }
    }

    // Check rules that connect the files together
    private void checkLoadedData() throws IOException {
        HashSet<String> tags = new HashSet<>();
        for (Equipment e : equipment) {
            String tag = e.getAssetTag().trim().toUpperCase(Locale.ROOT);
            if (!tags.add(tag)) {
                throw new IOException("equipment.txt has duplicate tag " + tag);
            }
        }

        HashSet<Integer> activeStudents = new HashSet<>();
        HashSet<Integer> activeEquipment = new HashSet<>();

        for (EquipmentLoan l : loans) {
            if (findStudent(l.getStudentId()) == null) {
                throw new IOException("loans.txt: loan " + l.getId()
                        + " refers to a missing student");
            }
            if (findEquipment(l.getEquipmentId()) == null) {
                throw new IOException("loans.txt: loan " + l.getId()
                        + " refers to a missing equipment item");
            }
            if (l.getStatus() == LoanStatus.BORROWED) {
                if (!activeStudents.add(l.getStudentId())) {
                    throw new IOException("loans.txt: student "
                            + l.getStudentId() + " has two BORROWED loans");
                }
                if (!activeEquipment.add(l.getEquipmentId())) {
                    throw new IOException("loans.txt: equipment "
                            + l.getEquipmentId() + " has two BORROWED loans");
                }
            }
        }
    }

    // Text must not be blank and must not contain | or line breaks
    private boolean isBadText(String text) {
        return text == null
                || text.trim().isEmpty()
                || text.contains("|")
                || text.contains("\n")
                || text.contains("\r");
    }

    // ============================ MODULE 1 ============================

    public Student registerStudent(String name, String department)
            throws IOException {

        if (isBadText(name) || isBadText(department)) {
            throw new IllegalArgumentException(
                    "Name and department are required and cannot contain |");
        }

        Student student = new Student(nextStudentId, name.trim(), department.trim());
        students.add(student);

        try {
            fileManager.saveStudents(students);
        } catch (IOException e) {
            students.remove(student);   // undo because saving failed
            throw e;
        }

        nextStudentId++;                // only after saving worked
        return student;
    }

    // ============================ MODULE 2 ============================

    public Equipment addEquipment(String name, String tag, String category)
            throws IOException {

        if (isBadText(name) || isBadText(tag) || isBadText(category)) {
            throw new IllegalArgumentException(
                    "Name, tag and category are required and cannot contain |");
        }
        if (!Equipment.isValidCategory(category.trim())) {
            throw new IllegalArgumentException("Invalid category");
        }

        // Trim and uppercase the tag
        String cleanTag = tag.trim().toUpperCase(Locale.ROOT);

        if (assetTags.contains(cleanTag)) {
            throw new IllegalArgumentException("Duplicate asset tag");
        }

        Equipment item = new Equipment(nextEquipmentId, name.trim(),
                cleanTag, category.trim());
        equipment.add(item);

        try {
            fileManager.saveEquipment(equipment);
        } catch (IOException e) {
            equipment.remove(item);     // undo
            throw e;
        }

        assetTags.add(cleanTag);        // add tag only after saving worked
        nextEquipmentId++;
        return item;
    }

    // Find methods: loop through the list, return null if not found

    public Student findStudent(int id) {
        for (Student s : students) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    public Equipment findEquipment(int id) {
        for (Equipment e : equipment) {
            if (e.getId() == id) return e;
        }
        return null;
    }

    public EquipmentLoan findLoan(int id) {
        for (EquipmentLoan l : loans) {
            if (l.getId() == id) return l;
        }
        return null;
    }

    // ============================ MODULE 3 ============================

    // Available = no BORROWED loan for this equipment
    public boolean isAvailable(int equipmentId) {
        for (EquipmentLoan l : loans) {
            if (l.getEquipmentId() == equipmentId
                    && l.getStatus() == LoanStatus.BORROWED) {
                return false;
            }
        }
        return true;
    }

    public EquipmentLoan issue(int studentId, int equipmentId)
            throws IOException {

        if (findStudent(studentId) == null) {
            throw new IllegalArgumentException("Student not found.");
        }
        if (findEquipment(equipmentId) == null) {
            throw new IllegalArgumentException("Equipment not found.");
        }
        if (!isAvailable(equipmentId)) {
            throw new IllegalArgumentException("This item is already borrowed.");
        }

        // Count this student's active loans
        for (EquipmentLoan l : loans) {
            if (l.getStudentId() == studentId
                    && l.getStatus() == LoanStatus.BORROWED) {
                throw new IllegalArgumentException(
                        "This student already has one borrowed item.");
            }
        }

        EquipmentLoan loan = new EquipmentLoan(nextLoanId, studentId, equipmentId);
        loans.add(loan);

        try {
            fileManager.saveLoans(loans);
        } catch (IOException e) {
            loans.remove(loan);         // undo
            throw e;
        }

        nextLoanId++;
        return loan;
    }

    public void returnItem(int loanId) throws IOException {

        EquipmentLoan loan = findLoan(loanId);

        if (loan == null) {
            throw new IllegalArgumentException("Loan not found.");
        }
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new IllegalArgumentException("This loan is already returned.");
        }

        loan.markReturned();            // BORROWED -> RETURNED

        try {
            fileManager.saveLoans(loans);
        } catch (IOException e) {
            // undo: replace with a new BORROWED loan having the same data
            int index = loans.indexOf(loan);
            loans.set(index, new EquipmentLoan(loan.getId(),
                    loan.getStudentId(), loan.getEquipmentId()));
            throw e;
        }
    }

    // ===================== DISPLAY METHODS =====================

    public void showEquipment() {
        if (equipment.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (Equipment e : equipment) {
            e.showDetails();
            if (isAvailable(e.getId())) {
                System.out.println("Availability: Available");
            } else {
                System.out.println("Availability: Borrowed");
            }
            System.out.println("----------------");
        }
    }

    public void showStudentHistory(int studentId) {
        boolean found = false;

        for (EquipmentLoan l : loans) {
            if (l.getStudentId() == studentId) {
                System.out.println("Loan ID: " + l.getId());
                System.out.println("Equipment ID: " + l.getEquipmentId());
                System.out.println("Status: " + l.getStatus());
                System.out.println("----------------");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No records found.");
        }
    }

    // ============================ MODULE 4 ============================

    // Build the report text (used for both screen and file)
    private String buildReport() {
        int borrowed = 0;
        int returned = 0;

        for (EquipmentLoan l : loans) {
            if (l.getStatus() == LoanStatus.BORROWED) {
                borrowed++;
            } else {
                returned++;
            }
        }
        int available = equipment.size() - borrowed;

        String report = "LAB EQUIPMENT REPORT\n"
                + "----------------------\n"
                + "Total Students: " + students.size() + "\n"
                + "Total Equipment: " + equipment.size() + "\n"
                + "Borrowed Items: " + borrowed + "\n"
                + "Available Items: " + available + "\n"
                + "Total Loans: " + loans.size() + "\n"
                + "Returned Loans: " + returned + "\n"
                + "----------------------\n"
                + "EQUIPMENT SUMMARY\n";

        for (Equipment e : equipment) {
            String status = isAvailable(e.getId()) ? "Available" : "Borrowed";
            report += e.getId() + " | " + e.getName() + " | "
                    + e.getAssetTag() + " | " + status + "\n";
        }
        return report;
    }

    public void showReport() {
        System.out.print(buildReport());
    }

    public void saveReport() throws IOException {
        fileManager.saveReport(buildReport());
        System.out.println("Report saved successfully.");  // after saving
    }

    // Getters return copies so outside code cannot change our lists
    public ArrayList<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public ArrayList<Equipment> getEquipment() {
        return new ArrayList<>(equipment);
    }
}