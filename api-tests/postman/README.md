# Postman API tests

A Postman collection that tests the public demo API [JSONPlaceholder](https://jsonplaceholder.typicode.com). No login or API key needed. It has 10 requests and 47 checks.

## How to run

**In Postman**
1. Click **Import** and choose `jsonplaceholder.postman_collection.json`.
2. Open the collection and click **Run**.

**From the terminal** (needs Node.js), from the root of this repo:
```bash
npx newman run api-tests/postman/jsonplaceholder.postman_collection.json
```
Newman is Postman's command-line runner. It is also how a collection can run in CI.

## What is tested

| Folder | Request | Main checks |
| --- | --- | --- |
| 1. Read | `GET /posts` | 200, 100 posts, field types, unique ids, saves `postId` |
| | `GET /posts/{{postId}}` | 200, JSON schema, correct id |
| | `GET /posts?userId=1` | 200, not empty, every post belongs to user 1 |
| | `GET /posts/{{postId}}/comments` | 200, comments belong to the post, email format |
| 2. Create, update, delete | `POST /posts` | 201, new id, response repeats the data sent |
| | `PUT /posts/1` | 200, all fields replaced |
| | `PATCH /posts/1` | 200, title changed, other fields still there |
| | `DELETE /posts/1` | 200, empty object |
| 3. Negative | `GET /posts/9999` | 404, no post data |
| | `POST /posts` with `{}` | Records a known gap (see below) |

Two more checks run after every request: the response time is under 5 seconds and the content type is JSON.

## Ideas used here
- **Collection variables:** `baseUrl` is stored once, so the collection can point to another server by changing one value.
- **Request chaining:** the first request saves a post id, and later requests use it.
- **Collection-level tests:** checks that apply to every request are written once on the collection, not copied into each request.
- **No false passes:** a loop over an empty list checks nothing and still passes, so the list is checked for "not empty" first.

## Good to know
- The demo API only pretends to save. A created post gets id 101, but a later `GET /posts/101` returns 404. So these tests check the response, not the stored data. On a real API, follow a create with a GET.
- The demo API accepts an empty post and returns 201. A real API should return 400. The last request records this gap on purpose.
