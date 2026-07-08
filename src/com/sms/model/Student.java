package com.sms.model;

import java.io.Serializable;

/**
 * Student model class - represents a student entity.
 * Implements Serializable for potential object transfer over network.
 */
public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String rollNumber;
    private String department;
    private int semester;
    private double marks;

    public Student() {}

    public Student(String name, String rollNumber, String department, int semester, double marks) {
        this.name       = name;
        this.rollNumber = rollNumber;
        this.department = department;
        this.semester   = semester;
        this.marks      = marks;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int    getId()          { return id; }
    public String getName()        { return name; }
    public String getRollNumber()  { return rollNumber; }
    public String getDepartment()  { return department; }
    public int    getSemester()    { return semester; }
    public double getMarks()       { return marks; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                  { this.id = id; }
    public void setName(String name)           { this.name = name; }
    public void setRollNumber(String roll)     { this.rollNumber = roll; }
    public void setDepartment(String dept)     { this.department = dept; }
    public void setSemester(int sem)           { this.semester = sem; }
    public void setMarks(double marks)         { this.marks = marks; }

    /**
     * Serialises this Student to a pipe-delimited string for network transfer.
     * Format: id|name|rollNumber|department|semester|marks
     */
    @Override
    public String toString() {
        return id + "|" + name + "|" + rollNumber + "|" + department + "|" + semester + "|" + marks;
    }

    /**
     * Deserialises a pipe-delimited string back into a Student object.
     */
    public static Student fromString(String s) {
        String[] p = s.split("\\|");
        Student st = new Student();
        st.setId(Integer.parseInt(p[0]));
        st.setName(p[1]);
        st.setRollNumber(p[2]);
        st.setDepartment(p[3]);
        st.setSemester(Integer.parseInt(p[4]));
        st.setMarks(Double.parseDouble(p[5]));
        return st;
    }
}
