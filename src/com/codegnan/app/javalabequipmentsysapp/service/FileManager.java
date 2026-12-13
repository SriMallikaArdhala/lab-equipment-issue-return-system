package com.codegnan.app.javalabequipmentsysapp.service;

import com.codegnan.app.javalabequipmentsysapp.entity.Equipment;
import com.codegnan.app.javalabequipmentsysapp.entity.EquipmentLoan;
import com.codegnan.app.javalabequipmentsysapp.service.Student;
import com.codegnan.app.javalabequipmentsysapp.enums.LoanStatus;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;

public class FileManager {

    // Folder where all text files are stored
    private Path dataFolder = Paths.get("c:\\data");

    // Create the data folder if it does not exist
    public FileManager() throws IOException {
        Files.createDirectories(dataFolder);
    }

    // ------------------------------------------------------------
    // Read all lines of a file into a list
    // ------------------------------------------------------------
    private ArrayList<String> readLines(String fileName) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        Path file = dataFolder.resolve(fileName);

        // First run: file is missing, so return an empty list
        if (!Files.exists(file)) {
            return lines;
        }

        // try-with-resources closes the reader automatically
        try (BufferedReader reader =
                     Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while (line != null) {
                lines.add(line);
                line = reader.readLine();
            }
        } catch (IOException e) {
            throw new IOException("Cannot read " + fileName + ": " + e.getMessage());
        }

        return lines;
    }

    // ------------------------------------------------------------
    // Write lines to a temp file, then replace the real file
    // ------------------------------------------------------------
    private void writeLines(String fileName, ArrayList<String> lines)
            throws IOException {

        Path file = dataFolder.resolve(fileName);
        Path temp = dataFolder.resolve(fileName + ".tmp");

        try (BufferedWriter writer =
                     Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            for (int i = 0; i < lines.size(); i++) {
                writer.write(lines.get(i));
                writer.newLine();
            }
        }

        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    // ============================ STUDENTS ============================

    public void saveStudents(ArrayList<Student> students) throws IOException {
        ArrayList<String> lines = new ArrayList<>();

        for (Student s : students) {
            // format: id|name|department
            lines.add(s.getId() + "|" + s.getName() + "|" + s.getDepartment());
        }

        writeLines("students.txt", lines);
    }

    public ArrayList<Student> loadStudents() throws IOException {
        ArrayList<Student> students = new ArrayList<>();
        HashSet<Integer> usedIds = new HashSet<>();
        int lineNumber = 0;

        for (String line : readLines("students.txt")) {
            lineNumber++;

            // -1 keeps an empty last field
            String[] fields = line.split("\\|", -1);

            try {
                if (fields.length != 3) {
                    throw new IllegalArgumentException("wrong number of fields");
                }

                int id = Integer.parseInt(fields[0].trim());

                if (id <= 0) {
                    throw new IllegalArgumentException("ID must be positive");
                }
                if (fields[1].isBlank() || fields[2].isBlank()) {
                    throw new IllegalArgumentException("name or department is blank");
                }
                if (!usedIds.add(id)) {
                    throw new IllegalArgumentException("duplicate ID");
                }

                students.add(new Student(id, fields[1].trim(), fields[2].trim()));

            } catch (IllegalArgumentException e) {
                // NumberFormatException is also an IllegalArgumentException
                throw new IOException("Invalid students.txt at line "
                        + lineNumber + ": " + e.getMessage());
            }
        }

        return students;
    }

    // ============================ EQUIPMENT ============================

    public void saveEquipment(ArrayList<Equipment> equipment) throws IOException {
        ArrayList<String> lines = new ArrayList<>();

        for (Equipment e : equipment) {
            // format: id|name|assetTag|category
            lines.add(e.getId() + "|" + e.getName() + "|"
                    + e.getAssetTag() + "|" + e.getCategory());
        }

        writeLines("equipment.txt", lines);
    }

    public ArrayList<Equipment> loadEquipment() throws IOException {
        ArrayList<Equipment> equipment = new ArrayList<>();
        HashSet<Integer> usedIds = new HashSet<>();
        int lineNumber = 0;

        for (String line : readLines("equipment.txt")) {
            lineNumber++;
            String[] fields = line.split("\\|", -1);

            try {
                if (fields.length != 4) {
                    throw new IllegalArgumentException("wrong number of fields");
                }

                int id = Integer.parseInt(fields[0].trim());

                if (id <= 0) {
                    throw new IllegalArgumentException("ID must be positive");
                }
                if (fields[1].isBlank() || fields[2].isBlank()
                        || fields[3].isBlank()) {
                    throw new IllegalArgumentException("a field is blank");
                }
                if (!Equipment.isValidCategory(fields[3].trim())) {
                    throw new IllegalArgumentException("unknown category");
                }
                if (!usedIds.add(id)) {
                    throw new IllegalArgumentException("duplicate ID");
                }

                equipment.add(new Equipment(id, fields[1].trim(),
                        fields[2].trim(), fields[3].trim()));

            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid equipment.txt at line "
                        + lineNumber + ": " + e.getMessage());
            }
        }

        return equipment;
    }

    // ============================== LOANS ==============================

    public void saveLoans(ArrayList<EquipmentLoan> loans) throws IOException {
        ArrayList<String> lines = new ArrayList<>();

        for (EquipmentLoan l : loans) {
            // format: id|studentId|equipmentId|status
            lines.add(l.getId() + "|" + l.getStudentId() + "|"
                    + l.getEquipmentId() + "|" + l.getStatus());
        }

        writeLines("loans.txt", lines);
    }

    public ArrayList<EquipmentLoan> loadLoans() throws IOException {
        ArrayList<EquipmentLoan> loans = new ArrayList<>();
        HashSet<Integer> usedIds = new HashSet<>();
        int lineNumber = 0;

        for (String line : readLines("loans.txt")) {
            lineNumber++;
            String[] fields = line.split("\\|", -1);

            try {
                if (fields.length != 4) {
                    throw new IllegalArgumentException("wrong number of fields");
                }

                int id = Integer.parseInt(fields[0].trim());
                int studentId = Integer.parseInt(fields[1].trim());
                int equipmentId = Integer.parseInt(fields[2].trim());

                if (id <= 0 || studentId <= 0 || equipmentId <= 0) {
                    throw new IllegalArgumentException("IDs must be positive");
                }

                // valueOf throws IllegalArgumentException for a wrong status
                LoanStatus status = LoanStatus.valueOf(fields[3].trim());

                if (!usedIds.add(id)) {
                    throw new IllegalArgumentException("duplicate ID");
                }

                loans.add(new EquipmentLoan(id, studentId, equipmentId, status));

            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid loans.txt at line "
                        + lineNumber + ": " + e.getMessage());
            }
        }

        return loans;
    }

    // ============================== REPORT ==============================

    // report.txt is only written, it is never loaded as project data
    public void saveReport(String report) throws IOException {
        ArrayList<String> lines = new ArrayList<>();

        String[] parts = report.split("\n");
        for (int i = 0; i < parts.length; i++) {
            lines.add(parts[i]);
        }

        writeLines("report.txt", lines);
    }
}