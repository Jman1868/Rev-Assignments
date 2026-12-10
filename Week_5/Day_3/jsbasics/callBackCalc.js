function add(a,b){
    return a+b;
}

function subtract(a,b){
    return a-b;
}

function mulitply(a,b){
    return a*b;
}

function divide(a,b){
    return a/b;
}


function calculator(a,b,callback){
    let operator;

    if(callback.name=="add"){
        operator="+";
    }
    if(callback.name=="subtract"){
        operator="-";
    }
    if(callback.name=="mulitply"){
        operator="*";
    }
    if(callback.name=="divide"){
        operator="/";
    }

    console.log(a, operator,b + " = ",callback(a,b));

}

//Add

calculator(1,2, add);
calculator(5,1, subtract);
calculator(3,2, mulitply);
calculator(6,2, divide);