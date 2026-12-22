import React, { Component } from "react";

class CounterClass extends Component{

    constructor(props){
        super(props);
        this.state = {
            count : 0,
        };
    }

    increment = () => {
        this.setState({ count: this.state.count + 1 });
    };

    decrement = () => {
        this.setState({ count: this.state.count - 1 });
    };

    reset = () => {
        this.setState({ count: 0 });
    };

    render(){
        return(
        <div>
            <h2>Class Component counter</h2>
            <h3> Counter {this.state.count}</h3>
            <button onClick={this.increment}> Increment</button>
            <button onClick={this.decrement}> Decrement</button>
            <button onClick={this.reset}> reset</button>
        </div>
    )
    }

}
export default CounterClass