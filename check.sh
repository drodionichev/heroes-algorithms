#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out/main out/test dist
javac --release 17 -encoding UTF-8 -cp 'libs/heroes_task_lib-1.0-SNAPSHOT.jar' -d out/main src/programs/*.java
javac --release 17 -encoding UTF-8 -cp 'libs/heroes_task_lib-1.0-SNAPSHOT.jar:out/main' -d out/test tests/*.java
java -cp 'libs/heroes_task_lib-1.0-SNAPSHOT.jar:out/main:out/test' Checks
jar --create --file dist/student.jar -C out/main .
