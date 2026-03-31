@echo off
echo Running SonarQube Analysis...
call mvnw.cmd clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:sonar ^
  -Dsonar.projectKey=FounderLink ^
  -Dsonar.projectName="FounderLink" ^
  -Dsonar.host.url=http://localhost:9000 ^
  -Dsonar.token=sqp_b941ea55e6d1ce1a48b7b689ccfdde31e8273c50 ^
  -DskipTests

echo SonarQube Analysis Completed.
pause
