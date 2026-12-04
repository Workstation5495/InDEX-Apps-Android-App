import gzip
import hashlib
import json
import os
import random
import re
import secrets
import socket
import threading
import time
import urllib.parse
from email.parser import BytesParser
from email.policy import default as email_policy
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

ROOT = os.path.dirname(os.path.abspath(__file__))
PROJECT_ROOT = os.path.dirname(ROOT)
DOWNLOADS_DIR = os.path.join(os.path.expanduser("~"), "Downloads")
PORT = 8000
START_TIME = time.time()
MAX_POST_BYTES = 100 * 1024 * 1024
DATA_LOCK = threading.RLock()
BLOCKED_STATIC = {"accounts.json", "flags.json", "reviews.json", "catalog.json", "server.py"}

_APK_META_CACHE = {}


def _is_within(base_dir, target_path):
    try:
        return os.path.commonpath([os.path.abspath(base_dir), os.path.abspath(target_path)]) == os.path.abspath(base_dir)
    except ValueError:
        return False


def _atomic_write_json(path, data):
    tmp = path + ".tmp." + str(threading.get_ident())
    with open(tmp, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
    os.replace(tmp, path)


def get_local_ips():
    ips = []
    try:
        hostname = socket.gethostname()
        for info in socket.getaddrinfo(hostname, None, socket.AF_INET):
            ip = info[4][0]
            if not ip.startswith("127.") and ip not in ips:
                ips.append(ip)
    except Exception:
        pass
    return ips or ["127.0.0.1"]


def resolve_apk_path(apk_rel):
    clean_rel = (apk_rel or "").split("?", 1)[0].split("#", 1)[0]
    rel = clean_rel.lstrip("/").replace("/", os.sep)
    candidate = os.path.abspath(os.path.join(ROOT, rel))
    if _is_within(ROOT, candidate) and os.path.isfile(candidate):
        return candidate
    if clean_rel and clean_rel.startswith("/apks/"):
        fname = os.path.basename(clean_rel)
        dl_candidate = os.path.abspath(os.path.join(DOWNLOADS_DIR, fname))
        if _is_within(DOWNLOADS_DIR, dl_candidate) and os.path.isfile(dl_candidate):
            return dl_candidate
    return None


def get_apk_meta(filepath):
    mtime = os.path.getmtime(filepath)
    size = os.path.getsize(filepath)
    with DATA_LOCK:
        cached = _APK_META_CACHE.get(filepath)
        if cached and cached[0] == mtime and cached[1] == size:
            return size, cached[2]
    h = hashlib.sha256()
    with open(filepath, "rb") as af:
        for chunk in iter(lambda: af.read(65536), b""):
            h.update(chunk)
    digest = h.hexdigest()
    with DATA_LOCK:
        _APK_META_CACHE[filepath] = (mtime, size, digest)
    return size, digest


# --- Minimal Protobuf Wire Encoder ---
def pb_varint(n):
    out = bytearray()
    n = int(n) & 0xFFFFFFFFFFFFFFFF
    while True:
        b = n & 0x7F
        n >>= 7
        if n:
            out.append(b | 0x80)
        else:
            out.append(b)
            break
    return bytes(out)


def pb_field_varint(field_num, val):
    return pb_varint((field_num << 3) | 0) + pb_varint(val)


def pb_field_bytes(field_num, data):
    if data is None:
        return b""
    if isinstance(data, str):
        data = data.encode("utf-8")
    return pb_varint((field_num << 3) | 2) + pb_varint(len(data)) + data


def pb_field_float(field_num, val):
    import struct
    return pb_varint((field_num << 3) | 5) + struct.pack("<f", float(val))


def encode_doc_v2(app, base_http):
    # AppDetails (DocumentDetails field 1)
    pkg = app.get("packageName", app.get("id", "app"))
    ad = b""
    ad += pb_field_bytes(1, app.get("developer", ""))
    ad += pb_field_varint(3, app.get("versionCode", 1))
    ad += pb_field_bytes(4, app.get("versionName", "1.0"))
    ad += pb_field_bytes(5, app.get("name", "App"))
    ad += pb_field_bytes(7, app.get("category", "Apps"))  # field 7 = appCategory (NOT 10!)
    ad += pb_field_varint(9, app.get("sizeBytes", 0))
    for perm in app.get("permissions", []):
        ad += pb_field_bytes(10, perm)  # field 10 = permission
    if app.get("developerEmail"):
        ad += pb_field_bytes(11, app["developerEmail"])
    if app.get("developerWebsite"):
        ad += pb_field_bytes(12, app["developerWebsite"])
    ad += pb_field_bytes(13, app.get("numDownloads", "1,000+"))
    ad += pb_field_bytes(14, pkg)
    ad += pb_field_bytes(15, app.get("recentChanges", ""))
    ad += pb_field_bytes(16, app.get("updatedAt", ""))
    doc_details = pb_field_bytes(1, ad)

    # Common.Offer (field 8 of DocV2)
    offer = pb_field_varint(1, 0) + pb_field_bytes(3, app.get("priceLabel", "Бесплатно")) + pb_field_varint(8, 1)

    # Doc.Image (field 10 of DocV2)
    icon_rel = app.get("iconUrl", "/icons/index.png")
    icon_url = icon_rel if icon_rel.startswith("http") else (base_http + icon_rel)
    img_msg = pb_field_varint(1, 4) + pb_field_bytes(5, icon_url)

    doc = b""
    doc += pb_field_bytes(1, pkg)
    doc += pb_field_bytes(2, pkg)
    doc += pb_field_varint(3, 1)
    doc += pb_field_varint(4, 3)
    doc += pb_field_bytes(5, app.get("name", "App"))
    doc += pb_field_bytes(6, app.get("developer", ""))
    doc += pb_field_bytes(7, app.get("descRu") or app.get("descEn") or "")
    doc += pb_field_bytes(8, offer)
    doc += pb_field_bytes(10, img_msg)
    for sc in app.get("screenshots", []):
        sc_url = sc if sc.startswith("http") else (base_http + sc)
        doc += pb_field_bytes(10, pb_field_varint(1, 1) + pb_field_bytes(5, sc_url))
    doc += pb_field_bytes(13, doc_details)
    if app.get("starRating"):
        ar = pb_field_float(2, app.get("starRating", 4.5)) + pb_field_varint(3, app.get("ratingsCount", 10))
        doc += pb_field_bytes(14, ar)
    doc += pb_field_bytes(16, "details?doc=" + urllib.parse.quote(pkg))
    doc += pb_field_bytes(17, f"market://details?id={pkg}")
    doc += pb_field_bytes(18, "rev?doc=" + urllib.parse.quote(pkg))
    return doc


def encode_container_doc(doc_id, title, children_bytes=b"", browse_url="", next_url="", banner_urls=None):
    cm = b""
    if browse_url:
        cm += pb_field_bytes(1, browse_url)
    if next_url:
        cm += pb_field_bytes(2, next_url)
    doc = pb_field_bytes(1, doc_id) + pb_field_bytes(2, doc_id) + pb_field_varint(3, 2) + pb_field_varint(4, 3)
    doc += pb_field_bytes(5, title)
    if banner_urls:
        for bu in banner_urls:
            doc += pb_field_bytes(10, pb_field_varint(1, 2) + pb_field_bytes(5, bu))
    doc += children_bytes
    if cm:
        doc += pb_field_bytes(12, cm)
    return doc


def load_reviews():
    path = os.path.join(ROOT, "reviews.json")
    with DATA_LOCK:
        if not os.path.isfile(path):
            return {}
        try:
            with open(path, "r", encoding="utf-8") as f:
                return json.load(f)
        except Exception:
            return {}


def save_reviews(data):
    path = os.path.join(ROOT, "reviews.json")
    with DATA_LOCK:
        _atomic_write_json(path, data)


def load_accounts():
    path = os.path.join(ROOT, "accounts.json")
    with DATA_LOCK:
        if not os.path.isfile(path):
            return {"users": {}, "tos_devices": [], "library": {}}
        try:
            with open(path, "r", encoding="utf-8") as f:
                data = json.load(f)
                data.setdefault("users", {})
                data.setdefault("tos_devices", [])
                data.setdefault("library", {})
                return data
        except Exception:
            return {"users": {}, "tos_devices": [], "library": {}}


def save_accounts(data):
    path = os.path.join(ROOT, "accounts.json")
    with DATA_LOCK:
        _atomic_write_json(path, data)


def encode_review_response(reviews):
    get_resp = b""
    for r in reviews:
        rev = b""
        rev += pb_field_bytes(1, r.get("author", "User"))
        rev += pb_field_bytes(4, r.get("version", ""))
        rev += pb_field_varint(5, r.get("ts", 0))
        rev += pb_field_varint(6, r.get("rating", 5))
        rev += pb_field_bytes(7, r.get("title", ""))
        rev += pb_field_bytes(8, r.get("comment", ""))
        get_resp += pb_field_bytes(1, rev)
    get_resp += pb_field_varint(2, len(reviews))
    return pb_field_bytes(1, get_resp)


def wrap_payload(payload_field_num, msg_bytes):
    payload = pb_field_bytes(payload_field_num, msg_bytes)
    return pb_field_bytes(1, payload)


def load_catalog():
    path = os.path.join(ROOT, "catalog.json")
    try:
        with DATA_LOCK:
            with open(path, "r", encoding="utf-8") as f:
                data = json.load(f)
    except Exception:
        data = {"apps": []}
    if not isinstance(data, dict):
        data = {"apps": []}

    for app in data.get("apps", []):
        local_apk = resolve_apk_path(app.get("apkUrl", ""))
        if local_apk:
            size_bytes, sha = get_apk_meta(local_apk)
            app["sizeBytes"] = size_bytes
            app["sha256"] = sha

    banner_urls = []
    seen_banners = set()
    for candidate_dir, url_prefix in [
        (os.path.join(ROOT, "banners"), "/banners/"),
        (ROOT, "/assets/"),
        (os.path.join(PROJECT_ROOT, "assets"), "/assets/"),
    ]:
        if os.path.isdir(candidate_dir):
            for fname in sorted(os.listdir(candidate_dir)):
                low = fname.lower()
                if (url_prefix == "/banners/" or low.startswith("baner") or low.startswith("banner")) and low.endswith((".png", ".jpg", ".jpeg")):
                    if fname not in seen_banners:
                        seen_banners.add(fname)
                        fpath = os.path.join(candidate_dir, fname)
                        banner_urls.append(url_prefix + fname + "?v=" + str(int(os.path.getmtime(fpath))))

    data["bannerUrls"] = banner_urls
    data["bannerUrl"] = banner_urls[0] if banner_urls else ""

    return data


def find_app(catalog, doc_id):
    for app in catalog.get("apps", []):
        if app.get("packageName") == doc_id or app.get("id") == doc_id:
            return app
    return None


class StoreHandler(BaseHTTPRequestHandler):
    def address_string(self):
        return self.client_address[0]

    def base_http(self):
        host = self.headers.get("Host") or f"127.0.0.1:{PORT}"
        return "http://" + host

    def send_proto(self, data):
        ae = self.headers.get("Accept-Encoding", "").lower()
        try:
            if "gzip" in ae:
                data = gzip.compress(data)
                self.send_response(200)
                self.send_header("Content-Type", "application/x-protobuf")
                self.send_header("Content-Encoding", "gzip")
                self.send_header("Content-Length", str(len(data)))
                self.end_headers()
                self.wfile.write(data)
                return
            self.send_response(200)
            self.send_header("Content-Type", "application/x-protobuf")
            self.send_header("Content-Length", str(len(data)))
            self.end_headers()
            self.wfile.write(data)
        except (BrokenPipeError, ConnectionResetError, ConnectionAbortedError):
            pass

    def send_json(self, obj, code=200):
        payload = json.dumps(obj, ensure_ascii=False, indent=2).encode("utf-8")
        try:
            self.send_response(code)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(payload)))
            self.end_headers()
            self.wfile.write(payload)
        except (BrokenPipeError, ConnectionResetError, ConnectionAbortedError):
            pass

    def do_HEAD(self):
        parsed = urllib.parse.urlparse(self.path)
        path = urllib.parse.unquote(parsed.path)
        safe_path = self._resolve_static(path)
        if safe_path:
            self.send_response(200)
            self.send_header("Content-Type", self._guess_ctype(safe_path))
            self.send_header("Content-Length", str(os.path.getsize(safe_path)))
            self.end_headers()
            return
        self.send_error(404, "Not found")

    def _resolve_static(self, path):
        if path.startswith("/fdfe/"):
            path = path[5:]
        if path.startswith("/assets/baner") or path.startswith("/assets/banner"):
            fname = os.path.basename(path)
            low_f = fname.lower()
            if low_f in BLOCKED_STATIC or not (low_f.endswith(".png") or low_f.endswith(".jpg") or low_f.endswith(".jpeg")):
                return None
            for candidate in [
                os.path.join(ROOT, fname),
                os.path.join(PROJECT_ROOT, "assets", fname),
            ]:
                if os.path.isfile(candidate):
                    return candidate
            return None
        rel = path.lstrip("/").replace("/", os.sep)
        safe_path = os.path.abspath(os.path.join(ROOT, rel))
        bname = os.path.basename(safe_path).lower()
        if bname in BLOCKED_STATIC or bname.endswith(".py") or bname.endswith(".pyc") or bname.endswith(".json"):
            return None
        if _is_within(ROOT, safe_path) and os.path.isfile(safe_path):
            return safe_path
        if path.startswith("/apks/") and path.lower().endswith(".apk"):
            fname = os.path.basename(path)
            dl_candidate = os.path.abspath(os.path.join(DOWNLOADS_DIR, fname))
            if _is_within(DOWNLOADS_DIR, dl_candidate) and os.path.isfile(dl_candidate):
                return dl_candidate
        return None

    def _guess_ctype(self, filepath):
        low = filepath.lower()
        if low.endswith(".png"):
            return "image/png"
        if low.endswith(".jpg") or low.endswith(".jpeg"):
            return "image/jpeg"
        if low.endswith(".apk"):
            return "application/vnd.android.package-archive"
        return "application/octet-stream"

    def do_GET(self):
        parsed = urllib.parse.urlparse(self.path)
        path = urllib.parse.unquote(parsed.path)
        qs = urllib.parse.parse_qs(parsed.query)
        base = self.base_http()

        # --- Status Dashboard & JSON ---
        if path == "/" or path == "/index.html":
            catalog = load_catalog()
            apps = catalog.get("apps", [])
            revs = load_reviews()
            rev_total = sum(len(v) for v in revs.values())
            html = (
                "<!doctype html><html><head><meta charset='utf-8'>"
                "<title>InDEX Apps FDFE Server</title>"
                "<style>body{font-family:sans-serif;background:#16191c;color:#e4e8ec;padding:24px;}"
                "h1{color:#76b900;}code{background:#22262b;padding:2px 6px;border-radius:3px;}"
                "li{margin:4px 0;}</style></head><body>"
                f"<h1>InDEX Apps FDFE Server</h1>"
                f"<p>FDFE Endpoint: <code>{base}/fdfe</code></p>"
                f"<p>Apps: <b>{len(apps)}</b> | Reviews: <b>{rev_total}</b> | "
                f"Banners: <b>{len(catalog.get('bannerUrls', []))}</b> | "
                f"Uptime: <b>{int(time.time() - START_TIME)}s</b></p>"
                "<ul><li><code>/fdfe/toc</code></li><li><code>/fdfe/browse</code></li>"
                "<li><code>/fdfe/list?c=3</code></li><li><code>/fdfe/search?c=3&amp;q=...</code></li>"
                "<li><code>/fdfe/details?doc=...</code></li><li><code>/fdfe/purchase</code></li>"
                "<li><code>/fdfe/rev?doc=...</code></li><li><code>/fdfe/addReview</code></li>"
                "<li><code>/fdfe/api/checkin</code></li><li><code>/api/status</code></li></ul>"
                "</body></html>"
            ).encode("utf-8")
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.send_header("Content-Length", str(len(html)))
            self.end_headers()
            self.wfile.write(html)
            return

        if path in ("/api/status", "/fdfe/api/status"):
            catalog = load_catalog()
            revs = load_reviews()
            self.send_json({
                "ok": True,
                "uptimeSec": int(time.time() - START_TIME),
                "appCount": len(catalog.get("apps", [])),
                "reviewCount": sum(len(v) for v in revs.values()),
                "bannerCount": len(catalog.get("bannerUrls", [])),
                "localIps": get_local_ips(),
            })
            return

        # --- FDFE Protobuf Endpoints ---
        if path == "/fdfe/toc":
            corpus = pb_field_varint(1, 3) + pb_field_bytes(2, "Apps & Games") + pb_field_bytes(3, "browse?cat=all")
            toc = pb_field_bytes(1, corpus) + pb_field_bytes(4, "browse?cat=all")
            self.send_proto(wrap_payload(6, toc))
            return

        if path == "/fdfe/browse":
            cat_param = (qs.get("cat", ["all"])[0]).strip().lower()
            tab_param = (qs.get("tab", [""])[0]).strip().lower()
            if tab_param:
                contents = f"list?cat={urllib.parse.quote(cat_param)}&tab={urllib.parse.quote(tab_param)}"
                browse = pb_field_bytes(1, contents)
                self.send_proto(wrap_payload(7, browse))
                return
            contents = f"list?cat={urllib.parse.quote(cat_param)}&tabs=1"
            browse = pb_field_bytes(1, contents) + pb_field_bytes(2, "list?cat=promos")
            cat_links = [
                ("Приложения", "browse?cat=apps"),
                ("Игры", "browse?cat=games"),
            ]
            catalog = load_catalog()
            seen_c = {"apps", "games"}
            for app in catalog.get("apps", []):
                c = (app.get("category") or "").strip()
                if c and c.lower() not in seen_c:
                    seen_c.add(c.lower())
                    cat_links.append((c, "browse?cat=" + urllib.parse.quote(c.lower())))
            for cname, curl in cat_links:
                link = pb_field_bytes(1, cname) + pb_field_bytes(3, curl)
                browse += pb_field_bytes(3, link)
            self.send_proto(wrap_payload(7, browse))
            return

        if path == "/fdfe/library":
            dev_id = self.headers.get("X-DFE-Device-Id", "default")
            accts = load_accounts()
            pkgs = accts.get("library", {}).get(dev_id, [])
            catalog = load_catalog()
            list_msg = b""
            for app in catalog.get("apps", []):
                if pkgs and app.get("packageName") in pkgs:
                    list_msg += pb_field_bytes(2, encode_doc_v2(app, base))
            self.send_proto(wrap_payload(1, list_msg))
            return

        if path == "/fdfe/list":
            cat_filter = (qs.get("cat", [""])[0]).strip().lower()
            tab_filter = (qs.get("tab", [""])[0]).strip().lower()
            tabs_mode = (qs.get("tabs", ["0"])[0]).strip() == "1"
            catalog = load_catalog()

            if cat_filter == "promos":
                banners = [b if b.startswith("http") else (base + b) for b in catalog.get("bannerUrls", [])]
                sub_apps = encode_container_doc("home:apps", "Приложения", browse_url="browse?cat=apps", banner_urls=banners[:1])
                sub_games = encode_container_doc("home:games", "Игры", browse_url="browse?cat=games", banner_urls=banners[1:])
                root_doc = encode_container_doc(
                    "home:promos", "Главная",
                    children_bytes=pb_field_bytes(11, sub_apps) + pb_field_bytes(11, sub_games),
                    browse_url="browse?cat=all",
                    banner_urls=banners if not sub_apps else None,
                )
                self.send_proto(wrap_payload(1, pb_field_bytes(2, root_doc)))
                return

            if tabs_mode:
                c_q = urllib.parse.quote(cat_filter or "all")
                list_msg = b""
                for tid, ttitle in [
                    ("all", "Все"),
                    ("popular", "Популярные"),
                    ("latest", "Новые"),
                ]:
                    tdoc = encode_container_doc(f"tab:{c_q}:{tid}", ttitle, browse_url=f"browse?cat={c_q}&tab={tid}")
                    list_msg += pb_field_bytes(2, tdoc)
                self.send_proto(wrap_payload(1, list_msg))
                return

            try:
                offset = max(0, int(qs.get("o", ["0"])[0]))
            except Exception:
                offset = 0
            try:
                limit = max(1, min(100, int(qs.get("n", ["20"])[0])))
            except Exception:
                limit = 20

            matched = []
            for app in catalog.get("apps", []):
                c_low = (app.get("category") or "").strip().lower()
                if cat_filter and cat_filter != "all":
                    if cat_filter == "games":
                        if "game" not in c_low and "игр" not in c_low:
                            continue
                    elif cat_filter == "apps":
                        if "game" in c_low or "игр" in c_low:
                            continue
                    elif c_low != cat_filter:
                        continue
                matched.append(app)

            if tab_filter == "latest":
                matched.sort(key=lambda a: a.get("updatedAt", ""), reverse=True)
            elif tab_filter == "popular":
                matched.sort(key=lambda a: float(a.get("starRating", 0)), reverse=True)

            page = matched[offset:offset + limit]
            next_url = ""
            if offset + limit < len(matched):
                next_url = f"list?cat={urllib.parse.quote(cat_filter or 'all')}&tab={urllib.parse.quote(tab_filter)}&o={offset + limit}&n={limit}"

            children = b""
            for app in page:
                children += pb_field_bytes(11, encode_doc_v2(app, base))
            container = encode_container_doc("list:page", cat_filter or "all", children_bytes=children, next_url=next_url)
            self.send_proto(wrap_payload(1, pb_field_bytes(2, container)))
            return

        if path == "/fdfe/search":
            q = (qs.get("q", [""])[0]).strip().lower()
            catalog = load_catalog()
            sr_msg = pb_field_bytes(1, q)
            for app in catalog.get("apps", []):
                hay = (
                    app.get("name", "")
                    + " " + app.get("packageName", "")
                    + " " + app.get("developer", "")
                    + " " + app.get("category", "")
                ).lower()
                if not q or q in hay:
                    sr_msg += pb_field_bytes(5, encode_doc_v2(app, base))  # field 5 = DocV2 (NOT 4!)
            self.send_proto(wrap_payload(5, sr_msg))
            return

        if path == "/fdfe/details":
            doc_id = qs.get("doc", [""])[0]
            catalog = load_catalog()
            found = find_app(catalog, doc_id)
            if not found:
                self.send_error(404, "Doc not found")
                return
            dr = pb_field_bytes(4, encode_doc_v2(found, base))
            self.send_proto(wrap_payload(2, dr))
            return

        if path == "/fdfe/rev":
            doc_id = qs.get("doc", [""])[0]
            all_revs = load_reviews()
            revs = all_revs.get(doc_id, [])
            self.send_proto(wrap_payload(3, encode_review_response(revs)))
            return

        if path == "/fdfe/delivery":
            doc_id = qs.get("doc", [""])[0]
            self._handle_delivery(doc_id, base, as_buy=False)
            return

        # --- JSON & Static Endpoints ---
        if path == "/api/catalog.json" or path == "/fdfe/api/catalog.json":
            self.send_json(load_catalog())
            return

        if path == "/api/apps":
            catalog = load_catalog()
            out = []
            for idx, a in enumerate(catalog.get("apps", []), start=1):
                item = dict(a)
                item.setdefault("id", idx)
                out.append(item)
            self.send_json(out)
            return

        if path == "/api/versions":
            doc_id = qs.get("doc", [""])[0]
            catalog = load_catalog()
            found = find_app(catalog, doc_id)
            if not found:
                self.send_json({"versions": []})
                return
            vers = [{
                "version": found.get("versionName", "1.0"),
                "version_code": found.get("versionCode", 1),
                "min_api": found.get("minSdk", 9),
                "is_current": True,
                "apk_url": found.get("apkUrl", ""),
            }]
            self.send_json({"versions": vers})
            return

        if path == "/api/dev/apps":
            auth = self.headers.get("Authorization", "")
            tok = auth[7:].strip() if auth.startswith("Bearer ") else ""
            if not tok:
                self.send_json({"success": False, "error": "Unauthorized"}, code=401)
                return
            with DATA_LOCK:
                accts = load_accounts()
            user = None
            for u in accts.get("users", {}).values():
                if u.get("authToken") == tok:
                    user = u
                    break
            if not user:
                self.send_json({"success": False, "error": "Invalid token"}, code=403)
                return
            uname = user.get("username") or user.get("email") or ""
            catalog = load_catalog()
            mine = [a for a in catalog.get("apps", []) if (a.get("developer") or "").lower() == uname.lower()]
            self.send_json({"success": True, "canWrite": True, "developer": uname, "apps": mine})
            return

        safe_path = self._resolve_static(path)
        if safe_path:
            self.serve_file(safe_path, self._guess_ctype(safe_path))
            return

        self.send_error(404, "Not found")

    def _handle_delivery(self, doc_id, base, as_buy=True):
        catalog = load_catalog()
        found = find_app(catalog, doc_id)
        if not found:
            self.send_error(404, "Doc not found")
            return
        apk_rel = found.get("apkUrl", "")
        if not apk_rel:
            self.send_error(404, "APK not available")
            return
        dl_url = apk_rel if apk_rel.startswith("http") else (base + apk_rel)
        size_bytes = found.get("sizeBytes", 0)
        delivery = pb_field_varint(1, size_bytes) + pb_field_bytes(3, dl_url)
        if as_buy:
            ps = pb_field_bytes(8, delivery)
            buy = pb_field_bytes(39, ps)
            self.send_proto(wrap_payload(4, buy))
        else:
            dr = pb_field_bytes(2, delivery)
            self.send_proto(wrap_payload(21, dr))

    def do_POST(self):
        parsed = urllib.parse.urlparse(self.path)
        path = urllib.parse.unquote(parsed.path)
        if "chunked" in (self.headers.get("Transfer-Encoding", "") or "").lower():
            chunks = []
            total = 0
            while True:
                line = self.rfile.readline(64).strip()
                if not line:
                    break
                try:
                    sz = int(line.split(b";", 1)[0], 16)
                except ValueError:
                    self.send_json({"ok": False, "error": "Invalid chunk size"}, code=400)
                    return
                if sz == 0:
                    self.rfile.readline(64)
                    break
                total += sz
                if total > MAX_POST_BYTES:
                    self.send_json({"ok": False, "error": "Payload too large"}, code=413)
                    return
                chunks.append(self.rfile.read(sz))
                self.rfile.read(2)
            raw = b"".join(chunks)
        else:
            try:
                length = int(self.headers.get("Content-Length", "0"))
            except ValueError:
                self.send_json({"ok": False, "error": "Invalid Content-Length"}, code=400)
                return
            if length < 0 or length > MAX_POST_BYTES:
                self.send_json({"ok": False, "error": "Payload too large"}, code=413)
                return
            raw = self.rfile.read(length) if length > 0 else b""
        base = self.base_http()

        if path == "/fdfe/acceptTos":
            dev_id = self.headers.get("X-DFE-Device-Id", "")
            if dev_id:
                with DATA_LOCK:
                    accts = load_accounts()
                    if dev_id not in accts["tos_devices"]:
                        accts["tos_devices"].append(dev_id)
                        save_accounts(accts)
            self.send_proto(wrap_payload(22, b""))
            return

        if path in ("/account/logout", "/api/logout"):
            self.send_json({"success": True, "ok": True})
            return

        if path in ("/fdfe/login", "/api/login", "/api/register", "/account/login", "/account/register"):
            ctype = (self.headers.get("Content-Type") or "").lower()
            if "application/json" in ctype:
                try:
                    j = json.loads(raw.decode("utf-8", errors="ignore") or "{}")
                except Exception:
                    j = {}
                if not isinstance(j, dict):
                    j = {}
                username = str(j.get("username") or j.get("nick") or j.get("email") or "").strip()
                email = str(j.get("email") or "").strip()
                password = str(j.get("password") or "")
            else:
                params = urllib.parse.parse_qs(raw.decode("utf-8", errors="ignore"))
                username = (params.get("username", params.get("nick", params.get("email", [""])))[0]).strip()
                email = (params.get("email", [""])[0]).strip()
                password = params.get("password", [""])[0]

            if not username:
                self.send_json({"success": False, "ok": False, "error": "Missing username or email"}, code=400)
                return
            with DATA_LOCK:
                accts = load_accounts()
                user = accts["users"].get(username)
                if not user:
                    user = next((u for u in accts["users"].values()
                                 if (u.get("email") or "").lower() == username.lower()
                                 or (u.get("username") or "").lower() == username.lower()), None)
                pw_hash = hashlib.sha256(password.encode("utf-8")).hexdigest() if password else ""
                if path in ("/api/register", "/account/register"):
                    if not password:
                        self.send_json({"success": False, "ok": False, "error": "Password is required"}, code=400)
                        return
                    if user:
                        self.send_json({"success": False, "ok": False, "error": "User already exists"}, code=409)
                        return
                    token = secrets.token_hex(16)
                    uid = len(accts["users"]) + 1
                    user = {
                        "id": uid,
                        "username": username,
                        "email": email or username,
                        "passwordHash": pw_hash,
                        "authToken": token,
                        "createdAt": int(time.time()),
                    }
                    accts["users"][username] = user
                    save_accounts(accts)
                else:
                    if not user or not user.get("passwordHash") or pw_hash != user.get("passwordHash"):
                        self.send_json({"success": False, "ok": False, "error": "Неверный ник или пароль"}, code=401)
                        return
            self.send_json({
                "success": True,
                "ok": True,
                "id": user.get("id", 0),
                "username": user.get("username", username),
                "email": user.get("email", ""),
                "token": user["authToken"],
                "authToken": user["authToken"],
            })
            return

        if path in ("/api/dev/upload", "/api/dev/edit"):
            auth = self.headers.get("Authorization", "")
            tok = auth[7:].strip() if auth.startswith("Bearer ") else ""
            if not tok:
                self.send_json({"success": False, "error": "Unauthorized"}, code=401)
                return
            with DATA_LOCK:
                accts = load_accounts()
                dev_user = next((u for u in accts.get("users", {}).values() if u.get("authToken") == tok), None)
            if not dev_user:
                self.send_json({"success": False, "error": "Invalid token"}, code=403)
                return
            dev_name = dev_user.get("username") or dev_user.get("email") or "InDEX Dev"

            is_edit = path == "/api/dev/edit"
            ctype = (self.headers.get("Content-Type", "") or "").replace("\r", "").replace("\n", "")
            if "multipart/form-data" not in ctype.lower():
                self.send_json({"success": False, "error": "Expected multipart/form-data"}, code=400)
                return
            msg_bytes = f"Content-Type: {ctype}\r\nMIME-Version: 1.0\r\n\r\n".encode("utf-8") + raw
            msg = BytesParser(policy=email_policy).parsebytes(msg_bytes)
            if not msg.is_multipart():
                self.send_json({"success": False, "error": "Invalid multipart/form-data"}, code=400)
                return
            fields = {}
            files = {}
            for part in msg.iter_parts():
                name = part.get_param("name", header="content-disposition")
                fname = part.get_filename()
                payload = part.get_payload(decode=True) or b""
                if not name:
                    continue
                if fname is not None:
                    if fname:
                        files[name] = (os.path.basename(fname), payload)
                else:
                    fields[name] = payload.decode("utf-8", errors="replace").strip()

            app_name = fields.get("name", "")
            pkg = re.sub(r"[^a-zA-Z0-9._-]", "_", fields.get("packageName", ""))
            if not app_name or not pkg or (not is_edit and "apk" not in files):
                self.send_json({"success": False, "error": "Missing name, packageName, or apk"}, code=400)
                return
            apks_dir = os.path.join(ROOT, "apks")
            icons_dir = os.path.join(ROOT, "icons")
            os.makedirs(apks_dir, exist_ok=True)
            os.makedirs(icons_dir, exist_ok=True)
            ver_name = fields.get("versionName", "1.0.0") or "1.0.0"
            try:
                ver_code = int(fields.get("versionCode", "1") or "1")
            except ValueError:
                ver_code = 1
            cat = fields.get("category", "user") or "user"
            if fields.get("isGame") == "1" and "game" not in cat.lower():
                cat = "Games"
            with DATA_LOCK:
                cat_path = os.path.join(ROOT, "catalog.json")
                try:
                    with open(cat_path, "r", encoding="utf-8") as f:
                        catalog = json.load(f)
                except Exception:
                    catalog = {"apps": []}
                if not isinstance(catalog, dict):
                    catalog = {"apps": []}
                apps = catalog.setdefault("apps", [])
                prev = next((a for a in apps if a.get("packageName") == pkg), None)
                if is_edit and prev is None:
                    self.send_json({"success": False, "error": "App not found"}, code=404)
                    return
                if prev is not None and (prev.get("developer") or "").lower() != dev_name.lower():
                    self.send_json({"success": False, "error": "Forbidden"}, code=403)
                    return
                apk_rel = ""
                if "apk" in files:
                    apk_fname = f"{pkg}_v{ver_code}.apk"
                    with open(os.path.join(apks_dir, apk_fname), "wb") as f:
                        f.write(files["apk"][1])
                    apk_rel = f"/apks/{apk_fname}"
                icon_rel = ""
                if "icon" in files:
                    icon_fname = f"{pkg}.png"
                    with open(os.path.join(icons_dir, icon_fname), "wb") as f:
                        f.write(files["icon"][1])
                    icon_rel = f"/icons/{icon_fname}"
                apps = [a for a in apps if a.get("packageName") != pkg]
                entry = dict(prev) if prev else {}
                entry.update({
                    "id": pkg,
                    "packageName": pkg,
                    "name": app_name,
                    "developer": dev_name,
                    "versionName": ver_name,
                    "versionCode": ver_code,
                    "category": cat,
                    "summaryRu": fields.get("description", ""),
                    "summaryEn": fields.get("description", ""),
                    "descRu": fields.get("description", ""),
                    "descEn": fields.get("description", ""),
                    "iconUrl": icon_rel or (prev.get("iconUrl", "") if prev else ""),
                    "apkUrl": apk_rel or (prev.get("apkUrl", "") if prev else ""),
                    "minSdk": entry.get("minSdk", 9),
                    "abi": entry.get("abi", "universal"),
                    "updatedAt": time.strftime("%Y-%m-%d"),
                })
                apps.insert(0, entry)
                catalog["apps"] = apps
                _atomic_write_json(cat_path, catalog)
            self.send_json({"success": True, "ok": True, "packageName": pkg})
            return

        if path == "/api/dev/delete":
            auth = self.headers.get("Authorization", "")
            tok = auth[7:].strip() if auth.startswith("Bearer ") else ""
            if not tok:
                self.send_json({"success": False, "error": "Unauthorized"}, code=401)
                return
            with DATA_LOCK:
                accts = load_accounts()
                dev_user = next((u for u in accts.get("users", {}).values() if u.get("authToken") == tok), None)
            if not dev_user:
                self.send_json({"success": False, "error": "Invalid token"}, code=403)
                return
            dev_name = dev_user.get("username") or dev_user.get("email") or ""
            try:
                j = json.loads(raw.decode("utf-8", errors="ignore") or "{}")
            except Exception:
                j = {}
            if not isinstance(j, dict):
                j = {}
            pkg = re.sub(r"[^a-zA-Z0-9._-]", "_", str(j.get("packageName") or ""))
            if not pkg:
                self.send_json({"success": False, "error": "Missing packageName"}, code=400)
                return
            with DATA_LOCK:
                cat_path = os.path.join(ROOT, "catalog.json")
                try:
                    with open(cat_path, "r", encoding="utf-8") as f:
                        catalog = json.load(f)
                except Exception:
                    catalog = {"apps": []}
                if not isinstance(catalog, dict):
                    catalog = {"apps": []}
                apps = catalog.get("apps", [])
                target = next((a for a in apps if a.get("packageName") == pkg), None)
                if not target:
                    self.send_json({"success": False, "error": "App not found"}, code=404)
                    return
                if (target.get("developer") or "").lower() != dev_name.lower():
                    self.send_json({"success": False, "error": "Forbidden"}, code=403)
                    return
                catalog["apps"] = [a for a in apps if a.get("packageName") != pkg]
                _atomic_write_json(cat_path, catalog)
            self.send_json({"success": True, "ok": True})
            return

        if path == "/fdfe/flagContent":
            params = urllib.parse.parse_qs(raw.decode("utf-8", errors="ignore"))
            doc_id = params.get("doc", [""])[0]
            msg = params.get("msg", [""])[0]
            flags_path = os.path.join(ROOT, "flags.json")
            with DATA_LOCK:
                flags = []
                if os.path.isfile(flags_path):
                    try:
                        with open(flags_path, "r", encoding="utf-8") as f:
                            flags = json.load(f)
                    except Exception:
                        flags = []
                if not isinstance(flags, list):
                    flags = []
                flags.append({"doc": doc_id, "reason": msg, "ts": int(time.time() * 1000)})
                _atomic_write_json(flags_path, flags)
            self.send_proto(wrap_payload(22, b""))
            return

        if path == "/fdfe/rate":
            self.send_proto(wrap_payload(22, b""))
            return

        if path == "/fdfe/addReview":
            params = urllib.parse.parse_qs(raw.decode("utf-8", errors="ignore"))
            doc_id = params.get("doc", [""])[0]
            title = params.get("title", [""])[0]
            content = params.get("content", [""])[0]
            author = params.get("author", [""])[0].strip() or self.headers.get("X-DFE-Device-Id", "")[:12] or "Android User"
            try:
                rating = max(1, min(5, int(params.get("rating", ["5"])[0])))
            except Exception:
                rating = 5
            catalog = load_catalog()
            app = find_app(catalog, doc_id)
            if not doc_id or not app:
                self.send_json({"success": False, "error": "App not found"}, code=404)
                return
            ver = app.get("versionName", "")
            with DATA_LOCK:
                all_revs = load_reviews()
                revs = all_revs.setdefault(doc_id, [])
                revs.insert(0, {
                    "author": author,
                    "version": ver,
                    "title": title,
                    "comment": content,
                    "rating": rating,
                    "ts": int(time.time() * 1000),
                })
                save_reviews(all_revs)
            self.send_proto(wrap_payload(3, encode_review_response(revs)))
            return

        if path == "/fdfe/purchase":
            params = urllib.parse.parse_qs(raw.decode("utf-8", errors="ignore"))
            doc_id = params.get("doc", [""])[0]
            dev_id = self.headers.get("X-DFE-Device-Id", "default")
            catalog = load_catalog()
            if doc_id and find_app(catalog, doc_id):
                with DATA_LOCK:
                    accts = load_accounts()
                    lib = accts["library"].setdefault(dev_id, [])
                    if doc_id not in lib:
                        lib.append(doc_id)
                        save_accounts(accts)
            self._handle_delivery(doc_id, base, as_buy=True)
            return

        if path == "/fdfe/delivery":
            params = urllib.parse.parse_qs(raw.decode("utf-8", errors="ignore"))
            doc_id = params.get("doc", [""])[0]
            self._handle_delivery(doc_id, base, as_buy=False)
            return

        if path in ("/api/checkin", "/fdfe/api/checkin"):
            catalog = load_catalog()
            apps = catalog.get("apps", [])
            pick = random.choice(apps) if apps else None
            if pick:
                rec = {
                    "title": "InDEX Apps",
                    "message": f"{pick.get('name', 'App')} ({pick.get('versionName', '1.0')}) — {pick.get('category', 'Apps')}",
                    "appId": pick.get("packageName", ""),
                    "iconUrl": pick.get("iconUrl", ""),
                }
            else:
                rec = None
            self.send_json({"ok": True, "serverTime": int(time.time()), "recommendation": rec})
            return

        self.send_error(404, "Not found")

    def serve_file(self, filepath, content_type):
        size = os.path.getsize(filepath)
        range_hdr = self.headers.get("Range")
        start = 0
        end = max(0, size - 1)
        status = 200
        if size > 0 and range_hdr and range_hdr.startswith("bytes="):
            try:
                spec = range_hdr[6:].split(",")[0].strip()
                p_start, p_end = spec.split("-", 1)
                if p_start == "" and p_end != "":
                    suffix = int(p_end)
                    start = max(0, size - suffix)
                    end = size - 1
                else:
                    if p_start:
                        start = max(0, int(p_start))
                    if p_end:
                        end = min(size - 1, int(p_end))
                if start <= end < size:
                    status = 206
                else:
                    self.send_response(416)
                    self.send_header("Content-Range", f"bytes */{size}")
                    self.end_headers()
                    return
            except Exception:
                start, end = 0, max(0, size - 1)

        length = 0 if size == 0 else max(0, end - start + 1)
        self.send_response(status)
        self.send_header("Content-Type", content_type)
        self.send_header("Accept-Ranges", "bytes")
        self.send_header("Content-Length", str(length))
        if status == 206:
            self.send_header("Content-Range", f"bytes {start}-{end}/{size}")
        self.end_headers()
        if length == 0:
            return
        try:
            with open(filepath, "rb") as f:
                f.seek(start)
                remaining = length
                while remaining > 0:
                    chunk = f.read(min(262144, remaining))
                    if not chunk:
                        break
                    self.wfile.write(chunk)
                    remaining -= len(chunk)
        except (BrokenPipeError, ConnectionResetError, ConnectionAbortedError):
            pass


if __name__ == "__main__":
    server = ThreadingHTTPServer(("0.0.0.0", PORT), StoreHandler)
    print("=== InDEX Apps FDFE Server ===")
    for ip in get_local_ips():
        print(f"  -> http://{ip}:{PORT}/fdfe")
    print("Press Ctrl+C to stop.")
    server.serve_forever()
