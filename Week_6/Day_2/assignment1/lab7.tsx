
export {};

interface LibraryItem {
    id: number;
    title: string;
    author: string;
    copies: number;
    isbn?: string;
}

// Derived types
type NewItem = Omit<LibraryItem, "id">;
type ItemUpdate = Partial<NewItem>;
type ItemSummary = Pick<NewItem, "title" | "author">;
type CatalogRecord = Readonly<Required<LibraryItem>>;

// Loan tuple type
type Loan = [itemId: number, borrower: string, days: number];

const inventory: LibraryItem[] = [];
let nextId = 1;

// Add a new book
function addItem(item: NewItem): LibraryItem {
    const newBook: LibraryItem = {
        id: nextId++,
        ...item
    };

    inventory.push(newBook);

    return newBook;
}

// Update an existing book
function updateItem(id: number, changes: ItemUpdate): void {
    const item = inventory.find(book => book.id === id);

    if (item) {
        Object.assign(item, changes);
    }
}

// Get a specific field from a book
function getField<K extends keyof LibraryItem>( item: LibraryItem, key: K): LibraryItem[K] {
    return item[key];
}

// Add items
addItem({
    title: "The Hobbit",
    author: "J.R.R. Tolkien",
    copies: 3,
    isbn: "978-0547928227"
});

addItem({
    title: "1984",
    author: "George Orwell",
    copies: 2
});

// Print inventory
console.log("Library Inventory:");
console.log(inventory);

// Update copies of the second book
updateItem(2, { copies: 5 });

console.log("Updated Inventory:");
console.log(inventory);

// Demonstrate getField()
console.log("Book title:", getField(inventory[0], "title"));
console.log("Book copies:", getField(inventory[1], "copies"));

// Print two loans using destructuring
const loans: Loan[] = [
    [1, "Jamal", 14],
    [2, "John", 7]
];

console.log("Loans:");

for (const [itemId, borrower, days] of loans) {
    console.log(`Item ID: ${itemId}, Borrower: ${borrower}, Days: ${days}`);
}

// Print a read-only catalog record
const catalogRecord: CatalogRecord = {
    ...inventory[0],
    isbn: inventory[0].isbn ?? "N/A"
};

console.log("Catalog Record:");
console.log(catalogRecord);
