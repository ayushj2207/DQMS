#!/bin/sh
# Builds, deploys and starts Tomcat. Stop with Ctrl+C.
cd "$(dirname "$0")" || exit 1
T="$(brew --prefix tomcat@10)" || exit 1
mvn -q clean package || exit 1
cp target/dqms.war "$T/libexec/webapps/" && "$T/bin/catalina" run
