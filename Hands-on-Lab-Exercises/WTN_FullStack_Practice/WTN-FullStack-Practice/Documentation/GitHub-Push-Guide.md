# GitHub Push Instructions

This repository is already prepared with a clean `.gitignore` (excluding `target/`, `node_modules/`, `dist/`, `.angular/`, `.env`, logs, and ZIP archives).

```powershell
cd D:\CAPSTONE_REVIEW\WTN-FullStack-Practice
git status
# Create an empty repository on GitHub named WTN-FullStack-Practice, then run:
git remote add origin https://github.com/<your-username>/WTN-FullStack-Practice.git
git branch -M main
git push -u origin main
```

> **Note**: Passwords and production secrets are excluded via `.gitignore` and environment variable fallbacks (`JWT_SECRET`). Local dev MySQL credentials (`root`/`root`) are documented for classroom evaluation only — update them via `application-local.properties` or environment variables before deploying anywhere shared.
