// Stage 6 - Trivy image scan + HTML report
def call(String image, String tag, String severity = 'CRITICAL') {
    try {
        new com.istad.jenkins.SecurityScanner(this).trivy(image, tag, severity)
    } finally {
        publishHTML(target: [reportDir: 'trivy-report', reportFiles: 'index.html',
                             reportName: 'Trivy Report', keepAll: true, alwaysLinkToLastBuild: true,
                             allowMissing: true])
    }
}
