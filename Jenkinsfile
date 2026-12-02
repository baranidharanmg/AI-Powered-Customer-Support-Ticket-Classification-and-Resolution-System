pipeline {
    agent any

    tools {
        maven 'Maven-3'
        jdk 'JDK-17'
    }

    environment {
        SONAR_PROJECT_KEY = 'smart-support-ticket-system'
    }

    stages {
        stage('1. Checkout from GitHub') {
            steps {
                checkout scm
            }
        }

        stage('2. Maven Dependency Installation') {
            steps {
                sh 'mvn dependency:go-offline -B'
            }
        }

        stage('3. Maven Compilation') {
            steps {
                sh 'mvn clean compile -B'
            }
        }

        stage('4. JUnit Testing') {
            steps {
                sh 'mvn test -B'
            }
        }

        stage('5. Publish Test Results') {
            steps {
                junit allowEmptyResults: false, testResults: 'target/surefire-reports/*.xml'
            }
        }

        stage('6. SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        mvn sonar:sonar -B \
                            -Dsonar.projectKey=${SONAR_PROJECT_KEY}
                    '''
                }
            }
        }

        stage('7. SonarQube Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('8. Maven Packaging') {
            steps {
                sh 'mvn package -DskipTests -B'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }

        stage('9. Publish to JFrog Artifactory') {
            steps {
                withCredentials([string(credentialsId: 'artifactory-base-url', variable: 'ARTIFACTORY_URL')]) {
                    configFileProvider([configFile(fileId: 'maven-artifactory-settings', variable: 'MAVEN_SETTINGS')]) {
                        sh '''
                            mvn deploy -DskipTests -B \
                                -s "${MAVEN_SETTINGS}" \
                                -Dartifactory.url="${ARTIFACTORY_URL}"
                        '''
                    }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
        }
        success {
            echo 'Smart Support CI/CD Pipeline completed successfully.'
        }
        failure {
            echo 'Smart Support CI/CD Pipeline failed. Check test, SonarQube, or build logs.'
        }
    }
}
