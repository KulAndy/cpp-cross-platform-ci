
pipeline {
    agent {
        label 'ubuntu'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    parameters {
        string(
            name: 'RELEASE_TAG',
            defaultValue: '',
            description: 'Git tag to release, for example v1.0.0'
        )
    }

    environment {
        REPOSITORY_URL = 'https://github.com/KulAndy/cpp-cross-platform-ci.git'
    }

    stages {

        stage('Validate release tag') {
            steps {
                script {
                    def tag = params.RELEASE_TAG?.trim()

                    echo "Requested release tag: '${tag}'"

                    if (!tag) {
                        error(
                            'RELEASE_TAG is empty. Provide a tag, for example v1.0.0'
                        )
                    }

                    if (!(tag ==~ /^v[0-9]+\.[0-9]+\.[0-9]+$/)) {
                        error(
                            "Invalid release tag: '${tag}'. Expected format: v1.0.0"
                        )
                    }

                    env.RELEASE_VERSION = tag
                }
            }
        }


        stage('Checkout release tag') {
            steps {
                checkout([
                    $class: 'GitSCM',
                    branches: [[
                        name: "refs/tags/${env.RELEASE_VERSION}"
                    ]],
                    userRemoteConfigs: [[
                        url: env.REPOSITORY_URL,
                        credentialsId: 'github-user-token',
                        refspec: '+refs/heads/*:refs/remotes/origin/* +refs/tags/*:refs/tags/*'
                    ]],
                    extensions: [
                        [$class: 'CloneOption',
                            noTags: false,
                            shallow: false]
                    ]
                ])

                sh '''
                    set -eu

                    echo "Release tag:"
                    git describe --tags --exact-match

                    echo "Release commit:"
                    git rev-parse HEAD
                '''
            }
        }

        stage('Configure') {
            steps {
                sh '''
                    cmake --preset linux-gcc-release
                '''
            }
        }

        stage('Build') {
            steps {
                sh '''
                    cmake --build --preset gcc-release
                '''
            }
        }

        stage('Test') {
            steps {
                sh '''
                    ctest --preset gcc-release
                '''
            }
        }

        stage('Package') {
            steps {
                sh '''
                    set -eu

                    VERSION="${RELEASE_TAG}"
                    BUILD_DIR="build/gcc-release"
                    PACKAGE_DIR="dist/tinycalc-${VERSION}"

                    test -x "${BUILD_DIR}/tinycalc"
                    test -f "${BUILD_DIR}/libtinycore.a"

                    mkdir -p "${PACKAGE_DIR}/include"

                    cp "${BUILD_DIR}/tinycalc" "${PACKAGE_DIR}/"
                    cp "${BUILD_DIR}/libtinycore.a" "${PACKAGE_DIR}/"
                    cp -R include/tinycore "${PACKAGE_DIR}/include/"
                    cp README.md "${PACKAGE_DIR}/"

                    git rev-parse HEAD > "${PACKAGE_DIR}/GIT_COMMIT"

                    tar -czf \
                        "dist/tinycalc-${VERSION}-linux-x86_64.tar.gz" \
                        -C dist "tinycalc-${VERSION}"

                    cd dist

                    sha256sum \
                        "tinycalc-${VERSION}-linux-x86_64.tar.gz" \
                        > "tinycalc-${VERSION}-linux-x86_64.tar.gz.sha256"
                '''
            }
        }

        stage('Archive artifacts in Jenkins') {
            steps {
                archiveArtifacts(
                    artifacts: 'dist/*.tar.gz,dist/*.sha256',
                    fingerprint: true,
                    onlyIfSuccessful: true
                )
            }
        }
    }

    post {
        success {
            echo "Release ${params.RELEASE_TAG} built successfully."
            echo "Artifacts archived in Jenkins."
        }

        failure {
            echo "Release pipeline failed."
        }

        always {
            echo "Release pipeline finished."
        }
    }
}
