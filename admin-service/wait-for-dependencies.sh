#!/bin/sh

# Valeur par défaut si la variable n'est pas définie
: "${CONFIG_SERVER_NAME:=config-server}"
: "${EUREKA_SERVER_NAME:=eureka-server}"
: "${EUREKA_SERVER_PORT:=8761}"

echo "⏳ En attente du demarrage de Config Server (${CONFIG_SERVER_NAME})..."
while ! curl -s http://${CONFIG_SERVER_NAME}:8888/actuator/health | grep -q '"status":"UP"'; do
  sleep 2
done

echo "⏳ En attente du demarrage de Eureka Server (${EUREKA_SERVER_NAME})..."
while ! curl -s http://${EUREKA_SERVER_NAME}:${EUREKA_SERVER_PORT}/actuator/health | grep -q '"status":"UP"'; do
  sleep 2
done

echo "✅ Les serveurs de configuration et d'eureka sont disponibles, on lance l'application..."
exec java -jar app.jar
