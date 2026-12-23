// import logo from './logo.svg';
import './App.css';
import Welcome from "./components/Welcome/Welcome";
import LoginStyling from "./components/LoginStyling/LoginStyling";
import Login from "./components/Login/Login";
import CounterIssue from "./components/CounterIssue/CounterIssue"
import CounterClass from "./components/CounterClass/CounterClass"
import AppCalcHoc  from './components/Calculator/AppCalcHoc';

function App() {
  return (
    <div className="App">
    {/* <h2>HomePage</h2>
    <Welcome></Welcome>
    <LoginStyling></LoginStyling>
    <Login username="admin" password="whateverpassword"></Login>

    <br></br>

    <CounterIssue />

    <CounterClass /> */}

      <AppCalcHoc />




    </div>
  );
}

export default App;