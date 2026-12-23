// Stage 3 + 4 - SonarQube scan, then wait for Quality Gate
def call(Map cfg) {
    String key = cfg.projectKey
    withSonarQubeEnv(cfg.server ?: 'sonarqube') {
        sh """
          docker run --rm -u 0 \
            --volumes-from jenkins \
            -e SONAR_HOST_URL="\$SONAR_HOST_URL" \
            -e SONAR_TOKEN="\$SONAR_AUTH_TOKEN" \
            sonarsource/sonar-scanner-cli \
            -Dsonar.projectBaseDir="\$WORKSPACE" \
            -Dsonar.working.directory="\$WORKSPACE/.scannerwork" \
            -Dsonar.projectKey=${key} \
            -Dsonar.projectName=${key} \
            -Dsonar.sources=. \
            -Dsonar.exclusions=**/node_modules/**,dc-report/**,trivy-report/**,trivy/**
        """
    }
}

def waitGate(int minutes = 10) {
    timeout(time: minutes, unit: 'MINUTES') {
        def qg = waitForQualityGate()
        if (qg.status != 'OK') {
            error "Quality Gate failed: ${qg.status} -> Stop Pipeline"
        }
    }
}
