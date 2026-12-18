# URL Shortener with Click Analytics

Spring Boot 3 · Java 17 · Spring Data JPA · MySQL · HTML + Tailwind

## Run it

### Option A: MySQL
```sql
CREATE DATABASE url_shortener;
```
```bash
export DB_USER=root DB_PASSWORD=your_password   # or edit application.properties
mvn spring-boot:run
```

### Option B: no database setup (in-memory H2)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Open http://localhost:8080

## API

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/links` | Create a short link. Body: `{"url":"https://...", "expiresAt":"2027-01-31T23:59:00"}` (`expiresAt` optional) |
| GET | `/api/links` | 50 most recent links with stats |
| GET | `/api/links/{code}` | Stats for one link |
| GET | `/{code}` | **302** redirect, records the click. 404 if unknown, 410 if expired |

```bash
curl -X POST localhost:8080/api/links -H "Content-Type: application/json" \
     -d '{"url":"https://github.com/spring-projects/spring-boot"}'
curl -i localhost:8080/100000      # shows the 302 + Location header
```

## How it works

* **Base62 codes:** the row is inserted first to get a unique auto-increment ID. The code is
  `Base62(id + 62^5)`. IDs are unique, so codes can never collide, and the offset guarantees
  at least 6 characters (about 55 billion links before reaching 7).
* **302, not 301:** a 301 gets cached by browsers, so repeat visits would skip the server and
  never be counted.
* **Click tracking:** one atomic SQL `UPDATE ... SET click_count = click_count + 1,
  last_accessed_at = ?`, safe under concurrent clicks.
* **Fast lookups:** `short_code` has a unique B-tree index, so a redirect is an index seek.
* **Expiry:** checked at redirect time; expired links return 410 Gone.
* **Validation:** only http/https URLs with a host are accepted (blocks `javascript:` links).

## Tests
```bash
mvn test
```

## Ideas to extend
Custom aliases, per-click event table (referrer, user agent, time series chart), rate limiting,
Redis cache for hot codes, QR code endpoint.
