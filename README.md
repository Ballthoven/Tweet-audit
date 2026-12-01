# Tweet Audit

A Spring Boot + Java 21 command-line tool that analyzes your X (Twitter) archive with Google Gemini and produces a CSV of tweets flagged for deletion.

It uses virtual threads, structured concurrency, batch processing, rate limiting, and file-based checkpointing so large archives can be processed safely and resumed if interrupted.

## Features

- Parses the official X archive format (`tweets.js`)
- Calls the Gemini API to evaluate each tweet against custom criteria
- Concurrent processing with Java 21 virtual threads and `StructuredTaskScope`
- Configurable batch size and concurrency
- Rate limiting to stay within free-tier quotas
- Automatic checkpointing (resume from where you left off)
- Outputs flagged tweets to CSV
- Simple file-based storage (no database required)

## Tech Stack

- Java 21
- Spring Boot 4.x
- Virtual Threads (`spring.threads.virtual.enabled=true`)
- Structured Concurrency (`StructuredTaskScope`)
- RestClient
- Gson

## Prerequisites

- Java 21
- Maven
- A Gemini API key ([Google AI Studio](https://aistudio.google.com/app/apikey))
- Your X archive file (`data/tweets.js`)

## Configuration

Create or edit `src/main/resources/application.properties`:

```properties
spring.threads.virtual.enabled=true

app.gemini.api-key=${GEMINI_API_KEY}
app.gemini.model=gemini-3.5-flash-lite
app.gemini.rate-limit-seconds=13.0

app.processing.batch-size=5
app.processing.concurrency=1

app.username=${X_USERNAME:yourhandle}
