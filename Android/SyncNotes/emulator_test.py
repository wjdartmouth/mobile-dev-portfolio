"""Run only with firebase emulators:exec --project demo-notes."""
import json
import secrets
import urllib.error
import urllib.request

opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
auth = "http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1/accounts:"
base = "http://127.0.0.1:8081/v1/projects/demo-notes/databases/(default)/documents/users/"


def request(url, token=None, data=None, expected=200):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    req = urllib.request.Request(url, data=json.dumps(data).encode() if data else None,
                                 headers=headers, method="PATCH" if token and data else None)
    try:
        response = opener.open(req, timeout=20)
    except urllib.error.HTTPError as error:
        response = error
    assert response.code == expected, (response.code, response.read())
    return json.load(response)


def login(account, signup=False):
    action = "signUp" if signup else "signInWithPassword"
    return request(auth + action + "?key=demo", data=dict(account, returnSecureToken=True))


def user():
    return dict(email=secrets.token_hex(10) + "@example.invalid", password=secrets.token_urlsafe())


account = user()
first = login(account, True)
a = first["idToken"]
b = login(account)["idToken"]
other = login(user(), True)["idToken"]
url = base + first["localId"] + "/notes/test"


def put(client, revision, deleted, expected=200):
    data = {"title": "note", "body": "", "createdAt": 1, "updatedAt": revision, "revision": revision,
            "mutationId": str(revision), "isDeleted": deleted, "isPinned": False}
    types = {bool: "booleanValue", str: "stringValue", int: "integerValue"}
    fields = {key: {types[type(value)]: value} for key, value in data.items()}
    request(url, client, {"fields": fields}, expected)


put(a, 3, False)
assert request(url, b)["fields"]["revision"]["integerValue"] == "3"
put(a, 5, False)
put(b, 4, False, 403)
put(b, 6, True)
put(a, 5, False, 403)
assert request(url, a)["fields"]["isDeleted"]["booleanValue"]
request(url, other, expected=403)
put(other, 7, False, 403)
print("PASS: two Auth sessions, stale edit, tombstone convergence, owner isolation")
