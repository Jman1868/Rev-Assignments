function isValidJson(text){

try {
    JSON.parse(text);
    console.log("Valid Json");
    return true;
} catch (error) {
    console.log(error)
    return false
}


}

isValidJson('{"name": "Asha", "age": 25}');

//{'name': 'Asha'}	Strings must use double quotes — single quotes aren't valid JSON
//{"name": "Asha", "age": 25,}	No trailing commas allowed after the last member
//{name: "Asha"}	Keys must be double-quoted — unquoted identifiers are invalid