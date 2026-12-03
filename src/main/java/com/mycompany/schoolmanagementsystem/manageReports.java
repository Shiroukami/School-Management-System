
package com.mycompany.schoolmanagementsystem;


import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class manageReports extends JFrame implements ActionListener{
    private JButton homebtn,exportbtn,printbtn,genreport;
    private JLabel title,reporttext,preview;
    private JComboBox <String> reportcmb;
    private static final String[] tblcol = {"Metric / Category", "Count / Average", "Remarks"}, 
            tblcol1 = {"Student ID", "Student Name", "Section / Program", "Present", "Absent", "Attendance %"}, 
            tblcol2 = {"Course Code", "Course Title", "Students Graded", "Average Grade", "Remarks"};
    private DefaultTableModel modelAttendancePerf, modelDetailedAttendance, modelCourseGrades;
    private JScrollPane spAttendancePerf,spDetailedAttendance,spCourseGrades;
    private JPanel pnlAttendancePerf,pnlDetailedAttendance,pnlCourseGrades;
    private JTable tblAttendancePerf, tblDetailedAttendance, tblCourseGrades;
    private JTabbedPane tabReports;
    private static final String[] tablecol = {"Metric / Category", "Count / Average"};
    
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
        
        genreport = new JButton("Generate report");
        genreport.setBounds(880, 85, 165, 35);
        add(genreport);
        
        tabReports = new JTabbedPane();
        tabReports.setBounds(25, 130, 1020, 475);
        
        pnlAttendancePerf = new JPanel(null);
        modelAttendancePerf = new DefaultTableModel(tblcol, 0);
        tblAttendancePerf = new JTable(modelAttendancePerf);
        tblAttendancePerf.setFillsViewportHeight(true);
        spAttendancePerf = new JScrollPane(tblAttendancePerf);
        spAttendancePerf.setBounds(10, 10, 995, 420);
        pnlAttendancePerf.add(spAttendancePerf);
        
        pnlDetailedAttendance = new JPanel(null);
        modelDetailedAttendance = new DefaultTableModel(tblcol1, 0);
        tblDetailedAttendance = new JTable(modelDetailedAttendance);
        tblDetailedAttendance.setFillsViewportHeight(true);
        spDetailedAttendance = new JScrollPane(tblDetailedAttendance);
        spDetailedAttendance.setBounds(10, 10, 995, 420);
        pnlDetailedAttendance.add(spDetailedAttendance);
        
        pnlCourseGrades = new JPanel(null);
        modelCourseGrades = new DefaultTableModel(tblcol2, 0);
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
        
        homebtn.addActionListener(this);
        genreport.addActionListener(this);
        exportbtn.addActionListener(this);
        printbtn.addActionListener(this);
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
