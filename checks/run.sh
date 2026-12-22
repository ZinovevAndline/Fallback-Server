#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
tmp=target/checks
mkdir -p "$tmp"
classpath="libs/bungeecord-1.21-R0.5-SNAPSHOT.jar:${1:-target/FallBackServer-3.2.1.jar}"
javac -encoding UTF-8 -proc:none -cp "$classpath" -d "$tmp" checks/CheckFallback.java
java -cp "$tmp:$classpath" me.candiesjar.fallbackserver.listeners.CheckFallback
