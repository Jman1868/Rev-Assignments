const userIdInput = document.getElementById("userId");
const showBtn = document.getElementById("showBtn");
const dashboard = document.getElementById("dashboard");

function showMessage(text, isError) {
  dashboard.textContent = "";
  const p = document.createElement("p");
  p.textContent = text;
  if (isError) p.className = "error";
  dashboard.appendChild(p);
}

async function showDashboard(id) {
  showMessage("Loading...", false);

  const userUrl = "https://jsonplaceholder.typicode.com/users/" + id;
  const postsUrl = "https://jsonplaceholder.typicode.com/posts?userId=" + id;
  const todosUrl = "https://jsonplaceholder.typicode.com/todos?userId=" + id;

  try {
    console.time("Promise.all");
    const [userRes, postsRes, todosRes] = await Promise.all([
      fetch(userUrl),
      fetch(postsUrl),
      fetch(todosUrl)
    ]);
    console.timeEnd("Promise.all");

    if (!userRes.ok || !postsRes.ok || !todosRes.ok) {
      throw new Error("One or more requests failed");
    }

    const [user, posts, todos] = await Promise.all([
      userRes.json(),
      postsRes.json(),
      todosRes.json()
    ]);

    dashboard.textContent = "";

    const name = document.createElement("h2");
    name.textContent = user.name;

    const company = document.createElement("p");
    company.textContent = "Company: " + user.company.name;

    const postCount = document.createElement("p");
    postCount.textContent = "Posts: " + posts.length;

    const postList = document.createElement("ul");
    posts.slice(0, 3).forEach(post => {
      const li = document.createElement("li");
      li.textContent = post.title;
      postList.appendChild(li);
    });

    const completed = todos.filter(t => t.completed).length;
    const todoSummary = document.createElement("p");
    todoSummary.textContent = completed + " of " + todos.length + " completed";

    dashboard.appendChild(name);
    dashboard.appendChild(company);
    dashboard.appendChild(postCount);
    dashboard.appendChild(postList);
    dashboard.appendChild(todoSummary);
  } catch (err) {
    showMessage("Failed to load dashboard: " + err.message, true);
  }
}

// Sequential version for comparison
async function showDashboardSequential(id) {
  const base = "https://jsonplaceholder.typicode.com/";
  try {
    console.time("Sequential");
    const user = await (await fetch(base + "users/" + id)).json();
    const posts = await (await fetch(base + "posts?userId=" + id)).json();
    const todos = await (await fetch(base + "todos?userId=" + id)).json();
    console.timeEnd("Sequential");
    return { user, posts, todos };
  } catch (err) {
    console.log("Sequential error:", err.message);
  }
}

showBtn.addEventListener("click", () => {
  const id = userIdInput.value.trim();
  if (!id || id < 1 || id > 10) {
    showMessage("Enter a user ID between 1 and 10", true);
    return;
  }
  showDashboard(id);
});

/*
Timing comparison (typical on a decent connection):
  Promise.all: ~80–200 ms
  Sequential:  ~240–600 ms   (roughly 3x, since each await waits for the previous)

Why: Promise.all starts all three fetches at once, so total time ≈ the
slowest single request. Sequential awaits run them one after another, so
total time ≈ sum of all three. Note: this comparison isn't shown in the UI —
run showDashboardSequential(id) from the console to see the "Sequential" timer.
*/