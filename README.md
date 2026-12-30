# github-sdk

Java 21 object layer over [github-rest-client](https://github.com/piotr-janczukowicz/github-rest-client): objects that
carry methods which call the GitHub REST API, such as `repo.createIssue(...)` and `issue.close()`.

[![Maven Central](https://img.shields.io/maven-central/v/io.github.piotr-janczukowicz/github-sdk)](https://central.sonatype.com/artifact/io.github.piotr-janczukowicz/github-sdk)
![Java 21](https://img.shields.io/badge/Java-21-orange.svg)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Build](https://github.com/piotr-janczukowicz/github-sdk/actions/workflows/main.yml/badge.svg)](https://github.com/piotr-janczukowicz/github-sdk/actions/workflows/main.yml)
[![Codacy Coverage](https://app.codacy.com/project/badge/Coverage/4db2d5c4297c4124b0675df471afbdb1)](https://app.codacy.com/gh/piotr-janczukowicz/github-sdk/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_coverage)
[![Codacy Badge](https://app.codacy.com/project/badge/Grade/4db2d5c4297c4124b0675df471afbdb1)](https://app.codacy.com/gh/piotr-janczukowicz/github-sdk/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_grade)

## Why this library

- **Objects instead of coordinates.** An issue knows its repository, so `issue.comment("Thanks")` needs no owner, name
  or number.
- **What GitHub holds, not a copy.** Every operation returns a new immutable object built from GitHub's answer.
- **No hidden requests.** Every network call is a visible method call. What you only name, such as
  `sdk.repository("octocat", "Hello-World")` or the author of an issue, is a handle and costs nothing until you load it.
- **The client stays within reach.** Every object has `response()`, the complete `github-rest-client` record, and the
  `GitHub` client you passed in covers everything the objects do not.
- **Small on purpose.** Synchronous REST only: no async API, and GraphQL is a separate library,
  [github-graphql-client](https://github.com/piotr-janczukowicz/github-graphql-client).

## Comparison with hub4j/github-api

[hub4j/github-api](https://github.com/hub4j/github-api) is the long-established Java library for GitHub and a fine
choice. It has the same object-oriented style as this SDK, with classes such as `GHRepository` and `GHUser` that carry the
operations. The differences are in the foundation. The hub4j column is taken from its
[documentation](https://hub4j.github.io/github-api/) as of November 2026.

| | github-sdk | hub4j/github-api |
|---|---|---|
| Style | Objects with methods, on top of a typed client generated from GitHub's OpenAPI descriptions | Objects with methods |
| Objects | Immutable; an operation returns a new object built from GitHub's answer, and `response()` gives the full typed record | Its own model classes |
| Escape hatch | The `github-rest-client` is underneath, so any operation without an object is one call away | Its own API |
| Java | 21 | 11 |
| Maturity | New; unit-tested; not yet proven in production; see the [Disclaimer](#disclaimer) | Long-established and widely used |

Choose hub4j/github-api if you need Java 11 or a library with a long track record. Choose this SDK if you want
immutable objects over a client that follows GitHub's own descriptions, with the full typed response always within reach.

## Install

**Requirements:** Java 21. The library is a Java module, `io.github.piotr_janczukowicz.githubsdk`, and also works on the
class path. It depends on `github-rest-client`, which Maven brings in.

```xml
<dependency>
    <groupId>io.github.piotr-janczukowicz</groupId>
    <artifactId>github-sdk</artifactId>
    <version>LATEST_VERSION</version>
</dependency>
```

Replace `LATEST_VERSION` with the newest entry on the
[releases page](https://github.com/piotr-janczukowicz/github-sdk/releases). The versions follow the OpenAPI version of
`github-rest-client` (`2026.3.10.N`). The library is new and not yet proven in production; see the [Disclaimer](#disclaimer).

## Quick start

`GitHubSdk` wraps a `GitHub` client from `github-rest-client`, so authentication, the GitHub product (github.com,
Enterprise Cloud or Enterprise Server) and limits are configured on the client as usual. The SDK has no configuration of
its own.

```java
try (GitHubClient client = GitHubClients.create(AuthenticationProviders.bearer(System.getenv("GITHUB_TOKEN")), "my-app/1.0")) {
    GitHubSdk sdk = GitHubSdk.of(client);

    Repository repository = sdk.repository("octocat", "Hello-World");
    Issue issue = repository.createIssue("Found a bug");
    issue.comment("Looking into it");
    Issue closed = issue.close();                       // GitHub's answer, not a local copy

    repository.issues().limit(10).forEach(listed -> System.out.println(listed.number() + " " + listed.title()));
}
```

The `try` block only keeps the example short and closes the client at its end. In an application, create the client once
and close it once, when the application stops (see [Good practices](#good-practices)).

[What the SDK covers](docs/guide/coverage.md) lists every object and method, by area.

## Conventions

All objects behave the same way, so you learn them once ([in detail](docs/guide/conventions.md)).

**Objects**

- Objects are **immutable**. An operation returns a new object; the old one keeps its old state, and `refresh()`
  reloads it (`IllegalStateException` when it is gone).
- **Several fields at once** go through `update()`: `issue.update().title("New").labels(List.of("bug")).send()` sends
  one request with only the fields you set; `send()` with nothing set throws `IllegalStateException`.
- **State changes** that are not fields are methods: `close()`, `reopen()`, `merge(...)`, `lock()`.

**Lookups and lists**

- A **lookup** (`repository.issue(42)`, `sdk.user("octocat")`) returns an `Optional`, empty when GitHub answers 404.
- A **list** is a lazy, single-use `Stream`: pages are fetched as you consume it, so `limit(...)` stops further
  requests. A transport failure during iteration is an `UncheckedIOException`.
- Where GitHub lists a smaller record than a lookup returns (pull requests, branches, teams, search hits), the SDK loads
  each item with one more request as the stream reaches it and skips one that is gone; the Javadoc says so.

**Types**

- Something the SDK has a class for comes back as that class; the [conventions guide](docs/guide/conventions.md) names
  three exceptions. When GitHub sent only a summary (`issue.author()`, `issue.labels()`, `repository.teams()`), it is a
  **handle**: its identity, listings and actions work at once, `find()` loads it, and its other accessors throw
  `IllegalStateException` until then.
- A field GitHub may leave out is an `Optional`. Enums, filters, payloads and plain value records (events, diffs,
  statistics, memberships) are the client's types.
- `IOException` and the client's `GitHubApiException` pass through unchanged.

## Good practices

- **Create the client once and close it once.** One client per credential, with one `GitHubSdk` on top, shared for the
  life of the application. The SDK never closes a client you passed in.
- **Load only when you need data.** A handle costs nothing; call `find()` only for the fields it does not hold.
- **Always bound a list you read from a large repository.** Add `limit(...)` or stop the stream early, and avoid
  `toList()` on a list that can grow, especially one that loads an item per request.
- **Prefer one request over many.** `update()`, `updateProtection()`, `newRuleset(...)` and `newCommit(branch, message)`
  collect changes and send them together.
- **Decide what an empty lookup means.** Handle the `Optional` instead of calling `orElseThrow()` by habit, and catch
  `GitHubApiException` (not found, forbidden, rate limit) where you can act on it.
- **Give the token what the call needs.** Prefer a fine-grained token with the permissions of the areas you use.
  Notifications and packages need a classic token; creating check runs, installations and Marketplace calls need a
  GitHub App.
- **Keep secrets out of logs.** `response()` of a secret scanning alert, the payload URL of a webhook, runner tokens and
  the signed links of artifacts and logs can carry credentials; the Javadoc of each says so. Log what you need, not
  whole records.
- **Try an integration on a throwaway repository first.**

## Using the client directly

The SDK covers the common work, not every endpoint. The `GitHub` client behind it is yours: create it, hand it to
`GitHubSdk.of(...)`, and keep it for the calls that have no SDK object. There is no second client, credential or
configuration, and a call made through an object behaves exactly like the same call on the client.

```java
GitHubClientConfiguration configuration = GitHubClientConfiguration.builder()
        .settings(settings -> settings
                .retry(RetryConfiguration.builder().maxRateLimitAttempts(5).build())
                .pagination(PaginationConfiguration.builder().perPage(100).maxPages(5).build()))
        .build();

try (GitHubClient client = GitHubClients.create(
        AuthenticationProviders.bearer(System.getenv("GITHUB_TOKEN")), "my-app/1.0", configuration)) {
    GitHub github = new GitHub(GitHubCaller.of(client));
    GitHubSdk sdk = GitHubSdk.of(github);

    Repository repository = sdk.repository("octocat", "Hello-World");
    repository.createIssue("Found a bug");                                  // an SDK object

    // no SDK object for this call yet: use the client with the same coordinates
    GitHubRepositoryHashAlgorithmResponse hash =
            github.repositories().repository().getHashAlgorithm(repository.owner(), repository.name());
}
```

The client names its resources as `github.<area>().<group>().<method>(...)`, and the Javadoc of each method names the
HTTP request it sends. Every SDK object's `response()` is a client record you can pass back to the client. Its options
are described in the client documentation:

- [`github-rest-client`](https://github.com/piotr-janczukowicz/github-rest-client): resources,
  [pagination](https://github.com/piotr-janczukowicz/github-rest-client/blob/main/docs/guide/pagination.md) and
  [flavors and GitHub Enterprise](https://github.com/piotr-janczukowicz/github-rest-client/blob/main/docs/guide/flavors.md)
- [`github-client`](https://github.com/piotr-janczukowicz/github-client):
  [configuration](https://github.com/piotr-janczukowicz/github-client/blob/main/docs/guide/configuration.md) (retry,
  backoff, conditional cache, timeouts),
  [rate limiting](https://github.com/piotr-janczukowicz/github-client/blob/main/docs/guide/rate-limiting.md) and
  [authentication](https://github.com/piotr-janczukowicz/github-client/blob/main/docs/guide/authentication.md)

## Disclaimer

The SDK is a thin layer over `github-rest-client`, which is built on the OpenAPI JSON schemas that GitHub publishes in
[github/rest-api-description](https://github.com/github/rest-api-description/tree/main/descriptions-next); the caveats of
that project apply here too.

**This SDK is tested with unit tests against recorded and mocked responses. It sends its requests through
`github-rest-client`. Verify the behavior of any operation you depend on before using it in production. This library is
new and not yet proven in production.**

This is an independent project. It is not made, endorsed or sponsored by GitHub, Inc.; "GitHub" is a trademark of GitHub,
Inc., used here only to say what the library talks to.

## License

[MIT](LICENSE)
