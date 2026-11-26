import logging
from confluent_kafka import Consumer, Producer
from app.config import settings
from app.schemas import ProductCreatedEvent, ProductEnrichedEvent
from app.ai_client import generate_book_description
from app.vectore_store import save_product

logging.basicConfig(level=logging.INFO)

def run_consumer() -> None:
    consumer = Consumer({
        "bootstrap.servers": settings.kafka_bootstrap_servers,
        "group.id": settings.kafka_group_id,
        "auto.offset.reset": "earliest",
        "enable.auto.commit": False
    })

    producer = Producer({
        "bootstrap.servers": settings.kafka_bootstrap_servers
    })

    consumer.subscribe([settings.kafka_input_topic])

    try:
        while True:
            msg = consumer.poll(1.0)
            if msg is None or msg.error():
                continue
            try:
                event = ProductCreatedEvent.model_validate_json(msg.value())
                new_description = generate_book_description(event)

                save_product(event, new_description)

                enriched = ProductEnrichedEvent(id=event.id, description=new_description)
                producer.produce(
                    topic=settings.kafka_output_topic,
                    key=str(event.id),
                    value=enriched.model_dump_json()
                )
                producer.flush()
                consumer.commit(message=msg)
                logging.info(f"Libro ID {event.id} arricchito e indicizzato su Chroma")
            except Exception as e:
                logging.error(f"Errore durante l'elaborazione: {e}")
    finally:
        consumer.close()