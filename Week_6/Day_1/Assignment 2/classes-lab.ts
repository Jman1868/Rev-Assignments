//Task 1:
console.log("Task #1: \n");
class Book{

    title: String = "";
    author: String = "";

    constructor(title : string, author : String) {
        this.title = title;
        this.author = author;
    }

    getInfo(): String{
        return (`${this.title} by ${this.author}`);
    }

}

let book = new Book("Red Rising", "Pierce Brown");
console.log(book.getInfo());
console.log("\n==============\n");

//Task 2:
console.log("Task #2: \n");

class LibraryMember{

    readonly memberId: String = "";
    private borrowedCount = 0;

    constructor(memberId: String){
        this.memberId = memberId;
    }


    borrow(): void {
        if(this.borrowedCount >=3){
            console.log("Limit reached: you can borrow only 3 books");
            return;
        }
        this.borrowedCount++;
    }

    getBorrowedCount(): number {
        return this.borrowedCount;
    }

}

const member = new LibraryMember("M-101");
member.borrow();
member.borrow();
member.borrow();
member.borrow(); 

console.log(`2. ${member.memberId} has borrowed ${member.getBorrowedCount()}`);
console.log("\n==============\n");
// Show the errors:
// member.memberId = "M-999";     // TS2540: Cannot assign to 'memberId' because it is a read-only property.
// console.log(member.borrowedCount); // TS2341: Property 'borrowedCount' is private and only accessible within class 'LibraryMember'.


//Task 3:
console.log("Task #3: \n");

class Laptop{

    public brand: String = "";
    private price: number = 0;

    constructor(brand:string, price:number){
        this.brand=brand;
        this.price = price;

    }

    priceAfterDiscount(percent: number): number {
        return this.price - (this.price * percent) / 100;
    }
}

const dell = new Laptop("Dell", 50000);
console.log(`3. ${dell.brand} after 10% discount: ${dell.priceAfterDiscount(10)}`);
console.log("\n==============\n");

//Task 4:
console.log("Task #4: \n");

class Result{

    private _score=0;

    set score(value:number){
        if(value<0 || value>100){
            console.log(`Invalid Score ${value}`);
            return;
        }
        this._score=value;
    }

    get grade():String {
        if (this._score >= 90) return "A";
        if (this._score >= 75) return "B";
        if (this._score >= 50) return "C";
        return "F";
    }

}

const result = new Result();
result.score = 120;
result.score = 82;  
console.log(`4. Grade: ${result.grade}`);
console.log("\n==============\n");


//Task 5:
console.log("Task #5: \n");
class IdGenerator{

    static nextId = 1;


   static generate(): string {
    let result = this.nextId;
    this.nextId++;
    return result.toString();

   }
}


const a = IdGenerator.generate();
const b = IdGenerator.generate();
const c = IdGenerator.generate();
console.log(`5. ${a} ${b} ${c}`);
console.log("\n==============\n");

//Task 6
console.log("Task #6: \n");

class Employee {
    name: string = "";
    salary: number = 0;

    constructor(name: string, salary: number) {
        this.name = name;
        this.salary = salary;
    }

    describe(): string {
        return `${this.name} earns ₹${this.salary}`;
    }
}

class Manager extends Employee {
    teamSize: number = 0;

    constructor(name: string, salary: number, teamSize: number) {
        super(name, salary); 
        this.teamSize = teamSize;
    }

    override describe(): string {
        return `${super.describe()} and manages ${this.teamSize} people`;
    }
}

const employee = new Employee("Ravi", 40000);
const manager = new Manager("Meera", 90000, 5);

console.log(`6. ${employee.describe()}`);
console.log(`6. ${manager.describe()}`);
console.log("\n==============\n");

//Task 7:
console.log("Task #7: \n");
abstract class Vehicle {
    constructor(public name: string) {}

    abstract wheels(): number;

    info(): string {
        return `${this.name} has ${this.wheels()} wheels`;
    }
}

class Car extends Vehicle {
    wheels(): number {
        return 4;
    }
}

class Bike extends Vehicle {
    wheels(): number {
        return 2;
    }
}

const vehicles: Vehicle[] = [new Car("Swift"), new Bike("Pulsar")];
for (const v of vehicles) {
    console.log(`7. ${v.info()}`);
}

// new Vehicle("Test"); //  TS2511: Cannot create an instance of an abstract class.


//Task 8
console.log("Task 8: \n");

interface Payable {
    pay(amount: number): string;
}

class UpiPayment implements Payable {
    constructor(private upiId: string) {}

    pay(amount: number): string {
        return `Paid ₹${amount} using UPI (${this.upiId})`;
    }
}

class CardPayment implements Payable {
    constructor(private lastFour: string) {}

    pay(amount: number): string {
        return `Paid ₹${amount} using card ending ${this.lastFour}`;
    }
}

const payments: Payable[] = [
    new UpiPayment("asha@okbank"),
    new CardPayment("4321")
];

for (const p of payments) {
    console.log(`8. ${p.pay(500)}`);
}
console.log("\n==============\n");



//Abstract class = a partial blueprint you can extend (shares code/fields, one per class)
// Interface = a pure contract you implement (no code, many per class)