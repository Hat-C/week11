package main;

public class TransactionDenied extends Exception {
	public TransactionDenied(String err) { super(err); }
	public TransactionDenied() { super(); }
}