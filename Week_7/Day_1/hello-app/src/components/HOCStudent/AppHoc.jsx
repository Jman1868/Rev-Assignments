import Student from "./Student";
import WithMessage from "./WithMessage";

const EnahncedStudent = WithMessage(Student);

function AppHoc() {
    return (
        <div>
            <h2>Higher Order Component Demo</h2>
            <EnahncedStudent/>
        </div>
    );
}

export default AppHoc;