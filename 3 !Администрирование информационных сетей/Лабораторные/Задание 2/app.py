"""WSGI-приложение: страница с методом, путём и параметрами запроса,
эхо для POST и 404 на всё остальное."""
import html
from urllib.parse import parse_qs


def read_body(environ):
    length = int(environ.get("CONTENT_LENGTH") or 0)
    return environ["wsgi.input"].read(length)


def application(environ, start_response):
    method = environ["REQUEST_METHOD"]
    path = environ["PATH_INFO"]

    if path == "/":
        params = parse_qs(environ["QUERY_STRING"])
        rows = "".join(
            f"<li>{html.escape(k)} = {html.escape(', '.join(v))}</li>"
            for k, v in params.items()
        ) or "<li>(параметров нет)</li>"
        page = (
            "<h1>WSGI-приложение</h1>"
            f"<p>Метод: <b>{html.escape(method)}</b></p>"
            f"<p>Путь: <b>{html.escape(path)}</b></p>"
            f"<p>Клиент (REMOTE_ADDR): <b>{html.escape(environ['REMOTE_ADDR'])}</b></p>"
            f"<p>Параметры запроса:</p><ul>{rows}</ul>"
        )
        status, ctype, body = "200 OK", "text/html; charset=utf-8", page.encode()

    elif path == "/echo":
        if method != "POST":
            start_response(
                "405 Method Not Allowed",
                [("Content-Type", "text/plain; charset=utf-8"), ("Allow", "POST")],
            )
            return [b"Use POST\n"]
        status, ctype, body = "200 OK", "application/octet-stream", read_body(environ)
        ctype = environ.get("CONTENT_TYPE") or ctype

    else:
        status = "404 Not Found"
        ctype = "text/html; charset=utf-8"
        body = f"<h1>404</h1><p>{html.escape(path)} не найден</p>".encode()

    start_response(status, [("Content-Type", ctype), ("Content-Length", str(len(body)))])
    return [body]
