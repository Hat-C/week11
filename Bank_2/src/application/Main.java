package application;
	
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.regex.Pattern;

import controller.LoginController;
import database.TransactionDao;
import javafx.application.Application;
import javafx.stage.Stage;
import main.InsufficientFundsException;
import models.Account;
import models.Transaction;
import services.AtmService;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;


public class Main extends Application {
	
	final static Pattern DuplicateDecimal = Pattern.compile("^.*\\..*\\..*$");
	final static Pattern NotNumber = Pattern.compile("^.*[^0-9\\.].*$");
	Button refreshHistory_button;
	static Stage currentStage;
	static boolean isDepositOnConfirm;
	
	boolean keepOpen = true;
	
	static VBox transactionHistory;
	static int transactionHistoryEntryCount = 0;
	//static Text loading;
	//static Text loading_error;

	static Text accountBalance_Display;
	static Text history_status;
	
	boolean startUpLoad;
	
	@Override
	public void start(Stage primaryStage) {
		try {
			AtmService.LogOut(); //in case it wasn't logged out manually
			//Account.createAccount("AN", "JD", "1234", BigDecimal.ZERO);
			currentStage = primaryStage;
			//loading = new Text("loading...");
			Thread setTransactionMinId = new Thread(new MinTransactionId());
			setTransactionMinId.start();
			BorderPane root = new BorderPane();
			Scene scene = new Scene(root);
			//scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
			//
			currentStage.setScene(scene);
			currentStage.setWidth(400);
			currentStage.setHeight(800);
			currentStage.show();
			switchScene("login");
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		launch(args);
	}
	
	public static void switchScene(String whichScene) {
		switch(whichScene) {
			case "login":
				currentStage.getScene().setRoot(LoginScreen());
				break;
			case "exchange":
				currentStage.getScene().setRoot(AtmScreen());
				break;
			case "history":
				currentStage.getScene().setRoot(TransactionHistory());
				break;
			default:
				currentStage.getScene().setRoot(LoginScreen());
				break;
		}
		//currentStage.show();
	}
	
	private boolean validate() {
		boolean allPasses = false;
		return allPasses;
	}
	

	public static void UpdateDisplayBalance(BigDecimal newBalance) {
		accountBalance_Display.setText("$"+newBalance);
	}
	
	
	private static GridPane LoginScreen() {
		Label accountNumber_label = new Label();
		TextField accountNumber_field = new TextField();
		accountNumber_label.setText("account number: ");
		
		Label password_label = new Label();
		TextField password_field = new TextField();
		password_label.setText("password: ");
		
		Button login_button = new Button();
		login_button.setText("log in");
		login_button.setOnAction(e -> {
			try {
				AtmService.LogIn(accountNumber_field.getText().trim(), password_field.getText().trim());
			} catch (Exception ex) {
				ex.printStackTrace();
				AlertPopUp("cannot log in");
				System.out.println("LOGIN FAILED");
			}
		});
		GridPane login = new GridPane();
		login.add(accountNumber_label, 0, 0);
		login.add(accountNumber_field, 1, 0);
		login.add(password_label, 0, 1);
		login.add(password_field, 1, 1);
		login.add(login_button, 0, 2, 2, 1);
		
		login.setPrefWidth(200);
		
		return login;
	}
	
	private static VBox AtmScreen() {
		history_status = new Text();
		setHistoryContext("retrieving...");
		Button logout_button = new Button("log out");
		
		Text accountNumber_Display = new Text();
		accountNumber_Display.setText(Account.GetLoggedInAccountNumber());
	
		Text accountBalance_Caption = new Text("current balance:");
		
		Button refresh_balance_button = new Button();
		refresh_balance_button.setText("refresh");
		
		accountBalance_Display = new Text();
		try {
			accountBalance_Display.setText("$"+(Account.GetLoggedInAccountBalance()));
		} catch (Exception err) {
			System.out.println("ERROR DISPLAYING ");
		}
		
		Button deposit_button = new Button("deposit");
		Button withdraw_button = new Button("withdraw");
		
		
		Label amount_label = new Label();
		TextField amount_Number = new TextField();
		amount_Number.setOnKeyTyped( e -> {
			//System.out.println("WHICH HITS"); //DuplicateDecimal
			//System.out.println(NotNumber.matcher(amount_Number.getText()).matches());
			//System.out.println(DuplicateDecimal.matcher(amount_Number.getText()).matches());
			if(NotNumber.matcher(amount_Number.getText()).matches()||DuplicateDecimal.matcher(amount_Number.getText()).matches()) {
				amount_Number.deletePreviousChar();
			}
		});
		
		Button confirm_button = new Button("confirm");

		
		Button go_history_button = new Button();
		go_history_button.setText("view history");
		
		HBox topBar = new HBox(logout_button, accountNumber_Display, go_history_button);
		topBar.setPrefWidth(400);
		
		GridPane balanceDisplay = new GridPane();
		balanceDisplay.add(accountBalance_Caption, 0, 0, 3, 1);
		balanceDisplay.add(refresh_balance_button, 3, 0, 1, 1);
		balanceDisplay.add(accountBalance_Display, 0, 1, 4, 1);
		balanceDisplay.add(deposit_button, 0, 2, 2, 1);
		balanceDisplay.add(withdraw_button, 2, 2, 2, 1);

		VBox exchangeInput = new VBox(amount_label, amount_Number, confirm_button);
		exchangeInput.setVisible(false);
		
		logout_button.setOnAction(e -> { logOut(); });
		
		refresh_balance_button.setOnAction( e -> {
			accountBalance_Display.setText("$"+(Account.GetLoggedInAccountBalance()));
		});
		
		go_history_button.setOnAction(e -> { switchScene("history"); });
		
		deposit_button.setOnAction(e -> {
			amount_label.setText("deposit:");
			isDepositOnConfirm = true;
			exchangeInput.setVisible(true);
		});
		withdraw_button.setOnAction(e -> {
			amount_label.setText("withdraw:");
			isDepositOnConfirm = false;
			exchangeInput.setVisible(true);
		});
		
		confirm_button.setOnAction( e -> {
			System.out.println("RUN EXCHANGE METHOD");
			String amountAsText = amount_Number.getText().trim();
			if(amountAsText.isEmpty()||amountAsText.charAt(amountAsText.length()-1)=='.') { amountAsText += "0"; }
			if(amountAsText.charAt(0)=='.') { amountAsText = "0"+amountAsText; }
			try {
				AtmService.attemptTransaction(isDepositOnConfirm, new BigDecimal(amountAsText));
				//Account.changeBalance(isDepositOnConfirm, new BigDecimal(amount_Number.getText().trim()));
			} catch (InsufficientFundsException withdrawError) {
				System.out.println("NOT ENOUGH FUNDS");
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			amount_Number.setText("0");
		});
		
		VBox exchangeScreen = new VBox(topBar, balanceDisplay, exchangeInput);
		exchangeScreen.setPrefWidth(400);
		
		return exchangeScreen;
	}
	
	private static VBox TransactionHistory() {
		Button logout = new Button("log out");
		Button backExchange = new Button("back to atm");
		logout.setOnAction(e -> { logOut(); });
		backExchange.setOnAction(e -> { switchScene("exchange"); });
		HBox header = new HBox(logout, backExchange);
		GridPane tempGrid = new GridPane();
		transactionHistoryEntryCount = 0;
		tempGrid.addRow(0, new Text("time"), new Text("type"), new Text("amount"), new Text("balance after"), new Text("transaction id"));
		for(TransactionDao transaction: AtmService.getTransactions()) {
			tempGrid.addRow(++transactionHistoryEntryCount,
					new Text(""+transaction.GetPerformed()),
					new Text(transaction.GetIsDeposit()?"deposited":"withdrew"),
					new Text("$"+transaction.GetAmount()),
					new Text("$"+transaction.GetBalanceAfter()),
					new Text(""+transaction.GetTransactionId())
			);
		}
		return new VBox(header, tempGrid); 
	}
	
	public static void setHistoryContext(String newMessage) {
		history_status.setText(newMessage);
	}
	
	private static void logOut() {
		System.out.println("MAIN: LOGOUT");
		if(AtmService.LogOut()) {
			System.out.println("logging out");
			switchScene("login");
		} else {
			System.out.println("Cannot logout right now, transaction in being validated");
		}
	}

	public static void AlertPopUp(String alertText) {
		Alert a = new Alert(AlertType.WARNING);
		a.setContentText(alertText);
		a.show();
	}
	
	private Scene ErrorScreen(boolean isDatabase) {
		Text apology = new Text("we're sorry, "+(isDatabase?"the server is currently unavailable":"something went wrong"));
		//VBox window =;
		return new Scene(new VBox(apology));
	}
}
