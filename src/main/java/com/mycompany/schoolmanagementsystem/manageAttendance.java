
package com.mycompany.schoolmanagementsystem;

import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class manageAttendance extends JFrame implements ActionListener{
    private String sectionId,scheduleDays,sectionName;
    private JPanel topPanel;
    private JComboBox<String> monthCombo;
    private JComboBox<Integer> yearCombo;
    private JTable attendanceTable;
    private JScrollPane scrollPane;
    private JLabel lblHint,lblSection,lbl1,lbl2;
    private JButton btnSave,btnLoadDates;
    private DefaultTableModel tableModel;
    private static final String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    private final List<LocalDate> currentClassDates = new ArrayList<>();
    private final List<Integer> studentIds = new ArrayList<>();
    private boolean showingError = false;
    private static final DateTimeFormatter HEADER_FMT = DateTimeFormatter.ofPattern("MMM dd (EEE)");
    private static final DateTimeFormatter DB_DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    
    
    
    
    private String findAttendanceStatus(int stuId, String dbDate) {
        if (schoolData.attendance == null) {
            return "";
        }
        for (attendance att : schoolData.attendance) {
            if (att.getStudentID() == stuId
                    && sectionId.equalsIgnoreCase(att.getSectionID())
                    && dbDate.equals(att.getAttendanceDate())) {
                return att.getStatus() == null ? "" : att.getStatus().trim().toUpperCase();
            }
        }
        return "";
    }
    
    private boolean matchesScheduleDay(DayOfWeek dayOfWeek) {
        if (scheduleDays.isEmpty()) {
            return false;
        }
        String full = dayOfWeek.name();
        String short3 = full.substring(0, 3);
        return scheduleDays.contains(full) || scheduleDays.contains(short3);
    }
    
    private String formatStudentName(students s) {
        String last = s.getstudentLastName() == null ? "" : s.getstudentLastName().trim();
        String first = s.getstudentFirstName() == null ? "" : s.getstudentFirstName().trim();
        String middle = s.getstudentMiddleName() == null ? "" : s.getstudentMiddleName().trim();

        StringBuilder sb = new StringBuilder();
        if (!last.isEmpty()) {
            sb.append(last);
        }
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
    
    private void loadStudentsAndAttendance(YearMonth ym) {
    studentIds.clear();
    schoolData.loadStudents();

    String yearMonthPrefix = String.format("%04d-%02d", ym.getYear(), ym.getMonthValue());
    schoolData.loadAttendanceForSectionMonth(sectionId, yearMonthPrefix);

    if (schoolData.students != null) {
        for (students s : schoolData.students) {
            String stuSectionId = s.getSectionID() == null ? "" : s.getSectionID().trim();
            if (sectionId.equalsIgnoreCase(stuSectionId)) {
                int stuId = s.getStudentID();
                String stuName = formatStudentName(s);

                studentIds.add(stuId);
                Object[] row = new Object[currentClassDates.size() + 1];
                row[0] = stuId + " - " + stuName;

                for (int i = 0; i < currentClassDates.size(); i++) {
                    String dbDate = currentClassDates.get(i).format(DB_DATE_FMT);
                    row[i + 1] = findAttendanceStatus(stuId, dbDate);
                }
                tableModel.addRow(row);
            }
        }
    }
}
    
    private void rebuildGrid() {
        int month = monthCombo.getSelectedIndex() + 1;
        int year = (Integer) yearCombo.getSelectedItem();
        YearMonth ym = YearMonth.of(year, month);

        currentClassDates.clear();
        for (int day = 1; day <= ym.lengthOfMonth(); day++) {
            LocalDate date = ym.atDay(day);
            if (matchesScheduleDay(date.getDayOfWeek())) {
                currentClassDates.add(date);
            }
        }

        List<String> columns = new ArrayList<>();
        columns.add("Student");
        for (LocalDate d : currentClassDates) {
            columns.add(d.format(HEADER_FMT));
        }

        tableModel = new DefaultTableModel(columns.toArray(new String[0]), 0) {
            @Override
            public void setValueAt(Object aValue, int row, int column) {
                if (column == 0) {
                    super.setValueAt(aValue, row, column);
                    return;
                }
                String raw = aValue == null ? "" : aValue.toString().trim().toUpperCase();
                if (raw.isEmpty() || "A".equals(raw) || "P".equals(raw)) {
                    super.setValueAt(raw, row, column);
                } else if (!showingError) {
                    showingError = true;
                    try {
                        JOptionPane.showMessageDialog(manageAttendance.this,
                            "Only 'A' (Absent) or 'P' (Present) is allowed.",
                            "Invalid Entry", JOptionPane.WARNING_MESSAGE);
                    } finally {
                        showingError = false;
                    }
                }
            }
        };
        attendanceTable.setModel(tableModel);
        attendanceTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        for (int col = 1; col < attendanceTable.getColumnCount(); col++) {
            attendanceTable.getColumnModel().getColumn(col).setPreferredWidth(105);
        }

        loadStudentsAndAttendance(ym);
    }
    manageAttendance(String sectionId, String sectionName, String scheduleDays) {
        this.sectionId = sectionId;
        this.sectionName = sectionName;
        String resolvedSchedule = scheduleDays;
        if (resolvedSchedule == null
                || resolvedSchedule.trim().isEmpty()
                || resolvedSchedule.trim().equalsIgnoreCase(sectionId)) {
            schoolData.loadSections();
            if (schoolData.sections != null) {
                for (sections sec : schoolData.sections) {
                    if (sectionId != null && sectionId.equalsIgnoreCase(sec.getSectionID())) {
                        resolvedSchedule = sec.getScheduleDays();
                        break;
                    }
                }
            }
        }
        this.scheduleDays = resolvedSchedule == null ? "" : resolvedSchedule.toUpperCase();
        setTitle("Attendance - " + sectionName + " (" + sectionId + ")");
        setSize(980, 520);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
            
        topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        topPanel.setBounds(15, 10, 935, 38);

        lblSection = new JLabel("Section: " + sectionName + " [" + this.scheduleDays + "]");
        lblSection.setFont(new Font("Arial", Font.BOLD, 12));
        topPanel.add(lblSection);
            
        monthCombo = new JComboBox<>(months);
        LocalDate now = LocalDate.now();
        monthCombo.setSelectedIndex(now.getMonthValue() - 1);
            
        yearCombo = new JComboBox<>();
         for (int y = now.getYear() - 2; y <= now.getYear() + 2; y++) {
            yearCombo.addItem(y);
        }
        yearCombo.setSelectedItem(now.getYear());

        btnLoadDates = new JButton("Load Dates");
            
        lbl1= new JLabel("Month:");
        topPanel.add(lbl1);
        topPanel.add(monthCombo); 
        lbl2 = new JLabel("Year:");
        topPanel.add(lbl2);
        topPanel.add(yearCombo);
        topPanel.add(btnLoadDates);
        add(topPanel);
            
        attendanceTable = new JTable();
        attendanceTable.setRowHeight(26);
        attendanceTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        attendanceTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        scrollPane = new JScrollPane(attendanceTable);
        scrollPane.setBounds(15, 55, 935, 365);
        add(scrollPane);
            
        lblHint = new JLabel("Enter 'A' (Absent) or 'P' (Present). Leave blank to skip or remove.");
        lblHint.setBounds(15, 432, 740, 28);
        add(lblHint);

        btnSave = new JButton("Save Attendance");
        btnSave.setBounds(800, 430, 150, 32);
        add(btnSave);
            
        rebuildGrid();
        
        btnLoadDates.addActionListener(this);
        btnSave.addActionListener(this);
    }        

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == btnLoadDates){
            rebuildGrid();
        
        }else if (e.getSource() == btnSave) {
            if (attendanceTable.isEditing()) {
                attendanceTable.getCellEditor().stopCellEditing();
            }
            int savedCount = 0;
            int deletedCount = 0;
            for (int row = 0; row < studentIds.size(); row++) {
                int stuId = studentIds.get(row);
                for (int col = 0; col < currentClassDates.size(); col++) {
                    String dbDate = currentClassDates.get(col).format(DB_DATE_FMT);
                    Object cellObj = tableModel.getValueAt(row, col + 1);
                    String status = cellObj == null ? "" : cellObj.toString().trim().toUpperCase();

                    if ("A".equals(status) || "P".equals(status)) {
                        schoolData.addAttendance(stuId, sectionId, dbDate, status);
                        savedCount++;
                    } else {
                        schoolData.deleteAttendanceRecord(stuId, sectionId, dbDate);
                        deletedCount++;
                    }
                }
            }
            JOptionPane.showMessageDialog( this,"Attendance saved! (" + savedCount + " saved, " + deletedCount + " cleared)","Saved", JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
