package com.example.camelstudents.route;

import com.example.camelstudents.dto.ApiResponse;
import com.example.camelstudents.dto.StudentDTO;
import com.example.camelstudents.model.Student;
import com.example.camelstudents.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Processors de Camel para cada operación del CRUD.
 * Cada inner class implementa la lógica de negocio de un caso de uso.
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class StudentProcessor {

    private final StudentRepository repository;

    // ─── GET ALL ────────────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class GetAll implements Processor {
        private final StudentRepository repository;

        @Override
        public void process(Exchange exchange) {
            log.debug("Processor: obtener todos los estudiantes");
            List<StudentDTO> students = repository.findAll().stream()
                    .map(StudentProcessor::toDTO)
                    .toList();

            exchange.getMessage().setBody(ApiResponse.ok("Estudiantes encontrados", students));
            exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, HttpStatus.OK.value());
        }
    }

    // ─── GET BY ID ──────────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class GetById implements Processor {
        private final StudentRepository repository;

        @Override
        public void process(Exchange exchange) {
            Long id = exchange.getMessage().getHeader("id", Long.class);
            log.debug("Processor: buscar estudiante id={}", id);

            Optional<Student> student = repository.findById(id);

            if (student.isPresent()) {
                exchange.getMessage().setBody(ApiResponse.ok("Estudiante encontrado", toDTO(student.get())));
                exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, HttpStatus.OK.value());
            } else {
                exchange.getMessage().setBody(ApiResponse.error("Estudiante no encontrado con id: " + id));
                exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, HttpStatus.NOT_FOUND.value());
            }
        }
    }

    // ─── CREATE ─────────────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class Create implements Processor {
        private final StudentRepository repository;

        @Override
        public void process(Exchange exchange) {
            StudentDTO dto = exchange.getMessage().getBody(StudentDTO.class);
            log.debug("Processor: crear estudiante email={}", dto.getEmail());

            if (repository.existsByEmail(dto.getEmail())) {
                exchange.getMessage().setBody(ApiResponse.error("Ya existe un estudiante con el email: " + dto.getEmail()));
                exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, HttpStatus.CONFLICT.value());
                return;
            }

            Student saved = repository.save(toEntity(dto));
            exchange.getMessage().setBody(ApiResponse.ok("Estudiante creado exitosamente", toDTO(saved)));
            exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, HttpStatus.CREATED.value());
        }
    }

    // ─── UPDATE ─────────────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class Update implements Processor {
        private final StudentRepository repository;

        @Override
        public void process(Exchange exchange) {
            Long id = exchange.getMessage().getHeader("id", Long.class);
            StudentDTO dto = exchange.getMessage().getBody(StudentDTO.class);
            log.debug("Processor: actualizar estudiante id={}", id);

            Optional<Student> existing = repository.findById(id);
            if (existing.isEmpty()) {
                exchange.getMessage().setBody(ApiResponse.error("Estudiante no encontrado con id: " + id));
                exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, HttpStatus.NOT_FOUND.value());
                return;
            }

            Student student = existing.get();
            student.setNombre(dto.getNombre());
            student.setApellido(dto.getApellido());
            student.setEmail(dto.getEmail());
            student.setEdad(dto.getEdad());
            student.setCarrera(dto.getCarrera());

            Student updated = repository.save(student);
            exchange.getMessage().setBody(ApiResponse.ok("Estudiante actualizado exitosamente", toDTO(updated)));
            exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, HttpStatus.OK.value());
        }
    }

    // ─── DELETE ─────────────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class Delete implements Processor {
        private final StudentRepository repository;

        @Override
        public void process(Exchange exchange) {
            Long id = exchange.getMessage().getHeader("id", Long.class);
            log.debug("Processor: eliminar estudiante id={}", id);

            if (!repository.existsById(id)) {
                exchange.getMessage().setBody(ApiResponse.error("Estudiante no encontrado con id: " + id));
                exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, HttpStatus.NOT_FOUND.value());
                return;
            }

            repository.deleteById(id);
            exchange.getMessage().setBody(ApiResponse.ok("Estudiante eliminado exitosamente", null));
            exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, HttpStatus.OK.value());
        }
    }

    // ─── MAPPERS ────────────────────────────────────────────────────────────

    static StudentDTO toDTO(Student s) {
        return StudentDTO.builder()
                .id(s.getId())
                .nombre(s.getNombre())
                .apellido(s.getApellido())
                .email(s.getEmail())
                .edad(s.getEdad())
                .carrera(s.getCarrera())
                .build();
    }

    static Student toEntity(StudentDTO dto) {
        return Student.builder()
                .nombre(dto.getNombre())
                .apellido(dto.getApellido())
                .email(dto.getEmail())
                .edad(dto.getEdad())
                .carrera(dto.getCarrera())
                .build();
    }
}
