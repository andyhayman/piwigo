#!/bin/sh
# Copyright 2007-present, Stephen Colebourne & Project contributors
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

set -e

basedir=$(dirname "$0")
test -z "${\JAVA_HOME+x}" && JAVA_HOME=$(cd "$(dirname "$(readlink -f "$(command -v java)")")" && cd .. && pwd)
export JAVA_HOME
test -z "${\MAVEN_HOME+x}" && MAVEN_HOME=$basedir/.mvn
export MAVEN_HOME

exec "$JAVA_HOME/bin/java" \
  -cp "$MAVEN_HOME/wrapper/maven-wrapper.jar" \
  "-Dmaven.multiModuleProjectDirectory=$basedir" \
  "org.apache.maven.wrapper.MavenWrapperMain" "$@"
