// Stage 2 - OWASP Dependency-Check
def call(Map cfg = [:]) {
    new com.istad.jenkins.SecurityScanner(this).owasp(cfg.nvdCredId ?: '')
    publishHTML(target: [reportDir: 'dc-report', reportFiles: 'dependency-check-report.html',
                         reportName: 'OWASP Dependency-Check', keepAll: true, alwaysLinkToLastBuild: true,
                         allowMissing: true])
}
