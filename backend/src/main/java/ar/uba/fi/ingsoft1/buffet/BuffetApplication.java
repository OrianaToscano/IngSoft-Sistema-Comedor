package ar.uba.fi.ingsoft1.buffet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class BuffetApplication {
    public static void main(String[] args) {
        SpringApplication.run(BuffetApplication.class, args);
    }
}

