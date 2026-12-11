product = {
 id: 1,
 name: "Toaster",
 price: 12.99,
 inStock: true,
 tags: [],
 createdOn: new Date(),
 discount: undefined,
 getLabel() {
    return `Created on ${this.createdOn.toDateString()}`;
  }

}


let string = JSON.stringify(product);
console.log(string);

let parse = JSON.parse(string);
console.log(parse);

/*
After JSON.stringify -> JSON.parse:
 getLabel(): DROPPED. JSON can't store functions, so stringify omits it.
 discount: DROPPED. Its value was undefined, and JSON has no undefined type
  (undefined properties are skipped entirely, not turned into null).
 createdOn: now a STRING, not a Date. Date has toJSON(), so stringify saved
  it as an ISO string; parse can't know it was a Date, so it stays a string.
  Revive with: parse.createdOn = new Date(parse.createdOn);
*/