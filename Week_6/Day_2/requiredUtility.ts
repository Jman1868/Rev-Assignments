interface Employee {
    id?: number;
    name?: string;
    salary?: number;
    department?: string;
}

type CompleteEmployee = Required<Employee>;

// All must be given, or a compilation error occurs
const employee : CompleteEmployee = {id: 1001, name: "R", salary: 400000, department: "Security"};

console.log(employee);