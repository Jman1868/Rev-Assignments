let myArray = [1, 2, 3, 4];
console.log(`myArray before push ${myArray}`);

console.log("All of these methods are mutating. Modifies the array in-place.");

myArray.push(5);
console.log(`myArray after push: ${myArray}`);

myArray.pop();
console.log(`myArray after pop: ${myArray}`);

myArray.shift();
console.log(`myArray after shift: ${myArray}`);

myArray.unshift(0);
console.log(`myArray after unshift: ${myArray}`);

myArray.splice(1, 2, 5);
console.log(`myArray after splice: ${myArray}`);

myArray.sort((x, y) => y - x);
console.log(`myArray after sorting: ${myArray}`);

myArray.reverse();
console.log(`myArray reversed: ${myArray}`);
console.log("================================");
console.log("These methods are non-mutating");

let myArray2 = [1, 2, 3, 4];

let doubledArray = myArray2.map((x) => x * 2);
console.log("map()");
console.log(`Original Array: ${myArray2}`);
console.log(`Doubled Array: ${doubledArray}`);

let filteredArray = myArray2.filter((x) => x > 2);
console.log("filter()");
console.log(`Original Array: ${myArray2}`);
console.log(`Filtered Array: ${filteredArray}`);

let slicedArray = myArray2.slice(1, 3);
console.log("slice()");
console.log(`Original Array: ${myArray2}`);
console.log(`Sliced Array: ${slicedArray}`);

let myArray3 = [5, 6, 7, 8];
let concatArray = myArray2.concat(myArray3);
console.log("concat()");
console.log(`First Array: ${myArray2}`);
console.log(`Second Array: ${myArray3}`);
console.log(`Concat Array: ${concatArray}`);

let reducedArray = myArray2.reduce((sum, n) => sum + n, 0);
console.log("reduce()");
console.log(`Reduced Array: ${reducedArray}`);

let result = myArray.find((x) => x > 2);
console.log("find()");
console.log(`Result: ${result}`);

let randomArray = [1, 34, 298, 28, 16];
let toSortedArray = randomArray.toSorted((x, y) => x - y);
console.log(`toSorted()`);
console.log(`Random array: ${randomArray}`);
console.log(`toSorted Array: ${toSortedArray}`);

let toReversedArray = randomArray.toReversed();
console.log(`toReversed()`);
console.log(`Random array: ${randomArray}`);
console.log(`toReversed Array: ${toReversedArray}`);