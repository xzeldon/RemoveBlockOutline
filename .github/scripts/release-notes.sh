#!/usr/bin/env bash
# Writes the release notes to RUNNER_TEMP/release-notes.md.
# Inputs (env): EVENT_NAME, TAG, DRY_RUN, CLIFF_NOTES (git-cliff output).
# Needs GH_TOKEN when it reads an existing GitHub release.
set -euo pipefail

die() {
	printf 'error: %s\n' "$*" >&2
	exit 1
}

main() {
	local notes_file=${RUNNER_TEMP:?RUNNER_TEMP is required}/release-notes.md tag=${TAG:?TAG is required}

	if [[ ${EVENT_NAME:?EVENT_NAME is required} == push ]]; then
		printf '%s\n' "${CLIFF_NOTES-}" >"$notes_file"
	elif body=$(gh release view "$tag" --json body --jq .body 2>/dev/null); then
		printf '%s\n' "$body" >"$notes_file"
	elif [[ ${DRY_RUN:-true} == true ]]; then
		printf 'GitHub release %s does not exist; using generated notes (dry run).\n' "$tag" >&2
		printf '%s\n' "${CLIFF_NOTES-}" >"$notes_file"
	else
		die "GitHub release '$tag' does not exist. Run the release from the tag '$tag' first, or create the release."
	fi

	printf '%s\n' '--- release notes ---'
	cat "$notes_file"
	printf '%s\n' '---------------------'
}

main "$@"
