package br.com.brunolpaschoal.operacoes;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The socket timeout is required: the health check calls Connection.isValid(0), which has no time limit.
@SpringBootTest(properties = { "spring.datasource.hikari.connection-timeout=2000",
		"spring.datasource.hikari.validation-timeout=1000",
		"spring.datasource.hikari.data-source-properties.socketTimeout=2" })
@AutoConfigureMockMvc
@Testcontainers
@DirtiesContext
class DatabaseOutageTests {

	@Container
	@ServiceConnection
	static final PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:19"));

	@Autowired
	private MockMvc mockMvc;

	@AfterEach
	void resumeDatabaseIfPaused() {
		if (isDatabasePaused()) {
			resumeDatabase();
		}
	}

	@Test
	void healthFollowsDatabaseAvailability() throws Exception {
		expectHealthUp();

		// Pause instead of stop: a restarted container may publish a different port.
		pauseDatabase();
		mockMvc.perform(get("/actuator/health"))
			.andExpect(status().isServiceUnavailable())
			.andExpect(jsonPath("$.status").value("DOWN"))
			.andExpect(jsonPath("$.components.db.status").value("DOWN"));

		resumeDatabase();
		await().atMost(Duration.ofSeconds(30)).untilAsserted(this::expectHealthUp);
	}

	private void expectHealthUp() throws Exception {
		mockMvc.perform(get("/actuator/health"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("UP"));
	}

	private static void pauseDatabase() {
		postgres.getDockerClient().pauseContainerCmd(postgres.getContainerId()).exec();
	}

	private static void resumeDatabase() {
		postgres.getDockerClient().unpauseContainerCmd(postgres.getContainerId()).exec();
	}

	private static boolean isDatabasePaused() {
		return Boolean.TRUE.equals(postgres.getDockerClient()
			.inspectContainerCmd(postgres.getContainerId())
			.exec()
			.getState()
			.getPaused());
	}

}
