import React from 'react';

interface EmployeeProps {
    id: number,
    name: string,
    department: string,
    salary: number
}

function Employee(props : EmployeeProps) {
    return (
        <div>
            <h2>Employee Details</h2>
            <h3>ID: {props.id}</h3>
            <h3>Name: {props.name}</h3>
            <h3>Department: {props.department}</h3>
            <h3>Salary: {props.salary}</h3>
        </div>
    );
}

export default Employee;