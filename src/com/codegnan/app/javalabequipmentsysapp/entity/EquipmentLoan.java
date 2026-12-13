package com.codegnan.app.javalabequipmentsysapp.entity;

import com.codegnan.app.javalabequipmentsysapp.enums.LoanStatus;

public class EquipmentLoan {

    private int id;
    private int studentId;
    private int equipmentId;
    private LoanStatus status;

    // Used for a new loan: status starts as BORROWED
    public EquipmentLoan(int id, int studentId, int equipmentId) {
        this.id = id;
        this.studentId = studentId;
        this.equipmentId = equipmentId;
        this.status = LoanStatus.BORROWED;
    }

    // Used when loading a saved loan from loans.txt
    public EquipmentLoan(int id, int studentId, int equipmentId, LoanStatus status) {
        this.id = id;
        this.studentId = studentId;
        this.equipmentId = equipmentId;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public LoanStatus getStatus() {
        return status;
    }

    // Change BORROWED to RETURNED
    public void markReturned() {
        status = LoanStatus.RETURNED;
    }
}