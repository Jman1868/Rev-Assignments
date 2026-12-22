function CounterIssue(){
    let count = 0;

    function increment(){
        count++;
        console.log(count);
    }

    return(

        <div>

            <h2>{count}</h2>
            <button onClick={increment}>Click me</button>
            
        </div>



    );
}

export default CounterIssue;