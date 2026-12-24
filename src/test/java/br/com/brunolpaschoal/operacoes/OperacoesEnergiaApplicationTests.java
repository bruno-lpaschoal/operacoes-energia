package br.com.brunolpaschoal.operacoes;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class OperacoesEnergiaApplicationTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void contextLoads() {
	}

	@Test
	void baselineMigrationIsApplied() {
		List<Map<String, Object>> history = jdbcTemplate
			.queryForList("select version, success from flyway_schema_history");

		assertThat(history).singleElement()
			.satisfies(row -> assertThat(row).containsEntry("version", "1").containsEntry("success", true));
	}

	@Test
	void baselineMigrationCreatesNoTables() {
		List<String> tables = jdbcTemplate.queryForList(
				"select table_name from information_schema.tables where table_schema = 'public'", String.class);

		assertThat(tables).containsExactly("flyway_schema_history");
	}

}
