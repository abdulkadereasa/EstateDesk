#!/bin/sh
set -eu
[ -f dist/EstateDesk.jar ] || ./build.sh
java -jar dist/EstateDesk.jar
