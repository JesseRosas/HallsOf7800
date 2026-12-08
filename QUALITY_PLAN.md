# Quality Improvement Plan — The Halls of 7800

## Purpose

Task 3 establishes the priorities for subsequent software quality improvements using the initial measurements in `QUALITY_BASELINE.md`, beta-user bug reports, and GitHub Issues. Priorities are based on severity, likelihood, quality impact, and implementation effort, and may change as further evidence becomes available.

## Reported Bug Priorities

| Reported bug | Priority | Rationale | Status |
|---|---|---|---|
| Continue loads incorrect game state | High | Incorrect restoration can compromise player progress and save reliability. | Planned |
| Lost gold buying from Conover | High | Failed purchases can deduct gold without providing an item. | Planned |
| Archivist incorrectly counts stacked pages | High | Incorrect counting prevents quest completion. | Planned |
| Trapdoor bypasses guardian | Medium | Players can bypass intended floor progression requirements. | Planned |
| Shield does not stop poison | Medium | Fully absorbed attacks can incorrectly apply poison. | Resolved early in commit `8aff36f`; counts toward Task 6. |

Verify each remaining fix through regression testing and document the evidence in its corresponding GitHub Issue.

## Testing Priorities

The initial suite contains 14 test methods. Initial PIT mutation coverage is 9%, indicating substantial opportunities to improve both test reach and effectiveness.

| Priority | Packages | Rationale |
|---|---|---|
| High | `quest`, `progression`, `engine`, `combat`, `persist`, `item` | Core gameplay and state management; low coverage or mutation effectiveness. Quest and progression each have only 1% mutation coverage. |
| Medium | `gen`, `entity`, `effect` | Important supporting behavior; generation and entity tests show particularly weak mutation effectiveness. |
| Low | `world`, `util` | Comparatively stronger line coverage; investigate specific weaknesses where warranted. |

### Proposed Quality Targets

| Metric | Initial baseline | Target |
|---|---:|---:|
| Statement coverage | 32.54% | 50% |
| Branch coverage | 20.60% | 35% |
| Function coverage | 36.64% | 50% |
| PIT mutation coverage | 9% | 20% |
| PIT test strength | 40% | 60% |

These are working goals, not mandatory requirements or CI thresholds. Use boundary-value analysis (BVA), input-space partitioning (ISP), structural testing, combinatorial testing where appropriate, mutation-guided testing, and regression testing. Prioritize meaningful assertions over coverage alone.

## SpotBugs Priorities

The initial analysis identified 48 medium-priority warnings and no high-priority warnings. The priorities below reflect proposed engineering priorities, not SpotBugs severity ratings.

| Warning type | Count | Priority | Rationale |
|---|---:|---|---|
| EI — Exposed internal representation | 12 | High | Mutable internal state may be modified unintentionally. |
| EI2 — Externally mutable objects | 6 | High | Weakens encapsulation and control of object state. |
| MS — Mutable static fields | 3 | High | Unintended modifications may affect shared dungeon layouts. |
| DCN — Catching NullPointerException | 1 | Medium | May conceal programming errors. |
| ICAST — Integer division precision loss | 1 | Medium | May produce inaccurate calculations. |
| IM — Incorrect odd-number check | 1 | Medium | May mishandle negative inputs. |
| CT — Constructor exceptions | 24 | Low | May reflect intentional validation; investigate before changing behavior. |

Warnings are potential weaknesses, not confirmed defects. Investigate relevant findings, verify changes with tests, and document justified decisions to retain warnings.

## Implementation Roadmap

| Task | Planned work |
|---|---|
| 4 — New SQA tool | Evaluate and integrate an additional tool or technique; use its findings to guide improvements. jqwik property-based testing selected and integrated.|
| 5 — Overall quality improvement | Expand the JUnit suite, investigate significant SpotBugs findings, and address relevant findings from the new tool. |
| 6 — Defect resolution | Resolve prioritized reported and discovered defects; review the completed shield fix and its regression protection. |
| 7 — Feature and Easter egg | Select one product feature and implement a small Easter egg, with appropriate verification and GitHub Issues. |
| 8 — Final quality assessment | Repeat comparable baseline measurements, evaluate improvements, and document remaining risks. |

## Engineering and Verification

Track significant work through GitHub Issues, follow `AGENTS.md`, and make focused commits referencing relevant Issues. Review AI-generated changes before acceptance. Run appropriate JUnit, JaCoCo, PIT, and SpotBugs checks, and close Issues only after verification. Preserve the original baseline for the final comparison and adjust this plan when new evidence justifies a change.

## Risk Assessment and Prioritization Method

To make prioritization consistent, quality improvement opportunities are evaluated using four considerations:

| Factor | Assessment criteria |
|---|---|
| Severity | How seriously the problem affects gameplay, reliability, or maintainability. |
| Likelihood | How likely the problem is to occur during normal or expected use. |
| Quality impact | How much the problem affects reliability, testability, maintainability, or overall software quality. |
| Implementation effort | The estimated effort and risk involved in addressing the problem. |

### Prioritization Guidelines

- **High priority:** Problems that threaten player progress, cause loss of resources or game state, prevent important gameplay functionality, or expose significant weaknesses in core software quality.
- **Medium priority:** Problems that affect specific gameplay scenarios or supporting functionality but have a more limited impact.
- **Low priority:** Minor issues with limited impact, cosmetic concerns, or findings that require additional investigation before changes are justified.

### Evidence-Based Decision Making

Priorities are based on the initial quality measurements, beta-user reports, existing test results, static-analysis findings, and investigation of the application.

Implementation effort is considered when planning the order of work, but high-impact reliability problems should not be ignored simply because they require more effort.

Priorities may be revised as defects are reproduced, additional tests are written, and new evidence becomes available.

### Traceability and Verification

Each significant improvement should be connected to a GitHub Issue describing the problem, its impact, and the expected outcome. Work should be considered complete only after appropriate testing or analysis provides evidence that the improvement is effective.

The initial quality baseline will remain unchanged so that final measurements can be compared against the original system.

## Additional Source Code Investigation

As part of the Task 3 investigation, the save and replay functionality was inspected by reviewing `RunRecord.java` and `ReplayRunner.java` in the `persist` package.

Two potential quality concerns were identified:

1. **RunRecord.java:** The `parse()` method accepts nonblank action strings without validating their format before adding them to the action list. This could allow malformed actions to be accepted when loading a run record.

2. **ReplayRunner.java:** The `replay(RunRecord record, int steps)` method uses `Math.min()` to limit the requested number of replay steps. Negative step counts result in no actions being replayed, while excessive step counts are silently capped at the available number of actions.

GitHub Issue #14 tracks the investigation into validation of saved-game replay actions.

### Quality Impact

These behaviors raise questions about input validation and error handling when processing saved-game and replay data.

Malformed action tokens may be accepted during parsing and only cause problems when replayed. Unexpected step counts may also produce results different from what a caller intended.

### Priority

**Medium — Further investigation required.**

These behaviors may be intentional, so they should not automatically be treated as confirmed defects.

### Planned Improvements

- Review existing tests for run-record parsing and replay.
- Investigate how malformed action tokens are handled.
- Determine the expected behavior for negative and excessive replay step counts.
- Apply boundary-value analysis.
- Add regression tests for any confirmed weaknesses.

### Verification

Any resulting changes should be verified using JUnit 5 regression tests. Existing save/load and replay behavior must continue to work correctly.

This investigation will be tracked through a GitHub Issue and used to inform future quality improvement priorities.

Task 4 — New SQA Tool: jqwik Property-Based Testing

Tool Selection

jqwik was selected as an additional software quality assurance tool because it provides property-based testing for Java applications. Unlike traditional unit tests that use a small number of manually selected inputs, jqwik automatically generates many different inputs to test whether a property consistently holds.

This is useful for The Halls of 7800 because the application processes different game seeds, player names, difficulties, and recorded actions.

Integration

jqwik version 1.9.3 was added to the Maven project as a test dependency in pom.xml.

A new property-based test class, RunRecordPropertyTest.java, was created in the persistence test package.

The test uses automatically generated values to verify that a RunRecord can be converted to text and parsed back into an equivalent record.

Testing Results

The property-based test was executed using:

.\mvnw.cmd clean test

Results:

jqwik generated 1,000 test cases.

All 1,000 property checks passed.

The complete project test suite passed 16 tests.

Zero failures and zero errors.

Maven reported BUILD SUCCESS.

Quality Benefits

Using jqwik provides additional testing beyond manually selected examples. Automatically generated inputs can help expose unexpected combinations and edge cases that traditional tests might overlook.

The new test provides regression protection for the save-and-parse behavior of run records.

Limitations and Future Work

The current property verifies that valid generated run records can be serialized and parsed back into equivalent records. It does not yet test malformed records or every possible invalid input.

Future work could expand property-based testing to cover invalid action strings, boundary conditions, and other persistence operations.

## Task 5 – Overall Software Quality Improvements

### Test Coverage and Regression Protection

The initial quality baseline identified limited automated test coverage as an area for improvement. To strengthen reliability and regression protection, four new JUnit test classes were added to the project.

The new test classes cover:

- `ConversationsTest.java` – tests NPC dialogue and quest-starting behavior.
- `ShopTest.java` – tests shop stock, pricing, buying, selling, and item labels.
- `QuestLogTest.java` – tests quest tracking, mutant kills, vault unlocks, and quest-related flags.
- `QuestTest.java` – tests quest states, progress boundaries, completion, and invalid transitions.

### Verification Results

The full test suite was executed using:

`.\mvnw.cmd clean test`

Results:
- 51 tests executed.
- 0 failures.
- 0 errors.
- 1,000 jqwik property checks passed.
- Maven reported BUILD SUCCESS.

### Coverage Improvements

JaCoCo was used to evaluate the impact of the additional tests.

The quest package instruction coverage increased from 21% in the earlier report to 57% after the additional Conversations, Shop, and QuestLog tests.

Quest package branch coverage increased from 7% to 33% over the same comparison.

The Shop class improved from 0% to 89% instruction coverage after adding ShopTest.

### Quality Benefits

These tests improve regression protection for important gameplay systems, especially NPC interactions, shop transactions, and quest progression.

They also provide stronger automated verification of normal behavior, boundary conditions, and invalid operations.

The improvements were selected based on the initial JaCoCo findings, which identified the quest package as an area with significant untested code.

### Remaining Limitations

Although coverage improved, some application code remains insufficiently tested. The project should continue to prioritize high-risk code paths and expand testing where additional evidence shows a meaningful quality benefit.

### Static Analysis Improvements – SpotBugs

SpotBugs initially reported 48 medium-priority findings.

Three findings were investigated and resolved:

1. **RoomDecorator.java:** Replaced the odd-number check using `% 2 == 1` with bitwise checks to handle negative values correctly.
2. **SymbolLegend.java:** Corrected integer division by casting to `double` before division to preserve decimal precision.
3. **CommandCodec.java:** Added explicit null and blank-token validation and removed the NullPointerException catch.

After these changes:
- Initial SpotBugs findings: 48
- Remaining SpotBugs findings: 45
- Three findings resolved.
- Full test suite: 51 tests passed, 0 failures, 0 errors.

The remaining findings were not all addressed because some require broader investigation and changes that could affect existing application behavior.


### Final JaCoCo Coverage Reassessment

After adding the new tests and quality improvements, the final JaCoCo report showed:

- Overall instruction coverage: 33% (baseline: 32.54%)
- Overall branch coverage: 22% (baseline: 20.60%)
- Quest package instruction coverage: 59%
- Quest package branch coverage: 37%

Instruction coverage improved by approximately 0.46 percentage points, and branch coverage improved by approximately 1.40 percentage points. The overall targets of 50% instruction coverage and 35% branch coverage were not achieved. However, the quest package showed meaningful improvement from the additional tests.

The results demonstrate progress, while identifying areas that still need additional testing.

## Task 6 – Defect Resolution

Three prioritized beta-user defects were investigated and resolved. Each fix was tracked through a GitHub Issue and verified with regression tests.

### Resolved Defects

**1. Conover Purchase Lost Gold — GitHub Issue #6**

- **Problem:** Purchasing an item with a full inventory deducted the player's gold even though the item could not be added.
- **Fix:** Updated `Shop.buy()` to check inventory capacity before deducting gold or removing shop stock.
- **Regression test:** Added `buyingWithFullInventoryDoesNotDeductGold` to `ShopTest.java`.
- **Result:** Failed purchases no longer deduct gold or remove shop stock.

**2. Archivist Miscounted Stacked Pages — GitHub Issue #7**

- **Problem:** The Archivist counted stacks of quest pages as one item instead of counting their individual quantities.
- **Fix:** Updated `QuestLog.countQuestItems()` to sum the quantities of matching quest items.
- **Regression tests:** Added tests covering stacked pages, multiple stacks, unrelated quest item types, and empty inventories in `QuestLogTest.java`.
- **Result:** Quest requirements now correctly count individual pages.

**3. Trapdoor Bypassed Guardian — GitHub Issue #8**

- **Problem:** Players could use a trapdoor to advance to the next floor while a boss guardian was still alive.
- **Fix:** Updated the trapdoor behavior in `Traps.java` to check `GameSession.livingBoss()` before allowing floor progression.
- **Regression tests:** Added tests in `TrapsTest.java` verifying that a living guardian blocks progression and that progression is allowed when no living guardian remains.
- **Result:** Players can no longer bypass a living boss guardian using a trapdoor.

### Verification Results

The complete test suite was executed using:

`.\mvnw.cmd clean test`

- 58 tests executed.
- 0 failures.
- 0 errors.
- 1,000 jqwik property checks passed.
- Maven reported `BUILD SUCCESS`.

All three defects were committed and their corresponding GitHub Issues were closed.

### Quality Impact

These fixes improve gameplay reliability, protect player resources, ensure quest requirements are counted correctly, and preserve intended dungeon progression. Regression tests provide protection against these defects returning in future changes.

### Feature – Throwable Potions (Option A)

Implemented Throwable Potions to allow players to throw potions at monsters using the existing Throw command.

**Feature Requirements:**

- Potions can be thrown from the player's inventory using the existing targeting and range rules.
- A successful throw consumes exactly one potion and takes one normal turn.
- Thrown potions always shatter, either on the target or where their flight is blocked.
- Harmful potions apply their corresponding status effects to the monster hit:
  - **Poison:** 6 turns at strength 2.
  - **Confusion:** 8 turns.
  - **Blindness:** 10 turns.
  - **Liquid fire:** Sets the monster on fire and ignites tall grass where the potion shatters.
- Beneficial potions are wasted when thrown.
- Existing monster immunities and status-effect rules are preserved.
- A harmful potion identifies its kind when it affects the visible target.
- Monsters hit by thrown potions become awake and hostile.
- Existing dart and missile throwing behavior remains unchanged.
- Save, continue, and replay behavior remains deterministic.

**Testing and Verification:**

Regression tests should verify potion throwing, potion effects, inventory consumption, monster reactions, and save/replay compatibility.

Record the actual Maven test results after verifying the implementation against the acceptance criteria.

**Quality Impact:**

This feature expands combat options while reusing existing throwing mechanics. Testing helps protect potion effects, inventory handling, monster behavior, and save/replay reliability.

### Easter Egg – Secret Movement Sequence

Implemented a hidden movement-sequence Easter egg in `GameSession.java`.

- **Secret sequence:** W, W, S, S, A, D, A, D.
- **Reward:** Grants the player 50 gold when the sequence is completed.
- **Activation:** Only successful player movement counts toward the sequence.
- **One-time reward:** The Easter egg can only be activated once per run.
- **Secret message:** Displays a message when the player successfully enters the sequence.
- **Testing:** Added a regression test in `GameSessionTest.java` verifying that the sequence awards 50 gold and cannot award the reward again.

**Verification Results:**
- 70 tests passed.
- 0 failures.
- 0 errors.
- 1,000 jqwik property checks passed.
- Maven reported `BUILD SUCCESS`.

**Quality Impact:** The Easter egg adds hidden gameplay content and a one-time reward. Automated regression testing verifies that the sequence works correctly and prevents duplicate rewards.


### Second Easter Egg – Secret Treasure Sequence

Implemented a second hidden movement-sequence Easter egg in `GameSession.java`.

- **Secret sequence:** A, A, D, D, W, S.
- **Reward:** Grants the player 25 gold when completed.
- **Activation:** Only successful player movement counts toward the sequence.
- **One-time reward:** The reward can only be claimed once per run.
- **Secret message:** Displays a message when the sequence is completed.
- **Testing:** Added a regression test in `GameSessionTest.java` verifying that the sequence awards 25 gold and cannot award the reward again.

**Verification Results:**
- 72 tests passed.
- 0 failures.
- 0 errors.
- 1,000 jqwik property checks passed.
- Maven reported `BUILD SUCCESS`.
**Quality Impact:**

- Improves player engagement by adding another hidden reward for exploration.
- Encourages players to experiment with movement and discover secret mechanics.
- Keeps the feature consistent with existing gameplay by using successful movement commands.
- Prevents repeated rewards through one-time activation.
- Adds regression coverage to help ensure the Easter egg continues working as intended.

### Task 8 – Final Software Quality Reassessment

#### Final Test Results

Ran `.\mvnw.cmd clean test` after completing the planned improvements.

- 75 tests passed.
- 0 failures.
- 0 errors.
- 0 skipped.
- 1,000 jqwik property checks passed.
- Maven reported `BUILD SUCCESS`.

#### Final Code Coverage

Generated the final JaCoCo report using the project's existing JaCoCo configuration.

| Metric | Initial Baseline | Final Result |
|---|---:|---:|
| Instruction Coverage | 32.54% | 46% |
| Branch Coverage | 20.60% | 42% |
| Method Coverage | 36.64% | 59% |

All three coverage measurements improved compared with the inherited version. Branch coverage increased by 21.40 percentage points, showing stronger testing of conditional behavior.

#### Remaining Quality Weaknesses

Despite the improvements, some areas remain under-tested:

- UI, UI Audio, and App packages have 0% instruction coverage.
- Persistence has 29% instruction coverage and 15% branch coverage.
- Engine has 52% instruction coverage and 39% branch coverage.
- Progression has 68% instruction coverage but only 32% branch coverage.

These areas deserve additional tests, particularly persistence and engine behavior because defects there can affect saved games and core gameplay.

#### Final Assessment

The project is in better testing condition than the inherited version. The test suite expanded from 14 initial test methods to 75 passing test executions, including property-based testing with jqwik. Code coverage improved across instructions, branches, and methods. Several reported and discovered defects were corrected, and regression tests were added to prevent their return.

Static analysis also improved: SpotBugs findings decreased from 48 to 45 after targeted fixes. However, remaining warnings and low-coverage packages show that further quality improvements are still needed.

Overall, the project demonstrates measurable improvement in software quality, stronger regression protection, and better validation of important gameplay and persistence behavior.