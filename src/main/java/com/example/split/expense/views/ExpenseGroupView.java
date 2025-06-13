package com.example.split.expense.views;

public class ExpenseGroupView {

    public interface ExpenseBasic {}  // Only basic fields
    public interface WithGruopDetails extends ExpenseGroupView.ExpenseBasic {}
}
