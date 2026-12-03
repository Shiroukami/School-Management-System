
package com.mycompany.schoolmanagementsystem;

public class attendance {
    private int studentID,attendanceID;
    private String sectionID,attendanceDate,status;
    
    public attendance(int attendanceID, int studentID, String sectionID, String attendanceDate, String status){
        this.attendanceID = attendanceID;
        this.studentID = studentID;
        this.sectionID = sectionID;
        this.attendanceDate = attendanceDate;
        this.status = status;
    }
    //Getters
    public int getAttendanceID(){
        return attendanceID;
    }
    public int getStudentID(){
        return studentID;
    }
    public String getSectionID(){
        return sectionID;
    }
    public String getAttendanceDate(){
        return attendanceDate;
    }
    public String getStatus(){
        return status;
    }
    //Setters
    public void setAttendanceID(int attendanceID){
        this.attendanceID = attendanceID;
    }
    public void setStudentID(int studentID){
        this.studentID = studentID;
    }
    public void setSectionID(String sectionID){
        this.sectionID = sectionID;
    }
    public void setAttendanceDate(String attendanceDate){
        this.attendanceDate = attendanceDate;
    }
    public void setStatus(String status){
        this.status = status;
    }
}
