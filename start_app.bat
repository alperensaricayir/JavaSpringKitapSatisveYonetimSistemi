@echo off
cd JavaSpringProjesiAlperen
start "Spring Boot" mvnw spring-boot:run
start "Browser" http://localhost:8091/