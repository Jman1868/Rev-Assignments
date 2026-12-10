// Get the HTML elements we need
let taskInput = document.getElementById("taskInput");
let addBtn = document.getElementById("addBtn");
let taskList = document.getElementById("taskList");
let message = document.getElementById("message");


let tasks = [];

// Function to add a task
function addTask() {
    let text = taskInput.value;

    // 1. Validation
    if (text === "") {
        message.innerText = "Please enter a task.";
        return;
    }
    if (text.length > 25) {
        message.innerText = "Task must be 25 characters or less.";
        return;
    }

    // 2. Add to array
    tasks.push(text);

    // 3. Clear input field and message
    taskInput.value = "";
    message.innerText = "Task added!";

    // 4. Update the screen
    showTasks();
}

// Function to display all tasks on the screen
function showTasks() {
    // Clear the current list
    taskList.innerHTML = "";

    // Loop through the array and create list items
    for (let i = 0; i < tasks.length; i++) {
        let li = document.createElement("li");

        // Create Complete button
        let completeBtn = document.createElement("button");
        completeBtn.innerText = "Done";
        completeBtn.className = "complete-btn";
        // When clicked, add the "completed" CSS class
        completeBtn.addEventListener("click", () => {
            li.classList.toggle("completed");
        });

        // Create Delete button
        let deleteBtn = document.createElement("button");
        deleteBtn.innerText = "Delete";
        deleteBtn.className = "delete-btn";
        // When clicked, remove this item from the array and redraw
        deleteBtn.addEventListener("click", () => {
            tasks.splice(i, 1); // Remove 1 item at index i
            showTasks(); // Redraw the list
        });

        // Put the buttons inside a div
        let btnGroup = document.createElement("div");
        btnGroup.className = "btn-group";
        btnGroup.appendChild(completeBtn);
        btnGroup.appendChild(deleteBtn);

        // Add text and buttons to the list item
        li.innerText = tasks[i] + " ";
        li.appendChild(btnGroup);

        // Add the list item to the ul
        taskList.appendChild(li);
    }
}

// Add Event Listeners
addBtn.addEventListener("click", addTask);

// Also allow pressing "Enter" to add a task
taskInput.addEventListener("keypress", (event) => {
    if (event.key === "Enter") {
        addTask();
    }
});