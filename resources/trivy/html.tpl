<!DOCTYPE html>
<html>
<head>
  <meta charset="utf-8">
  <title>Trivy Report</title>
  <link rel="stylesheet" href="style.css">
</head>
<body>
  <h1>Trivy Image Scan Report</h1>
{{- range . }}
  <h2>{{ .Target }} <small>({{ .Type }})</small></h2>
  {{- if .Vulnerabilities }}
  <table>
    <tr><th>Package</th><th>Vulnerability</th><th>Severity</th><th>Installed</th><th>Fixed</th><th>Title</th></tr>
    {{- range .Vulnerabilities }}
    <tr class="sev-{{ .Severity }}">
      <td>{{ .PkgName }}</td>
      <td><a href="{{ .PrimaryURL }}">{{ .VulnerabilityID }}</a></td>
      <td>{{ .Severity }}</td>
      <td>{{ .InstalledVersion }}</td>
      <td>{{ .FixedVersion }}</td>
      <td>{{ .Title }}</td>
    </tr>
    {{- end }}
  </table>
  {{- else }}
  <p class="ok">No vulnerabilities found ✅</p>
  {{- end }}
{{- end }}
</body>
</html>
