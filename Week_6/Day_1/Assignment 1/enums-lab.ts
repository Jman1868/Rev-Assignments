export {};



//Task 1:
console.log("Task 1: \n")
enum Direction{

    Up,
    Down,
    Left,
    Right
}

console.log(Direction.Up);
console.log(Direction.Down);
console.log(Direction.Left);
console.log(Direction.Right);


//Task 2:
console.log("Task 2: \n")
enum Priority {

    Low = 1,
    Medium,
    High
}


enum HttpStatus{
    OK = 200,
    NotFound = 404,
    ServerError = 500
}

console.log(`${Priority.Low} ${Priority.Medium} ${Priority.High} | ${HttpStatus.NotFound}`);
console.log(HttpStatus.NotFound);


//Task 3
console.log("Task 3: \n");

console.log(Direction[2]);

const savedValue = 3;
console.log(`Saved value ${savedValue} means: ${Priority[savedValue]}`);



//Task 4:
console.log("Task 4: \n");

function isUrgent(priority: Priority): boolean {
    return priority >= Priority.High;
}

console.log(`4. ${isUrgent(Priority.Low)} ${isUrgent(Priority.High)}`);

 //Argument of type '"High"' is not assignable to parameter of type 'Priority'.

 //Task 5:
 console.log("Task 5 \n")
 enum OrderStatus{
    Pending = "PENDING",
    Shipped = "SHIPPED",
    Delivered = "DELIVERED"
 
}

let status: OrderStatus = OrderStatus.Pending;
status = OrderStatus.Shipped;
console.log(`5. ${status}`);

// Show the error:
// '"SHIPPED"' is not assignable to type 'OrderStatus'.

//Task 6: A switch over a string enum
 console.log("Task 6 \n")
function getMessage(s: OrderStatus): string {
    switch (s) {
        case OrderStatus.Pending:
            return "Your order is being prepared";
        case OrderStatus.Shipped:
            return "Your order is on the way";
        case OrderStatus.Delivered:
            return "Your order has arrived";
    }
}

console.log(`6. ${getMessage(OrderStatus.Shipped)}`);

// Task 7: Listing the values 
console.log("Task 7 \n")
console.log(`7. ${JSON.stringify(Object.values(OrderStatus))}`);
console.log(`7. ${JSON.stringify(Object.keys(Direction))}`);

const namesOnly = Object.keys(Direction).filter(key => isNaN(Number(key)));
console.log(`7. ${JSON.stringify(namesOnly)}`);

//Task 8: Checking a plain string 
 console.log("Task 8 \n")
function toOrderStatus(input: string): OrderStatus | undefined {
    const values = Object.values(OrderStatus) as string[];
    return values.includes(input) ? (input as OrderStatus) : undefined;
}

console.log(`8. ${toOrderStatus("DELIVERED")} ${toOrderStatus("LOST")}`);

//
// Choose a numeric enum when the values are used as comparable/sortable
// numbers and order matters

