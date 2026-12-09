class Employee {
    constructor(name, id, salary) {
        this.name = name;
        this.id = id;
        this.salary = salary;
    }

    displayDetails() {
        console.log("Name:", this.name);
        console.log("ID:", this.id);
        console.log("Salary:", this.salary);
    }
}

class PermanentEmployee extends Employee {
    constructor(name, id, salary, bonus) {
        super(name, id, salary);
        this.bonus = bonus;
    }

    displayDetails() {
        console.log("Name:", this.name);
        console.log("ID:", this.id);
        console.log("Salary:", this.salary);
        console.log("Bonus:", this.bonus);
        console.log("Total Salary:", this.salary + this.bonus);
    }
}


let emp1 = new Employee("John", 101, 50000);
let emp2 = new PermanentEmployee("Mike", 102, 60000, 10000);


emp1.displayDetails();
emp2.displayDetails();