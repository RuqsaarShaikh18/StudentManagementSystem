package studentmanagementsystem;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;

public class StudentManagementSystem extends JFrame {

    // ================= COLORS =================
    private static final Color NAVY        = new Color(25, 39, 67);
    private static final Color BLUE        = new Color(74, 123, 255);
    private static final Color BG          = new Color(241, 244, 250);
    private static final Color TEXT        = new Color(39, 51, 75);
    private static final Color MUTED       = new Color(120, 132, 155);
    private static final Color BORDER      = new Color(220, 227, 240);
    private static final Color ZEBRA       = new Color(248, 250, 254);
    private static final Color SUCCESS     = new Color(34, 166, 110);
    private static final Color DANGER      = new Color(232, 67, 85);
    private static final Color ORANGE      = new Color(255, 152, 61);
    private static final Color SIDEBAR_TXT = new Color(190, 204, 230);

    private static final String[] COLUMNS = {"Roll No.", "Full Name", "Course", "Year", "Phone", "Email"};
    private static final String[] YEARS = {"FY", "SY", "TY", "Other"};

    private final List<String[]> students = new ArrayList<>();

    private final Path dataFile = Paths.get(
        System.getProperty("user.home"),
        "StudentManagementSystem_students.csv"
    );

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JLabel pageTitle;
    private JLabel pageSubtitle;
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();

    private JLabel totalStudentsLabel;
    private JLabel totalCoursesLabel;

    private DefaultTableModel studentsModel;
    private DefaultTableModel updateModel;
    private DefaultTableModel deleteModel;

    private JTable studentsTable;
    private JTable updateTable;
    private JTable deleteTable;

    private JTextField searchField;

    // Add form fields
    private JTextField addRoll, addName, addCourse, addPhone, addEmail;
    private JComboBox<String> addYear;

    // Update form fields
    private JTextField updRoll, updName, updCourse, updPhone, updEmail;
    private JComboBox<String> updYear;
    private String rollBeingUpdated = null;

    public StudentManagementSystem() {
        setTitle("StudentHub - Student Management System");
        setSize(1250, 780);
        setMinimumSize(new Dimension(1050, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        loadStudents();

        add(createSidebar(), BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);

        refreshAllTables();
        updateDashboard();
        showPage("Dashboard");
    }

    // ================= SIDEBAR =================

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(NAVY);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(30, 24, 25, 20));

        JLabel logo = new JLabel("StudentHub");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("CAMPUS ADMIN");
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        subtitle.setForeground(SIDEBAR_TXT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(logo);
        top.add(Box.createVerticalStrut(4));
        top.add(subtitle);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(10, 14, 10, 14));

        addMenuButton(menu, "Dashboard");
        addMenuButton(menu, "Students");
        addMenuButton(menu, "Add Student");
        addMenuButton(menu, "Update Student");
        addMenuButton(menu, "Delete Student");

        JPanel menuWrapper = new JPanel(new BorderLayout());
        menuWrapper.setOpaque(false);
        menuWrapper.add(menu, BorderLayout.NORTH);

        JLabel footer = new JLabel("<html>Student Records<br>Management System</html>");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(SIDEBAR_TXT);
        footer.setBorder(new EmptyBorder(15, 24, 20, 10));

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(menuWrapper, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addMenuButton(JPanel menu, String name) {
        JButton button = new JButton(name);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(Color.WHITE);
        button.setBackground(NAVY);
        button.setOpaque(true);
        button.setBorder(new EmptyBorder(12, 18, 12, 12));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setPreferredSize(new Dimension(190, 46));

        button.addActionListener(e -> showPage(name));

        menuButtons.put(name, button);
        menu.add(button);
        menu.add(Box.createVerticalStrut(6));
    }

    private void highlightMenu(String active) {
        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {
            entry.getValue().setBackground(entry.getKey().equals(active) ? BLUE : NAVY);
        }
    }

    // ================= MAIN AREA =================

    private JPanel createMainArea() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(BG);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(28, 30, 18, 30));

        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        pageTitle.setForeground(TEXT);
        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        pageSubtitle = new JLabel("Welcome to StudentHub.");
        pageSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pageSubtitle.setForeground(MUTED);
        pageSubtitle.setBorder(new EmptyBorder(6, 0, 0, 0));
        pageSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(pageTitle);
        header.add(pageSubtitle);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setOpaque(false);
        mainPanel.setBorder(new EmptyBorder(0, 30, 25, 30));

        mainPanel.add(createDashboardPage(), "Dashboard");
        mainPanel.add(createStudentsPage(), "Students");
        mainPanel.add(createAddPage(), "Add Student");
        mainPanel.add(createUpdatePage(), "Update Student");
        mainPanel.add(createDeletePage(), "Delete Student");

        area.add(header, BorderLayout.NORTH);
        area.add(mainPanel, BorderLayout.CENTER);

        return area;
    }

    private void showPage(String page) {
        pageTitle.setText(page);
        highlightMenu(page);

        switch (page) {
            case "Dashboard":
                pageSubtitle.setText("Overview of student records.");
                updateDashboard();
                break;
            case "Students":
                pageSubtitle.setText("View and search all student records.");
                refreshAllTables();
                break;
            case "Add Student":
                pageSubtitle.setText("Enter details to register a new student.");
                break;
            case "Update Student":
                pageSubtitle.setText("Select a student and update their details.");
                refreshAllTables();
                break;
            case "Delete Student":
                pageSubtitle.setText("Select a student to remove their record.");
                refreshAllTables();
                break;
            default:
                break;
        }

        cardLayout.show(mainPanel, page);
    }

    // ================= DASHBOARD =================

    private JPanel createDashboardPage() {
        JPanel panel = new JPanel(new BorderLayout(0, 22));
        panel.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 0));
        cards.setOpaque(false);

        totalStudentsLabel = new JLabel("0");
        totalCoursesLabel = new JLabel("0");

        cards.add(createStatCard("TOTAL STUDENTS", totalStudentsLabel, BLUE));
        cards.add(createStatCard("COURSES", totalCoursesLabel, SUCCESS));
        cards.add(createStatCard("STATUS", new JLabel("Ready"), ORANGE));

        JPanel welcome = createCard(new EmptyBorder(32, 36, 32, 36));
        welcome.setLayout(new BoxLayout(welcome, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Welcome to StudentHub");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
            "<html>Manage your student records from one place.<br><br>"
            + "&bull; Add new students<br>"
            + "&bull; View and search student information<br>"
            + "&bull; Update existing student details<br>"
            + "&bull; Delete student records<br>"
            + "&bull; Records are saved automatically on your computer</html>"
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        description.setForeground(MUTED);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addButton = primaryButton("Add New Student");
        addButton.addActionListener(e -> showPage("Add Student"));

        JButton viewButton = secondaryButton("View Students");
        viewButton.addActionListener(e -> showPage("Students"));

        buttonRow.add(addButton);
        buttonRow.add(viewButton);
        buttonRow.setMaximumSize(buttonRow.getPreferredSize());

        welcome.add(heading);
        welcome.add(Box.createVerticalStrut(16));
        welcome.add(description);
        welcome.add(Box.createVerticalStrut(28));
        welcome.add(buttonRow);
        welcome.add(Box.createVerticalGlue());

        panel.add(cards, BorderLayout.NORTH);
        panel.add(welcome, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatCard(String title, JLabel value, Color accent) {
        JPanel card = createCard(new CompoundBorder(
            new MatteBorder(0, 6, 0, 0, accent),
            new EmptyBorder(22, 24, 22, 24)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        value.setFont(new Font("Segoe UI", Font.BOLD, 28));
        value.setForeground(TEXT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        value.setBorder(new EmptyBorder(8, 0, 0, 0));

        card.add(label);
        card.add(value);

        return card;
    }

    private void updateDashboard() {
        if (totalStudentsLabel == null) return;

        totalStudentsLabel.setText(String.valueOf(students.size()));

        Set<String> courses = new HashSet<>();
        for (String[] s : students) {
            courses.add(s[2].trim().toLowerCase());
        }
        totalCoursesLabel.setText(String.valueOf(courses.size()));
    }

    // ================= STUDENTS PAGE =================

    private JPanel createStudentsPage() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);

        searchField = new JTextField();
        styleField(searchField);
        searchField.setToolTipText("Search by any detail");

        JButton searchButton = primaryButton("Search");
        JButton resetButton = secondaryButton("Reset");

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(searchButton);
        searchButtons.add(resetButton);

        top.add(searchField, BorderLayout.CENTER);
        top.add(searchButtons, BorderLayout.EAST);

        studentsModel = createTableModel();
        studentsTable = createTable(studentsModel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);

        JButton updateButton = primaryButton("Update Selected");
        JButton deleteButton = dangerButton("Delete Selected");

        updateButton.addActionListener(e -> openSelectedStudentForUpdate());
        deleteButton.addActionListener(e -> deleteSelectedStudent(studentsTable));

        actions.add(updateButton);
        actions.add(deleteButton);

        searchButton.addActionListener(e -> filterStudents());
        searchField.addActionListener(e -> filterStudents());
        resetButton.addActionListener(e -> {
            searchField.setText("");
            studentsTable.setRowSorter(null);
            refreshAllTables();
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(createScroll(studentsTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private void filterStudents() {
        String query = searchField.getText().trim();

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(studentsModel);
        studentsTable.setRowSorter(sorter);

        if (!query.isEmpty()) {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
        }
    }

    // ================= ADD STUDENT PAGE =================

    private JPanel createAddPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        addRoll = new JTextField();
        addName = new JTextField();
        addCourse = new JTextField();
        addPhone = new JTextField();
        addEmail = new JTextField();
        addYear = new JComboBox<>(YEARS);

        styleField(addRoll);
        styleField(addName);
        styleField(addCourse);
        styleField(addPhone);
        styleField(addEmail);
        styleCombo(addYear);

        addRoll.setToolTipText("Enter roll number");
        addName.setToolTipText("Enter full name");
        addCourse.setToolTipText("Enter course");
        addPhone.setToolTipText("Enter phone number");
        addEmail.setToolTipText("Enter email address");

        JPanel grid = new JPanel(new GridLayout(3, 2, 22, 18));
        grid.setOpaque(false);
        grid.add(labeledField("Roll Number *", addRoll));
        grid.add(labeledField("Full Name *", addName));
        grid.add(labeledField("Course *", addCourse));
        grid.add(labeledField("Year", addYear));
        grid.add(labeledField("Phone", addPhone));
        grid.add(labeledField("Email", addEmail));

        JButton addButton = successButton("Add Student");
        JButton clearButton = secondaryButton("Clear Form");

        addButton.addActionListener(e -> addStudent());
        clearButton.addActionListener(e -> clearAddForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(clearButton);

        JPanel form = createCard(new EmptyBorder(28, 32, 28, 32));
        form.setLayout(new BorderLayout(0, 24));
        form.add(grid, BorderLayout.CENTER);
        form.add(buttons, BorderLayout.SOUTH);

        panel.add(form, BorderLayout.NORTH);

        return panel;
    }

    private void addStudent() {
        String roll = addRoll.getText().trim();
        String name = addName.getText().trim();
        String course = addCourse.getText().trim();
        String year = String.valueOf(addYear.getSelectedItem());
        String phone = addPhone.getText().trim();
        String email = addEmail.getText().trim();

        String error = validateStudent(roll, name, course, phone, email);
        if (error != null) {
            showError(error);
            return;
        }

        if (findStudent(roll) != -1) {
            showError("This roll number already exists.");
            return;
        }

        students.add(new String[]{roll, name, course, year, phone, email});

        saveStudents();
        refreshAllTables();
        updateDashboard();
        clearAddForm();

        JOptionPane.showMessageDialog(this, "Student added successfully!",
            "Success", JOptionPane.INFORMATION_MESSAGE);

        showPage("Students");
    }

    private void clearAddForm() {
        addRoll.setText("");
        addName.setText("");
        addCourse.setText("");
        addPhone.setText("");
        addEmail.setText("");
        addYear.setSelectedIndex(0);
    }

    // ================= UPDATE STUDENT PAGE =================

    private JPanel createUpdatePage() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);

        updateModel = createTableModel();
        updateTable = createTable(updateModel);

        JLabel instruction = new JLabel(
            "Step 1: Select a student from the table, then click \"Load Selected Student\"."
        );
        instruction.setFont(new Font("Segoe UI", Font.BOLD, 13));
        instruction.setForeground(TEXT);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(instruction, BorderLayout.NORTH);
        top.add(createScroll(updateTable), BorderLayout.CENTER);

        updRoll = new JTextField();
        updName = new JTextField();
        updCourse = new JTextField();
        updPhone = new JTextField();
        updEmail = new JTextField();
        updYear = new JComboBox<>(YEARS);

        styleField(updRoll);
        styleField(updName);
        styleField(updCourse);
        styleField(updPhone);
        styleField(updEmail);
        styleCombo(updYear);

        JPanel grid = new JPanel(new GridLayout(3, 2, 22, 18));
        grid.setOpaque(false);
        grid.add(labeledField("Roll Number", updRoll));
        grid.add(labeledField("Full Name", updName));
        grid.add(labeledField("Course", updCourse));
        grid.add(labeledField("Year", updYear));
        grid.add(labeledField("Phone", updPhone));
        grid.add(labeledField("Email", updEmail));

        JButton loadButton = secondaryButton("Load Selected Student");
        JButton saveButton = successButton("Save Changes");
        JButton clearButton = secondaryButton("Clear Form");

        loadButton.addActionListener(e -> loadSelectedForUpdate());
        saveButton.addActionListener(e -> updateStudent());
        clearButton.addActionListener(e -> clearUpdateForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(loadButton);
        buttons.add(saveButton);
        buttons.add(clearButton);

        JPanel form = createCard(new EmptyBorder(24, 28, 24, 28));
        form.setLayout(new BorderLayout(0, 20));
        form.add(grid, BorderLayout.CENTER);
        form.add(buttons, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.CENTER);
        panel.add(form, BorderLayout.SOUTH);

        return panel;
    }

    private void openSelectedStudentForUpdate() {
        int viewRow = studentsTable.getSelectedRow();

        if (viewRow == -1) {
            showError("Please select a student from the Students table.");
            return;
        }

        int modelRow = studentsTable.convertRowIndexToModel(viewRow);
        String roll = String.valueOf(studentsModel.getValueAt(modelRow, 0));

        showPage("Update Student");
        selectRowByRoll(updateTable, updateModel, roll);
        loadSelectedForUpdate();
    }

    private void selectRowByRoll(JTable table, DefaultTableModel model, String roll) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (roll.equals(String.valueOf(model.getValueAt(i, 0)))) {
                int viewIndex = table.convertRowIndexToView(i);
                table.setRowSelectionInterval(viewIndex, viewIndex);
                table.scrollRectToVisible(table.getCellRect(viewIndex, 0, true));
                return;
            }
        }
    }

    private void loadSelectedForUpdate() {
        int viewRow = updateTable.getSelectedRow();

        if (viewRow == -1) {
            showError("Select a student from the table first.");
            return;
        }

        int modelRow = updateTable.convertRowIndexToModel(viewRow);
        String roll = String.valueOf(updateModel.getValueAt(modelRow, 0));

        int index = findStudent(roll);
        if (index == -1) {
            showError("Student record not found.");
            return;
        }

        String[] s = students.get(index);
        rollBeingUpdated = s[0];

        updRoll.setText(s[0]);
        updName.setText(s[1]);
        updCourse.setText(s[2]);
        selectYear(updYear, s[3]);
        updPhone.setText(s[4]);
        updEmail.setText(s[5]);
    }

    private void updateStudent() {
        if (rollBeingUpdated == null) {
            showError("Please select and load a student first.");
            return;
        }

        String roll = updRoll.getText().trim();
        String name = updName.getText().trim();
        String course = updCourse.getText().trim();
        String year = String.valueOf(updYear.getSelectedItem());
        String phone = updPhone.getText().trim();
        String email = updEmail.getText().trim();

        String error = validateStudent(roll, name, course, phone, email);
        if (error != null) {
            showError(error);
            return;
        }

        if (!roll.equals(rollBeingUpdated) && findStudent(roll) != -1) {
            showError("This roll number already exists.");
            return;
        }

        int index = findStudent(rollBeingUpdated);
        if (index == -1) {
            showError("Student record not found. Please load it again.");
            return;
        }

        students.set(index, new String[]{roll, name, course, year, phone, email});
        rollBeingUpdated = roll;

        saveStudents();
        refreshAllTables();
        updateDashboard();

        JOptionPane.showMessageDialog(this, "Student updated successfully!",
            "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearUpdateForm() {
        updRoll.setText("");
        updName.setText("");
        updCourse.setText("");
        updPhone.setText("");
        updEmail.setText("");
        updYear.setSelectedIndex(0);
        rollBeingUpdated = null;
        updateTable.clearSelection();
    }

    // ================= DELETE STUDENT PAGE =================

    private JPanel createDeletePage() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);

        deleteModel = createTableModel();
        deleteTable = createTable(deleteModel);

        JLabel instruction = new JLabel(
            "Select a student below, then click \"Delete Selected Student\". This cannot be undone."
        );
        instruction.setFont(new Font("Segoe UI", Font.BOLD, 13));
        instruction.setForeground(TEXT);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(instruction, BorderLayout.NORTH);
        top.add(createScroll(deleteTable), BorderLayout.CENTER);

        JButton deleteButton = dangerButton("Delete Selected Student");
        deleteButton.addActionListener(e -> deleteSelectedStudent(deleteTable));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bottom.setOpaque(false);
        bottom.add(deleteButton);

        panel.add(top, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void deleteSelectedStudent(JTable table) {
        int viewRow = table.getSelectedRow();

        if (viewRow == -1) {
            showError("Please select a student first.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        String roll = String.valueOf(table.getModel().getValueAt(modelRow, 0));
        String name = String.valueOf(table.getModel().getValueAt(modelRow, 1));

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete record of " + name + " (Roll No. " + roll + ")?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        int index = findStudent(roll);
        if (index != -1) {
            students.remove(index);
        }

        if (rollBeingUpdated != null && rollBeingUpdated.equals(roll)) {
            clearUpdateForm();
        }

        saveStudents();
        refreshAllTables();
        updateDashboard();
    }

    // ================= DATA HELPERS =================

    private String validateStudent(String roll, String name, String course,
                                   String phone, String email) {
        if (roll.isEmpty() || name.isEmpty() || course.isEmpty()) {
            return "Roll Number, Full Name and Course are required.";
        }
        if (!phone.isEmpty() && !phone.matches("[0-9+()\\- ]{7,20}")) {
            return "Please enter a valid phone number.";
        }
        if (!email.isEmpty() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return "Please enter a valid email address.";
        }
        return null;
    }

    private int findStudent(String roll) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i)[0].equalsIgnoreCase(roll)) {
                return i;
            }
        }
        return -1;
    }

    private void selectYear(JComboBox<String> combo, String year) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (year.equals(combo.getItemAt(i))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.addItem(year);
        combo.setSelectedItem(year);
    }

    private void refreshAllTables() {
        fillModel(studentsModel);
        fillModel(updateModel);
        fillModel(deleteModel);
    }

    private void fillModel(DefaultTableModel model) {
        if (model == null) return;
        model.setRowCount(0);
        for (String[] s : students) {
            model.addRow(s);
        }
    }

    private void loadStudents() {
        students.clear();

        if (!Files.exists(dataFile)) return;

        try {
            List<String> lines = Files.readAllLines(dataFile, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;

                String[] parts = parseCsvLine(line);
                if (parts.length < 6) continue;
                if (parts[0].equals("Roll No.")) continue;

                students.add(Arrays.copyOf(parts, 6));
            }
        } catch (IOException ex) {
            showError("Could not load saved data:\n" + ex.getMessage());
        }
    }

    private void saveStudents() {
        List<String> lines = new ArrayList<>();
        lines.add("Roll No.,Full Name,Course,Year,Phone,Email");

        for (String[] s : students) {
            StringJoiner joiner = new StringJoiner(",");
            for (String value : s) {
                joiner.add(escapeCsv(value));
            }
            lines.add(joiner.toString());
        }

        try {
            Files.write(dataFile, lines, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            showError("Could not save data:\n" + ex.getMessage());
        }
    }

    private String escapeCsv(String value) {
        String v = (value == null) ? "" : value;
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }

        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ================= UI HELPERS =================

    private JPanel createCard(Border innerBorder) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER), innerBorder
        ));
        return card;
    }

    private JPanel labeledField(String text, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT);

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(new Dimension(250, 40));
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setForeground(TEXT);
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(250, 40));
    }

    private JScrollPane createScroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private DefaultTableModel createTableModel() {
        return new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setForeground(TEXT);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(BLUE);
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new ZebraRenderer());

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setBackground(NAVY);
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setOpaque(true);
                return this;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        return table;
    }

    private static class ZebraRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (!isSelected) {
                setBackground(row % 2 == 0 ? Color.WHITE : ZEBRA);
                setForeground(TEXT);
            }
            setBorder(new EmptyBorder(0, 12, 0, 12));
            return this;
        }
    }

    private void styleButton(JButton button, Color bg, Color fg) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 22, 10, 22));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, BLUE, Color.WHITE);
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, new Color(226, 232, 245), TEXT);
        return button;
    }

    private JButton successButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, SUCCESS, Color.WHITE);
        return button;
    }

    private JButton dangerButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, DANGER, Color.WHITE);
        return button;
    }

    // ================= MAIN =================

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new StudentManagementSystem().setVisible(true));
    }
}