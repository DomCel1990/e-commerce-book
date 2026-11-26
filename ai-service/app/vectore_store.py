import chromadb

from app.schemas import ProductCreatedEvent
from app.config import settings
from app.ai_client import generate_embedding_book


MAX_DISTANCE = 0.5

def get_collection():
    client = chromadb.HttpClient(
        host=settings.chroma_host,
        port=settings.chroma_port
    )

    return client.get_or_create_collection(
        name=settings.chroma_collection,
        metadata={"hnsw:space": "cosine"}
    )

def save_product (event: ProductCreatedEvent, description: str) -> None:
    collection = get_collection()

    full_text = (
        f"Titolo: {event.name}\n"
        f"Categoria: {event.category}\n"
        f"Descrizione: {description}"
    )

    vector = generate_embedding_book(full_text)

    collection.upsert(
        ids=[str(event.id)],
        embeddings=[vector],
        documents=[full_text]
    )

def search_similar_product(query: str, limit: int = 5) -> list[int]:
    collection = get_collection()
    vector = generate_embedding_book(query)

    result = collection.query(
        query_embeddings=[vector],
        n_results=limit
    )

    ids = result['ids'][0]
    distances = result['distances'][0]

    return [
        int(prod_id)
        for prod_id, dist
        in zip(ids, distances)
        if dist <= MAX_DISTANCE
    ]
