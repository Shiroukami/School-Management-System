package com.mycompany.schoolmanagementsystem;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.MessageFormat;
import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import java.util.*;
import java.util.List;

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
    private boolean gradesortasc = true;
    private int lastgradesortcol = -1;
    
    private void updateStudSortLabel() {
        if (studsortlabel != null) {
            studsortlabel.setText(studsortasc ? "Order: ASC" : "Order: DESC");
        }
    }
    
    private void updateGradeSortLabel() {
        if (gradesortlabel != null) {
            gradesortlabel.setText(gradesortasc ? "Order: ASC" : "Order: DESC");
        }
    }
    
    private String safeText(String val) {
        return val == null ? "" : val.trim();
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
    
    private void renderStudentListRows(List<Object[]> list) {
        studentstblmdl.setRowCount(0);
        for (Object[] row : list) {
            studentstblmdl.addRow(row);
        }
    }
    
    private void renderGradeRows(List<grades> list) {
        gradestblmodel.setRowCount(0);
        for (grades g : list) {
            double score = g.getGradeValue();
            String displayScore = (score > 0) ? String.valueOf(score) : "";
            Object[] row = {
                g.getCourseID(),
                displayScore
            };
            gradestblmodel.addRow(row);
        }
    }
    
    private Comparator<Object[]> getStudentListComparator(int colIndex) {
        return (a, b) -> {
            switch (colIndex) {
                case 0:
                    return Integer.compare((int) a[0], (int) b[0]);
                case 1:
                    return safeText(String.valueOf(a[1])).compareToIgnoreCase(safeText(String.valueOf(b[1])));
                default:
                    return 0;
            }
        };
    }
    
    private Comparator<grades> getGradeComparator(int colIndex) {
        return (a, b) -> {
            switch (colIndex) {
                case 0:
                    return safeText(a.getCourseID()).compareToIgnoreCase(safeText(b.getCourseID()));
                case 1:
                    return Double.compare(a.getGradeValue(), b.getGradeValue());
                default:
                    return 0;
            }
        };
    }
    
    private void populatecmbbox() {
        schoolData.loadSections();
        sectionsfilter.removeAllItems();
        for (sections ids : schoolData.sections) {
            sectionsfilter.addItem(ids.getSectionID());
        }
        sectionsfilter.setSelectedIndex(-1);
    }
    
    private void loadStudentTable(String sectionID) {
        schoolData.loadStudents();
        if (schoolData.students == null) {
            renderStudentListRows(Collections.emptyList());
            return;
        }
        laststudsortcol = 0;
        studsortasc = true;
        updateStudSortLabel();
        if (studsortcmb != null && studsortcmb.getItemCount() > 0) {
            studsortcmb.setSelectedIndex(0);
        }
        List<Object[]> rows = new ArrayList<>();
        for (students s : schoolData.students) {
            if (sectionID.equals(s.getSectionID())) {
                int studentID = s.getStudentID();
                String studentName = s.getstudentLastName() + ", " + s.getstudentFirstName() + " " + s.getstudentMiddleName();
                rows.add(new Object[]{studentID, studentName});
            }
        }
        schoolData.bubbleSort(rows, getStudentListComparator(0), true);
        renderStudentListRows(rows);
    }
    
    private void loadGradesTable(int studentID) {
        schoolData.loadGrades();
        ArrayList<grades> studentGrades = schoolData.findGradesByStudentId(studentID);
        if (studentGrades == null || studentGrades.isEmpty()) {
            renderGradeRows(Collections.emptyList());
            return;
        }
        lastgradesortcol = 0;
        gradesortasc = true;
        updateGradeSortLabel();
        if (gradesortcmb != null && gradesortcmb.getItemCount() > 0) {
            gradesortcmb.setSelectedIndex(0);
        }
        List<grades> defaultSorted = new ArrayList<>(studentGrades);
        schoolData.bubbleSort(defaultSorted, getGradeComparator(0), true);
        renderGradeRows(defaultSorted);
    }
    
    private void sortStudentListTable() {
        if (studsortcmb == null || studentstblmdl.getRowCount() == 0) {
            return;
        }
        int colIndex = studsortcmb.getSelectedIndex();
        if (colIndex < 0) {
            return;
        }
        if (colIndex == laststudsortcol) {
            studsortasc = !studsortasc;
        } else {
            studsortasc = true;
            laststudsortcol = colIndex;
        }
        updateStudSortLabel();
        List<Object[]> rows = new ArrayList<>();
        for (int i = 0; i < studentstblmdl.getRowCount(); i++) {
            rows.add(new Object[]{
                Integer.parseInt(String.valueOf(studentstblmdl.getValueAt(i, 0))),
                String.valueOf(studentstblmdl.getValueAt(i, 1))
            });
        }
        Comparator<Object[]> comparator = getStudentListComparator(colIndex);
        schoolData.bubbleSort(rows, comparator, studsortasc);
        renderStudentListRows(rows);
    }
    
    private void sortGradesTable() {
        int selectedRow = studenttbl.getSelectedRow();
        if (gradesortcmb == null || selectedRow == -1) {
            return;
        }
        int colIndex = gradesortcmb.getSelectedIndex();
        if (colIndex < 0) {
            return;
        }
        if (colIndex == lastgradesortcol) {
            gradesortasc = !gradesortasc;
        } else {
            gradesortasc = true;
            lastgradesortcol = colIndex;
        }
        updateGradeSortLabel();
        int studentID = Integer.parseInt(String.valueOf(studentstblmdl.getValueAt(selectedRow, 0)));
        List<grades> sortedList = new ArrayList<>(schoolData.findGradesByStudentId(studentID));
        Comparator<grades> comparator = getGradeComparator(colIndex);
        schoolData.bubbleSort(sortedList, comparator, gradesortasc);
        renderGradeRows(sortedList);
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
        gradestblmodel.setRowCount(0);
        if (found != null) {
            String fullName = found.getstudentLastName() + ", " + found.getstudentFirstName() + " " + found.getstudentMiddleName();
            renderStudentListRows(Collections.singletonList(new Object[]{found.getStudentID(), fullName}));
            studenttbl.setRowSelectionInterval(0, 0);
            loadGradesTable(found.getStudentID());
        } else {
            renderStudentListRows(Collections.emptyList());
            JOptionPane.showMessageDialog(this, "No student found with Student ID: " + targetId, "Not Found", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void searchGradeByCourseId() {
        int selectedRow = studenttbl.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first.", "No Student Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String courseQuery = gradetxtfield.getText().trim();
        int studentID = Integer.parseInt(String.valueOf(studentstblmdl.getValueAt(selectedRow, 0)));
        if (courseQuery.isEmpty()) {
            loadGradesTable(studentID);
            return;
        }
        schoolData.loadGrades();
        grades match = schoolData.findGradeByStudentAndCourse(studentID, courseQuery);
        if (match != null) {
            renderGradeRows(Collections.singletonList(match));
        } else {
            renderGradeRows(Collections.emptyList());
            JOptionPane.showMessageDialog(this,"No grade found for Course ID \"" + courseQuery + "\" for Student ID " + studentID + ".","Not Found",JOptionPane.INFORMATION_MESSAGE
            );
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
                if(gradestblmodel.getRowCount() ==0){
                    JOptionPane.showMessageDialog(this, "This student is not enrolled to any course", "Error", JOptionPane.ERROR_MESSAGE);
                }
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
            if(studentstblmdl.getRowCount() != 0){
             sortStudentListTable();   
            }else{
                JOptionPane.showMessageDialog(this, "There's nothing to sort", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } else if (e.getSource() == gradesortbtn) {
            if(gradestblmodel.getRowCount() !=0){
                sortGradesTable();
            }else{
                JOptionPane.showMessageDialog(this, "There's nothing to sort", "Error", JOptionPane.ERROR_MESSAGE);
            }
               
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
            
        }else if(e.getSource() == printbtn){
            int studentselected = studenttbl.getSelectedRow();
            if(studentselected != -1){
                if(gradestblmodel.getRowCount() != 0){
                    String studentID = String.valueOf(studentstblmdl.getValueAt(studentselected, 0));
                    String studentName = (String) studenttbl.getValueAt(studentselected, 1);
                    try {
                        MessageFormat header = new MessageFormat("Grades - " + studentName + " (ID: " + studentID + ")");
                        MessageFormat footer = new MessageFormat("Page {0}");
                        boolean complete = gradestbl.print(JTable.PrintMode.FIT_WIDTH, header, footer);

                        if (complete) {
                            JOptionPane.showMessageDialog(this, "Grades sent to printer.", "Print Complete", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(this, "Printing was canceled.", "Canceled", JOptionPane.INFORMATION_MESSAGE);
                        }
                    } catch (java.awt.print.PrinterException ex) {
                        JOptionPane.showMessageDialog(this, "Unable to print grades: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
                    }
                }else{
                    JOptionPane.showMessageDialog(this, "No grades available to print.", "Nothing to Print", JOptionPane.INFORMATION_MESSAGE);
                }     
            }else{
                JOptionPane.showMessageDialog(this, "Please Select A student First", "No Selected Student", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}