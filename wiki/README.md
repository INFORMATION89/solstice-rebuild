# Solstice Wiki source

This folder is the source for the [Solstice Wiki](https://github.com/INFORMATION89/solstice-rebuild/wiki), which is the help for people using the app. Write it for someone holding the phone, not for contributors. Plans, decisions and design notes stay in `docs/`.

## What goes here

- How each screen works and what its messages mean, as the app behaves on `main` or in a build testers already have.
- What the app keeps and sends.

When a change alters what people see or do, update the matching page in the same pull request. Follow [docs/WRITING.md](../docs/WRITING.md) for every page and [docs/COPY.md](../docs/COPY.md) when you quote text the app shows. Quote app text exactly as it appears.

## Publishing

- Change these files through a branch and pull request.
- When the change merges to `main`, `.github/workflows/publish-wiki.yml` copies every page here except this README to the native Wiki.
- The workflow doesn't delete Wiki pages that are missing here. To retire a page, add a step that removes it.
- Page names become Wiki addresses: `Search-and-places.md` is published at `/wiki/Search-and-places`. The app may link to these addresses, so rename a page only together with the links to it.

## One-time setup

1. Open the repository's **Wiki** tab and create the first page with any text. GitHub only creates the Wiki's Git repository after that. The workflow then replaces the page.
2. Under **Settings → Secrets and variables → Actions**, add a repository secret named `WIKI_TOKEN`: a classic personal access token with the `public_repo` scope. Never commit it or paste it anywhere else.
