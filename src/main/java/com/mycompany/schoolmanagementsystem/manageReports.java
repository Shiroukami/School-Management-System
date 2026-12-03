
package com.mycompany.schoolmanagementsystem;


import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.print.PrinterException;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.MessageFormat;


public class manageReports extends JFrame implements ActionListener{
    private JButton homebtn,exportbtn,printbtn;
    private JLabel title;
    private static final String[] tblcol = {"Metric / Category", "Count / Average", "Remarks"}, 
            tblcol1 = {"Student ID", "Student Name", "Section / Program", "Present", "Absent", "Attendance %"}, 
            tblcol2 = {"Course ID", "Course Name", "Students Graded", "Average Grade", "Remarks"};
    private DefaultTableModel modelAttendancePerf, modelDetailedAttendance, modelCourseGrades;
    private JScrollPane spAttendancePerf,spDetailedAttendance,spCourseGrades;
    private JPanel pnlAttendancePerf,pnlDetailedAttendance,pnlCourseGrades;
    private JTable tblAttendancePerf, tblDetailedAttendance, tblCourseGrades;
    private JTabbedPane tabReports;
    private JComboBox<String> cmbMonthFilter;
    private JLabel lblMonthFilter;
    private static final String[] monthOptions = {
    "All Months", "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"};

    private DefaultTableModel createReadOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
    
    private String formatStudentName(students s) {
        String last = s.getstudentLastName() == null ? "" : s.getstudentLastName().trim();
        String first = s.getstudentFirstName() == null ? "" : s.getstudentFirstName().trim();
        String middle = s.getstudentMiddleName() == null ? "" : s.getstudentMiddleName().trim();

        StringBuilder sb = new StringBuilder();
        if (!last.isEmpty()) sb.append(last);
        if (!first.isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(first);
        }
        if (!middle.isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(middle);
        }
        return sb.length() > 0 ? sb.toString() : ("Student #" + s.getStudentID());
    }
    
    private void loadDetailedAttendance() {
        modelDetailedAttendance.setRowCount(0);
        schoolData.loadStudents();
        schoolData.loadAllAttendance();
        if (schoolData.students == null) return;

        int selectedMonth = cmbMonthFilter != null ? cmbMonthFilter.getSelectedIndex() : 0;
        String targetMonth = String.format("%02d", selectedMonth); 

        for (students s : schoolData.students) {
            int stuId = s.getStudentID();
            String stuName = formatStudentName(s);
            String section = s.getSectionID() == null ? "" : s.getSectionID().trim();

            int present = 0;
            int absent = 0;

            if (schoolData.attendance != null) {
                for (attendance att : schoolData.attendance) {
                    if (att.getStudentID() == stuId) {
                        if (selectedMonth > 0) {
                            String dateStr = att.getAttendanceDate() == null ? "" : att.getAttendanceDate().trim();
                            if (dateStr.length() < 7 || !targetMonth.equals(dateStr.substring(5, 7))) {
                                continue;
                            }
                        }
                        String st = att.getStatus() == null ? "" : att.getStatus().trim().toUpperCase();
                        if ("P".equals(st)) present++;
                        else if ("A".equals(st)) absent++;
                    }
                }
            }

            int total = present + absent;
            String rateText = total == 0 ? "N/A" : String.format("%.1f%%", (present * 100.0) / total);

            modelDetailedAttendance.addRow(new Object[]{stuId, stuName, section, present, absent, rateText});
        }
    }
    
    private void loadAttendancePerformance() {
    modelAttendancePerf.setRowCount(0);
    schoolData.loadStudents();
    schoolData.loadAllAttendance();
    java.util.Set<Integer> activeStudentIds = new java.util.HashSet<>();
    if (schoolData.students != null) {
        for (students s : schoolData.students) {
            activeStudentIds.add(s.getStudentID());
        }
    }

    int currentPresent = 0;
    int currentAbsent = 0;
    int allTimePresent = 0;
    int allTimeAbsent = 0;

    if (schoolData.attendance != null) {
        for (attendance att : schoolData.attendance) {
            String st = att.getStatus() == null ? "" : att.getStatus().trim().toUpperCase();
            boolean isP = "P".equals(st);
            boolean isA = "A".equals(st);

            if (isP) {
                allTimePresent++;
            } else if (isA) {
                allTimeAbsent++;
            }

            if (activeStudentIds.contains(att.getStudentID())) {
                if (isP) {
                    currentPresent++;
                } else if (isA) {
                    currentAbsent++;
                }
            }
        }
    }

        int currentTotal = currentPresent + currentAbsent;
        double currentRate = currentTotal == 0 ? 0.0 : (currentPresent * 100.0) / currentTotal;
        String currentRemark = currentTotal == 0
                ? "No attendance for active students"
                : (currentRate >= 85.0 ? "Good attendance" : "Needs attention");

        int allTimeTotal = allTimePresent + allTimeAbsent;
        double allTimeRate = allTimeTotal == 0 ? 0.0 : (allTimePresent * 100.0) / allTimeTotal;
        String allTimeRemark = allTimeTotal == 0
                ? "No historical attendance"
                : (allTimeRate >= 85.0 ? "Good overall history" : "Needs attention");

        modelAttendancePerf.addRow(new Object[]{"Current Students", activeStudentIds.size(), "Active registered students"});
        modelAttendancePerf.addRow(new Object[]{"Current Present ('P')", currentPresent, "Active students present"});
        modelAttendancePerf.addRow(new Object[]{"Current Absent ('A')", currentAbsent, "Active students absent"});
        modelAttendancePerf.addRow(new Object[]{
            "Current Attendance Rate",
            currentTotal == 0 ? "N/A" : String.format("%.1f%%", currentRate),
            currentRemark
        });
        modelAttendancePerf.addRow(new Object[]{"", "", ""});
        modelAttendancePerf.addRow(new Object[]{"All-Time Total Records", allTimeTotal, "All recorded P/A entries"});
        modelAttendancePerf.addRow(new Object[]{"All-Time Present ('P')", allTimePresent, "All recorded present sessions"});
        modelAttendancePerf.addRow(new Object[]{"All-Time Absent ('A')", allTimeAbsent, "All recorded absent sessions"});
        modelAttendancePerf.addRow(new Object[]{
            "All-Time Attendance Rate",
            allTimeTotal == 0 ? "N/A" : String.format("%.1f%%", allTimeRate),
            allTimeRemark
        });
    }
    
    private void loadCourseGrades() {
        modelCourseGrades.setRowCount(0);
        schoolData.loadCourses();
        schoolData.loadGrades();
        
        if (schoolData.courses == null || schoolData.courses.isEmpty()) {
            return;
        }
        
        for (courses c : schoolData.courses) { 
            String courseID = c.getCourseID() == null ? "" : c.getCourseID().trim();
            String courseName = c.getCourseName()== null ? "" : c.getCourseName().trim();

            int gradedCount = 0;
            double gradeSum = 0.0;
            
            if (schoolData.grades != null) {
                for (grades g : schoolData.grades) {
                    if (courseID.equalsIgnoreCase(g.getCourseID())) {
                        gradedCount++;
                        gradeSum += g.getGradeValue();
                    }
                }
            }
            String avgText = gradedCount == 0
                ? "N/A"
                : String.format("%.2f", gradeSum / gradedCount);

            String remarks;
            if (gradedCount == 0) {
                remarks = "No grades recorded";
            } else {
                double avg = gradeSum / gradedCount;
                remarks = avg >= 75.0 ? "Passing" : "Needs improvement"; 
            }

            modelCourseGrades.addRow(new Object[]{
                courseID,
                courseName,
                gradedCount,
                avgText,
                remarks
            });
        }
    }
    
    private JTable getActiveTable() {
        int idx = tabReports.getSelectedIndex();
        if (idx == 1) return tblDetailedAttendance;
        if (idx == 2) return tblCourseGrades;
        return tblAttendancePerf;
    }
    
    private String escapeCsv(Object value) {
        String text = value == null ? "" : value.toString();
        if (text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
    
    manageReports(){
        setTitle("School Management System");
        setSize(1080, 720);// 720p
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);//center
        setResizable(false);//No more fullscreen
        
        homebtn = new JButton("<- Back To Home");
        homebtn.setBounds(15, 15, 145, 50);
        add(homebtn);
       
        title = new JLabel("Report Management");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(440, 25, 250, 30);
        add(title);
        
        tabReports = new JTabbedPane();
        tabReports.setBounds(25, 130, 1020, 475);
        
        pnlAttendancePerf = new JPanel(null);
        modelAttendancePerf = createReadOnlyModel(tblcol);
        tblAttendancePerf = new JTable(modelAttendancePerf);
        tblAttendancePerf.setFillsViewportHeight(true);
        spAttendancePerf = new JScrollPane(tblAttendancePerf);
        spAttendancePerf.setBounds(10, 10, 995, 420);
        pnlAttendancePerf.add(spAttendancePerf);
        
        pnlDetailedAttendance = new JPanel(null);
        modelDetailedAttendance = createReadOnlyModel(tblcol1);
        tblDetailedAttendance = new JTable(modelDetailedAttendance);
        tblDetailedAttendance.setFillsViewportHeight(true);
        spDetailedAttendance = new JScrollPane(tblDetailedAttendance);
        spDetailedAttendance.setBounds(10, 10, 995, 420);
        pnlDetailedAttendance.add(spDetailedAttendance);
        
        pnlCourseGrades = new JPanel(null);
        modelCourseGrades = createReadOnlyModel(tblcol2);
        tblCourseGrades = new JTable(modelCourseGrades);
        tblCourseGrades.setFillsViewportHeight(true);
        spCourseGrades = new JScrollPane(tblCourseGrades);
        spCourseGrades.setBounds(10, 10, 995, 420);
        pnlCourseGrades.add(spCourseGrades);
        
        tabReports.addTab("Attendance & Performance Report", pnlAttendancePerf);
        tabReports.addTab("Detailed Student Attendance", pnlDetailedAttendance);
        tabReports.addTab("Course Grade Performance", pnlCourseGrades);
        add(tabReports);
        
        exportbtn = new JButton("Export to CSV / Text");
        exportbtn.setBounds(680, 620, 175, 40);
        add(exportbtn);

        printbtn = new JButton("Print Report");
        printbtn.setBounds(870, 620, 175, 40);
        add(printbtn);
        
        lblMonthFilter = new JLabel("Month:");
        lblMonthFilter.setBounds(10, 12, 55, 25);
        pnlDetailedAttendance.add(lblMonthFilter);
        
        cmbMonthFilter = new JComboBox<>(monthOptions);
        cmbMonthFilter.setBounds(65, 12, 150, 25);
        cmbMonthFilter.setSelectedIndex(0);
        cmbMonthFilter.addActionListener(e -> loadDetailedAttendance());
        pnlDetailedAttendance.add(cmbMonthFilter);
        spDetailedAttendance.setBounds(10, 45, 995, 385);
        
        loadAttendancePerformance();
        loadDetailedAttendance();
        loadCourseGrades();
        
        homebtn.addActionListener(this);
        exportbtn.addActionListener(this);
        printbtn.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == homebtn){
            homeMenu sMS = new homeMenu();
            sMS.setVisible(true);
            this.dispose();
        
        }else if(e.getSource() == exportbtn){
            loadAttendancePerformance();
            loadDetailedAttendance();
            loadCourseGrades();
            JTable activeTable = getActiveTable();
            DefaultTableModel model = (DefaultTableModel) activeTable.getModel();

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "There is no report data to export.", "Empty Report", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Export Report to CSV or Text");
            String defaultTabName = tabReports.getTitleAt(tabReports.getSelectedIndex())
                    .toLowerCase()
                    .replaceAll("[^a-z0-9]+", "_");
            chooser.setSelectedFile(new File(defaultTabName + ".csv"));

            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

            File file = chooser.getSelectedFile();
            boolean isTextFile = file.getName().toLowerCase().endsWith(".txt");

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                if (isTextFile) {
                    writer.write(tabReports.getTitleAt(tabReports.getSelectedIndex()));
                    writer.newLine();
                    writer.write("========================================");
                    writer.newLine();
                    for (int col = 0; col < model.getColumnCount(); col++) {
                        if (col > 0) writer.write(" | ");
                        writer.write(model.getColumnName(col));
                    }
                    writer.newLine();
                    for (int row = 0; row < model.getRowCount(); row++) {
                        for (int col = 0; col < model.getColumnCount(); col++) {
                            if (col > 0) writer.write(" | ");
                            Object val = model.getValueAt(row, col);
                            writer.write(val == null ? "" : val.toString());
                        }
                        writer.newLine();
                    }
                } else {
                    for (int col = 0; col < model.getColumnCount(); col++) {
                        if (col > 0) writer.write(",");
                        writer.write(escapeCsv(model.getColumnName(col)));
                    }
                    writer.newLine();
                    for (int row = 0; row < model.getRowCount(); row++) {
                        for (int col = 0; col < model.getColumnCount(); col++) {
                            if (col > 0) writer.write(",");
                            writer.write(escapeCsv(model.getValueAt(row, col)));
                        }
                        writer.newLine();
                    }
                }

                JOptionPane.showMessageDialog(this, "Report exported to:\n" + file.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to export report: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
            
        }else if(e.getSource()== printbtn){
            loadAttendancePerformance();
            loadDetailedAttendance();
            loadCourseGrades();
            JTable activeTable = getActiveTable();
            String reportTitle = tabReports.getTitleAt(tabReports.getSelectedIndex());

            try {
                boolean complete = activeTable.print(
                    JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat(reportTitle),
                    new MessageFormat("Page {0}")
                );
                if (complete) {
                    JOptionPane.showMessageDialog(this, "Report sent to printer.", "Print Complete", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Printing was cancelled.", "Print Cancelled", JOptionPane.WARNING_MESSAGE);
                }
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Unable to print report: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
            }

        }
    }
}
