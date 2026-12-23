import SimpleInterest from "./SimpleInterest";
import withInterestCalculator from "./withInterestCalculator";

const InterestCalculator = withInterestCalculator(SimpleInterest);

function AppCalcHoc() {
    return (
        <InterestCalculator
            principal={10000}
            rate={5}
            time={2}
        />
    );
}

export default AppCalcHoc;