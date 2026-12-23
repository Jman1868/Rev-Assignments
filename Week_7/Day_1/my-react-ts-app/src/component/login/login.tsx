
import React from "react";

// Define the structure and types of the props
// that the Login component expects to receive.
interface LoginProps {
    username: string;
    password: string;
}

// Functional React component.
// Destructure username and password from the props object.
// LoginProps ensures both properties must be strings.
function Login({ username, password }: LoginProps) {

    return (
        <>
            <div>
                <h1>Login Component</h1>

                {/* Display the username received through props */}
                Username
                <input
                    type="text"
                    value={username}
                    readOnly
                />

                <br />

                {/* Display the password received through props */}
                Password
                <input
                    type="password"
                    value={password}
                    readOnly
                />
            </div>

            <br />

            {/* Standard HTML buttons instead of Bootstrap buttons */}
            <button type="button">
                Login
            </button>

            <br />

            <button type="button">
                Sign in
            </button>

            <br />

            <button type="button">
                Register
            </button>

            <br />

            <div>
                Thanks to Connect
            </div>
        </>
    );
}

// Export the component so other files can import it.
export default Login;
