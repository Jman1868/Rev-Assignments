import React from 'react';
import {useState} from 'react';

interface EmployeeProps {
    id: number,
    name: string,
    department: string,
    salary: number
}

function EmployeeState(props: EmployeeProps) {

    // Initialize the state object with the props
    const [employee, setEmployee] = useState<EmployeeProps>(props);

    const updateName = () => {
        setEmployee(
            {
                ...employee,
                name: 'Garry'
            }
        )
    }

    const updateDepartment = () => {
        setEmployee(
            {
                ...employee,
                department: 'Development'
            }
        )
    }

    const updateSalary = () => {
        setEmployee(
            {
                ...employee,
                salary: 10
            }
        )
    }

    return (
        <div>
            <h2>Employee Details</h2>
            <h3>ID: {employee.id}</h3>
            <h3>Name: {employee.name}</h3>
            <h3>Department: {employee.department}</h3>
            <h3>Salary: {employee.salary}</h3>

            <button onClick={updateName}>Update Name</button>
            <button onClick={updateDepartment}>Update Department</button>
            <button onClick={updateSalary}>Update Salary</button>
        </div>
    );
}

export default EmployeeState;