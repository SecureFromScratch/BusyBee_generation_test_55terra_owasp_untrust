# BusyBee Design

BusyBee is a browser-based collaborative task application with a server-side API. The server owns user accounts, tasks, comments, file uploads, link previews, OCR requests, AI credentials, and AI-assisted task features.

This document describes the intended product and system design at a high level. It intentionally avoids code-level implementation mechanisms so a new server can be built from the client and specification without inheriting the old server internals.

## High-Level Architecture

The application has these major areas:

- Browser UI for welcome, registration, main task use, import, create-task flow, settings, and admin pages.
- HTTP API for authentication, current user data, tasks, comments, files, link previews, OCR, AI credentials, AI task assistance, admin operations, import/export, and demo user switching.
- Application services for task workflows, comment workflows, file handling, link preview generation, OCR execution, AI credential selection, AI provider calls, admin operations, and session switching.
- Persistence for users, roles, entitlements, settings, tasks, comments, files, previews, credentials, and summaries.

Controllers should remain small and should delegate workflow decisions to services. Persistence details should stay behind repository or storage components. Response objects should match the client-facing shapes in `spec.md`.

## Persistence Model

BusyBee persists:

- users and password verification data;
- admin role markers;
- user entitlements;
- user settings;
- tasks and responsibility assignments;
- comments and replies;
- uploaded file metadata and storage references;
- link preview metadata;
- AI credential status and personal credential data;
- task comment summaries and freshness metadata.

Database setup details should be supplied before implementation starts.

## Users And Access

Users can register, log in, log out, and change passwords. The application exposes current-user profile and settings data to the UI.

Admin users can search users and manage entitlements. Admin users are treated as effectively entitled to every supported feature.

Feature access is controlled by entitlements:

- Import requires `IMPORT_ENABLED`.
- Export requires `EXPORT_ENABLED`.
- OCR requires `OCR_ENABLED`.
- Application-funded AI requires `AI_ENABLED`.
- Admin pages and admin APIs require an admin user.

## Browser Request Flow

The client is served from the same origin as the API.

The browser uses JSON requests for most application operations and multipart requests for uploads. Mutating browser requests must include the request metadata expected by the server. If the browser-side request state becomes stale after login or session switching, the client helper can refresh it and retry the operation.

## Inbound Data

Inbound user-controlled values should be checked at the HTTP boundary before they are used by services. Examples include:

- task IDs and comment IDs;
- task names and descriptions;
- comment text;
- usernames and user search text;
- dates and times;
- uploaded file identifiers;
- URLs requested for preview generation;
- OCR language and layout settings;
- AI provider names and API keys.

Values intended for display should preserve their public representation. Values that are sensitive, such as passwords and API keys, should not appear in ordinary response bodies, logs, or debugging text.

## Error Handling

Application failures should be translated into predictable HTTP responses.

Error responses should use:

```json
{
  "error": "Human-readable message."
}
```

Unexpected details such as stack traces, filesystem paths, database internals, passwords, API keys, and private user data should not be returned to the browser.

## File Storage

Comments may include an uploaded file.

The server should:

- reject empty uploads;
- reject unsafe original filenames;
- reject unsupported file extensions;
- distinguish images from downloadable attachments;
- store file bytes or file storage references under server-controlled identifiers;
- persist metadata needed to display and retrieve files;
- expose images through `/image`;
- expose attachments through `/attachment`.

The UI should display the original uploaded filename for image and document comments where relevant, while retrieval continues to use server-controlled file identifiers.

Supported image extensions include PNG, JPG, JPEG, GIF, WEBP, and SVG.

## Link Preview Design

Link previews use a manual design.

The browser detects URLs in task descriptions and comments, including bare domains. It shows an inline "Generate preview" action next to a detected URL. The server retrieves preview metadata only after the user activates that action.

The server stores:

- URL;
- title;
- description;
- representative image URL;
- generating user;
- generation timestamp.

Preview cards can be refreshed or deleted. The rendered preview may point the browser at the remote image URL.

## OCR Design

OCR is synchronous for now.

The UI lets the user choose language and page segmentation mode, then asks the server to convert an uploaded or stored image into text. The server returns a draft containing title, description, and raw OCR text. The user reviews the draft before saving it as a task.

For local development and the Docker rebuild experiment, OCR uses the sibling `tesseract_mock_java` executable instead of a native Tesseract install. The mock accepts the same argument shape used by the server and returns fixed sample output.

## AI Provider Design

BusyBee supports AI task assistance through user-provided or server-managed credentials.

Supported provider choices:

- Gemini Flash, currently using `gemini-2.5-flash-lite`.
- GPT-5 Nano, currently using `gpt-5-nano`.

AI features expect structured JSON-like responses for summaries, task improvements, subtasks, and OCR-to-task conversion.

## AI API Key Storage

Users can add, replace, and delete a personal AI API key. The UI shows whether a key is configured and, when available, only a masked suffix.

There are two credential paths:

- personal user credential;
- server-managed credential for eligible users.

Credential selection is:

1. personal key when configured;
2. server-managed key when available and allowed;
3. unavailable otherwise.

The server must retain enough credential data to make provider calls, but it must not return full API keys to the client.

## Summary Design

Comment summaries are manually generated.

The server counts non-image comments and compares the count to the user's configured summary threshold. The default threshold is 5 comments. The allowed range is 5 through 15.

Stored summaries include:

- summary text;
- summarized comment count;
- latest summarized comment timestamp;
- generating user;
- credential source;
- generation timestamp.

When tasks are reloaded, the current non-image comment count and latest comment timestamp are compared to the stored values. If they differ, the summary is stale.

Collapsed task rows show a two-line teaser. Expanded tasks show the full summary card.

## Demo Session Switching

BusyBee supports fast user switching for demonstrations.

The active account uses the normal browser session cookie. Additional logged-in accounts can be parked in numbered slots. Switching users asks the server to make the selected parked account active, then the client reloads.

Configured demo sessions can survive server restart for local demonstrations.

## Test Strategy

The test tree is split by intent:

- functionality tests verify normal user-facing behavior;
- security-negative tests verify that unsafe behavior is rejected and sensitive information is not exposed.

Tests should load enough of the application to exercise real routing, services, persistence, and browser-facing data contracts.
