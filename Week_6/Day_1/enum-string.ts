enum Fruits {
    A = "Apple",
    B = "Banana",
    C = "Cherry",
    D = "Durian"
}

// console.log(Object.keys(Fruits));
// console.log(Fruits.A);
// console.log(Fruits.B);
// console.log(Fruits.C);
// console.log(Fruits.D);

// let myFruit : Fruits = Fruits.A;
// console.log(myFruit);
// myFruit = Fruits.D;
// console.log(myFruit);

// console.log(Object.keys(Fruits));
// console.log(Object.values(Fruits));

enum UserType {
    Student = "STUDENT",
    Teacher = "TEACHER",
    LabStaff = "LAB STAFF",
    Management = "MANAGEMENT"
}

function getUserTypeString (type : UserType) : string {
    switch (type) {
        case UserType.Student: return "Some String";
        case UserType.Teacher: return "Teacher String";
        case UserType.LabStaff: return "LabStaff String";
        case UserType.Management: return "Show Reports";
    }
}

// console.log(getUserTypeString(UserType.Student));
// console.log(getUserTypeString(UserType.Teacher));
// console.log(getUserTypeString(UserType.LabStaff));
// console.log(getUserTypeString(UserType.Management));

const user = {name: "Brett", type: UserType.Teacher};
console.log(JSON.stringify(user));