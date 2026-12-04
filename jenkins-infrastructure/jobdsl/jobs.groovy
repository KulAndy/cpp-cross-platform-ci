
/*
 * Jenkins Job DSL
 *
 * Job 1: cpp-cross-platform-ci
 *        Multibranch Pipeline - CI
 *
 * Job 2: cpp-release
 *        Pipeline - Release / CD
 */

// ============================================================
// GLOBAL CONFIGURATION
// ============================================================

def owner = System.getenv('GITHUB_OWNER')
def repo = System.getenv('GITHUB_REPO')

if (!owner || !repo) {
    throw new IllegalStateException(
        'GITHUB_OWNER and GITHUB_REPO must be set'
    )
}

def gitRepositoryUrl = "https://github.com/${owner}/${repo}.git"
def mainBranch = 'main'

// ============================================================
// JOB 1: MULTIBRANCH PIPELINE - CI
// ============================================================

multibranchPipelineJob('cpp-cross-platform-ci') {

    description(
        'Cross-platform C++20 CI: GCC, Clang, Alpine/musl, formatting, static analysis and tests. No release publishing.'
    )

    branchSources {
        branchSource {
            source {
                github {
                    id('cpp-cross-platform-github-source')

                    repositoryUrl('')
                    configuredByUrl(false)

                    repoOwner(owner)
                    repository(repo)

                    credentialsId('github-user-token')

                    traits {
                        gitHubBranchDiscovery {
                            strategyId(1)
                        }

                        gitHubPullRequestDiscovery {
                            strategyId(1)
                        }
                    }
                }
            }
        }
    }

    factory {
        workflowBranchProjectFactory {
            scriptPath('Jenkinsfile')
        }
    }

    orphanedItemStrategy {
        discardOldItems {
            daysToKeep(30)
            numToKeep(20)
        }
    }

    // Automatyczne skanowanie co 5 minut
    triggers {
        periodicFolderTrigger {
            interval('5m')
        }
    }
}

// ============================================================
// JOB 2: RELEASE PIPELINE - CD
// ============================================================

pipelineJob('cpp-release') {

    description(
        'Builds and publishes a release from the Git tag supplied in RELEASE_TAG.'
    )

    parameters {
        stringParam(
            'RELEASE_TAG',
            '',
            'Git tag to release, for example: v1.0.0'
        )
    }

    definition {
        cpsScm {
            scm {
                git {
                    remote {
                        url(gitRepositoryUrl)
                        credentials('github-user-token')
                    }

                    branch("*/${mainBranch}")
                }
            }

            scriptPath(
                'jenkins-infrastructure/pipelines/release.Jenkinsfile'
            )

            lightweight(true)
        }
    }

    logRotator {
        numToKeep(30)
        artifactNumToKeep(20)
    }
}
