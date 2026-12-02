
package com.mycompany.schoolmanagementsystem;


import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class sectionFillOut extends JFrame implements ActionListener{
    private JButton addbtn, backbtn;
    private JLabel titlelbl, sectionIDlbl, programlbl, scheduleDayslbl;
    private JTextField sectionIDtf;
    private JComboBox<String> programcmb;
    private JCheckBox chkMon, chkTue, chkWed, chkThu, chkFri, chkSat, chkSun;

    private static final String[] PROGRAMS = {
        "Bachelor of Science in Psychology",
        "Bachelor of Secondary Education Major in English",
        "Bachelor of Secondary Education Major in Social Studies",
        "Bachelor of Elementary Education",
        "Bachelor of Science in Information Technology",
        "Bachelor of Science in Computer Engineering",
        "Bachelor of Science in Industrial Engineering",
        "Bachelor of Science in Business Administration Major in Human Resource Management",
        "Diploma in Computer Engineering Technology",
        "Diploma in Information Technology"
    };


    private boolean isEditMode = false;
    private String originalSectionID = null;

    private void setSelectedProgram(String programName) {
        if (programName == null || programName.trim().isEmpty()) {
            programcmb.setSelectedIndex(-1);
            return;
        }

        String trimmed = programName.trim();
        for (int i = 0; i < programcmb.getItemCount(); i++) {
            String item = programcmb.getItemAt(i);
            if (item.equalsIgnoreCase(trimmed)) {
                programcmb.setSelectedIndex(i);
                return;
            }
        }

        programcmb.addItem(trimmed);
        programcmb.setSelectedItem(trimmed);
    }

    private String getSelectedDays() {
        StringBuilder days = new StringBuilder();

        if (chkMon.isSelected()) {
            if (days.length() > 0) days.append(", ");
            days.append("Mon");
        }
        if (chkTue.isSelected()) {
            if (days.length() > 0) days.append(", ");
            days.append("Tue");
        }
        if (chkWed.isSelected()) {
            if (days.length() > 0) days.append(", ");
            days.append("Wed");
        }
        if (chkThu.isSelected()) {
            if (days.length() > 0) days.append(", ");
            days.append("Thu");
        }
        if (chkFri.isSelected()) {
            if (days.length() > 0) days.append(", ");
            days.append("Fri");
        }
        if (chkSat.isSelected()) {
            if (days.length() > 0) days.append(", ");
            days.append("Sat");
        }
        if (chkSun.isSelected()) {
            if (days.length() > 0) days.append(", ");
            days.append("Sun");
        }

        return days.toString();
    }

    private void clearDayCheckboxes() {
        chkMon.setSelected(false);
        chkTue.setSelected(false);
        chkWed.setSelected(false);
        chkThu.setSelected(false);
        chkFri.setSelected(false);
        chkSat.setSelected(false);
        chkSun.setSelected(false);
    }

    private void setSelectedDays(String scheduleDays) {
        clearDayCheckboxes();
        if (scheduleDays == null || scheduleDays.trim().isEmpty()) {
            return;
        }

        String upper = scheduleDays.toUpperCase();
        if (upper.contains("MON")) chkMon.setSelected(true);
        if (upper.contains("TUE")) chkTue.setSelected(true);
        if (upper.contains("WED")) chkWed.setSelected(true);
        if (upper.contains("THU")) chkThu.setSelected(true);
        if (upper.contains("FRI")) chkFri.setSelected(true);
        if (upper.contains("SAT")) chkSat.setSelected(true);
        if (upper.contains("SUN")) chkSun.setSelected(true);
    }
    
    sectionFillOut() {
        this(null);
    }


    sectionFillOut(sections sectionToEdit) {
      
        setTitle(sectionToEdit == null ? "Add Section" : "Edit Section");
        setSize(520, 375);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        backbtn = new JButton("<- Back");
        backbtn.setBounds(10, 10, 100, 25);
        add(backbtn);

        titlelbl = new JLabel(sectionToEdit == null ? "Section Details" : "Edit Section Details");
        titlelbl.setFont(new Font("Arial", Font.BOLD, 16));
        titlelbl.setBounds(185, 45, 220, 30);
        add(titlelbl);

        sectionIDlbl = new JLabel("Section ID:");
        sectionIDlbl.setBounds(35, 95, 110, 25);
        add(sectionIDlbl);

        sectionIDtf = new JTextField();
        sectionIDtf.setBounds(145, 95, 325, 25);
        add(sectionIDtf);

        programlbl = new JLabel("Program:");
        programlbl.setBounds(35, 135, 110, 25);
        add(programlbl);

        programcmb = new JComboBox<>(PROGRAMS);
        programcmb.setBounds(145, 135, 325, 25);
        programcmb.setSelectedIndex(-1);
        add(programcmb);

        scheduleDayslbl = new JLabel("Schedule Days:");
        scheduleDayslbl.setBounds(35, 175, 110, 25);
        add(scheduleDayslbl);

        chkMon = new JCheckBox("Mon");
        chkMon.setBounds(145, 175, 65, 25);
        add(chkMon);

        chkTue = new JCheckBox("Tue");
        chkTue.setBounds(215, 175, 65, 25);
        add(chkTue);

        chkWed = new JCheckBox("Wed");
        chkWed.setBounds(285, 175, 65, 25);
        add(chkWed);

        chkThu = new JCheckBox("Thu");
        chkThu.setBounds(355, 175, 65, 25);
        add(chkThu);

        chkFri = new JCheckBox("Fri");
        chkFri.setBounds(145, 205, 65, 25);
        add(chkFri);

        chkSat = new JCheckBox("Sat");
        chkSat.setBounds(215, 205, 65, 25);
        add(chkSat);

        chkSun = new JCheckBox("Sun");
        chkSun.setBounds(285, 205, 65, 25);
        add(chkSun);

        addbtn = new JButton(sectionToEdit == null ? "Add Section" : "Save Changes");
        addbtn.setBounds(175, 265, 160, 40);
        add(addbtn);

        if (sectionToEdit != null) {
            isEditMode = true;
            originalSectionID = sectionToEdit.getSectionID();
            sectionIDtf.setText(sectionToEdit.getSectionID());
            setSelectedProgram(sectionToEdit.getSectionName());
            setSelectedDays(sectionToEdit.getScheduleDays());
        }

        backbtn.addActionListener(this);
        addbtn.addActionListener(this);
    }

    

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backbtn) {
            this.dispose();

        } else if (e.getSource() == addbtn) {
            String sectionID = sectionIDtf.getText().trim();
            String sectionName = (programcmb.getSelectedItem() == null)
                    ? ""
                    : programcmb.getSelectedItem().toString().trim();
            String scheduleDays = getSelectedDays();

            if (!sectionID.isEmpty() && !sectionName.isEmpty() && !scheduleDays.isEmpty()) {
                schoolData.loadSections();
                boolean exists = false;

                if (!isEditMode) {
                    for (sections sec : schoolData.sections) {
                        if (sec.getSectionID().equalsIgnoreCase(sectionID)) {
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        schoolData.addSectionToDatabase(sectionID, sectionName, scheduleDays);
                        JOptionPane.showMessageDialog(this, "Section added successfully!", "Info", JOptionPane.INFORMATION_MESSAGE);
                        this.dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Section ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                    }

                } else {
                    for (sections sec : schoolData.sections) {
                        if (!sec.getSectionID().equalsIgnoreCase(originalSectionID)
                                && sec.getSectionID().equalsIgnoreCase(sectionID)) {
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        schoolData.updateSectionToDatabase(originalSectionID, sectionID, sectionName, scheduleDays);
                        JOptionPane.showMessageDialog(this, "Section updated successfully!", "Info", JOptionPane.INFORMATION_MESSAGE);
                        this.dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Section ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please Complete All Required Infos", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
