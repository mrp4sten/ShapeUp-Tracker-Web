# ADR-0001: Per-project roles live in the application database

- **Status:** Accepted
- **Date:** 2026-12-10

## Context

Projects used to belong to a single user (`projects.owner_id`). To work as a team, several people need to share
a project with different rights: some only read it, some change it, and someone manages who is in it. A person
can have a different role in each project.

Keycloak already handles sign-in and supports roles and groups, so it is the obvious first candidate.

## Options

1. **Keycloak roles or groups per project** (`project-12-editor`, ...). The backend would call the Keycloak Admin
   API whenever a project is created or a member changes. Every project adds roles to the token, a removed member
   keeps access until their token expires, and the authorization rules end up split between two systems.
2. **Keycloak Authorization Services** (resources, policies, permissions). Powerful, but a large new concept and
   a network call per decision, for rules that fit in a few lines of code.
3. **A membership table in the application database.** Keycloak keeps identity; the application stores
   `(project, user, role)` and decides. Changes apply on the next request.

## Decision

Option 3. Keycloak answers *who you are*; the application answers *what you may do in this project*.

- `users` is a local copy of id (`sub`), email and name, refreshed from the token on each visit
  (just-in-time provisioning). The application never reads Keycloak's own database.
- `project_members` holds one role per user and project: `OWNER`, `EDITOR` or `VIEWER`.
- One service, `ProjectAccess`, makes every decision. Non-members get 404, so other people's project ids do not
  leak; members without the permission get 403.
- A project always keeps at least one owner.

Roles that are the same in every project (for example an instance administrator, or a Shape Up "betting
table" member) can still be Keycloak realm roles later: that is what Keycloak roles are good at.

## Consequences

- Membership changes take effect immediately, and authorization is tested with plain unit tests.
- People can only be added once they have signed in, because only then does the application know their email.
  Inviting someone who has never signed in would need either pending invitations or a lookup through the
  Keycloak Admin API behind a port; this is left for later.
- Migration V5 turned every existing `owner_id` into an `OWNER` membership and dropped the column. Users copied
  that way have no email until they sign in again.
