// Stage 8 - deploy on Machine B (Docker host behind Traefik)
// cfg: image, tag, host, user, sshCred, appDomain, port, name
def call(Map cfg) {
    String name = cfg.name ?: 'app'
    String port = (cfg.port ?: 80).toString()
    String remote = """
      docker pull ${cfg.image}:${cfg.tag} &&
      (docker rm -f ${name} || true) &&
      docker run -d --name ${name} --network proxy --restart unless-stopped \
        -l traefik.enable=true \
        -l 'traefik.http.routers.${name}.rule=Host(`${cfg.appDomain}`)' \
        -l traefik.http.routers.${name}.entrypoints=websecure \
        -l traefik.http.routers.${name}.tls.certresolver=le \
        -l traefik.http.services.${name}.loadbalancer.server.port=${port} \
        ${cfg.image}:${cfg.tag}
    """.trim()
    writeFile file: 'deploy.sh', text: remote
    sshagent(credentials: [cfg.sshCred ?: 'machine-b-ssh']) {
        sh "ssh -o StrictHostKeyChecking=no ${cfg.user}@${cfg.host} 'bash -s' < deploy.sh"
    }
    echo "Deployed: https://${cfg.appDomain}"
}
