package com.mycompany.schoolmanagementsystem;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import java.util.*;

public class manageGrades extends JFrame implements ActionListener {
    private JButton homebtn,searchbtn,clearbtn,editbtn,printbtn,viewbtn,viewbtn1,studsortbtn, gradesortbtn,resetstudsearchbtn, gradesearchbtn, gradeclearbtn;
    private DefaultTableModel gradestblmodel,studentstblmdl;
    private JScrollPane gradesp, studentsp;
    private JTable gradestbl, studenttbl;
    private static final String[] gradestblcol = {"Course ID", "Grades"};
    private static final String[] studenttblcol = {"Student ID", "Name"};
    private JTextField gradetxtfield,searchtxtfield;
    private JLabel title, sectionfiltertxt, gradesearchlbl, studtitle, gradestitle,searchtitle,studsortlabel, gradesortlabel;
    private JComboBox <String> sectionsfilter,studsortcmb, gradesortcmb;
    private boolean studsortasc = true;
    private int laststudsortcol = -1;
    private boolean gradeSortAsc = true;
    private int lastgradesortcol = -1;
    
    private void updateSortOrderLabel() {
        if (studsortlabel != null) {
            studsortlabel.setText(studsortasc  ? "Order: ASC" : "Order: DESC");
        }
    }
    
    private static class studentRowItem{
        final int studentID;
        final String name;

        studentRowItem(int studentID, String name) {
            this.studentID = studentID;
            this.name = name;
        }
    }
    
    private static class gradeRowItem{
        final String courseID;
        final String gradeDisplay;

        gradeRowItem(String courseID, String gradeDisplay) {
            this.courseID = courseID;
            this.gradeDisplay = gradeDisplay;
        } 
    }
    
    private void sortStudentListTable(){
        int col = studsortcmb.getSelectedIndex();
        if(col <0) col = 0;
        
        if(col == laststudsortcol){
            studsortasc = !studsortasc;
        }else{
            laststudsortcol = col;
            studsortasc = true;
        }
        updateSortOrderLabel();
        ArrayList<studentRowItem> rows = new ArrayList<>();
        for (int i = 0; i < studentstblmdl.getRowCount(); i++) {
            int id = Integer.parseInt(String.valueOf(studentstblmdl.getValueAt(i, 0)));
            String name = String.valueOf(studentstblmdl.getValueAt(i, 1));
            rows.add(new studentRowItem(id, name));
        }
        Comparator<studentRowItem> comp = (col == 1)
            ? Comparator.comparing(r -> r.name, String.CASE_INSENSITIVE_ORDER)
            : Comparator.comparingInt(r -> r.studentID);

        schoolData.bubbleSort(rows, comp, studsortasc);
        studentstblmdl.setRowCount(0);
        for (studentRowItem r : rows) {
            studentstblmdl.addRow(new Object[]{r.studentID, r.name});
        }
    }
    
    private void sortGradesTable() {
        int col = gradesortcmb.getSelectedIndex();
        if (col < 0) col = 0;

        if (col == lastgradesortcol) {
            gradeSortAsc = !gradeSortAsc;
        } else {
            lastgradesortcol = col;
            gradeSortAsc = true;
        }
        updateSortOrderLabel();

        ArrayList<gradeRowItem> rows = new ArrayList<>();
        for (int i = 0; i < gradestblmodel.getRowCount(); i++) {
            String courseId = String.valueOf(gradestblmodel.getValueAt(i, 0));
            String gradeVal = gradestblmodel.getValueAt(i, 1) == null ? "" : String.valueOf(gradestblmodel.getValueAt(i, 1)).trim();
            rows.add(new gradeRowItem(courseId, gradeVal));
        }

        Comparator<gradeRowItem> comp = (col == 1)
                ? Comparator.comparingDouble(r -> {
                    if (r.gradeDisplay.isEmpty()) return -1.0;
                    try {
                        return Double.parseDouble(r.gradeDisplay);
                    } catch (NumberFormatException ex) {
                        return -1.0;
                    }
                })
                : Comparator.comparing(r -> r.courseID, String.CASE_INSENSITIVE_ORDER);

        schoolData.bubbleSort(rows, comp, gradeSortAsc);

        gradestblmodel.setRowCount(0);
        for (gradeRowItem r : rows) {
            gradestblmodel.addRow(new Object[]{r.courseID, r.gradeDisplay});
        }
    }
    
    private void populatecmbbox(){
        schoolData.loadSections();
        sectionsfilter.removeAllItems();
        
        for(sections ids: schoolData.sections){
            sectionsfilter.addItem(ids.getSectionID());
        }
        sectionsfilter.setSelectedIndex(-1);
    }
    
    private void loadStudentTable(String sectionID){
        schoolData.loadStudents();
        studentstblmdl.setRowCount(0);
        
        for(students s : schoolData.students){
            int studentID = 0;
            String studentName = null;
            if(sectionID.equals(s.getSectionID())){
                studentID = s.getStudentID();
                studentName = s.getstudentLastName() + ", " + s.getstudentFirstName() + " " + s.getstudentMiddleName();
                Object [] row = {
                    studentID,
                    studentName
                };
                studentstblmdl.addRow(row);
            }
            
        }
    }
    
    private void loadGradesTable(int studentID){
        boolean hasCourse = false;
        schoolData.loadGrades();
        ArrayList<grades> studentGrades = schoolData.findGradesByStudentId(studentID);
        gradestblmodel.setRowCount(0);
        ArrayList<gradeRowItem> rows = new ArrayList<>();
        for (grades g : studentGrades) {
            double score = g.getGradeValue();
            String displayScore = (score > 0) ? String.valueOf(score) : "";
            rows.add(new gradeRowItem(g.getCourseID(), displayScore));
        }
        if (lastgradesortcol >= 0) {
            Comparator<gradeRowItem> comp = (lastgradesortcol == 1)
                    ? Comparator.comparingDouble(r -> r.gradeDisplay.isEmpty() ? -1.0 : Double.parseDouble(r.gradeDisplay))
                    : Comparator.comparing(r -> r.courseID == null ? "" : r.courseID, String.CASE_INSENSITIVE_ORDER);
            schoolData.bubbleSort(rows, comp, gradeSortAsc);
        }
        for (gradeRowItem r : rows) {
            gradestblmodel.addRow(new Object[]{r.courseID, r.gradeDisplay});
        }
        
    }
    
    private void searchStudentById() {
        String raw = searchtxtfield.getText().trim();
        if (raw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Student ID.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int targetId;
        try {
            targetId = Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric Student ID.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        schoolData.loadStudents();
        students found = schoolData.searchStudentsById(targetId);

        studentstblmdl.setRowCount(0);
        gradestblmodel.setRowCount(0);

        if (found == null) {
            JOptionPane.showMessageDialog(this, "No student found with Student ID: " + targetId, "Not Found", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String fullName = found.getstudentLastName() + ", " + found.getstudentFirstName() + " " + found.getstudentMiddleName();
        studentstblmdl.addRow(new Object[]{found.getStudentID(), fullName});
        studenttbl.setRowSelectionInterval(0, 0);
        loadGradesTable(found.getStudentID());
    }
    private void searchGradeByCourseId() {
        int selectedRow = studenttbl.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first.", "No Student Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String courseQuery = gradetxtfield.getText().trim();
        if (courseQuery.isEmpty()) {
            int studentID = (int) studentstblmdl.getValueAt(selectedRow, 0);
            loadGradesTable(studentID);
            return;
        }

        int studentID = (int) studentstblmdl.getValueAt(selectedRow, 0);
        schoolData.loadGrades();
        grades match = schoolData.findGradeByStudentAndCourse(studentID, courseQuery);

        gradestblmodel.setRowCount(0);
        if (match == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No grade found for Course ID \"" + courseQuery + "\" for Student ID " + studentID + ".",
                    "Not Found",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String displayScore = (match.getGradeValue() > 0) ? String.valueOf(match.getGradeValue()) : "";
        gradestblmodel.addRow(new Object[]{match.getCourseID(), displayScore});
    }
    private double parseGradeValue(Object rawValue) {
        if (rawValue == null) {
        return -1.0;
        }
        String text = rawValue.toString().trim();
        if (text.isEmpty()) {
            return -1.0;
        }
        if (text.equals(" ")){
            return -1.0;
        }
        return Double.parseDouble(text);
    }   
    private boolean isNumeric(Object obj) {
        if (obj == null) {
            return false;
        }
        String text = String.valueOf(obj).trim();
        if (text.isEmpty()) {
            return false; 
        }
        try {
            double val = Double.parseDouble(text);
            return Double.isFinite(val);
        } catch (NumberFormatException ex) {
            return false;
        }
    }
    manageGrades(){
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
       
        title = new JLabel("Grades Management");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(430, 20, 250, 50);
        add(title);
                
        searchtitle = new JLabel("Search Student ID:");
        searchtitle.setFont(new Font("Arial", Font.BOLD, 12));
        searchtitle.setBounds(10, 100, 125, 25);
        add(searchtitle);
        
        searchtxtfield = new JTextField();
        searchtxtfield.setBounds(120, 100, 250, 25);
        add(searchtxtfield);
        
        searchbtn = new JButton("Search");
        searchbtn.setBounds(375, 100, 75, 25);
        add(searchbtn);
        
        sectionfiltertxt = new JLabel("Sections:");
        sectionfiltertxt.setFont(new Font("Arial", Font.BOLD, 12));
        sectionfiltertxt.setBounds(240, 150, 75, 25);
        add(sectionfiltertxt);
        
        sectionsfilter = new JComboBox<>();
        sectionsfilter.setBounds(300, 150, 100, 25);
        add(sectionsfilter);
        populatecmbbox();
        
        viewbtn1 = new JButton("View Students");
        viewbtn1.setBounds(400, 150, 150, 25);
        add(viewbtn1);
        
        studtitle = new JLabel("Student List");
        studtitle.setFont(new Font("Arial", Font.BOLD, 15));
        studtitle.setBounds(10, 135, 100, 50);
        add(studtitle);
        
        studentstblmdl = new DefaultTableModel(studenttblcol,0){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };
        studenttbl = new JTable(studentstblmdl);
        studenttbl.setFillsViewportHeight(true);
        studentsp = new JScrollPane(studenttbl);
        studentsp.setBounds(10, 210, 540, 425);
        add(studentsp);
        
        gradestitle = new JLabel("Student Grades");
        gradestitle.setFont(new Font("Arial", Font.BOLD, 15));
        gradestitle.setBounds(600, 195, 150, 30);
        add(gradestitle);
        
        gradestblmodel= new DefaultTableModel(gradestblcol,0){
        @Override
        public boolean isCellEditable(int row, int column){
                return column ==1;
            }
        };
        gradestbl = new JTable(gradestblmodel);
        gradestbl.setFillsViewportHeight(true);
        gradestblmodel.addTableModelListener(e ->{
        if(e.getType() == TableModelEvent.UPDATE && e.getColumn() == 1){
            
        }
    });
        gradesp = new JScrollPane(gradestbl);
        gradesp.setBounds(600, 258, 450, 297);
        add(gradesp);
        
        viewbtn = new JButton("View Grades");
        viewbtn.setBounds(600, 580, 125, 50);
        add(viewbtn);
        
        editbtn = new JButton("Save");
        editbtn.setBounds(750, 580, 75, 50);
        add(editbtn);
        
        clearbtn = new JButton("Clear");
        clearbtn.setBounds(850, 580, 75, 50);
        add(clearbtn);
        
        printbtn = new JButton("Print");
        printbtn.setBounds(950, 580, 75, 50);
        add(printbtn);
        
        studsortcmb = new JComboBox<>(studenttblcol); 
        studsortcmb.setBounds(10, 182, 120, 24);
        add(studsortcmb);
        studsortbtn = new JButton("Sort");
        studsortbtn.setBounds(135, 182, 70, 24);
        add(studsortbtn);
        studsortlabel = new JLabel("Order: ASC");
        studsortlabel.setBounds(212, 182, 110, 24);
        add(studsortlabel);
        gradesortcmb = new JComboBox<>(gradestblcol); 
        gradesortcmb.setBounds(600, 228, 120, 24);
        add(gradesortcmb);
        gradesortbtn = new JButton("Sort");
        gradesortbtn.setBounds(725, 228, 70, 24);
        add(gradesortbtn);
        gradesortlabel = new JLabel("Order: ASC");
        gradesortlabel.setBounds(802, 228, 110, 24);
        add(gradesortlabel);
        
        resetstudsearchbtn = new JButton("Clear");
        resetstudsearchbtn.setBounds(455, 100, 75, 25);
        add(resetstudsearchbtn);
        
        gradesearchlbl = new JLabel("Search Course ID:");
        gradesearchlbl.setFont(new Font("Arial", Font.BOLD, 12));
        gradesearchlbl.setBounds(600, 165, 120, 25);
        add(gradesearchlbl);
        
        gradetxtfield = new JTextField();
        gradetxtfield.setBounds(720, 165, 175, 25);
        add(gradetxtfield);
        
        gradesearchbtn = new JButton("Find");
        gradesearchbtn.setBounds(900, 165, 70, 25);
        add(gradesearchbtn);
        
        gradeclearbtn = new JButton("Reset");
        gradeclearbtn.setBounds(975, 165, 75, 25);
        add(gradeclearbtn);
        
        homebtn.addActionListener(this);
        editbtn.addActionListener(this);
        clearbtn.addActionListener(this);
        printbtn.addActionListener(this);
        viewbtn1.addActionListener(this);
        viewbtn.addActionListener(this);
        studsortbtn.addActionListener(this);
        gradesortbtn.addActionListener(this);
        searchbtn.addActionListener(this);
        resetstudsearchbtn.addActionListener(this);
        gradesearchbtn.addActionListener(this);
        gradeclearbtn.addActionListener(this);
        
    
    } 

    @Override
    public void actionPerformed(ActionEvent e) {
       if(e.getSource() == homebtn){
            homeMenu sMS = new homeMenu();
            sMS.setVisible(true);
            this.dispose();   
            
        }else if(e.getSource() == viewbtn1){
            int selectedindex = sectionsfilter.getSelectedIndex();
            if(selectedindex != -1){
                String sectionID = (String) sectionsfilter.getSelectedItem();
                loadStudentTable(sectionID);
            }else{
                JOptionPane.showMessageDialog(this, "Please select a Section first", "Error", JOptionPane.ERROR_MESSAGE);
            }
        
        }else if(e.getSource() == viewbtn){
            int selectedstudent = studenttbl.getSelectedRow();
            if(selectedstudent != -1){
                int studentID = (int) studentstblmdl.getValueAt(selectedstudent, 0);
                loadGradesTable(studentID);
            }else{
                JOptionPane.showMessageDialog(this, "Please select a Student first", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        }else if(e.getSource() == editbtn){
            if (gradestbl.isEditing()) {
                TableCellEditor editor = gradestbl.getCellEditor();
                if (editor != null && !editor.stopCellEditing()) {
                    editor.cancelCellEditing();
                }
            }
            int selectedstudent = studenttbl.getSelectedRow();
            if(selectedstudent != -1 && gradestbl.getRowCount() > 0){
                int studentID = (int) studentstblmdl.getValueAt(selectedstudent, 0);   
                
                int rowCount = gradestblmodel.getRowCount();
                String[] courseIDs = new String[rowCount];
                double[] gradesToSave = new double[rowCount];
                try{
                    for(int row = 0; row < rowCount;row++){
                        courseIDs[row] = (String) gradestblmodel.getValueAt(row, 0);
                        Object rawGrade = gradestblmodel.getValueAt(row, 1);
                        String text =  (rawGrade == null) ? "": String.valueOf(rawGrade).trim();
                        if(text.isEmpty()){
                            gradesToSave[row] = -1.0; 
                        }else if(isNumeric(text)){
                            double scoreparsed = Double.parseDouble(text);
                            if(scoreparsed > 100){
                                JOptionPane.showMessageDialog(this, "Grade cannot be higher than 100", "Error", JOptionPane.WARNING_MESSAGE);
                                return;
                            }
                            gradesToSave[row] = scoreparsed;
                            
                        }else{
                            throw new NumberFormatException("Invalid grade value: " + text);
                        }
                    }
                    for(int row = 0; row < rowCount; row++) {
                        schoolData.updateGradesToDatabase(gradesToSave[row], studentID, courseIDs[row]);  
                    }
                    loadGradesTable(studentID);
                    JOptionPane.showMessageDialog(this, "Grades Saved Successfully", "INFO", JOptionPane.INFORMATION_MESSAGE);
                }catch(NumberFormatException ex){
                    JOptionPane.showMessageDialog(this, "Please Enter a Numerical Value", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }else{
                JOptionPane.showMessageDialog(this, "Please Select a student to edit and View their Grades First", "Error", JOptionPane.ERROR_MESSAGE);
            }

        }else if(e.getSource() == clearbtn){
            if (gradestbl.isEditing() && gradestbl.getCellEditor() != null) {
                gradestbl.getCellEditor().cancelCellEditing();
            }
            if(studenttbl.getSelectedRow() != -1 && gradestbl.getRowCount() > 0){
               int studentID = (int) studenttbl.getValueAt(studenttbl.getSelectedRow(), 0);
               int rowCount = gradestblmodel.getRowCount();
                String[] courseIDs = new String[rowCount]; 
                for(int row = 0; row < rowCount;row++){
                    courseIDs[row] = (String) gradestblmodel.getValueAt(row, 0);
                    schoolData.updateGradesToDatabase(-1.0, studentID, courseIDs[row]);
                }
                loadGradesTable(studentID);
            }else{
                JOptionPane.showMessageDialog(this, "Please Select a student to edit and View their Grades First", "Error", JOptionPane.ERROR_MESSAGE);
            }
        
        } else if (e.getSource() == studsortbtn) {
            sortStudentListTable();
        
        } else if (e.getSource() == gradesortbtn) {
            sortGradesTable();
        }else if (e.getSource() == searchbtn) {
            searchStudentById();
        } else if (e.getSource() == resetstudsearchbtn) {
            searchtxtfield.setText("");
            studentstblmdl.setRowCount(0);
            gradestblmodel.setRowCount(0);
            if (sectionsfilter.getSelectedIndex() != -1) {
                loadStudentTable((String) sectionsfilter.getSelectedItem());
            }
        } else if (e.getSource() == gradesearchbtn) {
            searchGradeByCourseId();
        } else if (e.getSource() == gradeclearbtn) {
            gradetxtfield.setText("");
            int selectedRow = studenttbl.getSelectedRow();
            if (selectedRow != -1) {
                loadGradesTable((int) studentstblmdl.getValueAt(selectedRow, 0));
            } else {
                gradestblmodel.setRowCount(0);
            }
        }
    }
}