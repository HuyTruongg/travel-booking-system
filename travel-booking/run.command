#!/bin/bash
# Start the existing application; never creates, drops, or reseeds a database.
cd "$(dirname "$0")" || exit 1
if ! /usr/libexec/java_home -v 25 >/dev/null 2>&1; then
  echo "Install JDK 25, then run this shortcut again."
  read -r -p "Press Enter to close."
  exit 1
fi
export JAVA_HOME="$(/usr/libexec/java_home -v 25)"
if [ ! -f local.properties ]; then
  echo "Create local.properties using local.properties.example and your MySQL login."
  read -r -p "Press Enter to close."
  exit 1
fi
if ! /usr/bin/nc -z -w 2 127.0.0.1 3306 >/dev/null 2>&1; then
  echo "MySQL is stopped. Enter your Mac login password to start it."
  if ! sudo /usr/local/mysql/support-files/mysql.server start; then
    read -r -p "Could not start MySQL. Press Enter to close."
    exit 1
  fi
fi
export MAVEN_USER_HOME="$PWD/.local-runtime/maven"
echo "Starting Travel Booking. Once you see 'Started TravelBookingApplication', open:"
echo "http://localhost:8080/bookings"
echo "Keep this window open. Press Control+C to stop the website."
sh mvnw -B -ntp "-Dmaven.repo.local=$PWD/.local-runtime/repository" spring-boot:run
read -r -p "The website stopped. Press Enter to close."
