import Child from "./Child";
import { UserContext } from "./UserContext";

function AppContext() {
    
    const username = "hellen";
    
    return (
        <div>
            <h2>AppContext Component</h2>
            {/* Provide the data to the context */}
            <UserContext.Provider value={username}>
                <Child/>
            </UserContext.Provider>
        </div>
    );
}

export default AppContext;