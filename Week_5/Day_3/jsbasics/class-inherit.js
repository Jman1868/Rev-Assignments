"use strict";

class Account {
    static bankName = "CitiBank";
    static numOfAccounts = 0;

    #balance;
    constructor(owner, initialBalance = 0) {
        this.owner = owner;
        this.#balance = initialBalance;
        Account.numOfAccounts++;
    }

    get balance() {
        return this.#balance;
    }

    deposit(amount) {
        if (amount <= 0) {
            console.log("Invalid deposit amount");
        } else {
            console.log("Amount deposited successfully");
            this.#balance += amount;
        }
    }

    withdraw(amount) {
        if (amount <= 0) {
            console.log("Invalid withdrawl amount");
        } else if (amount > this.#balance) {
            console.log("Insufficient balance");
        } else {
            console.log("Withdrawl successful");
            this.#balance -= amount;
        }
    }

    displayDetails() {
        console.log(`Bank Name: ${Account.bankName} | Account Num: ${Account.numOfAccounts} | Owner: ${this.owner} | Balance: \$${this.#balance}`);
    }
}

class SavingsAccount extends Account {
    #rate;
    constructor(owner, initialBalance = 0, initialRate) {
        super(owner, initialBalance);
        this.#rate = initialRate; 
    }

    addInterest() {
        let interest = this.balance * this.#rate;
        this.deposit(interest);
        console.log(`Interested Added: ${interest}`);
    }

    displayDetails() {
        super.displayDetails();
        console.log(`Interest Rate: ${this.#rate}`);
    }
}

let savingsAccount = new SavingsAccount("jam", 100, 0.1);
savingsAccount.displayDetails();
