package com.istad.jenkins

/** OWASP Dependency-Check + Trivy logic. */
class SecurityScanner implements Serializable {
    def steps
    SecurityScanner(steps) { this.steps = steps }

    void owasp(String nvdCredId = '') {
        steps.sh 'mkdir -p dc-report'
        def run = { String keyArg ->
            steps.sh """
              docker run --rm -u 0 -e JAVA_OPTS="-Xmx768m" \
                -v "\$WORKSPACE":/src \
                -v "\$WORKSPACE/dc-report":/report \
                -v dc-data:/usr/share/dependency-check/data \
                owasp/dependency-check:latest \
                --scan /src --exclude '**/node_modules/**' \
                --format HTML --format XML --out /report \
                --project "\$JOB_NAME" ${keyArg}
            """
        }
        if (nvdCredId) {
            steps.withCredentials([steps.string(credentialsId: nvdCredId, variable: 'NVD_KEY')]) {
                run('--nvdApiKey "$NVD_KEY"')
            }
        } else {
            run('')
        }
    }

    void trivy(String image, String tag, String severity = 'CRITICAL') {
        steps.writeFile file: 'trivy/html.tpl',        text: steps.libraryResource('trivy/html.tpl')
        steps.writeFile file: 'trivy-report/style.css', text: steps.libraryResource('trivy/trivy-report.css')
        steps.sh """
          docker run --rm -v /var/run/docker.sock:/var/run/docker.sock \
            -v "\$WORKSPACE":/work -v trivy-cache:/root/.cache \
            aquasec/trivy:latest image \
            --format template --template @/work/trivy/html.tpl \
            -o /work/trivy-report/index.html ${image}:${tag}
        """
        // fail build on chosen severity
        steps.sh """
          docker run --rm -v /var/run/docker.sock:/var/run/docker.sock \
            -v trivy-cache:/root/.cache aquasec/trivy:latest image \
            --exit-code 1 --severity ${severity} --ignore-unfixed ${image}:${tag}
        """
    }
}
