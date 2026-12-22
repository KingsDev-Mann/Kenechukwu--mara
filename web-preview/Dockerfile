FROM php:8.3-cli-alpine

RUN apk add --no-cache sqlite-dev sqlite-libs \
    && docker-php-ext-install pdo_sqlite \
    && apk del sqlite-dev

WORKDIR /var/www/html
COPY web-preview/ /var/www/html/
COPY public/assets/ /var/www/html/assets/
RUN mkdir -p /var/data && chmod 0770 /var/data

EXPOSE 10000
CMD ["sh", "-c", "php -d upload_max_filesize=16M -d post_max_size=18M -d max_execution_time=60 -S 0.0.0.0:${PORT:-10000} -t /var/www/html"]
