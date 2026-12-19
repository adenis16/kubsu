import io
import socket
import sys
from urllib.parse import unquote

from app import application


def recv_exactly(conn, n):
        data = b""
        while len(data) < n:
                resp = conn.recv(n - len(data))
                if not resp:
                        break
                else:
                        data += resp
        return data


def read_headers(conn):
        buf = b""
        while b"\r\n\r\n" not in buf:
                chunk = conn.recv(1024)
                if not chunk:
                        break
                buf += chunk
        head, _, rest = buf.partition(b"\r\n\r\n")
        return head.decode("iso-8859-1"), rest


def parse_request(conn):
        head, rest = read_headers(conn)
        lines = head.split("\r\n")
        method, target, version = lines[0].split(" ")
        headers = {}
        for line in lines[1:]:
                name, value = line.split(":", 1)
                headers[name.lower()] = value.strip()
        length = int(headers.get("content-length", 0))
        body = rest + recv_exactly(conn, length - len(rest))
        path, _, query = target.partition("?")
        return method, unquote(path), query, version, headers, body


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
                "wsgi.version": (1, 0),
                "wsgi.url_scheme": "http",
                "wsgi.input": io.BytesIO(body),
                "wsgi.errors": sys.stderr,
                "wsgi.multithread": False,
                "wsgi.multiprocess": False,
                "wsgi.run_once": False,
        }
        for name, value in headers.items():
                if name in ("content-type", "content-length"):
                        continue
                environ["HTTP_" + name.upper().replace("-", "_")] = value
        return environ


def send_response(conn, status, headers, body):
        names = [name.lower() for name, value in headers]
        if "content-length" not in names:
                headers.append(("Content-Length", str(len(body))))
        headers.append(("Connection", "close"))
        resp = f"HTTP/1.1 {status}\r\n"
        for name, value in headers:
                resp += f"{name}: {value}\r\n"
        resp += "\r\n"
        conn.sendall(resp.encode("iso-8859-1") + body)


def handle(conn, addr):
        method, path, query, version, headers, body = parse_request(conn)
        print(f"{method} {path}")
        environ = make_environ(method, path, query, version, headers, body, addr)

        response = {}
        chunks = []

        def start_response(status, response_headers, exc_info=None):
                response["status"] = status
                response["headers"] = list(response_headers)
                return chunks.append

        result = application(environ, start_response)
        for part in result:
                chunks.append(part)
        if hasattr(result, "close"):
                result.close()

        send_response(conn, response["status"], response["headers"], b"".join(chunks))


HOST = "192.168.1.1"
PORT = 8888

with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        s.bind((HOST, PORT))
        s.listen()
        while True:
                conn, addr = s.accept()
                print(f"Адрес клиента {addr}")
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
			
