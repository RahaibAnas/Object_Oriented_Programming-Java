
public class Account {
    int balance;

    Account(int b) {
        if (b < 0) {
            System.out.println("invalid balance. balance amount set to 0");
        }
        balance = b;
    }

    void deposit(int amount) {
        if (amount > 0) {
            balance += amount;
            System.out.println("deposit successfull");
            System.out.printf("current balance: %d\n", balance);
        } else {
            System.out.println("Invalid deposit amount");
        }
    }

    void withdraw(int amount) {
        if (amount < balance) {
            balance -= amount;
            System.out.println("withdraw successfull");
            System.out.printf("current balance: %d\n", balance);
        } else {
            System.out.println("invalid withdraw amount");
        }
    }

    void current_balance() {
        System.out.printf("current balance: %d\n", balance);
    }
}
