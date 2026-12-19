Разберу оба файла в порядке выполнения. Сначала `wsgi_server.py`, потом `app.py`. Если ваш `app.py` отличается от моего, принцип тот же, а детали можно сверить с разбором ниже.

# wsgi_server.py

## Импорты

```python
import io
import socket
import sys
from urllib.parse import unquote

from app import application
```

- `io` нужен для `io.BytesIO`: из байтов тела запроса получится «файл в памяти», который приложение читает через `wsgi.input`.
- `socket` это сетевые сокеты, основа всего сервера.
- `sys` даёт `sys.stderr`, он нужен для ключа `wsgi.errors`.
- `unquote` превращает `%20` в пробел и вообще раскодирует символы в пути.
- `from app import application` загружает файл `app.py` (он должен лежать рядом) и берёт из него функцию `application`. Сервер будет вызывать её для каждого запроса.

## recv_exactly

```python
def recv_exactly(conn, n):
        data = b""
        while len(data) < n:
                resp = conn.recv(n - len(data))
                if not resp:
                        break
                else:
                        data += resp
        return data
```

- `data = b""` это пустой буфер в байтах, в него копится результат.
- `while len(data) < n` продолжает чтение, пока не набрано нужное число байт.
- `conn.recv(n - len(data))` просит у сокета не больше недостающего. Один вызов `recv` может вернуть меньше, чем запрошено, поэтому нужен цикл.
- `if not resp: break` пустой результат значит, что клиент закрыл соединение. Без этой проверки цикл крутился бы бесконечно.
- `data += resp` добавляет прочитанный кусок.
- `return data` возвращает набранные байты.

## read_headers

```python
def read_headers(conn):
        buf = b""
        while b"\r\n\r\n" not in buf:
                chunk = conn.recv(1024)
                if not chunk:
                        break
                buf += chunk
        head, _, rest = buf.partition(b"\r\n\r\n")
        return head.decode("iso-8859-1"), rest
```

- `buf` накапливает всё, что пришло от клиента.
- `while b"\r\n\r\n" not in buf` читает, пока не появится пустая строка. Она отделяет заголовки от тела.
- `conn.recv(1024)` читает до 1024 байт за раз.
- `if not chunk: break` защита от клиента, который отключился на полпути.
- `buf.partition(b"\r\n\r\n")` делит буфер на три части: до границы, сама граница, после неё. Граница нам не нужна, поэтому она уходит в `_`.
- `head` это стартовая строка и заголовки, `rest` это то, что уже пришло из тела (может быть пустым).
- `head.decode("iso-8859-1")` превращает заголовки в строку. Эта кодировка не падает на любых байтах. `rest` остаётся байтами, потому что тело может быть бинарным.

## parse_request

```python
def parse_request(conn):
        head, rest = read_headers(conn)
        lines = head.split("\r\n")
        method, target, version = lines[0].split(" ")
```

- Читаем заголовки и делим их на строки. `lines[0]` это стартовая строка вида `GET /?a=1 HTTP/1.1`.
- Разбиваем её по пробелу на метод, цель запроса (путь с параметрами) и версию. Если строка пустая или кривая, возникнет `ValueError`, его поймает основной цикл и ответит 500.

```python
        headers = {}
        for line in lines[1:]:
                name, value = line.split(":", 1)
                headers[name.lower()] = value.strip()
```

- Остальные строки это заголовки вида `Host: 10.16.4.10:3000`.
- `split(":", 1)` режет только по первому двоеточию. Это важно: в значении тоже бывают двоеточия (адрес с портом).
- `name.lower()` приводит имена к нижнему регистру, потому что в HTTP они регистронезависимы. Дальше можно писать `headers["content-length"]`, не думая о регистре.
- `value.strip()` убирает пробел после двоеточия.

```python
        length = int(headers.get("content-length", 0))
        body = rest + recv_exactly(conn, length - len(rest))
```

- `headers.get("content-length", 0)` берёт длину тела, а если заголовка нет (обычный GET), то 0.
- Часть тела уже лежит в `rest`, поэтому дочитываем только недостающее: `length - len(rest)`. Если `rest` уже полное, то `recv_exactly` получает 0 и ничего не читает.

```python
        path, _, query = target.partition("?")
        return method, unquote(path), query, version, headers, body
```

- `target` делится по `?` на путь и строку запроса. Если вопроса нет, `query` будет пустой строкой.
- Путь раскодируем (`unquote`), строку запроса оставляем как есть: её раскодирует приложение через `parse_qs`.
- Возвращаем шесть значений, из которых соберём `environ`.

## make_environ

```python
def make_environ(method, path, query, version, headers, body, addr):
        environ = {
                "REQUEST_METHOD": method,
                "SCRIPT_NAME": "",
                "PATH_INFO": path,
                "QUERY_STRING": query,
                "SERVER_NAME": HOST,
                "SERVER_PORT": str(PORT),
                "SERVER_PROTOCOL": version,
                "REMOTE_ADDR": addr[0],
                "REMOTE_PORT": str(addr[1]),
                "CONTENT_TYPE": headers.get("content-type", ""),
                "CONTENT_LENGTH": headers.get("content-length", ""),
```

`environ` это словарь, через который сервер передаёт приложению всё о запросе (так требует PEP 3333). Значения должны быть строками.

- `REQUEST_METHOD` метод (`GET`, `POST`).
- `SCRIPT_NAME` часть пути, где «смонтировано» приложение. У нас приложение корневое, поэтому пусто.
- `PATH_INFO` путь запроса.
- `QUERY_STRING` параметры после `?`.
- `SERVER_NAME` и `SERVER_PORT` на каком адресе и порту работает сервер. Переменные `HOST` и `PORT` определены внизу файла, но функция вызывается уже после этого, поэтому ошибки нет.
- `SERVER_PROTOCOL` версия HTTP.
- `REMOTE_ADDR` и `REMOTE_PORT` адрес клиента из `accept()`. **Именно `REMOTE_ADDR` проверяется по критериям.**
- `CONTENT_TYPE` и `CONTENT_LENGTH` по стандарту хранятся без префикса `HTTP_`. Если заголовка нет, пустая строка.

```python
                "wsgi.version": (1, 0),
                "wsgi.url_scheme": "http",
                "wsgi.input": io.BytesIO(body),
                "wsgi.errors": sys.stderr,
                "wsgi.multithread": False,
                "wsgi.multiprocess": False,
                "wsgi.run_once": False,
        }
```

Служебные ключи WSGI:
- версия WSGI и схема (`http`, без TLS);
- `wsgi.input` «файл» с телом запроса, из него приложение читает `read(n)`;
- `wsgi.errors` поток для сообщений об ошибках;
- три флага говорят приложению, как работает сервер: один поток, один процесс, процесс не завершается после запроса.

```python
        for name, value in headers.items():
                if name in ("content-type", "content-length"):
                        continue
                environ["HTTP_" + name.upper().replace("-", "_")] = value
        return environ
```

Остальные заголовки превращаются в ключи `HTTP_*`: `user-agent` становится `HTTP_USER_AGENT`. Два заголовка выше пропускаем, потому что они уже записаны без префикса.

## send_response

```python
def send_response(conn, status, headers, body):
        names = [name.lower() for name, value in headers]
        if "content-length" not in names:
                headers.append(("Content-Length", str(len(body))))
        headers.append(("Connection", "close"))
```

- Собираем имена заголовков в нижнем регистре и смотрим, указало ли приложение `Content-Length`. Если нет, добавляем сами, чтобы клиент знал, сколько читать.
- `Connection: close` сообщает клиенту, что после ответа соединение закроется (у нас один запрос на соединение).

```python
        resp = f"HTTP/1.1 {status}\r\n"
        for name, value in headers:
                resp += f"{name}: {value}\r\n"
        resp += "\r\n"
        conn.sendall(resp.encode("iso-8859-1") + body)
```

- Строим текст: статусная строка, по строке на каждый заголовок, пустая строка.
- `resp.encode(...)` превращает текст в байты, `+ body` дописывает тело (оно уже в байтах), `sendall` отправляет всё клиенту.

## handle

```python
def handle(conn, addr):
        method, path, query, version, headers, body = parse_request(conn)
        print(f"{method} {path}")
        environ = make_environ(method, path, query, version, headers, body, addr)
```

Читаем и разбираем запрос, печатаем в консоль для наглядности, собираем `environ`.

```python
        response = {}
        chunks = []

        def start_response(status, response_headers, exc_info=None):
                response["status"] = status
                response["headers"] = list(response_headers)
                return chunks.append
```

- `start_response` это функция, которую мы **отдаём приложению**, а оно вызывает её, чтобы сообщить статус и заголовки.
- Мы запоминаем их в словаре `response`. Словарь, а не обычные переменные, потому что вложенная функция может менять содержимое внешнего словаря, а присвоить внешней переменной без `nonlocal` не может.
- `exc_info` параметр из стандарта для обработки ошибок, в прототипе не используется.
- `return chunks.append` возвращает функцию `write()`, которую требует PEP 3333 (устаревший способ отдавать тело частями).

```python
        result = application(environ, start_response)
        for part in result:
                chunks.append(part)
        if hasattr(result, "close"):
                result.close()
```

- **Здесь вызывается приложение.** Оно возвращает итерируемый объект из байтовых кусков тела.
- Складываем куски в `chunks`.
- Если у результата есть метод `close`, стандарт требует его вызвать.

```python
        send_response(conn, response["status"], response["headers"], b"".join(chunks))
```

Склеиваем тело в один набор байт и отправляем ответ клиенту.

## Главный цикл

```python
HOST = "127.0.0.1"
PORT = 8888
```

Адрес и порт сервера. Для стенда `HOST` меняется на `"192.168.1.1"`.

```python
with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        s.bind((HOST, PORT))
        s.listen()
```

Создаём TCP-сокет, разрешаем быстро перезапускать сервер на том же порту, привязываем сокет к адресу и переводим в режим ожидания клиентов. `with` закроет сокет при выходе.

```python
        while True:
                conn, addr = s.accept()
                print(f"Адрес клиента {addr}")
```

Бесконечный цикл. `accept()` ждёт клиента и возвращает новый сокет для общения с ним (`conn`) и адрес клиента (`addr`).

```python
                try:
                        handle(conn, addr)
                except Exception as e:
                        print("Ошибка:", repr(e))
                        try:
                                send_response(conn, "500 Internal Server Error",
                                              [("Content-Type", "text/plain; charset=utf-8")],
                                              b"Internal Server Error\n")
                        except OSError:
                                pass
                conn.close()
```

- Запрос обрабатывается внутри `try`. Любая ошибка (плохой запрос, баг в приложении) не роняет сервер: печатаем её и пытаемся отправить клиенту 500.
- Внутренний `try/except OSError` нужен на случай, если клиент уже отключился и отправить ему нечего.
- `conn.close()` закрывает соединение с этим клиентом, после чего цикл ждёт следующего.

# app.py

## Начало

```python
import html
from urllib.parse import parse_qs
```

`html` нужен для `html.escape` (защита от вставки тегов), `parse_qs` разбирает строку параметров.

## read_body

```python
def read_body(environ):
        length = int(environ.get("CONTENT_LENGTH") or 0)
        return environ["wsgi.input"].read(length)
```

(в файле отступ 4 пробела, суть та же)

- `environ.get("CONTENT_LENGTH") or 0` берёт длину тела. Для запросов без тела там пустая строка, а `int("")` упал бы, поэтому `or 0` подставляет ноль.
- `environ["wsgi.input"].read(length)` читает ровно столько байт из «файла» с телом.

## application: общий вид

```python
def application(environ, start_response):
    method = environ["REQUEST_METHOD"]
    path = environ["PATH_INFO"]
```

Это и есть WSGI-приложение: вызываемый объект с двумя параметрами. Берём из `environ` метод и путь и по пути выбираем, что отвечать.

## Маршрут `/`

```python
    if path == "/":
        params = parse_qs(environ["QUERY_STRING"])
        rows = "".join(
            f"<li>{html.escape(k)} = {html.escape(', '.join(v))}</li>"
            for k, v in params.items()
        ) or "<li>(параметров нет)</li>"
```

- `parse_qs("a=1&b=x")` возвращает словарь, где значения это **списки**: `{"a": ["1"], "b": ["x"]}`. Список нужен потому, что один параметр может повторяться.
- Для каждой пары собираем элемент списка `<li>`. `', '.join(v)` склеивает значения параметра.
- `html.escape` заменяет `<`, `>`, `&` на безопасные коды, чтобы пользователь не мог вставить в страницу свой HTML или скрипт.
- Если параметров нет, пустая строка превращается в текст-заглушку (так работает `or`).

```python
        page = (
            "<h1>WSGI-приложение</h1>"
            f"<p>Метод: <b>{html.escape(method)}</b></p>"
            ...
            f"<p>Клиент (REMOTE_ADDR): <b>{html.escape(environ['REMOTE_ADDR'])}</b></p>"
            f"<p>Параметры запроса:</p><ul>{rows}</ul>"
        )
        status, ctype, body = "200 OK", "text/html; charset=utf-8", page.encode()
```

Собираем страницу: метод, путь, адрес клиента, список параметров. `page.encode()` превращает текст в байты, потому что WSGI-приложение должно возвращать именно байты. Запоминаем статус, тип содержимого и тело.

## Маршрут `/echo`

```python
    elif path == "/echo":
        if method != "POST":
            start_response(
                "405 Method Not Allowed",
                [("Content-Type", "text/plain; charset=utf-8"), ("Allow", "POST")],
            )
            return [b"Use POST\n"]
```

Если запрос не POST, сразу отвечаем 405 с подсказкой `Allow: POST` и выходим из функции (`return`) с телом в виде списка из одного набора байт.

```python
        status, ctype, body = "200 OK", "application/octet-stream", read_body(environ)
        ctype = environ.get("CONTENT_TYPE") or ctype
```

Для POST читаем тело запроса и отправим его обратно. Тип содержимого берём такой же, как прислал клиент (если не прислал, то универсальный `application/octet-stream`).

## Любой другой путь

```python
    else:
        status = "404 Not Found"
        ctype = "text/html; charset=utf-8"
        body = f"<h1>404</h1><p>{html.escape(path)} не найден</p>".encode()
```

Именно здесь рождается 404 «от приложения»: оно не знает такого пути и сообщает об этом.

## Общий конец

```python
    start_response(status, [("Content-Type", ctype), ("Content-Length", str(len(body)))])
    return [body]
```

- `start_response(...)` сообщает серверу статус и заголовки. Это та самая функция, которую сервер передал внутрь, `Content-Length` тут нужен для точной длины тела.
- `return [body]` возвращает тело как список из одного куска байт. Сервер пройдёт по нему циклом `for part in result` и отправит клиенту.

# Как идёт один запрос

1. `accept()` принимает клиента и даёт `conn` и `addr`.
2. `read_headers` и `recv_exactly` читают запрос целиком, `parse_request` разбирает его.
3. `make_environ` собирает словарь, в нём `REMOTE_ADDR` это `addr[0]`.
4. `application(environ, start_response)` выбирает страницу по `PATH_INFO`, вызывает `start_response` и возвращает тело.
5. `send_response` формирует HTTP-ответ и отправляет клиенту.
6. `conn.close()` закрывает соединение, сервер ждёт следующего.

Если хотите, могу разобрать любой кусок ещё подробнее или подготовить вопросы, которые могут задать на защите по этому коду.
