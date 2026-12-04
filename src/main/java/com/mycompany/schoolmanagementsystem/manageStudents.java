package com.mycompany.schoolmanagementsystem;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.*;

public class manageStudents extends JFrame implements ActionListener {

 
    private JButton btnSearch, btnAdd, btnEdit, btnDelete, btnBack, btnClear;
    private JLabel lblTitle, lblSearch, lblSortOrder;
    private JTextField txtSearch;
    private DefaultTableModel tblmdlstudents;
    private static final String[] tblcolstudents = {"Student ID", "Last Name","First Name","Middle Name", "Section"};
    private JTable tblStudents;
    private JScrollPane scrollPane;
    public static manageStudents instance;
    private JComboBox<String> cmbSort;
    private JButton btnSort;
    private boolean sortAscending = true;
    private int lastSortedColumn = -1;
    
    private void updateSortOrderLabel() {
        if (lblSortOrder != null) {
            lblSortOrder.setText(sortAscending ? "Order: ASC" : "Order: DESC");
        }
    }
    
    private String safeText(String val) {
        return val == null ? "" : val.trim();
    }
    
    private void renderStudentRows(List<students> list) {
        tblmdlstudents.setRowCount(0);
        for (students s : list) {
            Object[] row = {
                s.getStudentID(),
                s.getstudentLastName(),
                s.getstudentFirstName(),
                s.getstudentMiddleName(),
                s.getSectionID()
            };
            tblmdlstudents.addRow(row);
        }
    }
    
    private Comparator<students> getStudentComparator(int colIndex) {
        return (a, b) -> {
            switch (colIndex) {
                case 0:
                    return Integer.compare(a.getStudentID(), b.getStudentID());
                case 1:
                    return safeText(a.getstudentLastName()).compareToIgnoreCase(safeText(b.getstudentLastName()));
                case 2:
                    return safeText(a.getstudentFirstName()).compareToIgnoreCase(safeText(b.getstudentFirstName()));
                case 3:
                    return safeText(a.getstudentMiddleName()).compareToIgnoreCase(safeText(b.getstudentMiddleName()));
                case 4:
                    return safeText(a.getSectionID()).compareToIgnoreCase(safeText(b.getSectionID()));
                default:
                    return 0;
            }
        };
    }
        
    public void tableLoadStudents(){
        schoolData.loadStudents();
        if(schoolData.students == null){
            renderStudentRows(Collections.emptyList());
            return;
        }
        lastSortedColumn =0;
        sortAscending = true;
        updateSortOrderLabel();
        if(cmbSort != null && cmbSort.getItemCount() > 0){
        cmbSort.setSelectedIndex(0);
        }
        List<students> defaultSorted = new ArrayList<>(schoolData.students);
        schoolData.bubbleSort(defaultSorted, getStudentComparator(0), true);
        renderStudentRows(defaultSorted);
    }
    
    private void sortStudents() {
        if (cmbSort == null || schoolData.students == null || schoolData.students.isEmpty()) {
            return;
        }
        int colIndex = cmbSort.getSelectedIndex();
        if (colIndex < 0) {
            return;
        }
        if (colIndex == lastSortedColumn) {
            sortAscending = !sortAscending;
        } else {
            sortAscending = true;
            lastSortedColumn = colIndex;
        }
        updateSortOrderLabel();
        List<students> sortedList = new ArrayList<>(schoolData.students);
        Comparator<students> comparator = getStudentComparator(colIndex);
        schoolData.bubbleSort(sortedList, comparator, sortAscending);
        renderStudentRows(sortedList);
    }
    
    manageStudents(){
        
        setTitle("School Management System");
        setSize(1080, 720);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        instance = this;
        
        // Back Button
        btnBack = new JButton("<- Back To Home");
        btnBack.setBounds(10, 20, 150, 50);
        add(btnBack);

        // Title
        lblTitle = new JLabel("Student Management");
        lblTitle.setFont(new java.awt.Font("Arial", 1, 18));
        lblTitle.setBounds(450, 40, 400, 40);
        add(lblTitle);

        // Search Label
        lblSearch = new JLabel("Search StudentID:");
        lblSearch.setFont(new java.awt.Font("Arial", 1, 13));
        lblSearch.setBounds(125, 100, 150, 30);
        add(lblSearch);

        // Search TextField
        txtSearch = new JTextField();
        txtSearch.setBounds(235, 100, 300, 30);
        add(txtSearch);
        
        // Search Button
        btnSearch = new JButton("Search");
        btnSearch.setBounds(535, 100, 75, 30);
        add(btnSearch);
        
        btnClear = new JButton("Clear");
        btnClear.setBounds(615, 100, 75, 30);
        add(btnClear);
    
        
        cmbSort = new JComboBox<>(tblcolstudents);
        cmbSort.setBounds(700, 100, 110, 30);
        add(cmbSort);
        
        btnSort = new JButton("Sort");
        btnSort.setBounds(820, 100, 75, 30);
        add(btnSort);
        lblSortOrder = new JLabel("Order: ASC");
        lblSortOrder.setBounds(900, 100, 110, 30);
        add(lblSortOrder);
        
        // Table
        tblmdlstudents = new DefaultTableModel(tblcolstudents, 0){
        @Override
            public boolean isCellEditable(int row, int column) {
            return false;
            }
        };
        tblStudents = new JTable(tblmdlstudents);
        tblStudents.setFillsViewportHeight(true);
        tblStudents.getTableHeader().setReorderingAllowed(false);
        tblStudents.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scrollPane = new JScrollPane(tblStudents);
        scrollPane.setBounds(100, 150, 880, 300);
        add(scrollPane);
        tableLoadStudents();
        
        // Bottom Buttons
        btnAdd = new JButton("Add Student");
        btnAdd.setBounds(300, 500, 130, 50);
        add(btnAdd);

        btnEdit = new JButton("Edit Student");
        btnEdit.setBounds(460, 500, 130, 50);
        add(btnEdit);

        btnDelete = new JButton("Delete Student");
        btnDelete.setBounds(620, 500, 130, 50);
        add(btnDelete);
        
        btnBack.addActionListener(this);
        btnAdd.addActionListener(this);
        btnEdit.addActionListener(this);
        btnDelete.addActionListener(this);
        btnSearch.addActionListener(this);
        btnSort.addActionListener(this);
        btnClear.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == btnBack){
            homeMenu sMS = new homeMenu();
            sMS.setVisible(true);
            this.dispose();
            
        }else if (e.getSource() == btnAdd){
            fillOut fomenu = new fillOut();
            fomenu.setVisible(true);
            
        }else if (e.getSource() == btnEdit){
            int rowSelected = tblStudents.getSelectedRow();
            if(rowSelected != -1){
                int studID = Integer.parseInt(tblmdlstudents.getValueAt(rowSelected, 0).toString());
                
                students selectedStudent = null;
                for (students s : schoolData.students) {
                    if (s.getStudentID() == studID) {
                        selectedStudent = s;
                        break;
                    }
                }
                if (selectedStudent != null) {
                    fillOut fomenu = new fillOut(selectedStudent);
                    fomenu.setVisible(true);
                }
            }else{
                JOptionPane.showMessageDialog(this, "Please Select A student first", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        }else if(e.getSource() == btnDelete){
            int rowSelected = tblStudents.getSelectedRow();
            if(rowSelected != -1){
                int studID = Integer.parseInt(tblmdlstudents.getValueAt(rowSelected, 0).toString());
                
                students selectedStudent = null;
                for (students s : schoolData.students) {
                    if (s.getStudentID() == studID) {
                        selectedStudent = s;
                        break;
                    }
                }
                if (selectedStudent != null) {
                    int choice = JOptionPane.showConfirmDialog(this, "Are you sure To delete this student?", "Confirmation", JOptionPane.YES_NO_OPTION);
                    
                    if(choice == JOptionPane.YES_OPTION){
                        schoolData.deleteStudentToDatabase(studID);
                        JOptionPane.showMessageDialog(this, "Successfully deleted student " + studID , "INFO", JOptionPane.INFORMATION_MESSAGE);
                        tableLoadStudents();
                    }
                }
            }else{
                JOptionPane.showMessageDialog(this, "Please Select A student first", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        }else if(e.getSource() == btnSort){
            if(tblmdlstudents.getRowCount() != 0){
                sortStudents();
            }else{
                JOptionPane.showMessageDialog(this, "No students to sort", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        
        }else if(e.getSource() == btnSearch){
            String text = txtSearch.getText().trim();
            if(!text.isEmpty()){
                int targetID;
                try{
                    targetID = Integer.parseInt(text);          
                }catch(NumberFormatException ex){
                    JOptionPane.showMessageDialog(this, "Please Enter a Valid Student ID number", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                students match = schoolData.searchStudentsById(targetID);
                if(match != null){
                    renderStudentRows(Collections.singletonList(match));
                }else{
                    renderStudentRows(Collections.emptyList());
                    JOptionPane.showMessageDialog(this, "No Student Found", "Not Found", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }else if(e.getSource() == btnClear){
            txtSearch.setText("");
            tableLoadStudents();
            
        }
    }
 
}

