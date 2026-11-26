from pydantic_settings import BaseSettings

class Settings(BaseSettings):
    chroma_host: str = "cromadb"
    chroma_port: int = 8000
    chroma_collection: str = "product"
    openai_embedding_model: str = "text-embedding-3-small"
    openai_api_key: str
    openai_model: str = "gpt-4o-mini"
    kafka_bootstrap_servers: str = "kafka:9092"
    kafka_group_id: str = "ai-service-group"
    kafka_input_topic: str = "product-created"
    kafka_output_topic: str = "product-enriched"

settings = Settings()

