import {useState} from 'react';

function LoginControl() {

    const [username, setUsername] = useState('someUsername');
    const [password, setPassword] = useState('somePassword');

    const handleSubmit = (e) => {
        e.preventDefault();
        alert(`Logged in with username: ${username}, password: ${password}`);
    }

    const handleUsernameChange = (e) => {
        setUsername(e.target.value);
    }

    const handlePasswordChange = (e) => {
        setPassword(e.target.value);
    }

    // Declare state variables

    return (
        <div>
            <h2>Login - Controlled Form</h2>
            <form onSubmit={handleSubmit}>
                <div>
                    <label>Username:</label>
                    {/* Populate the input data with the state variable */}
                    {/* Values are controlled by state variables, hence 'controlled' component */}
                    <input type="text"
                        placeholder="Enter your username"
                        value={username}
                        onChange={handleUsernameChange}
                    />
                </div>
                <br />
                <div>
                    <label>Password:</label>
                    <input type="text" 
                    placeholder="Enter your password" 
                    value={password}
                    onChange={handlePasswordChange}
                />
                </div>
                <br/>
                <button type="submit">Submit</button>
            </form>
        </div>
    );
}

export default LoginControl;