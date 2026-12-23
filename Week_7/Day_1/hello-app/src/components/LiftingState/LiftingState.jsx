function LoginLiftingState(props) {
    return (
        <div>
            <h2>Login Lifting State Component</h2>
            <input type="text"
                value={props.username}
                onChange={(e) => props.setUsername(e.target.value)}
                placeholder="Enter username"
                />
        </div>
    );
}

export default LoginLiftingState;