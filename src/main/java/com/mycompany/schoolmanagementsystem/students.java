package com.mycompany.schoolmanagementsystem;
public class students {
    private int studentID;
    private String studentfname;
    private String studentlname;
    private String studentmname;
    private String sectionID;
    
    public students(int studentID, String studentfname, String studentlname, String studentmname, String sectionID){
        this.studentID = studentID;
        this.studentfname = studentfname;
        this.studentlname = studentlname;
        this.studentmname = studentmname;
        this.sectionID = sectionID;
    }
    
    //Getters
    public int getStudentID(){
        return studentID;     
    }
    public String getstudentFirstName(){
        return studentfname;     
    }
    public String getstudentLastName(){
        return studentlname;     
    }
    public String getstudentMiddleName(){
        return studentmname;     
    }
    public String getSectionID(){
        return sectionID;     
    }
    //Setters
    public void setStudentID(int studentID){
        this.studentID = studentID;
    }
    public void setStudentFirstName(String studentFirstName){
        this.studentfname = studentFirstName;
    }
    public void setStudentLastName(String studentLastName){
        this.studentlname = studentLastName;
    }
    public void setStudentMiddleName(String studentMiddleName){
        this.studentmname = studentMiddleName;
    }
}
