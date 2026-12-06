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

Picture: `CFG-enroll.svg`. Each circle is a block of code. B, D, F, H and J are the five decisions D1 to D5, and C, E, G and I are the four rejections. K is ENROLLED, L is WAITLISTED and M is the exit. The method has five decisions, so there are 5 + 1 = 6 independent paths.

| Path | Nodes | Result | Test |
|---|---|---|---|
| P1 (normal case) | A-B-D-F-H-J-K-M | ENROLLED | `eligibleStudentIsEnrolled` |
| P2 (flip D1) | A-B-C-M | REJECTED_INACTIVE | `inactiveStudentIsRejected` |
| P3 (flip D2) | A-B-D-E-M | REJECTED_PREREQUISITES | `studentMissingOnePrerequisiteIsRejected` |
| P4 (flip D3) | A-B-D-F-G-M | REJECTED_CREDIT_LIMIT | `studentOneCreditOverTheLimitIsRejected` |
| P5 (flip D4) | A-B-D-F-H-I-M | REJECTED_DUPLICATE | `duplicateEnrollmentIsRefused` |
| P6 (flip D5) | A-B-D-F-H-J-L-M | WAITLISTED | `fullCourseSendsStudentToWaitlist` |

All six paths are feasible. Format and existence failures throw inside the helper calls and are covered by Roughaye's tests.
