#!/bin/sh

# Valeur par défaut si la variable n'est pas définie
: "${CONFIG_SERVER_NAME:=config-server}"

echo "⏳ En attente du demarrage de Config Server (${CONFIG_SERVER_NAME})..."
while ! curl -s http://${CONFIG_SERVER_NAME}:8888/actuator/health | grep -q '"status":"UP"'; do
  sleep 2
done

echo "✅ le serveur de configuration est disponible, on lance l'application..."
exec java -jar app.jar
