FROM php:8.3-cli-alpine

WORKDIR /var/www/html
COPY web-preview/ /var/www/html/
COPY public/assets/ /var/www/html/assets/

EXPOSE 10000
CMD ["sh", "-c", "php -S 0.0.0.0:${PORT:-10000} -t /var/www/html"]
