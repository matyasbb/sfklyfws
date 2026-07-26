name: Build SkyfullBlocks

# Builds the plugin JAR in the cloud. Robust against stray/broken pom.xml files:
# it picks the pom that actually belongs to this plugin (artifactId
# "skyfull-blocks"), ignoring any others. No maven cache (that step hard-fails
# when it can't find a pom at startup).
#
# IMPORTANT: upload the EXTRACTED source files to the repo (pom.xml, src/,
# .github/) - NOT the .zip itself. GitHub does not unzip uploads.
#
# After it runs: open the run -> "Artifacts" -> download "SkyfullBlocks-jar",
# unzip, and drop SkyfullBlocks-1.0.0.jar into your server's /plugins folder.

on:
  push:
    branches: [ main, master ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout
        uses: actions/checkout@v4

      - name: Set up JDK 21
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'

      - name: Locate the correct pom.xml
        id: findpom
        run: |
          echo "Repository contents:"
          ls -la
          POM="$(grep -rls --include=pom.xml 'skyfull-blocks' . | grep -v '/target/' | head -n1)"
          if [ -z "$POM" ]; then
            echo "::error::No pom.xml for 'skyfull-blocks' found. Did you upload the EXTRACTED files (pom.xml, src/) instead of the .zip?"
            exit 1
          fi
          echo ">> Using project: $(dirname "$POM")"
          echo "dir=$(dirname "$POM")" >> "$GITHUB_OUTPUT"

      - name: Build with Maven
        run: |
          cd "${{ steps.findpom.outputs.dir }}"
          mvn -B package

      - name: Upload JAR
        uses: actions/upload-artifact@v4
        with:
          name: SkyfullBlocks-jar
          path: '**/target/SkyfullBlocks-*.jar'
          if-no-files-found: error
