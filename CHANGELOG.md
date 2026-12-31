# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Security
- Resetting the password now revokes every refresh token of the account, so a stolen session no longer survives the reset.

### Fixed
- Two registrations with the same email at the same time returned 500 to one of them. It now gets 409.
- A password longer than 72 bytes, which bcrypt cannot hold, answers 400 instead of 500.
- An email longer than 255 characters answers 400 instead of 500.
- An invalid id, a malformed body, an unknown address or a wrong method answer 400, 404, 405 or 415 instead of 500.
