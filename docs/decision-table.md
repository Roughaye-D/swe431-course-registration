# Enrollment decision table

Conditions are checked in this order in `enroll()`. Y = condition true, N = condition false, - = not evaluated.

| Condition | R1 | R2 | R3 | R4 | R5 |
|---|---|---|---|---|---|
| C1 Student is active | N | Y | Y | Y | Y |
| C2 All prerequisites completed | - | N | Y | Y | Y |
| C3 Not already enrolled or waitlisted | - | - | N | Y | Y |
| C4 A seat is free | - | - | - | Y | N |
| **Result** | REJECTED_INACTIVE | REJECTED_PREREQUISITES | REJECTED_DUPLICATE | ENROLLED | WAITLISTED |

| Rule | Test |
|---|---|
| R1 | `inactiveStudentIsRejected` |
| R2 | `studentMissingOnePrerequisiteIsRejected` |
| R3 | `duplicateEnrollmentIsRefused` |
| R4 | `eligibleStudentIsEnrolled`, `lastFreeSeatEnrollsStudent` |
| R5 | `fullCourseSendsStudentToWaitlist` |

The full table would have 16 combinations. The five rules cover all of them.

# Control-flow graph of `enroll()`

Picture: `CFG-enroll.svg`. E = 14, N = 11, P = 1, so V(G) = E - N + 2P = 5 (four decisions, 4 + 1).

| Path | Nodes | Result | Test |
|---|---|---|---|
| P1 (baseline) | 1-2-4-6-8-9-11 | ENROLLED | `eligibleStudentIsEnrolled` |
| P2 (flip D1) | 1-2-3-11 | REJECTED_INACTIVE | `inactiveStudentIsRejected` |
| P3 (flip D2) | 1-2-4-5-11 | REJECTED_PREREQUISITES | `studentMissingOnePrerequisiteIsRejected` |
| P4 (flip D3) | 1-2-4-6-7-11 | REJECTED_DUPLICATE | `duplicateEnrollmentIsRefused` |
| P5 (flip D4) | 1-2-4-6-8-10-11 | WAITLISTED | `fullCourseSendsStudentToWaitlist` |

All five paths are feasible. Format and existence failures throw inside the helper calls and are covered by Roughaye's tests.
