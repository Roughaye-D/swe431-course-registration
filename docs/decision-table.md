# Enrollment decision table

Conditions are checked in this order in `enroll()`. Y = condition true, N = condition false, - = not evaluated.

| Condition | R1 | R2 | R3 | R4 | R5 | R6 |
|---|---|---|---|---|---|---|
| C1 Student is active | N | Y | Y | Y | Y | Y |
| C2 All prerequisites completed | - | N | Y | Y | Y | Y |
| C3 Enrolled credits + course credits are at most 18 | - | - | N | Y | Y | Y |
| C4 Not already enrolled or waitlisted | - | - | - | N | Y | Y |
| C5 A seat is free | - | - | - | - | Y | N |
| **Result** | REJECTED_INACTIVE | REJECTED_PREREQUISITES | REJECTED_CREDIT_LIMIT | REJECTED_DUPLICATE | ENROLLED | WAITLISTED |

| Rule | Test |
|---|---|
| R1 | `inactiveStudentIsRejected` |
| R2 | `studentMissingOnePrerequisiteIsRejected` |
| R3 | `studentOneCreditOverTheLimitIsRejected` |
| R4 | `duplicateEnrollmentIsRefused` |
| R5 | `eligibleStudentIsEnrolled`, `lastFreeSeatEnrollsStudent`, `studentReachingExactlyTheCreditLimitIsEnrolled` |
| R6 | `fullCourseSendsStudentToWaitlist` |

The full table would have 32 combinations. The six rules cover all of them.

# Control-flow graph of `enroll()`

Picture: `CFG-enroll.svg`. The method has five decisions, so there are 5 + 1 = 6 independent paths.

| Path | Nodes | Result | Test |
|---|---|---|---|
| P1 (normal case) | 1-2-4-6-8-10-11-13 | ENROLLED | `eligibleStudentIsEnrolled` |
| P2 (flip D1) | 1-2-3-13 | REJECTED_INACTIVE | `inactiveStudentIsRejected` |
| P3 (flip D2) | 1-2-4-5-13 | REJECTED_PREREQUISITES | `studentMissingOnePrerequisiteIsRejected` |
| P4 (flip D3) | 1-2-4-6-7-13 | REJECTED_CREDIT_LIMIT | `studentOneCreditOverTheLimitIsRejected` |
| P5 (flip D4) | 1-2-4-6-8-9-13 | REJECTED_DUPLICATE | `duplicateEnrollmentIsRefused` |
| P6 (flip D5) | 1-2-4-6-8-10-12-13 | WAITLISTED | `fullCourseSendsStudentToWaitlist` |

All six paths are feasible. Format and existence failures throw inside the helper calls and are covered by Roughaye's tests.
