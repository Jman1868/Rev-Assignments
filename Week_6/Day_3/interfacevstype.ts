interface UserInterface {
    id: number,
    name: string
}

type UserType = {
    id: number,
    name: string
}

// Interchangability is possible if the interface and type have the same structure
const user1 : UserInterface = {id: 240, name: "Walter"};
const user2 : UserType = {id: 400, name: "Claire"};
const user3 : UserInterface = user2;
const user4 : UserType = user1;

console.log(user1);
console.log(user2);
console.log(user3);
console.log(user4);


console.log("\nInterface and Type with Extends\n---")
interface Person{
    name: string;
}

interface Employee extends Person{
    id: number;
}

type PersonT = {
    name: string
};

type EmployeeT = {id: number} & PersonT;

const emp1 : Employee = {id: 99, name: "Emily"};
const emp2 : EmployeeT = {id: 71, name: "Tei"};

console.log(emp1);
console.log(emp2);

// Can we extend interface with a type? Yes!

interface Manager extends PersonT{
    teams: string[]
}

const manager1 : Manager = {name: "Kasha", teams:["Salvage", "Engineering"]};
console.log("\nInterface Extending a Type\n---");
console.log(manager1);


// Only type can use union

type id = string | number;
const id1 : id = "9837-M";
const id2 : id = 91222;

console.log("\nOnly Types can use union\n---");
console.log(id1);
console.log(id2);


// Literal union
type Status = "ACTIVE" | "INACTIVE" | "BANNED";

const status1 : Status = "ACTIVE";
// Error: NOT IN STATUS is not in literal union type
//const status2 : Status = "NOT IN STATUS";

console.log("\nTuples\n---");
// Tuples
type Point = [number, number]; // Any labels on these internal types are just for your own information
const source: Point = [4, 0];

console.log(source[0]);
console.log(source[1]);
console.log(source);

console.log("\nFunction Type\n---");
type Greeter = (name: string) => string;
const greet: Greeter = (name: string) => {
    return "Welcome, " + name + "!";
}
console.log(greet("Marisa"));

console.log("\nRead-Only Interfaces\n---");
interface Order{
    readonly id: string;
    readonly createdAt: Date;
    status: "PENDING" | "SHIPPED" | "CANCELLED";
    notes?: string; // Optional property
}

const order1 : Order = {id: "UM120012", createdAt: new Date(2026, 12, 16), status: "PENDING"};

console.log(order1);

order1.status = "SHIPPED";
order1.notes = "Checked";

console.log(order1);

console.log("\nConsider an Interface as Read Only\n---");
interface Settings {
    theme: "LIGHT" | "DARK";
    formSize: number;
}

const set1 : Settings = {
    theme: "DARK",
    formSize: 20
};

set1.formSize = 30;

console.log(set1.formSize);

// setting treated as read only within this function
// Temporary readonly treatment
function printSetting(setting: Readonly<Settings>): void{
    // Error: Not allowed with a Readonly object
    //setting.formSize = 99;
}

printSetting(set1);
set1.formSize = 9;