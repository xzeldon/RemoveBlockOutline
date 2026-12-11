#!/usr/bin/env bash
# Attaches the selected jars to the GitHub release.
# Inputs (env): EVENT_NAME, TAG, MOD_VERSION, VERSIONS, DRY_RUN.
# Needs GH_TOKEN with contents: write.
set -euo pipefail

main() {
	local tag=${TAG:?TAG is required} mod_version=${MOD_VERSION:?MOD_VERSION is required}
	local dry_run=${DRY_RUN:?DRY_RUN is required}
	local -a versions jars=()
	read -ra versions <<<"${VERSIONS:?VERSIONS is required}"

	local v jar
	for v in "${versions[@]}"; do
		jar="versions/$v/build/libs/removeblockoutline-$mod_version+$v.jar"
		if [[ ! -f $jar ]]; then
			printf 'error: jar %s was not built. Check the build step for version %s.\n' "$jar" "$v" >&2
			return 1
		fi
		jars+=("$jar")
	done

	local -a cmd
	# A rerun of a tag release that failed midway finds the release already created.
	if [[ ${EVENT_NAME:?EVENT_NAME is required} == push ]] && ! gh release view "$tag" >/dev/null 2>&1; then
		cmd=(gh release create "$tag" "${jars[@]}" --title "$tag" --notes-file "${RUNNER_TEMP:?RUNNER_TEMP is required}/release-notes.md" --verify-tag)
	else
		cmd=(gh release upload "$tag" "${jars[@]}" --clobber)
	fi

	if [[ $dry_run == true ]]; then
		printf 'Dry run, would run: %s\n' "${cmd[*]}"
		return
	fi
	"${cmd[@]}"
}

main "$@"
