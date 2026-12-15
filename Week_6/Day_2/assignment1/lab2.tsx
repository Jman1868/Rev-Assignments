export {};

interface Product {
    id: number;
    name: string;
    price: number;
    category: string;
}

// Create ProductKeys using keyof
type ProductKeys = keyof Product;


// Create product object
const product: Product = {
    id: 1,
    name: "Laptop",
    price: 55000,
    category: "Electronics"
};

// Create displayProductProperty() function
function displayProductProperty(product:Product, key: ProductKeys): void{
    console.log("Product Property:", key);
    console.log("Value:", product[key]);

}

// Call the function
displayProductProperty(product,"name");
displayProductProperty(product,"price");