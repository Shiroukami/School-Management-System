package com.mycompany.schoolmanagementsystem;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class studentsystem extends JFrame implements ActionListener {

 
    private JButton btnSearch, btnAdd, btnEdit, btnDelete, btnBack;
    private JLabel lblTitle, lblSearch;
    private JTextField txtSearch;
    private DefaultTableModel tblmdlstudents;
    private static final String[] tblcolstudents = {"Student ID", "Last Name","First Name","Middle Name", "Section"};
    private JTable tblStudents;
    private JScrollPane scrollPane;
    public static studentsystem instance;

    public void tableLoadStudents(){
        schoolData.loadStudents();
        tblmdlstudents.setRowCount(0);
        
        for(students s: schoolData.students){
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
    studentsystem(){
        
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
        lblSearch = new JLabel("Search:");
        lblSearch.setFont(new java.awt.Font("Arial", 1, 18));
        lblSearch.setBounds(300, 100, 75, 30);
        add(lblSearch);

        // Search TextField
        txtSearch = new JTextField();
        txtSearch.setBounds(375, 100, 325, 30);
        add(txtSearch);
        
        // Search Button
        btnSearch = new JButton("Search");
        btnSearch.setBounds(725, 100, 75, 30);
        add(btnSearch);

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
                    boolean confirm = (choice == JOptionPane.YES_NO_OPTION);
                    if(confirm){
                        schoolData.deleteStudentToDatabase(studID);
                        JOptionPane.showMessageDialog(this, "Successfully deleted student " + studID , "INFO", JOptionPane.INFORMATION_MESSAGE);
                        tableLoadStudents();
                    }
                }
            }else{
                JOptionPane.showMessageDialog(this, "Please Select A student first", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
 
}

