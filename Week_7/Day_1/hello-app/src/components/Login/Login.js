import Button from 'react-bootstrap/Button';
import './login.css'

const Login = ({ username, password }) => {
  return (
    <>
      <div>
        <h1>Login Component</h1>
        Username <input type="text" value={username} />
        <br />
        Password <input type="text" value={password} />
      </div>

        <br></br>
      <Button variant="primary">Login</Button>
      <br></br>
      <Button variant="success">Sign in</Button>  
      <br></br>
      <Button variant="warning">Register</Button>
        <br></br>
      <div className="red-text large-text">Thanks to Connect</div>




    </>
  );
};

export default Login;