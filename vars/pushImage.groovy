// Stage 7 - push to Docker Hub / Harbor
def call(String image, String tag, String credId = 'dockerhub') {
    new com.istad.jenkins.Docker(this).push(image, tag, credId)
}
