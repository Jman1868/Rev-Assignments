"use strict";
var Roles;
(function (Roles) {
    Roles[Roles["Admin"] = 0] = "Admin";
    Roles[Roles["Manager"] = 1] = "Manager";
    Roles[Roles["QA"] = 2] = "QA";
    Roles[Roles["Developer"] = 3] = "Developer";
    Roles[Roles["User"] = 4] = "User";
})(Roles || (Roles = {}));
console.log(Roles.Admin);
