#!/usr/bin/env bash
# Builds and publishes the selected versions to Modrinth.
# Inputs (env): VERSIONS (space-separated), notes at RUNNER_TEMP/release-notes.md, DRY_RUN (true|false).
# MODRINTH_TOKEN must be set for a real publish.
set -euo pipefail

main() {
	local notes_file=${RUNNER_TEMP:?RUNNER_TEMP is required}/release-notes.md
	local dry_run=${DRY_RUN:?DRY_RUN is required}
	local -a versions build_tasks=() publish_tasks=()
	read -ra versions <<<"${VERSIONS:?VERSIONS is required}"

	if [[ $dry_run != true && -z ${MODRINTH_TOKEN:-} ]]; then
		printf 'error: MODRINTH_TOKEN is not set. Add it as a repository secret.\n' >&2
		return 1
	fi

	local v
	for v in "${versions[@]}"; do
		build_tasks+=(":$v:build")
		publish_tasks+=(":$v:modrinth")
	done

	./gradlew --stacktrace "${build_tasks[@]}" \
		-Porg.gradle.java.installations.fromEnv=JAVA_HOME_21_X64,JAVA_HOME_25_X64
	./gradlew --stacktrace "${publish_tasks[@]}" \
		-Porg.gradle.java.installations.fromEnv=JAVA_HOME_21_X64,JAVA_HOME_25_X64 \
		-Pchangelog_file="$notes_file" \
		-Pmodrinth_dry_run="$dry_run"
}

main "$@"
