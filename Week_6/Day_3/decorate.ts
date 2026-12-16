
function EmployeeInfo(constructor: Function){

    console.log("Employee class Deceorate has been executed");
    console.log("Class Name " + constructor.name);
    console.log("Employee class has been registered");


}

function ExecutionLogger(originalMethod:any, contex:ClassMethodDecoratorContext ){
    return function(this: any, ...args: any[]){
        console.log("Method decorator executed.");
        console.log("Method name: " + String(contex.name));
        console.log("Argument count" + args.length);
        console.log("Argument recieved " + args);
        const result = originalMethod.call(this, ...args);
    }
}


@EmployeeInfo
class Employee{

    id: number;
    name: string;
    department: string;
    constructor(id:number, name: string, department: string){
        this.id=id;
        this.name = name;
        this.department =department;
    }


    @ExecutionLogger
    displayDetails(){
        console.log(`ID: ${this.id} | NAME: ${this.name} | DEPARTMENT: ${this.department}`)

    }

    @ExecutionLogger
    changeDepartment(newDepartment: string){
        this.department = newDepartment;
    }

}


const emp1: Employee = new Employee(272, "Arianne","Management");
emp1.displayDetails();
console.log("\n\n\n");
emp1.changeDepartment("yeet");



