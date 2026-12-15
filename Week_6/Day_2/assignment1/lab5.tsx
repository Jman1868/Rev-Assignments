export {};

interface Vehicle {
    id?: number;
    brand?: string;
    model?: string;
}

// Use Required & Use Readonly
type required = Readonly<Required<Vehicle>>;

// Create vehicle object
let car: required = {
    id:101,
    brand: "Toyota",
    model: "Innova"
}

// Display vehicle details
console.log("car");

// Try modifying vehicle brand
// car.brand="nissan";
//error TS2540: Cannot assign to 'brand' because it is a read-only property.
