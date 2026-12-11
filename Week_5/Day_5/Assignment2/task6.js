const loadBtn = document.getElementById("loadBtn");
const result = document.getElementById("result");

function clearResult() {
  result.textContent = ""; 
}

function showMessage(text) {
  clearResult();
  const p = document.createElement("p");
  p.textContent = text;
  result.appendChild(p);
}

function renderUser(user) {
  const card = document.createElement("div");
  card.className = "card";

  const name = document.createElement("h3");
  name.textContent = user.name;

  const email = document.createElement("p");
  email.textContent = user.email;

  const city = document.createElement("p");
  city.textContent = user.address.city;

  card.appendChild(name);
  card.appendChild(email);
  card.appendChild(city);
  return card;
}

function loadUsers() {
  showMessage("Loading...");

  fetch("https://jsonplaceholder.typicode.com/users")
    .then(response => {
      if (!response.ok) {
        throw new Error("HTTP error " + response.status);
      }
      return response.json();
    })
    .then(users => {
      clearResult();
      users.forEach(user => {
        result.appendChild(renderUser(user));
      });
    })
    .catch(error => {
      showMessage("Failed to load users: " + error.message);
    });
}

loadBtn.addEventListener("click", loadUsers);