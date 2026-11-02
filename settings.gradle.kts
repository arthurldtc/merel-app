// SPDX-License-Identifier: AGPL-3.0-only

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google {
            content {
                includeGroupByRegex("androidx\\..*")
                includeGroupByRegex("com\\.android(\\..*)?")
                includeGroupByRegex("com\\.google(\\..*)?")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "merel"

include(
    ":core:protocol",
    ":core:security",
    ":core:data",
    ":core:backup",
    ":core:domain",
    ":android",
    ":server",
)
