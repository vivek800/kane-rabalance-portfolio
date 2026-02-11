package kane.rebalance.assig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

 
@SpringBootApplication
@EnableAsync
@EnableCaching
@EnableJpaAuditing
public class KaneRebalanceAssigmentsApplication {

	public static void main(String[] args) {
		SpringApplication.run(KaneRebalanceAssigmentsApplication.class, args);
			 
	}

}
