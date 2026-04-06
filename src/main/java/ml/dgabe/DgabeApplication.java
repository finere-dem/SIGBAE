package ml.dgabe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DgabeApplication {

    public static void main(String[] args) {
        SpringApplication.run(DgabeApplication.class, args);
    }
}
