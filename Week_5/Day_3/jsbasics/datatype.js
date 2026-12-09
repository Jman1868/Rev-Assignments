// Var uses global scope
console.log("Demo of Var: ");
var x = 1;
console.log(x);

if (true) {
    var x = 2;
    console.log(x);
}

console.log(x);


// Let uses block level scope
console.log("Demo of Let: ");

let y = 10;
console.log(y);

if (true) {
    let y = 12;
    console.log(y);
}

console.log(y);

console.log("============= DATATYPES");

let n = 123;
console.log(n);

let m = 1.2313;
console.log(m);

// Dividing by 0 returns Infinity
console.log(n / 0);

// Non-number divided by number gives NaN (Not a Number)
console.log("jamie"/2);

let str = "Hello";
let str2 = " Some String";
let str3 = `We are going to embed another string ${str2}`;

console.log(str3);

let b = true;
let c = false;

console.log(`b: ${b}, c: ${c}`);

let d = 2 > 3;
console.log(d);

let h = null;
console.log(h);

h = undefined;
console.log(h);

console.log(typeof undefined);

console.log(typeof 0);
console.log(typeof str);
console.log(typeof 10n);
console.log(typeof true);
console.log(typeof null);