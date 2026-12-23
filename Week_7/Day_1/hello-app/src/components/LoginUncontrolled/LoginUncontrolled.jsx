import {useRef} from 'react';

function LoginUncontrolled() {
    
    // Create two references to refer to DOM elements, which doesn't have any reference yet
    const usernameRef = useRef(null);
    const passwordRef = useRef(null);
    
    const handleSubmit = (e) => {
        e.preventDefault();
        // Refer to the DOM element {usernameRef} which is pointing to the username input DOM element, and get it's current value
        const username = usernameRef.current.value;
        const password = passwordRef.current.value;
        alert(`Logged in with username ${username} and password ${password}`);
    }

    return (
        <div>
            <h2>Login - Uncontrolled Form</h2>
            <form onSubmit={handleSubmit}>
                <div>
                    <label>Username:</label>
                    <input type="text"
                        placeholder="Enter your username"
                        ref={usernameRef}
                    />
                </div>
                <br />
                <div>
                    <label>Password:</label>
                    <input type="text" 
                    placeholder="Enter your password" 
                    ref={passwordRef}
                />
                </div>
                <br/>
                <button type="submit">Submit</button>
            </form>
        </div>
    );
}

export default LoginUncontrolled;