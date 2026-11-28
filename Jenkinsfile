pipeline {
    agent any

    triggers {
        githubPush()
    }

    parameters {
        choice(name: 'RUN_MODE', choices: ['local', 'browserstack'], description: 'Choose where Selenium runs')
        choice(name: 'EXECUTION_ENV', choices: ['maven', 'docker'], description: 'Choose whether Maven runs on the Jenkins agent or in Docker')
        choice(name: 'TESTNG_SUITE', choices: '''src/test/resources/TestNGSuites/Browserstack/local.browserstack.testng.xml
src/test/resources/TestNGSuites/Browserstack/must.have.browserstack.testng.xml
src/test/resources/TestNGSuites/Browserstack/parallel.browserstack.testng.xml
src/test/resources/TestNGSuites/Browserstack/single.browserstack.testng.xml
src/test/resources/TestNGSuites/Local/parallel.local.testng.xml
src/test/resources/TestNGSuites/Local/single.local.testng.xml''', description: 'Choose the matching TestNG suite')
    }

    tools {
        jdk 'Java 17'
        maven 'Maven'
    }

    stages {
        stage('Build and test') {
            steps {
                script {
                    if (params.RUN_MODE == 'browserstack' && !params.TESTNG_SUITE.endsWith('.browserstack.testng.xml')) {
                        error('Select a remote-browser suite when RUN_MODE is browserstack.')
                    }
                    if (params.RUN_MODE == 'local' && !params.TESTNG_SUITE.endsWith('.local.testng.xml')) {
                        error('Select a local-browser suite when RUN_MODE is local.')
                    }
                    if (params.RUN_MODE == 'browserstack') {
                        withCredentials([usernamePassword(
                            credentialsId: 'browserstack',
                            usernameVariable: 'BROWSERSTACK_USERNAME',
                            passwordVariable: 'BROWSERSTACK_ACCESS_KEY'
                        )]) {
                            withEnv(["TESTNG_SUITE=${params.TESTNG_SUITE}", 'RUN_MODE=browserstack']) {
                                if (params.EXECUTION_ENV == 'docker') {
                                    sh 'docker compose run --rm tests clean test -Pbrowserstack -Dtestng.suite="$TESTNG_SUITE"'
                                } else {
                                    sh 'mvn --batch-mode clean test -Pbrowserstack -Dtestng.suite="$TESTNG_SUITE"'
                                }
                            }
                        }
                    } else {
                        withEnv(["TESTNG_SUITE=${params.TESTNG_SUITE}", 'RUN_MODE=local']) {
                            if (params.EXECUTION_ENV == 'docker') {
                                sh 'docker compose run --rm tests clean test -Dtestng.suite="$TESTNG_SUITE"'
                            } else {
                                sh 'mvn --batch-mode clean test -Dtestng.suite="$TESTNG_SUITE"'
                            }
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            archiveArtifacts allowEmptyArchive: true,
                artifacts: 'target/cucumber-reports/**,target/extent/**,target/screenshots/**'
        }
    }
}
