
package com.mycompany.schoolmanagementsystem;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class manageCourse extends JFrame implements ActionListener{
    private JButton addbtn,delbtn,upbtn,homebtn,enrollbtn,removebtn,enrollbtn1,removebtn1;
    private JLabel title,title1,title2,courseIDtitle,coursenametitle,courseselectedtitle,sectionstitle,enrolledstudentstitle;
    private DefaultTableModel coursetblmdl,sectiontblmdl,studenttblmdl;
    private static final String[] coursetblcon = {"Course ID", "Course Name"}; 
    private static final String[] sectiontblcon = {"Section ID", "Enrolled"};
    private static final String[] studenttblcon = {"Student ID", "Name", "Status"};
    private JTable coursetbl,sectiontbl,studenttbl;
    private JScrollPane coursesp,sectionsp,studentsp;
    private JTabbedPane tp;
    private JPanel catalogPanel, enrollmentPanel;
    private JTextField courseIDtf,coursenametf;
    private JComboBox<String> coursecmb;
    
    private void populateCourseCmb(){
        schoolData.loadSections();
        coursecmb.removeAllItems();
        
        for(courses ids: schoolData.courses){
            coursecmb.addItem(ids.getCourseID() + " - " + ids.getCourseName());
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
        title2.setBounds(525, 75, 100, 50);
        courseIDtitle = new JLabel("Course ID:");
        courseIDtitle.setBounds(530,125,100,25);
        courseIDtf = new JTextField();
        courseIDtf.setBounds(600, 125, 350, 25);
        coursenametitle = new JLabel("Course Name:");
        coursenametitle.setBounds(530, 160, 100, 25);
        coursenametf = new JTextField();
        coursenametf.setBounds(625, 160, 325, 25);
        
        addbtn = new JButton("Create Course");
        addbtn.setBounds(530, 200, 150, 50);
        upbtn = new JButton("Update");
        upbtn.setBounds(690, 200, 100, 50);
        delbtn = new JButton("Delete");
        delbtn.setBounds(800, 200, 100, 50);
        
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
        catalogPanel.add(delbtn);
        
        //enrollment
        courseselectedtitle = new JLabel("Course Selected:");
        courseselectedtitle.setBounds(10, 10, 125, 25);
        coursecmb = new JComboBox<>();
        populateCourseCmb();
        coursecmb.setBounds(145, 10, 350, 25);
        coursecmb.setSelectedIndex(-1);
        sectionstitle = new JLabel("Sections:");
        sectionstitle.setBounds(10, 50, 75, 25);
        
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
        enrolledstudentstitle.setBounds(525, 50, 200, 25);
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
        
        enrollbtn = new JButton("Enroll Student");
        enrollbtn.setBounds(140, 425, 150, 50);
        removebtn = new JButton("Remove Student");
        removebtn.setBounds(340, 425, 150, 50);
        enrollbtn1 = new JButton("Enroll Section");
        enrollbtn1.setBounds(540, 425, 150, 50);
        removebtn1 = new JButton("Remove Section");
        removebtn1.setBounds(740, 425, 150, 50);
        
        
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
        tp = new JTabbedPane();
        tp.setBounds(10, 100, 1045, 550);
        tp.addTab("Catalog", catalogPanel);
        tp.addTab("Enrollment", enrollmentPanel);
        add(tp);
        
      homebtn.addActionListener(this);
    }
        

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == homebtn){
            homeMenu sMS = new homeMenu();
            sMS.setVisible(true);
            this.dispose();
        }
    }
}