// This HOC function, WIthMessage, is returning a component
// Accepts a component as an argument
function WithMessage(WrappedComponent) {

    return function EnhancedComponent() {
        return (
            <div>
                <h1>Welcome to React, Johnny</h1>
                <WrappedComponent/>
            </div>
        );
    }
}

export default WithMessage;