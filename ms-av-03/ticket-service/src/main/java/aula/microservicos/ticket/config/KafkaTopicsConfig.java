package aula.microservicos.ticket.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Cria as filas (topicos) no Kafka ao iniciar, caso ainda nao existam
@Configuration
public class KafkaTopicsConfig {

	@Bean
	NewTopic topicoTecnico(@Value("${app.topico.tecnico}") String nome) {
		return TopicBuilder.name(nome).partitions(1).replicas(1).build();
	}

	@Bean
	NewTopic topicoFinanceiro(@Value("${app.topico.financeiro}") String nome) {
		return TopicBuilder.name(nome).partitions(1).replicas(1).build();
	}

}
