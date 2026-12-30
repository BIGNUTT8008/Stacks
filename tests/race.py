"""Run on a disposable library13 database with the API running. Uses only Python 3 stdlib."""
import json
import os
from concurrent.futures import ThreadPoolExecutor
from threading import Barrier
from urllib.request import Request, urlopen
from urllib.error import HTTPError
from uuid import uuid4

base = os.getenv("API", "http://127.0.0.1:8080/api")
tag = uuid4().hex[:10]


def call(path, body=None, method=None):
    request = Request(base + "/" + path, method=method,
                      data=None if body is None else json.dumps(body).encode(),
                      headers={"Content-Type": "application/json"})
    try:
        result = urlopen(request, timeout=20)
    except HTTPError as error:
        result = error
    with result:
        return result.status, json.load(result)


def create(path, **body):
    code, row = call(path, body)
    assert code == 201, row
    return row


today = call("dashboard")[1]["today"]
book = create("books", isbn="978" + str(int(tag, 16)).zfill(10)[-10:],
              title="Concurrency Lab", authorName="Test Reader")
copy = create("book-copies", bookId=book["bookId"], accessionNumber=tag, copyStatus="AVAILABLE")
readers = [create("members", membershipNumber=tag + str(i), fullName="Test Reader " + str(i),
                  email=tag + str(i) + "@example.org", joinDate=today, memberStatus="ACTIVE")
           for i in range(2)]
barrier = Barrier(2)


def issue(reader):
    barrier.wait(timeout=10)
    return call("loans/issue", dict(copyId=copy["copyId"], memberId=reader["memberId"],
                                    issueDate=today, dueDate=today, loanNumber=reader["membershipNumber"]))


with ThreadPoolExecutor(max_workers=2) as pool:
    results = sorted(pool.map(issue, readers), key=lambda pair: pair[0])
assert [item[0] for item in results] == [201, 409], results
path = "loans?copyId=" + str(copy["copyId"])
loans = call(path)[1]
assert len(loans) == 1 and loans[0]["loanStatus"] == "ACTIVE", loans
print("PASS: concurrent issue returned 201 and 409. Exactly one open loan.")
assert call("loans/" + str(loans[0]["loanId"]) + "/return", {"damaged": False}, "PUT")[0] == 200
assert call("book-copies/" + str(copy["copyId"]))[1]["copyStatus"] == "AVAILABLE"
print("PASS: returned copy is AVAILABLE.")

