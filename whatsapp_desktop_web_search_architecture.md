# How Search Works in WhatsApp Desktop and WhatsApp Web

## A software-engineering deep dive

**Scope:** This document explains what happens when someone searches for
a word such as `hii` across all WhatsApp conversations, comparing
WhatsApp Desktop and WhatsApp Web. It covers the user interface, local
and remote components, message storage, indexing, synchronization, APIs,
result retrieval, performance, security, and how to investigate the
implementation safely.

> **Important accuracy note:** WhatsApp's exact internal desktop/web
> search implementation, database schema, index technology, API
> endpoints, and routing decisions are proprietary and are not fully
> documented publicly. This document separates generally established
> web/application concepts from plausible architectural patterns.
> Diagrams are explanatory models, not reverse-engineered diagrams of
> WhatsApp's production systems.

------------------------------------------------------------------------

# 1. The problem being solved

Assume a user has many conversations:

  Conversation     Message ID Message
  -------------- ------------ ---------------------
  Rahul                   101 hii bro
  Rahul                   102 How are you?
  Priya                   103 hii, where are you?
  Family                  104 Good morning
  Office                  105 hii team
  Priya                   106 Meeting at 5

The user enters:

``` text
hii
```

The desired result is every accessible message that matches `hii`,
together with enough context to identify where it appeared:

-   Message text
-   Conversation or chat
-   Sender
-   Timestamp
-   Message type
-   Message identifier or navigation target

This is a **global message search**. It differs from searching only
inside the currently open conversation.

## 1.1 Search result example

``` json
{
  "query": "hii",
  "results": [
    {
      "message_id": 101,
      "chat_id": "chat-rahul",
      "chat_name": "Rahul",
      "sender": "Rahul",
      "text": "hii bro",
      "timestamp": "2026-12-07T10:30:00Z",
      "message_type": "text"
    },
    {
      "message_id": 103,
      "chat_id": "chat-priya",
      "chat_name": "Priya",
      "sender": "Priya",
      "text": "hii, where are you?",
      "timestamp": "2026-12-07T11:00:00Z",
      "message_type": "text"
    }
  ]
}
```

This is an illustrative response format, not a captured WhatsApp
response.

------------------------------------------------------------------------

# 2. The major components

A messaging application typically has several cooperating components.

  -----------------------------------------------------------------------
  Component                           Responsibility
  ----------------------------------- -----------------------------------
  Search UI                           Accepts the query and displays
                                      results

  Query handler                       Receives input, applies basic
                                      validation and normalization

  Search coordinator                  Decides which searchable data
                                      source to query

  Search index                        Helps locate matching messages
                                      efficiently

  Message store                       Holds message records and metadata

  Chat store                          Holds conversation information

  Sync service                        Keeps linked devices and server
                                      state coordinated

  Authorization layer                 Limits results to conversations the
                                      account can access

  Result formatter                    Adds sender/chat context and
                                      prepares the response

  Navigation handler                  Opens the correct conversation and
                                      message
  -----------------------------------------------------------------------

A search engine does not necessarily store all message content itself.
Often, an index identifies candidate records and the application fetches
full records from a message store.

------------------------------------------------------------------------

# 3. WhatsApp Desktop: conceptual architecture

WhatsApp Desktop is an installed application. It has a local application
environment and can maintain local application data. It also
communicates with WhatsApp's services to support linked-device operation
and synchronization.

Do not assume that all messages on the phone are always present on the
desktop, or that all desktop search is exclusively local. Availability
depends on what has synchronized and what the application has retained
locally.

## 3.1 High-level desktop flow

``` mermaid
flowchart TD
    A[User opens WhatsApp Desktop] --> B[Search UI]
    B --> C[User types: hii]
    C --> D[Input handling and query preparation]
    D --> E[Desktop search coordinator]
    E --> F[Search locally available message data]
    E --> G[Use other application or service data if required]
    F --> H[Candidate message IDs]
    G --> H
    H --> I[Fetch message and chat metadata]
    I --> J[Apply access and visibility rules]
    J --> K[Sort and paginate results]
    K --> L[Render results]
    L --> M[User selects a result]
    M --> N[Open conversation at matching message]
```

This diagram intentionally shows multiple possible data paths. It does
not assert that WhatsApp always executes both paths or uses a particular
server endpoint.

## 3.2 Desktop search, step by step

### Step 1: The user enters a query

The user opens search and types:

``` text
hii
```

The UI may respond to each keystroke. A well-designed search interface
commonly uses **debouncing** so it does not launch an expensive search
for every character.

Example:

``` text
h -> wait
hi -> reset wait
hii -> wait
user pauses -> execute search
```

Debouncing reduces unnecessary work. The exact delay and behavior in
WhatsApp are implementation details.

### Step 2: Query preparation

A search component may:

-   Trim leading and trailing whitespace.
-   Reject an empty query.
-   Normalize text consistently.
-   Apply language-aware tokenization.
-   Preserve the original query for display and highlighting.

Normalization needs care. Case folding, punctuation handling, accents,
emoji, scripts, and word boundaries can change what counts as a match. A
search for `hii` is not necessarily equivalent to a substring search for
every occurrence of those three characters.

### Step 3: Search coordinator chooses data sources

The application needs to determine what data is available and
searchable.

Potential sources in a desktop messaging application include:

1.  A local message database or local message cache.
2.  A local full-text index.
3.  Other local metadata stores.
4.  A remote service, if the product's design requires it for a
    particular search operation.

The exact WhatsApp Desktop routing strategy is not publicly specified.
Avoid assuming that every search is sent to a server or that every
search is performed only on the local machine.

### Step 4: Find candidate messages

A search implementation may use a full-text index, a database query, or
another internal search mechanism.

The index might conceptually contain:

``` text
hii   -> message IDs 101, 103, 105
bro   -> message IDs 101, 104
hello -> message IDs 104, 110
team  -> message IDs 105
```

When the query is `hii`, the search engine can locate candidate message
IDs without scanning every message body from scratch.

This is an explanatory inverted-index example. It is not a claim about
WhatsApp's actual index format.

### Step 5: Retrieve complete message details

Candidate IDs alone are insufficient for the UI. The application needs
to retrieve the message and its associated metadata:

-   Chat ID
-   Sender ID
-   Message body or preview
-   Timestamp
-   Message type
-   Deletion or visibility state
-   Navigation information

The application can then construct a result row.

### Step 6: Render and navigate

The UI can group, sort, paginate, or otherwise present results. When the
user clicks a result, the application navigates to the appropriate
conversation and attempts to position the view at the matching message.

------------------------------------------------------------------------

# 4. WhatsApp Web: conceptual architecture

WhatsApp Web runs inside a browser. It does not have the same kind of
unrestricted access to the computer's application directories as a
native desktop application.

However, browser applications can use browser-managed storage
mechanisms, such as IndexedDB, Cache Storage, and service workers,
subject to browser security rules. Whether and how a specific WhatsApp
Web version uses these mechanisms for message search is an
implementation detail.

WhatsApp Web also communicates with WhatsApp services as part of
linked-device operation.

## 4.1 High-level web flow

``` mermaid
flowchart TD
    A[User opens WhatsApp Web in browser] --> B[Web application loads]
    B --> C[Browser application state and local storage]
    B --> D[Connection to WhatsApp services]
    D --> E[Linked-device synchronization]
    E --> F[Locally available conversation data]
    C --> F
    G[User enters: hii] --> H[Web search UI]
    H --> I[Query handling]
    I --> J[Search coordinator]
    F --> J
    J --> K[Search available data]
    K --> L[Candidate matching messages]
    L --> M[Retrieve chat and sender context]
    M --> N[Render search results]
    N --> O[User selects a result]
    O --> P[Navigate to conversation and message]
```

This is a conceptual model. It does not specify WhatsApp Web's actual
internal modules, network protocol, or search endpoint.

## 4.2 Web search, step by step

### Step 1: Browser loads the application

The browser downloads the application resources and runs the web client.
The application establishes the connections it needs for linked-device
functionality.

### Step 2: Conversation data becomes available

The web client receives or accesses the conversation data made available
to that linked device. Some state may be held in memory or
browser-managed storage.

Do not confuse browser cache with a complete message archive. A cache
may contain only selected resources or data and can be cleared by the
browser.

### Step 3: User enters the search term

The search UI receives `hii`, prepares the query, and invokes its search
logic.

### Step 4: Search available message data

A web application can search data already available to its client, use a
local index, request data from a service, or combine strategies. The
exact strategy can vary by product and version.

### Step 5: Results are enriched and displayed

The application associates matching messages with conversation and
sender details, then displays the results. Selecting a result navigates
to the corresponding conversation.

------------------------------------------------------------------------

# 5. Desktop vs Web: what is actually different?

  -----------------------------------------------------------------------
  Area                    WhatsApp Desktop        WhatsApp Web
  ----------------------- ----------------------- -----------------------
  Runtime                 Installed desktop       Browser tab
                          application             

  Application environment Native app environment  Browser runtime
                          / embedded web runtime  
                          depending on build      

  Local data access       App-managed local       Browser-managed storage
                          storage                 with browser security
                                                  boundaries

  Persistent storage      App-specific storage    Browser profile storage
                          locations               such as IndexedDB,
                                                  where used

  Network                 Communicates with       Communicates with
                          WhatsApp services       WhatsApp services

  Synchronization         Linked-device           Linked-device
                          synchronization         synchronization

  Search implementation   Proprietary; exact      Proprietary; exact
                          local/remote split not  local/remote split not
                          publicly documented     publicly documented

  Offline behavior        Depends on locally      Depends on locally
                          available data and      available data and
                          application behavior    browser/application
                                                  behavior

  Data lifecycle          Controlled by app and   Affected by browser
                          OS                      profile, site data, and
                                                  browser settings
  -----------------------------------------------------------------------

**Key point:** Desktop and Web are different execution environments.
That does not prove that their search algorithms are different. They may
share substantial application logic, but the exact amount is not
publicly established.

------------------------------------------------------------------------

# 6. What is an inverted index?

This is one of the most important concepts in search engineering.

Imagine a table of messages:

     ID Message
  ----- -------------------
    101 hii bro
    102 how are you
    103 hii where are you
    104 hello bro
    105 hii team

A naive search could inspect every message body. An inverted index
changes the lookup direction.

Instead of:

``` text
Message -> words
```

the index stores:

``` text
Word -> messages containing that word
```

Example:

  Indexed term   Message IDs
  -------------- ---------------
  hii            101, 103, 105
  bro            101, 104
  how            102
  hello          104
  team           105
  where          103

Search flow:

``` mermaid
flowchart TD
    A[Query: hii] --> B[Tokenize query]
    B --> C[Look up hii in inverted index]
    C --> D[Get matching message IDs]
    D --> E[Fetch message records]
    E --> F[Fetch chat and sender metadata]
    F --> G[Sort and return results]
```

An inverted index can make word-based search much faster than repeatedly
scanning every message. It has costs too: index storage, update work,
deletion handling, and consistency management.

## 6.1 Token search vs substring search

These are not the same:

  Query       Possible matching behavior
  ----------- --------------------------------------------
  `hii`       Match the token `hii`
  `hi`        May or may not match `hii`
  `hii bro`   May require both terms or the exact phrase
  `hii*`      Prefix or wildcard behavior, if supported
  `HII`       May match `hii` if case-insensitive

A full-text engine often tokenizes text. A substring search may require
different indexing support. Never assume that a full-text index
automatically supports every arbitrary substring query.

------------------------------------------------------------------------

# 7. Database search vs full-text search

## 7.1 Basic SQL search

An illustrative schema:

``` sql
CREATE TABLE Messages (
    Id BIGINT PRIMARY KEY,
    ChatId BIGINT NOT NULL,
    SenderId BIGINT NOT NULL,
    MessageText NVARCHAR(MAX),
    CreatedAt DATETIME2 NOT NULL,
    MessageType VARCHAR(30)
);
```

A basic query:

``` sql
SELECT
    Id,
    ChatId,
    SenderId,
    MessageText,
    CreatedAt,
    MessageType
FROM Messages
WHERE MessageText LIKE N'%hii%'
ORDER BY CreatedAt DESC;
```

This is easy to understand, but a leading wildcard (`%hii%`) can prevent
an ordinary B-tree index from efficiently seeking into the message text.
A large table may require many rows to be examined.

## 7.2 Full-text search

SQL Server supports Full-Text Search through its full-text indexing
feature, when installed and configured.

Conceptual SQL Server example:

``` sql
SELECT
    Id,
    ChatId,
    SenderId,
    MessageText,
    CreatedAt
FROM dbo.Messages
WHERE CONTAINS(MessageText, '"hii"')
ORDER BY CreatedAt DESC;
```

The exact syntax, tokenization, language behavior, and available
features depend on the database configuration. `CONTAINS` is not
equivalent to arbitrary substring matching.

## 7.3 SQLite FTS5 example

For a local prototype, SQLite FTS5 is a useful way to learn full-text
indexing.

``` sql
CREATE VIRTUAL TABLE message_search
USING fts5(message_text, content='messages', content_rowid='id');
```

A conceptual search:

``` sql
SELECT rowid
FROM message_search
WHERE message_search MATCH 'hii';
```

This example assumes an appropriately configured content table and
synchronization strategy. An external-content FTS table must be kept
consistent with its source table, often using triggers or
application-managed updates.

------------------------------------------------------------------------

# 8. How new messages enter the search index

A search index must be updated when messages are created, edited, or
deleted.

``` mermaid
flowchart TD
    A[New message arrives] --> B[Validate and process message]
    B --> C[Persist message record]
    C --> D[Update search index]
    D --> E[Message becomes searchable]
    F[Message edited] --> G[Update message record]
    G --> H[Update corresponding index entry]
    H --> E
    I[Message deleted] --> J[Apply deletion / visibility rules]
    J --> K[Remove or invalidate index entry]
```

There are two broad update strategies:

### Synchronous indexing

The application updates the message store and index as part of the same
logical operation.

-   Search results may become available quickly.
-   The write path can take longer.
-   Failure handling must prevent the message and index from diverging.

### Asynchronous indexing

The application saves the message and publishes an indexing task to a
queue or background worker.

-   Message writes can remain fast.
-   Search may briefly lag behind newly saved messages.
-   The system needs retries, monitoring, and reconciliation.

A production system may use different approaches for different types of
data.

------------------------------------------------------------------------

# 9. How does search return results from all chats?

The key is that each message is associated with a conversation
identifier.

A simplified relational model:

``` mermaid
erDiagram
    USERS ||--o{ CHAT_MEMBERS : joins
    CHATS ||--o{ CHAT_MEMBERS : contains
    CHATS ||--o{ MESSAGES : has
    USERS ||--o{ MESSAGES : sends

    USERS {
        bigint id PK
        string display_name
    }

    CHATS {
        bigint id PK
        string chat_name
        string chat_type
    }

    CHAT_MEMBERS {
        bigint chat_id FK
        bigint user_id FK
    }

    MESSAGES {
        bigint id PK
        bigint chat_id FK
        bigint sender_id FK
        string message_text
        datetime created_at
    }
```

A global search does not need to start from one chat. It searches the
messages accessible to the current account, then uses `ChatId` to
identify the conversation for each match.

A simplified query for a custom application might look like:

``` sql
SELECT
    m.Id AS MessageId,
    m.ChatId,
    c.ChatName,
    m.SenderId,
    u.DisplayName AS SenderName,
    m.MessageText,
    m.CreatedAt
FROM Messages m
JOIN Chats c ON c.Id = m.ChatId
JOIN Users u ON u.Id = m.SenderId
JOIN ChatMembers cm ON cm.ChatId = m.ChatId
WHERE cm.UserId = @CurrentUserId
  AND m.MessageText LIKE N'%hii%'
ORDER BY m.CreatedAt DESC
OFFSET 0 ROWS FETCH NEXT 20 ROWS ONLY;
```

This is a teaching example. A real application must account for group
membership changes, message visibility, deleted messages, tenant
boundaries, and its actual authorization model.

------------------------------------------------------------------------

# 10. Search performance: what matters?

Search performance depends on more than the number of messages.

Important factors include:

1.  Number of messages and average message length.
2.  Number of chats and access-control relationships.
3.  Whether a suitable index exists.
4.  Query type: token, phrase, prefix, or substring.
5.  Sorting and filtering requirements.
6.  Number of results returned.
7.  Index freshness and update backlog.
8.  Network latency if a remote service participates.
9.  Device CPU, memory, and storage performance.
10. How much result metadata must be fetched.

## 10.1 Why pagination matters

Returning every match can consume too much memory and time.

A better API returns a page:

``` http
GET /api/messages/search?q=hii&page=1&limit=20
```

A cursor-based API is often preferable for large or frequently changing
result sets:

``` http
GET /api/messages/search?q=hii&cursor=eyJ...
```

The response can include:

``` json
{
  "query": "hii",
  "items": [],
  "next_cursor": "opaque-cursor-value",
  "has_more": true
}
```

The cursor should be opaque to the client and encode or reference a
stable continuation point.

------------------------------------------------------------------------

# 11. Search filters

A messaging application may support multiple search dimensions:

  Search type            Example
  ---------------------- ----------------------------------
  Global text search     `hii` across all chats
  Chat-specific search   `hii` only in Rahul's chat
  Sender filter          Messages sent by Rahul
  Date range             Messages from December 1--7
  Media filter           Images, videos, documents
  Link filter            Messages containing links
  Combined filter        `hii` from Rahul during December

These filters should be applied consistently with authorization rules. A
filter must never expose messages from conversations the current user
cannot access.

------------------------------------------------------------------------

# 12. Security and privacy considerations

Search can expose sensitive content if access control is implemented
incorrectly.

A production design should consider:

-   **Authorization:** Search only conversations available to the
    current account.
-   **Device trust:** Protect local application data according to the
    platform's security model.
-   **Transport security:** Protect communication between client and
    services.
-   **Encryption:** Understand what is encrypted at rest and in transit,
    and where plaintext is available for search.
-   **Deletion:** Ensure deleted or revoked content does not remain
    visible through stale indexes.
-   **Logging:** Avoid writing message contents or sensitive search
    queries into diagnostic logs unnecessarily.
-   **Backups:** Consider how indexes and message data are handled in
    backup and restore workflows.

### End-to-end encryption and search

End-to-end encryption affects where message content can be read and
searched.

If a device has decrypted message content available locally, it can
potentially search that content locally. A service that cannot read the
plaintext cannot simply perform ordinary plaintext full-text search over
ciphertext.

This is a general cryptographic constraint, not a claim about the exact
internal WhatsApp search design.

------------------------------------------------------------------------

# 13. What happens when the desktop or browser is offline?

A useful way to think about offline search is to distinguish data
availability from search capability.

  -----------------------------------------------------------------------
  Situation                           What can be expected
  ----------------------------------- -----------------------------------
  Message is available locally and    Local search may work offline
  indexed                             

  Message is locally available but    Search may need another mechanism
  not indexed                         or index rebuilding

  Message exists only on another      It may not be searchable offline
  device or service                   

  Browser site data was cleared       Previously stored local state may
                                      need to be downloaded again

  Desktop app data was reset          Local cache or index may need to be
                                      rebuilt or resynchronized
  -----------------------------------------------------------------------

Do not infer that a search result must come from the server merely
because it appears while online. Similarly, do not infer that every
search is local just because some results appear offline.

------------------------------------------------------------------------

# 14. How to investigate WhatsApp Desktop on Windows safely

If the goal is to learn from the installed application, start with
non-invasive inspection. Do not edit, delete, or replace application
data.

## 14.1 Identify the installation

Run in PowerShell:

``` powershell
Get-AppxPackage *WhatsApp* |
    Select-Object Name, PackageFamilyName, InstallLocation
```

This can help identify a Microsoft Store package. It will not
necessarily identify every possible installation type.

## 14.2 Inspect common application-data roots

``` powershell
explorer $env:LOCALAPPDATA
```

``` powershell
explorer $env:APPDATA
```

For a Store application, inspect the relevant package directory under:

``` text
%LOCALAPPDATA%\Packages\
```

The exact package name and folder layout can vary by version and
installation channel.

## 14.3 Observe network activity

You can use Windows Resource Monitor or an approved network-inspection
tool to observe whether the application has network connections while
searching.

Important limitations:

-   A network connection existing during search does not prove the
    search query was sent over that connection.
-   Encrypted traffic generally does not reveal message content.
-   Do not attempt to bypass encryption, authentication, or application
    security.
-   Do not capture or disclose other people's private messages.

## 14.4 Compare online and offline behavior

A controlled experiment:

1.  Open WhatsApp Desktop while online.
2.  Search for a known term in a conversation already visible on the
    desktop.
3.  Record whether results appear.
4.  Disconnect the network using normal OS controls.
5.  Repeat the same search.
6.  Compare the results.
7.  Reconnect and observe synchronization behavior.

This can tell you what is available offline in your test environment. It
does not reveal the complete internal architecture.

------------------------------------------------------------------------

# 15. Build your own WhatsApp-style search: suggested architecture

For a learning project using FastAPI and SQL Server, a sensible starting
architecture is:

``` mermaid
flowchart TD
    A[React / Next.js Search UI] --> B[FastAPI Search Endpoint]
    B --> C[Authentication and Authorization]
    C --> D[Search Service]
    D --> E[SQL Server Full-Text Search]
    E --> F[Matching Message IDs]
    F --> G[Message and Chat Metadata Query]
    G --> H[Pagination and Result Mapping]
    H --> I[JSON Response]
    I --> A
    J[Message Create / Edit / Delete] --> K[Message Service]
    K --> L[SQL Server]
    K --> M[Index maintenance]
```

## 15.1 Suggested API

``` http
GET /api/chats/messages/search?q=hii&limit=20
```

Optional parameters:

``` text
chat_id
sender_id
from_date
to_date
message_type
cursor
```

## 15.2 Suggested response model

``` json
{
  "query": "hii",
  "total": 2,
  "items": [
    {
      "message_id": 101,
      "chat_id": 12,
      "chat_name": "Rahul",
      "sender_id": 5,
      "sender_name": "Rahul",
      "text": "hii bro",
      "created_at": "2026-12-07T10:30:00Z",
      "message_type": "text"
    }
  ],
  "next_cursor": null
}
```

## 15.3 Suggested implementation phases

  -----------------------------------------------------------------------
  Phase                   Work                    Outcome
  ----------------------- ----------------------- -----------------------
  1                       Create messages, chats, Correct relational
                          users and membership    model
                          tables                  

  2                       Implement basic         Working prototype
                          authorized SQL search   

  3                       Add full-text indexing  Better text-search
                                                  performance

  4                       Add sender, date and    Rich search
                          chat filters            

  5                       Add pagination and      Scalable result
                          stable sorting          retrieval

  6                       Handle edits and        Index consistency
                          deletions               

  7                       Add background indexing Decoupled indexing
                          if needed               

  8                       Add performance tests   Measured optimization
                          and query plans         
  -----------------------------------------------------------------------

------------------------------------------------------------------------

# 16. Common misconceptions

  -----------------------------------------------------------------------
  Misconception                       More accurate explanation
  ----------------------------------- -----------------------------------
  Desktop search must always be local The exact local/remote split is not
                                      publicly documented

  Web search must always call an API  A browser application can search
                                      locally available data

  Browser cache contains every        Browser storage is not necessarily
  message                             a complete archive

  An inverted index is the only       Applications can use database
  search method                       queries, indexes, server search, or
                                      combinations

  Full-text search means arbitrary    Token-based full-text search and
  substring matching                  substring search are different

  Every message on the phone exists   Linked-device data availability and
  on desktop                          synchronization affect what is
                                      available

  A fast search proves Elasticsearch  Performance alone does not identify
  is used                             the underlying technology
  -----------------------------------------------------------------------

------------------------------------------------------------------------

# 17. Final mental model

When a user searches for `hii`, think of the process as five broad
stages:

``` mermaid
flowchart TD
    A[1. INPUT<br/>User searches hii] --> B[2. QUERY PROCESSING<br/>Normalize and interpret query]
    B --> C[3. SEARCH<br/>Find matching message records]
    C --> D[4. ENRICHMENT<br/>Attach chat, sender and timestamp]
    D --> E[5. PRESENTATION<br/>Display results and navigate]
```

The desktop and web versions share the same high-level problem: locate
matching messages that are available to the linked device, enforce
access and visibility rules, retrieve context, and present navigable
results.

The main difference is the environment in which the client runs:

-   Desktop runs as an installed application with app-managed local
    storage.
-   Web runs inside a browser with browser-managed storage and browser
    security boundaries.
-   Both participate in linked-device synchronization.
-   The exact WhatsApp search engine, database schema, and
    local-versus-remote query strategy are proprietary and should not be
    guessed.

## 18. Further reading

These resources explain the underlying technologies used in systems like
this. They do not document WhatsApp's private implementation.

-   [MDN: IndexedDB
    API](https://developer.mozilla.org/en-US/docs/Web/API/IndexedDB_API)
    --- browser-side structured storage.
-   [MDN: Service Worker
    API](https://developer.mozilla.org/en-US/docs/Web/API/Service_Worker_API)
    --- background browser capabilities and caching.
-   [Microsoft: SQL Server Full-Text
    Search](https://learn.microsoft.com/en-us/sql/relational-databases/search/full-text-search)
    --- database full-text indexing.
-   [SQLite: FTS5](https://www.sqlite.org/fts5.html) --- full-text
    search for SQLite.
-   [Elasticsearch: Inverted
    index](https://www.elastic.co/guide/en/elasticsearch/reference/current/inverted-index.html)
    --- how inverted indexes work.
-   [WhatsApp Help Center](https://faq.whatsapp.com/) --- official
    user-facing information about linked devices, chat history, and
    search.

------------------------------------------------------------------------

**The central engineering takeaway:** Search is not simply a
`LIKE '%hii%'` query. A robust messaging search system combines query
processing, indexed retrieval, message metadata, authorization,
synchronization, pagination, and navigation. The same conceptual
pipeline can run across different client environments, even when their
underlying storage and execution details differ.
