const postIdInput = document.getElementById("postId");
const loadBtn = document.getElementById("loadBtn");
const postDiv = document.getElementById("post");

function showMessage(text, isError) {
  postDiv.textContent = "";
  const p = document.createElement("p");
  p.textContent = text;
  if (isError) {
    p.className = "error";
  }
  postDiv.appendChild(p);
}

function getPost(id) {
  showMessage("Loading...", false);

  fetch("https://jsonplaceholder.typicode.com/posts/" + id)
    .then(res => {
      if (!res.ok) {
        throw new Error("HTTP " + res.status);
      }
      return res.json();
    })
    .then(post => {
      postDiv.textContent = "";

      const title = document.createElement("h2");
      title.textContent = post.title;

      const body = document.createElement("p");
      body.textContent = post.body;

      postDiv.appendChild(title);
      postDiv.appendChild(body);
    })
    .catch(err => {
      if (err.message === "HTTP 404") {
        showMessage("Post not found (404)", true);
      } else {
        showMessage("Error: " + err.message, true);
      }
    });
}

loadBtn.addEventListener("click", () => {
  const id = postIdInput.value.trim();
  if (!id) {
    showMessage("Please enter an ID", true);
    return;
  }
  getPost(id);
});

/*
Why fetch() does NOT reject on a 404:

fetch() only rejects when the request itself fails — e.g. no network
connection, DNS failure, CORS block, or an aborted request. A 404 (or any
4xx/5xx) means the server DID respond, so the promise resolves normally with
res.ok === false. That's why we must check res.ok and throw ourselves to
route HTTP errors into .catch.

Test IDs:
- 1   -> post exists, title + body shown
- 50  -> post exists, title + body shown
- 999 -> 404, shows "Post not found (404)"
*/