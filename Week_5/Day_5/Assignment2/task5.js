function login(username) {
  return new Promise((resolve, reject) => {
    setTimeout(() => {
      if (!username) {
        reject(new Error("Username required"));
      } else {
        resolve({ id: 1, name: username });
      }
    }, 500);
  });
}

function getCart(user) {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { item: "Pen", price: 20, qty: 5 },
        { item: "Book", price: 350, qty: 2 }
      ]);
    }, 500);
  });
}

function placeOrder(cart) {
  return new Promise((resolve) => {
    setTimeout(() => {
      const total = cart.reduce((sum, i) => sum + i.price * i.qty, 0);
      resolve("Receipt: " + cart.length + " item(s), total ₹" + total);
    }, 500);
  });
}

// Valid username
console.log("--- Valid username ---");
login("Asha")
  .then(user => {
    console.log("Logged in:", user.name);
    return getCart(user);
  })
  .then(cart => {
    console.log("Cart:", cart);
    return placeOrder(cart);
  })
  .then(receipt => {
    console.log(receipt);
  })
  .catch(err => {
    console.log("Error:", err.message);
  });

// Empty username
console.log("--- Empty username ---");
login("")
  .then(user => {
    console.log("Logged in:", user.name);
    return getCart(user);
  })
  .then(cart => {
    console.log("Cart:", cart);
    return placeOrder(cart);
  })
  .then(receipt => {
    console.log(receipt);
  })
  .catch(err => {
    console.log("Error:", err.message);
  });

