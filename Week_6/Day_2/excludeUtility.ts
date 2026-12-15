type Status = "PENDING" | "APPROVED" | "REJECTED" | "CANCELLED";

type ActiveStatus = Exclude<Status, "CANCELLED">;

let status1 : ActiveStatus = "PENDING";
let status2 : ActiveStatus = "REJECTED";

// Not allowed, CANCELLED not included in ActiveStatus
//let status3 : ActiveStatus = "CANCELLED";