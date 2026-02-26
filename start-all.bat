@echo off
echo Starting Eureka Server...
start cmd /k "cd eureka-server && mvn clean spring-boot:run"

timeout /t 15

echo Starting ms-books-catalogue...
start cmd /k "cd ms-books-catalogue && mvn clean spring-boot:run"

timeout /t 15

echo Starting ms-books-payments...
start cmd /k "cd ms-books-payments && mvn clean spring-boot:run"

timeout /t 15

echo Starting ms-books-search...
start cmd /k "cd ms-books-search && mvn clean spring-boot:run"

timeout /t 15

echo Starting api-gateway...
start cmd /k "cd api-gateway && mvn spring-boot:run"

echo All services started (Eureka, catalogue, payments, api-gateway).
