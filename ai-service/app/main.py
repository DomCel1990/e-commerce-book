import threading
from contextlib import asynccontextmanager
from fastapi import FastAPI
from app.consumer import run_consumer
from app.schemas import SearchRequest, SearchResponse
from app.vectore_store import search_similar_product

@asynccontextmanager
async def lifespan(app: FastAPI):
    tread = threading.Thread(target=run_consumer, daemon=True)
    tread.start()

    yield

app = FastAPI(lifespan=lifespan)

@app.get("/search", response_model=SearchResponse)
def search_products(request: str):
    ids = search_similar_product(request, 4)
    return SearchResponse(items=list(ids))


