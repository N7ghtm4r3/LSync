import pl.allegro.tech.build.axion.release.domain.properties.VersionProperties

plugins {
    alias(libs.plugins.axion)
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.parikshan) apply false
    alias(libs.plugins.playPublisher) apply false
}

scmVersion {
    // Release workflows already check out the full Git history.
    unshallowRepoOnCI.set(false)
    tag {
        prefix.set("v")
        versionSeparator.set("")
        initialVersion { _, position ->
            if (position.branch == "develop") "1.0.0-rc.1" else "1.0.0"
        }
    }
    versionCreator("simple")
    useHighestVersion.set(true)
    versionIncrementer("incrementPrerelease", mapOf("initialPreReleaseIfNotOnPrerelease" to "rc.1"))
    branchVersionIncrementer.put("main", VersionProperties.Incrementer { context ->
        // Promote the current RC; only an already stable version starts a new patch.
        val current = context.currentVersion
        if (current.isPreRelease) current.toStableVersion() else current.nextPatchVersion()
    })
    releaseOnlyOnReleaseBranches.set(true)
    releaseBranchNames.set(listOf("develop", "main"))
    repository {
        pushTagsOnly.set(true)
        customUsername.set("x-access-token")
        customPassword.set(providers.environmentVariable("LSYNC_GIT_TOKEN").orElse(""))
    }
}

// Publication jobs reuse the version already resolved by Axion in this run.
val releaseVersion = providers.environmentVariable("LSYNC_RELEASE_VERSION").orNull
require(releaseVersion == null || releaseVersion.matches(Regex("\\d+\\.\\d+\\.\\d+(-rc\\.\\d+)?"))) {
    "LSYNC_RELEASE_VERSION must be an Axion release version, without SNAPSHOT."
}
version = releaseVersion ?: scmVersion.version
