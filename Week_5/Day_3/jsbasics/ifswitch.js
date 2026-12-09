console.log("FUNCTIONS");

function getExperienceLevelIf(experience) {
    if (experience < 1) {
        return "Beginner";
    } else if (experience >= 1 && experience < 3) {
        return "Intermediate";
    } else if (experience >= 3 && experience < 5) {
        return "Experienced";
    } else {
        return "Expert";
    } 
}

console.log("IF");

console.log(getExperienceLevelIf(0));
console.log(getExperienceLevelIf(2));
console.log(getExperienceLevelIf(3));
console.log(getExperienceLevelIf(5));

function getExperienceSwitch(experience) {
    switch (true) {
        case (experience < 1):
            return "Beginner";
        case (experience >= 1 && experience < 3):
            return "Intermediate";
        case (experience >= 3 && experience < 5):
            return "Experienced";
        default:
            return "Expert";
    }
}

console.log("SWITCH");

console.log(getExperienceSwitch(0));
console.log(getExperienceSwitch(2));
console.log(getExperienceSwitch(4));
console.log(getExperienceSwitch(5));

console.log("for loop");
for (i = 0; i < 5; i++) {
    console.log(`i: ${i}`);
}

let j = 0;
console.log("while loop");
while (j < 5) {
    console.log(`j: ${j}`);
    j++;
}