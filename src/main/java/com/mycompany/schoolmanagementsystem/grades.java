
package com.mycompany.schoolmanagementsystem;
public class grades {
    private int gradeID;
    private String studentID;
    private String courseID;
    private double gradeValue;
    
    public grades(int gradeID, String studentID, String courseID, double gradeValue){
        this.gradeID = gradeID;
        this.studentID = studentID;
        this.courseID = courseID;
        this.gradeValue = gradeValue;
    }
    //Getters
    public int getGradeID(){
        return gradeID;
    }
    public String getStudentID(){
        return studentID;
    }
    public String getCourseID(){
        return courseID;
    }
    public double getGradeValue(){
        return gradeValue;
    }
    //Setters
    public void setGradeID(int gradeID){
        this.gradeID = gradeID;
    }
    public void setStudentID(String studentID){
        this.studentID = studentID;
    }
    public void setCourseID(String courseID){
        this.courseID = courseID;
    }
    public void setGradeValue(double gradeValue){
        this.gradeValue = gradeValue;
    }
}
