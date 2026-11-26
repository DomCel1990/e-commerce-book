from pydantic import BaseModel, ConfigDict

class ProductCreatedEvent(BaseModel):
    model_config = ConfigDict(frozen=True)

    id: int
    name: str
    price: float
    description: str | None = None
    category: str | None = None

class ProductEnrichedEvent(BaseModel):
    model_config = ConfigDict(frozen=True)
    id: int
    description: str

class SearchRequest(BaseModel):
    description: str | None = None
    limit: int = 5

class SearchResponse(BaseModel):
    items: list[int]