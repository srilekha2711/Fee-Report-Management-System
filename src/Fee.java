/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author 91967
 */
public class Fee {
    double totalFee;
    double paidAmount;
    double dueAmount;

    public Fee(double totalFee, double paidAmount, double dueAmount) {
        this.totalFee = totalFee;
        this.paidAmount = paidAmount;
        this.dueAmount = dueAmount;
    }
    
    public void calculateDue() {
        this.dueAmount = this.totalFee - this.paidAmount;
    }
}
