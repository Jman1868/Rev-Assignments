const stock = { pen: 10, book: 3, bag: 0 };

function checkStock(item,qty){

 return new Promise((resolve, reject) => {
    setTimeout(() => {
      if (stock[item] >= qty) {
        resolve(qty + " " + item + "(s) available");
      } else {
        reject(new Error("Out of stock: " + item));
      }
    }, 1000);
  });

}




console.log("Checking stock...");

checkStock("pen", 5)
  .then(msg => console.log(msg))
  .catch(err => console.log(err.message))
  .finally(() => console.log("Stock check complete"));

checkStock("book", 2)
  .then(msg => console.log(msg))
  .catch(err => console.log(err.message))
  .finally(() => console.log("Stock check complete"));

checkStock("bag", 1)
  .then(msg => console.log(msg))
  .catch(err => console.log(err.message))
  .finally(() => console.log("Stock check complete"));


  /*
Order:
1. "Checking stock..."        — sync, runs first
2-3. "5 pen(s) available" / "Stock check complete"
4-5. "2 book(s) available" / "Stock check complete"
6-7. "Out of stock: bag" / "Stock check complete"

Why:
- All three timers start together (~1s), fire FIFO in creation order.
- .then/.catch/.finally are microtasks, run right after each settles.
- bag rejects, so .catch runs; .finally always runs.
*/