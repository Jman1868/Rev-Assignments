function createPost(title, body) {
  const newPost = { title: title, body: body, userId: 1 };

  fetch("https://jsonplaceholder.typicode.com/posts", {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(newPost)
  })
    .then(res => {
      console.log("Status:", res.status);
      if (!res.ok) {
        throw new Error("HTTP " + res.status);
      }
      return res.json();
    })
    .then(data => {
      console.log("Server response:", data);
      console.log("Assigned id:", data.id);
    })
    .catch(err => console.log("Error:", err.message));
}

createPost("My first post", "This is the body of the post.");

/*
Status 201 = "Created". It means the server successfully created a new
resource as a result of the request (here, a new post). jsonplaceholder
returns the posted data plus a new id (101) to simulate persistence —
though it doesn't actually store it.
*/