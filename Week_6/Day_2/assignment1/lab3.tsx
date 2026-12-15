export {};

interface Book {
    id: number;
    title: string;
    author: string;
    price: number;
}

// Create Partial utility type
type UpdateBook = Partial<Book>;

// Create original book object
let book: Book ={
    id:1,
    title: "Red Rising",
    author: "Pierce Brown",
    price: 12.99
}

// Create update object
let updateBook: UpdateBook ={
    price: 10.99
}


// Display updated details
console.log(`Old book price: ${book.price}`);
console.log(`Updated book price: ${updateBook.price}`);