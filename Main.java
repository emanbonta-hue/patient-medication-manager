import javax.swing.*;
import java.awt.*;
import java.util.Locale;
import java.util.Set;

public class Main {
    static final int MAX_PATIENTS = 50;
    static int count = 0;

    static final Set<String> PENICILLIN_CLASS = Set.of(
            "penicillin", "amoxicillin", "ampicillin", "augmentin", "piperacillin"
    );

    static String[] ids = new String[MAX_PATIENTS];
    static String[] names = new String[MAX_PATIENTS];
    static String[] conditions = new String[MAX_PATIENTS];
    static String[] allergies = new String[MAX_PATIENTS];
    static String[] medications = new String[MAX_PATIENTS];
    static String[] timings = new String[MAX_PATIENTS];
    static String[] handoffNotes = new String[MAX_PATIENTS];
    static int[] dosesTaken = new int[MAX_PATIENTS];
    static int[] totalDoses = new int[MAX_PATIENTS];

    static JTextArea displayArea;

    public static void main(String[] args) {
        addSampleData();
        SwingUtilities.invokeLater(Main::createAndShowGUI);
    }

    static void createAndShowGUI() {
        JFrame frame = new JFrame("Patient Medication Management System (Prototype)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(780, 500);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(8, 8));

        JLabel titleLabel = new JLabel(
                "Patient Medication Management System — In-Memory Session Prototype",
                SwingConstants.CENTER
        );
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));
        frame.add(titleLabel, BorderLayout.NORTH);

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        displayArea.setMargin(new Insets(10, 10, 10, 10));
        frame.add(new JScrollPane(displayArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(8, 1, 6, 6));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 6));

        JButton addBtn = new JButton("1. Add Patient");
        JButton checkBtn = new JButton("2. Allergy & Timing Check");
        JButton logBtn = new JButton("3. Log Dose & Alerts");
        JButton noteBtn = new JButton("4. Update Handoff Note");
        JButton viewAllBtn = new JButton("5a. View All Patients");
        JButton searchBtn = new JButton("5b. Search Patient by ID");
        JButton editNameBtn = new JButton("6. Edit Patient Name");
        JButton removeBtn = new JButton("7. Remove Patient");

        buttonPanel.add(addBtn);
        buttonPanel.add(checkBtn);
        buttonPanel.add(logBtn);
        buttonPanel.add(noteBtn);
        buttonPanel.add(viewAllBtn);
        buttonPanel.add(searchBtn);
        buttonPanel.add(editNameBtn);
        buttonPanel.add(removeBtn);
        frame.add(buttonPanel, BorderLayout.WEST);

        addBtn.addActionListener(e -> addPatientGUI(frame));
        checkBtn.addActionListener(e -> checkAllergyAndTimingGUI(frame));
        logBtn.addActionListener(e -> logDoseAndAlertsGUI(frame));
        noteBtn.addActionListener(e -> updateHandoffNoteGUI(frame));
        viewAllBtn.addActionListener(e -> showAllPatientsGUI());
        searchBtn.addActionListener(e -> searchPatientGUI(frame));
        editNameBtn.addActionListener(e -> editPatientNameGUI(frame));
        removeBtn.addActionListener(e -> removePatientGUI(frame));

        showAllPatientsGUI();
        frame.setVisible(true);
    }

    static void addSampleData() {
        ids[0] = "P01";
        names[0] = "Hanna";
        conditions[0] = "Hypertension";
        allergies[0] = "Penicillin";
        medications[0] = "Amoxicillin";
        timings[0] = "Morning";
        handoffNotes[0] = "Needs Doctor Review";
        dosesTaken[0] = 6;
        totalDoses[0] = 10;

        ids[1] = "P02";
        names[1] = "Samuel";
        conditions[1] = "Type 2 Diabetes";
        allergies[1] = "None";
        medications[1] = "Metformin";
        timings[1] = "Morning & Evening";
        handoffNotes[1] = "Adherent";
        dosesTaken[1] = 18;
        totalDoses[1] = 20;

        count = 2;
    }

    // Core-aligned method names (delegating from GUI handlers)
    static void addPatient(String id, String name, String condition, String allergy,
                           String medication, String timing, int taken, int total) {
        ids[count] = id.trim();
        names[count] = name.trim();
        conditions[count] = condition.trim();
        allergies[count] = allergy.trim();
        medications[count] = medication.trim();
        timings[count] = timing.trim();
        dosesTaken[count] = Math.max(0, taken);
        totalDoses[count] = Math.max(0, total);
        handoffNotes[count] = "New Prescription Added";
        count++;
    }

    static void updatePatientName(int idx, String newName) {
        names[idx] = newName.trim();
    }

    static void removePatient(int idx) {
        for (int i = idx; i < count - 1; i++) {
            ids[i] = ids[i + 1];
            names[i] = names[i + 1];
            conditions[i] = conditions[i + 1];
            allergies[i] = allergies[i + 1];
            medications[i] = medications[i + 1];
            timings[i] = timings[i + 1];
            handoffNotes[i] = handoffNotes[i + 1];
            dosesTaken[i] = dosesTaken[i + 1];
            totalDoses[i] = totalDoses[i + 1];
        }

        count--;
        ids[count] = null;
        names[count] = null;
        conditions[count] = null;
        allergies[count] = null;
        medications[count] = null;
        timings[count] = null;
        handoffNotes[count] = null;
        dosesTaken[count] = 0;
        totalDoses[count] = 0;
    }

    static String checkAllergyAndTiming(int idx) {
        String medLower = medications[idx].toLowerCase(Locale.ROOT);
        String allergyLower = allergies[idx].toLowerCase(Locale.ROOT);
        String timingLower = timings[idx].toLowerCase(Locale.ROOT);

        StringBuilder sb = new StringBuilder();
        sb.append("=== Safety & Timing Check: ").append(names[idx]).append(" (").append(ids[idx]).append(") ===\n\n");

        boolean directMatch = !allergyLower.equals("none") && !allergyLower.isEmpty() &&
                (medLower.contains(allergyLower) || allergyLower.contains(medLower));
        boolean penicillinClassConflict = PENICILLIN_CLASS.contains(allergyLower) && PENICILLIN_CLASS.contains(medLower);

        if (directMatch || penicillinClassConflict) {
            sb.append("[ALERT] ALLERGY CONFLICT: '").append(medications[idx])
              .append("' may conflict with allergy '").append(allergies[idx]).append("'");
            if (penicillinClassConflict && !directMatch) {
                sb.append(" (penicillin-class cross-reactivity prototype rule)");
            }
            sb.append(".\n");
        } else {
            sb.append("Allergy Check: No known direct or class conflict flagged.\n");
        }

        if (timingLower.contains("morning") && timingLower.contains("evening")) {
            sb.append("Timing Note: Twice-daily schedule (Morning & Evening) — space doses evenly.\n");
        } else if (timingLower.isEmpty()) {
            sb.append("Timing Note: Missing dose timing — clarify schedule before confirming.\n");
        } else {
            sb.append("Timing Note: Scheduled for ").append(timings[idx]).append(".\n");
        }

        return sb.toString();
    }

    static String logDoseAndAlerts(int idx, boolean takenDose) {
        String statusMsg;
        if (takenDose) {
            if (dosesTaken[idx] < totalDoses[idx]) {
                dosesTaken[idx]++;
                statusMsg = "Dose logged as TAKEN.";
            } else {
                statusMsg = "All scheduled doses already taken.";
            }
        } else {
            statusMsg = "Dose logged as MISSED.";
        }

        if (handoffNotes[idx] == null || handoffNotes[idx].isBlank()) {
            handoffNotes[idx] = takenDose ? "Adherent" : "Missed Dose";
        }

        double adherence = calculateAdherence(dosesTaken[idx], totalDoses[idx]);
        int remaining = getRemainingDoses(idx);

        StringBuilder sb = new StringBuilder();
        sb.append("=== Dose & Adherence Update: ").append(names[idx]).append(" ===\n\n");
        sb.append(statusMsg).append("\n");
        sb.append(String.format("Adherence Rate: %.1f%% (%d/%d doses taken)%n", adherence, dosesTaken[idx], totalDoses[idx]));
        sb.append("Remaining Doses: ").append(remaining).append("\n");
        sb.append("Preserved Handoff Note: ").append(handoffNotes[idx]).append("\n");

        if (adherence < 80.0) {
            sb.append("[ALERT] Low adherence (< 80%).\n");
        }
        if (remaining <= 3) {
            sb.append("[ALERT] Refill warning (<= 3 doses remaining: ").append(remaining).append(").\n");
        }

        return sb.toString();
    }

    static void updateHandoffNote(int idx, String newNote) {
        handoffNotes[idx] = newNote.trim();
    }

    static int getRemainingDoses(int idx) {
        return Math.max(0, totalDoses[idx] - dosesTaken[idx]);
    }

    static int findPatientIndex(String searchId) {
        for (int i = 0; i < count; i++) {
            if (ids[i].equalsIgnoreCase(searchId)) {
                return i;
            }
        }
        return -1;
    }

    static double calculateAdherence(int taken, int total) {
        if (total <= 0) {
            return 0.0;
        }
        return (taken * 100.0) / total;
    }

    static void addPatientGUI(JFrame parent) {
        if (count >= MAX_PATIENTS) {
            JOptionPane.showMessageDialog(parent, "Patient list is full.");
            return;
        }

        String id = JOptionPane.showInputDialog(parent, "Enter Patient ID:");
        if (id == null || id.trim().isEmpty()) return;

        String name = JOptionPane.showInputDialog(parent, "Enter Patient Name:");
        if (name == null || name.trim().isEmpty()) return;

        String condition = JOptionPane.showInputDialog(parent, "Enter Age/Condition:");
        if (condition == null) condition = "";

        String allergy = JOptionPane.showInputDialog(parent, "Enter Allergy (or 'None'):");
        if (allergy == null || allergy.trim().isEmpty()) allergy = "None";

        String med = JOptionPane.showInputDialog(parent, "Enter Prescribed Medication:");
        if (med == null || med.trim().isEmpty()) med = "Unspecified";

        String timing = JOptionPane.showInputDialog(parent, "Enter Timing (e.g., Morning, Evening, Morning & Evening):");
        if (timing == null) timing = "";

        String takenInput = JOptionPane.showInputDialog(parent, "Enter Doses Taken so far:");
        if (takenInput == null) return;
        String totalInput = JOptionPane.showInputDialog(parent, "Enter Total Scheduled Doses:");
        if (totalInput == null) return;

        int taken;
        int total;
        try {
            taken = Integer.parseInt(takenInput.trim());
            total = Integer.parseInt(totalInput.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(parent, "Please enter valid whole numbers for doses.");
            return;
        }

        addPatient(id, name, condition, allergy, med, timing, taken, total);
        JOptionPane.showMessageDialog(parent, "Patient added successfully!");
        showAllPatientsGUI();
    }

    static void editPatientNameGUI(JFrame parent) {
        String id = JOptionPane.showInputDialog(parent, "Enter Patient ID to edit name:");
        if (id == null || id.trim().isEmpty()) return;

        int idx = findPatientIndex(id.trim());
        if (idx == -1) {
            JOptionPane.showMessageDialog(parent, "Patient not found.");
            return;
        }

        String newName = JOptionPane.showInputDialog(
                parent,
                "Current Name: " + names[idx] + "\nEnter corrected name:",
                names[idx]
        );
        if (newName != null && !newName.trim().isEmpty()) {
            updatePatientName(idx, newName);
            JOptionPane.showMessageDialog(parent, "Patient name updated!");
            showAllPatientsGUI();
        }
    }

    static void removePatientGUI(JFrame parent) {
        String id = JOptionPane.showInputDialog(parent, "Enter Patient ID to remove:");
        if (id == null || id.trim().isEmpty()) return;

        int idx = findPatientIndex(id.trim());
        if (idx == -1) {
            JOptionPane.showMessageDialog(parent, "Patient not found.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                parent,
                "Remove " + ids[idx] + " (" + names[idx] + ") from session memory?",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            removePatient(idx);
            JOptionPane.showMessageDialog(parent, "Patient removed.");
            showAllPatientsGUI();
        }
    }

    static void checkAllergyAndTimingGUI(JFrame parent) {
        String id = JOptionPane.showInputDialog(parent, "Enter Patient ID to check:");
        if (id == null || id.trim().isEmpty()) return;

        int idx = findPatientIndex(id.trim());
        if (idx == -1) {
            JOptionPane.showMessageDialog(parent, "Patient not found.");
            return;
        }
        displayArea.setText(checkAllergyAndTiming(idx));
    }

    static void logDoseAndAlertsGUI(JFrame parent) {
        String id = JOptionPane.showInputDialog(parent, "Enter Patient ID:");
        if (id == null || id.trim().isEmpty()) return;

        int idx = findPatientIndex(id.trim());
        if (idx == -1) {
            JOptionPane.showMessageDialog(parent, "Patient not found.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                parent,
                "Did " + names[idx] + " take a scheduled dose?",
                "Log Dose",
                JOptionPane.YES_NO_CANCEL_OPTION
        );
        if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) {
            return;
        }

        displayArea.setText(logDoseAndAlerts(idx, choice == JOptionPane.YES_OPTION));
    }

    static void updateHandoffNoteGUI(JFrame parent) {
        String id = JOptionPane.showInputDialog(parent, "Enter Patient ID:");
        if (id == null || id.trim().isEmpty()) return;

        int idx = findPatientIndex(id.trim());
        if (idx == -1) {
            JOptionPane.showMessageDialog(parent, "Patient not found.");
            return;
        }

        String newNote = JOptionPane.showInputDialog(
                parent,
                "Current Note: " + handoffNotes[idx] + "\nEnter new handoff note:",
                handoffNotes[idx]
        );
        if (newNote != null && !newNote.trim().isEmpty()) {
            updateHandoffNote(idx, newNote);
            JOptionPane.showMessageDialog(parent, "Handoff note updated!");
            showAllPatientsGUI();
        }
    }

    static void searchPatientGUI(JFrame parent) {
        String id = JOptionPane.showInputDialog(parent, "Enter Patient ID to search:");
        if (id == null || id.trim().isEmpty()) return;

        int idx = findPatientIndex(id.trim());
        if (idx == -1) {
            JOptionPane.showMessageDialog(parent, "Patient not found.");
            return;
        }
        displayArea.setText(formatPatient(idx));
    }

    static void showAllPatientsGUI() {
        if (count == 0) {
            displayArea.setText("No patients recorded.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== ALL PATIENT MEDICATION SUMMARIES (SESSION MEMORY) ===\n");
        for (int i = 0; i < count; i++) {
            sb.append(formatPatient(i));
        }
        displayArea.setText(sb.toString());
    }

    static String formatPatient(int i) {
        double adherence = calculateAdherence(dosesTaken[i], totalDoses[i]);
        int remaining = getRemainingDoses(i);
        String alertFlag = (adherence < 80.0 || remaining <= 3) ? " [ALERT]" : "";

        return "------------------------------------------------------------\n" +
               "ID: " + ids[i] + " | Name: " + names[i] + " | Condition: " + conditions[i] + "\n" +
               "Medication: " + medications[i] + " (" + timings[i] + ") | Allergy: " + allergies[i] + "\n" +
               String.format("Adherence: %.1f%% (%d/%d) | Remaining Doses: %d%s%n",
                       adherence, dosesTaken[i], totalDoses[i], remaining, alertFlag) +
               "Handoff Note: " + handoffNotes[i] + "\n";
    }
}