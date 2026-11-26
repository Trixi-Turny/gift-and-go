
import com.elemental.tech.workitems.api.IPCheckerProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@SpringBootApplication
@Configuration
@EnableConfigurationProperties({IPCheckerProperties.class})
public class App {

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
