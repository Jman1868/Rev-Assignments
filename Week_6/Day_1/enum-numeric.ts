enum Roles {
    Admin,
    Manager,
    QA,
    Developer,
    User,
}

// console.log(Roles.Admin);
// console.log(Roles.Manager);
// console.log(Roles.Developer);


enum HTTPStatusCode {
    OK = 200,
    NotFound = 404,
    Server = 500,
}

// console.log(HTTPStatusCode.OK);
// console.log(HTTPStatusCode.NotFound);
// console.log(HTTPStatusCode.Server);

// console.log(Roles);

let myRole : Roles = Roles.Developer;
// console.log(myRole);

function CanDeploy(role : Roles) {
    return role <= Roles.Manager;
}

console.log(CanDeploy(Roles.Admin));
console.log(CanDeploy(Roles.QA));
// console.log(CanDeploy(Roles.Tester));

console.log(Object.keys(Roles));