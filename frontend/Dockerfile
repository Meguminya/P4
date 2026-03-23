FROM node:18-alpine AS builder

WORKDIR /app

COPY frontend/package.json frontend/package-lock.json ./

RUN npm ci --registry=https://registry.npmmirror.com

COPY frontend/src ./src
COPY frontend/public ./public
COPY frontend/babel.config.js ./
COPY frontend/vue.config.js ./
COPY frontend/jsconfig.json ./

RUN npm run build

FROM nginx:alpine

COPY --from=builder /app/dist /usr/share/nginx/html

COPY frontend/nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
