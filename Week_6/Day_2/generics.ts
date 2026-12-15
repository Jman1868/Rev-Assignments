function displayAny(t: any){
    return t;
}

const result1 = displayAny(1);
//console.log(typeof result1);
//console.log(result1);


function display<T>(value: T): T{
    return value;
}

const r1 = display<number>(2);
const r2 = display<string>("Three");
const r3 = display<boolean>(true);

const r4 = display(2);
// TS infer to the datatype
//console.log(r4);


function getFirst<T>(items: T[]): T | undefined{
    if(items.length == 0){
        return undefined;
    }
    else{
        return items[0];
    }
}

//console.log(getFirst([1, 2, 3]));
//console.log(getFirst(['E', 'Q', 'R']));
//console.log(getFirst([true, false, false]));
//console.log(getFirst([]));


function combine<T, U>(first: T, second: U): [T, U]{
    return [first, second];
}

const student = combine<string, number>("Alice", 20);
const employee = combine<number, string>(101, "Mike");

//console.log(student);
//console.log(employee);

function getLengthOfParsedArray<T>(arr: T[]): number{
    return arr.length;
}

//console.log(getLengthOfParsedArray([1, 2, 3, 4]));
//console.log(getLengthOfParsedArray(["A", "B"]));
//console.log(getLengthOfParsedArray([1, "A"]));

function getLongest<T extends {length: number}>(first: T, second: T): T{
    return first.length > second.length ? first : second;
}

//console.log(getLongest("Three", "Two"));
//console.log(getLongest([5, 6, 7, 8], [1, 2, 3]));
// Fails: lacks a length property
//console.log(getLongest(true, false));

class Box<T>{
    private value : T;
    constructor(value: T){
        this.value = value;
    }
    getValue(): T{
        return this.value;
    }
}

const boxedString: Box<string> = new Box("Box");
//console.log(boxedString);
//console.log(boxedString.getValue());

const boxedNum: Box<number> = new Box(4);
//console.log(boxedNum);
//console.log(boxedNum.getValue());

const boxedBool: Box<boolean> = new Box(true);
//console.log(boxedBool.getValue());


// Stack assignment

class Stack<T>{
    private items: T[] = [];
    push(item: T){
        this.items.push(item);
    }
    pop(): T | undefined{
        return this.items.pop();
    }
    display() : T[]{
        return this.items;
    }
}

const numStack: Stack<number> = new Stack<number>();
const stringStack: Stack<string> = new Stack<string>();
numStack.push(3);
numStack.push(2);
numStack.push(1);

stringStack.push("A");
stringStack.push("B");
stringStack.push("C");

//console.log(numStack.display());
//console.log(stringStack.display());

numStack.pop();


// Default generic type
interface Container<T = string>{
    value: T;
}
const stringContainer : Container = {value: "someString"};

console.log(stringContainer.value);

const numberContainer: Container<number> = {value: 123};

console.log(numberContainer.value);