// Stage 5
def call(String image, String tag) {
    new com.istad.jenkins.Docker(this).build(image, tag)
}
