pipeline {
    agent any
    tools { jdk 'jdk-25'; maven 'maven-3' }
    environment {
        APP_NAME = 'ifs18000-p6-pbo2026-springboot-cashflow'
    }
    stages {
        stage('Build & Test') {
            steps { sh 'mvn -B clean verify' }
            post { always { junit 'target/surefire-reports/*.xml' } }
        }
        stage('Jacoco 100%') {
            steps {
                // rule check (INSTRUCTION, BRANCH, LINE, METHOD, CLASS = 100%) dijalankan di fase verify
                sh 'test -f target/site/jacoco/index.html'
            }
        }
        stage('Trivy Scan') {
            steps { sh 'trivy fs --exit-code 0 --severity HIGH,CRITICAL .' }
        }
        stage('Package') {
            steps { sh 'mvn -B -DskipTests clean package -Pproduction' }
        }
        stage('Publish') {
            steps { archiveArtifacts artifacts: 'target/*.jar', fingerprint: true }
        }
        stage('Deploy') {
            steps { echo "Deploy ${APP_NAME} (isi sesuai server tujuan)" }
        }
    }
}
