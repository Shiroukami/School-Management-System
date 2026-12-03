
package com.mycompany.schoolmanagementsystem;

import java.sql.*;
import java.util.*;
import java.util.ArrayList;


public class schoolData {
    public static ArrayList<students> students =  new ArrayList<>();
    public static ArrayList<courses> courses = new ArrayList<>();
    public static ArrayList<sections> sections = new ArrayList<>();
    public static ArrayList<grades> grades = new ArrayList<>();
    

    //Students
    public static void loadStudents(){
        students.clear();
        String sql = "SELECT * FROM students";
        try (Connection kon = dbConnection.getConnections();
                Statement stmt = kon.createStatement();
                ResultSet rs = stmt.executeQuery(sql)){
            while (rs.next()){
                students.add(new students(rs.getInt("student_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("middle_name"), 
                        rs.getString("section_id")));
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
    }
    
    public static void addStudentToDatabase(String lastName,String firstName,String middleName, String sectionID){
        String sql = "INSERT INTO students (last_name,first_name,middle_name,section_id) VALUES (?,?,?,?)";
        
        try (Connection kon = dbConnection.getConnections();
                PreparedStatement pstmt = kon.prepareStatement(sql)){
            pstmt.setString(1, lastName);
            pstmt.setString(2, firstName);
            pstmt.setString(3, middleName);
            pstmt.setString(4, sectionID);
            pstmt.executeUpdate();
            System.out.println("Student added Successfully!");
            loadStudents();
        }catch (SQLException e){
            e.printStackTrace();
        }          
    }
    
    public static void updateStudentToDatabase(int studentId, String newLName, String newFName, String newMName,String newSecID) {
        String sql = "UPDATE students SET last_name = ?, first_name = ?, middle_name = ?, section_id = ? WHERE student_id = ?";
        
        try (Connection kon = dbConnection.getConnections();
             PreparedStatement pstmt = kon.prepareStatement(sql)) {

            pstmt.setString(1, newLName);
            pstmt.setString(2, newFName);
            pstmt.setString(3, newMName);
            pstmt.setString(4, newSecID);
            pstmt.setInt(5, studentId);
            pstmt.executeUpdate();
            System.out.println("Student successfully updated in the database!");
            loadStudents();
        }catch(SQLException e){
            System.out.println("Failed to update student.");
            e.printStackTrace();
        }
    }
    
    public static void deleteStudentToDatabase(int studentId){
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection kon = dbConnection.getConnections();
                PreparedStatement pstmt = kon.prepareStatement(sql)){
            
            pstmt.setInt(1, studentId);
            pstmt.executeUpdate();
            System.out.println("Student deleted Successfully from the Database");
            loadStudents();
        }catch(SQLException e){
            System.out.println("Failed to delete student from the database");
            e.printStackTrace();
        }
    }
    
    //Courses
    public static void loadCourses(){
        courses.clear();
        String sql = "SELECT * FROM courses";
        try (Connection kon = dbConnection.getConnections();
                Statement stmt = kon.createStatement();
                ResultSet rs = stmt.executeQuery(sql)){
            while (rs.next()){
                courses.add(new courses(rs.getString("course_id"), rs.getString("course_name")));
            }
            
        }catch(SQLException e){
                e.printStackTrace();
        } 
    }
    
    public static void addCourseToDatabase(String courseID, String coursename){
        String sql = "INSERT INTO courses (course_id, course_name) VALUES (?,?)";
        try(Connection kon = dbConnection.getConnections();
                PreparedStatement pstmt = kon.prepareStatement(sql)){
            pstmt.setString(1,courseID);
            pstmt.setString(2,coursename);
            pstmt.executeUpdate();
            System.out.println("Course added Successfully");
            loadCourses();
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    
    public static void updateCourseToDatabase(String courseID, String newCourseID, String newCourseName){
        String sql = "UPDATE courses SET course_id = ?, course_name = ? WHERE course_id = ?";
        
        try(Connection kon = dbConnection.getConnections();
             PreparedStatement pstmt = kon.prepareStatement(sql)){
            
            pstmt.setString(1, newCourseID);
            pstmt.setString(2, newCourseName);
            pstmt.setString(3, courseID);
            pstmt.executeUpdate();
            System.out.println("Course Successfully updated in the database!");
            loadCourses();
        }catch(SQLException e){
            System.out.println("Failed to update course.");
            e.printStackTrace();
        }
    }
    
    public static void deleteCourseToDatabase(String courseID){
        String sql = "DELETE FROM courses WHERE course_id = ?";
        try(Connection kon = dbConnection.getConnections();
                PreparedStatement pstmt = kon.prepareStatement(sql)){
            
            pstmt.setString(1, courseID);
            pstmt.executeUpdate();
            System.out.println("Course Deleted Successfully from the Database");
        }catch(SQLException e){
            System.out.println("Failed to delete course from the database");
            e.printStackTrace();
        }
    }
    
    //Sections
    public static void loadSections(){
        sections.clear();
        String sql = "SELECT * FROM sections";
        try (Connection kon = dbConnection.getConnections();
                Statement stmt = kon.createStatement();
                ResultSet rs = stmt.executeQuery(sql)){
            while(rs.next()){
                sections.add(new sections(rs.getString("section_id"), rs.getString("section_name"),
                        rs.getString("schedule_days")));
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    
    public static void addSectionToDatabase(String sectionID, String sectionName, String scheduleDays){
        String sql = "INSERT INTO sections (section_id, section_name, schedule_days) VALUES (?,?,?)";
        try(Connection kon = dbConnection.getConnections();
                PreparedStatement pstmt = kon.prepareStatement(sql)){
            pstmt.setString(1, sectionID);
            pstmt.setString(2, sectionName);
            pstmt.setString(3, scheduleDays);
            pstmt.executeUpdate();
            System.out.println("Section added Successfully");
            loadSections();
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    
    public static void updateSectionToDatabase(String sectionID, String newSectionID, String newSectionName, String newScheduleDays){
        String sql = "UPDATE sections SET section_id = ?, section_name = ?, schedule_days = ? WHERE section_id = ?";
        try(Connection kon = dbConnection.getConnections();
             PreparedStatement pstmt = kon.prepareStatement(sql)){
            
            pstmt.setString(1, newSectionID);
            pstmt.setString(2, newSectionName);
            pstmt.setString(3, newScheduleDays);
            pstmt.setString(4, sectionID);
            pstmt.executeUpdate();
            System.out.println("Section Successfull updated in the database!");
            loadSections();
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    
    public static void deleteSectionToDatabase(String sectionID){
        String sql = "DELETE FROM sections WHERE section_id = ?";
        try(Connection kon = dbConnection.getConnections();
                PreparedStatement pstmt = kon.prepareStatement(sql)){
            
            pstmt.setString(1, sectionID);
            pstmt.executeUpdate();
            System.out.println("Section Deleted Successfully from the Database");
        }catch(SQLException e){
            System.out.println("Failed to delete section from the database");
            e.printStackTrace();
        }
    }
   
    
    //Grades
    public static void loadGrades(){
        grades.clear();
        String sql = "SELECT * FROM grades";
        try(Connection kon = dbConnection.getConnections();
                Statement stmt = kon.createStatement();
                ResultSet rs = stmt.executeQuery(sql)){
            while(rs.next()){
                grades.add(new grades(rs.getInt("student_id"), rs.getString("course_id"), 
                        rs.getDouble("score")));
            }
            
        }catch(SQLException e){
            e.printStackTrace();
        }
        
    }
    
    public static void addGradesToDatabase(int studentID, String courseID, double score) {
        String sql = "INSERT IGNORE INTO grades (student_id, course_id, score) VALUES (?, ?, ?)";
        try (Connection kon = dbConnection.getConnections();
            PreparedStatement pstmt = kon.prepareStatement(sql)) {
            pstmt.setInt(1, studentID);
            pstmt.setString(2, courseID);
            pstmt.setDouble(3, score);
            pstmt.executeUpdate();
            System.out.println("Grade added Successfully");
            loadGrades();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    //overload addgrades
    public static void addGradesToDatabase(int studentID, String courseID) {
        addGradesToDatabase(studentID, courseID, -1.0);
    }
    
    public static void updateGradesToDatabase(double newGradeValue,int studentID, String courseID) {
        String sql = "UPDATE grades SET score = ? WHERE student_id = ? AND course_id = ?";
        try (Connection kon = dbConnection.getConnections();
             PreparedStatement pstmt = kon.prepareStatement(sql)) {
            pstmt.setDouble(1, newGradeValue);
            pstmt.setInt(2, studentID);
            pstmt.setString(3, courseID);
            pstmt.executeUpdate();
            System.out.println("Grade successfully updated!");
            loadGrades();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteGradeToDatabase(int studentID, String courseID) {
        String sql = "DELETE FROM grades WHERE student_id = ? AND course_id = ?";
        try (Connection kon = dbConnection.getConnections();
             PreparedStatement pstmt = kon.prepareStatement(sql)) {
            pstmt.setInt(1, studentID);
            pstmt.setString(2, courseID);
            pstmt.executeUpdate();
            System.out.println("Grade deleted successfully!");
            loadGrades();
        } catch (SQLException e) {
            System.out.println("Failed to delete grade.");
            e.printStackTrace();
        }
    }
    //Attendance
    public static Map<String, String> loadAttendanceForSectionMonth(String sectionId, String yearMonthPrefix) {
    Map<String, String> attendanceMap = new HashMap<>();
        String sql = "SELECT student_id, attendance_date, status FROM attendance "
                   + "WHERE section_id = ? AND attendance_date LIKE ?";

        try (Connection kon = dbConnection.getConnections();
             PreparedStatement pstmt = kon.prepareStatement(sql)) {

            pstmt.setString(1, sectionId);
            pstmt.setString(2, yearMonthPrefix + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int studentId = rs.getInt("student_id");
                    String attendanceDate = rs.getString("attendance_date");
                    String status = rs.getString("status");
                    attendanceMap.put(studentId + "|" + attendanceDate, status);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attendanceMap;
    }
    
    public static void saveOrUpdateAttendance(int studentId, String sectionId, String attendanceDate, String status) {
        String sql = "INSERT INTO attendance (student_id, section_id, attendance_date, status) "
                   + "VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE status = VALUES(status)";

        try (Connection kon = dbConnection.getConnections();
             PreparedStatement pstmt = kon.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            pstmt.setString(2, sectionId);
            pstmt.setString(3, attendanceDate);
            pstmt.setString(4, status);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static void updateAttendanceStatus(int studentId, String sectionId, String attendanceDate, String status) {
        String sql = "UPDATE attendance SET status = ? "
                   + "WHERE student_id = ? AND section_id = ? AND attendance_date = ?";

        try (Connection kon = dbConnection.getConnections();
             PreparedStatement pstmt = kon.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, studentId);
            pstmt.setString(3, sectionId);
            pstmt.setString(4, attendanceDate);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static void deleteAttendanceRecord(int studentId, String sectionId, String attendanceDate) {
        String sql = "DELETE FROM attendance "
                   + "WHERE student_id = ? AND section_id = ? AND attendance_date = ?";

        try (Connection kon = dbConnection.getConnections();
             PreparedStatement pstmt = kon.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            pstmt.setString(2, sectionId);
            pstmt.setString(3, attendanceDate);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static Map<Integer, int[]> getAttendanceCountsByStudent() {
        Map<Integer, int[]> countsMap = new HashMap<>();
        String sql = "SELECT student_id, "
                   + "SUM(CASE WHEN UPPER(status) = 'P' THEN 1 ELSE 0 END) AS present_cnt, "
                   + "SUM(CASE WHEN UPPER(status) = 'A' THEN 1 ELSE 0 END) AS absent_cnt "
                   + "FROM attendance GROUP BY student_id";

        try (Connection kon = dbConnection.getConnections();
             PreparedStatement pstmt = kon.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int studentId = rs.getInt("student_id");
                int presentCount = rs.getInt("present_cnt");
                int absentCount = rs.getInt("absent_cnt");
                countsMap.put(studentId, new int[]{presentCount, absentCount});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return countsMap;
    }

    //Sorter
    public static <T> void bubbleSort(java.util.List<T> list, java.util.Comparator<T> comparator, boolean ascending){
        if(list == null || list.size() <= 1 || comparator == null){
            return;
        }
        for(int i = 0; i <list.size()-1; i++){
            for(int j = 0; j<list.size() -1 - i; j++){
                T current = list.get(j);
                T next = list.get(j + 1);
                
                int cmp = comparator.compare(current,next);
                boolean shouldSwap = ascending ? (cmp > 0) : (cmp <0);
                
                if(shouldSwap){
                    list.set(j, next);
                    list.set(j + 1, current);
                }
            }
        }
    }
    
    //Binary Search
    public static <T> int binarySearch(java.util.List<T> sortedList, T target, java.util.Comparator<T> comparator){
        if(sortedList == null || sortedList.isEmpty() || target == null || comparator == null){
            return -1;
        }
        int low = 0;
        int high = sortedList.size() -1;
        while(low <= high){
            int mid = low + (high - low)/2;
            T midVal = sortedList.get(mid);
            int cmp = comparator.compare(midVal,target);
            if(cmp ==0){
                return mid;
            }else if(cmp < 0){
                low = mid + 1;
            }else{
                high = mid - 1;
            }
        }
        return -1;
    }
    
    public static students searchStudentsById(int targetId) {
        return searchStudentsById(students, targetId);
    }
    
    public static students searchStudentsById(List<students> source, int targetId) {
        if (source == null || source.isEmpty()) {
            return null;
        }
        Comparator<students> byIdAsc = (a, b) -> Integer.compare(a.getStudentID(), b.getStudentID());
        List<students> sortedById = new ArrayList<>(source);
        bubbleSort(sortedById, byIdAsc, true);
        students target = new students(targetId, "", "", "", "");
        target.setStudentID(targetId);
        int foundIndex = binarySearch(sortedById, target, byIdAsc);
        return foundIndex >= 0 ? sortedById.get(foundIndex) : null;
    }
    
    public static ArrayList<grades> findGradesByStudentId(int studentID) {
        ArrayList<grades> matches = new ArrayList<>();
        if (grades == null || grades.isEmpty()) {
            return matches;
        }

        java.util.Comparator<grades> byStudentIdAsc = (a, b) -> Integer.compare(a.getStudentID(), b.getStudentID());
        ArrayList<grades> sorted = new ArrayList<>(grades);
        bubbleSort(sorted, byStudentIdAsc, true);

        grades target = new grades(studentID, "", -1.0);
        int foundIdx = binarySearch(sorted, target, byStudentIdAsc);
        if (foundIdx < 0) {
            return matches;
        }

        int left = foundIdx;
        while (left - 1 >= 0 && sorted.get(left - 1).getStudentID() == studentID) {
            left--;
        }

        int right = foundIdx;
        while (right + 1 < sorted.size() && sorted.get(right + 1).getStudentID() == studentID) {
            right++;
        }

        for (int i = left; i <= right; i++) {
            matches.add(sorted.get(i));
        }
        return matches;
    }
    public static grades findGradeByStudentAndCourse(int studentID, String courseID) {
        if (grades == null || grades.isEmpty() || courseID == null) {
            return null;
        }

        java.util.Comparator<grades> byStudentAndCourse = (a, b) -> {
            int idCmp = Integer.compare(a.getStudentID(), b.getStudentID());
            if (idCmp != 0) {
                return idCmp;
            }
            String c1 = a.getCourseID() == null ? "" : a.getCourseID();
            String c2 = b.getCourseID() == null ? "" : b.getCourseID();
            return c1.compareToIgnoreCase(c2);
        };

        ArrayList<grades> sorted = new ArrayList<>(grades);
        bubbleSort(sorted, byStudentAndCourse, true);

        grades target = new grades(studentID, courseID.trim(), -1.0);
        int foundIdx = binarySearch(sorted, target, byStudentAndCourse);
        return foundIdx >= 0 ? sorted.get(foundIdx) : null;
    }
}
