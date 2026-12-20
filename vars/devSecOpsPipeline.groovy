// Optional: full 8-stage pipeline in one call
def call(Map cfg) {
    pipeline {
        agent any
        options { timestamps(); disableConcurrentBuilds() }
        stages {
            stage('1. Code Checkout')     { steps { gitCheckout(cfg.git ?: [:]) } }
            stage('2. Dependency Check')  { steps { dependencyCheck(nvdCredId: cfg.nvdCredId ?: '') } }
            stage('3. SonarQube Scan')    { steps { sonarScanV2(projectKey: cfg.projectKey) } }
            stage('4. Quality Gate')      { steps { script { sonarScanV2.waitGate() } } }
            stage('5. Build Image')       { steps { buildImage(cfg.image, env.IMAGE_TAG) } }
            stage('6. Trivy Scan')        { steps { securityScan(cfg.image, env.IMAGE_TAG, cfg.severity ?: 'CRITICAL') } }
            stage('7. Push Image')        { steps { pushImage(cfg.image, env.IMAGE_TAG, cfg.registryCred ?: 'dockerhub') } }
            stage('8. Deploy (Machine B)') {
                steps {
                    deployApp(image: cfg.image, tag: env.IMAGE_TAG, host: cfg.deployHost,
                              user: cfg.deployUser, appDomain: cfg.appDomain,
                              port: cfg.appPort ?: 80, name: cfg.appName ?: 'app')
                }
            }
        }
        post {
            success { echo 'Result: Secure and Deployed Application ✅' }
            failure { echo 'Pipeline failed ❌' }
            always  { sh 'docker image prune -f || true' }
        }
    }
}
