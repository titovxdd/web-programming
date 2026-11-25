FROM ubuntu:22.04

ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update && apt-get install -y \
    apache2 \
    openjdk-17-jre-headless \
    && rm -rf /var/lib/apt/lists/*

RUN a2enmod proxy proxy_fcgi

COPY apache-config.conf /etc/apache2/sites-available/000-default.conf
COPY start.sh /app/start.sh
RUN chmod +x /app/start.sh

WORKDIR /app
COPY java/out /app/out
COPY java/libs /app/libs
COPY web /var/www/html

EXPOSE 80
CMD ["/app/start.sh"]