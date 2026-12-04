
pipeline {
    agent none

    options {
        timestamps()
        ansiColor('xterm')
        disableConcurrentBuilds()
        buildDiscarder(
            logRotator(
                daysToKeepStr: '30',
                numToKeepStr: '20',
                artifactDaysToKeepStr: '30',
                artifactNumToKeepStr: '10'
            )
        )
    }

    stages {
        stage('Parallel CI') {
            parallel {
                stage('Ubuntu - GCC') {
                    agent {
                        label 'linux && ubuntu && gcc'
                    }
                    steps {
                        echo 'Building with GCC on Ubuntu'
                        sh '''
                            cmake -S . -B build/ci-gcc \
                                -G Ninja \
                                -DCMAKE_BUILD_TYPE=Debug \
                                -DCMAKE_CXX_COMPILER=g++ \
                                -DCMAKE_EXPORT_COMPILE_COMMANDS=ON

                            cmake --build build/ci-gcc --parallel
                            ctest --test-dir build/ci-gcc --output-on-failure
                        '''
                    }

                    post {
                        always {
                            cleanWs()
                        }
                    }
                }

                stage('Debian - Clang') {
                    agent {
                        label 'linux && debian && clang'
                    }
                    steps {
                        echo 'Building with Clang on Debian'
                        sh '''
                            cmake -S . -B build/ci-clang \
                                -G Ninja \
                                -DCMAKE_BUILD_TYPE=Debug \
                                -DCMAKE_CXX_COMPILER=clang++ \
                                -DCMAKE_EXPORT_COMPILE_COMMANDS=ON

                            cmake --build build/ci-clang --parallel
                            ctest --test-dir build/ci-clang --output-on-failure

                            clang-tidy -p build/ci-clang \
                                src/calculator.cpp src/main.cpp
                        '''
                    }

                    post {
                        always {
                            cleanWs()
                        }
                    }
                }

                stage('Alpine - GCC / musl') {
                    agent {
                        label 'linux && alpine && musl'
                    }
                    steps {
                        echo 'Building with GCC on Alpine Linux'
                        sh '''
                            cmake -S . -B build/ci-alpine \
                                -G Ninja \
                                -DCMAKE_BUILD_TYPE=Release \
                                -DCMAKE_CXX_COMPILER=g++

                            cmake --build build/ci-alpine --parallel
                            ctest --test-dir build/ci-alpine --output-on-failure

                            cppcheck \
                                --enable=warning,performance,portability \
                                --error-exitcode=1 \
                                --suppressions-list=cppcheck.suppressions \
                                --library=googletest \
                                -I include src tests
                        '''
                    }

                    post {
                        always {
                            cleanWs()
                        }
                    }
                }

                stage('Code formatting') {
                    agent {
                        label 'linux && ubuntu && gcc'
                    }
                    steps {
                        echo 'Checking clang-format'
                        sh '''
                            find include src tests -type f \
                                \\( -name '*.cpp' -o -name '*.hpp' \\) \
                                -print0 |
                            xargs -0 clang-format --dry-run --Werror
                        '''
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'All cross-platform CI checks passed!'
        }
        failure {
            echo 'At least one CI check failed.'
        }
        always {
            echo "Finished build: ${env.BUILD_TAG}"
        }
    }
}
