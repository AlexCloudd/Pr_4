FROM eclipse-temurin:21-jdk-jammy AS build

WORKDIR /src

COPY src/CalculatorApp.java .

RUN javac CalculatorApp.java \
    && jar --create --file calc.jar --main-class CalculatorApp CalculatorApp.class

FROM eclipse-temurin:21-jre-jammy

ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        openbox \
        novnc \
        websockify \
        x11vnc \
        xvfb \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /opt/app

COPY --from=build /src/calc.jar .
COPY start.sh /usr/local/bin/start.sh

RUN chmod +x /usr/local/bin/start.sh

EXPOSE 5900 6080

CMD ["/usr/local/bin/start.sh"]
