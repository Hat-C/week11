package database;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
//import java.sql.Time;
import java.util.HexFormat;

import main.InsufficientFundsException;

public class AccountDao {
	static int accountCount;
	final private Integer account_id;
	final private String account_num, pin_hash; //20, 255
	private String customer_name; //100
	private BigDecimal balance; //(12,2)
	final private Date created_on;
	public AccountDao(String account_num, String customer_name, String raw_pin, BigDecimal balance) { //actual new account
		this.account_id = ++accountCount;
		this.account_num = account_num;
		this.customer_name = customer_name;
		this.pin_hash = HashPin(raw_pin);
		this.balance = balance;
		this.created_on = new Date();
	}
	
	public AccountDao(int account_id, String account_num, String customer_name, String pin_hash, BigDecimal balance, Date created_on) { //finding object
		this.account_id = account_id;
		this.account_num = account_num;
		this.customer_name = customer_name;
		this.pin_hash = pin_hash;
		this.balance = balance;
		this.created_on = created_on;
	}
	
	public static void SetAccountCount(int lastIndex) {
		accountCount = lastIndex;
	}
	
	public static String HashPin(String input_string) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			return HexFormat.of().formatHex(md.digest(input_string.getBytes(StandardCharsets.UTF_8)));
		} catch(NoSuchAlgorithmException huhError) {
			throw new IllegalStateException();
		}
	}
	
	public boolean PinMatch(String input_pin) {
		//System.out.println(this.pin_hash+" == "+HashPin(input_pin)+" ? "+(this.pin_hash==HashPin(input_pin)));
		return HashPin(input_pin).equals(this.pin_hash);
	}

	public void SetCustomerName(String customer_name) {
		this.customer_name = customer_name;
	}
	public void SetBalance(BigDecimal balance) {
		this.balance = balance;
	}
	public void Deposit(BigDecimal change) throws Exception {
		if(change==null||change.compareTo(BigDecimal.ZERO)!=1) {
			System.out.println("ACCOUTDAO: DEPOSIT: INPUT MUST BE A REAL NUMBER");
			throw new Exception();
		}
		this.balance = this.balance.add(change);
	}
	public void Withdraw(BigDecimal change) throws Exception {
		if(change==null||change.compareTo(BigDecimal.ZERO)!=1) {
			System.out.println("ACCOUTDAO: WITHDRAW: INPUT MUST BE A REAL NUMBER");
			throw new Exception();
		} else if(change.compareTo(this.balance)==1) {
			System.out.println("ACCOUTDAO: WITHDRAW: INSUFFICENT FUNDS");
			throw new InsufficientFundsException("Cannot withdraw more than current balance");
		}
		this.balance = this.balance.add(change.negate());
	}
	public Integer GetId() {
		return this.account_id;
	}
	public String GetAccountHolder() {
		return this.customer_name;
	}
	public String GetAccountNumber() {
		return this.account_num;
	}
	public String GetPinHash() {
		return this.pin_hash;
	}
	public BigDecimal GetBalance() {
		return this.balance;
	}
	public Date GetCreatedOn() {
		return this.created_on;
	}
}