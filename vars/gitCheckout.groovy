// Stage 1
def call(Map cfg = [:]) {
    if (cfg.url) {
        git url: cfg.url, branch: (cfg.branch ?: 'main'), credentialsId: (cfg.credentialsId ?: 'github')
    } else {
        checkout scm
    }
    def u = new com.istad.jenkins.ProjectUtils(this)
    env.PROJECT_TYPE = u.detectType()
    env.IMAGE_TAG    = u.shortCommit()
    echo "Project type: ${env.PROJECT_TYPE}, tag: ${env.IMAGE_TAG}"
}
