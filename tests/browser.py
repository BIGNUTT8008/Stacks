"""Run against a local test API after npm run build. Port 4200 must be free."""
import os
import time
from pathlib import Path
from threading import Thread
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from playwright.sync_api import sync_playwright, expect

root = Path(__file__).resolve().parents[1] / "frontend/dist/desk/browser"
assert (root / "index.html").exists(), "Run npm run build first"


class AngularHandler(SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=str(root), **kwargs)

    def do_GET(self):
        if not Path(self.translate_path(self.path)).is_file():
            self.path = "/index.html"
        super().do_GET()


server = ThreadingHTTPServer(("127.0.0.1", 4200), AngularHandler)
Thread(target=server.serve_forever, daemon=True).start()
tag = str(time.time_ns())[-9:]
title = "Browser study " + tag
url = "http://127.0.0.1:4200"
with sync_playwright() as tools:
    browser = tools.chromium.launch(executable_path=os.getenv("CHROME_PATH"),
                                    args=os.getenv("CHROME_ARGS", "").split())
    page = browser.new_page(viewport={"width": 1360, "height": 900})
    page.set_default_timeout(15000)
    errors = []
    page.on("pageerror", lambda error: errors.append(str(error)))

    def visit(path):
        page.goto(url + path)
        page.wait_for_selector("h1")

    def click(text):
        page.get_by_text(text, exact=True).first.click()

    def fill(key, text):
        page.locator("#" + key).fill(text)

    def submit():
        page.locator("form button[type=submit], form .btn-primary").first.click()
        page.wait_for_selector("dl")

    def select(key, text):
        field = page.locator("#" + key)
        option = field.locator("option").filter(has_text=text).first
        field.select_option(value=option.get_attribute("value"))

    def confirm(action, damaged=False):
        click(action)
        if damaged:
            page.locator("dialog[open] input").check()
        page.locator("dialog[open] button.btn-primary").click()
        page.wait_for_selector(".alert-success")

    visit("/")
    expect(page.locator("h1")).to_have_text("Library overview")
    visit("/books/new")
    fill("title", title)
    fill("isbn", "bad")
    fill("authorName", "Test Author")
    page.locator("form button").first.click()
    expect(page.locator("field-error .text-danger").first).to_be_visible()
    fill("isbn", "9782" + tag)
    submit()
    book_url = page.url
    click("Edit")
    fill("publisher", "Updated Press")
    submit()
    page.reload()
    expect(page.locator("dl")).to_contain_text("Updated Press")
    print("PASS dashboard, validation, create, edit and reload", flush=True)
    for prefix in ["A", "B"]:
        visit("/book-copies/new")
        select("bookId", title)
        fill("accessionNumber", prefix + tag)
        submit()
        if prefix == "A":
            copy_url = page.url
    for prefix in ["U", "V"]:
        visit("/members/new")
        fill("membershipNumber", prefix + tag)
        fill("fullName", "Reader " + prefix + tag)
        fill("email", prefix + tag + "@example.org")
        submit()
    member_url = page.url

    def issue(prefix, number):
        visit("/loans/new")
        fill("loanNumber", number + tag)
        select("copyId", prefix + tag)
        select("memberId", "U" + tag)
        submit()
        expect(page.locator("dl")).to_contain_text("ACTIVE")
        return page.url

    loan_url = issue("A", "one")
    page.goto(copy_url)
    expect(page.locator("dl")).to_contain_text("ISSUED")
    page.goto(loan_url)
    confirm("Return copy")
    page.goto(copy_url)
    expect(page.locator("dl")).to_contain_text("AVAILABLE")
    issue("A", "two")
    confirm("Return copy", True)
    page.goto(copy_url)
    expect(page.locator("dl")).to_contain_text("MAINTENANCE")
    print("PASS issue, normal return and damaged return", flush=True)
    second = issue("B", "three")
    visit("/reservations/new")
    select("bookId", title)
    select("memberId", "V" + tag)
    submit()
    reservation_url = page.url
    for target in [member_url, book_url]:
        page.goto(target)
        expect(page.locator("desk-table").last).to_contain_text("ACTIVE")
    page.goto(second)
    confirm("Return copy")
    page.goto(reservation_url)
    click("Fulfill")
    select("copyId", "B" + tag)
    fill("loanNumber", "four" + tag)
    submit()
    expect(page.locator("dl")).to_contain_text("four" + tag)
    page.goto(reservation_url)
    expect(page.locator("dl")).to_contain_text("FULFILLED")
    print("PASS both histories and fulfillment", flush=True)
    visit("/members/new")
    fill("membershipNumber", "W" + tag)
    fill("fullName", "Temporary Reader")
    fill("email", "W" + tag + "@example.org")
    submit()
    confirm("Deactivate")
    expect(page.locator("dl")).to_contain_text("INACTIVE")
    confirm("Delete")
    page.wait_for_selector("desk-table")
    page.set_viewport_size({"width": 390, "height": 844})
    click("Catalogue")
    page.locator("input[type=search]").fill(title)
    expect(page.locator("tbody tr")).to_have_count(1)
    assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
    assert not errors, errors
    print("PASS deactivation, deletion and mobile search", flush=True)
    browser.close()
server.shutdown()
