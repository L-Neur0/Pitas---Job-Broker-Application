package ch.unisg.pitas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main TAPAS Auction House application.
 */
@SpringBootApplication
public class PitasAuctionHouseApplication {

    public static void main(String[] args) {
		new SpringApplication(PitasAuctionHouseApplication.class).run(args);
	}
}
