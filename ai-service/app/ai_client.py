from openai import OpenAI
from app.config import settings
from app.schemas import ProductCreatedEvent
from openai.types.chat import (
    ChatCompletionMessageParam,
    ChatCompletionSystemMessageParam,
    ChatCompletionUserMessageParam,
)

client = OpenAI(api_key=settings.openai_api_key)

SYSTEM_PROMPT = (
    "Sei un copywriter editoriale per un e-commerce di libri. "
    "Scrivi una descrizione coinvolgente di massimo 70 parole basata sui dati forniti, "
    "seguita da una riga vuota e da 'Tag: ' con 5-7 parole chiave specifiche su tono, temi e pubblico. "
    "Non aggiungere saluti, introduzioni o commenti extra."
)

def generate_embedding_book (text: str) -> list[float]:
    response = client.embeddings.create(model=settings.openai_embedding_model, input=text)
    return response.data[0].embedding

def generate_book_description(book: ProductCreatedEvent) -> str:
    user_content = (
        f"Titolo: {book.name}\n"
        f"Categoria: {book.category}\n"
        f"Bozza iniziale: {book.description or 'Nessuna bozza'}"
    )

    messages: list[ChatCompletionMessageParam] = [
        ChatCompletionSystemMessageParam(role="system", content=SYSTEM_PROMPT),
        ChatCompletionUserMessageParam(role="user", content=user_content),
    ]

    response = client.chat.completions.create(
        model=settings.openai_model,
        messages=messages,
        temperature=0.7,
    )

    return response.choices[0].message.content.strip()