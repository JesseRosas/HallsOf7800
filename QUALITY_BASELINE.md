# Task 1 – Initial Software Quality Baseline

## Initial Quality Metrics

The following metrics establish the initial baseline for The Halls of 7800 before any software quality improvements are made.

| Metric | Initial Value |
|---|---:|
| Production Java classes/source files | 125 |
| JUnit test files | 12 |
| Test utility files | 1 |
| Total `@Test` methods | 14 |
| Total statements | 6,244 |
| Total functions | 1,168 |
| Total branches | 3,228 |
| Statement coverage | 2,032 / 6,244 (32.54%) |
| Function coverage | 428 / 1,168 (36.64%) |
| Branch coverage | 665 / 3,228 (20.60%) |
| Overall coverage (VS Code aggregate) | 29.37% |
| Reported bugs | 5 |

The test directory contains 13 Java files, including the `ScriptedRng.java` file. The measurements above establish the baseline prior to any modifications or implementations. Measurements all taken directly from JaCoCo.

## Reported Bugs

The following five bugs are documented in `BUGS.md` and describe problems reported by beta users.

1. **Shield doesn't stop poison:** Players can become poisoned even when a shield completely absorbs an enemy attack, causing health loss despite taking no direct damage.
2. **Lost gold buying from Conover:** Attempting to purchase armor with a full inventory deducts the player's gold and removes the item from the shop without giving the player the item.
3. **Archivist only counts one requirements page:** Three requirements pages stacked in the player's inventory are counted as one, preventing the player from completing the quest.
4. **Continue loads an incorrect game state:** Continuing a saved game may restore an incorrect player position, health or monster state instead of restoring the game exactly as it was saved.
5. **Trapdoor bypasses a guardian:** Players can fall through a hidden trapdoor to the next floor without defeating the current floor's guardian, bypassing a required progression mechanic.

## Initial PIT Mutation Testing Results

The PIT 1.30.1 HTML report supplied for Task 2 recorded the following results.

| Metric | Initial Value |
|---|---:|
| Classes analyzed | 114 |
| Total mutations | 5,196 |
| Mutations killed | 442 |
| Mutations not killed | 4,754 |
| Mutation coverage | 442 / 5,196 (9%) |
| Line coverage | 1,749 / 6,005 (29%) |
| Test strength | 442 / 1,115 (40%) |

The tests killed 9% of all mutations and 40% of mutations in code they exercised. This indicates gaps in both the code the suite reaches and its ability to detect behavior changes in covered code. The lowest test strength among packages with covered mutations was in `progression` (5%, 1 / 22), `quest` (6%, 1 / 18), and `gen` (11%, 23 / 216). PIT displays 100% test strength for `app`, `ui`, and `ui.audio` because each had zero covered mutations (0 / 0).

## Initial SpotBugs Static Analysis Results

The SpotBugs 4.10.4 report supplied for Task 2 analyzed 172 classes across 14 packages and 8,729 lines of code. It recorded 48 warnings (0 high priority and 48 medium priority), a density of 5.50 warnings per 1,000 lines of non-commenting source statements.

| Warning type | Count | What it indicates |
|---|---:|---|
| Bad practice | 24 | Constructor exceptions may leave objects partially initialized. |
| Malicious code vulnerability | 21 | Returning or storing references to mutable objects may expose internal state to unintended changes. |
| Dodgy code | 3 | Catching `NullPointerException`, casting after integer division, and checking oddness in a way that fails for negative values warrant review. |

## Overall Quality Assessment and Areas for Improvement

The GitHub Actions workflow runs JUnit, JaCoCo, PIT, and SpotBugs. With only 14 test methods across 125 Java source files, the current test suite is limited relative to the size of the application. Statement coverage is 32.54%, function coverage is 36.64%, and branch coverage is 20.60%. Branch coverage is the weakest of these metrics, indicating that many decision outcomes remain untested. The PIT results show that most mutations in covered code also escaped detection. The five reported bugs indicate weaknesses in gameplay reliability and state management. SpotBugs identifies potential weaknesses in object initialization, encapsulation, and edge-case handling. Each warning requires review to establish whether it represents a defect and what impact it has.

Coverage varies substantially across packages: `ui` has 0.00% coverage, `util` has 77.40%, and `world` has 65.87% (VS Code aggregate coverage). Classes such as `LineOfSight.java` and `Trap.java` have no recorded coverage. These provide opportunities for targeted testing, with priority given to important gameplay logic.

Areas for improvement include:

- Expand the JUnit test suite to improve statement, branch and function coverage.
- Investigate and resolve reported bugs, adding regression tests to prevent recurrence.
- Use boundary-value analysis and input-space partitioning to test normal, invalid and edge-case inputs.
- Review surviving mutations in `progression`, `quest`, and `gen` to identify missing scenarios and assertions.
- Track JaCoCo coverage, PIT test strength, and SpotBugs warnings in continuous integration.
- Review SpotBugs findings for runtime impact, prioritizing mutable state exposure in `GameSession` and checking whether the flagged edge cases are reachable.
- Investigate additional weaknesses in combat, inventory, quest progression and save/load functionality.

These initial metrics will be used to guide quality improvements and compare the original application with the final version in Task 8.
