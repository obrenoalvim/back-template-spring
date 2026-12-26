# TODO Improvements

### Changing the password keeps the other sessions alive
- **Category:** Bug
- **Flagged by:** Dev Sr, QA
- **What:** revoke the account's other refresh tokens when the password is changed from inside the account. The Laravel template already does it and keeps only the session that made the request.
- **Where:** `src/main/java/com/example/backtemplate/account/AccountService.java`
- **Why:** someone who changes the password because of a suspicious login expects the other devices to be signed out. The reset by email already does it.
- **Risk:** the access token does not say which refresh token it came from. Revoking all of them signs out the current device too when its access token expires; keeping it needs a session id in the token.
- **Effort:** Low (revoke all) / Medium (keep the current one)

### Rate limit on the password reset request
- **Category:** Feature
- **Flagged by:** Dev Sr
- **What:** apply the same limit used by login and register to `POST /auth/forgot-password` (`LIMITED_PATHS`).
- **Where:** `src/main/java/com/example/backtemplate/config/RateLimitFilter.java`
- **Why:** each call sends an email, so anyone can flood a user's inbox.
- **Risk:** low; a new 429 answer on that route.
- **Effort:** Low
