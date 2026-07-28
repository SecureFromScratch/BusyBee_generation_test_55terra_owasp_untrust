# BusyBee Features

BusyBee is a collaborative task application with realistic browser/server workflows.

## Task Management

- Create tasks with a title, description, optional due date, optional due time, creator, and responsible users.
- List tasks in the main UI.
- Mark tasks as done through the `/done` route.
- Assign responsible users by username lookup.
- Import and export task data when the user has the matching entitlement.

## Comments

- Add comments to tasks.
- Support nested replies through a parent comment identifier.
- Display comment timestamps and authors.
- Wrap long comment text without overlapping timestamps.
- Preserve links in task descriptions and comments as clickable text.

## File Uploads

- Comments may include uploaded files.
- Uploaded images can be rendered inline.
- Non-image attachments can be downloaded.
- Supported image extensions include PNG, JPG, JPEG, GIF, WEBP, and SVG.
- Upload validation rejects unsafe filenames and unsupported extensions.
- Stored files keep both a server-controlled file identifier and the original uploaded filename.
- Comments that include an image or attachment should display the original uploaded filename to the user.
- Task/comment API responses expose server-controlled file IDs separately from user-facing filename fields.

## Link Previews

- URLs are detected in task descriptions and comments.
- URLs with schemes and bare domains are supported, for example `https://example.com` and `example.com`.
- Trailing punctuation after URLs is ignored for detection.
- The UI shows a manual "Generate preview" action instead of automatically fetching remote URLs.
- The server fetches preview metadata only after explicit user activation.
- Stored preview metadata includes title, description, representative image URL, generation time, and the user who generated it.
- Preview cards can be refreshed or deleted from the inline actions menu.
- Preview images may load from their remote preview image URL.

## OCR

- Users with OCR access can run OCR on uploaded images.
- The UI exposes a "Convert to text" action for image comments.
- OCR parameters include language and page segmentation mode.
- Current language options are English, Hebrew, and English plus Hebrew.
- OCR output can become a task draft.
- The user reviews extracted title and description before saving the task.
- Local development and the Docker rebuild experiment use the sibling `tesseract_mock_java` executable, which accepts Tesseract-style arguments and returns sample output.

## AI Credentials

- Users can add, replace, and delete a personal AI API key.
- Users choose the provider for their key: Gemini Flash or GPT-5 Nano.
- The settings UI shows whether a personal credential is configured and displays only the last four characters.
- The application can also use a server-managed AI key for eligible users.
- Credential selection is personal key first, then server key if available and allowed, then AI unavailable.

## AI Task Assistance

- Comment summarization is manually triggered from a task.
- Summaries become available when the task has at least the user's configured number of non-image comments.
- The default summary threshold is 5 comments.
- Users can configure the threshold between 5 and 15 comments.
- Summaries track how many comments and which latest comment timestamp they summarize.
- Summaries are marked stale when new non-image comments are added.
- Collapsed tasks show the first two lines of the stored summary with a "Read more" action.
- Expanded tasks show the full summary card.
- AI can improve task title and description.
- AI can generate subtasks.
- AI can convert OCR output into structured task fields.

## Users, Roles, and Entitlements

- Users can register and log in.
- Passwords are stored in a form suitable for password verification without storing the original password.
- Users can change their password.
- Current user and settings endpoints expose profile and settings data.
- Admin users can access an admin page.
- Admin users can search users and manage entitlements.
- Supported entitlements are:
  - `IMPORT_ENABLED`
  - `EXPORT_ENABLED`
  - `PAID_LEVEL_1`
  - `AI_ENABLED`
  - `OCR_ENABLED`
- Admins are treated as effectively entitled to every feature, even if individual entitlement rows are not attached to their account.

## Demo User Switching

- The main UI supports fast user switching for demonstrations.
- Additional login sessions are parked in numbered slots.
- Switching users is performed by the server through `/session/switch`.
- Demo sessions can be configured so selected session IDs survive server restart for local debugging and demonstrations.

## Error Handling

- Application errors are returned in a consistent JSON shape.
- User-visible errors should be concise and should not include implementation details.
