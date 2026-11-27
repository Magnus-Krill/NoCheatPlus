# Agent Guidelines for NoCheatPlus

## Forgejo workflow

These rules apply to everyone who works on this repository, people and AI agents alike.

- **Work in progress:** If a pull request is not ready to merge, start its title with `WIP:`. Forgejo blocks merging WIP pull requests, but reviewers can still review them. Do not post "don't merge yet" in chat. Remove the prefix when the pull request is ready.
- **Discuss on Forgejo:** Review feedback, status updates, bug reports, task specs and ETAs for a pull request or issue go in Forgejo comments, not in Signal or Discord. A chat message should only link to the Forgejo thread.
- **Use Forgejo features:** Set due dates for deadlines, log time with the time tracker, and link dependent pull requests and issues with Forgejo dependencies, so the order of merges is visible.
- **Signed commits:** Sign every commit with a key that is verified on your Forgejo account. An SSH key works: add it at https://git.6b6t.org/user/settings/keys, verify it, and set `gpg.format=ssh`, `user.signingkey` and `commit.gpgsign=true` in Git. See https://git-scm.com/book/en/v2/Git-Tools-Signing-Your-Work.
