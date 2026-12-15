//export {};

// Tuple creation and typing
let person: [string, number] = ["Walter", 44];

// Destructuring of tuple
const [name, age] = person;

//console.log(typeof person);
//console.log(name.toUpperCase());
//console.log(age * 2);

// Error: Wrong order
//person = [240, "Patchouli"];

type Point = readonly [x: number, y: number];
const origin : Point = [0,0];

console.log(origin);

// Error: readonl
//origin = [1, 5];