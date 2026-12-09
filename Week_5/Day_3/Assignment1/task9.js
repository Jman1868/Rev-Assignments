let student = {
    name: "John",
    rollNo: 101,
    marks: [85, 90, 75],

    getAverage: function() {
        let sum = 0;

        for (let mark of this.marks) {
            sum += mark;
        }

        return sum / this.marks.length;
    }
};

console.log("Name:", student.name);
console.log("Roll No:", student.rollNo);
console.log("Marks:", student.marks);
console.log("Average:", student.getAverage());