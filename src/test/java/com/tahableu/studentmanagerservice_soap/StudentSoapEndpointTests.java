package com.tahableu.studentmanagerservice_soap;

import com.tahableu.studentmanagerservice_soap.student.Student;
import com.tahableu.studentmanagerservice_soap.student.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentSoapEndpointTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void setup() {
        studentRepository.deleteAll();
    }

    @Test
    void addStudentStoresStudentInDatabase() {
        String payload = """
                <ws:addStudentRequest xmlns:ws="http://tahableu.com/studentmanager/ws">
                    <ws:name>Taha</ws:name>
                    <ws:email>taha@example.com</ws:email>
                </ws:addStudentRequest>
                """;

        ResponseEntity<String> response = restTemplate.postForEntity(url(), soapEnvelope(payload), String.class);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).contains("<ws:name>Taha</ws:name>");
        assertThat(response.getBody()).contains("<ws:email>taha@example.com</ws:email>");
        assertThat(studentRepository.count()).isEqualTo(1);
    }

    @Test
    void getStudentByIdReturnsExpectedStudent() {
        Student student = studentRepository.save(new Student("Sami", "sami@example.com"));

        String payload = """
                <ws:getStudentByIdRequest xmlns:ws="http://tahableu.com/studentmanager/ws">
                    <ws:id>%d</ws:id>
                </ws:getStudentByIdRequest>
                """.formatted(student.getId());

        ResponseEntity<String> response = restTemplate.postForEntity(url(), soapEnvelope(payload), String.class);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).contains("<ws:id>" + student.getId() + "</ws:id>");
        assertThat(response.getBody()).contains("<ws:name>Sami</ws:name>");
        assertThat(response.getBody()).contains("<ws:email>sami@example.com</ws:email>");
    }

    @Test
    void getAllStudentsReturnsAllSavedStudents() {
        studentRepository.save(new Student("Ali", "ali@example.com"));
        studentRepository.save(new Student("Nour", "nour@example.com"));

        String payload = """
                <ws:getAllStudentsRequest xmlns:ws="http://tahableu.com/studentmanager/ws"/>
                """;

        ResponseEntity<String> response = restTemplate.postForEntity(url(), soapEnvelope(payload), String.class);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).contains("<ws:name>Ali</ws:name>");
        assertThat(response.getBody()).contains("<ws:name>Nour</ws:name>");
    }

    private HttpEntity<String> soapEnvelope(String payload) {
        String soapBody = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
                    <soapenv:Header/>
                    <soapenv:Body>
                        %s
                    </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(payload);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_XML);
        return new HttpEntity<>(soapBody, headers);
    }

    private String url() {
        return "http://localhost:" + port + "/ws";
    }
}
