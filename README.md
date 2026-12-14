README:

in the start of the JavaFX main, the stage is cast to a static stage to allow it to be set to different scenes outside of start.
	this is done though switchScene(<string correlating to the page>)

the login page on submition sends the contents of "account number" and "pin" to the ATM which checks
	1) an account number has been entered
	2) a pin has been entered
if both these pass, it sends this information to the login thread to validate the account number exists
if the account does exist, the thread creates and AccountDao object and the raw pin to the controller login file.
the controller login checks the hashes match and if so: it sends the AccountDao to the Account model for storage.

if any of these checks fail, the ATM method will return false to inform the front end.

Once the user is in the atm, they may deposit, withdraw, view their account balance, or view their account number at the top of the screen

They may also log out, or go to their transaction history page.

By default, the exchange options are hidden until either deposit or withdraw is selected, once they are selected a boolean is updated depending on if it's deposit and the exchange options are unlocked.

The number field is set to only accept numbers and one . , any other characters or duplicate . will be undone.
	It does this by first checking if there are any non numeric characters besides . , then if there are more than 1 .

on confirmation: a 0 is added by default to any space that would invalidate it as a number. a request is sent to atm with the desired amount and the Boolean determining if it's a deposit or withdrawl.

	a static counter for how many active exchanges are happening is increased by one, this is to prevent logging out in the middle of an active transaction and possibly distrupting the process.

	the method attempts to call changeBalance in Account, which throws transactionDenied or InsufficentFunds if there's a problem with the amount.
	if it does not throw an error, changeBalance will return the new account balance which is stored in the method's temporary memory to avoid it being altered.
	
	If the method is the only one of it's kind running, it will start a thread to update the balance of the corresponding account itself (UpdateBalanceAccountDatabase).
	
	regardless of how many of this method are running the method will start a thread to insert the transaction into the database.

	UpdateBalanceAccountDatabase:
		simply updates the balance column of the account which is found through the account id

	InsertTransationIntoDatabase:
		creates an instance of a TransactionDao, these are automatically added to the Transaction list on creation so it does not need to refresh the database.
		The values of the TransactionDao are taken and inserted into the database.

	Transaction(model):
		acts as a buffer between other classes and TransactionDao as well as stores a list of account transactions.

	Account(model):
		acts as a buffer between other classes and AccountDao as well as stores the currently logged in account.



on start up: the minimum transaction id thread is started to determine what the last stored transaction id was and set that as TransactionDao's minimum.

on login: the history retrieval thread is started to find the previous transactions associated with the account and update the list in Transaction once found.

To avoid long wait times, the transaction history screen refrences the list in Transaction rather than the history thread.


on logout or first opening the application, the stored AccountDao in Account is set to null and the scene is set to the login screen.


side note: the account creation method in Account(model) has non thread database manipulation, this is because it will not be called during typical use making it essentially a dev tool and does not need the same computational care.

