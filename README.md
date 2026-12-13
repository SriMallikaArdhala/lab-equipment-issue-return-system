## Lab Equipment Issue and Return System
A Java console-based application for managing college laboratory equipment and tracking temporary borrowing by students. The system allows a Lab Assistant to register students, add equipment, issue and return items, and generate a lab report. Students can view their profile, check equipment availability, and review their own borrowing history.
## Project Overview
The application maintains records for:
- Students
- Individual physical equipment items
- Equipment loans and their status (BORROWED or RETURNED)
Each physical equipment item has its own generated equipment ID and a unique asset tag. The system checks borrowing rules before issuing an item and retains returned loans as history.

Records are stored locally in UTF-8 text files. Existing records are loaded when the application starts.
Features
# Lab Assistant
- Register a student with a name and department.
- Add equipment with a name, asset tag, and category.
- View equipment details and current availability.
- Issue available equipment to a registered student.
- Record the return of an issued item.
- View a lab summary report.
- Save the report to report.txt.
# Student
- Access the student menu using a registered student ID.
- View their profile.
- View equipment and its availability.
- View their own borrowing history.
# Validation and business rules
- Required text fields cannot be blank.
- Equipment categories are restricted to Electronics, Physics, Tools, and Other.
- Asset tags are trimmed and converted to uppercase before duplicate checking.
- A student and an equipment item must both exist before an issue is recorded.
- An equipment item cannot have more than one active (BORROWED) loan.
- A student cannot have more than one active borrowed item at a time.
- A loan can be returned only once.
- Returned loan records remain available in borrowing history.
- Invalid menu input and unknown IDs are handled with user-facing messages.
## Tech Stack
Technology	Usage
Java 21	Application language and runtime
Java OOP	Abstraction, encapsulation, inheritance, method overriding, and polymorphism
ArrayList	Stores student, equipment, and loan records in memory
HashSet	Prevents duplicate asset tags
Java File I/O / NIO	Reads and writes local text files
UTF-8 text files	Persistent record storage


IDE: IntelliJ IDEA or Eclipse can be used.
Project Structure
The source packages in this project are organized as follows:

```text
## Project Structure

```text
LabEquipmentIssueReturnSystem/
├── src/
│   └── com/codegnan/app/javalabequipmentsysapp/
│       ├── Main.java
│       ├── User.java
│       ├── Student.java
│       ├── LabAssistant.java
│       ├── Equipment.java
│       ├── EquipmentLoan.java
│       ├── LoanStatus.java
│       ├── LabService.java
│       └── FileManager.java
├── data/
│   ├── students.txt
│   ├── equipment.txt
│   └── loans.txt
└── README.md
```

Main handles console menus and input. LabService contains application operations and business rules. FileManager handles reading and writing records. Entity classes represent the application records.
The tree above describes the source organization and the data files used by the application. If your IDE uses a different source-root layout, keep the Java package declarations unchanged and adjust the run configuration accordingly.

## Prerequisites
- JDK 21 installed.
- IntelliJ IDEA, Eclipse, or another Java IDE.
- No external database or third-party Java library is required by the described implementation.
# Check the Java installation:
java -version
javac -version
Both commands should report Java 21.
## Setup and Run
Option 1: Run from IntelliJ IDEA
1. Open the project in IntelliJ IDEA.
2. Confirm that the Project SDK is set to JDK 21.
3. Ensure the source folder is marked as a Sources Root if required.
4. Open Main.java in the program package.
5. Run the main() method.
6. The application displays the main menu in the Run console.
Option 2: Compile and run from a terminal
If the project source files are under src/ and preserve the package directory structure, open a terminal in the project root and run:
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.codegnan.app.javalabequipmentsysapp.program.Main
On Windows PowerShell, use:
New-Item -ItemType Directory -Force out
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
java -cp out com.codegnan.app.javalabequipmentsysapp.program.Main
If your source folder is named differently, replace src in the compile command with that folder.
Environment Variables
The current implementation does not require application-specific environment variables.

It uses the installed JDK. Configure JAVA_HOME only if your operating system or IDE needs it to locate Java.

Example (macOS/Linux):
export JAVA_HOME=/path/to/jdk-21
export PATH="$JAVA_HOME/bin:$PATH"
Example (Windows PowerShell, for the current terminal session):
$env:JAVA_HOME = "C:\Path\To\JDK-21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Replace the example path with the actual JDK 21 installation path on your computer.
Data Files
The application stores records in a data folder:
File	Record format
students.txt	`id
equipment.txt	`id
loans.txt	`id
report.txt	Human-readable report and equipment summary


## Contribution:
Requirement analysis, Java implementation, file handling,
validation, testing, and project documentation.
Suggested Test Scenarios
- Enter an invalid menu choice or non-numeric input.
- Register a student with valid details.
- Add equipment with each allowed category.
- Try adding an asset tag that already exists, including a different letter case.
- Try selecting an invalid category.
- Issue equipment using an unknown student or equipment ID.
- Try issuing an item that is already borrowed.
- Try giving a second active item to the same student.
- Return a loan and try returning it again.
- Restart the application and verify that saved records are loaded.
- Generate a report when there are no records and after adding sample records.
## Limitations
- The interface is console-based.
- Role selection is not protected by password authentication.
- Only one active borrowed item is allowed per student.
- Data is stored in local text files, not a centralized database.
- The application is intended as a small academic project, not a multi-user production inventory platform.
## Future Enhancements
- Add authentication and role-based access control.
- Move persistent data to a relational database.
- Add a graphical or web interface.
- Add due dates and return reminders.
- Add more detailed reports and an audit history.
