package cl.duoc.recuerdoanimal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration.class)
public class RecuerdoAnimalApplication {
    public static void main(String[] args) {
        SpringApplication.run(RecuerdoAnimalApplication.class, args);
    }
}
