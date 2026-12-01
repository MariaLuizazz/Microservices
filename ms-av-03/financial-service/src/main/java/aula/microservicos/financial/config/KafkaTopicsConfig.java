package aula.microservicos.financial.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Garante que a fila exista, mesmo que este servico suba antes do ticket-service
@Configuration
public class KafkaTopicsConfig {

	@Bean
	NewTopic topicoFinanceiro(@Value("${app.topico.financeiro}") String nome) {
		return TopicBuilder.name(nome).partitions(1).replicas(1).build();
	}

}
