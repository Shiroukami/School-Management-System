
package com.mycompany.schoolmanagementsystem;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class fillOut extends JFrame implements ActionListener{
    private JButton addbtn, backbtn;
    private JLabel fnametitle,mnametitle,lnametitle,sectiontitle, examplename;
    private JTextField fnametf,mnametf,lnametf;
    private JComboBox<String> sectionlist;
    private boolean editMode = false;
    private int editingStudentId = -1;
    
    private void populatecmbbox(){
        schoolData.loadSections();
        sectionlist.removeAllItems();
        
        for(sections ids: schoolData.sections){
            sectionlist.addItem(ids.getSectionID());
        }
    }
    fillOut(){
        setTitle("Add student");
        setSize(500, 375);
        setLayout(null);
        setLocationRelativeTo(null);
        
        backbtn = new JButton("<- Back");
        backbtn.setBounds(10, 10, 100, 25);
        add(backbtn);

        fnametitle = new JLabel("First Name: ");
        fnametitle.setBounds(10, 60, 75, 50);
        add(fnametitle);
        
        fnametf = new JTextField();
        fnametf.setBounds(85, 60, 375, 50);
        add(fnametf);
        
        mnametitle = new JLabel("Middle Name: ");
        mnametitle.setBounds(10, 130, 100, 50);
        add(mnametitle);
        
        mnametf = new JTextField();
        mnametf.setBounds(110, 130, 350, 50);
        add(mnametf);
        
        lnametitle = new JLabel("Last Name: ");
        lnametitle.setBounds(10, 200, 75, 50);
        add(lnametitle);
        
        lnametf = new JTextField();
        lnametf.setBounds(85, 200, 375, 50);
        add(lnametf);
        
        sectiontitle = new JLabel("Section:");
        sectiontitle.setBounds(10, 270, 75, 50);
        add(sectiontitle);
        
        sectionlist = new JComboBox<>();
        populatecmbbox();
        sectionlist.setBounds(85, 270, 250, 50);
        sectionlist.setSelectedIndex(-1);
        add(sectionlist);
        
        addbtn = new JButton("Add");
        addbtn.setBounds(345, 270, 75, 50);
        add(addbtn);
        
        addbtn.addActionListener(this);
        backbtn.addActionListener(this);
    }
    
    fillOut(students studentToEdit){
        this();
        this.editMode = true;
        this.editingStudentId = studentToEdit.getStudentID();
        
        setTitle("Edit student");
        addbtn.setText("Save");

        fnametf.setText(studentToEdit.getstudentFirstName());
        mnametf.setText(studentToEdit.getstudentMiddleName());
        lnametf.setText(studentToEdit.getstudentLastName());
        sectionlist.setSelectedItem(studentToEdit.getSectionID());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == addbtn){
            String slname = lnametf.getText();
            String sfname = fnametf.getText();
            String smname = mnametf.getText();
            int sectionIndexSelected = sectionlist.getSelectedIndex();
            if(!slname.isEmpty() &&
                    !sfname.isEmpty() &&
                    !smname.isEmpty() &&
                    sectionIndexSelected != -1){
                String secID = (String) sectionlist.getSelectedItem();
                if(editMode){
                    schoolData.updateStudentToDatabase(editingStudentId, slname, sfname, smname,secID);
                    JOptionPane.showMessageDialog(this,"Succesfully edited student " + editingStudentId  , "INFO", JOptionPane.INFORMATION_MESSAGE);
                    this.dispose();
                    studentsystem.instance.tableLoadStudents();
                }else{
                   schoolData.addStudentToDatabase(slname, sfname, smname, secID);
                    JOptionPane.showMessageDialog(this,slname +", "+ sfname + ""+smname+". is Successfully enrolled to "+ secID   , "INFO", JOptionPane.INFORMATION_MESSAGE);
                    this.dispose();
                    studentsystem.instance.tableLoadStudents(); 
                }
             
            }else{
                JOptionPane.showMessageDialog(this,"Please Enter Student Name & Select A Section" , "Error", JOptionPane.ERROR_MESSAGE);
            }
        }else if(e.getSource() == backbtn){
            this.dispose();
        }
    }
}
