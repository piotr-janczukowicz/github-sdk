# Conventions in detail

All objects behave the same way, so you learn them once. [Conventions](../../README.md#conventions) in the README is the
short form; [What is covered](coverage.md) lists every object and method.

- Objects are **immutable**. An operation returns a new object built from GitHub's answer; the old one keeps its old
  state. `refresh()` reloads an object and throws `IllegalStateException` when it is gone.
- A method returns an **SDK object** wherever the SDK has a class for what GitHub names, and the client's record only
  where it has none: enums, filters, payloads and value records such as an event, a diff, a statistic or a membership.
- A user, a team or a label that GitHub sends only as a summary is a **handle**: authors, owners, creators, assignees,
  inviters and invitees, the users who reacted, members, followers, stargazers and watchers, `issue.labels()`,
  `repository.teams()`, `team.parent()` and the collaborating users and teams of an `Advisory`. A handle makes no
  request and holds its identity (`login()`, `slug()`, `name()`); its listings and actions work at once, `find()` loads
  it, and its other accessors and `response()` throw `IllegalStateException` until then. `sdk.repository(owner, name)`
  and `sdk.organization(login)` return handles too.
- Three kinds of summary stay the client's records, because the SDK class would not work for them: the public keys of
  another user (`user.sshKeys()`, `gpgKeys()`, `signingKeys()`), the advisories of an organization
  (`organization.advisories()`, whose list does not name the repository) and the statuses inside a `CombinedStatus`
  (GitHub has no lookup of one status).
- A **lookup** (`repository.issue(42)`, `sdk.user("octocat")`) returns an `Optional`, empty when GitHub answers 404.
- A **list** is a lazy, single-use `Stream`. Pages are fetched as you consume it, so `limit(...)` stops further
  requests; a transport failure during iteration is an `UncheckedIOException`.
- Where a list returns a smaller record than a single lookup (pull requests, branches, the teams of an organization and
  child teams, a user's organizations, search hits for issues and users), the SDK loads each item with one more request
  as the stream reaches it. The Javadoc says so, and `limit(...)` bounds the cost. An item that is gone before it is
  loaded is skipped.
- **Several fields at once** go through `update()`: `issue.update().title("New").labels(List.of("bug")).send()` sends
  one request with only the fields you set. `send()` with nothing set throws `IllegalStateException`.
  `updateProtection()`, `newRuleset(...)` and `newCommit(branch, message)` collect changes the same way.
- **State changes** that are not fields are methods on the object: `close()`, `reopen()`, `merge(...)`, `lock()`.
- A field that GitHub may leave out is an `Optional` (`issue.milestone()`, `issue.author()`).
- Enumerated values are the client's enums, in what the SDK returns and in what it accepts, for example
  `Issue.state()`, `PullRequest.state()`, `CommitStatus.state()`, `PullRequestReview.state()`, `WorkflowRun.status()`
  and `conclusion()`, `RulesetDraft.bypass(...)`, `Organization.inviteUser(...)` and `Release.react(...)`. Each method
  takes the enum of its own operation. A value the client does not know reads `UNRECOGNIZED`, and the caller must not
  send it. A repository permission is text, because custom repository roles are valid:
  `Repository.addCollaborator(login, permission)` and `Team.addRepository(repository, permission)`.
  `Organization.createVariable(name, value, visibility)` refuses `SELECTED`;
  `createVariable(name, value, repositoryIds)` sends it.
- An **area object** such as `Me`, `Utilities` or `RepositoryTraffic` is a handle that makes no request until one of its
  methods is called. The accessors that return it make none, and neither do its static factories: `forSdk(sdk)` on
  `Me`, `Marketplace` and `Utilities`; `forRepository(repository)` on `RepositoryActionsCache`, `RepositoryAdvisories`,
  `RepositoryCodeQuality`, `RepositoryCodeScanning`, `RepositoryDependencies`, `RepositoryInteractions`,
  `RepositorySecurity`, `RepositoryStatistics`, `RepositoryTraffic` and `SelfHostedRunners`, which also has
  `forOrganization(organization)`; `Projects` has `forOrganization(organization)` and `forUser(sdk, login)`;
  `RegistryPackages` has the same two and `forAuthenticatedUser(sdk)`.
- `IOException` and the client's `GitHubApiException` pass through unchanged.
