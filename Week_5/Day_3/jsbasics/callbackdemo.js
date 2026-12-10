function hello(){
    console.log("hello");
}

function process(callback){
    console.log("Process Started");
    callback();
}

process(hello);