
package com.mycompany.schoolmanagementsystem;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

public class manageSections extends JFrame implements ActionListener {
    private JButton btnBack, btnAdd, btnEdit, btnDelete,btnAttendance;
    private JLabel lblTitle, lblSection, lblInfo;
    private JComboBox<String> cmbSections;

    private String getSelectedSectionID() {
        if (cmbSections.getSelectedIndex() == -1 || cmbSections.getSelectedItem() == null) {
            return null;
        }
        String item = cmbSections.getSelectedItem().toString().trim();
        int sepIndex = item.indexOf(" - ");
        return (sepIndex != -1) ? item.substring(0, sepIndex).trim() : item;
    }

    private sections findSectionByID(String sectionID) {
        if (sectionID == null || schoolData.sections == null) {
            return null;
        }
        for (sections sec : schoolData.sections) {
            if (sectionID.equalsIgnoreCase(sec.getSectionID())) {
                return sec;
            }
        }
        return null;
    }
    
    private void loadSectionsComboBox() {
        schoolData.loadSections();
        cmbSections.removeAllItems();

        if (schoolData.sections != null) {
            for (sections sec : schoolData.sections) {
                cmbSections.addItem(sec.getSectionID() + " - " + sec.getSectionName() + " (" + sec.getScheduleDays() + ")");
            }
        }

        if (cmbSections.getItemCount() > 0) {
            cmbSections.setSelectedIndex(0);
        } else {
            cmbSections.setSelectedIndex(-1);
        }
    }

    private void openSectionForm(sections sectionToEdit) {
        sectionFillOut form = (sectionToEdit == null)
                ? new sectionFillOut()
                : new sectionFillOut(sectionToEdit);

        form.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                loadSectionsComboBox();
            }
        });

        form.setVisible(true);
    }
    
    manageSections() {
        setTitle("Manage Sections");
        setSize(520, 320);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        btnBack = new JButton("<- Back");
        btnBack.setBounds(10, 10, 100, 25);
        add(btnBack);

        lblTitle = new JLabel("Manage Sections");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setBounds(180, 42, 200, 30);
        add(lblTitle);

        lblSection = new JLabel("Select Section:");
        lblSection.setBounds(40, 95, 110, 25);
        add(lblSection);

        cmbSections = new JComboBox<>();
        cmbSections.setBounds(150, 95, 315, 28);
        add(cmbSections);

        lblInfo = new JLabel("Choose a section to edit or delete, or click Add New.");
        lblInfo.setBounds(40, 130, 425, 25);
        add(lblInfo);

        btnAdd = new JButton("Add New");
        btnAdd.setBounds(25, 185, 100, 45);
        add(btnAdd);

        btnEdit = new JButton("Edit Selected");
        btnEdit.setBounds(130, 185, 110, 45);
        add(btnEdit);

        btnDelete = new JButton("Delete Selected");
        btnDelete.setBounds(245, 185, 125, 45);
        add(btnDelete);
        
        btnAttendance = new JButton("Attendance");
        btnAttendance.setBounds(375, 185, 100, 45);
        add(btnAttendance);

        loadSectionsComboBox();

        btnBack.addActionListener(this);
        btnAdd.addActionListener(this);
        btnEdit.addActionListener(this);
        btnDelete.addActionListener(this);
        btnAttendance.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
 
        if (e.getSource() == btnBack) {
            this.dispose();

        } else if (e.getSource() == btnAdd) {
            openSectionForm(null);

        } else if (e.getSource() == btnEdit) {
            String sectionID = getSelectedSectionID();
            if (sectionID != null) {
                schoolData.loadSections();
                sections selected = findSectionByID(sectionID);
                if (selected != null) {
                    openSectionForm(selected);
                } else {
                    JOptionPane.showMessageDialog(this, "Selected section was not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a section first.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == btnDelete) {
            String sectionID = getSelectedSectionID();
            if (sectionID != null) {
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to delete section " + sectionID + "?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    schoolData.deleteSectionToDatabase(sectionID);
                    JOptionPane.showMessageDialog(this, "Section deleted successfully!", "Info", JOptionPane.INFORMATION_MESSAGE);
                    loadSectionsComboBox();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a section first.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        }else if(e.getSource() == btnAttendance){
            String sectionID = getSelectedSectionID();
            if (sectionID != null) {
                schoolData.loadSections();
                sections selected = findSectionByID(sectionID);
                if (selected != null) {
                    manageAttendance mA = new manageAttendance(sectionID, sectionID, sectionID);
                    mA.setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Selected section was not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a section first.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
