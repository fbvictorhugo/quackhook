# Contributing

Thank you for contributing to this project.

## Automated release flow

This repository uses a GitHub Actions workflow to publish the library artifact to GitHub Packages after a pull request is merged into `main`.

The workflow is designed to keep the release process simple and consistent:

1. A pull request is opened against `main`.
2. When the PR is merged, the workflow is triggered.
3. The workflow resolves the version to publish.
4. The artifact is published to GitHub Packages.
5. A Git tag is created and pushed so the release history stays consistent.

## Version strategy

The workflow supports manual and automatic version resolution.

### Manual version

If you provide a fixed value in the workflow input named `version`, the workflow will publish that exact version.

Example:

- `0.2.2`
- `1.0.0`

### Automatic bump during PR merge

If no fixed version is provided, the workflow uses the latest semantic tag and increments it automatically.

Supported bump types:

- `patch`: increments the patch number
- `minor`: increments the minor number and resets patch to `0`
- `major`: increments the major number and resets minor and patch to `0`
- `fix`: treated as `patch`

Examples:

- Current latest tag: `v0.2.3`
- `patch` → `0.2.4`
- `minor` → `0.3.0`
- `major` → `1.0.0`
- `fix` → `0.2.4`

## PR guidance

When preparing a pull request, the branch should be merged into `main` only after review and validation are complete.

The release workflow is intentionally tied to the merge event, so the artifact is generated only after the change is actually integrated into the default branch.

## Notes

- Tags are created with the `v` prefix, for example `v0.2.4`.
- The workflow keeps the release history traceable by writing the resolved version into the artifact publication flow and creating the corresponding tag.
- If a tag already exists, the workflow skips creating a duplicate tag.
