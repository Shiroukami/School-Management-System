package com.mycompany.schoolmanagementsystem;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class manageGrades extends JFrame implements ActionListener {
    private JButton homebtn,searchbtn,clearbtn,editbtn,printbtn,viewbtn,viewbtn1;
    private DefaultTableModel gradestblmodel,studentstblmdl;
    private JScrollPane gradesp, studentsp;
    private JTable gradestbl, studenttbl;
    private static final String[] gradestblcol = {"Course ID", "Grades"};
    private static final String[] studenttblcol = {"Student ID", "Name"};
    private JTextField gradetxtfield,searchtxtfield;
    private JLabel title, sectionfiltertxt, gradeentry, coursename, studtitle, gradestitle,searchtitle;
    private JComboBox <String> sectionsfilter;
    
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
        schoolData.loadGrades();
        gradestblmodel.setRowCount(0);
        for(grades g : schoolData.grades){
            String courseID = null;
            double score = 0.0;
            String tempscore = " ";
            if(studentID == g.getStudentID()){
                courseID = g.getCourseID();
                score = g.getGradeValue();
                if(score > 0){
                    Object [] row = {
                        courseID,
                        score
                    };
                    gradestblmodel.addRow(row);
                }else{
                   Object [] row = {
                        courseID,
                        tempscore
                    };
                   gradestblmodel.addRow(row);
                }
            }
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
        studentsp.setBounds(10, 185, 540, 450);
        add(studentsp);
        
        gradestitle = new JLabel("Student Grades");
        gradestitle.setFont(new Font("Arial", Font.BOLD, 15));
        gradestitle.setBounds(600, 200, 125, 50);
        add(gradestitle);
        
        gradestblmodel= new DefaultTableModel(gradestblcol,0);
        gradestbl = new JTable(gradestblmodel);
        gradestbl.setFillsViewportHeight(true);
        gradesp = new JScrollPane(gradestbl);
        gradesp.setBounds(600, 250, 450, 300);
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
        
        homebtn.addActionListener(this);
        editbtn.addActionListener(this);
        clearbtn.addActionListener(this);
        printbtn.addActionListener(this);
        viewbtn1.addActionListener(this);
        viewbtn.addActionListener(this);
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
                JOptionPane.showMessageDialog(this, "Please select a Student firs", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
    }
}
