
package com.mycompany.schoolmanagementsystem;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.*;

public class manageCourse extends JFrame implements ActionListener{
    private String originalCourseID = null;
    private JButton addbtn,delbtn,upbtn,savebtn,homebtn,viewbtn,enrollbtn,removebtn,enrollbtn1,removebtn1,sortbtn,secSortBtn, studSortBtn;
    private JLabel title,title1,title2,courseIDtitle,coursenametitle,courseselectedtitle,sectionstitle,enrolledstudentstitle,sortLabel,secSortLabel, studSortLabel;
    private DefaultTableModel coursetblmdl,sectiontblmdl,studenttblmdl;
    private static final String[] coursetblcon = {"Course ID", "Course Name"}; 
    private static final String[] sectiontblcon = {"Section ID", "No. Enrolled"};
    private static final String[] studenttblcon = {"Student ID", "Name", "Status"};
    private JTable coursetbl,sectiontbl,studenttbl;
    private JScrollPane coursesp,sectionsp,studentsp;
    private JTabbedPane tp;
    private JPanel catalogPanel, enrollmentPanel;
    private JTextField courseIDtf,coursenametf;
    private JComboBox<String> coursecmb,sortcmb,secSortCmb, studSortCmb;
    private boolean upispressed = false;
    private boolean sortAscending = true;
    private int lastSortedColumn = -1;
    private boolean secSortAscending = true;
    private int lastSecSortedColumn = -1;
    private boolean studSortAscending = true;
    private int lastStudSortedColumn = -1;
    
    //SortLabelUpdate
    private void updateSortOrderLabel() {
        if (sortLabel != null) {
            sortLabel.setText(sortAscending ? "Order: ASC" : "Order: DESC");
        }
    }
    private void updateSecSortLabel() {
        if (secSortLabel != null) {
            secSortLabel.setText(secSortAscending ? "Order: ASC" : "Order: DESC");
        }
    }
    
    private void updateStudSortLabel() {
        if (studSortLabel != null) {
            studSortLabel.setText(studSortAscending ? "Order: ASC" : "Order: DESC");
        }
    }
    
    //PopulatingCourseCmb
    private void populateCourseCmb(){
        schoolData.loadCourses();
        coursecmb.removeAllItems();
        
        for(courses c: schoolData.courses){
            coursecmb.addItem(c.getCourseID() + " - " + c.getCourseName());
        }
        coursecmb.setSelectedIndex(-1);
    }
    //RowHolder
    private static class SectionRow {
        final String sectionId;
        final int enrolledCount;

        SectionRow(String sectionId, int enrolledCount) {
            this.sectionId = sectionId;
            this.enrolledCount = enrolledCount;
        }
    }

    private static class StudentEnrollmentRow {
        final int studentId;
        final String name;
        final String status;

        StudentEnrollmentRow(int studentId, String name, String status) {
            this.studentId = studentId;
            this.name = name;
            this.status = status;
        }
    }
    
    //Table Loader
    private void loadCourseTable() {
        schoolData.loadCourses();
        if (lastSortedColumn >= 0) {
            Comparator<courses> comp = (lastSortedColumn == 1)
                    ? Comparator.comparing(c -> c.getCourseName() == null ? "" : c.getCourseName(), String.CASE_INSENSITIVE_ORDER)
                    : Comparator.comparing(c -> c.getCourseID() == null ? "" : c.getCourseID(), String.CASE_INSENSITIVE_ORDER);
            schoolData.bubbleSort(schoolData.courses, comp, sortAscending);
        }

        coursetblmdl.setRowCount(0);
        for (courses c : schoolData.courses) {
            Object[] row = {
                c.getCourseID(),
                c.getCourseName()
            };
            coursetblmdl.addRow(row);
        }
    }
    
    private void loadSectionTable(){
        schoolData.loadSections();
        schoolData.loadStudents();
        sectiontblmdl.setRowCount(0);
        for(sections sec : schoolData.sections){
            String sectionID = sec.getSectionID();
            int enrolledCount = 0;
            for(students stud : schoolData.students){
                if(sectionID.equals(stud.getSectionID())){
                    enrolledCount++;
                }
            }
            Object[] row = {
              sec.getSectionID(),
              enrolledCount  
            };
            sectiontblmdl.addRow(row);
        }
    }
    
    private void loadStudentTable(String sectionID,String courseID){
        schoolData.loadStudents();
        schoolData.loadCourses();
        schoolData.loadGrades();
        studenttblmdl.setRowCount(0);
        
        for(students stud : schoolData.students){
            int studentID = 0;
            String status = "NOT ENROLLED";
            if(sectionID.equals(stud.getSectionID())){
                studentID = stud.getStudentID();
                String student = stud.getstudentLastName() + ", " + stud.getstudentFirstName() + " " + stud.getstudentMiddleName();
               for(grades g : schoolData.grades){
                   if(stud.getStudentID() == g.getStudentID() && courseID.equals(g.getCourseID())){
                       status = "ENROLLED";
                   }
               }
                Object [] row = {
                studentID,
                student,
                status
                };
                studenttblmdl.addRow(row);
            }
        }
    }
    //Sorts
    private void sortCourseTable() {
        int selectedCol = sortcmb.getSelectedIndex();
        if (selectedCol < 0) {
            selectedCol = 0;
        }

        if (selectedCol == lastSortedColumn) {
            sortAscending = !sortAscending;
        } else {
            lastSortedColumn = selectedCol;
            sortAscending = true;
        }

        updateSortOrderLabel();
        loadCourseTable();
    }
    
    private void sortSectionTable() {
        int col = secSortCmb.getSelectedIndex();
        if (col < 0) col = 0;

        if (col == lastSecSortedColumn) {
            secSortAscending = !secSortAscending;
        } else {
            lastSecSortedColumn = col;
            secSortAscending = true;
        }
        updateSecSortLabel();

        java.util.ArrayList<SectionRow> rows = new java.util.ArrayList<>();
        for (int i = 0; i < sectiontblmdl.getRowCount(); i++) {
            String secId = String.valueOf(sectiontblmdl.getValueAt(i, 0));
            int count = Integer.parseInt(String.valueOf(sectiontblmdl.getValueAt(i, 1)));
            rows.add(new SectionRow(secId, count));
        }

        Comparator<SectionRow> comp = (col == 1)
                ? Comparator.comparingInt(r -> r.enrolledCount)
                : Comparator.comparing(r -> r.sectionId, String.CASE_INSENSITIVE_ORDER);

        schoolData.bubbleSort(rows, comp, secSortAscending);

        sectiontblmdl.setRowCount(0);
        for (SectionRow r : rows) {
            sectiontblmdl.addRow(new Object[]{r.sectionId, r.enrolledCount});
        }
    }
    
    private void sortStudentEnrollmentTable() {
        int col = studSortCmb.getSelectedIndex();
        if (col < 0) col = 0;

        if (col == lastStudSortedColumn) {
            studSortAscending = !studSortAscending;
        } else {
            lastStudSortedColumn = col;
            studSortAscending = true;
        }
        updateStudSortLabel();

        java.util.ArrayList<StudentEnrollmentRow> rows = new java.util.ArrayList<>();
        for (int i = 0; i < studenttblmdl.getRowCount(); i++) {
            int studId = Integer.parseInt(String.valueOf(studenttblmdl.getValueAt(i, 0)));
            String name = String.valueOf(studenttblmdl.getValueAt(i, 1));
            String status = String.valueOf(studenttblmdl.getValueAt(i, 2));
            rows.add(new StudentEnrollmentRow(studId, name, status));
        }

        Comparator<StudentEnrollmentRow> comp;
        if (col == 1) {
            comp = Comparator.comparing(r -> r.name, String.CASE_INSENSITIVE_ORDER);
        } else if (col == 2) {
            comp = Comparator.comparing(r -> r.status, String.CASE_INSENSITIVE_ORDER);
        } else {
            comp = Comparator.comparingInt(r -> r.studentId);
        }

        schoolData.bubbleSort(rows, comp, studSortAscending);

        studenttblmdl.setRowCount(0);
        for (StudentEnrollmentRow r : rows) {
            studenttblmdl.addRow(new Object[]{r.studentId, r.name, r.status});
        }
    }
    
    manageCourse(){
        setTitle("School Management System");
        setSize(1080, 720);// 720p
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);//center
        setResizable(false);//No more fullscreen
        
        homebtn = new JButton("<- Back To Home");
        homebtn.setFont(new Font("Arial", Font.BOLD, 12));
        homebtn.setBounds(10, 20, 150, 50);
        add(homebtn);
       
        title = new JLabel("Course Management");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(430, 20, 250, 50);
        add(title);
        
        
        //catalog
        title1 = new JLabel("Course List");
        title1.setBounds(10, 10, 100, 25);
        
        coursetblmdl = new DefaultTableModel(coursetblcon, 0){
        @Override
            public boolean isCellEditable(int row, int column) {
            return false;
            }
        };
        coursetbl = new JTable(coursetblmdl);
        coursetbl.setFillsViewportHeight(true);
        coursesp = new JScrollPane(coursetbl);
        coursesp.setBounds(10, 35, 500, 475);
        
        title2 = new JLabel("Course Details");
        title2.setBounds(525, 100, 100, 50);
        courseIDtitle = new JLabel("Course ID:");
        courseIDtitle.setBounds(530,150,100,25);
        courseIDtf = new JTextField();
        courseIDtf.setBounds(600, 150, 350, 25);
        coursenametitle = new JLabel("Course Name:");
        coursenametitle.setBounds(530, 185, 100, 25);
        coursenametf = new JTextField();
        coursenametf.setBounds(625, 185, 325, 25);
        
        addbtn = new JButton("Create Course");
        addbtn.setBounds(530, 225, 150, 50);
        upbtn = new JButton("Update");
        upbtn.setBounds(690, 225, 100, 50);
        savebtn = new JButton("Save");
        savebtn.setBounds(800, 225, 100, 50);
        delbtn = new JButton("Delete");
        delbtn.setBounds(910, 225, 100, 50);
        
        sortcmb = new JComboBox<>(coursetblcon);
        sortcmb.setBounds(525, 50, 100, 25);
        sortbtn = new JButton("Sort");
        sortbtn.setBounds(630, 50, 75, 25);
        sortLabel = new JLabel("Order: ASC");
        sortLabel.setBounds(710, 50, 100, 25);
        
        
        loadCourseTable();
        
        catalogPanel = new JPanel();
        catalogPanel.setLayout(null);
        catalogPanel.add(title1);
        catalogPanel.add(coursesp);
        catalogPanel.add(title2);
        catalogPanel.add(courseIDtitle);
        catalogPanel.add(courseIDtf);
        catalogPanel.add(coursenametitle);
        catalogPanel.add(coursenametf);
        catalogPanel.add(addbtn);
        catalogPanel.add(upbtn);
        catalogPanel.add(savebtn);
        catalogPanel.add(delbtn);
        catalogPanel.add(sortcmb);
        catalogPanel.add(sortbtn);
        catalogPanel.add(sortLabel);
        
        //enrollment
        courseselectedtitle = new JLabel("Course Selected:");
        courseselectedtitle.setBounds(10, 10, 125, 25);
        coursecmb = new JComboBox<>();
        populateCourseCmb();
        coursecmb.setBounds(145, 10, 350, 25);
        sectionstitle = new JLabel("Sections:");
        sectionstitle.setBounds(10, 50, 95, 25);
        
        sectiontblmdl = new DefaultTableModel(sectiontblcon, 0){
        @Override
            public boolean isCellEditable(int row, int column) {
            return false;
            }
        };
        sectiontbl = new JTable(sectiontblmdl);
        sectiontbl.setFillsViewportHeight(true);
        sectionsp = new JScrollPane(sectiontbl);
        sectionsp.setBounds(10, 85, 500, 300);
        
        enrolledstudentstitle = new JLabel("Enrolled Students(in Selected)");
        enrolledstudentstitle.setBounds(525, 50, 185, 25);
        studenttblmdl = new DefaultTableModel(studenttblcon, 0){
        @Override
            public boolean isCellEditable(int row, int column) {
            return false;
            }
        };
        studenttbl = new JTable(studenttblmdl);
        studenttbl.setFillsViewportHeight(true);
        studentsp = new JScrollPane(studenttbl);
        studentsp.setBounds(525, 85, 500, 300);
        
        viewbtn = new JButton("View Students");
        viewbtn.setBounds(40, 425, 150, 50);
        enrollbtn = new JButton("Enroll Student");
        enrollbtn.setBounds(240, 425, 150, 50);
        removebtn = new JButton("Remove Student");
        removebtn.setBounds(440, 425, 150, 50);
        enrollbtn1 = new JButton("Enroll Section");
        enrollbtn1.setBounds(640, 425, 150, 50);
        removebtn1 = new JButton("Remove Section");
        removebtn1.setBounds(840, 425, 150, 50);
        
        secSortCmb = new JComboBox<>(sectiontblcon);
        secSortCmb.setBounds(110, 50, 115, 25);
        secSortBtn = new JButton("Sort");
        secSortBtn.setBounds(230, 50, 65, 25);
        secSortLabel = new JLabel("Order: ASC");
        secSortLabel.setBounds(300, 50, 95, 25);
        
        studSortCmb = new JComboBox<>(studenttblcon);
        studSortCmb.setBounds(715, 50, 105, 25);
        studSortBtn = new JButton("Sort");
        studSortBtn.setBounds(825, 50, 65, 25);
        studSortLabel = new JLabel("Order: ASC");
        studSortLabel.setBounds(895, 50, 130, 25);
        
        enrollmentPanel = new JPanel();
        enrollmentPanel.setLayout(null);
        enrollmentPanel.add(courseselectedtitle);
        enrollmentPanel.add(coursecmb);
        enrollmentPanel.add(sectionstitle);
        enrollmentPanel.add(sectionsp);
        enrollmentPanel.add(enrolledstudentstitle);
        enrollmentPanel.add(studentsp);
        enrollmentPanel.add(enrollbtn);
        enrollmentPanel.add(removebtn);
        enrollmentPanel.add(enrollbtn1);
        enrollmentPanel.add(removebtn1);
        enrollmentPanel.add(viewbtn);
        enrollmentPanel.add(secSortCmb);
        enrollmentPanel.add(secSortBtn);
        enrollmentPanel.add(secSortLabel);
        enrollmentPanel.add(studSortCmb);
        enrollmentPanel.add(studSortBtn);
        enrollmentPanel.add(studSortLabel);
        
        tp = new JTabbedPane();
        tp.setBounds(10, 100, 1045, 550);
        tp.addTab("Catalog", catalogPanel);
        tp.addTab("Enrollment", enrollmentPanel);
        loadSectionTable();
        add(tp);
        
        homebtn.addActionListener(this);
        addbtn.addActionListener(this);
        delbtn.addActionListener(this);
        upbtn.addActionListener(this);
        savebtn.addActionListener(this);
        enrollbtn.addActionListener(this);
        removebtn.addActionListener(this);
        enrollbtn1.addActionListener(this);
        removebtn1.addActionListener(this);
        viewbtn.addActionListener(this);
        sortbtn.addActionListener(this);
        secSortBtn.addActionListener(this);
        studSortBtn.addActionListener(this);
      }
        

    @Override
    public void actionPerformed(ActionEvent e) {
        
        if(e.getSource() == homebtn){
            homeMenu sMS = new homeMenu();
            sMS.setVisible(true);
            this.dispose();
            
        }else if(e.getSource()== addbtn){
            String courseId = courseIDtf.getText();
            String courseName = coursenametf.getText();
            if(!courseId.isEmpty() && !courseName.isEmpty()){
                String courseID = courseIDtf.getText();
                courses typedcourse = null;
                for(courses c : schoolData.courses ){
                    if (c.getCourseID().equals(courseID)) {
                        typedcourse = c;
                        break;
                    }   
                }
                if(typedcourse != null){
                    JOptionPane.showMessageDialog(this, "Course ID Already Existed", "ERROR", JOptionPane.ERROR_MESSAGE);
                }else{
                schoolData.addCourseToDatabase(courseId, courseName);
                JOptionPane.showMessageDialog(this, "Successfully Added " + courseName, "INFO", JOptionPane.INFORMATION_MESSAGE);
                courseIDtf.setText("");
                coursenametf.setText("");
                loadCourseTable();
                populateCourseCmb();   
                }
                
            }else{
                JOptionPane.showMessageDialog(this, "Please Input All Required Deteils first", "ERROR", JOptionPane.ERROR_MESSAGE);
            }
        }else if(e.getSource()== upbtn){
            
            int rowselected = coursetbl.getSelectedRow();
            if(rowselected != -1){
                originalCourseID = coursetblmdl.getValueAt(rowselected, 0).toString();
                courseIDtf.setText(originalCourseID);
                coursenametf.setText((String) coursetbl.getValueAt(rowselected, 1));
                upispressed = true;
            }else{
                JOptionPane.showMessageDialog(this, "Please Select A course first", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }else if(e.getSource() == savebtn){
            int rowselected = coursetbl.getSelectedRow();
            String newcourseID = courseIDtf.getText();
            String newcourseName = coursenametf.getText();
            if(rowselected != -1 && upispressed){
                if(!newcourseID.isEmpty() && !newcourseName.isEmpty() && originalCourseID != null){
                    String courseID = courseIDtf.getText();
                    courses selectedcourse = null;
                    for(courses c : schoolData.courses ){
                        if (c.getCourseID().equals(originalCourseID)) {
                            selectedcourse = c;
                            break;
                        }   
                    }
                    if(selectedcourse != null){
                        schoolData.updateCourseToDatabase(originalCourseID, newcourseID, newcourseName);
                        courseIDtf.setText("");
                        coursenametf.setText("");
                        originalCourseID = null;
                        loadCourseTable();
                        populateCourseCmb();
                        upispressed = false;  
                    }
                    
                }else{
                    JOptionPane.showMessageDialog(this, "Please Input All Required Deteils first", "ERROR", JOptionPane.ERROR_MESSAGE);
                }
                  
            }else{
                JOptionPane.showMessageDialog(this, "Please Select A course and Press Update Button First", "Error", JOptionPane.ERROR_MESSAGE);    
            }
        }else if(e.getSource() == delbtn){
            int rowselected = coursetbl.getSelectedRow();
            if(rowselected != -1){
                String courseID = (String) coursetblmdl.getValueAt(rowselected, 0);
                courses selectedcourse = null;
                for(courses c : schoolData.courses ){
                    if (c.getCourseID().equals(courseID)) {
                        selectedcourse = c;
                        break;
                    }   
                }
                if(selectedcourse != null){
                    schoolData.deleteCourseToDatabase(courseID);
                    JOptionPane.showMessageDialog(this, "Successfully Removed " + courseID, "INFO", JOptionPane.INFORMATION_MESSAGE);
                    loadCourseTable();
                    populateCourseCmb();
                }
            }else{
                JOptionPane.showMessageDialog(this, "Please Select A course first", "Error", JOptionPane.ERROR_MESSAGE);
            }
 
        }else if (e.getSource() == viewbtn){
            int rowselected = sectiontbl.getSelectedRow();
            
            if(rowselected != -1 && coursecmb.getSelectedItem() != null){
                String sectionID = (String) sectiontblmdl.getValueAt(rowselected, 0);

                String label = coursecmb.getSelectedItem().toString().trim();
                int lastSep = label.lastIndexOf(" - ");
                String courseID = (lastSep != -1) ? label.substring(0, lastSep).trim() : label;
                loadStudentTable(sectionID, courseID);
            }else{
                JOptionPane.showMessageDialog(this, "Please select a section and a course first.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        }else if(e.getSource() == enrollbtn){
            int studentrowselected = studenttbl.getSelectedRow();
            int sectionrowselected = sectiontbl.getSelectedRow();
            if(studentrowselected != -1){
                String status = (String) studenttbl.getValueAt(studentrowselected, 2);
                int studentID = (int) studenttbl.getValueAt(studentrowselected, 0);
                String label = coursecmb.getSelectedItem().toString().trim();
                int lastSep = label.lastIndexOf(" - ");
                String courseID = (lastSep != -1) ? label.substring(0, lastSep).trim() : label;
                String sectionID = (String) sectiontblmdl.getValueAt(sectionrowselected, 0);
                if(!status.equals("ENROLLED")){
                    schoolData.addGradesToDatabase(studentID, courseID);
                    loadStudentTable(sectionID, courseID);
                    JOptionPane.showMessageDialog(this, "Successfully Enrolled student "  + studentID + " to " + courseID , "INFO", JOptionPane.INFORMATION_MESSAGE);
                }else{
                    JOptionPane.showMessageDialog(this, "The student is already enrolled", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }else{
                JOptionPane.showMessageDialog(this, "Please Select a Student", "Error", JOptionPane.ERROR_MESSAGE); 
            }
            
        }else if(e.getSource() == removebtn){
            int studentrowselected = studenttbl.getSelectedRow();
            int sectionrowselected = sectiontbl.getSelectedRow();
            if(studentrowselected != -1){
                String status = (String) studenttbl.getValueAt(studentrowselected, 2);
                int studentID = (int) studenttbl.getValueAt(studentrowselected, 0);
                String label = coursecmb.getSelectedItem().toString().trim();
                int lastSep = label.lastIndexOf(" - ");
                String courseID = (lastSep != -1) ? label.substring(0, lastSep).trim() : label;
                String sectionID = (String) sectiontblmdl.getValueAt(sectionrowselected, 0);
                if(status.equals("ENROLLED")){
                    schoolData.deleteGradeToDatabase(studentID, courseID);
                    loadStudentTable(sectionID, courseID);
                    JOptionPane.showMessageDialog(this, "Successfully Removed student "  + studentID + " to " + courseID , "INFO", JOptionPane.INFORMATION_MESSAGE);
                }else{
                    JOptionPane.showMessageDialog(this, "The student is not currently enrolled in the selected course", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }else{
                JOptionPane.showMessageDialog(this, "Please Select a Student", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        }else if(e.getSource() == enrollbtn1){
            schoolData.loadStudents();
            int sectionrowselected = sectiontbl.getSelectedRow();
            
            if(sectionrowselected != -1 && coursecmb.getSelectedIndex() != -1){
                int studentID = 0;
                String label = coursecmb.getSelectedItem().toString().trim();
                int lastSep = label.lastIndexOf(" - ");
                String courseID = (lastSep != -1) ? label.substring(0, lastSep).trim() : label;
                String sectionID = (String) sectiontblmdl.getValueAt(sectionrowselected, 0);
                for(students s: schoolData.students){
                    if(s.getSectionID().equals(sectionID)){
                        studentID = s.getStudentID();
                        schoolData.addGradesToDatabase(studentID, courseID);
                    }
                }
                loadStudentTable(sectionID, courseID);
                JOptionPane.showMessageDialog(this, "Successfully Enrolled all student of "  + sectionID + " to " + courseID , "INFO", JOptionPane.INFORMATION_MESSAGE);
            }else{
                JOptionPane.showMessageDialog(this, "Please Select a Section and a Course First", "Error", JOptionPane.ERROR_MESSAGE);  
            }
                   
        }else if(e.getSource() == removebtn1){
            schoolData.loadStudents();
            int sectionrowselected = sectiontbl.getSelectedRow();
            
            if(sectionrowselected != -1 && coursecmb.getSelectedIndex() != -1){
                int studentID = 0;
                String label = coursecmb.getSelectedItem().toString().trim();
                int lastSep = label.lastIndexOf(" - ");
                String courseID = (lastSep != -1) ? label.substring(0, lastSep).trim() : label;
                String sectionID = (String) sectiontblmdl.getValueAt(sectionrowselected, 0);
                for(students s: schoolData.students){
                    if(s.getSectionID().equals(sectionID)){
                        studentID = s.getStudentID();
                        schoolData.deleteGradeToDatabase(studentID, courseID);
                    }
                }
                loadStudentTable(sectionID, courseID);
                JOptionPane.showMessageDialog(this, "Successfully Removed all student of "  + sectionID + " to " + courseID , "INFO", JOptionPane.INFORMATION_MESSAGE);
            }else{
                JOptionPane.showMessageDialog(this, "Please Select a Section and a Course First", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }else if (e.getSource() == sortbtn) {
            sortCourseTable();
        } else if (e.getSource() == secSortBtn) {
            sortSectionTable();
        } else if (e.getSource() == studSortBtn) {
            if(studenttblmdl.getRowCount() != 0){
                sortStudentEnrollmentTable();
            }else{
                JOptionPane.showMessageDialog(this, "There's nothing to sort", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}