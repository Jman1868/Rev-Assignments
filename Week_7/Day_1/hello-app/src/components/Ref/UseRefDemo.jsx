import {useRef, useEffect} from 'react';

function UseRefDemo() {

    const iElement = useRef(null);

    // focus the element with ref iElement as soon as the component is rendered
    useEffect(() => {
        iElement.current.focus();
    })

    return (
        <div>
            <p>Username: </p>
            <input type="text" ref={iElement}/>
            <button onClick={() => iElement.current.focus()}>Focus Input</button>
        </div>
    );
}

export default UseRefDemo;