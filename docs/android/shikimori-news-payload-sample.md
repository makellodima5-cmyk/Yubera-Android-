# Shikimori news-list payload sample

Sample date: 2026-11-29. Live GET requests to
`/api/topics?forum=news&type=Topics%3A%3ANewsTopic&page=N&limit=30`,
pages 1–3, returned HTTP 200.

| Page | Response bytes (UTF-8) | Topics | Bodies present | Body bytes | Largest body | Median body |
|---|---:|---:|---:|---:|---:|---:|
| 1 | 186,262 | 31 | 31 | 35,840 | 2,494 | 963 |
| 2 | 206,013 | 31 | 31 | 42,915 | 3,284 | 1,233 |
| 3 | 178,889 | 31 | 31 | 37,095 | 3,967 | 933 |
| **Total** | **571,164** | **93** | **93** | **115,850** | **3,967** | — |

The API returned 31 topics for a request with `limit=30` in this sample.
The list response contains each topic's body. A `fields=id,topicTitle,createdAt,updatedAt`
projection was tested and ignored by the endpoint; adding `body` to `fields`
did not change the response shape. The `/api/topics/updates` endpoint is not
a news-forum list substitute. The public `/forum/news` HTML page is also
larger in the observed sample (approximately 345 KB), so switching to HTML
would not improve payload bounds.

Android requests at most three pages, extracts a 600-character summary, and
does not persist the full body in the feed list. Full article bodies are loaded
and cached on article-detail requests (up to the existing 40,000-character
clean-text limit). Image/video URLs are stored as metadata; lazy UI rendering
does not prefetch every media item.

An OkHttp response-source limit rejects any news-list response above 250,000
bytes, giving a hard upper bound of 750,003 bytes per three-page refresh,
including the one-byte over-limit detection per page. The cached feed remains
available if a page exceeds this limit or the refresh fails. This is a sampled
external API contract, not a guarantee that Shikimori will always return the
same item count or payload size.
