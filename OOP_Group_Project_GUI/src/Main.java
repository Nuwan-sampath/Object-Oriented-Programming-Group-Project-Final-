import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.Vector;

// =========================================================================
// MAIN ENTRY & LOGIN FRAME
// =========================================================================
public class Main extends JFrame {

    private Color purpleColor = new Color(124, 58, 237);
    private Color lightGray = new Color(229, 231, 235);

    private JPanel cardsPanel;
    private CardLayout cardLayout;
    private JLabel lblSignInTab1, lblSignUpTab1, lblSignInTab2, lblSignUpTab2;

    private String selectedSignInRole = "Admin";
    private String selectedSignUpRole = "Admin";

    // XAMPP Configurations
    public static final String DB_URL = "jdbc:mysql://localhost:3306/faculty_db";
    public static final String DB_USER = "root";
    public static final String DB_PASS = "";

    public Main() {
        setTitle("Faculty Management System");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // Left Branding Panel
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(purpleColor);
        JPanel leftContent = new JPanel(new GridLayout(4, 1, 10, 10));
        leftContent.setBackground(purpleColor);

        JLabel lblLogo = new JLabel("🎓", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Arial", Font.PLAIN, 75));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblTitle = new JLabel("Faculty Management System", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblFaculty = new JLabel("Faculty of Computing & Technology", SwingConstants.CENTER);
        lblFaculty.setFont(new Font("Arial", Font.BOLD, 14));
        lblFaculty.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Manage your academic journey", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(233, 213, 255));

        leftContent.add(lblLogo);
        leftContent.add(lblTitle);
        leftContent.add(lblFaculty);
        leftContent.add(lblSubtitle);
        leftPanel.add(leftContent);

        // Right Content Dynamic Cards
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);
        cardsPanel.add(createSignInCard(), "SIGN_IN");
        cardsPanel.add(createSignUpCard(), "SIGN_UP");

        add(leftPanel);
        add(cardsPanel);
        addTabToggleListeners();
    }

    private JPanel createSignInCard() {
        JPanel panel = new JPanel(new GridLayout(9, 1, 5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(35, 45, 35, 45));

        JPanel tabPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabPanel.setBackground(Color.WHITE);

        lblSignInTab1 = new JLabel("Sign In");
        lblSignInTab1.setFont(new Font("Arial", Font.BOLD, 22));
        lblSignInTab1.setForeground(purpleColor);
        lblSignInTab1.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, purpleColor));

        lblSignUpTab1 = new JLabel("Sign Up");
        lblSignUpTab1.setFont(new Font("Arial", Font.BOLD, 22));
        lblSignUpTab1.setForeground(Color.LIGHT_GRAY);
        lblSignUpTab1.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 0));
        lblSignUpTab1.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        tabPanel.add(lblSignInTab1);
        tabPanel.add(lblSignUpTab1);

        JLabel lblUser = new JLabel("Username");
        lblUser.setForeground(purpleColor);
        lblUser.setFont(new Font("Arial", Font.BOLD, 13));
        JTextField txtUser = new JTextField("Admin");

        JLabel lblPass = new JLabel("Password");
        lblPass.setForeground(purpleColor);
        lblPass.setFont(new Font("Arial", Font.BOLD, 13));
        JPasswordField txtPass = new JPasswordField("admin123");

        JLabel lblRole = new JLabel("Role");
        lblRole.setForeground(purpleColor);
        lblRole.setFont(new Font("Arial", Font.BOLD, 13));

        JPanel rolePanel = createRoleRow(true);

        JButton btnSubmit = new JButton("Sign In");
        btnSubmit.setBackground(purpleColor);
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Arial", Font.BOLD, 15));

        btnSubmit.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword()).trim();

            if (handleLogin(username, password, selectedSignInRole)) {
                new DashboardFrame(username, selectedSignInRole).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Account match missing for choice combination.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(tabPanel);
        panel.add(lblUser);
        panel.add(txtUser);
        panel.add(lblPass);
        panel.add(txtPass);
        panel.add(lblRole);
        panel.add(rolePanel);
        panel.add(new JLabel(""));
        panel.add(btnSubmit);

        return panel;
    }

    private JPanel createSignUpCard() {
        JPanel panel = new JPanel(new GridLayout(11, 1, 3, 3));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 45, 25, 45));

        JPanel tabPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabPanel.setBackground(Color.WHITE);

        lblSignInTab2 = new JLabel("Sign In");
        lblSignInTab2.setFont(new Font("Arial", Font.BOLD, 22));
        lblSignInTab2.setForeground(Color.LIGHT_GRAY);
        lblSignInTab2.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 30));
        lblSignInTab2.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        lblSignUpTab2 = new JLabel("Sign Up");
        lblSignUpTab2.setFont(new Font("Arial", Font.BOLD, 22));
        lblSignUpTab2.setForeground(purpleColor);
        lblSignUpTab2.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, purpleColor));

        tabPanel.add(lblSignInTab2);
        tabPanel.add(lblSignUpTab2);

        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JPasswordField txtConfirmPass = new JPasswordField();

        JPanel rolePanel = createRoleRow(false);
        JButton btnSubmit = new JButton("Sign Up");
        btnSubmit.setBackground(purpleColor);
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Arial", Font.BOLD, 15));

        btnSubmit.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword()).trim();
            String confirm = new String(txtConfirmPass.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty() || !password.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "Check field requirements & passwords matching.", "Verification Alert", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (handleRegistration(username, password, selectedSignUpRole)) {
                JOptionPane.showMessageDialog(this, "Success! You can log in now.", "Registration Active", JOptionPane.INFORMATION_MESSAGE);
                cardLayout.show(cardsPanel, "SIGN_IN");
            }
        });

        panel.add(tabPanel);
        panel.add(new JLabel("Username")); panel.add(txtUser);
        panel.add(new JLabel("Password")); panel.add(txtPass);
        panel.add(new JLabel("Confirm Password")); panel.add(txtConfirmPass);
        panel.add(new JLabel("Role")); panel.add(rolePanel);
        panel.add(new JLabel("")); panel.add(btnSubmit);

        return panel;
    }

    private JPanel createRoleRow(boolean isSignInCard) {
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rolePanel.setBackground(Color.WHITE);

        JButton btnAdmin = new JButton("Admin");
        JButton btnStudent = new JButton("Student");
        JButton btnLecturer = new JButton("Lecturer");

        setupRoleButtonStyle(btnAdmin, true);
        setupRoleButtonStyle(btnStudent, false);
        setupRoleButtonStyle(btnLecturer, false);

        java.awt.event.ActionListener roleSelectListener = e -> {
            JButton source = (JButton) e.getSource();
            setupRoleButtonStyle(btnAdmin, false);
            setupRoleButtonStyle(btnStudent, false);
            setupRoleButtonStyle(btnLecturer, false);
            setupRoleButtonStyle(source, true);

            if (isSignInCard) selectedSignInRole = source.getText();
            else selectedSignUpRole = source.getText();
        };

        btnAdmin.addActionListener(roleSelectListener);
        btnStudent.addActionListener(roleSelectListener);
        btnLecturer.addActionListener(roleSelectListener);

        rolePanel.add(btnAdmin); rolePanel.add(btnStudent); rolePanel.add(btnLecturer);
        return rolePanel;
    }

    private void setupRoleButtonStyle(JButton button, boolean isActive) {
        button.setPreferredSize(new Dimension(85, 28));
        button.setFont(new Font("Arial", Font.BOLD, 11));
        button.setFocusPainted(false);
        if (isActive) {
            button.setBackground(purpleColor);
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(lightGray);
            button.setForeground(Color.GRAY);
        }
    }

    private boolean handleLogin(String username, String password, String role) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ? AND role = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, role);
            try (ResultSet rs = pstmt.executeQuery()) { return rs.next(); }
        } catch (SQLException ex) { return false; }
    }

    private boolean handleRegistration(String username, String password, String role) {
        String query = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, role);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) { return false; }
    }

    private void addTabToggleListeners() {
        lblSignUpTab1.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { cardLayout.show(cardsPanel, "SIGN_UP"); }
        });
        lblSignInTab2.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { cardLayout.show(cardsPanel, "SIGN_IN"); }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}

// =========================================================================
// INTERACTIVE WORKSPACE MANAGEMENT DASHBOARD FRAME
// =========================================================================
class DashboardFrame extends JFrame {

    private Color brandPurple = new Color(124, 58, 237);
    private String sessionUser;
    private String sessionRole;

    private JPanel dynamicDisplayContainer;
    private CardLayout contextLayout;
    private JPanel sidebar;

    // Admin Panel Database Model Framework Links
    private JTable studentTable, lecturerTable, adminCoursesTable, adminDepartmentsTable, adminDegreesTable;
    private DefaultTableModel studentTableModel, lecturerTableModel, adminCoursesTableModel, adminDepartmentsTableModel, adminDegreesTableModel;

    // Standard Workspace Interface Variable Links
    private JTextField txtFullName, txtStudentID, txtDegree, txtEmail, txtMobile;
    private JButton btnProfile, btnTimeTable, btnCourses;

    public DashboardFrame(String loggedInUser, String loggedInRole) {
        this.sessionUser = loggedInUser;
        this.sessionRole = loggedInRole;

        setTitle("User Dashboard - Faculty System (" + sessionRole + ")");
        setSize(950, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // ----------------- SIDEBAR SYSTEM -----------------
        sidebar = new JPanel();
        sidebar.setBackground(brandPurple);
        sidebar.setPreferredSize(new Dimension(280, 520));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel lblUserIcon = new JLabel("👤", SwingConstants.CENTER);
        lblUserIcon.setFont(new Font("Arial", Font.PLAIN, 70));
        lblUserIcon.setForeground(Color.WHITE);
        lblUserIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        String displayHeaderName = sessionUser.contains(" ") ? sessionUser.split(" ")[0] : sessionUser;
        JLabel lblWelcome = new JLabel("Welcome, " + displayHeaderName, SwingConstants.CENTER);
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 20));
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(lblUserIcon);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(lblWelcome);
        sidebar.add(Box.createVerticalStrut(30));

        // ----------------- RIGHT VIEW CONTAINER -----------------
        contextLayout = new CardLayout();
        dynamicDisplayContainer = new JPanel(contextLayout);

        if (sessionRole.equalsIgnoreCase("Admin")) {
            buildAdminSidebar();
            dynamicDisplayContainer.add(buildAdminStudentsPanel(), "ADMIN_STUDENTS");
            dynamicDisplayContainer.add(buildAdminLecturersPanel(), "ADMIN_LECTURERS");
            dynamicDisplayContainer.add(buildAdminCoursesPanel(), "ADMIN_COURSES");
            dynamicDisplayContainer.add(buildAdminDepartmentsPanel(), "ADMIN_DEPARTMENTS");
            dynamicDisplayContainer.add(buildAdminDegreesPanel(), "ADMIN_DEGREES");

            // Sync current runtime tables with MySQL storage execution maps
            loadStudentDatabaseRecords();
            loadLecturerDatabaseRecords();
            loadCoursesDatabaseRecords();
            loadDepartmentsDatabaseRecords();
            loadDegreesDatabaseRecords();
        } else {
            buildStandardSidebar();
            dynamicDisplayContainer.add(buildProfilePanel(), "PROFILE");
            dynamicDisplayContainer.add(buildTimetablePanel(), "TIMETABLE");
            dynamicDisplayContainer.add(buildCoursesPanel(), "COURSES");

            fetchAndLoadProfileData();
        }

        add(sidebar, BorderLayout.WEST);
        add(dynamicDisplayContainer, BorderLayout.CENTER);
    }

    private void buildAdminSidebar() {
        JButton btnStudents = createSidebarButton("👤   Students", true);
        JButton btnLecturers = createSidebarButton("👥   Lecturers", false);
        JButton btnCourses = createSidebarButton("📖   Courses", false);
        JButton btnDepartments = createSidebarButton("🏢   Departments", false);
        JButton btnDegrees = createSidebarButton("🎓   Degrees", false);

        btnStudents.addActionListener(e -> { contextLayout.show(dynamicDisplayContainer, "ADMIN_STUDENTS"); highlightAdminButton(btnStudents); });
        btnLecturers.addActionListener(e -> { contextLayout.show(dynamicDisplayContainer, "ADMIN_LECTURERS"); highlightAdminButton(btnLecturers); });
        btnCourses.addActionListener(e -> { contextLayout.show(dynamicDisplayContainer, "ADMIN_COURSES"); highlightAdminButton(btnCourses); });
        btnDepartments.addActionListener(e -> { contextLayout.show(dynamicDisplayContainer, "ADMIN_DEPARTMENTS"); highlightAdminButton(btnDepartments); });
        btnDegrees.addActionListener(e -> { contextLayout.show(dynamicDisplayContainer, "ADMIN_DEGREES"); highlightAdminButton(btnDegrees); });

        sidebar.add(btnStudents); sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(btnLecturers); sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(btnCourses); sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(btnDepartments); sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(btnDegrees);
        appendLogoutControl();
    }

    private void buildStandardSidebar() {
        btnProfile = createSidebarButton("👤   Profile Details", true);
        btnTimeTable = createSidebarButton("📅   Time table", false);
        btnCourses = createSidebarButton(sessionRole.equalsIgnoreCase("Student") ? "📖   Courses Enrolled" : "📖   Assigned Courses", false);

        btnProfile.addActionListener(e -> switchStandardTab("PROFILE", btnProfile));
        btnTimeTable.addActionListener(e -> switchStandardTab("TIMETABLE", btnTimeTable));
        btnCourses.addActionListener(e -> switchStandardTab("COURSES", btnCourses));

        sidebar.add(btnProfile); sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(btnTimeTable); sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(btnCourses);
        appendLogoutControl();
    }

    private void appendLogoutControl() {
        sidebar.add(Box.createVerticalGlue());
        JButton btnLogout = new JButton("🚪");
        btnLogout.setFont(new Font("Arial", Font.PLAIN, 24));
        btnLogout.setForeground(brandPurple);
        btnLogout.setBackground(Color.WHITE);
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.addActionListener(e -> { new Main().setVisible(true); this.dispose(); });
        sidebar.add(btnLogout);
        sidebar.add(Box.createVerticalStrut(30));
    }

    // ---------------------------------------------------------------------
    // ADMIN PANELS: STUDENTS
    // ---------------------------------------------------------------------
    private JPanel buildAdminStudentsPanel() {
        JPanel panel = new JPanel(null); panel.setBackground(Color.WHITE);
        JLabel lblTitle = new JLabel("Students", SwingConstants.CENTER); lblTitle.setFont(new Font("Arial", Font.BOLD, 26)); lblTitle.setForeground(brandPurple); lblTitle.setBounds(200, 15, 250, 35); panel.add(lblTitle);

        JButton btnAdd = new JButton("Add new"); btnAdd.setBackground(brandPurple); btnAdd.setForeground(Color.WHITE); btnAdd.setBounds(40, 70, 130, 35);
        JButton btnEdit = new JButton("Edit"); btnEdit.setBackground(Color.LIGHT_GRAY); btnEdit.setForeground(Color.DARK_GRAY); btnEdit.setBounds(190, 70, 130, 35);
        JButton btnDelete = new JButton("Delete"); btnDelete.setBackground(Color.LIGHT_GRAY); btnDelete.setForeground(Color.DARK_GRAY); btnDelete.setBounds(340, 70, 130, 35);
        panel.add(btnAdd); panel.add(btnEdit); panel.add(btnDelete);

        String[] columns = {"Full Name", "Student ID", "Degree", "Email", "Mobile Number"};
        studentTableModel = new DefaultTableModel(null, columns); studentTable = new JTable(studentTableModel); setupTableLayoutConfiguration(studentTable);
        JScrollPane scroll = new JScrollPane(studentTable); scroll.setBounds(40, 130, 580, 240); scroll.setBorder(BorderFactory.createLineBorder(brandPurple, 1)); panel.add(scroll);

        JButton btnSaveChanges = new JButton("Save changes"); btnSaveChanges.setBackground(brandPurple); btnSaveChanges.setForeground(Color.WHITE); btnSaveChanges.setFont(new Font("Arial", Font.BOLD, 16)); btnSaveChanges.setBounds(130, 400, 400, 40); panel.add(btnSaveChanges);

        btnAdd.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Enter Full Name:"); String id = JOptionPane.showInputDialog(this, "Enter Student ID:");
            String degree = JOptionPane.showInputDialog(this, "Enter Degree Program:"); String email = JOptionPane.showInputDialog(this, "Enter Email Address:");
            String mobile = JOptionPane.showInputDialog(this, "Enter Mobile Number:");
            if (name != null && !name.isEmpty()) studentTableModel.addRow(new Object[]{name, id, degree, email, mobile});
        });
        btnEdit.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row >= 0) {
                String name = JOptionPane.showInputDialog(this, "Edit Full Name:", studentTableModel.getValueAt(row, 0));
                String id = JOptionPane.showInputDialog(this, "Edit Student ID:", studentTableModel.getValueAt(row, 1));
                String degree = JOptionPane.showInputDialog(this, "Edit Degree Program:", studentTableModel.getValueAt(row, 2));
                String email = JOptionPane.showInputDialog(this, "Edit Email Address:", studentTableModel.getValueAt(row, 3));
                String mobile = JOptionPane.showInputDialog(this, "Edit Mobile Number:", studentTableModel.getValueAt(row, 4));
                if (name != null && !name.isEmpty()) {
                    studentTableModel.setValueAt(name, row, 0); studentTableModel.setValueAt(id, row, 1);
                    studentTableModel.setValueAt(degree, row, 2); studentTableModel.setValueAt(email, row, 3); studentTableModel.setValueAt(mobile, row, 4);
                }
            } else { JOptionPane.showMessageDialog(this, "Please select a row to edit."); }
        });
        btnDelete.addActionListener(e -> { int row = studentTable.getSelectedRow(); if (row >= 0) studentTableModel.removeRow(row); else JOptionPane.showMessageDialog(this, "Please select a row to delete."); });
        btnSaveChanges.addActionListener(e -> syncStudentsToDatabase());
        return panel;
    }

    // ---------------------------------------------------------------------
    // ADMIN PANELS: LECTURERS
    // ---------------------------------------------------------------------
    private JPanel buildAdminLecturersPanel() {
        JPanel panel = new JPanel(null); panel.setBackground(Color.WHITE);
        JLabel lblTitle = new JLabel("Lecturers", SwingConstants.CENTER); lblTitle.setFont(new Font("Arial", Font.BOLD, 26)); lblTitle.setForeground(brandPurple); lblTitle.setBounds(200, 15, 250, 35); panel.add(lblTitle);

        JButton btnAdd = new JButton("Add new"); btnAdd.setBackground(brandPurple); btnAdd.setForeground(Color.WHITE); btnAdd.setBounds(40, 70, 130, 35);
        JButton btnEdit = new JButton("Edit"); btnEdit.setBackground(Color.LIGHT_GRAY); btnEdit.setForeground(Color.DARK_GRAY); btnEdit.setBounds(190, 70, 130, 35);
        JButton btnDelete = new JButton("Delete"); btnDelete.setBackground(Color.LIGHT_GRAY); btnDelete.setForeground(Color.DARK_GRAY); btnDelete.setBounds(340, 70, 130, 35);
        panel.add(btnAdd); panel.add(btnEdit); panel.add(btnDelete);

        String[] columns = {"Full Name", "Department", "Courses teaching", "Email", "Mobile Number"};
        lecturerTableModel = new DefaultTableModel(null, columns); lecturerTable = new JTable(lecturerTableModel); setupTableLayoutConfiguration(lecturerTable);
        JScrollPane scroll = new JScrollPane(lecturerTable); scroll.setBounds(40, 130, 580, 240); scroll.setBorder(BorderFactory.createLineBorder(brandPurple, 1)); panel.add(scroll);

        JButton btnSaveChanges = new JButton("Save changes"); btnSaveChanges.setBackground(brandPurple); btnSaveChanges.setForeground(Color.WHITE); btnSaveChanges.setFont(new Font("Arial", Font.BOLD, 16)); btnSaveChanges.setBounds(130, 400, 400, 40); panel.add(btnSaveChanges);

        btnAdd.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Enter Lecturer Full Name:"); String dept = JOptionPane.showInputDialog(this, "Enter Department:");
            String courses = JOptionPane.showInputDialog(this, "Enter Courses Teaching:"); String email = JOptionPane.showInputDialog(this, "Enter Email Address:");
            String mobile = JOptionPane.showInputDialog(this, "Enter Mobile Number:");
            if (name != null && !name.isEmpty()) lecturerTableModel.addRow(new Object[]{name, dept, courses, email, mobile});
        });
        btnEdit.addActionListener(e -> {
            int row = lecturerTable.getSelectedRow();
            if (row >= 0) {
                String name = JOptionPane.showInputDialog(this, "Edit Full Name:", lecturerTableModel.getValueAt(row, 0));
                String dept = JOptionPane.showInputDialog(this, "Edit Department:", lecturerTableModel.getValueAt(row, 1));
                String courses = JOptionPane.showInputDialog(this, "Edit Courses Teaching:", lecturerTableModel.getValueAt(row, 2));
                String email = JOptionPane.showInputDialog(this, "Edit Email Address:", lecturerTableModel.getValueAt(row, 3));
                String mobile = JOptionPane.showInputDialog(this, "Edit Mobile Number:", lecturerTableModel.getValueAt(row, 4));
                if (name != null && !name.isEmpty()) {
                    lecturerTableModel.setValueAt(name, row, 0); lecturerTableModel.setValueAt(dept, row, 1);
                    lecturerTableModel.setValueAt(courses, row, 2); lecturerTableModel.setValueAt(email, row, 3); lecturerTableModel.setValueAt(mobile, row, 4);
                }
            } else { JOptionPane.showMessageDialog(this, "Please select a row to edit."); }
        });
        btnDelete.addActionListener(e -> { int row = lecturerTable.getSelectedRow(); if (row >= 0) lecturerTableModel.removeRow(row); else JOptionPane.showMessageDialog(this, "Please select a row to delete."); });
        btnSaveChanges.addActionListener(e -> syncLecturersToDatabase());
        return panel;
    }

    // ---------------------------------------------------------------------
    // ADMIN PANELS: COURSES
    // ---------------------------------------------------------------------
    private JPanel buildAdminCoursesPanel() {
        JPanel panel = new JPanel(null); panel.setBackground(Color.WHITE);
        JLabel lblTitle = new JLabel("Courses", SwingConstants.CENTER); lblTitle.setFont(new Font("Arial", Font.BOLD, 26)); lblTitle.setForeground(brandPurple); lblTitle.setBounds(200, 15, 250, 35); panel.add(lblTitle);

        JButton btnAdd = new JButton("Add new"); btnAdd.setBackground(brandPurple); btnAdd.setForeground(Color.WHITE); btnAdd.setBounds(40, 70, 130, 35);
        JButton btnEdit = new JButton("Edit"); btnEdit.setBackground(Color.LIGHT_GRAY); btnEdit.setForeground(Color.DARK_GRAY); btnEdit.setBounds(190, 70, 130, 35);
        JButton btnDelete = new JButton("Delete"); btnDelete.setBackground(Color.LIGHT_GRAY); btnDelete.setForeground(Color.DARK_GRAY); btnDelete.setBounds(340, 70, 130, 35);
        panel.add(btnAdd); panel.add(btnEdit); panel.add(btnDelete);

        String[] columns = {"Course code", "Course name", "Credits", "Lecturer"};
        adminCoursesTableModel = new DefaultTableModel(null, columns); adminCoursesTable = new JTable(adminCoursesTableModel); setupTableLayoutConfiguration(adminCoursesTable);
        JScrollPane scroll = new JScrollPane(adminCoursesTable); scroll.setBounds(40, 130, 580, 240); scroll.setBorder(BorderFactory.createLineBorder(brandPurple, 1)); panel.add(scroll);

        JButton btnSaveChanges = new JButton("Save changes"); btnSaveChanges.setBackground(brandPurple); btnSaveChanges.setForeground(Color.WHITE); btnSaveChanges.setFont(new Font("Arial", Font.BOLD, 16)); btnSaveChanges.setBounds(130, 400, 400, 40); panel.add(btnSaveChanges);

        btnAdd.addActionListener(e -> {
            String code = JOptionPane.showInputDialog(this, "Enter Course Code:"); String name = JOptionPane.showInputDialog(this, "Enter Course Name:");
            String credits = JOptionPane.showInputDialog(this, "Enter Credits Amount:"); String lecturer = JOptionPane.showInputDialog(this, "Enter Assigned Lecturer:");
            if (code != null && !code.isEmpty()) adminCoursesTableModel.addRow(new Object[]{code, name, credits, lecturer});
        });
        btnEdit.addActionListener(e -> {
            int row = adminCoursesTable.getSelectedRow();
            if (row >= 0) {
                String code = JOptionPane.showInputDialog(this, "Edit Course Code:", adminCoursesTableModel.getValueAt(row, 0));
                String name = JOptionPane.showInputDialog(this, "Edit Course Name:", adminCoursesTableModel.getValueAt(row, 1));
                String credits = JOptionPane.showInputDialog(this, "Edit Credits Amount:", adminCoursesTableModel.getValueAt(row, 2));
                String lecturer = JOptionPane.showInputDialog(this, "Edit Assigned Lecturer:", adminCoursesTableModel.getValueAt(row, 3));
                if (code != null && !code.isEmpty()) {
                    adminCoursesTableModel.setValueAt(code, row, 0); adminCoursesTableModel.setValueAt(name, row, 1);
                    adminCoursesTableModel.setValueAt(credits, row, 2); adminCoursesTableModel.setValueAt(lecturer, row, 3);
                }
            } else { JOptionPane.showMessageDialog(this, "Please select a row to modify."); }
        });
        btnDelete.addActionListener(e -> { int row = adminCoursesTable.getSelectedRow(); if (row >= 0) adminCoursesTableModel.removeRow(row); else JOptionPane.showMessageDialog(this, "Please select a row to delete."); });
        btnSaveChanges.addActionListener(e -> syncCoursesToDatabase());
        return panel;
    }

    // ---------------------------------------------------------------------
    // ADMIN PANELS: DEPARTMENTS
    // ---------------------------------------------------------------------
    private JPanel buildAdminDepartmentsPanel() {
        JPanel panel = new JPanel(null); panel.setBackground(Color.WHITE);
        JLabel lblTitle = new JLabel("Departments", SwingConstants.CENTER); lblTitle.setFont(new Font("Arial", Font.BOLD, 26)); lblTitle.setForeground(brandPurple); lblTitle.setBounds(200, 15, 250, 35); panel.add(lblTitle);

        JButton btnAdd = new JButton("Add new"); btnAdd.setBackground(brandPurple); btnAdd.setForeground(Color.WHITE); btnAdd.setBounds(40, 70, 130, 35);
        JButton btnEdit = new JButton("Edit"); btnEdit.setBackground(Color.LIGHT_GRAY); btnEdit.setForeground(Color.DARK_GRAY); btnEdit.setBounds(190, 70, 130, 35);
        JButton btnDelete = new JButton("Delete"); btnDelete.setBackground(Color.LIGHT_GRAY); btnDelete.setForeground(Color.DARK_GRAY); btnDelete.setBounds(340, 70, 130, 35);
        panel.add(btnAdd); panel.add(btnEdit); panel.add(btnDelete);

        String[] columns = {"Name", "HOD", "Degree", "No of Staff"};
        adminDepartmentsTableModel = new DefaultTableModel(null, columns); adminDepartmentsTable = new JTable(adminDepartmentsTableModel); setupTableLayoutConfiguration(adminDepartmentsTable);
        JScrollPane scroll = new JScrollPane(adminDepartmentsTable); scroll.setBounds(40, 130, 580, 240); scroll.setBorder(BorderFactory.createLineBorder(brandPurple, 1)); panel.add(scroll);

        JButton btnSaveChanges = new JButton("Save changes"); btnSaveChanges.setBackground(brandPurple); btnSaveChanges.setForeground(Color.WHITE); btnSaveChanges.setFont(new Font("Arial", Font.BOLD, 16)); btnSaveChanges.setBounds(130, 400, 400, 40); panel.add(btnSaveChanges);

        btnAdd.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Enter Department Name:"); String hod = JOptionPane.showInputDialog(this, "Enter Head of Department (HOD):");
            String degree = JOptionPane.showInputDialog(this, "Enter Associated Degree:"); String staffCount = JOptionPane.showInputDialog(this, "Enter Number of Staff:");
            if (name != null && !name.isEmpty()) adminDepartmentsTableModel.addRow(new Object[]{name, hod, degree, staffCount});
        });
        btnEdit.addActionListener(e -> {
            int row = adminDepartmentsTable.getSelectedRow();
            if (row >= 0) {
                String name = JOptionPane.showInputDialog(this, "Edit Department Name:", adminDepartmentsTableModel.getValueAt(row, 0));
                String hod = JOptionPane.showInputDialog(this, "Edit Head of Department (HOD):", adminDepartmentsTableModel.getValueAt(row, 1));
                String degree = JOptionPane.showInputDialog(this, "Edit Associated Degree:", adminDepartmentsTableModel.getValueAt(row, 2));
                String staffCount = JOptionPane.showInputDialog(this, "Edit Number of Staff:", adminDepartmentsTableModel.getValueAt(row, 3));
                if (name != null && !name.isEmpty()) {
                    adminDepartmentsTableModel.setValueAt(name, row, 0); adminDepartmentsTableModel.setValueAt(hod, row, 1);
                    adminDepartmentsTableModel.setValueAt(degree, row, 2); adminDepartmentsTableModel.setValueAt(staffCount, row, 3);
                }
            } else { JOptionPane.showMessageDialog(this, "Please select a row to modify."); }
        });
        btnDelete.addActionListener(e -> { int row = adminDepartmentsTable.getSelectedRow(); if (row >= 0) adminDepartmentsTableModel.removeRow(row); else JOptionPane.showMessageDialog(this, "Please select a row to delete."); });
        btnSaveChanges.addActionListener(e -> syncDepartmentsToDatabase());
        return panel;
    }

    // ---------------------------------------------------------------------
    // ADMIN PANELS: DEGREES (NEW UPDATE MATCHING TARGET SCREENSHOT)
    // ---------------------------------------------------------------------
    private JPanel buildAdminDegreesPanel() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Degrees", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 26));
        lblTitle.setForeground(brandPurple);
        lblTitle.setBounds(200, 15, 250, 35);
        panel.add(lblTitle);

        JButton btnAdd = new JButton("Add new"); btnAdd.setBackground(brandPurple); btnAdd.setForeground(Color.WHITE); btnAdd.setBounds(40, 70, 130, 35);
        JButton btnEdit = new JButton("Edit"); btnEdit.setBackground(Color.LIGHT_GRAY); btnEdit.setForeground(Color.DARK_GRAY); btnEdit.setBounds(190, 70, 130, 35);
        JButton btnDelete = new JButton("Delete"); btnDelete.setBackground(Color.LIGHT_GRAY); btnDelete.setForeground(Color.DARK_GRAY); btnDelete.setBounds(340, 70, 130, 35);
        panel.add(btnAdd); panel.add(btnEdit); panel.add(btnDelete);

        // Map setup mirrors the screenshot column headers perfectly 100%
        String[] columns = {"Degree", "Department", "No of Students"};
        adminDegreesTableModel = new DefaultTableModel(null, columns);
        adminDegreesTable = new JTable(adminDegreesTableModel);
        setupTableLayoutConfiguration(adminDegreesTable);

        JScrollPane scroll = new JScrollPane(adminDegreesTable);
        scroll.setBounds(40, 130, 580, 240);
        scroll.setBorder(BorderFactory.createLineBorder(brandPurple, 1));
        panel.add(scroll);

        JButton btnSaveChanges = new JButton("Save changes");
        btnSaveChanges.setBackground(brandPurple); btnSaveChanges.setForeground(Color.WHITE);
        btnSaveChanges.setFont(new Font("Arial", Font.BOLD, 16));
        btnSaveChanges.setBounds(130, 400, 400, 40);
        panel.add(btnSaveChanges);

        // CRUD Interface Control Operations
        btnAdd.addActionListener(e -> {
            String degree = JOptionPane.showInputDialog(this, "Enter Degree Name:");
            String dept = JOptionPane.showInputDialog(this, "Enter Department:");
            String students = JOptionPane.showInputDialog(this, "Enter Number of Students enrolled:");
            if (degree != null && !degree.isEmpty()) adminDegreesTableModel.addRow(new Object[]{degree, dept, students});
        });

        btnEdit.addActionListener(e -> {
            int row = adminDegreesTable.getSelectedRow();
            if (row >= 0) {
                String degree = JOptionPane.showInputDialog(this, "Edit Degree Name:", adminDegreesTableModel.getValueAt(row, 0));
                String dept = JOptionPane.showInputDialog(this, "Edit Department:", adminDegreesTableModel.getValueAt(row, 1));
                String students = JOptionPane.showInputDialog(this, "Edit Number of Students:", adminDegreesTableModel.getValueAt(row, 2));
                if (degree != null && !degree.isEmpty()) {
                    adminDegreesTableModel.setValueAt(degree, row, 0); adminDegreesTableModel.setValueAt(dept, row, 1);
                    adminDegreesTableModel.setValueAt(students, row, 2);
                }
            } else { JOptionPane.showMessageDialog(this, "Please select a degree row to modify."); }
        });

        btnDelete.addActionListener(e -> {
            int row = adminDegreesTable.getSelectedRow();
            if (row >= 0) adminDegreesTableModel.removeRow(row);
            else JOptionPane.showMessageDialog(this, "Please select a degree row to delete.");
        });

        btnSaveChanges.addActionListener(e -> syncDegreesToDatabase());
        return panel;
    }

    private void setupTableLayoutConfiguration(JTable table) {
        table.setRowHeight(40);
        table.setGridColor(brandPurple);
        table.setShowGrid(true);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setForeground(brandPurple);
        table.getTableHeader().setBackground(Color.WHITE);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, renderer);
    }

    // ---------------------------------------------------------------------
    // BACKEND DATABASE SYNC MECHANICS
    // ---------------------------------------------------------------------
    private void loadStudentDatabaseRecords() {
        studentTableModel.setRowCount(0);
        String query = "SELECT username, student_id, degree, email, mobile_number FROM users WHERE role = 'Student'";
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS);
             Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                studentTableModel.addRow(new Object[]{rs.getString("username"), rs.getString("student_id"), rs.getString("degree"), rs.getString("email"), rs.getString("mobile_number")});
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void loadLecturerDatabaseRecords() {
        lecturerTableModel.setRowCount(0);
        String query = "SELECT username, department, courses_teaching, email, mobile_number FROM users WHERE role = 'Lecturer'";
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS);
             Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                lecturerTableModel.addRow(new Object[]{rs.getString("username"), rs.getString("department"), rs.getString("courses_teaching"), rs.getString("email"), rs.getString("mobile_number")});
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void loadCoursesDatabaseRecords() {
        adminCoursesTableModel.setRowCount(0);
        String query = "SELECT course_code, course_name, credits, lecturer FROM courses";
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS);
             Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                adminCoursesTableModel.addRow(new Object[]{rs.getString("course_code"), rs.getString("course_name"), rs.getString("credits"), rs.getString("lecturer")});
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void loadDepartmentsDatabaseRecords() {
        adminDepartmentsTableModel.setRowCount(0);
        String query = "SELECT name, hod, degree, no_of_staff FROM departments";
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS);
             Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                adminDepartmentsTableModel.addRow(new Object[]{rs.getString("name"), rs.getString("hod"), rs.getString("degree"), rs.getString("no_of_staff")});
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void loadDegreesDatabaseRecords() {
        adminDegreesTableModel.setRowCount(0);
        String query = "SELECT degree_name, department, no_of_students FROM degrees";
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS);
             Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                adminDegreesTableModel.addRow(new Object[]{rs.getString("degree_name"), rs.getString("department"), rs.getString("no_of_students")});
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void syncStudentsToDatabase() {
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS)) {
            String deleteQuery = "DELETE FROM users WHERE role = 'Student'";
            try (Statement stmt = conn.createStatement()) { stmt.executeUpdate(deleteQuery); }
            String insertQuery = "INSERT INTO users (username, password, role, student_id, degree, email, mobile_number) VALUES (?, '123', 'Student', ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                for (int i = 0; i < studentTableModel.getRowCount(); i++) {
                    pstmt.setString(1, studentTableModel.getValueAt(i, 0).toString()); pstmt.setString(2, studentTableModel.getValueAt(i, 1).toString());
                    pstmt.setString(3, studentTableModel.getValueAt(i, 2).toString()); pstmt.setString(4, studentTableModel.getValueAt(i, 3).toString());
                    pstmt.setString(5, studentTableModel.getValueAt(i, 4).toString()); pstmt.addBatch();
                }
                pstmt.executeBatch(); JOptionPane.showMessageDialog(this, "Student alterations synced directly to XAMPP!", "Sync Active", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) { JOptionPane.showMessageDialog(this, "Failed sync operation.", "Sync Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void syncLecturersToDatabase() {
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS)) {
            String deleteQuery = "DELETE FROM users WHERE role = 'Lecturer'";
            try (Statement stmt = conn.createStatement()) { stmt.executeUpdate(deleteQuery); }
            String insertQuery = "INSERT INTO users (username, password, role, department, courses_teaching, email, mobile_number) VALUES (?, '123', 'Lecturer', ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                for (int i = 0; i < lecturerTableModel.getRowCount(); i++) {
                    pstmt.setString(1, lecturerTableModel.getValueAt(i, 0).toString()); pstmt.setString(2, lecturerTableModel.getValueAt(i, 1).toString());
                    pstmt.setString(3, lecturerTableModel.getValueAt(i, 2).toString()); pstmt.setString(4, lecturerTableModel.getValueAt(i, 3).toString());
                    pstmt.setString(5, lecturerTableModel.getValueAt(i, 4).toString()); pstmt.addBatch();
                }
                pstmt.executeBatch(); JOptionPane.showMessageDialog(this, "Lecturer alterations synced directly to XAMPP!", "Sync Active", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) { JOptionPane.showMessageDialog(this, "Failed sync operation.", "Sync Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void syncCoursesToDatabase() {
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS)) {
            String deleteQuery = "DELETE FROM courses";
            try (Statement stmt = conn.createStatement()) { stmt.executeUpdate(deleteQuery); }
            String insertQuery = "INSERT INTO courses (course_code, course_name, credits, lecturer) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                for (int i = 0; i < adminCoursesTableModel.getRowCount(); i++) {
                    pstmt.setString(1, adminCoursesTableModel.getValueAt(i, 0).toString());
                    pstmt.setString(2, adminCoursesTableModel.getValueAt(i, 1).toString());
                    pstmt.setString(3, adminCoursesTableModel.getValueAt(i, 2).toString());
                    pstmt.setString(4, adminCoursesTableModel.getValueAt(i, 3).toString());
                    pstmt.addBatch();
                }
                pstmt.executeBatch(); JOptionPane.showMessageDialog(this, "Course alterations saved successfully!", "Sync Active", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) { JOptionPane.showMessageDialog(this, "Failed sync operation.", "Sync Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void syncDepartmentsToDatabase() {
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS)) {
            String deleteQuery = "DELETE FROM departments";
            try (Statement stmt = conn.createStatement()) { stmt.executeUpdate(deleteQuery); }
            String insertQuery = "INSERT INTO departments (name, hod, degree, no_of_staff) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                for (int i = 0; i < adminDepartmentsTableModel.getRowCount(); i++) {
                    pstmt.setString(1, adminDepartmentsTableModel.getValueAt(i, 0).toString());
                    pstmt.setString(2, adminDepartmentsTableModel.getValueAt(i, 1).toString());
                    pstmt.setString(3, adminDepartmentsTableModel.getValueAt(i, 2).toString());
                    pstmt.setString(4, adminDepartmentsTableModel.getValueAt(i, 3).toString());
                    pstmt.addBatch();
                }
                pstmt.executeBatch(); JOptionPane.showMessageDialog(this, "Department updates saved safely to MySQL!", "Sync Active", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) { JOptionPane.showMessageDialog(this, "Failed sync operation.", "Sync Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void syncDegreesToDatabase() {
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS)) {
            String deleteQuery = "DELETE FROM degrees";
            try (Statement stmt = conn.createStatement()) { stmt.executeUpdate(deleteQuery); }
            String insertQuery = "INSERT INTO degrees (degree_name, department, no_of_students) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                for (int i = 0; i < adminDegreesTableModel.getRowCount(); i++) {
                    pstmt.setString(1, adminDegreesTableModel.getValueAt(i, 0).toString());
                    pstmt.setString(2, adminDegreesTableModel.getValueAt(i, 1).toString());
                    pstmt.setString(3, adminDegreesTableModel.getValueAt(i, 2).toString());
                    pstmt.addBatch();
                }
                pstmt.executeBatch(); JOptionPane.showMessageDialog(this, "Degree configurations committed safely to XAMPP MySQL!", "Sync Active", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) { JOptionPane.showMessageDialog(this, "Failed sync operation.", "Sync Error", JOptionPane.ERROR_MESSAGE); }
    }

    // ---------------------------------------------------------------------
    // STANDARD STUDENT/LECTURER WORKSPACE VIEW METHODS
    // ---------------------------------------------------------------------
    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(null); panel.setBackground(Color.WHITE);
        JLabel lblHeader = new JLabel("Profile Details"); lblHeader.setFont(new Font("Arial", Font.BOLD, 26)); lblHeader.setForeground(brandPurple); lblHeader.setBounds(200, 25, 300, 35); panel.add(lblHeader);
        int startY = 90, labelX = 40, inputX = 200, fieldWidth = 400, gapY = 45;
        panel.add(createFieldLabel("Full Name", labelX, startY)); txtFullName = createStyledTextField(inputX, startY, fieldWidth); panel.add(txtFullName);
        panel.add(createFieldLabel("Student ID", labelX, startY + gapY)); txtStudentID = createStyledTextField(inputX, startY + gapY, fieldWidth); panel.add(txtStudentID);
        panel.add(createFieldLabel("Degree", labelX, startY + (gapY * 2))); txtDegree = createStyledTextField(inputX, startY + (gapY * 2), fieldWidth); panel.add(txtDegree);
        panel.add(createFieldLabel("Email", labelX, startY + (gapY * 3))); txtEmail = createStyledTextField(inputX, startY + (gapY * 3), fieldWidth); panel.add(txtEmail);
        panel.add(createFieldLabel("Mobile Number", labelX, startY + (gapY * 4))); txtMobile = createStyledTextField(inputX, startY + (gapY * 4), fieldWidth); panel.add(txtMobile);
        JButton btnSave = new JButton("Save changes"); btnSave.setBackground(brandPurple); btnSave.setForeground(Color.WHITE); btnSave.setFont(new Font("Arial", Font.BOLD, 16)); btnSave.setBounds(130, 360, 400, 40); btnSave.addActionListener(e -> updateProfileData()); panel.add(btnSave);
        return panel;
    }

    private JPanel buildTimetablePanel() {
        JPanel panel = new JPanel(null); panel.setBackground(Color.WHITE);
        JLabel lblHeader = new JLabel("Time table"); lblHeader.setFont(new Font("Arial", Font.BOLD, 26)); lblHeader.setForeground(brandPurple); lblHeader.setBounds(250, 20, 200, 35); panel.add(lblHeader);
        String[] columns = {"Time", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        Object[][] data = {{"08.00", "OOP", "OOP", "OOP", "OOP", "OOP"}, {"10.00", "OOP", "OOP", "OOP", "OOP", "OOP"}, {"Interval", "Interval", "Interval", "Interval", "Interval", "Interval"}, {"01.00", "SE", "OOP", "SE", "SE", "SE"}, {"03.00", "SE", "OOP", "SE", "SE", "SE"}};
        JTable table = new JTable(new DefaultTableModel(data, columns) { public boolean isCellEditable(int r, int c) { return false; } });
        table.setRowHeight(48); table.setGridColor(brandPurple); table.setShowGrid(true); table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14)); table.getTableHeader().setBackground(Color.WHITE); table.getTableHeader().setForeground(brandPurple);
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c); lbl.setHorizontalAlignment(SwingConstants.CENTER);
                if (r == 2) { lbl.setBackground(brandPurple); lbl.setForeground(Color.WHITE); lbl.setFont(new Font("Arial", Font.BOLD, 16)); } else { lbl.setBackground(Color.WHITE); lbl.setForeground(brandPurple); }
                return lbl;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        JScrollPane scrollPane = new JScrollPane(table); scrollPane.setBounds(30, 80, 600, 266); scrollPane.setBorder(BorderFactory.createLineBorder(brandPurple, 1)); panel.add(scrollPane);
        return panel;
    }

    private JPanel buildCoursesPanel() {
        JPanel panel = new JPanel(null); panel.setBackground(Color.WHITE);
        String headingText = sessionRole.equalsIgnoreCase("Student") ? "Courses Enrolled" : "Assigned Courses";
        JLabel lblHeader = new JLabel(headingText); lblHeader.setFont(new Font("Arial", Font.BOLD, 26)); lblHeader.setForeground(brandPurple); lblHeader.setBounds(210, 20, 300, 35); panel.add(lblHeader);
        String lastColumnName = sessionRole.equalsIgnoreCase("Student") ? "Grade" : "Students Registered";
        String[] columns = {"Course code", "Course name", "Credits", lastColumnName};
        Object[][] data = sessionRole.equalsIgnoreCase("Student") ? new Object[][]{{"ETEC 21062", "OOP", "2", "A+"}, {"ETEC 21052", "OOP", "2", "B"}} : new Object[][]{{"ETEC 21062", "OOP", "2", "64 Students"}};
        JTable table = new JTable(new DefaultTableModel(data, columns) { public boolean isCellEditable(int r, int c) { return false; } });
        table.setRowHeight(40); table.setGridColor(brandPurple); table.setShowGrid(true); table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14)); table.getTableHeader().setBackground(Color.WHITE); table.getTableHeader().setForeground(brandPurple);
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c); lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setBackground(Color.WHITE); lbl.setForeground(brandPurple); lbl.setFont(new Font("Arial", (c == 0 || c == 3) ? Font.BOLD : Font.PLAIN, 13));
                return lbl;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        JScrollPane scrollPane = new JScrollPane(table); scrollPane.setBounds(30, 80, 600, 270); scrollPane.setBorder(BorderFactory.createLineBorder(brandPurple, 1)); panel.add(scrollPane);
        return panel;
    }

    private void fetchAndLoadProfileData() {
        String query = "SELECT username, student_id, degree, email, mobile_number FROM users WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, sessionUser); try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    txtFullName.setText(rs.getString("username")); txtStudentID.setText(rs.getString("student_id"));
                    txtDegree.setText(rs.getString("degree")); txtEmail.setText(rs.getString("email")); txtMobile.setText(rs.getString("mobile_number"));
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void updateProfileData() {
        String query = "UPDATE users SET username = ?, student_id = ?, degree = ?, email = ?, mobile_number = ? WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(Main.DB_URL, Main.DB_USER, Main.DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, txtFullName.getText().trim()); pstmt.setString(2, txtStudentID.getText().trim());
            pstmt.setString(3, txtDegree.getText().trim()); pstmt.setString(4, txtEmail.getText().trim());
            pstmt.setString(5, txtMobile.getText().trim()); pstmt.setString(6, sessionUser);
            if (pstmt.executeUpdate() > 0) {
                sessionUser = txtFullName.getText().trim(); JOptionPane.showMessageDialog(this, "Profile alterations saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) { JOptionPane.showMessageDialog(this, "Failed to write updates.", "Database Error", JOptionPane.ERROR_MESSAGE); }
    }

    // ---------------------------------------------------------------------
    // FRAME UI HELPER DECORATORS
    // ---------------------------------------------------------------------
    private void switchStandardTab(String cardName, JButton activeTargetButton) {
        contextLayout.show(dynamicDisplayContainer, cardName);
        updateSidebarHighlight(btnProfile, false); updateSidebarHighlight(btnTimeTable, false); updateSidebarHighlight(btnCourses, false); updateSidebarHighlight(activeTargetButton, true);
    }

    private void highlightAdminButton(JButton target) {
        for (Component c : sidebar.getComponents()) { if (c instanceof JButton && !((JButton) c).getText().contains("🚪")) updateSidebarHighlight((JButton) c, false); }
        updateSidebarHighlight(target, true);
    }

    private void updateSidebarHighlight(JButton button, boolean isActive) {
        if (isActive) { button.setBackground(Color.WHITE); button.setForeground(brandPurple); } else { button.setBackground(brandPurple); button.setForeground(new Color(233, 213, 255)); }
    }

    private JButton createSidebarButton(String text, boolean isActive) {
        JButton btn = new JButton(text); btn.setMaximumSize(new Dimension(240, 40)); btn.setFont(new Font("Arial", Font.BOLD, 14)); btn.setFocusPainted(false); btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        updateSidebarHighlight(btn, isActive); if (!isActive) btn.setBorder(BorderFactory.createEmptyBorder()); return btn;
    }

    private JLabel createFieldLabel(String text, int x, int y) {
        JLabel lbl = new JLabel(text); lbl.setFont(new Font("Arial", Font.BOLD, 14)); lbl.setForeground(brandPurple); lbl.setBounds(x, y, 150, 30); return lbl;
    }

    private JTextField createStyledTextField(int x, int y, int width) {
        JTextField tf = new JTextField(); tf.setFont(new Font("Arial", Font.PLAIN, 14)); tf.setBounds(x, y, width, 32); tf.setBorder(BorderFactory.createLineBorder(brandPurple, 2, true)); return tf;
    }

    private JPanel buildPlaceholderPanel(String text) {
        JPanel p = new JPanel(new GridBagLayout()); p.setBackground(Color.WHITE); JLabel l = new JLabel(text); l.setFont(new Font("Arial", Font.ITALIC, 16)); l.setForeground(Color.GRAY); p.add(l); return p;
    }
}