package org.example.userauthserviceoct2026evening.clients;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaProducerClient {

    @Autowired
    private KafkaTemplate<String,String> kafkaTemplate;

    public void addMessageToKafka(String topicName, String message) {
        kafkaTemplate.send(topicName, message);
    }
}
