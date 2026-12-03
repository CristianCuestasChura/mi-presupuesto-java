# Evidence guide for the practice report

Use real screenshots from your own computer and GitHub. Do not fabricate installation, execution or CI results. The repository implementation was prepared before local cloning; describe that sequence truthfully rather than presenting later screenshots as the original development chronology.

1. Cover: complete name, identity card, degree, subject, instructor, teaching assistant and date. Do not commit identity card numbers to the public repository.
2. Tools: list purpose and actual installed versions.
3. Environment: capture java -version, mvn -version, git --version and editor configuration.
4. Project: inspect pom.xml, dependency installation, config/checkstyle.xml, .gitignore and initial commit. Explain the actual setup.
5. GitHub: show the repository, clone command and git log --oneline.
6. Design: show the four packages and the diagram in README.
7. Development: inspect each of the seven stages in the assignment; capture relevant code and real corresponding execution or tests. Use Git history as evidence of the actual implementation stages.
8. Quality: capture mvn test, mvn spotless:check, mvn checkstyle:check, mvn -Dtest=ArchitectureTest test and the actual GitHub Actions result.
9. Running application: demonstrate all four use cases, 74% and exceeded alerts, zero and over-maximum rejection, invalid category, future date, text and JSON outputs, and persistence after exiting and reopening.
10. Final repository: capture commits and the rendered English README.
11. Questionnaire: answer the five assignment questions in your own words based on the implementation and what you learned.

Every screenshot should be legible and include the clock or an identifying element on your own system. Use the required PDF filename: Practica1_Apellido_Nombre.pdf.

## Web extension evidence

Record the later commits that add Spring Boot, REST, dashboard and HTTP tests. Capture the server starting on localhost, the browser dashboard, the four use cases and both report formats. Include a restart demonstration using the same SQLite file. The console remains available; both interfaces use the same core. Describe the actual order of the changes and do not present the web extension as part of the original console implementation.
