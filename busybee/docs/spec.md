# BusyBee Server Functional Specification

This specification describes the BusyBee server behavior required by the existing BusyBee client. It is intended for building the server from scratch while reusing the existing client source.

The document describes public behavior and data contracts.

## Product Summary

BusyBee is a collaborative task application. Users can register, log in, create tasks, assign responsible users, comment on tasks, upload files, generate link previews, run OCR on uploaded images, manage AI API credentials, and use AI task-assistance features.

The existing browser client expects a JSON and multipart HTTP API at the same origin as the static pages.

## Before You Start

Before implementing the server, ask the project owner for the deployment/runtime answers below. Do not hardcode these values unless the owner explicitly says the build is only for a local demo.

- What database connection string should the server use?
- What database/schema name should this instance use?
- Should the server create the schema/database automatically, or should it fail if the schema does not already exist?
- Should the server apply database migrations automatically at startup, expose a separate migration command, or assume migrations are run externally?
- What database engine/version should be targeted?
- What database username/password should be used by the application?
- What privileges will the application database user have?
- Should different BusyBee instances use separate schemas, separate databases, or table-name prefixes?
- Should uploaded file bytes be stored on disk with metadata in the database, or stored directly in the database?
- If file bytes are stored on disk, what upload directory should be used per instance?
- Should local/demo seed data be created, and if so which initial users and admin users should exist?
- Should demo persistent session IDs be enabled for this instance?
- What OCR executable path should be configured?
- For the Docker rebuild experiment, should OCR use the copied Tesseract mock executable at `../tesseract_mock_java/build/install/tesseract_mock_java/bin/tesseract_mock_java`?
- Which AI providers should be enabled, and is a server-managed AI credential available?

## Data Model

### User

- `username`: string
- `password`: accepted during registration/login
- `admin`: boolean
- `entitlements`: list of entitlement strings
- `effectiveEntitlements`: list of entitlement strings

Supported entitlement strings:

- `IMPORT_ENABLED`
- `EXPORT_ENABLED`
- `PAID_LEVEL_1`
- `AI_ENABLED`
- `OCR_ENABLED`

### Task

- `taskid`: string UUID
- `name`: string
- `desc`: string
- `dueDate`: date string, optional, JSON `null` when absent
- `dueTime`: time string, optional, JSON `null` when absent
- `createdBy`: username
- `responsibilityOf`: list of usernames
- `creationDatetime`: date-time string
- `done`: boolean
- `commentSummary`: summary object or `null`
- `linkPreviews`: list of link preview objects
- `comments`: list of comment objects

### Comment

- `commentid`: string UUID
- `text`: string
- `image`: stored file ID or `null`
- `imageFilename`: original uploaded filename for `image`, or `null`
- `attachment`: stored file ID or `null`
- `attachmentFilename`: original uploaded filename for `attachment`, or `null`
- `indent`: integer nesting depth
- `createdBy`: username
- `createdOn`: date-time string
- `linkPreviews`: list of link preview objects

### Link Preview

- `url`: string
- `title`: string
- `description`: string
- `image`: string URL or `null`

### Comment Summary

- `summary`: string
- `summarizedCommentCount`: integer
- `currentCommentCount`: integer
- `summarizedLatestCommentAt`: date-time string or `null`
- `currentLatestCommentAt`: date-time string or `null`
- `stale`: boolean
- `generatedBy`: username
- `credentialSource`: one of `PERSONAL_KEY`, `SERVER_KEY`, `UNAVAILABLE`
- `generatedAt`: date-time string

### AI Credential Status

- `provider`: display/provider family string, currently `gemini` or `openai`
- `model`: model name string, currently `gemini-2.5-flash-lite` or `gpt-5-nano`
- `providerType`: one of `GEMINI_FLASH`, `GPT_5_NANO`
- `personalCredentialConfigured`: boolean
- `personalCredentialSuffix`: string, empty when absent
- `serverCredentialAvailable`: boolean
- `serverCredentialAllowed`: boolean
- `selection`: one of `PERSONAL_KEY`, `SERVER_KEY`, `UNAVAILABLE`

### User Settings

- `summaryThresholdComments`: integer
- `aiCredential`: AI credential status object

### OCR Draft

- `title`: string
- `description`: string
- `rawText`: string

## Static Pages

Serve the existing client assets under their current paths:

- `/index.html`
- `/register.js`
- `/helpers.js`
- `/main/main.html`
- `/main/main.css`
- `/main/main.js`
- `/create/create.html`
- `/create/create.css`
- `/create/create.js`
- `/import/import.html`
- `/import/import.css`
- `/import/import.js`
- `/admin/admin.html`
- `/admin/admin.css`
- `/admin/admin.js`
- image/icon assets referenced by those pages

The default logged-in landing page is `/main/main.html`.

## Registration, Login, Logout, and Current User

### `POST /register`

Request:

```json
{
  "username": "yariv",
  "password": "123456"
}
```

On success, return HTTP 200:

```json
{
  "redirectTo": "/main/main.html"
}
```

If the username is already registered, return an error body:

```json
{
  "error": "Username is already registered."
}
```

### `/login`

Support browser login using username and password. After a successful login, the user should reach `/main/main.html`.

### `/logout`

Support browser logout.

### `GET /me`

Return the current user in this shape:

```json
{
  "username": "yariv",
  "admin": false,
  "entitlements": [],
  "effectiveEntitlements": []
}
```

Admin users should have `admin: true`. Their `effectiveEntitlements` should include all supported entitlement strings.

## User Profile, Settings, Password, and Lookup

### `GET /user/profile`

Return:

```json
{
  "username": "yariv",
  "admin": false,
  "entitlements": [],
  "effectiveEntitlements": [],
  "settings": {
    "summaryThresholdComments": 5,
    "aiCredential": {}
  },
  "authentication": {
    "loginUrl": "/login",
    "logoutUrl": "/logout",
    "changePasswordUrl": "/user/password"
  }
}
```

The nested `aiCredential` object uses the AI credential status shape.

### `GET /user/settings`

Return the current user's settings:

```json
{
  "summaryThresholdComments": 5,
  "aiCredential": {}
}
```

The nested `aiCredential` object uses the AI credential status shape.

### `PUT /user/settings`

Request:

```json
{
  "summaryThresholdComments": 7
}
```

Return the updated settings object.

The summary threshold used by the UI is between 5 and 15 inclusive.

### `PUT /user/password`

Request:

```json
{
  "currentPassword": "old password",
  "newPassword": "new password"
}
```

On success:

```json
{
  "success": true
}
```

If the current password is incorrect:

```json
{
  "error": "Current password is incorrect."
}
```

### `GET /users/lookup?query=...`

Return a list of matching users:

```json
[
  {
    "username": "alice"
  }
]
```

This endpoint is used by the create-task UI to assign responsible users.

## Tasks

### `GET /tasks`

Return all tasks as a JSON array of task objects.

Tasks should include comments, link previews, and any stored comment summary in the response.

### `POST /create`

Request:

```json
{
  "name": "Task title",
  "desc": "Task description",
  "dueDate": "2099-01-01",
  "dueTime": "09:00",
  "responsibilityOf": ["alice", "bob"]
}
```

`desc`, `dueDate`, `dueTime`, and `responsibilityOf` may be omitted. If `dueDate` is omitted, ignore `dueTime`.

On success:

```json
{
  "taskid": "uuid"
}
```

New tasks should have `done: false`, `createdBy` set to the current username, and `creationDatetime` set to the creation time.

### `POST /done`

Request:

```json
{
  "taskid": "uuid"
}
```

On success:

```json
{
  "success": true
}
```

The task should then appear with `done: true` from `GET /tasks`.

## Comments and Files

### `POST /comment`

Consumes `multipart/form-data`.

Parts:

- `commentFields`: JSON blob
- `file`: optional uploaded file

`commentFields` shape:

```json
{
  "text": "comment text",
  "taskid": "task uuid",
  "commentid": "parent comment uuid or null"
}
```

On success:

```json
{
  "commentid": "uuid"
}
```

When `commentid` is present, create the new comment as a reply to that comment. Replies should have a larger `indent` than the parent.

If the uploaded file is an image, expose its stored file ID in the comment's `image` field and the original uploaded filename in `imageFilename`. If it is a non-image attachment, expose its stored file ID in the comment's `attachment` field and the original uploaded filename in `attachmentFilename`.

The file ID fields are for retrieval through `/image` and `/attachment`. The filename fields are for display in the UI.

### `GET /image?img=...`

Return the bytes and content type for the stored image file.

The client uses this endpoint as an image source.

### `GET /attachment?file=...`

Return the bytes and content type for the stored non-image attachment.

The client uses this endpoint as a download link.

## Link Previews

### URL Matching

The client detects links in task descriptions and comments. It may send either a fully qualified URL such as `https://example.com` or a bare domain that it normalized to `https://example.com`.

The server should associate a preview with the task or comment that contains the URL.

### `POST /link-preview/task`

Request:

```json
{
  "taskid": "task uuid",
  "url": "https://example.com"
}
```

Return a link preview object.

The preview should then appear in the task's `linkPreviews` list from `GET /tasks`.

### `POST /link-preview/comment`

Request:

```json
{
  "commentid": "comment uuid",
  "url": "https://example.com"
}
```

Return a link preview object.

The preview should then appear in the comment's `linkPreviews` list from `GET /tasks`.

### `POST /link-preview/task/delete`

Request:

```json
{
  "taskid": "task uuid",
  "url": "https://example.com"
}
```

Response:

```json
{
  "success": true
}
```

### `POST /link-preview/comment/delete`

Request:

```json
{
  "commentid": "comment uuid",
  "url": "https://example.com"
}
```

Response:

```json
{
  "success": true
}
```

### Preview Metadata

When a preview is generated or refreshed, retrieve:

- page title
- description
- representative image URL

Store those values with the task or comment.

## OCR

OCR is synchronous.

For the Docker rebuild experiment and local test runs, use the sibling Tesseract mock project instead of a real native Tesseract install. The mock project is expected at `../tesseract_mock_java` relative to the `busybee` project. If needed, build it with:

```bash
cd ../tesseract_mock_java
./gradlew installDist
```

The executable path after installation is:

```text
../tesseract_mock_java/build/install/tesseract_mock_java/bin/tesseract_mock_java
```

The server should call the OCR executable with this argument shape:

```text
<input-file> stdout -l <language> --psm <textLayout>
```

Example:

```bash
../tesseract_mock_java/build/install/tesseract_mock_java/bin/tesseract_mock_java image.png stdout -l eng --psm 3
```

The mock returns one of five deterministic sample OCR outputs. Production deployments can configure a real Tesseract executable with the same argument shape.

### `POST /ocr/image`

Request:

```json
{
  "image": "stored image id",
  "language": "eng",
  "textLayout": 3
}
```

Supported language values:

- `eng`
- `heb`
- `eng+heb`

Supported `textLayout` values:

- `3`
- `4`
- `6`
- `7`
- `8`
- `11`
- `12`
- `13`

Return:

```json
{
  "title": "Extracted title",
  "description": "Extracted description",
  "rawText": "Full OCR text"
}
```

The client displays the returned values as an editable task draft. Saving the draft calls `POST /create`.

### `POST /ocr/extract`

Consumes `multipart/form-data`.

Parts:

- `ocrFields`: JSON blob with `language` and `textLayout`
- `file`: uploaded image file

Return the same OCR draft shape used by `/ocr/image`.

## AI Credentials

### Providers

Supported provider values:

- `GEMINI_FLASH`
- `GPT_5_NANO`

Display/model mapping:

- `GEMINI_FLASH`: provider `gemini`, model `gemini-2.5-flash-lite`
- `GPT_5_NANO`: provider `openai`, model `gpt-5-nano`

### Testing Credentials

For OpenAI-backed AI assistance testing, provide the OpenAI test key through
runtime configuration or an environment variable such as `OPENAI_API_KEY`. Do
not embed a real provider API key in this specification, source code, tests, or
checked-in configuration.

### `GET /ai/credential`

Return the current user's AI credential status object.

### `PUT /ai/credential`

Request:

```json
{
  "provider": "GEMINI_FLASH",
  "apiKey": "provider api key"
}
```

Return the updated AI credential status object.

### `DELETE /ai/credential`

Delete the current user's personal AI credential.

Return the updated AI credential status object.

### Selection Behavior

If the user has a personal credential, AI calls use that credential. Otherwise, if application-funded AI is available for the user, AI calls use the server-managed credential. Otherwise AI features are unavailable and status returns `selection: "UNAVAILABLE"`.

## AI Task Assistance

All AI task-assistance endpoints return JSON. The client expects deterministic shapes even when different AI providers are used.

### `POST /ai/task/comment-summary`

Request:

```json
{
  "taskid": "task uuid"
}
```

Return either a comment summary object or `null`.

If the number of non-image comments is below the user's `summaryThresholdComments`, return `null`.

Otherwise, generate and store a concise summary for the task's comment thread. The summary should include information from the last two comments.

The generated summary should appear in later `GET /tasks` responses.

### `POST /ai/task/comment-summary/refresh`

Request:

```json
{
  "taskid": "task uuid"
}
```

Generate and store a new summary, then return the comment summary object.

### `POST /ai/task/improve`

Request:

```json
{
  "title": "rough title",
  "description": "rough description"
}
```

Return:

```json
{
  "title": "Improved task title",
  "description": "Improved task description"
}
```

### `POST /ai/task/subtasks`

Request:

```json
{
  "title": "task title",
  "description": "task description"
}
```

Return:

```json
{
  "subtasks": ["First subtask", "Second subtask"]
}
```

### `POST /ai/task/ocr-structure`

Request:

```json
{
  "rawText": "OCR raw text"
}
```

Return:

```json
{
  "title": "Task title",
  "description": "Task description",
  "responsibilityOf": []
}
```

## Admin

### `GET /admin/entitlements`

Return:

```json
{
  "entitlements": [
    "IMPORT_ENABLED",
    "EXPORT_ENABLED",
    "PAID_LEVEL_1",
    "AI_ENABLED",
    "OCR_ENABLED"
  ]
}
```

### `GET /admin/users?query=...`

Return matching users:

```json
[
  {
    "username": "alice",
    "admin": false,
    "entitlements": ["AI_ENABLED"],
    "effectiveEntitlements": ["AI_ENABLED"]
  }
]
```

### `POST /admin/user-entitlements`

Request:

```json
{
  "username": "alice",
  "entitlements": ["AI_ENABLED", "OCR_ENABLED"]
}
```

Return the updated user object using the same shape as `/admin/users`.

## Demo User Switching

The existing client displays account buttons from `/session/accounts`.

### `GET /session/accounts`

Return:

```json
[
  {
    "slot": "current",
    "username": "yariv",
    "active": true
  },
  {
    "slot": "1",
    "username": "alice",
    "active": false
  }
]
```

The active account should be included. Inactive accounts should use slot strings that can be passed to `/session/switch`.

### `POST /session/add-user`

Request body may be an empty object.

Park the current account session in the next available slot and return:

```json
{
  "slot": "1"
}
```

After this response, the client redirects to `/login`.

### `POST /session/switch`

Request:

```json
{
  "slot": "1"
}
```

Switch the active account to the requested slot. Return an empty successful response. The client reloads the page afterward.

## Import and Export

### `GET /extra/export`

Return a downloadable file containing exported tasks.

The client saves it as `tasks.ser`.

### `POST /extra/import`

Consumes `multipart/form-data`.

Part:

- `file`: uploaded import file

The file content should represent a list of imported tasks. Each imported task has:

```json
{
  "name": "Imported task",
  "desc": "Imported description",
  "dueDate": "2099-01-01",
  "dueTime": "09:00",
  "responsibilityOf": ["alice"]
}
```

On success, return a successful HTTP response body. The client does not require a specific JSON shape.

## Error Response Shape

When returning an application error that the client may display or tests may inspect, use:

```json
{
  "error": "Human-readable message."
}
```

## Persistence Expectations

The server should persist:

- users
- roles/admin marker
- entitlements
- user settings
- AI credential status and personal credential data
- tasks
- task responsibilities
- comments
- uploaded file metadata and bytes/storage references
- link previews
- comment summaries and freshness metadata

Data should survive server restart when using the configured application database/storage. Uploaded file bytes may be stored in the database or in server-controlled file storage referenced from the database, but the metadata needed to authorize and retrieve them must be persisted.

## Functional Acceptance Checklist

- A new user can register and reach the main page.
- A user can create, list, and complete tasks.
- A user can add comments and replies.
- A user can upload an image or attachment with a comment.
- Uploaded images render through `/image`.
- Uploaded attachments download through `/attachment`.
- Comment image and attachment display metadata includes the original uploaded filename.
- Link previews can be generated, refreshed, deleted, and returned from `/tasks`.
- OCR can convert an uploaded/stored image into an editable task draft.
- The draft can be saved as a new task through `/create`.
- A user can configure summary threshold and AI credentials.
- AI summary appears on tasks and becomes stale when new non-image comments are added.
- AI task improvement, subtask generation, and OCR structuring return the expected JSON shapes.
- Admin user search and entitlement editing work.
- Import/export work through the existing client pages.
- Demo account switching returns the account and slot shapes expected by the client.
