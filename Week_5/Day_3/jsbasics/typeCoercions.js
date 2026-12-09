//Type coercion changes one type to another: implict coercion and explicit coercion
console.log("IMPLICIT COERCION");
// Number into string
let num = 3;
let str = "abc";
// Concatenation will happen (number converts to string)
let res = num + str;
console.log(res);

// String into number
let x = "50";
let y = 10;
// + sign does concatenation, -, *, / does arithmetic
let sum = x + y;
let diff = x - y;
let prod = x * y;
let div = x / y;
console.log(`x+y: ${sum}`);
console.log(`x-y: ${diff}`);
console.log(`x*y: ${prod}`);
console.log(`x/y: ${div}`);

// Boolean to number
let b = true;
let z = 4;
let res2 = b + z;
console.log(res2);
console.log(`Type of boolean + number: ${typeof res2}`);

console.log("\nEXPLICIT CONVERSION\n");

// String to number
let str2 = "100";
let num2 = Number(str2);
console.log(`Type of str2: ${typeof str2}`);
console.log(num2);
console.log(`Type of num2: ${typeof num2}`);
console.log("");
// Number to string
let marks = 50;
let marksStr = String(marks);
console.log(`Type of marks: ${typeof marks}`);
console.log(marksStr);
console.log(`Type of marksStr: ${typeof marksStr}`);
// Number to boolean
let bNum = 1;
let boolVal = Boolean(bNum);
console.log(`Type of bNum: ${typeof bNum}`);
console.log(boolVal);
console.log(`Type of boolVal: ${typeof boolVal}`);