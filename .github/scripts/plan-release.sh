#!/usr/bin/env bash
# Decides which Minecraft versions a release run publishes.
# Inputs (env): EVENT_NAME, REF_NAME, REQUESTED_VERSIONS, ALL_VERSIONS.
# Optional: GRADLE_PROPERTIES, MODRINTH_VERSIONS_FILE (a saved API response).
# Outputs (GITHUB_OUTPUT, or stdout when unset): mod_version, tag, versions, skipped.
set -euo pipefail

readonly PROJECT_SLUG=removeblockoutline
readonly USER_AGENT=xzeldon/RemoveBlockOutline-release-workflow

die() {
	printf 'error: %s\n' "$*" >&2
	exit 1
}

read_mod_version() {
	local file=$1 value
	value=$(sed -n 's/^mod_version=//p' "$file" | head -n 1 | tr -d '\r')
	[[ -n $value ]] || die "mod_version is missing in $file. Add a line 'mod_version=<semver>'."
	printf '%s' "$value"
}

# Prints the requested versions, or all when none are requested.
# Fails on a version that is not in the supported list.
select_versions() {
	local all=$1 requested=$2 v
	local -a wanted supported
	read -ra wanted <<<"$requested"
	if ((${#wanted[@]} == 0)); then
		read -ra supported <<<"$all"
		printf '%s\n' "${supported[@]}"
		return
	fi
	for v in "${wanted[@]}"; do
		case " $all " in
		*" $v "*) printf '%s\n' "$v" ;;
		*) die "Minecraft version '$v' is not supported. Valid versions: $all." ;;
		esac
	done
}

fetch_modrinth_numbers() {
	if [[ -n ${MODRINTH_VERSIONS_FILE:-} ]]; then
		jq -r '.[].version_number' "$MODRINTH_VERSIONS_FILE"
		return
	fi
	curl --fail --silent --show-error --retry 3 --max-time 60 \
		--user-agent "$USER_AGENT" \
		"https://api.modrinth.com/v2/project/$PROJECT_SLUG/version?include_changelog=false" |
		jq -r '.[].version_number'
}

main() {
	local mod_version tag existing v
	mod_version=$(read_mod_version "${GRADLE_PROPERTIES:-gradle.properties}")
	tag="v$mod_version"

	if [[ ${EVENT_NAME:?EVENT_NAME is required} == push && ${REF_NAME:?REF_NAME is required} != "$tag" ]]; then
		die "Tag '$REF_NAME' does not match mod_version '$mod_version'. Set mod_version to ${REF_NAME#v} or push the tag '$tag'."
	fi

	local all=${ALL_VERSIONS:?ALL_VERSIONS is required}
	local requested=
	[[ $EVENT_NAME == push ]] || requested=${REQUESTED_VERSIONS:-}

	local -a selected=() skipped=() publish=()
	mapfile -t selected < <(select_versions "$all" "$requested")
	existing=$(fetch_modrinth_numbers) || die "Could not read versions from Modrinth. Check the network and retry."

	for v in "${selected[@]}"; do
		if grep -qxF -- "$mod_version+$v" <<<"$existing"; then
			skipped+=("$v")
			printf 'Skip %s: %s+%s already exists on Modrinth.\n' "$v" "$mod_version" "$v" >&2
		else
			publish+=("$v")
		fi
	done

	if ((${#publish[@]} == 0)); then
		printf '::notice::Nothing to publish: every selected version already exists on Modrinth.\n' >&2
	fi

	{
		printf 'mod_version=%s\n' "$mod_version"
		printf 'tag=%s\n' "$tag"
		printf 'versions=%s\n' "${publish[*]-}"
		printf 'skipped=%s\n' "${skipped[*]-}"
	} >>"${GITHUB_OUTPUT:-/dev/stdout}"
}

main "$@"
