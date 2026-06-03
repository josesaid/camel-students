package com.example.camelstudents.route;

import com.example.camelstudents.dto.StudentDTO;
import lombok.RequiredArgsConstructor;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.rest.RestBindingMode;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StudentRoute extends RouteBuilder {

    private final StudentProcessor.GetAll getAllProcessor;
    private final StudentProcessor.GetById getByIdProcessor;
    private final StudentProcessor.Create createProcessor;
    private final StudentProcessor.Update updateProcessor;
    private final StudentProcessor.Delete deleteProcessor;

    @Override
    public void configure() throws Exception {

        // ─── Manejo global de excepciones ──────────────────────────────────
        onException(Exception.class)
            .handled(true)
            .log("Error inesperado: ${exception.message}")
            .setHeader("CamelHttpResponseCode", constant(500))
            .setBody(simple("{\"success\":false,\"message\":\"Error interno del servidor: ${exception.message}\"}"));

        // ─── Configuración REST ────────────────────────────────────────────
        restConfiguration()
            .component("servlet")           // usa el servlet de Spring MVC
            .bindingMode(RestBindingMode.json)
            .dataFormatProperty("prettyPrint", "true")
            .contextPath("/api")
            .port(8080)
            .enableCORS(true)
            .corsHeaderProperty("Access-Control-Allow-Origin", "*")
            .corsHeaderProperty("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS")
            .corsHeaderProperty("Access-Control-Allow-Headers", "Content-Type");

        // ─── Definición de endpoints REST ─────────────────────────────────
        rest("/students")
            .description("CRUD de Estudiantes")

            // GET /api/students
            .get()
                .description("Obtener todos los estudiantes")
                .outType(Object.class)
                .to("direct:getAllStudents")

            // GET /api/students/{id}
            .get("/{id}")
                .description("Obtener un estudiante por ID")
                .outType(Object.class)
                .to("direct:getStudentById")

            // POST /api/students
            .post()
                .description("Crear un nuevo estudiante")
                .type(StudentDTO.class)
                .outType(Object.class)
                .to("direct:createStudent")

            // PUT /api/students/{id}
            .put("/{id}")
                .description("Actualizar un estudiante existente")
                .type(StudentDTO.class)
                .outType(Object.class)
                .to("direct:updateStudent")

            // DELETE /api/students/{id}
            .delete("/{id}")
                .description("Eliminar un estudiante")
                .outType(Object.class)
                .to("direct:deleteStudent");

        // ─── Rutas internas (direct:) ──────────────────────────────────────
        // Cada ruta 'direct' hace el log de la operación y delega al Processor

        from("direct:getAllStudents")
            .routeId("route-get-all-students")
            .log("GET /students - listando todos los estudiantes")
            .process(getAllProcessor);

        from("direct:getStudentById")
            .routeId("route-get-student-by-id")
            .log("GET /students/${header.id} - buscando estudiante")
            .process(exchange -> {
                String idStr = exchange.getMessage().getHeader("id", String.class);
                exchange.getMessage().setHeader("id", Long.parseLong(idStr));
            })
            .process(getByIdProcessor);

        from("direct:createStudent")
            .routeId("route-create-student")
            .log("POST /students - creando estudiante")
            .process(createProcessor);

        from("direct:updateStudent")
            .routeId("route-update-student")
            .log("PUT /students/${header.id} - actualizando estudiante")
            .process(exchange -> {
                String idStr = exchange.getMessage().getHeader("id", String.class);
                exchange.getMessage().setHeader("id", Long.parseLong(idStr));
            })
            .process(updateProcessor);

        from("direct:deleteStudent")
            .routeId("route-delete-student")
            .log("DELETE /students/${header.id} - eliminando estudiante")
            .process(exchange -> {
                String idStr = exchange.getMessage().getHeader("id", String.class);
                exchange.getMessage().setHeader("id", Long.parseLong(idStr));
            })
            .process(deleteProcessor);
    }
}
