package com.example.camelstudents;

import com.example.camelstudents.model.Student;
import com.example.camelstudents.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository repository;

    @Override
    public void run(String... args) {
        log.info("Cargando datos de prueba...");

        repository.saveAll(List.of(
            Student.builder().nombre("Ana").apellido("García").email("ana.garcia@uni.mx").edad(21).carrera("Ingeniería en Sistemas").build(),
            Student.builder().nombre("Luis").apellido("Martínez").email("luis.martinez@uni.mx").edad(23).carrera("Ingeniería en Software").build(),
            Student.builder().nombre("María").apellido("López").email("maria.lopez@uni.mx").edad(20).carrera("Ciencias de la Computación").build()
        ));

        log.info("✅ {} estudiantes cargados", repository.count());
    }
}
