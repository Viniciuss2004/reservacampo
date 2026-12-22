# Etapa 1: compila o front-end em React
FROM node:24-slim AS frontend
WORKDIR /app/src/main/frontend

# Copia só as dependências antes do código para reaproveitar o cache
COPY src/main/frontend/package.json src/main/frontend/package-lock.json ./
RUN npm ci

# O Vite gera os arquivos em src/main/resources/static
COPY src/main/frontend ./
RUN npm run build

# Etapa 2: compila o back-end e inclui o front-end no jar
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app

COPY pom.xml .
RUN mvn -q -B dependency:go-offline

COPY src/main src/main
COPY --from=frontend /app/src/main/resources/static src/main/resources/static
RUN mvn -q -B package -Dmaven.test.skip=true -Dskip.installnodenpm -Dskip.npm

# Etapa 3: imagem final, só com o Java e o jar
FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TZ=America/Sao_Paulo

RUN useradd --system --no-create-home reservacampo
COPY --from=backend /app/target/*.jar app.jar
USER reservacampo

EXPOSE 8080
# TieredStopAtLevel=1 acelera a inicialização em servidores com pouca CPU
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=60", "-XX:TieredStopAtLevel=1", "-jar", "app.jar"]
