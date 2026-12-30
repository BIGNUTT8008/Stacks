"""Exercise JSON input validation via PUT on a nonexistent ID. No rows are written."""
import json
import os
from urllib.error import HTTPError
from urllib.request import Request, urlopen

base = os.getenv("API", "http://127.0.0.1:8080/api")
book = dict(isbn="9780132350884", title="Clean Code", authorName="Robert C. Martin")
cases = [
    ("books/0", {**book, "title": False}, "title"),
    ("books/0", {**book, "isbn": 9780132350884}, "isbn"),
    ("books/0", {**book, "authorName": 1.5}, "authorName"),
    ("books/0", {**book, "publicationYear": 2008.5}, "publicationYear"),
    ("loans/0/return", {"damaged": 2}, "damaged"),
    ("loans/0/return", {"damaged": "false"}, "damaged"),
    ("book-copies/0", dict(bookId="1", accessionNumber="A-1", copyStatus="AVAILABLE"), "bookId"),
    ("loans/0", {"dueDate": [2026, 1, 1]}, "dueDate"),
    ("loans/0", {"dueDate": "2026-02-30"}, "dueDate"),
    ("reservations/0", {"expiryDate": "2026-01-01T00:00:00"}, "expiryDate"),
]
for path, payload, field in cases:
    request = Request(f"{base}/{path}", method="PUT", data=json.dumps(payload).encode(),
                      headers={"Content-Type": "application/json"})
    try:
        response = urlopen(request, timeout=10)
    except HTTPError as error:
        response = error
    with response:
        result = json.load(response)
        assert response.status == 400 and result["fields"].get(field), (field, result)
print(f"PASS: {len(cases)} invalid inputs returned HTTP 400 with field messages.")
