public class Account {
    private double balance;

    Account() {
        balance = 0;
    }
    
    Account(int b) {
        balance = b;
    }
    
    public void withdraw(int amount) {
        if (amount < 0) {
            System.out.println("Invalid Amount.");
            return;
        }
        if (amount > balance) {
            System.out.println("Insufficent Balance.");
            return;
        }

        balance -= amount;
        System.out.println("Withdraw Successfull.");
    }
    
    public void deposit(int amount) {
        if (amount < 0) {
            System.out.println("Invalid Amount.");
            return;
        }

        balance += amount;
        System.out.println("Deposit Successfull.");
    }

    public double current_balance(){
        return balance;
    }


    

}
