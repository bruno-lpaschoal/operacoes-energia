package br.com.brunolpaschoal.operacoes;

import java.net.ConnectException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(OutputCaptureExtension.class)
class StartupWithoutDatabaseTests {

	@Test
	void applicationDoesNotStartWithoutDatabase(CapturedOutput output) {
		SpringApplicationBuilder application = new SpringApplicationBuilder(OperacoesEnergiaApplication.class);

		// Nothing listens on port 1, so the connection is refused.
		assertThatThrownBy(() -> application.run(
				"--spring.datasource.url=jdbc:postgresql://localhost:1/unavailable",
				"--spring.datasource.username=test",
				"--spring.datasource.password=test",
				"--spring.docker.compose.enabled=false",
				"--server.port=0"))
			.rootCause()
			.isInstanceOf(ConnectException.class);

		assertThat(output).contains("Application run failed");
	}

}
