
function withInterestCalculator(WrappedComponent){

    return function EnhancedComponent({principal,rate,time}){
        const interest = (principal * rate * time) / 100;
        return <WrappedComponent interest={interest} />;

    }


}
export default withInterestCalculator;