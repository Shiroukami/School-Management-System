
package com.mycompany.schoolmanagementsystem;
public class grades {
    private int studentID;
    private String courseID;
    private double gradeValue;
    
    public grades( int studentID, String courseID, double gradeValue){
        
        this.studentID = studentID;
        this.courseID = courseID;
        this.gradeValue = gradeValue;
    }
    //Getters  
    public int getStudentID(){
        return studentID;
    }
    public String getCourseID(){
        return courseID;
    }
    public double getGradeValue(){
        return gradeValue;
    }
    //Setters
    public void setStudentID(int studentID){
        this.studentID = studentID;
    }
    public void setCourseID(String courseID){
        this.courseID = courseID;
    }
    public void setGradeValue(double gradeValue){
        this.gradeValue = gradeValue;
    }
}
