# Builds the Angular app and serves it with nginx.
FROM node:24-alpine AS build
WORKDIR /build
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist/shapeup-tracker-frontend/browser /usr/share/nginx/html
EXPOSE 80
