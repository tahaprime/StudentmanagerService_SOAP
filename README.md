# Student SOAP Service (Spring Boot)

This project exposes a SOAP API to:

- add a new student
- get student information by ID
- list all students in the database

Student model fields:

- `id`
- `name`
- `email`

## Tech stack

- Spring Boot
- Spring Web Services (SOAP)
- Spring Data JPA
- H2 in-memory database

## WSDL

When the app is running, WSDL is available at:

- `http://localhost:8080/ws/students.wsdl`

## Run

```powershell
.\mvnw.cmd spring-boot:run
```

## Test

```powershell
.\mvnw.cmd test
```

## Example SOAP requests

### Add Student

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:ws="http://tahableu.com/studentmanager/ws">
   <soapenv:Header/>
   <soapenv:Body>
      <ws:addStudentRequest>
         <ws:name>Taha</ws:name>
         <ws:email>taha@example.com</ws:email>
      </ws:addStudentRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

### Get Student By ID

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:ws="http://tahableu.com/studentmanager/ws">
   <soapenv:Header/>
   <soapenv:Body>
      <ws:getStudentByIdRequest>
         <ws:id>1</ws:id>
      </ws:getStudentByIdRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

### Get All Students

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:ws="http://tahableu.com/studentmanager/ws">
   <soapenv:Header/>
   <soapenv:Body>
      <ws:getAllStudentsRequest/>
   </soapenv:Body>
</soapenv:Envelope>
```

