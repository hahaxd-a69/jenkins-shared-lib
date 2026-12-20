package com.istad.jenkins

/** Detect project type + helpers. */
class ProjectUtils implements Serializable {
    def steps
    ProjectUtils(steps) { this.steps = steps }

    String detectType() {
        if (steps.fileExists('package.json'))     return 'react'
        if (steps.fileExists('pom.xml'))          return 'spring-maven'
        if (steps.fileExists('build.gradle'))     return 'spring-gradle'
        if (steps.fileExists('requirements.txt')) return 'python'
        return 'unknown'
    }

    String shortCommit() {
        return steps.sh(script: 'git rev-parse --short HEAD', returnStdout: true).trim()
    }
}
