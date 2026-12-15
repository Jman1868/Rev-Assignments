interface Employee {
    id: number;
    name: string;
    salary: number;
    department: string;
}

const emp1 : Employee = {id: 101, name: "Alice", salary: 99999999, department: "Fashion"};

console.log(emp1);

// Application of partial
function updateEmployee(update : Partial<Employee>): Employee{
    return {...emp1, ...update};
}

const updatedEmp1 = updateEmployee({salary: 44444444444});
console.log(updatedEmp1);

const updateEmp2 = updateEmployee({name: "Marisa", department: "Engineering"});
console.log(updateEmp2);