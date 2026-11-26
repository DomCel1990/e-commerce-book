# Fase 1: Compilazione (Build) 🏗️
FROM maven:3.8.5-openjdk-17 AS builder
WORKDIR /app

# Copiamo prima solo il pom.xml e scarichiamo le dipendenze
# (questo trucco sfrutta la cache di Docker per velocizzare le build successive)
COPY pom.xml .
RUN mvn dependency:go-offline

# Ora copiamo il codice sorgente e compiliamo il pacchetto .jar
COPY src ./src
RUN mvn clean package -DskipTests


# Fase 2: Esecuzione (Run) 🚀
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Creiamo il "ponte" tra le due fasi
COPY --from=builder /app/target/*.jar app.jar

# Esponiamo la porta del microservizio
EXPOSE 8083

# Comando di avvio
ENTRYPOINT ["java", "-jar", "app.jar"]