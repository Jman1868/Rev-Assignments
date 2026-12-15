export {};

// Declare a tuple: [Student ID, Student Name, Marks]
let student: [number, string, number] = [101, "Jamal", 88];

// Display student details
console.log("Student Details:", student);

// Use destructuring to extract the values
const [studentId, studentName, marks] = student;
console.log("Student ID:", studentId);
console.log("Student Name:", studentName);
console.log("Marks:", marks);

// Display name in uppercase
console.log("Name in Uppercase:", studentName.toUpperCase());