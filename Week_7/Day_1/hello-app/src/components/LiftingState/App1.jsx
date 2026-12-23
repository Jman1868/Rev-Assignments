import {useState} from 'react';
import LoginLiftingState from './LiftingState';
import Welcome from './Welcome';
// {} are used when importing a non-default export

function App1() {
    const [username, setUsername] = useState("david");
    
    return (
        <div>
            <h2>My App1 Component</h2>
            <LoginLiftingState username={username} setUsername={setUsername}/>
            <Welcome username={username}/>
        </div>
    );
}

export default App1;