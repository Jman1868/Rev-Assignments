const postIdInput = document.getElementById("postId");
const loadBtn = document.getElementById("loadBtn");
const postDiv = document.getElementById("post");

function showMessage(text, isError) {
  postDiv.textContent = "";
  const p = document.createElement("p");
  p.textContent = text;
  if (isError) p.className = "error";
  postDiv.appendChild(p);
}

async function getPostAsync(id) {
  showMessage("Loading...", false);
  try {
    const res = await fetch("https://jsonplaceholder.typicode.com/posts/" + id);
    if (!res.ok) {
      throw new Error("HTTP " + res.status);
    }
    const post = await res.json();

    postDiv.textContent = "";
    const title = document.createElement("h2");
    title.textContent = post.title;
    const body = document.createElement("p");
    body.textContent = post.body;
    postDiv.appendChild(title);
    postDiv.appendChild(body);
  } catch (err) {
    if (err.message === "HTTP 404") {
      showMessage("Post not found (404)", true);
    } else {
      showMessage("Error: " + err.message, true);
    }
  } finally {
    // hide the "Loading..." message — it has already been replaced by
    // either the post or the error, but this block ensures cleanup always runs
    const loading = postDiv.querySelector("p");
    if (loading && loading.textContent === "Loading...") {
      loading.remove();
    }
  }
}

loadBtn.addEventListener("click", () => {
  const id = postIdInput.value.trim();
  if (!id) {
    showMessage("Please enter an ID", true);
    return;
  }
  getPostAsync(id);
});

// Load posts 1, 2, 3 one after another
async function loadFirstThree() {
  for (const id of [1, 2, 3]) {
    try {
      const res = await fetch("https://jsonplaceholder.typicode.com/posts/" + id);
      if (!res.ok) throw new Error("HTTP " + res.status);
      const post = await res.json();
      console.log("Title:", post.title);
    } catch (err) {
      console.log("Error for id " + id + ":", err.message);
    }
  }
}

loadFirstThree();