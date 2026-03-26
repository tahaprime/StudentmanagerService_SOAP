package com.tahableu.studentmanagerservice_soap.student;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Source;
import javax.xml.transform.dom.DOMSource;
import java.util.List;
import java.util.Optional;

@Endpoint
public class StudentEndpoint {

    private static final String NAMESPACE_URI = "http://tahableu.com/studentmanager/ws";

    private final StudentService studentService;

    public StudentEndpoint(StudentService studentService) {
        this.studentService = studentService;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "addStudentRequest")
    @ResponsePayload
    public Source addStudent(@RequestPayload Element request) {
        String name = childValue(request, "name");
        String email = childValue(request, "email");

        Student savedStudent = studentService.addStudent(name, email);

        Document document = newDocument("addStudentResponse");
        document.getDocumentElement().appendChild(studentElement(document, savedStudent));
        return new DOMSource(document);
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getStudentByIdRequest")
    @ResponsePayload
    public Source getStudentById(@RequestPayload Element request) {
        Long id = Long.parseLong(childValue(request, "id"));
        Optional<Student> student = studentService.findById(id);

        Document document = newDocument("getStudentByIdResponse");
        student.ifPresent(value -> document.getDocumentElement().appendChild(studentElement(document, value)));
        return new DOMSource(document);
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getAllStudentsRequest")
    @ResponsePayload
    public Source getAllStudents() {
        List<Student> students = studentService.findAll();

        Document document = newDocument("getAllStudentsResponse");
        Element root = document.getDocumentElement();
        for (Student student : students) {
            root.appendChild(studentElement(document, student));
        }

        return new DOMSource(document);
    }

    private Document newDocument(String rootName) {
        try {
            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            documentBuilderFactory.setNamespaceAware(true);

            Document document = documentBuilderFactory.newDocumentBuilder().newDocument();
            Element root = document.createElementNS(NAMESPACE_URI, "ws:" + rootName);
            root.setAttribute("xmlns:ws", NAMESPACE_URI);
            document.appendChild(root);
            return document;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to create SOAP response", ex);
        }
    }

    private String childValue(Element parent, String localName) {
        return parent.getElementsByTagNameNS(NAMESPACE_URI, localName).item(0).getTextContent();
    }

    private Element studentElement(Document document, Student student) {
        Element studentElement = document.createElementNS(NAMESPACE_URI, "ws:student");

        Element id = document.createElementNS(NAMESPACE_URI, "ws:id");
        id.setTextContent(String.valueOf(student.getId()));
        studentElement.appendChild(id);

        Element name = document.createElementNS(NAMESPACE_URI, "ws:name");
        name.setTextContent(student.getName());
        studentElement.appendChild(name);

        Element email = document.createElementNS(NAMESPACE_URI, "ws:email");
        email.setTextContent(student.getEmail());
        studentElement.appendChild(email);

        return studentElement;
    }
}

