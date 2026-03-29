package com.muru.purchaseorderintegration;

import java.io.IOException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.muru.purchaseorderintegration.application.Application;

@SpringBootApplication
@EnableScheduling
public class Main {

	public static void main(String[] args) {
		var context = SpringApplication.run(Main.class, args);
        Application app = context.getBean(Application.class);
		clearConsole();

		if (!app.testConnection()) {
			pressAnyKeyToContinue();
			return;
		}
		
		clearConsole();
		System.out.println("Running the integration application...");
        app.run();
	}

	private static void clearConsole() {
		String os = System.getProperty("os.name").toLowerCase();
		
		try {
			System.out.print("\033[H\033[2J");
			System.out.flush();
		} catch (Exception ignored) {}

		try {
			if (os.contains("win")) {
				try {
					new ProcessBuilder("cmd", "/c", "cls")
							.inheritIO()
							.start()
							.waitFor();
				} catch (IOException | InterruptedException winIgnored) {
					new ProcessBuilder("powershell.exe", "-NoProfile", "-Command", "Clear-Host")
							.inheritIO()
							.start()
							.waitFor();
				}
			} else {
				new ProcessBuilder("clear")
						.inheritIO()
						.start()
						.waitFor();
			}
		} catch (IOException | InterruptedException ignored) {
			System.out.println("\n".repeat(100));
		}
	}

	private static void pressAnyKeyToContinue() {
		String os = System.getProperty("os.name").toLowerCase();
		try {
			if (os.contains("win")) {
				// Windows PowerShell/Command Prompt
				new ProcessBuilder("cmd", "/c", "pause")
					.inheritIO()
					.start()
					.waitFor();
			} else {
				// Linux/macOS: use bash read (silent, single char)
				new ProcessBuilder("bash", "-lc", "read -n1 -s -r -p 'Press any key to continue...'")
					.inheritIO()
					.start()
					.waitFor();
				System.out.println();
			}
		} catch (IOException | InterruptedException e) {
			System.out.print("Press Enter to continue...");
			try { System.in.read(); } catch (IOException ignored) {}
		}
	}
}
