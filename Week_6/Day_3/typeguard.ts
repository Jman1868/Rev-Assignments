// A type guard is a runtime type check that TS understands

function formatValue(value: string | number) : string | number{
    // === type guard, typeof type guard
    if(typeof value === "string"){
        return value.toUpperCase();
    }
    else{
        return value.toFixed(2);
    }
}

console.log(formatValue("sega"));
console.log(formatValue(1971.3299872));

function describeError(error: unknown): string{
    if(error instanceof TypeError){
        return "TypeError: " + error.message;
    }
    if (error instanceof Error){
        return "Error: " + error.message;
    }
    else{
        return "Mystery";
    }
}

console.log(describeError(new TypeError("Wrong type")));
console.log(describeError(new Error("Thats no good")));
console.log(describeError("This is not an error"));

function formatDate(input: Date | string) : string{
    // instanceof type guard
    if(input instanceof Date){
        return input.toDateString();
    }
    else{
        return input;
    }
}

console.log(formatDate(new Date(Date.now())));
console.log(formatDate("Hi"));

type Fish = {
    name: string,
    swim: () => string
};
type Bird = {
    name: string,
    fly: () => string
}

function move(animal: Fish | Bird) : string{
    // in type guard
    if("swim" in animal){
        return animal.swim();
    }
    else if("fly" in animal){
        return animal.fly();
    }
    else{
        return "Never seen that animal before";
    }
}

console.log(move({
    name: "Red Snapper",
    swim: () => {
        return "Swish swish";
    }
}));

console.log(move({
    name: "Heron",
    fly: () =>{
        return "Woosh woosh";
    }
}));

// Truthiness
function greet(name: string | undefined): string{
    if(name){
        return "Hello, " + name + ".";
    }
    else{
        return "Hello, guest.";
    }
}

console.log(greet(undefined));
console.log(greet("Alice"));
console.log(greet("")); 
// The empty string is treated as falsey

// Null is not string or undefined
//console.log(greet(null));

function showCount(count : number | undefined): string{
    if(count){
        return `${count}`;
    }
    else{
        return "No count";
    }
}

console.log(showCount(4));
console.log(showCount(undefined));
console.log(showCount(0));


// Array.isArray

function toList(input : string | string[]) : string[]{
    if(Array.isArray(input)){
        return input;
    }
    else{
        return [input];
    }
}

console.log(toList("Plank"));
console.log(toList(["Array", "As", "A", "Parameter"]));