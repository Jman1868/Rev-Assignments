export {};

interface Customer {
    id: number;
    name: string;
    email: string;
    password: string;
}

// Use Pick
type pickCustomer =  Pick<Customer,"name"|"email">;

// Use Omit
type omitCustomer = Omit<Customer,"password">;

// Create objects
const pickObj:pickCustomer = {

    name: "Priya",
    email: "priy@gmail.com"
}

const omiObj:omitCustomer = {
    
    id: 101,
    name: "Priya",
    email: "priy@gmail.com"
}

// Display details
console.log(pickObj);
console.log(omiObj);