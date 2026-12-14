package controller;

import database.AccountDao;
import models.Account;
import services.AtmService;

public class LoginController {

	public static boolean logIn(AccountDao refrencedAccount, String pin_number) {
		if(refrencedAccount.PinMatch(pin_number)) {
			System.out.println("Logged in :)");
			Account.SetLoggedInAccount(refrencedAccount);
			AtmService.setCurrentAccountId(refrencedAccount.GetId());
			AtmService.RefreshTransactionHistory();
			return true;
		} else {
			System.out.println("Password does not match");
			return false;
		}
	}
	
	public static void logOut() {
		Account.SetLoggedInAccount(null);
	}
}
