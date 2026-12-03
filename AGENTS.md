# AI Agent Instructions — The Halls of 7800

## Project Environment
- Use Java 17, Maven, JUnit 5, and the existing project structure.
- Follow existing coding conventions and review relevant source files and documentation before making changes.

## Development Guidelines
- Work on one approved task or GitHub Issue at a time.
- Keep changes focused, readable, and maintainable. Avoid unrelated modifications.
- Preserve existing functionality unless a change is explicitly required.
- Investigate the root cause of defects before implementing fixes.

## Testing and Quality Assurance
- Add or update JUnit tests for defect fixes, new functionality, and significant behavior changes.
- Apply boundary-value analysis, input-space partitioning, structural testing, and combinatorial testing where appropriate.
- Use deterministic test inputs and random seeds where practical.
- Run `./mvnw -B clean test` to verify changes.
- Review JaCoCo coverage, PIT mutation testing, and SpotBugs findings where relevant.
- Do not remove, disable, or weaken tests merely to make a build pass.
- Compare quality improvements against `QUALITY_BASELINE.md` using comparable measurements.

## GitHub Workflow
- Associate significant changes with relevant GitHub Issues.
- Use clear commit messages and reference Issue numbers where appropriate.
- Document the changes made and the evidence used to verify them.
- Close Issues only after their changes have been verified.

## AI Oversight and Verification
- Divide tasks into manageable steps and obtain user approval before advancing to the next step.
- Explain significant changes, assumptions, risks, and testing results concisely.
- Report failed tests, unresolved findings, and verification limitations accurately. Never fabricate results.
- Obtain user approval before major architectural changes or committing, pushing, or merging changes.
- The developer is responsible for reviewing and accepting all AI-generated work.
- Update these instructions as project requirements and quality practices evolve.
