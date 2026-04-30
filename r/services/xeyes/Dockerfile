FROM ubuntu:24.04

ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        openbox \
        novnc \
        websockify \
        x11-apps \
        x11vnc \
        xvfb \
    && rm -rf /var/lib/apt/lists/*

COPY start.sh /usr/local/bin/start.sh

RUN chmod +x /usr/local/bin/start.sh

EXPOSE 5900 6080

CMD ["/usr/local/bin/start.sh"]
