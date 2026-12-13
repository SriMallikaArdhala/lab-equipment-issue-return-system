package com.codegnan.app.javalabequipmentsysapp.program;

import com.codegnan.app.javalabequipmentsysapp.entity.Equipment;
import com.codegnan.app.javalabequipmentsysapp.entity.EquipmentLoan;
import com.codegnan.app.javalabequipmentsysapp.service.LabAssistant;
import com.codegnan.app.javalabequipmentsysapp.service.Student;
import com.codegnan.app.javalabequipmentsysapp.entity.User;
import com.codegnan.app.javalabequipmentsysapp.service.FileManager;
import com.codegnan.app.javalabequipmentsysapp.service.LabService;

import java.io.IOException;
import java.util.Scanner;

public class Main {

    // One Scanner for the whole program
    private static Scanner scanner = new Scanner(System.in);

    private static LabService service;

    // ------------------------------------------------------------
    // Program starts here
    // ------------------------------------------------------------
    public static void main(String[] args) {

        try {
            FileManager fileManager = new FileManager();
            service = new LabService(fileManager);   // loads the saved files
        } catch (IOException e) {
            // A file is invalid or unreadable: stop normal operation
            System.out.println("Cannot start: " + e.getMessage());
            System.out.println("Please correct the file in the data folder.");
            return;
        }

        int choice;

        do {
            System.out.println("\nMAIN MENU");
            System.out.println("1. Lab assistant menu");
            System.out.println("2. Student menu");
            System.out.println("0. Exit");

            choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    showLabAssistantMenu();
                    break;
                case 2:
                    showStudentMenu();
                    break;
                case 0:
                    System.out.println("Thank you!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 0);

        scanner.close();
    }

    // ======================== LAB ASSISTANT MENU ========================

    public static void showLabAssistantMenu() {

        LabAssistant assistant = new LabAssistant();   // built-in, ID 0
        assistant.showProfile();

        int choice;

        do {
            System.out.println("\nLAB ASSISTANT MENU");
            System.out.println("1. Register student");
            System.out.println("2. Add equipment item");
            System.out.println("3. View equipment and availability");
            System.out.println("4. Issue equipment");
            System.out.println("5. Record return");
            System.out.println("6. View reports");
            System.out.println("0. Back");

            choice = readInt("Enter choice: ");

            try {
                switch (choice) {
                    case 1:
                        registerStudent();
                        break;
                    case 2:
                        addEquipment();
                        break;
                    case 3:
                        service.showEquipment();
                        break;
                    case 4:
                        issueEquipment();
                        break;
                    case 5:
                        returnEquipment();
                        break;
                    case 6:
                        viewReports();
                        break;
                    case 0:
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (IllegalArgumentException e) {
                // A business rule was broken
                System.out.println("Error: " + e.getMessage());
            } catch (IOException e) {
                // Saving failed
                System.out.println("File error: " + e.getMessage());
            }

        } while (choice != 0);
    }

    private static void registerStudent() throws IOException {

        System.out.print("Enter student name: ");
        String name = scanner.nextLine();

        System.out.print("Enter department: ");
        String department = scanner.nextLine();

        Student student = service.registerStudent(name, department);

        // Printed only after the file is saved
        System.out.println("Student " + student.getId() + " saved.");
    }

    private static void addEquipment() throws IOException {

        System.out.print("Enter equipment name: ");
        String name = scanner.nextLine();

        System.out.print("Enter asset tag: ");
        String tag = scanner.nextLine();

        // Show the categories array with a loop
        String[] categories = Equipment.getCategories();
        System.out.println("Select category:");
        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }

        int choice = readInt("Enter category choice: ");

        // Check the choice BEFORE using it as an array index
        if (choice < 1 || choice > categories.length) {
            System.out.println("Invalid category choice.");
            return;
        }
        String category = categories[choice - 1];

        Equipment item = service.addEquipment(name, tag, category);

        System.out.println("Equipment " + item.getId()
                + " saved. Tag: " + item.getAssetTag());
    }

    private static void issueEquipment() throws IOException {

        System.out.println("(Enter 0 to cancel)");

        int studentId = readExistingStudentId();
        if (studentId == 0) {
            return;
        }

        int equipmentId = readExistingEquipmentId();
        if (equipmentId == 0) {
            return;
        }

        EquipmentLoan loan = service.issue(studentId, equipmentId);

        System.out.println("Loan " + loan.getId()
                + " saved. Status: " + loan.getStatus());
    }

    private static void returnEquipment() throws IOException {

        int loanId = 0;
        boolean found = false;

        // Ask again until a real loan ID is entered (0 cancels)
        while (!found) {
            loanId = readInt("Enter loan ID to return (0 to cancel): ");

            if (loanId == 0) {
                return;
            }
            if (service.findLoan(loanId) == null) {
                System.out.println("Loan " + loanId + " not found. Try again.");
            } else {
                found = true;
            }
        }

        // Get the equipment before returning, to show its name later
        EquipmentLoan loan = service.findLoan(loanId);
        Equipment item = service.findEquipment(loan.getEquipmentId());

        service.returnItem(loanId);

        System.out.println("Loan saved. Status: RETURNED");
        System.out.println(item.getName() + " is now available.");
    }

    private static void viewReports() throws IOException {

        service.showReport();

        System.out.print("Save report? (yes/no): ");
        String answer = scanner.nextLine().trim();

        if (answer.equalsIgnoreCase("yes")) {
            service.saveReport();
        }
    }

    // ============================ STUDENT MENU ============================

    public static void showStudentMenu() {

        Student student = null;

        // Ask again until a real student ID is entered (0 goes back)
        while (student == null) {
            int studentId = readInt("Enter student ID (0 to go back): ");

            if (studentId == 0) {
                return;
            }

            student = service.findStudent(studentId);

            if (student == null) {
                System.out.println("Student " + studentId
                        + " not found. Try again.");
            }
        }

        // Polymorphism: a User variable holds a Student object
        User user = student;

        int choice;

        do {
            System.out.println("\nSTUDENT MENU");
            System.out.println("1. View my profile");
            System.out.println("2. View equipment");
            System.out.println("3. View my borrowing history");
            System.out.println("0. Back");

            choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    user.showProfile();   // calls the Student version
                    break;
                case 2:
                    service.showEquipment();
                    break;
                case 3:
                    service.showStudentHistory(student.getId());
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 0);
    }

    // ========================== INPUT HELPERS ==========================

    // Keeps asking until the user types a whole number
    private static int readInt(String message) {

        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();

            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Returns an existing student ID, or 0 if the user cancels
    private static int readExistingStudentId() {

        while (true) {
            int id = readInt("Student ID: ");

            if (id == 0 || service.findStudent(id) != null) {
                return id;
            }
            System.out.println("Student " + id + " not found. Try again.");
        }
    }

    // Returns an existing equipment ID, or 0 if the user cancels
    private static int readExistingEquipmentId() {

        while (true) {
            int id = readInt("Equipment ID: ");

            if (id == 0 || service.findEquipment(id) != null) {
                return id;
            }
            System.out.println("Equipment " + id + " not found. Try again.");
        }
    }
}