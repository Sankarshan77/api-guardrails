# API Guardrails - Spring Boot Microservice

## Overview
This Spring Boot application implements a robust API gateway for AI/Bot interactions on social posts, featuring a Redis-backed guardrail and notification system.

## Thread Safety Guarantee
To ensure 100% thread safety for the Horizontal Cap (max 100 bots per post) under massive concurrency (e.g., millions of requests), we use Redis' atomic `INCR` operation (`StringRedisTemplate.opsForValue().increment()`).

Because Redis processes commands in a single-threaded event loop, `INCR` is strictly atomic. Our flow is:
1. Call `increment()` on the specific counter key for a post.
2. If the returned atomic value is `> 100`, the limit has been exceeded. We then perform a rollback (`decrement`) and block the transaction by throwing an exception.
3. If it is `<= 100`, we proceed with the database transaction. 

This approach completely sidesteps traditional database row-level locking or JVM-level synchronization bottlenecks, maintaining exceptionally high throughput while strictly preventing the "Spam Test" race condition.

## Requirements
- Java 17+
- Docker & Docker Compose

## Setup
1. Run `docker-compose up -d` to spin up PostgreSQL and Redis.
2. Run the Spring Boot application. It will run on port `8080`.
3. Use the included `api_guardrails_collection.json` in Postman to test endpoints.
