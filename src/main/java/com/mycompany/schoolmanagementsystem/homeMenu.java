package com.mycompany.schoolmanagementsystem;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class homeMenu extends JFrame implements ActionListener{
    // Variables
    private JLabel title, studcnt, coursecnt, subtitle;
    private JButton manageStud, manageCourse, manageGrades, genReport,addSections;
    
    public void refreshCounts() {
        schoolData.loadStudents();
        schoolData.loadSections();

        int studentCount = schoolData.students == null ? 0 : schoolData.students.size();
        int sectionCount = schoolData.sections == null ? 0 : schoolData.sections.size();

        studcnt.setText("Total Students: " + studentCount);
        coursecnt.setText("Sections: " + sectionCount);
    }
    
    homeMenu(){
        
        //Window settings
        setTitle("School Management System");
        setSize(1080, 720);// 720p
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);//center
        setResizable(false);//No more fullscreen

        addWindowFocusListener(new java.awt.event.WindowFocusListener() {
            @Override
            public void windowGainedFocus(java.awt.event.WindowEvent e) {
                refreshCounts();
            }

            @Override
            public void windowLostFocus(java.awt.event.WindowEvent e) {
            }
        });
        
        //Title
        title = new JLabel("School Management Sytem");
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setHorizontalAlignment(JLabel.CENTER);
        title.setBounds(190, 40, 700, 60);
        add(title);
        
        //Counters
        studcnt = new JLabel("Total Students: 0");
        studcnt.setFont(new Font("Arial", Font.BOLD, 16));
        studcnt.setBounds(210, 145, 240, 30);
        add(studcnt);
        
        coursecnt = new JLabel("Sections: ");
        coursecnt.setFont(new Font("Arial", Font.BOLD, 18));
        coursecnt.setBounds(560, 145, 240, 30);
        add(coursecnt);
        
        refreshCounts();
        
        //Buttons
        subtitle = new JLabel("Quick Actions: ");
        subtitle.setFont(new Font("Arial", Font.BOLD, 18));
        subtitle.setBounds(30, 200, 300, 100);
        add(subtitle);
        
        manageStud = new JButton("Manage Students");      
        manageStud.setBounds(175, 275, 300, 75);
        manageStud.setFont(new Font("Arial", Font.BOLD, 18));
        add(manageStud);
        
        manageCourse = new JButton("Manage Courses");      
        manageCourse.setBounds(535, 275, 300, 75);
        manageCourse.setFont(new Font("Arial", Font.BOLD, 18));
        add(manageCourse);
        
        manageGrades = new JButton("Manage Grades");      
        manageGrades.setBounds(175, 375, 300, 75);
        manageGrades.setFont(new Font("Arial", Font.BOLD, 18));
        add(manageGrades);
        
        genReport = new JButton("Generate Reports");      
        genReport.setBounds(535, 375, 300, 75);
        genReport.setFont(new Font("Arial", Font.BOLD, 18));
        add(genReport);
        
        addSections = new JButton("Manage Sections");
        addSections.setBounds(350, 475, 300, 75);
        addSections.setFont(new Font("Arial", Font.BOLD, 18));
        add(addSections);
        
        manageStud.addActionListener(this);
        manageCourse.addActionListener(this);
        manageGrades.addActionListener(this);
        genReport.addActionListener(this);
        addSections.addActionListener(this);
        
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == manageStud ){
            manageStudents window = new manageStudents();
            window.setVisible(true);
            this.dispose();
            
        }else if(e.getSource() == manageCourse){
            manageCourse window = new manageCourse();
            window.setVisible(true);
            this.dispose();
            
        }else if(e.getSource() == manageGrades){
            manageGrades window = new manageGrades();
            window.setVisible(true);
            this.dispose();
            
        }else if(e.getSource() == genReport){
            manageReports window= new manageReports();
            window.setVisible(true);
            this.dispose();
            
        }else if(e.getSource() == addSections){
            manageSections sectionManage = new manageSections();
            sectionManage.setVisible(true);
            
        }
    }
}