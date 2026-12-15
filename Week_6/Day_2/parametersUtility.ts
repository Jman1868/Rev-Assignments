// Parameters<T> extracts the parameters of a function, returning a tuple of those parameter's types

function employeeDetails(id: number, name: string, salary: number, department: string) : void {
    console.log(`ID: ${id} | NAME: ${name} | SALARY: ${salary} | DEPARTMENT: ${department}`);
}

type EmployeeParameter = Parameters<typeof employeeDetails>;

// Error; must be assigned in order
//let empParam : EmployeeParameter = [99, 2400000, "Emily", "Administration"];

let empParam : EmployeeParameter = [99, "Emily", 240000, "Administration"];

console.log(empParam);