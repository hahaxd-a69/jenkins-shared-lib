package com.istad.jenkins

/** Docker build / push logic. */
class Docker implements Serializable {
    def steps
    Docker(steps) { this.steps = steps }

    void build(String image, String tag) {
        steps.sh "docker build -t ${image}:${tag} -t ${image}:latest ."
    }

    void push(String image, String tag, String credId) {
        steps.withCredentials([steps.usernamePassword(credentialsId: credId,
                usernameVariable: 'REG_USER', passwordVariable: 'REG_PASS')]) {
            steps.sh '''echo "$REG_PASS" | docker login -u "$REG_USER" --password-stdin'''
            steps.sh "docker push ${image}:${tag}"
            steps.sh "docker push ${image}:latest"
        }
    }
}
