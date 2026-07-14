# ExamTrack

ExamTrack is a web application for tracking exam study progress and study goals. Its main features are:

 - Defining courses which the user studies.
 - Saving exam dates.
 - Saving topics that will appear on an exam.
 - Defining study goals – dates on which an exam topic should be studied.
 - Storing exam grades.

## For Developers

See the `DEVELOPMENT.md` file for development instructions, tips and tricks.

Static code analysis is handled by SonarQube via the Gradle plugin. The CI runs .**/gradlew sonar**; 
the job fails if the gate fails, and the Sonar dashboard URL is written to the artifacts of the `check` job
