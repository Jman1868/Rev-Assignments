interface Employee {
    id: number;
    name: string;
    salary: number;
    department: string;
}

type OmittedEmployee = Omit<Employee, "department">;

// Error, unknown member
//const emp1 : OmittedEmployee = {id: 900, name: "Kira", salary: 930000, department: ""};

const emp1 : OmittedEmployee = {id: 900, name: "Kira", salary: 930000};

console.log(emp1);