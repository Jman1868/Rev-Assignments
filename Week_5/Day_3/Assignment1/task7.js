let numbers = [12, 5, 8, 21, 3];

let sum = 0;

for (let num of numbers) {
    sum += num;
}


let largest = Math.max(...numbers);


let evenNumbers = numbers.filter(num => num % 2 === 0);

console.log("Sum:", sum);               
console.log("Largest:", largest);       
console.log("Even numbers:", evenNumbers); 